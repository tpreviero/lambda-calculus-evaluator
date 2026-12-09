package com.eltomato.lambda.terms

import com.eltomato.lambda.`_`
import com.eltomato.lambda.rules.normalize
import kotlin.test.Test
import kotlin.test.assertEquals

class FactorialTest {

    @Test
    fun zeroFactorial() {
        val statement = fact _ zero
        assertEquals(one, normalize(statement))
    }

    @Test
    fun oneFactorial() {
        val statement = fact _ one
        assertEquals(one, normalize(statement))
    }

    @Test
    fun twoFactorial() {
        val statement = fact _ two
        assertEquals(two, normalize(statement))
    }

    @Test
    fun threeFactorial() {
        val statement = fact _ three
        assertEquals(six, normalize(statement))
    }

    @Test
    fun fourFactorial() {
        val statement = fact _ four
        assertEquals(normalize(multiply _ twelve _ two), normalize(statement))
    }
}