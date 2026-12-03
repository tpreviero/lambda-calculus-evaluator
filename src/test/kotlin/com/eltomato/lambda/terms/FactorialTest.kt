package com.eltomato.lambda.terms

import com.eltomato.lambda.`_`
import com.eltomato.lambda.rules.reduce
import kotlin.test.Test
import kotlin.test.assertEquals

class FactorialTest {

    @Test
    fun zeroFactorial() {
        val statement = fact _ zero
        assertEquals(one, reduce(statement))
    }

    @Test
    fun oneFactorial() {
        val statement = fact _ one
        assertEquals(one, reduce(statement))
    }

    @Test
    fun twoFactorial() {
        val statement = fact _ two
        assertEquals(two, reduce(statement))
    }

    @Test
    fun threeFactorial() {
        val statement = fact _ three
        assertEquals(six, reduce(statement))
    }

    @Test
    fun fourFactorial() {
        val statement = fact _ four
        assertEquals(reduce(multiply _ twelve _ two), reduce(statement))
    }
}