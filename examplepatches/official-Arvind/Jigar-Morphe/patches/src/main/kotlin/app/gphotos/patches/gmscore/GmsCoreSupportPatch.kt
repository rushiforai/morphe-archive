/*
 * Copyright (C) 2026 Lokesh Sparrow
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Modified for Jigar Morphe, 2026-12-18 (see NOTICE).
 */

package app.gphotos.patches.gmscore

import app.gphotos.patches.shared.Constants.COMPATIBILITY_GPHOTOS
import app.jigar.patches.universal.appGmsCoreSupportPatch

@Suppress("unused")
val gmsCoreSupportPatch = appGmsCoreSupportPatch(
    name = "GmsCore support (Google Photos)",
    description = "Google sign-in and backup work through MicroG-RE instead of Google Play services. MicroG-RE " +
        "must be signed in to the same Google account.",
    compatibility = COMPATIBILITY_GPHOTOS,
    category = "Setup",
    // On by default: the patched Photos installs next to the preinstalled one and cannot sign in without it.
    default = true,
)
