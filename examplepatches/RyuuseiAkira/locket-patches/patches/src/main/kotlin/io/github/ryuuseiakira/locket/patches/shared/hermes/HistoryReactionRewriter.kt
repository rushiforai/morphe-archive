// patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/shared/hermes/HistoryReactionRewriter.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / History reaction payload from_memory: true rewriter

package io.github.ryuuseiakira.locket.patches.shared.hermes

import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcDocument.Companion.FLAG_HAS_DEBUG_INFO
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcDocument.Companion.MAX_SMALL_FRAME_SIZE
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_ASYNC_BREAK_CHECK
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_CALL2
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_CONST_TRUE
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_PARAM
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_START_GENERATOR

internal object HistoryReactionRewriter {

    val FROM_MEMORY_CANDIDATES = listOf(
        "holly-berry",
        "house-crack",
        "funnel-plot",
        "cup-outline",
        "feed-merged",
        "format-size",
    )

    fun applyFixHistoryReactionPayload(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.FixHistoryReactionPayload,
    ): AppliedSite {
        val fromMemoryId = stringIds.getValue(mutation.propertyName)
        require(doc.isIdentifier(fromMemoryId)) {
            "Property '${mutation.propertyName}' (id=$fromMemoryId) must be StringKind::Identifier."
        }
        val ownerId = stringIds.getValue("owner_uid")
        val reactionId = stringIds.getValue("reaction")
        val intensityId = stringIds.getValue("intensity")
        val reactToMomentId = stringIds.getValue("reactToMoment")

        val anonFuncs = doc.functionsNamed(stringIds.getValue("?anon_0_")) +
            doc.functionsNamed(stringIds.getValue(""))

        var matchedFn: FunctionMeta? = null
        var matchedLoadParamRel = -1
        var matchedIntensityReg = -1
        var matchedPutPos = -1
        var matchedPut: PutNewOwnMatch? = null
        var matchCount = 0

        for (fn in anonFuncs) {
            if (fn.codeSize < 24 || doc.byteAt(fn.codeOffset) != OP_START_GENERATOR) continue
            val code = doc.copySlice(fn.codeOffset, fn.codeSize)
            if (!HbcDecoder.containsAllStringRefs(code, listOf(ownerId, reactionId, intensityId, reactToMomentId))) {
                continue
            }

            val param3Loads = LinkedHashMap<Int, Int>() // reg -> relPos
            val recentPuts = ArrayList<PutNewOwnMatch>(8)
            var pos = 0
            while (pos < code.size) {
                if (code[pos] == OP_LOAD_PARAM && pos + 3 <= code.size && (code[pos + 2].toInt() and 0xff) == 3) {
                    param3Loads[code[pos + 1].toInt() and 0xff] = pos
                }
                val put = HbcDecoder.decodePutNewOwnById(code, pos)
                if (put != null) {
                    recentPuts.add(put)
                    if (recentPuts.size >= 3) {
                        val p1 = recentPuts[recentPuts.size - 3]
                        val p2 = recentPuts[recentPuts.size - 2]
                        val p3 = recentPuts[recentPuts.size - 1]
                        val loadPos = param3Loads[p3.valReg]
                        if (p1.stringId == ownerId &&
                            p2.stringId == reactionId &&
                            p3.stringId == intensityId &&
                            p1.objReg == p2.objReg &&
                            p2.objReg == p3.objReg &&
                            loadPos != null
                        ) {
                            matchCount++
                            matchedFn = fn
                            matchedLoadParamRel = loadPos
                            matchedIntensityReg = p3.valReg
                            matchedPutPos = pos
                            matchedPut = p3
                        }
                    }
                }
                pos += HbcOpcodes.stepInstruction(code, pos, code.size)
            }
        }

        require(matchCount == 1 && matchedFn != null && matchedPut != null && matchedPutPos >= 0) {
            "Expected 1 History reactToMoment generator payload site, found $matchCount."
        }

        val loadPatch = byteArrayOf(OP_LOAD_CONST_TRUE, matchedIntensityReg.toByte(), OP_ASYNC_BREAK_CHECK)
        val fitsInPlace = (matchedPut.idWidth == 1 && fromMemoryId <= 0xff) ||
            (matchedPut.idWidth == 2 && fromMemoryId <= 0xffff) ||
            matchedPut.idWidth == 4
        if (fitsInPlace) {
            val loadAbs = matchedFn.codeOffset + matchedLoadParamRel
            doc.writeBytes(loadAbs, loadPatch)
            doc.writeStringIdOperand(
                offset = matchedFn.codeOffset + matchedPut.idOffset,
                width = matchedPut.idWidth,
                stringId = fromMemoryId,
                label = mutation.propertyName,
            )

            return AppliedSite(
                label = mutation.label,
                functionIndex = matchedFn.index,
                patchOffset = loadAbs,
                byteCount = 3 + matchedPut.len,
                register = matchedIntensityReg,
            )
        }

        val origCode = doc.copySlice(matchedFn.codeOffset, matchedFn.codeSize)
        val longPut = ByteArray(7)
        longPut[0] = HbcOpcodes.OP_PUT_NEW_OWN_BY_ID_LONG
        longPut[1] = matchedPut.objReg.toByte()
        longPut[2] = matchedPut.valReg.toByte()
        HbcOpcodes.writeU32Le(longPut, 3, fromMemoryId.toLong() and 0xffffffffL)
        val outcome = HbcRelocator.insertMultipleAndAdjustJumps(
            origCode = origCode,
            insertions = emptyList(),
            label = mutation.label,
            replacements = mapOf(
                matchedLoadParamRel to loadPatch,
                matchedPutPos to longPut,
            ),
        )
        return HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = matchedFn,
            newCode = outcome.code,
            newFrameSize = matchedFn.frameSize,
            newHighestReadCacheIndex = matchedFn.highestReadCacheIndex,
            siteLabel = mutation.label,
            exceptionHandlerMap = outcome.origToNewPc,
            exceptionHandlerEndMap = outcome.origEndToNewPc,
        ).sites.single()
    }

    /**
     * Injects `reduceMotion: "never"` (Reanimated's `ReduceMotion.Never` string enum) into the
     * `AnimatedEmojiV2` reaction rain timing config right after `PutNewOwnById rCfgObj, rRes, "easing"`,
     * keeping reaction emoji rain visible even when Android *"Remove animations"* is enabled.
     */
    fun applyKeepReactionAnimations(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.KeepReactionAnimations,
    ): RelocationResult {
        val reduceMotionId = stringIds.getValue("reduceMotion")
        require(doc.isIdentifier(reduceMotionId)) {
            "Property 'reduceMotion' (id=$reduceMotionId) must be StringKind::Identifier."
        }
        val neverId = stringIds.getValue("never")
        val emptyId = stringIds.getValue("")
        val easingTypeId = stringIds.getValue("Easing")
        val inId = stringIds.getValue("in")
        val quadId = stringIds.getValue("quad")
        val easingPropId = stringIds.getValue("easing")
        val withDelayId = stringIds.getValue("withDelay")
        val intensityId = stringIds.getValue("intensity")
        val onFinishedId = stringIds.getValue("onFinished")

        val anchorIds = listOf(easingTypeId, inId, quadId, easingPropId, withDelayId, intensityId, onFinishedId)
        val candidates = doc.functionsNamed(emptyId).filter { fn ->
            HbcDecoder.containsAllStringRefs(doc, fn, anchorIds)
        }
        require(candidates.size == 1) {
            "Expected 1 anonymous AnimatedEmojiV2 reaction timing function matching $anchorIds, found ${candidates.size}."
        }
        val orig = doc.readFunctionMeta(candidates.single().index)
        require(!orig.overflowed) {
            "Reaction animation fn#${orig.index} unexpectedly uses overflowed header."
        }
        require((orig.flags and FLAG_HAS_DEBUG_INFO) == 0) {
            "Reaction animation fn#${orig.index} unexpectedly carries debug info."
        }

        val origCode = doc.copySlice(orig.codeOffset, orig.codeSize)
        val insnPcs = ArrayList<Int>(origCode.size / 3 + 1)
        var scanPos = 0
        while (scanPos < origCode.size) {
            insnPcs.add(scanPos)
            scanPos += HbcOpcodes.stepInstruction(origCode, scanPos, origCode.size)
        }

        var matchCount = 0
        var matchedCfgObjReg = -1
        var matchedResReg = -1
        var matchedInsertPc = -1

        for (i in 0 until insnPcs.size - 5) {
            val g0 = HbcDecoder.decodeGetById(origCode, insnPcs[i], origCode.size) ?: continue
            if (g0.stringId != easingTypeId) continue

            val g1 = HbcDecoder.decodeGetById(origCode, insnPcs[i + 1], origCode.size) ?: continue
            if (g1.stringId != inId || g1.objReg != g0.dstReg) continue

            val g2 = HbcDecoder.decodeGetById(origCode, insnPcs[i + 2], origCode.size) ?: continue
            if (g2.stringId != easingTypeId) continue

            val g3 = HbcDecoder.decodeGetById(origCode, insnPcs[i + 3], origCode.size) ?: continue
            if (g3.stringId != quadId || g3.objReg != g2.dstReg) continue

            val callPc = insnPcs[i + 4]
            if (origCode[callPc] != OP_CALL2) continue
            val callDst = origCode[callPc + 1].toInt() and 0xff
            val callCallee = origCode[callPc + 2].toInt() and 0xff
            val callThis = origCode[callPc + 3].toInt() and 0xff
            val callArg0 = origCode[callPc + 4].toInt() and 0xff
            if (callCallee != g1.dstReg || callThis != g0.dstReg || callArg0 != g3.dstReg) continue

            val putPc = insnPcs[i + 5]
            val p5 = HbcDecoder.decodePutNewOwnById(origCode, putPc, origCode.size) ?: continue
            if (p5.stringId != easingPropId || p5.valReg != callDst) continue

            matchCount++
            matchedCfgObjReg = p5.objReg
            matchedResReg = callDst
            matchedInsertPc = putPc + p5.len
        }

        require(matchCount == 1 && matchedCfgObjReg >= 0 && matchedResReg >= 0 && matchedInsertPc > 0) {
            "Expected 1 Easing.in(Easing.quad) -> PutNewOwnById('easing') site in fn#${orig.index}, found $matchCount."
        }

        val nextAccess = if (matchedInsertPc < origCode.size) {
            HbcOpcodes.instructionRegAccess(origCode, matchedInsertPc, origCode.size, orig.frameSize)
        } else {
            null
        }
        val canReuseRes = matchedResReg != matchedCfgObjReg &&
            nextAccess != null &&
            matchedResReg in nextAccess.writes &&
            matchedResReg !in nextAccess.reads &&
            !HbcDecoder.canReadBeforeWrite(origCode, listOf(matchedInsertPc), matchedResReg, orig.frameSize)

        val rScratch: Int
        val newFrameSize: Int
        if (canReuseRes) {
            rScratch = matchedResReg
            newFrameSize = orig.frameSize
        } else {
            require(!HbcDecoder.containsStackTopCallOp(origCode)) {
                "Cannot grow frameSize on reaction animation fn#${orig.index} containing stack-top call ops."
            }
            val maxUsed = HbcDecoder.maxUsedLocalRegister(origCode)
            val maxOutgoing = HbcOpcodes.maxFixedCallOutgoingSlots(origCode)
            rScratch = maxUsed + 1
            newFrameSize = maxOf(orig.frameSize + 1, rScratch + 1 + maxOutgoing)
            require(newFrameSize <= MAX_SMALL_FRAME_SIZE) {
                "Expanded frameSize=$newFrameSize for reaction animation fn#${orig.index} exceeds SmallFuncHeader limit ($MAX_SMALL_FRAME_SIZE)."
            }
        }

        val insAsm = HbcAssembler(doc, initialReadCacheIndex = 1, initialCapacity = 16)
        insAsm.loadConstString(rScratch, neverId)
        insAsm.putNewOwnById(matchedCfgObjReg, rScratch, reduceMotionId)
        val insertedBlock = insAsm.finish()

        val outcome = HbcRelocator.insertAndAdjustJumpsWithMap(
            origCode = origCode,
            insertOff = matchedInsertPc,
            insertedBlock = insertedBlock,
            label = mutation.label,
        )

        return HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = orig,
            newCode = outcome.code,
            newFrameSize = newFrameSize,
            newHighestReadCacheIndex = orig.highestReadCacheIndex,
            siteLabel = mutation.label,
            exceptionHandlerMap = outcome.origToNewPc,
            exceptionHandlerEndMap = outcome.origEndToNewPc,
        )
    }
}
