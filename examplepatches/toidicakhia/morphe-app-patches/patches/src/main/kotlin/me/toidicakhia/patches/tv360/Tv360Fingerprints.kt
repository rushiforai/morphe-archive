package me.toidicakhia.patches.tv360

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

// ---------------------------------------------------------------------------
// PairIP 2.x
// ---------------------------------------------------------------------------

internal object PairIpSignatureCheckFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/SignatureCheck;",
    name = "verifyIntegrity",
    parameters = listOf("Landroid/content/Context;"),
    returnType = "V",
)

internal object PairIpVmStaticInitFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/VMRunner;",
    name = "<clinit>",
    parameters = emptyList(),
    returnType = "V",
)

internal object PairIpVmInvokeFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/VMRunner;",
    name = "invoke",
    parameters = listOf("Ljava/lang/String;", "[Ljava/lang/Object;"),
    returnType = "Ljava/lang/Object;",
)

internal object PairIpStartupLaunchFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/StartupLauncher;",
    name = "launch",
    parameters = emptyList(),
    returnType = "V",
)

// ---------------------------------------------------------------------------
// Wiinvent ad SDK
// ---------------------------------------------------------------------------

internal object InStreamManagerRequestAdsFingerprint : Fingerprint(
    definingClass = "Ltv/wiinvent/wiinventsdk/InStreamManager;",
    name = "requestAds",
    parameters = listOf(
        "Ltv/wiinvent/wiinventsdk/models/ads/AdsRequestData;",
        "Ltv/wiinvent/wiinventsdk/ui/instream/player/AdPlayerView;",
        "Ls34;",
        "Ljava/util/List;",
        "Ltv/wiinvent/wiinventsdk/report/ReportButtonAds;",
    ),
    returnType = "V",
)

internal object BannerInStreamManagerRequestAdsFingerprint : Fingerprint(
    definingClass = "Ltv/wiinvent/wiinventsdk/BannerInStreamManager;",
    name = "requestAds",
    parameters = listOf(
        "Ljava/lang/String;",
        "Ltv/wiinvent/wiinventsdk/ui/instream/player/AdPlayerView;",
        "Ls34;",
        "Ljava/util/List;",
    ),
    returnType = "V",
)

internal object DisplayBannerManagerRequestAdsFingerprint : Fingerprint(
    definingClass = "Ltv/wiinvent/wiinventsdk/DisplayBannerManager;",
    name = "requestAds",
    parameters = listOf(
        "Landroid/app/Activity;",
        "Ltv/wiinvent/wiinventsdk/ui/banner/BannerAdView;",
        "Ltv/wiinvent/wiinventsdk/models/ads/DisplayBannerAdsRequestData;",
    ),
    returnType = "V",
)

internal object OverlayBannerManagerRequestAdsFingerprint : Fingerprint(
    definingClass = "Ltv/wiinvent/wiinventsdk/OverlayBannerManager;",
    name = "requestAds",
    parameters = listOf(
        "Landroid/app/Activity;",
        "Ltv/wiinvent/wiinventsdk/ui/banner/BannerAdView;",
        "Ltv/wiinvent/wiinventsdk/models/ads/DisplayBannerAdsRequestData;",
        "J",
    ),
    returnType = "V",
)

internal object BannerManagerRequestAdsFingerprint : Fingerprint(
    definingClass = "Ltv/wiinvent/wiinventsdk/BannerManager;",
    name = "requestAds",
    parameters = listOf(
        "Landroid/app/Activity;",
        "I",
        "I",
        "Ltv/wiinvent/wiinventsdk/models/ads/BannerAdsRequestData;",
    ),
    returnType = "V",
)

internal object SplashActivityRequestWelcomeAdsFingerprint : Fingerprint(
    definingClass = "Lcom/viettel/tv360/ui/login/SplashActivity;",
    name = "requestWelcomeAds",
    parameters = listOf("Lcom/viettel/tv360/network/dto/WiinInfo;"),
    returnType = "V",
)

// ---------------------------------------------------------------------------
// Server-driven update prompts
// ---------------------------------------------------------------------------

internal object AppSettingsIsForceUpdateFingerprint : Fingerprint(
    definingClass = "Lcom/viettel/tv360/network/dto/AppSettings;",
    name = "getIsForceUpdateApp",
    parameters = emptyList(),
    returnType = "I",
)

internal object AppSettingsIsUpdateFingerprint : Fingerprint(
    definingClass = "Lcom/viettel/tv360/network/dto/AppSettings;",
    name = "getIsUpdateApp",
    parameters = emptyList(),
    returnType = "I",
)

// ---------------------------------------------------------------------------
// Analytics / telemetry
// ---------------------------------------------------------------------------

internal object FirebaseAnalyticsPurchaseStartFingerprint : Fingerprint(
    definingClass = "Lfr7;",
    name = "a",
    parameters = listOf("Ljava/lang/String;"),
    returnType = "V",
)

internal object FirebaseAnalyticsEventFingerprint : Fingerprint(
    definingClass = "Lfr7;",
    name = "b",
    parameters = listOf("Ljava/lang/String;"),
    returnType = "V",
)

internal object FirebaseAnalyticsEventSuccessFingerprint : Fingerprint(
    definingClass = "Lfr7;",
    name = "c",
    parameters = listOf("Ljava/lang/String;"),
    returnType = "V",
)

internal object FirebaseAnalyticsNamedEventFingerprint : Fingerprint(
    definingClass = "Lfr7;",
    name = "d",
    parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;"),
    returnType = "V",
)

internal object CleverTapGetInstanceFingerprint : Fingerprint(
    definingClass = "Ldm0;",
    name = "a",
    parameters = listOf("Landroid/content/Context;"),
    returnType = "Lyl0;",
)

internal object CleverTapIdentifyUserFingerprint : Fingerprint(
    definingClass = "Ldm0;",
    name = "b",
    parameters = listOf("Landroid/content/Context;", "Ljava/lang/Long;"),
    returnType = "V",
)

internal object CleverTapNotifyListenerFingerprint : Fingerprint(
    definingClass = "Ldm0;",
    name = "c",
    parameters = listOf("Landroid/content/Context;", "Ljava/lang/String;", "Ljava/util/Map;"),
    returnType = "V",
)

/**
 * CleverTapAPI.getDefaultInstance (obfuscated as `yl0.f`), which
 * `App.onCreate` calls directly besides the `dm0` wrapper. Stubbing it keeps
 * the SDK from creating an instance and sending its app-launched event.
 */
internal object CleverTapDirectGetInstanceFingerprint : Fingerprint(
    definingClass = "Lyl0;",
    name = "f",
    parameters = listOf("Landroid/content/Context;"),
    returnType = "Lyl0;",
)

// ---------------------------------------------------------------------------
// Firebase signing-certificate digest
// ---------------------------------------------------------------------------

/**
 * Shared GMS helper that hashes the app's first signing certificate with
 * SHA-1 and returns the raw digest bytes. Firebase Installations,
 * Remote Config and GMS consumers read `X-Android-Cert` from this method.
 */
internal object GmsPackageCertDigestFingerprint : Fingerprint(
    definingClass = "Lo27;",
    name = "a",
    parameters = listOf("Landroid/content/Context;", "Ljava/lang/String;"),
    returnType = "[B",
    custom = { method, _ ->
        val instructions = method.implementation?.instructions
        val hasSha1Literal = instructions?.any { instruction ->
            ((instruction as? ReferenceInstruction)?.reference as? StringReference)?.string == "SHA1"
        } == true
        val readsSignatures = instructions?.any { instruction ->
            ((instruction as? ReferenceInstruction)?.reference as? FieldReference)?.let { reference ->
                reference.definingClass == "Landroid/content/pm/PackageInfo;" && reference.name == "signatures"
            } == true
        } == true
        hasSha1Literal && readsSignatures
    },
)

/**
 * Facebook/analytics helper that builds the colon-separated Base64 SHA-1
 * certificate hash list from `PackageInfo.signatures`.
 */
internal object AppCertificateHashStringFingerprint : Fingerprint(
    definingClass = "Lfg6;",
    name = "a",
    parameters = listOf("Landroid/content/Context;"),
    returnType = "Ljava/lang/String;",
    custom = { method, _ ->
        val instructions = method.implementation?.instructions
        val hasSha1Literal = instructions?.any { instruction ->
            ((instruction as? ReferenceInstruction)?.reference as? StringReference)?.string == "SHA1"
        } == true
        val readsSignatures = instructions?.any { instruction ->
            ((instruction as? ReferenceInstruction)?.reference as? FieldReference)?.let { reference ->
                reference.definingClass == "Landroid/content/pm/PackageInfo;" && reference.name == "signatures"
            } == true
        } == true
        hasSha1Literal && readsSignatures
    },
)

// ---------------------------------------------------------------------------
// Keep screen awake
// ---------------------------------------------------------------------------

internal object HomeBoxActivityOnResumeFingerprint : Fingerprint(
    definingClass = "Lcom/viettel/tv360/ui/home/HomeBoxActivity;",
    name = "onResume",
    parameters = emptyList(),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC),
)
