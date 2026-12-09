package com.eltomato.lambda

import com.eltomato.lambda.LambdaExpression.*
import com.eltomato.lambda.rules.normalize
import com.eltomato.lambda.terms.*
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class ParserTest {

    private val x = Variable("x")
    private val y = Variable("y")
    private val z = Variable("z")

    @Test
    fun variable() {
        assertEquals(x, parse("x"))
        assertEquals(Variable("x'"), parse("x'"))
        assertEquals(Variable("pair_2"), parse("pair_2"))
    }

    @Test
    fun abstraction() {
        assertEquals(Abstraction("x", x), parse("λx.x"))
        assertEquals(Abstraction("x", x), parse("\\x.x"))
    }

    @Test
    fun severalParametersAreNestedAbstractions() {
        assertEquals(parse("λx.λy.x"), parse("λx y.x"))
    }

    @Test
    fun applicationIsLeftAssociative() {
        assertEquals((x _ y) _ z, parse("x y z"))
        assertEquals(x _ (y _ z), parse("x (y z)"))
    }

    @Test
    fun abstractionBodyExtendsToTheRight() {
        assertEquals(Abstraction("x", x _ y), parse("λx.x y"))
        assertEquals(Abstraction("x", x) _ y, parse("(λx.x) y"))
    }

    @Test
    fun trailingAbstractionIsAnArgument() {
        assertEquals(x _ Abstraction("y", y _ z), parse("x λy.y z"))
    }

    @Test
    fun whitespaceIsIgnored() {
        assertEquals(parse("(λx.x) y"), parse("  ( λ x . x )   y  "))
    }

    @Test
    fun parsesTheSameTermsAsTheBuilder() {
        assertEquals(three, parse("λf.λx.f (f (f x))"))
        assertEquals(succ, parse("λn.λf.λx.f (n f x)"))
        assertEquals(Y, parse("λf.(λx.f (x x)) (λx.f (x x))"))
    }

    @Test
    fun printingThenParsingGivesBackTheSameTerm() {
        listOf(three, succ, pred, Y, fact, isZero, ifThenElse, x _ (λ("y") { it } _ z)).forEach {
            assertEquals(it, parse(it.toString()))
        }
    }

    @Test
    fun freeNamesAreResolvedWithDefinitions() {
        val result = parse("fact 3", Glossary.standard::get)
        assertEquals(fact _ church(3), result)
        assertEquals(6, normalize(result).toChurchInt())
    }

    @Test
    fun boundNamesShadowDefinitions() {
        assertEquals(Abstraction("succ", Variable("succ")), parse("λsucc.succ", Glossary.standard::get))
    }

    @Test
    fun malformedInputIsRejectedWithAPosition() {
        mapOf(
            "" to 0,
            "(x" to 2,
            "x)" to 1,
            "λ.x" to 1,
            "λx" to 2,
            "λx." to 3,
            "x . y" to 2,
        ).forEach { (source, position) ->
            val error = assertFailsWith<ParseException>(source) { parse(source) }
            assertEquals(position, error.position, "position for \"$source\": ${error.message}")
        }
    }
}
