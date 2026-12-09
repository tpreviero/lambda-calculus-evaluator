package com.eltomato.lambda.terms

import com.eltomato.lambda.`_`
import com.eltomato.lambda.λ

/**
 * One "layer" of the factorial: given a function `f` to use for the recursive call, computes
 * `if n = 0 then 1 else n × f (n - 1)`.
 *
 * We would like to write the factorial directly:
 * ```
 * fact = λn. if (isZero n) 1 (mult n (fact (pred n)))
 * ```
 * but a λ-term cannot refer to itself: it has no name to call (in Kotlin too, `val fact` cannot be used
 * in its own initializer). So the recursive call is turned into a parameter `f`, and [Y] ties the knot.
 */
val factStep = λ("f") { f ->
    λ("n") { n ->
        ifThenElse _ (isZero _ n) _ one _ (multiply _ n _ (f _ (pred _ n)))
    }
}

/**
 * The factorial, `Y factStep`. Since `Y factStep` reduces to `factStep (Y factStep)`, the `f` that
 * `factStep` receives is the factorial itself.
 */
val fact = Y _ factStep
