package com.topgboard.voicefirst.patches

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

internal object Constants {
    const val GBOARD_PACKAGE_NAME = "com.google.android.inputmethod.latin"
    const val RENAMED_PACKAGE_NAME = "com.topgboard.voicefirst"
    const val RENAMED_APP_LABEL = "Gboard Voice"
    const val RUNTIME_CLASS = "Lcom/topgboard/voicefirst/extension/VoiceFirstRuntime;"

    val TARGET_VERSIONS = listOf(
        AppTarget(version = "18.8.3.1022711984-beta-arm64-v8a", isExperimental = false),
        AppTarget(version = "18.8.3.1022711984-release-arm64-v8a", isExperimental = false),
        AppTarget(version = "18.6.10.1002251336-release-arm64-v8a", isExperimental = true),
        AppTarget(version = "18.6.3.1002251336-release-arm64-v8a", isExperimental = true),
    )

    val COMPATIBILITY_GBOARD = Compatibility(
        name = "Gboard",
        packageName = GBOARD_PACKAGE_NAME,
        apkFileType = ApkFileType.APK,
        appIconColor = 0x1A73E8,
        targets = TARGET_VERSIONS,
    )
}
