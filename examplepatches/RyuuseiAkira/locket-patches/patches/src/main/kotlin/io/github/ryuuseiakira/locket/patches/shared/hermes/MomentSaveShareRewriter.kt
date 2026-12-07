// patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/shared/hermes/MomentSaveShareRewriter.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Unlock restricted sharing, raw video Memory shares, and watermark-free Rewinds

package io.github.ryuuseiakira.locket.patches.shared.hermes

import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcDocument.Companion.FLAG_HAS_DEBUG_INFO
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.CALL2_OUTGOING_SLOTS
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_CALL2
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_GET_BY_ID
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_GET_BY_ID_LONG
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_GET_BY_ID_SHORT
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_JMP_LONG
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_CONST_FALSE
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_CONST_NULL
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_CONST_STRING
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_CONST_STRING_LONG_INDEX
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_CONST_TRUE
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_NOT
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_PUT_NEW_OWN_BY_ID
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_PUT_NEW_OWN_BY_ID_LONG
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_PUT_NEW_OWN_BY_ID_SHORT

/**
 * Applies three coordinated improvements behind `Save & share any moment`:
 *
 * 1. **`useCurrentHistoryMoment` (`fn#38601`)**: forces `canShare = true` even for celebrity /
 *    restricted accounts when `RNFBConfigModule[configKey]` is active, unlocking History Share.
 * 2. **Rewind video config mapper (`fn#21260`)**: forces `tikTokWatermark = false` when active so
 *    exported TimeTravel/Rewind videos never embed a watermark.
 * 3. **`useShareMoment` (`fn#56931`)**: when active and `moment.video_url != null`, downloads
 *    `moment.video_url` as `.mp4` and skips `markImage` photo watermarking so sharing a video
 *    Memory shares the actual raw `.mp4` video instead of downgrading to a static `.jpg` thumbnail.
 */
internal object MomentSaveShareRewriter {

    fun applyUnlockMomentSavingAndSharing(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.UnlockMomentSavingAndSharing,
    ): RelocationResult {
        val sites = ArrayList<AppliedSite>(3)
        val configKeyId = stringIds.getValue(mutation.configKey)

        sites.addAll(patchUseCurrentHistoryMoment(doc, stringIds, configKeyId, mutation.label))
        sites.addAll(patchRewindWatermark(doc, stringIds, configKeyId, mutation.label))
        sites.addAll(patchUseShareMomentVideo(doc, stringIds, configKeyId, mutation.label))

        return RelocationResult(sites)
    }

    /**
     * In `useCurrentHistoryMoment` (`fn#38601`), intercepts right after `Not rCanShare, rCel`
     * (immediately following `GetById rCel, rContact, "celebrity"`) and sets `rCanShare = true`
     * when `RNFBConfigModule[configKey]` is active. Preserves `orig.frameSize` (`22`) because the
     * function contains a stack-top `Call` instruction.
     */
    private fun patchUseCurrentHistoryMoment(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        configKeyId: Int,
        label: String,
    ): List<AppliedSite> {
        val fn = RNFBConfigGuardRewriter.findUniqueTarget(
            doc = doc,
            stringIds = stringIds,
            functionName = "useCurrentHistoryMoment",
            requiredStrings = listOf("celebrity", "canShare", "isOwnMoment"),
        )
        require(!fn.overflowed && (fn.flags and FLAG_HAS_DEBUG_INFO) == 0) {
            "useCurrentHistoryMoment fn#${fn.index} uses unsupported header/debug flags."
        }
        val origCode = doc.copySlice(fn.codeOffset, fn.codeSize)
        val celebrityId = stringIds.getValue("celebrity")
        val canShareId = stringIds.getValue("canShare")
        val putCanShare = findPutNewOwnById(origCode, canShareId)

        // Locate `GetById*(rCel, _, "celebrity") -> Not rCanShare, rCel` BEFORE React Compiler's
        // memo-cache check so `canShare` is updated before the memo slot comparison (zero thrashing).
        var insertOff = -1
        var canShareReg = -1
        var pos = 0
        while (pos < origCode.size) {
            val step = HbcOpcodes.stepInstruction(origCode, pos, origCode.size)
            val getCel = HbcDecoder.decodeGetById(origCode, pos, origCode.size)
            if (getCel != null && getCel.stringId == celebrityId) {
                val notPos = pos + step
                if (notPos + 3 <= origCode.size && origCode[notPos] == OP_NOT) {
                    val notDst = origCode[notPos + 1].toInt() and 0xff
                    val notSrc = origCode[notPos + 2].toInt() and 0xff
                    if (notSrc == getCel.dstReg && notDst == putCanShare.valReg) {
                        require(insertOff < 0) {
                            "Ambiguous celebrity -> Not canShare site in useCurrentHistoryMoment fn#${fn.index}."
                        }
                        insertOff = notPos + 3
                        canShareReg = notDst
                    }
                }
            }
            pos += step
        }
        require(insertOff >= 0 && canShareReg >= 0) {
            "Could not locate GetById('celebrity') -> Not canShare in useCurrentHistoryMoment fn#${fn.index}."
        }

        val scratch = findDeadLowRegisters(
            code = origCode,
            atPc = insertOff,
            frameSize = fn.frameSize,
            exclude = setOf(canShareReg),
            count = 3,
            exceptionHandlers = HbcRelocator.readExceptionHandlers(doc, fn),
        )
        val (s0, s1, s2) = scratch

        val jumpStub = byteArrayOf(OP_JMP_LONG, 0, 0, 0, 0)
        val insertion = HbcRelocator.insertAndAdjustJumpsWithMap(
            origCode = origCode,
            insertOff = insertOff,
            insertedBlock = jumpStub,
            label = "useCurrentHistoryMoment",
            redirectTargetsAtInsertOff = true,
        )
        val body = insertion.code
        val stubOff = insertion.insertedAtPc
        val trampolineOff = body.size
        HbcOpcodes.writeU32Le(body, stubOff + 1, (trampolineOff - stubOff).toLong() and 0xffffffffL)
        val resumePc = insertion.origToNewPc.getValue(insertOff)

        val baseCache = maxOf(fn.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(origCode)) + 1
        val asm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = body.size + 140)
        asm.emitRaw(body)

        val lblEnable = asm.createLabel("forceCanShare")
        val lblResume = asm.createLabel("resume")
        RNFBConfigGuardRewriter.emitCachedConfigCheck(
            asm = asm,
            doc = doc,
            stringIds = stringIds,
            r0 = s0,
            r1 = s1,
            r2 = s2,
            configKeyId = configKeyId,
            onTrue = lblEnable,
            onFalse = lblResume,
        )

        asm.bind(lblEnable)
        asm.loadConstOp(OP_LOAD_CONST_TRUE, canShareReg)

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
            siteLabel = "$label:canShare",
            exceptionHandlerMap = insertion.origToNewPc,
        ).sites
    }

    /**
     * In the Rewind / TimeTravel config mapper (`fn#21260`), intercepts right before
     * `PutNewOwnById rObj, rVal, "tikTokWatermark"` and sets `rVal = false` when active.
     */
    private fun patchRewindWatermark(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        configKeyId: Int,
        label: String,
    ): List<AppliedSite> {
        val fn = RNFBConfigGuardRewriter.findUniqueTarget(
            doc = doc,
            stringIds = stringIds,
            functionName = "",
            requiredStrings = listOf("tiktok_watermark", "tikTokWatermark", "moment_uids"),
        )
        require(!fn.overflowed && (fn.flags and FLAG_HAS_DEBUG_INFO) == 0) {
            "Rewind mapper fn#${fn.index} uses unsupported header/debug flags."
        }
        val origCode = doc.copySlice(fn.codeOffset, fn.codeSize)
        val wmId = stringIds.getValue("tikTokWatermark")
        val site = findPutNewOwnById(origCode, wmId)

        val hasStackTopCall = HbcDecoder.containsStackTopCallOp(origCode)
        val s0: Int
        val s1: Int
        val s2: Int
        val newFrameSize: Int
        if (hasStackTopCall) {
            val scratch = findDeadLowRegisters(
                code = origCode,
                atPc = site.offset,
                frameSize = fn.frameSize,
                exclude = setOf(site.objReg, site.valReg),
                count = 3,
                exceptionHandlers = HbcRelocator.readExceptionHandlers(doc, fn),
            )
            s0 = scratch[0]
            s1 = scratch[1]
            s2 = scratch[2]
            newFrameSize = fn.frameSize
        } else {
            s0 = fn.frameSize
            s1 = fn.frameSize + 1
            s2 = fn.frameSize + 2
            newFrameSize = s2 + 1 + CALL2_OUTGOING_SLOTS
        }

        val jumpStub = byteArrayOf(OP_JMP_LONG, 0, 0, 0, 0)
        val insertion = HbcRelocator.insertAndAdjustJumpsWithMap(origCode, site.offset, jumpStub, "rewindWatermark")
        val body = insertion.code
        val stubOff = insertion.insertedAtPc
        val trampolineOff = body.size
        HbcOpcodes.writeU32Le(body, stubOff + 1, (trampolineOff - stubOff).toLong() and 0xffffffffL)
        val resumePc = insertion.origToNewPc.getValue(site.offset)

        val baseCache = maxOf(fn.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(origCode)) + 1
        val asm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = body.size + 140)
        asm.emitRaw(body)

        val lblDisableWm = asm.createLabel("disableTikTokWm")
        val lblResume = asm.createLabel("resume")
        RNFBConfigGuardRewriter.emitCachedConfigCheck(
            asm = asm,
            doc = doc,
            stringIds = stringIds,
            r0 = s0,
            r1 = s1,
            r2 = s2,
            configKeyId = configKeyId,
            onTrue = lblDisableWm,
            onFalse = lblResume,
        )

        asm.bind(lblDisableWm)
        asm.loadConstOp(OP_LOAD_CONST_FALSE, site.valReg)

        asm.bind(lblResume)
        val backOff = asm.pc
        asm.emitByte(OP_JMP_LONG)
        asm.emitI32Le(resumePc - backOff)

        return HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = fn,
            newCode = asm.finish(),
            newFrameSize = newFrameSize,
            newHighestReadCacheIndex = maxOf(fn.highestReadCacheIndex, asm.highestReadCacheIndex),
            siteLabel = "$label:rewindNoWatermark",
            exceptionHandlerMap = insertion.origToNewPc,
        ).sites
    }

    /**
     * In `useShareMoment` (`fn#56931`), upgrades sharing video Memories:
     * - Before `Call2 r12, getCdnDownloadUrl, undefined, rThumbUrl`, if active and
     *   `moment.video_url != null`, replaces `rThumbUrl` with `moment.video_url`.
     * - After `LoadConstString rExt, "jpg"`, if active and `moment.video_url != null`, switches
     *   `rExt` to `"mp4"`.
     * - Before the `markImage` watermarking block (`+0245`), if active and `moment.video_url != null`,
     *   jumps straight to `Share.open({ url: r4 })` (`+0499`) so the raw `.mp4` is shared directly.
     */
    private fun patchUseShareMomentVideo(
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
                "Error watermarking memory image",
                "useShareMoment",
                "getCdnDownloadUrl",
            ),
        )
        require(!fn.overflowed && (fn.flags and FLAG_HAS_DEBUG_INFO) == 0) {
            "useShareMoment fn#${fn.index} uses unsupported header/debug flags."
        }
        val origCode = doc.copySlice(fn.codeOffset, fn.codeSize)
        val thumbUrlId = stringIds.getValue("thumbnail_url")
        val videoUrlId = stringIds.getValue("video_url")
        val jpgId = stringIds.getValue("jpg")
        val mp4Id = stringIds.getValue("mp4")
        val markImageId = stringIds.getValue("markImage")
        val openId = stringIds.getValue("open")
        val typeId = stringIds["type"] ?: doc.resolveStringIds(setOf("type")).getValue("type")
        val videoMp4Id = stringIds["video/mp4"] ?: doc.resolveStringIds(setOf("video/mp4")).getValue("video/mp4")

        // 1. Locate `GetById rUrl, rMomentCopy, "thumbnail_url"` followed by `Call2 ..., rUrl`.
        var urlSwapInsertOff = -1
        var urlReg = -1
        var momentReg = -1
        var jpgSwapInsertOff = -1
        var jpgReg = -1
        var markBlockStartOff = -1
        var shareOpenBlockOff = -1
        var shareOpenCalleeReg = -1
        var shareOpenCallOff = -1
        var shareOpenThisReg = -1
        var shareOpenOptionsReg = -1

        var pos = 0
        var prevMovSrc = -1
        var prevMovDst = -1
        while (pos < origCode.size) {
            val op = origCode[pos]
            val step = HbcOpcodes.stepInstruction(origCode, pos, origCode.size)
            val sid = HbcDecoder.extractStringId(origCode, pos, origCode.size)
            if (op == HbcOpcodes.OP_MOV) {
                prevMovDst = origCode[pos + 1].toInt() and 0xff
                prevMovSrc = origCode[pos + 2].toInt() and 0xff
            } else {
                if ((op == OP_GET_BY_ID_SHORT || op == OP_GET_BY_ID || op == OP_GET_BY_ID_LONG) &&
                    sid == thumbUrlId && urlSwapInsertOff < 0
                ) {
                    val dst = origCode[pos + 1].toInt() and 0xff
                    val obj = origCode[pos + 2].toInt() and 0xff
                    val nextPos = pos + step
                    if (nextPos < origCode.size && origCode[nextPos] == OP_CALL2) {
                        urlReg = dst
                        momentReg = if (obj == prevMovDst && prevMovSrc >= 0) prevMovSrc else obj
                        urlSwapInsertOff = nextPos
                    }
                }
                if ((op == OP_LOAD_CONST_STRING || op == OP_LOAD_CONST_STRING_LONG_INDEX) &&
                    sid == jpgId && jpgSwapInsertOff < 0
                ) {
                    jpgReg = origCode[pos + 1].toInt() and 0xff
                    jpgSwapInsertOff = pos + step
                }
                if ((op == OP_GET_BY_ID_SHORT || op == OP_GET_BY_ID || op == OP_GET_BY_ID_LONG) &&
                    sid == markImageId && markBlockStartOff < 0
                ) {
                    // Jump back to the `LoadFromEnvironment` that starts the markImage try block (2 insns prior).
                    markBlockStartOff = findPrecedingLoadFromEnv(origCode, pos)
                }
                if ((op == OP_GET_BY_ID_SHORT || op == OP_GET_BY_ID || op == OP_GET_BY_ID_LONG) &&
                    sid == openId && shareOpenBlockOff < 0
                ) {
                    shareOpenBlockOff = findPrecedingLoadFromEnv(origCode, pos)
                    shareOpenCalleeReg = origCode[pos + 1].toInt() and 0xff
                }
                if (shareOpenCalleeReg >= 0 && shareOpenCallOff < 0 && op == OP_CALL2 && pos + 5 <= origCode.size &&
                    (origCode[pos + 2].toInt() and 0xff) == shareOpenCalleeReg
                ) {
                    shareOpenCallOff = pos
                    shareOpenThisReg = origCode[pos + 3].toInt() and 0xff
                    shareOpenOptionsReg = origCode[pos + 4].toInt() and 0xff
                }
                prevMovDst = -1
                prevMovSrc = -1
            }
            pos += step
        }
        require(
            urlSwapInsertOff >= 0 &&
                jpgSwapInsertOff >= 0 &&
                markBlockStartOff >= 0 &&
                shareOpenBlockOff > markBlockStartOff &&
                shareOpenCallOff > shareOpenBlockOff,
        ) {
            "Could not locate all video-share hook sites in useShareMoment fn#${fn.index} " +
                "(url=$urlSwapInsertOff, jpg=$jpgSwapInsertOff, mark=$markBlockStartOff, " +
                "open=$shareOpenBlockOff, openCall=$shareOpenCallOff)."
        }

        // Compose the 4 compact 5-byte JmpLong stub insertions in ascending order, chaining origToNewPc maps.
        val stub1 = byteArrayOf(OP_JMP_LONG, 0, 0, 0, 0)
        val ins1 = HbcRelocator.insertAndAdjustJumpsWithMap(origCode, urlSwapInsertOff, stub1, "shareMoment:url")
        val jpgOff1 = ins1.origToNewPc.getValue(jpgSwapInsertOff)

        val stub2 = byteArrayOf(OP_JMP_LONG, 0, 0, 0, 0)
        val ins2 = HbcRelocator.insertAndAdjustJumpsWithMap(ins1.code, jpgOff1, stub2, "shareMoment:ext")
        val markOff2 = ins2.origToNewPc.getValue(ins1.origToNewPc.getValue(markBlockStartOff))

        val stub3 = byteArrayOf(OP_JMP_LONG, 0, 0, 0, 0)
        val ins3 = HbcRelocator.insertAndAdjustJumpsWithMap(ins2.code, markOff2, stub3, "shareMoment:skipMark")
        val openCallOff3 = ins3.origToNewPc.getValue(ins2.origToNewPc.getValue(ins1.origToNewPc.getValue(shareOpenCallOff)))

        val stub4 = byteArrayOf(OP_JMP_LONG, 0, 0, 0, 0)
        val ins4 = HbcRelocator.insertAndAdjustJumpsWithMap(ins3.code, openCallOff3, stub4, "shareMoment:mimeType")

        // Compose total origToNewPc map across all 4 insertions for exact exception-handler remapping.
        val totalMap = HashMap<Int, Int>(ins1.origToNewPc.size)
        for ((origPc, pc1) in ins1.origToNewPc) {
            val pc2 = ins2.origToNewPc.getValue(pc1)
            val pc3 = ins3.origToNewPc.getValue(pc2)
            val pc4 = ins4.origToNewPc.getValue(pc3)
            totalMap[origPc] = pc4
        }

        val body = ins4.code
        val stub1Pc = ins4.origToNewPc.getValue(ins3.origToNewPc.getValue(ins2.origToNewPc.getValue(ins1.insertedAtPc)))
        val stub2Pc = ins4.origToNewPc.getValue(ins3.origToNewPc.getValue(ins2.insertedAtPc))
        val stub3Pc = ins4.origToNewPc.getValue(ins3.insertedAtPc)
        val stub4Pc = ins4.insertedAtPc

        val resume1Pc = totalMap.getValue(urlSwapInsertOff)
        val resume2Pc = totalMap.getValue(jpgSwapInsertOff)
        val resume3Pc = totalMap.getValue(markBlockStartOff)
        val openTargetPc = totalMap.getValue(shareOpenBlockOff)
        val resume4Pc = totalMap.getValue(shareOpenCallOff)

        val excHandlers = HbcRelocator.readExceptionHandlers(doc, fn)
        val scratch1 = findDeadLowRegisters(origCode, urlSwapInsertOff, fn.frameSize, exclude = setOf(urlReg, momentReg), count = 3, exceptionHandlers = excHandlers)
        val scratch2 = findDeadLowRegisters(origCode, jpgSwapInsertOff, fn.frameSize, exclude = setOf(jpgReg, momentReg), count = 3, exceptionHandlers = excHandlers)
        val scratch3 = findDeadLowRegistersAtAll(origCode, listOf(markBlockStartOff, shareOpenBlockOff), fn.frameSize, exclude = setOf(momentReg), count = 3, exceptionHandlers = excHandlers)
        val scratch4 = findDeadLowRegisters(
            origCode,
            shareOpenCallOff,
            fn.frameSize,
            exclude = setOf(momentReg, shareOpenCalleeReg, shareOpenThisReg, shareOpenOptionsReg),
            count = 3,
            exceptionHandlers = excHandlers,
        )

        val baseCache = maxOf(fn.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(origCode)) + 1
        val asm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = body.size + 560)
        asm.emitRaw(body)

        // Trampoline 1: if (active && moment.video_url) urlReg = moment.video_url
        val tramp1Off = asm.pc
        val (a0, a1, a2) = scratch1
        val lbl1Check = asm.createLabel("t1Check")
        val lbl1Resume = asm.createLabel("t1Resume")
        RNFBConfigGuardRewriter.emitCachedConfigCheck(asm, doc, stringIds, a0, a1, a2, configKeyId, lbl1Check, lbl1Resume)
        asm.bind(lbl1Check)
        asm.getById(a0, momentReg, videoUrlId)
        asm.jmpFalse(a0, lbl1Resume)
        asm.mov(urlReg, a0)
        asm.bind(lbl1Resume)
        val j1 = asm.pc
        asm.emitByte(OP_JMP_LONG)
        asm.emitI32Le(resume1Pc - j1)

        // Trampoline 2: if (active && moment.video_url) jpgReg = "mp4"
        val tramp2Off = asm.pc
        val (b0, b1, b2) = scratch2
        val lbl2Check = asm.createLabel("t2Check")
        val lbl2Resume = asm.createLabel("t2Resume")
        RNFBConfigGuardRewriter.emitCachedConfigCheck(asm, doc, stringIds, b0, b1, b2, configKeyId, lbl2Check, lbl2Resume)
        asm.bind(lbl2Check)
        asm.getById(b0, momentReg, videoUrlId)
        asm.jmpFalse(b0, lbl2Resume)
        asm.loadConstString(jpgReg, mp4Id)
        asm.bind(lbl2Resume)
        val j2 = asm.pc
        asm.emitByte(OP_JMP_LONG)
        asm.emitI32Le(resume2Pc - j2)

        // Trampoline 3: if (active && moment.video_url) goto Share.open (skip markImage)
        val tramp3Off = asm.pc
        val (c0, c1, c2) = scratch3
        val lbl3Check = asm.createLabel("t3Check")
        val lbl3Resume = asm.createLabel("t3Resume")
        RNFBConfigGuardRewriter.emitCachedConfigCheck(asm, doc, stringIds, c0, c1, c2, configKeyId, lbl3Check, lbl3Resume)
        asm.bind(lbl3Check)
        asm.getById(c0, momentReg, videoUrlId)
        asm.jmpFalse(c0, lbl3Resume)
        val j3Open = asm.pc
        asm.emitByte(OP_JMP_LONG)
        asm.emitI32Le(openTargetPc - j3Open)
        asm.bind(lbl3Resume)
        val j3 = asm.pc
        asm.emitByte(OP_JMP_LONG)
        asm.emitI32Le(resume3Pc - j3)

        // Trampoline 4: if (active && moment.video_url) shareOptions["type"] = "video/mp4" before Share.open
        val tramp4Off = asm.pc
        val (d0, d1, d2) = scratch4
        val lbl4Check = asm.createLabel("t4Check")
        val lbl4Resume = asm.createLabel("t4Resume")
        RNFBConfigGuardRewriter.emitCachedConfigCheck(asm, doc, stringIds, d0, d1, d2, configKeyId, lbl4Check, lbl4Resume)
        asm.bind(lbl4Check)
        asm.getById(d0, momentReg, videoUrlId)
        asm.jmpFalse(d0, lbl4Resume)
        asm.loadConstString(d0, typeId)
        asm.loadConstString(d1, videoMp4Id)
        asm.putByVal(shareOpenOptionsReg, d0, d1)
        asm.bind(lbl4Resume)
        val j4 = asm.pc
        asm.emitByte(OP_JMP_LONG)
        asm.emitI32Le(resume4Pc - j4)

        val finalCode = asm.finish()
        HbcOpcodes.writeU32Le(finalCode, stub1Pc + 1, (tramp1Off - stub1Pc).toLong() and 0xffffffffL)
        HbcOpcodes.writeU32Le(finalCode, stub2Pc + 1, (tramp2Off - stub2Pc).toLong() and 0xffffffffL)
        HbcOpcodes.writeU32Le(finalCode, stub3Pc + 1, (tramp3Off - stub3Pc).toLong() and 0xffffffffL)
        HbcOpcodes.writeU32Le(finalCode, stub4Pc + 1, (tramp4Off - stub4Pc).toLong() and 0xffffffffL)

        return HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = fn,
            newCode = finalCode,
            newFrameSize = fn.frameSize,
            newHighestReadCacheIndex = maxOf(fn.highestReadCacheIndex, asm.highestReadCacheIndex),
            siteLabel = "$label:shareVideoMemory",
            exceptionHandlerMap = totalMap,
        ).sites
    }

    private data class PutSite(val offset: Int, val objReg: Int, val valReg: Int)

    private fun findPutNewOwnById(code: ByteArray, propId: Int): PutSite {
        var found: PutSite? = null
        var pos = 0
        while (pos < code.size) {
            val op = code[pos]
            val step = HbcOpcodes.stepInstruction(code, pos, code.size)
            val isPut = op == OP_PUT_NEW_OWN_BY_ID_SHORT ||
                op == OP_PUT_NEW_OWN_BY_ID ||
                op == OP_PUT_NEW_OWN_BY_ID_LONG
            if (isPut && HbcDecoder.extractStringId(code, pos, code.size) == propId) {
                require(found == null) { "Ambiguous PutNewOwnById site for stringId=$propId." }
                found = PutSite(
                    offset = pos,
                    objReg = code[pos + 1].toInt() and 0xff,
                    valReg = code[pos + 2].toInt() and 0xff,
                )
            }
            pos += step
        }
        return requireNotNull(found) { "Could not locate PutNewOwnById for stringId=$propId." }
    }

    private fun findPrecedingLoadFromEnv(code: ByteArray, targetPos: Int): Int {
        var lastLoadFromEnv = -1
        var pos = 0
        while (pos < targetPos) {
            val op = code[pos]
            if (op == HbcOpcodes.OP_LOAD_FROM_ENVIRONMENT || op == HbcOpcodes.OP_LOAD_FROM_ENVIRONMENT_L) {
                lastLoadFromEnv = pos
            }
            pos += HbcOpcodes.stepInstruction(code, pos, code.size)
        }
        require(lastLoadFromEnv >= 0) { "No LoadFromEnvironment preceding +$targetPos." }
        return lastLoadFromEnv
    }

    /**
     * Finds [count] registers in `0 until (frameSize - CALL2_OUTGOING_SLOTS)` that are definitely
     * dead at [atPc] (never read before being overwritten on any reachable path from [atPc]).
     */
    internal fun findDeadLowRegisters(
        code: ByteArray,
        atPc: Int,
        frameSize: Int,
        exclude: Set<Int>,
        count: Int,
        exceptionHandlers: List<Triple<Int, Int, Int>> = emptyList(),
    ): List<Int> = findDeadLowRegistersAtAll(
        code = code,
        atPcs = listOf(atPc),
        frameSize = frameSize,
        exclude = exclude,
        count = count,
        exceptionHandlers = exceptionHandlers,
    )

    /**
     * Finds [count] registers in `0 until (frameSize - CALL2_OUTGOING_SLOTS)` that are dead at
     * every PC in [atPcs] (safe for multi-exit trampolines and exception-handler filters).
     */
    internal fun findDeadLowRegistersAtAll(
        code: ByteArray,
        atPcs: List<Int>,
        frameSize: Int,
        exclude: Set<Int>,
        count: Int,
        exceptionHandlers: List<Triple<Int, Int, Int>> = emptyList(),
    ): List<Int> {
        require(atPcs.isNotEmpty()) { "atPcs must not be empty." }
        val maxReg = frameSize - CALL2_OUTGOING_SLOTS - 1
        require(maxReg >= count - 1) {
            "Function frameSize=$frameSize leaves insufficient Call2-safe registers (maxReg=$maxReg)."
        }

        // Conservative backward liveness over the function's CFG (normal edges + jumps + catch handlers).
        val insnPcs = ArrayList<Int>()
        val pcToIdx = HashMap<Int, Int>()
        var pos = 0
        while (pos < code.size) {
            pcToIdx[pos] = insnPcs.size
            insnPcs.add(pos)
            pos += HbcOpcodes.stepInstruction(code, pos, code.size)
        }
        val n = insnPcs.size
        val liveIn = Array(n) { BooleanArray(frameSize) }
        val liveOut = Array(n) { BooleanArray(frameSize) }
        val succs = Array(n) { i ->
            val pc = insnPcs[i]
            val op = code[pc]
            val list = ArrayList<Int>(4)
            val jmp = HbcDecoder.decodeJump(code, pc, code.size)
            if (jmp != null) {
                pcToIdx[jmp.targetRelPc]?.let { list.add(it) }
                if (op != HbcOpcodes.OP_JMP && op != OP_JMP_LONG && i + 1 < n) {
                    list.add(i + 1)
                }
            } else if (op != HbcOpcodes.OP_RET && op != HbcOpcodes.OP_UNREACHABLE &&
                (op.toInt() and 0xff) != 0x5f && i + 1 < n
            ) {
                list.add(i + 1)
            }
            for ((start, end, target) in exceptionHandlers) {
                if (pc in start until end) {
                    pcToIdx[target]?.let { if (it !in list) list.add(it) }
                }
            }
            list
        }
        val access = Array(n) { i -> HbcOpcodes.instructionRegAccess(code, insnPcs[i], code.size, frameSize) }

        var changed = true
        while (changed) {
            changed = false
            for (i in n - 1 downTo 0) {
                val outArr = liveOut[i]
                for (s in succs[i]) {
                    val sIn = liveIn[s]
                    for (r in 0 until frameSize) {
                        if (sIn[r] && !outArr[r]) {
                            outArr[r] = true
                            changed = true
                        }
                    }
                }
                val inArr = liveIn[i]
                val acc = access[i]
                for (r in 0 until frameSize) {
                    var isLive = outArr[r]
                    for (w in acc.writes) {
                        if (w == r) {
                            isLive = false
                            break
                        }
                    }
                    for (rd in acc.reads) {
                        if (rd == r) {
                            isLive = true
                            break
                        }
                    }
                    if (isLive != inArr[r]) {
                        inArr[r] = isLive
                        changed = true
                    }
                }
            }
        }

        val indices = atPcs.map { pc ->
            pcToIdx[pc] ?: error("atPc=+$pc is not an instruction boundary.")
        }
        val dead = ArrayList<Int>(count)
        for (r in 0..maxReg) {
            if (r !in exclude && indices.none { liveIn[it][r] }) {
                dead.add(r)
                if (dead.size == count) return dead
            }
        }
        error("Only found ${dead.size}/$count Call2-safe dead registers at $atPcs (frameSize=$frameSize, maxReg=$maxReg).")
    }
}
