package cc.ktsystems.compatibility.azar

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.SupportedAbi
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.registersUsed
import app.morphe.patcher.util.smali.ExternalLabel

@Suppress("unused")
val builtInDisplayCompatibilityPatch = patch(
    name = "Fix built-in display mirroring detection",
    description = "Exclude the normal default display from Azar's presentation-display scan. " +
        "Fixes false recording/mirroring warnings on affected ROMs. " +
        "Other displays and recording checks remain unchanged. Supports Azar 7.16.0 (arm64, 3050).",
    default = true
) {
    compatibleWith(
        Compatibility(
            name = "Azar",
            packageName = "com.azarlive.android",
            apkFileType = ApkFileType.XAPK,
            appIconColor = 0x00D285,
            targets = listOf(
                AppTarget(
                    version = "7.16.0",
                    minSdk = 32,
                    versionCodes = mapOf(SupportedAbi.ARM64_V8A to 3050)
                )
            )
        )
    )

    execute {
        val fingerprint = MirroringDisplayScanFingerprint
        val method = fingerprint.method
        val matches = fingerprint.instructionMatches
        val displayRegister = matches[2].instruction.registersUsed[0]
        val scratchRegister = matches[3].instruction.registersUsed[0]

        // Reuse the existing flags scratch register and existing next-display branch.
        // Display.DEFAULT_DISPLAY is zero. Do not return false for the entire detector.
        method.addInstructions(
            matches[2].index,
            """
                invoke-virtual/range {v$displayRegister .. v$displayRegister}, Landroid/view/Display;->getDisplayId()I
                move-result v$scratchRegister
                if-eqz v$scratchRegister, :next_display
            """,
            ExternalLabel("next_display", matches[8])
        )
    }
}
