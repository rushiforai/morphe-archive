package app.morphe.patches.miuinotes

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.SupportedAbi

// Xiaomi Notes (com.miui.notes) 3.3.2.3, versionCode 3323, bundle do APKMirror (arm64-v8a, minAPI 29).
// O app é ofuscado (R8) e os shims abaixo foram levantados a partir desta versão exata.
internal val MIUI_NOTES_COMPATIBILITY = Compatibility(
    name = "Xiaomi Notes",
    packageName = "com.miui.notes",
    apkFileType = ApkFileType.APKM,
    appIconColor = 0xFFB400,
    targets = listOf(
        AppTarget(
            version = "3.3.2.3",
            versionCodes = mapOf(SupportedAbi.ARM64_V8A to 3323),
        ),
    ),
)
