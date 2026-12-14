package io.github.jordanwoodson.patches.kick.analytics

import app.morphe.patcher.Fingerprint

internal const val FIREBASE = "Lcom/google/firebase/analytics/FirebaseAnalytics;"
internal const val REACT_PROMISE = "Lcom/facebook/react/bridge/Promise;"
internal const val EXPO_PROMISE = "Lexpo/modules/kotlin/Promise;"
private const val STRING = "Ljava/lang/String;"
private const val READABLE_MAP = "Lcom/facebook/react/bridge/ReadableMap;"

// These are original, unobfuscated SDK/bridge names. Check complete signatures and each match count.
internal object FirebaseEventFingerprint : Fingerprint(
    definingClass = "Lio/invertase/firebase/analytics/NativeRNFBTurboAnalytics;",
    name = "logEvent", returnType = "V", parameters = listOf(STRING, READABLE_MAP, REACT_PROMISE),
)
internal object FirebaseCollectionFingerprint : Fingerprint(
    definingClass = FIREBASE, name = "setAnalyticsCollectionEnabled", returnType = "V", parameters = listOf("Z"),
)
internal object InsiderInitFingerprint : Fingerprint(
    definingClass = "Lcom/useinsider/react/RNInsiderModule;", name = "init",
    returnType = "V", parameters = listOf(STRING, STRING),
)
internal object InsiderEventFingerprint : Fingerprint(
    name = "build", returnType = "V", parameters = emptyList(), strings = listOf("InsiderEvent-build"),
)
internal object InsiderSessionJobFingerprint : Fingerprint(
    definingClass = "Lcom/useinsider/insider/SessionPayloadJobService;", name = "onStartJob",
    returnType = "Z", parameters = listOf("Landroid/app/job/JobParameters;"),
)
internal object InsiderAmplificationJobFingerprint : Fingerprint(
    definingClass = "Lcom/useinsider/insider/InsiderAmplificationService;", name = "onStartJob",
    returnType = "Z", parameters = listOf("Landroid/app/job/JobParameters;"),
)
internal object DatadogBridgeFingerprint : Fingerprint(
    definingClass = "Lcom/datadog/reactnative/DdSdkImplementation;", name = "initialize",
    returnType = "V", parameters = listOf(READABLE_MAP, REACT_PROMISE), strings = listOf("configuration", "promise"),
)
internal object DatadogNativeFingerprint : Fingerprint(
    definingClass = "Lcom/datadog/reactnative/DdSdkNativeInitialization;",
    name = "initialize\$datadog_mobile_react_native_release", returnType = "V",
    parameters = listOf("Lcom/datadog/reactnative/DdSdkConfiguration;", "Z"), strings = listOf("ddSdkConfiguration"),
)
private const val PLAYER_V3 = "Lcom/kick/mobile/playerv3"

/** Kick's player's Mux Data options: the only way to its monitor, which is the only place Mux's SDK is started. */
internal object MuxOptionsFingerprint : Fingerprint(
    definingClass = "$PLAYER_V3/mux/MuxDataMonitor;", name = "setOptions", returnType = "V",
    parameters = listOf("$PLAYER_V3/mux/MuxDataOptions;"),
)

/**
 * The player view's Datazoom options: the only place a view's options are set, and the player's Datazoom monitor (the
 * only caller of Datazoom's init and of MediaTailor's sessions and PAL setup) starts only for a view that has some.
 */
internal object DatazoomOptionsFingerprint : Fingerprint(
    definingClass = "$PLAYER_V3/VideoView;", name = "setDatazoom", returnType = "V",
    parameters = listOf("$PLAYER_V3/datazoom/DatazoomOptions;"),
)

/** generatePalNonceAsync: loads a Google PAL nonce manager for the playback request. */
internal object PalNonceFingerprint : Fingerprint(
    definingClass = "$PLAYER_V3/pal/PalNonceGenerator;", name = "loadNonce", returnType = "V",
    parameters = listOf("Landroid/content/Context;", "$PLAYER_V3/pal/PalNonceRequestOptions;", EXPO_PROMISE),
    strings = listOf("promise"),
)
// Fingerprint's React Native module (the SDK's 4.x generation, package com.fingerprint): getVisitorData is its
// one request, with the tag map, the linked ID, the timeout and the promise.
internal object FingerprintDataFingerprint : Fingerprint(
    definingClass = "Lcom/fingerprint/reactnative/RNFingerprintModule;", name = "getVisitorData", returnType = "V",
    parameters = listOf(READABLE_MAP, STRING, "Ljava/lang/Double;", REACT_PROMISE),
)
