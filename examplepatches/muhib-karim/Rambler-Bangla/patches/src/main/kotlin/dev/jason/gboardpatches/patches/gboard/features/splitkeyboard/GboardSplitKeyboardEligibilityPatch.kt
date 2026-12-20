package dev.jason.gboardpatches.patches.gboard.features.splitkeyboard

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.*
import com.android.tools.smali.dexlib2.iface.instruction.*
import dev.jason.gboardpatches.patches.gboard.shared.*
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.*

/** Wrap only the two reviewed call sites; shared helpers and native mode persistence stay stock. */
internal fun MutableMethod.applySplitKeyboardEligibilityOverrides(): MutableMethod {
    check(GboardSplitKeyboardTargets.splitEligibility.matches(this) &&
        AccessFlags.PRIVATE.isSet(accessFlags) && AccessFlags.FINAL.isSet(accessFlags) && !AccessFlags.STATIC.isSet(accessFlags)) {
        "Unexpected Split eligibility method shape"
    }
    val code = implementation ?: error("Split eligibility has no code"); val insns = code.instructions.toList()
    val deviceAbi = RuntimeAbiCatalog.abi(RuntimeCallId.SPLIT_KEYBOARD_RUNTIME_APPLY_DEVICE_ELIGIBILITY)
    val widthAbi = RuntimeAbiCatalog.abi(RuntimeCallId.SPLIT_KEYBOARD_RUNTIME_APPLY_WIDTH_ELIGIBILITY)
    fun uniqueCall(ref: String) = insns.indices.filter { insns[it].isMethodReference(ref) }.also { check(it.size == 1) { "Expected exactly one Split call site for $ref" } }.single()
    val device = uniqueCall(GboardSplitKeyboardTargets.splitDeviceEligibility.reference)
    val width = uniqueCall(GboardSplitKeyboardTargets.splitWidthEligibility.reference)
    check(device < width) { "Split device gate must precede width gate" }
    check(insns[device].opcode == Opcode.INVOKE_STATIC && (insns[device] as FiveRegisterInstruction).registerCount == 0 &&
        insns[width].opcode == Opcode.INVOKE_STATIC && (insns[width] as FiveRegisterInstruction).registerCount == 3) { "Unexpected native Split gate invocation shape" }
    fun resultReg(i: Int) = insns.getOrNull(i + 1).let {
        check(it?.opcode == Opcode.MOVE_RESULT) { "Split gate requires an adjacent Boolean result" }
        (it as OneRegisterInstruction).registerA
    }
    val deviceResult = resultReg(device); val widthResult = resultReg(width); val widthArg = (insns[width] as FiveRegisterInstruction).registerD
    check(widthResult != widthArg) { "Native Split width result overwrites the available width" }
    val deviceCount = insns.count { it.isMethodReference(deviceAbi.reference) }; val widthCount = insns.count { it.isMethodReference(widthAbi.reference) }
    if (deviceCount != 0 || widthCount != 0) {
        val entry = insns.first() as? TwoRegisterInstruction
        check(deviceCount == 1 && widthCount == 1 && uniqueCall(deviceAbi.reference) == device + 3 && uniqueCall(widthAbi.reference) == width + 2 &&
            insns.first().opcode == Opcode.MOVE_OBJECT_FROM16 && entry != null && entry.registerA == code.registerCount - 4 && entry.registerB == code.registerCount - 1) {
            "Malformed existing Split eligibility overrides"
        }
        return this
    }
    val origRegs = code.registerCount
    check(origRegs in 1..14 && deviceResult <= 15 && widthResult <= 15 && widthArg <= 15) { "Split eligibility register layout requires a new reviewed adapter" }
    val origDevice = origRegs; val admittedDevice = origRegs + 1
    val widthDelegate = "${RuntimeCallEmitter.invoke(RuntimeCallId.SPLIT_KEYBOARD_RUNTIME_APPLY_WIDTH_ELIGIBILITY, "v$widthResult, v$origDevice, v$admittedDevice, v$widthArg")}\nmove-result v$widthResult"
    val deviceDelegate = "move/from16 v$origDevice, v$deviceResult\n${RuntimeCallEmitter.invoke(RuntimeCallId.SPLIT_KEYBOARD_RUNTIME_APPLY_DEVICE_ELIGIBILITY, "v$deviceResult")}\nmove-result v$deviceResult\nmove/from16 v$admittedDevice, v$deviceResult"
    return expandRegisterCount(origRegs + 3).apply {
        addInstructions(width + 2, widthDelegate); addInstructions(device + 2, deviceDelegate); addInstructions(0, "move-object/from16 v${origRegs - 1}, p0")
    }
}
