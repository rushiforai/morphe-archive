package app.template.patches.vpnbygoogle.trackers

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.WILDLIFE_COMPATIBILITY
import app.template.patches.shared.conditionalReturnHookObject
import app.template.patches.shared.conditionalReturnNewInstance
import app.template.patches.shared.conditionalReturnObjectNull
import app.template.patches.shared.conditionalReturnVoid
import app.template.patches.shared.enablePhaseAiStatus
import app.template.patches.shared.patchLog
import app.template.patches.shared.requireExactlyOneMatch
import org.w3c.dom.Document
import org.w3c.dom.Element

/** Fail-closed Android patcher anchor: require exactly one method match for a fingerprint. */
private fun Fingerprint.requireUniqueMethod(what: String) =
    requireExactlyOneMatch(matchAllOrNull(), what).method

private const val WILDLIFE_HOOKS = "Lapp/template/extension/phaseai/wildlife/WildlifeHooks;"
private const val WILDLIFE_STATUS = "Lapp/template/extension/phaseai/wildlife/WildlifeSettingsStatus;"

internal val wildlifeCobaltLogInteger = Fingerprint(
    definingClass = "Lfml;",
    name = "a",
    returnType = "Lgdi;",
    parameters = listOf("I", "J", "[I"),
)

internal val wildlifeCobaltLogOccurrence = Fingerprint(
    definingClass = "Lfml;",
    name = "b",
    returnType = "Lgdi;",
    parameters = listOf("I", "[I"),
)

internal val wildlifeClearcutTransmitter = Fingerprint(
    definingClass = "Lcom/google/android/libraries/performance/primes/transmitter/clearcut/ClearcutMetricSnapshotTransmitter;",
    name = "a",
    returnType = "Ljpo;",
    parameters = listOf("Landroid/content/Context;", "Lhtz;"),
)

internal val wildlifeClearcutClient = Fingerprint(
    definingClass = "Lhuh;",
    name = "a",
    returnType = "Ljpo;",
    parameters = emptyList(),
)

/**
 * `Lesr` and `Lhjc` are R8-merged classes holding unrelated GMS/OneGoogle helpers alongside
 * two telemetry adapters. Gate only the logging methods, never every void method in the class:
 * `esr.f()` writes `vpn_first_time_enabled`, `esr.j(boolean, Status)` fans out pending GMS
 * results and `hjc.e(View, Object)` binds OneGoogle account views.
 */
internal val wildlifeOnboardingCobaltLogger = Fingerprint(
    definingClass = "Lesr;",
    name = "g",
    returnType = "V",
    parameters = listOf("I", "I"),
)

internal val wildlifeUiWestworldLogger = Fingerprint(
    definingClass = "Lhjc;",
    name = "g",
    returnType = "V",
    parameters = listOf("I", "I", "I"),
)

/** OneGoogle Streamz metric recorders and the activity/timer flush in `idv.b()`. */
internal val wildlifeOneGoogleStreamzCounter = Fingerprint(
    definingClass = "Lidp;",
    name = "b",
    returnType = "V",
    parameters = listOf("[Ljava/lang/Object;"),
)

internal val wildlifeOneGoogleStreamzLatency = Fingerprint(
    definingClass = "Lidm;",
    name = "b",
    returnType = "V",
    parameters = listOf("D", "[Ljava/lang/Object;"),
)

internal val wildlifeOneGoogleStreamzFlush = Fingerprint(
    definingClass = "Lidv;",
    name = "b",
    returnType = "V",
    parameters = emptyList(),
)

/**
 * Wildlife's Clearcut event logger submits through `Lehy;->x(Leqf;)V`; OneGoogle's account
 * menu logging plugin resolves its Clearcut logger through `Lgjr;->a(Lgjd;)Lfjz;`. Both are
 * GMS Clearcut (`ClearcutLogger.API`) transports, separate from Primes.
 */
internal val wildlifeEventLoggerSubmit = Fingerprint(
    definingClass = "Lehy;",
    name = "x",
    returnType = "V",
    parameters = listOf("Leqf;"),
)

internal val wildlifeOneGoogleClearcutLogger = Fingerprint(
    definingClass = "Lgjr;",
    name = "a",
    returnType = "Lfjz;",
    parameters = listOf("Lgjd;"),
)

internal const val WILDLIFE_HTTP_TELEMETRY_META_DATA = "android.net.http.EnableTelemetry"

private val TELEMETRY_COMPONENTS = setOf(
    "com.google.android.libraries.performance.primes.transmitter.LifeboatReceiver",
    "android.net.http.MetaDataHolder",
)

/**
 * Stops VPN by Google's non-functional telemetry: the Wildlife Cobalt logger, TelemetryLoggerImpl,
 * VpnSetup/Onboarding/NotificationBlocked Cobalt loggers, Westworld engagement/UI loggers,
 * the GMS Cobalt logging entry points, OneGoogle Streamz metrics/flush, the Wildlife event
 * logger and OneGoogle logging plugin's GMS Clearcut transports, the Primes Clearcut
 * transmitter/client (no-op task objects), and HTTP telemetry meta-data/receiver components.
 * Provisioning, account eligibility, Play Integrity and VPN service paths stay intact.
 */
@Suppress("unused")
val wildlifeDisableTrackersPatch = patch(
    name = "Disable trackers",
    description = "Stops Cobalt event logs, Westworld engagement/UI telemetry, OneGoogle Streamz " +
        "metrics, the app's Clearcut event logger and Primes metric transmission in VPN by " +
        "Google, and disables the Primes lifeboat receiver and HTTP telemetry metadata. VPN " +
        "provisioning, account eligibility and Play Integrity checks are untouched and still " +
        "server-validated.",
    default = true,
) {
    category("Privacy")
    compatibleWith(WILDLIFE_COMPATIBILITY)
    extendWith("extensions/extension.mpe")

    execute {
        enablePhaseAiStatus(WILDLIFE_STATUS, "telemetry")

        gateVoidClass("Lerw;", "WildlifeCobaltEventLoggerImpl", "telemetryCobaltDisabled") { !it.name.startsWith("<") }
        gateVoidClass("Lfce;", "TelemetryLoggerImpl", "telemetryCobaltDisabled") { !it.name.startsWith("<") }
        gateVoidClass("Lfcc;", "VpnSetupCobaltLoggerImpl", "telemetryCobaltDisabled") { !it.name.startsWith("<") }
        gateVoidClass("Lfco;", "EngagementWestworldLoggerImpl", "telemetryWestworldDisabled") { !it.name.startsWith("<") }

        wildlifeCobaltLogInteger.requireUniqueMethod("VPN Cobalt logInteger anchor Lfml;->a(IJ[I)Lgdi;")
            .conditionalReturnNewInstance(WILDLIFE_HOOKS, "telemetryCobaltDisabled", "gdn")
        wildlifeCobaltLogOccurrence.requireUniqueMethod("VPN Cobalt logOccurrence anchor Lfml;->b(I[I)Lgdi;")
            .conditionalReturnNewInstance(WILDLIFE_HOOKS, "telemetryCobaltDisabled", "gdn")

        wildlifeOnboardingCobaltLogger
            .requireUniqueMethod("VPN onboarding Cobalt logger anchor Lesr;->g(II)V")
            .conditionalReturnVoid(WILDLIFE_HOOKS, "telemetryCobaltDisabled")
        wildlifeUiWestworldLogger
            .requireUniqueMethod("VPN UI Westworld logger anchor Lhjc;->g(III)V")
            .conditionalReturnVoid(WILDLIFE_HOOKS, "telemetryWestworldDisabled")

        wildlifeOneGoogleStreamzCounter
            .requireUniqueMethod("VPN OneGoogle Streamz counter anchor Lidp;->b([Ljava/lang/Object;)V")
            .conditionalReturnVoid(WILDLIFE_HOOKS, "telemetryOneGoogleDisabled")
        wildlifeOneGoogleStreamzLatency
            .requireUniqueMethod("VPN OneGoogle Streamz latency anchor Lidm;->b(D[Ljava/lang/Object;)V")
            .conditionalReturnVoid(WILDLIFE_HOOKS, "telemetryOneGoogleDisabled")
        wildlifeOneGoogleStreamzFlush
            .requireUniqueMethod("VPN OneGoogle Streamz flush anchor Lidv;->b()V")
            .conditionalReturnVoid(WILDLIFE_HOOKS, "telemetryOneGoogleDisabled")

        wildlifeEventLoggerSubmit
            .requireUniqueMethod("VPN Wildlife Clearcut event logger anchor Lehy;->x(Leqf;)V")
            .conditionalReturnVoid(WILDLIFE_HOOKS, "telemetryClearcutDisabled")
        wildlifeOneGoogleClearcutLogger
            .requireUniqueMethod("VPN OneGoogle Clearcut logger anchor Lgjr;->a(Lgjd;)Lfjz;")
            .conditionalReturnObjectNull(WILDLIFE_HOOKS, "telemetryOneGoogleDisabled")

        wildlifeClearcutTransmitter
            .requireUniqueMethod(
                "VPN Primes Clearcut transmitter anchor " +
                    "Lcom/google/android/libraries/performance/primes/transmitter/clearcut/" +
                    "ClearcutMetricSnapshotTransmitter;->a(Landroid/content/Context;Lhtz;)Ljpo;",
            )
            .conditionalReturnHookObject(WILDLIFE_HOOKS, "telemetryPrimesDisabled", "Ljpo;")
        wildlifeClearcutClient
            .requireUniqueMethod("VPN Primes Clearcut client anchor Lhuh;->a()Ljpo;")
            .conditionalReturnHookObject(WILDLIFE_HOOKS, "telemetryPrimesDisabled", "Ljpo;")

        document("AndroidManifest.xml").use(::applyWildlifeTelemetryManifest)
        patchLog("VPN by Google telemetry disabled; Cobalt/Primes/Westworld/OneGoogle Streamz/Clearcut gated")
    }
}

private fun gateVoidClass(
    descriptor: String,
    label: String,
    hook: String,
    predicate: (com.android.tools.smali.dexlib2.iface.Method) -> Boolean,
) {
    val clazz = try {
        mutableClassDefBy(descriptor)
    } catch (throwable: Throwable) {
        throw PatchException("Missing VPN telemetry class: $label ($descriptor)", throwable)
    }
    // Gate every void logger method; these classes hold only telemetry APIs.
    val voidMethods = clazz.methods.filter {
        it.returnType == "V" && it.implementation != null && predicate(it)
    }
    if (voidMethods.isEmpty()) throw PatchException("No telemetry methods found in $label ($descriptor)")
    voidMethods.forEach { method ->
        method.conditionalReturnVoid(WILDLIFE_HOOKS, hook)
    }
}

/** Idempotent manifest cleanup for Primes/HTTP telemetry receivers and metadata. */
internal fun applyWildlifeTelemetryManifest(document: Document) {
    val elements = document.getElementsByTagName("*")
    for (i in 0 until elements.length) {
        val element = elements.item(i) as? Element ?: continue
        if (element.getAttribute("android:name") in TELEMETRY_COMPONENTS) {
            element.setAttribute("android:enabled", "false")
            if (element.getAttribute("android:exported").isNotEmpty()) {
                element.setAttribute("android:exported", "false")
            }
        }
        if (element.getAttribute("android:name") == WILDLIFE_HTTP_TELEMETRY_META_DATA) {
            element.setAttribute("android:value", "false")
        }
    }
}
