package app.morphe.patches.autotransfer

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.SupportedAbi

// Auto Transfer: Phone To SD Card 1.73 (com.sparkapps.autotransfer.ks, versionCode 73),
// .xapk (base + config.arm64_v8a + config.en + config.fr + config.mdpi).
// Versão exigida pelo patch: aparece para o usuário no Morphe, evitando que ele aplique
// em outra versão e ocorram erros de incompatibilidade.
internal val AUTOTRANSFER_COMPATIBILITY = Compatibility(
    name = "Auto Transfer: Phone To SD Card",
    packageName = "com.sparkapps.autotransfer.ks",
    apkFileType = ApkFileType.XAPK,
    appIconColor = 0x0D71F9,
    targets = listOf(
        AppTarget(
            version = "1.73",
            versionCodes = mapOf(SupportedAbi.ARM64_V8A to 73),
        ),
    ),
)
