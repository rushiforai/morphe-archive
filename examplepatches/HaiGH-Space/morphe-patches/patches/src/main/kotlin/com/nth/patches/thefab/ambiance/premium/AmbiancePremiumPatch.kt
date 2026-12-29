/*
 * Copyright (C) 2026 HaiGH-Space
 * SPDX-License-Identifier: GPL-3.0-only
 */
package com.nth.patches.thefab.ambiance.premium

import com.nth.patches.thefab.shared.TheFabConstants.COMPATIBILITY_AMBIANCE
import com.nth.patches.thefab.shared.premium.theFabPremiumPatch

@Suppress("unused")
val ambiancePremiumPatch = theFabPremiumPatch(
    compatibility = COMPATIBILITY_AMBIANCE,
    name = "Unlock Premium",
    description = "Unlocks Ambiance premium status and lifetime entitlement across the app and rule engine, and bypasses PairIP integrity and virtualization."
)
