/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */

package app.mix.patches.trakt.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.compareVersions

internal object Constants {
    const val MIN_SUPPORTED_VERSION_CODE = 331L
    const val FIRST_UNSUPPORTED_VERSION = "4.0.0"

    fun isSupportedVersion(versionName: String, versionCode: Long): Boolean =
        versionCode >= MIN_SUPPORTED_VERSION_CODE &&
            compareVersions(versionName, FIRST_UNSUPPORTED_VERSION) < 0

    val COMPATIBILITY_TRAKT = Compatibility(
        name = "Trakt",
        packageName = "tv.trakt.trakt",
        apkFileType = ApkFileType.APK,
        targets = listOf(
            AppTarget(
                version = null,
            )
        )
    )
}
