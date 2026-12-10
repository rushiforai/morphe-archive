/*
 * Copyright (C) 2026 Doom (Doom-morphe-patches)
 * Copyright (C) 2026 Wagg13
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * Adaptado de Doom-morphe-patches (patches/src/main/kotlin/app/template/patches/
 * telegram/content/TelegramBypassChannelRestrictionsPatch.kt), com os alvos
 * localizados estruturalmente para o Telegraph (classes ofuscadas).
 *
 * Pontos cobertos:
 *  - getRestrictionReason(ArrayList)String → null: nenhuma restrição é reportada.
 *    Isso também libera checkCanOpenChat/showCantOpenAlert, que passam a não ver
 *    restrição e seguem o fluxo normal.
 *  - showSensitiveContent()Z → true: conteúdo sensível sempre visível.
 *
 * Além disso, MessageObject.isSensitive()/isHiddenSensitive() viram false e
 * todas as leituras de isRestrictedMessage viram false, corrigindo também
 * mensagens que já estavam marcadas no cache/banco.
 *
 * NÃO patchamos MessageObject.updateMessageText(): no Telegraph ele chama o
 * gerador de texto completo (5.5 mil instruções) e retornar cedo quebraria o
 * texto de todas as mensagens. Com getRestrictionReason() retornando null, o
 * ramo que troca o texto pela razão de restrição já não executa.
 *
 * Também NÃO patchamos checkCanOpenChat para "return true": esse método é quem
 * dispara o getMessages/apresentação do chat; ele já passa a liberar sozinho
 * quando getRestrictionReason() é null.
 */
package app.morphe.patches.telegraph

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode

private const val RESTRICTION_REASON = "Lorg/telegram/tgnet/TLRPC\$RestrictionReason;"
private const val CONTENT_SETTINGS = "Lorg/telegram/tgnet/tl/TL_account\$contentSettings;"

@Suppress("unused")
val channelRestrictionsPatch = bytecodePatch(
    name = "Bypass channel restrictions",
    description = "Allows opening, viewing and forwarding content from restricted and sensitive channels.",
    default = true
) {
    compatibleWith(TelegraphCompatibility.TELEGRAPH)

    // MessagesController.getRestrictionReason(ArrayList)String: único (ArrayList)String
    // que lê o campo reason de RestrictionReason.
    val getRestrictionReasonFingerprint = Fingerprint(
        returnType = "Ljava/lang/String;",
        parameters = listOf("Ljava/util/ArrayList;"),
        filters = listOf(
            fieldAccess(
                opcode = Opcode.IGET_OBJECT,
                definingClass = RESTRICTION_REASON,
                name = "reason",
            )
        ),
    )

    // MessagesController.showSensitiveContent()Z: único ()Z que lê sensitive_enabled
    // de TL_account$contentSettings.
    val showSensitiveContentFingerprint = Fingerprint(
        returnType = "Z",
        parameters = emptyList(),
        filters = listOf(
            fieldAccess(
                opcode = Opcode.IGET_BOOLEAN,
                definingClass = CONTENT_SETTINGS,
                name = "sensitive_enabled",
            )
        ),
    )

    // MessageObject.isSensitive()/isHiddenSensitive(): nomes preservados e únicos.
    val isSensitiveFingerprint = Fingerprint(
        name = "isSensitive",
        returnType = "Z",
        parameters = emptyList(),
    )
    val isHiddenSensitiveFingerprint = Fingerprint(
        name = "isHiddenSensitive",
        returnType = "Z",
        parameters = emptyList(),
    )

    execute {
        // 1. Nenhuma razão de restrição é reportada.
        getRestrictionReasonFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return-object v0
            """
        )

        // 2. Conteúdo sensível sempre visível.
        showSensitiveContentFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x1
                return v0
            """
        )

        // 3. Mensagens nunca são tratadas como sensíveis.
        listOf(isSensitiveFingerprint, isHiddenSensitiveFingerprint).forEach { fingerprint ->
            fingerprint.method.addInstructions(
                0,
                """
                    const/4 v0, 0x0
                    return v0
                """
            )
        }

        // 4. Leituras de isRestrictedMessage viram false, cobrindo mensagens já
        //    gravadas no banco/cache antes do patch. A classe do MessageObject é
        //    resolvida pelo fingerprint acima (a classe é ofuscada e muda por versão).
        val messageObjectClass = isSensitiveFingerprint.method.definingClass
        val restrictedReadFingerprint = Fingerprint(
            filters = listOf(
                fieldAccess(
                    opcode = Opcode.IGET_BOOLEAN,
                    definingClass = messageObjectClass,
                    name = "isRestrictedMessage",
                )
            ),
        )
        restrictedReadFingerprint.matchAllOrNull()?.forEach { match ->
            match.method.zeroBooleanFieldReads(messageObjectClass, "isRestrictedMessage")
        }
    }
}
