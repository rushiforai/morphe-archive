package app.x70ny0.patches.rtp

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags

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
