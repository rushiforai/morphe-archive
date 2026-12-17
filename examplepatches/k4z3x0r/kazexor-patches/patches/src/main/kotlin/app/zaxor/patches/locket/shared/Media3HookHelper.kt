/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/shared/Media3HookHelper.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Dynamic DEX hooks for VideoTransformer & Media3 DefaultEncoderFactory

package app.zaxor.patches.locket.shared

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.zaxor.patches.shared.insertSafeReturnVoidHook
import app.zaxor.patches.shared.isParamRegisterClobbered
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val VIDEO_TRANSFORMER_CLASS = "Lcom/locket/Locket/VideoTransformer;"
private const val STRING_TYPE = "Ljava/lang/String;"
private const val FILE_TYPE = "Ljava/io/File;"
private const val OBJECT_TYPE = "Ljava/lang/Object;"
private const val REACT_PROMISE_TYPE = "Lcom/facebook/react/bridge/Promise;"
private const val MEDIA3_TRANSFORMER_PACKAGE_PREFIX = "Landroidx/media3/transformer/"
private const val ANDROID_CONTEXT_TYPE = "Landroid/content/Context;"
private const val VIDEO_MIME_VALIDATION_MESSAGE = "Not a video MIME type"

private val cropVideoFingerprint = Fingerprint(
    definingClass = VIDEO_TRANSFORMER_CLASS,
    name = "cropVideo",
    parameters = listOf(STRING_TYPE, "D", "D", REACT_PROMISE_TYPE),
    returnType = "V",
)

private val videoEncoderSettingsToStringFingerprint = Fingerprint(
    strings = listOf("VideoEncoderSettings{bitrate="),
    returnType = STRING_TYPE,
)

private val defaultEncoderFactoryAnchorFingerprint = Fingerprint(
    strings = listOf("No MIME type is supported by both encoder and muxer."),
)

private val defaultShaderProgramDrawFingerprint = Fingerprint(
    parameters = listOf("I", "J"),
    returnType = "V",
    strings = listOf("uRgbMatrix", "aFramePosition"),
)

private val defaultShaderProgramStageOneFactoryFingerprint = Fingerprint(
    strings = listOf("uOutputColorTransfer", "uSdrWorkingColorSpace"),
)

private val overlayShaderProgramFingerprint = Fingerprint(
    strings = listOf("uOverlayTexSampler%d", "uOverlayAlphaScale%d"),
)

private val bitmapOverlayTexFingerprint = Fingerprint(
    parameters = listOf("J"),
    returnType = "I",
    filters = listOf(
        methodCall(definingClass = "Landroid/graphics/Bitmap;", name = "getGenerationId"),
    ),
)

private val editedMediaItemCtorFingerprint = Fingerprint(
    name = "<init>",
    returnType = "V",
    strings = listOf("Audio and video cannot both be removed"),
)

private val editedMediaItemJsonFingerprint = Fingerprint(
    returnType = "Lorg/json/JSONObject;",
    strings = listOf("removeAudio", "EditedMediaItem"),
)

/**
 * Idempotent DEX hook installer shared by `HighQualityMediaPatch` and `VideoPassthroughPatch`:
 *
 * 1. Hooks `VideoTransformer.cropVideo` right after `File.createTempFile` + both `DOUBLE_TO_INT`
 *    conversions to call `LocketVideoHelper.tryPassthroughOrPrepareTranscode(...)` (returning early
 *    when lossless square passthrough handled the video) and calls `clearTargetVideoBitrate()` on
 *    every normal/catch exit path.
 * 2. Dynamically resolves Media3's obfuscated `VideoEncoderSettings`, its `Builder`, its `setBitrate(I)`
 *    and `build()` methods, and `DefaultEncoderFactory.<init>(Builder)` without hardcoding any R8
 *    names, injecting an adaptive bitrate override right before `DefaultEncoderFactory.<init>` returns.
 */
internal fun installVideoTransformerAndEncoderHooks() {
    val cropMethod = cropVideoFingerprint.methodOrNull
    if (cropMethod != null) {
        if (!cropMethod.containsCallTo(LOCKET_VIDEO_HELPER_CLASS)) {
            hookVideoTransformerCropVideo(cropMethod)
            hookMedia3DefaultEncoderFactory()
        }
        hookVideoTransformerCompletionCleanup()
        return
    }
    if (videoEncoderSettingsToStringFingerprint.methodOrNull != null &&
        defaultEncoderFactoryAnchorFingerprint.methodOrNull != null
    ) {
        runCatching { hookMedia3DefaultEncoderFactory() }
    }
}

/**
 * Idempotent Wave 7 Media3 GPU video-effects hook installer:
 * 1. Ensures `VideoTransformer.cropVideo` has passthrough/staging hooks installed.
 * 2. Wraps `Presentation.createForWidthAndHeight(w, h, layout)` layout arg via
 *    `LocketVideoHelper.resolveVideoLayout(I)I` (enabling No-Crop Video Fit).
 * 3. Wraps `Effects.<init>(List audio, List video)` videoEffects list via
 *    `LocketVideoHelper.enhanceVideoEffects(List)List` (attaching GPU Retro Date Stamp OverlayEffect).
 * 4. Hooks Media3 `DefaultShaderProgram.drawFrame` right before `GlProgram.setFloatsUniform("uRgbMatrix", [F)`
 *    to apply our 15 film GPU color filters via `LocketVideoHelper.resolveVideoRgbMatrix([F)[F`.
 * 5. Dynamically resolves Media3's obfuscated `OverlayEffect` & `BitmapOverlay` classes (zero
 *    hardcoded R8 names) and registers them in `MainApplication.onCreate`.
 */
internal fun installVideoEffectsAndOverlayHooks() {
    val cropMethod = cropVideoFingerprint.methodOrNull
    installVideoTransformerAndEncoderHooks()
    if (cropMethod != null) {
        if (!cropMethod.containsCallToMethod(LOCKET_VIDEO_HELPER_CLASS, "resolveVideoLayout")) {
            hookCropVideoLayoutAndOverlayEffects(cropMethod)
        }
        hookMedia3DefaultShaderProgramRgbMatrix()
        registerDynamicMedia3OverlayClasses()
        ensurePlayerViewTextureModeHooked()
        return
    }
    if (defaultShaderProgramDrawFingerprint.methodOrNull != null &&
        defaultShaderProgramStageOneFactoryFingerprint.methodOrNull != null
    ) {
        runCatching { hookMedia3DefaultShaderProgramRgbMatrix() }
    }
    if (overlayShaderProgramFingerprint.classDefOrNull != null &&
        bitmapOverlayTexFingerprint.classDefOrNull != null
    ) {
        runCatching { registerDynamicMedia3OverlayClasses() }
    }
    runCatching { ensurePlayerViewTextureModeHooked() }
}

/**
 * Idempotent Wave 12 Media3 Video Speed & Audio Mute hook installer (zero hardcoded R8 names):
 * 1. Ensures `VideoTransformer.cropVideo` stages/clears `PENDING_VIDEO_TRANSCODE_ACTIVE`.
 * 2. Dynamically discovers Media3's obfuscated `EditedMediaItem`, its `removeAudio:Z` field (from
 *    `toJson()` `"removeAudio"`), and its `SpeedProvider` interface field (`(J)F` + `(J)J`).
 * 3. Registers `<SpeedProviderIface>|<getSpeedMethod>|<nextChangeMethod>` in `MainApplication.onCreate`.
 * 4. Hooks `EditedMediaItem.<init>(Builder)` right before `iput-boolean removeAudio` and
 *    `iput-object speedProvider` via `LocketVideoHelper.resolveRemoveAudio(Z)Z` and
 *    `LocketVideoHelper.resolveSpeedProvider(Object)Object`.
 */
internal fun installVideoSpeedAndMuteHooks() {
    val editedCtor = editedMediaItemCtorFingerprint.methodOrNull ?: return
    installVideoTransformerAndEncoderHooks()
    if (!editedCtor.containsCallToMethod(LOCKET_VIDEO_HELPER_CLASS, "resolveSpeedProvider")) {
        installEditedMediaItemSpeedAndMuteHooks(editedCtor)
    }
    hookMedia3SpeedAudioPitchPreservation()
}

private fun installEditedMediaItemSpeedAndMuteHooks(editedCtor: MutableMethod) {
    val editedClassType = editedCtor.definingClass

    // 1. Dynamically locate `removeAudio:Z` field from `EditedMediaItem.toJson()` right after `"removeAudio"`.
    val jsonMethod = editedMediaItemJsonFingerprint.methodOrNull ?: return
    var removeAudioFieldName: String? = null
    var sawRemoveAudioStr = false
    for (insn in jsonMethod.instructions) {
        val ref = (insn as? ReferenceInstruction)?.reference
        if (!sawRemoveAudioStr) {
            if (insn.opcode == Opcode.CONST_STRING && ref is StringReference && ref.string == "removeAudio") {
                sawRemoveAudioStr = true
            }
        } else if (insn.opcode == Opcode.IGET_BOOLEAN && ref is FieldReference && ref.definingClass == editedClassType) {
            removeAudioFieldName = ref.name
            break
        }
    }
    val resolvedRemoveAudioField = removeAudioFieldName
        ?: throw PatchException("Could not resolve removeAudio:Z field on $editedClassType.")

    // 2. Locate `iput-boolean removeAudio` and `iput-object speedProvider` inside `EditedMediaItem.<init>(Builder)`.
    val insns = editedCtor.instructions
    var removeAudioPutIdx = -1
    var removeAudioValRawReg = -1
    var speedPutIdx = -1
    var speedValRawReg = -1
    var speedIfaceType: String? = null
    var speedGetMethodName: String? = null
    var speedNextMethodName: String? = null

    for (i in insns.indices) {
        val insn = insns[i]
        val ref = (insn as? ReferenceInstruction)?.reference as? FieldReference ?: continue
        if (ref.definingClass != editedClassType) continue
        if (insn.opcode == Opcode.IPUT_BOOLEAN && ref.name == resolvedRemoveAudioField && insn is TwoRegisterInstruction) {
            removeAudioPutIdx = i
            removeAudioValRawReg = insn.registerA
        } else if (insn.opcode == Opcode.IPUT_OBJECT && ref.type.startsWith("L") && insn is TwoRegisterInstruction) {
            val candClass = runCatching { mutableClassDefBy(ref.type) }.getOrNull() ?: continue
            if (!AccessFlags.INTERFACE.isSet(candClass.accessFlags)) continue
            val getSpeedM = candClass.methods.singleOrNull { m ->
                !AccessFlags.STATIC.isSet(m.accessFlags) &&
                    m.parameterTypes.size == 1 && m.parameterTypes[0].toString() == "J" && m.returnType == "F"
            } ?: continue
            val nextChangeM = candClass.methods.singleOrNull { m ->
                !AccessFlags.STATIC.isSet(m.accessFlags) &&
                    m.parameterTypes.size == 1 && m.parameterTypes[0].toString() == "J" && m.returnType == "J"
            } ?: continue
            speedPutIdx = i
            speedValRawReg = insn.registerA
            speedIfaceType = ref.type
            speedGetMethodName = getSpeedM.name
            speedNextMethodName = nextChangeM.name
        }
    }

    if (removeAudioPutIdx < 0 || removeAudioValRawReg !in 0..15) {
        return
    }
    val resolvedSpeedIface = speedIfaceType ?: return
    if (speedPutIdx < 0 || speedValRawReg !in 0..15 || speedGetMethodName == null || speedNextMethodName == null) {
        return
    }

    // 3. Register SpeedProvider interface & method names in MainApplication.onCreate.
    val appOnCreate = resolveMainApplicationOnCreateMethod()
    if (!appOnCreate.containsCallToMethod(LOCKET_VIDEO_HELPER_CLASS, "registerMedia3SpeedProviderSpec")) {
        val packedSpec = "${descriptorToJavaName(resolvedSpeedIface)}|$speedGetMethodName|$speedNextMethodName"
        appOnCreate.addInstructions(
            appOnCreate.indexAfterSuperCall("onCreate"),
            """
                const-string v0, "$packedSpec"
                invoke-static {v0}, $LOCKET_VIDEO_HELPER_CLASS->registerMedia3SpeedProviderSpec(Ljava/lang/String;)V
            """.trimIndent(),
        )
    }

    // 4. Insert both hooks in descending instruction index order so earlier indices stay exact.
    val removeRegName = editedCtor.smaliRegisterName(removeAudioValRawReg)
    val speedRegName = editedCtor.smaliRegisterName(speedValRawReg)
    val hooks = listOf(
        removeAudioPutIdx to """
            invoke-static {$removeRegName}, $LOCKET_VIDEO_HELPER_CLASS->resolveRemoveAudio(Z)Z
            move-result $removeRegName
        """.trimIndent(),
        speedPutIdx to """
            invoke-static {$speedRegName}, $LOCKET_VIDEO_HELPER_CLASS->resolveSpeedProvider(Ljava/lang/Object;)Ljava/lang/Object;
            move-result-object $speedRegName
            check-cast $speedRegName, $resolvedSpeedIface
        """.trimIndent(),
    ).sortedByDescending { it.first }

    for ((idx, smali) in hooks) {
        editedCtor.addInstructions(idx, smali)
    }
}

/**
 * Idempotently hooks Media3 `PlayerView.<init>(Context, AttributeSet, int)` right before its
 * `surface_type == SURFACE_TYPE_TEXTURE_VIEW (2)` branch so recorded video review and feed playback
 * render via in-window `TextureView` (`z=0`) whenever live camera or video GPU filters are active,
 * preventing `SurfaceView` (`z=-2`) occlusion behind CameraX `TextureView` or AMOLED backdrops.
 */
internal fun ensurePlayerViewTextureModeHooked() {
    val playerViewClass = runCatching { mutableClassDefBy("Landroidx/media3/ui/PlayerView;") }.getOrNull() ?: return
    val ctor = playerViewClass.methods.firstOrNull { m ->
        m.name == "<init>" && m.parameterTypes.size == 3 && m.returnType == "V"
    } ?: throw PatchException("Could not locate PlayerView.<init>(Context, AttributeSet, int).")

    if (ctor.containsCallToMethod(LOCKET_VIDEO_HELPER_CLASS, "resolvePlayerSurfaceType")) {
        return
    }

    val insns = ctor.instructions
    val surfaceNewIdx = insns.indexOfFirst { insn ->
        insn.opcode == Opcode.NEW_INSTANCE &&
            ((insn as? ReferenceInstruction)?.reference as? TypeReference)?.type == "Landroid/view/SurfaceView;"
    }
    if (surfaceNewIdx < 2) {
        throw PatchException("Could not locate SurfaceView creation in PlayerView.<init>.")
    }

    var insertIdx = -1
    var surfaceTypeRawReg = -1
    val lower = (surfaceNewIdx - 14).coerceAtLeast(1)
    for (i in (surfaceNewIdx - 1) downTo lower) {
        val prev = insns[i - 1]
        val curr = insns[i]
        if (prev.opcode == Opcode.CONST_4 &&
            prev is NarrowLiteralInstruction &&
            prev is OneRegisterInstruction &&
            prev.narrowLiteral == 2 &&
            curr.opcode == Opcode.IF_EQ &&
            curr is TwoRegisterInstruction
        ) {
            val constReg = prev.registerA
            val candidate = if (curr.registerA == constReg) {
                curr.registerB
            } else if (curr.registerB == constReg) {
                curr.registerA
            } else {
                -1
            }
            if (candidate in 0..15) {
                insertIdx = i - 1
                surfaceTypeRawReg = candidate
                break
            }
        }
    }
    if (insertIdx < 0 || surfaceTypeRawReg < 0) {
        throw PatchException("Could not locate surface_type == 2 branch in PlayerView.<init>.")
    }

    val surfRegName = ctor.smaliRegisterName(surfaceTypeRawReg)
    ctor.addInstructions(
        insertIdx,
        """
            invoke-static {$surfRegName}, $LOCKET_VIDEO_HELPER_CLASS->resolvePlayerSurfaceType(I)I
            move-result $surfRegName
        """.trimIndent(),
    )

    val setPlayerMethod = playerViewClass.methods.firstOrNull { m ->
        m.name == "setPlayer" && m.parameterTypes.size == 1 && m.returnType == "V"
    }
    if (setPlayerMethod != null && !setPlayerMethod.containsCallToMethod(LOCKET_VIDEO_HELPER_CLASS, "onPlayerViewSetPlayer")) {
        val spInsns = setPlayerMethod.instructions
        if (spInsns.any { it.opcode == Opcode.RETURN_VOID } && !isParamRegisterClobbered(setPlayerMethod, 0, 1)) {
            insertSafeReturnVoidHook(
                setPlayerMethod,
                "invoke-static/range { p0 .. p1 }, $LOCKET_VIDEO_HELPER_CLASS->onPlayerViewSetPlayer(Landroid/view/View;Ljava/lang/Object;)V",
                "LocketPlayerViewSetPlayer",
                0,
                1,
            )
        } else {
            setPlayerMethod.addInstructions(
                0,
                "invoke-static/range { p0 .. p1 }, $LOCKET_VIDEO_HELPER_CLASS->onPlayerViewSetPlayer(Landroid/view/View;Ljava/lang/Object;)V",
            )
        }
    }
}

private fun hookCropVideoLayoutAndOverlayEffects(cropMethod: MutableMethod) {
    val insns = cropMethod.instructions
    // Find Presentation.createForWidthAndHeight(int, int, int) -> Presentation static call.
    var presIdx = -1
    var layoutRawReg = -1
    for (i in insns.indices) {
        val insn = insns[i]
        if (insn.opcode == Opcode.INVOKE_STATIC && insn is FiveRegisterInstruction && insn is ReferenceInstruction) {
            val ref = insn.reference as? MethodReference ?: continue
            if (ref.parameterTypes.size == 3 &&
                ref.parameterTypes.all { it.toString() == "I" } &&
                ref.returnType.startsWith("L")
            ) {
                presIdx = i
                layoutRawReg = insn.registerE
                break
            }
        }
    }
    if (presIdx < 0 || layoutRawReg < 0 || layoutRawReg > 15) {
        throw PatchException(
            "Could not locate Media3 Presentation(III) call in VideoTransformer.cropVideo (idx=$presIdx, reg=$layoutRawReg).",
        )
    }

    // Find Effects.<init>(List audioProcessors, List videoEffects)V call.
    var effectsCtorIdx = -1
    var videoEffectsRawReg = -1
    for (i in (presIdx + 1) until insns.size) {
        val insn = insns[i]
        if (insn.opcode == Opcode.INVOKE_DIRECT && insn is FiveRegisterInstruction && insn is ReferenceInstruction) {
            val ref = insn.reference as? MethodReference ?: continue
            if (ref.name == "<init>" &&
                ref.returnType == "V" &&
                ref.parameterTypes.size == 2 &&
                ref.parameterTypes[0].toString() == "Ljava/util/List;" &&
                ref.parameterTypes[1].toString() == "Ljava/util/List;"
            ) {
                effectsCtorIdx = i
                videoEffectsRawReg = insn.registerE
                break
            }
        }
    }
    if (effectsCtorIdx < 0 || videoEffectsRawReg < 0 || videoEffectsRawReg > 15) {
        throw PatchException(
            "Could not locate Media3 Effects.<init>(List, List) in VideoTransformer.cropVideo (idx=$effectsCtorIdx, reg=$videoEffectsRawReg).",
        )
    }

    val layoutName = cropMethod.smaliRegisterName(layoutRawReg)
    val videoListName = cropMethod.smaliRegisterName(videoEffectsRawReg)

    // Insert in descending index order so presIdx stays exact!
    cropMethod.addInstructions(
        effectsCtorIdx,
        """
            invoke-static {$videoListName}, $LOCKET_VIDEO_HELPER_CLASS->enhanceVideoEffects(Ljava/util/List;)Ljava/util/List;
            move-result-object $videoListName
        """.trimIndent(),
    )
    cropMethod.addInstructions(
        presIdx,
        """
            invoke-static {$layoutName}, $LOCKET_VIDEO_HELPER_CLASS->resolveVideoLayout(I)I
            move-result $layoutName
        """.trimIndent(),
    )
}

private fun hookMedia3DefaultShaderProgramRgbMatrix() {
    val drawMethod = defaultShaderProgramDrawFingerprint.method
    if (!drawMethod.containsCallToMethod(LOCKET_VIDEO_HELPER_CLASS, "resolveVideoRgbMatrix")) {
        val insns = drawMethod.instructions
        val rgbStrIdx = insns.indexOfFirst { insn ->
            insn.opcode == Opcode.CONST_STRING &&
                ((insn as? ReferenceInstruction)?.reference as? StringReference)?.string == "uRgbMatrix"
        }
        if (rgbStrIdx < 0) {
            throw PatchException("Could not locate 'uRgbMatrix' const-string in ${drawMethod.definingClass}->${drawMethod.name}.")
        }
        var uniformCallIdx = -1
        var matrixRawReg = -1
        val upper = (rgbStrIdx + 6).coerceAtMost(insns.lastIndex)
        for (i in (rgbStrIdx + 1)..upper) {
            val insn = insns[i]
            if (insn.opcode == Opcode.INVOKE_VIRTUAL && insn is FiveRegisterInstruction && insn is ReferenceInstruction) {
                val ref = insn.reference as? MethodReference ?: continue
                if (ref.parameterTypes.size == 2 &&
                    ref.parameterTypes[0].toString() == STRING_TYPE &&
                    ref.parameterTypes[1].toString() == "[F"
                ) {
                    uniformCallIdx = i
                    matrixRawReg = insn.registerE
                    break
                }
            }
        }
        val thisRawReg = drawMethod.localRegisterCount()
        if (uniformCallIdx < 0 || matrixRawReg !in 0..15 || thisRawReg !in 0..15) {
            throw PatchException(
                "Could not locate GlProgram.setFloatsUniform(\"uRgbMatrix\", [F) in ${drawMethod.definingClass}->${drawMethod.name} (idx=$uniformCallIdx, matReg=$matrixRawReg, p0=$thisRawReg).",
            )
        }
        val matRegName = drawMethod.smaliRegisterName(matrixRawReg)
        drawMethod.addInstructions(
            uniformCallIdx,
            """
                invoke-static {p0, $matRegName}, $LOCKET_VIDEO_HELPER_CLASS->resolveVideoRgbMatrix(Ljava/lang/Object;[F)[F
                move-result-object $matRegName
            """.trimIndent(),
        )
    }

    // Hook exclusive Stage-1 InputSwitcher DefaultShaderProgram factory so filters run exactly 1x
    // BEFORE OverlayShaderProgram (preventing 2x-3x compounding & Retro Date Stamp tinting).
    val factoryMethod = defaultShaderProgramStageOneFactoryFingerprint.method
    if (factoryMethod.definingClass != drawMethod.definingClass || factoryMethod.returnType != drawMethod.definingClass) {
        throw PatchException(
            "Stage-1 DefaultShaderProgram factory mismatch: ${factoryMethod.definingClass}->${factoryMethod.name}:${factoryMethod.returnType} vs ${drawMethod.definingClass}.",
        )
    }
    if (!factoryMethod.containsCallToMethod(LOCKET_VIDEO_HELPER_CLASS, "registerStageOneShaderProgram")) {
        val fInsns = factoryMethod.instructions
        var hookedReturns = 0
        for (i in fInsns.indices.reversed()) {
            val insn = fInsns[i]
            if (insn.opcode == Opcode.RETURN_OBJECT && insn is OneRegisterInstruction) {
                val retRawReg = insn.registerA
                if (retRawReg !in 0..15) {
                    throw PatchException("Stage-1 factory return register exceeds 4-bit limit: $retRawReg.")
                }
                val retName = factoryMethod.smaliRegisterName(retRawReg)
                factoryMethod.addInstructions(
                    i,
                    "invoke-static {$retName}, $LOCKET_VIDEO_HELPER_CLASS->registerStageOneShaderProgram(Ljava/lang/Object;)V",
                )
                hookedReturns++
            }
        }
        if (hookedReturns == 0) {
            throw PatchException("No return-object found in Stage-1 DefaultShaderProgram factory ${factoryMethod.definingClass}->${factoryMethod.name}.")
        }
    }
}

/**
 * Hooks `VideoTransformer` listener `onCompleted` & `onError` callbacks to clear active video
 * RGB matrix & speed-pitch state immediately upon export completion/failure.
 */
private fun hookVideoTransformerCompletionCleanup() {
    val listenerPrefix = VIDEO_TRANSFORMER_CLASS.removeSuffix(";") + "$"
    var hookedCount = 0
    val listenerTypes = mutableListOf<String>()
    classDefForEach { cd ->
        if (cd.type.startsWith(listenerPrefix)) {
            listenerTypes.add(cd.type)
        }
    }
    for (type in listenerTypes) {
        val mutClass = mutableClassDefBy(type)
        for (method in mutClass.methods) {
            if (method.returnType != "V" || AccessFlags.STATIC.isSet(method.accessFlags)) continue
            val isCallback = method.containsCallToMethod(REACT_PROMISE_TYPE, "resolve") ||
                method.containsCallToMethod(REACT_PROMISE_TYPE, "reject")
            if (!isCallback) continue
            if (!method.containsCallToMethod(LOCKET_VIDEO_HELPER_CLASS, "clearVideoRgbMatrix")) {
                method.addInstructions(
                    0,
                    "invoke-static {}, $LOCKET_VIDEO_HELPER_CLASS->clearVideoRgbMatrix()V",
                )
            }
            hookedCount++
        }
    }
    if (hookedCount < 2) {
        throw PatchException("Expected >= 2 VideoTransformer completion/error listener methods, hooked $hookedCount.")
    }
}

/**
 * Hooks Media3's `SpeedChangingAudioProcessor.updateSpeed(float)` right before its second
 * `SonicAudioProcessor.(F)V` call (`setPitch(speed)`) to substitute `1.0f` during speed-shifted
 * Locket exports so 0.5x Slow-Mo and 2x Time-Lapse preserve natural voice pitch.
 */
private fun hookMedia3SpeedAudioPitchPreservation() {
    val audioPrefix = "Landroidx/media3/common/audio/"
    val audioProcessorIface = "Landroidx/media3/common/audio/AudioProcessor;"
    val candidateTypes = mutableListOf<String>()
    classDefForEach { cd ->
        if (cd.type.startsWith(audioPrefix) && cd.interfaces.contains(audioProcessorIface)) {
            candidateTypes.add(cd.type)
        }
    }
    var hookedSites = 0
    for (type in candidateTypes) {
        val mutClass = mutableClassDefBy(type)
        for (method in mutClass.methods) {
            if (AccessFlags.STATIC.isSet(method.accessFlags) || AccessFlags.ABSTRACT.isSet(method.accessFlags)) continue
            if (method.returnType != "V" || method.parameterTypes.size != 1 || method.parameterTypes[0].toString() != "F") continue
            if (method.containsCallToMethod(LOCKET_VIDEO_HELPER_CLASS, "resolveAudioPitchForSpeed")) {
                hookedSites++
                continue
            }
            val paramRawReg = method.localRegisterCount() + 1
            if (paramRawReg !in 0..15) continue
            val insns = method.instructions
            var firstCallTargetClass: String? = null
            var firstCallMethodName: String? = null
            var firstCallIdx = -1
            var secondCallIdx = -1
            for (i in insns.indices) {
                val insn = insns[i]
                if (insn.opcode == Opcode.INVOKE_VIRTUAL && insn is FiveRegisterInstruction && insn is ReferenceInstruction) {
                    val ref = insn.reference as? MethodReference ?: continue
                    if (ref.definingClass.startsWith(audioPrefix) &&
                        ref.returnType == "V" &&
                        ref.parameterTypes.size == 1 &&
                        ref.parameterTypes[0].toString() == "F" &&
                        insn.registerD == paramRawReg
                    ) {
                        if (firstCallIdx < 0) {
                            firstCallIdx = i
                            firstCallTargetClass = ref.definingClass
                            firstCallMethodName = ref.name
                        } else if (ref.definingClass == firstCallTargetClass &&
                            ref.name != firstCallMethodName &&
                            (i - firstCallIdx) <= 4
                        ) {
                            secondCallIdx = i
                            break
                        }
                    }
                }
            }
            if (secondCallIdx > 0) {
                method.addInstructions(
                    secondCallIdx,
                    """
                        invoke-static {p1}, $LOCKET_VIDEO_HELPER_CLASS->resolveAudioPitchForSpeed(F)F
                        move-result p1
                    """.trimIndent(),
                )
                hookedSites++
            }
        }
    }
    if (hookedSites == 0) {
        return
    }
}

private fun registerDynamicMedia3OverlayClasses() {
    val appOnCreate = resolveMainApplicationOnCreateMethod()
    if (appOnCreate.containsCallToMethod(LOCKET_VIDEO_HELPER_CLASS, "registerMedia3OverlaySpec")) {
        return
    }
    val overlayShaderProgramType = overlayShaderProgramFingerprint.classDef.type
    val overlayEffectFingerprint = Fingerprint(
        parameters = listOf("Landroid/content/Context;", "Z"),
        filters = listOf(
            methodCall(definingClass = overlayShaderProgramType, name = "<init>"),
        ),
    )
    val overlayEffectType = overlayEffectFingerprint.classDef.type

    val bitmapOverlayClass = bitmapOverlayTexFingerprint.classDef
    val bitmapOverlayType = bitmapOverlayClass.type
    val factoryMethod = bitmapOverlayClass.methods.singleOrNull { m ->
        AccessFlags.STATIC.isSet(m.accessFlags) &&
            m.parameterTypes.size == 1 &&
            m.parameterTypes[0].toString() == "Landroid/graphics/Bitmap;" &&
            m.returnType == bitmapOverlayType
    } ?: throw PatchException(
        "Could not resolve BitmapOverlay static factory(Bitmap) on $bitmapOverlayType.",
    )

    val overlayJavaName = descriptorToJavaName(overlayEffectType)
    val bitmapOverlayJavaName = descriptorToJavaName(bitmapOverlayType)
    val packedSpec = "$overlayJavaName|$bitmapOverlayJavaName|${factoryMethod.name}"

    appOnCreate.addInstructions(
        appOnCreate.indexAfterSuperCall("onCreate"),
        """
            const-string v0, "$packedSpec"
            invoke-static {v0}, $LOCKET_VIDEO_HELPER_CLASS->registerMedia3OverlaySpec(Ljava/lang/String;)V
        """.trimIndent(),
    )
}

private fun descriptorToJavaName(descriptor: String): String =
    descriptor.removePrefix("L").removeSuffix(";").replace('/', '.')

private fun hookVideoTransformerCropVideo(cropMethod: MutableMethod) {
    val insns = cropMethod.instructions
    val locals = cropMethod.localRegisterCount()
    val inWords = cropMethod.parameterWordCount()
    if (locals < 2 || inWords < 7) {
        throw PatchException(
            "VideoTransformer.cropVideo has unexpected register layout (locals=$locals, inWords=$inWords).",
        )
    }

    // Locate `File.createTempFile(...)` -> `move-result-object vOutputFile`.
    var outputFileRawReg = -1
    for (i in 0 until insns.size - 1) {
        val ref = (insns[i] as? ReferenceInstruction)?.reference as? MethodReference
        if (ref != null && ref.definingClass == FILE_TYPE && ref.name == "createTempFile") {
            val moveInsn = insns[i + 1]
            if (moveInsn.opcode == Opcode.MOVE_RESULT_OBJECT && moveInsn is OneRegisterInstruction) {
                outputFileRawReg = moveInsn.registerA
                break
            }
        }
    }
    if (outputFileRawReg < 0) {
        throw PatchException("Could not locate File.createTempFile output register in VideoTransformer.cropVideo.")
    }

    // Locate the two `double-to-int` conversions producing targetW and targetH.
    val doubleToIntSites = insns.withIndex().filter { it.value.opcode == Opcode.DOUBLE_TO_INT }
    if (doubleToIntSites.size < 2) {
        throw PatchException(
            "Expected >= 2 DOUBLE_TO_INT instructions in VideoTransformer.cropVideo, found ${doubleToIntSites.size}.",
        )
    }
    val targetWRawReg = (doubleToIntSites[0].value as? OneRegisterInstruction)?.registerA
        ?: throw PatchException("Unable to inspect targetW register in VideoTransformer.cropVideo.")
    val targetHRawReg = (doubleToIntSites[1].value as? OneRegisterInstruction)?.registerA
        ?: throw PatchException("Unable to inspect targetH register in VideoTransformer.cropVideo.")
    val insertIndex = doubleToIntSites[1].index + 1

    val uriRawReg = locals + 1 // p1: String uri
    val promiseRawReg = locals + 6 // p6: Promise promise
    val liveLocalRegs = mutableSetOf(outputFileRawReg, targetWRawReg, targetHRawReg)
    for (tailInsn in insns.subList(insertIndex, insns.size)) {
        if (tailInsn is com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction) {
            val cnt = tailInsn.registerCount
            if (cnt >= 1) liveLocalRegs.add(tailInsn.registerC)
            if (cnt >= 2) liveLocalRegs.add(tailInsn.registerD)
            if (cnt >= 3) liveLocalRegs.add(tailInsn.registerE)
            if (cnt >= 4) liveLocalRegs.add(tailInsn.registerF)
            if (cnt >= 5) liveLocalRegs.add(tailInsn.registerG)
        } else if (tailInsn is com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction) {
            for (r in tailInsn.startRegister until tailInsn.startRegister + tailInsn.registerCount) {
                liveLocalRegs.add(r)
            }
        } else if (tailInsn is com.android.tools.smali.dexlib2.iface.instruction.ThreeRegisterInstruction) {
            liveLocalRegs.add(tailInsn.registerB)
            liveLocalRegs.add(tailInsn.registerC)
        } else if (tailInsn is com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction) {
            liveLocalRegs.add(tailInsn.registerB)
            if (!tailInsn.opcode.setsRegister()) liveLocalRegs.add(tailInsn.registerA)
        } else if (tailInsn is com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction) {
            if (!tailInsn.opcode.setsRegister()) liveLocalRegs.add(tailInsn.registerA)
        }
    }
    val scratchRawReg = (0 until locals).firstOrNull { it !in liveLocalRegs }
        ?: (0 until locals).firstOrNull { it != outputFileRawReg && it != targetWRawReg && it != targetHRawReg }
        ?: throw PatchException(
            "No spare local scratch register in VideoTransformer.cropVideo (locals=$locals, live=$liveLocalRegs).",
        )

    val argRegs = listOf(uriRawReg, outputFileRawReg, targetWRawReg, targetHRawReg, promiseRawReg)
    if (argRegs.any { it > 15 } || scratchRawReg > 15) {
        throw PatchException("VideoTransformer.cropVideo register indices exceed 4-bit invoke limit: $argRegs.")
    }

    val uriName = cropMethod.smaliRegisterName(uriRawReg)
    val outFileName = cropMethod.smaliRegisterName(outputFileRawReg)
    val wName = cropMethod.smaliRegisterName(targetWRawReg)
    val hName = cropMethod.smaliRegisterName(targetHRawReg)
    val promiseName = cropMethod.smaliRegisterName(promiseRawReg)
    val scratchName = cropMethod.smaliRegisterName(scratchRawReg)

    // 1. Insert ThreadLocal cleanup before every original `return-void` (descending index order).
    val returnIndices = insns.withIndex()
        .filter { it.value.opcode == Opcode.RETURN_VOID }
        .map { it.index }
        .sortedDescending()
    for (retIdx in returnIndices) {
        cropMethod.addInstructions(
            retIdx,
            "invoke-static {}, $LOCKET_VIDEO_HELPER_CLASS->clearTargetVideoBitrate()V",
        )
    }

    // 2. Insert passthrough / adaptive-bitrate staging right after the two DOUBLE_TO_INT ops,
    //    accounting for any original `return-void` instructions strictly before `insertIndex`.
    val adjustedInsertIndex = insertIndex + returnIndices.count { it < insertIndex }
    cropMethod.addInstructions(
        adjustedInsertIndex,
        """
            invoke-static {$uriName, $outFileName, $wName, $hName, $promiseName}, $LOCKET_VIDEO_HELPER_CLASS->tryPassthroughOrPrepareTranscode($STRING_TYPE$FILE_TYPE${"II"}$OBJECT_TYPE)Z
            move-result $scratchName
            if-eqz $scratchName, :cond_continue_transcode
            invoke-static {}, $LOCKET_VIDEO_HELPER_CLASS->clearTargetVideoBitrate()V
            return-void
            :cond_continue_transcode
        """.trimIndent(),
    )

    hookVideoTransformerH264Output(cropMethod)
}

/** Forces uploaded transcodes to AVC so HEVC inputs are encoded in Locket-compatible format. */
private fun hookVideoTransformerH264Output(cropMethod: MutableMethod) {
    if (cropMethod.containsCallToMethod(LOCKET_VIDEO_HELPER_CLASS, "forceH264OutputMimeType")) {
        return
    }

    val constructedMedia3Types = cropMethod.instructions.mapNotNull { instruction ->
        if (instruction.opcode != Opcode.NEW_INSTANCE) return@mapNotNull null
        ((instruction as? ReferenceInstruction)?.reference as? TypeReference)?.type
            ?.takeIf { it.startsWith(MEDIA3_TRANSFORMER_PACKAGE_PREFIX) }
    }.toSet()

    val contextConstructedTypes = constructedMedia3Types.filter { type ->
        cropMethod.instructions.any { instruction ->
            val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
            reference != null &&
                (instruction.opcode == Opcode.INVOKE_DIRECT || instruction.opcode == Opcode.INVOKE_DIRECT_RANGE) &&
                reference.definingClass == type && reference.name == "<init>" &&
                ANDROID_CONTEXT_TYPE in reference.parameterTypes
        }
    }

    val builderCandidates = contextConstructedTypes.mapNotNull { type ->
        val builderClass = runCatching { mutableClassDefBy(type) }.getOrNull() ?: return@mapNotNull null
        val buildMethods = builderClass.methods.filter { method ->
            !AccessFlags.STATIC.isSet(method.accessFlags) &&
                AccessFlags.PUBLIC.isSet(method.accessFlags) &&
                method.parameterTypes.isEmpty() &&
                method.returnType != type &&
                method.returnType.startsWith(MEDIA3_TRANSFORMER_PACKAGE_PREFIX)
        }
        val videoMimeSetterExists = builderClass.methods.any { method ->
            !AccessFlags.STATIC.isSet(method.accessFlags) &&
                AccessFlags.PUBLIC.isSet(method.accessFlags) &&
                method.parameterTypes.singleOrNull()?.toString() == STRING_TYPE &&
                method.returnType == type &&
                (method.name == "setVideoMimeType" || runCatching {
                    method.instructions.any { instruction ->
                        val string = (instruction as? ReferenceInstruction)?.reference as? StringReference
                        instruction.opcode == Opcode.CONST_STRING &&
                            string?.string?.contains(VIDEO_MIME_VALIDATION_MESSAGE) == true
                    }
                }.getOrDefault(false))
        }
        if (!videoMimeSetterExists || buildMethods.isEmpty()) return@mapNotNull null

        val buildCalls = cropMethod.instructions.withIndex().filter { (_, instruction) ->
            val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
            reference != null && buildMethods.any { method ->
                reference.definingClass == method.definingClass &&
                    reference.name == method.name &&
                    reference.parameterTypes == method.parameterTypes &&
                    reference.returnType == method.returnType
            }
        }
        if (buildCalls.size == 1) Triple(type, buildMethods, buildCalls.single()) else null
    }

    if (builderCandidates.size != 1) {
        throw PatchException(
            "Expected one R8-resilient Media3 Transformer.Builder build site in VideoTransformer.cropVideo, " +
                "found ${builderCandidates.size} candidates (constructed=${contextConstructedTypes.joinToString()}).",
        )
    }

    val (builderType, _, buildCall) = builderCandidates.single()
    val (buildIndex, buildInstruction) = buildCall
    val builderRegister = when (buildInstruction) {
        is FiveRegisterInstruction -> buildInstruction.registerC
        is RegisterRangeInstruction -> buildInstruction.startRegister
        else -> throw PatchException("Unsupported invoke shape for Media3 Transformer.Builder $builderType build().")
    }
    cropMethod.addInstructions(
        buildIndex,
        "invoke-static/range {${cropMethod.smaliRegisterName(builderRegister)} .. " +
            "${cropMethod.smaliRegisterName(builderRegister)}}, " +
            "$LOCKET_VIDEO_HELPER_CLASS->forceH264OutputMimeType($OBJECT_TYPE)V",
    )
}

private fun hookMedia3DefaultEncoderFactory() {
    val vesToStringMethod = videoEncoderSettingsToStringFingerprint.method
    val vesClassType = vesToStringMethod.definingClass
    val vesClass = mutableClassDefBy(vesClassType)

    // 1. Identify bitrate field on VideoEncoderSettings directly from `toString()` after "VideoEncoderSettings{bitrate=".
    val vesBitrateField = findBitrateFieldFromToString(vesToStringMethod, vesClassType)

    // 2. Resolve VideoEncoderSettings$Builder from `<clinit>`'s `new-instance`.
    val clinitMethod = vesClass.methods.firstOrNull { it.name == "<clinit>" }
        ?: throw PatchException("Could not locate <clinit> on $vesClassType.")
    val vesBuilderPrefix = vesClassType.removeSuffix(";") + "$"
    val vesBuilderType = clinitMethod.instructions
        .asSequence()
        .filter { it.opcode == Opcode.NEW_INSTANCE }
        .mapNotNull { ((it as? ReferenceInstruction)?.reference as? TypeReference)?.type }
        .firstOrNull { it.startsWith(vesBuilderPrefix) }
        ?: throw PatchException("Could not resolve VideoEncoderSettings Builder class from $vesClassType.<clinit>.")

    val vesBuilderClass = mutableClassDefBy(vesBuilderType)

    // 3. Identify bitrate field on Builder via `<init>(VideoEncoderSettings)V` copying `ves.<bitrate> -> builder.<field>`.
    val builderCopyCtor = vesBuilderClass.methods.firstOrNull { method ->
        method.name == "<init>" &&
            method.parameterTypes.size == 1 &&
            method.parameterTypes[0].toString() == vesClassType
    } ?: throw PatchException("Could not locate copy constructor $vesBuilderType.<init>($vesClassType).")
    val builderBitrateField = findBuilderBitrateField(builderCopyCtor, vesClassType, vesBitrateField, vesBuilderType)

    // 4. Identify `setBitrate(I)Builder` and `build()VideoEncoderSettings` on Builder.
    val setBitrateCandidates = vesBuilderClass.virtualMethods.filter { method ->
        method.returnType == vesBuilderType &&
            method.parameterTypes.size == 1 &&
            method.parameterTypes[0].toString() == "I" &&
            method.writesInstanceField(vesBuilderType, builderBitrateField)
    }
    if (setBitrateCandidates.size != 1) {
        throw PatchException(
            "Expected 1 setBitrate(I) method on $vesBuilderType writing '$builderBitrateField', found ${setBitrateCandidates.size}.",
        )
    }
    val setBitrateName = setBitrateCandidates.single().name

    val buildCandidates = vesBuilderClass.virtualMethods.filter { method ->
        method.returnType == vesClassType && method.parameterTypes.isEmpty()
    }
    if (buildCandidates.size != 1) {
        throw PatchException(
            "Expected 1 build() method on $vesBuilderType returning $vesClassType, found ${buildCandidates.size}.",
        )
    }
    val buildMethodName = buildCandidates.single().name

    // 5. Resolve DefaultEncoderFactory, its `VideoEncoderSettings` field, and `<init>(Builder)V`.
    val defClassType = defaultEncoderFactoryAnchorFingerprint.method.definingClass
    val defClass = mutableClassDefBy(defClassType)

    val settingsFields = defClass.fields.filter { it.type == vesClassType }
    if (settingsFields.size != 1) {
        throw PatchException(
            "Expected 1 $vesClassType field on $defClassType, found ${settingsFields.size}.",
        )
    }
    val settingsFieldName = settingsFields.single().name

    val defBuilderPrefix = defClassType.removeSuffix(";") + "$"
    val defCtorCandidates = defClass.methods.filter { method ->
        method.name == "<init>" &&
            method.parameterTypes.size == 1 &&
            method.parameterTypes[0].toString().startsWith(defBuilderPrefix)
    }
    if (defCtorCandidates.size != 1) {
        throw PatchException(
            "Expected 1 <init>(Builder) constructor on $defClassType, found ${defCtorCandidates.size}.",
        )
    }
    val defCtor = defCtorCandidates.single()
    if (defCtor.containsCallTo(LOCKET_VIDEO_HELPER_CLASS)) {
        return
    }

    val locals = defCtor.localRegisterCount()
    val totalRegs = defCtor.implementation?.registerCount ?: 0
    if (locals < 1 || totalRegs < 3 || totalRegs > 16) {
        throw PatchException(
            "$defClassType.<init>(Builder) has unsupported register layout (locals=$locals, totalRegs=$totalRegs).",
        )
    }

    val returnIdx = defCtor.instructions.indexOfLast { it.opcode == Opcode.RETURN_VOID }
    if (returnIdx < 0 || app.zaxor.patches.shared.isParamRegisterClobbered(defCtor, 0)) {
        throw PatchException("Expected un-clobbered p0 + return-void in $defClassType.<init>(Builder).")
    }

    // Right before `return-void`, both `v0` (local) and `p1` (Builder param, never read after return)
    // are dead and <= 15; `p0` is `this` whose `final` VideoEncoderSettings field may be assigned in `<init>`.
    defCtor.addInstructions(
        returnIdx,
        """
            invoke-static {}, $LOCKET_VIDEO_HELPER_CLASS->consumeTargetVideoBitrateBps()I
            move-result p1
            if-lez p1, :cond_keep_stock_bitrate
            new-instance v0, $vesBuilderType
            invoke-direct {v0}, $vesBuilderType-><init>()V
            invoke-virtual {v0, p1}, $vesBuilderType->$setBitrateName(I)$vesBuilderType
            invoke-virtual {v0}, $vesBuilderType->$buildMethodName()$vesClassType
            move-result-object v0
            iput-object v0, p0, $defClassType->$settingsFieldName:$vesClassType
            :cond_keep_stock_bitrate
        """.trimIndent(),
    )
}

private fun findBitrateFieldFromToString(toStringMethod: MutableMethod, vesClassType: String): String {
    val insns = toStringMethod.instructions
    var seenAnchor = false
    for (insn in insns) {
        val ref = (insn as? ReferenceInstruction)?.reference
        if (!seenAnchor) {
            if (ref is StringReference && ref.string == "VideoEncoderSettings{bitrate=") {
                seenAnchor = true
            }
        } else if (insn.opcode == Opcode.IGET && ref is FieldReference && ref.definingClass == vesClassType) {
            return ref.name
        }
    }
    throw PatchException("Could not resolve bitrate field from $vesClassType.toString().")
}

private fun findBuilderBitrateField(
    copyCtor: MutableMethod,
    vesClassType: String,
    vesBitrateField: String,
    vesBuilderType: String,
): String {
    val insns = copyCtor.instructions
    var seenRead = false
    for (insn in insns) {
        val ref = (insn as? ReferenceInstruction)?.reference as? FieldReference ?: continue
        if (!seenRead) {
            if (insn.opcode == Opcode.IGET && ref.definingClass == vesClassType && ref.name == vesBitrateField) {
                seenRead = true
            }
        } else if (insn.opcode == Opcode.IPUT && ref.definingClass == vesBuilderType && ref.type == "I") {
            return ref.name
        }
    }
    throw PatchException(
        "Could not resolve Builder bitrate field in $vesBuilderType.<init>($vesClassType).",
    )
}

private fun MutableMethod.writesInstanceField(ownerType: String, fieldName: String): Boolean =
    instructions.any { insn ->
        insn.opcode == Opcode.IPUT &&
            ((insn as? ReferenceInstruction)?.reference as? FieldReference)?.let { ref ->
                ref.definingClass == ownerType && ref.name == fieldName
            } == true
    }

private fun MutableMethod.containsCallTo(targetClass: String): Boolean =
    instructions.any { insn ->
        ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.definingClass == targetClass
    }

private fun MutableMethod.containsCallToMethod(targetClass: String, methodName: String): Boolean =
    instructions.any { insn ->
        val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
        ref != null && ref.definingClass == targetClass && ref.name == methodName
    }
