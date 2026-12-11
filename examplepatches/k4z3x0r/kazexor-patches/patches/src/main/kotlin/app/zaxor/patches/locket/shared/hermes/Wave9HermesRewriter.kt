/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/shared/hermes/Wave9HermesRewriter.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Clean-room KazeXor HBC v96 email-auth, palette & zoom-pill rewriters

package app.zaxor.patches.locket.shared.hermes

import app.zaxor.patches.locket.shared.hermes.HbcDocument.Companion.FLAG_HAS_DEBUG_INFO
import app.zaxor.patches.locket.shared.hermes.HbcOpcodes.OP_JMP_LONG
import app.zaxor.patches.locket.shared.hermes.HbcOpcodes.OP_LESS
import app.zaxor.patches.locket.shared.hermes.HbcOpcodes.OP_LOAD_CONST_TRUE

/**
 * Clean-room KazeXor Hermes HBC v96 rewriters using zero hardcoded function offsets:
 * - [applyShowEmailLogin]: guards `androidAuthConfig()` behind `RNFBConfigModule` so the bundled
 *   email-first auth configuration stays active on re-signed builds.
 * - [applyCustomGoldColor]: scans Hermes's serialized object-value buffer for the unique Gold
 *   theme tuple (`#FFD871`, `#FFFFFF`, `#FFD871`) and repoints both accent string slots.
 * - [applyAlwaysShowZoomButton]: locates `Home`'s paired `device.minZoom < device.neutralZoom`
 *   comparison and attaches a live RNFBConfig-guarded trampoline for non-ultrawide devices.
 */
internal object Wave9HermesRewriter {

    private const val STOCK_GOLD_HEX = "#FFD871"
    private const val STOCK_WHITE_HEX = "#FFFFFF"
    private const val EMAIL_SIGN_IN_ANCHOR = "\"sign_in_auth_type_config\": \"email_primary_phone_secondary\""
    private const val EMAIL_SIGN_UP_ANCHOR = "\"create_account_auth_type_config\": \"email\""

    private data class ZoomComparisonSite(
        val lessOffset: Int,
        val resultRegister: Int,
    )

    fun applyShowEmailLogin(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.ShowEmailLogin,
    ): RelocationResult {
        val targetFn = doc.readFunctionMeta(
            RNFBConfigGuardRewriter.findUniqueTarget(
                doc = doc,
                stringIds = stringIds,
                functionName = "androidAuthConfig",
                requiredStrings = listOf("android_auth_config"),
            ).index,
        )
        val (defaultConfigId, defaultConfigJson) = doc.findUniqueStringContaining(
            needle = EMAIL_SIGN_IN_ANCHOR,
            label = "bundled android_auth_config default",
        )
        require(defaultConfigJson.contains(EMAIL_SIGN_UP_ANCHOR)) {
            "Bundled android_auth_config string #$defaultConfigId does not declare email sign-up."
        }

        return RNFBConfigGuardRewriter.guardFunctionBody(
            doc = doc,
            stringIds = stringIds,
            orig = targetFn,
            configKey = mutation.configKey,
            siteLabel = mutation.label,
        ) { asm ->
            asm.loadConstString(0, defaultConfigId)
            asm.ret(0)
        }
    }

    fun applyCustomGoldColor(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.CustomGoldColor,
    ): RelocationResult {
        val requestedHex = mutation.replacementHex.trim().uppercase()
        if (requestedHex == STOCK_GOLD_HEX) {
            return RelocationResult(emptyList())
        }
        val goldId = stringIds.getValue(STOCK_GOLD_HEX)
        val whiteId = stringIds.getValue(STOCK_WHITE_HEX)
        val targetId = stringIds.getValue(requestedHex)
        require(goldId <= 0xFFFF && whiteId <= 0xFFFF && targetId <= 0xFFFF) {
            "Theme palette string IDs must fit in u16 slots (gold=$goldId, white=$whiteId, target=$targetId)."
        }

        val needle = encodeGoldPaletteTuple(goldId, whiteId)
        val hits = scanUniqueSequence(doc, needle)
        require(hits.size == 1) {
            "Expected exactly 1 Gold palette tuple in Hermes object-value buffer, found ${hits.size}."
        }

        val matchOff = hits.single()
        doc.writeU16Le(matchOff + 1, targetId)
        doc.writeU16Le(matchOff + 7, targetId)
        return RelocationResult(
            listOf(
                AppliedSite(
                    label = mutation.label,
                    functionIndex = -1,
                    patchOffset = matchOff,
                    byteCount = needle.size,
                    register = -1,
                ),
            ),
        )
    }

    fun applyAlwaysShowZoomButton(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.AlwaysShowZoomButton,
    ): RelocationResult {
        val homeRef = RNFBConfigGuardRewriter.findUniqueTarget(
            doc = doc,
            stringIds = stringIds,
            functionName = "Home",
            requiredStrings = listOf("useCameraDevice", "HomeCaptureStage", "minZoom", "neutralZoom"),
        )
        val fn = doc.readFunctionMeta(homeRef.index)
        require(!fn.overflowed && (fn.flags and FLAG_HAS_DEBUG_INFO) == 0) {
            "Home fn#${fn.index} carries unsupported overflow/debug flags for AlwaysShowZoomButton."
        }

        val origCode = doc.copySlice(fn.codeOffset, fn.codeSize)
        val excHandlers = HbcRelocator.readExceptionHandlers(doc, fn)
        val minZoomId = stringIds.getValue("minZoom")
        val neutralZoomId = stringIds.getValue("neutralZoom")
        val configKeyId = stringIds.getValue(mutation.configKey)

        val site = locatePairedZoomComparison(origCode, minZoomId, neutralZoomId, fn.index)
        val insertOff = site.lessOffset + 4
        val (s0, s1, s2) = MomentSaveShareRewriter.findDeadLowRegisters(
            code = origCode,
            atPc = insertOff,
            frameSize = fn.frameSize,
            exclude = setOf(site.resultRegister),
            count = 3,
            exceptionHandlers = excHandlers,
        )

        val insertion = HbcRelocator.insertAndAdjustJumpsWithMap(
            origCode = origCode,
            insertOff = insertOff,
            insertedBlock = byteArrayOf(OP_JMP_LONG, 0, 0, 0, 0),
            label = "${mutation.label}:Home",
        )
        val body = insertion.code
        val trampolineOff = body.size
        val stubOff = insertion.insertedAtPc
        HbcOpcodes.writeU32Le(body, stubOff + 1, (trampolineOff - stubOff).toLong() and 0xFFFFFFFFL)
        val resumePc = insertion.origToNewPc.getValue(insertOff)

        val nextCache = maxOf(fn.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(body)) + 1
        val asm = HbcAssembler(doc, initialReadCacheIndex = nextCache, initialCapacity = body.size + 180)
        asm.emitRaw(body)

        val lblEnableZoom = asm.createLabel("kzZoomForceShow")
        val lblReturn = asm.createLabel("kzZoomResume")

        asm.jmpTrue(site.resultRegister, lblReturn)
        RNFBConfigGuardRewriter.emitCachedConfigCheck(
            asm = asm,
            doc = doc,
            stringIds = stringIds,
            r0 = s0,
            r1 = s1,
            r2 = s2,
            configKeyId = configKeyId,
            onTrue = lblEnableZoom,
            onFalse = lblReturn,
        )

        asm.bind(lblEnableZoom)
        asm.loadConstOp(OP_LOAD_CONST_TRUE, site.resultRegister)

        asm.bind(lblReturn)
        val jmpBackOff = asm.pc
        asm.emitByte(OP_JMP_LONG)
        asm.emitI32Le(resumePc - jmpBackOff)

        return HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = fn,
            newCode = asm.finish(),
            newFrameSize = fn.frameSize,
            newHighestReadCacheIndex = maxOf(fn.highestReadCacheIndex, asm.highestReadCacheIndex),
            siteLabel = "${mutation.label}:Home",
            exceptionHandlerMap = insertion.origToNewPc,
        )
    }

    internal fun encodeGoldPaletteTuple(goldStringId: Int, whiteStringId: Int): ByteArray = byteArrayOf(
        0x51,
        (goldStringId and 0xFF).toByte(),
        ((goldStringId ushr 8) and 0xFF).toByte(),
        0x01,
        0x53,
        (whiteStringId and 0xFF).toByte(),
        ((whiteStringId ushr 8) and 0xFF).toByte(),
        (goldStringId and 0xFF).toByte(),
        ((goldStringId ushr 8) and 0xFF).toByte(),
        0x09,
        0x04,
    )

    private fun scanUniqueSequence(doc: HbcDocument, needle: ByteArray): List<Int> {
        val matches = ArrayList<Int>(2)
        val limit = doc.origContentEnd - needle.size
        var off = 0
        val head = needle[0]
        while (off <= limit) {
            if (doc.byteAt(off) == head) {
                var same = true
                for (i in 1 until needle.size) {
                    if (doc.byteAt(off + i) != needle[i]) {
                        same = false
                        break
                    }
                }
                if (same) {
                    matches.add(off)
                }
            }
            off++
        }
        return matches
    }

    private fun locatePairedZoomComparison(
        code: ByteArray,
        minZoomId: Int,
        neutralZoomId: Int,
        fnIndex: Int,
    ): ZoomComparisonSite {
        val minByOwner = HashMap<Int, MutableList<Int>>()
        val neutralByOwner = HashMap<Int, MutableList<Int>>()
        var pc = 0
        while (pc < code.size) {
            val step = HbcOpcodes.stepInstruction(code, pc, code.size)
            val get = HbcDecoder.decodeGetById(code, pc)
            if (get != null) {
                when (get.stringId) {
                    minZoomId -> minByOwner.getOrPut(get.objReg) { ArrayList() }.add(get.dstReg)
                    neutralZoomId -> neutralByOwner.getOrPut(get.objReg) { ArrayList() }.add(get.dstReg)
                }
            }
            pc += step
        }

        val validPairs = HashSet<Pair<Int, Int>>()
        for ((owner, minRegs) in minByOwner) {
            val neutralRegs = neutralByOwner[owner] ?: continue
            for (m in minRegs) {
                for (n in neutralRegs) {
                    validPairs.add(m to n)
                }
            }
        }
        require(validPairs.isNotEmpty()) {
            "No paired device.minZoom/neutralZoom reads found in Home fn#$fnIndex."
        }

        val hits = ArrayList<ZoomComparisonSite>(2)
        pc = 0
        while (pc < code.size) {
            val step = HbcOpcodes.stepInstruction(code, pc, code.size)
            if (code[pc] == OP_LESS && step == 4) {
                val dst = code[pc + 1].toInt() and 0xFF
                val lhs = code[pc + 2].toInt() and 0xFF
                val rhs = code[pc + 3].toInt() and 0xFF
                if ((lhs to rhs) in validPairs) {
                    hits.add(ZoomComparisonSite(lessOffset = pc, resultRegister = dst))
                }
            }
            pc += step
        }
        require(hits.size == 1) {
            "Expected exactly 1 `Less dst, minZoom, neutralZoom` in Home fn#$fnIndex, found ${hits.size}."
        }
        return hits.single()
    }
}
