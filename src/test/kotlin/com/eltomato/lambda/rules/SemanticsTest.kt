package com.eltomato.lambda.rules

import com.eltomato.lambda.LambdaExpression.Variable
import com.eltomato.lambda.`_`
import com.eltomato.lambda.terms.*
import com.eltomato.lambda.λ
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class SemanticsTest {

    private val identity = λ("y") { y -> y }

    @Test
    fun smallStepContractsOnlyTheLeftmostOutermostRedex() {
        val program = identity _ (identity _ Variable("z"))
        assertEquals(identity _ Variable("z"), smallStep(program))
    }

    @Test
    fun smallStepOfNormalFormIsNull() {
        assertNull(smallStep(six))
    }

    @Test
    fun bigStepComputesFactorial() {
        assertEquals(six, bigStep(fact _ three))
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
        ).forEach { assertEquals(reduce(it), bigStep(it)) }
    }
}
