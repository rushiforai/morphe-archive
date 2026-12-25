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
// Locks Locket behind biometric or device credential authentication.

package me.toidicakhia.patches.locket.privacy

import app.morphe.patcher.patch.*

import me.toidicakhia.patches.locket.LocketCategories
import me.toidicakhia.patches.locket.locketActivityHookPatch
import me.toidicakhia.patches.util.addPermission

private const val ANDROID_MANIFEST = "AndroidManifest.xml"

private val locketBiometricPermissionPatch = patch {
    execute {
        document(ANDROID_MANIFEST).use { manifest ->
            manifest.addPermission("android.permission.USE_BIOMETRIC")
        }
    }
}

/**
 * Locks Locket behind fingerprint, face, or device PIN after the
 * configured timeout in the background (default 1 minute, adjustable
 * in Locket Extra). Off by default until enabled in Locket Extra.
 * Requires Android 8.1+ with biometric support; no-op below that.
 *
 * Adapted from RyuuseiAkira/locket-patches (GPL-3.0).
 */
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
