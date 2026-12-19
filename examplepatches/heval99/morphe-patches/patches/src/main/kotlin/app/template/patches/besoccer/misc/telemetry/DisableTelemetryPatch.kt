package app.template.patches.besoccer.misc.telemetry

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_BESOCCER
import app.template.patches.shared.misc.telemetry.forceFirebaseManifestSwitches
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

// Push notifications keep working: Firebase Messaging and AppsFlyer's updateServerUninstallToken
// (called from the FCM onNewToken) are left alone, and so is Facebook Login. The bundled TikTok
// Business SDK is never initialised by the app (no call from outside the SDK, nothing in the
// manifest), so it is not touched.

// The concrete AppsFlyer implementation subclasses the public AppsFlyerLib, which only declares
// abstract methods. These are the entry points that send data (logAdRevenue is what the app's
// ad-revenue reporting calls; sendAdRevenue/sendAdImpression are older names kept for safety).
private const val APPSFLYER_LIB = "Lcom/appsflyer/AppsFlyerLib;"
private val APPSFLYER_METHODS = setOf("start", "logEvent", "logSession", "logAdRevenue", "sendAdRevenue", "sendAdImpression")

private fun BytecodePatchContext.single(fingerprint: Fingerprint, what: String): MutableMethod {
    val matches = fingerprint.matchAllOrNull().orEmpty()
    if (matches.size != 1) {
        throw PatchException("Disable telemetry (BeSoccer): expected one $what, found ${matches.map { "${it.classDef.type}->${it.method.name}" }}")
    }
    return matches.single().method
}

@Suppress("unused")
val disableTelemetryPatch = bytecodePatch(
    name = "Disable telemetry",
    description = "Disables analytics, tracking and crash reporting.",
) {
    compatibleWith(COMPATIBILITY_BESOCCER)

    execute {
        // 1. Firebase manifest switches in the bytecode: Analytics deactivated (ad ID off),
        // Crashlytics collection off, Sessions off and Performance off.
        forceFirebaseManifestSwitches(
            app = "BeSoccer",
            analytics = true,
            crashlytics = true,
            sessions = true,
            performance = true,
            crashlyticsGetter = { single(CrashlyticsDataCollectionFingerprint, "Crashlytics data collection getter") },
        )

        // 2. AppsFlyer: start, every logEvent overload, logSession and the ad-revenue calls return at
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
            throw PatchException("Disable telemetry (BeSoccer): no AppsFlyerLib implementation of start() and logEvent() found")
        }

        // 3. Facebook App Events: the core logEvent returns at once, so no explicit or automatic
        // event is queued or sent.
        single(FacebookLogEventFingerprint, "Facebook App Events logEvent").returnEarly()

        // 4. Facebook UserSettings: automatic event logging (also the install ping) and advertiser
        // ID collection answer false, as the two manifest switches would.
        val autoLog = FacebookAutoLogFingerprint.matchAllOrNull().orEmpty().singleOrNull()
            ?: throw PatchException("Disable telemetry (BeSoccer): expected one Facebook auto-log getter")
        autoLog.method.returnEarly(false)

        // The advertiser ID getter is the static ()Z that reads the field the static initializer
        // fills with the advertiser ID key.
        val settings = mutableClassDefBy(autoLog.classDef.type)
        val clinit = settings.methods.singleOrNull { it.name == "<clinit>" }?.implementation?.instructions?.toList()
            ?: throw PatchException("Disable telemetry (BeSoccer): Facebook UserSettings has no static initializer")
        val keyAt = clinit.indexOfFirst {
            ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == FACEBOOK_ADVERTISER_ID_KEY
        }
        val field = clinit.drop(keyAt + 1).firstOrNull { it.opcode == Opcode.SPUT_OBJECT }
            ?.let { (it as ReferenceInstruction).reference as FieldReference }
            ?.takeIf { keyAt >= 0 && it.definingClass == settings.type }
            ?: throw PatchException("Disable telemetry (BeSoccer): Facebook advertiser ID setting field not found")
        val advertiserId = settings.methods.filter { method ->
            AccessFlags.STATIC.isSet(method.accessFlags) && method.returnType == "Z" && method.parameterTypes.isEmpty() &&
                method.implementation?.instructions?.any { insn ->
                    insn.opcode == Opcode.SGET_OBJECT && ((insn as ReferenceInstruction).reference as FieldReference).let {
                        it.definingClass == field.definingClass && it.name == field.name
                    }
                } == true
        }
        if (advertiserId.size != 1) {
            throw PatchException("Disable telemetry (BeSoccer): expected one Facebook advertiser ID getter, found ${advertiserId.map { it.name }}")
        }
        advertiserId.single().returnEarly(false)
    }
}
