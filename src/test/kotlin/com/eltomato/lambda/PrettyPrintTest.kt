package com.eltomato.lambda

import com.eltomato.lambda.LambdaExpression.Variable
import com.eltomato.lambda.terms.three
import kotlin.test.Test
import kotlin.test.assertEquals

class PrettyPrintTest {

    private val x = Variable("x")
    private val y = Variable("y")
    private val z = Variable("z")

    @Test
    fun variable() {
        assertEquals("x", x.toString())
    }

    @Test
    fun abstractionBodyExtendsToTheRight() {
        assertEquals("λx.x y", λ("x") { x -> x _ y }.toString())
    }

    @Test
    fun appliedAbstractionIsParenthesised() {
        assertEquals("(λx.x) y", (λ("x") { x -> x } _ y).toString())
    }

    @Test
    fun applicationIsLeftAssociative() {
        assertEquals("x y z", (x _ y _ z).toString())
    }

    @Test
    fun nestedApplicationArgumentIsParenthesised() {
        assertEquals("x (y z)", (x _ (y _ z)).toString())
    }

    @Test
    fun abstractionArgumentIsParenthesised() {
        assertEquals("x (λy.y)", (x _ λ("y") { y -> y }).toString())
    }

    @Test
    fun churchNumeral() {
        assertEquals("λf.λx.f (f (f x))", three.toString())
    }

    @Test
    fun namedSubtermsArePrintedByName() {
        val identity = λ("a") { a -> a }
        val names: (LambdaExpression) -> String? = { if (it == identity) "I" else null }
        assertEquals("I (x I)", (identity _ (x _ identity)).show(names))
    }

    @Test
    fun namedAbstractionIsNotParenthesisedWhenApplied() {
        val identity = λ("a") { a -> a }
        assertEquals("I x", (identity _ x).show({ if (it == identity) "I" else null }))
    }

    @Test
    fun highlightedSubtermIsBracketed() {
        val redex = λ("a") { a -> a } _ y
        assertEquals("x [(λa.a) y]", (x _ redex).show(highlight = redex))
    }

    @Test
    fun highlightIsByIdentityNotEquality() {
        val term = Variable("x") _ Variable("x")
        val equalButDifferent = Variable("x")
        assertEquals("x x", term.show(highlight = equalButDifferent))
        assertEquals("[x] x", term.show(highlight = term.function))
    }

    @Test
    fun highlightedNamedSubtermKeepsItsName() {
        val identity = λ("a") { a -> a }
        assertEquals("[I] x", (identity _ x).show({ if (it == identity) "I" else null }, highlight = identity))
    }
}
