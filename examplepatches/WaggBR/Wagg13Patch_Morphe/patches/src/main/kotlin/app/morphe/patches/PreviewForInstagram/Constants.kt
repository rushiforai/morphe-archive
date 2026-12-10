package app.morphe.patches.previewforinstagram

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.SupportedAbi

// Preview for Instagram Feed 2.12.1 (io.onelightapps.inpreview, versionCode 406).
// Bundle split (base + config.*), instalado via .xapk. O app é ofuscado (R8): os nomes das
// classes do app (k66, j66...) mudam a cada versão, então os patches ancoram em strings e em
// classes de bibliotecas que não são ofuscadas (AppLovin MAX, Adapty).
internal val PREVIEW_COMPATIBILITY = Compatibility(
    name = "Preview for Instagram Feed",
    packageName = "io.onelightapps.inpreview",
    apkFileType = ApkFileType.XAPK,
    appIconColor = 0xE1306C,
    targets = listOf(
        AppTarget(
            version = "2.12.1",
            versionCodes = mapOf(SupportedAbi.ARM64_V8A to 406),
        ),
    ),
)
