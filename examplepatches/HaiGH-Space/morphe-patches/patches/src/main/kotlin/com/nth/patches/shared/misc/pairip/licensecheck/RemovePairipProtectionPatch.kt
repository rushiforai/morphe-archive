/*
 * Copyright (C) 2026 hxreborn
 * Copyright (C) 2026 HaiGH-Space
 * SPDX-License-Identifier: GPL-3.0-only
 */

package com.nth.patches.shared.misc.pairip.licensecheck

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly

@Suppress("unused")
val removePairipProtectionPatch: Patch = patch(
    name = "Remove PairIP Protection",
    description = "Removes Google PairIP license verification checks and prevents startup paywall/error triggers.",
    default = false
) {
    execute {
        if (classDefByOrNull(LICENSE_CLIENT_CLASS) == null) return@execute
        InitializeLicenseCheckFingerprint.method.returnEarly()
    }
}

