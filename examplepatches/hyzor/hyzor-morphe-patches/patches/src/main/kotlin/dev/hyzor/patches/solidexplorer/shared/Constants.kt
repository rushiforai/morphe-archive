package dev.hyzor.patches.solidexplorer.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    /**
     * The immutable licence record every subscription decision is read from.
     *
     * In 3.7.0b/3.7.2b R8 moved it out of the licensing package into the default package as
     * `lc4`/`ff4` (its `toString()` still prints `LicenseDetails(state=…)`); in 3.6.5 it was
     * `Lpl/solidexplorer/licensing/LicenseDetails;`.
     */
    const val LICENSE_DETAILS = "Lff4;"

    /**
     * `enum LicenseState { UNKNOWN, CHECKING, TRIAL, UNLICENSED, LEGACY_PREMIUM, SUBSCRIBER,
     * PREMIUM_PRO, ERROR }` (ordinal order). The class keeps its name in 3.7.0b/3.7.2b, but the
     * constant fields are single letters there (`PREMIUM_PRO` is `A`), so the patch derives
     * the field name from `<clinit>` instead of hard-coding it. The PRO set consumers check
     * membership against is the static `Set` built from `{SUBSCRIBER, PREMIUM_PRO}`.
     */
    const val LICENSE_STATE = "Lpl/solidexplorer/licensing/LicenseState;"

    /**
     * `LicensingManager` in 3.7.0b/3.7.2b: the `k` singleton in the licensing package
     * (`c()` returns the current `LicenseDetails`, `i(...)` publishes a new one). Its
     * boolean field `c` is `LicensingManager.isInitialized` — the value
     * `FeatureGate.isApplicable()` returned in 3.6.5/3.6.6 before R8 inlined that getter
     * into direct field reads at every call site in 3.7.0b/3.7.2b.
     */
    const val LICENSING_MANAGER = "Lpl/solidexplorer/licensing/k;"

    /**
     * Solid Explorer's `Application` subclass. It owns the analytics/Crashlytics switch
     * (public static `(Z)V`; `setAnalyticsEnabled` in 3.6.5, `p` in 3.7.0b, `q` in 3.7.2b), which is also
     * the consent toggle the app's own onboarding calls.
     */
    const val SE_APP = "Lpl/solidexplorer/SEApp;"

    val SOLID_EXPLORER = Compatibility(
        name = "Solid Explorer",
        packageName = "pl.solidexplorer2",

        // The tested artifact is the 3.7.2b APKM from APKMirror (base.apk + arm64-v8a split,
        // versionCode 307021). All of the patched code lives in base.apk; the split only
        // carries native libraries. 3.7.0b raised minSdk from 23 (3.6.5/3.6.6) to 29, so the
        // target has to say so or Morphe offers the bundle to devices that cannot install it.
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x039BE5,

        targets = listOf(
            AppTarget(version = "3.7.2b", versionCode = 307021, minSdk = 29),
        ),
    )
}
