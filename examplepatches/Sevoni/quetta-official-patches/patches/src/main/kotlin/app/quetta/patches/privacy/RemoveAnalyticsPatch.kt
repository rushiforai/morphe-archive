package app.quetta.patches.privacy

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.string
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.returnEarly
import app.quetta.patches.shared.Constants.COMPATIBILITY_QUETTA
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import java.util.logging.Logger

private val logger = Logger.getLogger("QuettaPatches")

// ---------------------------------------------------------------------------------------------
// Quetta's own analytics (Mixpanel proxy bcp.quetta.net + Firebase mirror) and crash reporting
// (Sentry online-sentry.quetta.work + Firebase Crashlytics) are controlled by three preferences
// read in ht.a(Context). They default to true. Overriding the three getBoolean() results with
// false disables analytics, daily pings and crash reporting regardless of the stored settings.
// ---------------------------------------------------------------------------------------------
private val AnalyticsFlagsFingerprint = Fingerprint(
    definingClass = "Lht;",
    name = "a",
    parameters = listOf("Landroid/content/Context;"),
    returnType = "V",
    filters = listOf(string("cloak_report_analytics_enable")),
)

// pn1.b(Context) = "is crash reporting enabled" (reads cloak_report_crash_enable, default true).
private val CrashReportingEnabledFingerprint = Fingerprint(
    definingClass = "Lpn1;",
    name = "b",
    parameters = listOf("Landroid/content/Context;"),
    returnType = "Z",
    filters = listOf(string("cloak_report_crash_enable")),
)

// sm4.a(Context) starts the Cloak crash reporter (Sentry / Crashlytics); sm4.b(Throwable) reports.
private val InitCrashReporterFingerprint = Fingerprint(
    definingClass = "Lsm4;",
    name = "a",
    parameters = listOf("Landroid/content/Context;"),
    returnType = "V",
)

private val ReportExceptionFingerprint = Fingerprint(
    definingClass = "Lsm4;",
    name = "b",
    parameters = listOf("Ljava/lang/Throwable;"),
    returnType = "V",
)

// org.chromium.cloak.crash.a.f(...) instantiates the crash reporter and its upload job.
private val CrashReporterInitFingerprint = Fingerprint(
    definingClass = "Lorg/chromium/cloak/crash/a;",
    name = "f",
    parameters = listOf(
        "Landroid/content/Context;",
        "Lnm4;",
        "Lom4;",
        "Lpm4;",
        "Lqm4;",
    ),
    returnType = "V",
)

// Java-side scheduler / handler / job service of Crashpad minidump uploads (Sentry endpoint).
private val ScheduleMinidumpUploadFingerprint = Fingerprint(
    definingClass = "Lorg/chromium/chrome/browser/crash/MinidumpUploadServiceImpl;",
    name = "f",
    parameters = emptyList(),
    returnType = "V",
)

private val HandleMinidumpUploadIntentFingerprint = Fingerprint(
    definingClass = "Lorg/chromium/chrome/browser/crash/MinidumpUploadServiceImpl;",
    name = "a",
    parameters = listOf("Landroid/content/Intent;"),
    returnType = "V",
)

private val MinidumpJobStartFingerprint = Fingerprint(
    definingClass = "Lorg/chromium/chrome/browser/crash/ChromeMinidumpUploadJobService;",
    name = "onStartJob",
    parameters = listOf("Landroid/app/job/JobParameters;"),
    returnType = "Z",
)

private val MinidumpJobStopFingerprint = Fingerprint(
    definingClass = "Lorg/chromium/chrome/browser/crash/ChromeMinidumpUploadJobService;",
    name = "onStopJob",
    parameters = listOf("Landroid/app/job/JobParameters;"),
    returnType = "Z",
)

// Java-side UMA histogram recorder (org.chromium.base.metrics.HistogramBase equivalent).
// Turning it into a no-op prevents Java code from feeding native Chromium metrics.
private val HistogramRecorderSinks = listOf(
    Triple("c", listOf("Ljava/lang/String;", "Z"), "V"),
    Triple("d", listOf("Ljava/lang/String;", "I", "I", "I", "I"), "V"),
    Triple("e", listOf("Ljava/lang/String;", "I", "I", "I", "I"), "V"),
    Triple("f", listOf("I", "Ljava/lang/String;"), "V"),
    Triple("g", listOf("J", "Ljava/lang/String;"), "V"),
)

// Manifest entry points that only exist to receive push messages or to run Firebase Analytics
// (GMS measurement) uploads. Quetta's own code never starts them, and the code patches above
// keep Firebase from being initialized at all; removing the declarations makes sure they cannot
// be triggered from outside either. (ComponentDiscoveryService / datatransport services are kept:
// Chromium's dormant FcmBridge helper touches FirebaseApp with a placeholder config and would
// throw if its component discovery service were missing.)
private val TrackerComponents = listOf(
    "receiver" to "com.google.firebase.iid.FirebaseInstanceIdReceiver",
    "service" to "com.google.firebase.messaging.FirebaseMessagingService",
    "receiver" to "com.google.android.gms.measurement.AppMeasurementReceiver",
    "service" to "com.google.android.gms.measurement.AppMeasurementService",
    "service" to "com.google.android.gms.measurement.AppMeasurementJobService",
)

private val AnalyticsManifestFlags = mapOf(
    "firebase_analytics_collection_deactivated" to "true",
    "firebase_analytics_collection_enabled" to "false",
    "google_analytics_adid_collection_enabled" to "false",
    "firebase_crashlytics_collection_enabled" to "false",
    "firebase_sessions_enabled" to "false",
)

@Suppress("unused")
val removeAnalyticsPatch = patch(
    name = "Remove trackers and analytics",
    description = "Disables Quetta analytics (Mixpanel / Firebase), crash reporting (Sentry / Crashlytics) " +
        "and Java-side Chromium metrics, sets the Firebase collection opt-out flags and removes the " +
        "Firebase Messaging / GMS measurement manifest components."
) {
    compatibleWith(COMPATIBILITY_QUETTA)

    execute {
        // 1. ht.a(Context): force crash / daily / analytics reporting flags to false.
        AnalyticsFlagsFingerprint.let {
            val method = it.method
            val instructions = method.implementation!!.instructions.toList()
            val getBooleanResults = mutableListOf<Pair<Int, Int>>()
            for (index in 1 until instructions.size) {
                val instruction = instructions[index]
                if (instruction.opcode != Opcode.MOVE_RESULT) continue
                val previous = instructions[index - 1]
                if (previous.opcode != Opcode.INVOKE_INTERFACE) continue
                val reference = previous.getReference<MethodReference>() ?: continue
                if (reference.definingClass == "Landroid/content/SharedPreferences;" &&
                    reference.name == "getBoolean" &&
                    reference.parameterTypes.size == 2 &&
                    reference.parameterTypes[0] == "Ljava/lang/String;" &&
                    reference.parameterTypes[1] == "Z"
                ) {
                    getBooleanResults += index to (instruction as OneRegisterInstruction).registerA
                }
            }
            check(getBooleanResults.size == 3) {
                "Expected 3 reporting preference reads in ht.a, found ${getBooleanResults.size}."
            }
            // Insert in reverse order so earlier indices stay valid.
            getBooleanResults.sortedByDescending { it.first }.forEach { (index, register) ->
                method.addInstructions(index + 1, "const/4 v$register, 0x0")
            }
            logger.info("Forced Quetta reporting flags (crash / daily / analytics) to false.")
        }

        // 2. Crash reporting gates and entry points.
        CrashReportingEnabledFingerprint.method.returnEarly(false)
        InitCrashReporterFingerprint.method.returnEarly()
        ReportExceptionFingerprint.method.returnEarly()
        CrashReporterInitFingerprint.method.returnEarly()
        ScheduleMinidumpUploadFingerprint.method.returnEarly()
        HandleMinidumpUploadIntentFingerprint.method.returnEarly()
        MinidumpJobStartFingerprint.method.returnEarly(false)
        MinidumpJobStopFingerprint.method.returnEarly(false)

        // 3. Java-side Chromium histograms.
        HistogramRecorderSinks.forEach { (name, parameters, returnType) ->
            Fingerprint(
                definingClass = "Lxlf;",
                name = name,
                parameters = parameters,
                returnType = returnType,
            ).method.returnEarly()
        }

        // 4. Manifest: disable Firebase collection flags and remove the tracker components.
        resourceXml("AndroidManifest.xml").use { manifest ->
            val application = manifest.elements("application").first()

            AnalyticsManifestFlags.forEach { (name, value) ->
                val metaData = application.children("meta-data").firstOrNull {
                    it.attribute("android:name") == name
                } ?: application.appendChild("meta-data") {
                    setAttribute("android:name", name)
                }
                metaData.setAttribute("android:value", value)
            }

            TrackerComponents.forEach { (tag, name) ->
                val component = application.children(tag).firstOrNull {
                    it.attribute("android:name") == name
                }
                if (component != null) {
                    component.remove()
                    logger.info("Removed manifest component: $tag $name")
                } else {
                    logger.warning("Manifest component not found (skipped): $tag $name")
                }
            }
        }
    }
}
