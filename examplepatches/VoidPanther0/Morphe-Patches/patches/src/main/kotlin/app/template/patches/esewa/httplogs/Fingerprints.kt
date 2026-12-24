package app.template.patches.esewa.httplogs

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.newInstance

/*
 * HttpLoggingInterceptor.b(String) rebuilds the header-redaction set. The
 * app's network module calls it with tpin, token and Authorization.
 */
object HttpLoggingInterceptorRedactionFingerprint : Fingerprint(
    definingClass = "Lokhttp3/logging/HttpLoggingInterceptor;",
    name = "b",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;"),
    filters = listOf(
        newInstance(type = "Ljava/util/TreeSet;"),
        fieldAccess(definingClass = "this", name = "b", type = "Ljava/util/Set;"),
        methodCall(
            definingClass = "Ljava/util/TreeSet;",
            name = "add",
            parameters = listOf("Ljava/lang/Object;"),
        ),
    ),
)
