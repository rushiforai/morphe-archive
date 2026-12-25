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
// Hide tips & discovery popups.

package me.toidicakhia.patches.locket.ui

import me.toidicakhia.patches.locket.LocketCategories
import me.toidicakhia.patches.locket.locketConfigTogglePatch

/**
 * Hides caption interaction tips, the username tip, QR discovery tooltips
 * and feature-discovery popups by publishing the four native tip/popup
 * gates off (and an empty popup config). Applies after restart.
 *
 * Adapted from RyuuseiAkira/locket-patches (GPL-3.0).
 */
@Suppress("unused")
val locketHideTipsPatch = locketConfigTogglePatch(
    name = "Hide tips & discovery popups",
    description = "Hides caption tips, the username tip, QR discovery tooltips and " +
        "feature-discovery popups. Applies after restart.",
    category = LocketCategories.APPEARANCE,
    markMethod = "markHideTipsPatchApplied",
)
