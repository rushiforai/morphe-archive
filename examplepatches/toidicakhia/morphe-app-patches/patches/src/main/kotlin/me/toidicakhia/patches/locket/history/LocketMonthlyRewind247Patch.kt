/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * Copyright (C) 2026 RyuuseiAkira (https://github.com/RyuuseiAkira/locket-patches)
 * Copyright (C) 2026 toidicakhia, RyuuseiAkira
 * Modified by https://github.com/toidicakhia/morphe-app-patches
 * SPDX-License-Identifier: GPL-3.0-or-later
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
// Monthly Rewind 24/7.

package me.toidicakhia.patches.locket.history

import me.toidicakhia.patches.locket.LocketCategories
import me.toidicakhia.patches.locket.locketConfigTogglePatch

/**
 * Shows the yearly Rewind in December and keeps the Monthly Rewind recap window
 * available throughout every other month. Native
 * 2.4.1 reads `widget_rewind_monthly_schedule` through its `RewindSchedule`
 * codec. Server availability still applies. Applies after restart.
 *
 * Adapted from RyuuseiAkira/locket-patches.
 */
@Suppress("unused")
val locketMonthlyRewind247Patch = locketConfigTogglePatch(
    name = "Monthly Rewind 24/7",
    description = "Shows the yearly Rewind in December and keeps the monthly recap available in every other month. " +
        "Server availability still applies. Applies after restart.",
    category = LocketCategories.HISTORY,
    markMethod = "markMonthlyRewindPatchApplied",
)
