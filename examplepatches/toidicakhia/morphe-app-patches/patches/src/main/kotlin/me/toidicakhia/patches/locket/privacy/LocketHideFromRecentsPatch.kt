package me.toidicakhia.patches.locket.privacy

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.matchSingle
import me.toidicakhia.patches.locket.*
import me.toidicakhia.patches.locket.extra.locketExtraMenuPatch
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val SETTINGS = "Lme/toidicakhia/extension/locket/LocketSettings;"
private const val HIDE_FROM_RECENTS = "Lme/toidicakhia/extension/locket/privacy/LocketHideFromRecents;"

/**
 * Adds a Locket Extra → Privacy switch that excludes Locket from the
 * recents/overview screen. Applied in `MainActivity.onCreate` and again
 * live when the switch flips.
 */
@Suppress("unused")
val locketHideFromRecentsPatch = bytecodePatch(
    name = "Hide Locket in recents",
    description = "Adds a Privacy switch to hide Locket from the recents/overview screen.",
    default = true
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.PRIVACY)
    dependsOn(locketExtraMenuPatch)
    extendWith("extensions/extension.mpe")

    execute {
        LocketMainApplicationOnCreateFingerprint.matchSingle().method.apply {
            addInstruction(1, "invoke-static {}, $SETTINGS->markHideFromRecentsPatchApplied()V")
        }
        LocketMainActivityOnCreateFingerprint.matchSingle().method.apply {
            addInstruction(1, "invoke-static {p0}, $HIDE_FROM_RECENTS->apply(Landroid/app/Activity;)V")
        }
    }
}
