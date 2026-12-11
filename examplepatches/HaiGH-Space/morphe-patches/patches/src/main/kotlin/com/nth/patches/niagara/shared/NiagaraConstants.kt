package com.nth.patches.niagara.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object NiagaraConstants {
    val COMPATIBILITY_NIAGARA = Compatibility(
        name = "Niagara Launcher",
        packageName = "bitpit.launcher",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x2E7D32,
        targets = listOf(
            AppTarget(
                version = "1.16.41",
                versionCode = 1647
            )
        )
    )
}
