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
// Config editor.

package me.toidicakhia.patches.locket.debug

import me.toidicakhia.patches.locket.LocketCategories
import me.toidicakhia.patches.locket.locketConfigTogglePatch

@Suppress("unused")
val locketConfigEditorPatch = locketConfigTogglePatch(
    name = "Config editor",
    description = "Lets you toggle and edit any hidden feature-config (Remote Config) value " +
            "inside Locket Extra → Debug. Your overrides are applied on top of all other toggles " +
            "and take effect after restart; with none set, stock values are used.",
    category = LocketCategories.DEBUG,
    markMethod = "markConfigEditorPatchApplied",
)
