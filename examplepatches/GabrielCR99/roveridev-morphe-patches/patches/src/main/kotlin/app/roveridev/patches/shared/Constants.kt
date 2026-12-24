/*
 * Copyright © 2026 roveridev
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.roveridev.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val SHOPEE_BR = Compatibility(
        name = "Shopee",
        packageName = "com.shopee.br",
        // Shopee ships as split APKs (feature modules such as dfpluginmigoo), so the
        // full bundle is needed: a base.apk alone is missing on-demand modules.
        apkFileType = ApkFileType.APKS_REQUIRED,
        appIconColor = 0xEE4D2D,
        // SHA-256 of the Garena Online signing certificate. Patching a re-signed APK is refused.
        signatures = setOf(
            "621c7b228d3e8f84278a445b228b82a9acfca7e45ef7a0fadb1cada7d87e1a02",
        ),
        targets = listOf(
            AppTarget(version = "3.85.37"),
        ),
    )
}
