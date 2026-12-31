/*
 * Copyright (C) 2026 toidicakhia
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package me.toidicakhia.patches.locket.chat

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.matchSingle
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import me.toidicakhia.patches.locket.LocketActivityResultFingerprint
import me.toidicakhia.patches.locket.LocketCategories
import me.toidicakhia.patches.locket.extra.locketExtraStringsPatch
import me.toidicakhia.patches.locket.requireLocalRegisters
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val EXPORT = "Lme/toidicakhia/extension/locket/chat/LocketChatExport;"

private object DirectConversationFingerprint : Fingerprint(
    definingClass = "Lkj4;",
    name = "a",
    parameters = listOf(
        "Ltf4;", "Ljava/lang/String;", "Ljava/lang/String;", "Lkotlin/jvm/functions/Function0;",
        "Lkotlin/jvm/functions/Function1;", "Ljava/lang/String;", "Ljava/lang/String;",
        "Lkotlin/jvm/functions/Function1;", "Z", "Ldc3;", "Z", "Z", "Z", "Ldc3;",
        "Ljava/lang/String;", "Z", "Z", "Z", "Lso6;", "I",
    ),
    returnType = "V",
)

private object GroupConversationFingerprint : Fingerprint(
    definingClass = "Ld97;",
    name = "a",
    parameters = listOf(
        "Ld87;", "Lkotlin/jvm/functions/Function0;", "Lkotlin/jvm/functions/Function1;",
        "Lkotlin/jvm/functions/Function1;", "Ljava/lang/String;", "Lso6;", "I",
    ),
    returnType = "V",
)

private object GroupConversationMapperFingerprint : Fingerprint(
    definingClass = "Lpb;",
    name = "invokeSuspend",
    parameters = listOf("Ljava/lang/Object;"),
    returnType = "Ljava/lang/Object;",
)

@Suppress("unused")
val locketChatExportPatch = patch(
    name = "Chat Export to TXT / JSON",
    description = "Save full direct and group chat logs to a TXT or JSON file. " +
        "Open a conversation and tap the export button to load older messages and choose where to save.",
    default = false,
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.CHAT)
    dependsOn(locketExtraStringsPatch)
    extendWith("extensions/extension.mpe")

    execute {
        DirectConversationFingerprint.matchSingle().method.bindChatExport("Ltf4;->h:Lzhc;", 4, 10)
        GroupConversationFingerprint.matchSingle().method.bindChatExport("Ld87;->p:Lzhc;", 2, 7)
        GroupConversationMapperFingerprint.matchSingle().method.captureGroupPagination()
        LocketActivityResultFingerprint.matchSingle().method.apply {
            requireLocalRegisters(this, 1, "Lp93;.onActivityResult")
            addInstructions(
                0,
                """
                    const v0, 0x4c54
                    if-ne p1, v0, :stock_activity_result
                    invoke-static/range {p0 .. p3}, $EXPORT->onActivityResult(Landroid/app/Activity;IILandroid/content/Intent;)V
                    return-void
                    :stock_activity_result
                    nop
                """.trimIndent(),
            )
        }
    }
}

private fun MutableMethod.bindChatExport(stateField: String, viewModel: Int, composer: Int) {
    val body = instructions.toList()
    val index = body.indexOfFirst {
        it.opcode == Opcode.IGET_OBJECT && (it as ReferenceInstruction).reference.toString() == stateField
    }
    val state = body.getOrNull(index) as? TwoRegisterInstruction
    if (state?.registerB != viewModel || body.getOrNull(index - 1)?.opcode != Opcode.IF_EQZ) {
        throw PatchException("Chat export: unexpected conversation composition.")
    }
    // Inside the restart group and after the skip branch, with both arguments live.
    addInstruction(index, "invoke-static {v$viewModel, v$composer}, $EXPORT->bind(Ljava/lang/Object;Ljava/lang/Object;)V")
}

private fun MutableMethod.captureGroupPagination() {
    val body = instructions.toList()
    val exhausted = body.indices.singleOrNull {
        body[it].opcode == Opcode.IGET_BOOLEAN &&
            (body[it] as ReferenceInstruction).reference.toString() == "Lt77;->g:Z"
    } ?: throw PatchException("Chat export: expected the group exhaustion check.")
    val row = (body[exhausted] as TwoRegisterInstruction).registerB
    val constructor = (exhausted + 1 until body.size).firstOrNull {
        (body[it] as? ReferenceInstruction)?.reference?.toString() ==
            "Lz07;-><init>(Lcb7;Ljava/util/List;ZZLhx3;ZI)V"
    } ?: throw PatchException("Chat export: expected the populated group state.")
    val state = (body[constructor] as? RegisterRangeInstruction)?.startRegister
        ?: throw PatchException("Chat export: unexpected group state registers.")
    if (row != 6 || state != 12 || body.getOrNull(constructor + 1)?.opcode != Opcode.GOTO_16) {
        throw PatchException("Chat export: unexpected group paging state.")
    }
    addInstruction(
        constructor + 1,
        "invoke-static {v$state, v$row}, $EXPORT->rememberGroupPage(Ljava/lang/Object;Ljava/lang/Object;)V",
    )
}
