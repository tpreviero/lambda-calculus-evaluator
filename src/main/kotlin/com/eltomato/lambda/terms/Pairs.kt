package com.eltomato.lambda.terms

import com.eltomato.lambda.`_`
import com.eltomato.lambda.λ

val pairOf =
    λ("a") { a ->
        λ("b") { b ->
            λ("pair") { pair ->
                pair _ a _ b
            }
        }
    }

val first =
    λ("pair") { pair ->
        pair _ True
    }

val second =
    λ("pair") { pair ->
        pair _ False
    }