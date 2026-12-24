/*
 * Original work Copyright © 2026 hxreborn (GPL-3.0-only)
 * https://github.com/hxreborn/morphe-patches
 * Modified for DarkBytePatches structure.
 */
package app.darkbyte.patches.hinducalendar

import app.darkbyte.patches.shared.Constants.HINDUCALENDAR_COMPATIBILITY
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.patch
import app.darkbyte.patches.shared.misc.pairip.removePairipProtectionPatch
import app.darkbyte.patches.shared.misc.pairip.removePairipVirtualizationPatch
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private val hideAdsPatch = patch {
    dependsOn(
        removePairipVirtualizationPatch,
        removePairipProtectionPatch,
        restoreReminderReceiversPatch,
    )

    execute {
        val match = OnQueryPurchasesResponseFingerprint.match()
        val (_, _, isEmptyResult) = match.instructionMatches
        val register = isEmptyResult.getInstruction<OneRegisterInstruction>().registerA

        match.method.addInstruction(isEmptyResult.index + 1, "const/4 v$register, 0x0")
    }
}

private val disableTrackingPatch = patch {
    dependsOn(
        removePairipVirtualizationPatch,
        removePairipProtectionPatch,
        restoreReminderReceiversPatch,
    )
}

@Suppress("unused")
val disableAdsAndTrackersPatch = patch(
    name = "Disable ads and trackers",
    description = "Removes ads and restores reminder receivers for Hindu Calendar.",
    default = true,
) {
    compatibleWith(HINDUCALENDAR_COMPATIBILITY)
    dependsOn(
        hideAdsPatch,
        disableTrackingPatch,
        restoreReminderReceiversPatch,
    )
}