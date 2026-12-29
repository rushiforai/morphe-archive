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

// Individual native entitlements, not duplicate implementations of existing custom features.
@Suppress("unused")
val locketAppIconPickerPatch = locketConfigTogglePatch(
    name = "App icon picker",
    description = "Restores the native app-icon picker entitlement. Locket Extra provides an independent switch. Applies after restart.",
    category = LocketCategories.GOLD,
    markMethod = "markAppIconPickerPatchApplied",
)

@Suppress("unused")
val locketCameraRollPatch = locketConfigTogglePatch(
    name = "Camera roll access",
    description = "Restores the native camera-roll feature entitlement. Locket Extra provides an independent switch. Applies after restart.",
    category = LocketCategories.GOLD,
    markMethod = "markCameraRollPatchApplied",
)

@Suppress("unused")
val locketCameraThemePatch = locketConfigTogglePatch(
    name = "Camera theme",
    description = "Restores the native camera-theme entitlement, separate from custom film styles. Locket Extra provides an independent switch. Applies after restart.",
    category = LocketCategories.GOLD,
    markMethod = "markCameraThemePatchApplied",
)

@Suppress("unused")
val locketCustomWidgetFramesPatch = locketConfigTogglePatch(
    name = "Custom widget frames",
    description = "Restores the native widget-frame entitlement, separate from custom widget rendering. Locket Extra provides an independent switch. Applies after restart.",
    category = LocketCategories.GOLD,
    markMethod = "markCustomWidgetFramesPatchApplied",
)

@Suppress("unused")
val locketViewsPatch = locketConfigTogglePatch(
    name = "Locket Views",
    description = "Restores the native Locket Views entitlement. Locket Extra provides an independent switch. Applies after restart.",
    category = LocketCategories.GOLD,
    markMethod = "markLocketViewsPatchApplied",
)

@Suppress("unused")
val locketLongCaptionsEntitlementPatch = locketConfigTogglePatch(
    name = "Long captions",
    description = "Restores Locket’s native long-caption entitlement. Locket Extra provides an independent switch. Applies after restart.",
    category = LocketCategories.GOLD,
    markMethod = "markLongCaptionsEntitlementPatchApplied",
)

@Suppress("unused")
val locketLongerVideoEntitlementPatch = locketConfigTogglePatch(
    name = "Longer video",
    description = "Restores Locket’s native longer-video entitlement. Locket Extra provides an independent switch. Applies after restart.",
    category = LocketCategories.GOLD,
    markMethod = "markLongerVideoEntitlementPatchApplied",
)

@Suppress("unused")
val locketVideoEntitlementPatch = locketConfigTogglePatch(
    name = "Video support",
    description = "Restores Locket’s native video entitlement. Locket Extra provides an independent switch. Applies after restart.",
    category = LocketCategories.GOLD,
    markMethod = "markVideoEntitlementPatchApplied",
)

@Suppress("unused")
val locketProfileBadgeEntitlementPatch = locketConfigTogglePatch(
    name = "Profile badge",
    description = "Restores Locket’s native profile-badge entitlement. Locket Extra provides an independent switch. Applies after restart.",
    category = LocketCategories.GOLD,
    markMethod = "markProfileBadgeEntitlementPatchApplied",
)

@Suppress("unused")
val locketUnlimitedFriendsEntitlementPatch = locketConfigTogglePatch(
    name = "Unlimited friends",
    description = "Restores Locket’s native friend-limit entitlement. Locket Extra provides an independent switch; server limits still apply. Applies after restart.",
    category = LocketCategories.GOLD,
    markMethod = "markUnlimitedFriendsEntitlementPatchApplied",
)
