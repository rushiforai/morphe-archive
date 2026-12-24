package app.x70ny0.patches.rtp

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly

// Firebase removal for RTP Play TV. It gives the
// runtime effect (no Firebase init, no Analytics/Crashlytics/Performance network, no crashes from
// the app's own Firebase calls) with a small set of edits.
//
// Firebase class and method names are not obfuscated. The one app-obfuscated class (df/n, the
// OkHttp performance callback wrapper) is referenced by its 1.0.70 name, matching the pinned target.

private const val RETURN_EMPTY_LIST =
    "invoke-static {}, Ljava/util/Collections;->emptyList()Ljava/util/List;\n" +
        "move-result-object v0\n" +
        "return-object v0"

// Every Firebase ComponentRegistrar in this build. getComponents returns an empty list, so no
// Firebase component is ever registered even if discovery runs.
private val FIREBASE_REGISTRARS = listOf(
    "Lcom/google/firebase/abt/component/AbtRegistrar;",
    "Lcom/google/firebase/analytics/connector/internal/AnalyticsConnectorRegistrar;",
    "Lcom/google/firebase/concurrent/ExecutorsRegistrar;",
    "Lcom/google/firebase/crashlytics/CrashlyticsRegistrar;",
    "Lcom/google/firebase/crashlytics/FirebaseCrashlyticsKtxRegistrar;",
    "Lcom/google/firebase/crashlytics/ktx/FirebaseCrashlyticsKtxRegistrar;",
    "Lcom/google/firebase/datatransport/TransportRegistrar;",
    "Lcom/google/firebase/FirebaseCommonKtxRegistrar;",
    "Lcom/google/firebase/FirebaseCommonRegistrar;",
    "Lcom/google/firebase/installations/FirebaseInstallationsKtxRegistrar;",
    "Lcom/google/firebase/installations/FirebaseInstallationsRegistrar;",
    "Lcom/google/firebase/installations/ktx/FirebaseInstallationsKtxRegistrar;",
    "Lcom/google/firebase/ktx/FirebaseCommonKtxRegistrar;",
    "Lcom/google/firebase/ktx/FirebaseCommonLegacyRegistrar;",
    "Lcom/google/firebase/perf/FirebasePerfKtxRegistrar;",
    "Lcom/google/firebase/perf/FirebasePerfRegistrar;",
    "Lcom/google/firebase/perf/ktx/FirebasePerfKtxRegistrar;",
    "Lcom/google/firebase/remoteconfig/FirebaseRemoteConfigKtxRegistrar;",
    "Lcom/google/firebase/remoteconfig/ktx/FirebaseRemoteConfigKtxRegistrar;",
    "Lcom/google/firebase/remoteconfig/RemoteConfigRegistrar;",
    "Lcom/google/firebase/sessions/FirebaseSessionsRegistrar;",
)

@Suppress("unused")
val removeFirebasePatch = patch(
    name = "Remove Firebase and analytics",
    description = "Stops Firebase from starting and neutralises Analytics, Crashlytics, " +
        "Performance monitoring, Remote Config, Installations and Sessions, so no analytics, " +
        "crash reports or performance traces are collected or sent.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_RTP_TV)

    execute {
        // Firebase auto-initialisation never runs.
        Fingerprint(
            definingClass = "Lcom/google/firebase/provider/FirebaseInitProvider;",
            name = "onCreate",
            returnType = "Z",
            parameters = listOf(),
        ).method.returnEarly(false)

        // Every component registrar returns an empty list.
        FIREBASE_REGISTRARS.forEach { cls ->
            Fingerprint(
                definingClass = cls,
                name = "getComponents",
                returnType = "Ljava/util/List;",
                parameters = listOf(),
            ).method.addInstructions(0, RETURN_EMPTY_LIST)
        }

        // AppMeasurement singleton is never created.
        Fingerprint(
            definingClass = "Lcom/google/android/gms/internal/measurement/zzfb;",
            name = "zza",
            returnType = "Lcom/google/android/gms/internal/measurement/zzfb;",
            parameters = listOf("Landroid/content/Context;", "Landroid/os/Bundle;"),
        ).method.addInstructions(0, "const/4 v0, 0x0\nreturn-object v0")

        // FirebaseAnalytics: drop the not-null check on the (now null) delegate so getInstance
        // does not crash, and make the event methods no-ops.
        val analyticsInit = Fingerprint(
            definingClass = "Lcom/google/firebase/analytics/FirebaseAnalytics;",
            name = "<init>",
            returnType = "V",
            parameters = listOf("Lcom/google/android/gms/internal/measurement/zzfb;"),
            filters = listOf(
                methodCall(
                    definingClass = "Lcom/google/android/gms/common/internal/Preconditions;",
                    name = "checkNotNull",
                ),
            ),
        )
        analyticsInit.method.removeInstruction(analyticsInit.instructionMatches.single().index)

        Fingerprint(
            definingClass = "Lcom/google/firebase/analytics/FirebaseAnalytics;",
            name = "a",
            returnType = "V",
            parameters = listOf("Landroid/os/Bundle;", "Ljava/lang/String;"),
        ).method.returnEarly()

        Fingerprint(
            definingClass = "Lcom/google/firebase/analytics/FirebaseAnalytics;",
            name = "setCurrentScreen",
            returnType = "V",
            parameters = listOf("Landroid/app/Activity;", "Ljava/lang/String;", "Ljava/lang/String;"),
        ).method.returnEarly()

        Fingerprint(
            definingClass = "Lcom/google/firebase/analytics/FirebaseAnalytics;",
            name = "getFirebaseInstanceId",
            returnType = "Ljava/lang/String;",
            parameters = listOf(),
        ).method.addInstructions(0, "const-string v0, \"\"\nreturn-object v0")

        // Crashlytics wrapper: hand back a safe instance with a null delegate, and make
        // recordException a no-op.
        Fingerprint(
            definingClass = "Lw9/b;",
            name = "a",
            returnType = "Lw9/b;",
            parameters = listOf(),
        ).method.addInstructions(
            0,
            "new-instance v0, Lw9/b;\n" +
                "const/4 v1, 0x0\n" +
                "invoke-direct {v0, v1}, Lw9/b;-><init>(Laa/t;)V\n" +
                "return-object v0",
        )

        Fingerprint(
            definingClass = "Lw9/b;",
            name = "b",
            returnType = "V",
            parameters = listOf("Ljava/lang/Exception;"),
        ).method.returnEarly()

        // Firebase Performance networking wrappers: run the underlying call with no instrumentation.
        Fingerprint(
            definingClass = "Lcom/google/firebase/perf/network/FirebasePerfOkHttpClient;",
            name = "execute",
            returnType = "Lze/g0;",
            parameters = listOf("Lze/i;"),
        ).method.addInstructions(
            0,
            "check-cast p0, Ldf/j;\n" +
                "invoke-virtual {p0}, Ldf/j;->e()Lze/g0;\n" +
                "move-result-object v0\n" +
                "return-object v0",
        )

        Fingerprint(
            definingClass = "Lcom/google/firebase/perf/network/FirebasePerfUrlConnection;",
            name = "getContent",
            returnType = "Ljava/lang/Object;",
            parameters = listOf("Ljava/net/URL;"),
        ).method.addInstructions(
            0,
            "invoke-virtual {p0}, Ljava/net/URL;->getContent()Ljava/lang/Object;\n" +
                "move-result-object v0\n" +
                "return-object v0",
        )

        Fingerprint(
            definingClass = "Lcom/google/firebase/perf/network/FirebasePerfUrlConnection;",
            name = "getContent",
            returnType = "Ljava/lang/Object;",
            parameters = listOf("Ljava/net/URL;", "[Ljava/lang/Class;"),
        ).method.addInstructions(
            0,
            "invoke-virtual {p0, p1}, Ljava/net/URL;->getContent([Ljava/lang/Class;)Ljava/lang/Object;\n" +
                "move-result-object v0\n" +
                "return-object v0",
        )

        Fingerprint(
            definingClass = "Lcom/google/firebase/perf/network/FirebasePerfUrlConnection;",
            name = "instrument",
            returnType = "Ljava/lang/Object;",
            parameters = listOf("Ljava/lang/Object;"),
        ).method.addInstructions(0, "return-object p0")

        Fingerprint(
            definingClass = "Lcom/google/firebase/perf/network/FirebasePerfUrlConnection;",
            name = "openStream",
            returnType = "Ljava/io/InputStream;",
            parameters = listOf("Ljava/net/URL;"),
        ).method.addInstructions(
            0,
            "invoke-virtual {p0}, Ljava/net/URL;->openStream()Ljava/io/InputStream;\n" +
                "move-result-object v0\n" +
                "return-object v0",
        )

        // df/n is the OkHttp performance callback wrapper (obfuscated, pinned to 1.0.70). Both
        // callbacks forward straight to the wrapped real callback held in field b.
        Fingerprint(
            definingClass = "Ldf/n;",
            name = "a",
            returnType = "V",
            parameters = listOf("Lze/i;", "Ljava/io/IOException;"),
        ).method.addInstructions(
            0,
            "iget-object v0, p0, Ldf/n;->b:Ljava/lang/Object;\n" +
                "check-cast v0, Lze/j;\n" +
                "invoke-interface {v0, p1, p2}, Lze/j;->a(Lze/i;Ljava/io/IOException;)V\n" +
                "return-void",
        )

        Fingerprint(
            definingClass = "Ldf/n;",
            name = "f",
            returnType = "V",
            parameters = listOf("Lze/i;", "Lze/g0;"),
        ).method.addInstructions(
            0,
            "iget-object v0, p0, Ldf/n;->b:Ljava/lang/Object;\n" +
                "check-cast v0, Lze/j;\n" +
                "invoke-interface {v0, p1, p2}, Lze/j;->f(Lze/i;Lze/g0;)V\n" +
                "return-void",
        )
    }
}
