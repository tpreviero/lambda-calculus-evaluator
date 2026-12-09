package com.eltomato.lambda

import com.eltomato.lambda.LambdaExpression.*

/**
 * Renders a term using the usual textbook conventions, adding only the parentheses that are needed:
 *  - application is left-associative: `f a b` means `(f a) b`;
 *  - the body of a λ extends as far right as possible: `λx.x y` means `λx.(x y)`.
 *
 * So an abstraction is parenthesised when it is applied (`(λx.x) y`) or passed as an argument,
 * and an application is parenthesised when it is an argument (`f (g x)`).
 *
 * @param names gives a short name for a subterm (e.g. `succ` or `3`), or `null` to print it in full.
 *   Named subterms are printed as their name, which keeps large terms readable.
 * @param highlight a subterm (compared by identity, not equality) to wrap in `[…]`, typically the redex
 *   that the next reduction step will contract.
 */
fun LambdaExpression.show(
    names: (LambdaExpression) -> String? = { null },
    highlight: LambdaExpression? = null,
): String = Printer(names, highlight).render(this)

private class Printer(
    private val names: (LambdaExpression) -> String?,
    private val highlight: LambdaExpression?,
) {
    fun render(expression: LambdaExpression): String {
        val text = names(expression) ?: when (expression) {
            is Variable -> expression.name
            is Abstraction -> "λ${expression.parameter}.${render(expression.body)}"
            is Application -> {
                val function = expression.function
                val argument = expression.argument
                val renderedFunction = if (function is Abstraction && !isAtomic(function)) "(${render(function)})" else render(function)
                val renderedArgument = if (isAtomic(argument)) render(argument) else "(${render(argument)})"
                "$renderedFunction $renderedArgument"
            }
        }
        return if (expression === highlight) "[$text]" else text
    }

    /** Whether the subterm prints as a single token, so it never needs parentheses. */
    private fun isAtomic(expression: LambdaExpression): Boolean =
        expression is Variable || expression === highlight || names(expression) != null
}
