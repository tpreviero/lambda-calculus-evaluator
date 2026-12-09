package com.eltomato.lambda.rules

import com.eltomato.lambda.LambdaExpression.Variable
import com.eltomato.lambda.`_`
import com.eltomato.lambda.terms.*
import com.eltomato.lambda.λ
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class NormalizationTest {

    private val identity = λ("y") { y -> y }

    @Test
    fun stepContractsOnlyTheLeftmostOutermostRedex() {
        val program = identity _ (identity _ Variable("z"))
        assertEquals(identity _ Variable("z"), step(program))
    }

    @Test
    fun stepOfNormalFormIsNull() {
        assertNull(step(six))
    }

    @Test
    fun bigStepComputesFactorial() {
        assertEquals(six, normalize(fact _ three, Semantics.BIG_STEP))
    }

    @Test
    fun bigStepAgreesWithSmallStep() {
        listOf(
            fact _ zero,
            fact _ four,
            pred _ four,
            multiply _ three _ four,
            isZero _ zero,
            second _ (pairOf _ Variable("a") _ Variable("b")),
        ).forEach { assertEquals(normalize(it, Semantics.SMALL_STEP), normalize(it, Semantics.BIG_STEP)) }
    }

    @Test
    fun substitutionReplacesFreeOccurrences() {
        val x = Variable("x")
        assertEquals(Variable("y") _ Variable("y"), (x _ x).substitute("x", Variable("y")))
    }

    @Test
    fun substitutionDoesNotEnterAShadowingBinder() {
        val term = λ("x") { x -> x }
        assertEquals(term, term.substitute("x", Variable("y")))
    }

    @Test
    fun substitutionRenamesBinderToAvoidCapture() {
        // (λy.x)[x := y] must be λy'.y, not λy.y
        val term = λ("y") { _ -> Variable("x") }
        assertEquals(λ("y'") { _ -> Variable("y") }, term.substitute("x", Variable("y")))
    }

    @Test
    fun freeVariablesExcludeBoundOnes() {
        val term = λ("x") { x -> x _ Variable("y") } _ Variable("z")
        assertEquals(setOf("y", "z"), term.freeVariables())
    }
}
