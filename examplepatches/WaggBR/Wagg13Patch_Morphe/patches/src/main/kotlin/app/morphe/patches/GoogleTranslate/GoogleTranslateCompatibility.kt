/*
 * Copyright (C) 2026 Wagg13
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.googletranslate

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object GoogleTranslateCompatibility {
    // Travado em 10.47.83 (versionCode 701187762, arm64-v8a, minSdk 26) de propósito.
    // O app é todo ofuscado pelo R8 (até o androidx.compose.material3 perdeu o nome), então
    // só as classes declaradas no manifest têm nome estável. O patch usa apenas uma delas
    // (TranslateActivity.onCreate) e nomes de recursos, que não são ofuscados.
    // APK único (APKMirror), sem splits.
    val GOOGLE_TRANSLATE = Compatibility(
        name = "Google Translate",
        packageName = "com.google.android.apps.translate",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x4285F4,
        targets = listOf(
            AppTarget(version = "10.47.83.1035954505.3-release", versionCode = 701187762),
        ),
    )
}
