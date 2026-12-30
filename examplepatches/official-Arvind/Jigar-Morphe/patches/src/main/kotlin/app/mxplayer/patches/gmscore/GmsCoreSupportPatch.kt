/*
 * Copyright (C) 2026 Lokesh Sparrow
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Modified for Jigar Morphe, 2026-12-18 (see NOTICE).
 */

package app.mxplayer.patches.gmscore

import app.jigar.patches.universal.appGmsCoreSupportPatch
import app.mxplayer.patches.shared.Constants.COMPATIBILITY_MXPLAYER_PRO

@Suppress("unused")
val gmsCoreSupportPatch = appGmsCoreSupportPatch(
    name = "GmsCore support (MX Player Pro)",
    description = "Google sign-in and Google Drive work through MicroG-RE instead of Google Play services. " +
        "MicroG-RE must be installed and signed in.",
    compatibility = COMPATIBILITY_MXPLAYER_PRO,
)
