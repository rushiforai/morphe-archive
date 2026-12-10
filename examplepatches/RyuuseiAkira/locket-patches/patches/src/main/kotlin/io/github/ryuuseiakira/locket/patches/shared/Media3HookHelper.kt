// patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/shared/Media3HookHelper.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Dynamic DEX hooks for VideoTransformer, Media3 DefaultEncoderFactory & No-Crop video layout
// Media3 Presentation No-Crop layout hook adapted with GPL-3.0 attribution from k4z3x0r/kazexor-patches.

package io.github.ryuuseiakira.locket.patches.shared

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

private const val VIDEO_TRANSFORMER_CLASS = "Lcom/locket/Locket/VideoTransformer;"
private const val STRING_TYPE = "Ljava/lang/String;"
private const val FILE_TYPE = "Ljava/io/File;"
private const val OBJECT_TYPE = "Ljava/lang/Object;"
private const val REACT_PROMISE_TYPE = "Lcom/facebook/react/bridge/Promise;"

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
 * Idempotent DEX hook installer shared by `HighQualityMediaPatch`,
 * `VideoToolkitPatch`, and `NoCropGalleryFitPatch`:
 *
 * 1. Hooks `VideoTransformer.cropVideo` right after `File.createTempFile` + both `DOUBLE_TO_INT`
 *    conversions to call `LocketVideoHelper.tryPassthroughOrPrepareTranscode(...)` (returning early
 *    when lossless square passthrough handled the video), resolves macroblock-aligned adaptive
 *    target dimensions via `resolveTranscodeWidth(I)I` / `resolveTranscodeHeight(I)I`, and calls
 *    `clearTargetVideoBitrate()` on every normal/catch exit path.
 * 2. Hooks `VideoTransformer`'s completion listener (`onCompleted` / `onError`) to report the
 *    finished `.mp4` output file to `LocketVideoHelper.onTranscodeCompletedOrRetry(File, Object, Object)Z`
 *    (returning early when a 1-shot VBR overshoot rescue pass is scheduled) and to clean up session
 *    state via `LocketVideoHelper.onTranscodeFailed(File)V` on export errors.
 * 3. Dynamically resolves Media3's obfuscated `VideoEncoderSettings`, its `Builder`, its `setBitrate(I)`
 *    and `build()` methods, and `DefaultEncoderFactory.<init>(Builder)` without hardcoding any R8
 *    names, injecting an adaptive bitrate override right before `DefaultEncoderFactory.<init>` returns.
 */
internal fun installVideoTransformerAndEncoderHooks() {
    val cropMethod = cropVideoFingerprint.method
    if (cropMethod.containsCallToMethod(LOCKET_VIDEO_HELPER_CLASS, "tryPassthroughOrPrepareTranscode")) {
        return
    }

    val listenerPrefix = VIDEO_TRANSFORMER_CLASS.removeSuffix(";") + "$"
    val listenerTypes = cropMethod.instructions
        .asSequence()
        .filter { it.opcode == Opcode.NEW_INSTANCE }
        .mapNotNull { ((it as? ReferenceInstruction)?.reference as? TypeReference)?.type }
        .filter { it.startsWith(listenerPrefix) }
        .distinct()
        .toList()
    if (listenerTypes.size != 1) {
        throw PatchException(
            "Expected 1 VideoTransformer completion listener class in cropVideo, found ${listenerTypes.size}.",
        )
    }
    val listenerType = listenerTypes.single()

    hookVideoTransformerCropVideo(cropMethod)
    hookVideoTransformerCompletionListener(listenerType)
    hookMedia3DefaultEncoderFactory()
}

/**
 * Idempotent Media3 No-Crop video layout hook installer (adapted with GPL-3.0 attribution from
 * k4z3x0r/kazexor-patches):
 * 1. Ensures `VideoTransformer.cropVideo` has audio-preserving passthrough/staging hooks installed.
 * 2. Wraps `Presentation.createForWidthAndHeight(w, h, layout)` layout arg via
 *    `LocketVideoHelper.resolveVideoLayout(I)I` (switching to `LAYOUT_SCALE_TO_FIT (0)` when
 *    Video No-Crop Fit is enabled).
 */
internal fun installVideoNoCropHook() {
    installVideoTransformerAndEncoderHooks()

    val cropMethod = cropVideoFingerprint.method
    if (!cropMethod.containsCallToMethod(LOCKET_VIDEO_HELPER_CLASS, "resolveVideoLayout")) {
        hookCropVideoNoCropLayout(cropMethod)
    }
}

/**
 * Idempotent Media3 Video Speed & Mute Export hook installer:
 * 1. Ensures `VideoTransformer.cropVideo` has passthrough/staging hooks installed.
 * 2. Dynamically discovers Media3's obfuscated `EditedMediaItem`, its `removeAudio:Z` field
 *    (from `toJson()` `"removeAudio"`), and its `SpeedProvider` interface (`(J)F` + `(J)J`).
 * 3. Registers `<SpeedProviderIface>|<getSpeedMethod>|<nextChangeMethod>` in `MainApplication.onCreate`.
 * 4. Hooks `EditedMediaItem.<init>` right before `iput-boolean removeAudio` and
 *    `iput-object speedProvider` via `LocketVideoHelper.resolveRemoveAudio(Z)Z` and
 *    `LocketVideoHelper.resolveSpeedProvider(Object)Object`.
 */
internal fun installVideoSpeedAndMuteHooks() {
    installVideoTransformerAndEncoderHooks()

    val editedCtor = editedMediaItemCtorFingerprint.method
    if (editedCtor.containsCallToMethod(LOCKET_VIDEO_HELPER_CLASS, "resolveSpeedProvider")) {
        return
    }
    val editedClassType = editedCtor.definingClass

    // 1. Dynamically resolve `removeAudio:Z` field from `EditedMediaItem.toJson()`.
    val jsonMethod = editedMediaItemJsonFingerprint.method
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

    // 2. Locate `iput-boolean removeAudio` and `iput-object speedProvider` inside `EditedMediaItem.<init>`.
    val insns = editedCtor.instructions
    var removeAudioPutIdx = -1
    var removeAudioValRawReg = -1
    var removeAudioObjRawReg = -1
    var speedPutIdx = -1
    var speedValRawReg = -1
    var speedObjRawReg = -1
    var speedFieldName: String? = null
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
            removeAudioObjRawReg = insn.registerB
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
            speedObjRawReg = insn.registerB
            speedFieldName = ref.name
            speedIfaceType = ref.type
            speedGetMethodName = getSpeedM.name
            speedNextMethodName = nextChangeM.name
        }
    }

    if (removeAudioPutIdx < 0 || removeAudioValRawReg !in 0..15 || removeAudioObjRawReg !in 0..15) {
        throw PatchException("Could not locate valid iput-boolean $resolvedRemoveAudioField in $editedClassType.<init>.")
    }
    val resolvedSpeedIface = speedIfaceType
        ?: throw PatchException("Could not locate SpeedProvider interface field in $editedClassType.<init>.")
    val resolvedSpeedField = speedFieldName
        ?: throw PatchException("Could not locate SpeedProvider field name in $editedClassType.<init>.")
    if (speedPutIdx < 0 || speedValRawReg !in 0..15 || speedObjRawReg !in 0..15 || speedGetMethodName == null || speedNextMethodName == null) {
        throw PatchException("Invalid SpeedProvider hook site in $editedClassType.<init> (idx=$speedPutIdx, reg=$speedValRawReg).")
    }

    // 3. Register `<SpeedProviderIface>|<getSpeed>|<nextChange>` once in MainApplication.onCreate.
    val appOnCreate = mainApplicationOnCreateFingerprint.method
    if (!appOnCreate.containsCallToMethod(LOCKET_VIDEO_HELPER_CLASS, "registerMedia3SpeedProviderSpec")) {
        if (appOnCreate.localRegisterCount() < 1) {
            throw PatchException("MainApplication.onCreate has no spare local register for registerMedia3SpeedProviderSpec.")
        }
        val javaIface = resolvedSpeedIface.substring(1, resolvedSpeedIface.length - 1).replace('/', '.')
        val packedSpec = "$javaIface|$speedGetMethodName|$speedNextMethodName"
        appOnCreate.addInstructions(
            appOnCreate.indexAfterSettingsInitOrSuper(),
            """
                const-string v0, "$packedSpec"
                invoke-static {v0}, $LOCKET_VIDEO_HELPER_CLASS->registerMedia3SpeedProviderSpec(Ljava/lang/String;)V
            """.trimIndent(),
        )
    }

    // 4. Plan liveness-safe hooks for both iput sites before mutating, then apply bottom-up.
    data class FieldPutHook(val idx: Int, val replacementIput: String?, val hookSmali: String)

    val removeRegName = editedCtor.smaliRegisterName(removeAudioValRawReg)
    val removeObjName = editedCtor.smaliRegisterName(removeAudioObjRawReg)
    val removeLive = editedCtor.isRegisterReadFrom(removeAudioPutIdx + 1, removeAudioValRawReg) ||
        removeAudioValRawReg == removeAudioObjRawReg
    val removeHook = if (!removeLive) {
        FieldPutHook(
            idx = removeAudioPutIdx,
            replacementIput = null,
            hookSmali = """
                invoke-static {$removeRegName}, $LOCKET_VIDEO_HELPER_CLASS->resolveRemoveAudio(Z)Z
                move-result $removeRegName
            """.trimIndent(),
        )
    } else {
        val deadReg = editedCtor.findDeadLocalRegister(
            startIndex = removeAudioPutIdx,
            excludedRegs = setOf(removeAudioObjRawReg, removeAudioValRawReg),
            maxRegisterExclusive = 16,
        ) ?: throw PatchException(
            "removeAudio register r$removeAudioValRawReg is live after iput-boolean in $editedClassType.<init> and no dead local < 16 is available.",
        )
        val deadName = editedCtor.smaliRegisterName(deadReg)
        FieldPutHook(
            idx = removeAudioPutIdx,
            replacementIput = "iput-boolean $deadName, $removeObjName, $editedClassType->$resolvedRemoveAudioField:Z",
            hookSmali = """
                invoke-static {$removeRegName}, $LOCKET_VIDEO_HELPER_CLASS->resolveRemoveAudio(Z)Z
                move-result $deadName
            """.trimIndent(),
        )
    }

    val speedRegName = editedCtor.smaliRegisterName(speedValRawReg)
    val speedObjName = editedCtor.smaliRegisterName(speedObjRawReg)
    val speedLive = editedCtor.isRegisterReadFrom(speedPutIdx + 1, speedValRawReg) ||
        speedValRawReg == speedObjRawReg
    val speedHook = if (!speedLive) {
        FieldPutHook(
            idx = speedPutIdx,
            replacementIput = null,
            hookSmali = """
                invoke-static {$speedRegName}, $LOCKET_VIDEO_HELPER_CLASS->resolveSpeedProvider(Ljava/lang/Object;)Ljava/lang/Object;
                move-result-object $speedRegName
                check-cast $speedRegName, $resolvedSpeedIface
            """.trimIndent(),
        )
    } else {
        val deadReg = editedCtor.findDeadLocalRegister(
            startIndex = speedPutIdx,
            excludedRegs = setOf(speedObjRawReg, speedValRawReg),
            maxRegisterExclusive = 16,
        ) ?: throw PatchException(
            "speedProvider register r$speedValRawReg is live after iput-object in $editedClassType.<init> and no dead local < 16 is available.",
        )
        val deadName = editedCtor.smaliRegisterName(deadReg)
        FieldPutHook(
            idx = speedPutIdx,
            replacementIput = "iput-object $deadName, $speedObjName, $editedClassType->$resolvedSpeedField:$resolvedSpeedIface",
            hookSmali = """
                invoke-static {$speedRegName}, $LOCKET_VIDEO_HELPER_CLASS->resolveSpeedProvider(Ljava/lang/Object;)Ljava/lang/Object;
                move-result-object $deadName
                check-cast $deadName, $resolvedSpeedIface
            """.trimIndent(),
        )
    }

    for (hook in listOf(removeHook, speedHook).sortedByDescending { it.idx }) {
        if (hook.replacementIput != null) {
            editedCtor.replaceInstruction(hook.idx, hook.replacementIput)
        }
        editedCtor.hookBeforeInstructionPreservingLabels(hook.idx, hook.hookSmali)
    }
}

private fun hookCropVideoNoCropLayout(cropMethod: MutableMethod) {
    val insns = cropMethod.instructions
    val lastDoubleToIntIdx = insns.indexOfLast { it.opcode == Opcode.DOUBLE_TO_INT }
    if (lastDoubleToIntIdx < 0) {
        throw PatchException("Expected DOUBLE_TO_INT instructions before Presentation call in VideoTransformer.cropVideo.")
    }

    // Find Presentation.createForWidthAndHeight(int, int, int) -> Presentation static call after DOUBLE_TO_INT.
    var presIdx = -1
    var wRawReg = -1
    var hRawReg = -1
    var layoutRawReg = -1
    var presMethodRef: MethodReference? = null
    for (i in (lastDoubleToIntIdx + 1) until insns.size) {
        val insn = insns[i]
        if (insn.opcode == Opcode.INVOKE_STATIC && insn is FiveRegisterInstruction && insn is ReferenceInstruction) {
            val ref = insn.reference as? MethodReference ?: continue
            if (ref.parameterTypes.size == 3 &&
                ref.parameterTypes.all { it.toString() == "I" } &&
                ref.returnType.startsWith("L") &&
                ref.returnType == ref.definingClass
            ) {
                presIdx = i
                wRawReg = insn.registerC
                hRawReg = insn.registerD
                layoutRawReg = insn.registerE
                presMethodRef = ref
                break
            }
        }
    }
    if (presIdx < 0 || layoutRawReg < 0 || layoutRawReg > 15 || wRawReg !in 0..15 || hRawReg !in 0..15 || presMethodRef == null) {
        throw PatchException(
            "Could not locate Media3 Presentation(III) call in VideoTransformer.cropVideo (idx=$presIdx, reg=$layoutRawReg).",
        )
    }

    val layoutReadLater = cropMethod.isRegisterReadFrom(presIdx + 1, layoutRawReg)
    val mustPreserveLayoutReg = layoutReadLater || layoutRawReg == wRawReg || layoutRawReg == hRawReg
    val deadLayoutScratchReg = if (mustPreserveLayoutReg) {
        cropMethod.findDeadLocalRegister(
            startIndex = presIdx,
            excludedRegs = setOf(wRawReg, hRawReg, layoutRawReg),
            maxRegisterExclusive = 16,
        ) ?: throw PatchException(
            "Layout register r$layoutRawReg must be preserved across Presentation(III) and no dead local < 16 is available in VideoTransformer.cropVideo.",
        )
    } else {
        -1
    }

    val layoutName = cropMethod.smaliRegisterName(layoutRawReg)
    if (!mustPreserveLayoutReg) {
        cropMethod.hookBeforeInstructionPreservingLabels(
            presIdx,
            """
                invoke-static {$layoutName}, $LOCKET_VIDEO_HELPER_CLASS->resolveVideoLayout(I)I
                move-result $layoutName
            """.trimIndent(),
        )
    } else {
        val wName = cropMethod.smaliRegisterName(wRawReg)
        val hName = cropMethod.smaliRegisterName(hRawReg)
        val deadName = cropMethod.smaliRegisterName(deadLayoutScratchReg)
        cropMethod.replaceInstruction(
            presIdx,
            "invoke-static {$wName, $hName, $deadName}, ${presMethodRef.definingClass}->${presMethodRef.name}(III)${presMethodRef.returnType}",
        )
        cropMethod.hookBeforeInstructionPreservingLabels(
            presIdx,
            """
                invoke-static {$layoutName}, $LOCKET_VIDEO_HELPER_CLASS->resolveVideoLayout(I)I
                move-result $deadName
            """.trimIndent(),
        )
    }
}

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
    val liveLocalRegs = setOf(outputFileRawReg, targetWRawReg, targetHRawReg)
    val scratchRawReg = cropMethod.findDeadLocalRegister(
        startIndex = insertIndex,
        excludedRegs = liveLocalRegs,
        maxRegisterExclusive = locals,
    ) ?: throw PatchException(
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

    // 1. Insert ThreadLocal cleanup before every original `return-void` (preserving incoming labels).
    val returnIndices = cropMethod.hookBeforeAllReturns(Opcode.RETURN_VOID) { _, _ ->
        "invoke-static {}, $LOCKET_VIDEO_HELPER_CLASS->clearTargetVideoBitrate()V"
    }

    // 2. Insert passthrough / adaptive-bitrate & resolution staging right after the two DOUBLE_TO_INT ops.
    val adjustedInsertIndex = insertIndex + returnIndices.count { it < insertIndex }
    cropMethod.hookBeforeInstructionPreservingLabels(
        adjustedInsertIndex,
        """
            invoke-static {$uriName, $outFileName, $wName, $hName, $promiseName}, $LOCKET_VIDEO_HELPER_CLASS->tryPassthroughOrPrepareTranscode($STRING_TYPE$FILE_TYPE${"II"}$OBJECT_TYPE)Z
            move-result $scratchName
            if-eqz $scratchName, :cond_continue_transcode
            invoke-static {}, $LOCKET_VIDEO_HELPER_CLASS->clearTargetVideoBitrate()V
            return-void
            :cond_continue_transcode
            invoke-static {$wName}, $LOCKET_VIDEO_HELPER_CLASS->resolveTranscodeWidth(I)I
            move-result $wName
            invoke-static {$hName}, $LOCKET_VIDEO_HELPER_CLASS->resolveTranscodeHeight(I)I
            move-result $hName
        """.trimIndent(),
    )
}

private fun hookVideoTransformerCompletionListener(listenerType: String) {
    val listenerClass = mutableClassDefBy(listenerType)

    val outputFileFields = listenerClass.fields.filter { field ->
        !AccessFlags.STATIC.isSet(field.accessFlags) && field.type == FILE_TYPE
    }
    if (outputFileFields.size != 1) {
        throw PatchException(
            "Expected 1 $FILE_TYPE instance field on $listenerType, found ${outputFileFields.size}.",
        )
    }
    val outputFileField = outputFileFields.single()

    val promiseFields = listenerClass.fields.filter { field ->
        !AccessFlags.STATIC.isSet(field.accessFlags) && field.type == REACT_PROMISE_TYPE
    }
    if (promiseFields.size != 1) {
        throw PatchException(
            "Expected 1 $REACT_PROMISE_TYPE instance field on $listenerType, found ${promiseFields.size}.",
        )
    }
    val promiseField = promiseFields.single()

    val transformerFields = listenerClass.fields.filter { field ->
        !AccessFlags.STATIC.isSet(field.accessFlags) && field.type == VIDEO_TRANSFORMER_CLASS
    }
    if (transformerFields.size != 1) {
        throw PatchException(
            "Expected 1 $VIDEO_TRANSFORMER_CLASS instance field on $listenerType, found ${transformerFields.size}.",
        )
    }
    val transformerField = transformerFields.single()

    val onCompletedCandidates = listenerClass.virtualMethods.filter { method ->
        method.returnType == "V" &&
            method.parameterTypes.size == 2 &&
            method.implementation != null &&
            method.invokesPromiseResolve()
    }
    if (onCompletedCandidates.size != 1) {
        throw PatchException(
            "Expected 1 completion method invoking Promise.resolve(Object) on $listenerType, found ${onCompletedCandidates.size}.",
        )
    }
    val onCompleted = onCompletedCandidates.single()
    if (!onCompleted.containsCallToMethod(LOCKET_VIDEO_HELPER_CLASS, "onTranscodeCompletedOrRetry")) {
        val locals = onCompleted.localRegisterCount()
        val p0RawReg = locals
        if (locals < 3 || p0RawReg > 15) {
            throw PatchException(
                "$listenerType->${onCompleted.name} has unsupported register layout (locals=$locals, p0RawReg=$p0RawReg).",
            )
        }
        onCompleted.addInstructions(
            0,
            """
                iget-object v0, p0, $listenerType->${outputFileField.name}:$FILE_TYPE
                iget-object v1, p0, $listenerType->${transformerField.name}:$VIDEO_TRANSFORMER_CLASS
                iget-object v2, p0, $listenerType->${promiseField.name}:$REACT_PROMISE_TYPE
                invoke-static {v0, v1, v2}, $LOCKET_VIDEO_HELPER_CLASS->onTranscodeCompletedOrRetry($FILE_TYPE$OBJECT_TYPE$OBJECT_TYPE)Z
                move-result v0
                if-eqz v0, :cond_continue_resolve
                return-void
                :cond_continue_resolve
            """.trimIndent(),
        )
    }

    val onErrorCandidates = listenerClass.virtualMethods.filter { method ->
        method.returnType == "V" &&
            method.parameterTypes.size == 3 &&
            method.implementation != null
    }
    if (onErrorCandidates.size != 1) {
        throw PatchException(
            "Expected 1 3-arg void onError method on $listenerType, found ${onErrorCandidates.size}.",
        )
    }
    val onError = onErrorCandidates.single()
    if (!onError.containsCallToMethod(LOCKET_VIDEO_HELPER_CLASS, "onTranscodeFailed")) {
        val locals = onError.localRegisterCount()
        val p0RawReg = locals
        // At method entry (index 0), local v0 (0 < locals) is uninitialized/dead before the
        // original body defines it; fall back to 0-arg onTranscodeFailed()V if register limits fail.
        if (locals >= 1 && p0RawReg <= 15) {
            onError.addInstructions(
                0,
                """
                    iget-object v0, p0, $listenerType->${outputFileField.name}:$FILE_TYPE
                    invoke-static {v0}, $LOCKET_VIDEO_HELPER_CLASS->onTranscodeFailed($FILE_TYPE)V
                """.trimIndent(),
            )
        } else {
            onError.addInstructions(
                0,
                "invoke-static {}, $LOCKET_VIDEO_HELPER_CLASS->onTranscodeFailed()V",
            )
        }
    }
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
    val helperName = "lp\$applyBitrateOverride"
    if (defCtor.containsCallToMethod(defClassType, helperName) || defCtor.containsCallTo(LOCKET_VIDEO_HELPER_CLASS)) {
        return
    }

    // Synthesize a private static helper on DefaultEncoderFactory that preserves all existing
    // VideoEncoderSettings fields (`bitrateMode`, `profile`, `level`, `iFrameIntervalSeconds`) via
    // `buildUpon()` or `builderCopyCtor`, keeping `iput-object` on the final field inside `<init>`
    // with only a verified-dead local register and NEVER overwriting `p1` (Builder object).
    val buildUponMethod = vesClass.virtualMethods.singleOrNull { method ->
        !AccessFlags.STATIC.isSet(method.accessFlags) &&
            method.parameterTypes.isEmpty() &&
            method.returnType == vesBuilderType
    }
    if (buildUponMethod == null) {
        builderCopyCtor.ensurePublic()
    }
    val defaultBuilderCtor = vesBuilderClass.methods.firstOrNull { method ->
        method.name == "<init>" && method.parameterTypes.isEmpty()
    }
    defaultBuilderCtor?.ensurePublic()
    val hasDefaultBuilderCtor = defaultBuilderCtor != null

    val cloneExistingSmali = if (buildUponMethod != null) {
        """
            invoke-virtual {p0}, $vesClassType->${buildUponMethod.name}()$vesBuilderType
            move-result-object v1
        """.trimIndent()
    } else {
        """
            new-instance v1, $vesBuilderType
            invoke-direct {v1, p0}, $vesBuilderType-><init>($vesClassType)V
        """.trimIndent()
    }
    val helperBodySmali = if (hasDefaultBuilderCtor) {
        """
            invoke-static {}, $LOCKET_VIDEO_HELPER_CLASS->consumeTargetVideoBitrateBps()I
            move-result v0
            if-lez v0, :cond_keep_stock_bitrate
            if-eqz p0, :cond_default_builder
            $cloneExistingSmali
            goto :cond_apply_bitrate
            :cond_default_builder
            new-instance v1, $vesBuilderType
            invoke-direct {v1}, $vesBuilderType-><init>()V
            :cond_apply_bitrate
            invoke-virtual {v1, v0}, $vesBuilderType->$setBitrateName(I)$vesBuilderType
            invoke-virtual {v1}, $vesBuilderType->$buildMethodName()$vesClassType
            move-result-object v1
            return-object v1
            :cond_keep_stock_bitrate
            return-object p0
        """.trimIndent()
    } else {
        """
            invoke-static {}, $LOCKET_VIDEO_HELPER_CLASS->consumeTargetVideoBitrateBps()I
            move-result v0
            if-lez v0, :cond_keep_stock_bitrate
            if-eqz p0, :cond_keep_stock_bitrate
            $cloneExistingSmali
            invoke-virtual {v1, v0}, $vesBuilderType->$setBitrateName(I)$vesBuilderType
            invoke-virtual {v1}, $vesBuilderType->$buildMethodName()$vesClassType
            move-result-object v1
            return-object v1
            :cond_keep_stock_bitrate
            return-object p0
        """.trimIndent()
    }

    if (defClass.methods.none { it.name == helperName }) {
        val bitrateHelper = ImmutableMethod(
            defClassType,
            helperName,
            listOf(ImmutableMethodParameter(vesClassType, null, null)),
            vesClassType,
            AccessFlags.PRIVATE.value or AccessFlags.STATIC.value or AccessFlags.SYNTHETIC.value,
            null,
            null,
            MutableMethodImplementation(3), // v0 (int bps), v1 (Builder/Settings), p0 (existingSettings)
        ).toMutable()
        bitrateHelper.addInstructions(0, helperBodySmali)
        defClass.methods.add(bitrateHelper)
    }

    val locals = defCtor.localRegisterCount()
    if (locals < 1) {
        throw PatchException(
            "$defClassType.<init>(Builder) needs >= 1 local register for bitrate override hook.",
        )
    }
    defCtor.hookBeforeAllReturns(Opcode.RETURN_VOID) { retIdx, _ ->
        val scratchReg = defCtor.findDeadLocalRegister(
            startIndex = retIdx,
            maxRegisterExclusive = 16,
        ) ?: throw PatchException(
            "$defClassType.<init>(Builder) has no verified-dead local register < 16 before return-void at $retIdx.",
        )
        val scratchName = defCtor.smaliRegisterName(scratchReg)
        if (locals <= 15) {
            """
                iget-object $scratchName, p0, $defClassType->$settingsFieldName:$vesClassType
                invoke-static {$scratchName}, $defClassType->$helperName($vesClassType)$vesClassType
                move-result-object $scratchName
                iput-object $scratchName, p0, $defClassType->$settingsFieldName:$vesClassType
            """.trimIndent()
        } else {
            val thisScratchReg = defCtor.findDeadLocalRegister(
                startIndex = retIdx,
                excludedRegs = setOf(scratchReg),
                maxRegisterExclusive = 16,
            ) ?: throw PatchException(
                "$defClassType.<init>(Builder) needs 2 verified-dead local registers < 16 when p0 > 15.",
            )
            val thisScratchName = defCtor.smaliRegisterName(thisScratchReg)
            """
                move-object/from16 $thisScratchName, p0
                iget-object $scratchName, $thisScratchName, $defClassType->$settingsFieldName:$vesClassType
                invoke-static {$scratchName}, $defClassType->$helperName($vesClassType)$vesClassType
                move-result-object $scratchName
                iput-object $scratchName, $thisScratchName, $defClassType->$settingsFieldName:$vesClassType
            """.trimIndent()
        }
    }
}

private fun MutableMethod.ensurePublic() {
    if (!AccessFlags.PUBLIC.isSet(accessFlags)) {
        accessFlags =
            (accessFlags and (AccessFlags.PRIVATE.value or AccessFlags.PROTECTED.value).inv()) or
            AccessFlags.PUBLIC.value
    }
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

private fun MutableMethod.invokesPromiseResolve(): Boolean =
    instructions.any { insn ->
        val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
        ref != null &&
            ref.definingClass == REACT_PROMISE_TYPE &&
            ref.name == "resolve" &&
            ref.parameterTypes.size == 1 &&
            ref.parameterTypes[0].toString() == OBJECT_TYPE &&
            ref.returnType == "V"
    }

private fun MutableMethod.containsCallTo(targetClass: String): Boolean =
    instructions.any { insn ->
        ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.definingClass == targetClass
    }

internal fun MutableMethod.containsCallToMethod(targetClass: String, methodName: String): Boolean =
    instructions.any { insn ->
        val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
        ref != null && ref.definingClass == targetClass && ref.name == methodName
    }
