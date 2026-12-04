package app.template.patches.addmusic.ads

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

// Add Music uses the next-generation Google Mobile Ads SDK (R8-renamed, its start gated by the app's own
// "initialized" flag) and Yandex Mobile Ads (library names kept). The Google anchors are strings and shapes,
// the Yandex ones are the library's own class and method names.

// The Google SDK start: the one method holding the "APPLICATION_ID missing" error text. It is an R8-merged
// Runnable (switch on a case int); the case that reads the meta-data key starts the SDK and sets the flag.
internal object AdsSdkStartFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf(),
    strings = listOf("com.google.android.gms.ads.APPLICATION_ID missing from the manifest"),
)

internal const val ADS_APPLICATION_ID_KEY = "com.google.android.gms.ads.APPLICATION_ID"

// The "run once the SDK is ready" queue: static (Context, Runnable)V that wraps its runnable and either runs
// it at once or parks it in a static list while the SDK is not started. Every Google banner, native and
// preload load goes through it. Found by shape: the class also holds the once-only AtomicBoolean and the list.
internal object AdsRunWhenReadyFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "Ljava/lang/Runnable;"),
    strings = listOf("context"),
    custom = { method, classDef ->
        AccessFlags.STATIC.isSet(method.accessFlags) &&
            classDef.fields.any { it.type == "Ljava/util/concurrent/atomic/AtomicBoolean;" } &&
            classDef.fields.any { it.type == "Ljava/util/ArrayList;" } &&
            method.implementation?.instructions?.any { it.opcode == Opcode.NEW_INSTANCE } == true
    },
)

internal object YandexInitializeFingerprint : Fingerprint(
    definingClass = "Lcom/yandex/mobile/ads/common/YandexAds;",
    name = "initialize",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "Lcom/yandex/mobile/ads/common/InitializationListener;"),
)

internal object YandexRewardedLoadFingerprint : Fingerprint(
    definingClass = "Lcom/yandex/mobile/ads/rewarded/RewardedAdLoader;",
    name = "loadAd",
    returnType = "V",
    parameters = listOf(
        "Lcom/yandex/mobile/ads/common/AdRequest;",
        "Lcom/yandex/mobile/ads/rewarded/RewardedAdLoadListener;",
    ),
)

internal object YandexProviderCreateFingerprint : Fingerprint(
    definingClass = "Lcom/yandex/mobile/ads/core/initializer/YandexAdsInitializeProvider;",
    name = "onCreate",
    returnType = "Z",
    parameters = listOf(),
)
