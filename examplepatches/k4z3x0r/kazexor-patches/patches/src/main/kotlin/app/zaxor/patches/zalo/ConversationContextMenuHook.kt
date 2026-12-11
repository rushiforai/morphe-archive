/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.patches.zalo

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction

private const val MENU_APPEND_REF =
    "$CONVERSATION_MENU_REGISTRY->appendAll(Ljava/util/List;Ljava/lang/Object;Ljava/lang/Object;)V"
private const val MENU_CLICK_REF =
    "$CONVERSATION_MENU_REGISTRY->handleClick(Ljava/lang/Object;)Z"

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
        val buildListIdx = ZaloConversationMenuAnchor.findBuildListCallIndex(menuCreate)
        check(createCode[buildListIdx + 1].opcode == Opcode.MOVE_RESULT_OBJECT)
        val listReg = (createCode[buildListIdx + 1] as OneRegisterInstruction).registerA
        // The list-builder call writes its List return into a register that may alias p1, while v0
        // is free before that call until the popover adapter is constructed. Preserve p1 in v0 first.
        check(listReg != 0 && menuCreate.implementation!!.registerCount <= 16) {
            "Unexpected register layout in ConversationContextMenuView.${menuCreate.name}: " +
                "listReg=$listReg regs=${menuCreate.implementation!!.registerCount}"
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
