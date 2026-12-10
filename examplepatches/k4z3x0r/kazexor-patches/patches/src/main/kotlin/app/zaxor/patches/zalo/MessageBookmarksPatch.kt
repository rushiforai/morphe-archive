/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.patches.zalo

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.patch

@Suppress("unused")
val messageBookmarksPatch = patch(
    name = "Message bookmarks",
    description = "Adds unlimited private local message bookmarking from the message long-press menu with a searchable Bookmarks Vault in Zaxor Settings and Chat Info (no 3-pin limit, never synced to cloud).",
    default = true,
) {
    compatibleWith(Compatibility(
        name = "Zalo",
        packageName = "com.zing.zalo",
        description = "Fast and reliable messaging, HD voice and video calls, file sharing, and social moments.",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0068FF,
        targets = listOf(AppTarget(version = "26.12.01", minSdk = 32), AppTarget(version = null, minSdk = 26, isExperimental = true)),
    ))

    dependsOn(nativeSignaturePatch, chatInfoRowsPatch)
    extendWith("extensions/zalo.mpe")

    execute {
        registerApplied(PatchId.MESSAGE_BOOKMARKS, selfReportedHook = true)
        installSharedMessageMenuHook(PatchId.MESSAGE_BOOKMARKS)
        enableMessageMenuContributor("isBookmarksPatchApplied")
        registerChatInfoRowFeature(PatchId.MESSAGE_BOOKMARKS, MESSAGE_BOOKMARKS)
        attachZaxorSettings("attachMessageBookmarks")
    }
}
