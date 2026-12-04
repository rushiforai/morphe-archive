package app.bin0culars.patches.reddit.layout.quickbuttons

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.registersUsed
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private data class IconSite(
    val insertIdx: Int,
    val iconReg: Int,
    val composerReg: Int,
    val iconType: String,
    val helperName: String,
)

private fun FieldReference.matches(other: FieldReference): Boolean =
    definingClass == other.definingClass && name == other.name && type == other.type

private fun Instruction.isSlotGet(field: FieldReference): Boolean =
    opcode == Opcode.SGET_OBJECT &&
        ((this as? ReferenceInstruction)?.reference as? FieldReference)?.matches(field) == true

private data class CallParams(
    val iconReg: Int?,
    val iconType: String?,
    val composerReg: Int?,
)

private fun slotCallIndex(instrs: List<Instruction>, from: Int, slotReg: Int): Int? =
    (from until instrs.size).firstOrNull { i ->
        val instr = instrs[i]
        (instr.opcode == Opcode.INVOKE_STATIC || instr.opcode == Opcode.INVOKE_STATIC_RANGE) &&
            slotReg in instr.registersUsed
    }

private fun resolveCallParams(callInstr: Instruction): CallParams {
    val methodRef = (callInstr as? ReferenceInstruction)?.reference as? MethodReference
        ?: return CallParams(null, null, null)
    val regs = callInstr.registersUsed
    var regOffset = 0
    var iconReg: Int? = null
    var iconType: String? = null
    var composerReg: Int? = null
    for ((index, rawType) in methodRef.parameterTypes.withIndex()) {
        val type = rawType.toString()
        val reg = regs.getOrNull(regOffset)
        if (index == 1) {
            iconReg = reg
            iconType = type
        }
        if (type.startsWith('L') || type.startsWith('[')) {
            composerReg = reg
        }
        regOffset += if (type == "J" || type == "D") 2 else 1
    }
    return CallParams(iconReg, iconType, composerReg)
}

private fun Int?.fitsNonRange(): Boolean = this != null && this <= 15

private fun iconSite(
    method: Method,
    instrs: List<Instruction>,
    sgetIdx: Int,
    helperName: String,
): IconSite {
    val slotReg = (instrs[sgetIdx] as OneRegisterInstruction).registerA
    val callIdx = slotCallIndex(instrs, sgetIdx + 1, slotReg)
    val params = callIdx?.let { resolveCallParams(instrs[it]) } ?: CallParams(null, null, null)
    if (params.iconType == null || !params.iconReg.fitsNonRange() || !params.composerReg.fitsNonRange()) {
        throw PatchException(
            "Could not resolve $helperName icon site in ${method.name} " +
                "(icon=${params.iconReg}, composer=${params.composerReg})",
        )
    }
    return IconSite(
        insertIdx = callIdx as Int,
        iconReg = params.iconReg as Int,
        composerReg = params.composerReg as Int,
        iconType = params.iconType,
        helperName = helperName,
    )
}

private fun collectSlotSites(
    method: Method,
    instrs: List<Instruction>,
    slotField: FieldReference,
    helperName: String,
): List<IconSite> = instrs.indices
    .filter { instrs[it].isSlotGet(slotField) }
    .map { iconSite(method, instrs, it, helperName) }
    .distinct()

internal fun patchQuickButtonIcons(
    slotsClass: MutableClass,
    repostSlotField: FieldReference,
    shareSlotField: FieldReference,
) {
    var totalSlot1Sites = 0
    var totalSlot2Sites = 0
    for (method in slotsClass.methods) {
        val instrs = method.implementation?.instructions ?: continue
        val slot1Sites = collectSlotSites(method, instrs, repostSlotField, "firstSlotIcon")
        val slot2Sites = collectSlotSites(method, instrs, shareSlotField, "secondSlotIcon")
        totalSlot1Sites += slot1Sites.size
        totalSlot2Sites += slot2Sites.size
        val allSites = (slot1Sites + slot2Sites).sortedByDescending { it.insertIdx }
        for (site in allSites) {
            method.addInstructions(
                site.insertIdx,
                """
                    invoke-static { v${site.iconReg}, v${site.composerReg} }, $EXTENSION_CLASS->${site.helperName}(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
                    move-result-object v${site.iconReg}
                    check-cast v${site.iconReg}, ${site.iconType}
                """.trimIndent(),
            )
        }
    }
    if (totalSlot1Sites == 0) {
        throw PatchException("No first slot icon sites patched in ${slotsClass.type}")
    }
    if (totalSlot2Sites == 0) {
        throw PatchException("No second slot icon sites patched in ${slotsClass.type}")
    }
}
