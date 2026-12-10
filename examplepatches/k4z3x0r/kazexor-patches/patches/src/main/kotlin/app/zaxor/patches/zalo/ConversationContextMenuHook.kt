/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction

private object SharedConvMenuCreateFingerprint : Fingerprint(
    definingClass = "Lcom/zing/zalo/ui/chat/contextmenu/ConversationContextMenuView;",
    name = "X6",
    parameters = listOf("Lxeq;"),
    returnType = "Lcom/zing/zalo/zdesign/component/popover/PopoverView;",
)

private object SharedConvMenuClickFingerprint : Fingerprint(
    definingClass = "Lcom/zing/zalo/ui/chat/contextmenu/ConversationContextMenuView;",
    name = "Y6",
    parameters = emptyList(),
    returnType = "V",
)

private const val MENU_APPEND_REF =
    "$CONVERSATION_MENU_REGISTRY->appendAll(Ljava/util/List;Ljava/lang/Object;Ljava/lang/Object;)V"
private const val MENU_CLICK_REF =
    "$CONVERSATION_MENU_REGISTRY->handleClick(Ljava/lang/Object;)Z"

/**
 * Idempotently installs the single shared conversation long-press menu hook into
 * {@code ConversationContextMenuView.X6/Y6}. Safe to call from Read-only chats,
 * Clean chat list, and Biometric chat lock in any combination.
 */
internal fun installSharedConversationMenuHook(patchId: String) {
    check(SharedConvMenuCreateFingerprint.matchAll(1..1).size == 1)
    check(SharedConvMenuClickFingerprint.matchAll(1..1).size == 1)

    val menuCreate = SharedConvMenuCreateFingerprint.method
    val createCode = checkNotNull(menuCreate.implementation).instructions.toList()
    if (createCode.none { (it as? ReferenceInstruction)?.reference?.toString() == MENU_APPEND_REF }) {
        val buildListIdx = createCode.indices.single {
            (createCode[it] as? ReferenceInstruction)?.reference?.toString() ==
                "Lcom/zing/zalo/ui/chat/contextmenu/ConversationContextMenuView;->Z6(Lxeq;)Ljava/util/List;"
        }
        check(createCode[buildListIdx + 1].opcode == Opcode.MOVE_RESULT_OBJECT)
        val listReg = (createCode[buildListIdx + 1] as OneRegisterInstruction).registerA
        // In X6(Lxeq;), Z6(p1) writes its List return into v12 (aliasing p1!), while v0 is free
        // before Z6 until new-instance Lmm1. Save p1 into v0 before Z6 and pass v0 to appendAll.
        check(listReg != 0 && menuCreate.implementation!!.registerCount <= 16) {
            "Unexpected register layout in ConversationContextMenuView.X6: listReg=$listReg regs=${menuCreate.implementation!!.registerCount}"
        }
        menuCreate.addInstructions(
            buildListIdx + 2,
            "invoke-static {v$listReg, p0, v0}, $MENU_APPEND_REF",
        )
        menuCreate.addInstructions(buildListIdx, "move-object v0, p1")
    }

    val menuClick = SharedConvMenuClickFingerprint.method
    val clickCode = checkNotNull(menuClick.implementation).instructions.toList()
    if (clickCode.none { (it as? ReferenceInstruction)?.reference?.toString() == MENU_CLICK_REF }) {
        check(menuClick.implementation!!.registerCount in 2..16) {
            "ConversationContextMenuView.Y6 register count out of range: ${menuClick.implementation!!.registerCount}"
        }
        val clickFirst = clickCode.first()
        menuClick.addInstructionsWithLabels(
            0,
            """
                invoke-static {p0}, $MENU_CLICK_REF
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
