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
// Friends-of-friends suggestions.

package me.toidicakhia.patches.locket.friends

import me.toidicakhia.patches.locket.LocketCategories
import me.toidicakhia.patches.locket.locketConfigTogglePatch

/**
 * Enables friends-of-friends suggestions ("add new friends") in the
 * friends list by publishing a valid `android_fof_config` JSON (sort
 * weights + caps) into the native feature-configuration snapshot.
 * Applies after restart.
 *
 * Migrated from the iOS 2.77.0 friend-suggestion updates to the
 * Android 2.4.1 config gate.
 */
@Suppress("unused")
val locketFofSuggestionsPatch = locketConfigTogglePatch(
    name = "Friends-of-friends suggestions",
    description = "Shows people your friends know in the friends list so you can add " +
        "new friends. Applies after restart.",
    category = LocketCategories.FRIENDS,
    markMethod = "markFofSuggestionsPatchApplied",
)
