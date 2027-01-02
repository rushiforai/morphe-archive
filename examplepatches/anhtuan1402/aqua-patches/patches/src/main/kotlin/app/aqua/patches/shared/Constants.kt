package app.aqua.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.SupportedAbi

object Constants {
    val COMPATIBILITY_ZALO = Compatibility(
        name = "Zalo",
        packageName = "com.zing.zalo",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0068FF,
        targets = listOf(
            AppTarget(version = "26.12.02.r1"),
            AppTarget(version = "26.12.02"),
            AppTarget(version = "26.12.01"),
            AppTarget(version = "26.11.01"),
        ),
    )

    val COMPATIBILITY_MESSENGER = Compatibility(
        name = "Messenger",
        packageName = "com.facebook.orca",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0084FF,
        targets = listOf(
            AppTarget(version = "593.0.0.0.56", minSdk = 28),
            AppTarget(version = "591.1.0.72.94", minSdk = 28),
            AppTarget(version = "590.0.0.61.199", minSdk = 28),
            AppTarget(version = "589.0.0.118.98", minSdk = 28),
        ),
    )

    val COMPATIBILITY_FACEBOOK = Compatibility(
        name = "Facebook",
        packageName = "com.facebook.katana",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0866FF,
        targets = listOf(
            AppTarget(
                version = "591.1.0.61.56",
                versionCodes = mapOf(SupportedAbi.ARM64_V8A to 708120120),
                minSdk = 30,
                description = "Android 11+ (arm64-v8a, 160-640dpi, APKM)",
            ),
            AppTarget(
                version = "590.1.0.55.111",
                versionCodes = mapOf(SupportedAbi.ARM64_V8A to 708024899),
                minSdk = 30,
                description = "Android 11+ (480dpi, arm64-v8a)",
            ),
            AppTarget(
                version = "590.0.0.3.111",
                minSdk = 30,
                description = "Android 11+",
            ),
        ),
    )

    val COMPATIBILITY_LOCKET = Compatibility(
        name = "Locket Widget",
        packageName = "com.locket.Locket",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xFFB000,
        targets = listOf(
            AppTarget(
                version = "2.6.2",
                minSdk = 27,
                description = "Android 8.1+ (universal)",
            ),
            AppTarget(
                version = "2.5.2",
                minSdk = 27,
                description = "Android 8.1+ (universal)",
            ),
        ),
    )

    val COMPATIBILITY_BLOCK_BLAST = Compatibility(
        name = "Block Blast!",
        packageName = "com.block.juggle",
        apkFileType = ApkFileType.XAPK,
        appIconColor = 0x4CAF50,
        targets = listOf(
            AppTarget(
                version = "11.2.9",
                minSdk = 25,
                description = "Android 7.1+ (XAPK)",
            ),
            AppTarget(
                version = "11.2.8",
                minSdk = 25,
                description = "Android 7.1+ (XAPK)",
            ),
            AppTarget(
                version = "11.2.6",
                minSdk = 25,
                description = "Android 7.1+ (XAPK)",
            ),
            AppTarget(
                version = "11.2.5",
                minSdk = 25,
                description = "Android 7.1+ (XAPK)",
            ),
            AppTarget(
                version = "11.2.4",
                minSdk = 25,
                description = "Android 7.1+ (XAPK)",
            ),
            AppTarget(
                version = "11.2.2",
                minSdk = 25,
                description = "Android 7.1+ (XAPK)",
            ),
            AppTarget(
                version = "10.4.5",
                minSdk = 25,
                description = "Android 7.1+ (XAPK)",
            ),
        ),
    )
}
