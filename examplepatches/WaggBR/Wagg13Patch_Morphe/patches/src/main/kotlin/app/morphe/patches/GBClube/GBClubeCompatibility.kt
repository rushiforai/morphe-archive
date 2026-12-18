/*
 * Copyright (C) 2026 Wagg13
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.gbclube

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.SupportedAbi

// GB Clube 4.2.18 (com.devmarques.gcambrasil, versionCode 191), .xapk (base + config.arm64_v8a
// + config.en + config.fr + config.hdpi). App Flutter: a lógica de VIP/paywall/anúncio roda em
// Dart AOT (libapp.so, ofuscado). O que o patch toca é o código Java/Kotlin nativo, que nesta
// build NÃO está ofuscado no SDK do RevenueCat (com.revenuecat.purchases.* com nomes legíveis)
// e no plugin google_mobile_ads (ofuscado, ancorado por string/método).
// Travado em 4.2.18 de propósito: os nomes h8/I, S7/i e S7/j são do R8 desta versão.
internal val GBCLUBE_COMPATIBILITY = Compatibility(
    name = "GB Clube",
    packageName = "com.devmarques.gcambrasil",
    apkFileType = ApkFileType.XAPK,
    appIconColor = 0x2E7D32,
    targets = listOf(
        AppTarget(
            version = "4.2.18",
            versionCodes = mapOf(SupportedAbi.ARM64_V8A to 191),
        ),
    ),
)
