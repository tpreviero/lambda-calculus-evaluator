package com.eltomato.lambda

import com.eltomato.lambda.LambdaExpression.*

sealed class LambdaExpression {
    data class Variable(val name: String) : LambdaExpression() {
        override fun toString(): String = render(this)
    }

    data class Abstraction(val parameter: String, val body: LambdaExpression) : LambdaExpression() {
        override fun toString(): String = render(this)
    }

    data class Application(val function: LambdaExpression, val argument: LambdaExpression) : LambdaExpression() {
        override fun toString(): String = render(this)
    }
}

/**
 * Renders a term using the usual textbook conventions, adding only the parentheses that are needed:
 *  - application is left-associative: `f a b` means `(f a) b`;
 *  - the body of a λ extends as far right as possible: `λx.x y` means `λx.(x y)`.
 *
 * So an abstraction is parenthesised when it is applied (`(λx.x) y`) or passed as an argument,
 * and an application is parenthesised when it is an argument (`f (g x)`).
 */
private fun render(expression: LambdaExpression): String = when (expression) {
    is Variable -> expression.name
    is Abstraction -> "λ${expression.parameter}.${render(expression.body)}"
    is Application -> {
        val function = expression.function
        val argument = expression.argument
        val renderedFunction = if (function is Abstraction) "(${render(function)})" else render(function)
        val renderedArgument = if (argument is Variable) render(argument) else "(${render(argument)})"
        "$renderedFunction $renderedArgument"
    }
}

/** Builds `λparameter.body`, handing the bound variable to [body] so it can be used inside it. */
fun λ(parameter: String, body: (Variable) -> LambdaExpression): LambdaExpression = Abstraction(parameter, body(Variable(parameter)))

/** Application, written with a space in λ-calculus: `f _ x` builds `f x`. Left-associative, like in λ-calculus. */
infix fun LambdaExpression.`_`(other: LambdaExpression) = Application(this, other)
