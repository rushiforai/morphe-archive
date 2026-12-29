package app.agcclean.patches.photos

import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

internal val GOOGLE_PHOTOS = Compatibility(
    name = "Google Photos",
    packageName = "com.google.android.apps.photos",
    appIconColor = 0xFC3F3C,
    targets = listOf(AppTarget(version = "8.2.1.1030128190")),
)

internal const val EXTENSION = "extensions/photos.mpe"
internal const val EXTENSION_PACKAGE = "Lapp/agcclean/extension/photos"
