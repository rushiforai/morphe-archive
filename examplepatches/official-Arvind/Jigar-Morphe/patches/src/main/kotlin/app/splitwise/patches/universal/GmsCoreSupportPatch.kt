/*
 * Copyright © 2026 Arvind Ji (Jigar Morphe)
 * https://github.com/official-Arvind/Jigar-Morphe
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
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
