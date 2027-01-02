/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package me.toidicakhia.patches.claude.system

import me.toidicakhia.patches.shared.Constants.CLAUDE_COMPATIBILITY
import me.toidicakhia.patches.shared.Constants.CLAUDE_XAPK_COMPATIBILITY
import me.toidicakhia.patches.shared.disablePlayStoreUpdatesPatch

/**
 * Sets the manifest `android:versionCode` to `Int.MAX_VALUE` so Google Play
 * never overwrites the patched Claude with a stock update, while spoofing
 * every in-app `PackageInfo` version-code lookup back to the genuine code.
 * Build-time only (not toggleable at runtime), opt-in.
 *
 * Adapted from the Locket/W3Schools variants of this patch in this repository.
 */
@Suppress("unused")
val claudeDisablePlayStoreUpdatesPatch = disablePlayStoreUpdatesPatch(
    name = "Disable Play Store auto-updates",
    description = "Sets manifest android:versionCode to Int.MAX_VALUE so Google Play " +
        "never overwrites patched Claude, while returning the genuine versionCode " +
        "inside the app. Applied at APK build time (not runtime-toggleable).",
    default = false,
    compatibilities = listOf(CLAUDE_COMPATIBILITY, CLAUDE_XAPK_COMPATIBILITY),
    packageName = "com.anthropic.claude",
    mainActivityType = "Lcom/anthropic/claude/mainactivity/MainActivity;",
    helperMethodPrefix = "claude",
)
