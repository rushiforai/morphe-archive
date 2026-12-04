package me.toidicakhia.patches.locket.privacy

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.matchSingle
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction10x
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11n
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11x
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21t
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction35c
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference
import me.toidicakhia.patches.locket.*
import me.toidicakhia.patches.locket.extra.locketExtraMenuPatch
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY
import me.toidicakhia.patches.util.addMetaData

private const val ANDROID_MANIFEST = "AndroidManifest.xml"
private const val SETTINGS = "Lme/toidicakhia/extension/locket/LocketSettings;"
private const val TELEMETRY = "Lme/toidicakhia/extension/locket/privacy/LocketTelemetry;"

/**
 * Firebase reads these switches before the app can run any code. They default
 * to off; the Extra switch calls the public SDK APIs to turn them back on.
 * Collection deactivation stays false because it is a permanent kill switch
 * that the runtime API cannot undo.
 */
private val TELEMETRY_META_DATA = mapOf(
    "firebase_analytics_collection_enabled" to "false",
    "firebase_analytics_collection_deactivated" to "false",
    "firebase_crashlytics_collection_enabled" to "false",
    "firebase_performance_collection_enabled" to "false"
)

internal val locketTelemetryManifestPatch = resourcePatch {
    execute {
        document(ANDROID_MANIFEST).use { manifest ->
            TELEMETRY_META_DATA.forEach { (name, value) -> manifest.addMetaData(name, value) }
        }
    }
}

private enum class BlockedReturn {
    VOID,
    SELF,
    BOOLEAN_FALSE,
    BOOLEAN_FALSE_PRIMITIVE,
    DOUBLE_ZERO
}

/**
 * Prepends a guard that calls [LocketSettings.isTelemetryBlocked] and leaves
 * the original method body untouched for the unblocked path.
 *
 * @param promiseParameter zero-based index of a React Promise parameter to
 * resolve in the blocked path, or null when no callback is expected.
 * @param promiseHelper static helper that resolves that Promise.
 */
private fun MutableMethod.prependTelemetryGuard(
    blockedReturn: BlockedReturn,
    promiseParameter: Int? = null,
    promiseHelper: String? = null
) {
    val implementation = implementation
        ?: throw PatchException("$definingClass->$name has no mutable implementation")

    val parameterCount = parameters.size + 1
    if (implementation.registerCount <= parameterCount) {
        throw PatchException(
            "$definingClass->$name has no local register for the telemetry guard"
        )
    }

    // v0 is a local register because parameters occupy the top registers.
    val scratch = 0
    val originalStart = implementation.newLabelForIndex(0)
    val isBlocked = ImmutableMethodReference(SETTINGS, "isTelemetryBlocked", emptyList(), "Z")

    implementation.addInstruction(
        0,
        BuilderInstruction35c(Opcode.INVOKE_STATIC, 0, 0, 0, 0, 0, 0, isBlocked)
    )
    implementation.addInstruction(1, BuilderInstruction11x(Opcode.MOVE_RESULT, scratch))
    implementation.addInstruction(2, BuilderInstruction21t(Opcode.IF_EQZ, scratch, originalStart))

    var index = 3
    if (promiseParameter != null && promiseHelper != null) {
        val promiseRegister = implementation.registerCount - parameters.size + promiseParameter
        val helper = ImmutableMethodReference(
            TELEMETRY,
            promiseHelper,
            listOf("Ljava/lang/Object;"),
            "V"
        )
        implementation.addInstruction(
            index++,
            BuilderInstruction35c(
                Opcode.INVOKE_STATIC,
                1,
                promiseRegister,
                0,
                0,
                0,
                0,
                helper
            )
        )
    }

    when (blockedReturn) {
        BlockedReturn.VOID ->
            implementation.addInstruction(index, BuilderInstruction10x(Opcode.RETURN_VOID))

        BlockedReturn.SELF -> {
            val p0 = implementation.registerCount - parameters.size - 1
            implementation.addInstruction(index, BuilderInstruction11x(Opcode.RETURN_OBJECT, p0))
        }

        BlockedReturn.BOOLEAN_FALSE -> {
            val helper = ImmutableMethodReference(
                TELEMETRY,
                "disabledSessionEnabled",
                emptyList(),
                "Ljava/lang/Boolean;"
            )
            implementation.addInstruction(
                index++,
                BuilderInstruction35c(Opcode.INVOKE_STATIC, 0, 0, 0, 0, 0, 0, helper)
            )
            implementation.addInstruction(index++, BuilderInstruction11x(Opcode.MOVE_RESULT_OBJECT, scratch))
            implementation.addInstruction(index, BuilderInstruction11x(Opcode.RETURN_OBJECT, scratch))
        }

        BlockedReturn.BOOLEAN_FALSE_PRIMITIVE -> {
            implementation.addInstruction(
                index++,
                BuilderInstruction11n(Opcode.CONST_4, scratch, 0)
            )
            implementation.addInstruction(index, BuilderInstruction11x(Opcode.RETURN, scratch))
        }

        BlockedReturn.DOUBLE_ZERO -> {
            val helper = ImmutableMethodReference(
                TELEMETRY,
                "disabledSessionSamplingRate",
                emptyList(),
                "Ljava/lang/Double;"
            )
            implementation.addInstruction(
                index++,
                BuilderInstruction35c(Opcode.INVOKE_STATIC, 0, 0, 0, 0, 0, 0, helper)
            )
            implementation.addInstruction(index++, BuilderInstruction11x(Opcode.MOVE_RESULT_OBJECT, scratch))
            implementation.addInstruction(index, BuilderInstruction11x(Opcode.RETURN_OBJECT, scratch))
        }
    }
}

/**
 * Replaces a boolean getter with the current telemetry switch. Used for
 * Crashlytics' data-collection check so both crash uploads and Firebase
 * Sessions' subscriber check follow the Extra switch, not the manifest value
 * that was read at process start.
 */
private fun MutableMethod.returnTelemetryEnabled() {
    val implementation = implementation
        ?: throw PatchException("$definingClass->$name has no mutable implementation")

    val parameterCount = parameters.size + 1
    if (implementation.registerCount <= parameterCount) {
        throw PatchException(
            "$definingClass->$name has no local register for the telemetry guard"
        )
    }

    val enabled = ImmutableMethodReference(TELEMETRY, "isTelemetryEnabled", emptyList(), "Z")
    val scratch = 0
    implementation.addInstruction(
        0,
        BuilderInstruction35c(Opcode.INVOKE_STATIC, 0, 0, 0, 0, 0, 0, enabled)
    )
    implementation.addInstruction(1, BuilderInstruction11x(Opcode.MOVE_RESULT, scratch))
    implementation.addInstruction(2, BuilderInstruction11x(Opcode.RETURN, scratch))
}

@Suppress("unused")
val locketDisableTelemetryPatch = bytecodePatch(
    name = "Disable all telemetry",
    description = "Disables Firebase Analytics, Crashlytics, Performance, Sentry, AppsFlyer, " +
        "Amplitude and Locket telemetry. A Locket Extra switch can turn the SDKs back on.",
    default = true
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.PRIVACY)
    dependsOn(locketExtraMenuPatch)
    dependsOn(locketTelemetryManifestPatch)
    extendWith("extensions/extension.mpe")

    execute {
        // Initialize the switches and apply the Firebase collection state before
        // the React Native bridge starts any telemetry module.
        LocketMainApplicationOnCreateFingerprint.matchSingle().method.apply {
            addInstruction(2, "invoke-static {p0}, $SETTINGS->init(Landroid/content/Context;)V")
            addInstruction(3, "invoke-static {}, $SETTINGS->markTelemetryPatchApplied()V")
            addInstruction(4, "invoke-static {p0}, $TELEMETRY->apply(Landroid/content/Context;)V")
        }

        // Locket's native facade emits widget and notification events to
        // Firebase and Amplitude outside the JavaScript bridge.
        val analyticsMethod = LocketNativeAnalyticsFingerprint.matchSingle().method
        val analyticsClass = mutableClassDefBy(analyticsMethod.definingClass)
        analyticsClass.methods.toList()
            .filter { it.name != "<init>" && it.name != "<clinit>" && it.returnType == "V" }
            .forEach { method -> method.prependTelemetryGuard(BlockedReturn.VOID) }

        // Amplitude is initialized from both JavaScript and the native facade.
        // Returning the uninitialized client keeps every later log call a no-op.
        LocketAmplitudeInitializeFingerprint.matchSingle().method
            .prependTelemetryGuard(BlockedReturn.SELF)

        // AppsFlyer and Sentry start from JavaScript but initialize through
        // native React modules. Blocking those modules also covers their
        // background upload paths without touching the Hermes bundle.
        LocketAppsFlyerInitCallbackFingerprint.matchSingle().method
            .prependTelemetryGuard(BlockedReturn.VOID)
        LocketAppsFlyerInitPromiseFingerprint.matchSingle().method
            .prependTelemetryGuard(
                BlockedReturn.VOID,
                promiseParameter = 1,
                promiseHelper = "blockAppsFlyer"
            )
        LocketSentryInitFingerprint.matchSingle().method
            .prependTelemetryGuard(
                BlockedReturn.VOID,
                promiseParameter = 1,
                promiseHelper = "blockSentry"
            )
        LocketSentryCaptureEnvelopeFingerprint.matchSingle().method
            .prependTelemetryGuard(
                BlockedReturn.VOID,
                promiseParameter = 2,
                promiseHelper = "blockSentry"
            )

        // RNFB's provider runs before FirebaseApp and Firebase Sessions. It
        // initializes the switches first, then blocks Crashlytics auto
        // collection so Sessions sees no subscriber while telemetry is off.
        LocketRNFBCrashlyticsInitFingerprint.matchSingle().method.apply {
            addInstruction(0, "invoke-static {p0}, $TELEMETRY->initProvider(Landroid/content/ContentProvider;)V")
        }
        LocketRNFBCrashlyticsEnabledFingerprint.matchSingle().method
            .prependTelemetryGuard(BlockedReturn.BOOLEAN_FALSE_PRIMITIVE)
        LocketCrashlyticsDataCollectionFingerprint.matchSingle().method
            .returnTelemetryEnabled()

        // Firebase Sessions reads its manifest values before Application.onCreate.
        // Initialize the switch first, then block the session config values.
        LocketSessionConfigFingerprint.matchSingle().method.apply {
            addInstruction(0, "invoke-static {p1}, $SETTINGS->init(Landroid/content/Context;)V")
        }
        LocketSessionEnabledFingerprint.matchSingle().method
            .prependTelemetryGuard(BlockedReturn.BOOLEAN_FALSE)
        LocketSessionSamplingRateFingerprint.matchSingle().method
            .prependTelemetryGuard(BlockedReturn.DOUBLE_ZERO)
    }
}
