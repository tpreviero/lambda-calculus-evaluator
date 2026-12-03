package com.eltomato.lambda.rules

import com.eltomato.lambda.LambdaExpression
import com.eltomato.lambda.LambdaExpression.*

fun smallStep(lambdaExpression: LambdaExpression): LambdaExpression? = when (lambdaExpression) {
    is Variable -> null
    is Abstraction -> smallStep(lambdaExpression.expression)?.let { Abstraction(lambdaExpression.variable, it) }
    is Application -> {
        val (first, second) = lambdaExpression
        if (first is Abstraction)
            substitute(first.variable, second, first.expression)
        else
            smallStep(first)?.let { Application(it, second) } ?: smallStep(second)?.let { Application(first, it) }
    }
}

tailrec fun reduce(lambdaExpression: LambdaExpression, stepAction: (LambdaExpression) -> Unit = {}): LambdaExpression {
    val next = smallStep(lambdaExpression) ?: return lambdaExpression
    stepAction(next)
    return reduce(next, stepAction)
}
