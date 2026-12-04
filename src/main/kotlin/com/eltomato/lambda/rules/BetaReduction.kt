package com.eltomato.lambda.rules

import com.eltomato.lambda.LambdaExpression
import com.eltomato.lambda.LambdaExpression.*

fun `β-reduction`(lambdaExpression: LambdaExpression): LambdaExpression? = when (lambdaExpression) {
    is Variable -> null
    is Abstraction -> `β-reduction`(lambdaExpression.expression)?.let { Abstraction(lambdaExpression.variable, it) }
    is Application -> {
        val (first, second) = lambdaExpression
        if (first is Abstraction)
            substitute(first.variable, second, first.expression)
        else
            `β-reduction`(first)?.let { Application(it, second) } ?: `β-reduction`(second)?.let { Application(first, it) }
    }
}

fun substitute(toReplace: String, with: LambdaExpression, inExpression: LambdaExpression): LambdaExpression {
    return when (inExpression) {
        is Variable -> if (inExpression.variable == toReplace) with else inExpression
        is Abstraction -> {
            val variable = inExpression.variable
            val body = inExpression.expression
            when {
                variable == toReplace -> inExpression
                variable in freeVariables(with) && toReplace in freeVariables(body) -> {
                    val used = freeVariables(with) + freeVariables(body)
                    val fresh = generateSequence("$variable'") { "$it'" }.first { it !in used }
                    Abstraction(fresh, substitute(toReplace, with, substitute(variable, Variable(fresh), body)))
                }
                else -> Abstraction(variable, substitute(toReplace, with, body))
            }
        }
        is Application -> Application(
            substitute(toReplace, with, inExpression.first),
            substitute(toReplace, with, inExpression.second)
        )
    }
}

fun freeVariables(expression: LambdaExpression): Set<String> = when (expression) {
    is Variable -> setOf(expression.variable)
    is Abstraction -> freeVariables(expression.expression) - expression.variable
    is Application -> freeVariables(expression.first) + freeVariables(expression.second)
}
