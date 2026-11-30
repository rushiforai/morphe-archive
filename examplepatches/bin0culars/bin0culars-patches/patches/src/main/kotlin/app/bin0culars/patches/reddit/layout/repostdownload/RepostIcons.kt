package app.bin0culars.patches.reddit.layout.repostdownload

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.registersUsed
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

private fun FieldReference.matches(other: FieldReference): Boolean =
    definingClass == other.definingClass && name == other.name && type == other.type

private fun Instruction.isRepostSlotGet(field: FieldReference) =
    opcode == Opcode.SGET_OBJECT &&
        ((this as? ReferenceInstruction)?.reference as? FieldReference)?.matches(field) == true

private fun slotCallIconRegister(instrs: List<Instruction>, from: Int, slotReg: Int): Int? =
    instrs.drop(from).firstOrNull {
        (it.opcode == Opcode.INVOKE_STATIC || it.opcode == Opcode.INVOKE_STATIC_RANGE) && slotReg in it.registersUsed
    }?.registersUsed?.getOrNull(1)

private fun iconMoveResultIndex(instrs: List<Instruction>, before: Int, iconReg: Int): Int =
    (before - 1 downTo 0).firstOrNull {
        instrs[it].opcode == Opcode.MOVE_RESULT_OBJECT && (instrs[it] as OneRegisterInstruction).registerA == iconReg
    } ?: -1

private fun iconSite(method: Method, instrs: List<Instruction>, sgetIdx: Int): Pair<Int, Int> {
    val slotReg = (instrs[sgetIdx] as OneRegisterInstruction).registerA
    val iconReg = slotCallIconRegister(instrs, sgetIdx + 1, slotReg)
    val moveResultIdx = if (iconReg != null) iconMoveResultIndex(instrs, sgetIdx, iconReg) else -1
    if (iconReg == null || moveResultIdx < 0) {
        throw PatchException("Could not resolve Repost icon site in ${method.name}")
    }
    return (moveResultIdx + 1) to iconReg
}

internal fun patchRepostIcons(
    slotsClass: MutableClass,
    repostSlotField: FieldReference,
    iconType: String,
) {
    var totalSites = 0
    for (method in slotsClass.methods) {
        val instrs = method.implementation?.instructions ?: continue
        val sites = instrs.indices
            .filter { instrs[it].isRepostSlotGet(repostSlotField) }
            .map { iconSite(method, instrs, it) }
            .distinct()
            .sortedByDescending { it.first }
        for ((insertIdx, iconReg) in sites) {
            method.addInstructions(
                insertIdx,
                """
                    invoke-static/range { v$iconReg .. v$iconReg }, $EXTENSION_CLASS->repostIcon(Ljava/lang/Object;)Ljava/lang/Object;
                    move-result-object v$iconReg
                    check-cast v$iconReg, $iconType
                """.trimIndent(),
            )
            totalSites++
        }
    }
    if (totalSites == 0) {
        throw PatchException("No Repost icon sites patched in ${slotsClass.type}")
    }
}
