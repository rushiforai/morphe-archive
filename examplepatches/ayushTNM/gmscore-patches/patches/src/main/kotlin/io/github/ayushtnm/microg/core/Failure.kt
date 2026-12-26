package io.github.ayushtnm.microg.core

import app.morphe.patcher.patch.PatchException

private val FAILURE_TOKEN = Regex("[a-z][a-z0-9-]*")

/**
 * The exception every stage throws when a precondition fails.
 *
 * The message is the single ASCII line `MG1 stage=<stage> reason=<reason> expected=<n> observed=<n>`.
 * A failed single predicate reports 1/0, a wrong multiplicity reports the actual cardinality.
 * The message never holds values or paths of the input.
 */
internal fun failure(
    stage: String,
    reason: String,
    expected: Int,
    observed: Int,
): PatchException {
    require(stage.matches(FAILURE_TOKEN) && reason.matches(FAILURE_TOKEN)) { "Invalid failure stage or reason" }
    require(expected >= 0 && observed >= 0) { "Failure counts must not be negative" }
    return PatchException("MG1 stage=$stage reason=$reason expected=$expected observed=$observed")
}
