package app.morphe.patches.claude

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.SupportedAbi

// Claude 1.261119.19, 1.261120.19, 1.261209.19 e 1.261211.19 (bundle split base + config.*, instalado via .xapk).
// O app é ofuscado (R8): nomes de classe e método mudam a cada versão. Os patches ancoram em
// literais (DSN do Sentry, strings do GMS, flags) e conferem o resultado antes de gravar.
internal val CLAUDE_COMPATIBILITY = Compatibility(
    name = "Claude",
    packageName = "com.anthropic.claude",
    apkFileType = ApkFileType.XAPK,
    appIconColor = 0xD97757,
    targets = listOf(
        AppTarget(
            version = "1.261119.19",
            versionCodes = mapOf(SupportedAbi.ARM64_V8A to 26111919),
        ),
        AppTarget(
            version = "1.261120.19",
            versionCodes = mapOf(SupportedAbi.ARM64_V8A to 26112019),
        ),
        AppTarget(
            version = "1.261209.19",
            versionCodes = mapOf(SupportedAbi.ARM64_V8A to 26120919),
        ),
        AppTarget(
            version = "1.261211.19",
            versionCodes = mapOf(SupportedAbi.ARM64_V8A to 26121119),
        ),
    ),
)
