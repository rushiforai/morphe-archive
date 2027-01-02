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
// Dynamic caption placeholders {time}, {date} and {streak}.

package me.toidicakhia.patches.locket.captions

import me.toidicakhia.patches.locket.LocketCategories
import me.toidicakhia.patches.locket.camera.locketCaptureBridgePatch
import me.toidicakhia.patches.locket.camera.locketStreakKeeperPatch
import me.toidicakhia.patches.locket.locketActivityHookPatch

@Suppress("unused")
val locketCaptionTagsPatch = locketActivityHookPatch(
    name = "Dynamic caption tags",
    description = "Adds {time}, {date} and {streak} placeholders for custom caption cards, fixed at capture time.",
    category = LocketCategories.CAPTIONS,
    markMethod = "markCaptionTagsPatchApplied",
    helperClass = "Lme/toidicakhia/extension/locket/captions/LocketCaptionTags;",
    extraDependencies = listOf(
        locketCaptureBridgePatch,
        locketStreakKeeperPatch,
        locketCustomCaptionsPatch,
    ),
)
