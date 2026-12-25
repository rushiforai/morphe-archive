package app.morphe.patches.solidexplorer

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

// Classes obfuscadas conferidas no dex do APK 3.7.2b (versionCode 307021).
// O R8 renomeia as classes a cada build, então estas constantes valem só para esta versão.
// LicenseDetails = ff4 (ctor com 6 params), LicensingManager = k, LicenseState mantém o nome.
internal const val LICENSE_DETAILS = "Lff4;"
internal const val LICENSE_STATE = "Lpl/solidexplorer/licensing/LicenseState;"
internal const val LICENSING_MANAGER = "Lpl/solidexplorer/licensing/k;"

object SolidExplorerCompatibility {
    val SOLID_EXPLORER = Compatibility(
        name = "Solid Explorer",
        packageName = "pl.solidexplorer2",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x039BE5,
        targets = listOf(
            AppTarget(version = "3.7.2b", versionCode = 307021, minSdk = 24)
        ),
    )
}
