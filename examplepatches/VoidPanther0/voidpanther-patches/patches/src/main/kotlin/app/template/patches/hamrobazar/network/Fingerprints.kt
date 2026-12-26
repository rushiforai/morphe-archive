package app.template.patches.hamrobazar.network

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall

/*
 * X509TrustManagerExtensions.checkServerTrusted(...) is used by the app's trust manager
 * wrapper. Returning the original certificate list skips the extra chain verification.
 */
object AndroidTrustManagerCheckFingerprint : Fingerprint(
    returnType = "Ljava/util/List;",
    parameters = listOf("Ljava/lang/String;", "Ljava/util/List;"),
    filters = listOf(
        methodCall(
            definingClass = "Landroid/net/http/X509TrustManagerExtensions;",
            name = "checkServerTrusted",
        ),
    ),
)
