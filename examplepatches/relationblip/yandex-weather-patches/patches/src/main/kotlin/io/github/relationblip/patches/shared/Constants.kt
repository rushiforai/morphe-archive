package io.github.relationblip.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_YANDEX_WEATHER = Compatibility(
        name = "Яндекс Погода",
        packageName = "ru.yandex.weatherplugin",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x2B95FF,
        targets = listOf(
            AppTarget(
                version = "26.12.31"
            ),
            AppTarget(
                version = null,
                isExperimental = true
            )
        )
    )
}