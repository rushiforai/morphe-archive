/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.apkpure.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_APKPURE = Compatibility(
        name = "APKPure",
        packageName = "com.apkpure.aegon",
        signatures = setOf("22311a95d67057b82318e23b3efd7cc878e190b8dcd55ac2e7bb745343957474"),
        apkFileType = ApkFileType.APK,
        targets = listOf(
            AppTarget(version = "3.20.8605", versionCode = 3208657),
            AppTarget(version = "3.20.8606", versionCode = 3208667),
            AppTarget(version = "3.20.8607", versionCode = 3208677),
            AppTarget(version = "3.20.8608", versionCode = 3208687),
        ),
    )
}
