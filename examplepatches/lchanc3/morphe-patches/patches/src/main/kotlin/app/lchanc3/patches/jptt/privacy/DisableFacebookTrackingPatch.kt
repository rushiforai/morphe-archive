package app.lchanc3.patches.jptt.privacy

import app.lchanc3.patches.jptt.shared.Constants.COMPATIBILITY_JPTT
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

/**
 * What turns off the SDK's tracking, as the manifest settings Facebook documents
 * for that. Not AutoInitEnabled: JCloud's 用 Facebook 登入 needs the SDK set up.
 */
private val TRACKING_SETTINGS = listOf(AUTO_LOG_APP_EVENTS, ADVERTISER_ID_COLLECTION, MONITOR)

@Suppress("unused")
val disableFacebookTrackingPatch = bytecodePatch(
    name = "Disable Facebook tracking",
    description = "Stops the Facebook SDK the app carries from reporting each time the app " +
        "is opened and used, from collecting the advertising ID, and from sending its own " +
        "diagnostics. Logging in to JCloud with Facebook still works.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_JPTT)

    execute {
        // The same as writing each setting as false into the manifest, which JPTT
        // leaves them out of: the default each falls back to becomes false.
        val method = FacebookUserSettingsFingerprint.method

        TRACKING_SETTINGS.forEach { key ->
            val instructions = method.instructions.toList()
            val keyIndex = instructions.indexOfFirst {
                it.opcode == Opcode.CONST_STRING &&
                    ((it as ReferenceInstruction).reference as StringReference).string == key
            }
            val constructorIndex = (keyIndex + 1 until instructions.size).firstOrNull { index ->
                val reference = (instructions[index] as? ReferenceInstruction)?.reference as? MethodReference
                instructions[index].opcode == Opcode.INVOKE_DIRECT && reference?.name == "<init>" &&
                    reference.parameterTypes.map(CharSequence::toString) == listOf("Z", "Ljava/lang/String;")
            }
            if (keyIndex < 0 || constructorIndex == null) {
                throw PatchException("The Facebook SDK no longer builds its $key setting from a default.")
            }

            // The default sits in a register the settings around it share, so it
            // is set to false for this call only and put back after it.
            val enabled = method.getInstruction<FiveRegisterInstruction>(constructorIndex).registerD
            val write = (constructorIndex - 1 downTo 0).firstOrNull { index ->
                val instruction = instructions[index]
                instruction is OneRegisterInstruction && instruction.registerA == enabled &&
                    instruction.opcode.setsRegister()
            }?.let { instructions[it] }
            if (write?.opcode != Opcode.CONST_4 || enabled > 15) {
                throw PatchException("The default of the Facebook SDK's $key setting is not a plain constant.")
            }
            val original = (write as NarrowLiteralInstruction).narrowLiteral

            method.addInstruction(constructorIndex + 1, "const/4 v$enabled, $original")
            method.addInstruction(constructorIndex, "const/4 v$enabled, 0x0")
        }
    }
}
