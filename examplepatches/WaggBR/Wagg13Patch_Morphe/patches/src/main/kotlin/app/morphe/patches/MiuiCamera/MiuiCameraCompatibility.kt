package app.morphe.patches.miuicamera

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object MiuiCameraCompatibility {
    // Travado em 6.7.000500.0 (versionCode 670005000) de propósito: o R8 renomeia as classes a cada
    // versão (Vr.g, Te.c, ...), então os fingerprints foram escritos e conferidos contra o dex desta
    // build (APKMirror, arm64-v8a, minAPI 29). O app é a câmera do HyperOS/MIUI (assinada com a
    // chave de plataforma da Xiaomi). Ver IA-Tools/docs/miui-camera/README.md.
    val MIUI_CAMERA = Compatibility(
        name = "Xiaomi Camera",
        packageName = "com.android.camera",
        apkFileType = ApkFileType.APK,
        targets = listOf(
            AppTarget(version = "6.7.000500.0", versionCode = 670005000)
        )
    )
}
