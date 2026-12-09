package com.eltomato.lambda.terms

import com.eltomato.lambda.LambdaExpression.Variable
import com.eltomato.lambda.`_`
import com.eltomato.lambda.rules.reduce
import kotlin.test.Test
import kotlin.test.assertEquals

class BooleansTest {

    @Test
    fun eefTrue() {
        val statement = eef _ tru3 _ Variable("first") _ Variable("second")
        assertEquals(Variable("first"), reduce(statement))
    }

    @Test
    fun eefFalse() {
        val statement = eef _ fals3 _ Variable("first") _ Variable("second")
        assertEquals(Variable("second"), reduce(statement))
    }

    @Test
    fun notTrueIsFalse() {
        assertEquals(fals3, reduce(not _ tru3))
    }

    @Test
    fun notFalseIsTrue() {
        assertEquals(tru3, reduce(not _ fals3))
    }

    @Test
    fun doubleNegation() {
        assertEquals(tru3, reduce(not _ (not _ tru3)))
    }
}
