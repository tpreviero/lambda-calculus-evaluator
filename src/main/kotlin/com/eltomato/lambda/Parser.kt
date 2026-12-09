package com.eltomato.lambda

import com.eltomato.lambda.LambdaExpression.*

/** Thrown by [parse] when the source is not a well-formed term. [position] is the 0-based offset of the problem. */
class ParseException(message: String, val position: Int) : IllegalArgumentException("$message at position $position")

/**
 * Reads a term written in the usual textbook notation, e.g. `λf.λx.f (f x)` or `(λx.x) y`.
 *
 * Syntax:
 *  - `λ` or `\` introduces an abstraction; `λx y.M` is shorthand for `λx.λy.M`;
 *  - the body of a λ extends as far right as possible;
 *  - application is juxtaposition and is left-associative: `f a b` means `(f a) b`;
 *  - names are made of letters, digits, `_` and `'` (so `x'` is a valid name), separated by spaces.
 *
 * Every free name for which [definitions] returns a term is replaced by that term, so with a suitable
 * lookup `parse("succ 2")` builds the application of the successor to the numeral 2.
 * A name bound by an enclosing λ always refers to that λ, even if it has a definition.
 */
fun parse(source: String, definitions: (String) -> LambdaExpression? = { null }): LambdaExpression =
    Parser(source, definitions).parseAll()

private class Parser(private val source: String, private val definitions: (String) -> LambdaExpression?) {
    private var position = 0

    fun parseAll(): LambdaExpression {
        val term = term(emptySet())
        skipWhitespace()
        if (position < source.length) fail("Unexpected '${source[position]}'")
        return term
    }

    /** term := abstraction | application */
    private fun term(bound: Set<String>): LambdaExpression {
        skipWhitespace()
        return if (peekLambda()) abstraction(bound) else application(bound)
    }

    /** abstraction := ('λ' | '\') name+ '.' term */
    private fun abstraction(bound: Set<String>): LambdaExpression {
        position++ // λ or \
        val parameters = mutableListOf<String>()
        while (true) {
            skipWhitespace()
            if (peek() == '.') break
            parameters += name() ?: fail("Expected a parameter name or '.'")
        }
        if (parameters.isEmpty()) fail("Expected a parameter name")
        position++ // .
        val body = term(bound + parameters)
        return parameters.foldRight(body) { parameter, acc -> Abstraction(parameter, acc) }
    }

    /** application := atom+ [abstraction]   (a trailing λ takes the rest of the input as its body) */
    private fun application(bound: Set<String>): LambdaExpression {
        var result = atom(bound) ?: fail(if (position < source.length) "Unexpected '${source[position]}'" else "Unexpected end of input")
        while (true) {
            skipWhitespace()
            if (peekLambda()) return Application(result, abstraction(bound))
            val next = atom(bound) ?: return result
            result = Application(result, next)
        }
    }

    /** atom := name | '(' term ')', or null if neither starts here. */
    private fun atom(bound: Set<String>): LambdaExpression? {
        skipWhitespace()
        if (peek() == '(') {
            val open = position
            position++
            val inner = term(bound)
            skipWhitespace()
            if (peek() != ')') fail("Expected ')' to close the '(' at position $open")
            position++
            return inner
        }
        val name = name() ?: return null
        return if (name in bound) Variable(name) else definitions(name) ?: Variable(name)
    }

    private fun name(): String? {
        val start = position
        while (position < source.length && (source[position].isLetterOrDigit() || source[position] in "_'") && source[position] != 'λ')
            position++
        return if (position > start) source.substring(start, position) else null
    }

    private fun peek(): Char? = source.getOrNull(position)

    private fun peekLambda(): Boolean = peek() == 'λ' || peek() == '\\'

    private fun skipWhitespace() {
        while (position < source.length && source[position].isWhitespace()) position++
    }

    private fun fail(message: String): Nothing = throw ParseException(message, position)
}
