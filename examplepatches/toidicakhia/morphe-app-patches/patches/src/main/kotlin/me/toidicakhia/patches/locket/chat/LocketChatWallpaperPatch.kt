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
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction21c
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import me.toidicakhia.patches.locket.LocketCategories
import me.toidicakhia.patches.locket.LocketMainApplicationOnCreateFingerprint
import me.toidicakhia.patches.locket.extra.locketExtraMenuPatch
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val WALLPAPER = "Lme/toidicakhia/extension/locket/chat/LocketChatWallpaper;"
private const val LAZY_COLUMN = "Lggh;->j(La5a;Lgz8;Ld3b;ZLfs0;Lni1;Ly06;ZLs1b;Lo34;" +
    "Lkotlin/jvm/functions/Function1;Lso6;II)V"
private const val MESSAGES = "Lz07;->b:Ljava/util/List;"

private object ConversationMessagesFingerprint : Fingerprint(
    definingClass = "Lhu7;",
    name = "f",
    parameters = List(4) { "Ljava/lang/Object;" },
    returnType = "Ljava/lang/Object;",
    strings = listOf("conversation-messages"),
)

private object DirectConversationMessagesFingerprint : Fingerprint(
    definingClass = "Lwi4;",
    name = "f",
    parameters = List(4) { "Ljava/lang/Object;" },
    returnType = "Ljava/lang/Object;",
    strings = listOf("conversation-messages"),
)

private object ConversationSheetFingerprint : Fingerprint(
    definingClass = "Ld97;",
    name = "e",
    parameters = listOf(
        "Lz07;", "Ljava/util/Map;", "Z", "Lkotlin/jvm/functions/Function1;",
        "Lkotlin/jvm/functions/Function1;", "Lkotlin/jvm/functions/Function0;",
        "Lkotlin/jvm/functions/Function2;", "Ljava/lang/String;", "Lkotlin/jvm/functions/Function0;",
        "Lkotlin/jvm/functions/Function0;", "Lkotlin/jvm/functions/Function0;", "Lw37;",
        "Lkotlin/jvm/functions/Function2;", "Z", "Ljava/lang/String;", "Lso6;", "I", "I",
    ),
    returnType = "V",
)

@Suppress("unused")
val locketChatWallpaperPatch = patch(
    name = "Chat Wallpaper Background",
    description = "Set a custom image, AMOLED black, or the conversation's latest snap as a blurred " +
        "chat wallpaper in Locket Extra.",
    default = false,
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.CHAT)
    dependsOn(locketExtraMenuPatch)
    extendWith("extensions/extension.mpe")

    execute {
        ConversationMessagesFingerprint.matchSingle().method.hookConversationWallpaper()
        DirectConversationMessagesFingerprint.matchSingle().method.hookDirectConversationWallpaper()
        ConversationSheetFingerprint.matchSingle().method.hookConversationSheetWallpaper()
        LocketMainApplicationOnCreateFingerprint.matchSingle().method.addInstruction(
            1, "invoke-static {}, $WALLPAPER->markApplied()V",
        )
    }
}

internal fun MutableMethod.hookConversationWallpaper() {
    val body = instructions.toList()
    val tag = body.indices.singleOrNull {
        val instruction = body[it] as? Instruction21c
        instruction?.opcode == Opcode.CONST_STRING && instruction.registerA == 4 &&
            (instruction.reference as? StringReference)?.string == "conversation-messages"
    } ?: throw PatchException("Chat wallpaper: conversation message list tag missing.")
    val result = body.getOrNull(tag + 2) as? OneRegisterInstruction
    val column = body.singleOrNull { (it as? ReferenceInstruction)?.reference?.toString() == LAZY_COLUMN }
        as? RegisterRangeInstruction
    if (implementation?.registerCount != 40 ||
        (body.getOrNull(tag + 1) as? ReferenceInstruction)?.reference?.toString() !=
        "Ledh;->g0(La5a;Ljava/lang/String;)La5a;" ||
        result?.opcode != Opcode.MOVE_RESULT_OBJECT || result.registerA != 16 ||
        column?.startRegister != 16 || column.opcode != Opcode.INVOKE_STATIC_RANGE
    ) {
        throw PatchException("Chat wallpaper: unexpected conversation message list.")
    }

    // v12 is the current Z07 state. v1 is overwritten by the alignment singleton next.
    addInstructions(
        tag + 3,
        """
            iget-object v1, v12, $MESSAGES
            move-object/from16 v4, v16
            invoke-static {v4, v1}, $WALLPAPER->background(Ljava/lang/Object;Ljava/util/List;)Ljava/lang/Object;
            move-result-object v16
            check-cast v16, La5a;
        """.trimIndent(),
    )
}

internal fun MutableMethod.hookDirectConversationWallpaper() {
    val body = instructions.toList()
    val tag = body.indices.singleOrNull {
        val instruction = body[it] as? Instruction21c
        instruction?.opcode == Opcode.CONST_STRING && instruction.registerA == 6 &&
            (instruction.reference as? StringReference)?.string == "conversation-messages"
    } ?: throw PatchException("Chat wallpaper: direct message list tag missing.")
    val result = body.getOrNull(tag + 2) as? OneRegisterInstruction
    val column = body.singleOrNull { (it as? ReferenceInstruction)?.reference?.toString() == LAZY_COLUMN }
        as? RegisterRangeInstruction
    if (implementation?.registerCount != 31 ||
        (body.getOrNull(tag + 1) as? ReferenceInstruction)?.reference?.toString() !=
        "Ledh;->g0(La5a;Ljava/lang/String;)La5a;" ||
        result?.opcode != Opcode.MOVE_RESULT_OBJECT || result.registerA != 20 ||
        column?.startRegister != 5 || column.opcode != Opcode.INVOKE_STATIC_RANGE
    ) {
        throw PatchException("Chat wallpaper: unexpected direct conversation message list.")
    }

    // v0 is the direct conversation lambda; v6/v7 are overwritten before they are read again.
    addInstructions(
        tag + 3,
        """
            move-object/from16 v6, v20
            iget-object v7, v0, Lwi4;->a:Lqi4;
            iget-object v7, v7, Lqi4;->a:Ldg4;
            iget-object v7, v7, Ldg4;->a:Ljava/util/List;
            invoke-static {v6, v7}, $WALLPAPER->background(Ljava/lang/Object;Ljava/util/List;)Ljava/lang/Object;
            move-result-object v20
            check-cast v20, La5a;
        """.trimIndent(),
    )
}

internal fun MutableMethod.hookConversationSheetWallpaper() {
    val body = instructions.toList()
    val index = body.indices.singleOrNull {
        (body[it] as? ReferenceInstruction)?.reference?.toString() == LAZY_COLUMN
    } ?: throw PatchException("Chat wallpaper: conversation sheet message list missing.")
    val column = body[index] as? RegisterRangeInstruction
    if (implementation?.registerCount != 85 || column?.opcode != Opcode.INVOKE_STATIC_RANGE ||
        column.startRegister != 0
    ) {
        throw PatchException("Chat wallpaper: unexpected conversation sheet message list.")
    }

    // p0 is the conversation state. Restore the lazy list's zero argument after using v3.
    addInstructions(
        index,
        """
            move-object/from16 v3, p0
            iget-object v3, v3, $MESSAGES
            invoke-static {v0, v3}, $WALLPAPER->background(Ljava/lang/Object;Ljava/util/List;)Ljava/lang/Object;
            move-result-object v0
            check-cast v0, La5a;
            const/4 v3, 0x0
        """.trimIndent(),
    )
}
