package io.gitlab.resurfacegroup.patches.ninegag

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

// The versions are those the patches were applied to without errors.

internal val NINEGAG = Compatibility(
    name = "9GAG",
    packageName = "com.ninegag.android.app",
    apkFileType = ApkFileType.APK,
    appIconColor = 0x000000,
    signatures = setOf(
        "85581f5f4501c97a2c8bfa6f8942cfa829b0fc2d531288d6d77ce16ff30e4219",
    ),
    targets = listOf(
        AppTarget(version = "8.30.07", minSdk = 27),
    ),
)
