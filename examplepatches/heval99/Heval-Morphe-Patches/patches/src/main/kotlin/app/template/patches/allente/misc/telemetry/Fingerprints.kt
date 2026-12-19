package app.template.patches.allente.misc.telemetry

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags

// Allente is React Native with @react-native-firebase/analytics. The JS consent flow calls
// setAnalyticsCollectionEnabled(...) at runtime, which overrides the manifest (the app ships
// collection enabled), so the native module entry is pinned. The module class and its @ReactMethod
// name are library API, not R8-renamed.
internal object AnalyticsCollectionSwitchFingerprint : Fingerprint(
    returnType = "V",
    custom = { method, classDef ->
        !AccessFlags.STATIC.isSet(method.accessFlags) &&
            classDef.type == "Lio/invertase/firebase/analytics/ReactNativeFirebaseAnalyticsModule;" &&
            method.name == "setAnalyticsCollectionEnabled" &&
            method.parameterTypes.size == 2 &&
            method.parameterTypes[0].toString() == "Ljava/lang/Boolean;" &&
            method.implementation != null
    },
)

// @react-native-firebase/perf's native module entry, pinned the same way (the manifest switch
// already deactivates Performance at startup; this keeps JS from re-enabling it).
internal object PerformanceCollectionSwitchFingerprint : Fingerprint(
    definingClass = "Lio/invertase/firebase/perf/ReactNativeFirebasePerfModule;",
    name = "setPerformanceCollectionEnabled",
    returnType = "V",
    parameters = listOf("Ljava/lang/Boolean;", "Lcom/facebook/react/bridge/Promise;"),
    custom = { method, _ -> !AccessFlags.STATIC.isSet(method.accessFlags) && method.implementation != null },
)

// New Relic's React Native bridge (newrelic-react-native-agent). The JS bundle calls startAgent
// with the app token; it is the only path to NewRelic.start in the app. Module class and
// @ReactMethod names are library API, not R8-renamed.
internal object NewRelicStartAgentFingerprint : Fingerprint(
    definingClass = "Lcom/NewRelic/NRMModularAgentModule;",
    name = "startAgent",
    returnType = "V",
    parameters = listOf(
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Lcom/facebook/react/bridge/ReadableMap;",
    ),
    custom = { method, _ -> method.implementation != null },
)
