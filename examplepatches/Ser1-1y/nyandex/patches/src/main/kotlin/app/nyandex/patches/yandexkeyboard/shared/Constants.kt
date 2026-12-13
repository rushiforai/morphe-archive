/*
 * Copyright 2026 Nyandex contributors.
 *
 * Nyandex: Yandex patches for Morphe Patcher.
 * Licensed under the GNU General Public License v3.0; see LICENSE and NOTICE.
 */

package app.nyandex.patches.yandexkeyboard.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

internal object Constants {
    /**
     * Yandex Keyboard 132.6 (versionCode 31320600).
     *
     * The patches find code by structure (strings, signatures) instead of obfuscated names, but
     * they are only tested on this build, so they are pinned to it. The native libraries ship in
     * an ABI split, hence a bundle (APKM) rather than a single APK.
     */
    val COMPATIBILITY_YANDEX_KEYBOARD = Compatibility(
        name = "Yandex Keyboard",
        packageName = "ru.yandex.androidkeyboard",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xFC3F1D,
        targets = listOf(
            AppTarget(
                version = "132.6",
                versionCode = 31320600,
                minSdk = 32,
            ),
            AppTarget(
                version = "132.9",
                versionCode = 31320900,
                minSdk = 26,
            ),
        ),
    )
}
