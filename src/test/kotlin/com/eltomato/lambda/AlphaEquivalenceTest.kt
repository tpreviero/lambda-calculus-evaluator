package com.eltomato.lambda

import com.eltomato.lambda.LambdaExpression.Variable
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class AlphaEquivalenceTest {

    @Test
    fun renamingABoundVariableKeepsTheTermEquivalent() {
        assertTrue(λ("x") { x -> x } alphaEquals λ("y") { y -> y })
    }

    @Test
    fun freeVariablesMustHaveTheSameName() {
        assertTrue(Variable("x") alphaEquals Variable("x"))
        assertFalse(Variable("x") alphaEquals Variable("y"))
        assertFalse(λ("x") { _ -> Variable("y") } alphaEquals λ("x") { _ -> Variable("z") })
    }

    @Test
    fun boundAndFreeVariablesAreNotConfused() {
        // λx.x binds x, λx.y leaves y free
        assertFalse(λ("x") { x -> x } alphaEquals λ("x") { _ -> Variable("y") })
        // λy.x (x free) vs λx.x (x bound)
        assertFalse(λ("y") { _ -> Variable("x") } alphaEquals λ("x") { x -> x })
    }

    @Test
    fun bindersAreMatchedByPosition() {
        val first = λ("a") { a -> λ("b") { b -> a } }
        val second = λ("a") { a -> λ("b") { b -> b } }
        assertFalse(first alphaEquals second)
        assertTrue(first alphaEquals λ("x") { x -> λ("y") { y -> x } })
    }

    @Test
    fun shadowedNamesReferToTheInnermostBinder() {
        val shadowed = LambdaExpression.Abstraction("x", LambdaExpression.Abstraction("x", Variable("x")))
        assertTrue(shadowed alphaEquals λ("a") { a -> λ("b") { b -> b } })
        assertFalse(shadowed alphaEquals λ("a") { a -> λ("b") { b -> a } })
    }

    @Test
    fun differentShapesAreNotEquivalent() {
        assertFalse(Variable("x") alphaEquals λ("x") { x -> x })
        assertFalse((Variable("x") _ Variable("y")) alphaEquals Variable("x"))
    }
}
