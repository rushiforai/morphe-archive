/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.facer

import app.fakh.patches.facer.shared.Constants.COMPATIBILITY_FACER_PHONE
import app.fakh.patches.shared.themedIconPatch

/** Facer's adaptive icon only has a background layer and no monochrome layer, so its F mark is bundled as one. */
@Suppress("unused")
val facerThemedIconPatch = themedIconPatch(
    COMPATIBILITY_FACER_PHONE,
    folder = "facer",
    icons = listOf(
        "res/mipmap-anydpi-v26/ic_launcher_facer_adaptive.xml",
        "res/mipmap-anydpi-v26/ic_launcher_facer_adaptive_round.xml",
    ),
    background = "@mipmap/ic_launcher_facer_adaptive_background",
    foreground = "@android:color/transparent",
)
