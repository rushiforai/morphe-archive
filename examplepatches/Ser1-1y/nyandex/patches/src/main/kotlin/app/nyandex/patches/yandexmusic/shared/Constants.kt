/*
 * Copyright 2026 Nyandex contributors.
 *
 * Nyandex: Yandex Music patches for Morphe Patcher.
 * Licensed under the GNU General Public License v3.0; see LICENSE and NOTICE.
 */

package app.nyandex.patches.yandexmusic.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

internal object Constants {
    /**
     * Yandex Music 2026.11.1 (versionCode 24026561), 2026.11.2 (versionCode 24026572) and
     * 2026.12.1 (versionCode 24026611).
     *
     * The patches find classes and methods by structure (strings, signatures, field layouts)
     * instead of by obfuscated names, but they are only tested on these builds, so they are
     * deliberately pinned to them instead of claiming support for older or newer builds.
     *
     * The version strings include the build suffix because that is the complete versionName
     * reported by the APK (`aapt2 dump badging`), and Morphe Manager compares it as-is.
     * A target declared only as "2026.11.2" is shown as unsupported for an APK whose
     * versionName is "2026.11.2 #172.1gpr".
     */
    val COMPATIBILITY_YANDEX_MUSIC = Compatibility(
        name = "Yandex Music",
        packageName = "ru.yandex.music",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xFFCC00,
        targets = listOf(
            AppTarget(
                version = "2026.11.1 #171gpr",
                versionCode = 24026561,
                minSdk = 24,
            ),
            AppTarget(
                version = "2026.11.2 #172.1gpr",
                versionCode = 24026572,
                minSdk = 32,
            ),
            AppTarget(
                version = "2026.12.1 #176gpr",
                versionCode = 24026611,
                minSdk = 29,
            ),
        ),
    )
}
