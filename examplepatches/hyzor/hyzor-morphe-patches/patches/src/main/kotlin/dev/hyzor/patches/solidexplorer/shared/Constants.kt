package dev.hyzor.patches.solidexplorer.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    /** The immutable licence record every subscription decision is read from. */
    const val LICENSE_DETAILS = "Lpl/solidexplorer/licensing/LicenseDetails;"

    /**
     * `enum LicenseState { UNKNOWN, CHECKING, TRIAL, UNLICENSED, LEGACY_PREMIUM, SUBSCRIBER,
     * PREMIUM_PRO, ERROR }`. `getPRO()` is `{SUBSCRIBER, PREMIUM_PRO}`.
     */
    const val LICENSE_STATE = "Lpl/solidexplorer/licensing/LicenseState;"

    /**
     * Solid Explorer's `Application` subclass. It owns the analytics/Crashlytics switch
     * (`setAnalyticsEnabled`), which is also the consent toggle the app's own onboarding calls.
     */
    const val SE_APP = "Lpl/solidexplorer/SEApp;"

    val SOLID_EXPLORER = Compatibility(
        name = "Solid Explorer",
        packageName = "pl.solidexplorer2",

        // The tested artifact is the 3.6.5 APKM from APKMirror (base.apk + arm64-v8a,
        // armeabi-v7a, x86 and x86_64 splits, versionCode 306051). All of the patched code
        // lives in base.apk; the splits only carry native libraries.
        //
        // 3.6.6 is deliberately not a target: it added a `resolvesIcons()` filter and an
        // icon-pack licence proxy that hide the Pro icon sets when the licence reports Pro but
        // the Pro icon packs cannot be resolved (the patched build loses Paper, Shadow Squares
        // and Shadow Circles where stock 3.6.6 lists all eight). Re-derive the icon-pack and
        // billing behaviour before adding it.
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x039BE5,

        targets = listOf(
            AppTarget(version = "3.6.5", versionCode = 306051),
        ),
    )
}
