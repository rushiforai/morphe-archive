/*
 * Copyright (C) 2026 Doom (Doom-morphe-patches)
 * Copyright (C) 2026 Wagg13
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * Adaptado de Doom-morphe-patches (patches/src/main/kotlin/app/template/patches/
 * telegram/content/TelegramDownloadBoostPatch.kt):
 * https://github.com/Doom-morphe-patches
 *
 * FileLoadOperation.updateParams()V distribui os parâmetros iniciais de
 * download. Reescrevemos o corpo com valores maiores:
 *   downloadChunkSizeBig    = 1 MB (0x100000) — menos round-trips
 *   maxDownloadRequests     = 12  — conexões MTProto paralelas
 *   maxDownloadRequestsBig  = 12  — idem para arquivos grandes
 *   maxCdnParts             = 2000 — 2000 × 1 MB de limite efetivo via CDN
 * A classe e os quatro campos não são ofuscados no Telegraph 13.2.2.2.
 */
package app.morphe.patches.telegraph

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch

@Suppress("unused")
val downloadBoostPatch = bytecodePatch(
    name = "Download speed boost",
    description = "Uses larger download chunks and more parallel connections to speed up downloads.",
    default = true
) {
    compatibleWith(TelegraphCompatibility.TELEGRAPH)

    val updateParamsFingerprint = Fingerprint(
        definingClass = "Lorg/telegram/messenger/FileLoadOperation;",
        name = "updateParams",
        returnType = "V",
        parameters = emptyList(),
    )

    execute {
        updateParamsFingerprint.method.addInstructions(
            0,
            """
                const/high16 v0, 0x100000
                iput v0, p0, Lorg/telegram/messenger/FileLoadOperation;->downloadChunkSizeBig:I
                const/16 v0, 0xC
                iput v0, p0, Lorg/telegram/messenger/FileLoadOperation;->maxDownloadRequests:I
                iput v0, p0, Lorg/telegram/messenger/FileLoadOperation;->maxDownloadRequestsBig:I
                const/16 v0, 0x7D0
                iput v0, p0, Lorg/telegram/messenger/FileLoadOperation;->maxCdnParts:I
                return-void
            """
        )
    }
}
