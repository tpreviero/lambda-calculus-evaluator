package com.eltomato.lambda.evaluator

import com.eltomato.lambda.`_`
import com.eltomato.lambda.rules.redex
import com.eltomato.lambda.rules.trace
import com.eltomato.lambda.show
import com.eltomato.lambda.terms.Glossary
import com.eltomato.lambda.terms.fact
import com.eltomato.lambda.terms.two

/**
 * Prints every normal-order reduction step of `fact 2`.
 * Known terms are printed by name and the redex contracted at each step is marked with `[…]`.
 */
fun main() {
    val program = fact _ two

    trace(program).forEachIndexed { index, term ->
        println("%4d  %s".format(index, term.show(Glossary.standard, highlight = redex(term))))
    }
}
