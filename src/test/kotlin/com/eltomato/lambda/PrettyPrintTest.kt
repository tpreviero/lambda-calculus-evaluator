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
}
