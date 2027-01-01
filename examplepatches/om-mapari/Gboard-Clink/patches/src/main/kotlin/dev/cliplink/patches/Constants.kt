package dev.cliplink.patches

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

/** Values shared by the Clipboard Link patches. Every name here uses our own prefix. */
internal object Constants {
    const val GBOARD_PACKAGE_NAME = "com.google.android.inputmethod.latin"

    /** Version this patch is tested with, including the clipboard provider callback. */
    const val GBOARD_TARGET_VERSION = "18.8.3.1022711984-release-arm64-v8a"

    val COMPATIBILITY_GBOARD = Compatibility(
        name = "Gboard",
        packageName = GBOARD_PACKAGE_NAME,
        apkFileType = ApkFileType.APK,
        appIconColor = 0x1A73E8,
        signatures = setOf(
            "7ce83c1b71f3d572fed04c8d40c5cb10ff75e6d87d9df6fbd53f0468c2905053",
            "f0fd6c5b410f25cb25c3b53346c8972fae30f8ee7411df910480ad6b2d60db83",
        ),
        targets = listOf(
            AppTarget(
                version = GBOARD_TARGET_VERSION,
                isExperimental = false,
            ),
        ),
    )

    // Android names. All of them are unique to this patch.
    const val SETTINGS_ACTIVITY_CLASS = "dev.cliplink.extension.ClinkSettingsActivity"
    const val SETTINGS_ACTION = "dev.cliplink.action.SETTINGS"
    const val PAIR_ACTIVITY_CLASS = "dev.cliplink.extension.android.ClinkPairActivity"
    const val QR_SCAN_ACTIVITY_CLASS = "dev.cliplink.extension.android.ClinkQrScanActivity"
    const val SERVICE_CLASS = "dev.cliplink.extension.android.ClinkService"
    const val BOOT_RECEIVER_CLASS = "dev.cliplink.extension.android.ClinkBootReceiver"
    const val MEDIA_PROVIDER_CLASS = "dev.cliplink.extension.android.ClinkMediaProvider"
    const val MEDIA_AUTHORITY = "dev.cliplink.media"
    const val PAIR_LINK_SCHEME = "clink"
    const val PAIR_LINK_HOST = "pair"
    const val CAMERA_FEATURE = "android.hardware.camera.any"

    /** Permissions that the service and QR scanner need. Other patches can add the same ones. We never add one twice. */
    val PERMISSIONS = listOf(
        "android.permission.INTERNET",
        "android.permission.ACCESS_NETWORK_STATE",
        "android.permission.CHANGE_NETWORK_STATE",
        "android.permission.ACCESS_LOCAL_NETWORK",
        "android.permission.FOREGROUND_SERVICE",
        "android.permission.FOREGROUND_SERVICE_CONNECTED_DEVICE",
        "android.permission.RECEIVE_BOOT_COMPLETED",
        "android.permission.POST_NOTIFICATIONS",
        "android.permission.CAMERA",
    )

    const val APP_NAME = "Clink"
    const val SETTINGS_ENTRY_KEY = "clink_entry"
    const val SETTINGS_ENTRY_TITLE = "Gboard Clink Patches"
    const val FEATURE_MARKER_NAME = "dev.cliplink.feature.clipboard_link"
    const val EXTENSION_FILE = "extensions/clink.rve"

    // Names that belong to other patches. We only read them. We never change them.
}
