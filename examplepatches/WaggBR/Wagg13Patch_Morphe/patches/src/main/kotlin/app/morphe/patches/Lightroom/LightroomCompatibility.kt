package app.morphe.patches.lightroom

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

// Lightroom 12.0.11 (versionCode 711201110). Conferido contra o smali do APK stock
// baixado do APKMirror (signer da Adobe). O alvo anterior era a 12.0.10; esta versão
// tem o PairIP removível e o estado Premium em Lkh/b;->getAccountStatus().
object LightroomCompatibility {
    val LIGHTROOM_12_0_11 = Compatibility(
        name = "Lightroom",
        packageName = "com.adobe.lrmobile",
        apkFileType = ApkFileType.APKM,
        targets = listOf(
            AppTarget(version = "12.0.11", versionCode = 711201110)
        )
    )
}
