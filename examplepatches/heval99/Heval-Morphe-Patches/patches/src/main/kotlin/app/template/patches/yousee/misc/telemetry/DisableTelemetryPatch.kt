package app.template.patches.yousee.misc.telemetry

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_YOUSEE
import app.template.patches.shared.addInstructionChecked
import app.template.patches.shared.addInstructionsChecked
import app.template.patches.shared.misc.telemetry.forceFirebaseManifestSwitches
import app.template.patches.shared.requireNoBranchTargetAt
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

// Push notifications must keep working, so nothing here touches Firebase Messaging, Firebase
// Installations or the app's notification services.

// The Firebase component that registers Google Analytics. The app's own classes never call an
// analytics API, but the component collects automatically once Firebase initialises.
private const val ANALYTICS_REGISTRAR =
    "Lcom/google/firebase/analytics/connector/internal/AnalyticsConnectorRegistrar;"

/**
 * YouSee Play has no ad SDK. Firebase Analytics, Crashlytics, Performance Monitoring and Sessions
 * are registered as Firebase components and collect automatically; the app also creates a
 * Mixpanel instance (token from its remote config) for usage events and uncaught exceptions, and
 * reports video viewing to Nielsen DCR through its own wrapper around the Nielsen AppSdk.
 * AppsFlyer, Adjust, Branch and Amplitude exist only as strings.
 *
 * The Firebase manifest switches are what stop the SDKs at startup; they are applied in the
 * bytecode, where each SDK reads them, so the resource table is not re-encoded (rule 12). The
 * patch also removes the Google Analytics component from Firebase's component list, so it cannot
 * initialise even if the app starts calling it in a later version. Firebase Messaging and
 * Installations stay untouched, and so does the app's tracker hub: one of its trackers stores the
 * server-side resume points, so only the SDKs behind it are switched off.
 */
@Suppress("unused")
val disableTelemetryPatch = bytecodePatch(
    name = "Disable telemetry",
    description = "Disables analytics and crash reporting.",
) {
    compatibleWith(COMPATIBILITY_YOUSEE)

    execute {
        // 1. Firebase Analytics, Crashlytics, Performance, Sessions and ad-ID collection off, as the
        // manifest switches would set them.
        forceFirebaseManifestSwitches(
            app = "YouSee Play",
            analytics = true,
            crashlytics = true,
            sessions = true,
            performance = true,
        )

        val registrar = mutableClassDefBy(ANALYTICS_REGISTRAR)
        val getComponents = registrar.methods.singleOrNull {
            it.name == "getComponents" && it.parameterTypes.isEmpty() &&
                it.returnType == "Ljava/util/List;" && it.implementation != null
        } ?: throw PatchException("$ANALYTICS_REGISTRAR.getComponents() not found")

        // 2. Registering no components leaves Firebase Analytics uninitialised; everything else
        // (Messaging, Installations) is registered by its own components.
        getComponents.addInstructionsChecked(
            0,
            """
                sget-object v0, Ljava/util/Collections;->EMPTY_LIST:Ljava/util/List;
                return-object v0
            """,
        )

        // 3. Mixpanel: hasOptedOutTracking() answers true. track() (also used by the uncaught
        // exception handler), the people and super-property calls, the session replay receiver and
        // the app's own Mixpanel tracker all check it first and drop the event, which is the SDK's
        // own opted-out path, so nothing is queued or uploaded. It is found as the only no-arg
        // boolean caller of the opt-out flag reader, which keeps the library's log text.
        val optOutReader = MixpanelOptOutReaderFingerprint.method
        val optOutChecks = Fingerprint(
            returnType = "Z",
            parameters = listOf(),
            custom = { method, _ ->
                method.implementation?.instructions?.any { insn ->
                    val call = (insn as? ReferenceInstruction)?.reference as? MethodReference
                    call != null && call.definingClass == optOutReader.definingClass && call.name == optOutReader.name &&
                        call.returnType == "V" && call.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;")
                } == true
            },
        ).matchAllOrNull().orEmpty()
        if (optOutChecks.size != 1) {
            throw PatchException(
                "Mixpanel hasOptedOutTracking: expected one ()Z caller of ${optOutReader.definingClass}->${optOutReader.name}, " +
                    "found ${optOutChecks.map { "${it.method.definingClass}->${it.method.name}" }}",
            )
        }
        optOutChecks.single().method.returnEarly(true)

        // 4. Nielsen DCR: the app's wrapper never builds the Nielsen AppSdk (whose constructor
        // already fetches the Nielsen config), and every wrapper method that would use it
        // (loadMetadata, play, progress, stop, end) returns at once. The constructor returns right
        // after its first field store (the date format the Date overload of loadMetadata still
        // uses), before the AppSdk is built; the AppSdk field stays null and nothing reads it.
        val wrapperCtor = NielsenWrapperConstructorFingerprint.method
        val wrapper = mutableClassDefBy(wrapperCtor.definingClass)
        val sdkReaders = wrapper.methods.filter { method ->
            method.name != "<init>" && method.implementation?.instructions?.any { insn ->
                insn.opcode == Opcode.IGET_OBJECT &&
                    ((insn as ReferenceInstruction).reference as FieldReference).type == NIELSEN_APP_SDK
            } == true
        }
        // 13.13.0: loadMetadata(String overload), play, progress, stop and end.
        if (sdkReaders.size < 5 || sdkReaders.any { it.returnType != "V" || AccessFlags.STATIC.isSet(it.accessFlags) }) {
            throw PatchException(
                "Nielsen wrapper ${wrapper.type}: expected at least five void instance methods using the AppSdk, " +
                    "found ${sdkReaders.map { "${it.name}${it.parameterTypes}${it.returnType}" }}",
            )
        }
        sdkReaders.forEach { it.returnEarly() }

        val ctorInstructions = wrapperCtor.implementation!!.instructions.toList()
        val sdkBuilt = ctorInstructions.indexOfFirst {
            it.opcode == Opcode.NEW_INSTANCE && ((it as ReferenceInstruction).reference as TypeReference).type == NIELSEN_APP_SDK
        }
        val firstStore = ctorInstructions.indexOfFirst { it.opcode == Opcode.IPUT_OBJECT }
        if (sdkBuilt < 0 || firstStore < 0 || firstStore > sdkBuilt) {
            throw PatchException("Nielsen wrapper ${wrapper.type}.<init>: no field store before the AppSdk is built")
        }
        wrapperCtor.requireNoBranchTargetAt(firstStore + 1, "the Nielsen early return")
        wrapperCtor.addInstructionChecked(firstStore + 1, "return-void")
    }
}
