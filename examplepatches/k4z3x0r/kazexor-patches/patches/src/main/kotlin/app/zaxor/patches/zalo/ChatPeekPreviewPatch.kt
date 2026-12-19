/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// patches/src/main/kotlin/app/zaxor/patches/zalo/ChatPeekPreviewPatch.kt
// Kotlin / Morphe Patcher 2.x / Read-Only Liquid Glass Peek & Pop Chat Preview patch

package app.zaxor.patches.zalo

import app.morphe.patcher.patch.patch

internal val chatPeekPreviewPatch = patch {
    compatibleWith(ZALO_COMPATIBILITY)

    dependsOn(nativeSignaturePatch, offlineChatExporterPatch)
    extendWith(ZALO_EXTENSION_FILE)

    execute {
        registerApplied(PatchId.CHAT_PEEK_PREVIEW, selfReportedHook = true)
        installSharedConversationMenuHook(PatchId.CHAT_PEEK_PREVIEW)
        enableConversationMenuContributor("isChatPeekPreviewPatchApplied")
        attachZaxorSettings("attachChatPeekPreview")
    }
}
