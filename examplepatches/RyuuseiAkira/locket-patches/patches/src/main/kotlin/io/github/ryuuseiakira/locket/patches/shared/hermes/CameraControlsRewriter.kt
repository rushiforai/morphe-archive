// patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/shared/hermes/CameraControlsRewriter.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Camera controls Hermes HBC v96 rewriter (zoom stops, volume zoom & self-timer, drawer sync, selfie flash, always-show zoom)

package io.github.ryuuseiakira.locket.patches.shared.hermes

import io.github.ryuuseiakira.locket.patches.shared.hermes.CommandChannelRewriter.emitLoadVolumeKeyModule
import io.github.ryuuseiakira.locket.patches.shared.hermes.CommandChannelRewriter.emitVolumeBridgeSignal
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcDocument.Companion.MAX_SMALL_FRAME_SIZE
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.CALL2_OUTGOING_SLOTS
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.CALL3_OUTGOING_SLOTS
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_CALL1
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_CALL2
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_CALL3
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_COMPLETE_GENERATOR
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_CREATE_CLOSURE
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_CREATE_CLOSURE_LONG_INDEX
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_CREATE_ENVIRONMENT
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_CREATE_GENERATOR_CLOSURE
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_CREATE_GENERATOR_CLOSURE_LONG_INDEX
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_GET_ENVIRONMENT
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_JMP_LONG
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_JSTRICT_NOT_EQUAL
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_JSTRICT_NOT_EQUAL_LONG
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LESS
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_CONST_INT
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_CONST_NULL
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_CONST_STRING
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_CONST_STRING_LONG_INDEX
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_CONST_TRUE
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_CONST_UINT8
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_CONST_UNDEFINED
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_FROM_ENVIRONMENT
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_FROM_ENVIRONMENT_L
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_RESUME_GENERATOR
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_RET
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcRewriterUtils.allocateFreshScratchRegs
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcRewriterUtils.collectCreateClosureTargets
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcRewriterUtils.collectPlainCreateClosureTargets
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcRewriterUtils.maxReferencedReg
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcRewriterUtils.readGetByIdStringId
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcRewriterUtils.readLoadConstStringId
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcRewriterUtils.readPutByIdStringId
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcRewriterUtils.readPutNewOwnByIdStringId
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcRewriterUtils.requireSmallMutableFn
import java.util.Locale

/**
 * Hermes HBC v96 rewriter for camera controls and viewfinder behavior:
 *
 * - [applyZoomTapStops] (+ [parseZoomStops], [formatZoomStopsEditable]): customizable camera zoom tap stops.
 * - [applyVolumeZoomAndTimer]: hardware volume-key zoom stepping and photo/video self-timer capture.
 * - [applyViewfinderDrawerStageSync]: syncs `Home` capture stage transitions to the native viewfinder drawer.
 * - [applySelfieScreenFlash]: custom faux-flash tone and screen brightness bypass for front-camera selfies.
 * - [applyAlwaysShowZoomButton]: keeps `Home`'s `CameraZoomOverlay` zoom pill visible on single-lens devices.
 */
internal object CameraControlsRewriter {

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
        val nextZoomReloc = RNFBConfigGuardRewriter.guardFunctionBodyWithFallback(
            doc = doc,
            stringIds = stringIds,
            orig = orig,
            configKey = mutation.configKey,
            siteLabel = mutation.label,
            minFrameSize = 10 + CALL2_OUTGOING_SLOTS,
        ) { asm, lblOrig, extraHandlers ->
            // r1 holds RNFBConfigModule constants from guardFunctionBodyWithFallback.
            val lblUseDefault = asm.createLabel("useDefaultStops")
            val lblHaveStops = asm.createLabel("haveStops")

            // Read raw = cfg[stopsKey]; if (typeof raw === "string") try { stops = JSON.parse(raw) } catch { useDefault }
            asm.loadConstString(2, stopsKeyId)
            asm.getByVal(3, 1, 2)
            asm.typeOf(0, 3)
            asm.loadConstString(2, stringWordId)
            asm.jStrictNotEqual(0, 2, lblUseDefault)

            extraHandlers.add(
                asm.emitSafeJsonParse(
                    rDst = 3,
                    rInput = 3,
                    rTmp0 = 4,
                    rTmp1 = 5,
                    jsonStrId = jsonId,
                    parseStrId = parseId,
                    onError = lblUseDefault,
                ),
            )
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
        val origCode = doc.copySlice(orig.codeOffset, orig.codeSize)
        requireSmallMutableFn(orig, "useZoom", rejectStackTopCalls = true, code = origCode)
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
            exceptionHandlerEndMap = inserted.origEndToNewPc,
        )
    }

    fun applyVolumeZoomAndTimer(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.VolumeZoomAndTimer,
    ): RelocationResult {
        val sites = ArrayList<AppliedSite>(6)
        sites.addAll(patchUseVolumeKeysListener(doc, stringIds, mutation).sites)
        sites.addAll(patchHomeVolumeOnPressAndModeChange(doc, stringIds, mutation).sites)
        sites.addAll(patchCaptureSendButtonSelfTimer(doc, stringIds, mutation).sites)
        return RelocationResult(sites)
    }

    private fun patchUseVolumeKeysListener(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.VolumeZoomAndTimer,
    ): RelocationResult {
        val useVolFn = RNFBConfigGuardRewriter.findUniqueTarget(
            doc = doc,
            stringIds = stringIds,
            functionName = "useVolumeKeys",
            requiredStrings = listOf("onPress", "onLongPressStart", "onLongPressEnd", "useEffect"),
        )
        val useVolCode = doc.copySlice(useVolFn.codeOffset, useVolFn.codeSize)
        val volEventId = stringIds.getValue("VolumeKeyEvent")
        val effectFn = collectCreateClosureTargets(useVolCode)
            .distinct()
            .map { doc.readFunctionMeta(it) }
            .singleOrNull { HbcDecoder.containsAllStringRefs(doc, it, listOf(volEventId)) }
            ?: throw IllegalArgumentException("Could not locate VolumeKeyEvent effect closure in useVolumeKeys.")

        val pressId = stringIds.getValue("press")
        val lpStartId = stringIds.getValue("longPressStart")
        val lpEndId = stringIds.getValue("longPressEnd")
        val effectCode = doc.copySlice(effectFn.codeOffset, effectFn.codeSize)
        val listenerFn = collectCreateClosureTargets(effectCode)
            .distinct()
            .map { doc.readFunctionMeta(it) }
            .singleOrNull {
                HbcDecoder.containsAllStringRefs(doc, it, listOf(pressId, lpStartId, lpEndId))
            }
            ?: throw IllegalArgumentException("Could not locate VolumeKeyEvent listener closure.")

        requireSmallMutableFn(listenerFn, "VolumeKeyEvent listener")

        val origCode = doc.copySlice(listenerFn.codeOffset, listenerFn.codeSize)
        val typeId = stringIds.getValue("type")
        val keyId = stringIds.getValue("key")
        val valueId = stringIds.getValue("value")
        val timerId = stringIds.getValue("timer")
        val fireId = stringIds.getValue("fire")
        val zoomId = stringIds.getValue("zoom")
        val countdownId = stringIds.getValue("countdown")

        // Uses r0..r5 + Call3 (9 outgoing slots) = 15.
        val newFrameSize = maxOf(listenerFn.frameSize, 6 + CALL3_OUTGOING_SLOTS)
        val baseCache = maxOf(listenerFn.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(origCode)) + 1
        val asm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = origCode.size + 220)

        val lblStock = asm.createLabel("volStock")
        val lblTimerSync = asm.createLabel("volTimerSync")
        val lblCheckZoom = asm.createLabel("volCheckZoom")
        val lblDone = asm.createLabel("volDone")

        // r0 = param1 (event)
        asm.loadParam(0, 1)
        asm.jmpFalse(0, lblDone)
        asm.getById(1, 0, typeId)

        // Case 1: event.type === "timer"
        //   - event.key === "fire" -> onPress("fire", 0) (triggers latest Photo capture or Video start)
        //   - otherwise            -> global["countdown"] = event.value
        asm.loadConstString(2, timerId)
        asm.jStrictNotEqual(1, 2, lblCheckZoom)
        asm.getById(4, 0, keyId)
        asm.loadConstString(2, fireId)
        asm.jStrictNotEqual(4, 2, lblTimerSync)

        asm.getEnvironment(2, 1)
        asm.loadFromEnv(3, 2, 0) // slot 0 = latest Home onPress
        asm.loadConstOp(OP_LOAD_CONST_NULL, 2)
        asm.jEqual(3, 2, lblDone)
        asm.loadConstInt(5, 0)
        asm.loadConstOp(OP_LOAD_CONST_UNDEFINED, 2)
        asm.call3(0, 3, 2, 4, 5)
        asm.jmp(lblDone)

        asm.bind(lblTimerSync)
        asm.getGlobalObject(3)
        asm.loadConstString(4, countdownId)
        asm.getById(5, 0, valueId)
        asm.putByVal(3, 4, 5)
        asm.jmp(lblDone)

        // Case 2: event.type === "zoom" -> onPress(event.key, event.value)
        asm.bind(lblCheckZoom)
        asm.loadConstString(2, zoomId)
        asm.jStrictNotEqual(1, 2, lblStock)
        asm.getEnvironment(2, 1)
        asm.loadFromEnv(3, 2, 0) // slot 0 = onPress
        asm.loadConstOp(OP_LOAD_CONST_NULL, 2)
        asm.jEqual(3, 2, lblDone)
        asm.getById(4, 0, keyId)
        asm.getById(5, 0, valueId)
        asm.loadConstOp(OP_LOAD_CONST_UNDEFINED, 2)
        asm.call3(0, 3, 2, 4, 5)

        asm.bind(lblDone)
        asm.loadConstOp(OP_LOAD_CONST_UNDEFINED, 0)
        asm.ret(0)

        // Stock path ("press" / "longPressStart" / "longPressEnd")
        asm.bind(lblStock)
        for (r in 0 until minOf(4, listenerFn.frameSize)) {
            asm.loadConstOp(OP_LOAD_CONST_UNDEFINED, r)
        }
        val prefixLen = asm.pc
        asm.emitRaw(origCode)

        return HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = listenerFn,
            newCode = asm.finish(),
            newFrameSize = newFrameSize,
            newHighestReadCacheIndex = maxOf(listenerFn.highestReadCacheIndex, asm.highestReadCacheIndex),
            siteLabel = "${mutation.label}:useVolumeKeysListener",
            exceptionHandlerDelta = prefixLen,
        )
    }

    private fun patchHomeVolumeOnPressAndModeChange(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.VolumeZoomAndTimer,
    ): RelocationResult {
        val homeFn = RNFBConfigGuardRewriter.findUniqueTarget(
            doc = doc,
            stringIds = stringIds,
            functionName = "Home",
            requiredStrings = listOf("useVolumeKeys", "useZoom", "useCameraDevice", "CameraZoomOverlay"),
        )
        val homeCode = doc.copySlice(homeFn.codeOffset, homeFn.codeSize)
        val homeSlots = extractHomeVolumeAndZoomSlots(doc, homeCode, stringIds)

        val zoomOnPressRes = patchHomeVolumeOnPress(doc, stringIds, homeSlots, mutation)
        val modeChangeRes = patchHomeCameraTypeChange(doc, stringIds, homeSlots.onCameraTypeChangeFn, mutation)
        return RelocationResult(zoomOnPressRes.sites + modeChangeRes.sites)
    }

    private fun patchHomeVolumeOnPress(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        slots: HomeVolumeZoomSlots,
        mutation: HermesMutation.VolumeZoomAndTimer,
    ): RelocationResult {
        val orig = slots.onPressFn
        requireSmallMutableFn(orig, "Home volume onPress")

        val origCode = doc.copySlice(orig.codeOffset, orig.codeSize)
        val tapId = stringIds.getValue("tap")
        val currentId = stringIds.getValue("current")
        val tapSite = findCaptureTapBlockSite(origCode, currentId, tapId)
        val tapBlockPc = tapSite.tapBlockPc

        // Insert a 5-byte JmpLong right before the stock `captureButtonRef.current.tap()` block,
        // AFTER all stock visibility/focus/PRECAPTURE/VIDEO_RECORDING guards have already passed!
        // CRITICAL: `redirectTargetsAtInsertOff = true` so `PRECAPTURE`'s `JStrictEqual -> tapBlockPc`
        // lands on our trampoline entry instead of jumping past it onto stock shutter tap!
        val placeholder = byteArrayOf(OP_JMP_LONG, 0, 0, 0, 0)
        val inserted = HbcRelocator.insertAndAdjustJumpsWithMap(
            origCode = origCode,
            insertOff = tapBlockPc,
            insertedBlock = placeholder,
            label = "${mutation.label}:HomeVolumeOnPress",
            redirectTargetsAtInsertOff = true,
        )
        val newBody = inserted.code
        val jmpSitePc = inserted.insertedAtPc
        val stockTapPc = inserted.origToNewPc.getValue(tapBlockPc)

        // Dynamic high registers above stock maxReg so stock fallback touches ZERO stock registers!
        val base = HbcDecoder.maxUsedLocalRegister(origCode) + 1
        val rKey = base
        val rZoomObj = base + 1
        val rCurZoom = base + 2
        val rMinZoom = base + 3
        val rMaxZoom = base + 4
        val rStep = base + 5
        val rStops = base + 6
        val rTarget = base + 7
        val rT0 = base + 8
        val rT1 = base + 9
        val rT2 = base + 10
        val rT3 = base + 11
        val rHomeEnv = base + 12
        val outgoingSlots = maxOf(CALL3_OUTGOING_SLOTS, HbcOpcodes.maxFixedCallOutgoingSlots(origCode))
        val newFrameSize = maxOf(orig.frameSize, rHomeEnv + 1 + outgoingSlots)
        require(newFrameSize <= MAX_SMALL_FRAME_SIZE) {
            "Home volume onPress newFrameSize=$newFrameSize exceeds SmallFuncHeader max."
        }
        val baseCache = maxOf(orig.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(newBody)) + 1
        val asm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = newBody.size + 640)
        asm.emitRaw(newBody)

        val trampStartPc = asm.pc
        val lblStockTap = asm.createLabel("volStockTap")
        val lblTimerFire = asm.createLabel("volTimerFire")
        val lblClearFire = asm.createLabel("volClearFire")
        val lblIsZoom = asm.createLabel("volIsZoom")
        val lblZoomStops = asm.createLabel("volZoomStops")
        val lblSmoothDown = asm.createLabel("volSmoothDown")
        val lblApplyTarget = asm.createLabel("volApplyTarget")
        val lblRetUndef = asm.createLabel("volZoomRet")

        val upId = stringIds.getValue("up")
        val downId = stringIds.getValue("down")
        val fireId = stringIds.getValue("fire")
        val endKeyId = stringIds.getValue("end")
        val valueId = stringIds.getValue("value")
        val minZoomId = stringIds.getValue("minZoom")
        val maxZoomId = stringIds.getValue("maxZoom")
        val setId = stringIds.getValue("set")
        val withTimingId = stringIds.getValue("withTiming")
        val durationId = stringIds.getValue("duration")
        val stringWordId = stringIds.getValue("string")
        val jsonId = stringIds.getValue("JSON")
        val parseId = stringIds.getValue("parse")
        val arrayId = stringIds.getValue("Array")
        val isArrayId = stringIds.getValue("isArray")
        val lengthId = stringIds.getValue("length")

        // Dispatch param1 (using fresh high regs rKey/rZoomObj so lblStockTap clobbers ZERO stock regs):
        //   - "up" / "down" -> live Volume Zoom
        //   - "fire"        -> one-shot self-timer shutter fire (`global["end"] = 1; captureButtonRef.current?.tap(); global["end"] = 0`)
        //   - undefined     -> stock hardware shutter tap
        asm.loadParam(rKey, 1) // rKey = key ("up" / "down" / "fire" / undefined)
        asm.loadConstString(rZoomObj, upId)
        asm.jStrictEqual(rKey, rZoomObj, lblIsZoom)
        asm.loadConstString(rZoomObj, downId)
        asm.jStrictEqual(rKey, rZoomObj, lblIsZoom)
        asm.loadConstString(rZoomObj, fireId)
        asm.jStrictNotEqual(rKey, rZoomObj, lblStockTap)

        asm.bind(lblTimerFire)
        asm.getGlobalObject(rZoomObj)
        asm.loadConstString(rCurZoom, endKeyId)
        asm.loadConstInt(rMinZoom, 1)
        asm.putByVal(rZoomObj, rCurZoom, rMinZoom)

        asm.getEnvironment(rHomeEnv, 0)
        asm.loadFromEnv(rMaxZoom, rHomeEnv, tapSite.captureButtonRefEnvSlot)
        asm.getById(rMaxZoom, rMaxZoom, currentId)
        asm.loadConstOp(OP_LOAD_CONST_NULL, rStep)
        asm.jEqual(rMaxZoom, rStep, lblClearFire)
        asm.getById(rStep, rMaxZoom, tapId)
        asm.jmpFalse(rStep, lblClearFire)
        asm.call1(rStep, rStep, rMaxZoom)

        asm.bind(lblClearFire)
        asm.loadConstInt(rMinZoom, 0)
        asm.putByVal(rZoomObj, rCurZoom, rMinZoom)
        asm.jmp(lblRetUndef)

        asm.bind(lblIsZoom)
        asm.getEnvironment(rHomeEnv, 0)
        // rZoomObj = zoom SharedValue, rCurZoom = currentZoom (rZoomObj.value)
        asm.loadFromEnv(rZoomObj, rHomeEnv, slots.zoomEnvSlot)
        asm.jmpFalse(rZoomObj, lblRetUndef)
        asm.getById(rCurZoom, rZoomObj, valueId)

        // Read minZoom (rMinZoom) and maxZoom (rMaxZoom) from cameraDevice (env[deviceEnvSlot]), fallback 1.0..5.0
        asm.loadConstDouble(rMinZoom, 1.0)
        asm.loadConstDouble(rMaxZoom, 5.0)
        asm.loadFromEnv(rStep, rHomeEnv, slots.deviceEnvSlot)
        val lblHaveBounds = asm.createLabel("volHaveBounds")
        asm.jmpFalse(rStep, lblHaveBounds)
        asm.getById(rStops, rStep, minZoomId)
        val lblCheckMax = asm.createLabel("volCheckMax")
        asm.jmpFalse(rStops, lblCheckMax)
        asm.mov(rMinZoom, rStops)
        asm.bind(lblCheckMax)
        asm.getById(rStops, rStep, maxZoomId)
        asm.jmpFalse(rStops, lblHaveBounds)
        asm.mov(rMaxZoom, rStops)
        asm.bind(lblHaveBounds)

        // rStep = param2 (step: >0 for smooth zoom, <=0 for custom zoom stops)
        asm.loadParam(rStep, 2)
        asm.loadConstInt(rStops, 0)
        asm.jLessEqual(rStep, rStops, lblZoomStops)

        // --- Smooth zoom (±step clamped to [minZoom, maxZoom]) ---
        asm.loadConstString(rStops, upId)
        asm.jStrictNotEqual(rKey, rStops, lblSmoothDown)
        asm.add(rTarget, rCurZoom, rStep) // target = current + step
        asm.jLessEqual(rTarget, rMaxZoom, lblApplyTarget)
        asm.mov(rTarget, rMaxZoom)
        asm.jmp(lblApplyTarget)

        asm.bind(lblSmoothDown)
        asm.sub(rTarget, rCurZoom, rStep) // target = current - step
        asm.jGreaterEqual(rTarget, rMinZoom, lblApplyTarget)
        asm.mov(rTarget, rMinZoom)
        asm.jmp(lblApplyTarget)

        // --- Zoom stops mode: step UP or DOWN through RNFBConfigModule["maxZoom"] JSON stops ---
        asm.bind(lblZoomStops)
        val lblUseDefaultStops = asm.createLabel("volUseDefStops")
        val lblHaveStops = asm.createLabel("volHaveStops")
        val lblCheckCfgStops = asm.createLabel("volCheckCfgStops")

        RNFBConfigGuardRewriter.emitLoadConfigObject(
            asm = asm,
            doc = doc,
            stringIds = stringIds,
            r0 = rStops,
            r1 = rTarget,
            r2 = rT0,
            onLoaded = lblCheckCfgStops,
            onMissing = lblUseDefaultStops,
        )

        asm.bind(lblCheckCfgStops)
        asm.loadConstString(rT0, maxZoomId)
        asm.getByVal(rStops, rTarget, rT0)
        asm.typeOf(rT0, rStops)
        asm.loadConstString(rT1, stringWordId)
        asm.jStrictNotEqual(rT0, rT1, lblUseDefaultStops)
        val parseHandler = asm.emitSafeJsonParse(
            rDst = rStops,
            rInput = rStops,
            rTmp0 = rT0,
            rTmp1 = rT1,
            jsonStrId = jsonId,
            parseStrId = parseId,
            onError = lblUseDefaultStops,
        )
        asm.getGlobalObject(rT0)
        asm.getById(rT1, rT0, arrayId)
        asm.getById(rT2, rT1, isArrayId)
        asm.call2(rT0, rT2, rT1, rStops)
        asm.jmpFalse(rT0, lblUseDefaultStops)
        asm.getById(rT0, rStops, lengthId)
        asm.loadConstInt(rT1, 1)
        asm.jLess(rT0, rT1, lblUseDefaultStops)
        asm.jmp(lblHaveStops)

        asm.bind(lblUseDefaultStops)
        asm.newArray(rStops, mutation.defaultStops.size)
        for ((idx, v) in mutation.defaultStops.withIndex()) {
            asm.loadConstDouble(rT0, v)
            asm.putOwnByIndex(rStops, rT0, idx)
        }

        asm.bind(lblHaveStops)
        // rStops = stops array, rT0 = stops.length, rT1 = 0.05 epsilon
        asm.getById(rT0, rStops, lengthId)
        asm.loadConstDouble(rT1, 0.05)

        val lblStopsDown = asm.createLabel("volStopsDown")
        asm.loadConstString(rT2, upId)
        asm.jStrictNotEqual(rKey, rT2, lblStopsDown)

        // Walk UP: i = 0 .. len-1, find first clamped stop > currentZoom + 0.05
        val lblUpLoop = asm.createLabel("volUpLoop")
        val lblUpClampHi = asm.createLabel("volUpClampHi")
        val lblUpClamped = asm.createLabel("volUpClamped")
        val lblUpEnd = asm.createLabel("volUpEnd")

        asm.loadConstInt(rT2, 0) // i = 0
        asm.mov(rTarget, rCurZoom) // fallback = currentZoom (if already at max)
        asm.bind(lblUpLoop)
        asm.jGreaterEqual(rT2, rT0, lblUpEnd)
        asm.getByVal(rTarget, rStops, rT2) // s = stops[i]
        asm.jGreaterEqual(rTarget, rMinZoom, lblUpClampHi)
        asm.mov(rTarget, rMinZoom)
        asm.bind(lblUpClampHi)
        asm.jLessEqual(rTarget, rMaxZoom, lblUpClamped)
        asm.mov(rTarget, rMaxZoom)
        asm.bind(lblUpClamped)
        asm.sub(rT3, rTarget, rCurZoom) // s - currentZoom
        asm.jGreater(rT3, rT1, lblApplyTarget)
        asm.inc(rT2, rT2)
        asm.jmp(lblUpLoop)
        asm.bind(lblUpEnd)
        // Already at or above highest configured stop -> no-op (never snap backward if user pinched higher).
        asm.jmp(lblRetUndef)

        // Walk DOWN: i = len-1 .. 0, find first clamped stop < currentZoom - 0.05
        asm.bind(lblStopsDown)
        val lblDownLoop = asm.createLabel("volDownLoop")
        val lblDownClampHi = asm.createLabel("volDownClampHi")
        val lblDownClamped = asm.createLabel("volDownClamped")
        val lblDownEnd = asm.createLabel("volDownEnd")

        asm.dec(rT2, rT0) // i = len - 1
        asm.loadConstInt(rT3, 0)
        asm.mov(rTarget, rCurZoom)
        asm.bind(lblDownLoop)
        asm.loadConstInt(rT3, 0)
        asm.jLess(rT2, rT3, lblDownEnd)
        asm.getByVal(rTarget, rStops, rT2) // s = stops[i]
        asm.jGreaterEqual(rTarget, rMinZoom, lblDownClampHi)
        asm.mov(rTarget, rMinZoom)
        asm.bind(lblDownClampHi)
        asm.jLessEqual(rTarget, rMaxZoom, lblDownClamped)
        asm.mov(rTarget, rMaxZoom)
        asm.bind(lblDownClamped)
        asm.sub(rT3, rCurZoom, rTarget) // currentZoom - s
        asm.jGreater(rT3, rT1, lblApplyTarget)
        asm.dec(rT2, rT2)
        asm.jmp(lblDownLoop)
        asm.bind(lblDownEnd)
        // Already at or below lowest configured stop -> no-op.
        asm.jmp(lblRetUndef)

        // Apply rTarget via zoom.set(withTiming(rTarget, { duration: 150 }))
        asm.bind(lblApplyTarget)
        asm.getEnvironment(rT0, 1) // Home's module env (r9)
        asm.loadFromEnv(rT0, rT0, slots.reanimatedModEnvSlot)
        asm.getById(rT1, rT0, withTimingId)
        asm.newObject(rT2)
        asm.loadConstInt(rT3, 150)
        asm.putNewOwnById(rT2, rT3, durationId)
        asm.loadConstOp(OP_LOAD_CONST_UNDEFINED, rT0)
        asm.call3(rTarget, rT1, rT0, rTarget, rT2) // rTarget = withTiming(target, { duration: 150 })
        asm.getById(rT0, rZoomObj, setId)
        asm.call2(rTarget, rT0, rZoomObj, rTarget) // zoom.set(anim)

        asm.bind(lblRetUndef)
        asm.loadConstOp(OP_LOAD_CONST_UNDEFINED, rT0)
        asm.ret(rT0)

        asm.bind(lblStockTap)
        asm.jmpAbsolute(stockTapPc)

        val finalCode = asm.finish()
        HbcOpcodes.writeU32Le(finalCode, jmpSitePc + 1, (trampStartPc - jmpSitePc).toLong() and 0xffffffffL)

        val allHandlers = HbcRelocator.remapExceptionHandlers(
            doc = doc,
            orig = orig,
            origToNewPc = inserted.origToNewPc,
            origEndToNewPc = inserted.origEndToNewPc,
        ) + listOf(parseHandler)
        return HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = orig,
            newCode = finalCode,
            newFrameSize = newFrameSize,
            newHighestReadCacheIndex = maxOf(orig.highestReadCacheIndex, asm.highestReadCacheIndex),
            siteLabel = "${mutation.label}:HomeVolumeOnPress",
            explicitExceptionHandlers = allHandlers,
        )
    }

    private fun patchHomeCameraTypeChange(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        orig: FunctionMeta,
        mutation: HermesMutation.VolumeZoomAndTimer,
    ): RelocationResult {
        requireSmallMutableFn(orig, "Home onCameraTypeChange")
        val origCode = doc.copySlice(orig.codeOffset, orig.codeSize)

        val newFrameSize = maxOf(orig.frameSize, 4 + CALL2_OUTGOING_SLOTS)
        val baseCache = maxOf(orig.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(origCode)) + 1
        val asm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = origCode.size + 180)

        // Switching Photo <-> Video mid-countdown cancels any active native timer cleanly.
        emitSendTimerBridgeCommand(
            asm = asm,
            doc = doc,
            stringIds = stringIds,
            rMod = 0,
            rTmp0 = 1,
            rTmp1 = 2,
            rTmp2 = 3,
            secReg = null,
        )

        for (r in 0 until minOf(4, orig.frameSize)) {
            asm.loadConstOp(OP_LOAD_CONST_UNDEFINED, r)
        }
        val prefixLen = asm.pc
        asm.emitRaw(origCode)

        return HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = orig,
            newCode = asm.finish(),
            newFrameSize = newFrameSize,
            newHighestReadCacheIndex = maxOf(orig.highestReadCacheIndex, asm.highestReadCacheIndex),
            siteLabel = "${mutation.label}:HomeCameraTypeChange",
            exceptionHandlerDelta = prefixLen,
        )
    }

    private fun patchCaptureSendButtonSelfTimer(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.VolumeZoomAndTimer,
    ): RelocationResult {
        val slots = extractCaptureSendButtonSlots(doc, stringIds)
        val sites = ArrayList<AppliedSite>(3)
        sites.addAll(patchCapturePhotoSelfTimer(doc, stringIds, slots, mutation).sites)
        sites.addAll(patchCaptureVideoSelfTimer(doc, stringIds, slots, mutation).sites)
        sites.addAll(patchCaptureButtonTap(doc, stringIds, slots, mutation).sites)
        return RelocationResult(sites)
    }

    private fun patchCapturePhotoSelfTimer(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        slots: CaptureSendButtonSlots,
        mutation: HermesMutation.VolumeZoomAndTimer,
    ): RelocationResult {
        val orig = slots.photoWrapperFn
        requireSmallMutableFn(orig, "CaptureSendButton handlePhotoCapture wrapper")
        val origCode = doc.copySlice(orig.codeOffset, orig.codeSize)

        val countdownId = stringIds.getValue("countdown")
        val endKeyId = stringIds.getValue("end")

        // Uses r0..r4 + Call2 (8 outgoing slots) = 13 (orig.frameSize = 13).
        val newFrameSize = maxOf(orig.frameSize, 5 + CALL2_OUTGOING_SLOTS)
        val baseCache = maxOf(orig.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(origCode)) + 1
        val asm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = origCode.size + 260)

        val lblStock = asm.createLabel("photoTimerStock")
        val lblCheckCountdown = asm.createLabel("photoTimerCheck")
        val lblRet = asm.createLabel("photoTimerRet")

        // 1. One-shot timer-fire bypass: if (global["end"] === 1) { global["end"] = 0; goto stock; }
        asm.getGlobalObject(0)
        asm.loadConstString(1, endKeyId)
        asm.getByVal(2, 0, 1)
        asm.loadConstInt(3, 1)
        asm.jStrictNotEqual(2, 3, lblCheckCountdown)
        asm.loadConstInt(3, 0)
        asm.putByVal(0, 1, 3)
        asm.jmp(lblStock)

        // 2. If !(global["countdown"] > 0) -> stock immediate capture.
        asm.bind(lblCheckCountdown)
        asm.loadConstString(1, countdownId)
        asm.getByVal(4, 0, 1)
        asm.loadConstInt(1, 0)
        asm.jLessEqual(4, 1, lblStock)

        // 3. Toggle countdown in native LocketBridgeDispatcher (start if idle, cancel if re-tapped)
        //    and reset the depressed shutter circle without entering MEDIA_PROCESSING!
        emitSendTimerBridgeCommand(
            asm = asm,
            doc = doc,
            stringIds = stringIds,
            rMod = 0,
            rTmp0 = 1,
            rTmp1 = 2,
            rTmp2 = 3,
            secReg = 4,
        )
        asm.getEnvironment(1, 1) // CaptureSendButton env (r3)
        asm.loadFromEnv(2, 1, slots.resetEnvSlot)
        asm.loadConstOp(OP_LOAD_CONST_UNDEFINED, 0)
        asm.jmpFalse(2, lblRet)
        asm.call1(2, 2, 0)

        asm.bind(lblRet)
        asm.loadConstOp(OP_LOAD_CONST_UNDEFINED, 0)
        asm.ret(0)

        // Stock immediate capture (sec <= 0 or timer-fire bypass)
        asm.bind(lblStock)
        for (r in 0 until minOf(4, orig.frameSize)) {
            asm.loadConstOp(OP_LOAD_CONST_UNDEFINED, r)
        }
        val prefixLen = asm.pc
        asm.emitRaw(origCode)

        // Relocates ONLY orig.index header to fresh tail — original shared 0x40f770 bytes stay untouched!
        return HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = orig,
            newCode = asm.finish(),
            newFrameSize = newFrameSize,
            newHighestReadCacheIndex = maxOf(orig.highestReadCacheIndex, asm.highestReadCacheIndex),
            siteLabel = "${mutation.label}:CapturePhotoSelfTimer",
            exceptionHandlerDelta = prefixLen,
        )
    }

    private fun patchCaptureVideoSelfTimer(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        slots: CaptureSendButtonSlots,
        mutation: HermesMutation.VolumeZoomAndTimer,
    ): RelocationResult {
        val orig = slots.startVideoFn
        requireSmallMutableFn(orig, "CaptureSendButton handleStartVideoRecording")
        val origCode = doc.copySlice(orig.codeOffset, orig.codeSize)

        val countdownId = stringIds.getValue("countdown")
        val endKeyId = stringIds.getValue("end")
        val swLongPressId = stringIds.getValue("software-long-press")
        val hwLongPressId = stringIds.getValue("hardware-long-press")

        // Uses r0..r6 + Call2 (8 outgoing slots) = 15.
        val newFrameSize = maxOf(orig.frameSize, 7 + CALL2_OUTGOING_SLOTS)
        val baseCache = maxOf(orig.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(origCode)) + 1
        val asm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = origCode.size + 360)

        val lblStock = asm.createLabel("vidTimerStock")
        val lblCheckLongPress = asm.createLabel("vidTimerCheckLp")
        val lblLongPress = asm.createLabel("vidTimerLp")
        val lblRet = asm.createLabel("vidTimerRet")

        // 1. One-shot timer-fire bypass: if (global["end"] === 1) { global["end"] = 0; goto stock; }
        asm.getGlobalObject(0)
        asm.loadConstString(1, endKeyId)
        asm.getByVal(2, 0, 1)
        asm.loadConstInt(3, 1)
        asm.jStrictNotEqual(2, 3, lblCheckLongPress)
        asm.loadConstInt(3, 0)
        asm.putByVal(0, 1, 3)
        asm.jmp(lblStock)

        // 2. Press-and-hold ('software-long-press' / 'hardware-long-press') records immediately while held
        //    and cancels any pending tap countdown so the two never collide.
        asm.bind(lblCheckLongPress)
        asm.loadParam(5, 1)
        asm.loadConstString(6, swLongPressId)
        asm.jStrictEqual(5, 6, lblLongPress)
        asm.loadConstString(6, hwLongPressId)
        asm.jStrictEqual(5, 6, lblLongPress)

        // 3. If !(global["countdown"] > 0) -> stock immediate video recording.
        asm.loadConstString(1, countdownId)
        asm.getByVal(4, 0, 1)
        asm.loadConstInt(1, 0)
        asm.jLessEqual(4, 1, lblStock)

        // 4. Tap-to-record with timer ON: toggle countdown in native coordinator and restore idle circle
        //    (without morphing to red square, starting progressBar, or entering VIDEO_RECORDING yet!).
        emitSendTimerBridgeCommand(
            asm = asm,
            doc = doc,
            stringIds = stringIds,
            rMod = 0,
            rTmp0 = 1,
            rTmp1 = 2,
            rTmp2 = 3,
            secReg = 4,
        )
        asm.getEnvironment(1, 0) // CaptureSendButton env (r3)
        asm.loadFromEnv(2, 1, slots.resetEnvSlot)
        asm.loadConstOp(OP_LOAD_CONST_UNDEFINED, 0)
        asm.jmpFalse(2, lblRet)
        asm.call1(2, 2, 0)

        asm.bind(lblRet)
        asm.loadConstOp(OP_LOAD_CONST_UNDEFINED, 0)
        asm.ret(0)

        asm.bind(lblLongPress)
        emitSendTimerBridgeCommand(
            asm = asm,
            doc = doc,
            stringIds = stringIds,
            rMod = 0,
            rTmp0 = 1,
            rTmp1 = 2,
            rTmp2 = 3,
            secReg = null,
        )

        // Stock immediate video recording (putCenterCircleInRecordingMode + startProgressBar + onStartRecording)
        asm.bind(lblStock)
        for (r in 0 until minOf(4, orig.frameSize)) {
            asm.loadConstOp(OP_LOAD_CONST_UNDEFINED, r)
        }
        val prefixLen = asm.pc
        asm.emitRaw(origCode)

        return HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = orig,
            newCode = asm.finish(),
            newFrameSize = newFrameSize,
            newHighestReadCacheIndex = maxOf(orig.highestReadCacheIndex, asm.highestReadCacheIndex),
            siteLabel = "${mutation.label}:CaptureVideoSelfTimer",
            exceptionHandlerDelta = prefixLen,
        )
    }

    private fun patchCaptureButtonTap(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        slots: CaptureSendButtonSlots,
        mutation: HermesMutation.VolumeZoomAndTimer,
    ): RelocationResult {
        val orig = slots.tapFn
        requireSmallMutableFn(orig, "CaptureSendButton tap")
        val origCode = doc.copySlice(orig.codeOffset, orig.codeSize)

        val hwTapId = stringIds.getValue("hardware-tap")
        val endKeyId = stringIds.getValue("end")
        val countdownId = stringIds.getValue("countdown")
        val photoAfterCallPc = findPhotoTapAfterCaptureCallPc(origCode, hwTapId)
        val photoHapticsTailPc = findPhotoTapHapticsTailPc(origCode, photoAfterCallPc)

        // Dynamic high registers above stock maxReg so prologue/trampoline never clobber stock regs.
        val base = HbcDecoder.maxUsedLocalRegister(origCode) + 1
        val rIsTimerFire = base
        val rT0 = base + 1
        val rT1 = base + 2
        val rT2 = base + 3
        val rT3 = base + 4
        val outgoingSlots = maxOf(CALL2_OUTGOING_SLOTS, HbcOpcodes.maxFixedCallOutgoingSlots(origCode))
        val newFrameSize = maxOf(orig.frameSize, rT3 + 1 + outgoingSlots)
        require(newFrameSize <= MAX_SMALL_FRAME_SIZE) {
            "CaptureButtonTap newFrameSize=$newFrameSize exceeds SmallFuncHeader max."
        }

        // Assemble prologue: record `rIsTimerFire = (global["end"] === 1) ? 1 : 0`; if firing while already
        // recording, consume the flag and return early so a timer fire can NEVER stop an active recording!
        val prologueAsm = HbcAssembler(doc, initialReadCacheIndex = 1, initialCapacity = 96)
        val lblPrologueDone = prologueAsm.createLabel("tapPrologueDone")
        prologueAsm.loadConstInt(rIsTimerFire, 0)
        prologueAsm.getGlobalObject(rT0)
        prologueAsm.loadConstString(rT1, endKeyId)
        prologueAsm.getByVal(rT2, rT0, rT1)
        prologueAsm.loadConstInt(rT3, 1)
        prologueAsm.jStrictNotEqual(rT2, rT3, lblPrologueDone)
        prologueAsm.loadConstInt(rIsTimerFire, 1)
        prologueAsm.getEnvironment(rT2, 0)
        prologueAsm.loadFromEnv(rT3, rT2, slots.isRecordingEnvSlot)
        prologueAsm.jmpFalse(rT3, lblPrologueDone)
        prologueAsm.loadConstInt(rT2, 0)
        prologueAsm.putByVal(rT0, rT1, rT2)
        prologueAsm.loadConstOp(OP_LOAD_CONST_UNDEFINED, rT2)
        prologueAsm.ret(rT2)
        prologueAsm.bind(lblPrologueDone)
        val prologueBytes = prologueAsm.finish()

        // Insert prologue + 5-byte JmpLong right after `handlePhotoCapture('hardware-tap')` in one pass.
        val placeholder = byteArrayOf(OP_JMP_LONG, 0, 0, 0, 0)
        val multi = HbcRelocator.insertMultipleAndAdjustJumps(
            origCode = origCode,
            insertions = listOf(InsertionSite(photoAfterCallPc, placeholder)),
            label = "${mutation.label}:CaptureButtonTap",
            prologue = prologueBytes,
        )
        val body = multi.code
        val absJmpSitePc = multi.insertedAtPc.getValue(photoAfterCallPc)
        val resumeAbsPc = multi.origToNewPc.getValue(photoAfterCallPc)
        val hapticsTailAbsPc = multi.origToNewPc.getValue(photoHapticsTailPc)

        val baseCache = maxOf(orig.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(body)) + 1
        val asm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = body.size + 96)
        asm.emitRaw(body)

        // Trampoline after `handlePhotoCapture('hardware-tap')`:
        // If timer-fired (rIsTimerFire !== 0) or countdown <= 0 -> jump to resumeAbsPc.
        // If user pressed hardware Volume shutter with countdown > 0 -> skip depress/pulse, jump to hapticsTailAbsPc.
        val trampStartPc = asm.pc
        val lblRunDepress = asm.createLabel("tapRunDepress")
        asm.jmpTrue(rIsTimerFire, lblRunDepress)
        asm.getGlobalObject(rT0)
        asm.loadConstString(rT1, countdownId)
        asm.getByVal(rT0, rT0, rT1)
        asm.loadConstInt(rT1, 0)
        asm.jLessEqual(rT0, rT1, lblRunDepress)
        asm.jmpAbsolute(hapticsTailAbsPc)

        asm.bind(lblRunDepress)
        asm.jmpAbsolute(resumeAbsPc)

        val finalCode = asm.finish()
        HbcOpcodes.writeU32Le(finalCode, absJmpSitePc + 1, (trampStartPc - absJmpSitePc).toLong() and 0xffffffffL)

        return HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = orig,
            newCode = finalCode,
            newFrameSize = newFrameSize,
            newHighestReadCacheIndex = maxOf(orig.highestReadCacheIndex, asm.highestReadCacheIndex),
            siteLabel = "${mutation.label}:CaptureButtonTap",
            exceptionHandlerMap = multi.origToNewPc,
            exceptionHandlerEndMap = multi.origEndToNewPc,
        )
    }

    /**
     * Emits `VolumeKeyModule.addListener("locket:timer:" + (secReg ?: 0))` safely, skipping if the
     * native module is unavailable. Clobbers [rMod], [rTmp0], [rTmp1], [rTmp2].
     */
    private fun emitSendTimerBridgeCommand(
        asm: HbcAssembler,
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        rMod: Int,
        rTmp0: Int,
        rTmp1: Int,
        rTmp2: Int,
        secReg: Int?,
    ) {
        val locketId = stringIds.getValue("locket")
        val colonId = stringIds.getValue(":")
        val timerId = stringIds.getValue("timer")
        val addListenerId = stringIds.getValue("addListener")

        val lblHaveMod = asm.createLabel("timerBridgeMod")
        val lblSkip = asm.createLabel("timerBridgeSkip")

        emitLoadVolumeKeyModule(
            asm = asm,
            stringIds = stringIds,
            rMod = rMod,
            rTmp0 = rTmp0,
            rTmp1 = rTmp1,
            onLoaded = lblHaveMod,
            onMissing = lblSkip,
        )
        asm.bind(lblHaveMod)
        asm.loadConstString(rTmp0, locketId)
        asm.loadConstString(rTmp1, colonId)
        asm.add(rTmp0, rTmp0, rTmp1)
        asm.loadConstString(rTmp2, timerId)
        asm.add(rTmp0, rTmp0, rTmp2)
        asm.add(rTmp0, rTmp0, rTmp1)
        if (secReg != null) {
            asm.add(rTmp0, rTmp0, secReg)
        } else {
            asm.loadConstInt(rTmp2, 0)
            asm.add(rTmp0, rTmp0, rTmp2)
        }
        asm.getById(rTmp1, rMod, addListenerId)
        asm.jmpFalse(rTmp1, lblSkip)
        asm.call2(rTmp0, rTmp1, rMod, rTmp0)
        asm.bind(lblSkip)
    }

    private data class HomeVolumeZoomSlots(
        val onPressFn: FunctionMeta,
        val onCameraTypeChangeFn: FunctionMeta,
        val zoomEnvSlot: Int,
        val deviceEnvSlot: Int,
        val reanimatedModEnvSlot: Int,
    )

    private data class CaptureSendButtonSlots(
        val photoWrapperFn: FunctionMeta,
        val startVideoFn: FunctionMeta,
        val tapFn: FunctionMeta,
        val resetEnvSlot: Int,
        val isRecordingEnvSlot: Int,
    )

    private fun extractHomeVolumeAndZoomSlots(
        doc: HbcDocument,
        homeCode: ByteArray,
        stringIds: Map<String, Int>,
    ): HomeVolumeZoomSlots {
        val useZoomId = stringIds.getValue("useZoom")
        val zoomId = stringIds.getValue("zoom")
        val useCameraDeviceId = stringIds.getValue("useCameraDevice")
        val useSharedValueId = stringIds.getValue("useSharedValue")
        val useVolumeKeysId = stringIds.getValue("useVolumeKeys")
        val onPressId = stringIds.getValue("onPress")
        val onCameraTypeChangeId = stringIds.getValue("onCameraTypeChange")

        var pos = 0
        var modEnvReg = -1
        var homeEnvReg = -1
        var lastModLoadReg = -1
        var lastModLoadSlot = -1
        var reanimatedSlot = -1

        var useDeviceFnReg = -1
        var deviceResultReg = -1
        var deviceSlot = -1

        var sawUseZoom = false
        var zoomResultReg = -1
        var zoomSlot = -1

        var sawUseVolumeKeys = false
        var lastClosureFnIdx = -1
        var onPressFnIdx = -1
        var onCameraTypeChangeFnIdx = -1
        val regToClosureFnIdx = HashMap<Int, Int>()

        while (pos < homeCode.size) {
            val op = homeCode[pos]
            val len = HbcOpcodes.stepInstruction(homeCode, pos, homeCode.size)
            when (op) {
                HbcOpcodes.OP_CREATE_ENVIRONMENT -> {
                    if (homeEnvReg < 0) homeEnvReg = homeCode[pos + 1].toInt() and 0xff
                }
                OP_GET_ENVIRONMENT -> {
                    val dst = homeCode[pos + 1].toInt() and 0xff
                    val lvl = homeCode[pos + 2].toInt() and 0xff
                    if (lvl == 0 && modEnvReg < 0) modEnvReg = dst
                }
                OP_LOAD_FROM_ENVIRONMENT -> {
                    val dst = homeCode[pos + 1].toInt() and 0xff
                    val env = homeCode[pos + 2].toInt() and 0xff
                    val slot = homeCode[pos + 3].toInt() and 0xff
                    if (env == modEnvReg) {
                        lastModLoadReg = dst
                        lastModLoadSlot = slot
                    }
                }
                OP_LOAD_FROM_ENVIRONMENT_L -> {
                    val dst = homeCode[pos + 1].toInt() and 0xff
                    val env = homeCode[pos + 2].toInt() and 0xff
                    val slot = HbcOpcodes.readU16Le(homeCode, pos + 3)
                    if (env == modEnvReg) {
                        lastModLoadReg = dst
                        lastModLoadSlot = slot
                    }
                }
                OP_CREATE_CLOSURE, OP_CREATE_CLOSURE_LONG_INDEX -> {
                    val dst = homeCode[pos + 1].toInt() and 0xff
                    val targetIdx = if (op == OP_CREATE_CLOSURE) {
                        HbcOpcodes.readU16Le(homeCode, pos + 3)
                    } else {
                        HbcOpcodes.readI32Le(homeCode, pos + 3)
                    }
                    lastClosureFnIdx = targetIdx
                    regToClosureFnIdx[dst] = targetIdx
                }
                OP_CALL2 -> {
                    val dst = homeCode[pos + 1].toInt() and 0xff
                    val callee = homeCode[pos + 2].toInt() and 0xff
                    if (callee == useDeviceFnReg && deviceResultReg < 0) {
                        deviceResultReg = dst
                    }
                }
                OP_CALL3 -> {
                    val dst = homeCode[pos + 1].toInt() and 0xff
                    val arg0 = homeCode[pos + 4].toInt() and 0xff
                    val wrapped = regToClosureFnIdx[arg0]
                    if (wrapped != null) {
                        regToClosureFnIdx[dst] = wrapped
                    }
                }
                else -> {
                    val se = HbcDecoder.decodeStoreEnv(homeCode, pos)
                    if (se != null && se.envReg == homeEnvReg) {
                        if (se.valReg == deviceResultReg && deviceSlot < 0) deviceSlot = se.slot
                        if (se.valReg == zoomResultReg && zoomSlot < 0) zoomSlot = se.slot
                    }
                }
            }

            val getSid = readGetByIdStringId(homeCode, pos)
            if (getSid != null) {
                val dst = homeCode[pos + 1].toInt() and 0xff
                val obj = homeCode[pos + 2].toInt() and 0xff
                if (getSid == useSharedValueId && obj == lastModLoadReg && reanimatedSlot < 0) {
                    reanimatedSlot = lastModLoadSlot
                }
                if (getSid == useCameraDeviceId && useDeviceFnReg < 0) {
                    useDeviceFnReg = dst
                }
                if (getSid == useZoomId) {
                    sawUseZoom = true
                }
                if (getSid == zoomId && sawUseZoom && zoomResultReg < 0) {
                    zoomResultReg = dst
                }
                if (getSid == useVolumeKeysId) {
                    sawUseVolumeKeys = true
                }
            }

            val putSid = readPutNewOwnByIdStringId(homeCode, pos)
            if (putSid == onPressId && sawUseVolumeKeys && onPressFnIdx < 0 && lastClosureFnIdx >= 0) {
                onPressFnIdx = lastClosureFnIdx
            } else if (putSid == onCameraTypeChangeId && onCameraTypeChangeFnIdx < 0) {
                val valReg = homeCode[pos + 2].toInt() and 0xff
                regToClosureFnIdx[valReg]?.let { onCameraTypeChangeFnIdx = it }
            }

            pos += len
        }

        require(onPressFnIdx >= 0) { "Could not locate Home useVolumeKeys onPress closure." }
        require(onCameraTypeChangeFnIdx >= 0) { "Could not locate Home onCameraTypeChange closure." }
        require(zoomSlot >= 0) { "Could not locate Home zoom env slot." }
        require(deviceSlot >= 0) { "Could not locate Home cameraDevice env slot." }
        require(reanimatedSlot >= 0) { "Could not locate Home react-native-reanimated module env slot." }

        return HomeVolumeZoomSlots(
            onPressFn = doc.readFunctionMeta(onPressFnIdx),
            onCameraTypeChangeFn = doc.readFunctionMeta(onCameraTypeChangeFnIdx),
            zoomEnvSlot = zoomSlot,
            deviceEnvSlot = deviceSlot,
            reanimatedModEnvSlot = reanimatedSlot,
        )
    }

    private fun extractCaptureSendButtonSlots(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
    ): CaptureSendButtonSlots {
        val emptyNameId = stringIds.getValue("")
        val anchorIds = listOf(
            stringIds.getValue("onStartRecording"),
            stringIds.getValue("onStopRecording"),
            stringIds.getValue("putCenterCircleInRecordingMode"),
            stringIds.getValue("handleStartVideoRecording"),
            stringIds.getValue("useImperativeHandle"),
        )
        val candidates = doc.functionsNamed(emptyNameId).filter { fn ->
            fn.paramCount == 3 && HbcDecoder.containsAllStringRefs(doc, fn, anchorIds)
        }
        require(candidates.size == 1) {
            "Expected 1 CaptureSendButton render function, found ${candidates.size}."
        }
        val csbFn = candidates.single()
        val csbCode = doc.copySlice(csbFn.codeOffset, csbFn.codeSize)

        val isRecordingId = stringIds.getValue("isRecording")
        val handleStartVideoId = stringIds.getValue("handleStartVideoRecording")
        val resetId = stringIds.getValue("reset")
        val tapId = stringIds.getValue("tap")
        val startLongPressId = stringIds.getValue("startLongPress")
        val releaseFromTimeoutId = stringIds.getValue("releaseLongPressFromTimeout")
        val cameraTypeId = stringIds.getValue("HomeCameraType")
        val videoConstId = stringIds.getValue("VIDEO")
        val hwTapId = stringIds.getValue("hardware-tap")
        val shouldResetId = stringIds.getValue("CAPTURE_BUTTON_SHOULD_RESET")

        var pos = 0
        var csbEnvReg = -1
        var isRecordingReg = -1
        var isRecordingEnvSlot = -1
        var startVideoFnIdx = -1
        val regToClosureFnIdx = HashMap<Int, Int>()
        val allClosures = ArrayList<Int>()

        while (pos < csbCode.size) {
            val op = csbCode[pos]
            val len = HbcOpcodes.stepInstruction(csbCode, pos, csbCode.size)
            when (op) {
                HbcOpcodes.OP_CREATE_ENVIRONMENT -> {
                    if (csbEnvReg < 0) csbEnvReg = csbCode[pos + 1].toInt() and 0xff
                }
                OP_CREATE_CLOSURE, OP_CREATE_CLOSURE_LONG_INDEX -> {
                    val dst = csbCode[pos + 1].toInt() and 0xff
                    val targetIdx = if (op == OP_CREATE_CLOSURE) {
                        HbcOpcodes.readU16Le(csbCode, pos + 3)
                    } else {
                        HbcOpcodes.readI32Le(csbCode, pos + 3)
                    }
                    regToClosureFnIdx[dst] = targetIdx
                    allClosures.add(targetIdx)
                }
                OP_CALL3 -> {
                    val dst = csbCode[pos + 1].toInt() and 0xff
                    val arg0 = csbCode[pos + 4].toInt() and 0xff
                    regToClosureFnIdx[arg0]?.let { regToClosureFnIdx[dst] = it }
                }
                else -> {
                    val se = HbcDecoder.decodeStoreEnv(csbCode, pos)
                    if (se != null && se.envReg == csbEnvReg && se.valReg == isRecordingReg && isRecordingEnvSlot < 0) {
                        isRecordingEnvSlot = se.slot
                    }
                }
            }
            val getSid = readGetByIdStringId(csbCode, pos)
            if (getSid == isRecordingId && isRecordingReg < 0) {
                isRecordingReg = csbCode[pos + 1].toInt() and 0xff
            }
            val putSid = readPutNewOwnByIdStringId(csbCode, pos)
            if (putSid == handleStartVideoId && startVideoFnIdx < 0) {
                val valReg = csbCode[pos + 2].toInt() and 0xff
                regToClosureFnIdx[valReg]?.let { startVideoFnIdx = it }
            }
            pos += len
        }

        val distinctClosures = allClosures.distinct().map { doc.readFunctionMeta(it) }

        val imperativeHandleFn = distinctClosures.singleOrNull { fn ->
            HbcDecoder.containsAllStringRefs(doc, fn, listOf(resetId, tapId, startLongPressId, releaseFromTimeoutId))
        } ?: throw IllegalArgumentException("Could not locate CaptureSendButton useImperativeHandle closure.")
        val resetEnvSlot = findImperativeHandleEnvSlot(
            doc.copySlice(imperativeHandleFn.codeOffset, imperativeHandleFn.codeSize),
            resetId,
        )

        val tapFn = distinctClosures.singleOrNull { fn ->
            HbcDecoder.containsAllStringRefs(doc, fn, listOf(cameraTypeId, videoConstId, hwTapId))
        } ?: throw IllegalArgumentException("Could not locate CaptureSendButton tap closure.")

        var photoWrapperFn: FunctionMeta? = null
        for (cand in distinctClosures) {
            if (cand.codeSize !in 24..64) continue
            val cCode = doc.copySlice(cand.codeOffset, cand.codeSize)
            val genTargets = collectGeneratorClosureTargets(cCode)
            if (genTargets.size != 1) continue
            val genFn = doc.readFunctionMeta(genTargets.single())
            val genCode = doc.copySlice(genFn.codeOffset, genFn.codeSize)
            val innerGens = collectCreateClosureTargets(genCode)
            val matchesPhoto = HbcDecoder.containsAllStringRefs(doc, genFn, listOf(hwTapId, shouldResetId)) ||
                innerGens.any {
                    HbcDecoder.containsAllStringRefs(doc, doc.readFunctionMeta(it), listOf(hwTapId, shouldResetId))
                }
            if (matchesPhoto) {
                val wrappers = collectPlainCreateClosureTargets(cCode)
                if (wrappers.size == 1) {
                    require(photoWrapperFn == null) { "Ambiguous handlePhotoCapture wrapper in CaptureSendButton." }
                    photoWrapperFn = doc.readFunctionMeta(wrappers.single())
                }
            }
        }

        require(isRecordingEnvSlot >= 0) { "Could not locate CaptureSendButton isRecording env slot." }
        require(startVideoFnIdx >= 0) { "Could not locate CaptureSendButton handleStartVideoRecording closure." }
        val resolvedPhotoWrapper = photoWrapperFn
            ?: throw IllegalArgumentException("Could not locate CaptureSendButton handlePhotoCapture wrapper closure.")

        return CaptureSendButtonSlots(
            photoWrapperFn = resolvedPhotoWrapper,
            startVideoFn = doc.readFunctionMeta(startVideoFnIdx),
            tapFn = tapFn,
            resetEnvSlot = resetEnvSlot,
            isRecordingEnvSlot = isRecordingEnvSlot,
        )
    }

    private fun findImperativeHandleEnvSlot(code: ByteArray, propId: Int): Int {
        var pos = 0
        var env0Reg = -1
        val regToSlot = HashMap<Int, Int>()
        while (pos < code.size) {
            val op = code[pos]
            val len = HbcOpcodes.stepInstruction(code, pos, code.size)
            when (op) {
                OP_GET_ENVIRONMENT -> {
                    val dst = code[pos + 1].toInt() and 0xff
                    val lvl = code[pos + 2].toInt() and 0xff
                    if (lvl == 0) env0Reg = dst
                }
                OP_LOAD_FROM_ENVIRONMENT -> {
                    val dst = code[pos + 1].toInt() and 0xff
                    val env = code[pos + 2].toInt() and 0xff
                    val slot = code[pos + 3].toInt() and 0xff
                    if (env == env0Reg) regToSlot[dst] = slot
                }
                OP_LOAD_FROM_ENVIRONMENT_L -> {
                    val dst = code[pos + 1].toInt() and 0xff
                    val env = code[pos + 2].toInt() and 0xff
                    val slot = HbcOpcodes.readU16Le(code, pos + 3)
                    if (env == env0Reg) regToSlot[dst] = slot
                }
            }
            val putSid = readPutNewOwnByIdStringId(code, pos)
            if (putSid == propId) {
                val valReg = code[pos + 2].toInt() and 0xff
                return regToSlot[valReg]
                    ?: throw IllegalArgumentException("ImperativeHandle property $propId did not load from env[0].")
            }
            pos += len
        }
        throw IllegalArgumentException("Could not locate property $propId in CaptureSendButton useImperativeHandle.")
    }

    private fun findPhotoTapAfterCaptureCallPc(code: ByteArray, hwTapId: Int): Int {
        var pos = 0
        var lastHwTapReg = -1
        while (pos < code.size) {
            val op = code[pos]
            val len = HbcOpcodes.stepInstruction(code, pos, code.size)
            when (op) {
                HbcOpcodes.OP_LOAD_CONST_STRING -> {
                    val dst = code[pos + 1].toInt() and 0xff
                    val sid = HbcOpcodes.readU16Le(code, pos + 2)
                    if (sid == hwTapId) lastHwTapReg = dst
                }
                HbcOpcodes.OP_LOAD_CONST_STRING_LONG_INDEX -> {
                    val dst = code[pos + 1].toInt() and 0xff
                    val sid = HbcOpcodes.readI32Le(code, pos + 2)
                    if (sid == hwTapId) lastHwTapReg = dst
                }
                OP_CALL2 -> {
                    val arg0 = code[pos + 4].toInt() and 0xff
                    if (arg0 == lastHwTapReg) {
                        return pos + len
                    }
                }
            }
            pos += len
        }
        throw IllegalArgumentException("Could not locate handlePhotoCapture('hardware-tap') Call2 in CaptureSendButton.tap.")
    }

    private fun findPhotoTapHapticsTailPc(code: ByteArray, afterCallPc: Int): Int {
        // Walk from afterCallPc to the first Ret; the triggerHaptics() call is the LoadFromEnvironment
        // immediately preceding the final Call1 before that Ret.
        var pos = afterCallPc
        var lastLoadPc = -1
        var lastCall1LoadPc = -1
        while (pos < code.size) {
            val op = code[pos]
            val len = HbcOpcodes.stepInstruction(code, pos, code.size)
            when (op) {
                OP_LOAD_FROM_ENVIRONMENT, OP_LOAD_FROM_ENVIRONMENT_L -> lastLoadPc = pos
                HbcOpcodes.OP_CALL1 -> if (lastLoadPc >= 0) lastCall1LoadPc = lastLoadPc
                OP_RET -> {
                    require(lastCall1LoadPc > afterCallPc) {
                        "Could not locate triggerHaptics() tail before Photo Ret in CaptureSendButton.tap."
                    }
                    return lastCall1LoadPc
                }
            }
            pos += len
        }
        throw IllegalArgumentException("Could not locate Photo branch Ret in CaptureSendButton.tap.")
    }

    /**
     * Collects target function indices strictly from `CreateGeneratorClosure[LongIndex]`
     * (excluding `CreateGenerator[LongIndex]`, unlike [HbcRewriterUtils.collectClosures]).
     */
    private fun collectGeneratorClosureTargets(code: ByteArray): List<Int> {
        val result = ArrayList<Int>()
        var pos = 0
        while (pos < code.size) {
            val op = code[pos]
            val len = HbcOpcodes.stepInstruction(code, pos, code.size)
            when (op) {
                OP_CREATE_GENERATOR_CLOSURE -> result.add(HbcOpcodes.readU16Le(code, pos + 3))
                OP_CREATE_GENERATOR_CLOSURE_LONG_INDEX -> result.add(HbcOpcodes.readI32Le(code, pos + 3))
            }
            pos += len
        }
        return result
    }

    private data class CaptureTapBlockSite(
        val tapBlockPc: Int,
        val captureButtonRefEnvSlot: Int,
    )

    private fun findCaptureTapBlockSite(code: ByteArray, currentId: Int, tapId: Int): CaptureTapBlockSite {
        var pos = 0
        var lastLoadFromEnvPc = -1
        var lastLoadFromEnvSlot = -1
        var sawCurrent = false
        while (pos < code.size) {
            val op = code[pos]
            val len = HbcOpcodes.stepInstruction(code, pos, code.size)
            if (op == OP_LOAD_FROM_ENVIRONMENT) {
                lastLoadFromEnvPc = pos
                lastLoadFromEnvSlot = code[pos + 3].toInt() and 0xff
            } else if (op == OP_LOAD_FROM_ENVIRONMENT_L) {
                lastLoadFromEnvPc = pos
                lastLoadFromEnvSlot = HbcOpcodes.readU16Le(code, pos + 3)
            }
            val sid = readGetByIdStringId(code, pos)
            if (sid == currentId) {
                sawCurrent = true
            } else if (sid == tapId && sawCurrent && lastLoadFromEnvPc >= 0 && lastLoadFromEnvSlot >= 0) {
                return CaptureTapBlockSite(lastLoadFromEnvPc, lastLoadFromEnvSlot)
            }
            pos += len
        }
        throw IllegalArgumentException("Could not locate captureButtonRef.current.tap() block in Home volume onPress.")
    }

    /**
     * Prepends a lightweight stage bridge signal to `Home`'s `captureStage` `useEffect` (`fn#52263`):
     * emits `locket:camera:0` on `PRECAPTURE`, `locket:camera:1` on `VIDEO_RECORDING`, and
     * `locket:camera:2` on any media-selected/post-capture/sending stage so `LocketGridDrawable`
     * hides and collapses the viewfinder arrow drawer whenever an image or video is selected.
     *
     * Composes commutatively with `AlwaysOnTorchRewriter.patchCaptureStageAutoOff` in either order.
     */
    fun applyViewfinderDrawerStageSync(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.ViewfinderDrawerStageSync,
    ): RelocationResult {
        val homeFn = RNFBConfigGuardRewriter.findUniqueTarget(
            doc = doc,
            stringIds = stringIds,
            functionName = "Home",
            requiredStrings = listOf("useCameraDevice", "HomeCaptureStage", "VIDEO_RECORDING", "torchMode"),
        )
        val homeCode = doc.copySlice(homeFn.codeOffset, homeFn.codeSize)
        val homeCaptureStageId = stringIds.getValue("HomeCaptureStage")
        val precaptureId = stringIds.getValue("PRECAPTURE")
        val videoRecordingId = stringIds.getValue("VIDEO_RECORDING")
        val runOnUiId = stringIds.getValue("runOnUI")
        val cameraStrId = stringIds.getValue("camera")
        val zeroStrId = stringIds.getValue("0")
        val oneStrId = stringIds.getValue("1")
        val twoStrId = stringIds.getValue("2")

        // Dynamically locate HomeCaptureStage module slot in Home.
        var homeCaptureStageModSlot = -1
        run {
            var pos = 0
            while (pos < homeCode.size) {
                val len = HbcOpcodes.stepInstruction(homeCode, pos, homeCode.size)
                val load = HbcDecoder.decodeLoadFromEnvironment(homeCode, pos)
                val nextPos = pos + len
                if (load != null && nextPos < homeCode.size) {
                    val g = HbcDecoder.decodeGetById(homeCode, nextPos)
                    if (g != null && g.objReg == load.dstReg && g.stringId == homeCaptureStageId) {
                        homeCaptureStageModSlot = load.slot
                        break
                    }
                }
                pos = nextPos
            }
        }
        require(homeCaptureStageModSlot >= 0) {
            "Could not locate HomeCaptureStage module env slot in Home fn#${homeFn.index}."
        }

        // Dynamically locate captureStage useEffect closure (fn#52263).
        val directClosures = collectPlainCreateClosureTargets(homeCode).distinct()
        val effectCandidates = directClosures.map { doc.readFunctionMeta(it) }.filter { m ->
            m.paramCount == 1 && HbcDecoder.containsAllStringRefs(doc, m, listOf(homeCaptureStageId, precaptureId, runOnUiId))
        }
        require(effectCandidates.size == 1) {
            "Expected 1 captureStage useEffect closure in Home fn#${homeFn.index}, found ${effectCandidates.size}."
        }
        val orig = effectCandidates.single()
        requireSmallMutableFn(orig, "captureStage useEffect")
        val origCode = doc.copySlice(orig.codeOffset, orig.codeSize)

        // Extract captureStage env slot (slot 16) from `JStrictNotEqual(stageReg, precaptureReg)`.
        var env0Reg = -1
        val regToSlot = HashMap<Int, Int>()
        var precaptureReg = -1
        var captureStageEnvSlot = -1
        run {
            var pos = 0
            while (pos < origCode.size && captureStageEnvSlot < 0) {
                val op = origCode[pos]
                val len = HbcOpcodes.stepInstruction(origCode, pos, origCode.size)
                if (op == OP_GET_ENVIRONMENT) {
                    val dst = origCode[pos + 1].toInt() and 0xff
                    val lvl = origCode[pos + 2].toInt() and 0xff
                    if (lvl == 0) env0Reg = dst
                } else {
                    val load = HbcDecoder.decodeLoadFromEnvironment(origCode, pos)
                    if (load != null && load.envReg == env0Reg) {
                        regToSlot[load.dstReg] = load.slot
                    }
                    val g = HbcDecoder.decodeGetById(origCode, pos)
                    if (g != null && g.stringId == precaptureId) {
                        precaptureReg = g.dstReg
                    }
                    if ((op == HbcOpcodes.OP_JSTRICT_NOT_EQUAL || op == HbcOpcodes.OP_JSTRICT_NOT_EQUAL_LONG) &&
                        precaptureReg >= 0
                    ) {
                        val (lhs, rhs) = if (HbcOpcodes.isShortJumpOpcode(op)) {
                            (origCode[pos + 2].toInt() and 0xff) to (origCode[pos + 3].toInt() and 0xff)
                        } else {
                            (origCode[pos + 5].toInt() and 0xff) to (origCode[pos + 6].toInt() and 0xff)
                        }
                        val stageReg = when {
                            lhs == precaptureReg -> rhs
                            rhs == precaptureReg -> lhs
                            else -> -1
                        }
                        if (stageReg >= 0) {
                            regToSlot[stageReg]?.let { captureStageEnvSlot = it }
                        }
                    }
                }
                pos += len
            }
        }
        require(captureStageEnvSlot >= 0) {
            "Could not resolve captureStage env slot in useEffect fn#${orig.index}."
        }

        // Prologue uses r0..r5 (6 locals) + Call2 (8 outgoing slots) = 14 <= 127.
        val newFrameSize = maxOf(orig.frameSize, 6 + HbcOpcodes.CALL2_OUTGOING_SLOTS)
        require(newFrameSize <= MAX_SMALL_FRAME_SIZE) {
            "captureStage useEffect frameSize=$newFrameSize exceeds small header limit."
        }

        val baseCache = maxOf(orig.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(origCode)) + 1
        val asm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = origCode.size + 260)

        val lblCheckRec = asm.createLabel("vfCheckRec")
        val lblSelected = asm.createLabel("vfSelected")
        val lblEmit = asm.createLabel("vfEmit")

        // Keep GetEnvironment(r0, 0) -> LoadFromEnvironment(r1, r0, slot) -> GetById(r3, r2, PRECAPTURE)
        // -> JStrictNotEqual(r1, r3, ...) in canonical order so AlwaysOnTorchRewriter composes cleanly after us.
        asm.getEnvironment(0, 0)
        asm.loadFromEnv(1, 0, captureStageEnvSlot)
        asm.getEnvironment(2, 1)
        asm.loadFromEnv(2, 2, homeCaptureStageModSlot)
        asm.getProp(2, 2, 3, homeCaptureStageId)

        asm.getProp(3, 2, 4, precaptureId)
        asm.jStrictNotEqual(1, 3, lblCheckRec)
        asm.loadConstString(5, zeroStrId)
        asm.jmp(lblEmit)

        asm.bind(lblCheckRec)
        asm.getProp(3, 2, 4, videoRecordingId)
        asm.jStrictNotEqual(1, 3, lblSelected)
        asm.loadConstString(5, oneStrId)
        asm.jmp(lblEmit)

        asm.bind(lblSelected)
        asm.loadConstString(5, twoStrId)

        asm.bind(lblEmit)
        asm.loadConstString(4, cameraStrId)
        CommandChannelRewriter.emitVolumeBridgeTaggedPayload(
            asm = asm,
            stringIds = stringIds,
            rTagStr = 4,
            rPayloadStr = 5,
            rMod = 0,
            rTmp0 = 1,
            rTmp1 = 2,
            rTmp2 = 3,
        )

        for (r in 0 until minOf(4, orig.frameSize)) {
            asm.loadConstOp(OP_LOAD_CONST_UNDEFINED, r)
        }
        val prefixLen = asm.pc
        asm.emitRaw(origCode)

        return HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = orig,
            newCode = asm.finish(),
            newFrameSize = newFrameSize,
            newHighestReadCacheIndex = maxOf(orig.highestReadCacheIndex, asm.highestReadCacheIndex),
            siteLabel = "${mutation.label}:captureStageSync",
            exceptionHandlerDelta = prefixLen,
        )
    }

    fun applySelfieScreenFlash(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.SelfieScreenFlash,
    ): RelocationResult {
        val sites = ArrayList<AppliedSite>(4)
        sites.addAll(patchHomeFauxFlashTone(doc, stringIds, mutation).sites)
        sites.addAll(patchShowFauxFlashBypassExpoBrightness(doc, stringIds, mutation).sites)
        sites.addAll(patchFauxFlashStartSignal(doc, stringIds, mutation).sites)
        sites.addAll(patchFauxFlashEndSignal(doc, stringIds, mutation).sites)
        return RelocationResult(sites)
    }

    /**
     * Hooks `HomeFauxFlash` module init (`fn#54282`) right before `PutNewOwnByIdShort style, color, 'backgroundColor'`
     * to replace `WHITE` with the resolved hex color string from `RNFBConfigModule["fauxFlash"]`.
     */
    private fun patchHomeFauxFlashTone(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.SelfieScreenFlash,
    ): RelocationResult {
        val orig = RNFBConfigGuardRewriter.findUniqueTarget(
            doc = doc,
            stringIds = stringIds,
            functionName = "",
            requiredStrings = listOf("HomeFauxFlash", "fauxFlash", "WHITE", "backgroundColor", "StyleSheet"),
        )
        requireSmallMutableFn(orig, "HomeFauxFlash module")
        val origCode = doc.copySlice(orig.codeOffset, orig.codeSize)

        val whiteId = stringIds.getValue("WHITE")
        val bgColorId = stringIds.getValue("backgroundColor")
        val configKeyId = stringIds.getValue(mutation.configKey)
        val toneKeyId = stringIds.getValue(mutation.toneValueKey)
        val stringWordId = stringIds.getValue("string")

        var pos = 0
        var colorReg = -1
        var insertPc = -1
        while (pos < origCode.size) {
            val len = HbcOpcodes.stepInstruction(origCode, pos, origCode.size)
            val getSid = readGetByIdStringId(origCode, pos)
            if (getSid == whiteId) {
                colorReg = origCode[pos + 1].toInt() and 0xff
            }
            val putSid = readPutNewOwnByIdStringId(origCode, pos)
            if (putSid == bgColorId && colorReg >= 0) {
                val valReg = origCode[pos + 2].toInt() and 0xff
                if (valReg == colorReg) {
                    insertPc = pos
                    break
                }
            }
            pos += len
        }
        require(colorReg >= 0 && insertPc > 0) {
            "Could not locate backgroundColor: WHITE anchor in HomeFauxFlash module fn#${orig.index}."
        }

        val (s0, s1, s2, s3, newFrameSize) = allocateFreshScratchRegs(orig, origCode, count = 4, callSlots = CALL2_OUTGOING_SLOTS)

        val placeholderJmp = byteArrayOf(OP_JMP_LONG, 0, 0, 0, 0)
        val inserted = HbcRelocator.insertAndAdjustJumpsWithMap(
            origCode = origCode,
            insertOff = insertPc,
            insertedBlock = placeholderJmp,
            label = "${mutation.label}:tone",
        )
        val newBody = inserted.code
        val jmpSitePc = inserted.insertedAtPc
        val resumePc = inserted.origToNewPc.getValue(insertPc)

        val baseCache = maxOf(orig.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(newBody)) + 1
        val asm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = newBody.size + 220)
        asm.emitRaw(newBody)

        val trampStartPc = asm.pc
        val lblReadTone = asm.createLabel("flashReadTone")
        val lblBack = asm.createLabel("flashToneBack")

        RNFBConfigGuardRewriter.emitCachedConfigCheck(
            asm = asm,
            doc = doc,
            stringIds = stringIds,
            r0 = s0,
            r1 = s1,
            r2 = s2,
            configKeyId = configKeyId,
            onTrue = lblReadTone,
            onFalse = lblBack,
        )

        asm.bind(lblReadTone)
        asm.loadConstString(s2, toneKeyId)
        asm.getByVal(s0, s1, s2)
        asm.jmpFalse(s0, lblBack)
        asm.typeOf(s2, s0)
        asm.loadConstString(s3, stringWordId)
        asm.jStrictNotEqual(s2, s3, lblBack)
        asm.mov(colorReg, s0)

        asm.bind(lblBack)
        asm.jmpAbsolute(resumePc)

        val finalCode = asm.finish()
        HbcOpcodes.writeU32Le(finalCode, jmpSitePc + 1, (trampStartPc - jmpSitePc).toLong() and 0xffffffffL)

        return HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = orig,
            newCode = finalCode,
            newFrameSize = newFrameSize,
            newHighestReadCacheIndex = maxOf(orig.highestReadCacheIndex, asm.highestReadCacheIndex),
            siteLabel = "${mutation.label}:tone",
            exceptionHandlerMap = inserted.origToNewPc,
            exceptionHandlerEndMap = inserted.origEndToNewPc,
        )
    }

    /**
     * Hooks `showFauxFlash` (`fn#52273`) right before `Brightness.setBrightnessAsync(1)` to skip
     * stock `ExpoBrightness` when `SelfieScreenFlash` is active so `LocketScreenFlash` is the sole
     * authoritative brightness owner (preventing the dual-writer race that could capture `1.0f` as
     * `savedBrightness` and leave the screen stuck at max brightness).
     */
    private fun patchShowFauxFlashBypassExpoBrightness(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.SelfieScreenFlash,
    ): RelocationResult {
        val orig = RNFBConfigGuardRewriter.findUniqueTarget(
            doc = doc,
            stringIds = stringIds,
            functionName = "?anon_0_",
            requiredStrings = listOf("setBrightnessAsync", "set"),
        )
        requireSmallMutableFn(orig, "showFauxFlash generator")
        val origCode = doc.copySlice(orig.codeOffset, orig.codeSize)
        val setBrightnessId = stringIds.getValue("setBrightnessAsync")
        val configKeyId = stringIds.getValue(mutation.configKey)

        var pos = 0
        var lastGetEnvPc = -1
        var insertPc = -1
        var sawSecondResume = false
        var resumeCount = 0
        var lastLoadUndefPc = -1
        var completePc = -1
        while (pos < origCode.size) {
            val op = origCode[pos]
            val len = HbcOpcodes.stepInstruction(origCode, pos, origCode.size)
            if (op == OP_GET_ENVIRONMENT) {
                lastGetEnvPc = pos
            } else if (insertPc < 0 && readGetByIdStringId(origCode, pos) == setBrightnessId && lastGetEnvPc >= 0) {
                insertPc = lastGetEnvPc
            }
            if (op == OP_RESUME_GENERATOR) {
                resumeCount++
                if (resumeCount >= 2) sawSecondResume = true
            } else if (sawSecondResume && op == OP_LOAD_CONST_UNDEFINED) {
                lastLoadUndefPc = pos
            } else if (sawSecondResume && op == OP_COMPLETE_GENERATOR && lastLoadUndefPc >= 0 && completePc < 0) {
                completePc = lastLoadUndefPc
            }
            pos += len
        }
        require(insertPc > 0 && completePc > insertPc) {
            "Could not locate setBrightnessAsync / CompleteGenerator anchors in showFauxFlash fn#${orig.index} (insert=$insertPc, complete=$completePc)."
        }

        val (s0, s1, s2, _, newFrameSize) = allocateFreshScratchRegs(orig, origCode, count = 4, callSlots = CALL2_OUTGOING_SLOTS)

        val placeholderJmp = byteArrayOf(OP_JMP_LONG, 0, 0, 0, 0)
        val inserted = HbcRelocator.insertAndAdjustJumpsWithMap(
            origCode = origCode,
            insertOff = insertPc,
            insertedBlock = placeholderJmp,
            label = "${mutation.label}:skipExpoBrightness",
        )
        val newBody = inserted.code
        val jmpSitePc = inserted.insertedAtPc
        val resumeOrigPc = inserted.origToNewPc.getValue(insertPc)
        val skipCompletePc = inserted.origToNewPc.getValue(completePc)

        val baseCache = maxOf(orig.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(newBody)) + 1
        val asm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = newBody.size + 180)
        asm.emitRaw(newBody)

        val trampStartPc = asm.pc
        val lblSkip = asm.createLabel("skipExpoBrightness")
        val lblOrig = asm.createLabel("runExpoBrightness")

        RNFBConfigGuardRewriter.emitCachedConfigCheck(
            asm = asm,
            doc = doc,
            stringIds = stringIds,
            r0 = s0,
            r1 = s1,
            r2 = s2,
            configKeyId = configKeyId,
            onTrue = lblSkip,
            onFalse = lblOrig,
        )

        asm.bind(lblSkip)
        asm.jmpAbsolute(skipCompletePc)

        asm.bind(lblOrig)
        asm.jmpAbsolute(resumeOrigPc)

        val finalCode = asm.finish()
        HbcOpcodes.writeU32Le(finalCode, jmpSitePc + 1, (trampStartPc - jmpSitePc).toLong() and 0xffffffffL)

        return HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = orig,
            newCode = finalCode,
            newFrameSize = newFrameSize,
            newHighestReadCacheIndex = maxOf(orig.highestReadCacheIndex, asm.highestReadCacheIndex),
            siteLabel = "${mutation.label}:skipExpoBrightness",
            exceptionHandlerMap = inserted.origToNewPc,
            exceptionHandlerEndMap = inserted.origEndToNewPc,
        )
    }

    /**
     * Hooks `Home` capture trigger (`fn#52301`):
     * 1. Emits `locket:flash:1` immediately BEFORE `showFauxFlash()` so native peak brightness
     *    ramps up as early as possible.
     * 2. Replaces stock `setTimeout(capture, 200)` with the configured warm-up settle delay from
     *    `RNFBConfigModule[settleDelayValueKey]` (clamped `200..1000`, default `500 ms`).
     * 3. Scales stock `setTimeout(restoreSystemBrightness, 800)` to `settleDelay + 1200 ms` so
     *    the fallback restore timer never cuts off brightness mid-capture.
     */
    private fun patchFauxFlashStartSignal(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.SelfieScreenFlash,
    ): RelocationResult {
        val orig = RNFBConfigGuardRewriter.findUniqueTarget(
            doc = doc,
            stringIds = stringIds,
            functionName = "?anon_0_",
            requiredStrings = listOf("capture_with_flash", "CAPTURE_BUTTON_SHOULD_RESET", "setTimeout"),
        )
        requireSmallMutableFn(orig, "Home flash-start generator")
        val origCode = doc.copySlice(orig.codeOffset, orig.codeSize)
        val captureWithFlashId = stringIds.getValue("capture_with_flash")
        val configKeyId = stringIds.getValue(mutation.configKey)
        val settleKeyId = stringIds.getValue(mutation.settleDelayValueKey)
        val numberWordId = stringIds.getValue("number")

        var pos = 0
        var sawStr = false
        var flashOnInsertPc = -1
        var sawShowCall = false
        var captureDelayInsertPc = -1
        var captureDelayReg = -1
        var restoreDelayInsertPc = -1
        var restoreDelayReg = -1
        while (pos < origCode.size) {
            val op = origCode[pos]
            val len = HbcOpcodes.stepInstruction(origCode, pos, origCode.size)
            if (readLoadConstStringId(origCode, pos) == captureWithFlashId) {
                sawStr = true
            } else if (sawStr && flashOnInsertPc < 0 && op == OP_CALL2) {
                // Immediately after startTrace('capture_with_flash'), BEFORE showFauxFlash().
                flashOnInsertPc = pos + len
            } else if (flashOnInsertPc > 0 && !sawShowCall && op == OP_CALL1) {
                sawShowCall = true
            } else if (sawShowCall && captureDelayInsertPc < 0 &&
                (op == OP_LOAD_CONST_UINT8 || op == OP_LOAD_CONST_INT)
            ) {
                val valNum = if (op == OP_LOAD_CONST_UINT8) origCode[pos + 2].toInt() and 0xff else HbcOpcodes.readI32Le(origCode, pos + 2)
                if (valNum == 200) {
                    captureDelayReg = origCode[pos + 1].toInt() and 0xff
                    captureDelayInsertPc = pos + len
                }
            } else if (captureDelayInsertPc > 0 && restoreDelayInsertPc < 0 &&
                (op == OP_LOAD_CONST_INT || op == OP_LOAD_CONST_UINT8)
            ) {
                val valNum = if (op == OP_LOAD_CONST_UINT8) origCode[pos + 2].toInt() and 0xff else HbcOpcodes.readI32Le(origCode, pos + 2)
                if (valNum == 800) {
                    restoreDelayReg = origCode[pos + 1].toInt() and 0xff
                    restoreDelayInsertPc = pos + len
                    break
                }
            }
            pos += len
        }
        require(flashOnInsertPc > 0 && captureDelayInsertPc > flashOnInsertPc && restoreDelayInsertPc > captureDelayInsertPc) {
            "Could not locate capture_with_flash / 200ms / 800ms timer anchors in fn#${orig.index} " +
                "(on=$flashOnInsertPc, cap=$captureDelayInsertPc, rst=$restoreDelayInsertPc)."
        }

        val maxExisting = maxReferencedReg(origCode, orig.frameSize)
        val s0 = maxExisting + 1
        val s1 = maxExisting + 2
        val s2 = maxExisting + 3
        val s3 = maxExisting + 4
        val sDelay = maxExisting + 5
        val outgoingSlots = maxOf(CALL3_OUTGOING_SLOTS, HbcOpcodes.maxFixedCallOutgoingSlots(origCode))
        val newFrameSize = maxOf(orig.frameSize, sDelay + 1 + outgoingSlots)
        require(newFrameSize <= MAX_SMALL_FRAME_SIZE) {
            "Expanded frameSize=$newFrameSize for fn#${orig.index} exceeds SmallFuncHeader limit ($MAX_SMALL_FRAME_SIZE)."
        }

        val placeholderJmp = byteArrayOf(OP_JMP_LONG, 0, 0, 0, 0)
        val multi = HbcRelocator.insertMultipleAndAdjustJumps(
            origCode = origCode,
            insertions = listOf(
                InsertionSite(flashOnInsertPc, placeholderJmp),
                InsertionSite(captureDelayInsertPc, placeholderJmp),
                InsertionSite(restoreDelayInsertPc, placeholderJmp),
            ),
            label = "${mutation.label}:flashOn",
        )

        val newBody = multi.code
        val jmp1Pc = multi.insertedAtPc.getValue(flashOnInsertPc)
        val resume1Pc = multi.origToNewPc.getValue(flashOnInsertPc)
        val jmp2Pc = multi.insertedAtPc.getValue(captureDelayInsertPc)
        val resume2Pc = multi.origToNewPc.getValue(captureDelayInsertPc)
        val jmp3Pc = multi.insertedAtPc.getValue(restoreDelayInsertPc)
        val resume3Pc = multi.origToNewPc.getValue(restoreDelayInsertPc)

        val baseCache = maxOf(orig.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(newBody)) + 1
        val asm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = newBody.size + 420)
        asm.emitRaw(newBody)

        // Trampoline 1: emit locket:flash:1 BEFORE showFauxFlash().
        val tramp1Pc = asm.pc
        emitVolumeBridgeSignal(
            asm = asm,
            stringIds = stringIds,
            rMod = s0,
            rTmp0 = s1,
            rTmp1 = s2,
            rTmp2 = s3,
            parts = listOf("locket", ":", "flash", ":", "1"),
        )
        asm.jmpAbsolute(resume1Pc)

        // Trampoline 2: override 200ms pre-capture delay with RNFBConfigModule["brightness"] (default 500ms, clamped 200..1000).
        val tramp2Pc = asm.pc
        val lblOverrideDelay = asm.createLabel("sfOverrideDelay")
        val lblDefaultDelay = asm.createLabel("sfDefaultDelay")
        val lblClampMin = asm.createLabel("sfClampMin")
        val lblClampMax = asm.createLabel("sfClampMax")
        val lblApplyDelay = asm.createLabel("sfApplyDelay")
        val lblStockDelay = asm.createLabel("sfStockDelay")
        val lblDone2 = asm.createLabel("sfDelayDone")

        RNFBConfigGuardRewriter.emitCachedConfigCheck(
            asm = asm,
            doc = doc,
            stringIds = stringIds,
            r0 = s0,
            r1 = s1,
            r2 = s2,
            configKeyId = configKeyId,
            onTrue = lblOverrideDelay,
            onFalse = lblStockDelay,
        )

        asm.bind(lblOverrideDelay)
        asm.loadConstString(s2, settleKeyId)
        asm.getByVal(s0, s1, s2)
        asm.typeOf(s2, s0)
        asm.loadConstString(s3, numberWordId)
        asm.jStrictNotEqual(s2, s3, lblDefaultDelay)
        asm.loadConstInt(s2, 200)
        asm.jLess(s0, s2, lblClampMin)
        asm.loadConstInt(s2, 1000)
        asm.jGreater(s0, s2, lblClampMax)
        asm.jmp(lblApplyDelay)

        asm.bind(lblDefaultDelay)
        asm.loadConstInt(s0, 500)
        asm.jmp(lblApplyDelay)

        asm.bind(lblClampMin)
        asm.loadConstInt(s0, 200)
        asm.jmp(lblApplyDelay)

        asm.bind(lblClampMax)
        asm.loadConstInt(s0, 1000)

        asm.bind(lblApplyDelay)
        asm.mov(captureDelayReg, s0)
        asm.mov(sDelay, s0)
        asm.jmp(lblDone2)

        asm.bind(lblStockDelay)
        asm.mov(sDelay, captureDelayReg)

        asm.bind(lblDone2)
        asm.jmpAbsolute(resume2Pc)

        // Trampoline 3: scale 800ms restore fallback timer to sDelay + 1200ms when active.
        val tramp3Pc = asm.pc
        val lblOverrideRestore = asm.createLabel("sfOverrideRestore")
        val lblDone3 = asm.createLabel("sfRestoreDone")

        RNFBConfigGuardRewriter.emitCachedConfigCheck(
            asm = asm,
            doc = doc,
            stringIds = stringIds,
            r0 = s0,
            r1 = s1,
            r2 = s2,
            configKeyId = configKeyId,
            onTrue = lblOverrideRestore,
            onFalse = lblDone3,
        )

        asm.bind(lblOverrideRestore)
        asm.loadConstInt(s0, 1200)
        asm.add(restoreDelayReg, sDelay, s0)

        asm.bind(lblDone3)
        asm.jmpAbsolute(resume3Pc)

        val finalCode = asm.finish()
        HbcOpcodes.writeU32Le(finalCode, jmp1Pc + 1, (tramp1Pc - jmp1Pc).toLong() and 0xffffffffL)
        HbcOpcodes.writeU32Le(finalCode, jmp2Pc + 1, (tramp2Pc - jmp2Pc).toLong() and 0xffffffffL)
        HbcOpcodes.writeU32Le(finalCode, jmp3Pc + 1, (tramp3Pc - jmp3Pc).toLong() and 0xffffffffL)

        return HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = orig,
            newCode = finalCode,
            newFrameSize = newFrameSize,
            newHighestReadCacheIndex = maxOf(orig.highestReadCacheIndex, asm.highestReadCacheIndex),
            siteLabel = "${mutation.label}:flashOn",
            exceptionHandlerMap = multi.origToNewPc,
            exceptionHandlerEndMap = multi.origEndToNewPc,
        )
    }

    /**
     * Hooks `Home` flash-capture completion (`fn#52304`):
     * 1. Tightens stock `withDelay(500, withTiming(0, { duration: 650 }))` to `80 ms` hold + `250 ms`
     *    fade when `SelfieScreenFlash` is active so the white overlay clears promptly after capture.
     * 2. Emits `locket:flash:0` on BOTH normal completion and generator error/reject exit so peak
     *    brightness always restores immediately.
     */
    private fun patchFauxFlashEndSignal(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.SelfieScreenFlash,
    ): RelocationResult {
        val orig = RNFBConfigGuardRewriter.findUniqueTarget(
            doc = doc,
            stringIds = stringIds,
            functionName = "?anon_0_",
            requiredStrings = listOf("capture_with_flash", "withDelay", "withTiming", "capture-preview"),
        )
        requireSmallMutableFn(orig, "Home flash-end generator")
        val origCode = doc.copySlice(orig.codeOffset, orig.codeSize)
        val valueId = stringIds.getValue("value")
        val durationId = stringIds.getValue("duration")
        val configKeyId = stringIds.getValue(mutation.configKey)

        var pos = 0
        var resumeCount = 0
        var errorExitPc = -1
        var lastLoadIntPc = -1
        var lastLoadIntEndPc = -1
        var lastLoadIntReg = -1
        var lastLoadIntVal = -1
        var durationInsertPc = -1
        var durationReg = -1
        var delayInsertPc = -1
        var delayReg = -1
        var normalOffInsertPc = -1

        while (pos < origCode.size) {
            val op = origCode[pos]
            val len = HbcOpcodes.stepInstruction(origCode, pos, origCode.size)
            if (op == OP_RESUME_GENERATOR) {
                resumeCount++
            } else if (resumeCount == 2 && errorExitPc < 0) {
                val jmp = HbcDecoder.decodeJump(origCode, pos, origCode.size)
                if (jmp != null && origCode[jmp.targetRelPc] == OP_COMPLETE_GENERATOR) {
                    errorExitPc = jmp.targetRelPc
                }
            }
            if (op == OP_LOAD_CONST_INT) {
                lastLoadIntPc = pos
                lastLoadIntEndPc = pos + len
                lastLoadIntReg = origCode[pos + 1].toInt() and 0xff
                lastLoadIntVal = HbcOpcodes.readI32Le(origCode, pos + 2)
                if (durationInsertPc > 0 && delayInsertPc < 0 && lastLoadIntVal == 500) {
                    delayInsertPc = pos + len
                    delayReg = lastLoadIntReg
                }
            } else if (durationInsertPc < 0 && readPutNewOwnByIdStringId(origCode, pos) == durationId && lastLoadIntPc >= 0) {
                durationInsertPc = lastLoadIntEndPc
                durationReg = lastLoadIntReg
            } else if (normalOffInsertPc < 0 && readPutByIdStringId(origCode, pos) == valueId) {
                normalOffInsertPc = pos + len
            }
            pos += len
        }
        require(
            durationInsertPc > 0 && delayInsertPc > durationInsertPc &&
                normalOffInsertPc > delayInsertPc && errorExitPc > normalOffInsertPc,
        ) {
            "Could not locate fade/error anchors in fn#${orig.index} " +
                "(dur=$durationInsertPc, dly=$delayInsertPc, off=$normalOffInsertPc, err=$errorExitPc)."
        }

        val (s0, s1, s2, s3, newFrameSize) = allocateFreshScratchRegs(orig, origCode, count = 4, callSlots = CALL2_OUTGOING_SLOTS)

        val placeholderJmp = byteArrayOf(OP_JMP_LONG, 0, 0, 0, 0)
        val multi = HbcRelocator.insertMultipleAndAdjustJumps(
            origCode = origCode,
            insertions = listOf(
                InsertionSite(durationInsertPc, placeholderJmp),
                InsertionSite(delayInsertPc, placeholderJmp),
                InsertionSite(normalOffInsertPc, placeholderJmp),
                InsertionSite(errorExitPc, placeholderJmp, redirectTargetsAtInsertOff = true),
            ),
            label = "${mutation.label}:flashOff",
        )

        val newBody = multi.code
        val jmpDurPc = multi.insertedAtPc.getValue(durationInsertPc)
        val resumeDurPc = multi.origToNewPc.getValue(durationInsertPc)
        val jmpDelayPc = multi.insertedAtPc.getValue(delayInsertPc)
        val resumeDelayPc = multi.origToNewPc.getValue(delayInsertPc)
        val jmpOffPc = multi.insertedAtPc.getValue(normalOffInsertPc)
        val resumeOffPc = multi.origToNewPc.getValue(normalOffInsertPc)
        val jmpErrPc = multi.insertedAtPc.getValue(errorExitPc)
        val resumeErrPc = multi.origToNewPc.getValue(errorExitPc)

        val baseCache = maxOf(orig.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(newBody)) + 1
        val asm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = newBody.size + 420)
        asm.emitRaw(newBody)

        // Trampoline 1: withTiming duration 650ms -> 250ms when active.
        val trampDurPc = asm.pc
        val lblSetDur = asm.createLabel("sfSetFadeDur")
        val lblBackDur = asm.createLabel("sfBackFadeDur")
        RNFBConfigGuardRewriter.emitCachedConfigCheck(
            asm = asm, doc = doc, stringIds = stringIds,
            r0 = s0, r1 = s1, r2 = s2,
            configKeyId = configKeyId, onTrue = lblSetDur, onFalse = lblBackDur,
        )
        asm.bind(lblSetDur)
        asm.loadConstInt(durationReg, 250)
        asm.bind(lblBackDur)
        asm.jmpAbsolute(resumeDurPc)

        // Trampoline 2: withDelay hold 500ms -> 80ms when active.
        val trampDelayPc = asm.pc
        val lblSetDelay = asm.createLabel("sfSetFadeDelay")
        val lblBackDelay = asm.createLabel("sfBackFadeDelay")
        RNFBConfigGuardRewriter.emitCachedConfigCheck(
            asm = asm, doc = doc, stringIds = stringIds,
            r0 = s0, r1 = s1, r2 = s2,
            configKeyId = configKeyId, onTrue = lblSetDelay, onFalse = lblBackDelay,
        )
        asm.bind(lblSetDelay)
        asm.loadConstInt(delayReg, 80)
        asm.bind(lblBackDelay)
        asm.jmpAbsolute(resumeDelayPc)

        // Trampoline 3: emit locket:flash:0 on normal completion.
        val trampOffPc = asm.pc
        emitVolumeBridgeSignal(
            asm = asm, stringIds = stringIds,
            rMod = s0, rTmp0 = s1, rTmp1 = s2, rTmp2 = s3,
            parts = listOf("locket", ":", "flash", ":", "0"),
        )
        asm.jmpAbsolute(resumeOffPc)

        // Trampoline 4: emit locket:flash:0 on error/reject exit before CompleteGenerator; Ret r1.
        val trampErrPc = asm.pc
        emitVolumeBridgeSignal(
            asm = asm, stringIds = stringIds,
            rMod = s0, rTmp0 = s1, rTmp1 = s2, rTmp2 = s3,
            parts = listOf("locket", ":", "flash", ":", "0"),
        )
        asm.jmpAbsolute(resumeErrPc)

        val finalCode = asm.finish()
        HbcOpcodes.writeU32Le(finalCode, jmpDurPc + 1, (trampDurPc - jmpDurPc).toLong() and 0xffffffffL)
        HbcOpcodes.writeU32Le(finalCode, jmpDelayPc + 1, (trampDelayPc - jmpDelayPc).toLong() and 0xffffffffL)
        HbcOpcodes.writeU32Le(finalCode, jmpOffPc + 1, (trampOffPc - jmpOffPc).toLong() and 0xffffffffL)
        HbcOpcodes.writeU32Le(finalCode, jmpErrPc + 1, (trampErrPc - jmpErrPc).toLong() and 0xffffffffL)

        return HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = orig,
            newCode = finalCode,
            newFrameSize = newFrameSize,
            newHighestReadCacheIndex = maxOf(orig.highestReadCacheIndex, asm.highestReadCacheIndex),
            siteLabel = "${mutation.label}:flashOff",
            exceptionHandlerMap = multi.origToNewPc,
            exceptionHandlerEndMap = multi.origEndToNewPc,
        )
    }

    /**
     * Locates `Home`'s `Less rDst, rMinZoom, rNeutralZoom` comparison and appends a trampoline that
     * forces `rDst = true` when `RNFBConfigModule[configKey]` is enabled, while strictly keeping
     * `Home`'s `frameSize` unchanged (`<= 127`).
     */
    fun applyAlwaysShowZoomButton(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.AlwaysShowZoomButton,
    ): RelocationResult {
        val targetRef = RNFBConfigGuardRewriter.findUniqueTarget(
            doc = doc,
            stringIds = stringIds,
            functionName = "Home",
            requiredStrings = listOf("CameraZoomOverlay", "minZoom", "neutralZoom"),
        )
        val orig = doc.readFunctionMeta(targetRef.index)
        requireSmallMutableFn(orig, "Home")
        val origCode = doc.copySlice(orig.codeOffset, orig.codeSize)
        val excHandlers = HbcRelocator.readExceptionHandlers(doc, orig)
        val minZoomId = stringIds.getValue("minZoom")
        val neutralZoomId = stringIds.getValue("neutralZoom")
        val configKeyId = stringIds.getValue(mutation.configKey)

        // 1. Dynamically locate `rMinZoom` and `rNeutralZoom` defined via `GetById*` in `Home`.
        val minZoomRegs = LinkedHashSet<Int>()
        val neutralZoomRegs = LinkedHashSet<Int>()
        var pos = 0
        while (pos < origCode.size) {
            val g = HbcDecoder.decodeGetById(origCode, pos)
            if (g != null) {
                if (g.stringId == minZoomId) minZoomRegs.add(g.dstReg)
                if (g.stringId == neutralZoomId) neutralZoomRegs.add(g.dstReg)
            }
            pos += HbcOpcodes.stepInstruction(origCode, pos, origCode.size)
        }
        require(minZoomRegs.isNotEmpty() && neutralZoomRegs.isNotEmpty()) {
            "Could not locate minZoom ($minZoomRegs) / neutralZoom ($neutralZoomRegs) registers in Home fn#${orig.index}."
        }

        // 2. Find the unique `OP_LESS rDst, rMinZoom, rNeutralZoom` (4 bytes).
        var lessPc = -1
        var rDst = -1
        var matchCount = 0
        pos = 0
        while (pos < origCode.size) {
            val step = HbcOpcodes.stepInstruction(origCode, pos, origCode.size)
            if (origCode[pos] == OP_LESS && step == 4) {
                val dst = origCode[pos + 1].toInt() and 0xff
                val lhs = origCode[pos + 2].toInt() and 0xff
                val rhs = origCode[pos + 3].toInt() and 0xff
                if (lhs in minZoomRegs && rhs in neutralZoomRegs) {
                    matchCount++
                    lessPc = pos
                    rDst = dst
                }
            }
            pos += step
        }
        require(matchCount == 1 && lessPc >= 0 && rDst >= 0) {
            "Expected 1 Less(minZoom, neutralZoom) in Home fn#${orig.index}, found $matchCount."
        }

        val afterLessPc = lessPc + 4
        // 3. Allocate 3 dead local scratch registers WITHOUT expanding Home's frameSize (already 125/127!).
        val maxOutgoing = HbcOpcodes.maxFixedCallOutgoingSlots(origCode).coerceAtLeast(CALL2_OUTGOING_SLOTS)
        val maxLocalRegs = orig.frameSize - maxOutgoing
        require(maxLocalRegs >= 4) {
            "Home fn#${orig.index} has insufficient local registers ($maxLocalRegs) for AlwaysShowZoomButton."
        }
        val scratch = HbcDecoder.findUnusedRegistersInRange(
            code = origCode,
            hasExceptionHandlers = excHandlers.isNotEmpty(),
            fromRelPc = afterLessPc,
            maxLocalRegs = maxLocalRegs,
            count = 3,
            excluded = setOf(rDst),
            frameSize = orig.frameSize,
        )
        val (s0, s1, s2) = scratch

        val jumpStub = byteArrayOf(OP_JMP_LONG, 0, 0, 0, 0)
        val insertion = HbcRelocator.insertAndAdjustJumpsWithMap(
            origCode = origCode,
            insertOff = afterLessPc,
            insertedBlock = jumpStub,
            label = "${mutation.label}:Home",
            redirectTargetsAtInsertOff = true,
        )
        val body = insertion.code
        val stubOff = insertion.insertedAtPc
        val trampOff = body.size
        HbcOpcodes.writeU32Le(body, stubOff + 1, (trampOff - stubOff).toLong() and 0xffffffffL)
        val resumePc = insertion.origToNewPc.getValue(afterLessPc)

        val baseCache = maxOf(orig.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(body)) + 1
        val asm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = body.size + 180)
        asm.emitRaw(body)

        val lblForceTrue = asm.createLabel("zoomBtnForceTrue")
        val lblResume = asm.createLabel("zoomBtnResume")

        // Fast skip if device already has ultrawide (`minZoom < neutralZoom` is true).
        asm.jmpTrue(rDst, lblResume)

        RNFBConfigGuardRewriter.emitCachedConfigCheck(
            asm = asm,
            doc = doc,
            stringIds = stringIds,
            r0 = s0,
            r1 = s1,
            r2 = s2,
            configKeyId = configKeyId,
            onTrue = lblForceTrue,
            onFalse = lblResume,
        )

        asm.bind(lblForceTrue)
        asm.loadConstOp(OP_LOAD_CONST_TRUE, rDst)

        asm.bind(lblResume)
        asm.jmpAbsolute(resumePc)

        return HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = orig,
            newCode = asm.finish(),
            newFrameSize = orig.frameSize,
            newHighestReadCacheIndex = maxOf(orig.highestReadCacheIndex, asm.highestReadCacheIndex),
            siteLabel = "${mutation.label}:Home",
            exceptionHandlerMap = insertion.origToNewPc,
            exceptionHandlerEndMap = insertion.origEndToNewPc,
        )
    }
}
