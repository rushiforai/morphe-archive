package app.archivetune.patches.gatekeeper

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.methodCall
import app.morphe.patcher.string

/**
 * core's innertube/NetworkGatekeeper.intercept(chain): the OkHttp interceptor every YouTube, stream and module
 * request goes through.
 *
 *   override fun intercept(chain: Interceptor.Chain): Response {
 *       if (connectionBlocked.get()) {
 *           throw IOException("Connection blocked by ArchiveTune Remote. This app could not be verified as an " + ...)
 *       }
 *       return chain.proceed(chain.request())
 *   }
 *
 * Compiled (16.1.0 FOSS, GMS and TV): sget connectionBlocked; invoke-virtual AtomicBoolean->get()Z; move-result vX;
 * if-nez vX -> the throw. Matched only by the AtomicBoolean.get() call and the error text, never by class or
 * parameter types: R8 already rewrote the parameter to okhttp3.internal.http.RealInterceptorChain, and the
 * BuildConfig.GATEKEEPER_ENABLED switch itself does not exist in compiled code (it is a build-time constant).
 * instructionMatches: 0 = the get() call, 1 = the error text.
 */
internal object NetworkGatekeeperInterceptFingerprint : Fingerprint(
    filters = listOf(
        methodCall(
            definingClass = "Ljava/util/concurrent/atomic/AtomicBoolean;",
            name = "get",
            returnType = "Z",
        ),
        string("Connection blocked by ArchiveTune Remote", StringComparisonType.STARTS_WITH),
    ),
)
