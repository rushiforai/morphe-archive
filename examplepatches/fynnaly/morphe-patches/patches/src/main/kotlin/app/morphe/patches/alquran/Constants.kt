package app.morphe.patches.alquran

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_ALQURAN = Compatibility(
        name = "Al-Quran Indonesia",
        description = "Al-Quran digital dengan terjemahan Indonesia (PT Dalfindo Pustaka Digital)",
        packageName = "com.andi.alquran.id",
        // APKMirror ships 3.1.76 as an APKM bundle (base + config splits).
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x2E7D32,
        signatures = setOf(
            // APKMirror 3.1.76 (376) bundle, cert CN=Andi Susilo.
            "f81f676f7a9a5aaf018ae72e41ada6a72d389417fab67d1235a85b0752ce28e3"
        ),
        targets = listOf(
            AppTarget(
                version = "3.1.76",
                description = "Verified against the APKMirror APKM bundle (versionCode 376); " +
                    "ad and analytics fingerprints checked in base.apk classes*.dex"
            ),
        )
    )
}
