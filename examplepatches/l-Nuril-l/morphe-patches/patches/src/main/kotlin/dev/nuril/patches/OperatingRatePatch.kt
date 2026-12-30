package dev.nuril.patches

import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.getInstructionOrNull
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.matchAllMethodIndicesForEach
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction

private const val OPERATING_RATE = "operating-rate"
private const val BROKEN_OPERATING_RATE = 1000L
private const val SAFE_OPERATING_RATE = 360

private val COMPATIBILITY_PC_REMOTE = Compatibility(
    name = "PC Remote",
    packageName = "com.monect.portable",
    apkFileType = ApkFileType.APK,
    appIconColor = 0x1565C0,
    targets = listOf(
        AppTarget(version = "9.1.4"),
        AppTarget(version = "9.1.5"),
        // Fingerprint does not depend on obfuscated class names, so newer versions
        // are expected to work, but each one still needs a check.
        AppTarget(version = null, isExperimental = true),
    ),
)

@Suppress("unused")
val fixOperatingRatePatch = patch(
    name = "Fix Remote Desktop codec crash",
    description = "Lowers the hardcoded MediaCodec operating-rate from 1000 to 360 fps. " +
        "Fixes Remote Desktop closing immediately with 'codec failed to configure: err -12' " +
        "on devices whose codec rejects operating-rate 1000 (e.g. Qualcomm msm_vidc on Android 15).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PC_REMOTE)

    execute {
        var patched = 0

        // Matches MediaFormat.setInteger(..., "operating-rate", 1000) in every method.
        string(OPERATING_RATE).matchAllMethodIndicesForEach { stringIndex ->
            val literalIndex = (stringIndex + 1..stringIndex + 3).firstOrNull { index ->
                (getInstructionOrNull(index) as? WideLiteralInstruction)
                    ?.wideLiteral == BROKEN_OPERATING_RATE
            } ?: return@matchAllMethodIndicesForEach

            val register = (getInstruction(literalIndex) as OneRegisterInstruction).registerA
            replaceInstruction(literalIndex, "const/16 v$register, $SAFE_OPERATING_RATE")
            patched++
        }

        if (patched == 0) {
            throw PatchException(
                "No hardcoded $OPERATING_RATE = $BROKEN_OPERATING_RATE found; the app may have changed"
            )
        }
    }
}
