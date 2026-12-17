package dev.custom.gboardpatches.patches.haptics

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/**
 * Matches the key repeat dispatch method in Gboard's PointerTracker
 * (`pvi.q` in 18.0.3, `qmf.s` in 18.8.3).
 *
 * Uses structural parameter matching + ActionDef virtual call check without relying on
 * obfuscated single-letter method names, ensuring resilience across Gboard versions.
 */
object RepeatKeyActionFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf(
        "Lcom/google/android/libraries/inputmethod/metadata/ActionDef;",
        "Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;",
        "J",
        "Z",
        "J",
        "I"
    ),
    custom = { method, _ ->
        val instrs = method.implementation?.instructions
        if (instrs == null) {
            false
        } else {
            var callsActionDef = false
            var dispatchesInterface = false
            for (ins in instrs) {
                if (ins.opcode == Opcode.INVOKE_VIRTUAL && ins is ReferenceInstruction) {
                    val mr = ins.reference as? MethodReference
                    if (mr != null &&
                        mr.definingClass == "Lcom/google/android/libraries/inputmethod/metadata/ActionDef;" &&
                        mr.parameterTypes.isEmpty() &&
                        mr.returnType.startsWith("L")
                    ) {
                        callsActionDef = true
                    }
                } else if (ins.opcode == Opcode.INVOKE_INTERFACE || ins.opcode == Opcode.INVOKE_INTERFACE_RANGE) {
                    dispatchesInterface = true
                }
            }
            callsActionDef && dispatchesInterface
        }
    }
)
