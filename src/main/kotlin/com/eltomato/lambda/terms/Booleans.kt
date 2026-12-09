package com.eltomato.lambda.terms

import com.eltomato.lambda.LambdaExpression
import com.eltomato.lambda.`_`
import com.eltomato.lambda.alphaEquals
import com.eltomato.lambda.λ

/** Church boolean `true`: of two alternatives, selects the first. */
val True =
    λ("a") { a ->
        λ("b") { b ->
            a
        }
    }

/** Church boolean `false`: of two alternatives, selects the second. */
val False =
    λ("a") { a ->
        λ("b") { b ->
            b
        }
    }

/** Boolean negation: a boolean selects between its two arguments, so `not b = b false true`. */
val not = λ("b") { b ->
    b _ False _ True
}

/** `if condition then t else e`: since booleans already select, this just applies the condition to both branches. */
val ifThenElse =
    λ("condition") { condition ->
        λ("then") { then ->
            λ("else") { otherwise ->
                condition _ then _ otherwise
            }
        }
    }

/** Reads a Church boolean back as a [Boolean], or returns `null` if this term is neither [True] nor [False]. */
fun LambdaExpression.toChurchBoolean(): Boolean? = when {
    this alphaEquals True -> true
    this alphaEquals False -> false
    else -> null
}
