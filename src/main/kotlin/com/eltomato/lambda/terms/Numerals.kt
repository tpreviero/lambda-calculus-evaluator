package com.eltomato.lambda.terms

import com.eltomato.lambda.LambdaExpression
import com.eltomato.lambda.LambdaExpression.*
import com.eltomato.lambda.`_`
import com.eltomato.lambda.λ

/**
 * The Church numeral for [n]: `λf.λx.f (f (… (f x)))`, with `f` applied [n] times.
 * A number is represented by what it does: "apply a function n times".
 */
fun church(n: Int): LambdaExpression {
    require(n >= 0) { "Church numerals encode natural numbers, got $n" }
    return λ("f") { f ->
        λ("x") { x ->
            (1..n).fold(x as LambdaExpression) { body, _ -> f _ body }
        }
    }
}

/**
 * Reads a Church numeral back as an [Int], or returns `null` if this term is not (syntactically) of the form
 * `λf.λx.f (f (… x))`. Normalize the term first: `normalize(fact _ three).toChurchInt()`.
 */
fun LambdaExpression.toChurchInt(): Int? {
    if (this !is Abstraction) return null
    val inner = body as? Abstraction ?: return null
    val f = parameter
    val x = inner.parameter
    var current = inner.body
    var count = 0
    while (current is Application && f != x) {
        val function = current.function
        if (function !is Variable || function.name != f) return null
        current = current.argument
        count++
    }
    return if (current is Variable && current.name == x) count else null
}

val zero =
        λ("f") { f ->
            λ("x") { x ->
                x
            }
        }

val one =
        λ("f") { f ->
            λ("x") { x ->
                f _ x
            }
        }

val two =
        λ("f") { f ->
            λ("x") { x ->
                f _ (f _ x)
            }
        }

val three =
        λ("f") { f ->
            λ("x") { x ->
                f _ (f _ (f _ x))
            }
        }

/** `succ n` applies `f` one more time than `n` does. */
val succ = λ("n") { n ->
    λ("f") { f ->
        λ("x") { x ->
            f _ (n _ f _ x)
        }
    }
}

val multiply =
        λ("a") { a ->
            λ("b") { b ->
                a _ (b _ succ) _ zero
            }
        }

val pow = λ("a") { a ->
    λ("b") { b ->
        λ("f") { f ->
            λ("x") { x ->
                b _ a _ f _ x
            }
        }
    }
}

/**
 * `isZero n = n (λx.false) true`: the numeral n applies "always false" n times to `true`,
 * so the result stays `true` only when n is zero.
 */
val isZero = λ("n") { n ->
    n _ λ("x") { x -> False } _ True
}

private val pairStep =
        λ("pair") { pair ->
            pairOf _ (second _ pair) _ (succ _ (second _ pair))
        }

val pred =
        λ("n") { n ->
            first _ (n _ pairStep _ (pairOf _ zero _ zero))
        }
