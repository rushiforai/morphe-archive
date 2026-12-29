package app.sjshb57.patches.shared.compat

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

internal object AppCompatibilities {
    val MI_MUSIC = Compatibility(
        name = "小米音乐",
        packageName = "com.miui.player",
        apkFileType = ApkFileType.APK,
        targets = listOf(
            AppTarget(version = "4.41.1.23-R", versionCode = 4410123),
        ),
    )

    val WEIBO_INTL = Compatibility(
        name = "微博国际版",
        packageName = "com.weico.international",
        apkFileType = ApkFileType.APK,
        targets = listOf(
            AppTarget(version = "7.0.0", versionCode = 7000),
        ),
    )

    val NEAT_READER = Compatibility(
        name = "Neat Reader",
        packageName = "com.gzhi.neatreader.r2.main",
        apkFileType = ApkFileType.APKS,
        targets = listOf(
            AppTarget(version = "8.3.5", versionCode = 222),
        ),
    )

    val BATTERY_GURU = Compatibility(
        name = "Battery Guru",
        packageName = "com.paget96.batteryguru",
        apkFileType = ApkFileType.APK,
        targets = listOf(
            AppTarget(version = "2.5.1.5", versionCode = 752),
        ),
    )

    val VOMIC = Compatibility(
        name = "vomic漫",
        packageName = "vomic.v1",
        apkFileType = ApkFileType.APK,
        targets = listOf(
            AppTarget(version = "1.3.0", versionCode = 21),
        ),
    )

    val PIXEL_STUDIO = Compatibility(
        name = "Pixel Studio",
        packageName = "com.PixelStudio",
        apkFileType = ApkFileType.APKS,
        targets = listOf(
            AppTarget(version = "5.57", versionCode = 557),
        ),
    )

    val BAIDU_MAP = Compatibility(
        name = "百度地图",
        packageName = "com.baidu.BaiduMap",
        apkFileType = ApkFileType.APK,
        targets = listOf(
            AppTarget(version = "22.4.0", versionCode = 1685),
        ),
    )

    val BAIDU_TIEBA = Compatibility(
        name = "百度贴吧",
        packageName = "com.baidu.tieba",
        apkFileType = ApkFileType.APK,
        targets = listOf(
            AppTarget(version = "23.0.1.0", versionCode = 385876224),
        ),
    )

    val GEOMETRY_DASH_SUBZERO = Compatibility(
        name = "Geometry Dash SubZero",
        packageName = "com.robtopx.geometrydashsubzero",
        apkFileType = ApkFileType.APKS,
        targets = listOf(
            AppTarget(version = "2.2.148", versionCode = 13),
        ),
    )

    val GEOMETRY_DASH_MELTDOWN = Compatibility(
        name = "Geometry Dash Meltdown",
        packageName = "com.robtopx.geometrydashmeltdown",
        apkFileType = ApkFileType.APKS,
        targets = listOf(
            AppTarget(version = "2.2.148", versionCode = 15),
        ),
    )

    val GEOMETRY_DASH_WORLD = Compatibility(
        name = "Geometry Dash World",
        packageName = "com.robtopx.geometrydashworld",
        apkFileType = ApkFileType.APKS,
        targets = listOf(
            AppTarget(version = "2.2.148", versionCode = 16),
        ),
    )

    val GEOMETRY_DASH_LITE = Compatibility(
        name = "Geometry Dash Lite",
        packageName = "com.robtopx.geometryjumplite",
        apkFileType = ApkFileType.APKS,
        targets = listOf(
            AppTarget(version = "2.2.148", versionCode = 44),
        ),
    )
}
