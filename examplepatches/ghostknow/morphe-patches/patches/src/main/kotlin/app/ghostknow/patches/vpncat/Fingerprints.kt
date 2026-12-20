package app.ghostknow.patches.vpncat

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * VPN Cat Master (com.vpncat.master.safesecure) gating methods.
 *
 * The app ships three independent gates that were cracked locally on 2026-12-19:
 *
 * 1. PairIP license check (`com.pairip.licensecheck.LicenseClient`).
 *    `checkLicense(Landroid/content/Context;)V` is the single entry point
 *    (called from `com.pairip.application.Application.attachBaseContext`).
 *    It runs a local installer check (`getInstallSourceInfo(pkg).
 *    getInstallingPackageName()` must equal `com.android.vending`) and then
 *    connects to the Google Play licensing service; on failure it shows the
 *    "Something went wrong ... Google Play ..." error dialog or a paywall.
 *    After re-signing (which Morphe does anyway) both checks fail.
 *
 * 2. Premium server gate (`ProServersFragment`).
 *    `showPremiumDialog(Ltop/oneconnectapi/app/OneConnectServer;)V` is invoked
 *    when a Premium-list server item is tapped; the dialog only hands the
 *    selection back (`setResult(RESULT_OK, Intent{"selectedServer"}) + finish()`)
 *    after a rewarded video ad completes. The server list itself comes from the
 *    OneConnect API (`action=fetchUserServers`, `type=free|pro`) and already
 *    contains the full OpenVPN config + credentials for premium servers, so the
 *    ad gate is purely client-side.
 *
 * 3. Ad-free switch (`RemoteAdsConfig`).
 *    `getStopAds()Z` returns the remote-config flag
 *    (`https://appshost.us/ubddss/catmaster.json`, field `stopAds`). Every ad
 *    surface honours it: `initialize()` early-returns, `createBannerAdView`
 *    returns an empty view, `showInterstitial`/`showAppOpenAd` short-circuit.
 *    Forcing it to true disables all ads regardless of the remote config.
 */
internal object LicenseCheckFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "checkLicense",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
)

internal object ShowPremiumDialogFingerprint : Fingerprint(
    definingClass = "Lcom/vpncat/master/safesecure/fragments/ProServersFragment;",
    name = "showPremiumDialog",
    accessFlags = listOf(AccessFlags.PRIVATE, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("Ltop/oneconnectapi/app/OneConnectServer;"),
)

internal object GetStopAdsFingerprint : Fingerprint(
    definingClass = "Lcom/vpncat/master/safesecure/ads/RemoteAdsConfig;",
    name = "getStopAds",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = listOf(),
)
