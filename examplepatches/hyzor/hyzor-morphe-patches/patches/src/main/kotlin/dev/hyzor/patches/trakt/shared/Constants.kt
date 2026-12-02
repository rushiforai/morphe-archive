/*
 * Copyright 2026 ineednotitle
 * https://github.com/ineednotitle/Proteus-Patches
 *
 * The VIP constants (USER, USER_IS_VIP) are ported from the Trakt "Unlock VIP" patch in
 * Proteus-Patches (GPLv3), re-resolved for 3.31.0.
 *
 * The auth constants (AUTH_HELPER, AUTH_REDIRECT_FLAG, AUTH_CONFIG_HELPER, AUTH_CONFIG_GETTER)
 * are original work for this bundle, added with the 3.28.0 port and re-resolved for 3.31.0.
 */

package dev.hyzor.patches.trakt.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    /** `User`: the Kotlinx-serialized account model (14 fields, `a`…`n`). */
    const val USER = "Ltv/trakt/trakt/common/model/User;"

    /**
     * `User.h`, the `isVip` boolean. The name is R8 output, not source: the class is
     * `@Serializable`, so the class name survives but the field letters do not. `h` follows
     * `g` (`isPrivate`) in `User.toString()`, which still spells the field order out in 3.31.0.
     * 3.31.0 appends one field (`o`, the `VipVeteran` badge model) after `n`; the `a`…`n`
     * layout, and therefore `isVip` at `h`, did not move.
     */
    const val USER_IS_VIP = "h"

    /**
     * `nak`: the Custom Tabs helper. `e(MainActivity, String)` reports whether the chosen
     * browser package implements AndroidX AuthTab support for that package name.
     */
    const val AUTH_HELPER = "Lnak;"

    /** `tt4`: the Firebase Remote Config wrapper. [AUTH_CONFIG_GETTER] reads a boolean key. */
    const val AUTH_CONFIG_HELPER = "Ltt4;"

    /** `tt4.a(String)Z`, the Remote Config boolean getter the auth coroutine calls. */
    const val AUTH_CONFIG_GETTER = "a"

    /**
     * The `IntentFilter` category a browser must declare to be offered an AndroidX AuthTab
     * hand-off. `nak` queries it for the resolved Custom Tabs package; it is the structural
     * anchor for `AuthTabSupportFingerprint`.
     */
    const val AUTH_TAB_CATEGORY = "androidx.browser.auth.category.AuthTab"

    /** Firebase Remote Config key that selects the HTTPS OAuth redirect on 3.31.0. */
    const val AUTH_REDIRECT_FLAG = "mobile_https_auth_callback_enabled_2"

    /**
     * `FirebaseAnalytics`: the Google Analytics for Firebase client every tracker in the app
     * logs through. `logEvent(String, Bundle)` is the single gateway; R8 renames it (`a` in
     * 3.31.0), so the tracking fingerprint anchors on the class and the `(String, Bundle)V`
     * shape instead of the name.
     */
    const val FIREBASE_ANALYTICS = "Lcom/google/firebase/analytics/FirebaseAnalytics;"

    /**
     * `m13`: Firebase Crashlytics 21.1.0's preferences manager, R8-renamed with the rest of the
     * SDK because the app is not minified against a library. [CRASHLYTICS_COLLECTION_GETTER] is
     * its `isCollectionEnabled()`: it returns the explicit override when one is set (which is
     * exactly what `TraktApplication.onCreate` does) and otherwise FirebaseApp's
     * `firebase_data_collection_default_enabled`.
     */
    const val CRASHLYTICS_PREFS = "Lm13;"

    /** `m13.p()Z`, Crashlytics' `isCollectionEnabled()`. */
    const val CRASHLYTICS_COLLECTION_GETTER = "p"

    val TRAKT = Compatibility(
        name = "Trakt",
        packageName = "tv.trakt.trakt",

        // The tested artifact is the APKMirror bundle for 3.31.0 (versionCode 456, universal
        // base plus ABI/locale/density splits). Trakt ships as a bundle, so the target is APKM.
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xED1C24,

        // 3.31.0 declares minSdkVersion 32 (Android 12L), so the target has to say so: Morphe
        // rejects a target whose minSdk is below the APK's, and a missing one is treated as
        // "unknown", which it reports as an error on every apply.
        targets = listOf(
            AppTarget(version = "3.31.0", versionCode = 456, minSdk = 32),
        ),
    )
}
