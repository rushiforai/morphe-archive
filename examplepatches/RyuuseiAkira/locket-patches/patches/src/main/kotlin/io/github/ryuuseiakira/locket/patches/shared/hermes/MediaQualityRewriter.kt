// patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/shared/hermes/MediaQualityRewriter.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / High-quality camera snapshot & 1080p video recording config rewriter

package io.github.ryuuseiakira.locket.patches.shared.hermes

import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcDocument.Companion.FLAG_HAS_DEBUG_INFO
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_CALL3
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_JMP_LONG
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_CONST_STRING
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_CONST_STRING_LONG_INDEX
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_CONST_UINT8

/**
 * Implements the two compound mutations behind `High-quality media`:
 *
 * 1. **Guarded lossless snapshot intermediate (`fn#52229`)**: raises the hardcoded `85` JPEG
 *    quality passed to `saveToTemporaryFileAsync("jpg", 85)` to `100` when
 *    `RNFBConfigModule[configKey]` is active (restoring stock `85` when toggled OFF or paused),
 *    eliminating double lossy re-compression before `ImageManipulator` crops the captured photo.
 * 2. **Guarded video recording config (`getAndroidCameraVideoRecordingConfig`, `fn#16963`)**:
 *    when `RNFBConfigModule[configKey]` is active, returns
 *    `{ default: { maximumDuration, size, fileType: "mp4" }, gold: { maximumDuration, size, fileType: "mp4" } }`
 *    matching `AndroidCameraVideoRecordingConfigJsonCodec`'s transformed camelCase output schema.
 */
internal object MediaQualityRewriter {

    fun applyUpgradeCameraQualityAndVideoConfig(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.UpgradeCameraQualityAndVideoConfig,
    ): RelocationResult {
        val sites = ArrayList<AppliedSite>(2)

        // 1. Guard takeSnapshot temp JPEG quality 85 -> 100 behind RNFBConfigModule[configKey].
        val snapshotFn = RNFBConfigGuardRewriter.findUniqueTarget(
            doc = doc,
            stringIds = stringIds,
            functionName = "?anon_0_",
            requiredStrings = listOf(
                "takeSnapshot",
                "saveToTemporaryFileAsync",
                "Camera is not ready for a snapshot",
            ),
        )
        require(!snapshotFn.overflowed && (snapshotFn.flags and FLAG_HAS_DEBUG_INFO) == 0) {
            "takeSnapshot fn#${snapshotFn.index} uses unsupported header/debug flags."
        }
        val jpgId = stringIds.getValue("jpg")
        val configKeyId = stringIds.getValue(mutation.configKey)
        val snapCode = doc.copySlice(snapshotFn.codeOffset, snapshotFn.codeSize)
        var afterQualityOff = -1
        var patchedReg = -1
        var pos = 0
        while (pos < snapCode.size) {
            val op = snapCode[pos]
            val step = HbcOpcodes.stepInstruction(snapCode, pos, snapCode.size)
            val strId = if (op == OP_LOAD_CONST_STRING || op == OP_LOAD_CONST_STRING_LONG_INDEX) {
                HbcDecoder.extractStringId(snapCode, pos, snapCode.size)
            } else {
                null
            }
            if (strId == jpgId) {
                val nextPos = pos + step
                if (nextPos + 3 < snapCode.size && snapCode[nextPos] == OP_LOAD_CONST_UINT8) {
                    val afterQuality = nextPos + 3
                    if (afterQuality < snapCode.size && snapCode[afterQuality] == OP_CALL3) {
                        require(afterQualityOff < 0) {
                            "Ambiguous saveToTemporaryFileAsync('jpg', quality) site in fn#${snapshotFn.index}."
                        }
                        afterQualityOff = afterQuality
                        patchedReg = snapCode[nextPos + 1].toInt() and 0xff
                    }
                }
            }
            pos += step
        }
        require(afterQualityOff >= 0) {
            "Could not locate saveToTemporaryFileAsync('jpg', quality) in takeSnapshot fn#${snapshotFn.index}."
        }

        // Preserve exact frameSize (fn contains stack-top Construct); reuse 3 Call2-safe dead low registers.
        val snapExcHandlers = HbcRelocator.readExceptionHandlers(doc, snapshotFn)
        val (s0, s1, s2) = MomentSaveShareRewriter.findDeadLowRegisters(
            code = snapCode,
            atPc = afterQualityOff,
            frameSize = snapshotFn.frameSize,
            exclude = setOf(patchedReg),
            count = 3,
            exceptionHandlers = snapExcHandlers,
        )

        val jumpStub = byteArrayOf(OP_JMP_LONG, 0, 0, 0, 0)
        val insertion = HbcRelocator.insertAndAdjustJumpsWithMap(
            origCode = snapCode,
            insertOff = afterQualityOff,
            insertedBlock = jumpStub,
            label = "${mutation.label}:snapshotJpegQuality100",
            redirectTargetsAtInsertOff = true,
        )
        val body = insertion.code
        val stubOff = insertion.insertedAtPc
        val trampolineOff = body.size
        HbcOpcodes.writeU32Le(body, stubOff + 1, (trampolineOff - stubOff).toLong() and 0xffffffffL)
        val resumePc = insertion.origToNewPc.getValue(afterQualityOff)

        val baseCache = maxOf(snapshotFn.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(snapCode)) + 1
        val snapAsm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = body.size + 140)
        snapAsm.emitRaw(body)

        val lblQuality100 = snapAsm.createLabel("snapQuality100")
        val lblResume = snapAsm.createLabel("snapQualityResume")
        RNFBConfigGuardRewriter.emitCachedConfigCheck(
            asm = snapAsm,
            doc = doc,
            stringIds = stringIds,
            r0 = s0,
            r1 = s1,
            r2 = s2,
            configKeyId = configKeyId,
            onTrue = lblQuality100,
            onFalse = lblResume,
        )
        snapAsm.bind(lblQuality100)
        snapAsm.loadConstInt(patchedReg, 100)

        snapAsm.bind(lblResume)
        val backOff = snapAsm.pc
        snapAsm.emitByte(OP_JMP_LONG)
        snapAsm.emitI32Le(resumePc - backOff)

        val snapResult = HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = snapshotFn,
            newCode = snapAsm.finish(),
            newFrameSize = snapshotFn.frameSize,
            newHighestReadCacheIndex = maxOf(snapshotFn.highestReadCacheIndex, snapAsm.highestReadCacheIndex),
            siteLabel = "${mutation.label}:snapshotJpegQuality100",
            exceptionHandlerMap = insertion.origToNewPc,
            exceptionHandlerEndMap = insertion.origEndToNewPc,
        )
        sites.addAll(snapResult.sites)

        // 2. Guard getAndroidCameraVideoRecordingConfig behind RNFBConfigModule[configKey].
        val videoCfgFn = RNFBConfigGuardRewriter.findUniqueTarget(
            doc = doc,
            stringIds = stringIds,
            functionName = "getAndroidCameraVideoRecordingConfig",
            requiredStrings = listOf("android_camera_video_recording"),
        )
        val defaultId = stringIds.getValue("default")
        val goldId = stringIds.getValue("gold")
        val maxDurationId = stringIds.getValue("maximumDuration")
        val sizeId = stringIds.getValue("size")
        val fileTypeId = stringIds.getValue("fileType")
        val mp4Id = stringIds.getValue("mp4")

        val videoResult = RNFBConfigGuardRewriter.guardFunctionBody(
            doc = doc,
            stringIds = stringIds,
            orig = videoCfgFn,
            configKey = mutation.configKey,
            siteLabel = "${mutation.label}:videoConfig",
            minFrameSize = 5 + HbcOpcodes.CALL2_OUTGOING_SLOTS,
        ) { asm ->
            // r1 holds cached RNFBConfigModule constants upon stub entry; stash in r3.
            val videoResKeyId = stringIds.getValue(mutation.videoResolutionValueKey)
            val maxDurKeyId = stringIds.getValue(mutation.maxDurationValueKey)
            asm.mov(3, 1)
            RNFBConfigGuardRewriter.emitReadConfigValue(asm, rConst = 3, rDst = 4, rTmp = 2, valueKeyId = maxDurKeyId) { dst ->
                asm.loadConstInt(dst, mutation.maxDurationMs)
            }
            RNFBConfigGuardRewriter.emitReadConfigValue(asm, rConst = 3, rDst = 2, rTmp = 0, valueKeyId = videoResKeyId) { dst ->
                asm.loadConstInt(dst, mutation.videoResolutionPx)
            }

            // Build { default: { maximumDuration: r4, size: r2, fileType: "mp4" }, gold: { ... } }
            asm.loadConstString(3, mp4Id)
            asm.newObject(0)

            asm.newObject(1)
            asm.putNewOwnById(1, 4, maxDurationId)
            asm.putNewOwnById(1, 2, sizeId)
            asm.putNewOwnById(1, 3, fileTypeId)
            asm.putNewOwnById(0, 1, defaultId)

            asm.newObject(1)
            asm.putNewOwnById(1, 4, maxDurationId)
            asm.putNewOwnById(1, 2, sizeId)
            asm.putNewOwnById(1, 3, fileTypeId)
            asm.putNewOwnById(0, 1, goldId)

            asm.ret(0)
        }
        sites.addAll(videoResult.sites)

        return RelocationResult(sites)
    }
}
