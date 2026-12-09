package com.eltomato.lambda.rules

import com.eltomato.lambda.LambdaExpression
import com.eltomato.lambda.LambdaExpression.*
import com.eltomato.lambda.`_`
import com.eltomato.lambda.terms.*
import com.eltomato.lambda.λ
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertSame

class TraceTest {

    private val identity = λ("y") { y -> y }

    @Test
    fun redexOfNormalFormIsNull() {
        assertNull(redex(church(3)))
        assertNull(redex(Variable("x") _ Variable("y")))
    }

    @Test
    fun redexIsTheLeftmostOutermostOne() {
        val outer = identity _ (identity _ Variable("z"))
        assertSame(outer, redex(outer))
        val inner = identity _ Variable("z")
        val term = Variable("x") _ inner
        assertSame(inner, redex(term))
    }

    @Test
    fun redexIsWhatStepContracts() {
        trace(fact _ two).zipWithNext().forEach { (term, next) ->
            val redex = redex(term)!!
            val contractum = (redex.function as Abstraction).let { it.body.substitute(it.parameter, redex.argument) }
            assertEquals(next, replace(term, redex, contractum))
        }
    }

    @Test
    fun traceStartsWithTheTermAndEndsInNormalForm() {
        val program = identity _ (identity _ Variable("z"))
        assertEquals(listOf(program, identity _ Variable("z"), Variable("z")), trace(program).toList())
    }

    @Test
    fun traceOfFactorialEndsWithTheResult() {
        assertEquals(2, trace(fact _ two).last().toChurchInt())
    }

    private fun replace(term: LambdaExpression, target: LambdaExpression, with: LambdaExpression): LambdaExpression = when {
        term === target -> with
        term is Abstraction -> Abstraction(term.parameter, replace(term.body, target, with))
        term is Application -> Application(replace(term.function, target, with), replace(term.argument, target, with))
        else -> term
    }
}
