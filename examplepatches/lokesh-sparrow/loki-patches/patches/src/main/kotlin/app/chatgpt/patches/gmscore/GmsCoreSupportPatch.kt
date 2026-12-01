/*
 * Copyright (C) 2026 Lokesh Sparrow
 * SPDX-License-Identifier: GPL-3.0-or-later
 */

package app.chatgpt.patches.gmscore

import app.chatgpt.patches.shared.Constants.COMPATIBILITY_CHATGPT
import app.loki.patches.universal.appGmsCoreSupportPatch

@Suppress("unused")
val gmsCoreSupportPatch = appGmsCoreSupportPatch(
    name = "GmsCore support (ChatGPT)",
    description = "Continue with Google and notifications work through MicroG-RE instead of Google Play services. " +
        "MicroG-RE must be installed and signed in.",
    compatibility = COMPATIBILITY_CHATGPT,
    category = "Privacy",
)
