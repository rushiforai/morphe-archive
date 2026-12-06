// patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/shared/DexHookEngine.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Register-safe DEX hook helpers & feature ID constants

package io.github.ryuuseiakira.locket.patches.shared

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.util.returnEarly
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

internal const val LOCKET_PATCHES_SETTINGS_CLASS =
    "Lio/github/ryuuseiakira/locket/extension/LocketPatchesSettings;"
internal const val LOCKET_PATCHES_ENTRY_CLASS =
    "Lio/github/ryuuseiakira/locket/extension/LocketPatchesEntry;"
internal const val LOCKET_PATCHES_RUNTIME_CLASS =
    "Lio/github/ryuuseiakira/locket/extension/LocketPatchesRuntime;"
internal const val LOCKET_VIDEO_HELPER_CLASS =
    "Lio/github/ryuuseiakira/locket/extension/LocketVideoHelper;"
internal const val LOCKET_GRID_DRAWABLE_CLASS =
    "Lio/github/ryuuseiakira/locket/extension/LocketGridDrawable;"
internal const val LOCKET_REMOTE_CONFIG_STORE_CLASS =
    "Lio/github/ryuuseiakira/locket/extension/LocketRemoteConfigStore;"
internal const val LOCKET_WIDGET_CONTROLLER_CLASS =
    "Lio/github/ryuuseiakira/locket/extension/LocketWidgetController;"
internal const val LOCKET_BRIDGE_DISPATCHER_CLASS =
    "Lio/github/ryuuseiakira/locket/extension/LocketBridgeDispatcher;"
internal const val LOCKET_NUDGE_SILENCER_CLASS =
    "Lio/github/ryuuseiakira/locket/extension/LocketNudgeSilencer;"
internal const val VOLUME_BUTTON_MODULE_CLASS =
    "Lcom/locket/Locket/Volume/VolumeButtonModule;"
internal const val PREVIEW_VIEW_MANAGER_CLASS =
    "Lcom/margelo/nitro/camera/views/HybridPreviewViewManager;"
internal const val MAIN_ACTIVITY_CLASS =
    "Lcom/locket/Locket/MainActivity;"

private const val REACT_PROMISE_TYPE = "Lcom/facebook/react/bridge/Promise;"

/** Feature IDs matching `LocketPatchFeature.id` in the Java extension (verified 1:1 by `ExtensionSyncTest`). */
internal object PatchFeatureId {
    const val UNLOCK_GOLD = "unlock_gold"
    const val GOLD_RING = "gold_ring"
    const val GOLD_BADGE = "gold_badge"
    const val BACKGROUND_BLUR = "background_blur"
    const val DISABLE_HAPTICS = "disable_haptics"
    const val FAST_CAMERA = "fast_camera"
    const val REMOVE_WATERMARKS = "remove_watermarks"
    const val VIDEO_UPLOAD = "video_upload"
    const val DEFAULT_BACK_CAMERA = "default_back_camera"
    const val HIGH_QUALITY_MEDIA = "high_quality_media"
    const val UNLOCK_OVERLAYS = "unlock_overlays"
    const val SAVE_MOMENTS = "save_moments"
    const val UNLIMITED_CAPTIONS = "unlimited_captions"
    const val UNMIRROR_SELFIE = "unmirror_selfie"
    const val UNLOCK_QR_CODE = "unlock_qr_code"
    const val VIDEO_PASSTHROUGH = "video_passthrough"
    const val SMOOTH_CAMERA_RENDER = "smooth_camera_render"
    const val PREVENT_DOUBLE_SHUTTER = "prevent_double_shutter"
    const val CAMERA_GRID_OVERLAY = "camera_grid_overlay"
    const val ZOOM_TAP_STOPS = "zoom_tap_stops"
    const val VOLUME_ZOOM_AND_TIMER = "volume_zoom_and_timer"
    const val FORCE_SILENT_SHUTTER = "force_silent_shutter"
    const val GHOST_MODE = "ghost_mode"
    const val CHAT_GHOST_MODE = "chat_ghost_mode"
    const val UNSEND_DELETE = "unsend_delete"
    const val ANTI_UNSEND = "anti_unsend"
    const val COPY_TEXT = "copy_text"
    const val FULL_RES_AVATAR_SAVE = "full_res_avatar_save"
    const val UNLOCK_CATCH_UP = "unlock_catch_up"
    const val CUSTOM_QUICK_REACTIONS = "custom_quick_reactions"
    const val ACCOUNT_EXPORT_LINK = "account_export_link"
    const val SCREENSHOT_PRIVACY = "screenshot_privacy"
    const val REMOVE_ADS = "remove_ads"
    const val HIDE_UPSELLS = "hide_upsells"
    const val BYPASS_UPDATES = "bypass_updates"
    const val DISABLE_TRACKING = "disable_tracking"
    const val FIX_HISTORY_REACTIONS = "fix_history_reactions"
    const val EXACT_TIMESTAMPS = "exact_timestamps"
    const val REMOTE_CONFIG_EXPLORER = "remote_config_explorer"
    const val WIDGET_CONTROL = "widget_control"
    const val STREAK_NUDGE_SILENCER = "streak_nudge_silencer"
}

/** Option IDs matching `LocketPatchOption.id` in the Java extension (verified 1:1 by `ExtensionSyncTest`). */
internal object PatchOptionId {
    const val HQ_IMAGE_SIZE_PX = "hq_image_size_px"
    const val HQ_IMAGE_QUALITY_PCT = "hq_image_quality_pct"
    const val HQ_VIDEO_RESOLUTION_PX = "hq_video_resolution_px"
    const val HQ_MAX_RECORDING_SEC = "hq_max_recording_sec"
    const val VIDEO_MAX_SIZE_MIB = "video_max_size_mib"
    const val CAPTIONS_MAX_LINES = "captions_max_lines"
    const val CAPTIONS_MAX_MULTILINE_CHARS = "captions_max_multiline_chars"
    const val CAPTIONS_MAX_SINGLE_LINE_CHARS = "captions_max_single_line_chars"
    const val CAPTIONS_UNCAP_HISTORY = "captions_uncap_history"
    const val QUICK_REACTIONS_EMOJIS = "quick_reactions_emojis"
    const val QUICK_REACTIONS_PIN_ORDER = "quick_reactions_pin_order"
    const val CATCH_UP_ALWAYS_OPEN = "catch_up_always_open"
    const val UNSEND_SKIP_CONFIRMATION = "unsend_skip_confirmation"
    const val GRID_STYLE = "grid_style"
    const val GRID_OPACITY_PCT = "grid_opacity_pct"
    const val GRID_QUICK_TOGGLE = "grid_quick_toggle"
    const val ZOOM_TAP_STOPS_LIST = "zoom_tap_stops_list"
    const val TIMESTAMPS_24_HOUR = "timestamps_24_hour"
    const val TIMESTAMPS_ALWAYS_IN_CHAT = "timestamps_always_in_chat"
    const val WIDGET_REFRESH_MINUTES = "widget_refresh_minutes"
    const val ANTI_UNSEND_MODE = "anti_unsend_mode"
    const val ANTI_UNSEND_RETENTION_HOURS = "anti_unsend_retention_hours"
    const val ANTI_UNSEND_SHOW_BADGE = "anti_unsend_show_badge"
    const val VOLUME_KEY_ACTION = "volume_key_action"
    const val CAMERA_SELF_TIMER_SEC = "camera_self_timer_sec"
    const val TIMER_QUICK_TOGGLE = "timer_quick_toggle"
    const val SILENCE_DAILY_STREAK_REMINDERS = "silence_daily_streak_reminders"
    const val SILENCE_ROLLCALL_PROMPTS = "silence_rollcall_prompts"
    const val HIDE_STREAK_COUNTERS_UI = "hide_streak_counters_ui"
    const val WIDGET_STEALTH_OPEN = "widget_stealth_open"
}

internal val mainApplicationOnCreateFingerprint = Fingerprint(
    definingClass = "Lcom/locket/Locket/MainApplication;",
    name = "onCreate",
    parameters = emptyList(),
    returnType = "V",
)

internal val mainActivityOnResumeFingerprint = Fingerprint(
    definingClass = "Lcom/locket/Locket/MainActivity;",
    name = "onResume",
    parameters = emptyList(),
    returnType = "V",
)

internal val mainActivityOnNewIntentFingerprint = Fingerprint(
    definingClass = "Lcom/locket/Locket/MainActivity;",
    name = "onNewIntent",
    parameters = listOf("Landroid/content/Intent;"),
    returnType = "V",
)

internal val rnfbConfigGetConstantsFingerprint = Fingerprint(
    definingClass = "Lio/invertase/firebase/config/ReactNativeFirebaseConfigModule;",
    name = "getConstants",
    parameters = emptyList(),
    returnType = "Ljava/util/Map;",
)

internal fun MutableMethod.parameterWordCount(): Int {
    val thisSlot = if (AccessFlags.STATIC.isSet(accessFlags)) 0 else 1
    val paramWords = parameterTypes.sumOf { p ->
        val s = p.toString()
        if (s == "J" || s == "D") 2 else 1
    }
    return thisSlot + paramWords
}

internal fun MutableMethod.localRegisterCount(): Int {
    val impl = implementation ?: return 0
    return (impl.registerCount - parameterWordCount()).coerceAtLeast(0)
}

/** Formats a raw Dalvik register index (`0 until registerCount`) into its exact smali name (`vN` or `pN`). */
internal fun MutableMethod.smaliRegisterName(rawReg: Int): String {
    val locals = localRegisterCount()
    return if (rawReg < locals) "v$rawReg" else "p${rawReg - locals}"
}

/**
 * Finds the instruction index immediately after `invoke-super ... -> <superMethodName>`,
 * falling back to `1` if the method body is minimal or already normalized.
 */
internal fun MutableMethod.indexAfterSuperCall(superMethodName: String): Int {
    val superIdx = instructions.indexOfFirst { insn ->
        insn.opcode == Opcode.INVOKE_SUPER &&
            ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.name == superMethodName
    }
    return if (superIdx >= 0) superIdx + 1 else 1.coerceAtMost(instructions.size)
}

/** Registers [featureId] as applied in `MainApplication.onCreate` using the unified `markApplied(String)` hook. */
internal fun markFeatureAppliedInMainApplication(featureId: String) {
    val method = mainApplicationOnCreateFingerprint.method
    if (method.localRegisterCount() < 1) {
        throw PatchException("MainApplication.onCreate has no spare local register for markApplied(\"$featureId\").")
    }
    method.addInstructions(
        method.indexAfterSuperCall("onCreate"),
        """
            const-string v0, "$featureId"
            invoke-static {v0}, $LOCKET_PATCHES_SETTINGS_CLASS->markApplied(Ljava/lang/String;)V
        """.trimIndent(),
    )
}

/**
 * Records a Morphe patch-time option default in `MainApplication.onCreate` via
 * `LocketPatchesSettings.applyPatchDefault("optionId=value")`, reusing `v0`.
 */
internal fun applyPatchDefaultInMainApplication(optionId: String, value: String) {
    val method = mainApplicationOnCreateFingerprint.method
    if (method.localRegisterCount() < 1) {
        throw PatchException("MainApplication.onCreate has no spare local register for applyPatchDefault(\"$optionId\").")
    }
    val escaped = escapeSmaliString("$optionId=$value")
    method.addInstructions(
        method.indexAfterSuperCall("onCreate"),
        """
            const-string v0, "$escaped"
            invoke-static {v0}, $LOCKET_PATCHES_SETTINGS_CLASS->applyPatchDefault(Ljava/lang/String;)V
        """.trimIndent(),
    )
}

private fun escapeSmaliString(raw: String): String = buildString(raw.length + 8) {
    for (ch in raw) {
        when (ch) {
            '\\' -> append("\\\\")
            '"' -> append("\\\"")
            '\n' -> append("\\n")
            '\r' -> append("\\r")
            '\t' -> append("\\t")
            else -> append(ch)
        }
    }
}

/**
 * Guards a void Dalvik method behind `LocketPatchesSettings.isActive(featureId)` when a spare
 * local register `v0` is available, falling back to unconditional early return otherwise.
 */
internal fun MutableMethod.guardVoidEarly(featureId: String) {
    if (localRegisterCount() < 1) {
        returnEarly()
        return
    }
    addInstructions(
        0,
        """
            const-string v0, "$featureId"
            invoke-static {v0}, $LOCKET_PATCHES_SETTINGS_CLASS->isActive(Ljava/lang/String;)Z
            move-result v0
            if-eqz v0, :cond_allow
            return-void
            :cond_allow
        """.trimIndent(),
    )
}

/** Guards a boolean-returning Dalvik method behind `LocketPatchesSettings.isActive(featureId)`. */
internal fun MutableMethod.guardBooleanReturnEarly(featureId: String, returnValue: Boolean) {
    if (localRegisterCount() < 1) {
        returnEarly(returnValue)
        return
    }
    val literal = if (returnValue) "0x1" else "0x0"
    addInstructions(
        0,
        """
            const-string v0, "$featureId"
            invoke-static {v0}, $LOCKET_PATCHES_SETTINGS_CLASS->isActive(Ljava/lang/String;)Z
            move-result v0
            if-eqz v0, :cond_stock
            const/4 v0, $literal
            return v0
            :cond_stock
        """.trimIndent(),
    )
}

/** Guards an array-returning Dalvik method to return a zero-length [arrayType] when [featureId] is active. */
internal fun MutableMethod.guardEmptyArrayReturnEarly(featureId: String, arrayType: String) {
    if (localRegisterCount() < 1) {
        addInstructions(
            0,
            """
                const/4 v0, 0x0
                new-array v0, v0, $arrayType
                return-object v0
            """.trimIndent(),
        )
        return
    }
    addInstructions(
        0,
        """
            const-string v0, "$featureId"
            invoke-static {v0}, $LOCKET_PATCHES_SETTINGS_CLASS->isActive(Ljava/lang/String;)Z
            move-result v0
            if-eqz v0, :cond_stock
            const/4 v0, 0x0
            new-array v0, v0, $arrayType
            return-object v0
            :cond_stock
        """.trimIndent(),
    )
}

/**
 * Guards a React Native native-module method ending in a `Promise` parameter behind
 * `LocketPatchesSettings.isActive(featureId)`, resolving the Promise immediately with
 * [resolvedValue] when active and falling through to stock code when OFF/Paused.
 */
internal fun MutableMethod.guardPromiseBooleanEarly(
    featureId: String,
    resolvedValue: Boolean,
) {
    val impl = implementation
        ?: throw PatchException("Method $definingClass->$name has no implementation.")
    val totalRegs = impl.registerCount
    val inWords = parameterWordCount()
    require(inWords >= 1) { "Method $definingClass->$name has no trailing Promise parameter." }
    val localRegs = (totalRegs - inWords).coerceAtLeast(0)
    val promiseParamIdx = inWords - 1
    val promiseRawReg = totalRegs - 1
    val booleanField = if (resolvedValue) "TRUE" else "FALSE"

    val smali = when {
        localRegs >= 2 -> """
            const-string v0, "$featureId"
            invoke-static {v0}, $LOCKET_PATCHES_SETTINGS_CLASS->isActive(Ljava/lang/String;)Z
            move-result v0
            if-eqz v0, :cond_stock
            move-object/from16 v0, p$promiseParamIdx
            sget-object v1, Ljava/lang/Boolean;->$booleanField:Ljava/lang/Boolean;
            invoke-interface {v0, v1}, $REACT_PROMISE_TYPE->resolve(Ljava/lang/Object;)V
            return-void
            :cond_stock
        """.trimIndent()
        localRegs == 1 && promiseRawReg <= 15 -> """
            const-string v0, "$featureId"
            invoke-static {v0}, $LOCKET_PATCHES_SETTINGS_CLASS->isActive(Ljava/lang/String;)Z
            move-result v0
            if-eqz v0, :cond_stock
            sget-object v0, Ljava/lang/Boolean;->$booleanField:Ljava/lang/Boolean;
            invoke-interface {p$promiseParamIdx, v0}, $REACT_PROMISE_TYPE->resolve(Ljava/lang/Object;)V
            return-void
            :cond_stock
        """.trimIndent()
        promiseRawReg <= 15 -> """
            sget-object p0, Ljava/lang/Boolean;->$booleanField:Ljava/lang/Boolean;
            invoke-interface {p$promiseParamIdx, p0}, $REACT_PROMISE_TYPE->resolve(Ljava/lang/Object;)V
            return-void
        """.trimIndent()
        else -> throw PatchException(
            "Method $definingClass->$name needs >= 2 locals or promiseReg <= 15 " +
                "(totalRegs=$totalRegs, inWords=$inWords).",
        )
    }
    addInstructions(0, smali)
}

/** Guards an object-returning Dalvik method to return `null` when [featureId] is active. */
internal fun MutableMethod.guardNullReturnEarly(featureId: String) {
    if (localRegisterCount() < 1) {
        returnEarly(null)
        return
    }
    addInstructions(
        0,
        """
            const-string v0, "$featureId"
            invoke-static {v0}, $LOCKET_PATCHES_SETTINGS_CLASS->isActive(Ljava/lang/String;)Z
            move-result v0
            if-eqz v0, :cond_stock
            const/4 v0, 0x0
            return-object v0
            :cond_stock
        """.trimIndent(),
    )
}

/**
 * Guards an object-transforming Dalvik method (such as `EventProcessor.process(event, hint)`) to
 * return its first parameter (`p1` on instance methods, `p0` on static methods) untouched when
 * [featureId] is active.
 */
internal fun MutableMethod.guardReturnFirstObjectArgEarly(featureId: String) {
    val argReg = if (AccessFlags.STATIC.isSet(accessFlags)) "p0" else "p1"
    if (localRegisterCount() < 1) {
        addInstructions(0, "return-object $argReg")
        return
    }
    addInstructions(
        0,
        """
            const-string v0, "$featureId"
            invoke-static {v0}, $LOCKET_PATCHES_SETTINGS_CLASS->isActive(Ljava/lang/String;)Z
            move-result v0
            if-eqz v0, :cond_stock
            return-object $argReg
            :cond_stock
        """.trimIndent(),
    )
}

/**
 * Idempotently hooks `HybridPreviewViewManager.createViewInstance(...)View` and
 * `onDropViewInstance(View)V` to attach/detach `LocketGridDrawable` on `PreviewView.getOverlay()`.
 * Safe to invoke from both `cameraGridOverlayPatch` and `volumeZoomAndTimerPatch`.
 */
internal fun ensurePreviewGridDrawableHooked(managerClass: MutableClass) {
    val androidViewType = "Landroid/view/View;"
    val createMethod = managerClass.methods.firstOrNull { method ->
        method.name == "createViewInstance" &&
            method.returnType == androidViewType &&
            method.parameterTypes.size == 1 &&
            method.implementation != null
    } ?: throw PatchException(
        "Could not locate createViewInstance(...)View on $PREVIEW_VIEW_MANAGER_CLASS.",
    )

    val alreadyAttached = createMethod.instructions.any { insn ->
        val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
        ref != null && ref.definingClass == LOCKET_GRID_DRAWABLE_CLASS && ref.name == "attach"
    }
    if (!alreadyAttached) {
        val returnIndices = createMethod.instructions.withIndex()
            .filter { it.value.opcode == Opcode.RETURN_OBJECT }
            .map { it.index }
            .reversed()
        if (returnIndices.isEmpty()) {
            throw PatchException("Expected return-object in $PREVIEW_VIEW_MANAGER_CLASS->createViewInstance.")
        }
        for (retIdx in returnIndices) {
            val reg = (createMethod.instructions[retIdx] as? OneRegisterInstruction)?.registerA
                ?: throw PatchException("Unable to inspect return register in createViewInstance.")
            val regName = createMethod.smaliRegisterName(reg)
            createMethod.addInstructions(
                retIdx,
                "invoke-static {$regName}, $LOCKET_GRID_DRAWABLE_CLASS->attach($androidViewType)V",
            )
        }
    }

    val dropMethod = managerClass.methods.firstOrNull { method ->
        method.name == "onDropViewInstance" &&
            method.returnType == "V" &&
            method.parameterTypes.size == 1 &&
            method.parameterTypes[0].toString() == androidViewType &&
            method.implementation != null
    } ?: throw PatchException(
        "Could not locate onDropViewInstance(View)V on $PREVIEW_VIEW_MANAGER_CLASS.",
    )
    val alreadyDetached = dropMethod.instructions.any { insn ->
        val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
        ref != null && ref.definingClass == LOCKET_GRID_DRAWABLE_CLASS && ref.name == "detach"
    }
    if (!alreadyDetached) {
        dropMethod.addInstructions(
            0,
            "invoke-static {p1}, $LOCKET_GRID_DRAWABLE_CLASS->detach($androidViewType)V",
        )
    }
}

/**
 * Idempotently hooks `MainActivity.dispatchTouchEvent(MotionEvent)Z` so:
 * 1. `LocketBridgeDispatcher.onActivityTouch(Activity, MotionEvent)` passively tracks finger up/move/cancel
 *    for passive avatar `onTouchStart` long-press without ever stealing taps.
 * 2. `LocketGridDrawable.dispatchActivityTouch(Activity, MotionEvent)` intercepts taps/holds on the
 *    viewfinder quick-grid toggle button before `RNGestureHandlerRootView`.
 */
internal fun ensureMainActivityTouchHooked(mainActivity: MutableClass) {
    val motionEventType = "Landroid/view/MotionEvent;"
    val existing = mainActivity.methods.firstOrNull { method ->
        method.name == "dispatchTouchEvent" &&
            method.returnType == "Z" &&
            method.parameterTypes.size == 1 &&
            method.parameterTypes[0].toString() == motionEventType &&
            method.implementation != null
    }
    if (existing != null) {
        val alreadyHooked = existing.instructions.any { insn ->
            val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
            ref != null && ref.definingClass == LOCKET_BRIDGE_DISPATCHER_CLASS && ref.name == "onActivityTouch"
        }
        if (alreadyHooked) return
        if (existing.localRegisterCount() < 1) {
            throw PatchException("$MAIN_ACTIVITY_CLASS->dispatchTouchEvent needs >= 1 local register.")
        }
        existing.addInstructions(
            0,
            """
                invoke-static {p0, p1}, $LOCKET_BRIDGE_DISPATCHER_CLASS->onActivityTouch(Landroid/app/Activity;$motionEventType)V
                invoke-static {p0, p1}, $LOCKET_GRID_DRAWABLE_CLASS->dispatchActivityTouch(Landroid/app/Activity;$motionEventType)Z
                move-result v0
                if-eqz v0, :cond_grid_touch_stock
                const/4 v0, 0x1
                return v0
                :cond_grid_touch_stock
            """.trimIndent(),
        )
        return
    }

    val superClass = mainActivity.superclass ?: "Landroid/app/Activity;"
    val overrideDispatch = ImmutableMethod(
        MAIN_ACTIVITY_CLASS,
        "dispatchTouchEvent",
        listOf(ImmutableMethodParameter(motionEventType, null, null)),
        "Z",
        AccessFlags.PUBLIC.value,
        null,
        null,
        MutableMethodImplementation(3),
    ).toMutable()
    overrideDispatch.addInstructions(
        0,
        """
            invoke-static {p0, p1}, $LOCKET_BRIDGE_DISPATCHER_CLASS->onActivityTouch(Landroid/app/Activity;$motionEventType)V
            invoke-static {p0, p1}, $LOCKET_GRID_DRAWABLE_CLASS->dispatchActivityTouch(Landroid/app/Activity;$motionEventType)Z
            move-result v0
            if-eqz v0, :cond_grid_touch_stock
            const/4 v0, 0x1
            return v0
            :cond_grid_touch_stock
            invoke-super {p0, p1}, $superClass->dispatchTouchEvent($motionEventType)Z
            move-result v0
            return v0
        """.trimIndent(),
    )
    mainActivity.methods.add(overrideDispatch)
}
