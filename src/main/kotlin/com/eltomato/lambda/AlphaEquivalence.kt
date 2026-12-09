package com.eltomato.lambda

import com.eltomato.lambda.LambdaExpression.*

/**
 * α-equivalence: two terms are equal up to a consistent renaming of their bound variables,
 * so `λx.x` and `λy.y` are α-equivalent while `λx.y` and `λx.z` are not.
 *
 * Plain `==` compares names too, which is rarely what you want when checking the result of a reduction:
 * substitution may rename binders (`x` to `x'`) and two encodings may simply pick different names.
 *
 * Each bound variable is identified by the depth of the λ that binds it, so names stop mattering;
 * free variables are still compared by name.
 */
infix fun LambdaExpression.alphaEquals(other: LambdaExpression): Boolean =
    alphaEquals(this, other, emptyMap(), emptyMap(), 0)

private fun alphaEquals(
    left: LambdaExpression,
    right: LambdaExpression,
    leftBinders: Map<String, Int>,
    rightBinders: Map<String, Int>,
    depth: Int,
): Boolean = when {
    left is Variable && right is Variable -> {
        val leftBinder = leftBinders[left.name]
        val rightBinder = rightBinders[right.name]
        if (leftBinder == null && rightBinder == null) left.name == right.name else leftBinder == rightBinder
    }

    left is Abstraction && right is Abstraction -> alphaEquals(
        left.body, right.body,
        leftBinders + (left.parameter to depth), rightBinders + (right.parameter to depth),
        depth + 1,
    )

    left is Application && right is Application ->
        alphaEquals(left.function, right.function, leftBinders, rightBinders, depth) &&
            alphaEquals(left.argument, right.argument, leftBinders, rightBinders, depth)

    else -> false
}
