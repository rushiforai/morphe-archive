/*
 * Copyright (C) 2026 HaiGH-Space
 * SPDX-License-Identifier: GPL-3.0-only
 */
package com.nth.patches.thefab.clarify.premium

import com.nth.patches.thefab.shared.TheFabConstants.COMPATIBILITY_CLARIFY
import com.nth.patches.thefab.shared.premium.theFabPremiumPatch

@Suppress("unused")
val clarifyPremiumPatch = theFabPremiumPatch(
    compatibility = COMPATIBILITY_CLARIFY,
    name = "Unlock Premium",
    description = "Unlocks Clarify premium status and lifetime entitlement across the app and rule engine, and bypasses PairIP integrity and virtualization."
)
