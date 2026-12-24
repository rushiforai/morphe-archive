package at.libmatti.morphe.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_NETFLIXED = Compatibility(
        name = "Netflixed",
        packageName = "at.libmatti.netflixed",
        apkFileType = ApkFileType.APK,
        appIconColor = 0xB71C1C,
        targets = listOf(
            AppTarget(
                version = "1.0.0"
            )
        )
    )
    val COMPATIBILITY_NETFLIX = Compatibility(
        name = "Netflix",
        packageName = "com.netflix.mediaclient",
        apkFileType = ApkFileType.APK,
        targets = listOf(
            AppTarget(version = "9.96.1")
        )
    )
    val COMPATIBILITY_TINYAPPS = Compatibility(
        name = "TINYAPPS",
        packageName = "com.ragingtools.airapps",
        apkFileType = ApkFileType.APK,
        targets = listOf(
            AppTarget(version = "1.101adt")
        )
    )
    val COMPATIBILITY_MINESWEEPER = Compatibility(
        name = "MINESWEEPER",
        packageName = "Draziw.Button.Mines",
        apkFileType = ApkFileType.APK,
        targets = listOf(
            AppTarget(version = "2.2.4")
        )
    )
    val COMPATIBILITY_CUSTOMANIMATOR = Compatibility(
        name = "CUSTOMANIMATOR",
        packageName = "com.arslan.customanimator",
        apkFileType = ApkFileType.APK,
        targets = listOf(
            AppTarget(version = "4.5")
        )
    )
    val COMPATIBILITY_CITIES = Compatibility(
        name = "CITIES",
        packageName = "com.citiesapps.cities",
        apkFileType = ApkFileType.APK,
        targets = listOf(
            AppTarget(version = "2.25.0")
        )
    )
}
