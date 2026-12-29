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
 * along with morphe-app-patches. If not, see <https://www.gnu.org/licenses/>.
 */

package me.toidicakhia.patches.locket.gold

import me.toidicakhia.patches.locket.LocketCategories
import me.toidicakhia.patches.locket.locketConfigTogglePatch

@Suppress("unused")
val locketRestorePurchasesPatch = locketConfigTogglePatch(
    name = "Restore purchases",
    description = "Restores Locket's native Restore purchases action. Uses the real storefront/account recovery flow. Applies after restart.",
    category = LocketCategories.GOLD,
    markMethod = "markRestorePurchasesPatchApplied",
)

@Suppress("unused")
val locketHomeTripTopRefreshPatch = locketConfigTogglePatch(
    name = "Home Trip top refresh",
    description = "Restores the native pull-to-refresh behavior at the top of Home Trip. Locket Extra provides an independent switch. Applies after restart.",
    category = LocketCategories.SYSTEM,
    markMethod = "markHomeTripTopRefreshPatchApplied",
)

@Suppress("unused")
val locketShowGoldSubscribeButtonPatch = locketConfigTogglePatch(
    name = "Show Subscribe Gold button",
    description = "Exposes the stock Subscribe Gold action without simulating ownership. Off by default in Locket Extra; Hide Subscribe Gold takes precedence. Applies after restart.",
    category = LocketCategories.GOLD,
    markMethod = "markShowGoldSubscribeButtonPatchApplied",
)
