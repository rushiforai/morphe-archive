package app.crimera.patches.newx.misc.privacy

import app.crimera.bytecode.RegisterLimit
import app.crimera.bytecode.Target
import app.crimera.bytecode.insertHook
import app.crimera.bytecode.methodReference
import app.crimera.patches.common.requireExactlyOne
import app.crimera.patches.common.scopedMatchAll
import app.crimera.patches.newx.misc.extension.newXExtensionPatch
import app.crimera.patches.newx.misc.featureflags.featureFlagPatch
import app.crimera.patches.newx.misc.featureflags.setNewXFeatureFlagsWhenEnabled
import app.crimera.patches.newx.settings.Categories
import app.crimera.patches.newx.settings.newXSettings
import app.crimera.patches.newx.utils.Constants.COMPATIBILITY_NEW_X
import app.crimera.patches.newx.utils.Constants.EXTENSION_PACKAGE
import app.crimera.patches.newx.utils.unsupportedOnMount
import app.crimera.patches.settings.settingStrings
import app.crimera.patches.settings.toggle
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val BLOCK_TELEMETRY_SETTING = "newx.advanced.block_telemetry"
private const val HIDE_PERMISSION_NAGS_SETTING = "newx.advanced.hide_permission_nags"
private const val EXPOSE_DM_READ_RECEIPTS_SETTING = "newx.advanced.expose_dm_read_receipts"

private const val OBJECT_DESCRIPTOR = "Ljava/lang/Object;"
private const val CONTINUATION_DESCRIPTOR = "Lkotlin/coroutines/Continuation;"
private const val COROUTINE_WORKER_DESCRIPTOR = "Landroidx/work/CoroutineWorker;"
private const val SCRIBING_SCOPE = "Lcom/x/scribing/"
private const val WORKMANAGER_SCOPE = "Landroidx/work/"
private const val PERIODIC_FLUSH_LOG_PREFIX = "Starting periodic flush jobs: memoryToDb="
private const val SCRIBES_TELEMETRY_BLOCKER_DESCRIPTOR =
    "$EXTENSION_PACKAGE/misc/ScribesTelemetryBlocker;"
private const val SHOULD_BLOCK_TELEMETRY_DESCRIPTOR =
    "$SCRIBES_TELEMETRY_BLOCKER_DESCRIPTOR->shouldBlockTelemetry()Z"

private val NON_SUCCESS_WORK_RESULT_NAMES = setOf("retry", "failure")

private object ScribesWorkerDoWorkFingerprint : Fingerprint(
    definingClass = SCRIBING_SCOPE,
    name = "doWork",
    returnType = OBJECT_DESCRIPTOR,
    parameters = listOf(CONTINUATION_DESCRIPTOR),
    custom = { method, classDef ->
        !AccessFlags.STATIC.isSet(method.accessFlags) &&
            classDef.superclass == COROUTINE_WORKER_DESCRIPTOR &&
            (classDef.type.endsWith("/ScribesWorker;") ||
                method.implementation?.instructions?.any { insn ->
                    (insn.opcode == Opcode.CONST_STRING || insn.opcode == Opcode.CONST_STRING_JUMBO) &&
                        insn.getReference<StringReference>()?.string?.contains("ScribesWorker") == true
                } == true)
    },
)

private object ScribesPeriodicFlushStarterFingerprint : Fingerprint(
    definingClass = SCRIBING_SCOPE,
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(string(PERIODIC_FLUSH_LOG_PREFIX)),
)

private val TELEMETRY_FLAGS =
    listOf(
        "legacy_deciders_scribe_linger",
        "android_scribe_linger_fair_view_time_enabled",
        "android_scribe_immersive_source_tweet_linger_enabled",
        "xlite_immersive_session_logging_enabled",
        "xlite_immersive_session_logging_v2_enabled",
        "xlite_immersive_send_ranking_signals_enabled",
        "x_android_infra_process_exit_telemetry_enabled",
        "x_lite_infra_session_energy_telemetry_enabled",
        "x_lite_infra_image_cache_telemetry_enabled",
        "x_lite_infra_timeline_pagination_telemetry_enabled",
        "android_scribe_device_status_audio_info_enabled",
        "android_scribe_device_status_low_power_mode_enabled",
    )

private val PERMISSION_NAG_FLAGS =
    listOf(
        "x_lite_notifications_permission_banner_enabled",
        "x_lite_notifications_permission_prompt_enabled",
        "x_lite_notifications_permission_immersive_page_enabled",
        "x_lite_notifications_post_send_permission_prompt_enabled",
        "x_lite_notifications_dm_thread_permission_bar_enabled",
        "android_share_out_return_push_enabled",
        "android_composer_return_push_enabled",
    )

private val NATIVE_PRIVACY_TOGGLE_FLAGS =
    listOf(
        "xchat_read_receipts_setting_enabled",
        "settings_hide_precise_location_enabled",
    )

@Suppress("unused")
val newXBlockTelemetryPatch =
    patch(
        name = "NewX: Privacy & telemetry controls",
        description = "Adds toggles to disable client telemetry/linger logging and scribe uploads, suppress notification permission nags, and expose native DM read-receipt and precise-location privacy settings.",
    ) {
        unsupportedOnMount()
        compatibleWith(COMPATIBILITY_NEW_X)
        category("NewX patches")
        dependsOn(newXExtensionPatch, featureFlagPatch)

        newXSettings {
            category(Categories.ADVANCED) {
                toggle(
                    id = BLOCK_TELEMETRY_SETTING,
                    strings = settingStrings("piko_newx_block_telemetry"),
                    order = 260,
                    defaultValue = false,
                    rebootApp = true,
                )
                toggle(
                    id = HIDE_PERMISSION_NAGS_SETTING,
                    strings = settingStrings("piko_newx_hide_permission_nags"),
                    order = 270,
                    defaultValue = false,
                    rebootApp = true,
                )
                toggle(
                    id = EXPOSE_DM_READ_RECEIPTS_SETTING,
                    strings = settingStrings("piko_newx_expose_dm_read_receipts"),
                    order = 280,
                    defaultValue = false,
                    rebootApp = true,
                )
            }
        }

        execute {
            setNewXFeatureFlagsWhenEnabled(
                flagNames = TELEMETRY_FLAGS,
                settingId = BLOCK_TELEMETRY_SETTING,
                valueWhenEnabled = false,
            )
            setNewXFeatureFlagsWhenEnabled(
                flagNames = PERMISSION_NAG_FLAGS,
                settingId = HIDE_PERMISSION_NAGS_SETTING,
                valueWhenEnabled = false,
            )
            setNewXFeatureFlagsWhenEnabled(
                flagNames = NATIVE_PRIVACY_TOGGLE_FLAGS,
                settingId = EXPOSE_DM_READ_RECEIPTS_SETTING,
                valueWhenEnabled = true,
            )

            patchScribesTelemetryBlocker()
        }
    }

private fun patchScribesTelemetryBlocker() {
    val doWorkMatch =
        requireExactlyOne(
            "NewX ScribesWorker.doWork",
            ScribesWorkerDoWorkFingerprint.scopedMatchAll(),
        )
    val doWorkMethod = doWorkMatch.method
    val resultSuccessMethod = resolveWorkResultSuccessMethod(doWorkMethod)
    injectScribesWorkerBlockHook(doWorkMethod, resultSuccessMethod)

    val periodicFlushMatch =
        requireExactlyOne(
            "NewX periodic scribe flush starter",
            ScribesPeriodicFlushStarterFingerprint.scopedMatchAll(),
        )
    injectPeriodicFlushBlockHook(periodicFlushMatch.method)
}

/**
 * Resolves WorkManager's zero-arg static `ListenableWorker.Result.success()` factory directly from
 * `ScribesWorker.doWork`'s happy-path return (`invoke-static -> move-result-object -> return-object`).
 */
internal fun resolveWorkResultSuccessMethod(doWorkMethod: Method): MethodReference {
    val code =
        doWorkMethod.implementation?.instructions?.toList()
            ?: throw PatchException("NewX ScribesWorker.doWork has no implementation: $doWorkMethod")
    val candidates = mutableListOf<MethodReference>()
    for (index in 0..(code.size - 3)) {
        val invoke = code[index]
        if (invoke.opcode != Opcode.INVOKE_STATIC && invoke.opcode != Opcode.INVOKE_STATIC_RANGE) {
            continue
        }
        val ref = invoke.getReference<MethodReference>() ?: continue
        if (!ref.definingClass.startsWith(WORKMANAGER_SCOPE) ||
            ref.parameterTypes.isNotEmpty() ||
            !ref.returnType.startsWith(WORKMANAGER_SCOPE) ||
            ref.name in NON_SUCCESS_WORK_RESULT_NAMES
        ) {
            continue
        }
        val moveResult = code[index + 1] as? OneRegisterInstruction ?: continue
        val returnInsn = code[index + 2] as? OneRegisterInstruction ?: continue
        if (moveResult.opcode == Opcode.MOVE_RESULT_OBJECT &&
            returnInsn.opcode == Opcode.RETURN_OBJECT &&
            moveResult.registerA == returnInsn.registerA
        ) {
            candidates += ref
        }
    }
    return requireExactlyOne(
        "NewX WorkManager Result.success() call in $doWorkMethod",
        candidates.distinctBy(MethodReference::toString),
    ) { it.toString() }
}

/**
 * Short-circuits `ScribesWorker.doWork` with `Result.success()` when telemetry blocking is enabled
 * so WorkManager does not read the scribe DB, perform network uploads, or spin-retry the job.
 */
internal fun injectScribesWorkerBlockHook(
    doWorkMethod: MutableMethod,
    resultSuccessMethod: MethodReference,
) {
    doWorkMethod.insertHook(
        index = 0,
        relocateBranchTargets = false,
    ) {
        val scratch = scratchRegister(RegisterLimit.FOUR_BIT)
        invokeStatic(methodReference(SHOULD_BLOCK_TELEMETRY_DESCRIPTOR))
        moveResult(scratch, "Z")
        ifEqz(scratch, Target.Original)
        invokeStatic(resultSuccessMethod)
        moveResult(scratch, resultSuccessMethod.returnType)
        returnObject(scratch)
    }
}

/**
 * Prevents the periodic scribe flush coroutines from starting when telemetry blocking is enabled.
 */
internal fun injectPeriodicFlushBlockHook(flushStarterMethod: MutableMethod) {
    flushStarterMethod.insertHook(
        index = 0,
        relocateBranchTargets = false,
    ) {
        val scratch = scratchRegister(RegisterLimit.BYTE)
        invokeStatic(methodReference(SHOULD_BLOCK_TELEMETRY_DESCRIPTOR))
        moveResult(scratch, "Z")
        ifEqz(scratch, Target.Original)
        returnVoid()
    }
}
