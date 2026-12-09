package io.github.segfawlt.zalo.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.SupportedAbi

object Constants {
    val COMPATIBILITY_ZALO = Compatibility(
        name = "Zalo",
        packageName = "com.zing.zalo",
        apkFileType = ApkFileType.XAPK,
        appIconColor = 0x0068FF,
        targets = listOf(
            AppTarget(
                version = "26.11.02",
                versionCodes = mapOf(SupportedAbi.ARM64_V8A to 261102901),
            ),
            AppTarget(
                version = "26.11.01",
                versionCodes = mapOf(SupportedAbi.ARM64_V8A to 261101901),
                minSdk = 29,
            ),
        ),
    )
}
