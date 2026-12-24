package id.ikuradachi.patches.crunchyroll.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_CRUNCHYROLL = Compatibility(
        name = "Crunchyroll",
        packageName = "com.crunchyroll.crunchyroid",
        apkFileType = ApkFileType.APKM_REQUIRED,
        signatures = setOf(
            "1c2dbdd136487d30a37ee0ee380e615e8a2341c0f2ac91165199e54b744c7ec7",
        ),
        targets = listOf(
            AppTarget(version = "3.132.2", minSdk = 26),
        ),
    )
}
