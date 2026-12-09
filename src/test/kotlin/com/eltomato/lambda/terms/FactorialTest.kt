package com.eltomato.lambda.terms

import com.eltomato.lambda.`_`
import com.eltomato.lambda.rules.normalize
import kotlin.test.Test
import kotlin.test.assertEquals

class FactorialTest {

    @Test
    fun factorial() {
        listOf(0 to 1, 1 to 1, 2 to 2, 3 to 6, 4 to 24).forEach { (n, expected) ->
            assertEquals(expected, normalize(fact _ church(n)).toChurchInt(), "$n!")
        }
    }
}
