/*
 * Copyright (C) 2026 Wagg13
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.tdm

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.SupportedAbi

// TDM - Files Download Manager 2.2.4 (com.tdm.manager, versionCode 61), .xapk da APKPure
// (base + config.arm64_v8a + config.en + config.mdpi). Código ofuscado (R8) só parcialmente:
// o pacote com.tdm.manager.* mantém o nome, mas rf.l, dd.j, ce.x, ld.b etc. mudam a cada
// versão. Por isso os fingerprints ancoram em classe + método + assinatura e o patch fica
// preso a 2.2.4. O patch não mexe em .so; o versionCode é o mesmo em qualquer ABI.
internal val TDM_COMPATIBILITY = Compatibility(
    name = "TDM",
    packageName = "com.tdm.manager",
    apkFileType = ApkFileType.XAPK,
    appIconColor = 0x1E88E5,
    targets = listOf(
        AppTarget(
            version = "2.2.4",
            versionCodes = mapOf(SupportedAbi.ARM64_V8A to 61),
        ),
    ),
)
