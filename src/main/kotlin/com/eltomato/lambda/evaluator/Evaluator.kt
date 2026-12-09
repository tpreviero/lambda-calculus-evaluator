package com.eltomato.lambda.evaluator

import com.eltomato.lambda.parse
import com.eltomato.lambda.rules.redex
import com.eltomato.lambda.rules.trace
import com.eltomato.lambda.show
import com.eltomato.lambda.terms.Glossary

/**
 * Prints every normal-order reduction step of the program given as arguments (default: `fact 2`),
 * written in textbook notation; the names in [Glossary.standard] and numbers can be used, e.g.
 * `mult 2 (succ 3)` or `(λx.x x) (λy.y)`.
 *
 * Known terms are printed by name and the redex contracted at each step is marked with `[…]`.
 */
fun main(args: Array<String>) {
    val source = args.joinToString(" ").ifBlank { "fact 2" }
    val program = parse(source, Glossary.standard::get)

    trace(program).forEachIndexed { index, term ->
        println("%4d  %s".format(index, term.show(Glossary.standard, highlight = redex(term))))
    }
}
