package com.eltomato.lambda.terms

import com.eltomato.lambda.`_`
import com.eltomato.lambda.λ

/**
 * The fixed-point combinator `Y = λf.(λx.f (x x)) (λx.f (x x))`.
 *
 * For any `g`, `Y g` reduces to `g (Y g)`: it is a fixed point of `g`. This is how recursion is obtained
 * in a language with no names: `g` receives "itself" as its first argument (see [fact]).
 *
 * ```
 * Y g → (λx.g (x x)) (λx.g (x x))
 *     → g ((λx.g (x x)) (λx.g (x x)))      which is g applied to (the reduct of) Y g
 * ```
 *
 * This only works with a lazy strategy such as normal order, which reduces `g` before its argument.
 * Under call-by-value `x x` would be evaluated eagerly and loop forever; there one uses
 * `Z = λf.(λx.f (λv.x x v)) (λx.f (λv.x x v))` instead. On its own, `Y g` has no normal form.
 */
val Y = λ("f") { f ->
    λ("x") { x -> f _ (x _ x) } _ λ("x") { x -> f _ (x _ x) }
}
