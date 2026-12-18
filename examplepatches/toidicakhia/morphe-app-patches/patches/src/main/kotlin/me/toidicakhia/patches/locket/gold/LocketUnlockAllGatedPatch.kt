/*
 * Copyright (C) 2026 toidicakhia
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * morphe-app-patches is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with morphe-app-patches.  If not, see <https://www.gnu.org/licenses/>.
 */
// Unlock all gated features.

package me.toidicakhia.patches.locket.gold

import me.toidicakhia.patches.locket.LocketCategories
import me.toidicakhia.patches.locket.locketConfigTogglePatch

@Suppress("unused")
val locketUnlockAllGatedPatch = locketConfigTogglePatch(
    name = "Unlock all gated features",
    description = "Unlocks every RemoteConfig-gated feature that is switched off, including " +
            "gates added by future Locket updates. Ads, telemetry, debug and kill-switch keys are " +
            "left alone, and specific Locket Extra toggles still win. Controlled by a Locket Extra " +
            "switch (off by default, like stock).",
    category = LocketCategories.GOLD,
    markMethod = "markUnlockAllGatedPatchApplied",
)
