// SPDX-License-Identifier: AGPL-3.0-or-later

package app.bliola.patches.discord.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

internal object Constants {
    val COMPATIBILITY_DISCORD = Compatibility(
        name = "Discord",
        packageName = "com.discord",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x5865F2,
        signatures = setOf(
            "3c39d23cf9367849a5c699395647fe0e5bfea5a1f1f40d8c717ddc70f8bfa113"
        ),
        targets = listOf(
            AppTarget(
                version = "359.20 - Stable",
                minSdk = 24
            )
        )
    )
}
