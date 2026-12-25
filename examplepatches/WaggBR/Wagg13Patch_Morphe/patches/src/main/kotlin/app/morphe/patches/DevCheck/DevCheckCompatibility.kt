/*
 * Copyright (C) 2026 Wagg13
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.devcheck

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

// DevCheck Device & System Info 6.68 (versionCode 668) e 6.77 (versionCode 677), .apkm do
// APKMirror (base + config.arm64_v8a + config.*/density). O app é protegido por PairIP com VM
// nativa e métodos virtualizados: qualquer build reassinado morre na largada em
// libpairipcore.so, então todos os patches desta pasta dependem do framework oculto de
// restauração PairIP (resources/pairip/flar2.devcheck-<versionCode>.tsv/.stubs + key-*.bin).
// Artefatos 677: TSV derivado da colheita do mod RootDevice (com.aantik.vmrunnerlogger,
// 1521 campos/36 holders conferidos contra o static map do dex); chaves MKEY derivadas dos
// padrões XOR da janela .text (idêntica ao 6.68 já desembrulhado), verificadas com
// NativeLibraryKey/ElfImage (matchesResult=true nas 3 libs).
internal val DEVCHECK_COMPATIBILITY = Compatibility(
    name = "DevCheck",
    packageName = "flar2.devcheck",
    apkFileType = ApkFileType.APKM,
    appIconColor = 0x4CA044,
    targets = listOf(
        AppTarget(version = "6.68", versionCode = 668),
        AppTarget(version = "6.77", versionCode = 677),
    ),
)
