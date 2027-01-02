/*
 * Copyright (C) 2026 Lokesh Sparrow
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package app.gphotos.patches.gmscore

import app.gphotos.patches.shared.Constants.COMPATIBILITY_GPHOTOS
import app.loki.patches.universal.appGmsCoreSupportPatch

@Suppress("unused")
val gmsCoreSupportPatch = appGmsCoreSupportPatch(
    name = "GmsCore support (Google Photos)",
    description = "Google sign-in and backup work through MicroG-RE instead of Google Play services. Needs " +
        "MicroG-RE 8 or newer, signed in to the same account.",
    compatibility = COMPATIBILITY_GPHOTOS,
    category = "Setup",
    // On by default: the patched Photos installs next to the preinstalled one and cannot sign in without it.
    default = true,
    extra = {
        keepBackupJobNotification()
        useDirectAccountProfiles()
        finishAskPhotosSetup()
    },
)
