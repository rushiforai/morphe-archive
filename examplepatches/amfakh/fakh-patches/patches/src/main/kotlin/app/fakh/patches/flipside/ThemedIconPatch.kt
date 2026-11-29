/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.flipside

import app.fakh.patches.flipside.shared.Constants.COMPATIBILITY_FLIPSIDE
import app.fakh.patches.shared.themedIconPatch

/** FlipSide has an adaptive icon without a monochrome layer, so a tilted cassette glyph is bundled as one. */
@Suppress("unused")
val flipsideThemedIconPatch = themedIconPatch(
    COMPATIBILITY_FLIPSIDE,
    folder = "flipside",
    icons = listOf("res/drawable-anydpi-v26/app_icon.xml"),
    background = "@drawable/app_icon_background",
    foreground = "@drawable/app_icon_foreground",
)
