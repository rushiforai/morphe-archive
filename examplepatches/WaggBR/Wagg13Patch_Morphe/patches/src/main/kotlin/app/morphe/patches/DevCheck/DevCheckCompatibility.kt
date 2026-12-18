/*
 * Copyright (C) 2026 Wagg13
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.devcheck

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

// DevCheck Device & System Info 6.68 (flar2.devcheck, versionCode 668), .apkm do APKMirror
// (base + config.arm64_v8a + config.hdpi/xxhdpi/xxxhdpi). O app é protegido por PairIP com VM
// nativa e métodos virtualizados: qualquer build reassinado morre na largada em
// libpairipcore.so, então todos os patches desta pasta dependem do framework oculto de
internal val DEVCHECK_COMPATIBILITY = Compatibility(
    name = "DevCheck",
    packageName = "flar2.devcheck",
    apkFileType = ApkFileType.APKM,
    appIconColor = 0x4CA044,
    targets = listOf(
        AppTarget(version = "6.68", versionCode = 668),
    ),
)
