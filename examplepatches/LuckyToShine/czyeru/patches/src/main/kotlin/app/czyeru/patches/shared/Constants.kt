package app.czyeru.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_CINEVI = Compatibility(
        name = "Cinevi",
        packageName = "com.movievn.cinevi",
        apkFileType = ApkFileType.APK,
        appIconColor = 0xE50914,
        targets = listOf(
            AppTarget(
                version = "4.0.0"
            )
        )
    )

    val COMPATIBILITY_STICKERLY = Compatibility(
        name = "Sticker.ly",
        packageName = "com.snowcorp.stickerly.android",
        apkFileType = ApkFileType.XAPK,
        appIconColor = 0x2E5FFF,
        targets = listOf(
            AppTarget(
                version = "3.43.0"
            )
        )
    )

    val COMPATIBILITY_UVM = Compatibility(
        name = "Conexión Lince UVM",
        packageName = "edu.uvmnet.servicio_alumno",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xD7282F,
        targets = listOf(
            // The patch edits the compiled JavaScript, so it only matches the bundle of this build.
            AppTarget(
                version = "1.0.63"
            )
        )
    )

    val COMPATIBILITY_IRIS_GALLERY = Compatibility(
        name = "Iris Gallery",
        packageName = "com.iris.gallery",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x6750A4,
        targets = listOf(
            // The app is obfuscated, so the fingerprints and the extension only match this build.
            AppTarget(
                version = "0.8.0"
            )
        )
    )

    val COMPATIBILITY_SIMPLE_TIME_TRACKER = Compatibility(
        name = "Simple Time Tracker",
        packageName = "com.razeeman.util.simpletimetracker",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x2196F3,
        targets = listOf(
            // Class and method names are not obfuscated; verified on 1.60 and 1.62.
            AppTarget(
                version = "1.62"
            ),
            AppTarget(
                version = "1.60"
            )
        )
    )

    val COMPATIBILITY_BATTLE_CATS = Compatibility(
        name = "The Battle Cats",
        packageName = "jp.co.ponos.battlecatsen",
        // The native library and the asset packs are in splits, so base.apk alone is not enough.
        apkFileType = ApkFileType.APKS_REQUIRED,
        appIconColor = 0xFFCC00,
        targets = listOf(
            // Not yet tested enough on phones.
            AppTarget(
                version = "15.7.0",
                isExperimental = true
            )
        )
    )

    val COMPATIBILITY_LOOP_HABIT_TRACKER = Compatibility(
        name = "Loop Habit Tracker",
        packageName = "org.isoron.uhabits",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x1976D2,
        targets = listOf(
            // Resource patches only: the release is minified, but resource names are kept. Checked against
            // the v2.3.2 source; not yet tried on a real APK.
            AppTarget(
                version = "2.3.2",
                isExperimental = true
            )
        )
    )

    val COMPATIBILITY_ETAR = Compatibility(
        name = "Etar",
        packageName = "ws.xsoh.etar",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x41C3B1,
        targets = listOf(
            // The release is not minified, so the fingerprints match the class and method names of the
            // v1.0.59 source. Not yet tried on a real APK.
            AppTarget(
                version = "1.0.59",
                isExperimental = true
            )
        )
    )

    val COMPATIBILITY_THREADS = Compatibility(
        name = "Threads",
        packageName = "com.instagram.barcelona",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x000000,
        targets = listOf(
            // [sin verificar] The version ReVanced's Threads "Hide ads" patch targets. These patches were
            // written without the APK; only the ad fingerprint comes from a patch tested on this build.
            AppTarget(
                version = "382.0.0.51.85",
                isExperimental = true
            )
        )
    )

    val COMPATIBILITY_WATTPAD = Compatibility(
        name = "Wattpad",
        packageName = "wp.wattpad",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xFF6122,
        targets = listOf(
            // [sin verificar] Latest version seen in search results; there was no APK to check it against.
            AppTarget(
                version = "11.28.1",
                isExperimental = true
            )
        )
    )

    val COMPATIBILITY_MERCADO_LIBRE = Compatibility(
        name = "Mercado Libre",
        packageName = "com.mercadolibre",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xFFE600,
        targets = listOf(
            // [sin verificar] The newest version found in a public Exodus Privacy report; there was no APK to check it against.
            AppTarget(
                version = "10.391.1",
                isExperimental = true
            )
        )
    )

    val COMPATIBILITY_TASKS = Compatibility(
        name = "Tasks.org",
        packageName = "org.tasks",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x2196F3,
        targets = listOf(
            // The generic (F-Droid) build. R8 keeps class names, but lambdas are merged, so the
            // fingerprints only match this build.
            AppTarget(
                version = "15.14.1"
            )
        )
    )
}
