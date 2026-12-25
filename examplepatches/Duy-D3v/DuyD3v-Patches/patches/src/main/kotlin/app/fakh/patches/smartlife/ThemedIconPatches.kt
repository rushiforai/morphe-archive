/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.smartlife

import app.fakh.patches.shared.themedIconPatch
import app.fakh.patches.smartlife.shared.Constants.COMPATIBILITY_SMARTLIFE

/** Smart Life has an adaptive icon without a monochrome layer, and its foreground is a white house on transparent, which tints as it is. */
@Suppress("unused")
val smartLifeThemedIconPatch = themedIconPatch(
    COMPATIBILITY_SMARTLIFE,
    folder = "smartlife",
    icons = listOf("res/mipmap-anydpi-v26/ic_launcher.xml"),
    bundled = emptyList(),
    background = "@drawable/android8backgroundicon",
    foreground = "@drawable/android8foregroundicon",
    monochrome = "@drawable/android8foregroundicon",
)
