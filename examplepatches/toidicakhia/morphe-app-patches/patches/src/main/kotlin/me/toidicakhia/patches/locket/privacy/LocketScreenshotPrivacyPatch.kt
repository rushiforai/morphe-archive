package me.toidicakhia.patches.locket.privacy

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.matchSingle
import me.toidicakhia.patches.locket.*
import me.toidicakhia.patches.locket.extra.locketExtraMenuPatch
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val SETTINGS = "Lme/toidicakhia/extension/locket/LocketSettings;"
private const val SCREENSHOT_PRIVACY =
    "Lme/toidicakhia/extension/locket/privacy/LocketScreenshotPrivacy;"

/**
 * Removes Locket's screenshot/recording restrictions while the Extra switch is
 * on. The main window flag is cleared on resume, and Sentry is stopped from
 * attaching screenshots to events. The 2.2.0 native build renders dialogs in
 * the activity window instead of React Native modal hosts, so there is no
 * separate modal secure-window helper to patch.
 */
@Suppress("unused")
val locketScreenshotPrivacyPatch = bytecodePatch(
    name = "Screenshot privacy",
    description = "Lets you screenshot and screen-record Locket. Clears FLAG_SECURE " +
        "and disables Sentry screenshot capture. Live switch.",
    default = true
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.PRIVACY)
    dependsOn(locketExtraMenuPatch)
    extendWith("extensions/extension.mpe")

    execute {
        LocketMainApplicationOnCreateFingerprint.matchSingle().method.apply {
            addInstruction(0, "invoke-static {p0}, $SETTINGS->init(Landroid/content/Context;)V")
            addInstruction(1, "invoke-static {}, $SETTINGS->markScreenshotPrivacyPatchApplied()V")
        }

        // Clear FLAG_SECURE whenever the activity comes back to the foreground.
        LocketMainActivityOnResumeFingerprint.matchSingle().method.apply {
            addInstruction(
                1,
                "invoke-static {p0}, $SCREENSHOT_PRIVACY->apply(Landroid/app/Activity;)V"
            )
        }

        // SentryAndroidOptions.setAttachScreenshot(boolean) becomes a no-op.
        // The field defaults to false, so Sentry never captures the UI.
        LocketSentryAttachScreenshotFingerprint.matchSingle().method.apply {
            removeInstructions(0, instructions.count())
            addInstructions(0, "return-void")
        }
    }
}
