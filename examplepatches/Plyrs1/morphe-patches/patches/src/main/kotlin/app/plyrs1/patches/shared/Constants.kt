package app.plyrs1.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    /**
     * Compatibility definition for Struk POM (com.garnesapps.strukpom).
     */
    val COMPATIBILITY_STRUKPOM = Compatibility(
        name = "Struk POM",
        packageName = "com.garnesapps.strukpom",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x1E88E5,
        targets = listOf(
            AppTarget(version = "1.17.057"),
            AppTarget(version = null, isExperimental = true)
        )
    )

    /**
     * Compatibility definition for Cetak Struk Pom / SPBU (com.ogestudio.strukpertamini).
     */
    val COMPATIBILITY_STRUKPERTAMINI = Compatibility(
        name = "Struk Pom / SPBU",
        packageName = "com.ogestudio.strukpertamini",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x00897B,
        targets = listOf(
            AppTarget(version = "1.2.7"),
            AppTarget(version = null, isExperimental = true)
        )
    )

    /**
     * Compatibility definition for Pertaminiku (com.pertaminiku).
     */
    val COMPATIBILITY_PERTAMINIKU = Compatibility(
        name = "Pertaminiku",
        packageName = "com.pertaminiku",
        apkFileType = ApkFileType.APK,
        appIconColor = 0xE53935,
        targets = listOf(
            AppTarget(version = "1.0.2"),
            AppTarget(version = null, isExperimental = true)
        )
    )

    /**
     * Compatibility definition for E-Ujian Browser (com.doovera.eujianbrowser).
     */
    val COMPATIBILITY_EUJIANBROWSER = Compatibility(
        name = "E-Ujian Browser",
        packageName = "com.doovera.eujianbrowser",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x2196F3,
        targets = listOf(
            AppTarget(version = "3.1.3"),
            AppTarget(version = null, isExperimental = true)
        )
    )
    
    /**
     * Compatibility definition for Habitica (com.habitrpg.android.habitica).
     */
    val COMPATIBILITY_HABITICA = Compatibility(
        name = "Habitica",
        packageName = "com.habitrpg.android.habitica",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x4B275F,
        targets = listOf(
            AppTarget(version = "4.10.5"),
            AppTarget(version = "4.11.2"),
            AppTarget(version = null, isExperimental = true)
        )
    )

    /**
     * Compatibility definition for Android Auto (com.google.android.projection.gearhead).
     */
    val COMPATIBILITY_ANDROID_AUTO = Compatibility(
        name = "Android Auto",
        packageName = "com.google.android.projection.gearhead",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x1A73E8,
        targets = listOf(
            AppTarget(version = "17.7.663654-release"),
            AppTarget(version = null, isExperimental = true)
        )
    )

    /**
     * Compatibility definition for GajiHub (com.gajihub.app).
     */
    val COMPATIBILITY_GAJIHUB = Compatibility(
        name = "GajiHub",
        packageName = "com.gajihub.app",
        apkFileType = ApkFileType.APK,
        appIconColor = 0xE53F6A,
        targets = listOf(
            AppTarget(version = "2.0.19"),
            AppTarget(version = "2.0.18"),
            AppTarget(version = "2.0.17"),
            AppTarget(version = "2.0.14"),
            AppTarget(version = "2.0.4"),
            AppTarget(version = null, isExperimental = true)
        )
    )

    /**
     * Compatibility definition for Yamaha Y-Connect (jp.co.yamahamotor.yamahamotorcycleconnect.sccu).
     */
    val COMPATIBILITY_YCONNECT = Compatibility(
        name = "Y-Connect",
        packageName = "jp.co.yamahamotor.yamahamotorcycleconnect.sccu",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x003399,
        targets = listOf(
            AppTarget(version = "3.9.0"),
            AppTarget(version = null, isExperimental = true)
        )
    )

    /**
     * Compatibility definition for Timemark (com.oceangalaxy.camera.new).
     */
    val COMPATIBILITY_TIMEMARK = Compatibility(
        name = "Timemark",
        packageName = "com.oceangalaxy.camera.new",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x888840,
        targets = listOf(
            AppTarget(version = "v10.0.346"),
            AppTarget(version = null, isExperimental = true)
        )
    )

    /**
     * Generic example compatibility target.
     */
    val COMPATIBILITY_EXAMPLE = Compatibility(
        name = "Example App",
        packageName = "com.example.app",
        apkFileType = ApkFileType.APK,
        targets = listOf(
            AppTarget(version = "1.0.0"),
            AppTarget(version = null, isExperimental = true)
        )
    )
}
