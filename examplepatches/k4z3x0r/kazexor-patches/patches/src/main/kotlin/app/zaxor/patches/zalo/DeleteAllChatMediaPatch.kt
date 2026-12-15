/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/zalo/DeleteAllChatMediaPatch.kt
// Kotlin / Morphe Patcher 2.x / Clean-room 1-Tap Delete All Chat Media & Per-Chat Media Sweeper

package app.zaxor.patches.zalo

import app.morphe.patcher.patch.patch

internal val deleteAllChatMediaPatch = patch {
    compatibleWith(ZALO_COMPATIBILITY)

    dependsOn(nativeSignaturePatch, chatInfoRowsPatch)
    extendWith(ZALO_EXTENSION_FILE)

    execute {
        registerApplied(PatchId.DELETE_ALL_CHAT_MEDIA)

        // 1. Conversation long-press menu in Messages tab.
        installSharedConversationMenuHook(PatchId.DELETE_ALL_CHAT_MEDIA)
        enableConversationMenuContributor("isChatMediaPurgerPatchApplied")

        // 2. Chat Info ("Options") screen row.
        registerChatInfoRowFeature(PatchId.DELETE_ALL_CHAT_MEDIA, CHAT_MEDIA_PURGER)

        attachZaxorSettings("attachDeleteAllChatMedia")
    }
}
