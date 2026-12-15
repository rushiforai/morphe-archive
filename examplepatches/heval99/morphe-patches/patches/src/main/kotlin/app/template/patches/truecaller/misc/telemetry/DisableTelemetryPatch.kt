package app.template.patches.truecaller.misc.telemetry

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_TRUECALLER
import app.template.patches.shared.addInstructionChecked
import app.template.patches.shared.addInstructionsChecked
import app.template.patches.truecaller.shared.overrideReadFeatureToggles
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private val CLEVERTAP_PUSH_OVERLOADS = setOf(
    listOf("Ljava/lang/String;"),
    listOf("Ljava/lang/String;", "Ljava/util/Map;"),
)

private fun Instruction.string() = ((this as? ReferenceInstruction)?.reference as? StringReference)?.string

private fun Instruction.call() = (this as? ReferenceInstruction)?.reference as? MethodReference

/** The argument registers of an invoke, in order, or null for other instructions. */
private fun Instruction.arguments(): List<Int>? = when (this) {
    is RegisterRangeInstruction -> (startRegister until startRegister + registerCount).toList()
    is FiveRegisterInstruction -> listOf(registerC, registerD, registerE, registerF, registerG).take(registerCount)
    else -> null
}

/**
 * In every method [fingerprint] matches (outside [skipPrefix]), finds each const-string [key] whose
 * register is next used by a call [isRead] accepts as the key argument at [keyArgument], and
 * overwrites the call's result right after its move-result with [force] (given the result
 * register). Returns how many reads were forced. Straight-line code only: a branch target between
 * the key and the call, or right after the move-result, fails the patch.
 */
private fun BytecodePatchContext.forceReadsOf(
    fingerprint: Fingerprint,
    key: String,
    keyArgument: Int,
    moveResult: Opcode,
    isRead: (MethodReference) -> Boolean,
    skipPrefix: String? = null,
    force: (Int) -> String,
): Int {
    var forced = 0
    for (match in fingerprint.matchAllOrNull().orEmpty()) {
        if (skipPrefix != null && match.classDef.type.startsWith(skipPrefix)) continue
        val method = match.method
        val label = "${match.classDef.type}->${method.name}"
        val insns = method.implementation!!.instructions.toList()
        val reads = insns.indices.filter { insns[it].string() == key }.mapNotNull { constString ->
            val register = (insns[constString] as OneRegisterInstruction).registerA
            // The first instruction after the const-string that uses or replaces the register.
            val use = (constString + 1 until insns.size).firstOrNull { index ->
                insns[index].arguments()?.contains(register) == true ||
                    (insns[index].opcode.setsRegister() && (insns[index] as? OneRegisterInstruction)?.registerA == register)
            } ?: return@mapNotNull null
            val call = insns[use].call()
            if (call == null || !isRead(call) || insns[use].arguments()?.getOrNull(keyArgument) != register) {
                return@mapNotNull null // Not a read of the key (a writer, a key list, ...).
            }
            if ((constString + 1..use).any { insns[it].location.labels.isNotEmpty() }) {
                throw PatchException("Disable telemetry: $label has a branch target between \"$key\" and its read")
            }
            if (insns.getOrNull(use + 1)?.opcode != moveResult) {
                throw PatchException("Disable telemetry: $label does not keep the \"$key\" value")
            }
            use + 1
        }
        // From the last read backwards, so the earlier indices stay valid.
        for (result in reads.sortedDescending()) {
            if (insns.getOrNull(result + 1)?.location?.labels?.isNotEmpty() != false) {
                throw PatchException("Disable telemetry: the \"$key\" read in $label is followed by a branch target")
            }
            method.addInstructionChecked(result + 1, force((insns[result] as OneRegisterInstruction).registerA))
            forced++
        }
    }
    if (forced == 0) throw PatchException("Disable telemetry: no \"$key\" read found")
    return forced
}

@Suppress("unused")
val disableTelemetryPatch = bytecodePatch(
    name = "Disable telemetry",
    description = "Disables analytics, tracking and crash reporting.",
) {
    compatibleWith(COMPATIBILITY_TRUECALLER)

    execute {
        // 1. App start tracker.
        AppStartTrackerEnableTrackingFingerprint.method.returnEarly()

        // Collect first: mutating classes while iterating them is not allowed.
        val cleverTapManagers = mutableListOf<ClassDef>()
        val appsFlyerImplementations = mutableListOf<ClassDef>()
        classDefForEach { classDef ->
            if (CLEVERTAP_MANAGER in classDef.interfaces) cleverTapManagers += classDef
            if (classDef.superclass == APPSFLYER_LIB) appsFlyerImplementations += classDef
        }

        // 2. CleverTap: both event push overloads of every CleverTapManager implementation.
        // Profile updates and push registration are left alone.
        if (cleverTapManagers.isEmpty()) throw PatchException("No $CLEVERTAP_MANAGER implementation found")
        for (classDef in cleverTapManagers) {
            val pushes = mutableClassDefBy(classDef).methods.filter { method ->
                method.name == "push" && method.returnType == "V" && method.implementation != null &&
                    method.parameterTypes.map(CharSequence::toString) in CLEVERTAP_PUSH_OVERLOADS
            }
            if (pushes.size != CLEVERTAP_PUSH_OVERLOADS.size) {
                throw PatchException("${classDef.type} implements ${pushes.size} of the CleverTap push overloads")
            }
            pushes.forEach { it.returnEarly() }
        }

        // 3. AppsFlyer: every concrete start(Context, ...) overload, so the SDK never starts
        // sending. The abstract AppsFlyerLib declarations have no body and are skipped.
        if (appsFlyerImplementations.isEmpty()) throw PatchException("No $APPSFLYER_LIB subclass found")
        for (classDef in appsFlyerImplementations) {
            val starts = mutableClassDefBy(classDef).methods.filter { method ->
                method.name == "start" && method.returnType == "V" && method.implementation != null &&
                    method.parameterTypes.firstOrNull()?.toString() == "Landroid/content/Context;"
            }
            if (starts.none { it.parameterTypes.size == 1 }) {
                throw PatchException("${classDef.type} has no concrete start(Context)")
            }
            starts.forEach { it.returnEarly() }
        }

        // 4. CleverTap's master pref "featureCleverTap" reads as false at every getBoolean read:
        // the SDK init and its second gate skip CleverTap, the CRM push handler drops CleverTap
        // ("wzrk_") pushes, and the CleverTapRefreshWorkAction does nothing. The result register
        // is zeroed right after its move-result. Reads in the QA menu are left alone.
        forceReadsOf(
            CleverTapFeatureReadFingerprint,
            CLEVERTAP_FEATURE_KEY,
            keyArgument = 1, // getBoolean(key, default) on the prefs instance
            moveResult = Opcode.MOVE_RESULT,
            isRead = { it.definingClass == "Landroid/content/SharedPreferences;" && it.name == "getBoolean" },
            skipPrefix = QA_PACKAGE_PREFIX,
        ) { register -> if (register < 16) "const/4 v$register, 0x0" else "const/16 v$register, 0x0" }

        // The Firebase switches below are applied in the bytecode, as the value each reader gets
        // from the manifest, rather than in AndroidManifest.xml, so this patch needs no resource
        // patch: a manifest edit re-encodes the whole resource table, which strips the quotes of
        // five strings and renames two case-clashing string entries in 26.40.5 (AGENTS.md rule 12).
        // Builds without GmsCore support then keep the stock resources.

        // 5. Firebase Analytics: the measurement config reads "firebase_analytics_collection_deactivated"
        // as true, so measurement never starts (no automatic first_open / session_start /
        // screen_view events either), and "google_analytics_adid_collection_enabled" as false.
        // Remote Config and FCM do not depend on Analytics.
        val isConfigRead: (MethodReference) -> Boolean = {
            it.returnType == "Ljava/lang/Boolean;" && it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;")
        }
        // Instance call: the key follows the config object.
        forceReadsOf(AnalyticsDeactivatedReadFingerprint, ANALYTICS_DEACTIVATED_KEY, 1, Opcode.MOVE_RESULT_OBJECT, isConfigRead) {
            "sget-object v$it, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;"
        }
        forceReadsOf(AnalyticsAdidReadFingerprint, ANALYTICS_ADID_KEY, 1, Opcode.MOVE_RESULT_OBJECT, isConfigRead) {
            "sget-object v$it, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;"
        }

        // 6. Crashlytics: the data collection arbiter reports automatic collection as off, the
        // stock manifest's firebase_crashlytics_collection_enabled=true notwithstanding (nothing in
        // the app calls setCrashlyticsCollectionEnabled), so no crash report is sent.
        var collectionGetters = 0
        for (classDef in classDefByStrings(CRASHLYTICS_COLLECTION_KEY)) {
            val arbiter = mutableClassDefBy(classDef)
            val logs = arbiter.methods.any { method ->
                method.implementation?.instructions?.any { it.string() == CRASHLYTICS_ARBITER_LOG } == true
            }
            if (!logs) continue
            arbiter.methods
                .filter { it.returnType == "Z" && it.parameterTypes.isEmpty() && it.implementation != null }
                .forEach {
                    it.returnEarly(false)
                    collectionGetters++
                }
        }
        if (collectionGetters == 0) {
            throw PatchException("Disable telemetry: no Crashlytics data collection arbiter getter found")
        }

        // 7. Firebase Sessions: the local (manifest) override reads as disabled, which wins over
        // the remote session settings, so no session events are sent.
        SessionsEnabledOverrideFingerprint.method.addInstructionsChecked(
            0,
            """
                sget-object p0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;
                return-object p0
            """,
        )

        // 8. First-party reporting toggles (off by default, on when the server says so) now read
        // as off in every toggle resolver, whatever the server says. The patch fails if a key is
        // no longer read through one.
        // - "featureAppsInstalledHeartbeat": the installed-apps report work action (skips).
        // - "featureUploadTelecomOperatorNames": the carrier caller-name and SIM MCC/MNC upload
        //   work action (skips).
        // - "featureAppProcessHeartbeatReporter": the daily app process heartbeat event and its
        //   OkHttp/gRPC interceptors (the event returns early, the interceptors are not added).
        // - "featureCleverTapNotificationsTracking": the push-received event and its CleverTap
        //   listener; showing the push is not affected.
        // 2026-12-14, all off by default or read once by a reporting path only:
        // - "featureTrackWearables_50625" (Firebase): the wearables report returns before it
        //   collects anything.
        // - "trackOtherVerificationApps_62593" (Firebase): the installation details no longer list
        //   the other caller-ID / verification apps installed.
        // - "featureViewImpressionPixels" / "featureFireClickCoordinateEventPixel": the ad view and
        //   click-coordinate tracking pixels are not fired.
        // - "featureDiagnosticContactDataCollection": the details view collects no diagnostic
        //   contact data for its analytics.
        // - "featureBackgroundWorkMetrics" and "featureLogSharedPrefsStats": background work and
        //   SharedPreferences size metrics.
        overrideReadFeatureToggles(
            listOf(
                "featureAppsInstalledHeartbeat",
                "featureUploadTelecomOperatorNames",
                "featureAppProcessHeartbeatReporter",
                "featureCleverTapNotificationsTracking",
                "featureTrackWearables_50625",
                "trackOtherVerificationApps_62593",
                "featureViewImpressionPixels",
                "featureFireClickCoordinateEventPixel",
                "featureDiagnosticContactDataCollection",
                "featureBackgroundWorkMetrics",
                "featureLogSharedPrefsStats",
            ),
            false,
        )

        // 9. First-party analytics: the tracker every app event goes through drops it. Its
        // fire-and-forget track(event) and the dispatch(result) that feeds it return at once, and
        // the suspending track(event) returns Unit without recording. Nothing in the app reads its
        // own events back: the persisted_event table is only read by the uploader, which then
        // finds nothing new to send.
        val trackerClass = AnalyticsTrackerConstructorFingerprint.classDef
        val trackerMethods = trackerClass.methods.filter { it.implementation != null && !AccessFlags.STATIC.isSet(it.accessFlags) }
        val suspendTrack = trackerMethods.singleOrNull { method ->
            val params = method.parameterTypes.map(CharSequence::toString)
            method.returnType == "Ljava/lang/Object;" && params.size == 2 && params[0].startsWith("L") && !params[0].startsWith("Ljava/")
        } ?: throw PatchException("${trackerClass.type} has no single suspending track(event)")
        val eventType = suspendTrack.parameterTypes[0].toString()
        val track = trackerMethods.singleOrNull { method ->
            method.returnType == "V" && method.parameterTypes.map(CharSequence::toString) == listOf(eventType)
        } ?: throw PatchException("${trackerClass.type} has no single track($eventType)V")
        val dispatch = trackerMethods.singleOrNull { method ->
            method.returnType == "V" && method.parameterTypes.size == 1 && method.parameterTypes[0].toString() != eventType &&
                method.implementation!!.instructions.any { instruction ->
                    instruction.call()?.let {
                        it.definingClass == trackerClass.type && it.name == track.name &&
                            it.parameterTypes.map(CharSequence::toString) == listOf(eventType)
                    } == true
                }
        } ?: throw PatchException("${trackerClass.type} has no single dispatch method that calls ${track.name}")
        val unitField = classDefBy(KOTLIN_UNIT).fields.singleOrNull { field ->
            field.type == KOTLIN_UNIT && AccessFlags.STATIC.isSet(field.accessFlags)
        } ?: throw PatchException("$KOTLIN_UNIT has no single static instance field")
        track.returnEarly()
        dispatch.returnEarly()
        // p1 is the event, no longer needed.
        suspendTrack.addInstructionsChecked(
            0,
            """
                sget-object p1, $KOTLIN_UNIT->${unitField.name}:$KOTLIN_UNIT
                return-object p1
            """,
        )
    }
}

private const val KOTLIN_UNIT = "Lkotlin/Unit;"
