// patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/shared/hermes/VideoUploadRewriter.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Gallery video picker & Home onSuccess video routing rewriter

package io.github.ryuuseiakira.locket.patches.shared.hermes

import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcDocument.Companion.FLAG_HAS_DEBUG_INFO
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcDocument.Companion.FLAG_HAS_EXCEPTION_HANDLER
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcDocument.Companion.MAX_SMALL_FRAME_SIZE
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.CALL2_OUTGOING_SLOTS
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_CALL1
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_CALL2
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_CREATE_ENVIRONMENT
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_GET_BY_ID
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_GET_BY_ID_LONG
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_GET_BY_ID_SHORT
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_GET_ENVIRONMENT
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_JEQUAL
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_JEQUAL_LONG
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_JSTRICT_NOT_EQUAL_LONG
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_CONST_INT
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_CONST_NULL
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_CONST_STRING
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_CONST_STRING_LONG_INDEX
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_CONST_UNDEFINED
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_MOV
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_PUT_NEW_OWN_BY_ID
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_PUT_NEW_OWN_BY_ID_LONG
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_PUT_NEW_OWN_BY_ID_SHORT

internal object VideoUploadRewriter {

    private const val ORIGINAL_PICKER_MAX_FILE_BYTES: Int = 104_857_600 // 100 MiB in openCameraRoll
    private const val MIN_REPLACEMENT_WINDOW_LEN: Int = 14

    val REQUIRED_STRINGS = listOf(
        "",
        "?anon_0_",
        "Home",
        "useCameraRoll",
        "getFileSize",
        "MediaTypeOptions",
        "Images",
        "All",
        "mediaTypes",
        "requestMediaLibraryPermissionsAsync",
        "launchImageLibraryAsync",
        "too_large_file_error_message",
        "useCameraRoll - openCameraRoll",
        "MediaTypes",
        "cameraRollImage",
        "type",
        "fileType",
        "uri",
        "onSuccess",
        "reset",
        "current",
        "startLoading",
        "HomeCaptureStage",
        "MEDIA_PROCESSING",
        "onRecordingFinished",
        "generateCroppedVideo",
        "Home-onRecordingFinished",
        "video_recording_error",
        "video",
        "replace",
        "file://",
    )

    private class StageCBlocks(
        val startLoadingOff: Int,
        val mediaProcessingEnd: Int,
        val homeEnvReg: Int,
        val undefThisReg: Int,
    )

    fun applyEnableCameraRollVideoUpload(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.EnableCameraRollVideoUpload,
    ): RelocationResult {
        val sites = ArrayList<AppliedSite>(4)
        sites.add(patchCameraRollMediaTypesAll(doc, doc.functionsNamed(stringIds.getValue("")), stringIds))
        sites.addAll(
            patchOpenCameraRollGenerator(
                doc = doc,
                candidates = doc.functionsNamed(stringIds.getValue("?anon_0_")),
                stringIds = stringIds,
                maxFileSizeBytes = mutation.maxFileSizeBytes,
                maxSizeValueKey = mutation.maxSizeValueKey,
            ),
        )
        val stageC = patchHomeOnSuccessVideoRouting(doc, doc.functionsNamed(stringIds.getValue("Home")), stringIds)
        sites.addAll(stageC.sites)
        return RelocationResult(sites = sites)
    }

    private fun patchCameraRollMediaTypesAll(
        doc: HbcDocument,
        candidates: List<FunctionMeta>,
        stringIds: Map<String, Int>,
    ): AppliedSite {
        val mediaTypeOptionsId = stringIds.getValue("MediaTypeOptions")
        val imagesId = stringIds.getValue("Images")
        val allId = stringIds.getValue("All")
        val mediaTypesId = stringIds.getValue("mediaTypes")
        val required = listOf(
            stringIds.getValue("useCameraRoll"),
            stringIds.getValue("getFileSize"),
            mediaTypeOptionsId,
            imagesId,
            mediaTypesId,
        )

        val matchedFuncs = candidates.filter { HbcDecoder.containsAllStringRefs(doc, it, required) }
        require(matchedFuncs.size == 1) {
            "Expected 1 useCameraRoll initializer function, found ${matchedFuncs.size}."
        }
        val fn = matchedFuncs.single()
        val code = doc.copySlice(fn.codeOffset, fn.codeSize)

        require(doc.isIdentifier(allId)) {
            "Property 'All' (id=$allId) must be StringKind::Identifier."
        }
        var matchCount = 0
        var matchedGetPc = -1
        var matchedGet: GetByIdMatch? = null

        var pos = 0
        while (pos < code.size) {
            val g1 = HbcDecoder.decodeGetById(code, pos)
            if (g1 != null && g1.stringId == mediaTypeOptionsId) {
                val p2 = pos + g1.len
                val g2 = HbcDecoder.decodeGetById(code, p2)
                if (g2 != null && g2.objReg == g1.dstReg && g2.stringId == imagesId) {
                    val p3 = p2 + g2.len
                    val put = HbcDecoder.decodePutById(code, p3)
                    if (put != null && put.valReg == g2.dstReg && put.stringId == mediaTypesId) {
                        matchCount++
                        matchedGetPc = p2
                        matchedGet = g2
                    }
                }
            }
            pos += HbcOpcodes.stepInstruction(code, pos, code.size)
        }

        require(matchCount == 1 && matchedGetPc >= 0 && matchedGet != null) {
            "Expected 1 MediaTypeOptions.Images -> mediaTypes site in fn#${fn.index}, found $matchCount."
        }

        val fitsInPlace = (matchedGet.idWidth == 1 && allId <= 0xff) ||
            (matchedGet.idWidth == 2 && allId <= 0xffff) ||
            matchedGet.idWidth == 4
        if (fitsInPlace) {
            val patchedCode = code.copyOf()
            when (matchedGet.idWidth) {
                1 -> patchedCode[matchedGet.idOffset] = allId.toByte()
                2 -> HbcOpcodes.writeU16Le(patchedCode, matchedGet.idOffset, allId)
                4 -> HbcOpcodes.writeU32Le(patchedCode, matchedGet.idOffset, allId.toLong() and 0xffffffffL)
            }
            HbcValidator.validateFunction(
                doc = doc,
                code = patchedCode,
                frameSize = fn.frameSize,
                highestReadCacheIndex = fn.highestReadCacheIndex,
                exceptionHandlers = HbcRelocator.readExceptionHandlers(doc, fn),
                highestWriteCacheIndex = fn.highestWriteCacheIndex,
            )
            val absOff = fn.codeOffset + matchedGet.idOffset
            doc.writeStringIdOperand(absOff, matchedGet.idWidth, allId, "All")
            return AppliedSite(
                label = "EnableCameraRollVideoUpload:MediaTypeOptions.All",
                functionIndex = fn.index,
                patchOffset = absOff,
                byteCount = matchedGet.idWidth,
                register = matchedGet.dstReg,
            )
        }

        val longGet = ByteArray(8)
        longGet[0] = HbcOpcodes.OP_GET_BY_ID_LONG
        longGet[1] = matchedGet.dstReg.toByte()
        longGet[2] = matchedGet.objReg.toByte()
        longGet[3] = matchedGet.cacheIdx.toByte()
        HbcOpcodes.writeU32Le(longGet, 4, allId.toLong() and 0xffffffffL)
        val outcome = HbcRelocator.replaceInstructionAndAdjustJumps(
            origCode = code,
            replaceOff = matchedGetPc,
            replacementBlock = longGet,
            label = "EnableCameraRollVideoUpload:MediaTypeOptions.All",
        )
        return HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = fn,
            newCode = outcome.code,
            newFrameSize = fn.frameSize,
            newHighestReadCacheIndex = fn.highestReadCacheIndex,
            siteLabel = "EnableCameraRollVideoUpload:MediaTypeOptions.All",
            exceptionHandlerMap = outcome.origToNewPc,
            exceptionHandlerEndMap = outcome.origEndToNewPc,
        ).sites.single()
    }

    private fun patchOpenCameraRollGenerator(
        doc: HbcDocument,
        candidates: List<FunctionMeta>,
        stringIds: Map<String, Int>,
        maxFileSizeBytes: Int,
        maxSizeValueKey: String?,
    ): List<AppliedSite> {
        val reqPermsId = stringIds.getValue("requestMediaLibraryPermissionsAsync")
        val launchPickerId = stringIds.getValue("launchImageLibraryAsync")
        val errMsgId = stringIds.getValue("too_large_file_error_message")
        val logTagId = stringIds.getValue("useCameraRoll - openCameraRoll")
        val mediaTypesId = stringIds.getValue("MediaTypes")
        val camRollImgId = stringIds.getValue("cameraRollImage")
        val typeId = stringIds.getValue("type")
        val fileTypeId = stringIds.getValue("fileType")
        val uriId = stringIds.getValue("uri")
        val required = listOf(reqPermsId, launchPickerId, errMsgId, logTagId, mediaTypesId, camRollImgId, typeId)

        val matchedFuncs = candidates.filter { HbcDecoder.containsAllStringRefs(doc, it, required) }
        require(matchedFuncs.size == 1) {
            "Expected 1 openCameraRoll generator function, found ${matchedFuncs.size}."
        }
        val fn = matchedFuncs.single()
        require(!fn.overflowed) { "openCameraRoll fn#${fn.index} unexpectedly uses overflowed header." }
        val code = doc.copySlice(fn.codeOffset, fn.codeSize)

        // 1. Locate 100 MiB LoadConstInt threshold + following JGreater.
        var sizeMatches = 0
        var sizeRelOff = -1
        var sizeInsEnd = -1
        var sizeReg = -1
        var cmpReg = -1

        var pos = 0
        while (pos < code.size) {
            if (code[pos] == OP_LOAD_CONST_INT && pos + 6 <= code.size) {
                val imm = HbcOpcodes.readI32Le(code, pos + 2)
                if (imm == ORIGINAL_PICKER_MAX_FILE_BYTES) {
                    val reg = code[pos + 1].toInt() and 0xff
                    if (HbcDecoder.isJGreaterWithReg(code, pos + 6, reg)) {
                        sizeMatches++
                        sizeRelOff = pos + 2
                        sizeInsEnd = pos + 6
                        sizeReg = reg
                        val jPos = pos + 6
                        val isLong = code[jPos] == HbcOpcodes.OP_JGREATER_LONG
                        val regA = code[jPos + if (isLong) 5 else 2].toInt() and 0xff
                        val regB = code[jPos + if (isLong) 6 else 3].toInt() and 0xff
                        cmpReg = if (regA == reg) regB else regA
                    }
                }
            }
            pos += HbcOpcodes.stepInstruction(code, pos, code.size)
        }
        require(sizeMatches == 1) {
            "Expected 1 max-file-size check ($ORIGINAL_PICKER_MAX_FILE_BYTES) in openCameraRoll fn#${fn.index}, found $sizeMatches."
        }

        // 2. Locate `env[slot].MediaTypes.cameraRollImage` -> `cameraRollImage` + `fileType: asset.type`.
        var typeMatches = 0
        var replaceStart = -1
        var replaceEnd = -1
        var rType = -1
        var rPayload = -1
        var rAsset = -1

        pos = 0
        while (pos < code.size) {
            val envLoad = HbcDecoder.decodeLoadFromEnvironment(code, pos)
            if (envLoad != null) {
                val rCandidate = envLoad.dstReg
                val p2 = pos + envLoad.len
                val g1 = HbcDecoder.decodeGetById(code, p2)
                if (g1 != null && g1.dstReg == rCandidate && g1.objReg == rCandidate && g1.stringId == mediaTypesId) {
                    val p3 = p2 + g1.len
                    val g2 = HbcDecoder.decodeGetById(code, p3)
                    if (g2 != null && g2.dstReg == rCandidate && g2.objReg == rCandidate && g2.stringId == camRollImgId) {
                        val p4 = p3 + g2.len
                        val putType = HbcDecoder.decodePutNewOwnById(code, p4)
                        if (putType != null && putType.valReg == rCandidate && putType.stringId == typeId) {
                            val assetReg = findAssetRegAfterType(code, p4 + putType.len, uriId)
                            if (assetReg >= 0) {
                                typeMatches++
                                replaceStart = pos
                                replaceEnd = p4
                                rType = rCandidate
                                rPayload = putType.objReg
                                rAsset = assetReg
                            }
                        }
                    }
                }
            }
            pos += HbcOpcodes.stepInstruction(code, pos, code.size)
        }
        require(typeMatches == 1) {
            "Expected 1 cameraRollImage payload construction site in openCameraRoll fn#${fn.index}, found $typeMatches."
        }
        val windowLen = replaceEnd - replaceStart
        require(windowLen >= MIN_REPLACEMENT_WINDOW_LEN) {
            "openCameraRoll rewrite window ($windowLen bytes) too short."
        }
        require(!HbcDecoder.hasBranchIntoRange(code, replaceStart + 1, replaceEnd)) {
            "openCameraRoll jump lands inside [+$replaceStart, +$replaceEnd)."
        }

        val maxLocalRegs = fn.frameSize - CALL2_OUTGOING_SLOTS
        require(maxLocalRegs > 0 && rType < maxLocalRegs && rPayload < maxLocalRegs && rAsset < maxLocalRegs) {
            "openCameraRoll fn#${fn.index} frameSize (${fn.frameSize}) violates outgoing register reserve."
        }

        val rScratch = HbcDecoder.findDeadLocalRegister(
            code = code,
            hasExceptionHandlers = (fn.flags and FLAG_HAS_EXCEPTION_HANDLER) != 0,
            fromRelPc = replaceEnd,
            maxLocalRegs = maxLocalRegs,
            excluded = setOf(rType, rPayload, rAsset),
            frameSize = fn.frameSize,
        )
        val propReadCacheIdx = if (fn.highestReadCacheIndex < 0xff) fn.highestReadCacheIndex + 1 else 0
        val updatedHighestReadCache = maxOf(fn.highestReadCacheIndex, propReadCacheIdx)
        require(doc.isIdentifier(typeId) && doc.isIdentifier(fileTypeId)) {
            "openCameraRoll expects 'type' and 'fileType' to be StringKind::Identifier."
        }

        val replacement = buildOpenCameraRollTypeAndFileTypeBytes(
            windowLen = windowLen,
            rType = rType,
            rScratch = rScratch,
            rAsset = rAsset,
            rPayload = rPayload,
            camRollImgId = camRollImgId,
            readCacheIdx = propReadCacheIdx,
            typeId = typeId,
            fileTypeId = fileTypeId,
        )

        if (maxSizeValueKey == null) {
            val patchedCode = code.copyOf()
            HbcOpcodes.writeU32Le(patchedCode, sizeRelOff, maxFileSizeBytes.toLong() and 0xffffffffL)
            System.arraycopy(replacement, 0, patchedCode, replaceStart, windowLen)
            HbcValidator.validateFunction(
                doc = doc,
                code = patchedCode,
                frameSize = fn.frameSize,
                highestReadCacheIndex = updatedHighestReadCache,
                exceptionHandlers = HbcRelocator.readExceptionHandlers(doc, fn),
                highestWriteCacheIndex = fn.highestWriteCacheIndex,
            )

            val sizeAbsOff = fn.codeOffset + sizeRelOff
            doc.writeU32Le(sizeAbsOff, maxFileSizeBytes.toLong())
            val replaceAbs = fn.codeOffset + replaceStart
            doc.writeBytes(replaceAbs, replacement)
            doc.writeSmallFuncHighestReadCacheIndex(fn.index, updatedHighestReadCache)

            return listOf(
                AppliedSite(
                    label = "EnableCameraRollVideoUpload:MaxFileSize",
                    functionIndex = fn.index,
                    patchOffset = sizeAbsOff,
                    byteCount = 4,
                    register = sizeReg,
                ),
                AppliedSite(
                    label = "EnableCameraRollVideoUpload:FileTypeTag",
                    functionIndex = fn.index,
                    patchOffset = replaceAbs,
                    byteCount = windowLen,
                    register = rScratch,
                ),
            )
        }

        // Runtime-customizable maxSize mode: apply fallback threshold + fileType tag into buffer,
        // then insert a runtime RNFBConfigModule[maxSizeValueKey] override right before JGreater.
        require((fn.flags and FLAG_HAS_DEBUG_INFO) == 0) {
            "openCameraRoll fn#${fn.index} unexpectedly carries debug info."
        }
        HbcOpcodes.writeU32Le(code, sizeRelOff, maxFileSizeBytes.toLong() and 0xffffffffL)
        System.arraycopy(replacement, 0, code, replaceStart, windowLen)

        val excHandlers = HbcRelocator.readExceptionHandlers(doc, fn)
        val scratch = MomentSaveShareRewriter.findDeadLowRegisters(
            code = code,
            atPc = sizeInsEnd,
            frameSize = fn.frameSize,
            exclude = setOf(sizeReg, cmpReg),
            count = 3,
            exceptionHandlers = excHandlers,
        )
        val (s0, s1, s2) = scratch

        val baseCache = maxOf(updatedHighestReadCache, HbcDecoder.maxUsedReadCacheIndex(code)) + 1
        val asm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = 112)
        val lblRead = asm.createLabel("readMaxSize")
        val lblDone = asm.createLabel("keepDefaultMaxSize")

        RNFBConfigGuardRewriter.emitLoadConfigObject(
            asm = asm,
            doc = doc,
            stringIds = stringIds,
            r0 = s0,
            r1 = s1,
            r2 = s2,
            onLoaded = lblRead,
            onMissing = lblDone,
        )
        asm.bind(lblRead)
        RNFBConfigGuardRewriter.emitReadConfigValue(
            asm = asm,
            rConst = s1,
            rDst = sizeReg,
            rTmp = s2,
            valueKeyId = stringIds.getValue(maxSizeValueKey),
        ) { dst ->
            asm.loadConstInt(dst, maxFileSizeBytes)
        }
        asm.bind(lblDone)

        val insertion = HbcRelocator.insertAndAdjustJumpsWithMap(
            origCode = code,
            insertOff = sizeInsEnd,
            insertedBlock = asm.finish(),
            label = "openCameraRoll.maxSize",
        )
        val reloc = HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = fn,
            newCode = insertion.code,
            newFrameSize = fn.frameSize,
            newHighestReadCacheIndex = maxOf(updatedHighestReadCache, asm.highestReadCacheIndex),
            siteLabel = "EnableCameraRollVideoUpload:MaxFileSizeRuntime",
            exceptionHandlerMap = insertion.origToNewPc,
            exceptionHandlerEndMap = insertion.origEndToNewPc,
        )
        val relocSite = reloc.sites.single()
        val relocatedTagOff = relocSite.patchOffset + insertion.origToNewPc.getValue(replaceStart)
        return listOf(
            relocSite,
            AppliedSite(
                label = "EnableCameraRollVideoUpload:FileTypeTag",
                functionIndex = fn.index,
                patchOffset = relocatedTagOff,
                byteCount = windowLen,
                register = rScratch,
            ),
        )
    }

    private fun patchHomeOnSuccessVideoRouting(
        doc: HbcDocument,
        homeCandidates: List<FunctionMeta>,
        stringIds: Map<String, Int>,
    ): RelocationResult {
        val useCameraRollId = stringIds.getValue("useCameraRoll")
        val onSuccessPropId = stringIds.getValue("onSuccess")
        val matchedHome = homeCandidates.filter {
            HbcDecoder.containsAllStringRefs(doc, it, listOf(useCameraRollId, onSuccessPropId))
        }
        require(matchedHome.size == 1) {
            "Expected 1 Home component function, found ${matchedHome.size}."
        }
        val homeFn = matchedHome.single()

        val onSuccessFn = resolveHomeOnSuccessClosure(doc, homeFn, stringIds)
        require(!onSuccessFn.overflowed) { "Home onSuccess fn#${onSuccessFn.index} unexpectedly uses overflowed header." }
        require((onSuccessFn.flags and FLAG_HAS_EXCEPTION_HANDLER) == 0) {
            "Home onSuccess fn#${onSuccessFn.index} unexpectedly carries exception handlers."
        }
        require((onSuccessFn.flags and FLAG_HAS_DEBUG_INFO) == 0) {
            "Home onSuccess fn#${onSuccessFn.index} unexpectedly carries debug info."
        }

        val factoryFn = resolveOnRecordingFinishedFactory(doc, homeFn, stringIds)
        val origCode = doc.copySlice(onSuccessFn.codeOffset, onSuccessFn.codeSize)
        val blocks = extractStageCBlocks(origCode, onSuccessFn, stringIds)

        val fileTypeId = stringIds.getValue("fileType")
        val videoStrId = stringIds.getValue("video")
        val uriId = stringIds.getValue("uri")
        val replaceId = stringIds.getValue("replace")
        val fileSchemeId = stringIds.getValue("file://")
        val emptyStrId = stringIds.getValue("")

        val baseCache = maxOf(onSuccessFn.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(origCode)) + 1
        val asm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = origCode.size + 192)
        val lblOrig = asm.createLabel("onSuccessOrig")

        // 1. If !param1 || param1.fileType !== "video", jump straight to original onSuccess body.
        asm.loadParam(1, 1)
        asm.jmpFalse(1, lblOrig)
        asm.getById(2, 1, fileTypeId)
        asm.loadConstString(3, videoStrId)
        asm.jStrictNotEqual(2, 3, lblOrig)

        // 2. Trigger original captureButtonRef.current?.startLoading() and MEDIA_PROCESSING stage.
        asm.loadConstOp(OP_LOAD_CONST_UNDEFINED, blocks.undefThisReg)
        asm.emitByte(OP_GET_ENVIRONMENT); asm.emitByte(blocks.homeEnvReg); asm.emitByte(0)
        asm.emitRaw(origCode, blocks.startLoadingOff, blocks.mediaProcessingEnd - blocks.startLoadingOff)

        // 3. Strip "file://" prefix and invoke onRecordingFinished(rawPath).
        asm.loadConstOp(OP_LOAD_CONST_UNDEFINED, 0)
        asm.loadParam(1, 1)
        asm.getById(1, 1, uriId)
        asm.getById(2, 1, replaceId)
        asm.loadConstString(3, fileSchemeId)
        asm.loadConstString(4, emptyStrId)
        asm.call3(dst = 1, callee = 2, thisArg = 1, arg0 = 3, arg1 = 4)

        asm.emitByte(OP_CREATE_ENVIRONMENT); asm.emitByte(3)
        asm.createClosure(dst = 3, envReg = 3, funcIdx = factoryFn.index)
        asm.call1(dst = 2, callee = 3, thisArg = 0)
        asm.call2(dst = 0, callee = 2, thisArg = 0, arg0 = 1)
        asm.loadConstOp(OP_LOAD_CONST_UNDEFINED, 0)
        asm.ret(0)

        // 4. Reset clobbered stub regs before falling through to original onSuccess bytecode.
        asm.bind(lblOrig)
        val resetLimit = minOf(4, onSuccessFn.frameSize)
        for (r in 1 until resetLimit) {
            asm.loadConstOp(OP_LOAD_CONST_UNDEFINED, r)
        }
        val origStartOff = asm.pc
        asm.emitRaw(origCode)

        val newCode = asm.finish()
        val maxLocalReg = HbcDecoder.maxUsedLocalRegister(newCode)
        val newFrameSize = maxOf(onSuccessFn.frameSize, maxLocalReg + 12, 16)

        return HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = onSuccessFn,
            newCode = newCode,
            newFrameSize = newFrameSize,
            newHighestReadCacheIndex = maxOf(onSuccessFn.highestReadCacheIndex, asm.highestReadCacheIndex),
            siteLabel = "EnableCameraRollVideoUpload:HomeOnSuccess",
            exceptionHandlerDelta = origStartOff,
        )
    }

    private fun resolveHomeOnSuccessClosure(
        doc: HbcDocument,
        homeFn: FunctionMeta,
        stringIds: Map<String, Int>,
    ): FunctionMeta {
        val onSuccessPropId = stringIds.getValue("onSuccess")
        val requiredOnSuccessStrings = listOf(
            stringIds.getValue(""),
            stringIds.getValue("reset"),
            stringIds.getValue("startLoading"),
            stringIds.getValue("HomeCaptureStage"),
            stringIds.getValue("MEDIA_PROCESSING"),
        )

        val regClosures = HashMap<Int, Set<Int>>()
        val candidateFuncIds = LinkedHashSet<Int>()
        val code = doc.copySlice(homeFn.codeOffset, homeFn.codeSize)

        var pos = 0
        while (pos < code.size) {
            val closure = HbcDecoder.decodeCreateClosure(code, pos, generatorsOnly = false)
            if (closure != null) {
                regClosures[closure.dstReg] = setOf(closure.funcIdx)
                pos += closure.len
                continue
            }
            if (code[pos] == OP_MOV && pos + 3 <= code.size) {
                val dst = code[pos + 1].toInt() and 0xff
                val src = code[pos + 2].toInt() and 0xff
                val srcSet = regClosures[src]
                if (srcSet != null) regClosures[dst] = srcSet else regClosures.remove(dst)
                pos += 3
                continue
            }
            val call = HbcDecoder.decodeCall(code, pos)
            if (call != null) {
                val propagated = LinkedHashSet<Int>()
                for (argReg in call.argRegs) regClosures[argReg]?.let { propagated.addAll(it) }
                if (propagated.isNotEmpty()) regClosures[call.dstReg] = propagated else regClosures.remove(call.dstReg)
                pos += call.len
                continue
            }
            val putOwn = HbcDecoder.decodePutNewOwnById(code, pos)
            if (putOwn != null && putOwn.stringId == onSuccessPropId) {
                regClosures[putOwn.valReg]?.let { candidateFuncIds.addAll(it) }
                pos += putOwn.len
                continue
            }
            val access = HbcOpcodes.instructionRegAccess(code, pos, code.size)
            for (w in access.writes) regClosures.remove(w)
            pos += HbcOpcodes.stepInstruction(code, pos, code.size)
        }

        val verified = candidateFuncIds.mapNotNull { fid ->
            if (fid !in 0 until doc.functionCount) return@mapNotNull null
            val meta = doc.readFunctionMeta(fid)
            if (HbcDecoder.containsAllStringRefs(doc, meta, requiredOnSuccessStrings)) meta else null
        }
        require(verified.size == 1) {
            "Expected 1 Home onSuccess closure matching MEDIA_PROCESSING anchors, found ${verified.size}."
        }
        return verified.single()
    }

    private fun resolveOnRecordingFinishedFactory(
        doc: HbcDocument,
        homeFn: FunctionMeta,
        stringIds: Map<String, Int>,
    ): FunctionMeta {
        val onRecFinishedNameId = stringIds.getValue("onRecordingFinished")
        val requiredGenStrings = listOf(
            stringIds.getValue("generateCroppedVideo"),
            stringIds.getValue("Home-onRecordingFinished"),
            stringIds.getValue("video_recording_error"),
        )

        val homeCode = doc.copySlice(homeFn.codeOffset, homeFn.codeSize)
        val hop1Closures = HbcDecoder.collectChildClosures(homeCode, generatorsOnly = false)
        val matches = LinkedHashMap<Int, FunctionMeta>()

        for (wrapperIdx in hop1Closures) {
            if (wrapperIdx !in 0 until doc.functionCount) continue
            val wrapperMeta = doc.readFunctionMeta(wrapperIdx)
            val wrapperCode = doc.copySlice(wrapperMeta.codeOffset, wrapperMeta.codeSize)
            for (factoryIdx in HbcDecoder.collectChildClosures(wrapperCode, generatorsOnly = false)) {
                if (factoryIdx !in 0 until doc.functionCount || factoryIdx in matches) continue
                val factoryMeta = doc.readFunctionMeta(factoryIdx)
                if (isOnRecordingFinishedFactory(doc, factoryMeta, onRecFinishedNameId, requiredGenStrings)) {
                    matches[factoryIdx] = factoryMeta
                }
            }
        }

        require(matches.size == 1) {
            "Expected 1 Home onRecordingFinished factory closure (2 hops from Home), found ${matches.size}."
        }
        return matches.values.single()
    }

    private fun isOnRecordingFinishedFactory(
        doc: HbcDocument,
        factoryMeta: FunctionMeta,
        onRecFinishedNameId: Int,
        requiredGenStrings: List<Int>,
    ): Boolean {
        val factoryCode = doc.copySlice(factoryMeta.codeOffset, factoryMeta.codeSize)
        val genWrappers = HbcDecoder.collectChildClosures(factoryCode, generatorsOnly = true)
        val innerClosures = HbcDecoder.collectChildClosures(factoryCode, generatorsOnly = false)
        if (genWrappers.isEmpty() || innerClosures.isEmpty()) return false

        val hasNamedClosure = innerClosures.any { idx ->
            idx in 0 until doc.functionCount && doc.readFunctionMeta(idx).nameId == onRecFinishedNameId
        }
        if (!hasNamedClosure) return false

        val matchedGenBody = genWrappers.mapNotNull { gwIdx ->
            if (gwIdx !in 0 until doc.functionCount) return@mapNotNull null
            val gwMeta = doc.readFunctionMeta(gwIdx)
            val gwCode = doc.copySlice(gwMeta.codeOffset, gwMeta.codeSize)
            HbcDecoder.collectChildClosures(gwCode, generatorsOnly = null).firstOrNull { gIdx ->
                gIdx in 0 until doc.functionCount &&
                    HbcDecoder.containsAllStringRefs(doc, doc.readFunctionMeta(gIdx), requiredGenStrings)
            }?.let { doc.readFunctionMeta(it) }
        }
        if (matchedGenBody.isEmpty()) return false

        if (minGetEnvironmentDepth(factoryCode) < 2) return false
        for (genBody in matchedGenBody) {
            if (minGetEnvironmentDepth(doc.copySlice(genBody.codeOffset, genBody.codeSize)) < 3) return false
        }
        return true
    }

    private fun minGetEnvironmentDepth(code: ByteArray): Int {
        var minDepth = Int.MAX_VALUE
        var pos = 0
        while (pos < code.size) {
            if (code[pos] == OP_GET_ENVIRONMENT && pos + 3 <= code.size) {
                val depth = code[pos + 2].toInt() and 0xff
                if (depth < minDepth) minDepth = depth
            }
            pos += HbcOpcodes.stepInstruction(code, pos, code.size)
        }
        return minDepth
    }

    private fun extractStageCBlocks(
        code: ByteArray,
        onSuccessFn: FunctionMeta,
        stringIds: Map<String, Int>,
    ): StageCBlocks {
        val currentId = stringIds.getValue("current")
        val startLoadingId = stringIds.getValue("startLoading")
        val stageEnumId = stringIds.getValue("HomeCaptureStage")
        val mediaProcId = stringIds.getValue("MEDIA_PROCESSING")

        var startLoadingOff = -1
        var startLoadingEnd = -1
        var homeEnvReg = -1

        var pos = 0
        while (pos < code.size) {
            val envLoad = HbcDecoder.decodeLoadFromEnvironment(code, pos)
            if (envLoad != null) {
                val p2 = pos + envLoad.len
                val gCurr = HbcDecoder.decodeGetById(code, p2)
                if (gCurr != null && gCurr.objReg == envLoad.dstReg && gCurr.stringId == currentId) {
                    val p3 = p2 + gCurr.len
                    if (p3 + 2 <= code.size && code[p3] == OP_LOAD_CONST_NULL) {
                        val p4 = p3 + 2
                        val jEq = HbcDecoder.decodeJump(code, p4)
                        if (jEq != null && (code[p4] == OP_JEQUAL || code[p4] == OP_JEQUAL_LONG)) {
                            val p5 = p4 + jEq.len
                            val gStart = HbcDecoder.decodeGetById(code, p5)
                            if (gStart != null && gStart.objReg == gCurr.dstReg && gStart.stringId == startLoadingId) {
                                val p6 = p5 + gStart.len
                                val call1 = HbcDecoder.decodeCall(code, p6)
                                if (call1 != null && code[p6] == OP_CALL1 && call1.calleeReg == gStart.dstReg) {
                                    val candidateEnd = p6 + call1.len
                                    if (jEq.targetRelPc == candidateEnd) {
                                        startLoadingOff = pos
                                        startLoadingEnd = candidateEnd
                                        homeEnvReg = envLoad.envReg
                                    }
                                }
                            }
                        }
                    }
                }
            }
            pos += HbcOpcodes.stepInstruction(code, pos, code.size)
        }
        require(startLoadingOff >= 0 && startLoadingEnd > startLoadingOff && homeEnvReg >= 0) {
            "Could not extract captureButtonRef.current?.startLoading() block in fn#${onSuccessFn.index}."
        }

        pos = startLoadingEnd
        val envFn = HbcDecoder.decodeLoadFromEnvironment(code, pos)
        require(envFn != null && envFn.envReg == homeEnvReg) {
            "Expected setCaptureStage closure load from r$homeEnvReg after startLoading() in fn#${onSuccessFn.index}."
        }
        val pGetModEnv = pos + envFn.len
        require(pGetModEnv + 3 <= code.size && code[pGetModEnv] == OP_GET_ENVIRONMENT) {
            "Expected module GetEnvironment in MEDIA_PROCESSING block of fn#${onSuccessFn.index}."
        }
        val pLoadStage = pGetModEnv + 3
        val envStage = HbcDecoder.decodeLoadFromEnvironment(code, pLoadStage)
        require(envStage != null) { "Expected HomeCaptureStage module load in fn#${onSuccessFn.index}." }
        val pGetStage = pLoadStage + envStage.len
        val gStage = HbcDecoder.decodeGetById(code, pGetStage)
        require(gStage != null && gStage.stringId == stageEnumId) {
            "Expected GetById HomeCaptureStage in fn#${onSuccessFn.index}."
        }
        val pGetVal = pGetStage + gStage.len
        val gMediaProc = HbcDecoder.decodeGetById(code, pGetVal)
        require(gMediaProc != null && gMediaProc.stringId == mediaProcId) {
            "Expected GetById MEDIA_PROCESSING in fn#${onSuccessFn.index}."
        }
        val pCall2 = pGetVal + gMediaProc.len
        val call2 = HbcDecoder.decodeCall(code, pCall2)
        require(call2 != null && code[pCall2] == OP_CALL2) {
            "Expected Call2 for MEDIA_PROCESSING transition in fn#${onSuccessFn.index}."
        }
        val undefThisReg = call2.argRegs[0]
        require(undefThisReg != homeEnvReg) {
            "Expected distinct undefined-this register (got r$undefThisReg) from homeEnvReg (r$homeEnvReg) in fn#${onSuccessFn.index}."
        }

        pos = 0
        while (pos < code.size) {
            val jmp = HbcDecoder.decodeJump(code, pos)
            if (jmp != null) {
                require(jmp.targetRelPc in 0 until code.size) {
                    "Original fn#${onSuccessFn.index} jump target ${jmp.targetRelPc} outside code bounds."
                }
            }
            pos += HbcOpcodes.stepInstruction(code, pos, code.size)
        }

        return StageCBlocks(
            startLoadingOff = startLoadingOff,
            mediaProcessingEnd = pCall2 + call2.len,
            homeEnvReg = homeEnvReg,
            undefThisReg = undefThisReg,
        )
    }

    private fun findAssetRegAfterType(code: ByteArray, fromPos: Int, uriId: Int): Int {
        var pos = fromPos
        var steps = 0
        while (pos < code.size && steps < 8) {
            val g = HbcDecoder.decodeGetById(code, pos)
            if (g != null && g.stringId == uriId) return g.objReg
            pos += HbcOpcodes.stepInstruction(code, pos, code.size)
            steps++
        }
        return -1
    }

    private fun buildOpenCameraRollTypeAndFileTypeBytes(
        windowLen: Int,
        rType: Int,
        rScratch: Int,
        rAsset: Int,
        rPayload: Int,
        camRollImgId: Int,
        readCacheIdx: Int,
        typeId: Int,
        fileTypeId: Int,
    ): ByteArray {
        val strChoices = if (camRollImgId <= 0xffff) listOf(4, 6) else listOf(6)
        val getChoices = buildList {
            if (typeId <= 0xff) add(5)
            if (typeId <= 0xffff) add(6)
            add(8)
        }
        val putChoices = buildList {
            if (fileTypeId <= 0xff) add(4)
            if (fileTypeId <= 0xffff) add(5)
            add(7)
        }

        for (strLen in strChoices) {
            for (getLen in getChoices) {
                for (putLen in putChoices) {
                    val slack = windowLen - (strLen + getLen + putLen)
                    if (slack < 0 || slack == 1) continue

                    val out = ByteArrayList(windowLen)
                    if (strLen == 4) {
                        out.addByte(OP_LOAD_CONST_STRING); out.addByte(rType); out.addU16Le(camRollImgId)
                    } else {
                        out.addByte(OP_LOAD_CONST_STRING_LONG_INDEX); out.addByte(rType); out.addI32Le(camRollImgId)
                    }
                    when (getLen) {
                        5 -> {
                            out.addByte(OP_GET_BY_ID_SHORT); out.addByte(rScratch); out.addByte(rAsset); out.addByte(readCacheIdx); out.addByte(typeId)
                        }
                        6 -> {
                            out.addByte(OP_GET_BY_ID); out.addByte(rScratch); out.addByte(rAsset); out.addByte(readCacheIdx); out.addU16Le(typeId)
                        }
                        else -> {
                            out.addByte(OP_GET_BY_ID_LONG); out.addByte(rScratch); out.addByte(rAsset); out.addByte(readCacheIdx); out.addI32Le(typeId)
                        }
                    }
                    when (putLen) {
                        4 -> {
                            out.addByte(OP_PUT_NEW_OWN_BY_ID_SHORT); out.addByte(rPayload); out.addByte(rScratch); out.addByte(fileTypeId)
                        }
                        5 -> {
                            out.addByte(OP_PUT_NEW_OWN_BY_ID); out.addByte(rPayload); out.addByte(rScratch); out.addU16Le(fileTypeId)
                        }
                        else -> {
                            out.addByte(OP_PUT_NEW_OWN_BY_ID_LONG); out.addByte(rPayload); out.addByte(rScratch); out.addI32Le(fileTypeId)
                        }
                    }
                    var rem = slack
                    if ((rem and 1) == 1) {
                        out.addByte(OP_MOV); out.addByte(rScratch); out.addByte(rScratch)
                        rem -= 3
                    }
                    while (rem > 0) {
                        out.addByte(OP_LOAD_CONST_UNDEFINED); out.addByte(rScratch)
                        rem -= 2
                    }
                    return out.toByteArray()
                }
            }
        }
        throw IllegalArgumentException(
            "Unable to fit exact $windowLen-byte openCameraRoll replacement for string IDs " +
                "(cameraRollImage=$camRollImgId, type=$typeId, fileType=$fileTypeId).",
        )
    }
}
