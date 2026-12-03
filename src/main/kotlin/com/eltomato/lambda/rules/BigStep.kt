package com.eltomato.lambda.rules

import com.eltomato.lambda.LambdaExpression
import com.eltomato.lambda.LambdaExpression.*

tailrec fun bigStep(lambdaExpression: LambdaExpression): LambdaExpression = when (lambdaExpression) {
    is Variable -> lambdaExpression
    is Abstraction -> Abstraction(lambdaExpression.variable, bigStep(lambdaExpression.expression))
    is Application -> {
        val first = weakHeadNormalForm(lambdaExpression.first)
        if (first is Abstraction)
            bigStep(substitute(first.variable, lambdaExpression.second, first.expression))
        else
            Application(bigStep(first), bigStep(lambdaExpression.second))
    }
}

private tailrec fun weakHeadNormalForm(lambdaExpression: LambdaExpression): LambdaExpression {
    if (lambdaExpression !is Application) return lambdaExpression
    val first = weakHeadNormalForm(lambdaExpression.first)
    return if (first is Abstraction)
        weakHeadNormalForm(substitute(first.variable, lambdaExpression.second, first.expression))
    else
        Application(first, lambdaExpression.second)
}
