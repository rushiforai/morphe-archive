/*
 * Copyright (C) 2026 piko <https://github.com/crimera/piko>
 *
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */

package app.crimera.patches.newx.misc.videoplayer

import app.crimera.bytecode.Block
import app.crimera.bytecode.RegisterLimit
import app.crimera.bytecode.Target
import app.crimera.bytecode.insertHook
import app.crimera.bytecode.methodReference
import app.crimera.patches.common.requireExactlyOne
import app.crimera.patches.common.scopedMatchAllOrNull
import app.crimera.patches.newx.misc.extension.newXExtensionPatch
import app.crimera.patches.newx.misc.featureflags.featureFlagPatch
import app.crimera.patches.newx.misc.inlineactions.argumentRegister
import app.crimera.patches.newx.misc.inlineactions.switchEntries
import app.crimera.patches.newx.settings.Categories
import app.crimera.patches.newx.settings.newXSettings
import app.crimera.patches.newx.settings.newXSettingsPatch
import app.crimera.patches.newx.utils.Constants.COMPATIBILITY_NEW_X
import app.crimera.patches.newx.utils.Constants.EXTENSION_PACKAGE
import app.crimera.patches.newx.utils.Constants.FEATURE_SWITCH_STORE_DESCRIPTOR
import app.crimera.patches.newx.utils.unsupportedOnMount
import app.crimera.patches.settings.choice
import app.crimera.patches.settings.settingStrings
import app.crimera.patches.settings.singleChoice
import app.crimera.patches.settings.toggle
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.p0Register
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.registersUsed
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val PERSISTENT_SETTINGS_SCOPE = "Lcom/x/media/playback/settings/persistent/"
private const val MEDIA_PLAYBACK_SCOPE = "Lcom/x/media/playback/"
private const val MEDIA_PLAYBACK_PIP_SCOPE = "Lcom/x/media/playback/pip/"
private const val VIDEO_TAB_SCOPE = "Lcom/x/video/tab/"
private const val NEWX_ROOT_SCOPE = "Lcom/x/"
private const val STRING_DESCRIPTOR = "Ljava/lang/String;"
private const val OBJECT_DESCRIPTOR = "Ljava/lang/Object;"
private const val ENUM_DESCRIPTOR = "Ljava/lang/Enum;"
private const val FLOAT_DESCRIPTOR = "Ljava/lang/Float;"
private const val BOOLEAN_DESCRIPTOR = "Ljava/lang/Boolean;"
private const val KOTLIN_UNIT_DESCRIPTOR = "Lkotlin/Unit;"
private const val SUSPEND_LAMBDA_DESCRIPTOR = "Lkotlin/coroutines/jvm/internal/SuspendLambda;"
private const val CONTINUATION_DESCRIPTOR = "Lkotlin/coroutines/Continuation;"
private const val DURATION_KT_DESCRIPTOR = "Lkotlin/time/DurationKt;"
private const val DURATION_UNIT_DESCRIPTOR = "Lkotlin/time/DurationUnit;"
private const val COROUTINES_SCOPE = "Lkotlinx/coroutines/"
private const val COMPOSE_ANIMATION_CORE_SCOPE = "Landroidx/compose/animation/core/"
private const val COMPOSE_RUNTIME_SCOPE = "Landroidx/compose/runtime/"
private const val ACTIVITY_DESCRIPTOR = "Landroid/app/Activity;"
private const val BUILD_VERSION_DESCRIPTOR = "Landroid/os/Build\$VERSION;"
private const val PIP_PARAMS_DESCRIPTOR = "Landroid/app/PictureInPictureParams;"
private const val PIP_PARAMS_BUILDER_DESCRIPTOR = "Landroid/app/PictureInPictureParams\$Builder;"
private const val QUALITY_PREF_KEY = "persistent_video_settings_quality"
private const val SPEED_PREF_KEY = "persistent_video_settings_playback_speed"
private const val VIDEO_DOUBLE_TAP_LIKED_STRING = "VideoDoubleTapLiked"
private const val DOUBLE_TAP_LIKE_FLIGHT_PREFIX = "DoubleTapLikeFlight(id="
private const val PIP_CONTROLLER_TAG = "com.x.media.playback.pip.DefaultPipModeController"
private const val PIP_ACTION_PREFIX = "com.x.media.playback.pip.ACTION."
private const val PIP_MODE_PARAMS_TO_STRING_PREFIX = "PipModeParams(actions="
private const val ABORT_AUTO_HIDE_LABEL = "piko_overlay_auto_hide_abort"

private val STATIC_INVOKES = setOf(Opcode.INVOKE_STATIC, Opcode.INVOKE_STATIC_RANGE)
private val VIRTUAL_INVOKES = setOf(Opcode.INVOKE_VIRTUAL, Opcode.INVOKE_VIRTUAL_RANGE)
private val INTERFACE_OR_VIRTUAL_INVOKES =
    setOf(
        Opcode.INVOKE_INTERFACE,
        Opcode.INVOKE_INTERFACE_RANGE,
        Opcode.INVOKE_VIRTUAL,
        Opcode.INVOKE_VIRTUAL_RANGE,
    )
private val OBJECT_MOVE_OPCODES =
    setOf(Opcode.MOVE_OBJECT, Opcode.MOVE_OBJECT_FROM16, Opcode.MOVE_OBJECT_16)
private val TERMINATOR_OPCODES =
    setOf(
        Opcode.RETURN_VOID,
        Opcode.RETURN,
        Opcode.RETURN_WIDE,
        Opcode.RETURN_OBJECT,
        Opcode.THROW,
    )
private val PURE_ARM_ENTRY_OPCODES =
    setOf(
        Opcode.CHECK_CAST,
        Opcode.MOVE,
        Opcode.MOVE_FROM16,
        Opcode.MOVE_16,
        Opcode.MOVE_OBJECT,
        Opcode.MOVE_OBJECT_FROM16,
        Opcode.MOVE_OBJECT_16,
        Opcode.IGET,
        Opcode.IGET_OBJECT,
        Opcode.IGET_BOOLEAN,
        Opcode.IGET_BYTE,
        Opcode.IGET_WIDE,
        Opcode.CONST_4,
        Opcode.CONST_16,
        Opcode.CONST,
        Opcode.SGET_OBJECT,
    )

private const val VIDEO_PLAYER_SETTINGS_DESCRIPTOR =
    "$EXTENSION_PACKAGE/misc/VideoPlayerSettings;"
private const val RESOLVE_DEFAULT_QUALITY_METHOD =
    "$VIDEO_PLAYER_SETTINGS_DESCRIPTOR->resolveDefaultQualityHeight(I)I"
private const val RESOLVE_DEFAULT_SPEED_METHOD =
    "$VIDEO_PLAYER_SETTINGS_DESCRIPTOR->resolveDefaultSpeed($OBJECT_DESCRIPTOR)$OBJECT_DESCRIPTOR"
private const val RESOLVE_BOOLEAN_FLAG_METHOD =
    "$VIDEO_PLAYER_SETTINGS_DESCRIPTOR->resolveBooleanFlag(${STRING_DESCRIPTOR}Z)Z"
private const val RESOLVE_STRING_FLAG_METHOD =
    "$VIDEO_PLAYER_SETTINGS_DESCRIPTOR->resolveStringFlag($STRING_DESCRIPTOR$STRING_DESCRIPTOR)$STRING_DESCRIPTOR"
private const val RESOLVE_OVERLAY_AUTO_HIDE_OVERRIDE_METHOD =
    "$VIDEO_PLAYER_SETTINGS_DESCRIPTOR->resolveOverlayAutoHideOverrideSeconds(I)I"
private const val IS_DISABLE_DOUBLE_TAP_LIKE_ENABLED_METHOD =
    "$VIDEO_PLAYER_SETTINGS_DESCRIPTOR->isDisableDoubleTapLikeEnabled()Z"
private const val SHOULD_ALLOW_DOUBLE_TAP_LIKE_METHOD =
    "$VIDEO_PLAYER_SETTINGS_DESCRIPTOR->shouldAllowDoubleTapLike(Z)Z"
private const val RESOLVE_AUTO_ENTER_PIP_METHOD =
    "$VIDEO_PLAYER_SETTINGS_DESCRIPTOR->resolveAutoEnterPip(Z$OBJECT_DESCRIPTOR)Z"
private const val RESOLVE_PIP_USER_LEAVE_SDK_INT_METHOD =
    "$VIDEO_PLAYER_SETTINGS_DESCRIPTOR->resolvePipUserLeaveSdkInt(I)I"

private fun toStringFingerprint(scope: String, prefix: String): Fingerprint =
    Fingerprint(
        definingClass = scope,
        name = "toString",
        returnType = STRING_DESCRIPTOR,
        parameters = emptyList(),
        filters = listOf(string(prefix)),
    )

private fun featureSwitchAccessorFingerprint(
    methodName: String,
    valueType: String,
): Fingerprint =
    Fingerprint(
        definingClass = "Lcom/x/featureswitches/",
        returnType = valueType,
        parameters = listOf(STRING_DESCRIPTOR, valueType),
        filters =
            listOf(
                methodCall(
                    opcode = Opcode.INVOKE_STATIC,
                    definingClass = FEATURE_SWITCH_STORE_DESCRIPTOR,
                    name = methodName,
                    parameters = listOf(STRING_DESCRIPTOR, valueType),
                    returnType = valueType,
                ),
            ),
    )

private object PersistentVideoSettingsInitFingerprint : Fingerprint(
    definingClass = PERSISTENT_SETTINGS_SCOPE,
    name = "<init>",
    returnType = "V",
    filters =
        listOf(
            string(SPEED_PREF_KEY),
            string(QUALITY_PREF_KEY),
        ),
)

private object OverlayAlphaAutoHideTimerFingerprint : Fingerprint(
    definingClass = MEDIA_PLAYBACK_SCOPE,
    name = "invokeSuspend",
    returnType = OBJECT_DESCRIPTOR,
    parameters = listOf(OBJECT_DESCRIPTOR),
    custom = custom@{ method, classDef ->
        if (classDef.superclass != SUSPEND_LAMBDA_DESCRIPTOR) return@custom false
        if (classDef.fields.none { it.type.startsWith(COMPOSE_ANIMATION_CORE_SCOPE) }) {
            return@custom false
        }
        if (!hasSecondsDurationDelay(method)) return@custom false
        val instructions = method.implementation?.instructions ?: return@custom false
        instructions.any { instruction ->
            instruction.opcode == Opcode.NEW_INSTANCE &&
                instruction.getReference<TypeReference>()?.type == FLOAT_DESCRIPTOR
        }
    },
)

private object OverlayVisibilityAutoHideTimerFingerprint : Fingerprint(
    definingClass = MEDIA_PLAYBACK_SCOPE,
    name = "invokeSuspend",
    returnType = OBJECT_DESCRIPTOR,
    parameters = listOf(OBJECT_DESCRIPTOR),
    custom = custom@{ method, classDef ->
        if (classDef.superclass != SUSPEND_LAMBDA_DESCRIPTOR) return@custom false
        if (!hasSecondsDurationDelay(method)) return@custom false
        val instructions = method.implementation?.instructions?.toList() ?: return@custom false
        val hasBooleanFalse =
            instructions.any { instruction ->
                instruction.opcode == Opcode.SGET_OBJECT &&
                    instruction.getReference<FieldReference>()?.let { field ->
                        field.definingClass == BOOLEAN_DESCRIPTOR &&
                            field.name == "FALSE" &&
                            field.type == BOOLEAN_DESCRIPTOR
                    } == true
            }
        val hasComposeSetValue =
            instructions.any { instruction ->
                instruction.opcode in INTERFACE_OR_VIRTUAL_INVOKES &&
                    instruction.getReference<MethodReference>()?.let { ref ->
                        ref.definingClass.startsWith(COMPOSE_RUNTIME_SCOPE) &&
                            ref.name == "setValue" &&
                            ref.returnType == "V" &&
                            ref.parameterTypes.map(CharSequence::toString) == listOf(OBJECT_DESCRIPTOR)
                    } == true
            }
        hasBooleanFalse && hasComposeSetValue
    },
)

private val VideoDoubleTapLikedToStringFingerprint =
    toStringFingerprint(VIDEO_TAB_SCOPE, VIDEO_DOUBLE_TAP_LIKED_STRING)

private val DoubleTapLikeFlightToStringFingerprint =
    toStringFingerprint(VIDEO_TAB_SCOPE, DOUBLE_TAP_LIKE_FLIGHT_PREFIX)

private object DefaultPipModeControllerInitFingerprint : Fingerprint(
    definingClass = MEDIA_PLAYBACK_PIP_SCOPE,
    name = "<init>",
    returnType = "V",
    filters = listOf(string(PIP_CONTROLLER_TAG)),
    custom = custom@{ method, _ ->
        method.implementation?.instructions?.any { instruction ->
            (instruction.opcode == Opcode.CONST_STRING || instruction.opcode == Opcode.CONST_STRING_JUMBO) &&
                instruction.getReference<StringReference>()?.string == PIP_ACTION_PREFIX
        } == true
    },
)

private val PipModeParamsToStringFingerprint =
    toStringFingerprint(MEDIA_PLAYBACK_PIP_SCOPE, PIP_MODE_PARAMS_TO_STRING_PREFIX)

private data class QualityHookSite(
    val insertIndex: Int,
    val heightRegister: Int,
)

private data class SpeedHookSite(
    val insertIndex: Int,
    val speedRegister: Int,
    val speedEnumDescriptor: String,
)

internal data class OverlayAutoHideHookSite(
    val durationCallIndex: Int,
    val secondsRegister: Int,
    val unitRegister: Int,
    val durationRegister: Int,
    val durationMethod: MethodReference,
    val unitInstanceField: FieldReference,
)

internal data class DoubleTapHandlerHookSite(
    val insertIndex: Int,
    val unitInstanceField: FieldReference,
)

internal data class PipAutoEnterHookSite(
    val callIndex: Int,
    val autoEnterRegister: Int,
    val pipParamsRegister: Int,
)

internal data class PipUserLeaveSdkHookSite(
    val insertIndex: Int,
    val sdkRegister: Int,
)

@Suppress("unused")
val newXVideoPlayerEnhancementsPatch =
    patch(
        name = "NewX: Video player enhancements",
        description =
            "Adds default video quality and playback speed controls, hold-to-speed-up, resume " +
                "position, HEVC preference, refresh-rate switch blocking, overlay auto-hide " +
                "timer, double-tap-to-like blocking, Force PiP, and playback tuning flags.",
    ) {
        unsupportedOnMount()
        compatibleWith(COMPATIBILITY_NEW_X)
        category("NewX patches")
        dependsOn(newXSettingsPatch, newXExtensionPatch, featureFlagPatch)

        newXSettings {
            category(Categories.POST_ACTIONS_MEDIA) {
                singleChoice(
                    id = "newx.post_actions_media.video_default_quality",
                    strings = settingStrings("piko_newx_video_default_quality"),
                    order = 210,
                    defaultValue = "auto",
                    options =
                        listOf(
                            choice("auto", "piko_newx_video_quality_auto"),
                            choice("480", "piko_newx_video_quality_480p"),
                            choice("720", "piko_newx_video_quality_720p"),
                            choice("1080", "piko_newx_video_quality_1080p"),
                            choice("2160", "piko_newx_video_quality_2160p"),
                        ),
                )
                singleChoice(
                    id = "newx.post_actions_media.video_default_speed",
                    strings = settingStrings("piko_newx_video_default_speed"),
                    order = 212,
                    defaultValue = "default",
                    options =
                        listOf(
                            choice("default", "piko_newx_video_speed_default"),
                            choice("0.5", "piko_newx_video_speed_0_5"),
                            choice("1.0", "piko_newx_video_speed_1_0"),
                            choice("1.25", "piko_newx_video_speed_1_25"),
                            choice("1.5", "piko_newx_video_speed_1_5"),
                            choice("2.0", "piko_newx_video_speed_2_0"),
                            choice("2.5", "piko_newx_video_speed_2_5"),
                            choice("3.0", "piko_newx_video_speed_3_0"),
                        ),
                )
                toggle(
                    id = "newx.post_actions_media.video_hold_speed",
                    strings = settingStrings("piko_newx_video_hold_speed"),
                    order = 214,
                    defaultValue = true,
                )
                toggle(
                    id = "newx.post_actions_media.video_resume_position",
                    strings = settingStrings("piko_newx_video_resume_position"),
                    order = 216,
                    defaultValue = true,
                )
                toggle(
                    id = "newx.post_actions_media.video_prefer_hevc",
                    strings = settingStrings("piko_newx_video_prefer_hevc"),
                    order = 218,
                    defaultValue = false,
                )
                toggle(
                    id = "newx.post_actions_media.video_disable_fps_switch",
                    strings = settingStrings("piko_newx_video_disable_fps_switch"),
                    order = 220,
                    defaultValue = false,
                )
                toggle(
                    id = "newx.post_actions_media.video_disable_abr_cap",
                    strings = settingStrings("piko_newx_video_disable_abr_cap"),
                    order = 222,
                    defaultValue = false,
                )
                toggle(
                    id = "newx.post_actions_media.video_suppress_autoplay_scroll",
                    strings = settingStrings("piko_newx_video_suppress_autoplay_scroll"),
                    order = 224,
                    defaultValue = false,
                )
                toggle(
                    id = "newx.post_actions_media.video_hide_short_countdown",
                    strings = settingStrings("piko_newx_video_hide_short_countdown"),
                    order = 226,
                    defaultValue = false,
                )
                singleChoice(
                    id = "newx.post_actions_media.video_overlay_auto_hide",
                    strings = settingStrings("piko_newx_video_overlay_auto_hide"),
                    order = 228,
                    defaultValue = "default",
                    options =
                        listOf(
                            choice("default", "piko_newx_video_overlay_auto_hide_default"),
                            choice("1", "piko_newx_video_overlay_auto_hide_1s"),
                            choice("2", "piko_newx_video_overlay_auto_hide_2s"),
                            choice("3", "piko_newx_video_overlay_auto_hide_3s"),
                            choice("5", "piko_newx_video_overlay_auto_hide_5s"),
                            choice("10", "piko_newx_video_overlay_auto_hide_10s"),
                            choice("never", "piko_newx_video_overlay_auto_hide_never"),
                        ),
                )
                toggle(
                    id = "newx.post_actions_media.video_disable_double_tap_like",
                    strings = settingStrings("piko_newx_video_disable_double_tap_like"),
                    order = 230,
                    defaultValue = false,
                )
                toggle(
                    id = "newx.post_actions_media.video_force_pip",
                    strings = settingStrings("piko_newx_video_force_pip"),
                    order = 232,
                    defaultValue = false,
                )
            }
        }

        execute {
            val initMethod =
                requireExactlyOne(
                    "NewX persistent video settings constructor",
                    PersistentVideoSettingsInitFingerprint.scopedMatchAllOrNull().orEmpty(),
                ).method

            val instructions = initMethod.instructions

            // Resolve the quality pref read site: getInt("persistent_video_settings_quality", 0) -> move-result vQ
            val qualityKeyIndex =
                requireExactlyOne(
                    "NewX persistent_video_settings_quality key load in $initMethod",
                    instructions.indices.filter { index ->
                        val instruction = instructions[index]
                        instruction.opcode in setOf(Opcode.CONST_STRING, Opcode.CONST_STRING_JUMBO) &&
                            instruction.getReference<StringReference>()?.string == QUALITY_PREF_KEY
                    },
                )
            val qualityGetIntIndex =
                requireExactlyOne(
                    "NewX persistent_video_settings_quality getInt call in $initMethod",
                    ((qualityKeyIndex + 1)..minOf(qualityKeyIndex + 6, instructions.lastIndex - 1))
                        .filter { index ->
                            val call = instructions[index]
                            val next = instructions[index + 1]
                            call.opcode in setOf(Opcode.INVOKE_INTERFACE, Opcode.INVOKE_INTERFACE_RANGE) &&
                                next.opcode == Opcode.MOVE_RESULT &&
                                call.getReference<MethodReference>()?.let { ref ->
                                    ref.name == "getInt" &&
                                        ref.returnType == "I" &&
                                        ref.parameterTypes.map(CharSequence::toString) ==
                                        listOf(STRING_DESCRIPTOR, "I")
                                } == true
                        },
                )
            val qualityMoveResultIndex = qualityGetIntIndex + 1
            val qualityRegister =
                (instructions[qualityMoveResultIndex] as? OneRegisterInstruction)?.registerA
                    ?: throw PatchException(
                        "NewX quality move-result at $qualityMoveResultIndex has no register in $initMethod",
                    )
            val qualitySite =
                QualityHookSite(
                    insertIndex = qualityMoveResultIndex + 1,
                    heightRegister = qualityRegister,
                )

            // Resolve the PersistentVideoSettings constructor call to intercept the playbackSpeed enum argument.
            val stateConstructorCandidates =
                buildList {
                    instructions.indices.forEach { index ->
                        val instruction = instructions[index]
                        if (instruction.opcode !in setOf(Opcode.INVOKE_DIRECT, Opcode.INVOKE_DIRECT_RANGE)) {
                            return@forEach
                        }
                        val callee = instruction.getReference<MethodReference>() ?: return@forEach
                        if (callee.name != "<init>" ||
                            !callee.definingClass.startsWith(PERSISTENT_SETTINGS_SCOPE)
                        ) {
                            return@forEach
                        }
                        val paramTypes = callee.parameterTypes.map(CharSequence::toString)
                        val enumParamIndices =
                            paramTypes.indices.filter { paramIndex ->
                                val descriptor = paramTypes[paramIndex]
                                descriptor.startsWith(PERSISTENT_SETTINGS_SCOPE) &&
                                    classDefByOrNull(descriptor)?.superclass == ENUM_DESCRIPTOR
                            }
                        if (enumParamIndices.size == 2) {
                            val speedEnumType =
                                requireExactlyOne(
                                    "NewX playback speed enum type in $callee",
                                    enumParamIndices.map { paramTypes[it] }.distinct(),
                                )
                            val playbackSpeedParamIndex = enumParamIndices.min()
                            val registerOffset =
                                1 +
                                    paramTypes.take(playbackSpeedParamIndex).sumOf { type ->
                                        if (type == "J" || type == "D") 2 else 1
                                    }
                            val usedRegisters = instruction.registersUsed
                            if (registerOffset !in usedRegisters.indices) {
                                throw PatchException(
                                    "NewX playback speed register slot $registerOffset out of bounds in $callee",
                                )
                            }
                            add(
                                SpeedHookSite(
                                    insertIndex = index,
                                    speedRegister = usedRegisters[registerOffset],
                                    speedEnumDescriptor = speedEnumType,
                                ),
                            )
                        }
                    }
                }
            val speedSite =
                requireExactlyOne(
                    "NewX PersistentVideoSettings constructor call in $initMethod",
                    stateConstructorCandidates,
                )

            // Apply both hooks in descending instruction-index order so earlier indices stay valid.
            if (speedSite.insertIndex > qualitySite.insertIndex) {
                initMethod.insertSpeedHook(speedSite)
                initMethod.insertQualityHook(qualitySite)
            } else {
                initMethod.insertQualityHook(qualitySite)
                initMethod.insertSpeedHook(speedSite)
            }

            // Hook FeatureFlagPatch's boolean accessors for video player toggles.
            hookFeatureSwitchAccessors(
                storeMethodName = "resolveBoolean",
                valueType = "Z",
                hookDescriptor = RESOLVE_BOOLEAN_FLAG_METHOD,
                kindLabel = "boolean",
            )

            // Hook FeatureFlagPatch's string accessors for xlite_video_playback_speed_reset_variant.
            hookFeatureSwitchAccessors(
                storeMethodName = "resolveString",
                valueType = STRING_DESCRIPTOR,
                hookDescriptor = RESOLVE_STRING_FLAG_METHOD,
                kindLabel = "string",
                rejectAliasedRegisters = true,
            )

            // Feature 1: Video overlay auto-hide timer (alpha fade + visibility MutableState coroutines).
            patchOverlayAutoHideTimers()

            // Feature 2: Disable double-tap-to-like in immersive video player.
            patchDisableDoubleTapLike()

            // Feature 3: Force PiP (Picture-in-Picture) when an active video player is registered.
            patchForcePip()
        }
    }

private fun hookFeatureSwitchAccessors(
    storeMethodName: String,
    valueType: String,
    hookDescriptor: String,
    kindLabel: String,
    rejectAliasedRegisters: Boolean = false,
) {
    val accessors =
        featureSwitchAccessorFingerprint(storeMethodName, valueType)
            .scopedMatchAllOrNull()
            .orEmpty()
    if (accessors.isEmpty()) {
        throw PatchException(
            "Expected at least one hooked NewX $kindLabel feature-switch accessor",
        )
    }
    accessors.forEach { match ->
        val accessorMethod = match.method
        val callIndices =
            accessorMethod.instructions.indices
                .filter { index ->
                    val instruction = accessorMethod.instructions[index]
                    instruction.opcode == Opcode.INVOKE_STATIC &&
                        instruction.getReference<MethodReference>()?.let { ref ->
                            ref.definingClass == FEATURE_SWITCH_STORE_DESCRIPTOR &&
                                ref.name == storeMethodName &&
                                ref.returnType == valueType &&
                                ref.parameterTypes.map(CharSequence::toString) ==
                                listOf(STRING_DESCRIPTOR, valueType)
                        } == true
                }
                .asReversed()
        if (callIndices.isEmpty()) {
            throw PatchException(
                "No FeatureSwitchStore.$storeMethodName calls found in $accessorMethod",
            )
        }
        callIndices.forEach { callIndex ->
            val call =
                accessorMethod.instructions[callIndex] as? FiveRegisterInstruction
                    ?: throw PatchException(
                        "Unexpected FeatureSwitchStore.$storeMethodName invoke format at " +
                            "$callIndex in $accessorMethod",
                    )
            val keyRegister = call.registerC
            val valueRegister = call.registerD
            if (rejectAliasedRegisters && keyRegister == valueRegister) {
                throw PatchException(
                    "FeatureSwitchStore.$storeMethodName aliases key and value register " +
                        "v$keyRegister at $callIndex in $accessorMethod",
                )
            }
            accessorMethod.insertHook(
                index = callIndex,
                relocateBranchTargets = true,
            ) {
                invokeStatic(
                    methodReference(hookDescriptor),
                    keyRegister,
                    valueRegister,
                )
                moveResult(valueRegister, valueType)
            }
        }
    }
}

private fun patchOverlayAutoHideTimers() {
    val alphaTimerMethod =
        requireExactlyOne(
            "NewX video overlay alpha auto-hide coroutine",
            OverlayAlphaAutoHideTimerFingerprint.scopedMatchAllOrNull().orEmpty(),
        ).method
    val visibilityTimerMethod =
        requireExactlyOne(
            "NewX video overlay visibility auto-hide coroutine",
            OverlayVisibilityAutoHideTimerFingerprint.scopedMatchAllOrNull().orEmpty(),
        ).method

    alphaTimerMethod.insertOverlayAutoHideHook(resolveOverlayAutoHideSite(alphaTimerMethod))
    visibilityTimerMethod.insertOverlayAutoHideHook(resolveOverlayAutoHideSite(visibilityTimerMethod))
}

private fun patchDisableDoubleTapLike() {
    val videoDoubleTapLikedType =
        requireExactlyOne(
            "NewX VideoDoubleTapLiked event class",
            VideoDoubleTapLikedToStringFingerprint.scopedMatchAllOrNull().orEmpty(),
        ).originalClassDef.type
    val doubleTapLikeFlightType =
        requireExactlyOne(
            "NewX DoubleTapLikeFlight model class",
            DoubleTapLikeFlightToStringFingerprint.scopedMatchAllOrNull().orEmpty(),
        ).originalClassDef.type

    // Primary hook: abort the double-tap-to-like gesture callback before triggering the like
    // action, heart flight animation, haptic callback, or VideoDoubleTapLiked event emission.
    val doubleTapHandlerMethod =
        requireExactlyOne(
            "NewX double-tap-to-like gesture handler lambda",
            Fingerprint(
                definingClass = NEWX_ROOT_SCOPE,
                name = "invoke",
                returnType = OBJECT_DESCRIPTOR,
                parameters = listOf(OBJECT_DESCRIPTOR),
                custom = { method, _ ->
                    val insns = method.implementation?.instructions ?: return@Fingerprint false
                    var hasFlightAlloc = false
                    var hasLikedEvent = false
                    for (insn in insns) {
                        if (insn.opcode == Opcode.NEW_INSTANCE &&
                            insn.getReference<TypeReference>()?.type == doubleTapLikeFlightType
                        ) {
                            hasFlightAlloc = true
                        } else if (insn.opcode == Opcode.SGET_OBJECT &&
                            insn.getReference<FieldReference>()?.let { field ->
                                field.definingClass == videoDoubleTapLikedType &&
                                    field.type == videoDoubleTapLikedType
                            } == true
                        ) {
                            hasLikedEvent = true
                        }
                        if (hasFlightAlloc && hasLikedEvent) return@Fingerprint true
                    }
                    false
                },
            ).scopedMatchAllOrNull().orEmpty(),
        ).method
    val handlerSite =
        resolveDoubleTapLikeHandlerHookSite(
            method = doubleTapHandlerMethod,
            doubleTapLikeFlightType = doubleTapLikeFlightType,
            videoDoubleTapLikedType = videoDoubleTapLikedType,
        )
    doubleTapHandlerMethod.insertDoubleTapHandlerHook(handlerSite)

    // Defense-in-depth hook: also gate `instance-of VideoDoubleTapLiked` event dispatch in video/tab
    // (excluding the event class's own equals() method).
    val instanceOfMatches =
        Fingerprint(
            definingClass = VIDEO_TAB_SCOPE,
            custom = { method, classDef ->
                if (classDef.type == videoDoubleTapLikedType) return@Fingerprint false
                method.implementation?.instructions?.any { instruction ->
                    instruction.opcode == Opcode.INSTANCE_OF &&
                        instruction.getReference<TypeReference>()?.type == videoDoubleTapLikedType
                } == true
            },
        ).scopedMatchAllOrNull().orEmpty()
    if (instanceOfMatches.isEmpty()) {
        throw PatchException(
            "Expected at least one VideoDoubleTapLiked instance-of handler in $VIDEO_TAB_SCOPE",
        )
    }
    instanceOfMatches.forEach { match ->
        match.method.insertDoubleTapInstanceOfHooks(videoDoubleTapLikedType)
    }
}

private fun patchForcePip() {
    val pipModeParamsType =
        requireExactlyOne(
            "NewX PipModeParams class",
            PipModeParamsToStringFingerprint.scopedMatchAllOrNull().orEmpty(),
        ).originalClassDef.type

    val controllerTypes =
        DefaultPipModeControllerInitFingerprint
            .scopedMatchAllOrNull()
            .orEmpty()
            .map { it.originalClassDef.type }
            .distinct()
    if (controllerTypes.isEmpty()) {
        throw PatchException(
            "Expected at least one DefaultPipModeController class in $MEDIA_PLAYBACK_PIP_SCOPE",
        )
    }

    controllerTypes.forEach { controllerType ->
        val controllerClass = mutableClassDefBy(controllerType)

        // Hook PictureInPictureParams.Builder.setAutoEnterEnabled(Z) (direct or R8-outlined).
        val buildParamsMethod =
            requireExactlyOne(
                "NewX PiP params builder method in $controllerType",
                controllerClass.methods.filter { method ->
                    method.returnType == PIP_PARAMS_DESCRIPTOR &&
                        method.parameterTypes.map(CharSequence::toString) == listOf(pipModeParamsType)
                },
            )
        val autoEnterSite =
            resolvePipAutoEnterSite(
                method = buildParamsMethod,
                helperInvokesAutoEnter = ::methodInvokesSetAutoEnterEnabled,
            )
        buildParamsMethod.insertPipAutoEnterHook(autoEnterSite)

        // Hook onUserLeaveHint PiP entry (only runs after confirming active non-null PipModeParams).
        val enterOnUserLeaveMethod =
            requireExactlyOne(
                "NewX PiP user-leave enter method in $controllerType",
                controllerClass.methods.filter { method ->
                    if (method.returnType != "V" || method.parameterTypes.isNotEmpty()) {
                        return@filter false
                    }
                    val insns = method.implementation?.instructions ?: return@filter false
                    val hasEnterPip =
                        insns.any { insn ->
                            insn.opcode in VIRTUAL_INVOKES &&
                                insn.getReference<MethodReference>()?.let { ref ->
                                    ref.definingClass == ACTIVITY_DESCRIPTOR &&
                                        ref.name == "enterPictureInPictureMode" &&
                                        ref.returnType == "Z" &&
                                        ref.parameterTypes.map(CharSequence::toString) ==
                                        listOf(PIP_PARAMS_DESCRIPTOR)
                                } == true
                        }
                    hasEnterPip && insns.any(::isSdkIntRead)
                },
            )
        val sdkSite = resolvePipUserLeaveSdkHookSite(enterOnUserLeaveMethod, pipModeParamsType)
        enterOnUserLeaveMethod.insertPipUserLeaveSdkHook(sdkSite)
    }
}

private fun hasSecondsDurationDelay(method: Method): Boolean {
    val instructions = method.implementation?.instructions?.toList() ?: return false
    val hasSecondsUnit =
        instructions.any { instruction ->
            instruction.opcode == Opcode.SGET_OBJECT &&
                instruction.getReference<FieldReference>()?.let { field ->
                    field.definingClass == DURATION_UNIT_DESCRIPTOR &&
                        field.name == "SECONDS" &&
                        field.type == DURATION_UNIT_DESCRIPTOR
                } == true
        }
    if (!hasSecondsUnit) return false
    val hasDurationCall =
        instructions.indices.any { index ->
            isIntDurationCall(instructions[index]) &&
                index + 1 < instructions.size &&
                instructions[index + 1].opcode == Opcode.MOVE_RESULT_WIDE
        }
    if (!hasDurationCall) return false
    return instructions.any { instruction ->
        instruction.opcode in STATIC_INVOKES &&
            instruction.getReference<MethodReference>()?.let { ref ->
                ref.definingClass.startsWith(COROUTINES_SCOPE) &&
                    ref.returnType == OBJECT_DESCRIPTOR &&
                    ref.parameterTypes.map(CharSequence::toString) ==
                    listOf("J", CONTINUATION_DESCRIPTOR)
            } == true
    }
}

private fun isIntDurationCall(instruction: Instruction): Boolean {
    if (instruction.opcode !in STATIC_INVOKES) return false
    val ref = instruction.getReference<MethodReference>() ?: return false
    return ref.definingClass == DURATION_KT_DESCRIPTOR &&
        ref.returnType == "J" &&
        ref.parameterTypes.map(CharSequence::toString) == listOf("I", DURATION_UNIT_DESCRIPTOR)
}

private fun isSdkIntRead(instruction: Instruction): Boolean {
    if (instruction.opcode != Opcode.SGET) return false
    val field = instruction.getReference<FieldReference>() ?: return false
    return field.definingClass == BUILD_VERSION_DESCRIPTOR &&
        field.name == "SDK_INT" &&
        field.type == "I"
}

private fun isDirectSetAutoEnterCall(instruction: Instruction): Boolean {
    if (instruction.opcode !in VIRTUAL_INVOKES) return false
    val ref = instruction.getReference<MethodReference>() ?: return false
    return ref.definingClass == PIP_PARAMS_BUILDER_DESCRIPTOR &&
        ref.name == "setAutoEnterEnabled" &&
        ref.returnType == PIP_PARAMS_BUILDER_DESCRIPTOR &&
        ref.parameterTypes.map(CharSequence::toString) == listOf("Z")
}

private fun methodInvokesSetAutoEnterEnabled(callee: MethodReference): Boolean {
    val targetClass = classDefByOrNull(callee.definingClass) ?: return false
    val calleeParams = callee.parameterTypes.map(CharSequence::toString)
    val matches =
        targetClass.methods.filter { candidate ->
            candidate.name == callee.name &&
                candidate.returnType == callee.returnType &&
                candidate.parameterTypes.map(CharSequence::toString) == calleeParams
        }
    if (matches.size != 1) return false
    return matches[0].implementation?.instructions?.any(::isDirectSetAutoEnterCall) == true
}

private fun Instruction.writtenRegisterOrNull(): Int? {
    if (!opcode.setsRegister() || opcode == Opcode.CHECK_CAST) return null
    return (this as? OneRegisterInstruction)?.registerA
}

private fun Instruction.overwritesRegister(register: Int): Boolean {
    val dst = writtenRegisterOrNull() ?: return false
    return dst == register || (opcode.setsWideRegister() && dst + 1 == register)
}

private fun isFedByDurationUnitSeconds(
    instructions: List<Instruction>,
    beforeIndex: Int,
    unitRegister: Int,
): Boolean {
    var tracked = unitRegister
    for (index in beforeIndex - 1 downTo 0) {
        val instruction = instructions[index]
        if (instruction.opcode in OBJECT_MOVE_OPCODES) {
            val move = instruction as? TwoRegisterInstruction ?: return false
            if (move.registerA == tracked) {
                tracked = move.registerB
            }
            continue
        }
        if (!instruction.overwritesRegister(tracked)) continue
        if (instruction.opcode != Opcode.SGET_OBJECT) return false
        val field = instruction.getReference<FieldReference>() ?: return false
        return field.definingClass == DURATION_UNIT_DESCRIPTOR &&
            field.name == "SECONDS" &&
            field.type == DURATION_UNIT_DESCRIPTOR
    }
    return false
}

private fun resolveUnitInstanceField(method: MutableMethod): FieldReference {
    val unitFields =
        buildList {
            method.instructions.forEach { instruction ->
                if (instruction.opcode != Opcode.SGET_OBJECT) return@forEach
                val field = instruction.getReference<FieldReference>() ?: return@forEach
                if (field.definingClass == KOTLIN_UNIT_DESCRIPTOR &&
                    field.type == KOTLIN_UNIT_DESCRIPTOR
                ) {
                    add(field)
                }
            }
        }.distinctBy(FieldReference::toString)
    return requireExactlyOne("Kotlin Unit singleton field in $method", unitFields)
}

internal fun resolveOverlayAutoHideSite(method: MutableMethod): OverlayAutoHideHookSite {
    val instructions = method.instructions.toList()
    val candidates =
        buildList {
            instructions.indices.forEach { index ->
                val call = instructions[index]
                if (!isIntDurationCall(call)) return@forEach
                if (index + 2 !in instructions.indices) return@forEach
                val moveResult = instructions[index + 1]
                if (moveResult.opcode != Opcode.MOVE_RESULT_WIDE) return@forEach
                val durationRef = call.getReference<MethodReference>() ?: return@forEach
                val secondsReg = call.argumentRegister(durationRef, 0) ?: return@forEach
                val unitReg = call.argumentRegister(durationRef, 1) ?: return@forEach
                if (!isFedByDurationUnitSeconds(instructions, index, unitReg)) return@forEach
                val durationReg = (moveResult as? OneRegisterInstruction)?.registerA ?: return@forEach
                add(
                    OverlayAutoHideHookSite(
                        durationCallIndex = index,
                        secondsRegister = secondsReg,
                        unitRegister = unitReg,
                        durationRegister = durationReg,
                        durationMethod = durationRef,
                        unitInstanceField = resolveUnitInstanceField(method),
                    ),
                )
            }
        }
    return requireExactlyOne(
        "NewX overlay auto-hide DurationKt seconds call in $method",
        candidates,
    )
}

internal fun MutableMethod.insertOverlayAutoHideHook(
    site: OverlayAutoHideHookSite,
) {
    // Hook right before DurationKt.toDuration(int, DurationUnit)J so:
    //  1) secondsRegister (e.g. v6 in ui/r, also reused later as coroutine label 3) is NEVER mutated.
    //  2) The wide move-result-wide destination pair is dead at this point, guaranteeing free 4-bit
    //     local scratch registers even in tight 7-register SuspendLambda frames like a1.
    insertHook(
        index = site.durationCallIndex,
        excludedRegisters = listOf(site.secondsRegister, site.unitRegister),
        relocateBranchTargets = true,
    ) {
        val resolvedReg = scratchRegister(RegisterLimit.FOUR_BIT)
        val secondsArg =
            if (site.secondsRegister <= 15) {
                site.secondsRegister
            } else {
                move(resolvedReg, site.secondsRegister, "I")
                resolvedReg
            }
        invokeStatic(
            methodReference(RESOLVE_OVERLAY_AUTO_HIDE_OVERRIDE_METHOD),
            secondsArg,
        )
        moveResult(resolvedReg, "I")
        ifEqz(resolvedReg, Target.Original)
        ifLtz(resolvedReg, Target.Local(ABORT_AUTO_HIDE_LABEL))
        val unitArg = stageFourBit(site.unitRegister, DURATION_UNIT_DESCRIPTOR)
        invokeStatic(site.durationMethod, resolvedReg, unitArg)
        moveResult(site.durationRegister, "J")
        goto(Target.AfterOriginal(2))
        label(ABORT_AUTO_HIDE_LABEL)
        sget(resolvedReg, site.unitInstanceField)
        returnObject(resolvedReg)
    }
}

internal fun resolveDoubleTapLikeHandlerHookSite(
    method: MutableMethod,
    doubleTapLikeFlightType: String,
    videoDoubleTapLikedType: String,
): DoubleTapHandlerHookSite {
    val instructions = method.instructions.toList()
    val flightIndex =
        requireExactlyOne(
            "DoubleTapLikeFlight allocation in $method",
            instructions.indices.filter { index ->
                instructions[index].opcode == Opcode.NEW_INSTANCE &&
                    instructions[index].getReference<TypeReference>()?.type == doubleTapLikeFlightType
            },
        )
    val eventIndex =
        requireExactlyOne(
            "VideoDoubleTapLiked singleton load in $method",
            instructions.indices.filter { index ->
                instructions[index].opcode == Opcode.SGET_OBJECT &&
                    instructions[index].getReference<FieldReference>()?.let { field ->
                        field.definingClass == videoDoubleTapLikedType &&
                            field.type == videoDoubleTapLikedType
                    } == true
            },
        )
    if (flightIndex >= eventIndex) {
        throw PatchException(
            "Expected DoubleTapLikeFlight ($flightIndex) before VideoDoubleTapLiked ($eventIndex) in $method",
        )
    }

    val firstTerminator =
        instructions.indexOfFirst { it.opcode in TERMINATOR_OPCODES }
            .let { if (it < 0) instructions.size else it }
    val switchSearchEnd = minOf(flightIndex, firstTerminator)
    val dispatchSwitches =
        instructions.indices.filter { index ->
            index < switchSearchEnd &&
                (instructions[index].opcode == Opcode.PACKED_SWITCH ||
                    instructions[index].opcode == Opcode.SPARSE_SWITCH)
        }

    val insertIndex =
        if (dispatchSwitches.isEmpty()) {
            // Standalone (unmerged) lambda: hook at entry.
            0
        } else {
            val switchIndex =
                requireExactlyOne(
                    "R8 merged lambda switch before double-tap arm in $method",
                    dispatchSwitches,
                )
            val entries =
                method.switchEntries(switchIndex)
                    ?: throw PatchException(
                        "Failed to decode R8 lambda switch at $switchIndex in $method",
                    )
            val entryTargets = (entries.byKey.values + entries.fallthrough).toSet()
            val armStart =
                entryTargets.filter { it <= flightIndex }.maxOrNull()
                    ?: throw PatchException(
                        "No switch arm start found before DoubleTapLikeFlight at $flightIndex in $method",
                    )
            if ((armStart until eventIndex).any { instructions[it].opcode in TERMINATOR_OPCODES }) {
                throw PatchException(
                    "Switch arm at $armStart terminates before VideoDoubleTapLiked at $eventIndex in $method",
                )
            }
            if (instructions[armStart].opcode !in PURE_ARM_ENTRY_OPCODES) {
                throw PatchException(
                    "Unexpected switch arm entry opcode ${instructions[armStart].opcode} at $armStart in $method",
                )
            }
            val candidateIndex = armStart + 1
            if (candidateIndex >= flightIndex || candidateIndex in entryTargets) {
                throw PatchException(
                    "Invalid double-tap switch arm hook index $candidateIndex in $method",
                )
            }
            candidateIndex
        }

    return DoubleTapHandlerHookSite(
        insertIndex = insertIndex,
        unitInstanceField = resolveUnitInstanceField(method),
    )
}

internal fun MutableMethod.insertDoubleTapHandlerHook(
    site: DoubleTapHandlerHookSite,
) {
    insertHook(
        index = site.insertIndex,
        relocateBranchTargets = false,
    ) {
        val disabledReg = scratchRegister(RegisterLimit.BYTE)
        invokeStatic(methodReference(IS_DISABLE_DOUBLE_TAP_LIKE_ENABLED_METHOD))
        moveResult(disabledReg, "Z")
        ifEqz(disabledReg, Target.Original)
        sget(disabledReg, site.unitInstanceField)
        returnObject(disabledReg)
    }
}

internal fun MutableMethod.insertDoubleTapInstanceOfHooks(
    videoDoubleTapLikedType: String,
) {
    val instanceOfIndices =
        instructions.indices
            .filter { index ->
                val instruction = instructions[index]
                instruction.opcode == Opcode.INSTANCE_OF &&
                    instruction.getReference<TypeReference>()?.type == videoDoubleTapLikedType
            }
            .asReversed()
    if (instanceOfIndices.isEmpty()) {
        throw PatchException(
            "No VideoDoubleTapLiked instance-of instructions found in $this",
        )
    }
    instanceOfIndices.forEach { instanceOfIndex ->
        val instanceOf =
            instructions[instanceOfIndex] as? TwoRegisterInstruction
                ?: throw PatchException(
                    "Unexpected instance-of format at $instanceOfIndex in $this",
                )
        val resultRegister = instanceOf.registerA
        insertHook(
            index = instanceOfIndex + 1,
            relocateBranchTargets = false,
        ) {
            invokeStatic(
                methodReference(SHOULD_ALLOW_DOUBLE_TAP_LIKE_METHOD),
                resultRegister,
            )
            moveResult(resultRegister, "Z")
        }
    }
}

internal fun resolvePipAutoEnterSite(
    method: MutableMethod,
    helperInvokesAutoEnter: (MethodReference) -> Boolean,
): PipAutoEnterHookSite {
    val instructions = method.instructions.toList()
    val candidates =
        buildList {
            instructions.indices.forEach { index ->
                val instruction = instructions[index]
                if (isDirectSetAutoEnterCall(instruction)) {
                    val callee = instruction.getReference<MethodReference>() ?: return@forEach
                    val autoEnterReg = instruction.argumentRegister(callee, 0) ?: return@forEach
                    add(index to autoEnterReg)
                    return@forEach
                }
                if (instruction.opcode in STATIC_INVOKES) {
                    val callee = instruction.getReference<MethodReference>() ?: return@forEach
                    if (callee.parameterTypes.map(CharSequence::toString) ==
                        listOf(PIP_PARAMS_BUILDER_DESCRIPTOR, "Z") &&
                        helperInvokesAutoEnter(callee)
                    ) {
                        val autoEnterReg = instruction.argumentRegister(callee, 1) ?: return@forEach
                        add(index to autoEnterReg)
                    }
                }
            }
        }
    val (callIndex, autoEnterRegister) =
        requireExactlyOne(
            "NewX PiP setAutoEnterEnabled call site in $method",
            candidates,
        )
    val pipParamsRegister =
        resolvePreservedParameterRegister(
            method = method,
            parameterSlot = method.p0Register + 1,
            beforeIndex = callIndex,
        )
    return PipAutoEnterHookSite(
        callIndex = callIndex,
        autoEnterRegister = autoEnterRegister,
        pipParamsRegister = pipParamsRegister,
    )
}

internal fun resolvePreservedParameterRegister(
    method: MutableMethod,
    parameterSlot: Int,
    beforeIndex: Int,
): Int {
    val instructions = method.instructions.toList()
    val firstOverwrite =
        (0 until beforeIndex).indexOfFirst { index ->
            instructions[index].overwritesRegister(parameterSlot)
        }
    if (firstOverwrite < 0) return parameterSlot

    val copiedAliases =
        buildList {
            for (index in 0 until firstOverwrite) {
                val instruction = instructions[index]
                if (instruction.opcode !in OBJECT_MOVE_OPCODES) continue
                val move = instruction as? TwoRegisterInstruction ?: continue
                if (move.registerB != parameterSlot || move.registerA == parameterSlot) continue
                val aliasOverwritten =
                    ((index + 1) until beforeIndex).any { later ->
                        instructions[later].overwritesRegister(move.registerA)
                    }
                if (!aliasOverwritten) add(move.registerA)
            }
        }.distinct()
    return requireExactlyOne(
        "Preserved alias of parameter register v$parameterSlot before $beforeIndex in $method",
        copiedAliases,
    )
}

internal fun MutableMethod.insertPipAutoEnterHook(
    site: PipAutoEnterHookSite,
) {
    insertHook(
        index = site.callIndex,
        excludedRegisters = listOf(site.autoEnterRegister, site.pipParamsRegister),
        relocateBranchTargets = true,
    ) {
        val autoEnterArg = stageFourBit(site.autoEnterRegister, "Z")
        val paramsArg = stageFourBit(site.pipParamsRegister, OBJECT_DESCRIPTOR)
        invokeStatic(
            methodReference(RESOLVE_AUTO_ENTER_PIP_METHOD),
            autoEnterArg,
            paramsArg,
        )
        moveResult(site.autoEnterRegister, "Z")
    }
}

internal fun resolvePipUserLeaveSdkHookSite(
    method: MutableMethod,
    pipModeParamsType: String,
): PipUserLeaveSdkHookSite {
    val instructions = method.instructions.toList()
    val sdkIntIndex =
        requireExactlyOne(
            "NewX PiP user-leave Build.VERSION.SDK_INT read in $method",
            instructions.indices.filter { index -> isSdkIntRead(instructions[index]) },
        )
    val castIndicesBefore =
        instructions.indices.filter { index ->
            index < sdkIntIndex &&
                instructions[index].opcode == Opcode.CHECK_CAST &&
                instructions[index].getReference<TypeReference>()?.type == pipModeParamsType
        }
    if (castIndicesBefore.isEmpty()) {
        throw PatchException(
            "NewX PiP user-leave SDK_INT read at $sdkIntIndex lacks preceding $pipModeParamsType cast in $method",
        )
    }
    val hasNullGuardBefore =
        ((castIndicesBefore.min() + 1) until sdkIntIndex).any { index ->
            instructions[index].opcode == Opcode.IF_EQZ
        }
    if (!hasNullGuardBefore) {
        throw PatchException(
            "NewX PiP user-leave SDK_INT read at $sdkIntIndex lacks active-media null guard in $method",
        )
    }
    val sdkRegister =
        (instructions[sdkIntIndex] as? OneRegisterInstruction)?.registerA
            ?: throw PatchException(
                "NewX PiP user-leave SDK_INT read at $sdkIntIndex has no register in $method",
            )
    return PipUserLeaveSdkHookSite(
        insertIndex = sdkIntIndex + 1,
        sdkRegister = sdkRegister,
    )
}

internal fun MutableMethod.insertPipUserLeaveSdkHook(
    site: PipUserLeaveSdkHookSite,
) {
    insertHook(
        index = site.insertIndex,
        excludedRegisters = listOf(site.sdkRegister),
        relocateBranchTargets = false,
    ) {
        val sdkArg = stageFourBit(site.sdkRegister, "I")
        invokeStatic(
            methodReference(RESOLVE_PIP_USER_LEAVE_SDK_INT_METHOD),
            sdkArg,
        )
        moveResult(site.sdkRegister, "I")
    }
}

private fun MutableMethod.insertQualityHook(
    site: QualityHookSite,
) {
    insertHook(
        index = site.insertIndex,
        relocateBranchTargets = false,
    ) {
        invokeStatic(methodReference(RESOLVE_DEFAULT_QUALITY_METHOD), site.heightRegister)
        moveResult(site.heightRegister, "I")
    }
}

private fun Block.stageFourBit(register: Int, type: String): Int =
    if (register <= 15) {
        register
    } else {
        scratchRegister(RegisterLimit.FOUR_BIT).also {
            move(it, register, type)
        }
    }

private fun MutableMethod.insertSpeedHook(
    site: SpeedHookSite,
) {
    insertHook(
        index = site.insertIndex,
        relocateBranchTargets = true,
    ) {
        invokeStatic(methodReference(RESOLVE_DEFAULT_SPEED_METHOD), site.speedRegister)
        moveResult(site.speedRegister, OBJECT_DESCRIPTOR)
        checkCast(site.speedRegister, site.speedEnumDescriptor)
    }
}
