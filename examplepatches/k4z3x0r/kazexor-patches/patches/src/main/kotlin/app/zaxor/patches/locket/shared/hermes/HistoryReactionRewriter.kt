/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/shared/hermes/HistoryReactionRewriter.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / History reaction payload from_memory: true rewriter

package app.zaxor.patches.locket.shared.hermes

import app.zaxor.patches.locket.shared.hermes.HbcOpcodes.OP_ASYNC_BREAK_CHECK
import app.zaxor.patches.locket.shared.hermes.HbcOpcodes.OP_LOAD_CONST_TRUE
import app.zaxor.patches.locket.shared.hermes.HbcOpcodes.OP_LOAD_PARAM
import app.zaxor.patches.locket.shared.hermes.HbcOpcodes.OP_START_GENERATOR

internal object HistoryReactionRewriter {

    val FROM_MEMORY_CANDIDATES = listOf(
        "holly-berry",
        "house-crack",
        "funnel-plot",
        "cup-outline",
        "feed-merged",
        "format-size",
        "propeller-3",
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
                            matchedPut = p3
                        }
                    }
                }
                pos += HbcOpcodes.stepInstruction(code, pos, code.size)
            }
        }

        require(matchCount == 1 && matchedFn != null && matchedPut != null) {
            "Expected 1 History reactToMoment generator payload site, found $matchCount."
        }

        val loadAbs = matchedFn.codeOffset + matchedLoadParamRel
        doc.writeBytes(
            loadAbs,
            byteArrayOf(OP_LOAD_CONST_TRUE, matchedIntensityReg.toByte(), OP_ASYNC_BREAK_CHECK),
        )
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
}
