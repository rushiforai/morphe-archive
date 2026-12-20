/*
 * Copyright © 2026 Arvind Ji (Jigar Morphe)
 * https://github.com/official-Arvind/Jigar-Morphe
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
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
