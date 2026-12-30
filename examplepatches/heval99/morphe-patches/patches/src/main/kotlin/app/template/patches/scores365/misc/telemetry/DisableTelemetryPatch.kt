package app.template.patches.scores365.misc.telemetry

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_365SCORES
import app.template.patches.shared.misc.telemetry.forceFirebaseManifestSwitches
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

// Push notifications keep working: Firebase Messaging, Installations and Remote Config are left
// alone, and so is AppsFlyer's updateServerUninstallToken. The bundled TikTok Business SDK is never
// initialised by the app, and the "send logs" button (LogBackgroundWorker) is user-triggered, so
// neither is touched.

// The concrete AppsFlyer implementation (AFa1zSDK in 15.0.4) subclasses the public AppsFlyerLib,
// which only declares abstract methods. These are the entry points that send data.
private const val APPSFLYER_LIB = "Lcom/appsflyer/AppsFlyerLib;"
private val APPSFLYER_METHODS = setOf("start", "logEvent", "logSession", "logAdRevenue", "sendAdRevenue", "sendAdImpression")

private fun BytecodePatchContext.single(fingerprint: Fingerprint, what: String): MutableMethod {
    val matches = fingerprint.matchAllOrNull().orEmpty()
    if (matches.size != 1) {
        throw PatchException("Disable telemetry (365Scores): expected one $what, found ${matches.map { "${it.classDef.type}->${it.method.name}" }}")
    }
    return matches.single().method
}

@Suppress("unused")
val disableTelemetryPatch = bytecodePatch(
    name = "Disable telemetry",
    description = "Disables analytics, tracking and crash reports.",
) {
    compatibleWith(COMPATIBILITY_365SCORES)

    execute {
        // Find every site before the first edit.
        val track = AnalyticsTrackFingerprint.method
        val eventType = AnalyticsEventToStringFingerprint.classDef.type
        if (track.parameterTypes.single().toString() != eventType) {
            throw PatchException("Disable telemetry (365Scores): the analytics sink takes ${track.parameterTypes.single()}, not the event class $eventType")
        }
        val logEvent = single(FacebookLogEventFingerprint, "Facebook App Events logEvent")
        val autoLog = FacebookAutoLogFingerprint.matchAllOrNull().orEmpty().singleOrNull()
            ?: throw PatchException("Disable telemetry (365Scores): expected one Facebook auto-log getter")

        // The advertiser ID getter is the ()Z that reads the field the static initializer fills with
        // the advertiser ID key (15.0.4: com.facebook.s0.b reads s0.f).
        val settings = mutableClassDefBy(autoLog.classDef.type)
        val clinit = settings.methods.singleOrNull { it.name == "<clinit>" }?.implementation?.instructions?.toList()
            ?: throw PatchException("Disable telemetry (365Scores): Facebook UserSettings has no static initializer")
        val keyAt = clinit.indexOfFirst {
            ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == FACEBOOK_ADVERTISER_ID_KEY
        }
        val field = clinit.drop(keyAt + 1).firstOrNull { it.opcode == Opcode.SPUT_OBJECT }
            ?.let { (it as ReferenceInstruction).reference as FieldReference }
            ?.takeIf { keyAt >= 0 && it.definingClass == settings.type }
            ?: throw PatchException("Disable telemetry (365Scores): Facebook advertiser ID setting field not found")
        val advertiserId = settings.methods.filter { method ->
            method.returnType == "Z" && method.parameterTypes.isEmpty() &&
                method.implementation?.instructions?.any { insn ->
                    insn.opcode == Opcode.SGET_OBJECT && ((insn as ReferenceInstruction).reference as FieldReference).let {
                        it.definingClass == field.definingClass && it.name == field.name
                    }
                } == true
        }
        if (advertiserId.size != 1) {
            throw PatchException("Disable telemetry (365Scores): expected one Facebook advertiser ID getter, found ${advertiserId.map { it.name }}")
        }

        // 1. 365Scores' own analytics: the facade's single sink returns at once, so no event reaches
        // the executor, the Firehose recorders or the debug log. The track overloads still run their
        // own code; the subscribers of the sink are only the Firehose recorders.
        track.returnEarly()

        // 2. Firebase manifest switches in the bytecode: Analytics deactivated (ad ID off),
        // Crashlytics collection off, Sessions off and Performance off.
        forceFirebaseManifestSwitches(
            app = "365Scores",
            analytics = true,
            crashlytics = true,
            sessions = true,
            performance = true,
            crashlyticsGetter = { single(CrashlyticsDataCollectionFingerprint, "Crashlytics data collection getter") },
        )

        // 3. AppsFlyer: start, every logEvent overload, logSession and the ad-revenue calls return at
        // once on every concrete implementation.
        var appsFlyerStart = 0
        var appsFlyerLogEvent = 0
        classDefForEach { classDef ->
            if (classDef.superclass != APPSFLYER_LIB) return@classDefForEach
            mutableClassDefBy(classDef).methods
                .filter { it.name in APPSFLYER_METHODS && it.returnType == "V" && it.implementation != null }
                .forEach {
                    if (it.name == "start") appsFlyerStart++
                    if (it.name == "logEvent") appsFlyerLogEvent++
                    it.returnEarly()
                }
        }
        if (appsFlyerStart == 0 || appsFlyerLogEvent == 0) {
            throw PatchException("Disable telemetry (365Scores): no AppsFlyerLib implementation of start() and logEvent() found")
        }

        // 4. Facebook App Events: the core logEvent returns at once, so no explicit or automatic
        // event is queued or sent.
        logEvent.returnEarly()

        // 5. Facebook UserSettings: automatic event logging (also the install ping) and advertiser
        // ID collection answer false, as the two manifest switches would.
        autoLog.method.returnEarly(false)
        advertiserId.single().returnEarly(false)
    }
}
