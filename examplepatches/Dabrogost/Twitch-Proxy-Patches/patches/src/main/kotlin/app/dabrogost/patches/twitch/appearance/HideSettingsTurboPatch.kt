package app.dabrogost.patches.twitch.appearance

import app.dabrogost.patches.shared.Constants.TWITCH_COMPATIBILITY
import app.dabrogost.patches.twitch.common.fieldRef
import app.dabrogost.patches.twitch.common.methodRef
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction

@Suppress("unused")
val hideSettingsTurboPatch = bytecodePatch(
    name = "Hide Twitch Turbo in Settings",
    description = "Hides the Twitch Turbo entry and Go Ad-Free badge from the Settings page.",
    default = true,
) {
    compatibleWith(TWITCH_COMPATIBILITY)

    execute {
        val candidates = mutableListOf<Triple<ClassDef, Method, Method>>()

        classDefForEach { cls ->
            val rowRenderers = cls.methods.filter { m ->
                AccessFlags.STATIC.isSet(m.accessFlags) &&
                    m.returnType == "V" &&
                    m.parameters.size == 8 &&
                    m.parameters[0].type == "Ljava/lang/String;" &&
                    m.parameters[1].type == "Ljava/lang/String;" &&
                    m.parameters[2].type.startsWith("L") &&
                    m.parameters[3].type == "I" &&
                    m.parameters[4].type.startsWith("L") &&
                    m.parameters[5].type.startsWith("L") &&
                    m.parameters[6].type == "I" &&
                    m.parameters[7].type == "I"
            }
            if (rowRenderers.isEmpty()) return@classDefForEach

            for (rowMethod in rowRenderers) {
                val actionType = rowMethod.parameters[2].type
                val composerType = rowMethod.parameters[5].type
                for (sectionMethod in cls.methods) {
                    if (!AccessFlags.STATIC.isSet(sectionMethod.accessFlags)) continue
                    if (sectionMethod.returnType != "V") continue
                    if (sectionMethod.parameters.size != 6) continue
                    if (sectionMethod.parameters[0].type != "Z") continue
                    if (sectionMethod.parameters[1].type != actionType) continue
                    if (sectionMethod.parameters[2].type != actionType) continue
                    if (sectionMethod.parameters[3].type != actionType) continue
                    if (sectionMethod.parameters[4].type != composerType) continue
                    if (sectionMethod.parameters[5].type != "I") continue

                    val insns = sectionMethod.implementation?.instructions?.toList() ?: continue
                    val rowCalls = insns.indices.filter { idx ->
                        isCallToRowRenderer(insns[idx], cls.type, rowMethod)
                    }
                    if (rowCalls.size != 3) continue

                    val thirdRowSlice = insns.subList(rowCalls[1] + 1, rowCalls[2] + 1)
                    val hasSmallBadge = thirdRowSlice.any { ins ->
                        ins.opcode == Opcode.SGET_OBJECT && ins.fieldRef()?.name == "SMALL"
                    }
                    val hasNewBadge = thirdRowSlice.any { ins ->
                        ins.opcode == Opcode.SGET_OBJECT && ins.fieldRef()?.name == "NEW"
                    }
                    if (hasSmallBadge && hasNewBadge) {
                        candidates += Triple(cls, rowMethod, sectionMethod)
                    }
                }
            }
        }

        if (candidates.size != 1) {
            throw PatchException(
                "Expected 1 Settings Turbo Compose section, found ${candidates.size}: " +
                    candidates.map { "${it.first.type}->${it.third.name}" },
            )
        }

        val (targetClassDef, rowMethod, sectionMethodDef) = candidates.single()
        val mutableClass = mutableClassDefBy(targetClassDef)
        val sectionMethod = mutableClass.methods.first {
            it.name == sectionMethodDef.name &&
                it.parameterTypes == sectionMethodDef.parameterTypes &&
                it.returnType == sectionMethodDef.returnType
        }

        val insns = sectionMethod.instructions
        val rowCalls = insns.indices.filter { idx ->
            isCallToRowRenderer(insns[idx], mutableClass.type, rowMethod)
        }
        if (rowCalls.size != 3) {
            throw PatchException(
                "Expected 3 Settings row calls in ${mutableClass.type}->${sectionMethod.name}, found ${rowCalls.size}",
            )
        }

        // Row 0 = Subscriptions, Row 1 = Drops, Row 2 = Twitch Turbo (+ optional GO AD FREE badge).
        val removeStart = rowCalls[1] + 1
        val removeEnd = rowCalls[2]
        if (removeStart >= removeEnd) {
            throw PatchException("Unexpected instruction range [$removeStart..$removeEnd] for Turbo row")
        }

        // Verify no branch outside [removeStart..removeEnd] targets an instruction inside the removed slice.
        val codeOffsets = IntArray(insns.size)
        var offset = 0
        for (i in insns.indices) {
            codeOffsets[i] = offset
            offset += insns[i].codeUnits
        }
        val sliceStartOffset = codeOffsets[removeStart]
        val sliceEndOffset = codeOffsets[removeEnd]
        for (i in insns.indices) {
            if (i in removeStart..removeEnd) continue
            val branch = insns[i] as? OffsetInstruction ?: continue
            val targetOffset = codeOffsets[i] + branch.codeOffset
            if (targetOffset in sliceStartOffset..sliceEndOffset) {
                throw PatchException(
                    "External branch at insn $i targets inside Twitch Turbo row slice ($targetOffset)",
                )
            }
        }

        sectionMethod.removeInstructions(removeStart, removeEnd - removeStart + 1)
    }
}

private fun isCallToRowRenderer(
    instruction: Instruction,
    ownerType: String,
    rowMethod: Method,
): Boolean {
    if (instruction.opcode != Opcode.INVOKE_STATIC &&
        instruction.opcode != Opcode.INVOKE_STATIC_RANGE
    ) {
        return false
    }
    val ref = instruction.methodRef() ?: return false
    return ref.definingClass == ownerType &&
        ref.name == rowMethod.name &&
        ref.parameterTypes.size == rowMethod.parameters.size &&
        ref.returnType == rowMethod.returnType
}
