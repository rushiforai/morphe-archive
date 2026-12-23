package app.x70ny0.patches.rtp

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags

// Didomi consent SDK. The class and method names are not obfuscated (io.didomi.sdk.Didomi),
// so these fingerprints match on the exact method signature. androidx.fragment.app.FragmentActivity
// is obfuscated in this build, so its parameter is declared as the bare object type "L".

internal object DidomiInitializeFingerprint : Fingerprint(
    definingClass = "Lio/didomi/sdk/Didomi;",
    name = "initialize",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("Landroid/app/Application;", "Lio/didomi/sdk/DidomiInitializeParameters;"),
)

internal object DidomiSetupUiFingerprint : Fingerprint(
    definingClass = "Lio/didomi/sdk/Didomi;",
    name = "setupUI",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("L"),
)

internal object DidomiShowPreferencesFingerprint : Fingerprint(
    definingClass = "Lio/didomi/sdk/Didomi;",
    name = "showPreferences",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("L"),
)

internal object DidomiShowPreferencesWithViewFingerprint : Fingerprint(
    definingClass = "Lio/didomi/sdk/Didomi;",
    name = "showPreferences",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("L", "Ljava/lang/String;"),
)

internal object DidomiIsErrorFingerprint : Fingerprint(
    definingClass = "Lio/didomi/sdk/Didomi;",
    name = "isError",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = listOf(),
)

internal object DidomiIsReadyFingerprint : Fingerprint(
    definingClass = "Lio/didomi/sdk/Didomi;",
    name = "isReady",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = listOf(),
)

internal object DidomiIsNoticeVisibleFingerprint : Fingerprint(
    definingClass = "Lio/didomi/sdk/Didomi;",
    name = "isNoticeVisible",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = listOf(),
)

internal object DidomiShouldUserStatusBeCollectedFingerprint : Fingerprint(
    definingClass = "Lio/didomi/sdk/Didomi;",
    name = "shouldUserStatusBeCollected",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = listOf(),
)

// --- Ads ---

// Google Mobile Ads content provider. Neutralising attachInfo stops the ads SDK from
// initialising at startup. Class and method names are not obfuscated.
internal object MobileAdsInitProviderAttachInfoFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/gms/ads/MobileAdsInitProvider;",
    name = "attachInfo",
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "Landroid/content/pm/ProviderInfo;"),
)

// The GMS ads background task that spins up AppMeasurement. Early return stops it.
internal object AdsMeasurementRunnableFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/gms/internal/ads/zzbsm;",
    name = "run",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf(),
)

// Obfuscated MediaItem builder (relocated into an androidx-looking package). The fourth
// parameter is the ad tag URL string, nulled so no preroll ad tag is attached. The return
// type is obfuscated, so it is declared as the bare object type.
internal object MediaItemAdTagFingerprint : Fingerprint(
    definingClass = "Landroidx/leanback/transition/e;",
    name = "g",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "L",
    parameters = listOf("Landroid/net/Uri;", "I", "Ljava/util/ArrayList;", "Ljava/lang/String;"),
)
