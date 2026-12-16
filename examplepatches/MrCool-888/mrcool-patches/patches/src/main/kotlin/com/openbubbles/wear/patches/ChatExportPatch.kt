package com.openbubbles.wear.patches

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction35c
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction3rc
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction35c
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction3rc
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference

private const val CHAT_SETTINGS = "Lcom/localob/messaging/app/messaging/ChatSettingsScreenKt;"
private const val CHAT = "Lcom/localob/messaging/backend/domain/Chat;"
private const val COMPOSER = "Landroidx/compose/runtime/Composer;"
private val pinSwitch = ImmutableMethodReference(CHAT_SETTINGS, "PinSwitch", listOf(CHAT, COMPOSER, "I"), "V")
private val exportRow = ImmutableMethodReference(
    "Lcom/openbubbles/wear/patch/ChatExportActivity;", "settingRow", listOf(CHAT, COMPOSER), "V",
)

internal fun BytecodePatchContext.addChatExportRow() {
    if (classDefBy(exportRow.definingClass).methods.none { it == exportRow }) {
        throw PatchException("The chat export extension is missing its settings row")
    }
    val section = mutableClassDefBy(CHAT_SETTINGS).methods.singleOrNull {
        it.name == "ChatSettingsScreen\$lambda\$43\$0\$4" &&
            it.parameterTypes.firstOrNull() == CHAT && it.parameterTypes.getOrNull(4) == COMPOSER
    }?.implementation ?: throw PatchException("The conversation settings section is missing")
    val index = section.instructions.indices.singleOrNull {
        (section.instructions[it] as? ReferenceInstruction)?.reference == pinSwitch
    } ?: throw PatchException("Expected one Pin Switch in conversation settings")

    // The native Pin row receives the current chat and composer in its first two registers.
    val invocation = when (val instruction = section.instructions[index]) {
        is Instruction35c -> {
            if (instruction.opcode != Opcode.INVOKE_STATIC || instruction.registerCount != 3) {
                throw PatchException("Unexpected conversation settings row registers")
            }
            BuilderInstruction35c(Opcode.INVOKE_STATIC, 2, instruction.registerC, instruction.registerD, 0, 0, 0, exportRow)
        }
        is Instruction3rc -> {
            if (instruction.opcode != Opcode.INVOKE_STATIC_RANGE || instruction.registerCount != 3) {
                throw PatchException("Unexpected conversation settings row register range")
            }
            BuilderInstruction3rc(Opcode.INVOKE_STATIC_RANGE, instruction.startRegister, 2, exportRow)
        }
        else -> throw PatchException("Unexpected conversation settings row invocation")
    }
    section.addInstruction(index + 1, invocation)
}
