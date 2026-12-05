package app.hagiahaya.patches.pepper.tracking

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.string

/**
 * Derives the device ID, which the app sends with each request and registers the device with:
 * `md5(Settings.Secure.ANDROID_ID ?: Build.SERIAL)`.
 */
internal object DeviceIdFingerprint : Fingerprint(
    returnType = "Ljava/lang/String;",
    parameters = listOf("Landroid/content/ContentResolver;"),
    filters = listOf(
        string("android_id"),
        string("MD5"),
    ),
)

/**
 * `ListenableWorker.Result.Success.toString()` of WorkManager, which R8 obfuscated.
 */
internal object WorkerResultSuccessToStringFingerprint : Fingerprint(
    name = "toString",
    filters = listOf(
        string("Success {mOutputData="),
    ),
)

/**
 * Sets the address of the Iterable API, which sends marketing events and messages.
 */
internal object IterableApiUrlFingerprint : Fingerprint(
    filters = listOf(string("https://api.iterable.com/api/")),
)

/**
 * `RealCall.execute()` and `RealCall.enqueue(Callback)`, which both check "Already Executed"
 * before starting the call, in the class [app.hagiahaya.patches.pepper.api.RealCallExecuteFingerprint]
 * already found. Not unique across the whole app, so always match it within that class, with
 * [matchAll].
 */
internal object RealCallStartFingerprint : Fingerprint(
    filters = listOf(
        string("Already Executed"),
    ),
)

/**
 * `doWork(): Result` of a `CoroutineWorker` that sends analytics. Not unique across the whole
 * app, so always match it within the worker's own class, with [match].
 */
internal object WorkerDoWorkFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    parameters = listOf("L"),
)

/**
 * `Adjust.initSdk(AdjustConfig)` of the Adjust SDK, which is not obfuscated.
 */
internal object AdjustInitSdkFingerprint : Fingerprint(
    definingClass = "Lcom/adjust/sdk/Adjust;",
    name = "initSdk",
)

/**
 * The overloads of `MobileAds.initialize(...)` of the Google Mobile Ads SDK, which is not obfuscated.
 */
internal object MobileAdsInitializeFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/gms/ads/MobileAds;",
    name = "initialize",
    returnType = "V",
)

/**
 * `ContentProvider.onCreate(): Boolean` of a content provider that starts an SDK of ads or
 * attribution. Not unique across the whole app, so always match it within the provider's own
 * class, with [match].
 */
internal object ContentProviderOnCreateFingerprint : Fingerprint(
    name = "onCreate",
    returnType = "Z",
    parameters = listOf(),
)
