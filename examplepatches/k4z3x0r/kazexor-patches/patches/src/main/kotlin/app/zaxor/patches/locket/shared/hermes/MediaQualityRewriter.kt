/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/shared/hermes/MediaQualityRewriter.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / High-quality camera snapshot & 1080p video recording config rewriter

package app.zaxor.patches.locket.shared.hermes

import app.zaxor.patches.locket.shared.hermes.HbcOpcodes.OP_CALL3
import app.zaxor.patches.locket.shared.hermes.HbcOpcodes.OP_LOAD_CONST_STRING
import app.zaxor.patches.locket.shared.hermes.HbcOpcodes.OP_LOAD_CONST_STRING_LONG_INDEX
import app.zaxor.patches.locket.shared.hermes.HbcOpcodes.OP_LOAD_CONST_UINT8

/**
 * Implements the two compound mutations behind `High-quality media`:
 *
 * 1. **Lossless snapshot intermediate (`fn#52229`)**: raises the hardcoded `85` JPEG quality passed
 *    to `saveToTemporaryFileAsync("jpg", 85)` to `100` in-place (zero offset delta), eliminating
 *    double lossy re-compression before `ImageManipulator` crops the captured photo.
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

        // 1. Raise takeSnapshot temp JPEG quality 85 -> 100 in-place (no relocation needed).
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
        val jpgId = stringIds.getValue("jpg")
        val snapCode = doc.copySlice(snapshotFn.codeOffset, snapshotFn.codeSize)
        var patchedSnapOff = -1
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
                        require(patchedSnapOff < 0) {
                            "Ambiguous saveToTemporaryFileAsync('jpg', quality) site in fn#${snapshotFn.index}."
                        }
                        patchedSnapOff = nextPos
                        patchedReg = snapCode[nextPos + 1].toInt() and 0xff
                    }
                }
            }
            pos += step
        }
        require(patchedSnapOff >= 0) {
            "Could not locate saveToTemporaryFileAsync('jpg', quality) in takeSnapshot fn#${snapshotFn.index}."
        }
        doc.setByte(snapshotFn.codeOffset + patchedSnapOff + 2, 100.toByte())
        sites.add(
            AppliedSite(
                label = "${mutation.label}:snapshotJpegQuality100",
                functionIndex = snapshotFn.index,
                patchOffset = snapshotFn.codeOffset + patchedSnapOff + 2,
                byteCount = 1,
                register = patchedReg,
            ),
        )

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
