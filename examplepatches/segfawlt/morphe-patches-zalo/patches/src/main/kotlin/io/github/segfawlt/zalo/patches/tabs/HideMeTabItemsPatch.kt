package io.github.segfawlt.zalo.patches.tabs

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.addFreeRegisters
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import io.github.segfawlt.zalo.patches.shared.Constants.COMPATIBILITY_ZALO
import io.github.segfawlt.zalo.patches.tweaks.tweaksUiPatch

private const val TWEAKS_CLASS = "Lcom/zing/zalo/patch/ZaloTweaks;"
private const val TAB_ME_VIEW_CLASS = "Lcom/zing/zalo/ui/maintab/me/TabMeView;"
private const val ARRAY_LIST_ADD_METHOD = "Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z"
private const val ARRAY_LIST_IS_EMPTY_METHOD = "Ljava/util/ArrayList;->isEmpty()Z"

private val tabMeBuildItemsFingerprint = Fingerprint(
    definingClass = TAB_ME_VIEW_CLASS,
    returnType = "Ljava/util/ArrayList;",
    filters = listOf(
        string("tab_me_business_tools"),
        string("tab_me_promote_ba"),
        string("tab_me_z_cloud"),
        string("tab_me_ba_iap"),
    ),
)

private val tabMeFullZinstantEnableFingerprint = Fingerprint(
    definingClass = TAB_ME_VIEW_CLASS,
    parameters = listOf(),
    returnType = "Z",
    filters = listOf(
        string("features@tabme@fullzins@enable"),
    ),
)

@Suppress("unused")
val hideMeTabItemsPatch = patch(
    name = "Hide Me tab promo items",
    description = "Allows hiding zBusiness, zCloud, and zStyle entries from the Me tab.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_ZALO)

    dependsOn(tweaksUiPatch)

    execute {
        if (tabMeBuildItemsFingerprint.matchAll(1..1).size != 1) {
            throw PatchException("Expected unique TabMeView item builder fingerprint match")
        }
        if (tabMeFullZinstantEnableFingerprint.matchAll(1..1).size != 1) {
            throw PatchException("Expected unique TabMeView fullzins enable fingerprint match")
        }

        val tweaksCls = mutableClassDefBy(TWEAKS_CLASS)
        val activeMethod = tweaksCls.methods.singleOrNull { m ->
            m.name == "isMeTabItemsPatchActive" && m.parameters.isEmpty() && m.returnType == "Z"
        } ?: throw PatchException("Missing $TWEAKS_CLASS->isMeTabItemsPatchActive()Z")
        activeMethod.addInstructions(0, "const/4 v0, 0x1\nreturn v0")

        val method = tabMeBuildItemsFingerprint.method
        val insns = method.instructions

        // 1. Verify all 4 key constants write to the same item class & String key field.
        if (tabMeBuildItemsFingerprint.instructionMatches.size != 4) {
            throw PatchException("Expected 4 TabMe key matches, found ${tabMeBuildItemsFingerprint.instructionMatches.size}")
        }
        val keyFields = tabMeBuildItemsFingerprint.instructionMatches.mapIndexed { idx, match ->
            val nextIdx = match.index + 1
            if (nextIdx >= insns.size || insns[nextIdx].opcode != Opcode.IPUT_OBJECT) {
                throw PatchException(
                    "Expected IPUT_OBJECT after TabMe key match #$idx in ${method.definingClass}->${method.name}",
                )
            }
            val fieldRef = (insns[nextIdx] as ReferenceInstruction).reference as? FieldReference
                ?: throw PatchException("Missing FieldReference after TabMe key match #$idx")
            if (fieldRef.type != "Ljava/lang/String;") {
                throw PatchException("Unexpected key field type ${fieldRef.type} on ${fieldRef.definingClass}")
            }
            fieldRef
        }.distinct()
        if (keyFields.size != 1) {
            throw PatchException("Expected unique TabMe key field, found $keyFields")
        }
        val keyField = keyFields.single()
        val itemClassType = keyField.definingClass

        // Wire ZaloTweaks.extractTabMeItemKey(Object) -> itemClassType.keyField
        val extractOrig = tweaksCls.methods.singleOrNull { m ->
            m.name == "extractTabMeItemKey" &&
                m.parameterTypes == listOf("Ljava/lang/Object;") &&
                m.returnType == "Ljava/lang/String;"
        } ?: throw PatchException("Missing $TWEAKS_CLASS->extractTabMeItemKey(Object)String")
        val extractFirstFree = extractOrig.implementation!!.registerCount
        val (extractMethod, extractAdded) = extractOrig.addFreeRegisters(1)
        val extractObjReg = "v${extractFirstFree - 1}"
        val extractResReg = "v$extractFirstFree"
        extractMethod.addInstructionsWithLabels(
            extractAdded,
            """
                instance-of $extractResReg, $extractObjReg, $itemClassType
                if-eqz $extractResReg, :tweaks_tabme_null
                check-cast $extractObjReg, $itemClassType
                iget-object $extractResReg, $extractObjReg, $itemClassType->${keyField.name}:Ljava/lang/String;
                return-object $extractResReg
                :tweaks_tabme_null
                const/4 $extractResReg, 0x0
                return-object $extractResReg
            """.trimIndent(),
        )

        // 2. Find the 1-arg ArrayList.add(Object)Z item append.
        val addIndices = insns.indices.filter { idx ->
            val insn = insns[idx]
            insn.opcode == Opcode.INVOKE_VIRTUAL &&
                ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.toString() == ARRAY_LIST_ADD_METHOD
        }
        if (addIndices.size != 1) {
            throw PatchException(
                "Expected 1 $ARRAY_LIST_ADD_METHOD call in ${method.definingClass}->${method.name}, found ${addIndices.size}",
            )
        }
        val addIdx = addIndices.single()
        if (addIdx + 1 < insns.size && insns[addIdx + 1].opcode == Opcode.MOVE_RESULT) {
            throw PatchException("Unexpected consumed return value for $ARRAY_LIST_ADD_METHOD in ${method.name}")
        }
        val addInsn = insns[addIdx] as FiveRegisterInstruction
        val addListReg = addInsn.registerC
        val addItemReg = addInsn.registerD
        if (addListReg !in 0..15 || addItemReg !in 0..15) {
            throw PatchException("Unexpected high registers in $TAB_ME_VIEW_CLASS->${method.name}: v$addListReg, v$addItemReg")
        }

        // 3. Gate the entire dynamic Zinstant section (zStyle promo cards) right at its isEmpty() check
        // so both the card and its section divider are skipped cleanly.
        val dynEmptyIndices = (1 until insns.size).filter { idx ->
            val prev = insns[idx - 1]
            val cur = insns[idx]
            if (prev.opcode != Opcode.IGET_OBJECT || cur.opcode != Opcode.INVOKE_VIRTUAL) return@filter false
            val fRef = (prev as? ReferenceInstruction)?.reference as? FieldReference ?: return@filter false
            val mRef = (cur as? ReferenceInstruction)?.reference as? MethodReference ?: return@filter false
            fRef.definingClass != TAB_ME_VIEW_CLASS &&
                fRef.type == "Ljava/util/ArrayList;" &&
                mRef.toString() == ARRAY_LIST_IS_EMPTY_METHOD
        }
        if (dynEmptyIndices.size != 1) {
            throw PatchException(
                "Expected 1 dynamic section isEmpty() in ${method.definingClass}->${method.name}, found ${dynEmptyIndices.size}",
            )
        }
        val dynEmptyIdx = dynEmptyIndices.single()
        val dynListReg = (insns[dynEmptyIdx] as FiveRegisterInstruction).registerC
        if (dynListReg !in 0..15) {
            throw PatchException("Unexpected high dynamic list reg v$dynListReg in ${method.name}")
        }

        // Replace in descending instruction index order.
        if (dynEmptyIdx > addIdx) {
            method.replaceInstruction(
                dynEmptyIdx,
                "invoke-static {v$dynListReg}, $TWEAKS_CLASS->isTabMeDynamicSectionEmpty(Ljava/util/ArrayList;)Z",
            )
            method.replaceInstruction(
                addIdx,
                "invoke-static {v$addListReg, v$addItemReg}, $TWEAKS_CLASS->addTabMeItemIfAllowed(Ljava/util/ArrayList;Ljava/lang/Object;)V",
            )
        } else {
            method.replaceInstruction(
                addIdx,
                "invoke-static {v$addListReg, v$addItemReg}, $TWEAKS_CLASS->addTabMeItemIfAllowed(Ljava/util/ArrayList;Ljava/lang/Object;)V",
            )
            method.replaceInstruction(
                dynEmptyIdx,
                "invoke-static {v$dynListReg}, $TWEAKS_CLASS->isTabMeDynamicSectionEmpty(Ljava/util/ArrayList;)Z",
            )
        }

        // 4. Disable full-Zinstant Me tab when "Hide zStyle" is enabled so TabMeView falls back to
        // its native RecyclerView where P6 filters zBusiness, zCloud, and dynamic zStyle promo cards.
        val fullZinsOrig = tabMeFullZinstantEnableFingerprint.method
        val fullZinsFirstFree = fullZinsOrig.implementation!!.registerCount
        if (fullZinsFirstFree !in 0..15) {
            throw PatchException(
                "Unexpected high register count in ${fullZinsOrig.definingClass}->${fullZinsOrig.name}: $fullZinsFirstFree",
            )
        }
        val (fullZinsMethod, fullZinsAdded) = fullZinsOrig.addFreeRegisters(1)
        val fullZinsReg = "v$fullZinsFirstFree"
        fullZinsMethod.addInstructionsWithLabels(
            fullZinsAdded,
            """
                invoke-static {}, $TWEAKS_CLASS->shouldDisableTabMeFullZinstant()Z
                move-result $fullZinsReg
                if-eqz $fullZinsReg, :tweaks_allow_fullzins
                const/4 $fullZinsReg, 0x0
                return $fullZinsReg
            """.trimIndent(),
            ExternalLabel("tweaks_allow_fullzins", fullZinsMethod.getInstruction(fullZinsAdded)),
        )
    }
}
