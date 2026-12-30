package app.template.patches.vianet.network

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.string

/*
 * OkHttp certificate pinner check (`Lmi/l;->a(Ljava/lang/String;Lhh/a;)V`).
 * The defining class and parameter type are R8-obfuscated; the hash algorithm
 * literals pin the pinner implementation.
 */
object CertificatePinningCheckFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(
        string("sha256"),
        string("sha1"),
        string("unsupported hashAlgorithm: "),
    ),
)

/*
 * Bearer auth interceptor (`Lc8/f;->a(Lri/g;)Lmi/h0;`).
 * The interceptor class is R8-obfuscated; the fingerprint follows the bearer
 * prefix and Authorization header literal to the request builder call.
 */
object AuthorizationHeaderFingerprint : Fingerprint(
    filters = listOf(
        string("Bearer "),
        string("Authorization"),
        methodCall(
            definingClass = "La2/i;",
            name = "p",
            parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;"),
            returnType = "V",
        ),
        string("Token : "),
    ),
)

/*
 * Retrofit base URL provider (`Lth/p;->h(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;`).
 * The exact URL literal is the stable trait; the companion Koin literal separates
 * it from the billing-download URL in the UI layer.
 */
object ApiBaseUrlFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    filters = listOf(
        string("https://cp.vianet.com.np/"),
        string("create(...)"),
    ),
)

/*
 * Platform header interceptor (`Lkg/a;->a(Lri/g;)Lmi/h0;`).
 * The interceptor class is R8-obfuscated; the fingerprint follows its JSON
 * content-type and platform header literals to the second header-builder call.
 */
object PlatformHeaderFingerprint : Fingerprint(
    filters = listOf(
        string("content-type"),
        string("application/json"),
        string("Android, "),
        string("platform"),
        methodCall(
            definingClass = "La2/i;",
            name = "j",
            parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;"),
            returnType = "V",
        ),
    ),
)
