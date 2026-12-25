package mightymich.morphe.patches.com.basel.mangra

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object MangraCompatibility {
    val MANGRA = Compatibility(
        name = "Mangra - Manga Translator",
        packageName = "com.basel.mangra",
        apkFileType = ApkFileType.APK,
        targets = listOf(
            AppTarget(version = "1.5"),
            AppTarget(version = "1.7"),
        ),
        appIconColor = 0xFF5722,
    )
}
