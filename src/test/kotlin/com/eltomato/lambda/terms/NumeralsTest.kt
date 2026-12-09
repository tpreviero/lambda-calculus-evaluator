package com.eltomato.lambda.terms

import com.eltomato.lambda.`_`
import com.eltomato.lambda.rules.normalize
import kotlin.test.Test
import kotlin.test.assertEquals

class NumeralsTest {

    @Test
    fun succZero() {
        val result = succ _ zero
        assertEquals(one, normalize(result))
    }

    @Test
    fun succOne() {
        val result = succ _ one
        assertEquals(two, normalize(result))
    }

    @Test
    fun succTwo() {
        val result = succ _ two
        assertEquals(three, normalize(result))
    }

    @Test
    fun succThree() {
        val result = succ _ three
        assertEquals(four, normalize(result))
    }

    @Test
    fun succFour() {
        val result = succ _ four
        assertEquals(five, normalize(result))
    }

    @Test
    fun succFive() {
        val result = succ _ five
        assertEquals(six, normalize(result))
    }

    @Test
    fun zeroTimesOne() {
        val result = multiply _ zero _ one
        assertEquals(zero, normalize(result))
    }

    @Test
    fun oneTimeZero() {
        val result = multiply _ one _ zero
        assertEquals(zero, normalize(result))
    }

    @Test
    fun twoTimesOne() {
        val result = multiply _ two _ one
        assertEquals(two, normalize(result))
    }

    @Test
    fun threeTimesTwo() {
        val result = multiply _ three _ two
        assertEquals(six, normalize(result))
    }

    @Test
    fun twoTimesThree() {
        val result = multiply _ two _ three
        assertEquals(six, normalize(result))
    }

    @Test
    fun twoTimesSix() {
        val result = multiply _ two _ six
        assertEquals(twelve, normalize(result))
    }

    @Test
    fun threeTimesFour() {
        val result = multiply _ three _ four
        assertEquals(twelve, normalize(result))
    }

    @Test
    fun predOne() {
        val result = pred _ one
        assertEquals(zero, normalize(result))
    }

    @Test
    fun predZero() {
        val result = pred _ zero
        assertEquals(zero, normalize(result))
    }

    @Test
    fun predTwo() {
        val result = pred _ two
        assertEquals(one, normalize(result))
    }

    @Test
    fun predThree() {
        val result = pred _ three
        assertEquals(two, normalize(result))
    }

    @Test
    fun predFour() {
        val result = pred _ four
        assertEquals(three, normalize(result))
    }

    @Test
    fun isZero() {
        assertEquals(True, normalize(isZero _ zero))
        assertEquals(False, normalize(isZero _ one))
        assertEquals(False, normalize(isZero _ two))
        assertEquals(False, normalize(isZero _ four))
        assertEquals(False, normalize(isZero _ five))
        assertEquals(False, normalize(isZero _ six))
        assertEquals(False, normalize(isZero _ twelve))
    }
}