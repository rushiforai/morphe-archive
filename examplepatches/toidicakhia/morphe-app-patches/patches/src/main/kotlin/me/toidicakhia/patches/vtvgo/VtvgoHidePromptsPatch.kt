package me.toidicakhia.patches.vtvgo

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.matchSingle
import me.toidicakhia.patches.shared.Constants.VTVGO_COMPATIBILITY

private const val VIDEO_QUALITY_CONTROL_CLASS = "Lme/toidicakhia/extension/vtvgo/VideoQualityControl;"

/**
 * Starts the extension's prompt-dismissal heartbeat from
 * MainFlutterActivity.onResume (same anchor as the video-quality patch).
 * The extension watches Flutter semantics nodes and taps the dismiss
 * control of premium upgrade sheets and centred popup dialogs.
 */
@Suppress("unused")
val vtvgoHideUpgradePromptsPatch = bytecodePatch(
    name = "Hide upgrade prompts",
    description = "Automatically dismisses premium upgrade sheets, popup dialogs such as event popups, and error popovers. Server-side entitlements are unchanged.",
    default = true
) {
    compatibleWith(VTVGO_COMPATIBILITY)
    extendWith("extensions/extension.mpe")

    execute {
        MainFlutterActivityOnResumeFingerprint.matchSingle().method.addInstruction(
            1,
            "invoke-static {p0}, $VIDEO_QUALITY_CONTROL_CLASS->installDismissal(Landroid/app/Activity;)V",
        )
    }
}
