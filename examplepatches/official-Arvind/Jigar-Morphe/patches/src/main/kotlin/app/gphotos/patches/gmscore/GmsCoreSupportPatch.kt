/*
 * Copyright © 2026 Arvind Ji (Jigar Morphe)
 * https://github.com/official-Arvind/Jigar-Morphe
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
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
