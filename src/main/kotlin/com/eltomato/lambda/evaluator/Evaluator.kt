package com.eltomato.lambda.evaluator

import com.eltomato.lambda.`_`
import com.eltomato.lambda.rules.`β-reduction`
import com.eltomato.lambda.terms.fact
import com.eltomato.lambda.terms.three

fun main() {

    val program = fact _ three

    println(program)
    generateSequence(program) { e -> `β-reduction`(e).takeIf { it != e } }.drop(1).forEach { println("= $it") }
}