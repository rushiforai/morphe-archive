package app.morphe.patches.pixellauncher

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object PixelLauncherCompatibility {
    // Travado em 16 (versionCode 907, minSdk 36, APKMirror "16-907_minAPI36nodpi") de propósito.
    // Os pacotes com.android.launcher3 / com.android.quickstep NÃO são ofuscados, então os
    // fingerprints ancoram em classe + nome de método. A única exceção é Lw7/m0;->a()Z (R8),
    // achada pelo conteúdo (retorno Z, sem parâmetros, chama DeviceConfig.addOnPropertiesChangedListener).
    // Quando o Pixel Launcher mudar de versão, o patch falha alto (contagem de chamadas
    // reescritas diferente da esperada) em vez de aplicar pela metade.
    val PIXEL_LAUNCHER = Compatibility(
        name = "Pixel Launcher",
        packageName = "com.google.android.apps.nexuslauncher",
        apkFileType = ApkFileType.APK,
        targets = listOf(
            AppTarget(version = "16", versionCode = 907, minSdk = 36,
                description = "Android 16 (API 36) only. Android 15 and 17 have official Pixel Launcher builds.")
        )
    )
}
