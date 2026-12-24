/*
 * Copyright 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 *
 * Ported from the Symfonium "Unlock premium" patch in hxreborn/morphe-patches
 * (GPL-3.0-only), re-resolved for 16.0.0 TV (versionCode 227964).
 */

package dev.hyzor.patches.symfonium.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.FormFactor

object Constants {
    /** Base64 `"KeyCheck"`; anchors the obfuscated license-manager class `Lffc;`. */
    const val LICENSE_KEY_CHECK_ANCHOR = "S2V5Q2hlY2s="

    /** Trial-expiry fallback text; anchors the trial banner method on the license manager. */
    const val TRIAL_EXPIRY_TEXT_ANCHOR = "Probably soon"

    /** The native verdict callback implementation that the native library calls into. */
    const val NATIVE_VERDICT_HANDLER = "Lapp/symfonik/init/HandlerInitializable\$handler\$1;"

    /** `init(I)V` on [NATIVE_VERDICT_HANDLER], called by `libsymfonik.so`. */
    const val NATIVE_VERDICT_INIT = "init"

    val SYMFONIUM = Compatibility(
        name = "Symfonium",
        packageName = "app.symfonik.music.player",

        // The tested artifact is the plain universal Android TV APK (16.0.0 TV, versionCode
        // 227964, arm64-v8a/armeabi-v7a/x86/x86_64). Upstream targets the mobile bundle.
        apkFileType = ApkFileType.APK,
        appIconColor = 0xE22728,
        formFactor = FormFactor.TV,

        targets = listOf(
            AppTarget(version = "16.0.0 TV", versionCode = 227964, minSdk = 29),
        ),
    )
}
