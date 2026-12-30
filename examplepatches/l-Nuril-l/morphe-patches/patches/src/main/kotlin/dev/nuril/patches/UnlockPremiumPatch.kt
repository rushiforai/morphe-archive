package dev.nuril.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val PREMIUM_EXPIRATION_KEY = "premium_expiration_date"
private const val REWARD_PREMIUM_EXPIRATION_KEY = "reward_premium_expiration"

private val COMPATIBILITY_PC_REMOTE_PREMIUM = Compatibility(
    name = "PC Remote",
    packageName = "com.monect.portable",
    apkFileType = ApkFileType.APK,
    appIconColor = 0x1565C0,
    targets = listOf(
        AppTarget(version = "9.1.5"),
        // Fingerprint does not depend on obfuscated class names, so newer versions
        // are expected to work, but each one still needs a check.
        AppTarget(version = null, isExperimental = true),
    ),
)

@Suppress("unused")
val unlockPremiumPatch = bytecodePatch(
    name = "Unlock Premium",
    description = "Unlocks premium features and removes ads by making the premium expiration check always succeed.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PC_REMOTE_PREMIUM)

    execute {
        // The class holding premium state is the only one that reads both premium
        // expiration keys from SharedPreferences.
        val premiumClass = mutableClassDefByOrNull { classDef ->
            classDef.methods.any { it.containsString(PREMIUM_EXPIRATION_KEY) } &&
                classDef.methods.any { it.containsString(REWARD_PREMIUM_EXPIRATION_KEY) }
        } ?: throw PatchException("Premium state class not found; the app may have changed")

        // Premium is active when the stored expiration is in the future. The check
        // creates a Date and compares its time with the two stored timestamps.
        val premiumCheck = premiumClass.methods.singleOrNull { method ->
            method.returnType == "Z" &&
                method.parameterTypes.isEmpty() &&
                method.checksDateGetTime()
        } ?: throw PatchException("Premium expiration check not found; the app may have changed")

        premiumCheck.apply {
            removeInstructions(0, instructions.count())
            addInstructions(
                0,
                """
                const/4 v0, 0x1
                return v0
                """.trimIndent(),
            )
        }
    }
}

private fun Method.containsString(value: String): Boolean =
    implementation?.instructions?.any { instruction ->
        ((instruction as? ReferenceInstruction)?.reference as? StringReference)?.string == value
    } == true

private fun Method.checksDateGetTime(): Boolean =
    implementation?.instructions?.any { instruction ->
        val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
        reference?.definingClass == "Ljava/util/Date;" &&
            reference.name == "getTime" &&
            reference.returnType == "J"
    } == true
