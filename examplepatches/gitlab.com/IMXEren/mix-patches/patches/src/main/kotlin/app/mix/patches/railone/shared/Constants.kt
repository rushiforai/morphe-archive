/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */

package app.mix.patches.railone.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

internal object Constants {
    const val ARM64_LIBAPP_PATH = "lib/arm64-v8a/libapp.so"

    val COMPATIBILITY_RAILONE = Compatibility(
        name = "RailOne",
        packageName = "org.cris.aikyam",
        apkFileType = ApkFileType.APK,
        targets = listOf(
            AppTarget(
                version = "2.1.79",
            ),
            AppTarget(
                version = "2.1.86",
            ),
        )
    )
}
