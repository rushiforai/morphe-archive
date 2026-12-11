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
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode

private object ReadOnlyActionBarButtonFingerprint : Fingerprint(
    definingClass = "Lcom/zing/zalo/ui/chat/actionbar/ChatViewActionBarButton;",
    name = "setIconResId",
    parameters = listOf("I"),
    returnType = "V",
)

internal val readOnlyChatsPatch = patch {
    compatibleWith(ZALO_COMPATIBILITY)

    dependsOn(nativeSignaturePatch)
    extendWith(ZALO_EXTENSION_FILE)

    execute {
        registerApplied(PatchId.READ_ONLY_CHATS)
        installSharedConversationMenuHook(PatchId.READ_ONLY_CHATS)
        enableConversationMenuContributor("isReadOnlyPatchApplied")
        check(ZaloReactionAndComposerAnchor.ChatInputBarInitFingerprint.matchAll(1..1).size == 1)
        check(ZaloReactionAndComposerAnchor.ReactionPickerInitFingerprint.matchAll(1..1).size == 1)
        check(ReadOnlyActionBarButtonFingerprint.matchAll(1..1).size == 1)

        // 3. Replace composer with Read-only banner when entering a locked chat.
        val inputBarInit = ZaloReactionAndComposerAnchor.ChatInputBarInitFingerprint.method
        check(!app.zaxor.patches.shared.isParamRegisterClobbered(inputBarInit, 0, 2)) {
            "ReadOnlyChats: ChatInputBar clobbers p0 or p2"
        }
        val inputCode = checkNotNull(inputBarInit.implementation).instructions.toList()
        val inputReturns = inputCode.indices.filter { inputCode[it].opcode == Opcode.RETURN_VOID }
        check(inputReturns.isNotEmpty())
        for (retIdx in inputReturns.asReversed()) {
            inputBarInit.replaceInstruction(retIdx, "move-object/from16 v0, p0")
            inputBarInit.addInstructions(
                retIdx + 1,
                """
                    move-object/from16 v1, p2
                    invoke-static {v0, v1}, $READ_ONLY_CHATS->applyInputBar(Landroid/view/View;Ljava/lang/String;)V
                    return-void
                """.trimIndent(),
            )
        }

        // 4. Hide emoji reaction picker in locked chats.
        val reactionInit = ZaloReactionAndComposerAnchor.ReactionPickerInitFingerprint.method
        val hookedReaction = app.zaxor.patches.shared.insertSafeReturnVoidHook(
            reactionInit,
            "invoke-static/range {p0 .. p0}, $READ_ONLY_CHATS->applyReactionPicker(Landroid/view/View;)V",
            "Zalo/ReadOnlyReactionPicker",
            0,
        )
        check(hookedReaction > 0)

        // 5. Hide quick-heart on media bubbles in locked chats (structurally resolved, zero R8 names).
        val quickHeart = ZaloReactionAndComposerAnchor.resolveChatRowQuickHeartMethod()
        val quickHeartFirst = checkNotNull(quickHeart.implementation).instructions.first()
        quickHeart.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, $READ_ONLY_CHATS->shouldHideQuickHeart()Z
                move-result v0
                if-eqz v0, :zaxor_native_quick_heart
                const/4 v0, 0x0
                return v0
            """.trimIndent(),
            ExternalLabel("zaxor_native_quick_heart", quickHeartFirst),
        )

        // 6. Hide call / video / invite buttons in chat header when locked.
        val actionBarBtn = ReadOnlyActionBarButtonFingerprint.method
        actionBarBtn.addInstructions(
            0,
            "invoke-static {p0, p1}, $READ_ONLY_CHATS->applyActionBarButton(Landroid/view/View;I)V",
        )

        registerHooks(
            PatchId.READ_ONLY_CHATS,
            inputBarInit, reactionInit, quickHeart, actionBarBtn,
        )
        attachZaxorSettings("attachReadOnlyChats")
    }
}
