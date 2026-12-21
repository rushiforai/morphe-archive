package app.polishapps.patches.poczta.telemetry

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.polishapps.patches.inpost.shared.parameterTypeNames
import app.polishapps.patches.poczta.shared.methodIn
import app.polishapps.patches.poczta.shared.methodsIn
import app.polishapps.patches.shared.Constants.COMPATIBILITY_WP_POCZTA
import app.polishapps.patches.shared.prependReturn
import app.polishapps.patches.shared.privacyManifestPatch
import com.android.tools.smali.dexlib2.AccessFlags

private val manifestPatch = privacyManifestPatch(COMPATIBILITY_WP_POCZTA)

/** Every event the app logs is handed to each of these. */
private val EVENT_SCRIBES = listOf(
    // WP statistics (dot.wp.pl)
    "Lpl/wp/scriptorium/dot/DotEventScribeImpl;",
    "Lpl/wp/scriptorium/firebase_analytics/FirebaseAnalyticsEventScribeImpl;",
    // Reports to WP when a message was opened and closed.
    "Lpl/wp/data/mail_stats/MailEventScribeImpl;",
)

private const val EVENT = "Lpl/wp/scriptorium/Scriptorium\$Event;"
private const val AD_SDK_ANALYTICS = "Lpl/wp/ads/analytics/AnalyticsInitializer;"
private const val CRASHLYTICS_ARBITER = "Lcom/google/firebase/crashlytics/internal/common/DataCollectionArbiter;"
private const val SURVEY_INITIALIZER = "Lpl/wp/pocztao2/startup/SurveyInitializer;"
private const val STAT_ID_COOKIES = "Lpl/wp/pocztao2/statistics/cookies/providers/StatIdCookieEmitterProvider;"
private const val LOCATION_STATISTICS = "Lpl/wp/data/statics/LocationStatisticsDaoImpl;"
private const val ATOMIC_BOOLEAN = "Ljava/util/concurrent/atomic/AtomicBoolean;"

@Suppress("unused")
val blockTelemetryPatch = bytecodePatch(
    name = "Block telemetry",
    description = "Blocks WP statistics, the reports of opened and closed messages, the statistics identifier " +
        "cookie, location statistics, the ad SDK's analytics, Survicate surveys, Firebase Analytics, " +
        "Crashlytics and Performance, and removes the advertising ID permissions. Push notifications are " +
        "left on.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_WP_POCZTA)

    dependsOn(manifestPatch)

    execute {
        EVENT_SCRIBES.forEach { type ->
            methodIn(type, "event sink") { method ->
                method.returnType == "V" && method.parameterTypeNames() == listOf(EVENT)
            }.prependReturn("return-void")
        }

        // A ContentProvider that starts the periodic log upload and config download of the ad SDK.
        methodIn(AD_SDK_ANALYTICS, "onCreate") { method ->
            method.name == "onCreate" && method.returnType == "Z" && method.parameterTypes.isEmpty()
        }.prependReturn(
            """
                const/4 v0, 0x1
                return v0
            """,
        )

        // The app switches Crashlytics on at startup, which overrides the manifest flag. Every upload
        // asks this method first.
        methodIn(CRASHLYTICS_ARBITER, "data collection check") { method ->
            method.returnType == "Z" && method.parameterTypes.isEmpty()
        }.prependReturn(
            """
                const/4 v0, 0x0
                return v0
            """,
        )

        // Without this Survicate has no instance, and the app checks for one before each call.
        val initializers = methodsIn(SURVEY_INITIALIZER) { method ->
            method.parameterTypeNames() == listOf("Landroid/content/Context;")
        }
        if (initializers.isEmpty()) throw PatchException("$SURVEY_INITIALIZER: create(Context) not found")
        initializers.forEach {
            it.prependReturn(
                """
                    const/4 v0, 0x0
                    return-object v0
                """,
            )
        }

        // The provider emits nothing while its "download in progress" flag is set, so set it for good.
        // No statid cookie is then fetched from dot.wp.pl or copied to the WP domains.
        val inProgress = classDefByOrNull(STAT_ID_COOKIES)?.fields
            ?.singleOrNull { AccessFlags.STATIC.isSet(it.accessFlags) && it.type == ATOMIC_BOOLEAN }
            ?: throw PatchException("$STAT_ID_COOKIES: in progress flag not found")
        methodIn(STAT_ID_COOKIES, "cookie source") { method ->
            method.returnType == "Lio/reactivex/Flowable;" && method.parameterTypes.isEmpty()
        }.prependReturn(
            """
                sget-object v0, $STAT_ID_COOKIES->${inProgress.name}:$ATOMIC_BOOLEAN
                const/4 v1, 0x1
                invoke-virtual {v0, v1}, $ATOMIC_BOOLEAN->set(Z)V
            """,
        )

        // Also stops the onboarding screen that asks for the location permission for these statistics.
        methodIn(LOCATION_STATISTICS, "enabled check") { method ->
            method.returnType == "Ljava/lang/Object;" && method.parameterTypes.size == 1
        }.prependReturn(
            """
                sget-object v0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;
                return-object v0
            """,
        )
    }
}
