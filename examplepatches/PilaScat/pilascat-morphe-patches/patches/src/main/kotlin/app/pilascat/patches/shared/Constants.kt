package app.pilascat.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_NYT = Compatibility(
        name = "The New York Times",
        packageName = "com.nytimes.android",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x121212,
        signatures = setOf(
            "4ddc7c55449e05f2518961fcd5f219763a0160c4c04c6e443f9b864c10e2fb26"
        ),
        targets = listOf(
            AppTarget(
                version = "12.5.0",
                minSdk = 29
            )
        )
    )

    val COMPATIBILITY_WSJ = Compatibility(
        name = "The Wall Street Journal",
        packageName = "wsj.reader_sp",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x005387,
        signatures = setOf(
            "23bb0cd3b5fbc3fdd4f869b2c423ef79ea25ff7c54b06ea29ccd49472f66451f"
        ),
        targets = listOf(
            AppTarget(
                version = "15.15.0.46456",
                minSdk = 24
            )
        )
    )

    val COMPATIBILITY_REUTERS = Compatibility(
        name = "Reuters",
        packageName = "com.thomsonreuters.reuters",
        apkFileType = ApkFileType.XAPK,
        appIconColor = 0xFF8000,
        signatures = setOf(
            "ea8ac7f9f238ad63dc9e3dbb291667ca97405a9b1ba908ae0bad7d703dfe7601"
        ),
        targets = listOf(
            AppTarget(
                version = "8.2.1",
                minSdk = 29
            )
        )
    )

    val COMPATIBILITY_METEO3B = Compatibility(
        name = "3B Meteo",
        packageName = "com.Meteosolutions.Meteo3b",
        apkFileType = ApkFileType.XAPK,
        appIconColor = 0x005B9A,
        signatures = setOf(
            "41ff2de94fb33930710f72093bbf102dc03e35f9a60e96693b7cd090bd5b2bfb"
        ),
        targets = listOf(
            AppTarget(
                version = "4.9.24",
                minSdk = 23
            )
        )
    )

    val COMPATIBILITY_WETTER = Compatibility(
        name = "WetterOnline",
        packageName = "de.wetteronline.wetterapp",
        apkFileType = ApkFileType.XAPK,
        appIconColor = 0x009EE0,
        signatures = setOf(
            "7bf4ea7a5cdc7309e1c9984ceff666e99852599be0b8b8ab5c83e0656fdf7a7e"
        ),
        targets = listOf(
            AppTarget(
                version = "2026.23.1",
                minSdk = 32
            )
        )
    )

    val COMPATIBILITY_X = Compatibility(
        name = "X",
        packageName = "com.twitter.android",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x000000,
        signatures = setOf(
            "0fd9a0cfb07b65950997b4eaebdc53931392391aa406538a3b04073bc2ce2fe9"
        ),
        targets = listOf(
            AppTarget(
                version = "12.48.1-prod.01",
                minSdk = 32
            ),
            AppTarget(
                version = "12.43.0-prod.01",
                minSdk = 32
            )
        )
    )
}
