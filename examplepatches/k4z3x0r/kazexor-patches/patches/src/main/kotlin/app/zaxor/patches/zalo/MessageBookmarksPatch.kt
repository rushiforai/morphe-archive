/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.patches.zalo

import app.morphe.patcher.patch.patch

internal val messageBookmarksPatch = patch {
    compatibleWith(ZALO_COMPATIBILITY)

    dependsOn(nativeSignaturePatch, chatInfoRowsPatch)
    extendWith(ZALO_EXTENSION_FILE)

    execute {
        registerApplied(PatchId.MESSAGE_BOOKMARKS, selfReportedHook = true)
        installSharedMessageMenuHook(PatchId.MESSAGE_BOOKMARKS)
        enableMessageMenuContributor("isBookmarksPatchApplied")
        registerChatInfoRowFeature(PatchId.MESSAGE_BOOKMARKS, MESSAGE_BOOKMARKS)
        attachZaxorSettings("attachMessageBookmarks")
    }
}
