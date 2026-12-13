package app.rimixyz.patches.thenotch

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.rimixyz.patches.shared.Constants.COMPATIBILITY_THENOTCH
import app.rimixyz.patches.shared.verifyTarget

private val PRO_AND_BALL = """
    const/4 p1, 0x2
    sget-object p2, Loz;->j:Loz;
""".trimIndent()

/**
 * Grants the local Pro entitlement without a purchase.
 *
 * The app resolves its entitlement from Play purchases and a seven-day SharedPreferences cache,
 * then passes it through a single arbiter that can force a Pro entitlement via an override enum.
 * Overwriting the override argument makes the app build the Pro entitlement itself, so no receipt,
 * token, or server response is fabricated and the real billing and restore flows stay intact.
 *
 * The history screen also derives its own isPro flag from the same tier. Neutralizing that branch
 * keeps the feature unlocked even if the arbiter is changed in a future build.
 */
@Suppress("unused")
val unlockProInTheNotchPatch = patch(
    name = "Unlock Pro",
    description = "Unlocks Pro features locally, including the locked history view and notification ball, without a purchase.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_THENOTCH)

    execute {
        verifyTarget(COMPATIBILITY_THENOTCH)

        // The override enum has no named PRO field, so replace its ordinal with PRO after the read.
        // The ball argument is forced to INCLUDED so the notification ball needs no separate
        // purchase. The original arbiter then builds and publishes the result to all consumers.
        EntitlementArbiterFingerprint.let { match ->
            val ordinalResult = match.instructionMatches[1]
            match.method.addInstructions(ordinalResult.index + 1, PRO_AND_BALL)
        }

        // The history screen keeps its own copy of the check; leave its isPro flag set to true.
        HistoryLockFingerprint.let { match ->
            val branch = match.instructionMatches.last()
            match.method.replaceInstruction(branch.index, "nop")
        }
    }
}
