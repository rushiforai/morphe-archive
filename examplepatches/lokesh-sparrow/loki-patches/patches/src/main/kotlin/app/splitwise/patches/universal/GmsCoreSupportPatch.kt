/*
 * Copyright (C) 2026 Lokesh Sparrow
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package app.splitwise.patches.universal

import app.loki.patches.universal.appGmsCoreSupportPatch
import app.splitwise.patches.shared.Constants.COMPATIBILITY_SPLITWISE

@Suppress("unused")
val gmsCoreSupportPatch = appGmsCoreSupportPatch(
    name = "GmsCore support (Splitwise)",
    description = "Google sign-in, Drive and notifications work through MicroG-RE instead of Google Play " +
        "services. Needs MicroG-RE 8 or newer, signed in.",
    compatibility = COMPATIBILITY_SPLITWISE,
)
