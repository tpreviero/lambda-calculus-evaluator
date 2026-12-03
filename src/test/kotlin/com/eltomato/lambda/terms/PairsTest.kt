package com.eltomato.lambda.terms

import com.eltomato.lambda.LambdaExpression.Variable
import com.eltomato.lambda.`_`
import com.eltomato.lambda.rules.reduce
import kotlin.test.Test
import kotlin.test.assertEquals

class PairsTest {

    @Test
    fun takeFirst() {
        val pair = pairOf _ Variable("first") _ Variable("second")
        val first = first _ pair
        assertEquals(Variable("first"), reduce(first))
    }

    @Test
    fun takeSecond() {
        val pair = pairOf _ Variable("first") _ Variable("second")
        val second = second _ pair
        assertEquals(Variable("second"), reduce(second))
    }
}