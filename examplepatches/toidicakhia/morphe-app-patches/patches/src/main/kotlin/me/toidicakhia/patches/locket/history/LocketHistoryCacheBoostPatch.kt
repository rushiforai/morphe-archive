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
// Larger History cache & pages.

package me.toidicakhia.patches.locket.history

import me.toidicakhia.patches.locket.LocketCategories
import me.toidicakhia.patches.locket.locketConfigTogglePatch

/**
 * Fetches larger History pages (48 per page, 96 minimum results), caches
 * 12 months of journal locally and uses the maximum friend-fetch batch,
 * by publishing the native history-manager, journaling and fetch-batch
 * config values. Applies after restart.
 *
 * Adapted from RyuuseiAkira/locket-patches (GPL-3.0).
 */
@Suppress("unused")
val locketHistoryCacheBoostPatch = locketConfigTogglePatch(
    name = "Larger History cache & pages",
    description = "Fetches 48 moments per History page, caches 12 months of journal " +
        "and batches friend lookups. Applies after restart.",
    category = LocketCategories.HISTORY,
    markMethod = "markHistoryCacheBoostPatchApplied",
)
