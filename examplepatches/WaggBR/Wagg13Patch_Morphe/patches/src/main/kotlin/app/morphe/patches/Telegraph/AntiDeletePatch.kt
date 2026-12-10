/*
 * Copyright (C) 2026 Doom (Doom-morphe-patches)
 * Copyright (C) 2026 HushTelegram contributors
 * Copyright (C) 2026 Wagg13
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * Adaptado de Doom-morphe-patches (patches/src/main/kotlin/app/template/patches/
 * telegram/content/TelegramAntiDeletePatch.kt), com a localização dos alvos
 * reescrita para o Telegraph, cujas classes são ofuscadas.
 *
 * No Telegram, as mensagens apagadas por OUTRAS pessoas chegam como
 * TL_updateDeleteMessages / TL_updateDeleteChannelMessages e são processadas
 * pelo laço de updates (MessagesController.processUpdateArray). A exclusão
 * feita pelo PRÓPRIO usuário não passa por esse laço: ela apaga direto no
 * storage antes de enviar a requisição.
 *
 * Aqui o laço de updates é encontrado sem nome de classe/método: é o único
 * método que lê as duas listas `messages` desses dois updates. Os dois
 * `ArrayList.addAll` que copiam os IDs para a lista de exclusão viram `nop`,
 * de modo que o laço nunca apaga o que veio do servidor — mas a exclusão
 * local do usuário continua funcionando.
 *
 * Também bloqueamos deleteMessagesByPush (único método (J,J,ArrayList)V que
 * chama getMessagesStorage), usado pelo PushListenerController para apagar
 * mensagens por push — o mesmo alvo do patch do Doom.
 */
package app.morphe.patches.telegraph

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val USER_DELETE = "Lorg/telegram/tgnet/tl/TL_update\$TL_updateDeleteMessages;"
private const val CHANNEL_DELETE = "Lorg/telegram/tgnet/tl/TL_update\$TL_updateDeleteChannelMessages;"

@Suppress("unused")
val antiDeletePatch = bytecodePatch(
    name = "Anti-delete messages",
    description = "Keeps messages that other people delete, while your own deletes still work.",
    default = true
) {
    compatibleWith(TelegraphCompatibility.TELEGRAPH)

    // MessagesController.processUpdateArray: único método que lê as duas listas de mensagens
    // apagadas, de TL_updateDeleteMessages e TL_updateDeleteChannelMessages.
    val updateLoopFingerprint = Fingerprint(
        returnType = "Z",
        filters = listOf(
            fieldAccess(
                opcode = Opcode.IGET_OBJECT,
                definingClass = USER_DELETE,
                name = "messages",
            ),
            fieldAccess(
                opcode = Opcode.IGET_OBJECT,
                definingClass = CHANNEL_DELETE,
                name = "messages",
            ),
        ),
    )

    // deleteMessagesByPush: dentre os métodos (J,J,ArrayList)V, é o único que chama
    // getMessagesStorage() para agendar a exclusão no storage.
    val pushDeleteFingerprint = Fingerprint(
        returnType = "V",
        parameters = listOf("J", "J", "Ljava/util/ArrayList;"),
        filters = listOf(methodCall(name = "getMessagesStorage")),
    )

    execute {
        // 1. Não deixa o laço de updates coletar os IDs das deleções do servidor.
        val updateLoop = updateLoopFingerprint.method
        val instructions = updateLoop.implementation!!.instructions
        val deleteReads = instructions.indices.filter { index ->
            val instruction = instructions[index]
            val reference = (instruction as? ReferenceInstruction)?.reference as? FieldReference
            instruction.opcode == Opcode.IGET_OBJECT &&
                reference?.name == "messages" &&
                (reference.definingClass == USER_DELETE || reference.definingClass == CHANNEL_DELETE)
        }
        if (deleteReads.isEmpty()) {
            throw PatchException("No delete update messages read found")
        }

        deleteReads.reversed().forEach { index ->
            val next = updateLoop.getInstruction<ReferenceInstruction>(index + 1)
            val call = next.reference as? MethodReference
            if (call?.definingClass != "Ljava/util/ArrayList;" || call.name != "addAll") {
                throw PatchException("Delete update messages are no longer collected with ArrayList.addAll")
            }
            updateLoop.replaceInstruction(index + 1, "nop")
        }

        // 2. Bloqueia a exclusão disparada por push (PushListenerController -> deleteMessagesByPush).
        pushDeleteFingerprint.method.addInstructions(0, "return-void")
    }
}
