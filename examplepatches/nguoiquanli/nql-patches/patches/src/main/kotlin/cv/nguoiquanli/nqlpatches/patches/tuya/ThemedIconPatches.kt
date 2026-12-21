/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package cv.nguoiquanli.nqlpatches.patches.tuya

import cv.nguoiquanli.nqlpatches.patches.tuya.shared.themedIconPatch
import cv.nguoiquanli.nqlpatches.patches.tuya.shared.Constants.COMPATIBILITY_TUYA_SMART

/** Tuya Smart has an adaptive icon without a monochrome layer, so the white t is bundled as one. */
@Suppress("unused")
val tuyaSmartThemedIconPatch = themedIconPatch(
    COMPATIBILITY_TUYA_SMART,
    folder = "tuya",
    icons = listOf("res/mipmap-anydpi-v26/ic_launcher.xml"),
    background = "@drawable/ic_thing_launcher_back",
    foreground = "@drawable/ic_thing_launcher_fore",
)
