package app.template.patches.myfitnesspal.misc.telemetry

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_MYFITNESSPAL
import app.template.patches.shared.misc.telemetry.forceFirebaseManifestSwitches
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

// The AppsFlyerLib methods that report to AppsFlyer; every concrete overload is neutered. Deep link
// resolution (subscribeForDeepLink, performOnDeepLinking, init) is left alone; OneLink resolution after
// this patch is not runtime-tested.
private val APPSFLYER_REQUIRED = setOf("start", "logEvent", "setCustomerIdAndLogSession")
private val APPSFLYER_OPTIONAL = setOf("logSession", "logAdRevenue", "updateServerUninstallToken")

// Crashlytics' arbiter getter, found from the registrar lambda that reads the collection flag:
// after the synchronized block opens, the lambda calls the arbiter's isAutomaticDataCollectionEnabled()Z.
private fun BytecodePatchContext.crashlyticsGetter(): MutableMethod {
    val holders = CrashlyticsRegistrarFingerprint.matchAllOrNull().orEmpty()
    if (holders.size != 1) {
        throw PatchException(
            "Disable telemetry: expected one Crashlytics registrar lambda, found ${holders.map { it.method.name }}",
        )
    }
    val insns = holders.single().method.implementation!!.instructions.toList()
    val monitor = insns.indexOfFirst { it.opcode == Opcode.MONITOR_ENTER }
    val call = (if (monitor < 0) emptyList() else insns.drop(monitor + 1).take(4)).firstNotNullOfOrNull { insn ->
        ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.takeIf {
            insn.opcode == Opcode.INVOKE_VIRTUAL && it.returnType == "Z" && it.parameterTypes.isEmpty()
        }
    } ?: throw PatchException("Disable telemetry: the Crashlytics registrar lambda has no ()Z call after monitor-enter")
    val getters = mutableClassDefBy(call.definingClass).methods.filter {
        it.name == call.name && it.returnType == "Z" && it.parameterTypes.isEmpty() &&
            AccessFlags.DECLARED_SYNCHRONIZED.isSet(it.accessFlags) && !AccessFlags.STATIC.isSet(it.accessFlags) &&
            it.implementation != null
    }
    return getters.singleOrNull()
        ?: throw PatchException("Disable telemetry: expected one synchronized Crashlytics getter ${call.definingClass}->${call.name}")
}

@Suppress("unused")
val disableTelemetryPatch = bytecodePatch(
    name = "Disable telemetry",
    description = "Turns off analytics, crash reporting and attribution.",
) {
    compatibleWith(COMPATIBILITY_MYFITNESSPAL)

    execute {
        // 1. Firebase Analytics (and the ad ID), Sessions and Performance read as off, as the manifest
        // switches would set them but in the bytecode (no resource re-encode, rule 12). Crashlytics:
        // the arbiter getter answers false. Remote Config, Installations and Messaging stay untouched.
        forceFirebaseManifestSwitches(
            app = "MyFitnessPal",
            analytics = true,
            crashlytics = true,
            sessions = true,
            performance = true,
            crashlyticsGetter = { crashlyticsGetter() },
        )

        // 2. Amplitude: Amplitude.process(event) returns, so no event, identify or session event
        // enters the pipeline and nothing is queued for upload.
        val amplitude = AmplitudeProcessFingerprint.matchAllOrNull().orEmpty()
        if (amplitude.isEmpty()) throw PatchException("Disable telemetry: Amplitude.process not found")
        amplitude.forEach { it.method.returnEarly() }

        // 3. Facebook SDK: the one app-event funnel returns, so no event (activate, purchase, custom)
        // is queued or sent. Login and SDK initialisation are not touched.
        FacebookLogEventFingerprint.method.returnEarly()

        // 4. AppsFlyer: start, logEvent, the customer-id session and the other reporting calls of the
        // SDK's own AppsFlyerLib implementation return, so no install, session or event is sent.
        val appsFlyer = mutableListOf<MutableMethod>()
        classDefForEach { classDef ->
            if (classDef.superclass != APPSFLYER_LIB) return@classDefForEach
            mutableClassDefBy(classDef).methods
                .filterTo(appsFlyer) {
                    (it.name in APPSFLYER_REQUIRED || it.name in APPSFLYER_OPTIONAL) && it.returnType == "V" &&
                        it.implementation != null && !AccessFlags.STATIC.isSet(it.accessFlags)
                }
        }
        val missing = APPSFLYER_REQUIRED - appsFlyer.map { it.name }.toSet()
        if (missing.isNotEmpty()) throw PatchException("Disable telemetry: no concrete AppsFlyerLib $missing")
        appsFlyer.forEach { it.returnEarly() }
    }
}
