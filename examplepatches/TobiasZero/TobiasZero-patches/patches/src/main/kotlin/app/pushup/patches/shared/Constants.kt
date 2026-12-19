package app.pushup.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_PUSHUP = Compatibility(
        name = "100 Push-Ups",
        packageName = "app.foxyfitness.pushups",
        apkFileType = ApkFileType.XAPK,
        appIconColor = 0x1E1E1E,
        signatures = setOf("fa8bfe515d9728fcc3f29abfd6c234aa0e1bb77c59410bf6f58c09b772118eb9"),
        targets = listOf(
            AppTarget(
                version = "2.18.1",
                minSdk = 27
            )
        )
    )
}
