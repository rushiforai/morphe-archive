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
    val SHERLOCK_COMPATIBILITY = Compatibility(
        name = "SHERLOCK",
        packageName = "ng.kiri.sherlock",
        apkFileType = ApkFileType.APK,
        targets = listOf(
            AppTarget(version = "2.5.1")
        )
    )
    val COMPATIBILITY_ICEBOX = Compatibility(
        name = "ICEBOX",
        packageName = "com.catchingnow.icebox",
        apkFileType = ApkFileType.APK,
        targets = listOf(
            AppTarget(version = "3.30.14 G")
        )
    )
    val COMPATIBILITY_VISITENKARTE = Compatibility(
        name = "Visitenkarte",
        packageName = "com.example.visitenkarte",
        apkFileType = ApkFileType.APK,
        targets = listOf(
            AppTarget(version = "1.0")
        )
    )
    val COMPATIBILITY_SCAMSUNGBROWSER = Compatibility(
        name = "SCAMSUNGBROWSER",
        packageName = "com.sec.android.app.sbrowser",
        apkFileType = ApkFileType.APK,
        targets = listOf(
            AppTarget(version = "31.0.1.8")
        )
    )
    val COMPATIBILITY_EDGECANARY = Compatibility(
        name = "EDGECANARY",
        packageName = "com.microsoft.emmx.canary",
        apkFileType = ApkFileType.APK,
        targets = listOf(
            AppTarget(version = "162.0.4481.0")
        )
    )
    val COMPATIBILITY_WORD = Compatibility(
        name = "WORD",
        packageName = "com.microsoft.office.word",
        apkFileType = ApkFileType.APK,
        targets = listOf(
            AppTarget(version = "16.0.20806.20008")
        )
    )
    val COMPATIBILITY_SOLARWEB = Compatibility(
        name = "SOLARWEB",
        packageName = "com.fronius.solarweb",
        apkFileType = ApkFileType.APK,
        targets = listOf(
            AppTarget(version = "4.2.2")
        )
    )
    val COMPATABILITY_ZOOBA  = Compatibility(
        name = "ZOOBA",
        packageName = "com.wildlife.games.battle.royale.free.zooba",
        apkFileType = ApkFileType.APK,
        targets = listOf(
            AppTarget(version = "7.10.2")
        )
    )
    val COMPATABILITY_TIMETREE = Compatibility(
        name = "TIMETREE",
        packageName = "works.jubilee.timetree",
        apkFileType = ApkFileType.APK,
        targets = listOf(
            AppTarget(version = "15.40.1")
        )
    )
}
