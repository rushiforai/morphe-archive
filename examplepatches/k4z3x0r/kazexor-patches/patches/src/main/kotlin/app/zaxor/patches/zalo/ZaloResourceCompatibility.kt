/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.patches.zalo

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.SupportedAbi

/** Only for resource or UI patches audited on the exact experimental stock build. */
internal val ZALO_AUDITED_RESOURCE_COMPATIBILITY = Compatibility(
    name = "Zalo",
    packageName = "com.zing.zalo",
    description = "Fast and reliable messaging, HD voice and video calls, file sharing, and social moments.",
    apkFileType = ApkFileType.APKM,
    appIconColor = 0x0068FF,
    targets = listOf(
        AppTarget(version = "26.12.01", minSdk = 32),
        AppTarget(
            version = "26.12.02",
            versionCodes = mapOf(SupportedAbi.ARM64_V8A to 261202903),
            isExperimental = true,
            minSdk = 29,
        ),
        AppTarget(
            version = "26.12.02.r1",
            versionCodes = mapOf(SupportedAbi.ARM64_V8A to 261202911),
            isExperimental = true,
            minSdk = 24,
        ),
    ),
)
