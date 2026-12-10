package app.morphe.patches.pvzfree

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.SupportedAbi

// Plants vs. Zombies FREE 3.19.0 (versionCode 3190), bundle split (base + config.arm64_v8a),
// instalado via .xapk da APKPure. A jogada inteira (sol, custo, recarga das cartas) roda no
// codigo nativo lib/arm64-v8a/libpvz.so; o Java so cuida de anuncios, compras e rede.
// Por isso os patches de jogabilidade so existem para arm64-v8a e para esta versao exata:
// eles procuram o corpo original das funcoes e se recusam a aplicar se nao baterem byte a byte.
internal val PVZ_FREE_COMPATIBILITY = Compatibility(
    name = "Plants vs. Zombies FREE",
    packageName = "com.ea.game.pvzfree_row",
    apkFileType = ApkFileType.XAPK,
    appIconColor = 0x4CAF50,
    targets = listOf(
        AppTarget(
            version = "3.19.0",
            versionCodes = mapOf(SupportedAbi.ARM64_V8A to 3190),
        ),
    ),
)
