/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.patches.zalo

import app.morphe.patcher.patch.patch

internal val saveStickerPatch = patch {
    compatibleWith(ZALO_COMPATIBILITY)

    dependsOn(nativeSignaturePatch)
    extendWith(ZALO_EXTENSION_FILE)

    execute {
        registerApplied(PatchId.SAVE_STICKER_GIF, selfReportedHook = true)
        installSharedMessageMenuHook(PatchId.SAVE_STICKER_GIF)
        enableMessageMenuContributor("isSaveStickerPatchApplied")
        attachZaxorSettings("attachSaveSticker")
    }
}
