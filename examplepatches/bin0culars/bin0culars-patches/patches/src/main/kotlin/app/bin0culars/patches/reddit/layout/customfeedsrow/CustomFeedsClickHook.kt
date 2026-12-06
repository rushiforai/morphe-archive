package app.bin0culars.patches.reddit.layout.customfeedsrow

import app.bin0culars.patches.reddit.layout.fullscreenreply.fail
import app.bin0culars.patches.reddit.layout.glassnav.orThrow
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.util.p0Register
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val DRAWER_SCREEN_TYPE = "Lcom/reddit/screens/drawer/community/CommunityDrawerScreen;"

private data class ClickHookRefs(
    val indexGetter: MethodReference,
    val itemsField: FieldReference,
    val closeDrawer: MethodReference,
    val screenField: FieldReference,
)

private data class ClickHookRegs(
    val vThis: Int,
    val vA: Int,
    val vAct: Int,
    val vX: Int,
    val vY: Int,
)

internal fun hookClickMethod(
    mutablePresenter: MutableClass,
    builderMethod: MutableMethod,
) {
    val clickMethod = findClickMethod(mutablePresenter)
    val instructions = clickMethod.instructions.toList()
    val instanceOfIdx = instructions.indexOfFirst { it.opcode == Opcode.INSTANCE_OF }
    if (instanceOfIdx == -1 || instanceOfIdx + 1 >= instructions.size) {
        fail("Could not find INSTANCE_OF in ${clickMethod.name}")
    }
    val refs = resolveClickRefs(mutablePresenter, clickMethod, instructions)
    val regs = resolveClickRegs(clickMethod, instructions, instanceOfIdx)
    injectClickHook(clickMethod, builderMethod, refs, regs, instructions[instanceOfIdx + 1], instanceOfIdx + 1)
    fillCloseDrawerBridge(mutablePresenter.type, refs.screenField, refs.closeDrawer)
}

private fun isCloseDrawerInvoke(instruction: Instruction): Boolean {
    val ref = instruction.invokeRefOrNull(Opcode.INVOKE_VIRTUAL, Opcode.INVOKE_VIRTUAL_RANGE) ?: return false
    return ref.definingClass == DRAWER_SCREEN_TYPE &&
        ref.parameterTypes.isEmpty() &&
        ref.returnType == "V"
}

private fun findClickMethod(mutablePresenter: MutableClass): MutableMethod {
    val clickMethods = mutablePresenter.methods.filter { method ->
        (method.accessFlags and AccessFlags.STATIC.value) == 0 &&
            method.parameterTypes.size == 1 &&
            method.returnType == "V" &&
            method.implementation?.instructions?.let { instrs ->
                instrs.any(::isCloseDrawerInvoke) && instrs.any { it.opcode == Opcode.INSTANCE_OF }
            } == true
    }
    if (clickMethods.size != 1) {
        fail("Expected 1 click method in ${mutablePresenter.type}, found ${clickMethods.size}")
    }
    return clickMethods.single()
}

private fun resolveClickRefs(
    mutablePresenter: MutableClass,
    clickMethod: MutableMethod,
    instructions: List<Instruction>,
): ClickHookRefs {
    val indexGetter = instructions.firstNotNullOfOrNull { instr ->
        instr.invokeRefOrNull(Opcode.INVOKE_VIRTUAL, Opcode.INVOKE_VIRTUAL_RANGE)
            ?.takeIf { it.parameterTypes.isEmpty() && it.returnType == "I" }
    }.orThrow("Could not find index getter in ${clickMethod.name}")

    val itemsField = instructions.firstNotNullOfOrNull { instr ->
        if (instr.opcode == Opcode.IGET_OBJECT) {
            instr.fieldReference()?.takeIf { it.type == "Ljava/util/List;" }
        } else {
            null
        }
    }.orThrow("Could not find items List field in ${clickMethod.name}")

    val closeDrawer = instructions.firstNotNullOfOrNull { instr ->
        instr.invokeRefOrNull(Opcode.INVOKE_VIRTUAL, Opcode.INVOKE_VIRTUAL_RANGE)
            ?.takeIf {
                it.definingClass == DRAWER_SCREEN_TYPE &&
                    it.parameterTypes.isEmpty() &&
                    it.returnType == "V"
            }
    }.orThrow("Could not find close-drawer method in ${clickMethod.name}")

    val screenFields = mutablePresenter.instanceFields.filter { it.type == DRAWER_SCREEN_TYPE }
    if (screenFields.size != 1) {
        fail("Expected 1 CommunityDrawerScreen field in ${mutablePresenter.type}, found ${screenFields.size}")
    }
    return ClickHookRefs(indexGetter, itemsField, closeDrawer, screenFields.single())
}

private fun resolveClickRegs(
    clickMethod: MutableMethod,
    instructions: List<Instruction>,
    instanceOfIdx: Int,
): ClickHookRegs {
    val firstInstr = (instructions.firstOrNull() as? TwoRegisterInstruction)
        .orThrow("Unexpected first instruction in ${clickMethod.name}")
    val isMoveObj = firstInstr.opcode == Opcode.MOVE_OBJECT ||
        firstInstr.opcode == Opcode.MOVE_OBJECT_FROM16 ||
        firstInstr.opcode == Opcode.MOVE_OBJECT_16
    if (!isMoveObj || firstInstr.registerB != clickMethod.p0Register) {
        fail("Expected move-object of p0 at index 0 in ${clickMethod.name}")
    }
    val instanceOfInstr = instructions[instanceOfIdx] as TwoRegisterInstruction
    val const4Regs = instructions
        .drop(instanceOfIdx + 1)
        .filter { it.opcode == Opcode.CONST_4 }
        .take(2)
        .map { (it as OneRegisterInstruction).registerA }
    if (const4Regs.size < 2) {
        fail("Could not find two const/4 registers after INSTANCE_OF in ${clickMethod.name}")
    }
    val regs = ClickHookRegs(
        vThis = firstInstr.registerA,
        vA = instanceOfInstr.registerA,
        vAct = instanceOfInstr.registerB,
        vX = const4Regs[0],
        vY = const4Regs[1],
    )
    val all = listOf(regs.vA, regs.vAct, regs.vThis, regs.vX, regs.vY)
    if (all.any { it < 0 || it >= 16 } || all.toSet().size != 5) {
        fail("Invalid click hook registers in ${clickMethod.name}: $all")
    }
    return regs
}

private fun injectClickHook(
    clickMethod: MutableMethod,
    builderMethod: MutableMethod,
    refs: ClickHookRefs,
    regs: ClickHookRegs,
    skipTarget: Instruction,
    insertIndex: Int,
) {
    val rebuildOpcode = if (AccessFlags.PRIVATE.isSet(builderMethod.accessFlags)) {
        "invoke-direct"
    } else {
        "invoke-virtual"
    }
    clickMethod.addInstructionsWithLabels(
        insertIndex,
        """
            if-eqz v${regs.vA}, :skip
            invoke-virtual { v${regs.vAct} }, ${refs.indexGetter.toSmali()}
            move-result v${regs.vX}
            iget-object v${regs.vY}, v${regs.vThis}, ${refs.itemsField.toSmali()}
            invoke-static { v${regs.vY}, v${regs.vX} }, $EXTENSION_CLASS->onItemClick(Ljava/util/List;I)I
            move-result v${regs.vX}
            if-eqz v${regs.vX}, :skip
            const/4 v${regs.vY}, 0x1
            if-ne v${regs.vX}, v${regs.vY}, :close
            $rebuildOpcode { v${regs.vThis} }, ${builderMethod.toSmali()}
            return-void
            :close
            iget-object v${regs.vY}, v${regs.vThis}, ${refs.screenField.toSmali()}
            invoke-virtual { v${regs.vY} }, ${refs.closeDrawer.toSmali()}
            return-void
        """.trimIndent(),
        ExternalLabel("skip", skipTarget),
    )
}

private fun fillCloseDrawerBridge(
    presenterType: String,
    screenField: FieldReference,
    closeDrawer: MethodReference,
) {
    fillBridge(
        "closeDrawer",
        locals = 1,
        smali = """
            check-cast p0, $presenterType
            iget-object v0, p0, ${screenField.toSmali()}
            invoke-virtual { v0 }, ${closeDrawer.toSmali()}
            return-void
        """,
    )
}
