/*
 * Copyright (C) 2026 Doom (Doom-morphe-patches)
 * Copyright (C) 2026 Wagg13
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * Adaptado de Doom-morphe-patches (patches/src/main/kotlin/app/template/patches/
 * telegram/content/TelegramVoiceToMusicPatch.kt):
 * https://github.com/Doom-morphe-patches
 *
 * A classe MessageObject é ofuscada (pn na 13.2.2.2), mas os métodos públicos
 * isVoice(), isMusic() e isVoiceMessage(Message) mantêm o nome e são únicos no
 * app — por isso o casamento é por nome + assinatura, sem fixar a classe.
 *
 * isVoice() → false: a UI de nota de voz deixa de ser usada.
 * isMusic() → true quando isVoiceMessage() for verdadeiro: a nota de voz passa
 * a tocar no player de música, com barra de progresso e reprodução em segundo
 * plano. É um recurso opcional (default = false).
 */
package app.morphe.patches.telegraph

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch

private const val MESSAGE_CLASS = "Lorg/telegram/tgnet/TLRPC\$Message;"

@Suppress("unused")
val voiceToMusicPatch = bytecodePatch(
    name = "Voice to music",
    description = "Plays voice notes in the full music player with a seek bar and background playback.",
    default = false
) {
    compatibleWith(TelegraphCompatibility.TELEGRAPH)

    val isVoiceFingerprint = Fingerprint(
        name = "isVoice",
        returnType = "Z",
        parameters = emptyList(),
    )

    val isMusicFingerprint = Fingerprint(
        name = "isMusic",
        returnType = "Z",
        parameters = emptyList(),
    )

    execute {
        isVoiceFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """
        )

        val match = isMusicFingerprint.match()
        val messageObjectClass = match.method.definingClass
        match.method.addInstructions(
            0,
            """
                iget-object v0, p0, $messageObjectClass->messageOwner:$MESSAGE_CLASS
                invoke-static { v0 }, $messageObjectClass->isVoiceMessage($MESSAGE_CLASS)Z
                move-result v0
                if-eqz v0, :not_voice
                const/4 v0, 0x1
                return v0
                :not_voice
                nop
            """
        )
    }
}
