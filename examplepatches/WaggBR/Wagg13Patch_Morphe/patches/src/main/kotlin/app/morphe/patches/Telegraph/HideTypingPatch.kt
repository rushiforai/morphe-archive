/*
 * Copyright (C) 2026 Doom (Doom-morphe-patches)
 * Copyright (C) 2026 Wagg13
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * Adaptado de Doom-morphe-patches (patches/src/main/kotlin/app/template/patches/
 * telegram/ghost/TelegramHideTypingPatch.kt):
 * https://github.com/Doom-morphe-patches
 *
 * O indicador de "digitando" é enviado por vários delegates/implementações de
 * needSendTyping()V (ChatActivityEnterView, stories, gifts…). O nome do método
 * é preservado no Telegraph (as classes são ofuscadas, o método não), então o
 * fingerprint casa por nome + assinatura. A declaração abstrata da interface
 * não tem corpo e é ignorada. O sendTyping() do Telegram Plus não existe aqui.
 */
package app.morphe.patches.telegraph

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch

@Suppress("unused")
val hideTypingPatch = bytecodePatch(
    name = "Hide typing indicator",
    description = "Hides your typing indicator from other users in all chats.",
    default = true
) {
    compatibleWith(TelegraphCompatibility.TELEGRAPH)

    val needSendTypingFingerprint = Fingerprint(
        name = "needSendTyping",
        returnType = "V",
        parameters = emptyList(),
    )

    execute {
        val matches = needSendTypingFingerprint.matchAllOrNull()
            ?: throw PatchException("No needSendTyping()V method found")

        var patched = 0
        matches.forEach { match ->
            if (match.method.implementation != null) {
                match.method.addInstructions(0, "return-void")
                patched++
            }
        }
        if (patched == 0) {
            throw PatchException("No needSendTyping()V implementation found")
        }
    }
}
