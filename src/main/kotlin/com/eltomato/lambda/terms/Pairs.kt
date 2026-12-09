package com.eltomato.lambda.terms

import com.eltomato.lambda.`_`
import com.eltomato.lambda.λ

/**
 * `pair a b = λp.p a b`: a pair is a function that hands both of its components to whoever asks.
 * The "asker" is a selector: [True] picks the first component, [False] the second.
 */
val pairOf =
    λ("a") { a ->
        λ("b") { b ->
            λ("pair") { pair ->
                pair _ a _ b
            }
        }
    }

/** `first p = p true`. */
val first =
    λ("pair") { pair ->
        pair _ True
    }

/** `second p = p false`. */
val second =
    λ("pair") { pair ->
        pair _ False
    }
