/*
 * Copyright (C) 2026 Lokesh Sparrow
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package app.mxplayer.patches.gmscore

import app.loki.patches.universal.appGmsCoreSupportPatch
import app.mxplayer.patches.shared.Constants.COMPATIBILITY_MXPLAYER_PRO

@Suppress("unused")
val gmsCoreSupportPatch = appGmsCoreSupportPatch(
    name = "GmsCore support (MX Player Pro)",
    description = "Google sign-in and Google Drive work through MicroG-RE instead of Google Play services. " +
        "Needs MicroG-RE 8 or newer, signed in.",
    compatibility = COMPATIBILITY_MXPLAYER_PRO,
)
