package io.github.brycekrispy9.messagespatches

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.packageMetadata

internal const val MESSAGES_VERSION = "messages.android_20261113_00_RC00.phone_samsung_dynamic"
internal const val MESSAGES_VERSION_CODE = "329290900"

internal val messagesTarget = Compatibility(
    name = "Google Messages",
    packageName = "com.google.android.apps.messaging",
    apkFileType = ApkFileType.APK,
    targets = listOf(AppTarget(version = MESSAGES_VERSION)),
)

internal fun checkMessagesBuild() {
    check(packageMetadata.packageName == messagesTarget.packageName &&
        packageMetadata.versionName == MESSAGES_VERSION &&
        packageMetadata.versionCode == MESSAGES_VERSION_CODE) {
        "These patches require Google Messages $MESSAGES_VERSION ($MESSAGES_VERSION_CODE)."
    }
}
