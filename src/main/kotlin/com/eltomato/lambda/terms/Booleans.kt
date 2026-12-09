package com.eltomato.lambda.terms

import com.eltomato.lambda.`_`
import com.eltomato.lambda.λ

val tru3 =
    λ("a") { a ->
        λ("b") { b ->
            a
        }
    }

val fals3 =
    λ("a") { a ->
        λ("b") { b ->
            b
        }
    }

/** Boolean negation: a boolean selects between its two arguments, so `not b = b false true`. */
val not = λ("b") { b ->
    b _ fals3 _ tru3
}

val eef =
    λ("c") { c ->
        λ("t") { t ->
            λ("o") { o ->
                c _ t _ o
            }
        }
    }