package dev.materialtidal.patches.tidal.featureflags

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.string

internal object DebugMenuFlagClinitFingerprint : Fingerprint(
    name = "<clinit>",
    parameters = emptyList(),
    returnType = "V",
    filters = listOf(
        string("debug-menu"),
        string("Debug menu"),
    ),
)

internal object DefaultFeatureFlagsClientFlowFingerprint : Fingerprint(
    definingClass = "Lcom/tidal/android/featureflags/DefaultFeatureFlagsClient;",
    name = "b",
    returnType = "Lkotlinx/coroutines/flow/StateFlow;",
    custom = { method, _ -> method.parameterTypes.size == 1 },
)

internal object DefaultFeatureFlagsClientAwaitFingerprint : Fingerprint(
    definingClass = "Lcom/tidal/android/featureflags/DefaultFeatureFlagsClient;",
    name = "d",
    returnType = "Ljava/lang/Object;",
    custom = { method, _ ->
        method.parameterTypes.size == 2 &&
            method.parameterTypes[1].toString() == "Lkotlin/coroutines/jvm/internal/ContinuationImpl;"
    },
)

internal object OverridableFeatureFlagsClientFlowFingerprint : Fingerprint(
    definingClass = "Lcom/tidal/android/featureflags/OverridableFeatureFlagsClient;",
    name = "b",
    returnType = "Lkotlinx/coroutines/flow/StateFlow;",
    custom = { method, _ -> method.parameterTypes.size == 1 },
)

internal object OverridableFeatureFlagsClientAwaitFingerprint : Fingerprint(
    definingClass = "Lcom/tidal/android/featureflags/OverridableFeatureFlagsClient;",
    name = "d",
    returnType = "Ljava/lang/Object;",
    custom = { method, _ ->
        method.parameterTypes.size == 2 &&
            method.parameterTypes[1].toString() == "Lkotlin/coroutines/jvm/internal/ContinuationImpl;"
    },
)

internal object DatadogInterceptorInterceptFingerprint : Fingerprint(
    definingClass = "Lcom/datadog/android/okhttp/DatadogInterceptor;",
    name = "intercept",
    parameters = listOf("Lokhttp3/Interceptor\$Chain;"),
    returnType = "Lokhttp3/Response;",
)

internal object TracingInterceptorInterceptHelperFingerprint : Fingerprint(
    definingClass = "Lcom/datadog/android/okhttp/trace/TracingInterceptor;",
    name = "a",
    parameters = listOf("Lokhttp3/Interceptor\$Chain;", "Lokhttp3/Request;"),
    returnType = "Lokhttp3/Response;",
)
