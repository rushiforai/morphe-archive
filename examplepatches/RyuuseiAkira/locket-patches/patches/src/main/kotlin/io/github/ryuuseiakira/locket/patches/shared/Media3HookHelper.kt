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
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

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

/**
 * Idempotent DEX hook installer shared by `HighQualityMediaPatch`, `VideoPassthroughPatch`,
 * `VideoUploadPatch`, and `NoCropGalleryFitPatch`:
 *
 * 1. Hooks `VideoTransformer.cropVideo` right after `File.createTempFile` + both `DOUBLE_TO_INT`
 *    conversions to call `LocketVideoHelper.tryPassthroughOrPrepareTranscode(...)` (returning early
 *    when lossless square passthrough handled the video) and calls `clearTargetVideoBitrate()` on
 *    every normal/catch exit path.
 * 2. Hooks `VideoTransformer`'s completion listener (`onCompleted`) to report the actual finished
 *    `.mp4` output file to `LocketVideoHelper.onTranscodeCompleted(File)` for size telemetry.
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
        cropMethod.addInstructions(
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
        cropMethod.addInstructions(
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

    // 2. Insert passthrough / adaptive-bitrate staging right after the two DOUBLE_TO_INT ops.
    val adjustedInsertIndex = insertIndex + returnIndices.count { it <= insertIndex }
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
    if (!onCompleted.containsCallToMethod(LOCKET_VIDEO_HELPER_CLASS, "onTranscodeCompleted")) {
        val locals = onCompleted.localRegisterCount()
        val p0RawReg = locals
        if (locals < 1 || p0RawReg > 15) {
            throw PatchException(
                "$listenerType->${onCompleted.name} has unsupported register layout (locals=$locals, p0RawReg=$p0RawReg).",
            )
        }
        onCompleted.addInstructions(
            0,
            """
                iget-object v0, p0, $listenerType->${outputFileField.name}:$FILE_TYPE
                invoke-static {v0}, $LOCKET_VIDEO_HELPER_CLASS->onTranscodeCompleted($FILE_TYPE)V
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
        onError.addInstructions(
            0,
            "invoke-static {}, $LOCKET_VIDEO_HELPER_CLASS->onTranscodeFailed()V",
        )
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
    if (returnIdx < 0) {
        throw PatchException("Expected return-void in $defClassType.<init>(Builder).")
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
