/*
 * Copyright (C) 2026 Wagg13
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.gpsspeedometer

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

// GPS SpeedoMeter 1.3.2 (com.wissemspeed, versionCode 8). APK de 2015, SDK mínimo 8 e alvo 19,
// sem bibliotecas nativas (.so) e sem ofuscação nas classes do app. Os patches mexem em
// MainActivity e SaveRecords por nome de classe, então ficam presos a esta versão exata.
internal val GPS_SPEEDOMETER_COMPATIBILITY = Compatibility(
    name = "GPS SpeedoMeter",
    packageName = "com.wissemspeed",
    apkFileType = ApkFileType.APK,
    appIconColor = 0x1E88E5,
    targets = listOf(
        AppTarget(
            version = "1.3.2",
            isExperimental = false,
            minSdk = null,
        ),
    ),
)
