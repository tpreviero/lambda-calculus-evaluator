package com.eltomato.lambda.terms

import com.eltomato.lambda.LambdaExpression.Variable
import com.eltomato.lambda.`_`
import com.eltomato.lambda.show
import com.eltomato.lambda.λ
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class GlossaryTest {

    @Test
    fun namesStandardTerms() {
        assertEquals("fact 3", (fact _ three).show(Glossary.standard))
        assertEquals("if (isZero 2) true false", (ifThenElse _ (isZero _ two) _ True _ False).show(Glossary.standard))
    }

    @Test
    fun matchesUpToAlphaEquivalence() {
        assertEquals("succ", Glossary.standard(λ("m") { m -> λ("g") { g -> λ("y") { y -> g _ (m _ g _ y) } } }))
    }

    @Test
    fun namesChurchNumerals() {
        assertEquals("12", Glossary.standard(church(12)))
    }

    @Test
    fun firstEntryWinsWhenEncodingsCoincide() {
        // λa.λb.b is both false and 0
        assertEquals("false", Glossary.standard(zero))
        assertEquals("0", Glossary(emptyMap())(zero))
    }

    @Test
    fun numeralsCanBeDisabled() {
        assertNull(Glossary(emptyMap(), numerals = false)(two))
    }

    @Test
    fun unknownTermsAreNotNamed() {
        assertNull(Glossary.standard(Variable("x")))
        assertEquals("x 2", (Variable("x") _ two).show(Glossary.standard))
    }
}
