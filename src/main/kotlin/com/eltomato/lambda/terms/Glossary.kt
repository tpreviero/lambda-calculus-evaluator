package com.eltomato.lambda.terms

import com.eltomato.lambda.LambdaExpression
import com.eltomato.lambda.alphaEquals

/**
 * Names for well-known terms, used when printing so that `λf.λx.f (f x)` shows as `2` and the
 * Y combinator as `Y`. Pass it to [com.eltomato.lambda.show].
 *
 * Terms are matched up to α-equivalence; the first matching entry wins, then Church numerals are tried.
 * Note that some encodings coincide: `false` and `0` are the same term (`λa.λb.b` = `λf.λx.x`),
 * so whichever is listed first is used.
 */
class Glossary(
    private val entries: Map<String, LambdaExpression>,
    private val numerals: Boolean = true,
) : (LambdaExpression) -> String? {

    /**
     * The term called [name], for use with [com.eltomato.lambda.parse]: a glossary entry, or a Church numeral
     * if [name] is a number, or `null`. Example: `parse("fact 3", Glossary.standard::get)`.
     */
    operator fun get(name: String): LambdaExpression? =
        entries[name] ?: if (numerals) name.toIntOrNull()?.let(::church) else null

    override fun invoke(expression: LambdaExpression): String? =
        entries.entries.firstOrNull { (_, term) -> expression alphaEquals term }?.key
            ?: if (numerals) expression.toChurchInt()?.toString() else null

    companion object {
        /** All the terms defined in this package. */
        val standard: Glossary by lazy {
            Glossary(
                linkedMapOf(
                    "true" to True,
                    "false" to False,
                    "not" to not,
                    "if" to ifThenElse,
                    "pair" to pairOf,
                    "first" to first,
                    "second" to second,
                    "succ" to succ,
                    "mult" to multiply,
                    "pow" to pow,
                    "isZero" to isZero,
                    "pred" to pred,
                    "Y" to Y,
                    "factStep" to factStep,
                    "fact" to fact,
                )
            )
        }
    }
}
