package app.morphe.patches.yoosee

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.SupportedAbi

// Yoosee 6.47.1 (versionCode 6464), bundle split (base + config.*), instalado via .xapk da APKPure.
// Os pacotes do app (com.jwkj.*, com.gwell.GWAdSDK.*) mantêm os nomes de classe, mas as classes
// de "ligação" entre eles (il.*, hl.*, gl.a, wm.b) são ofuscadas pelo R8: os patches ficam presos
// a esta versão exata.
internal val YOOSEE_COMPATIBILITY = Compatibility(
    name = "Yoosee",
    packageName = "com.yoosee",
    apkFileType = ApkFileType.XAPK,
    appIconColor = 0x3090F0,
    targets = listOf(
        AppTarget(
            version = "6.47.1",
            versionCodes = mapOf(SupportedAbi.ARM64_V8A to 6464),
        ),
    ),
)
