package app.jofslash.patches.googledrive.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    const val PACKAGE_NAME = "com.google.android.apps.docs"

    /**
     * The patched app's package name. Drive is a system app on most phones, and Android doesn't let an app
     * with another signature replace one, so the patched app is always installed next to it.
     */
    const val PATCHED_PACKAGE_NAME = "app.morphe.android.apps.docs"

    /**
     * SHA-1 of Drive's original signing certificate, Google's platform key. Google later rotated the key,
     * but MicroG-RE treats an app as Google's own only with this one.
     */
    const val SIGNATURE = "38918a453d07199354f8b19af05ec6562ced5788"

    val COMPATIBILITY_GOOGLE_DRIVE = Compatibility(
        name = "Google Drive",
        packageName = PACKAGE_NAME,
        // APKMirror ships Drive as a bundle (APKM).
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x1FA463,
        targets = listOf(
            AppTarget(version = "2.26.492.0.all.alldpi"),
            AppTarget(version = null, isExperimental = true),
        )
    )
}
