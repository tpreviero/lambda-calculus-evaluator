package com.eltomato.lambda.terms

import com.eltomato.lambda.LambdaExpression.Variable
import com.eltomato.lambda.`_`
import com.eltomato.lambda.rules.normalize
import kotlin.test.Test
import kotlin.test.assertEquals

class PairsTest {

    @Test
    fun takeFirst() {
        val pair = pairOf _ Variable("first") _ Variable("second")
        assertEquals(Variable("first"), normalize(first _ pair))
    }

    @Test
    fun takeSecond() {
        val pair = pairOf _ Variable("first") _ Variable("second")
        assertEquals(Variable("second"), normalize(second _ pair))
    }
}