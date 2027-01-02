package app.ch4s3r.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_GETCARDS = Compatibility(
        name = "getcards",
        packageName = "io.cards.getcards",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x1E1E1E,
        targets = listOf(
            AppTarget(version = "6.3.1"),
            AppTarget(version = null, isExperimental = true),
        ),
    )

    val COMPATIBILITY_OEBB = Compatibility(
        name = "ÖBB",
        packageName = "at.oebb.ts",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xE2002A,
        targets = listOf(
            AppTarget(version = "5.2645.0.2313.27159"),
            AppTarget(version = null, isExperimental = true),
        ),
    )

    val COMPATIBILITY_BEEPER = Compatibility(
        name = "Beeper",
        packageName = "com.beeper.android",
        apkFileType = ApkFileType.APKS,
        appIconColor = 0x000000,
        targets = listOf(
            AppTarget(version = "4.66.2"),
            AppTarget(version = null, isExperimental = true),
        ),
    )

    val COMPATIBILITY_RECIPEKEEPER = Compatibility(
        name = "Recipe Keeper",
        packageName = "com.tudorspan.recipekeeper",
        apkFileType = ApkFileType.APKS,
        appIconColor = 0xC0392B,
        targets = listOf(
            AppTarget(version = "3.46.1.0"),
        ),
    )

    val COMPATIBILITY_MY_RECIPE_BOX = Compatibility(
        name = "My Recipe Box",
        packageName = "fr.recettetek",
        apkFileType = ApkFileType.APKS,
        appIconColor = 0xE64A19,
        targets = listOf(
            AppTarget(version = "8.11.7"),
            AppTarget(version = null, isExperimental = true),
        ),
    )
}


object PizzappConstants {
    /** Pizzapp — pizza ordering (`fisico.pizzapp`), a Cordova app. */
    val COMPATIBILITY_PIZZAPP = Compatibility(
        name = "Pizzapp",
        packageName = "fisico.pizzapp",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xFFC107,
        targets = listOf(
            AppTarget(version = "1.9.8.0"),
            AppTarget(version = null, isExperimental = true),
        ),
    )
}
