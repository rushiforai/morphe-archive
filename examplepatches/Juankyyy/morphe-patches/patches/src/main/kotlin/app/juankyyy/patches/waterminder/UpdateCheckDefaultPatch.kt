package app.juankyyy.patches.waterminder

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

internal const val UPDATE_CHECK_KEY = "check_inAppUpdate_enabled"

/** Index of `const-string <KEY>` in the method. */
private fun MutableMethod.findKeyIndex(key: String): Int {
    val insns = implementation!!.instructions
    for (i in insns.indices) {
        val ref = (insns[i] as? ReferenceInstruction)?.reference as? StringReference ?: continue
        if (ref.string == key) return i
    }
    error("key $key not found")
}

private fun MutableMethod.zeroUpdateCheckDefault(is512: Boolean) {
    val owner = if (is512) "Lnk1;" else "Lfy1;"
    val reader = if (is512) "D" else "C"
    val parameters = if (is512) listOf("Ljava/lang/String;", "Z") else listOf("Lr4b;", "Ljava/lang/String;", "Z")
    val insns = implementation!!.instructions
    val keyIndex = findKeyIndex(UPDATE_CHECK_KEY)
    val keyRegister = (insns[keyIndex] as OneRegisterInstruction).registerA
    val callIndex = (keyIndex + 1..keyIndex + 2).singleOrNull { index ->
        val instruction = insns.getOrNull(index) ?: return@singleOrNull false
        val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
        instruction.opcode == Opcode.INVOKE_STATIC &&
            reference?.definingClass == owner && reference.name == reader &&
            reference.returnType == "Z" && reference.parameterTypes.map { it.toString() } == parameters
    } ?: error("$owner->$reader call not found for $UPDATE_CHECK_KEY")
    val call = insns[callIndex] as FiveRegisterInstruction
    val result = insns.getOrNull(callIndex + 1)
    check(call.registerCount == parameters.size &&
        (if (is512) call.registerC else call.registerD) == keyRegister &&
        result is OneRegisterInstruction && result.opcode == Opcode.MOVE_RESULT
    ) {
        "unexpected update-check reader instructions"
    }

    val defaultRegister = if (is512) call.registerD else call.registerE
    val restoreDefault = result.registerA != defaultRegister
    addInstructions(callIndex, "const/4 v$defaultRegister, 0x0")
    if (restoreDefault) {
        // The original true value may be reused after the call.
        addInstructions(callIndex + 3, "const/4 v$defaultRegister, 0x1")
    }
}

@Suppress("unused")
val updateCheckOffByDefaultPatch = bytecodePatch(
    name = "Update check off by default",
    description = "Disables automatic update checks by default. Keep it off and update only via Morphe.",
    default = true
) {
    compatibleWith(COMPATIBILITY_WATERMINDER)

    execute {
        val is512 = packageMetadata.versionName == WATERMINDER_5_12
        val toggle = if (is512) UpdateCheckToggle512Fingerprint else UpdateCheckToggleFingerprint
        toggle.method.apply {
            val keyIdx = findKeyIndex(UPDATE_CHECK_KEY)
            val def = implementation!!.instructions[keyIdx + 1]
            check(def is NarrowLiteralInstruction && def.opcode == Opcode.CONST_4 && def.narrowLiteral == 1) {
                "unexpected update-check toggle default"
            }
            val reg = (def as OneRegisterInstruction).registerA
            replaceInstruction(keyIdx + 1, "const/4 v$reg, 0x0")
        }

        UpdateCheckOnCreateFingerprint.method.zeroUpdateCheckDefault(is512)
        UpdateCheckOnResumeFingerprint.method.zeroUpdateCheckDefault(is512)
    }
}
