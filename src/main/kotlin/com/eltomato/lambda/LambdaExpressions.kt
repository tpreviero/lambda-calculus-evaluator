package com.eltomato.lambda

import com.eltomato.lambda.LambdaExpression.*

sealed class LambdaExpression {
    data class Variable(val variable: String) : LambdaExpression() {
        override fun toString(): String = render(this)
    }

    data class Abstraction(val variable: String, val expression: LambdaExpression) : LambdaExpression() {
        override fun toString(): String = render(this)
    }

    data class Application(val first: LambdaExpression, val second: LambdaExpression) : LambdaExpression() {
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
    is Variable -> expression.variable
    is Abstraction -> "λ${expression.variable}.${render(expression.expression)}"
    is Application -> {
        val function = expression.first
        val argument = expression.second
        val renderedFunction = if (function is Abstraction) "(${render(function)})" else render(function)
        val renderedArgument = if (argument is Variable) render(argument) else "(${render(argument)})"
        "$renderedFunction $renderedArgument"
    }
}

fun λ(variable: String, expression: (Variable) -> LambdaExpression): LambdaExpression = Abstraction(variable, expression(Variable(variable)))
infix fun LambdaExpression.`_`(other: LambdaExpression) = Application(this, other)
