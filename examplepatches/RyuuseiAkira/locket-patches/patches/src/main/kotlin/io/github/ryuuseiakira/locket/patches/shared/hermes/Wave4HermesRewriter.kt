// patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/shared/hermes/Wave4HermesRewriter.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Wave-4 Phase 1 Hermes rewriters (Zoom tap stops, Exact timestamps)

package io.github.ryuuseiakira.locket.patches.shared.hermes

import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcDocument.Companion.FLAG_HAS_DEBUG_INFO
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcDocument.Companion.MAX_SMALL_FRAME_SIZE
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.CALL2_OUTGOING_SLOTS
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.CALL_HEADER_SLOTS
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_GET_BY_ID
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_GET_BY_ID_LONG
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_GET_BY_ID_SHORT
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_GET_ENVIRONMENT
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_JMP_LONG
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_CONST_FALSE
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_CONST_TRUE
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_FROM_ENVIRONMENT
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_FROM_ENVIRONMENT_L
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_PUT_BY_ID
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_PUT_BY_ID_LONG

/**
 * Hermes HBC v96 rewriters for Wave-4 Phase 1 features:
 * - [applyZoomTapStops]: extends `getNextZoomValue(neutralZoom, currentZoom, minZoom)` to walk
 *   `minZoom (<1 only) -> 1 -> 2 -> 3 -> (4|5) -> wrap` up to `RNFBConfigModule["maxZoom"]`.
 * - [applyExactTimestamps]: replaces relative strings in `shortDateString`, `createdAtString`,
 *   and `getShortDateString` with a compact age ladder (`14:32` / `Mon 14:32` / `Dec 4` /
 *   `Dec 4, 2025`), and optionally forces `showsTimestamp = true` in `conversationsStateReducer`.
 */
internal object Wave4HermesRewriter {

    private const val CALL3_OUTGOING_SLOTS = CALL_HEADER_SLOTS + 3 // 9 slots
    private const val ZOOM_MIN_STOPS = 2
    private const val ZOOM_MAX_STOPS = 8
    private const val ZOOM_MIN_VALUE = 0.5
    private const val ZOOM_MAX_VALUE = 10.0

    /**
     * Parses a user-supplied zoom stop list (e.g. `"0.5, 1, 3"` or `"0.5x 1x 2x 3x"`) into a
     * sorted, deduplicated list of 1-decimal-rounded doubles in `[0.5, 10.0]`.
     */
    fun parseZoomStops(raw: String): List<Double> {
        val cleaned = raw
            .replace('×', ' ')
            .replace('x', ' ')
            .replace('X', ' ')
            .replace('·', ' ')
            .replace(',', ' ')
            .replace(';', ' ')
            .replace('|', ' ')
            .replace('[', ' ')
            .replace(']', ' ')
            .trim()
        require(cleaned.isNotEmpty()) {
            "zoomStops must contain at least $ZOOM_MIN_STOPS numeric stops (e.g. '0.5, 1, 3')."
        }
        val parsed = ArrayList<Double>()
        for (tok in cleaned.split(Regex("\\s+"))) {
            if (tok.isEmpty()) continue
            val value = tok.toDoubleOrNull()
                ?: throw IllegalArgumentException("Invalid zoom stop '$tok'.")
            require(!value.isNaN() && !value.isInfinite() && value in ZOOM_MIN_VALUE..ZOOM_MAX_VALUE) {
                "Zoom stop $value out of range [$ZOOM_MIN_VALUE, $ZOOM_MAX_VALUE]."
            }
            val rounded = kotlin.math.round(value * 10.0) / 10.0
            if (parsed.none { kotlin.math.abs(it - rounded) < 0.0001 }) {
                parsed.add(rounded)
            }
        }
        parsed.sort()
        require(parsed.size in ZOOM_MIN_STOPS..ZOOM_MAX_STOPS) {
            "zoomStops must specify $ZOOM_MIN_STOPS..$ZOOM_MAX_STOPS distinct values (got ${parsed.size})."
        }
        return parsed
    }

    fun formatZoomStopsEditable(stops: List<Double>): String = stops.joinToString(", ") { v ->
        val asLong = Math.round(v)
        if (kotlin.math.abs(v - asLong) < 0.0001) asLong.toString() else String.format(java.util.Locale.US, "%.1f", v)
    }

    fun applyZoomTapStops(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.ZoomTapStops,
    ): RelocationResult {
        val fnNameId = stringIds.getValue("getNextZoomValue")
        val candidates = doc.functionsNamed(fnNameId).filter { it.paramCount == 4 }
        require(candidates.size == 1) {
            "Expected 1 'getNextZoomValue' function with paramCount=4, found ${candidates.size}."
        }
        val orig = candidates.single()
        require(mutation.defaultStops.isNotEmpty()) {
            "ZoomTapStops requires at least 1 default stop."
        }

        val stopsKeyId = stringIds.getValue(mutation.stopsValueKey)
        val maxZoomId = stringIds.getValue("maxZoom")
        val stringWordId = stringIds.getValue("string")
        val numberWordId = stringIds.getValue("number")
        val jsonId = stringIds.getValue("JSON")
        val parseId = stringIds.getValue("parse")
        val arrayId = stringIds.getValue("Array")
        val isArrayId = stringIds.getValue("isArray")
        val lengthId = stringIds.getValue("length")

        val sites = ArrayList<AppliedSite>(2)
        // Mirror active camera device.maxZoom onto globalThis["maxZoom"] from useZoom (fn#55338)
        // when present in the bundle (falls back cleanly to unclamped stops in synthetic tests).
        val useZoomId = stringIds["useZoom"]
        if (useZoomId != null && doc.functionsNamed(useZoomId).isNotEmpty()) {
            sites.addAll(patchUseZoomMaxMirror(doc, stringIds, mutation).sites)
        }

        // Uses r0..r9 (10 regs) + Call2 (8 outgoing slots) = 18.
        val nextZoomReloc = guardWithFallback(
            doc = doc,
            stringIds = stringIds,
            orig = orig,
            configKey = mutation.configKey,
            siteLabel = mutation.label,
            minFrameSize = 10 + CALL2_OUTGOING_SLOTS,
        ) { asm, lblOrig ->
            // r1 holds RNFBConfigModule constants from guardWithFallback.
            val lblUseDefault = asm.createLabel("useDefaultStops")
            val lblHaveStops = asm.createLabel("haveStops")

            // Read raw = cfg[stopsKey]; if (typeof raw === "string") stops = JSON.parse(raw)
            asm.loadConstString(2, stopsKeyId)
            asm.getByVal(3, 1, 2)
            asm.typeOf(0, 3)
            asm.loadConstString(2, stringWordId)
            asm.jStrictNotEqual(0, 2, lblUseDefault)

            asm.getGlobalObject(0)
            asm.getById(4, 0, jsonId)
            asm.getById(5, 4, parseId)
            asm.call2(3, 5, 4, 3)
            asm.jmp(lblHaveStops)

            // Fallback: inline defaultStops array when RNFBConfigModule lacks a string entry.
            asm.bind(lblUseDefault)
            asm.newArray(3, mutation.defaultStops.size)
            for ((idx, stopVal) in mutation.defaultStops.withIndex()) {
                asm.loadConstDouble(0, stopVal)
                asm.putOwnByIndex(3, 0, idx)
            }

            // Validate Array.isArray(stops) && stops.length > 0; otherwise fall through to stock.
            asm.bind(lblHaveStops)
            asm.getGlobalObject(0)
            asm.getById(4, 0, arrayId)
            asm.getById(5, 4, isArrayId)
            asm.call2(0, 5, 4, 3)
            asm.jmpFalse(0, lblOrig)

            asm.getById(4, 3, lengthId) // r4 = stops.length
            asm.loadConstInt(0, 1)
            asm.jLess(4, 0, lblOrig)

            // Read mirrored active camera device.maxZoom from globalThis["maxZoom"] into r9
            // (0 when unavailable or non-positive so clamping is safely bypassed).
            val lblHaveMaxZoom = asm.createLabel("zoomHaveMax")
            val lblNoMaxZoom = asm.createLabel("zoomNoMax")
            asm.getGlobalObject(0)
            asm.loadConstString(2, maxZoomId)
            asm.getByVal(9, 0, 2)
            asm.typeOf(0, 9)
            asm.loadConstString(2, numberWordId)
            asm.jStrictNotEqual(0, 2, lblNoMaxZoom)
            asm.loadConstInt(0, 0)
            asm.jGreater(9, 0, lblHaveMaxZoom)
            asm.bind(lblNoMaxZoom)
            asm.loadConstInt(9, 0)
            asm.bind(lblHaveMaxZoom)

            // Parameter order verified from fn#53098/fn#53099:
            //   param1 = neutralZoom, param2 = currentZoom (r5), param3 = minZoom (r6).
            asm.loadParam(5, 2)
            asm.loadParam(6, 3)
            asm.loadConstDouble(7, 0.05) // epsilon for Reanimated floating-point settle
            asm.loadConstInt(2, 0)       // r2 = loop index i

            val lblLoop = asm.createLabel("zoomLoop")
            val lblNotBelowMin = asm.createLabel("zoomNotBelowMin")
            val lblNotAboveMax = asm.createLabel("zoomNotAboveMax")
            val lblWrap = asm.createLabel("zoomWrap")
            val lblWrapNotBelowMin = asm.createLabel("zoomWrapNotBelowMin")
            val lblRetStop = asm.createLabel("zoomRetStop")

            asm.bind(lblLoop)
            asm.jGreaterEqual(2, 4, lblWrap)
            asm.getByVal(0, 3, 2) // r0 = stops[i]
            asm.jGreaterEqual(0, 6, lblNotBelowMin)
            asm.mov(0, 6)         // clamp stop up to minZoom (handles 0.6x ultrawides & 1x single-lens)
            asm.bind(lblNotBelowMin)
            // Clamp candidate stop s <= maxZoom when typeof maxZoom === "number" && maxZoom > 0.
            asm.loadConstInt(8, 0)
            asm.jLessEqual(9, 8, lblNotAboveMax)
            asm.jLessEqual(0, 9, lblNotAboveMax)
            asm.mov(0, 9)
            asm.bind(lblNotAboveMax)
            asm.sub(8, 0, 5)      // r8 = s - currentZoom
            asm.jGreater(8, 7, lblRetStop)
            asm.inc(2, 2)
            asm.jmp(lblLoop)

            // Wrap to first stop (clamped to [minZoom, maxZoom]).
            asm.bind(lblWrap)
            asm.loadConstInt(2, 0)
            asm.getByVal(0, 3, 2)
            asm.jGreaterEqual(0, 6, lblWrapNotBelowMin)
            asm.mov(0, 6)
            asm.bind(lblWrapNotBelowMin)
            asm.loadConstInt(8, 0)
            asm.jLessEqual(9, 8, lblRetStop)
            asm.jLessEqual(0, 9, lblRetStop)
            asm.mov(0, 9)

            asm.bind(lblRetStop)
            asm.ret(0)
        }
        sites.addAll(nextZoomReloc.sites)
        return RelocationResult(sites)
    }

    /**
     * Instruments `useZoom(device)` (`fn#55338`) immediately after `GetById maxZoomReg, ..., "maxZoom"`
     * to mirror the active camera's `device.maxZoom` onto `globalThis["maxZoom"]` so `getNextZoomValue`
     * can clamp custom zoom tap stops to `<= maxZoom` across front/rear camera switches.
     */
    private fun patchUseZoomMaxMirror(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.ZoomTapStops,
    ): RelocationResult {
        val orig = RNFBConfigGuardRewriter.findUniqueTarget(
            doc = doc,
            stringIds = stringIds,
            functionName = "useZoom",
            requiredStrings = listOf("maxZoom", "minZoom", "neutralZoom"),
        )
        require(!orig.overflowed && (orig.flags and FLAG_HAS_DEBUG_INFO) == 0) {
            "useZoom fn#${orig.index} uses unsupported header/debug flags."
        }
        val origCode = doc.copySlice(orig.codeOffset, orig.codeSize)
        require(!HbcDecoder.containsStackTopCallOp(origCode)) {
            "useZoom fn#${orig.index} unexpectedly contains a stack-top call/construct op."
        }
        val maxZoomId = stringIds.getValue("maxZoom")

        var matchPc = -1
        var matchLen = 0
        var maxZoomReg = -1
        var pos = 0
        while (pos < origCode.size) {
            val step = HbcOpcodes.stepInstruction(origCode, pos, origCode.size)
            val g = HbcDecoder.decodeGetById(origCode, pos, origCode.size)
            if (g != null && g.stringId == maxZoomId) {
                require(matchPc < 0) {
                    "Ambiguous GetById('maxZoom') site in useZoom fn#${orig.index}."
                }
                matchPc = pos
                matchLen = step
                maxZoomReg = g.dstReg
            }
            pos += step
        }
        require(matchPc >= 0 && maxZoomReg >= 0) {
            "Could not locate GetById('maxZoom') in useZoom fn#${orig.index}."
        }

        val maxReg = HbcDecoder.maxUsedLocalRegister(origCode)
        val s0 = maxReg + 1
        val s1 = maxReg + 2
        val newFrameSize = maxOf(orig.frameSize, s1 + 1 + CALL2_OUTGOING_SLOTS)
        require(newFrameSize <= MAX_SMALL_FRAME_SIZE) {
            "useZoom fn#${orig.index} frameSize=$newFrameSize exceeds small header."
        }

        val inlineAsm = HbcAssembler(doc, initialReadCacheIndex = 0, initialCapacity = 16)
        inlineAsm.getGlobalObject(s0)
        inlineAsm.loadConstString(s1, maxZoomId)
        inlineAsm.putByVal(s0, s1, maxZoomReg)
        val inlineBytes = inlineAsm.finish()

        val inserted = HbcRelocator.insertAndAdjustJumpsWithMap(
            origCode = origCode,
            insertOff = matchPc + matchLen,
            insertedBlock = inlineBytes,
            label = "${mutation.label}:useZoomMaxMirror",
            redirectTargetsAtInsertOff = true,
        )

        return HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = orig,
            newCode = inserted.code,
            newFrameSize = newFrameSize,
            newHighestReadCacheIndex = orig.highestReadCacheIndex,
            siteLabel = "${mutation.label}:useZoomMaxMirror",
            exceptionHandlerMap = inserted.origToNewPc,
        )
    }

    fun applyExactTimestamps(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.ExactTimestamps,
    ): RelocationResult {
        val sites = ArrayList<AppliedSite>(4)
        sites.addAll(patchShortDateString(doc, stringIds, mutation).sites)
        sites.addAll(patchCreatedAtString(doc, stringIds, mutation).sites)
        sites.addAll(patchGetShortDateString(doc, stringIds, mutation).sites)
        sites.addAll(patchChatShowsTimestamp(doc, stringIds, mutation).sites)
        return RelocationResult(sites)
    }

    private fun patchShortDateString(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.ExactTimestamps,
    ): RelocationResult {
        val orig = RNFBConfigGuardRewriter.findUniqueTarget(
            doc = doc,
            stringIds = stringIds,
            functionName = "shortDateString",
            requiredStrings = listOf("isValid", "DateTime", "now", "diff", "a few seconds"),
        )
        val origCode = doc.copySlice(orig.codeOffset, orig.codeSize)
        val (envLevel, envSlot) = findDateTimeEnvSlot(origCode, stringIds.getValue("DateTime"))
        val hour12KeyId = stringIds.getValue(mutation.hour12ValueKey)

        return guardWithFallback(
            doc = doc,
            stringIds = stringIds,
            orig = orig,
            configKey = mutation.configKey,
            siteLabel = "${mutation.label}:shortDateString",
            minFrameSize = 8 + CALL3_OUTGOING_SLOTS,
        ) { asm, lblOrig ->
            emitReadHour12(asm, rConst = 1, rDst = 7, rTmp = 2, hour12KeyId = hour12KeyId, use24HourDefault = mutation.use24Hour)

            // r3 = param1 (dt); fall through to stock if falsy or invalid.
            asm.loadParam(3, 1)
            asm.jmpFalse(3, lblOrig)
            asm.getById(0, 3, stringIds.getValue("isValid"))
            asm.jmpFalse(0, lblOrig)

            // r4 = env[envLevel][envSlot].DateTime.now()
            asm.getEnvironment(0, envLevel)
            asm.loadFromEnv(0, 0, envSlot)
            asm.getById(2, 0, stringIds.getValue("DateTime"))
            asm.getById(0, 2, stringIds.getValue("now"))
            asm.call1(4, 0, 2)

            emitCompactAgeLadder(asm, stringIds, dtReg = 3, nowReg = 4, hour12Reg = 7)
        }
    }

    private fun patchCreatedAtString(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.ExactTimestamps,
    ): RelocationResult {
        val orig = RNFBConfigGuardRewriter.findUniqueTarget(
            doc = doc,
            stringIds = stringIds,
            functionName = "createdAtString",
            requiredStrings = listOf("minus", "minutes", "weeks", "just_now"),
        )
        val hour12KeyId = stringIds.getValue(mutation.hour12ValueKey)

        return guardWithFallback(
            doc = doc,
            stringIds = stringIds,
            orig = orig,
            configKey = mutation.configKey,
            siteLabel = "${mutation.label}:createdAtString",
            minFrameSize = 8 + CALL3_OUTGOING_SLOTS,
        ) { asm, lblOrig ->
            emitReadHour12(asm, rConst = 1, rDst = 7, rTmp = 2, hour12KeyId = hour12KeyId, use24HourDefault = mutation.use24Hour)

            // param1 = dt (r3), param2 = now (r4).
            asm.loadParam(3, 1)
            asm.loadParam(4, 2)
            asm.jmpFalse(3, lblOrig)
            asm.jmpFalse(4, lblOrig)
            asm.getById(0, 3, stringIds.getValue("isValid"))
            asm.jmpFalse(0, lblOrig)
            asm.getById(0, 4, stringIds.getValue("isValid"))
            asm.jmpFalse(0, lblOrig)

            emitCompactAgeLadder(asm, stringIds, dtReg = 3, nowReg = 4, hour12Reg = 7)
        }
    }

    private fun patchGetShortDateString(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.ExactTimestamps,
    ): RelocationResult {
        val orig = RNFBConfigGuardRewriter.findUniqueTarget(
            doc = doc,
            stringIds = stringIds,
            functionName = "getShortDateString",
            requiredStrings = listOf("now", "then", "isValid", "diff", "just_now"),
        )
        val hour12KeyId = stringIds.getValue(mutation.hour12ValueKey)

        return guardWithFallback(
            doc = doc,
            stringIds = stringIds,
            orig = orig,
            configKey = mutation.configKey,
            siteLabel = "${mutation.label}:getShortDateString",
            minFrameSize = 8 + CALL3_OUTGOING_SLOTS,
        ) { asm, lblOrig ->
            emitReadHour12(asm, rConst = 1, rDst = 7, rTmp = 2, hour12KeyId = hour12KeyId, use24HourDefault = mutation.use24Hour)

            // param1 = { now, then }.
            asm.loadParam(0, 1)
            asm.jmpFalse(0, lblOrig)
            asm.getById(4, 0, stringIds.getValue("now"))
            asm.getById(3, 0, stringIds.getValue("then"))
            asm.jmpFalse(3, lblOrig)
            asm.jmpFalse(4, lblOrig)
            asm.getById(0, 3, stringIds.getValue("isValid"))
            asm.jmpFalse(0, lblOrig)
            asm.getById(0, 4, stringIds.getValue("isValid"))
            asm.jmpFalse(0, lblOrig)

            emitCompactAgeLadder(asm, stringIds, dtReg = 3, nowReg = 4, hour12Reg = 7)
        }
    }

    private fun patchChatShowsTimestamp(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.ExactTimestamps,
    ): RelocationResult {
        val orig = RNFBConfigGuardRewriter.findUniqueTarget(
            doc = doc,
            stringIds = stringIds,
            functionName = "conversationsStateReducer",
            requiredStrings = listOf("showsTimestamp", "createdAt", "conversations", "deletedMessageUids"),
        )
        require(!orig.overflowed) {
            "conversationsStateReducer (fn#${orig.index}) unexpectedly uses overflowed header."
        }
        require((orig.flags and FLAG_HAS_DEBUG_INFO) == 0) {
            "conversationsStateReducer (fn#${orig.index}) unexpectedly carries debug info."
        }

        val origCode = doc.copySlice(orig.codeOffset, orig.codeSize)
        val showsTsId = stringIds.getValue("showsTimestamp")
        val putSites = findPutByIdSites(origCode, showsTsId)
        require(putSites.size == 1) {
            "Expected 1 PutById(...,'showsTimestamp') in conversationsStateReducer, found ${putSites.size}."
        }
        val putSite = putSites.single()
        val excHandlers = HbcRelocator.readExceptionHandlers(doc, orig)
        val dead = MomentSaveShareRewriter.findDeadLowRegisters(
            code = origCode,
            atPc = putSite.pc,
            frameSize = orig.frameSize,
            exclude = setOf(putSite.objReg, putSite.valReg),
            count = 3,
            exceptionHandlers = excHandlers,
        )
        val (s0, s1, s2) = Triple(dead[0], dead[1], dead[2])

        val placeholderJmp = byteArrayOf(OP_JMP_LONG, 0, 0, 0, 0)
        val inserted = HbcRelocator.insertAndAdjustJumpsWithMap(
            origCode = origCode,
            insertOff = putSite.pc,
            insertedBlock = placeholderJmp,
            label = "${mutation.label}:conversationsStateReducer",
        )
        val newBody = inserted.code
        val jmpSitePc = inserted.insertedAtPc
        val putMovedPc = inserted.origToNewPc.getValue(putSite.pc)

        // Retarget any original jumps aimed at PutById (e.g. single-message branch JmpFalse -> putPc)
        // so BOTH 1-message and multi-message branches enter our trampoline before PutById.
        retargetJumpsInPlace(newBody, fromTarget = putMovedPc, toTarget = jmpSitePc, skipPc = jmpSitePc)

        val baseCache = maxOf(orig.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(newBody)) + 1
        val asm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = newBody.size + 160)
        asm.emitRaw(newBody)

        val trampStartPc = asm.pc
        val lblReturn = asm.createLabel("retToPut")
        val lblCheckOpt = asm.createLabel("checkShowsTsOpt")
        val lblDone = asm.createLabel("doneShowsTs")

        // Check RNFBConfigModule[configKey] && (RNFBConfigModule[alwaysShowKey] ?? default)
        RNFBConfigGuardRewriter.emitCachedConfigCheck(
            asm = asm,
            doc = doc,
            stringIds = stringIds,
            r0 = s0,
            r1 = s1,
            r2 = s2,
            configKeyId = stringIds.getValue(mutation.configKey),
            onTrue = lblCheckOpt,
            onFalse = lblReturn,
        )

        asm.bind(lblCheckOpt)
        RNFBConfigGuardRewriter.emitReadConfigValue(
            asm = asm,
            rConst = s1,
            rDst = s0,
            rTmp = s2,
            valueKeyId = stringIds.getValue(mutation.alwaysShowInChatValueKey),
        ) { dst ->
            asm.loadConstOp(
                if (mutation.alwaysShowInChat) OP_LOAD_CONST_TRUE else OP_LOAD_CONST_FALSE,
                dst,
            )
        }
        asm.jmpFalse(s0, lblDone)
        asm.loadConstOp(OP_LOAD_CONST_TRUE, putSite.valReg)

        asm.bind(lblDone)
        asm.bind(lblReturn)
        val backJmpPc = asm.pc
        asm.emitByte(OP_JMP_LONG)
        asm.emitI32Le(putMovedPc - backJmpPc)

        val finalCode = asm.finish()
        HbcOpcodes.writeU32Le(finalCode, jmpSitePc + 1, (trampStartPc - jmpSitePc).toLong() and 0xffffffffL)

        return HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = orig,
            newCode = finalCode,
            newFrameSize = orig.frameSize,
            newHighestReadCacheIndex = maxOf(orig.highestReadCacheIndex, asm.highestReadCacheIndex),
            siteLabel = "${mutation.label}:conversationsStateReducer",
            exceptionHandlerMap = inserted.origToNewPc,
        )
    }

    /**
     * Emits the compact age ladder using `dtReg.toLocaleString(...)`:
     * - Today (`dt.hasSame(now, 'day')`): `{ hour: '2-digit', minute: '2-digit', hour12 }`
     * - Last 7 days (`0 <= now.diff(dt).as('days') < 7`): `{ weekday: 'short', hour: '2-digit', minute: '2-digit', hour12 }`
     * - Same year (`dt.hasSame(now, 'year')`): `{ month: 'short', day: 'numeric' }`
     * - Older: `{ month: 'short', day: 'numeric', year: 'numeric' }`
     *
     * Clobbers `r0, r2, r5, r6` (distinct from `dtReg=r3`, `nowReg=r4`, `hour12Reg=r7`).
     */
    private fun emitCompactAgeLadder(
        asm: HbcAssembler,
        stringIds: Map<String, Int>,
        dtReg: Int,
        nowReg: Int,
        hour12Reg: Int,
    ) {
        val hasSameId = stringIds.getValue("hasSame")
        val dayId = stringIds.getValue("day")
        val yearId = stringIds.getValue("year")
        val diffId = stringIds.getValue("diff")
        val asId = stringIds.getValue("as")
        val daysId = stringIds.getValue("days")
        val toLocaleStringId = stringIds.getValue("toLocaleString")
        val hourId = stringIds.getValue("hour")
        val minuteId = stringIds.getValue("minute")
        val hour12Id = stringIds.getValue("hour12")
        val weekdayId = stringIds.getValue("weekday")
        val monthId = stringIds.getValue("month")
        val twoDigitId = stringIds.getValue("2-digit")
        val shortId = stringIds.getValue("short")
        val numericId = stringIds.getValue("numeric")

        val lblCheckWeek = asm.createLabel("checkWeek")
        val lblCheckYear = asm.createLabel("checkYear")
        val lblOlder = asm.createLabel("older")
        val lblFormat = asm.createLabel("formatDt")

        // 1. Today: dt.hasSame(now, "day")
        asm.getById(0, dtReg, hasSameId)
        asm.loadConstString(2, dayId)
        asm.call3(0, 0, dtReg, nowReg, 2)
        asm.jmpFalse(0, lblCheckWeek)
        asm.newObject(5)
        asm.loadConstString(6, twoDigitId)
        asm.putNewOwnById(5, 6, hourId)
        asm.putNewOwnById(5, 6, minuteId)
        asm.putNewOwnById(5, hour12Reg, hour12Id)
        asm.jmp(lblFormat)

        // 2. < 7 days (and non-negative): 0 <= now.diff(dt).as("days") < 7
        asm.bind(lblCheckWeek)
        asm.getById(0, nowReg, diffId)
        asm.call2(2, 0, nowReg, dtReg)
        asm.getById(0, 2, asId)
        asm.loadConstString(5, daysId)
        asm.call2(2, 0, 2, 5)
        asm.loadConstInt(5, 0)
        asm.jLess(2, 5, lblCheckYear)
        asm.loadConstInt(5, 7)
        asm.jGreaterEqual(2, 5, lblCheckYear)
        asm.newObject(5)
        asm.loadConstString(6, shortId)
        asm.putNewOwnById(5, 6, weekdayId)
        asm.loadConstString(6, twoDigitId)
        asm.putNewOwnById(5, 6, hourId)
        asm.putNewOwnById(5, 6, minuteId)
        asm.putNewOwnById(5, hour12Reg, hour12Id)
        asm.jmp(lblFormat)

        // 3. Same year: dt.hasSame(now, "year")
        asm.bind(lblCheckYear)
        asm.getById(0, dtReg, hasSameId)
        asm.loadConstString(2, yearId)
        asm.call3(0, 0, dtReg, nowReg, 2)
        asm.jmpFalse(0, lblOlder)
        asm.newObject(5)
        asm.loadConstString(6, shortId)
        asm.putNewOwnById(5, 6, monthId)
        asm.loadConstString(6, numericId)
        asm.putNewOwnById(5, 6, dayId)
        asm.jmp(lblFormat)

        // 4. Older (different year)
        asm.bind(lblOlder)
        asm.newObject(5)
        asm.loadConstString(6, shortId)
        asm.putNewOwnById(5, 6, monthId)
        asm.loadConstString(6, numericId)
        asm.putNewOwnById(5, 6, dayId)
        asm.putNewOwnById(5, 6, yearId)

        // Shared format tail: return dt.toLocaleString(r5)
        asm.bind(lblFormat)
        asm.getById(0, dtReg, toLocaleStringId)
        asm.call2(0, 0, dtReg, 5)
        asm.ret(0)
    }

    private fun emitReadHour12(
        asm: HbcAssembler,
        rConst: Int,
        rDst: Int,
        rTmp: Int,
        hour12KeyId: Int,
        use24HourDefault: Boolean,
    ) {
        RNFBConfigGuardRewriter.emitReadConfigValue(
            asm = asm,
            rConst = rConst,
            rDst = rDst,
            rTmp = rTmp,
            valueKeyId = hour12KeyId,
        ) { dst ->
            // wire key is `hour12 = !use24Hour`
            asm.loadConstOp(if (use24HourDefault) OP_LOAD_CONST_FALSE else OP_LOAD_CONST_TRUE, dst)
        }
    }

    private fun guardWithFallback(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        orig: FunctionMeta,
        configKey: String,
        siteLabel: String,
        minFrameSize: Int,
        emitStub: (asm: HbcAssembler, lblOrig: HbcAssembler.Label) -> Unit,
    ): RelocationResult {
        require(!orig.overflowed) {
            "fn#${orig.index} ($siteLabel) unexpectedly uses overflowed header."
        }
        require((orig.flags and FLAG_HAS_DEBUG_INFO) == 0) {
            "fn#${orig.index} ($siteLabel) unexpectedly carries debug info."
        }
        val origCode = doc.copySlice(orig.codeOffset, orig.codeSize)
        val keyStrId = stringIds.getValue(configKey)
        val newFrameSize = maxOf(orig.frameSize, minFrameSize)
        require(newFrameSize <= MAX_SMALL_FRAME_SIZE) {
            "Guarded fn#${orig.index} ($siteLabel) frameSize ($newFrameSize) exceeds SmallFuncHeader max."
        }

        val baseCache = maxOf(orig.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(origCode)) + 1
        val asm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = origCode.size + 320)
        val lblStub = asm.createLabel("stub")
        val lblOrig = asm.createLabel("orig")

        RNFBConfigGuardRewriter.emitCachedConfigCheck(
            asm = asm,
            doc = doc,
            stringIds = stringIds,
            r0 = 0,
            r1 = 1,
            r2 = 2,
            configKeyId = keyStrId,
            onTrue = lblStub,
            onFalse = lblOrig,
        )

        asm.bind(lblOrig)
        val prefixLen = asm.pc
        asm.emitRaw(origCode)

        asm.bind(lblStub)
        emitStub(asm, lblOrig)

        return HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = orig,
            newCode = asm.finish(),
            newFrameSize = newFrameSize,
            newHighestReadCacheIndex = maxOf(orig.highestReadCacheIndex, asm.highestReadCacheIndex),
            siteLabel = siteLabel,
            exceptionHandlerDelta = prefixLen,
        )
    }

    private fun findDateTimeEnvSlot(code: ByteArray, dateTimeStrId: Int): Pair<Int, Int> {
        var pos = 0
        var lastEnvLevel = -1
        var lastEnvReg = -1
        var lastLoadedReg = -1
        var lastLoadedSlot = -1
        while (pos < code.size) {
            val op = code[pos]
            val len = HbcOpcodes.stepInstruction(code, pos, code.size)
            when (op) {
                OP_GET_ENVIRONMENT -> {
                    lastEnvReg = code[pos + 1].toInt() and 0xff
                    lastEnvLevel = code[pos + 2].toInt() and 0xff
                }
                OP_LOAD_FROM_ENVIRONMENT -> {
                    val dst = code[pos + 1].toInt() and 0xff
                    val env = code[pos + 2].toInt() and 0xff
                    val slot = code[pos + 3].toInt() and 0xff
                    if (env == lastEnvReg) {
                        lastLoadedReg = dst
                        lastLoadedSlot = slot
                    }
                }
                OP_LOAD_FROM_ENVIRONMENT_L -> {
                    val dst = code[pos + 1].toInt() and 0xff
                    val env = code[pos + 2].toInt() and 0xff
                    val slot = HbcOpcodes.readU16Le(code, pos + 3)
                    if (env == lastEnvReg) {
                        lastLoadedReg = dst
                        lastLoadedSlot = slot
                    }
                }
                OP_GET_BY_ID_SHORT, OP_GET_BY_ID, OP_GET_BY_ID_LONG -> {
                    val obj = code[pos + 2].toInt() and 0xff
                    val sid = when (op) {
                        OP_GET_BY_ID_SHORT -> code[pos + 4].toInt() and 0xff
                        OP_GET_BY_ID -> HbcOpcodes.readU16Le(code, pos + 4)
                        else -> HbcOpcodes.readI32Le(code, pos + 4)
                    }
                    if (sid == dateTimeStrId && obj == lastLoadedReg && lastEnvLevel >= 0 && lastLoadedSlot >= 0) {
                        return lastEnvLevel to lastLoadedSlot
                    }
                }
            }
            pos += len
        }
        throw IllegalArgumentException("Could not resolve DateTime environment slot in shortDateString.")
    }

    private data class PutByIdSite(val pc: Int, val objReg: Int, val valReg: Int)

    private fun findPutByIdSites(code: ByteArray, propStrId: Int): List<PutByIdSite> {
        val result = ArrayList<PutByIdSite>(2)
        var pos = 0
        while (pos < code.size) {
            val op = code[pos]
            val len = HbcOpcodes.stepInstruction(code, pos, code.size)
            if (op == OP_PUT_BY_ID || op == OP_PUT_BY_ID_LONG) {
                val sid = if (op == OP_PUT_BY_ID) {
                    HbcOpcodes.readU16Le(code, pos + 4)
                } else {
                    HbcOpcodes.readI32Le(code, pos + 4)
                }
                if (sid == propStrId) {
                    result.add(
                        PutByIdSite(
                            pc = pos,
                            objReg = code[pos + 1].toInt() and 0xff,
                            valReg = code[pos + 2].toInt() and 0xff,
                        ),
                    )
                }
            }
            pos += len
        }
        return result
    }

    private fun retargetJumpsInPlace(code: ByteArray, fromTarget: Int, toTarget: Int, skipPc: Int) {
        var pos = 0
        while (pos < code.size) {
            val len = HbcOpcodes.stepInstruction(code, pos, code.size)
            if (pos != skipPc) {
                val jmp = HbcDecoder.decodeJump(code, pos, code.size)
                if (jmp != null && jmp.targetRelPc == fromTarget) {
                    val newRel = toTarget - pos
                    if (jmp.isLong) {
                        HbcOpcodes.writeU32Le(code, pos + 1, newRel.toLong() and 0xffffffffL)
                    } else {
                        require(newRel in Byte.MIN_VALUE..Byte.MAX_VALUE) {
                            "Short jump at +$pos cannot retarget from +$fromTarget to +$toTarget (rel=$newRel)."
                        }
                        code[pos + 1] = newRel.toByte()
                    }
                }
            }
            pos += len
        }
    }
}
