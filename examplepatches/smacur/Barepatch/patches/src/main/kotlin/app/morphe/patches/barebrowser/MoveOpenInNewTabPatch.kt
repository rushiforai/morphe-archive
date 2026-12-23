package app.morphe.patches.barebrowser

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableField.Companion.toMutable
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableField
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

private fun isInvokeOpcode(opcode: Opcode): Boolean =
    opcode == Opcode.INVOKE_VIRTUAL ||
        opcode == Opcode.INVOKE_VIRTUAL_RANGE ||
        opcode == Opcode.INVOKE_STATIC ||
        opcode == Opcode.INVOKE_STATIC_RANGE

private fun getInvokeReg(insn: Instruction, pos: Int): Int {
    if (insn is FiveRegisterInstruction) {
        if (pos == 0) return insn.registerC
        if (pos == 1) return insn.registerD
        return insn.registerE
    }
    return (insn as RegisterRangeInstruction).startRegister + pos
}

private fun findPrevLiteralForReg(insns: List<Instruction>, fromIndex: Int, targetReg: Int): Int? {
    for (back in (fromIndex - 1) downTo 0) {
        val prev = insns[back]
        if (prev is OneRegisterInstruction && prev.registerA == targetReg) {
            return if (prev is NarrowLiteralInstruction) prev.narrowLiteral else null
        }
    }
    return null
}

internal object ContextMenuBuildItemsFingerprint : Fingerprint(
    returnType = "Ljava/util/List;",
    parameters = emptyList(),
    custom = { method, classDef ->
        val hasContextMenuParams = classDef.fields.any {
            it.type == "Lorg/chromium/components/embedder_support/contextmenu/ContextMenuParams;"
        }
        val insns = method.implementation?.instructions
        hasContextMenuParams && insns != null && insns.any { insn ->
            isInvokeOpcode(insn.opcode) &&
                ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.let { ref ->
                    ref.definingClass == classDef.type &&
                        ref.parameterTypes.size == 2 &&
                        ref.parameterTypes[0].toString() == "I" &&
                        ref.parameterTypes[1].toString() == "Z" &&
                        ref.returnType.startsWith("L")
                } == true
        }
    },
)

@Suppress("unused")
val moveOpenInNewTabPatch = bytecodePatch(
    name = "Move Open in new tab to bottom",
    description = "Moves Share link to the top and Open in new tab to the bottom of the link context menu.",
    default = false,
) {
    execute {
        val populatorClass = ContextMenuBuildItemsFingerprint.classDef
        val populatorType = populatorClass.type
        val method = ContextMenuBuildItemsFingerprint.method
        val insns = method.instructions.toList()

        // 1. Wykryj wywołanie createListItem(3, enabled) -> "Otwórz w nowej karcie"
        var newTabCallIndex = -1
        var firstIzCallIndex = -1
        for (i in insns.indices) {
            val insn = insns[i]
            if (!isInvokeOpcode(insn.opcode)) continue
            val ref = (insn as ReferenceInstruction).reference as? MethodReference ?: continue
            if (ref.definingClass == populatorType &&
                ref.parameterTypes.size == 2 &&
                ref.parameterTypes[0].toString() == "I" &&
                ref.parameterTypes[1].toString() == "Z" &&
                ref.returnType.startsWith("L")
            ) {
                if (firstIzCallIndex == -1) firstIzCallIndex = i
                val firstParamReg = getInvokeReg(insn, 1)
                if (findPrevLiteralForReg(insns, i, firstParamReg) == 3) {
                    newTabCallIndex = i
                    break
                }
            }
        }
        if (newTabCallIndex == -1) newTabCallIndex = firstIzCallIndex
        if (newTabCallIndex == -1) {
            error("MoveOpenInNewTab: nie znaleziono wywołania Open in new tab w $populatorType")
        }

        val itemType = ((insns[newTabCallIndex] as ReferenceInstruction).reference as MethodReference).returnType
        val newTabItemReg = (insns[newTabCallIndex + 1] as OneRegisterInstruction).registerA

        var addNewTabIndex = -1
        var groupReg = -1
        var listType = ""
        var addMethodName = ""
        var addParamType = ""
        for (i in (newTabCallIndex + 2) until insns.size) {
            val insn = insns[i]
            if (!isInvokeOpcode(insn.opcode)) continue
            val ref = (insn as ReferenceInstruction).reference as? MethodReference ?: continue
            if (ref.definingClass != populatorType &&
                ref.returnType == "V" &&
                ref.parameterTypes.size == 1 &&
                getInvokeReg(insn, 1) == newTabItemReg
            ) {
                addNewTabIndex = insn.location.index
                groupReg = getInvokeReg(insn, 0)
                listType = ref.definingClass
                addMethodName = ref.name
                addParamType = ref.parameterTypes[0].toString()
                break
            }
        }
        if (addNewTabIndex == -1) {
            error("MoveOpenInNewTab: nie znaleziono dodania elementu Open in new tab do listy")
        }

        // 2. Wykryj wywołanie z parametrem 1 = 14 -> "Udostępnij link"
        var shareCallIndex = -1
        for (i in (newTabCallIndex + 1) until insns.size) {
            val insn = insns[i]
            if (!isInvokeOpcode(insn.opcode)) continue
            val ref = (insn as ReferenceInstruction).reference as? MethodReference ?: continue
            if (ref.definingClass != populatorType || ref.returnType != itemType) continue
            if (ref.parameterTypes.isEmpty() || ref.parameterTypes[0].toString() != "I") continue
            val firstParamReg = getInvokeReg(insn, 1)
            if (findPrevLiteralForReg(insns, i, firstParamReg) == 14) {
                shareCallIndex = i
                break
            }
        }
        if (shareCallIndex == -1) {
            error("MoveOpenInNewTab: nie znaleziono wywołania Share link (14) w $populatorType")
        }

        val shareItemReg = (insns[shareCallIndex + 1] as OneRegisterInstruction).registerA

        var addShareIndex = -1
        for (i in (shareCallIndex + 2) until insns.size) {
            val insn = insns[i]
            if (!isInvokeOpcode(insn.opcode)) continue
            val ref = (insn as ReferenceInstruction).reference as? MethodReference ?: continue
            if (ref.definingClass == listType &&
                ref.name == addMethodName &&
                ref.parameterTypes.size == 1 &&
                getInvokeReg(insn, 1) == shareItemReg
            ) {
                addShareIndex = insn.location.index
                break
            }
        }
        if (addShareIndex == -1) {
            error("MoveOpenInNewTab: nie znaleziono dodania elementu Share link do listy $listType")
        }

        populatorClass.fields.add(
            ImmutableField(
                populatorType,
                "pendingNewTabItem",
                itemType,
                AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
                null,
                null,
                null,
            ).toMutable(),
        )
        populatorClass.fields.add(
            ImmutableField(
                populatorType,
                "pendingShareItem",
                itemType,
                AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
                null,
                null,
                null,
            ).toMutable(),
        )

        val applyHelper = ImmutableMethod(
            populatorType,
            "applyLinkMenuOrder",
            listOf(ImmutableMethodParameter(listType, null, "list")),
            "V",
            AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
            null,
            null,
            ImmutableMethodImplementation(4, emptyList(), null, null),
        ).toMutable()

        applyHelper.addInstructions(
            0,
            """
                const/4 v1, 0x0
                sget-object v0, $populatorType->pendingShareItem:$itemType
                sput-object v1, $populatorType->pendingShareItem:$itemType
                if-eqz v0, :check_new_tab
                if-eqz p0, :check_new_tab
                const/4 v2, 0x0
                invoke-virtual { p0, v2, v0 }, $listType->add(ILjava/lang/Object;)V
                :check_new_tab
                sget-object v0, $populatorType->pendingNewTabItem:$itemType
                sput-object v1, $populatorType->pendingNewTabItem:$itemType
                if-eqz v0, :done
                if-eqz p0, :done
                invoke-virtual { p0, v0 }, $listType->$addMethodName($addParamType)V
                :done
                return-void
            """.trimIndent(),
        )

        populatorClass.methods.add(applyHelper)

        method.addInstructions(
            addShareIndex + 1,
            "invoke-static/range { v$groupReg .. v$groupReg }, $populatorType->applyLinkMenuOrder($listType)V",
        )
        method.replaceInstruction(
            addShareIndex,
            "sput-object v$shareItemReg, $populatorType->pendingShareItem:$itemType",
        )
        method.replaceInstruction(
            addNewTabIndex,
            "sput-object v$newTabItemReg, $populatorType->pendingNewTabItem:$itemType",
        )
    }
}
