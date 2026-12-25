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
// Adapted from RyuuseiAkira/locket-patches (GPL-3.0).
// Hides Locket from the Android recents/overview screen.

package me.toidicakhia.patches.locket.privacy

import me.toidicakhia.patches.locket.LocketCategories
import me.toidicakhia.patches.locket.locketActivityHookPatch

@Suppress("unused")
val locketHideFromRecentsPatch = locketActivityHookPatch(name = "Hide Locket in recents",
    description = "Adds a Privacy switch to hide Locket from the recents/overview screen.",
    category = LocketCategories.PRIVACY, markMethod = "markHideFromRecentsPatchApplied",
    helperClass = "Lme/toidicakhia/extension/locket/privacy/LocketHideFromRecents;")
