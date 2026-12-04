package ajstrick81.morphe.patches.bbciplayer.compatibility

import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.FormFactor
import app.morphe.patcher.patch.SupportedAbi
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction31c
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference

@Suppress("unused")
val bbcIPlayerShieldCompatibilityPatch = bytecodePatch(
    name = "Make iPlayer SHIELD 1.8.0 work on more TVs",
    description = "Experimental compatibility patch for NVIDIA SHIELD 1.8.0 (build 137). " +
        "Checks for Android TV at startup. Requires Android 10 or later and 32-bit ARM app support.",
    default = false,
) {
    compatibleWith(
        Compatibility(
            name = "BBC iPlayer (NVIDIA SHIELD TV)",
            packageName = "com.nvidia.bbciplayer",
            targets = listOf(
                AppTarget(
                    "nvidia 1.8.0",
                    mapOf(SupportedAbi.ARMEABI_V7A to 137),
                    minSdk = 29,
                    description = "NVIDIA SHIELD build for devices with 32-bit ARM app support.",
                ),
            ),
            formFactor = FormFactor.TV,
        ),
    )

    execute {
        val activity = mutableClassDefBy("Lexternal/androidtv/psbwrapper/MainActivity;")
        val onCreate = activity.methods.single {
            it.name == "onCreate" && it.parameterTypes == listOf("Landroid/os/Bundle;") && it.returnType == "V"
        }
        val body = checkNotNull(onCreate.implementation)
        val featureCheck = body.instructions.indices.singleOrNull { index ->
            val constant = body.instructions[index]
            val feature = (constant as? ReferenceInstruction)?.reference as? StringReference
            val featureRegister = (constant as? OneRegisterInstruction)?.registerA
            val invoke = body.instructions.getOrNull(index + 1)
            val method = (invoke as? ReferenceInstruction)?.reference as? MethodReference
            val registers = invoke as? FiveRegisterInstruction
            feature?.string == "com.nvidia.feature.shield" &&
                featureRegister != null &&
                invoke?.opcode == Opcode.INVOKE_VIRTUAL &&
                method?.definingClass == "Landroid/content/pm/PackageManager;" &&
                method.name == "hasSystemFeature" &&
                method.parameterTypes == listOf("Ljava/lang/String;") &&
                method.returnType == "Z" &&
                registers?.registerCount == 2 &&
                registers.registerD == featureRegister
        }
        checkNotNull(featureCheck) { "The iPlayer SHIELD 1.8.0 startup feature check did not match" }

        val register = (body.instructions[featureCheck] as OneRegisterInstruction).registerA
        body.replaceInstruction(
            featureCheck,
            BuilderInstruction31c(
                Opcode.CONST_STRING_JUMBO,
                register,
                ImmutableStringReference("android.software.leanback"),
            ),
        )
    }
}
