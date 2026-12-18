/*
 * Copyright (C) 2026 Wagg13
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * graphmessenger/misc/timedmedia/{KeepTimedMediaPatch,Fingerprints}.kt):
 *
 * Além de forçar os booleanos que classificam a mídia como "temporária"
 * (isSecretMedia/isVoiceOnce/isRoundOnce/needDrawBluredPreview/
 * shouldEncryptPhotoOrVideo), também impede que o app envie o recibo de
 * leitura de mídia temporária. Sem isso, o servidor apaga a mídia logo depois
 * de aberta — os booleanos sozinhos não bastam para "manter" a mídia.
 *
 * O complemento de SecretMediaViewer.closePhoto (zerar a leitura do campo
 * patches/telegram/content/TelegramAntiDisappearingMediaPatch.kt) e evita o
 * callback de destruição local ao fechar o visualizador.
 */
package app.morphe.patches.telegraph

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.newInstance
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.telegraph.signature.spoofSignaturePatch
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

private const val SECRET_MEDIA_VIEWER_CLASS = "Lorg/telegram/ui/SecretMediaViewer;"
private const val MESSAGE_CLASS = "Lorg/telegram/tgnet/TLRPC\$Message;"
private const val MESSAGE_MEDIA_CLASS = "Lorg/telegram/tgnet/TLRPC\$MessageMedia;"
private const val MEDIA_TIMER_FIELD = "ttl_seconds"

// Os métodos de MessageObject mantêm o nome original (só a classe é ofuscada: sl na 13.0.2.0) e
// cada nome abaixo existe em uma única classe, então o casamento é por nome + assinatura.
// Na 13.0.2.0 há dois overloads de isSecretMedia e de shouldEncryptPhotoOrVideo; o overload
// sem parâmetros de shouldEncryptPhotoOrVideo só delega para o (I, Message), que é o patchado.
@Suppress("unused")
val keepTimedMediaPatch = bytecodePatch(
    name = "Keep timed media",
    description = "Stops photos, videos and voice messages with a timer from self-destructing after you open them.",
    default = true
) {
    compatibleWith(TelegraphCompatibility.TELEGRAPH)
    dependsOn(spoofSignaturePatch)

    val messageParam = MESSAGE_CLASS

    val fingerprints = listOf(
        Fingerprint(name = "isSecretMedia", returnType = "Z", parameters = listOf()),
        Fingerprint(name = "isSecretMedia", returnType = "Z", parameters = listOf(messageParam)),
        Fingerprint(name = "isSecretPhotoOrVideo", returnType = "Z", parameters = listOf(messageParam)),
        Fingerprint(name = "shouldEncryptPhotoOrVideo", returnType = "Z", parameters = listOf("I", messageParam)),
        // Em 13.4.6.2 existe também ChatActivityEnterView.isVoiceOnce()Z (campo voiceOnce),
        // não relacionado a mídia temporária. O método do MessageObject chama isVoice()Z.
        Fingerprint(
            name = "isVoiceOnce",
            returnType = "Z",
            parameters = listOf(),
            filters = listOf(methodCall(name = "isVoice", returnType = "Z")),
        ),
        Fingerprint(name = "isRoundOnce", returnType = "Z", parameters = listOf()),
        Fingerprint(name = "needDrawBluredPreview", returnType = "Z", parameters = listOf()),
    )

    // MessagesController.markMessageContentAsRead(MessageObject): monta as requisições de
    // "conteúdo lido" (TL_messages_readMessageContents / TL_channels_readMessageContents).
    val markMessageContentAsReadFingerprint = Fingerprint(
        returnType = "V",
        parameters = listOf("L"),
        filters = listOf(
            newInstance("Lorg/telegram/tgnet/TLRPC\$TL_channels_readMessageContents;"),
            newInstance("Lorg/telegram/tgnet/TLRPC\$TL_messages_readMessageContents;"),
        ),
    )

    // SecretMediaViewer.closePhoto(Z,Z)Z lê o campo onClose para disparar a destruição local.
    val secretMediaViewerCloseFingerprint = Fingerprint(
        definingClass = SECRET_MEDIA_VIEWER_CLASS,
        name = "closePhoto",
        filters = listOf(
            fieldAccess(
                opcode = Opcode.IGET_OBJECT,
                definingClass = SECRET_MEDIA_VIEWER_CLASS,
                name = "onClose",
            )
        ),
    )

    execute {
        fingerprints.forEach {
            it.method.addInstructions(
                0,
                """
                    const/4 v0, 0x0
                    return v0
                """
            )
        }

        // Não envia o recibo de leitura para mídia temporária, para o servidor não apagá-la.
        markMessageContentAsReadFingerprint.match().let { match ->
            val messageObject = match.method.parameterTypes.first()
            match.method.addInstructionsWithLabels(
                0,
                """
                    iget-object v0, p1, $messageObject->messageOwner:$MESSAGE_CLASS
                    iget-object v0, v0, $MESSAGE_CLASS->media:$MESSAGE_MEDIA_CLASS
                    if-eqz v0, :send_read
                    iget v0, v0, $MESSAGE_MEDIA_CLASS->$MEDIA_TIMER_FIELD:I
                    if-eqz v0, :send_read
                    return-void
                """,
                ExternalLabel("send_read", match.method.getInstruction(0)),
            )
        }

        // Não dispara o callback de destruição local ao fechar o visualizador de mídia secreta.
        secretMediaViewerCloseFingerprint.matchOrNull()?.method?.let { method ->
            val indices = method.implementation!!.instructions.mapIndexedNotNull { index, instruction ->
                val reference = (instruction as? ReferenceInstruction)?.reference as? FieldReference
                if (instruction.opcode == Opcode.IGET_OBJECT &&
                    reference?.definingClass == SECRET_MEDIA_VIEWER_CLASS &&
                    reference.name == "onClose"
                ) index else null
            }
            indices.reversed().forEach { index ->
                val register = method.getInstruction<OneRegisterInstruction>(index).registerA
                method.replaceInstruction(index, "const/4 v$register, 0x0")
            }
        }
    }
}
