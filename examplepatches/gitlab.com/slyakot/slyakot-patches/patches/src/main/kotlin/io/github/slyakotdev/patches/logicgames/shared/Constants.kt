package io.github.slyakotdev.patches.logicgames.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_LOGICGAMES = Compatibility(
        name = "LogicGames",
        packageName = "com.andreasabbatini.logicgamestk",
        apkFileType = ApkFileType.XAPK,
        // Background colour of the app icon.
        appIconColor = 0x5A5E6C,
        targets = listOf(
            AppTarget(
                version = "1.2.4.2",
            ),
        ),
    )

    val COMPATIBILITY_LOGICGAMES_2 = Compatibility(
        name = "LogicGames2",
        packageName = "com.andreasabbatini.logicgames2tk",
        apkFileType = ApkFileType.XAPK,
        appIconColor = 0x5A5E6C,
        targets = listOf(AppTarget(version = "1.0.6.8")),
    )

    val COMPATIBILITY_LOGICGAMES_3 = Compatibility(
        name = "LogicGames3",
        packageName = "com.andreasabbatini.logicgames3tk",
        apkFileType = ApkFileType.XAPK,
        appIconColor = 0x5A5E6C,
        targets = listOf(AppTarget(version = "1.0.4.1")),
    )

    val COMPATIBILITY_LOGICGAMES_4 = Compatibility(
        name = "LogicGames4",
        packageName = "com.andreasabbatini.logicgames4tk",
        apkFileType = ApkFileType.XAPK,
        appIconColor = 0x5A5E6C,
        targets = listOf(AppTarget(version = "1.0.4.1")),
    )

    val COMPATIBILITY_LOGICGAMES_5 = Compatibility(
        name = "LogicGames5",
        packageName = "com.andreasabbatini.logicgames5tk",
        apkFileType = ApkFileType.XAPK,
        appIconColor = 0x5A5E6C,
        targets = listOf(AppTarget(version = "1.0.3.9")),
    )

    val COMPATIBILITY_PARKS_SEASONS = Compatibility(
        name = "Parks: Seasons",
        packageName = "com.andreasabbatini.parksseasons",
        apkFileType = ApkFileType.XAPK,
        appIconColor = 0x5A5E6C,
        targets = listOf(AppTarget(version = "1.0.9.4")),
    )

    val COMPATIBILITY_TOWN_AND_COUNTRY = Compatibility(
        name = "Town and Country",
        packageName = "com.andreasabbatini.townandcountry",
        apkFileType = ApkFileType.XAPK,
        appIconColor = 0x5A5E6C,
        targets = listOf(AppTarget(version = "1.6.0.9")),
    )

    // The whole LogicGames family by Andrea Sabbatini: same Xamarin code base,
    // different offsets per app (see logicgames/pro/AppProfiles.kt).
    val COMPATIBILITY_LOGICGAMES_FAMILY = arrayOf(
        COMPATIBILITY_LOGICGAMES,
        COMPATIBILITY_LOGICGAMES_2,
        COMPATIBILITY_LOGICGAMES_3,
        COMPATIBILITY_LOGICGAMES_4,
        COMPATIBILITY_LOGICGAMES_5,
        COMPATIBILITY_PARKS_SEASONS,
        COMPATIBILITY_TOWN_AND_COUNTRY,
    )
}
