@file:Suppress("unused")
package app.bugsmith.patches.collegia

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.AccessFlags

/*
 * Collegia (com.anonymousaliens.cu) is a Flutter app. Fullscreen popup ads are AdMob interstitials
 * driven from Dart (package:cuims/utilities/ads_admob.dart) through the google_mobile_ads plugin,
 * which calls the AdMob SDK inside this APK.
 *
 * R8 renamed the AdMob load methods (`InterstitialAd.load` is `b`, `AppOpenAd.load` is `b`, ...)
 * but kept the SDK class names the plugin casts to, so every fingerprint below matches by
 * class + parameter types instead of by method name. The fullscreen loads are failed with AdMob's
 * own ERROR_CODE_NO_FILL (3) through the load callback the plugin passed in, which completes Dart's
 * `InterstitialAd.load()` future on its normal no-fill error path (logging "Interstitial failed (...)"
 * and skipping the popup) instead of leaving it pending forever. Banner loads are simply stubbed.
 * Opt-in rewarded ads are untouched.
 */

private const val GMS_ADS = "Lcom/google/android/gms/ads"

/** `InterstitialAd.load(Context, String, AdRequest, InterstitialAdLoadCallback)` — the auto popup. */
object InterstitialLoadFingerprint : Fingerprint(
    definingClass = "$GMS_ADS/interstitial/InterstitialAd;",
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    parameters = listOf(
        "Landroid/content/Context;",
        "Ljava/lang/String;",
        "$GMS_ADS/AdRequest;",
        "$GMS_ADS/interstitial/InterstitialAdLoadCallback;",
    ),
)

/** `AppOpenAd.load(Context, String, AdRequest, AppOpenAdLoadCallback)` — shown when returning to the app. */
object AppOpenLoadFingerprint : Fingerprint(
    definingClass = "$GMS_ADS/appopen/AppOpenAd;",
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    parameters = listOf(
        "Landroid/content/Context;",
        "Ljava/lang/String;",
        "$GMS_ADS/AdRequest;",
        "$GMS_ADS/appopen/AppOpenAd\$AppOpenAdLoadCallback;",
    ),
)

/** `BaseAdView.loadAd(AdRequest)` — AdView extends BaseAdView without overriding it. */
object BannerLoadFingerprint : Fingerprint(
    definingClass = "$GMS_ADS/BaseAdView;",
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf("$GMS_ADS/AdRequest;"),
)

/**
 * PairIP local installer check. It fails whenever the APK was not installed by the Play Store, so a
 * patched/re-signed build would be sent to the license error dialog on start-up. Returning true marks
 * the local check passed; the follow-up Play licensing service call then times out and is ignored
 * because the local check already passed (same bypass as the Pingo patch).
 */
object PairipLocalInstallerCheckFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "performLocalInstallerCheck",
    returnType = "Z",
    accessFlags = listOf(AccessFlags.PRIVATE),
    parameters = listOf(),
)

/** Fails a load synchronously through the plugin's own callback so the Dart future completes. */
private const val NO_FILL_SNIPPET = """
    new-instance v0, $GMS_ADS/LoadAdError;
    const/4 v1, 0x3
    const-string v2, "No fill"
    const-string v3, "com.google.android.gms.ads"
    const/4 v4, 0x0
    const/4 v5, 0x0
    invoke-direct {v0, v1, v2, v3, v4, v5}, $GMS_ADS/LoadAdError;-><init>(ILjava/lang/String;Ljava/lang/String;L$GMS_ADS/AdError;L$GMS_ADS/ResponseInfo;)V
    invoke-virtual {p3, v0}, $GMS_ADS/AdLoadCallback;->onAdFailedToLoad(L$GMS_ADS/LoadAdError;)V
    return-void
"""

@Suppress("unused")
val collegiaRemoveAdsPatch = bytecodePatch(
    name = "Collegia remove ads",
    description = "Removes the automatic fullscreen popup ads (interstitials and app open) and banner ads by failing " +
        "the AdMob loads; opt-in rewarded ads keep working. Also passes the PairIP local installer check so the " +
        "re-signed build starts without the license dialog.",
    default = true,
) {
    compatibleWith(
        Compatibility(
            packageName = "com.anonymousaliens.cu",
            name = "Collegia",
            apkFileType = ApkFileType.APKS,
            appIconColor = 0x1B6EF3,
            targets = listOf(AppTarget(version = "16.046")),
        ),
    )

    execute {
        InterstitialLoadFingerprint.method.addInstructions(0, NO_FILL_SNIPPET)
        AppOpenLoadFingerprint.method.addInstructions(0, NO_FILL_SNIPPET)
        BannerLoadFingerprint.method.addInstructions(0, "return-void")
        PairipLocalInstallerCheckFingerprint.method.addInstructions(0, """
            const/4 v0, 0x1
            return v0
        """)
    }
}
