package com.eltomato.lambda.terms

import com.eltomato.lambda.LambdaExpression.Variable
import com.eltomato.lambda.`_`
import com.eltomato.lambda.rules.step
import kotlin.test.Test
import kotlin.test.assertEquals

class YCombinatorTest {

    @Test
    fun yProducesAFixedPoint() {
        val g = Variable("g")
        val selfApplication = step(Y _ g)!!          // (λx.g (x x)) (λx.g (x x))
        assertEquals(g _ selfApplication, step(selfApplication))
    }
}
