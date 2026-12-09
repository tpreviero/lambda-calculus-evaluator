package com.eltomato.lambda.terms

import com.eltomato.lambda.LambdaExpression.Variable
import com.eltomato.lambda.`_`
import com.eltomato.lambda.rules.normalize
import kotlin.test.Test
import kotlin.test.assertEquals

class BooleansTest {

    @Test
    fun ifTrueSelectsThen() {
        val statement = ifThenElse _ True _ Variable("then") _ Variable("else")
        assertEquals(Variable("then"), normalize(statement))
    }

    @Test
    fun ifFalseSelectsElse() {
        val statement = ifThenElse _ False _ Variable("then") _ Variable("else")
        assertEquals(Variable("else"), normalize(statement))
    }

    @Test
    fun notTrueIsFalse() {
        assertEquals(False, normalize(not _ True))
    }

    @Test
    fun notFalseIsTrue() {
        assertEquals(True, normalize(not _ False))
    }

    @Test
    fun doubleNegation() {
        assertEquals(True, normalize(not _ (not _ True)))
    }

    @Test
    fun toChurchBooleanDecodesBooleans() {
        assertEquals(true, True.toChurchBoolean())
        assertEquals(false, False.toChurchBoolean())
        assertEquals(null, Variable("x").toChurchBoolean())
    }
}
