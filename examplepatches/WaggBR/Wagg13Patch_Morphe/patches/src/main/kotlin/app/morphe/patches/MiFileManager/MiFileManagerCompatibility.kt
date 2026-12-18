package app.morphe.patches.mifilemanager

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

// Mi File Manager Global "V1-250221" (com.mi.android.globalFileexplorer, versionCode
// 20250221), APK único (APKPure), só arm64-v8a, assinado com a chave de plataforma da Xiaomi.
// Os pacotes com.android.fileexplorer.*, com.fileexplorer.advert.* e miuix.* NÃO são
// ofuscados, mas os nomes são conferidos contra o dex desta versão exata.
internal val MI_FILE_MANAGER_COMPATIBILITY = Compatibility(
    name = "Mi File Manager",
    packageName = "com.mi.android.globalFileexplorer",
    apkFileType = ApkFileType.APK,
    appIconColor = 0xFF6900,
    targets = listOf(
        AppTarget(
            version = "V1-250221",
            versionCode = 20250221,
        ),
    ),
)
