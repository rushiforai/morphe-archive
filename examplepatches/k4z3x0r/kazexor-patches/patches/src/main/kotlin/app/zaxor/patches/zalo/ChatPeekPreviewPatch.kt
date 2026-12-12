/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/zalo/ChatPeekPreviewPatch.kt
// Kotlin / Morphe Patcher 2.x / Clean-room Read-Only Liquid Glass Peek & Pop Chat Preview patch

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
