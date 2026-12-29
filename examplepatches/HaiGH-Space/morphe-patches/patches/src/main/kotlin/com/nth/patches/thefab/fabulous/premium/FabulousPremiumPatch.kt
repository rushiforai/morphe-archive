/*
 * Copyright (C) 2026 HaiGH-Space
 * SPDX-License-Identifier: GPL-3.0-only
 */
package com.nth.patches.thefab.fabulous.premium

import com.nth.patches.thefab.shared.TheFabConstants.COMPATIBILITY_FABULOUS
import com.nth.patches.thefab.shared.premium.theFabPremiumPatch

@Suppress("unused")
val fabulousPremiumPatch = theFabPremiumPatch(
    compatibility = COMPATIBILITY_FABULOUS,
    name = "Unlock Premium & Journeys",
    description = "Unlocks Fabulous premium status and lifetime entitlement across the app and rule engine, and bypasses PairIP integrity and virtualization."
)
