package com.nth.patches.videoconverter.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object VideoConverterConstants {
    val COMPATIBILITY_VIDEO_CONVERTER = Compatibility(
        name = "Video Converter",
        packageName = "com.inverseai.video_converter",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x1E88E5,
        targets = listOf(
            AppTarget(
                version = "20.19.0",
                versionCode = 6000363
            )
        )
    )
}
