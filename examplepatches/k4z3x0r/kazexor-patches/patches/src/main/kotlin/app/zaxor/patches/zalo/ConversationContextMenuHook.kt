/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.patches.zalo

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val MENU_APPEND_REF =
    "$CONVERSATION_MENU_REGISTRY->appendAll(Ljava/util/List;Ljava/lang/Object;Ljava/lang/Object;)V"
private const val MENU_SLIDE_SELECT_REF =
    "$CONVERSATION_MENU_REGISTRY->shouldEnableSlideToSelect(ZLjava/lang/Object;)Z"
private const val MENU_CLICK_REF =
    "$CONVERSATION_MENU_REGISTRY->handleClick(Ljava/lang/Object;)Z"

private fun bindConversationMenuModels() {
    val create = ZaloConversationMenuAnchor.MenuCreateFingerprint.originalMethod
    val click = ZaloConversationMenuAnchor.MenuClickFingerprint.originalMethod
    val model = classDefBy(create.definingClass)
    val rowType = create.parameterTypes.single().toString()
    val rowField = model.fields.single { it.type == rowType && !AccessFlags.STATIC.isSet(it.accessFlags) }
    val rowId = click.implementation!!.instructions.mapNotNull {
        ((it as? ReferenceInstruction)?.reference as? MethodReference)?.takeIf { ref ->
            ref.definingClass == rowType && ref.parameterTypes.isEmpty() && ref.returnType == "Ljava/lang/String;"
        }
    }.distinct().single()
    val prefix = listOf("I", "Landroid/graphics/drawable/Drawable;", "Ljava/lang/String;", "Z")
    val itemAndCtor = model.fields.filter { it.type.startsWith("L") && !AccessFlags.STATIC.isSet(it.accessFlags) }
        .mapNotNull { field ->
            val item = runCatching { classDefBy(field.type) }.getOrNull() ?: return@mapNotNull null
            if (item.methods.none { it.name == "getId" && it.parameterTypes.isEmpty() && it.returnType == "I" }) {
                return@mapNotNull null
            }
            val ctor = item.methods.singleOrNull {
                val params = it.parameterTypes.map(CharSequence::toString)
                it.name == "<init>" && params.size == 7 && params.take(4) == prefix &&
                    params[4].startsWith("L") && params[5].startsWith("L") && params.last() == "I"
            } ?: return@mapNotNull null
            val type = classDefBy(ctor.parameterTypes[5].toString())
            if (type.superclass != "Ljava/lang/Enum;" || type.fields.none {
                    it.name == "NORMAL" && it.type == type.type && AccessFlags.ENUM.isSet(it.accessFlags)
                }) return@mapNotNull null
            field to ctor
        }.single()
    val (item, ctor) = itemAndCtor
    fun binaryName(type: CharSequence) = type.toString().removePrefix("L").removeSuffix(";").replace('/', '.')
    val bindings = mapOf(
        "bakedRowField" to rowField.name,
        "bakedRowIdMethod" to rowId.name,
        "bakedClickedField" to item.name,
        "bakedItemClass" to binaryName(item.type),
        "bakedBadgeClass" to binaryName(ctor.parameterTypes[4]),
        "bakedItemTypeClass" to binaryName(ctor.parameterTypes[5]),
    )
    for ((name, value) in bindings) bakeStringStub(CONVERSATION_MENU_REGISTRY, name, value)
}

/**
 * Idempotently installs the single shared conversation long-press menu hook into
 * {@code ConversationContextMenuView} via structural anchor resolution (zero hardcoded row type
 * or menu-builder method names). Safe to call from Read-only chats, Clean chat list, and
 * Biometric chat lock in any combination.
 */
internal fun installSharedConversationMenuHook(patchId: String) {
    val menuCreate = ZaloConversationMenuAnchor.resolveMenuCreateMethod()
    check(ZaloConversationMenuAnchor.MenuClickFingerprint.matchAll(1..1).size == 1)

    val createCode = checkNotNull(menuCreate.implementation).instructions.toList()
    if (createCode.none { (it as? ReferenceInstruction)?.reference?.toString() == MENU_APPEND_REF }) {
        bindConversationMenuModels()
        val buildListIdx = ZaloConversationMenuAnchor.findBuildListCallIndex(menuCreate)
        check(createCode[buildListIdx + 1].opcode == Opcode.MOVE_RESULT_OBJECT)
        val listReg = (createCode[buildListIdx + 1] as OneRegisterInstruction).registerA
        // The list-builder call writes its List return into a register that may alias p1, while v0
        // is free before that call until the popover adapter is constructed. Preserve p1 in v0 first.
        check(listReg != 0 && menuCreate.implementation!!.registerCount <= 16) {
            "Unexpected register layout in ConversationContextMenuView.${menuCreate.name}: " +
                "listReg=$listReg regs=${menuCreate.implementation!!.registerCount}"
        }
        // Disable PopoverView's long-press slide-to-select touch listener when the menu is expanded
        // (Issue #102: holding to scroll an expanded chat menu otherwise triggers performClick() on release).
        val popoverCfgInitIdx = createCode.indices.singleOrNull { idx ->
            val insn = createCode[idx]
            if (insn.opcode != Opcode.INVOKE_DIRECT_RANGE) return@singleOrNull false
            val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: return@singleOrNull false
            val params = ref.parameterTypes.map(CharSequence::toString)
            ref.name == "<init>" &&
                params.size == 9 &&
                params[0] == "I" &&
                params[1] == "Z" &&
                params[2] == "Landroid/view/View;" &&
                params[3].startsWith("L") &&
                params[4] == "Landroid/graphics/Rect;" &&
                params[5] == "Z" &&
                params[6] == "Z" &&
                params[7] == "I" &&
                params[8] == "Z"
        }
        if (popoverCfgInitIdx != null) {
            check(popoverCfgInitIdx > buildListIdx + 1) {
                "Unexpected PopoverConfig.<init> order in ConversationContextMenuView.${menuCreate.name}: " +
                    "initIdx=$popoverCfgInitIdx buildListIdx=$buildListIdx"
            }
            val rangeInsn = createCode[popoverCfgInitIdx] as RegisterRangeInstruction
            val slideSelectReg = rangeInsn.startRegister + rangeInsn.registerCount - 1
            val receiverReg = menuCreate.implementation!!.registerCount - 2
            check(slideSelectReg in 0..15) {
                "PopoverConfig slide-to-select register out of 4-bit range: v$slideSelectReg"
            }
            check(slideSelectReg != receiverReg)
            assertRegistersNotWritten(
                createCode.subList(0, popoverCfgInitIdx), intArrayOf(receiverReg),
                "Zalo conversation popover receiver",
            )
            menuCreate.addInstructions(
                popoverCfgInitIdx,
                """
                    invoke-static {v$slideSelectReg, p0}, $MENU_SLIDE_SELECT_REF
                    move-result v$slideSelectReg
                """.trimIndent(),
            )
        }
        menuCreate.addInstructions(
            buildListIdx + 2,
            "invoke-static {v$listReg, p0, v0}, $MENU_APPEND_REF",
        )
        menuCreate.addInstructions(buildListIdx, "move-object v0, p1")
    }

    val menuClick = ZaloConversationMenuAnchor.MenuClickFingerprint.method
    val clickCode = checkNotNull(menuClick.implementation).instructions.toList()
    if (clickCode.none { (it as? ReferenceInstruction)?.reference?.toString() == MENU_CLICK_REF }) {
        check(menuClick.implementation!!.registerCount in 2..255) {
            "ConversationContextMenuView.${menuClick.name} register count out of range: " +
                "${menuClick.implementation!!.registerCount}"
        }
        val clickFirst = clickCode.first()
        menuClick.addInstructionsWithLabels(
            0,
            """
                invoke-static/range {p0 .. p0}, $MENU_CLICK_REF
                move-result v0
                if-eqz v0, :zaxor_native_conv_menu
                return-void
            """.trimIndent(),
            ExternalLabel("zaxor_native_conv_menu", clickFirst),
        )
    }

    registerHooks(patchId, menuCreate, menuClick)
}

/** Bakes a boolean feature-applied flag on {@code ConversationMenuRegistry} to {@code true}. */
internal fun enableConversationMenuContributor(flagMethodName: String) {
    val registryCls = mutableClassDefBy(CONVERSATION_MENU_REGISTRY)
    val flagMethod = registryCls.methods.single {
        it.name == flagMethodName && it.parameterTypes.isEmpty() && it.returnType == "Z"
    }
    flagMethod.replaceInstruction(0, "const/4 v0, 0x1")
}
