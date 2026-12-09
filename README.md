# lambda-calculus-evaluator

A small, readable implementation of the untyped λ-calculus in Kotlin: terms, capture-avoiding substitution,
normal-order β-reduction, and the classic Church encodings (booleans, pairs, numbers, recursion with `Y`).

## Build and run

```sh
./mvnw test                     # run the tests
./mvnw compile exec:java -Dexec.mainClass=com.eltomato.lambda.evaluator.EvaluatorKt -Dexec.args="second (pair 1 2)"
```

The program traces every reduction step. Known terms are printed by name, and the redex about to be
contracted is marked with `[…]`:

```
   0  [second (pair 1 2)]
   1  [pair 1] 2 false
   2  [(λb.λpair.pair 1 b) 2] false
   3  [(λpair.pair 1 2) false]
   4  [false 1] 2
   5  [(λb.b) 2]
   6  2
```

Without arguments it traces `fact 2`. Any term in textbook notation works, e.g. `"(λx.x x) (λy.y)"` or
`"mult 2 (succ 3)"`. (The terminal must use UTF-8 for `λ` to show; `\` can be typed instead of `λ`.)

## Writing terms

There are two ways to write a term, and both build the same `LambdaExpression`:

```kotlin
// Textbook notation, parsed at run time. Free names can refer to known definitions.
val three = parse("λf.λx.f (f (f x))")
val program = parse("fact 3", Glossary.standard::get)

// A Kotlin DSL: λ("x") { x -> … } builds an abstraction, `_` is application.
val three = λ("f") { f -> λ("x") { x -> f _ (f _ (f _ x)) } }
val program = fact _ three
```

In the DSL, the Kotlin parameter (`x ->`) is the bound variable. The builder refuses
`λ("x") { x -> λ("x") { _ -> x } }`: in Kotlin that inner `x` means the outer one, but in the term built it
would mean the inner one.

## Reading order

| # | File | Concept |
|---|------|---------|
| 1 | `LambdaExpressions.kt` | The three kinds of term: `Variable`, `Abstraction` (`λx.M`), `Application` (`M N`), and the DSL |
| 2 | `Printer.kt`, `Parser.kt` | Textbook notation: application is left-associative, a λ body extends to the right |
| 3 | `AlphaEquivalence.kt` | `λx.x` and `λy.y` are the same function: comparing terms up to renaming of bound variables |
| 4 | `rules/BetaReduction.kt` | Capture-avoiding substitution `M[x := N]` and one β-step `(λx.M) N → M[x := N]` |
| 5 | `rules/Normalization.kt` | Repeating steps until no redex is left (normal form), in two equivalent styles |
| 6 | `terms/Booleans.kt` | `true` and `false` as functions that choose between two alternatives |
| 7 | `terms/Pairs.kt` | A pair as a function that hands both components to a selector |
| 8 | `terms/Numerals.kt` | The number n as "apply f n times"; arithmetic; the predecessor trick |
| 9 | `terms/YCombinator.kt`, `terms/Factorial.kt` | Recursion without names |
| 10 | `terms/Glossary.kt`, `evaluator/Evaluator.kt` | Naming known terms to make traces readable |

## Things worth knowing

- **Reduction strategy.** `step` always contracts the *leftmost, outermost* redex (normal order), including
  inside λ bodies. If a term has a normal form, normal order finds it. That is why `Y` works here.
- **Not every term has a normal form.** `(λx.x x) (λx.x x)` reduces to itself forever, and so does `fact`
  without an argument. `normalize` stops after `maxSteps` β-reductions and throws `NormalizationLimitExceeded`.
- **Encodings can coincide.** `false` and `0` are the same term (`λa.λb.b` = `λf.λx.x` up to renaming), so a
  trace may print `false` where you expect `0`. The first matching `Glossary` entry wins.
- **Comparing results.** Use `alphaEquals`, or decode with `toChurchInt()` / `toChurchBoolean()`. `==` also
  compares the names of bound variables, which substitution is free to change.
