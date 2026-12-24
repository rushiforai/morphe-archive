package com.nth.patches.moneylover.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object MoneyLoverConstants {
    val COMPATIBILITY_MONEY_LOVER = Compatibility(
        name = "Money Lover",
        packageName = "com.bookmark.money",
        apkFileType = ApkFileType.XAPK,
        appIconColor = 0x4CAF50,
        targets = listOf(
            AppTarget(
                version = "8.98.0.207",
                versionCode = 7158
            ),
            AppTarget(
                version = "8.79.0.174",
                versionCode = 7149
            )
        )
    )
}
