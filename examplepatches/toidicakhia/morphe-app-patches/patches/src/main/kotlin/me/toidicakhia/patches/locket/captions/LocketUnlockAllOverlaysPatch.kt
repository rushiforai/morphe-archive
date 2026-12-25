/*
 * Copyright (C) 2026 toidicakhia, RyuuseiAkira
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
// Unlock all caption overlays.

package me.toidicakhia.patches.locket.captions

import me.toidicakhia.patches.locket.LocketCategories
import me.toidicakhia.patches.locket.locketConfigTogglePatch

/**
 * Enables every caption overlay kind (polls, weather, location, review,
 * streak, star sign and more) by publishing the full
 * `android_overlay_items_enabled` list. Applies after restart.
 *
 * Adapted from RyuuseiAkira/locket-patches (GPL-3.0).
 */
@Suppress("unused")
val locketUnlockAllOverlaysPatch = locketConfigTogglePatch(
    name = "Unlock all caption overlays",
    description = "Enables every caption overlay kind (polls, weather, location, " +
        "review, streak, star sign and more). Applies after restart.",
    category = LocketCategories.CAPTIONS,
    markMethod = "markUnlockAllOverlaysPatchApplied",
)
