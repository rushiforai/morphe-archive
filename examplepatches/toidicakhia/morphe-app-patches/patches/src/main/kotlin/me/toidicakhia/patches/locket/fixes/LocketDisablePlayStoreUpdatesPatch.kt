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
// Disable Play Store auto-updates.

package me.toidicakhia.patches.locket.fixes

import me.toidicakhia.patches.locket.LocketCategories
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY
import me.toidicakhia.patches.shared.Constants.LOCKET_PACKAGE_NAME
import me.toidicakhia.patches.shared.disablePlayStoreUpdatesPatch

/**
 * Sets the manifest `android:versionCode` to `Int.MAX_VALUE` so Google Play
 * never overwrites the patched Locket with a stock update, while spoofing
 * every in-app `PackageInfo` version-code lookup back to the genuine code.
 * Build-time only (not toggleable at runtime), opt-in.
 *
 * Adapted from RyuuseiAkira/locket-patches (GPL-3.0) and the W3Schools
 * variant of this patch in this repository.
 */
@Suppress("unused")
val locketDisablePlayStoreUpdatesPatch = disablePlayStoreUpdatesPatch(
    name = "Disable Play Store auto-updates",
    description = "Sets manifest android:versionCode to Int.MAX_VALUE so Google Play " +
        "never overwrites patched Locket, while returning the genuine versionCode " +
        "inside the app. Applied at APK build time (not runtime-toggleable).",
    default = false,
    compatibilities = listOf(LOCKET_COMPATIBILITY),
    packageName = LOCKET_PACKAGE_NAME,
    mainActivityType = "Lcom/locket/app/MainActivity;",
    helperMethodPrefix = "akira",
    category = LocketCategories.SYSTEM,
    onlyWhenPackageMatches = true,
)
