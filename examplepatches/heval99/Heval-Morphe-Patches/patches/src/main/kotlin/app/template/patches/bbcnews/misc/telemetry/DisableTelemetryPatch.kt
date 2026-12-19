package app.template.patches.bbcnews.misc.telemetry

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_BBCNEWS
import app.template.patches.shared.addInstructionsChecked
import app.template.patches.shared.misc.telemetry.forceFirebaseManifestSwitches
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

// The React Native bridge modules below keep their class and method names (React Native finds
// @ReactMethod methods by reflection), so they are looked up by name. Left alone on purpose:
// PianoComposer (paywall), FedIdManager (BBC account), Airship (push), the Usercentrics and
// Sourcepoint consent modules, and the React Native Firebase analytics module (its promises keep
// settling; the native SDK drops the data once the switches below are forced).
private const val BRIDGE = "Lcom/facebook/react/bridge/"
private const val PROMISE = "${BRIDGE}Promise;"
private const val CALLBACK = "${BRIDGE}Callback;"
private const val READABLE_MAP = "${BRIDGE}ReadableMap;"
private const val STRING = "Ljava/lang/String;"

private const val ANALYTICS_MANAGER = "Lcom/mobile/analytics/AnalyticsManager;"
private const val CHARTBEAT = "Lcom/mobile/chartbeat/Chartbeat;"
private const val PERMUTIVE_MODULE = "Lcom/mobile/permutive/PermutiveModule;"
private const val PERMUTIVE_SDK = "Lcom/permutive/android/Permutive;"
private const val APPSFLYER_MODULE = "Lcom/appsflyer/reactnative/RNAppsFlyerModule;"
private const val RN_CRASHLYTICS = "Lio/invertase/firebase/crashlytics/ReactNativeFirebaseCrashlyticsModule;"

private fun MutableMethod.parameters() = parameterTypes.map(CharSequence::toString)

private fun MutableMethod.label() = "$definingClass->$name${parameters()}"

/** The one concrete method of [type] named [name] with exactly [parameters]. */
private fun BytecodePatchContext.method(type: String, name: String, parameters: List<String>): MutableMethod =
    mutableClassDefBy(type).methods.singleOrNull {
        it.name == name && it.implementation != null && it.parameters() == parameters
    } ?: throw PatchException("Disable telemetry: expected one concrete $type->$name$parameters")

private fun BytecodePatchContext.returnEarly(type: String, name: String, parameters: List<String>) {
    val method = method(type, name, parameters)
    if (method.returnType != "V") throw PatchException("Disable telemetry: ${method.label()} is not void")
    method.returnEarly()
}

private fun width(type: String) = if (type == "J" || type == "D") 2 else 1

/**
 * Prepends, on an instance method, code that settles parameter [index] (the Promise or Callback)
 * and returns: [value] puts the value into the register it is given, then [settle] calls
 * (target register, value register), then return-void.
 *
 * With two free locals the parameter is copied into v0 with move-object/from16 (so it works
 * whatever its register number) and the value goes into v1. R8 reuses the parameter registers as
 * temporaries in some bridge methods (the AppsFlyer ones have no locals at all); there the
 * parameter register is used directly and the value goes into another one-word parameter
 * register, which is free to overwrite because the method returns right after.
 */
private fun MutableMethod.settleParameter(
    index: Int,
    type: String,
    value: (String) -> String,
    settle: (String, String) -> String,
) {
    if (returnType != "V" || AccessFlags.STATIC.isSet(accessFlags) || parameters().getOrNull(index) != type) {
        throw PatchException("Disable telemetry: ${label()} is not an instance void method with $type at $index")
    }
    val locals = implementation!!.registerCount - 1 - parameters().sumOf { width(it) }
    // p0 is `this`, then each parameter, wide ones taking two registers.
    fun pRegister(i: Int) = 1 + parameters().take(i).sumOf { width(it) }
    val smali = if (locals >= 2) {
        "move-object/from16 v0, p${pRegister(index)}\n${value("v1")}\n${settle("v0", "v1")}"
    } else {
        val scratch = parameters().indices.firstOrNull { it != index && width(parameters()[it]) == 1 }
            ?: throw PatchException("Disable telemetry: ${label()} has no free register for the value")
        val target = "p${pRegister(index)}"
        val valueRegister = "p${pRegister(scratch)}"
        "${value(valueRegister)}\n${settle(target, valueRegister)}"
    }
    addInstructionsChecked(0, "$smali\nreturn-void")
}

/** Resolves the Promise in the last parameter with [value]. */
private fun MutableMethod.resolvePromise(value: (String) -> String) = settleParameter(
    parameters().lastIndex,
    PROMISE,
    value,
) { target, v -> "invoke-interface {$target, $v}, $PROMISE->resolve(Ljava/lang/Object;)V" }

/** Calls the success Callback at [index] with ["Success"], what the module sends on success. */
private fun MutableMethod.invokeSuccessCallback(index: Int) = settleParameter(
    index,
    CALLBACK,
    { v -> "const-string $v, \"Success\"\nfilled-new-array {$v}, [Ljava/lang/Object;\nmove-result-object $v" },
) { target, v -> "invoke-interface {$target, $v}, $CALLBACK->invoke([Ljava/lang/Object;)V" }

private val RESOLVE_SUCCESS: (String) -> String = { v -> "const-string $v, \"Success\"" }
private val RESOLVE_NULL: (String) -> String = { v -> "const/4 $v, 0x0" }
private val RESOLVE_EMPTY_ARRAY: (String) -> String = { v ->
    "invoke-static {}, ${BRIDGE}Arguments;->createArray()${BRIDGE}WritableArray;\nmove-result-object $v"
}

/**
 * BBC News is a React Native app. JS drives the analytics through native bridge modules; each one
 * is cut at the bridge, and every bridge method that takes a Promise or a Callback settles it
 * (resolved the way the module resolves on success) instead of being dropped, so no screen waits
 * on a promise that never settles.
 *
 * 1. AnalyticsManager (BBC Echo / ATI and comScore view events): initialise, initialiseEcho,
 *    trackViewEvent, trackUserAction and setComscoreceUserConsent return at once. Echo is never
 *    created, so its AppsFlyer and comScore delegates never start either; the remaining bridge
 *    methods (addGlobalProperty, setDeviceId, ...) already skip when Echo is null.
 * 2. comScore: the lifecycle callback that calls Analytics.start returns at once, so comScore
 *    never starts and its "started" flag stays false (the consent and auth helpers skip on it).
 * 3. Chartbeat: setupTracker, trackView, userLeftView and stopTracker return at once.
 * 4. Permutive: startSDK returns at once (the module's own "not allowed" state stays), and every
 *    bridge method that reaches the Permutive SDK (it creates the SDK on first use) resolves its
 *    promise at once: getCohorts with an empty array, the trackers and updateIdentity with null.
 * 5. AppsFlyer: startSdk and logAdRevenue return at once; initSdkWithCallBack and logEvent call the
 *    success callback with "Success", initSdkWithPromise and logEventWithPromise resolve "Success".
 * 6. Firebase: Analytics deactivated (and the ad ID off), Crashlytics collection off and Sessions
 *    off, in the bytecode instead of the manifest. Firebase Performance is not bundled.
 * 7. The RN Crashlytics module's sendUnsentReports (the explicit upload path) returns at once.
 */
@Suppress("unused")
val disableTelemetryPatch = bytecodePatch(
    name = "Disable telemetry",
    description = "Turns off analytics, tracking and crash reporting.",
) {
    compatibleWith(COMPATIBILITY_BBCNEWS)

    execute {
        // 1. BBC Echo / ATI and comScore view events.
        returnEarly(ANALYTICS_MANAGER, "initialise", listOf(READABLE_MAP))
        mutableClassDefBy(ANALYTICS_MANAGER).methods.singleOrNull {
            // The middle parameter is Echo's (R8-renamed) user-state type.
            it.name == "initialiseEcho" && it.implementation != null && it.returnType == "V" &&
                it.parameters().size == 3 && it.parameters().first() == "Ljava/util/HashMap;" &&
                it.parameters().last() == READABLE_MAP
        }?.returnEarly() ?: throw PatchException("Disable telemetry: expected one $ANALYTICS_MANAGER->initialiseEcho")
        returnEarly(ANALYTICS_MANAGER, "trackViewEvent", listOf(STRING, READABLE_MAP))
        returnEarly(ANALYTICS_MANAGER, "trackUserAction", listOf(STRING, STRING, READABLE_MAP))
        returnEarly(ANALYTICS_MANAGER, "setComscoreceUserConsent", listOf(STRING))

        // 2. comScore start.
        ComscoreStartFingerprint.method.returnEarly()

        // 3. Chartbeat.
        returnEarly(CHARTBEAT, "setupTracker", listOf("D", STRING))
        returnEarly(CHARTBEAT, "trackView", listOf(READABLE_MAP))
        returnEarly(CHARTBEAT, "userLeftView", listOf(STRING))
        returnEarly(CHARTBEAT, "stopTracker", listOf())

        // 4. Permutive. The SDK accessor (a lazy getter returning Permutive) is found by return type.
        returnEarly(PERMUTIVE_MODULE, "startSDK", listOf())
        val permutive = mutableClassDefBy(PERMUTIVE_MODULE)
        val accessors = permutive.methods.filter {
            it.returnType == PERMUTIVE_SDK && it.parameters().isEmpty() && !AccessFlags.STATIC.isSet(it.accessFlags)
        }.map { it.name }.toSet()
        if (accessors.size != 1) throw PatchException("Disable telemetry: expected one Permutive accessor on $PERMUTIVE_MODULE, found $accessors")
        val sdkUsers = permutive.methods.filter { method ->
            AccessFlags.PUBLIC.isSet(method.accessFlags) && method.implementation?.instructions?.any { insn ->
                val call = (insn as? ReferenceInstruction)?.reference as? MethodReference
                call != null && call.definingClass == PERMUTIVE_MODULE && call.name in accessors &&
                    call.returnType == PERMUTIVE_SDK
            } == true
        }
        val required = setOf("getCohorts", "createPageTracker", "updateIdentity")
        if (!sdkUsers.map { it.name }.containsAll(required)) {
            throw PatchException("Disable telemetry: Permutive SDK users ${sdkUsers.map { it.name }} lack one of $required")
        }
        for (method in sdkUsers) {
            method.resolvePromise(if (method.name == "getCohorts") RESOLVE_EMPTY_ARRAY else RESOLVE_NULL)
        }

        // 5. AppsFlyer (the bridge is the only path to AppsFlyerLib.init and start outside Echo).
        returnEarly(APPSFLYER_MODULE, "startSdk", listOf())
        returnEarly(APPSFLYER_MODULE, "logAdRevenue", listOf(READABLE_MAP))
        method(APPSFLYER_MODULE, "initSdkWithCallBack", listOf(READABLE_MAP, CALLBACK, CALLBACK))
            .invokeSuccessCallback(1)
        method(APPSFLYER_MODULE, "initSdkWithPromise", listOf(READABLE_MAP, PROMISE))
            .resolvePromise(RESOLVE_SUCCESS)
        method(APPSFLYER_MODULE, "logEvent", listOf(STRING, READABLE_MAP, CALLBACK, CALLBACK))
            .invokeSuccessCallback(2)
        method(APPSFLYER_MODULE, "logEventWithPromise", listOf(STRING, READABLE_MAP, PROMISE))
            .resolvePromise(RESOLVE_SUCCESS)

        // 6. Firebase manifest switches in the bytecode.
        forceFirebaseManifestSwitches(
            app = "BBC News",
            analytics = true,
            crashlytics = true,
            sessions = true,
            performance = false,
        )

        // 7. React Native Crashlytics explicit upload (void, no promise).
        returnEarly(RN_CRASHLYTICS, "sendUnsentReports", listOf())
    }
}
