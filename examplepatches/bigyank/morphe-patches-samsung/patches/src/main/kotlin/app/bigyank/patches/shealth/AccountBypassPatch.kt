package app.bigyank.patches.shealth

import app.morphe.patcher.patch.patch
import app.bigyank.patches.shared.Constants.COMPATIBILITY_SHEALTH

/**
 * Bypass Samsung Account provider signature checks on patched Health.
 *
 * Provider stubs stop Health from calling Samsung Account's signature-checked
 * AccountManagerProvider (logcat: `SignatureInfoDbHelper … mismatched`); the
 * account-ID fetches are stubbed to return null; every `com.osp.app.signin`
 * string becomes `com.notsamsung.dummy`.
 *
 * Dex-only — does not decode resources (~300 MB APK), so Morphe Manager patches
 * on-device without OOM. Default Morphe keystore is fine; no custom JKS required.
 */
@Suppress("unused")
val bypassSamsungAccountSignatureCheckPatch = patch(
    name = "Bypass Samsung Account provider checks",
    description = "Replaces com.osp.app.signin with com.notsamsung.dummy in dex and disables Samsung " +
        "Account's signature-checked provider lookups, so login works on a re-signed build.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SHEALTH)

    execute {
        // 6.3x no-arg vs 7.x Context arg — only one exists per APK.
        SamsungAccountUtilsIsAccountProviderSupportedFingerprint.returnZeroIfPresent()
        SamsungAccountUtilsIsAccountProviderSupportedWithContextFingerprint.returnZeroIfPresent()
        AccountCountryLookupIsAccountProviderSupportedFingerprint.returnZeroIfPresent()

        UtilGetSupportAccountManagerProviderFingerprint.returnZero()
        UtilIsAccountSignedInFromAccountManagerProviderFingerprint.returnZero()

        // 6.x fetches the id directly; null it so even a call site that dodges the
        // provider gates can never reach Samsung Account's signature check.
        // (The shipped v1.0.11–v1.4.0 redirect here always returned null too — its
        // account-type string was rewritten by replaceSigninPackageInDex.)
        SamsungAccountUtilsGetSamsungAccountIdFingerprint.returnNullIfPresent()

        stubAccountProviderFetchCalls()
        replaceSigninPackageInDex()
    }
}
