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
// Fresher friend & profile cache.

package me.toidicakhia.patches.locket.friends

import me.toidicakhia.patches.locket.LocketCategories
import me.toidicakhia.patches.locket.locketConfigTogglePatch

/**
 * Refreshes friends and profiles much sooner (1 hour / 1 day instead of
 * the stock 1-day / 7-day cache thresholds) by publishing
 * `android_friends_cache_threshold_ms` and
 * `android_profile_cache_max_stale_ms`. Applies after restart.
 *
 * Adapted from RyuuseiAkira/locket-patches (GPL-3.0).
 */
@Suppress("unused")
val locketFresherCachePatch = locketConfigTogglePatch(
    name = "Fresher friend & profile cache",
    description = "Refreshes friends and profiles in 1 hour instead of 1-7 days. " + "Applies after restart.",
    category = LocketCategories.FRIENDS,
    markMethod = "markFresherCachePatchApplied",
)
