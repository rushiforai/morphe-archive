// patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/shared/hermes/CaptionAndMirrorRewriter.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Unlimited multi-line captions & front-camera selfie unmirroring

package io.github.ryuuseiakira.locket.patches.shared.hermes

import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcDocument.Companion.FLAG_HAS_DEBUG_INFO
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_CALL2
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_CALL4
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_CREATE_CLOSURE
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_CREATE_CLOSURE_LONG_INDEX
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_GET_BY_ID
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_GET_BY_ID_LONG
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_GET_BY_ID_SHORT
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_JMP_LONG
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_CONST_STRING
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_CONST_STRING_LONG_INDEX
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_CONST_TRUE
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_FROM_ENVIRONMENT
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_FROM_ENVIRONMENT_L
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_PUT_NEW_OWN_BY_ID
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_PUT_NEW_OWN_BY_ID_LONG
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_PUT_NEW_OWN_BY_ID_SHORT

/**
 * Implements two independent Camera & Media rewriters:
 *
 * 1. **`UnlockUnlimitedCaptions`**: dynamically resolves the exported getter closures for
 *    `MULTILINE_MAX_LINES`, `MULTILINE_MAX_CHARS`, and `MAX_CHARS` from the caption-constants
 *    module (`fn#51116`) and guards each behind `RNFBConfigModule[configKey]`.
 * 2. **`UnmirrorFrontCameraSelfie`**:
 *    - Tags `capturedImage.isMirrored = true` in `captureButtonOnPress` (`fn#52297`) when active
 *      and `cameraPosition === "front"`.
 *    - Applies `[style, { transform: [{ scaleX: -1 }] }]` in `PostcaptureMediaPreview` (`fn#53938`)
 *      when `capturedMedia.isMirrored` is truthy (zero preview lag).
 *    - Forwards `isMirrored` from `generateCaptureThumbnail` (`fn#43978`) into `generateThumbnail`
 *      (`fn#43982`), chaining `ImageManipulator.flip("horizontal")` inside the single existing
 *      native crop/resize pass (zero extra JPEG re-encode).
 */
internal object CaptionAndMirrorRewriter {

    fun applyUnlockUnlimitedCaptions(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.UnlockUnlimitedCaptions,
    ): RelocationResult {
        val initFn = RNFBConfigGuardRewriter.findUniqueTarget(
            doc = doc,
            stringIds = stringIds,
            functionName = "",
            requiredStrings = listOf("MULTILINE_MAX_LINES", "MULTILINE_MAX_CHARS", "MAX_CHARS"),
        )
        val initCode = doc.copySlice(initFn.codeOffset, initFn.codeSize)
        val exports = mapOf(
            stringIds.getValue("MULTILINE_MAX_LINES") to Triple("MULTILINE_MAX_LINES", mutation.maxLines, stringIds.getValue(mutation.maxLinesValueKey)),
            stringIds.getValue("MULTILINE_MAX_CHARS") to Triple("MULTILINE_MAX_CHARS", mutation.maxMultilineChars, stringIds.getValue(mutation.maxMultilineCharsValueKey)),
            stringIds.getValue("MAX_CHARS") to Triple("MAX_CHARS", mutation.maxSingleLineChars, stringIds.getValue(mutation.maxSingleLineCharsValueKey)),
        )

        val getterFnByExport = HashMap<Int, Int>(3)
        var lastClosureFnIdx = -1
        var pos = 0
        while (pos < initCode.size) {
            val op = initCode[pos]
            val step = HbcOpcodes.stepInstruction(initCode, pos, initCode.size)
            when (op) {
                OP_CREATE_CLOSURE -> lastClosureFnIdx = HbcOpcodes.readU16Le(initCode, pos + 3)
                OP_CREATE_CLOSURE_LONG_INDEX -> lastClosureFnIdx = HbcOpcodes.readU32Le(initCode, pos + 3).toInt()
                OP_LOAD_CONST_STRING, OP_LOAD_CONST_STRING_LONG_INDEX -> {
                    val sid = HbcDecoder.extractStringId(initCode, pos, initCode.size)
                    if (sid != null && sid in exports && lastClosureFnIdx >= 0) {
                        getterFnByExport[sid] = lastClosureFnIdx
                        lastClosureFnIdx = -1
                    }
                }
            }
            pos += step
        }
        require(getterFnByExport.size == exports.size) {
            "Expected 3 caption limit getters in fn#${initFn.index}, resolved ${getterFnByExport.size}."
        }

        val sites = ArrayList<AppliedSite>(4)
        for ((sid, triple) in exports) {
            val (exportName, newLimit, valueKeyId) = triple
            val getterMeta = doc.readFunctionMeta(getterFnByExport.getValue(sid))
            sites.addAll(
                RNFBConfigGuardRewriter.guardFunctionBody(
                    doc = doc,
                    stringIds = stringIds,
                    orig = getterMeta,
                    configKey = mutation.configKey,
                    siteLabel = "${mutation.label}:$exportName=$newLimit",
                ) { asm ->
                    RNFBConfigGuardRewriter.emitReadConfigValue(asm, rConst = 1, rDst = 0, rTmp = 2, valueKeyId = valueKeyId) { dst ->
                        asm.loadConstInt(dst, newLimit)
                    }
                    asm.ret(0)
                }.sites,
            )
        }

        // Uncap (or raise to runtime maxLines) History moment caption display in BasicCaptionOverlayWrapperForSentOverlayItem.
        sites.addAll(
            patchHistorySentCaptionLines(
                doc = doc,
                stringIds = stringIds,
                configKeyId = stringIds.getValue(mutation.configKey),
                uncapHistoryKeyId = stringIds.getValue(mutation.uncapHistoryValueKey),
                maxLinesKeyId = stringIds.getValue(mutation.maxLinesValueKey),
                defaultUncapHistory = mutation.uncapHistoryLines,
                defaultMaxLines = mutation.maxLines,
                label = mutation.label,
            ),
        )
        return RelocationResult(sites)
    }

    /**
     * In `BasicCaptionOverlayWrapperForSentOverlayItem` (`fn#50855`), intercepts right before
     * `PutNewOwnById rProps, rMaxLines, "numberOfLines"` (`+1407`). When active and
     * `rMaxLines !== 1` (preserving 1-line decorative static pills like *Good morning* / *Party Time!*),
     * sets `rMaxLines = 0` when runtime `uncapHistory` is true, otherwise runtime `maxLines`.
     */
    private fun patchHistorySentCaptionLines(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        configKeyId: Int,
        uncapHistoryKeyId: Int,
        maxLinesKeyId: Int,
        defaultUncapHistory: Boolean,
        defaultMaxLines: Int,
        label: String,
    ): List<AppliedSite> {
        val fn = RNFBConfigGuardRewriter.findUniqueTarget(
            doc = doc,
            stringIds = stringIds,
            functionName = "BasicCaptionOverlayWrapperForSentOverlayItem",
            requiredStrings = listOf("max_lines", "numberOfLines", "Caption"),
        )
        require(!fn.overflowed && (fn.flags and FLAG_HAS_DEBUG_INFO) == 0) {
            "BasicCaptionOverlayWrapperForSentOverlayItem fn#${fn.index} uses unsupported header/debug flags."
        }
        val origCode = doc.copySlice(fn.codeOffset, fn.codeSize)
        val numberOfLinesId = stringIds.getValue("numberOfLines")

        var insertOff = -1
        var objReg = -1
        var valReg = -1
        var pos = 0
        while (pos < origCode.size) {
            val op = origCode[pos]
            val step = HbcOpcodes.stepInstruction(origCode, pos, origCode.size)
            val isPut = op == OP_PUT_NEW_OWN_BY_ID_SHORT || op == OP_PUT_NEW_OWN_BY_ID || op == OP_PUT_NEW_OWN_BY_ID_LONG
            if (isPut && HbcDecoder.extractStringId(origCode, pos, origCode.size) == numberOfLinesId) {
                require(insertOff < 0) { "Ambiguous PutNewOwnById 'numberOfLines' in fn#${fn.index}." }
                insertOff = pos
                objReg = origCode[pos + 1].toInt() and 0xff
                valReg = origCode[pos + 2].toInt() and 0xff
            }
            pos += step
        }
        require(insertOff >= 0) {
            "Could not locate PutNewOwnById 'numberOfLines' in fn#${fn.index}."
        }

        val scratch = MomentSaveShareRewriter.findDeadLowRegisters(
            code = origCode,
            atPc = insertOff,
            frameSize = fn.frameSize,
            exclude = setOf(objReg, valReg),
            count = 3,
            exceptionHandlers = HbcRelocator.readExceptionHandlers(doc, fn),
        )
        val (s0, s1, s2) = scratch

        val jumpStub = byteArrayOf(OP_JMP_LONG, 0, 0, 0, 0)
        val insertion = HbcRelocator.insertAndAdjustJumpsWithMap(origCode, insertOff, jumpStub, "historyCaptionLines")
        val body = insertion.code
        val stubOff = insertion.insertedAtPc
        val trampolineOff = body.size
        HbcOpcodes.writeU32Le(body, stubOff + 1, (trampolineOff - stubOff).toLong() and 0xffffffffL)
        val resumePc = insertion.origToNewPc.getValue(insertOff)

        val baseCache = maxOf(fn.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(origCode)) + 1
        val asm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = body.size + 210)
        asm.emitRaw(body)

        val lblCheck = asm.createLabel("checkMultiLine")
        val lblUseMaxLines = asm.createLabel("useMaxLines")
        val lblResume = asm.createLabel("resume")
        RNFBConfigGuardRewriter.emitCachedConfigCheck(
            asm = asm,
            doc = doc,
            stringIds = stringIds,
            r0 = s0,
            r1 = s1,
            r2 = s2,
            configKeyId = configKeyId,
            onTrue = lblCheck,
            onFalse = lblResume,
        )

        asm.bind(lblCheck)
        asm.loadConstInt(s0, 1)
        asm.jStrictEqual(valReg, s0, lblResume)
        // s1 holds cached constants object. Read uncapHistory boolean (fallback: defaultUncapHistory).
        RNFBConfigGuardRewriter.emitReadConfigValue(asm, rConst = s1, rDst = s0, rTmp = s2, valueKeyId = uncapHistoryKeyId) { dst ->
            asm.loadConstOp(if (defaultUncapHistory) OP_LOAD_CONST_TRUE else HbcOpcodes.OP_LOAD_CONST_FALSE, dst)
        }
        asm.jmpFalse(s0, lblUseMaxLines)
        asm.loadConstInt(valReg, 0)
        asm.jmp(lblResume)

        asm.bind(lblUseMaxLines)
        RNFBConfigGuardRewriter.emitReadConfigValue(asm, rConst = s1, rDst = valReg, rTmp = s2, valueKeyId = maxLinesKeyId) { dst ->
            asm.loadConstInt(dst, defaultMaxLines)
        }

        asm.bind(lblResume)
        val backOff = asm.pc
        asm.emitByte(OP_JMP_LONG)
        asm.emitI32Le(resumePc - backOff)

        return HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = fn,
            newCode = asm.finish(),
            newFrameSize = fn.frameSize,
            newHighestReadCacheIndex = maxOf(fn.highestReadCacheIndex, asm.highestReadCacheIndex),
            siteLabel = "$label:historyLines=${if (defaultUncapHistory) 0 else defaultMaxLines}",
            exceptionHandlerMap = insertion.origToNewPc,
            exceptionHandlerEndMap = insertion.origEndToNewPc,
        ).sites
    }

    fun applyUnmirrorFrontCameraSelfie(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.UnmirrorFrontCameraSelfie,
    ): RelocationResult {
        val sites = ArrayList<AppliedSite>(4)
        val configKeyId = stringIds.getValue(mutation.configKey)

        sites.addAll(patchCaptureButtonOnPress(doc, stringIds, configKeyId, mutation.label))
        sites.addAll(patchPostcaptureMediaPreview(doc, stringIds, mutation.label))
        sites.addAll(patchGenerateCaptureThumbnail(doc, stringIds, mutation.label))
        sites.addAll(patchGenerateThumbnailFlip(doc, stringIds, mutation.label))

        return RelocationResult(sites)
    }

    /**
     * In `captureButtonOnPress` (`fn#52297`), locates the `capturedImage` object construction right
     * before `setCapturedMedia(capturedImage)` and sets `capturedImage.isMirrored = true` when
     * `RNFBConfigModule[configKey]` is active and `cameraPosition === "front"`.
     */
    private fun patchCaptureButtonOnPress(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        configKeyId: Int,
        label: String,
    ): List<AppliedSite> {
        val fn = RNFBConfigGuardRewriter.findUniqueTarget(
            doc = doc,
            stringIds = stringIds,
            functionName = "?anon_0_",
            requiredStrings = listOf(
                "Camera ref is null in captureButtonOnPress",
                "capturedImage",
                "back",
            ),
        )
        require(!fn.overflowed && (fn.flags and FLAG_HAS_DEBUG_INFO) == 0) {
            "captureButtonOnPress fn#${fn.index} uses unsupported header/debug flags."
        }
        val origCode = doc.copySlice(fn.codeOffset, fn.codeSize)
        val backId = stringIds.getValue("back")
        val frontId = stringIds.getValue("front")
        val capturedImageId = stringIds.getValue("capturedImage")
        val typeId = stringIds.getValue("type")
        val isMirroredId = stringIds.getValue("isMirrored")

        // Dynamically find `(homeEnvReg, cameraPositionSlot)` from `LoadFromEnvironment rX, rHomeEnv, slot; LoadConstString rY, "back"`.
        var homeEnvReg = -1
        var camPosSlot = -1
        var insertOff = -1
        var mediaObjReg = -1
        var seenCapturedImage = false
        var pos = 0
        while (pos < origCode.size) {
            val op = origCode[pos]
            val step = HbcOpcodes.stepInstruction(origCode, pos, origCode.size)
            if ((op == OP_LOAD_FROM_ENVIRONMENT || op == OP_LOAD_FROM_ENVIRONMENT_L) && camPosSlot < 0) {
                val nextPos = pos + step
                if (nextPos < origCode.size &&
                    HbcDecoder.extractStringId(origCode, nextPos, origCode.size) == backId
                ) {
                    homeEnvReg = origCode[pos + 2].toInt() and 0xff
                    camPosSlot = if (op == OP_LOAD_FROM_ENVIRONMENT) {
                        origCode[pos + 3].toInt() and 0xff
                    } else {
                        HbcOpcodes.readU16Le(origCode, pos + 3)
                    }
                }
            }
            val sid = HbcDecoder.extractStringId(origCode, pos, origCode.size)
            if (sid == capturedImageId) {
                seenCapturedImage = true
            }
            if (seenCapturedImage && insertOff < 0 &&
                (op == OP_PUT_NEW_OWN_BY_ID_SHORT || op == OP_PUT_NEW_OWN_BY_ID || op == OP_PUT_NEW_OWN_BY_ID_LONG) &&
                sid == typeId
            ) {
                mediaObjReg = origCode[pos + 1].toInt() and 0xff
                insertOff = pos + step
            }
            pos += step
        }
        require(homeEnvReg >= 0 && camPosSlot >= 0 && insertOff >= 0 && mediaObjReg >= 0) {
            "Could not locate capturedImage/cameraPosition sites in fn#${fn.index} " +
                "(env=r$homeEnvReg, slot=$camPosSlot, insert=$insertOff, obj=r$mediaObjReg)."
        }

        val scratch = MomentSaveShareRewriter.findDeadLowRegisters(
            code = origCode,
            atPc = insertOff,
            frameSize = fn.frameSize,
            exclude = setOf(homeEnvReg, mediaObjReg),
            count = 3,
            exceptionHandlers = HbcRelocator.readExceptionHandlers(doc, fn),
        )
        val (s0, s1, s2) = scratch

        val jumpStub = byteArrayOf(OP_JMP_LONG, 0, 0, 0, 0)
        val insertion = HbcRelocator.insertAndAdjustJumpsWithMap(origCode, insertOff, jumpStub, "captureButtonOnPress")
        val body = insertion.code
        val stubOff = insertion.insertedAtPc
        val trampolineOff = body.size
        HbcOpcodes.writeU32Le(body, stubOff + 1, (trampolineOff - stubOff).toLong() and 0xffffffffL)
        val resumePc = insertion.origToNewPc.getValue(insertOff)

        val baseCache = maxOf(fn.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(origCode)) + 1
        val asm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = body.size + 160)
        asm.emitRaw(body)

        val lblCheckFront = asm.createLabel("checkFront")
        val lblResume = asm.createLabel("resume")
        RNFBConfigGuardRewriter.emitCachedConfigCheck(
            asm = asm,
            doc = doc,
            stringIds = stringIds,
            r0 = s0,
            r1 = s1,
            r2 = s2,
            configKeyId = configKeyId,
            onTrue = lblCheckFront,
            onFalse = lblResume,
        )

        asm.bind(lblCheckFront)
        asm.loadFromEnv(s0, homeEnvReg, camPosSlot)
        asm.loadConstString(s1, frontId)
        asm.jStrictNotEqual(s0, s1, lblResume)
        asm.loadConstOp(OP_LOAD_CONST_TRUE, s0)
        asm.putNewOwnById(mediaObjReg, s0, isMirroredId)

        asm.bind(lblResume)
        val backOff = asm.pc
        asm.emitByte(OP_JMP_LONG)
        asm.emitI32Le(resumePc - backOff)

        return HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = fn,
            newCode = asm.finish(),
            newFrameSize = fn.frameSize,
            newHighestReadCacheIndex = maxOf(fn.highestReadCacheIndex, asm.highestReadCacheIndex),
            siteLabel = "$label:tagFrontCapture",
            exceptionHandlerMap = insertion.origToNewPc,
            exceptionHandlerEndMap = insertion.origEndToNewPc,
        ).sites
    }

    /**
     * In `PostcaptureMediaPreview` (`fn#53938`), wraps `<Image style={rStyle} />` for
     * `MediaTypes.capturedImage` into `[rStyle, { transform: [{ scaleX: -1 }] }]` whenever
     * `capturedMedia.isMirrored` is truthy. Zero Call instructions needed in the trampoline.
     */
    private fun patchPostcaptureMediaPreview(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        label: String,
    ): List<AppliedSite> {
        val fn = RNFBConfigGuardRewriter.findUniqueTarget(
            doc = doc,
            stringIds = stringIds,
            functionName = "",
            requiredStrings = listOf("HomeImageCrop", "HomeCapturedVideo", "capturedImage"),
        )
        require(!fn.overflowed && (fn.flags and FLAG_HAS_DEBUG_INFO) == 0) {
            "PostcaptureMediaPreview fn#${fn.index} uses unsupported header/debug flags."
        }
        val origCode = doc.copySlice(fn.codeOffset, fn.codeSize)
        val capturedImageId = stringIds.getValue("capturedImage")
        val styleId = stringIds.getValue("style")
        val uriId = stringIds.getValue("uri")
        val isMirroredId = stringIds.getValue("isMirrored")
        val transformId = stringIds.getValue("transform")
        val scaleXId = stringIds.getValue("scaleX")

        // Find the `capturedImage` branch's `PutNewOwnByIdShort rProps, rStyle, "style"` and the
        // following `GetByIdShort rUri, rMedia, "uri"` (which gives us `rMedia`).
        var seenCapturedImage = false
        var insertOff = -1
        var propsReg = -1
        var styleReg = -1
        var mediaReg = -1
        var pos = 0
        while (pos < origCode.size) {
            val op = origCode[pos]
            val step = HbcOpcodes.stepInstruction(origCode, pos, origCode.size)
            val sid = HbcDecoder.extractStringId(origCode, pos, origCode.size)
            if (sid == capturedImageId) {
                seenCapturedImage = true
            }
            if (seenCapturedImage && insertOff < 0 &&
                (op == OP_PUT_NEW_OWN_BY_ID_SHORT || op == OP_PUT_NEW_OWN_BY_ID || op == OP_PUT_NEW_OWN_BY_ID_LONG) &&
                sid == styleId
            ) {
                propsReg = origCode[pos + 1].toInt() and 0xff
                styleReg = origCode[pos + 2].toInt() and 0xff
                insertOff = pos + step
            } else if (insertOff >= 0 && mediaReg < 0 &&
                (op == OP_GET_BY_ID_SHORT || op == OP_GET_BY_ID || op == OP_GET_BY_ID_LONG) &&
                sid == uriId
            ) {
                mediaReg = origCode[pos + 2].toInt() and 0xff
                break
            }
            pos += step
        }
        require(insertOff >= 0 && propsReg >= 0 && styleReg >= 0 && mediaReg >= 0) {
            "Could not locate capturedImage preview style site in fn#${fn.index} " +
                "(insert=$insertOff, props=r$propsReg, style=r$styleReg, media=r$mediaReg)."
        }

        val scratch = MomentSaveShareRewriter.findDeadLowRegisters(
            code = origCode,
            atPc = insertOff,
            frameSize = fn.frameSize,
            exclude = setOf(propsReg, styleReg, mediaReg),
            count = 3,
            exceptionHandlers = HbcRelocator.readExceptionHandlers(doc, fn),
        )
        val (s0, s1, s2) = scratch

        val jumpStub = byteArrayOf(OP_JMP_LONG, 0, 0, 0, 0)
        val insertion = HbcRelocator.insertAndAdjustJumpsWithMap(origCode, insertOff, jumpStub, "postcapturePreview")
        val body = insertion.code
        val stubOff = insertion.insertedAtPc
        val trampolineOff = body.size
        HbcOpcodes.writeU32Le(body, stubOff + 1, (trampolineOff - stubOff).toLong() and 0xffffffffL)
        val resumePc = insertion.origToNewPc.getValue(insertOff)

        val baseCache = maxOf(fn.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(origCode)) + 1
        val asm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = body.size + 120)
        asm.emitRaw(body)

        val lblResume = asm.createLabel("resume")
        asm.getById(s0, mediaReg, isMirroredId)
        asm.jmpFalse(s0, lblResume)

        // s1 = { scaleX: -1 }
        asm.newObject(s1)
        asm.loadConstInt(s2, -1)
        asm.putNewOwnById(s1, s2, scaleXId)
        // s2 = [s1]
        asm.newArray(s2, 1)
        asm.putOwnByIndex(s2, s1, 0)
        // s1 = { transform: s2 }
        asm.newObject(s1)
        asm.putNewOwnById(s1, s2, transformId)
        // s0 = [styleReg, s1]
        asm.newArray(s0, 2)
        asm.putOwnByIndex(s0, styleReg, 0)
        asm.putOwnByIndex(s0, s1, 1)
        // props["style"] = s0
        asm.loadConstString(s1, styleId)
        asm.putByVal(propsReg, s1, s0)

        asm.bind(lblResume)
        val backOff = asm.pc
        asm.emitByte(OP_JMP_LONG)
        asm.emitI32Le(resumePc - backOff)

        return HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = fn,
            newCode = asm.finish(),
            newFrameSize = fn.frameSize,
            newHighestReadCacheIndex = maxOf(fn.highestReadCacheIndex, asm.highestReadCacheIndex),
            siteLabel = "$label:previewScaleX",
            exceptionHandlerMap = insertion.origToNewPc,
            exceptionHandlerEndMap = insertion.origEndToNewPc,
        ).sites
    }

    /**
     * In `generateCaptureThumbnail` (`fn#43978`), clones the options object passed as param 2 and
     * adds `isMirrored: true` when param 1 (`capturedImage`) has `isMirrored` truthy.
     */
    private fun patchGenerateCaptureThumbnail(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        label: String,
    ): List<AppliedSite> {
        val fn = RNFBConfigGuardRewriter.findUniqueTarget(
            doc = doc,
            stringIds = stringIds,
            functionName = "?anon_0_",
            requiredStrings = listOf("isPortrait", "originX", "Invalid image dimensions: "),
        )
        require(!fn.overflowed && (fn.flags and FLAG_HAS_DEBUG_INFO) == 0) {
            "generateCaptureThumbnail fn#${fn.index} uses unsupported header/debug flags."
        }
        val origCode = doc.copySlice(fn.codeOffset, fn.codeSize)
        val originYId = stringIds.getValue("originY")
        val isMirroredId = stringIds.getValue("isMirrored")
        val formatId = stringIds.getValue("format")
        val sizeId = stringIds.getValue("size")
        val qualityId = stringIds.getValue("quality")

        // Find the `Call4` right after `originY` crop object creation: `Call4 dst, callee, undef, uri, crop, optionsReg`.
        var seenOriginY = false
        var insertOff = -1
        var optionsReg = -1
        var pos = 0
        while (pos < origCode.size) {
            val op = origCode[pos]
            val step = HbcOpcodes.stepInstruction(origCode, pos, origCode.size)
            if (HbcDecoder.extractStringId(origCode, pos, origCode.size) == originYId) {
                seenOriginY = true
            }
            if (seenOriginY && op == OP_CALL4) {
                // Call4: [op, dst, callee, thisArg, arg0, arg1, arg2] -> arg2 = optionsReg
                optionsReg = origCode[pos + 6].toInt() and 0xff
                insertOff = pos
                break
            }
            pos += step
        }
        require(insertOff >= 0 && optionsReg >= 0) {
            "Could not locate generateThumbnail Call4 in fn#${fn.index}."
        }

        val scratch = MomentSaveShareRewriter.findDeadLowRegisters(
            code = origCode,
            atPc = insertOff,
            frameSize = fn.frameSize,
            exclude = setOf(optionsReg),
            count = 3,
            exceptionHandlers = HbcRelocator.readExceptionHandlers(doc, fn),
        )
        val (s0, s1, s2) = scratch

        val jumpStub = byteArrayOf(OP_JMP_LONG, 0, 0, 0, 0)
        val insertion = HbcRelocator.insertAndAdjustJumpsWithMap(origCode, insertOff, jumpStub, "genCaptureThumb")
        val body = insertion.code
        val stubOff = insertion.insertedAtPc
        val trampolineOff = body.size
        HbcOpcodes.writeU32Le(body, stubOff + 1, (trampolineOff - stubOff).toLong() and 0xffffffffL)
        val resumePc = insertion.origToNewPc.getValue(insertOff)

        val baseCache = maxOf(fn.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(origCode)) + 1
        val asm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = body.size + 140)
        asm.emitRaw(body)

        val lblResume = asm.createLabel("resume")
        val lblCopyOpts = asm.createLabel("copyOpts")
        val lblMarkMirror = asm.createLabel("markMirror")

        asm.loadParam(s0, 1) // param 1 = capturedImage
        asm.jmpFalse(s0, lblResume)
        asm.getById(s0, s0, isMirroredId)
        asm.jmpFalse(s0, lblResume)

        // Clone optionsReg into fresh object s1 so caller's options object is never mutated.
        asm.newObject(s1)
        asm.jmpTrue(optionsReg, lblCopyOpts)
        asm.jmp(lblMarkMirror)

        asm.bind(lblCopyOpts)
        asm.getById(s2, optionsReg, formatId)
        asm.putNewOwnById(s1, s2, formatId)
        asm.getById(s2, optionsReg, sizeId)
        asm.putNewOwnById(s1, s2, sizeId)
        asm.getById(s2, optionsReg, qualityId)
        asm.putNewOwnById(s1, s2, qualityId)

        asm.bind(lblMarkMirror)
        asm.loadConstOp(OP_LOAD_CONST_TRUE, s2)
        asm.putNewOwnById(s1, s2, isMirroredId)
        asm.mov(optionsReg, s1)

        asm.bind(lblResume)
        val backOff = asm.pc
        asm.emitByte(OP_JMP_LONG)
        asm.emitI32Le(resumePc - backOff)

        return HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = fn,
            newCode = asm.finish(),
            newFrameSize = fn.frameSize,
            newHighestReadCacheIndex = maxOf(fn.highestReadCacheIndex, asm.highestReadCacheIndex),
            siteLabel = "$label:forwardMirrorFlag",
            exceptionHandlerMap = insertion.origToNewPc,
            exceptionHandlerEndMap = insertion.origEndToNewPc,
        ).sites
    }

    /**
     * In `generateThumbnail` (`fn#43982`), chains `rManip = rManip.flip("horizontal")` right after
     * `rManip = rManip.crop(cropRect)` whenever param 3 (`options`) has `isMirrored` truthy.
     */
    private fun patchGenerateThumbnailFlip(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        label: String,
    ): List<AppliedSite> {
        val fn = RNFBConfigGuardRewriter.findUniqueTarget(
            doc = doc,
            stringIds = stringIds,
            functionName = "?anon_0_",
            requiredStrings = listOf("ImageManipulator", "crop", "renderAsync", "saveAsync"),
        )
        require(!fn.overflowed && (fn.flags and FLAG_HAS_DEBUG_INFO) == 0) {
            "generateThumbnail fn#${fn.index} uses unsupported header/debug flags."
        }
        val origCode = doc.copySlice(fn.codeOffset, fn.codeSize)
        val cropId = stringIds.getValue("crop")
        val flipId = stringIds.getValue("flip")
        val horizontalId = stringIds.getValue("horizontal")
        val isMirroredId = stringIds.getValue("isMirrored")

        // Find `GetById rFn, rCtx, "crop"` followed by `LoadParam` + `Call2 rManip, rFn, rCtx, rCrop`.
        var insertOff = -1
        var manipReg = -1
        var seenCrop = false
        var pos = 0
        while (pos < origCode.size) {
            val op = origCode[pos]
            val step = HbcOpcodes.stepInstruction(origCode, pos, origCode.size)
            if ((op == OP_GET_BY_ID_SHORT || op == OP_GET_BY_ID || op == OP_GET_BY_ID_LONG) &&
                HbcDecoder.extractStringId(origCode, pos, origCode.size) == cropId
            ) {
                seenCrop = true
            } else if (seenCrop && op == OP_CALL2) {
                manipReg = origCode[pos + 1].toInt() and 0xff
                insertOff = pos + step
                break
            }
            pos += step
        }
        require(insertOff >= 0 && manipReg >= 0) {
            "Could not locate ImageManipulator.crop Call2 in fn#${fn.index}."
        }

        val scratch = MomentSaveShareRewriter.findDeadLowRegisters(
            code = origCode,
            atPc = insertOff,
            frameSize = fn.frameSize,
            exclude = setOf(manipReg),
            count = 2,
            exceptionHandlers = HbcRelocator.readExceptionHandlers(doc, fn),
        )
        val (s0, s1) = scratch

        val jumpStub = byteArrayOf(OP_JMP_LONG, 0, 0, 0, 0)
        val insertion = HbcRelocator.insertAndAdjustJumpsWithMap(origCode, insertOff, jumpStub, "genThumbFlip")
        val body = insertion.code
        val stubOff = insertion.insertedAtPc
        val trampolineOff = body.size
        HbcOpcodes.writeU32Le(body, stubOff + 1, (trampolineOff - stubOff).toLong() and 0xffffffffL)
        val resumePc = insertion.origToNewPc.getValue(insertOff)

        val baseCache = maxOf(fn.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(origCode)) + 1
        val asm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = body.size + 96)
        asm.emitRaw(body)

        val lblResume = asm.createLabel("resume")
        asm.loadParam(s0, 3) // param 3 = options
        asm.jmpFalse(s0, lblResume)
        asm.getById(s0, s0, isMirroredId)
        asm.jmpFalse(s0, lblResume)

        // manipReg = manipReg.flip("horizontal")
        asm.getById(s0, manipReg, flipId)
        asm.loadConstString(s1, horizontalId)
        asm.call2(dst = manipReg, callee = s0, thisArg = manipReg, arg0 = s1)

        asm.bind(lblResume)
        val backOff = asm.pc
        asm.emitByte(OP_JMP_LONG)
        asm.emitI32Le(resumePc - backOff)

        return HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = fn,
            newCode = asm.finish(),
            newFrameSize = fn.frameSize,
            newHighestReadCacheIndex = maxOf(fn.highestReadCacheIndex, asm.highestReadCacheIndex),
            siteLabel = "$label:imageManipulatorFlip",
            exceptionHandlerMap = insertion.origToNewPc,
            exceptionHandlerEndMap = insertion.origEndToNewPc,
        ).sites
    }
}
