package me.toidicakhia.patches.locket.friends

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.matchSingle
import me.toidicakhia.patches.locket.*
import me.toidicakhia.patches.locket.extra.locketExtraMenuPatch
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val SETTINGS = "Lme/toidicakhia/extension/locket/LocketSettings;"

/**
 * Enables friends-of-friends suggestions ("add new friends") in the
 * friends list by publishing a valid `android_fof_config` JSON (sort
 * weights + caps) into the native feature-configuration snapshot.
 * Applies after restart.
 *
 * Migrated from the iOS 2.77.0 friend-suggestion updates to the
 * Android 2.4.1 config gate.
 */
@Suppress("unused")
val locketFofSuggestionsPatch = bytecodePatch(
    name = "Friends-of-friends suggestions",
    description = "Shows people your friends know in the friends list so you can add " +
        "new friends. Applies after restart.",
    default = true
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.FRIENDS)
    dependsOn(locketExtraMenuPatch)
    dependsOn(locketConfigConstantsPatch)
    extendWith("extensions/extension.mpe")

    execute {
        LocketMainApplicationOnCreateFingerprint.matchSingle().method.apply {
            addInstruction(1, "invoke-static {}, $SETTINGS->markFofSuggestionsPatchApplied()V")
        }
    }
}
