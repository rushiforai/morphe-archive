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
 * on. The main window flag is cleared on resume, React Native's modal helper
 * is prevented from applying FLAG_SECURE, and Sentry is stopped from attaching
 * screenshots to events.
 */
@Suppress("unused")
val locketScreenshotPrivacyPatch = bytecodePatch(
    name = "Screenshot privacy",
    description = "Lets you screenshot and screen-record Locket. Clears FLAG_SECURE, " +
        "skips React Native modal protection and disables Sentry screenshot capture. " +
        "Live switch.",
    default = true
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.PRIVACY)
    dependsOn(locketExtraMenuPatch)
    extendWith("extensions/extension.mpe")

    execute {
        LocketMainApplicationOnCreateFingerprint.matchSingle().method.apply {
            addInstruction(2, "invoke-static {p0}, $SETTINGS->init(Landroid/content/Context;)V")
            addInstruction(3, "invoke-static {}, $SETTINGS->markScreenshotPrivacyPatchApplied()V")
        }

        // Clear FLAG_SECURE whenever the activity comes back to the foreground.
        LocketMainActivityOnResumeFingerprint.matchSingle().method.apply {
            addInstruction(
                1,
                "invoke-static {p0}, $SCREENSHOT_PRIVACY->apply(Landroid/app/Activity;)V"
            )
        }

        // Stock: return (activity has FLAG_SECURE). The helper keeps that
        // behaviour when the switch is off and always returns false when on.
        LocketModalSecureWindowFingerprint.matchSingle().method.apply {
            removeInstructions(0, instructions.count())
            addInstructions(
                0,
                """
                    invoke-static {p1}, $SCREENSHOT_PRIVACY->shouldSecureModal(Landroid/app/Activity;)Z
                    move-result v0
                    return v0
                """.trimIndent()
            )
        }

        // SentryAndroidOptions.setAttachScreenshot(boolean) becomes a no-op.
        // The field defaults to false, so Sentry never captures the UI.
        LocketSentryAttachScreenshotFingerprint.matchSingle().method.apply {
            removeInstructions(0, instructions.count())
            addInstruction(0, "return-void")
        }
    }
}
