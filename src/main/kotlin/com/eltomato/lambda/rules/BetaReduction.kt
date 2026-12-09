package com.eltomato.lambda.rules

import com.eltomato.lambda.LambdaExpression
import com.eltomato.lambda.LambdaExpression.*

/**
 * Performs a single β-reduction step using the *normal order* strategy: the leftmost, outermost redex
 * `(λx.M) N` is replaced by `M[x := N]`. Reduction also happens inside λ bodies.
 *
 * Returns `null` when there is no redex left, i.e. when [expression] is already in β-normal form.
 */
fun step(expression: LambdaExpression): LambdaExpression? = when (expression) {
    is Variable -> null
    is Abstraction -> step(expression.body)?.let { Abstraction(expression.parameter, it) }
    is Application -> {
        val (function, argument) = expression
        if (function is Abstraction)
            function.body.substitute(function.parameter, argument)
        else
            step(function)?.let { Application(it, argument) } ?: step(argument)?.let { Application(function, it) }
    }
}

/**
 * Capture-avoiding substitution, written `this[variable := replacement]` in the literature:
 * replaces every free occurrence of [variable] in this term with [replacement].
 *
 * If a binder `λy` would capture a free variable of [replacement], `y` is first renamed to a fresh name
 * (`y'`, `y''`, …), so that `(λy.x)[x := y]` becomes `λy'.y` rather than `λy.y`.
 */
fun LambdaExpression.substitute(variable: String, replacement: LambdaExpression): LambdaExpression = when (this) {
    is Variable -> if (name == variable) replacement else this
    is Abstraction -> when {
        parameter == variable -> this
        parameter in replacement.freeVariables() && variable in body.freeVariables() -> {
            val used = replacement.freeVariables() + body.freeVariables()
            val fresh = generateSequence("$parameter'") { "$it'" }.first { it !in used }
            Abstraction(fresh, body.substitute(parameter, Variable(fresh)).substitute(variable, replacement))
        }
        else -> Abstraction(parameter, body.substitute(variable, replacement))
    }
    is Application -> Application(function.substitute(variable, replacement), argument.substitute(variable, replacement))
}

/** The variables of this term that are not bound by an enclosing λ. */
fun LambdaExpression.freeVariables(): Set<String> = when (this) {
    is Variable -> setOf(name)
    is Abstraction -> body.freeVariables() - parameter
    is Application -> function.freeVariables() + argument.freeVariables()
}

/**
 * The redex that [step] would contract next: the leftmost, outermost application of a λ,
 * or `null` if [expression] is in normal form. The returned node is the very object inside [expression].
 */
fun redex(expression: LambdaExpression): Application? = when (expression) {
    is Variable -> null
    is Abstraction -> redex(expression.body)
    is Application ->
        if (expression.function is Abstraction) expression
        else redex(expression.function) ?: redex(expression.argument)
}

/** Every term the normal-order reduction of [expression] goes through, starting with [expression] itself. */
fun trace(expression: LambdaExpression): Sequence<LambdaExpression> = generateSequence(expression, ::step)
