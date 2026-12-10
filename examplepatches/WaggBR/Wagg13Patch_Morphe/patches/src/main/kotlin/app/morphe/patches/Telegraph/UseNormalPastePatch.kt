/*
 * Copyright (C) 2026 Doom (Doom-morphe-patches)
 * Copyright (C) 2026 Wagg13
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * Adaptado de Doom-morphe-patches (patches/src/main/kotlin/app/template/patches/
 * telegram/content/TelegramDisableRichHtmlPastePatch.kt):
 * https://github.com/Doom-morphe-patches
 *
 * ChatActivityEnterView.handleRichHtmlPaste()Z é o handler que transforma HTML
 * colado em texto rico. A classe e o método não são ofuscados no Telegraph, e
 * retornar false faz o app cair no caminho de colagem normal.
 */
package app.morphe.patches.telegraph

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch

@Suppress("unused")
val useNormalPastePatch = bytecodePatch(
    name = "Use normal paste",
    description = "Lets you paste copied text normally, including formatted text, instead of the app's special paste handling.",
    default = true
) {
    compatibleWith(TelegraphCompatibility.TELEGRAPH)

    val handleRichHtmlPasteFingerprint = Fingerprint(
        definingClass = "Lorg/telegram/ui/Components/ChatActivityEnterView;",
        name = "handleRichHtmlPaste",
        returnType = "Z",
        parameters = emptyList(),
    )

    execute {
        handleRichHtmlPasteFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """
        )
    }
}
