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
// Unlock Groups, Rollcall & Birthday.

package me.toidicakhia.patches.locket.friends

import me.toidicakhia.patches.locket.LocketCategories
import me.toidicakhia.patches.locket.locketConfigTogglePatch

@Suppress("unused")
val locketUnlockSocialPatch = locketConfigTogglePatch(
    name = "Unlock Groups, Rollcall & Birthday",
    description = "Enables Groups chat and creation, Rollcall and Birthday frames " + "that are otherwise gated off.",
    category = LocketCategories.FRIENDS,
    markMethod = "markUnlockSocialPatchApplied",
)
