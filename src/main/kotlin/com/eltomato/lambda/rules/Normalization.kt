package com.eltomato.lambda.rules

import com.eltomato.lambda.LambdaExpression
import com.eltomato.lambda.LambdaExpression.*

/**
 * Two ways of computing the same normal-order β-normal form:
 *  - [SMALL_STEP] repeatedly applies the one-step relation [step] until no redex is left;
 *  - [BIG_STEP] works recursively on the term: an application first evaluates its function part to
 *    weak head normal form, contracts the redex if one appears, and otherwise normalizes both parts.
 */
enum class Semantics { SMALL_STEP, BIG_STEP }

/**
 * The default maximum number of β-reductions [normalize] performs before giving up.
 * For scale: `fact 3` needs about 1,600 small steps and `fact 4` about 10,700.
 */
const val DEFAULT_MAX_STEPS = 100_000

/** Thrown when a term is still not in normal form after the allowed number of β-reductions. */
class NormalizationLimitExceeded(val maxSteps: Int) :
    RuntimeException("No normal form reached after $maxSteps β-reductions: the term may have no normal form (e.g. Ω or Y f)")

/**
 * Reduces [expression] to its β-normal form, performing at most [maxSteps] β-reductions.
 *
 * Not every term has a normal form: `Ω = (λx.x x) (λx.x x)` reduces to itself forever, and so does `Y f`
 * on its own. Instead of looping forever, this throws [NormalizationLimitExceeded] once [maxSteps] is reached.
 */
fun normalize(
    expression: LambdaExpression,
    semantics: Semantics = Semantics.SMALL_STEP,
    maxSteps: Int = DEFAULT_MAX_STEPS,
): LambdaExpression {
    val budget = StepBudget(maxSteps)
    return when (semantics) {
        Semantics.SMALL_STEP -> smallStep(expression, budget)
        Semantics.BIG_STEP -> bigStep(expression, budget)
    }
}

private class StepBudget(private val maxSteps: Int) {
    private var used = 0

    fun spend() {
        if (++used > maxSteps) throw NormalizationLimitExceeded(maxSteps)
    }
}

private tailrec fun smallStep(expression: LambdaExpression, budget: StepBudget): LambdaExpression {
    val next = step(expression) ?: return expression
    budget.spend()
    return smallStep(next, budget)
}

private fun bigStep(expression: LambdaExpression, budget: StepBudget): LambdaExpression = when (expression) {
    is Variable -> expression
    is Abstraction -> Abstraction(expression.parameter, bigStep(expression.body, budget))
    is Application -> {
        val function = weakHeadNormalForm(expression.function, budget)
        if (function is Abstraction) {
            budget.spend()
            bigStep(function.body.substitute(function.parameter, expression.argument), budget)
        } else
            Application(bigStep(function, budget), bigStep(expression.argument, budget))
    }
}

/**
 * Reduces only the head of the term, until it is either a λ or an application whose head is a variable.
 * It never reduces inside λ bodies or arguments.
 */
private fun weakHeadNormalForm(expression: LambdaExpression, budget: StepBudget): LambdaExpression {
    if (expression !is Application) return expression
    val function = weakHeadNormalForm(expression.function, budget)
    return if (function is Abstraction) {
        budget.spend()
        weakHeadNormalForm(function.body.substitute(function.parameter, expression.argument), budget)
    } else
        Application(function, expression.argument)
}
