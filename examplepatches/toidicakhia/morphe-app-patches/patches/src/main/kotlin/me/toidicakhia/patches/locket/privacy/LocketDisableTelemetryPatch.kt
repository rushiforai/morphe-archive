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
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21c
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21t
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction35c
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableTypeReference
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
    "firebase_performance_collection_enabled" to "false",
    // Locket 2.2.3 gates its third-party SDKs behind these manifest flags.
    "com.locket.sdk.amplitude" to "false",
    "com.locket.sdk.sentry" to "false",
    "com.locket.sdk.nimbus" to "false",
    "com.locket.sdk.appsflyer" to "false",
    "io.sentry.auto-init" to "false"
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
    DOUBLE_ZERO,
    NULL_OBJECT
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

    // v0 is a local register because parameters occupy the top registers.
    // Methods without locals (parameterCount == registerCount) reuse their
    // last parameter register as the scratch when it is a single-width
    // primitive: on the unblocked path it is overwritten with false (0),
    // which for synthetic default-argument stubs (the only such callers)
    // is equivalent to the flag they passed.
    val scratch = if (implementation.registerCount > parameterCount) {
        0
    } else {
        val lastType = parameters.lastOrNull()?.type
        if (lastType != null && lastType in setOf("I", "Z", "B", "S", "C", "F")) {
            implementation.registerCount - 1
        } else {
            throw PatchException(
                "$definingClass->$name has no local register for the telemetry guard"
            )
        }
    }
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

        BlockedReturn.NULL_OBJECT -> {
            val helper = ImmutableMethodReference(
                TELEMETRY,
                "nullResult",
                emptyList(),
                "Ljava/lang/Object;"
            )
            implementation.addInstruction(
                index++,
                BuilderInstruction35c(Opcode.INVOKE_STATIC, 0, 0, 0, 0, 0, 0, helper)
            )
            implementation.addInstruction(index++, BuilderInstruction11x(Opcode.MOVE_RESULT_OBJECT, scratch))
            // The helper returns Object; cast to the declared return type so
            // the verifier accepts the guarded return.
            implementation.addInstruction(
                index++,
                BuilderInstruction21c(Opcode.CHECK_CAST, scratch, ImmutableTypeReference(returnType))
            )
            implementation.addInstruction(index, BuilderInstruction11x(Opcode.RETURN_OBJECT, scratch))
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

@Suppress("unused")
val locketDisableTelemetryPatch = bytecodePatch(
    name = "Disable all telemetry",
    description = "Disables Firebase Analytics, Crashlytics, Performance, Sentry, AppsFlyer, " +
        "Amplitude and Locket telemetry. The Locket Extra switch can turn Firebase " +
        "telemetry back on; the third-party SDKs stay off while this patch is applied.",
    default = true
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.PRIVACY)
    dependsOn(locketExtraMenuPatch)
    dependsOn(locketTelemetryManifestPatch)
    extendWith("extensions/extension.mpe")

    execute {
        // Initialize the switches and apply the Firebase collection state at
        // process start. The manifest starts the Firebase SDKs disabled; this
        // call turns them back on when the Extra switch enables telemetry.
        LocketMainApplicationOnCreateFingerprint.matchSingle().method.apply {
            addInstruction(0, "invoke-static {p0}, $SETTINGS->init(Landroid/content/Context;)V")
            addInstruction(1, "invoke-static {}, $SETTINGS->markTelemetryPatchApplied()V")
            addInstruction(2, "invoke-static {p0}, $TELEMETRY->apply(Landroid/content/Context;)V")
        }

        // Amplitude events are dropped at the SDK track entry point while
        // telemetry is blocked; initialization itself stays harmless.
        LocketAmplitudeTrackFingerprint.matchSingle().method
            .prependTelemetryGuard(BlockedReturn.VOID)

        // AppsFlyer's native init returns the SDK instance; returning the
        // uninitialized instance keeps every later call standalone-safe.
        LocketAppsFlyerInitFingerprint.matchSingle().method
            .prependTelemetryGuard(BlockedReturn.SELF)

        // Sentry's Android init is skipped entirely while blocked (the
        // manifest also disables its auto-init provider).
        LocketSentryAndroidInitFingerprint.matchSingle().method
            .prependTelemetryGuard(BlockedReturn.NULL_OBJECT)
    }
}
