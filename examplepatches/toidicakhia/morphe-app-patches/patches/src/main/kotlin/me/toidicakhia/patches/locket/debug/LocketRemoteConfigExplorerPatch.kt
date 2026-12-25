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
// Remote Config explorer.

package me.toidicakhia.patches.locket.debug

import me.toidicakhia.patches.locket.LocketCategories
import me.toidicakhia.patches.locket.locketConfigTogglePatch

/**
 * Adds a Remote Config viewer to Locket Extra (Debug section) showing
 * the latest native feature-configuration snapshot the app built,
 * including Extra overrides. Read-only; values are truncated for
 * display. Garbage-collected snapshot is refreshed on each rebuild.
 *
 * Adapted from RyuuseiAkira/locket-patches (GPL-3.0).
 */
@Suppress("unused")
val locketRemoteConfigExplorerPatch = locketConfigTogglePatch(
    name = "Remote Config explorer",
    description = "Shows the captured native feature-configuration (Remote Config) " +
        "snapshot inside Locket Extra, including Extra overrides.",
    category = LocketCategories.DEBUG,
    markMethod = "markRemoteConfigExplorerPatchApplied",
)
