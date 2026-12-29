package app.template.patches.pdb

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.string

/**
 * Structural anchors for Pdb 2.145.0 (versionCode 2800).
 *
 * Pdb's own code is R8-obfuscated, so every patch anchors on a kept
 * `pdb.app.*` class or on literals that belong to the app's own protocol/data
 * rather than on obfuscated class names. Fixture-specific names are in comments
 * only (as verification evidence) and never compiled into the patch.
 */
internal object PdbAnchors {
    const val PACKAGE = "pdb.app"
    const val VERSION_NAME = "2.145.0"
    const val VERSION_CODE = 2800
    const val SIGNER_SHA256 = "1343aefb759cd892c9c84523d34544cae6881e6c01d2f7b162837b43c73723df"

    const val APP_CLASS = "Lpdb/app/App;"
    const val SETTINGS_ACTIVITY = "app.template.extension.pdb.PdbSettingsActivity"
    const val SOUL_HISTORY_ACTIVITY = "app.template.extension.pdb.SoulHistoryActivity"
    const val INIT_PROVIDER = "app.template.extension.pdb.PdbInitProvider"
    const val EXTENSION_PREFIX = "Lapp/template/extension/pdb/"

    /** Literals that identify the core hooks in 2.145.0. */
    const val MOCK_PRO_PREF = "mockIsProUser"
    const val PRO_STATUS_TO_STRING = "ProStatus(isPro="
    const val SETTINGS_BINDING = "getBinding()Lpdb/app/user/databinding/FragmentAppSettingBinding;"
    const val VISITOR_POPUP_DATE = "visitPopupDate"
    const val VISITOR_POPUP_COUNT = "visitPopupCount"
    const val SOUL_LIKE_COUNTER = "irlTotalLiked"
    const val SOUL_LIKE_VOTE = "vote"
    const val MMKV_COPY_PREFIX = "mmkv_1_3_14_"
    const val METRICS_AB_URL = "https://metrics.personality-database.com/metrics/ab"
    const val METRICS_EVENTS_URL = "https://metrics.personality-database.com/metrics/user_events/batch/v2"
    const val LOCAL_SECURITY_MANAGER = "LocalSecurityManager"
    const val SETTINGS_ENTRY_ID = "morphe_settings_entry"
    const val SETTINGS_ENTRY_LABEL = "Morphe settings"

    /** Manifest attributes/components that must resolve for the default patch set. */
    const val REQUIRED_SPLIT_TYPES = "requiredSplitTypes"
    val AD_INIT_PROVIDERS = listOf(
        "com.google.android.gms.ads.MobileAdsInitProvider",
        "com.applovin.sdk.AppLovinInitProvider",
        "com.vungle.ads.VungleProvider",
        "com.yandex.mobile.ads.core.initializer.YandexAdsInitializeProvider",
    )
    const val UNITY_ADS_STARTUP = "com.unity3d.services.core.configuration.AdsSdkInitializer"
    const val ADS_SERVICE = "com.google.android.gms.ads.AdService"
    val TRACKER_COMPONENTS = listOf(
        "com.google.android.gms.measurement.AppMeasurementReceiver",
        "com.google.android.gms.measurement.AppMeasurementService",
        "com.google.android.gms.measurement.AppMeasurementJobService",
        "io.appmetrica.analytics.internal.PreloadInfoContentProvider",
        "io.appmetrica.analytics.internal.AppMetricaService",
    )
    val AD_IDENTIFIER_PERMISSIONS = listOf(
        "com.google.android.gms.permission.AD_ID",
        "android.permission.ACCESS_ADSERVICES_AD_ID",
        "android.permission.ACCESS_ADSERVICES_ATTRIBUTION",
        "android.permission.ACCESS_ADSERVICES_TOPICS",
        "com.google.android.finsky.permission.BIND_GET_INSTALL_REFERRER_SERVICE",
        "com.amazon.privacypass.ATTEST",
    )
}

/** Prefers the app's own backdoor `mockIsProUser` read; unique Z method in 2.145.0. */
internal val PdbIsProUserFingerprint = Fingerprint(
    returnType = "Z",
    filters = listOf(string(PdbAnchors.MOCK_PRO_PREF)),
)

/** The local ProStatus model's generated `toString()` literal. */
internal val PdbProStatusFingerprint = Fingerprint(
    filters = listOf(string(PdbAnchors.PRO_STATUS_TO_STRING)),
)

/**
 * The Settings fragment is obfuscated; its ViewBinding debug literal is stable.
 * `onViewCreated(View, Bundle)` is then matched by framework-stable signature.
 */
internal val PdbSettingsFragmentFingerprint = Fingerprint(
    filters = listOf(string(PdbAnchors.SETTINGS_BINDING)),
)

/** Visitor-limit lambda: uniquely identified by the two MMKV keys it owns. */
internal val PdbVisitorLimitFingerprint = Fingerprint(
    name = "invoke",
    returnType = "Ljava/lang/Object;",
    parameters = emptyList(),
    filters = listOf(
        string(PdbAnchors.VISITOR_POPUP_DATE),
        string(PdbAnchors.VISITOR_POPUP_COUNT),
    ),
)

/** Soul-feed vote path: the like counter and the "vote" event name co-occur only here. */
internal val PdbSoulLikeFingerprint = Fingerprint(
    returnType = "V",
    filters = listOf(
        string(PdbAnchors.SOUL_LIKE_COUNTER),
        string(PdbAnchors.SOUL_LIKE_VOTE),
    ),
)

/** MMKV extractor: the versioned copy-name literal is unique in the dex. */
internal val PdbMmkvLoaderFingerprint = Fingerprint(
    returnType = "V",
    filters = listOf(string(PdbAnchors.MMKV_COPY_PREFIX)),
)
