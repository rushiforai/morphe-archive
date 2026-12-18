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
// Locks Locket behind biometric or device credential authentication.

package me.toidicakhia.patches.locket.privacy

import app.morphe.patcher.patch.resourcePatch
import me.toidicakhia.patches.locket.LocketCategories
import me.toidicakhia.patches.locket.locketActivityHookPatch
import me.toidicakhia.patches.util.addPermission

private const val ANDROID_MANIFEST = "AndroidManifest.xml"

private val locketBiometricPermissionPatch = resourcePatch {
    execute {
        document(ANDROID_MANIFEST).use { manifest ->
            manifest.addPermission("android.permission.USE_BIOMETRIC")
        }
    }
}

@Suppress("unused")
val locketBiometricLockPatch = locketActivityHookPatch(
    name = "App biometric lock",
    description = "Locks Locket behind fingerprint, face, or device PIN after a " +
            "timeout in the background. Off by default; enable it in Locket Extra.",
    category = LocketCategories.PRIVACY,
    markMethod = "markBiometricLockPatchApplied",
    helperClass = "Lme/toidicakhia/extension/locket/lock/LocketBiometricLock;",
    default = false,
    extraDependencies = listOf(locketBiometricPermissionPatch),
)
