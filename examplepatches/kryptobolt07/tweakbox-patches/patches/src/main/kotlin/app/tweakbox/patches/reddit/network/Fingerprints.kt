package app.tweakbox.patches.reddit.network

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

/** Builds every OkHttpClient across Reddit (Apollo GraphQL, Retrofit REST, and Cronet clients). */
internal object OkHttpClientBuildFingerprint : Fingerprint(
    definingClass = "Lokhttp3/OkHttpClient\$Builder;",
    name = "build",
    parameters = emptyList(),
    returnType = "Lokhttp3/OkHttpClient;",
)

/** Resolves Reddit's main Cronet transport interceptor class (`CronetProviderInterceptor`). */
internal object CronetProviderInterceptorFingerprint : Fingerprint(
    parameters = emptyList(),
    returnType = "Ljava/lang/String;",
    strings = listOf("CronetProviderInterceptor"),
)

/** Resolves Reddit's Matrix Cronet transport interceptor class from the OkHttpClient builder finalizer. */
internal object OkHttpClientFinalizeFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("Lokhttp3/OkHttpClient\$Builder;"),
    filters = listOf(
        methodCall(definingClass = "Lokhttp3/OkHttpClient\$Builder;", name = "interceptors"),
        opcode(Opcode.INSTANCE_OF),
        methodCall(definingClass = "Ljava/util/List;", name = "removeAll"),
        methodCall(definingClass = "Lokhttp3/OkHttpClient\$Builder;", name = "addInterceptor"),
    ),
)

internal const val SESSION = "Lcom/reddit/session/Session;"

/** Adds `Authorization: Bearer <token>` from the active `Session` so logged-out state is tracked from startup. */
internal object OAuthHeaderHelperFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    parameters = listOf("Lokhttp3/Request;", SESSION, "Z"),
    returnType = "Lokhttp3/Request;",
    strings = listOf("Bearer ", "Authorization"),
)

/** Central Apollo GraphQL call factory (`ApolloGraphQlCallFactory`) where `FetchPolicy` and `doNotStore` are applied. */
internal object ApolloCreateCallFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Lcom/apollographql/apollo/a;",
    strings = listOf("android_trace_seq_network_sample_rate", "memory-cache-only", "__REQUEST_TAG_"),
)

/** In-flight deduplication wrapper around Apollo GraphQL calls where `FetchPolicy` decides whether to share calls. */
internal object ApolloControlGetOrCreateCallFingerprint : Fingerprint(
    definingClass = "Lcom/reddit/graphql/ApolloGraphQlCallFactory\$controlGetOrCreateCall\$1;",
    name = "<init>",
    returnType = "V",
    filters = listOf(
        app.morphe.patcher.fieldAccess(
            opcode = Opcode.IPUT_OBJECT,
            type = "Lcom/reddit/graphql/FetchPolicy;",
        ),
    ),
)

/** Abstract `RequestBody.writeTo(BufferedSink)` whose single parameter is Reddit's obfuscated `okio.BufferedSink`. */
internal object RequestBodyWriteToFingerprint : Fingerprint(
    definingClass = "Lokhttp3/RequestBody;",
    name = "writeTo",
    parameters = listOf("L"),
    returnType = "V",
)

/** `ResponseBody$Companion.create(String, MediaType)` constructs Reddit's obfuscated `okio.Buffer` and passes it as `BufferedSource`. */
internal object ResponseBodyCreateStringFingerprint : Fingerprint(
    definingClass = "Lokhttp3/ResponseBody\$Companion;",
    name = "create",
    parameters = listOf("Ljava/lang/String;", "Lokhttp3/MediaType;"),
    returnType = "Lokhttp3/ResponseBody;",
    filters = listOf(
        opcode(Opcode.NEW_INSTANCE),
        methodCall(definingClass = "Lokhttp3/ResponseBody\$Companion;", name = "create"),
    ),
)
