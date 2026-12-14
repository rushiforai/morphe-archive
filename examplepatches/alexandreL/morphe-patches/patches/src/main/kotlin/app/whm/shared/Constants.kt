package app.whm.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_WHM = Compatibility(
        name = "Wim Hof Method",
        packageName = "nl.deckeron.apps.innerfire",
        apkFileType = ApkFileType.APK,
        // Couleur de fond de l'icône dans Morphe Manager. Doit tenir sur 0xRRGGBB.
        appIconColor = 0x0F1A24,
        targets = listOf(
            // Version contre laquelle les patches sont écrits et validés.
            AppTarget(version = "80.1.37")
        )
    )
}
