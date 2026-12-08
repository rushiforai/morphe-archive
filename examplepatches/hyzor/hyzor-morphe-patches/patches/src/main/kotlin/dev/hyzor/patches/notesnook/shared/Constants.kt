package dev.hyzor.patches.notesnook.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    /**
     * The .mpe bundled with the bundle: two small Java classes the patches call.
     * `ProUnlock` rewrites the `/users/me` subscription JSON before React Native hands it
     * to the JS side, and `MaterialYouTheme` recolors the default light/dark themes in the
     * app's MMKV `appSettings`.
     */
    const val EXTENSION_FILE = "extensions/notesnook.mpe"

    /** `ProUnlock.rewriteSubscription([B)[B`: called inside the OkHttp response callback. */
    const val PRO_UNLOCK = "Ldev/hyzor/extension/notesnook/premium/ProUnlock;"

    /** `MaterialYouTheme.recolorDefaultThemes(Landroid/content/Context;)V`. */
    const val MATERIAL_YOU_THEME = "Ldev/hyzor/extension/notesnook/theme/MaterialYouTheme;"

    /**
     * The tested artifact is the 3.4.18 APKM (base.apk + four ABI splits); the patched code
     * lives in the base APK. Notesnook is a React Native app: the hooks sit in the RN
     * networking module's OkHttp callback (premium) and the `react-native-mmkv-storage`
     * module (theme), both in unobfuscated third-party code, not in Notesnook's own Kotlin.
     */
    val NOTESNOOK = Compatibility(
        name = "Notesnook",
        packageName = "com.streetwriters.notesnook",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x008837,

        targets = listOf(
            // The APK declares minSdkVersion 24 and Morphe needs the target to say so.
            AppTarget(version = "3.4.18", versionCode = 4197428, minSdk = 24),
        ),
    )
}
