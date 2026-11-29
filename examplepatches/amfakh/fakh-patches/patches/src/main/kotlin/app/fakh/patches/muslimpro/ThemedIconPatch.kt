/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.muslimpro

import app.fakh.patches.muslimpro.shared.Constants.COMPATIBILITY_MUSLIMPRO
import app.fakh.patches.shared.themedIconPatch

/** Muslim Pro has an adaptive icon without a monochrome layer and obfuscated layer names, so all three layers are bundled. */
@Suppress("unused")
val muslimProThemedIconPatch = themedIconPatch(
    COMPATIBILITY_MUSLIMPRO,
    folder = "muslimpro",
    icons = listOf("res/mipmap-anydpi-v26/ic_launcher.xml"),
    bundled = listOf("background", "foreground", "monochrome"),
)
