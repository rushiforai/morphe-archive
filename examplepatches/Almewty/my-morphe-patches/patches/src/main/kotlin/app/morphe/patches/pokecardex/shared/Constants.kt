package app.morphe.patches.pokecardex.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_POKECARDEX = Compatibility(
        name = "Pokecardex",
        packageName = "com.application.pokecardex",
        // APKMirror offers Pokecardex only as a bundle (APKM).
        apkFileType = ApkFileType.APKM,
        targets = listOf(
            AppTarget(version = "8.20.2"),
        ),
    )
}
