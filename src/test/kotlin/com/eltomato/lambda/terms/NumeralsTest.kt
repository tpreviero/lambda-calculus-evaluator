package com.eltomato.lambda.terms

import com.eltomato.lambda.`_`
import com.eltomato.lambda.rules.reduce
import kotlin.test.Test
import kotlin.test.assertEquals

class NumeralsTest {

    @Test
    fun succZero() {
        val result = succ _ zero
        assertEquals(one, reduce(result))
    }

    @Test
    fun succOne() {
        val result = succ _ one
        assertEquals(two, reduce(result))
    }

    @Test
    fun succTwo() {
        val result = succ _ two
        assertEquals(three, reduce(result))
    }

    @Test
    fun succThree() {
        val result = succ _ three
        assertEquals(four, reduce(result))
    }

    @Test
    fun succFour() {
        val result = succ _ four
        assertEquals(five, reduce(result))
    }

    @Test
    fun succFive() {
        val result = succ _ five
        assertEquals(six, reduce(result))
    }

    @Test
    fun zeroTimesOne() {
        val result = multiply _ zero _ one
        assertEquals(zero, reduce(result))
    }

    @Test
    fun oneTimeZero() {
        val result = multiply _ one _ zero
        assertEquals(zero, reduce(result))
    }

    @Test
    fun twoTimesOne() {
        val result = multiply _ two _ one
        assertEquals(two, reduce(result))
    }

    @Test
    fun threeTimesTwo() {
        val result = multiply _ three _ two
        assertEquals(six, reduce(result))
    }

    @Test
    fun twoTimesThree() {
        val result = multiply _ two _ three
        assertEquals(six, reduce(result))
    }

    @Test
    fun twoTimesSix() {
        val result = multiply _ two _ six
        assertEquals(twelve, reduce(result))
    }

    @Test
    fun threeTimesFour() {
        val result = multiply _ three _ four
        assertEquals(twelve, reduce(result))
    }

    @Test
    fun predOne() {
        val result = pred _ one
        assertEquals(zero, reduce(result))
    }

    @Test
    fun predZero() {
        val result = pred _ zero
        assertEquals(zero, reduce(result))
    }

    @Test
    fun predTwo() {
        val result = pred _ two
        assertEquals(one, reduce(result))
    }

    @Test
    fun predThree() {
        val result = pred _ three
        assertEquals(two, reduce(result))
    }

    @Test
    fun predFour() {
        val result = pred _ four
        assertEquals(three, reduce(result))
    }

    @Test
    fun isZero() {
        assertEquals(tru3, reduce(isZero _ zero))
        assertEquals(fals3, reduce(isZero _ one))
        assertEquals(fals3, reduce(isZero _ two))
        assertEquals(fals3, reduce(isZero _ four))
        assertEquals(fals3, reduce(isZero _ five))
        assertEquals(fals3, reduce(isZero _ six))
        assertEquals(fals3, reduce(isZero _ twelve))
    }
}