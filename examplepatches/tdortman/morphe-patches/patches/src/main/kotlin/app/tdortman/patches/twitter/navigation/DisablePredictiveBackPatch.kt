package app.tdortman.patches.twitter.navigation

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.tdortman.patches.twitter.COMPATIBILITY_TWITTER

/**
 * Decompose's experimental DefaultStackAnimation BackCallback.onBackProgressed(BackEvent).
 * Returning early keeps the callback in its started state so the drag does not start an
 * interactive two-screen preview; releasing the gesture still commits a normal stack pop.
 */
internal object StackPredictiveBackProgressFingerprint : Fingerprint(
    definingClass = "Lcom/arkivanov/decompose/extensions/compose/experimental/stack/animation/",
    returnType = "V",
    parameters = listOf("Lcom/arkivanov/essenty/backhandler/"),
    filters = listOf(
        fieldAccess(name = "ENTER_BACK"),
        fieldAccess(name = "EXIT_FRONT"),
    ),
)

@Suppress("unused")
val disablePredictiveBackPatch = patch(
    name = "Disable predictive back gesture",
    description = "Skips the interactive predictive back drag preview for in-app navigation " +
        "and pops the screen cleanly when the gesture is released.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TWITTER)

    execute {
        StackPredictiveBackProgressFingerprint.method.returnEarly()
    }
}
