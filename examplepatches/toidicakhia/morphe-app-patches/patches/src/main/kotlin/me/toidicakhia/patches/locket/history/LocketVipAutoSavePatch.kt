/*
 * Copyright (C) 2026 toidicakhia, RyuuseiAkira, k4z3x0r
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
package me.toidicakhia.patches.locket.history

import me.toidicakhia.patches.locket.LocketCategories
import me.toidicakhia.patches.locket.locketMarkerPatch

@Suppress("unused")
val locketVipAutoSavePatch = locketMarkerPatch(
    name = "VIP auto-save",
    description = "Automatically archives incoming photos and videos from starred VIP friends " +
            "into configurable custom per-person folders (e.g. Pictures/image/<FriendName>) " +
            "with persistent deduplication.",
    category = LocketCategories.HISTORY,
    markMethod = "markVipAutoSavePatchApplied",
    default = true,
    extraDependencies = listOf(locketHistoryBridgePatch),
)
