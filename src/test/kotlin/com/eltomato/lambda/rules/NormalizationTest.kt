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
    fun betaReductionContractsOnlyTheLeftmostOutermostRedex() {
        val program = identity _ (identity _ Variable("z"))
        assertEquals(identity _ Variable("z"), `β-reduction`(program))
    }

    @Test
    fun betaReductionOfNormalFormIsNull() {
        assertNull(`β-reduction`(six))
    }

    @Test
    fun bigStepComputesFactorial() {
        assertEquals(six, reduce(fact _ three, Semantics.BIG_STEP))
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
        ).forEach { assertEquals(reduce(it, Semantics.SMALL_STEP), reduce(it, Semantics.BIG_STEP)) }
    }
}
