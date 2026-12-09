package io.github.shreeyansb.patches.solidexplorer.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

internal object Constants {
    val COMPATIBILITY_SOLID_EXPLORER = Compatibility(
        name = "Solid Explorer",
        packageName = "pl.solidexplorer2",
        apkFileType = ApkFileType.APKS,
        appIconColor = 0x2196F3,
        signatures = setOf(
            "c5ca43b9656d72803e232f9708783662d34751a4d6a9f4c377b240842788f2c3"
        ),
        targets = listOf(
            AppTarget(
                version = "3.6.6",
                minSdk = 23
            )
        )
    )

    const val EXTENSION_PATH = "extensions/solidexplorer.mpe"

    const val EXTENSION_PACKAGE = "Lio/github/shreeyansb/extension/solidexplorer"
}
