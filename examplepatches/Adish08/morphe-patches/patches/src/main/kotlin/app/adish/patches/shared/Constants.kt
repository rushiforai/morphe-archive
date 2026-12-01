package app.adish.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_JAINPANCHANG = Compatibility(
        name = "Jain Panchang",
        packageName = "com.jaindarshan.panchangtithi",
        apkFileType = ApkFileType.APKS,
        appIconColor = 0xD50000,
        targets = listOf(
            AppTarget(version = "10.4.2", description = "Verified build"),
            AppTarget(version = "10.2"),
            AppTarget(version = null, isExperimental = true),
        )
    )

    val COMPATIBILITY_LINGQ = Compatibility(
        name = "LingQ",
        packageName = "com.linguist",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x2F7CF6,
        targets = listOf(
            AppTarget(version = "7.0.36", minSdk = 32, description = "Verified build"),
            AppTarget(version = null, isExperimental = true),
        )
    )

    val COMPATIBILITY_ASTROSAGE = Compatibility(
        name = "AstroSage Kundli",
        packageName = "com.ojassoft.astrosage",
        apkFileType = ApkFileType.XAPK,
        appIconColor = 0xFF6F00,
        targets = listOf(
            AppTarget(version = "32.6", minSdk = 23, description = "Verified build"),
            AppTarget(version = null, isExperimental = true),
        )
    )

    val COMPATIBILITY_BLINKIST = Compatibility(
        name = "Blinkist",
        packageName = "com.blinkslabs.blinkist.android",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x2CE080,
        targets = listOf(
            AppTarget(version = "10.10.13", minSdk = 29, description = "Verified build"),
            AppTarget(version = null, isExperimental = true),
        )
    )

    val COMPATIBILITY_HEADWAY = Compatibility(
        name = "Headway",
        packageName = "com.headway.books",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0066FF,
        targets = listOf(
            AppTarget(version = "3.184.0", minSdk = 32, description = "Verified build"),
            AppTarget(version = null, isExperimental = true),
        )
    )

    val COMPATIBILITY_LEHRA_PRO = Compatibility(
        name = "Lehra Studio Pro",
        packageName = "au.com.lehrastudio.lehrastudiopro",
        apkFileType = ApkFileType.XAPK,
        appIconColor = 0x8E24AA,
        targets = listOf(
            AppTarget(version = "2.8.1", minSdk = 23, description = "Verified build"),
            AppTarget(version = null, isExperimental = true),
        )
    )

    val COMPATIBILITY_LEHRA_SARANGI = Compatibility(
        name = "Lehra Studio Sarangi",
        packageName = "au.com.lehrastudio.lehrastudiosarangi",
        apkFileType = ApkFileType.XAPK,
        appIconColor = 0x6A1B9A,
        targets = listOf(
            AppTarget(version = "2.6.0", minSdk = 23, description = "Verified build"),
            AppTarget(version = null, isExperimental = true),
        )
    )

    val COMPATIBILITY_LEHRA_ULTIMATE = Compatibility(
        name = "Lehra Studio Ultimate",
        packageName = "au.com.lehrastudio.lehrastudioultimate",
        apkFileType = ApkFileType.XAPK,
        appIconColor = 0x4A148C,
        targets = listOf(
            AppTarget(version = "3.1.9", minSdk = 23, description = "Verified build"),
            AppTarget(version = null, isExperimental = true),
        )
    )

    val COMPATIBILITY_RHYTHM = Compatibility(
        name = "Rhythm with Tabla & Tanpura",
        packageName = "com.psslabs.rhythm",
        apkFileType = ApkFileType.XAPK,
        appIconColor = 0xE65100,
        targets = listOf(
            AppTarget(version = "6.29.1", minSdk = 23, description = "Verified build"),
            AppTarget(version = null, isExperimental = true),
        )
    )

    val COMPATIBILITY_PIANO_PERFECT = Compatibility(
        name = "Perfect Piano",
        packageName = "com.gamestar.pianoperfect",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x1E88E5,
        targets = listOf(
            AppTarget(version = "7.7.0", minSdk = 23, description = "Verified build"),
            AppTarget(version = null, isExperimental = true),
        )
    )

    val COMPATIBILITY_MUSIC_STUDIO = Compatibility(
        name = "ORG 2026 (Music Studio)",
        packageName = "com.sofeh.android.musicstudio3",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x3949AB,
        targets = listOf(
            AppTarget(version = "2026.12.03", minSdk = 24, description = "Verified build"),
            AppTarget(version = null, isExperimental = true),
        )
    )

    val COMPATIBILITY_BANDISH = Compatibility(
        name = "Bandish",
        packageName = "com.pm2877.bandish",
        apkFileType = ApkFileType.XAPK,
        appIconColor = 0xD81B60,
        targets = listOf(
            AppTarget(version = "1.6.3", minSdk = 32, description = "Verified build"),
            AppTarget(version = null, isExperimental = true),
        )
    )
}
