/*
 * Copyright 2026 ineednotitle
 * https://github.com/ineednotitle/Proteus-Patches
 *
 * The VIP constants (USER, USER_IS_VIP) are ported from the Trakt "Unlock VIP" patch in
 * Proteus-Patches (GPLv3), re-resolved for 3.34.3.
 *
 * The auth constants (AUTH_REDIRECT_FLAG, AUTH_CONFIG_HELPER, AUTH_CONFIG_GETTER) are original
 * work for this bundle, added with the 3.28.0 port and re-resolved for 3.34.3.
 */

package dev.hyzor.patches.trakt.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    /** `User`: the Kotlinx-serialized account model (17 fields, `a`…`q`). */
    const val USER = "Ltv/trakt/trakt/common/model/User;"

    /**
     * `User.h`, the `isVip` boolean. The name is R8 output, not source: the class is
     * `@Serializable`, so the class name survives but the field letters do not. `h` follows
     * `g` (`isPrivate`) in `User.toString()`, which still spells the field order out in 3.34.3.
     * 3.31.0 appended `o` (`VipVeteran`, the badge model) after `n`; 3.32.0 inserted `k`
     * (`vipYears`, an `Integer`) between `j` (`isVipOg`) and `l` (`isDirector`), pushing
     * `l`…`p` one letter on; 3.34.1 appended `q` (`joinedAt`, a `String`) after `p`. The `a`…`j`
     * layout, and therefore `isVip` at `h`, did not move.
     */
    const val USER_IS_VIP = "h"

    /** `px4`: the Firebase Remote Config wrapper. [AUTH_CONFIG_GETTER] reads a boolean key. */
    const val AUTH_CONFIG_HELPER = "Lpx4;"

    /** `px4.a(String)Z`, the Remote Config boolean getter the auth coroutine calls. */
    const val AUTH_CONFIG_GETTER = "a"

    /**
     * The `IntentFilter` category a browser must declare to be offered an AndroidX AuthTab
     * hand-off. The auth coroutine queries it for the resolved Custom Tabs package; it is the
     * structural anchor for `AuthTabSupportFingerprint`.
     */
    const val AUTH_TAB_CATEGORY = "androidx.browser.auth.category.AuthTab"

    /** Firebase Remote Config key that selects the HTTPS OAuth redirect on 3.34.3. */
    const val AUTH_REDIRECT_FLAG = "mobile_https_auth_callback_enabled_2"

    /**
     * `FirebaseAnalytics`: the Google Analytics for Firebase client every tracker in the app
     * logs through. `logEvent(String, Bundle)` is the single gateway; R8 renames it (`a` in
     * 3.34.3), so the tracking fingerprint anchors on the class and the `(String, Bundle)V`
     * shape instead of the name.
     */
    const val FIREBASE_ANALYTICS = "Lcom/google/firebase/analytics/FirebaseAnalytics;"

    /**
     * `m43`: Firebase Crashlytics' preferences manager, R8-renamed with the rest of the SDK
     * because the app is not minified against a library (`i33` in 3.34.1, `c23` in 3.32.0; each
     * letter is a different class in the next build). [CRASHLYTICS_COLLECTION_GETTER] is its
     * `isCollectionEnabled()`: it returns the explicit override held in the `i` field when one
     * is set (which is exactly what `TraktApplication.onCreate` does) and otherwise
     * FirebaseApp's `firebase_data_collection_default_enabled`.
     */
    const val CRASHLYTICS_PREFS = "Lm43;"

    /** `m43.p()Z`, Crashlytics' `isCollectionEnabled()`. */
    const val CRASHLYTICS_COLLECTION_GETTER = "p"

    val TRAKT = Compatibility(
        name = "Trakt",
        packageName = "tv.trakt.trakt",

        // Trakt ships as a bundle and APKMirror's is an APKM, so that is the target type. 3.34.3
        // (versionCode 462) was checked with APKMirror's universal APKM (all four ABIs, six
        // DPIs, 24 languages); 3.34.2 was checked with Uptodown's XAPK of the same splits.
        apkFileType = ApkFileType.APKM,
        appIconColor = 0xED1C24,

        // The variants of 3.34.1 disagreed: the universal bundle declared minSdkVersion 32 and the
        // arm64-v8a one 31. 3.34.3's universal base declares 32. Declare the higher value: Morphe reports an error, and offers the
        // app to devices that cannot install it, when a target's minSdk is below the APK's. A
        // higher value than the APK's is only a warning.
        targets = listOf(
            AppTarget(version = "3.34.3", versionCode = 462, minSdk = 32),
        ),
    )
}
