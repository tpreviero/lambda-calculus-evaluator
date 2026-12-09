package com.eltomato.lambda

import com.eltomato.lambda.LambdaExpression.Abstraction
import com.eltomato.lambda.LambdaExpression.Variable
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class BuilderTest {

    @Test
    fun buildsAnAbstraction() {
        assertEquals(Abstraction("x", Variable("x")), λ("x") { x -> x })
    }

    @Test
    fun applicationIsLeftAssociative() {
        val (f, a, b) = listOf("f", "a", "b").map(::Variable)
        assertEquals((f _ a) _ b, f _ a _ b)
    }

    @Test
    fun rejectsAVariableCapturedByANestedBinderWithTheSameName() {
        assertFailsWith<IllegalArgumentException> {
            λ("x") { x -> λ("x") { _ -> x } }
        }
    }

    @Test
    fun allowsShadowingWhenTheOuterVariableIsNotUsedInside() {
        assertEquals(Abstraction("x", Abstraction("x", Variable("x"))), λ("x") { _ -> λ("x") { x -> x } })
    }

    @Test
    fun allowsReusingANameInSiblingScopes() {
        λ("f") { f -> λ("x") { x -> f _ (x _ x) } _ λ("x") { x -> f _ (x _ x) } }
    }

    @Test
    fun allowsEmbeddingClosedTermsThatReuseTheName() {
        val identity = λ("x") { x -> x }
        λ("x") { x -> identity _ x }
    }
}
