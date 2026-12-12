package me.toidicakhia.patches.locket.privacy

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.matchSingle
import me.toidicakhia.patches.locket.*
import me.toidicakhia.patches.locket.extra.locketExtraMenuPatch
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val SETTINGS = "Lme/toidicakhia/extension/locket/LocketSettings;"

/**
 * Silences streak reminders in 2.2.0 by publishing
 * `streak_config = {"a":false,"b":1}` into the native
 * feature-configuration snapshot (see `LocketRuntime`). The stock
 * default for field `a` is true (reminders on).
 */
@Suppress("unused")
val locketStreakSilencerPatch = bytecodePatch(
    name = "Streak & nudge silencer",
    description = "Silences daily streak reminder nudges. Off by default in Locket Extra.",
    default = true
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.PRIVACY)
    dependsOn(locketExtraMenuPatch)
    dependsOn(locketConfigConstantsPatch)
    extendWith("extensions/extension.mpe")

    execute {
        LocketMainApplicationOnCreateFingerprint.matchSingle().method.apply {
            addInstruction(1, "invoke-static {}, $SETTINGS->markStreakSilencerPatchApplied()V")
        }
    }
}
