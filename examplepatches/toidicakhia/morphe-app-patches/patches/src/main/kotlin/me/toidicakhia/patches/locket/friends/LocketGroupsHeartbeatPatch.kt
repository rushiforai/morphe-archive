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
// Groups heartbeat (data saver).

package me.toidicakhia.patches.locket.friends

import me.toidicakhia.patches.locket.LocketCategories
import me.toidicakhia.patches.locket.locketConfigTogglePatch

/**
 * Sets the Groups websocket heartbeat to the native maximum of 300
 * seconds (stock default 30) by publishing
 * `websocket_groups_heartbeat_interval`, saving data and battery.
 * Applies after restart.
 *
 * Adapted from RyuuseiAkira/locket-patches (GPL-3.0).
 */
@Suppress("unused")
val locketGroupsHeartbeatPatch = locketConfigTogglePatch(
    name = "Groups heartbeat (data saver)",
    description = "Sets the Groups websocket heartbeat to 5 minutes instead of " +
        "30 seconds, saving data and battery. Applies after restart.",
    category = LocketCategories.FRIENDS,
    markMethod = "markGroupsHeartbeatPatchApplied",
)
