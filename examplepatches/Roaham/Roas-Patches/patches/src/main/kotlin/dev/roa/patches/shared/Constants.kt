package dev.roa.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_GITHUB = Compatibility(
        name = "GitHub",
        packageName = "com.github.android",
        apkFileType = ApkFileType.XAPK,
        appIconColor = 0x1E1E2E,
        signatures = setOf("df08c9f2d809189d9d506497c15745a7395a41536efb433e3aee1aedbe11b261"),
        targets = listOf(
            AppTarget(version = "1.289.1", minSdk = 32),
            AppTarget(version = null, isExperimental = true, minSdk = 32),
        ),
    )

    val COMPATIBILITY_ANTIGRAVITY = Compatibility(
        name = "Google Antigravity",
        packageName = "com.google.android.apps.antigravity",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x1E1E2E,
        signatures = setOf("618fbe3ba053b7bc58d8b0e9899af7074af6f8a4005b4980d91d8ea842813215"),
        targets = listOf(
            AppTarget(version = "2026.12.18.1048586977", minSdk = 30),
            AppTarget(version = null, isExperimental = true, minSdk = 30),
        ),
    )
}
