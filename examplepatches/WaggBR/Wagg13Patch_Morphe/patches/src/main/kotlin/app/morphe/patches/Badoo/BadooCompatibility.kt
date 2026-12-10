/*
 * Copyright (C) 2026 Wagg13
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.badoo

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.SupportedAbi

// Badoo 5.494.0 (com.badoo.mobile, versionCode 5845), .xapk da APKPure (base + config.armeabi_v7a
// + idioma/dpi). minSdk 32, targetSdk 36. Código ofuscado por R8: só os pacotes com.badoo.*,
// com.bumble.*, com.magiclab.* mantêm nome em parte; classes como b.zqj, b.s5z, b.vqg, b.ou
// mudam a cada versão. Por isso os fingerprints ancoram em string literal, e onde isso não basta
// em classe + assinatura, e o patch fica preso a 5.494.0.
// O versionCode foi lido do split armeabi_v7a; confirmar no arm64 antes de listar a ABI.
internal val BADOO_COMPATIBILITY = Compatibility(
    name = "Badoo",
    packageName = "com.badoo.mobile",
    apkFileType = ApkFileType.XAPK,
    appIconColor = 0x783BF9,
    targets = listOf(
        AppTarget(
            version = "5.494.0",
            versionCodes = mapOf(SupportedAbi.ARMEABI_V7A to 5845),
        ),
    ),
)
