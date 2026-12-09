package com.eltomato.lambda.terms

import com.eltomato.lambda.LambdaExpression.Variable
import com.eltomato.lambda.`_`
import com.eltomato.lambda.alphaEquals
import com.eltomato.lambda.rules.normalize
import com.eltomato.lambda.λ
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class NumeralsTest {

    private val range = 0..6

    @Test
    fun churchEncodesTheHandWrittenNumerals() {
        listOf(zero, one, two, three).forEachIndexed { n, numeral -> assertTrue(church(n) alphaEquals numeral) }
    }

    @Test
    fun churchRejectsNegativeNumbers() {
        kotlin.test.assertFailsWith<IllegalArgumentException> { church(-1) }
    }

    @Test
    fun toChurchIntDecodesNumerals() {
        range.forEach { assertEquals(it, church(it).toChurchInt()) }
    }

    @Test
    fun toChurchIntDoesNotDependOnVariableNames() {
        assertEquals(2, λ("g") { g -> λ("y") { y -> g _ (g _ y) } }.toChurchInt())
    }

    @Test
    fun toChurchIntRejectsNonNumerals() {
        assertNull(Variable("x").toChurchInt())
        assertNull(λ("f") { f -> λ("x") { x -> x _ f } }.toChurchInt())
        assertNull(λ("f") { f -> λ("x") { x -> f } }.toChurchInt())
        assertNull(λ("f") { f -> f }.toChurchInt())
    }

    @Test
    fun succ() {
        range.forEach { assertEquals(it + 1, normalize(succ _ church(it)).toChurchInt()) }
    }

    @Test
    fun succWithDifferentVariableNamesIsStillCorrect() {
        val renamedSucc = λ("m") { m -> λ("g") { g -> λ("y") { y -> g _ (m _ g _ y) } } }
        assertTrue(normalize(renamedSucc _ zero) alphaEquals one)
    }

    @Test
    fun multiply() {
        for (a in range) for (b in range)
            assertEquals(a * b, normalize(multiply _ church(a) _ church(b)).toChurchInt(), "$a * $b")
    }

    @Test
    fun pow() {
        for (a in 0..3) for (b in 0..3) {
            val expected = Math.pow(a.toDouble(), b.toDouble()).toInt()
            assertEquals(expected, normalize(pow _ church(a) _ church(b)).toChurchInt(), "$a ^ $b")
        }
    }

    @Test
    fun predIsTruncatedAtZero() {
        range.forEach { assertEquals(maxOf(it - 1, 0), normalize(pred _ church(it)).toChurchInt()) }
    }

    @Test
    fun isZero() {
        range.forEach { assertEquals(it == 0, normalize(isZero _ church(it)).toChurchBoolean()) }
    }
}
