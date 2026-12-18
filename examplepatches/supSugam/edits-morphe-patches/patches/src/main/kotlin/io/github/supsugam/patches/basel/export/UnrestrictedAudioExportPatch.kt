package io.github.supsugam.patches.basel.export

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import io.github.supsugam.patches.basel.shared.buildConstBooleanInstruction
import io.github.supsugam.patches.shared.Constants

private const val MAX_PAIR_LOOKAHEAD = 3
private val LICENSED_BUNDLE_KEYS = setOf(
    "ARGS_CONTAINS_LICENSED_MUSIC",
    "ARGS_SHARE_TO_IG_WITHOUT_AUDIO",
)
private val WORKER_MUTE_KEYS = setOf(
    "save_to_camera_roll_without_audio",
    "share_to_ig_without_audio",
)

@Suppress("unused")
val unrestrictedAudioExportPatch = patch(
    name = "Unrestricted audio export",
    description = "Prevents Edits from blocking local export or muting copyrighted/licensed audio during export and IG sharing.",
    default = true,
) {
    compatibleWith(Constants.COMPATIBILITY_BASEL)

    execute {
        StripPendingMediaAudioFingerprint.method.addInstructions(0, "return-void")

        val postcaptureMethod = PostcaptureAudioCheckFingerprint.method
        val registerCount = postcaptureMethod.implementation?.registerCount
            ?: error("Missing register count for postcapture audio state method")
        // Parameters for (IIZ)V on an instance method occupy the final 4 registers; 'Z' is last.
        val withoutAudioRegister = registerCount - 1
        postcaptureMethod.addInstructions(
            0,
            buildConstBooleanInstruction(withoutAudioRegister, false),
        )

        forcePrecededBooleanInvokeArgsZero(
            method = LicensedAudioBundleArgsFingerprint.method,
            keyStrings = LICENSED_BUNDLE_KEYS,
            invokeName = "putBoolean",
        )

        forcePrecededBooleanInvokeArgsZero(
            method = ExportWorkerAudioArgsFingerprint.method,
            keyStrings = WORKER_MUTE_KEYS,
            invokeName = null,
        )
    }
}

private fun forcePrecededBooleanInvokeArgsZero(
    method: MutableMethod,
    keyStrings: Set<String>,
    invokeName: String?,
) {
    val instructions = method.implementation?.instructions?.toList() ?: return
    val targetInvokeIndices = mutableListOf<Pair<Int, Int>>()

    for (index in instructions.indices) {
        val constStr = ((instructions[index] as? ReferenceInstruction)?.reference as? StringReference)?.string
        if (constStr !in keyStrings) {
            continue
        }
        val invokeMatch = findBooleanArgInvoke(instructions, index, invokeName) ?: continue
        targetInvokeIndices.add(invokeMatch)
    }

    check(targetInvokeIndices.size >= keyStrings.size) {
        "Expected at least ${keyStrings.size} audio restriction calls in ${method.definingClass}.${method.name}, found ${targetInvokeIndices.size}"
    }

    for ((invokeIndex, boolRegister) in targetInvokeIndices.asReversed()) {
        method.addInstructions(
            invokeIndex,
            buildConstBooleanInstruction(boolRegister, false),
        )
    }
}

private fun findBooleanArgInvoke(
    instructions: List<Instruction>,
    constStringIndex: Int,
    expectedMethodName: String?,
): Pair<Int, Int>? {
    val limit = minOf(constStringIndex + MAX_PAIR_LOOKAHEAD, instructions.lastIndex)
    for (cursor in (constStringIndex + 1)..limit) {
        val instruction = instructions[cursor]
        val isInvoke = instruction.opcode == Opcode.INVOKE_VIRTUAL ||
            instruction.opcode == Opcode.INVOKE_STATIC ||
            instruction.opcode == Opcode.INVOKE_VIRTUAL_RANGE ||
            instruction.opcode == Opcode.INVOKE_STATIC_RANGE
        if (!isInvoke) {
            continue
        }
        val methodRef = (instruction as? ReferenceInstruction)?.reference as? MethodReference ?: continue
        if (expectedMethodName != null && methodRef.name != expectedMethodName) {
            continue
        }
        if (methodRef.parameterTypes.lastOrNull() != "Z") {
            continue
        }
        val boolRegister = when (instruction) {
            is FiveRegisterInstruction -> when (instruction.registerCount) {
                2 -> instruction.registerD
                3 -> instruction.registerE
                else -> continue
            }
            is RegisterRangeInstruction -> instruction.startRegister + instruction.registerCount - 1
            else -> continue
        }
        return cursor to boolRegister
    }
    return null
}
