/*
 * Copyright (C) 2026 Lokesh Sparrow
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Modified for Jigar Morphe, 2026-12-18 (see NOTICE).
 */

package app.splitwise.patches.universal

import app.jigar.patches.universal.appGmsCoreSupportPatch
import app.splitwise.patches.shared.Constants.COMPATIBILITY_SPLITWISE

@Suppress("unused")
val gmsCoreSupportPatch = appGmsCoreSupportPatch(
    name = "GmsCore support (Splitwise)",
    description = "Google sign-in, Drive and notifications work through MicroG-RE instead of Google Play " +
        "services. MicroG-RE must be installed and signed in.",
    compatibility = COMPATIBILITY_SPLITWISE,
)
