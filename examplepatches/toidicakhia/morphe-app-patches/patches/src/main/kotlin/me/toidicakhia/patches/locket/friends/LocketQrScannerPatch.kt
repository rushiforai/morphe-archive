package me.toidicakhia.patches.locket.friends

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.matchSingle
import me.toidicakhia.patches.locket.*
import me.toidicakhia.patches.locket.extra.locketExtraMenuPatch
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val SETTINGS = "Lme/toidicakhia/extension/locket/LocketSettings;"

/**
 * Enables Locket's built-in QR scanner and profile QR share sheet. Both are
 * gated by the `android_qr_code_config` Remote Config JSON
 * (`profile_enabled` / `scanning_enabled`), which the Extra switch now
 * publishes into the native feature configuration. Applies after restart.
 */
@Suppress("unused")
val locketQrScannerPatch = bytecodePatch(
    name = "QR code scanner",
    description = "Enables Locket's built-in QR scanner and profile QR share sheet. " +
        "Scan a Locket invite QR from the camera to add that friend. Applies after restart.",
    default = true
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.FRIENDS)
    dependsOn(locketExtraMenuPatch)
    dependsOn(locketConfigConstantsPatch)
    extendWith("extensions/extension.mpe")

    execute {
        LocketMainApplicationOnCreateFingerprint.matchSingle().method.apply {
            addInstruction(0, "invoke-static {p0}, $SETTINGS->init(Landroid/content/Context;)V")
            addInstruction(1, "invoke-static {}, $SETTINGS->markQrScannerPatchApplied()V")
        }
    }
}
