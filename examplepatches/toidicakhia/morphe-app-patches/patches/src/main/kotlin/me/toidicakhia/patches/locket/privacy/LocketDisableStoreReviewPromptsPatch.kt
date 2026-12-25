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
// Disable store review prompts.

package me.toidicakhia.patches.locket.privacy

import me.toidicakhia.patches.locket.LocketCategories
import me.toidicakhia.patches.locket.locketConfigTogglePatch

/**
 * Stops Locket asking for a Play Store review by publishing a zero
 * `android_store_review_send` threshold, which the native reader treats
 * as "never send". Applies after restart.
 *
 * Adapted from RyuuseiAkira/locket-patches (GPL-3.0).
 */
@Suppress("unused")
val locketDisableStoreReviewPromptsPatch = locketConfigTogglePatch(
    name = "Disable store review prompts",
    description = "Stops Locket asking you to review it on the Play Store. " + "Applies after restart.",
    category = LocketCategories.PRIVACY,
    markMethod = "markStoreReviewSilencerPatchApplied",
)
