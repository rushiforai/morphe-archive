package app.aqua.patches.locket

import app.aqua.patches.shared.Constants.COMPATIBILITY_LOCKET
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.matchSingle

private const val LOCKET_PRIVACY = "$LOCKET_EXT/privacy/LocketPrivacy;"

@Suppress("unused")
val locketHideAdsPatch = patch(
    name = "Hide Locket ads & telemetry",
    description = "Removes History ads and upsell clutter, and blocks Sentry screenshot/telemetry capture.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    dependsOn(locketSettingsCorePatch)
    extendWith("extensions/extension.mpe")

    execute {
        registerLocketSetting("adsPatchRegistered")

        // Block Sentry screenshot attachment when telemetry or screenshot privacy is enabled
        LocketSentryAttachScreenshotFingerprint.matchSingle().method.addInstructions(
            0,
            """
                invoke-static {p1}, $LOCKET_PRIVACY->effectiveAttachScreenshot(Z)Z
                move-result p1
            """.trimIndent(),
        )
    }
}
