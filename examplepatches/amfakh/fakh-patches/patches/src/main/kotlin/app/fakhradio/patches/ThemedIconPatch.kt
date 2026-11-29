/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakhradio.patches

import app.fakh.patches.shared.themedIconPatch
import app.fakhradio.patches.shared.Constants.COMPATIBILITY_RADIO_ID

/** Radio Indonesia has an adaptive icon without a monochrome layer, so the retro radio and flag are bundled as one. */
@Suppress("unused")
val radioThemedIconPatch = themedIconPatch(
    COMPATIBILITY_RADIO_ID,
    folder = "radio",
    icons = listOf("res/mipmap-anydpi-v26/ic_launcher.xml"),
    background = "@drawable/ic_launcher_background",
    foreground = "@drawable/ic_launcher_foreground",
)
