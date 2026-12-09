package com.eltomato.lambda.rules

import com.eltomato.lambda.LambdaExpression
import com.eltomato.lambda.LambdaExpression.*

/**
 * Two ways of computing the same normal-order β-normal form:
 *  - [SMALL_STEP] repeatedly applies the one-step relation [step] until no redex is left;
 *  - [BIG_STEP] works recursively on the term: an application first evaluates its function part to
 *    weak head normal form, contracts the redex if one appears, and otherwise normalizes both parts.
 */
enum class Semantics { SMALL_STEP, BIG_STEP }

/**
 * Reduces [expression] to its β-normal form. Does not terminate if the term has no normal form.
 */
fun normalize(expression: LambdaExpression, semantics: Semantics = Semantics.SMALL_STEP): LambdaExpression =
    when (semantics) {
        Semantics.SMALL_STEP -> smallStep(expression)
        Semantics.BIG_STEP -> bigStep(expression)
    }

private tailrec fun smallStep(expression: LambdaExpression): LambdaExpression {
    val next = step(expression) ?: return expression
    return smallStep(next)
}

private fun bigStep(expression: LambdaExpression): LambdaExpression = when (expression) {
    is Variable -> expression
    is Abstraction -> Abstraction(expression.parameter, bigStep(expression.body))
    is Application -> {
        val function = weakHeadNormalForm(expression.function)
        if (function is Abstraction)
            bigStep(function.body.substitute(function.parameter, expression.argument))
        else
            Application(bigStep(function), bigStep(expression.argument))
    }
}

/**
 * Reduces only the head of the term, until it is either a λ or an application whose head is a variable.
 * It never reduces inside λ bodies or arguments.
 */
private fun weakHeadNormalForm(expression: LambdaExpression): LambdaExpression {
    if (expression !is Application) return expression
    val function = weakHeadNormalForm(expression.function)
    return if (function is Abstraction)
        weakHeadNormalForm(function.body.substitute(function.parameter, expression.argument))
    else
        Application(function, expression.argument)
}
