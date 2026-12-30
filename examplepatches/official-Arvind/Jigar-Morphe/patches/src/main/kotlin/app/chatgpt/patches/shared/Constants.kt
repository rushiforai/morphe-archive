/*
 * Copyright (C) 2026 Lokesh Sparrow
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Modified for Jigar Morphe, 2026-12-18 (see NOTICE).
 */

package app.chatgpt.patches.shared

import app.morphe.patcher.patch.*

/**
 * ChatGPT ships as a split bundle (arm64, armv7, x86, x86_64). 1.2026.328 (versionCode 2632814) is the build this
 * was read from.
 *
 * Ads arrive inside the conversation stream (no separate ad host) as "ad units" that hold one or more ad cards,
 * and on the Free and Go plans only. The app calls Play Integrity at sign-in, but a re-signed build signed in and
 * chatted on 2026-11-29, so the server does not enforce it today.
 */
object Constants {
    const val PACKAGE = "com.openai.chatgpt"

    val COMPATIBILITY_CHATGPT = Compatibility(
        name = "ChatGPT",
        packageName = PACKAGE,
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x10A37F,
        targets = listOf(
            AppTarget(version = "1.2026.335"),
            AppTarget(version = "1.2026.342"),
            AppTarget(version = null, isExperimental = true),
        ),
    )
}
