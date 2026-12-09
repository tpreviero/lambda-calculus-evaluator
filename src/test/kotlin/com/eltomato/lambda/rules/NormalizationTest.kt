package com.eltomato.lambda.rules

import com.eltomato.lambda.LambdaExpression.Variable
import com.eltomato.lambda.`_`
import com.eltomato.lambda.terms.*
import com.eltomato.lambda.λ
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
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
        assertNull(step(church(6)))
    }

    @Test
    fun bigStepComputesFactorial() {
        assertEquals(6, normalize(fact _ three, Semantics.BIG_STEP).toChurchInt())
    }

    @Test
    fun bigStepAgreesWithSmallStep() {
        listOf(
            fact _ zero,
            fact _ church(4),
            pred _ church(4),
            multiply _ three _ church(4),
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

    private val omega = λ("x") { x -> x _ x } _ λ("x") { x -> x _ x }

    @Test
    fun termWithoutNormalFormHitsTheStepLimit() {
        Semantics.entries.forEach { semantics ->
            val error = assertFailsWith<NormalizationLimitExceeded> { normalize(omega, semantics, maxSteps = 100) }
            assertEquals(100, error.maxSteps)
        }
    }

    @Test
    fun fixedPointAloneHasNoNormalForm() {
        assertFailsWith<NormalizationLimitExceeded> { normalize(fact, maxSteps = 1_000) }
    }

    @Test
    fun stepLimitIsExact() {
        // (λy.y) ((λy.y) z) needs exactly two β-reductions
        val program = identity _ (identity _ Variable("z"))
        Semantics.entries.forEach { semantics ->
            assertEquals(Variable("z"), normalize(program, semantics, maxSteps = 2))
            assertFailsWith<NormalizationLimitExceeded> { normalize(program, semantics, maxSteps = 1) }
        }
    }
}
