/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/shared/hermes/AlwaysOnTorchRewriter.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Always-on flash (hold icon) HBC v96 rewriter

package app.zaxor.patches.locket.shared.hermes

import app.zaxor.patches.locket.shared.hermes.HbcDocument.Companion.FLAG_HAS_DEBUG_INFO
import app.zaxor.patches.locket.shared.hermes.HbcDocument.Companion.MAX_SMALL_FRAME_SIZE
import app.zaxor.patches.locket.shared.hermes.HbcOpcodes.CALL2_OUTGOING_SLOTS
import app.zaxor.patches.locket.shared.hermes.HbcOpcodes.CALL_HEADER_SLOTS
import app.zaxor.patches.locket.shared.hermes.HbcOpcodes.OP_CALL2
import app.zaxor.patches.locket.shared.hermes.HbcOpcodes.OP_CALL3
import app.zaxor.patches.locket.shared.hermes.HbcOpcodes.OP_GET_BY_VAL
import app.zaxor.patches.locket.shared.hermes.HbcOpcodes.OP_GET_ENVIRONMENT
import app.zaxor.patches.locket.shared.hermes.HbcOpcodes.OP_JMP
import app.zaxor.patches.locket.shared.hermes.HbcOpcodes.OP_JMP_LONG
import app.zaxor.patches.locket.shared.hermes.HbcOpcodes.OP_JSTRICT_NOT_EQUAL
import app.zaxor.patches.locket.shared.hermes.HbcOpcodes.OP_JSTRICT_NOT_EQUAL_LONG
import app.zaxor.patches.locket.shared.hermes.HbcOpcodes.OP_LOAD_CONST_FALSE
import app.zaxor.patches.locket.shared.hermes.HbcOpcodes.OP_LOAD_CONST_STRING
import app.zaxor.patches.locket.shared.hermes.HbcOpcodes.OP_LOAD_CONST_STRING_LONG_INDEX
import app.zaxor.patches.locket.shared.hermes.HbcOpcodes.OP_LOAD_CONST_TRUE
import app.zaxor.patches.locket.shared.hermes.HbcOpcodes.OP_LOAD_CONST_UINT8
import app.zaxor.patches.locket.shared.hermes.HbcOpcodes.OP_LOAD_CONST_UNDEFINED
import app.zaxor.patches.locket.shared.hermes.HbcOpcodes.OP_LOAD_PARAM
import app.zaxor.patches.locket.shared.hermes.HbcOpcodes.OP_MOV
import app.zaxor.patches.locket.shared.hermes.HbcOpcodes.OP_NEW_OBJECT
import app.zaxor.patches.locket.shared.hermes.HbcOpcodes.OP_PUT_BY_VAL
import app.zaxor.patches.locket.shared.hermes.HbcOpcodes.OP_RET
import app.zaxor.patches.locket.shared.hermes.HbcOpcodes.OP_STORE_TO_ENVIRONMENT
import app.zaxor.patches.locket.shared.hermes.HbcOpcodes.OP_STORE_TO_ENVIRONMENT_L

/**
 * Implements the **Always-on flash (hold icon)** Hermes HBC v96 rewriter with 100% dynamic target
 * and slot discovery across 7 cohesive sites (10 relocated functions):
 *
 * 1. **`Home`** (`fn#52236`): extracts live registers, env slots, and child closures; enables
 *    `torchMode = "on"` whenever `flashMode === "torch"`, `device?.hasTorch` is true, and
 *    `captureStage` is not `POSTCAPTURE` / `SENDING` / `MEDIA_LOADING`.
 * 2. **`onToggleFlash` + flash state reducer** (`fn#52270` + `fn#52271`): handles long-press
 *    `"torch"` sentinel (no-op on front camera; toggles `"torch"` <-> `"off"` on back camera via
 *    `globalThis["torch"] = 1`), reset-only sentinel (`mode === 2`), and 1-tap off on short tap.
 * 3. **Camera flip cleanup** (`fn#52268`): resets `"torch"` -> `"off"` (`mode === 2`) right after
 *    `setCameraPosition` so flipping Back -> Front never leaves a ghost torch state.
 * 4. **Optional auto-off after capture** (`fn#52263`, `captureStage` `useEffect`): when both
 *    `configKey` and `autoOffValueKey` are enabled and `captureStage === HomeCaptureStage.POSTCAPTURE`,
 *    resets `"torch"` -> `"off"` (`mode === 2`).
 * 5. **`HomeCameraView`** (`fn#53661`): saves `isPreviewRunning` (`useState(false)` updated by
 *    `onPreviewStarted`/`onPreviewStopped`) into a fresh register and gates `props.torchMode` to
 *    `"off"` whenever `!(isActive && isPreviewRunning)` for deterministic CameraX re-arming.
 * 6. **Primary flash button** (`CameraOverlayButton` `fn#53066` + `CameraOverlayFlashButton`
 *    `fn#53055`): forwards `onLongPress` + `delayLongPress` through `CameraOverlayButton`'s React
 *    Compiler memo cache (`c(10) -> c(12)`) and renders solid yellow pill + black bolt + long-press
 *    binding in `CameraOverlayFlashButton`.
 * 7. **Fallback flash button** (`IconButton` `fn#30296` + `fn#54341`): forwards `onLongPress`,
 *    `delayLongPress`, and `withHapticFeedback` through `IconButton`'s memo cache (`c(7) -> c(10)`)
 *    and renders active torch pill + long-press binding when `isCameraRollEnabled === false`.
 */
internal object AlwaysOnTorchRewriter {

    private const val CALL3_OUTGOING_SLOTS = CALL_HEADER_SLOTS + 3 // 9 slots
    private const val DEFAULT_HOLD_DELAY_MS = 350
    private const val FALLBACK_PILL_BORDER_RADIUS = 24

    fun applyAlwaysOnTorch(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.AlwaysOnTorch,
    ): RelocationResult {
        val sites = ArrayList<AppliedSite>(10)

        // Site 1: Extract all dynamic Home registers/slots/child closures, then patch Home torchMode.
        val homeCtx = extractHomeTorchContext(doc, stringIds)
        sites.addAll(patchHomeTorchMode(doc, stringIds, homeCtx, mutation).sites)

        // Site 2: Patch onToggleFlash & flash state reducer.
        sites.addAll(patchOnToggleFlash(doc, stringIds, homeCtx, mutation).sites)
        sites.addAll(patchFlashReducer(doc, stringIds, homeCtx, mutation).sites)

        // Site 3: Patch camera flip timeout callback to clear torch on flip.
        sites.addAll(patchCameraFlipCleanup(doc, stringIds, homeCtx, mutation).sites)

        // Site 4: Patch captureStage useEffect for optional auto-off after capture.
        sites.addAll(patchCaptureStageAutoOff(doc, stringIds, homeCtx, mutation).sites)

        // Site 5: Patch HomeCameraView to gate torchMode on (isActive && isPreviewRunning).
        sites.addAll(patchHomeCameraView(doc, stringIds, mutation).sites)

        // Site 6: Patch primary flash button (CameraOverlayButton + CameraOverlayFlashButton).
        sites.addAll(
            patchMemoizedPropForwarder(
                doc = doc,
                stringIds = stringIds,
                orig = RNFBConfigGuardRewriter.findUniqueTarget(
                    doc = doc,
                    stringIds = stringIds,
                    functionName = "CameraOverlayButton",
                    requiredStrings = listOf("HapticPressable", "withHapticFeedback", "isDisabled", "animatedStyle"),
                ),
                forwardedPropNames = listOf("onLongPress", "delayLongPress"),
                requireHapticPressableId = true,
                siteLabel = "${mutation.label}:CameraOverlayButton",
            ).sites,
        )
        sites.addAll(patchCameraOverlayFlashButton(doc, stringIds, mutation).sites)

        // Site 7: Patch fallback flash button (IconButton + isCameraRollEnabled===false renderer).
        sites.addAll(
            patchMemoizedPropForwarder(
                doc = doc,
                stringIds = stringIds,
                orig = RNFBConfigGuardRewriter.findUniqueTarget(
                    doc = doc,
                    stringIds = stringIds,
                    functionName = "",
                    requiredStrings = listOf("onPress", "onPressIn", "hitSlop", "disabled", "children", "jsx", "c"),
                ),
                forwardedPropNames = listOf("onLongPress", "delayLongPress", "withHapticFeedback"),
                requireHapticPressableId = false,
                siteLabel = "${mutation.label}:IconButton",
            ).sites,
        )
        sites.addAll(patchFallbackFlashButton(doc, stringIds, mutation).sites)

        return RelocationResult(sites)
    }

    // =========================================================================
    // SITE 1: Home (fn#52236) — Dynamic Slot Extraction & torchMode Override
    // =========================================================================

    private data class HomeTorchContext(
        val homeFn: FunctionMeta,
        val homeEnvReg: Int,
        val homeModuleEnvReg: Int,
        val flashModeReg: Int,
        val flashModeEnvSlot: Int,
        val setFlashModeEnvSlot: Int,
        val cameraPositionEnvSlot: Int,
        val setCameraPositionEnvSlot: Int,
        val deviceReg: Int,
        val captureStageReg: Int,
        val torchModeReg: Int,
        val homeCaptureStageModSlot: Int,
        val torchJoinPc: Int,
        val onToggleFlashFn: FunctionMeta,
        val flashReducerFn: FunctionMeta,
        val cameraFlipTimeoutFn: FunctionMeta,
        val cameraFlipHomeEnvLevel: Int,
        val captureStageEffectFn: FunctionMeta,
        val captureStageEnvSlot: Int,
    )

    private fun extractHomeTorchContext(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
    ): HomeTorchContext {
        val homeFn = RNFBConfigGuardRewriter.findUniqueTarget(
            doc = doc,
            stringIds = stringIds,
            functionName = "Home",
            requiredStrings = listOf("useCameraDevice", "HomeCaptureStage", "VIDEO_RECORDING", "torchMode"),
        )
        require(!homeFn.overflowed && (homeFn.flags and FLAG_HAS_DEBUG_INFO) == 0) {
            "Home fn#${homeFn.index} uses unsupported header/debug flags."
        }
        val code = doc.copySlice(homeFn.codeOffset, homeFn.codeSize)
        val insnPcs = collectInsnPcs(code)

        val useStateId = stringIds.getValue("useState")
        val offId = stringIds.getValue("off")
        val onId = stringIds.getValue("on")
        val backId = stringIds.getValue("back")
        val frontId = stringIds.getValue("front")
        val useCameraDeviceId = stringIds.getValue("useCameraDevice")
        val homeCaptureStageId = stringIds.getValue("HomeCaptureStage")
        val videoRecordingId = stringIds.getValue("VIDEO_RECORDING")
        val torchModeId = stringIds.getValue("torchMode")
        val precaptureId = stringIds.getValue("PRECAPTURE")
        val runOnUiId = stringIds.getValue("runOnUI")

        // 1a. Locate unique useState("off") -> flashModeReg, homeEnvReg, flashModeEnvSlot, setFlashModeEnvSlot.
        var flashUseStateIdx = -1
        for (i in 0 until insnPcs.size - 2) {
            val p0 = insnPcs[i]
            val p1 = insnPcs[i + 1]
            val p2 = insnPcs[i + 2]
            if (code[p2] != OP_CALL2 || p2 + 5 > code.size) continue
            val cCallee = code[p2 + 2].toInt() and 0xff
            val cArg = code[p2 + 4].toInt() and 0xff
            val g0 = HbcDecoder.decodeGetById(code, p0)
            val g1 = HbcDecoder.decodeGetById(code, p1)
            val isUseState0 = g0 != null && g0.dstReg == cCallee && g0.stringId == useStateId
            val isUseState1 = g1 != null && g1.dstReg == cCallee && g1.stringId == useStateId
            val isOff0 = readLoadConstStringId(code, p0) == offId && (code[p0 + 1].toInt() and 0xff) == cArg
            val isOff1 = readLoadConstStringId(code, p1) == offId && (code[p1 + 1].toInt() and 0xff) == cArg
            if ((isUseState0 && isOff1) || (isOff0 && isUseState1)) {
                require(flashUseStateIdx < 0) { "Ambiguous useState('off') in Home fn#${homeFn.index}." }
                flashUseStateIdx = i + 2
            }
        }
        require(flashUseStateIdx >= 0) { "Could not locate useState('off') in Home fn#${homeFn.index}." }

        var homeEnvReg = -1
        var flashModeReg = -1
        var flashModeEnvSlot = -1
        var setFlashModeEnvSlot = -1
        for (j in flashUseStateIdx + 1 until minOf(insnPcs.size, flashUseStateIdx + 16)) {
            val pc = insnPcs[j]
            val store = decodeStoreEnv(code, pc) ?: continue
            if (flashModeEnvSlot < 0) {
                homeEnvReg = store.envReg
                flashModeEnvSlot = store.slot
                flashModeReg = store.valReg
            } else if (store.envReg == homeEnvReg) {
                setFlashModeEnvSlot = store.slot
                break
            }
        }
        require(homeEnvReg >= 0 && flashModeReg >= 0 && flashModeEnvSlot >= 0 && setFlashModeEnvSlot >= 0) {
            "Could not extract flashMode/setFlashMode env slots in Home fn#${homeFn.index}."
        }

        // 1b. Locate useCameraDevice(cameraPosition) -> deviceReg, cameraPositionReg (works both before and after GuardInitialCameraFacing!).
        var deviceReg = -1
        var cameraPositionReg = -1
        for (i in 0 until insnPcs.size - 1) {
            val g = HbcDecoder.decodeGetById(code, insnPcs[i]) ?: continue
            if (g.stringId != useCameraDeviceId) continue
            val pNext = insnPcs[i + 1]
            if (code[pNext] == OP_CALL2 && pNext + 5 <= code.size && (code[pNext + 2].toInt() and 0xff) == g.dstReg) {
                require(deviceReg < 0) { "Ambiguous useCameraDevice call in Home fn#${homeFn.index}." }
                deviceReg = code[pNext + 1].toInt() and 0xff
                cameraPositionReg = code[pNext + 4].toInt() and 0xff
            }
        }
        require(deviceReg >= 0 && cameraPositionReg >= 0) {
            "Could not locate useCameraDevice(cameraPosition) in Home fn#${homeFn.index}."
        }

        // Locate StoreToEnvironment(homeEnvReg, slot, cameraPositionReg) and the immediately following setCameraPosition store.
        var cameraPositionEnvSlot = -1
        var setCameraPositionEnvSlot = -1
        for (i in insnPcs.indices) {
            val store = decodeStoreEnv(code, insnPcs[i]) ?: continue
            if (store.envReg == homeEnvReg && store.valReg == cameraPositionReg) {
                cameraPositionEnvSlot = store.slot
                for (j in i + 1 until minOf(insnPcs.size, i + 6)) {
                    val nextStore = decodeStoreEnv(code, insnPcs[j]) ?: continue
                    if (nextStore.envReg == homeEnvReg) {
                        setCameraPositionEnvSlot = nextStore.slot
                        break
                    }
                }
                break
            }
        }
        require(cameraPositionEnvSlot >= 0 && setCameraPositionEnvSlot >= 0) {
            "Could not resolve cameraPosition/setCameraPosition env slots in Home fn#${homeFn.index}."
        }

        // 1c. Locate torchMode computation tail:
        // LoadFromEnvironment(tmp, modEnv, modSlot) -> GetById(tmp, tmp, 'HomeCaptureStage')
        // -> GetById(tmp, tmp, 'VIDEO_RECORDING') -> Mov(torchReg, _)
        // -> JStrictNotEqual(joinPc, captureStageReg, tmp) -> Mov(torchReg, _)
        var homeModuleEnvReg = -1
        var homeCaptureStageModSlot = -1
        var torchModeReg = -1
        var captureStageReg = -1
        var torchJoinPc = -1
        for (i in 0 until insnPcs.size - 5) {
            val load = HbcDecoder.decodeLoadFromEnvironment(code, insnPcs[i]) ?: continue
            val g1 = HbcDecoder.decodeGetById(code, insnPcs[i + 1]) ?: continue
            if (g1.objReg != load.dstReg || g1.stringId != homeCaptureStageId) continue
            val g2 = HbcDecoder.decodeGetById(code, insnPcs[i + 2]) ?: continue
            if (g2.objReg != g1.dstReg || g2.stringId != videoRecordingId) continue
            val pMov1 = insnPcs[i + 3]
            val pJmp = insnPcs[i + 4]
            val pMov2 = insnPcs[i + 5]
            if (code[pMov1] != OP_MOV || code[pMov2] != OP_MOV) continue
            val opJmp = code[pJmp]
            if (opJmp != OP_JSTRICT_NOT_EQUAL && opJmp != OP_JSTRICT_NOT_EQUAL_LONG) continue
            val jmp = HbcDecoder.decodeJump(code, pJmp, code.size) ?: continue
            val tReg1 = code[pMov1 + 1].toInt() and 0xff
            val tReg2 = code[pMov2 + 1].toInt() and 0xff
            if (tReg1 != tReg2) continue
            val afterMov2Pc = pMov2 + HbcOpcodes.stepInstruction(code, pMov2, code.size)
            if (jmp.targetRelPc != afterMov2Pc) continue

            val (lhs, rhs) = readBinaryJumpRegs(code, pJmp)
            val csReg = when {
                lhs == g2.dstReg -> rhs
                rhs == g2.dstReg -> lhs
                else -> continue
            }
            require(torchJoinPc < 0) { "Ambiguous torchMode VIDEO_RECORDING site in Home fn#${homeFn.index}." }
            homeModuleEnvReg = load.envReg
            homeCaptureStageModSlot = load.slot
            torchModeReg = tReg1
            captureStageReg = csReg
            torchJoinPc = afterMov2Pc
        }
        require(torchJoinPc > 0) {
            "Could not locate torchMode VIDEO_RECORDING join PC in Home fn#${homeFn.index}."
        }
        // Cross-check torchModeReg against PutNewOwnById(_, torchModeReg, 'torchMode').
        val confirmedTorchProp = insnPcs.any { pc ->
            val put = HbcDecoder.decodePutNewOwnById(code, pc)
            put != null && put.stringId == torchModeId && put.valReg == torchModeReg
        }
        require(confirmedTorchProp) {
            "Resolved torchModeReg=r$torchModeReg is not passed as 'torchMode' prop in Home fn#${homeFn.index}."
        }

        // 1d. Discover child closures dynamically from Home.
        val directClosures = collectClosures(code, generatorsOnly = false).distinct()
        val directGenerators = collectClosures(code, generatorsOnly = true).distinct()

        // onToggleFlash (fn#52270) + flashReducer (fn#52271)
        var onToggleFlashFn: FunctionMeta? = null
        var flashReducerFn: FunctionMeta? = null
        for (cid in directClosures) {
            val meta = doc.readFunctionMeta(cid)
            if (meta.paramCount != 1) continue
            val cCode = doc.copySlice(meta.codeOffset, meta.codeSize)
            if (!hasLoadFromEnvSlot(cCode, envLevel = 0, targetSlot = setFlashModeEnvSlot)) continue
            val innerReducers = collectClosures(cCode, generatorsOnly = false).distinct()
                .map { doc.readFunctionMeta(it) }
                .filter { r ->
                    r.paramCount == 2 && HbcDecoder.containsAllStringRefs(doc, r, listOf(offId, onId))
                }
            if (innerReducers.size == 1) {
                require(onToggleFlashFn == null) { "Ambiguous onToggleFlash closure in Home fn#${homeFn.index}." }
                onToggleFlashFn = meta
                flashReducerFn = innerReducers.single()
            }
        }
        require(onToggleFlashFn != null && flashReducerFn != null) {
            "Could not resolve onToggleFlash / flashReducer closures from Home fn#${homeFn.index}."
        }

        // cameraFlipTimeoutFn (fn#52268): Home -> CreateGeneratorClosure (fn#52266) -> CreateGenerator (fn#52267) -> CreateClosure (fn#52268)
        var cameraFlipTimeoutFn: FunctionMeta? = null
        var cameraFlipHomeEnvLevel = -1
        for (genWrapId in directGenerators) {
            val wrapMeta = doc.readFunctionMeta(genWrapId)
            val wrapCode = doc.copySlice(wrapMeta.codeOffset, wrapMeta.codeSize)
            for (genBodyId in collectClosures(wrapCode, generatorsOnly = true).distinct()) {
                val bodyMeta = doc.readFunctionMeta(genBodyId)
                val bodyCode = doc.copySlice(bodyMeta.codeOffset, bodyMeta.codeSize)
                for (cbId in collectClosures(bodyCode, generatorsOnly = false).distinct()) {
                    val cbMeta = doc.readFunctionMeta(cbId)
                    if (cbMeta.paramCount != 1) continue
                    val cbCode = doc.copySlice(cbMeta.codeOffset, cbMeta.codeSize)
                    val envLevel = findEnvLevelLoadingSlot(cbCode, setCameraPositionEnvSlot)
                    if (envLevel < 0) continue
                    val posReducers = collectClosures(cbCode, generatorsOnly = false).distinct()
                        .map { doc.readFunctionMeta(it) }
                        .filter { r ->
                            r.paramCount == 2 && HbcDecoder.containsAllStringRefs(doc, r, listOf(backId, frontId))
                        }
                    if (posReducers.size == 1) {
                        require(cameraFlipTimeoutFn == null) {
                            "Ambiguous camera flip timeout closure in Home fn#${homeFn.index}."
                        }
                        cameraFlipTimeoutFn = cbMeta
                        cameraFlipHomeEnvLevel = envLevel
                    }
                }
            }
        }
        require(cameraFlipTimeoutFn != null && cameraFlipHomeEnvLevel >= 0) {
            "Could not resolve camera flip timeout closure from Home fn#${homeFn.index}."
        }

        // captureStageEffectFn (fn#52263) + captureStageEnvSlot (slot 16)
        val effectCandidates = directClosures.map { doc.readFunctionMeta(it) }.filter { m ->
            m.paramCount == 1 && HbcDecoder.containsAllStringRefs(doc, m, listOf(homeCaptureStageId, precaptureId, runOnUiId))
        }
        require(effectCandidates.size == 1) {
            "Expected 1 captureStage useEffect closure in Home fn#${homeFn.index}, found ${effectCandidates.size}."
        }
        val captureStageEffectFn = effectCandidates.single()
        val effectCode = doc.copySlice(captureStageEffectFn.codeOffset, captureStageEffectFn.codeSize)
        val captureStageEnvSlot = extractCaptureStageEnvSlot(effectCode, precaptureId)
        require(captureStageEnvSlot >= 0) {
            "Could not resolve captureStage env slot in useEffect fn#${captureStageEffectFn.index}."
        }

        return HomeTorchContext(
            homeFn = homeFn,
            homeEnvReg = homeEnvReg,
            homeModuleEnvReg = homeModuleEnvReg,
            flashModeReg = flashModeReg,
            flashModeEnvSlot = flashModeEnvSlot,
            setFlashModeEnvSlot = setFlashModeEnvSlot,
            cameraPositionEnvSlot = cameraPositionEnvSlot,
            setCameraPositionEnvSlot = setCameraPositionEnvSlot,
            deviceReg = deviceReg,
            captureStageReg = captureStageReg,
            torchModeReg = torchModeReg,
            homeCaptureStageModSlot = homeCaptureStageModSlot,
            torchJoinPc = torchJoinPc,
            onToggleFlashFn = onToggleFlashFn,
            flashReducerFn = flashReducerFn,
            cameraFlipTimeoutFn = cameraFlipTimeoutFn,
            cameraFlipHomeEnvLevel = cameraFlipHomeEnvLevel,
            captureStageEffectFn = captureStageEffectFn,
            captureStageEnvSlot = captureStageEnvSlot,
        )
    }

    private fun extractCaptureStageEnvSlot(effectCode: ByteArray, precaptureId: Int): Int {
        var env0Reg = -1
        val regToSlot = HashMap<Int, Int>()
        var precaptureReg = -1
        var pos = 0
        while (pos < effectCode.size) {
            val op = effectCode[pos]
            val len = HbcOpcodes.stepInstruction(effectCode, pos, effectCode.size)
            when (op) {
                OP_GET_ENVIRONMENT -> {
                    val dst = effectCode[pos + 1].toInt() and 0xff
                    val lvl = effectCode[pos + 2].toInt() and 0xff
                    if (lvl == 0) env0Reg = dst
                }
                else -> {
                    val load = HbcDecoder.decodeLoadFromEnvironment(effectCode, pos)
                    if (load != null && load.envReg == env0Reg) {
                        regToSlot[load.dstReg] = load.slot
                    }
                    val get = HbcDecoder.decodeGetById(effectCode, pos)
                    if (get != null && get.stringId == precaptureId) {
                        precaptureReg = get.dstReg
                    }
                    if ((op == OP_JSTRICT_NOT_EQUAL || op == OP_JSTRICT_NOT_EQUAL_LONG) && precaptureReg >= 0) {
                        val (lhs, rhs) = readBinaryJumpRegs(effectCode, pos)
                        val stageReg = when {
                            lhs == precaptureReg -> rhs
                            rhs == precaptureReg -> lhs
                            else -> -1
                        }
                        if (stageReg >= 0) {
                            regToSlot[stageReg]?.let { return it }
                        }
                    }
                }
            }
            pos += len
        }
        return -1
    }

    private fun patchHomeTorchMode(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        ctx: HomeTorchContext,
        mutation: HermesMutation.AlwaysOnTorch,
    ): RelocationResult {
        val fn = ctx.homeFn
        val origCode = doc.copySlice(fn.codeOffset, fn.codeSize)
        val excHandlers = HbcRelocator.readExceptionHandlers(doc, fn)

        // Find 3 guaranteed-dead Call2-safe low registers at torchJoinPc (preserves Home's frameSize=125!).
        val (s0, s1, s2) = MomentSaveShareRewriter.findDeadLowRegisters(
            code = origCode,
            atPc = ctx.torchJoinPc,
            frameSize = fn.frameSize,
            exclude = setOf(
                ctx.torchModeReg,
                ctx.flashModeReg,
                ctx.deviceReg,
                ctx.captureStageReg,
                ctx.homeModuleEnvReg,
                ctx.homeEnvReg,
            ),
            count = 3,
            exceptionHandlers = excHandlers,
        )

        val onId = stringIds.getValue("on")
        val torchId = stringIds.getValue("torch")
        val hasTorchId = stringIds.getValue("hasTorch")
        val homeCaptureStageId = stringIds.getValue("HomeCaptureStage")
        val postCaptureId = stringIds.getValue("POSTCAPTURE")
        val sendingId = stringIds.getValue("SENDING")
        val mediaLoadingId = stringIds.getValue("MEDIA_LOADING")
        val configKeyId = stringIds.getValue(mutation.configKey)

        // CRITICAL: redirectTargetsAtInsertOff = true so ALL 4 stock early-exit jumps of the
        // torchMode ternary land ON our trampoline instead of skipping past it!
        val jumpStub = byteArrayOf(OP_JMP_LONG, 0, 0, 0, 0)
        val insertion = HbcRelocator.insertAndAdjustJumpsWithMap(
            origCode = origCode,
            insertOff = ctx.torchJoinPc,
            insertedBlock = jumpStub,
            label = "${mutation.label}:Home",
            redirectTargetsAtInsertOff = true,
        )
        val body = insertion.code
        val stubOff = insertion.insertedAtPc
        val trampolineOff = body.size
        HbcOpcodes.writeU32Le(body, stubOff + 1, (trampolineOff - stubOff).toLong() and 0xffffffffL)
        val resumePc = insertion.origToNewPc.getValue(ctx.torchJoinPc)

        val baseCache = maxOf(fn.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(body)) + 1
        val asm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = body.size + 260)
        asm.emitRaw(body)

        val lblActive = asm.createLabel("homeTorchActive")
        val lblResume = asm.createLabel("homeTorchResume")

        // Fast skip when stock already enabled torchMode === "on" or flashMode !== "torch".
        asm.loadConstString(s0, onId)
        asm.jStrictEqual(ctx.torchModeReg, s0, lblResume)
        asm.loadConstString(s0, torchId)
        asm.jStrictNotEqual(ctx.flashModeReg, s0, lblResume)

        // Guarded by RNFBConfigModule[configKey].
        RNFBConfigGuardRewriter.emitCachedConfigCheck(
            asm = asm,
            doc = doc,
            stringIds = stringIds,
            r0 = s0,
            r1 = s1,
            r2 = s2,
            configKeyId = configKeyId,
            onTrue = lblActive,
            onFalse = lblResume,
        )

        asm.bind(lblActive)
        // Require device != null && device.hasTorch.
        asm.jmpFalse(ctx.deviceReg, lblResume)
        asm.getProp(dst = s0, obj = ctx.deviceReg, keyScratchReg = s1, stringId = hasTorchId)
        asm.jmpFalse(s0, lblResume)

        // Require captureStage !== POSTCAPTURE && captureStage !== SENDING && captureStage !== MEDIA_LOADING.
        asm.loadFromEnv(s0, ctx.homeModuleEnvReg, ctx.homeCaptureStageModSlot)
        asm.getProp(dst = s0, obj = s0, keyScratchReg = s1, stringId = homeCaptureStageId)
        asm.getProp(dst = s2, obj = s0, keyScratchReg = s1, stringId = postCaptureId)
        asm.jStrictEqual(ctx.captureStageReg, s2, lblResume)
        asm.getProp(dst = s2, obj = s0, keyScratchReg = s1, stringId = sendingId)
        asm.jStrictEqual(ctx.captureStageReg, s2, lblResume)
        asm.getProp(dst = s2, obj = s0, keyScratchReg = s1, stringId = mediaLoadingId)
        asm.jStrictEqual(ctx.captureStageReg, s2, lblResume)

        asm.loadConstString(ctx.torchModeReg, onId)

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
            siteLabel = "${mutation.label}:Home",
            exceptionHandlerMap = insertion.origToNewPc,
        )
    }

    // =========================================================================
    // SITE 2: onToggleFlash (fn#52270) & Flash State Reducer (fn#52271)
    // =========================================================================

    private fun patchOnToggleFlash(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        ctx: HomeTorchContext,
        mutation: HermesMutation.AlwaysOnTorch,
    ): RelocationResult {
        val orig = ctx.onToggleFlashFn
        require(!orig.overflowed && (orig.flags and FLAG_HAS_DEBUG_INFO) == 0) {
            "onToggleFlash fn#${orig.index} uses unsupported header/debug flags."
        }
        val origCode = doc.copySlice(orig.codeOffset, orig.codeSize)
        val torchId = stringIds.getValue("torch")
        val backId = stringIds.getValue("back")
        val configKeyId = stringIds.getValue(mutation.configKey)
        val flashGalleryKeyId = stringIds.getValue(mutation.flashGalleryValueKey)

        // Uses r0..r4 (5 locals) + Call2 (8 outgoing slots) = 13.
        val newFrameSize = maxOf(orig.frameSize, 5 + CALL2_OUTGOING_SLOTS)
        require(newFrameSize <= MAX_SMALL_FRAME_SIZE) {
            "onToggleFlash frameSize=$newFrameSize exceeds small header limit."
        }

        val baseCache = maxOf(orig.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(origCode)) + 1
        val asm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = 320)

        val lblLongPress = asm.createLabel("otfLongPress")
        val lblShortTap = asm.createLabel("otfShortTap")
        val lblGalleryPick = asm.createLabel("otfGalleryPick")
        val lblStockShortTap = asm.createLabel("otfStockShortTap")
        val lblInvokeSetter = asm.createLabel("otfInvokeSetter")
        val lblRetUndef = asm.createLabel("otfRetUndef")

        // param1 === "torch" sentinel from onToggleFlash.bind(undefined, "torch")?
        asm.loadParam(0, 1)
        asm.loadConstString(1, torchId)
        asm.jStrictNotEqual(0, 1, lblShortTap)

        // Long-press path: guarded by RNFBConfigModule[configKey].
        RNFBConfigGuardRewriter.emitCachedConfigCheck(
            asm = asm,
            doc = doc,
            stringIds = stringIds,
            r0 = 0,
            r1 = 1,
            r2 = 2,
            configKeyId = configKeyId,
            onTrue = lblLongPress,
            onFalse = lblRetUndef,
        )

        asm.bind(lblLongPress)
        // Front-camera safety: only allow latching torch when cameraPosition === "back".
        asm.getEnvironment(0, 0)
        asm.loadFromEnv(2, 0, ctx.cameraPositionEnvSlot)
        asm.loadConstString(3, backId)
        asm.jStrictNotEqual(2, 3, lblRetUndef)

        // Signal long-press toggle via globalThis["torch"] = 1, then invoke setFlashMode(reducer).
        asm.getGlobalObject(2)
        asm.loadConstString(3, torchId)
        asm.loadConstInt(4, 1)
        asm.putByVal(2, 3, 4)
        asm.jmp(lblInvokeSetter)

        asm.bind(lblShortTap)
        // If continuous LED torch is currently latched ("torch"), 1-tap turns torch OFF cleanly.
        asm.getEnvironment(0, 0)
        asm.loadFromEnv(1, 0, ctx.flashModeEnvSlot)
        asm.loadConstString(2, torchId)
        asm.jStrictEqual(1, 2, lblStockShortTap)

        // When Swap Flash -> Gallery picker is active, emit "locket:gallery:pick" instead of toggling flash.
        RNFBConfigGuardRewriter.emitCachedConfigCheck(
            asm = asm,
            doc = doc,
            stringIds = stringIds,
            r0 = 0,
            r1 = 1,
            r2 = 2,
            configKeyId = flashGalleryKeyId,
            onTrue = lblGalleryPick,
            onFalse = lblStockShortTap,
        )

        asm.bind(lblGalleryPick)
        Wave5Stage1Rewriter.emitVolumeBridgeSignal(
            asm = asm,
            doc = doc,
            stringIds = stringIds,
            rMod = 0,
            rTmp0 = 1,
            rTmp1 = 2,
            rTmp2 = 3,
            parts = listOf("locket", ":", "gallery", ":", "pick"),
        )
        asm.jmp(lblRetUndef)

        asm.bind(lblStockShortTap)
        // Short tap: clear globalThis["torch"] = 0 so reducer runs stock toggle (1-tap off from "torch").
        asm.getGlobalObject(2)
        asm.loadConstString(3, torchId)
        asm.loadConstInt(4, 0)
        asm.putByVal(2, 3, 4)
        asm.getEnvironment(0, 0)

        asm.bind(lblInvokeSetter)
        // r0 holds Home env on both incoming edges.
        asm.loadFromEnv(2, 0, ctx.setFlashModeEnvSlot)
        asm.loadConstOp(OP_LOAD_CONST_UNDEFINED, 0)
        asm.createEnvironment(1)
        asm.createClosure(1, 1, ctx.flashReducerFn.index)
        asm.call2(1, 2, 0, 1)
        asm.ret(0)

        asm.bind(lblRetUndef)
        asm.loadConstOp(OP_LOAD_CONST_UNDEFINED, 0)
        asm.ret(0)

        return HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = orig,
            newCode = asm.finish(),
            newFrameSize = newFrameSize,
            newHighestReadCacheIndex = maxOf(orig.highestReadCacheIndex, asm.highestReadCacheIndex),
            siteLabel = "${mutation.label}:onToggleFlash",
        )
    }

    private fun patchFlashReducer(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        ctx: HomeTorchContext,
        mutation: HermesMutation.AlwaysOnTorch,
    ): RelocationResult {
        val orig = ctx.flashReducerFn
        require(!orig.overflowed && (orig.flags and FLAG_HAS_DEBUG_INFO) == 0) {
            "flashReducer fn#${orig.index} uses unsupported header/debug flags."
        }
        val torchId = stringIds.getValue("torch")
        val offId = stringIds.getValue("off")
        val onId = stringIds.getValue("on")

        val newFrameSize = maxOf(orig.frameSize, 5)
        val asm = HbcAssembler(doc, initialReadCacheIndex = orig.highestReadCacheIndex + 1, initialCapacity = 128)

        val lblCheckMode2 = asm.createLabel("frCheckMode2")
        val lblStockToggle = asm.createLabel("frStockToggle")
        val lblRet = asm.createLabel("frRet")

        // r1 = prev, r2 = globalThis, r3 = "torch", r4 = mode (and clear globalThis["torch"] = 0).
        asm.loadParam(1, 1)
        asm.getGlobalObject(2)
        asm.loadConstString(3, torchId)
        asm.getByVal(4, 2, 3)
        asm.loadConstInt(0, 0)
        asm.putByVal(2, 3, 0)

        // mode === 1 (long-press): prev === "torch" ? "off" : "torch"
        asm.loadConstInt(0, 1)
        asm.jStrictNotEqual(4, 0, lblCheckMode2)
        asm.loadConstString(0, offId)
        asm.jStrictEqual(1, 3, lblRet)
        asm.mov(0, 3)
        asm.ret(0)

        // mode === 2 (reset-torch-only on flip / auto-off): prev === "torch" ? "off" : prev
        asm.bind(lblCheckMode2)
        asm.loadConstInt(0, 2)
        asm.jStrictNotEqual(4, 0, lblStockToggle)
        asm.mov(0, 1)
        asm.jStrictNotEqual(1, 3, lblRet)
        asm.loadConstString(0, offId)
        asm.ret(0)

        // Stock short tap: prev === "off" ? "on" : "off" (turns "torch" -> "off" in 1 tap).
        asm.bind(lblStockToggle)
        asm.loadConstString(0, offId)
        asm.jStrictNotEqual(1, 0, lblRet)
        asm.loadConstString(0, onId)

        asm.bind(lblRet)
        asm.ret(0)

        return HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = orig,
            newCode = asm.finish(),
            newFrameSize = newFrameSize,
            newHighestReadCacheIndex = maxOf(orig.highestReadCacheIndex, asm.highestReadCacheIndex),
            siteLabel = "${mutation.label}:flashReducer",
        )
    }

    // =========================================================================
    // SITE 3: Camera Flip Cleanup (fn#52268)
    // =========================================================================

    private fun patchCameraFlipCleanup(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        ctx: HomeTorchContext,
        mutation: HermesMutation.AlwaysOnTorch,
    ): RelocationResult {
        val orig = ctx.cameraFlipTimeoutFn
        require(!orig.overflowed && (orig.flags and FLAG_HAS_DEBUG_INFO) == 0) {
            "Camera flip timeout fn#${orig.index} uses unsupported header/debug flags."
        }
        val origCode = doc.copySlice(orig.codeOffset, orig.codeSize)
        val retOff = findTrailingRetPc(origCode)
        require(retOff > 0) { "Could not locate trailing Ret in camera flip timeout fn#${orig.index}." }

        val torchId = stringIds.getValue("torch")
        val configKeyId = stringIds.getValue(mutation.configKey)

        val (s0, s1, s2, s3, newFrameSize) = allocateFreshScratchRegs(
            orig = orig,
            origCode = origCode,
            count = 4,
            callSlots = CALL2_OUTGOING_SLOTS,
        )

        val jumpStub = byteArrayOf(OP_JMP_LONG, 0, 0, 0, 0)
        val insertion = HbcRelocator.insertAndAdjustJumpsWithMap(
            origCode = origCode,
            insertOff = retOff,
            insertedBlock = jumpStub,
            label = "${mutation.label}:cameraFlip",
            redirectTargetsAtInsertOff = true,
        )
        val body = insertion.code
        val stubOff = insertion.insertedAtPc
        val trampolineOff = body.size
        HbcOpcodes.writeU32Le(body, stubOff + 1, (trampolineOff - stubOff).toLong() and 0xffffffffL)
        val resumePc = insertion.origToNewPc.getValue(retOff)

        val baseCache = maxOf(orig.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(body)) + 1
        val asm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = body.size + 200)
        asm.emitRaw(body)

        val lblReset = asm.createLabel("flipTorchReset")
        val lblBack = asm.createLabel("flipTorchBack")

        RNFBConfigGuardRewriter.emitCachedConfigCheck(
            asm = asm,
            doc = doc,
            stringIds = stringIds,
            r0 = s0,
            r1 = s1,
            r2 = s2,
            configKeyId = configKeyId,
            onTrue = lblReset,
            onFalse = lblBack,
        )

        asm.bind(lblReset)
        // globalThis["torch"] = 2 (reset-torch-only sentinel) -> setFlashMode(flashReducerFn)
        asm.getGlobalObject(s0)
        asm.loadConstString(s1, torchId)
        asm.loadConstInt(s2, 2)
        asm.putByVal(s0, s1, s2)

        asm.getEnvironment(s0, ctx.cameraFlipHomeEnvLevel)
        asm.loadFromEnv(s1, s0, ctx.setFlashModeEnvSlot)
        asm.loadConstOp(OP_LOAD_CONST_UNDEFINED, s2)
        asm.createEnvironment(s3)
        asm.createClosure(s3, s3, ctx.flashReducerFn.index)
        asm.call2(s3, s1, s2, s3)

        asm.bind(lblBack)
        val backOff = asm.pc
        asm.emitByte(OP_JMP_LONG)
        asm.emitI32Le(resumePc - backOff)

        return HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = orig,
            newCode = asm.finish(),
            newFrameSize = newFrameSize,
            newHighestReadCacheIndex = maxOf(orig.highestReadCacheIndex, asm.highestReadCacheIndex),
            siteLabel = "${mutation.label}:cameraFlip",
            exceptionHandlerMap = insertion.origToNewPc,
        )
    }

    // =========================================================================
    // SITE 4: Optional Auto-Off After Capture (fn#52263, captureStage useEffect)
    // =========================================================================

    private fun patchCaptureStageAutoOff(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        ctx: HomeTorchContext,
        mutation: HermesMutation.AlwaysOnTorch,
    ): RelocationResult {
        val orig = ctx.captureStageEffectFn
        require(!orig.overflowed && (orig.flags and FLAG_HAS_DEBUG_INFO) == 0) {
            "captureStage useEffect fn#${orig.index} uses unsupported header/debug flags."
        }
        val origCode = doc.copySlice(orig.codeOffset, orig.codeSize)

        val configKeyId = stringIds.getValue(mutation.configKey)
        val autoOffKeyId = stringIds.getValue(mutation.autoOffValueKey)
        val homeCaptureStageId = stringIds.getValue("HomeCaptureStage")
        val postCaptureId = stringIds.getValue("POSTCAPTURE")
        val torchId = stringIds.getValue("torch")

        // Prologue uses r0..r3 + Call2 (8 outgoing slots) = 12 (orig.frameSize is already 12).
        val newFrameSize = maxOf(orig.frameSize, 4 + CALL2_OUTGOING_SLOTS)
        require(newFrameSize <= MAX_SMALL_FRAME_SIZE) {
            "captureStage useEffect frameSize=$newFrameSize exceeds small header limit."
        }

        val baseCache = maxOf(orig.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(origCode)) + 1
        val asm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = origCode.size + 240)

        val lblCheckAutoOff = asm.createLabel("aoCheckOpt")
        val lblOrig = asm.createLabel("aoOrig")

        // 1. Guarded by RNFBConfigModule[configKey] (returns constants map in r1).
        RNFBConfigGuardRewriter.emitCachedConfigCheck(
            asm = asm,
            doc = doc,
            stringIds = stringIds,
            r0 = 0,
            r1 = 1,
            r2 = 2,
            configKeyId = configKeyId,
            onTrue = lblCheckAutoOff,
            onFalse = lblOrig,
        )

        asm.bind(lblCheckAutoOff)
        // 2. Guarded by RNFBConfigModule[autoOffValueKey] (r1 still holds constants map).
        asm.loadConstString(2, autoOffKeyId)
        asm.getByVal(2, 1, 2)
        asm.jmpFalse(2, lblOrig)

        // 3. Check captureStage === HomeCaptureStage.POSTCAPTURE.
        asm.getEnvironment(0, 0) // Home component env
        asm.loadFromEnv(1, 0, ctx.captureStageEnvSlot)
        asm.getEnvironment(2, 1) // Home module env
        asm.loadFromEnv(2, 2, ctx.homeCaptureStageModSlot)
        asm.getProp(dst = 2, obj = 2, keyScratchReg = 3, stringId = homeCaptureStageId)
        asm.getProp(dst = 2, obj = 2, keyScratchReg = 3, stringId = postCaptureId)
        asm.jStrictNotEqual(1, 2, lblOrig)

        // 4. globalThis["torch"] = 2 -> setFlashMode(flashReducerFn).
        asm.getGlobalObject(1)
        asm.loadConstString(2, torchId)
        asm.loadConstInt(3, 2)
        asm.putByVal(1, 2, 3)

        asm.loadFromEnv(1, 0, ctx.setFlashModeEnvSlot)
        asm.loadConstOp(OP_LOAD_CONST_UNDEFINED, 2)
        asm.createEnvironment(3)
        asm.createClosure(3, 3, ctx.flashReducerFn.index)
        asm.call2(3, 1, 2, 3)

        asm.bind(lblOrig)
        val prefixLen = asm.pc
        asm.emitRaw(origCode)

        return HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = orig,
            newCode = asm.finish(),
            newFrameSize = newFrameSize,
            newHighestReadCacheIndex = maxOf(orig.highestReadCacheIndex, asm.highestReadCacheIndex),
            siteLabel = "${mutation.label}:captureStageAutoOff",
            exceptionHandlerDelta = prefixLen,
        )
    }

    // =========================================================================
    // SITE 5: HomeCameraView (fn#53661) — Deterministic Lifecycle Re-Arming
    // =========================================================================

    private fun patchHomeCameraView(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.AlwaysOnTorch,
    ): RelocationResult {
        val orig = RNFBConfigGuardRewriter.findUniqueTarget(
            doc = doc,
            stringIds = stringIds,
            functionName = "",
            requiredStrings = listOf("useCameraDebugOverlayEnabled", "torchMode", "onPreviewStarted", "onPreviewStopped"),
        )
        require(!orig.overflowed && (orig.flags and FLAG_HAS_DEBUG_INFO) == 0) {
            "HomeCameraView fn#${orig.index} uses unsupported header/debug flags."
        }
        val origCode = doc.copySlice(orig.codeOffset, orig.codeSize)
        val insnPcs = collectInsnPcs(origCode)

        val onPreviewStartedId = stringIds.getValue("onPreviewStarted")
        val isActiveId = stringIds.getValue("isActive")
        val torchModeId = stringIds.getValue("torchMode")
        val onId = stringIds.getValue("on")
        val offId = stringIds.getValue("off")
        val configKeyId = stringIds.getValue(mutation.configKey)

        // 5a. Locate `PutNewOwnById camPropsReg, isActiveReg, 'isActive'` and `onPreviewStartedReg`.
        var camPropsReg = -1
        var isActiveReg = -1
        var afterIsActivePc = -1
        var onPreviewStartedReg = -1
        for (pc in insnPcs) {
            val put = HbcDecoder.decodePutNewOwnById(origCode, pc) ?: continue
            when (put.stringId) {
                isActiveId -> {
                    require(afterIsActivePc < 0) { "Ambiguous isActive prop in HomeCameraView fn#${orig.index}." }
                    camPropsReg = put.objReg
                    isActiveReg = put.valReg
                    afterIsActivePc = pc + put.len
                }
                onPreviewStartedId -> {
                    onPreviewStartedReg = put.valReg
                }
            }
        }
        require(camPropsReg >= 0 && isActiveReg >= 0 && afterIsActivePc > 0 && onPreviewStartedReg >= 0) {
            "Could not resolve Camera props / isActive / onPreviewStarted in HomeCameraView fn#${orig.index}."
        }

        // 5b. Trace onPreviewStartedReg back to its useCallback closure (fn#53669) to extract setIsPreviewRunning env slot.
        var setPreviewRunningSlot = -1
        for (i in insnPcs.indices) {
            val pc = insnPcs[i]
            if (origCode[pc] == OP_CALL3 && (origCode[pc + 1].toInt() and 0xff) == onPreviewStartedReg) {
                val cbArgReg = origCode[pc + 4].toInt() and 0xff
                for (j in i - 1 downTo maxOf(0, i - 4)) {
                    val cl = HbcDecoder.decodeCreateClosure(origCode, insnPcs[j], generatorsOnly = false)
                    if (cl != null && cl.dstReg == cbArgReg) {
                        val cbMeta = doc.readFunctionMeta(cl.funcIdx)
                        val cbCode = doc.copySlice(cbMeta.codeOffset, cbMeta.codeSize)
                        setPreviewRunningSlot = findFirstEnv0LoadSlot(cbCode)
                        break
                    }
                }
                break
            }
        }
        require(setPreviewRunningSlot >= 0) {
            "Could not resolve setIsPreviewRunning env slot via onPreviewStarted in HomeCameraView fn#${orig.index}."
        }

        // 5c. Find StoreToEnvironment(env, setPreviewRunningSlot, _) and the preceding GetByVal(isPreviewRunningReg, ...).
        var isPreviewRunningReg = -1
        var savePreviewPc = -1
        for (i in insnPcs.indices) {
            val store = decodeStoreEnv(origCode, insnPcs[i]) ?: continue
            if (store.slot != setPreviewRunningSlot) continue
            // Preceding 2 instructions are GetByVal(isPreviewRunning, arr, 0) and GetByVal(setter, arr, 1).
            var foundVals = 0
            for (j in i - 1 downTo maxOf(0, i - 4)) {
                val p = insnPcs[j]
                if (origCode[p] == OP_GET_BY_VAL) {
                    foundVals++
                    if (foundVals == 2) {
                        isPreviewRunningReg = origCode[p + 1].toInt() and 0xff
                        savePreviewPc = p + HbcOpcodes.stepInstruction(origCode, p, origCode.size)
                        break
                    }
                }
            }
            break
        }
        require(isPreviewRunningReg >= 0 && savePreviewPc > 0) {
            "Could not locate isPreviewRunning GetByVal in HomeCameraView fn#${orig.index}."
        }

        // Allocate 4 fresh registers above maxReferencedReg: rPreviewSaved + (s0, s1, s2).
        val (rPreviewSaved, s0, s1, s2, newFrameSize) = allocateFreshScratchRegs(
            orig = orig,
            origCode = origCode,
            count = 4,
            callSlots = CALL2_OUTGOING_SLOTS,
        )

        val saveMov = byteArrayOf(OP_MOV, rPreviewSaved.toByte(), isPreviewRunningReg.toByte())
        val jumpStub = byteArrayOf(OP_JMP_LONG, 0, 0, 0, 0)
        val outcome = insertMultipleAndAdjustJumps(
            origCode = origCode,
            insertions = listOf(
                InsertionSite(savePreviewPc, saveMov, redirectTargetsAtInsertOff = false),
                InsertionSite(afterIsActivePc, jumpStub, redirectTargetsAtInsertOff = false),
            ),
            label = "${mutation.label}:HomeCameraView",
        )
        val body = outcome.code
        val stubOff = outcome.insertedAtPc.getValue(afterIsActivePc)
        val trampolineOff = body.size
        HbcOpcodes.writeU32Le(body, stubOff + 1, (trampolineOff - stubOff).toLong() and 0xffffffffL)
        val resumePc = outcome.origToNewPc.getValue(afterIsActivePc)

        val baseCache = maxOf(orig.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(body)) + 1
        val asm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = body.size + 220)
        asm.emitRaw(body)

        val lblCheckGuard = asm.createLabel("hcvTorchGuard")
        val lblForceOff = asm.createLabel("hcvTorchOff")
        val lblBack = asm.createLabel("hcvTorchBack")

        // Read camPropsReg["torchMode"] (do NOT trust r36 which stock overwrites with 'active'/'camera'!).
        asm.getProp(dst = s0, obj = camPropsReg, keyScratchReg = s1, stringId = torchModeId)
        asm.loadConstString(s1, onId)
        asm.jStrictNotEqual(s0, s1, lblBack)

        // If (isActive && isPreviewRunning), keep torchMode === "on".
        asm.jmpFalse(isActiveReg, lblCheckGuard)
        asm.jmpTrue(rPreviewSaved, lblBack)

        asm.bind(lblCheckGuard)
        RNFBConfigGuardRewriter.emitCachedConfigCheck(
            asm = asm,
            doc = doc,
            stringIds = stringIds,
            r0 = s0,
            r1 = s1,
            r2 = s2,
            configKeyId = configKeyId,
            onTrue = lblForceOff,
            onFalse = lblBack,
        )

        asm.bind(lblForceOff)
        emitSetProp(asm, camPropsReg, s0, s1, torchModeId) { valReg ->
            asm.loadConstString(valReg, offId)
        }

        asm.bind(lblBack)
        val backOff = asm.pc
        asm.emitByte(OP_JMP_LONG)
        asm.emitI32Le(resumePc - backOff)

        return HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = orig,
            newCode = asm.finish(),
            newFrameSize = newFrameSize,
            newHighestReadCacheIndex = maxOf(orig.highestReadCacheIndex, asm.highestReadCacheIndex),
            siteLabel = "${mutation.label}:HomeCameraView",
            exceptionHandlerMap = outcome.origToNewPc,
        )
    }

    // =========================================================================
    // SITES 6a & 7a: Shared React Compiler Memoized Prop Forwarder
    //   - CameraOverlayButton (fn#53066): forwards onLongPress, delayLongPress (c(10) -> c(12))
    //   - IconButton (fn#30296): forwards onLongPress, delayLongPress, withHapticFeedback (c(7) -> c(10))
    // =========================================================================

    private fun patchMemoizedPropForwarder(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        orig: FunctionMeta,
        forwardedPropNames: List<String>,
        requireHapticPressableId: Boolean,
        siteLabel: String,
    ): RelocationResult {
        require(!orig.overflowed && (orig.flags and FLAG_HAS_DEBUG_INFO) == 0) {
            "$siteLabel fn#${orig.index} uses unsupported header/debug flags."
        }
        val origCode = doc.copySlice(orig.codeOffset, orig.codeSize)
        val insnPcs = collectInsnPcs(origCode)

        val cId = stringIds.getValue("c")
        val onPressId = stringIds.getValue("onPress")
        val hapticPressableId = stringIds.getValue("HapticPressable")
        val forwardedPropIds = forwardedPropNames.map(stringIds::getValue)

        // 1. Locate LoadParam(propsReg, 1) and React Compiler memo cache call `c(origCacheSize) -> cacheReg`.
        var propsReg = -1
        var cacheReg = -1
        var cacheSizeInsnPc = -1
        var origCacheSize = -1
        var cacheCallIdx = -1
        for (i in insnPcs.indices) {
            val pc = insnPcs[i]
            if (propsReg < 0 && origCode[pc] == OP_LOAD_PARAM && (origCode[pc + 2].toInt() and 0xff) == 1) {
                propsReg = origCode[pc + 1].toInt() and 0xff
            }
            val g = HbcDecoder.decodeGetById(origCode, pc)
            if (g != null && g.stringId == cId && cacheCallIdx < 0) {
                for (j in i + 1 until minOf(insnPcs.size, i + 4)) {
                    val pj = insnPcs[j]
                    if (origCode[pj] == OP_LOAD_CONST_UINT8) {
                        cacheSizeInsnPc = pj
                        origCacheSize = origCode[pj + 2].toInt() and 0xff
                    } else if (origCode[pj] == OP_CALL2 && (origCode[pj + 2].toInt() and 0xff) == g.dstReg) {
                        cacheReg = origCode[pj + 1].toInt() and 0xff
                        cacheCallIdx = j
                        break
                    }
                }
            }
        }
        require(propsReg >= 0 && cacheReg >= 0 && cacheSizeInsnPc >= 0 && origCacheSize > 0) {
            "Could not locate React Compiler cache c(N) in $siteLabel fn#${orig.index}."
        }
        val newCacheSize = origCacheSize + forwardedPropIds.size
        require(newCacheSize <= 0xff) {
            "Bumped memo cache size $newCacheSize exceeds uint8 in $siteLabel fn#${orig.index}."
        }

        // 2. Locate propsExtractInsertPc right after the contiguous GetById(..., propsReg, ...) block.
        var propsExtractInsertPc = -1
        for (i in cacheCallIdx + 1 until insnPcs.size) {
            val pc = insnPcs[i]
            val g = HbcDecoder.decodeGetById(origCode, pc)
            if (g != null && g.objReg == propsReg) {
                propsExtractInsertPc = pc + g.len
            } else if (propsExtractInsertPc >= 0) {
                break
            }
        }
        require(propsExtractInsertPc > 0) {
            "Could not locate props destructuring block in $siteLabel fn#${orig.index}."
        }

        // 3. Locate HapticPressable props object (`NewObject hpPropsReg` -> `PutNewOwnById(hpPropsReg, _, 'onPress')` -> `Call3`).
        var hpPropsReg = -1
        var hpCallPc = -1
        var hpCallIdx = -1
        var hpElReg = -1
        var hpCompReg = -1
        if (requireHapticPressableId) {
            for (pc in insnPcs) {
                val g = HbcDecoder.decodeGetById(origCode, pc)
                if (g != null && g.stringId == hapticPressableId) {
                    hpCompReg = g.dstReg
                    break
                }
            }
            require(hpCompReg >= 0) { "Could not locate HapticPressable lookup in $siteLabel fn#${orig.index}." }
        }
        for (i in insnPcs.indices) {
            val pc = insnPcs[i]
            val put = HbcDecoder.decodePutNewOwnById(origCode, pc)
            if (put != null && put.stringId == onPressId) {
                val candidateProps = put.objReg
                for (j in i + 1 until minOf(insnPcs.size, i + 10)) {
                    val pj = insnPcs[j]
                    if (origCode[pj] == OP_CALL3 && (origCode[pj + 5].toInt() and 0xff) == candidateProps) {
                        if (!requireHapticPressableId || (origCode[pj + 4].toInt() and 0xff) == hpCompReg) {
                            hpPropsReg = candidateProps
                            hpCallPc = pj
                            hpCallIdx = j
                            hpElReg = origCode[pj + 1].toInt() and 0xff
                            break
                        }
                    }
                }
                if (hpCallPc >= 0) break
            }
        }
        require(hpPropsReg >= 0 && hpCallPc > 0 && hpElReg >= 0) {
            "Could not locate HapticPressable Call3 site in $siteLabel fn#${orig.index}."
        }

        // 4. Locate memo-miss check block immediately preceding the HapticPressable build block:
        // Scan backwards from hpCallIdx for the last JStrictNotEqual whose target is <= hpCallPc (that target is missOrigPc!).
        var lastCheckIdx = -1
        var missOrigPc = -1
        for (i in hpCallIdx - 1 downTo 0) {
            val pc = insnPcs[i]
            val op = origCode[pc]
            if (op == OP_JSTRICT_NOT_EQUAL || op == OP_JSTRICT_NOT_EQUAL_LONG) {
                val jmp = HbcDecoder.decodeJump(origCode, pc, origCode.size) ?: continue
                if (jmp.targetRelPc in (pc + 1)..hpCallPc) {
                    lastCheckIdx = i
                    missOrigPc = jmp.targetRelPc
                    break
                }
            }
        }
        require(lastCheckIdx >= 0 && missOrigPc > 0) {
            "Could not locate HapticPressable memo check jump in $siteLabel fn#${orig.index}."
        }
        val checkInsertPc = insnPcs[lastCheckIdx] + HbcOpcodes.stepInstruction(origCode, insnPcs[lastCheckIdx], origCode.size)

        // 5. Locate storeInsertPc right after `PutByVal(cacheReg, _, hpElReg)` caching the created element.
        var storeInsertPc = -1
        for (i in hpCallIdx + 1 until minOf(insnPcs.size, hpCallIdx + 20)) {
            val pc = insnPcs[i]
            if (origCode[pc] == OP_PUT_BY_VAL &&
                (origCode[pc + 1].toInt() and 0xff) == cacheReg &&
                (origCode[pc + 3].toInt() and 0xff) == hpElReg
            ) {
                storeInsertPc = pc + HbcOpcodes.stepInstruction(origCode, pc, origCode.size)
                break
            }
        }
        require(storeInsertPc > 0) {
            "Could not locate cache PutByVal for HapticPressable element in $siteLabel fn#${orig.index}."
        }

        // Allocate fresh registers: one per forwarded prop + 1 scratch register `rTmp`.
        val maxExisting = maxReferencedReg(origCode, orig.frameSize)
        val propRegs = IntArray(forwardedPropIds.size) { idx -> maxExisting + 1 + idx }
        val rTmp = maxExisting + 1 + forwardedPropIds.size
        val newFrameSize = maxOf(orig.frameSize, rTmp + 1 + CALL3_OUTGOING_SLOTS)
        require(newFrameSize <= MAX_SMALL_FRAME_SIZE) {
            "$siteLabel expanded frameSize=$newFrameSize exceeds small header limit."
        }

        // Bump `c(origCacheSize)` -> `c(newCacheSize)` in-place on a working copy of origCode.
        val patchedOrig = origCode.copyOf()
        patchedOrig[cacheSizeInsnPc + 2] = newCacheSize.toByte()

        var nextCache = maxOf(orig.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(patchedOrig)) + 1

        // Block A: extract forwarded props from propsReg into dedicated propRegs.
        val blockAAsm = HbcAssembler(doc, initialReadCacheIndex = nextCache, initialCapacity = 48)
        for (idx in forwardedPropIds.indices) {
            blockAAsm.getProp(dst = propRegs[idx], obj = propsReg, keyScratchReg = rTmp, stringId = forwardedPropIds[idx])
        }
        nextCache = maxOf(nextCache, blockAAsm.highestReadCacheIndex + 1)
        val blockA = blockAAsm.finish()

        // Block B: memo cache checks for slots origCacheSize .. newCacheSize - 1, jumping to missOrigPc on mismatch.
        val blockBAsm = HbcAssembler(doc, initialReadCacheIndex = nextCache, initialCapacity = 64)
        val blockBJumpOffsets = IntArray(forwardedPropIds.size)
        for (idx in forwardedPropIds.indices) {
            blockBAsm.loadConstInt(rTmp, origCacheSize + idx)
            blockBAsm.getByVal(rTmp, cacheReg, rTmp)
            blockBJumpOffsets[idx] = blockBAsm.pc
            blockBAsm.emitByte(OP_JSTRICT_NOT_EQUAL_LONG)
            blockBAsm.emitI32Le(0) // patched after multi-insertion
            blockBAsm.emitByte(rTmp)
            blockBAsm.emitByte(propRegs[idx])
        }
        val blockB = blockBAsm.finish()

        // Block C: attach forwarded props onto HapticPressable props object (`hpPropsReg`) before Call3.
        val blockCAsm = HbcAssembler(doc, initialReadCacheIndex = nextCache, initialCapacity = 48)
        for (idx in forwardedPropIds.indices) {
            blockCAsm.loadConstString(rTmp, forwardedPropIds[idx])
            blockCAsm.putByVal(hpPropsReg, rTmp, propRegs[idx])
        }
        val blockC = blockCAsm.finish()

        // Block D: persist forwarded prop values into memo cache slots origCacheSize .. newCacheSize - 1.
        val blockDAsm = HbcAssembler(doc, initialReadCacheIndex = nextCache, initialCapacity = 48)
        for (idx in forwardedPropIds.indices) {
            blockDAsm.loadConstInt(rTmp, origCacheSize + idx)
            blockDAsm.putByVal(cacheReg, rTmp, propRegs[idx])
        }
        val blockD = blockDAsm.finish()

        val outcome = insertMultipleAndAdjustJumps(
            origCode = patchedOrig,
            insertions = listOf(
                InsertionSite(propsExtractInsertPc, blockA, redirectTargetsAtInsertOff = false),
                InsertionSite(checkInsertPc, blockB, redirectTargetsAtInsertOff = false),
                InsertionSite(hpCallPc, blockC, redirectTargetsAtInsertOff = false),
                InsertionSite(storeInsertPc, blockD, redirectTargetsAtInsertOff = false),
            ),
            label = siteLabel,
        )

        val finalCode = outcome.code
        val blockBBasePc = outcome.insertedAtPc.getValue(checkInsertPc)
        val newMissPc = outcome.origToNewPc.getValue(missOrigPc)
        for (relJumpOff in blockBJumpOffsets) {
            val jmpPc = blockBBasePc + relJumpOff
            HbcOpcodes.writeU32Le(finalCode, jmpPc + 1, (newMissPc - jmpPc).toLong() and 0xffffffffL)
        }

        return HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = orig,
            newCode = finalCode,
            newFrameSize = newFrameSize,
            newHighestReadCacheIndex = maxOf(orig.highestReadCacheIndex, blockAAsm.highestReadCacheIndex),
            siteLabel = siteLabel,
            exceptionHandlerMap = outcome.origToNewPc,
        )
    }

    // =========================================================================
    // SITE 6b: CameraOverlayFlashButton (fn#53055)
    // =========================================================================

    private fun patchCameraOverlayFlashButton(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.AlwaysOnTorch,
    ): RelocationResult {
        val orig = RNFBConfigGuardRewriter.findUniqueTarget(
            doc = doc,
            stringIds = stringIds,
            functionName = "",
            requiredStrings = listOf("CameraOverlayButton", "onToggleFlash", "flashMode", "ic_flash_small", "WHITE", "YELLOW"),
        )
        require(!orig.overflowed && (orig.flags and FLAG_HAS_DEBUG_INFO) == 0) {
            "CameraOverlayFlashButton fn#${orig.index} uses unsupported header/debug flags."
        }
        val origCode = doc.copySlice(orig.codeOffset, orig.codeSize)
        val insnPcs = collectInsnPcs(origCode)

        val onToggleFlashId = stringIds.getValue("onToggleFlash")
        val flashModeId = stringIds.getValue("flashMode")
        val yellowId = stringIds.getValue("YELLOW")
        val whiteId = stringIds.getValue("WHITE")
        val defaultId = stringIds.getValue("default")
        val icFlashSmallId = stringIds.getValue("ic_flash_small")
        val icPhotoLibraryId = stringIds.getValue("ic_photo_library")
        val isDisabledId = stringIds.getValue("isDisabled")
        val overlayBtnId = stringIds.getValue("CameraOverlayButton")
        val torchId = stringIds.getValue("torch")
        val blackHexId = stringIds.getValue("#000000")
        val bindId = stringIds.getValue("bind")
        val onLongPressId = stringIds.getValue("onLongPress")
        val delayLongPressId = stringIds.getValue("delayLongPress")
        val numberId = stringIds.getValue("number")
        val backgroundColorId = stringIds.getValue("backgroundColor")
        val styleId = stringIds.getValue("style")
        val configKeyId = stringIds.getValue(mutation.configKey)
        val holdDelayKeyId = stringIds.getValue(mutation.holdDelayValueKey)
        val flashGalleryKeyId = stringIds.getValue(mutation.flashGalleryValueKey)

        var propsReg = -1
        var modEnvReg = -1
        var onToggleFlashReg = -1
        var flashModeReg = -1
        var colorsModSlot = -1
        var tintReg = -1
        var tintJoinPc = -1
        var icFlashSmallReg = -1
        var icFlashSmallJoinPc = -1
        var btnCompReg = -1
        var btnPropsReg = -1
        var btnCallPc = -1

        for (i in insnPcs.indices) {
            val pc = insnPcs[i]
            val op = origCode[pc]
            if (propsReg < 0 && op == OP_LOAD_PARAM && (origCode[pc + 2].toInt() and 0xff) == 1) {
                propsReg = origCode[pc + 1].toInt() and 0xff
            } else if (modEnvReg < 0 && op == OP_GET_ENVIRONMENT && (origCode[pc + 2].toInt() and 0xff) == 0) {
                modEnvReg = origCode[pc + 1].toInt() and 0xff
            }

            val strId = readLoadConstStringId(origCode, pc)
            if (strId == icFlashSmallId && icFlashSmallJoinPc < 0) {
                icFlashSmallReg = origCode[pc + 1].toInt() and 0xff
                icFlashSmallJoinPc = pc + HbcOpcodes.stepInstruction(origCode, pc, origCode.size)
            }

            val g = HbcDecoder.decodeGetById(origCode, pc)
            if (g != null) {
                when (g.stringId) {
                    onToggleFlashId -> if (g.objReg == propsReg) onToggleFlashReg = g.dstReg
                    flashModeId -> if (g.objReg == propsReg) flashModeReg = g.dstReg
                    yellowId -> {
                        tintReg = g.dstReg
                        tintJoinPc = pc + g.len
                        // Backtrack 2 instructions for LoadFromEnvironment(_, modEnvReg, colorsModSlot).
                        for (j in i - 1 downTo maxOf(0, i - 3)) {
                            val load = HbcDecoder.decodeLoadFromEnvironment(origCode, insnPcs[j])
                            if (load != null && load.envReg == modEnvReg) {
                                colorsModSlot = load.slot
                                break
                            }
                        }
                    }
                    overlayBtnId -> btnCompReg = g.dstReg
                }
            } else if (btnCompReg >= 0 && btnPropsReg < 0 && op == OP_NEW_OBJECT) {
                btnPropsReg = origCode[pc + 1].toInt() and 0xff
            } else if (btnCompReg >= 0 && btnPropsReg >= 0 && btnCallPc < 0 && op == OP_CALL3 &&
                (origCode[pc + 4].toInt() and 0xff) == btnCompReg &&
                (origCode[pc + 5].toInt() and 0xff) == btnPropsReg
            ) {
                btnCallPc = pc
            }
        }
        require(
            modEnvReg >= 0 && onToggleFlashReg >= 0 && flashModeReg >= 0 && colorsModSlot >= 0 &&
                tintReg >= 0 && tintJoinPc > 0 && icFlashSmallReg >= 0 && icFlashSmallJoinPc > 0 &&
                btnPropsReg >= 0 && btnCallPc > 0,
        ) {
            "Could not extract all dynamic anchors in CameraOverlayFlashButton fn#${orig.index}."
        }

        // Allocate 6 fresh registers: rIsTorch, rYellowColor, s0, s1, s2, s3.
        val maxExisting = maxReferencedReg(origCode, orig.frameSize)
        val rIsTorch = maxExisting + 1
        val rYellowColor = maxExisting + 2
        val s0 = maxExisting + 3
        val s1 = maxExisting + 4
        val s2 = maxExisting + 5
        val s3 = maxExisting + 6
        val newFrameSize = maxOf(orig.frameSize, s3 + 1 + CALL3_OUTGOING_SLOTS)
        require(newFrameSize <= MAX_SMALL_FRAME_SIZE) {
            "CameraOverlayFlashButton frameSize=$newFrameSize exceeds small header limit."
        }

        val outcome = insertMultipleAndAdjustJumps(
            origCode = origCode,
            insertions = listOf(
                InsertionSite(tintJoinPc, byteArrayOf(OP_JMP_LONG, 0, 0, 0, 0), redirectTargetsAtInsertOff = true),
                InsertionSite(icFlashSmallJoinPc, byteArrayOf(OP_JMP_LONG, 0, 0, 0, 0), redirectTargetsAtInsertOff = true),
                InsertionSite(btnCallPc, byteArrayOf(OP_JMP_LONG, 0, 0, 0, 0), redirectTargetsAtInsertOff = false),
            ),
            label = "${mutation.label}:CameraOverlayFlashButton",
        )
        val body = outcome.code
        val stub1Off = outcome.insertedAtPc.getValue(tintJoinPc)
        val resume1Pc = outcome.origToNewPc.getValue(tintJoinPc)
        val stubIconOff = outcome.insertedAtPc.getValue(icFlashSmallJoinPc)
        val resumeIconPc = outcome.origToNewPc.getValue(icFlashSmallJoinPc)
        val stub2Off = outcome.insertedAtPc.getValue(btnCallPc)
        val resume2Pc = outcome.origToNewPc.getValue(btnCallPc)

        val baseCache = maxOf(orig.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(body)) + 1
        val asm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = body.size + 680)
        asm.emitRaw(body)

        // Trampoline 1 (at tintJoinPc): compute rIsTorch, override tintReg="#000000" for torch or Colors.WHITE for gallery swap.
        val tramp1Pc = asm.pc
        val lblTorchTint = asm.createLabel("cofbTorchTint")
        val lblCheckGalleryTint = asm.createLabel("cofbCheckGalleryTint")
        val lblGalleryTint = asm.createLabel("cofbGalleryTint")
        val lblBack1 = asm.createLabel("cofbBack1")

        asm.loadConstOp(OP_LOAD_CONST_FALSE, rIsTorch)
        asm.loadConstString(s0, torchId)
        asm.jStrictNotEqual(flashModeReg, s0, lblCheckGalleryTint)
        RNFBConfigGuardRewriter.emitCachedConfigCheck(
            asm = asm,
            doc = doc,
            stringIds = stringIds,
            r0 = s0,
            r1 = s1,
            r2 = s2,
            configKeyId = configKeyId,
            onTrue = lblTorchTint,
            onFalse = lblCheckGalleryTint,
        )
        asm.bind(lblTorchTint)
        asm.loadConstOp(OP_LOAD_CONST_TRUE, rIsTorch)
        asm.loadConstString(tintReg, blackHexId)
        asm.loadFromEnv(rYellowColor, modEnvReg, colorsModSlot)
        asm.getProp(dst = rYellowColor, obj = rYellowColor, keyScratchReg = s0, stringId = defaultId)
        asm.getProp(dst = rYellowColor, obj = rYellowColor, keyScratchReg = s0, stringId = yellowId)
        asm.jmp(lblBack1)

        asm.bind(lblCheckGalleryTint)
        RNFBConfigGuardRewriter.emitCachedConfigCheck(
            asm = asm,
            doc = doc,
            stringIds = stringIds,
            r0 = s0,
            r1 = s1,
            r2 = s2,
            configKeyId = flashGalleryKeyId,
            onTrue = lblGalleryTint,
            onFalse = lblBack1,
        )
        asm.bind(lblGalleryTint)
        asm.loadFromEnv(tintReg, modEnvReg, colorsModSlot)
        asm.getProp(dst = tintReg, obj = tintReg, keyScratchReg = s0, stringId = defaultId)
        asm.getProp(dst = tintReg, obj = tintReg, keyScratchReg = s0, stringId = whiteId)

        asm.bind(lblBack1)
        val back1Off = asm.pc
        asm.emitByte(OP_JMP_LONG)
        asm.emitI32Le(resume1Pc - back1Off)

        // Trampoline 1b (at icFlashSmallJoinPc): swap ic_flash_small -> ic_photo_library when gallery swap is active & torch is off.
        val trampIconPc = asm.pc
        val lblGalleryIcon = asm.createLabel("cofbGalleryIcon")
        val lblBackIcon = asm.createLabel("cofbBackIcon")
        asm.loadConstString(s0, torchId)
        asm.jStrictEqual(flashModeReg, s0, lblBackIcon)
        RNFBConfigGuardRewriter.emitCachedConfigCheck(
            asm = asm,
            doc = doc,
            stringIds = stringIds,
            r0 = s0,
            r1 = s1,
            r2 = s2,
            configKeyId = flashGalleryKeyId,
            onTrue = lblGalleryIcon,
            onFalse = lblBackIcon,
        )
        asm.bind(lblGalleryIcon)
        asm.loadConstString(icFlashSmallReg, icPhotoLibraryId)
        asm.bind(lblBackIcon)
        val backIconOff = asm.pc
        asm.emitByte(OP_JMP_LONG)
        asm.emitI32Le(resumeIconPc - backIconOff)

        // Trampoline 2 (before CameraOverlayButton Call3): attach onLongPress, delayLongPress, active torch pill, and gallery enable.
        val tramp2Pc = asm.pc
        val lblAttach = asm.createLabel("cofbAttach")
        val lblDelay = asm.createLabel("cofbDelay")
        val lblPutDelay = asm.createLabel("cofbPutDelay")
        val lblGalleryProps = asm.createLabel("cofbGalleryProps")
        val lblEnableGalleryBtn = asm.createLabel("cofbEnableGalleryBtn")
        val lblBack2 = asm.createLabel("cofbBack2")

        RNFBConfigGuardRewriter.emitCachedConfigCheck(
            asm = asm,
            doc = doc,
            stringIds = stringIds,
            r0 = s0,
            r1 = s1,
            r2 = s2,
            configKeyId = configKeyId,
            onTrue = lblAttach,
            onFalse = lblGalleryProps,
        )
        asm.bind(lblAttach)
        // onLongPress = onToggleFlash.bind(undefined, "torch")
        asm.getProp(dst = s0, obj = onToggleFlashReg, keyScratchReg = s2, stringId = bindId)
        asm.jmpFalse(s0, lblDelay)
        asm.loadConstOp(OP_LOAD_CONST_UNDEFINED, s2)
        asm.loadConstString(s3, torchId)
        asm.call3(s0, s0, onToggleFlashReg, s2, s3)
        asm.loadConstString(s2, onLongPressId)
        asm.putByVal(btnPropsReg, s2, s0)

        asm.bind(lblDelay)
        // delayLongPress = typeof constants[holdDelayKey] === "number" ? constants[holdDelayKey] : 350
        asm.loadConstString(s2, holdDelayKeyId)
        asm.getByVal(s0, s1, s2)
        asm.typeOf(s2, s0)
        asm.loadConstString(s3, numberId)
        asm.jStrictEqual(s2, s3, lblPutDelay)
        asm.loadConstInt(s0, DEFAULT_HOLD_DELAY_MS)
        asm.bind(lblPutDelay)
        asm.loadConstString(s2, delayLongPressId)
        asm.putByVal(btnPropsReg, s2, s0)

        // If rIsTorch: btnPropsReg.style = { backgroundColor: rYellowColor }
        asm.jmpFalse(rIsTorch, lblGalleryProps)
        asm.newObject(s0)
        asm.loadConstString(s2, backgroundColorId)
        asm.putByVal(s0, s2, rYellowColor)
        asm.loadConstString(s2, styleId)
        asm.putByVal(btnPropsReg, s2, s0)

        asm.bind(lblGalleryProps)
        RNFBConfigGuardRewriter.emitCachedConfigCheck(
            asm = asm,
            doc = doc,
            stringIds = stringIds,
            r0 = s0,
            r1 = s1,
            r2 = s2,
            configKeyId = flashGalleryKeyId,
            onTrue = lblEnableGalleryBtn,
            onFalse = lblBack2,
        )
        asm.bind(lblEnableGalleryBtn)
        asm.loadConstOp(OP_LOAD_CONST_FALSE, s0)
        asm.loadConstString(s2, isDisabledId)
        asm.putByVal(btnPropsReg, s2, s0)

        asm.bind(lblBack2)
        val back2Off = asm.pc
        asm.emitByte(OP_JMP_LONG)
        asm.emitI32Le(resume2Pc - back2Off)

        val finalCode = asm.finish()
        HbcOpcodes.writeU32Le(finalCode, stub1Off + 1, (tramp1Pc - stub1Off).toLong() and 0xffffffffL)
        HbcOpcodes.writeU32Le(finalCode, stubIconOff + 1, (trampIconPc - stubIconOff).toLong() and 0xffffffffL)
        HbcOpcodes.writeU32Le(finalCode, stub2Off + 1, (tramp2Pc - stub2Off).toLong() and 0xffffffffL)

        return HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = orig,
            newCode = finalCode,
            newFrameSize = newFrameSize,
            newHighestReadCacheIndex = maxOf(orig.highestReadCacheIndex, asm.highestReadCacheIndex),
            siteLabel = "${mutation.label}:CameraOverlayFlashButton",
            exceptionHandlerMap = outcome.origToNewPc,
        )
    }

    // =========================================================================
    // SITE 7b: Fallback Flash Button Renderer (fn#54341, isCameraRollEnabled === false)
    // =========================================================================

    private fun patchFallbackFlashButton(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.AlwaysOnTorch,
    ): RelocationResult {
        val orig = RNFBConfigGuardRewriter.findUniqueTarget(
            doc = doc,
            stringIds = stringIds,
            functionName = "",
            requiredStrings = listOf(
                "isCameraRollEnabled",
                "onCameraRollPress",
                "onToggleFlash",
                "flashMode",
                "ic_flash_big_off",
                "ic_flash_big_on",
                "IconButton",
            ),
        )
        require(!orig.overflowed && (orig.flags and FLAG_HAS_DEBUG_INFO) == 0) {
            "Fallback flash button fn#${orig.index} uses unsupported header/debug flags."
        }
        val origCode = doc.copySlice(orig.codeOffset, orig.codeSize)
        val insnPcs = collectInsnPcs(origCode)

        val onToggleFlashId = stringIds.getValue("onToggleFlash")
        val flashModeId = stringIds.getValue("flashMode")
        val flashAvailableId = stringIds.getValue("flashAvailable")
        val goldPrimaryId = stringIds.getValue("GOLD_PRIMARY")
        val whiteId = stringIds.getValue("WHITE")
        val defaultId = stringIds.getValue("default")
        val icFlashBigOnId = stringIds.getValue("ic_flash_big_on")
        val icPhotoLibraryId = stringIds.getValue("ic_photo_library")
        val disabledId = stringIds.getValue("disabled")
        val iconButtonId = stringIds.getValue("IconButton")
        val iconContainerId = stringIds.getValue("iconContainer")
        val torchId = stringIds.getValue("torch")
        val blackHexId = stringIds.getValue("#000000")
        val bindId = stringIds.getValue("bind")
        val onLongPressId = stringIds.getValue("onLongPress")
        val delayLongPressId = stringIds.getValue("delayLongPress")
        val numberId = stringIds.getValue("number")
        val backgroundColorId = stringIds.getValue("backgroundColor")
        val borderRadiusId = stringIds.getValue("borderRadius")
        val styleId = stringIds.getValue("style")
        val configKeyId = stringIds.getValue(mutation.configKey)
        val holdDelayKeyId = stringIds.getValue(mutation.holdDelayValueKey)
        val flashGalleryKeyId = stringIds.getValue(mutation.flashGalleryValueKey)

        var propsReg = -1
        var modEnvReg = -1
        var onToggleFlashReg = -1
        var flashModeReg = -1
        var flashAvailReg = -1
        var colorsModSlot = -1
        var tintReg = -1
        var tintJoinPc = -1
        var iconNameReg = -1
        var iconJoinPc = -1
        var iconBtnCompReg = -1
        var iconBtnPropsReg = -1
        var iconContainerReg = -1
        var iconBtnCallPc = -1

        for (i in insnPcs.indices) {
            val pc = insnPcs[i]
            val op = origCode[pc]
            if (propsReg < 0 && op == OP_LOAD_PARAM && (origCode[pc + 2].toInt() and 0xff) == 1) {
                propsReg = origCode[pc + 1].toInt() and 0xff
            } else if (modEnvReg < 0 && op == OP_GET_ENVIRONMENT && (origCode[pc + 2].toInt() and 0xff) == 0) {
                modEnvReg = origCode[pc + 1].toInt() and 0xff
            }

            val strId = readLoadConstStringId(origCode, pc)
            if (strId == icFlashBigOnId && iconJoinPc < 0) {
                iconNameReg = origCode[pc + 1].toInt() and 0xff
                iconJoinPc = pc + HbcOpcodes.stepInstruction(origCode, pc, origCode.size)
            }

            val g = HbcDecoder.decodeGetById(origCode, pc)
            if (g != null) {
                when (g.stringId) {
                    onToggleFlashId -> if (g.objReg == propsReg) onToggleFlashReg = g.dstReg
                    flashModeId -> if (g.objReg == propsReg) flashModeReg = g.dstReg
                    flashAvailableId -> if (g.objReg == propsReg) flashAvailReg = g.dstReg
                    goldPrimaryId -> {
                        tintReg = g.dstReg
                        tintJoinPc = pc + g.len
                        for (j in i - 1 downTo maxOf(0, i - 3)) {
                            val load = HbcDecoder.decodeLoadFromEnvironment(origCode, insnPcs[j])
                            if (load != null && load.envReg == modEnvReg) {
                                colorsModSlot = load.slot
                                break
                            }
                        }
                    }
                    iconButtonId -> iconBtnCompReg = g.dstReg
                    iconContainerId -> if (iconBtnPropsReg >= 0 && iconBtnCallPc < 0) iconContainerReg = g.dstReg
                }
            } else if (iconBtnCompReg >= 0 && iconBtnPropsReg < 0 && op == OP_NEW_OBJECT) {
                iconBtnPropsReg = origCode[pc + 1].toInt() and 0xff
            } else if (iconBtnCompReg >= 0 && iconBtnPropsReg >= 0 && iconBtnCallPc < 0 && op == OP_CALL3 &&
                (origCode[pc + 4].toInt() and 0xff) == iconBtnCompReg &&
                (origCode[pc + 5].toInt() and 0xff) == iconBtnPropsReg
            ) {
                iconBtnCallPc = pc
            }
        }
        require(
            modEnvReg >= 0 && onToggleFlashReg >= 0 && flashModeReg >= 0 && flashAvailReg >= 0 &&
                colorsModSlot >= 0 && tintReg >= 0 && tintJoinPc > 0 && iconNameReg >= 0 &&
                iconJoinPc > 0 && iconBtnPropsReg >= 0 && iconContainerReg >= 0 && iconBtnCallPc > 0,
        ) {
            "Could not extract all dynamic anchors in fallback flash button fn#${orig.index}."
        }

        // Allocate 6 fresh registers: rIsTorch, rGoldColor, s0, s1, s2, s3.
        val maxExisting = maxReferencedReg(origCode, orig.frameSize)
        val rIsTorch = maxExisting + 1
        val rGoldColor = maxExisting + 2
        val s0 = maxExisting + 3
        val s1 = maxExisting + 4
        val s2 = maxExisting + 5
        val s3 = maxExisting + 6
        val newFrameSize = maxOf(orig.frameSize, s3 + 1 + CALL3_OUTGOING_SLOTS)
        require(newFrameSize <= MAX_SMALL_FRAME_SIZE) {
            "Fallback flash button frameSize=$newFrameSize exceeds small header limit."
        }

        val outcome = insertMultipleAndAdjustJumps(
            origCode = origCode,
            insertions = listOf(
                InsertionSite(tintJoinPc, byteArrayOf(OP_JMP_LONG, 0, 0, 0, 0), redirectTargetsAtInsertOff = true),
                InsertionSite(iconJoinPc, byteArrayOf(OP_JMP_LONG, 0, 0, 0, 0), redirectTargetsAtInsertOff = true),
                InsertionSite(iconBtnCallPc, byteArrayOf(OP_JMP_LONG, 0, 0, 0, 0), redirectTargetsAtInsertOff = false),
            ),
            label = "${mutation.label}:FallbackFlashButton",
        )
        val body = outcome.code
        val stub1Off = outcome.insertedAtPc.getValue(tintJoinPc)
        val resume1Pc = outcome.origToNewPc.getValue(tintJoinPc)
        val stub2Off = outcome.insertedAtPc.getValue(iconJoinPc)
        val resume2Pc = outcome.origToNewPc.getValue(iconJoinPc)
        val stub3Off = outcome.insertedAtPc.getValue(iconBtnCallPc)
        val resume3Pc = outcome.origToNewPc.getValue(iconBtnCallPc)

        val baseCache = maxOf(orig.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(body)) + 1
        val asm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = body.size + 720)
        asm.emitRaw(body)

        // Trampoline 1 (at tintJoinPc): compute rIsTorch, set tintReg="#000000" for torch or Colors.WHITE for gallery swap.
        val tramp1Pc = asm.pc
        val lblTorchTint = asm.createLabel("ffbTorchTint")
        val lblCheckGalleryTint = asm.createLabel("ffbCheckGalleryTint")
        val lblGalleryTint = asm.createLabel("ffbGalleryTint")
        val lblBack1 = asm.createLabel("ffbBack1")

        asm.loadConstOp(OP_LOAD_CONST_FALSE, rIsTorch)
        asm.jmpFalse(flashAvailReg, lblCheckGalleryTint)
        asm.loadConstString(s0, torchId)
        asm.jStrictNotEqual(flashModeReg, s0, lblCheckGalleryTint)
        RNFBConfigGuardRewriter.emitCachedConfigCheck(
            asm = asm,
            doc = doc,
            stringIds = stringIds,
            r0 = s0,
            r1 = s1,
            r2 = s2,
            configKeyId = configKeyId,
            onTrue = lblTorchTint,
            onFalse = lblCheckGalleryTint,
        )
        asm.bind(lblTorchTint)
        asm.loadConstOp(OP_LOAD_CONST_TRUE, rIsTorch)
        asm.loadConstString(tintReg, blackHexId)
        asm.loadFromEnv(rGoldColor, modEnvReg, colorsModSlot)
        asm.getProp(dst = rGoldColor, obj = rGoldColor, keyScratchReg = s0, stringId = defaultId)
        asm.getProp(dst = rGoldColor, obj = rGoldColor, keyScratchReg = s0, stringId = goldPrimaryId)
        asm.jmp(lblBack1)

        asm.bind(lblCheckGalleryTint)
        RNFBConfigGuardRewriter.emitCachedConfigCheck(
            asm = asm,
            doc = doc,
            stringIds = stringIds,
            r0 = s0,
            r1 = s1,
            r2 = s2,
            configKeyId = flashGalleryKeyId,
            onTrue = lblGalleryTint,
            onFalse = lblBack1,
        )
        asm.bind(lblGalleryTint)
        asm.loadFromEnv(tintReg, modEnvReg, colorsModSlot)
        asm.getProp(dst = tintReg, obj = tintReg, keyScratchReg = s0, stringId = defaultId)
        asm.getProp(dst = tintReg, obj = tintReg, keyScratchReg = s0, stringId = whiteId)

        asm.bind(lblBack1)
        val back1Off = asm.pc
        asm.emitByte(OP_JMP_LONG)
        asm.emitI32Le(resume1Pc - back1Off)

        // Trampoline 2 (at iconJoinPc): when rIsTorch -> ic_flash_big_on; else if gallery swap -> ic_photo_library.
        val tramp2Pc = asm.pc
        val lblNotTorchIcon = asm.createLabel("ffbNotTorchIcon")
        val lblGalleryIcon = asm.createLabel("ffbGalleryIcon")
        val lblBack2 = asm.createLabel("ffbBack2")
        asm.jmpFalse(rIsTorch, lblNotTorchIcon)
        asm.loadConstString(iconNameReg, icFlashBigOnId)
        asm.jmp(lblBack2)
        asm.bind(lblNotTorchIcon)
        RNFBConfigGuardRewriter.emitCachedConfigCheck(
            asm = asm,
            doc = doc,
            stringIds = stringIds,
            r0 = s0,
            r1 = s1,
            r2 = s2,
            configKeyId = flashGalleryKeyId,
            onTrue = lblGalleryIcon,
            onFalse = lblBack2,
        )
        asm.bind(lblGalleryIcon)
        asm.loadConstString(iconNameReg, icPhotoLibraryId)
        asm.bind(lblBack2)
        val back2Off = asm.pc
        asm.emitByte(OP_JMP_LONG)
        asm.emitI32Le(resume2Pc - back2Off)

        // Trampoline 3 (before IconButton Call3): attach onLongPress, delayLongPress, active pill style, and gallery enable.
        val tramp3Pc = asm.pc
        val lblAttach = asm.createLabel("ffbAttach")
        val lblDelay = asm.createLabel("ffbDelay")
        val lblPutDelay = asm.createLabel("ffbPutDelay")
        val lblGalleryProps = asm.createLabel("ffbGalleryProps")
        val lblEnableGalleryBtn = asm.createLabel("ffbEnableGalleryBtn")
        val lblBack3 = asm.createLabel("ffbBack3")

        RNFBConfigGuardRewriter.emitCachedConfigCheck(
            asm = asm,
            doc = doc,
            stringIds = stringIds,
            r0 = s0,
            r1 = s1,
            r2 = s2,
            configKeyId = configKeyId,
            onTrue = lblAttach,
            onFalse = lblGalleryProps,
        )
        asm.bind(lblAttach)
        asm.getProp(dst = s0, obj = onToggleFlashReg, keyScratchReg = s2, stringId = bindId)
        asm.jmpFalse(s0, lblDelay)
        asm.loadConstOp(OP_LOAD_CONST_UNDEFINED, s2)
        asm.loadConstString(s3, torchId)
        asm.call3(s0, s0, onToggleFlashReg, s2, s3)
        asm.loadConstString(s2, onLongPressId)
        asm.putByVal(iconBtnPropsReg, s2, s0)

        asm.bind(lblDelay)
        asm.loadConstString(s2, holdDelayKeyId)
        asm.getByVal(s0, s1, s2)
        asm.typeOf(s2, s0)
        asm.loadConstString(s3, numberId)
        asm.jStrictEqual(s2, s3, lblPutDelay)
        asm.loadConstInt(s0, DEFAULT_HOLD_DELAY_MS)
        asm.bind(lblPutDelay)
        asm.loadConstString(s2, delayLongPressId)
        asm.putByVal(iconBtnPropsReg, s2, s0)

        // If rIsTorch: style = [styles.iconContainer, { backgroundColor: Colors.GOLD_PRIMARY, borderRadius: 24 }]
        asm.jmpFalse(rIsTorch, lblGalleryProps)
        asm.newObject(s0)
        asm.loadConstString(s2, backgroundColorId)
        asm.putByVal(s0, s2, rGoldColor)
        asm.loadConstInt(s3, FALLBACK_PILL_BORDER_RADIUS)
        asm.loadConstString(s2, borderRadiusId)
        asm.putByVal(s0, s2, s3)
        asm.newArray(s1, 2)
        asm.putOwnByIndex(s1, iconContainerReg, 0)
        asm.putOwnByIndex(s1, s0, 1)
        asm.loadConstString(s2, styleId)
        asm.putByVal(iconBtnPropsReg, s2, s1)

        asm.bind(lblGalleryProps)
        RNFBConfigGuardRewriter.emitCachedConfigCheck(
            asm = asm,
            doc = doc,
            stringIds = stringIds,
            r0 = s0,
            r1 = s1,
            r2 = s2,
            configKeyId = flashGalleryKeyId,
            onTrue = lblEnableGalleryBtn,
            onFalse = lblBack3,
        )
        asm.bind(lblEnableGalleryBtn)
        asm.loadConstOp(OP_LOAD_CONST_FALSE, s0)
        asm.loadConstString(s2, disabledId)
        asm.putByVal(iconBtnPropsReg, s2, s0)

        asm.bind(lblBack3)
        val back3Off = asm.pc
        asm.emitByte(OP_JMP_LONG)
        asm.emitI32Le(resume3Pc - back3Off)

        val finalCode = asm.finish()
        HbcOpcodes.writeU32Le(finalCode, stub1Off + 1, (tramp1Pc - stub1Off).toLong() and 0xffffffffL)
        HbcOpcodes.writeU32Le(finalCode, stub2Off + 1, (tramp2Pc - stub2Off).toLong() and 0xffffffffL)
        HbcOpcodes.writeU32Le(finalCode, stub3Off + 1, (tramp3Pc - stub3Off).toLong() and 0xffffffffL)

        return HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = orig,
            newCode = finalCode,
            newFrameSize = newFrameSize,
            newHighestReadCacheIndex = maxOf(orig.highestReadCacheIndex, asm.highestReadCacheIndex),
            siteLabel = "${mutation.label}:FallbackFlashButton",
            exceptionHandlerMap = outcome.origToNewPc,
        )
    }

    // =========================================================================
    // MULTI-INSERTION RELOCATOR & SHARED BYTECODE HELPERS
    // =========================================================================

    private data class InsertionSite(
        val origPc: Int,
        val block: ByteArray,
        val redirectTargetsAtInsertOff: Boolean = false,
    )

    private class MultiInsertionOutcome(
        val code: ByteArray,
        val insertedAtPc: Map<Int, Int>,
        val origToNewPc: Map<Int, Int>,
    )

    /**
     * Inserts multiple bytecode blocks at distinct instruction boundaries in one converging pass,
     * adjusting every relative jump in [origCode] and widening any overflowing `Addr8` short jumps
     * to 32-bit `*Long` opcodes automatically.
     */
    private fun insertMultipleAndAdjustJumps(
        origCode: ByteArray,
        insertions: List<InsertionSite>,
        label: String,
    ): MultiInsertionOutcome {
        val sorted = insertions.sortedBy { it.origPc }
        for (i in 1 until sorted.size) {
            require(sorted[i].origPc > sorted[i - 1].origPc) {
                "Duplicate insertion PC +${sorted[i].origPc} in $label."
            }
        }
        val siteByPc = sorted.associateBy { it.origPc }

        data class Insn(val origPc: Int, val raw: ByteArray, val jump: JumpMatch?)

        val insns = ArrayList<Insn>()
        var pos = 0
        while (pos < origCode.size) {
            val len = HbcOpcodes.stepInstruction(origCode, pos, origCode.size)
            val jmp = HbcDecoder.decodeJump(origCode, pos, origCode.size)
            insns.add(Insn(pos, origCode.copyOfRange(pos, pos + len), jmp))
            pos += len
        }

        val widened = BooleanArray(insns.size)
        val newOffsets = IntArray(insns.size)
        val insertedAtPc = HashMap<Int, Int>(sorted.size)

        fun recomputeOffsets(): Map<Int, Int> {
            val origToNew = HashMap<Int, Int>(insns.size + 1)
            insertedAtPc.clear()
            var cursor = 0
            var nextInsIdx = 0
            for (i in insns.indices) {
                val ins = insns[i]
                while (nextInsIdx < sorted.size && sorted[nextInsIdx].origPc <= ins.origPc) {
                    val site = sorted[nextInsIdx++]
                    require(site.origPc == ins.origPc) {
                        "Insertion PC +${site.origPc} is not on an instruction boundary in $label."
                    }
                    insertedAtPc[site.origPc] = cursor
                    cursor += site.block.size
                }
                newOffsets[i] = cursor
                origToNew[ins.origPc] = cursor
                cursor += ins.raw.size + if (widened[i]) 3 else 0
            }
            while (nextInsIdx < sorted.size) {
                val site = sorted[nextInsIdx++]
                require(site.origPc == origCode.size) {
                    "Insertion PC +${site.origPc} exceeds code size ${origCode.size} in $label."
                }
                insertedAtPc[site.origPc] = cursor
                cursor += site.block.size
            }
            origToNew[origCode.size] = cursor
            return origToNew
        }

        fun resolvedJumpTarget(origToNew: Map<Int, Int>, targetRelPc: Int): Int {
            val site = siteByPc[targetRelPc]
            if (site != null && site.redirectTargetsAtInsertOff) {
                return insertedAtPc.getValue(targetRelPc)
            }
            return origToNew[targetRelPc]
                ?: throw IllegalArgumentException("Unaligned jump target +$targetRelPc in $label.")
        }

        var origToNew = recomputeOffsets()
        var changed = true
        var guard = 0
        while (changed) {
            require(++guard <= insns.size + 4) { "Jump widening failed to converge in $label." }
            changed = false
            for (i in insns.indices) {
                val jmp = insns[i].jump ?: continue
                if (jmp.isLong || widened[i]) continue
                val newTgt = resolvedJumpTarget(origToNew, jmp.targetRelPc)
                val newRel = newTgt - newOffsets[i]
                if (newRel !in Byte.MIN_VALUE..Byte.MAX_VALUE) {
                    widened[i] = true
                    changed = true
                }
            }
            if (changed) origToNew = recomputeOffsets()
        }

        val totalExtra = sorted.sumOf { it.block.size }
        val out = ByteArrayList(origCode.size + totalExtra + 32)
        var nextInsIdx = 0
        for (i in insns.indices) {
            val ins = insns[i]
            while (nextInsIdx < sorted.size && sorted[nextInsIdx].origPc == ins.origPc) {
                out.addBytes(sorted[nextInsIdx++].block)
            }
            val jmp = ins.jump
            if (jmp == null) {
                out.addBytes(ins.raw)
            } else {
                val newTgt = resolvedJumpTarget(origToNew, jmp.targetRelPc)
                val newRel = newTgt - newOffsets[i]
                if (jmp.isLong) {
                    out.addByte(ins.raw[0])
                    out.addI32Le(newRel)
                    if (ins.raw.size > 5) out.addBytes(ins.raw, 5, ins.raw.size - 5)
                } else if (widened[i]) {
                    out.addByte(HbcOpcodes.widenJumpOpcode(ins.raw[0]))
                    out.addI32Le(newRel)
                    if (ins.raw.size > 2) out.addBytes(ins.raw, 2, ins.raw.size - 2)
                } else {
                    out.addByte(ins.raw[0])
                    out.addByte(newRel)
                    if (ins.raw.size > 2) out.addBytes(ins.raw, 2, ins.raw.size - 2)
                }
            }
        }
        while (nextInsIdx < sorted.size) {
            out.addBytes(sorted[nextInsIdx++].block)
        }
        return MultiInsertionOutcome(
            code = out.toByteArray(),
            insertedAtPc = HashMap(insertedAtPc),
            origToNewPc = origToNew,
        )
    }

    private data class ScratchQuad(
        val r0: Int,
        val r1: Int,
        val r2: Int,
        val r3: Int,
        val newFrameSize: Int,
    )

    private fun allocateFreshScratchRegs(
        orig: FunctionMeta,
        origCode: ByteArray,
        count: Int,
        callSlots: Int,
    ): ScratchQuad {
        require(count == 4)
        val base = maxReferencedReg(origCode, orig.frameSize) + 1
        val newFrameSize = maxOf(orig.frameSize, base + count + callSlots)
        require(newFrameSize <= MAX_SMALL_FRAME_SIZE) {
            "Expanded frameSize=$newFrameSize for fn#${orig.index} exceeds SmallFuncHeader limit ($MAX_SMALL_FRAME_SIZE)."
        }
        return ScratchQuad(base, base + 1, base + 2, base + 3, newFrameSize)
    }

    private fun maxReferencedReg(origCode: ByteArray, frameSize: Int): Int {
        var maxReg = -1
        var pos = 0
        while (pos < origCode.size) {
            val access = HbcOpcodes.instructionRegAccess(origCode, pos, origCode.size)
            for (r in access.writes) if (r > maxReg) maxReg = r
            for (r in access.reads) if (r > maxReg) maxReg = r
            pos += HbcOpcodes.stepInstruction(origCode, pos, origCode.size)
        }
        return if (maxReg >= 0) minOf(maxReg, (frameSize - 1).coerceAtLeast(0)) else (frameSize - 1).coerceAtLeast(0)
    }

    private fun emitSetProp(
        asm: HbcAssembler,
        objReg: Int,
        keyScratchReg: Int,
        valScratchReg: Int,
        stringId: Int,
        emitVal: (Int) -> Unit,
    ) {
        asm.loadConstString(keyScratchReg, stringId)
        emitVal(valScratchReg)
        asm.putByVal(objReg, keyScratchReg, valScratchReg)
    }

    private fun collectInsnPcs(code: ByteArray): IntArray {
        val list = ArrayList<Int>(code.size / 3)
        var pos = 0
        while (pos < code.size) {
            list.add(pos)
            pos += HbcOpcodes.stepInstruction(code, pos, code.size)
        }
        return list.toIntArray()
    }

    private data class StoreEnvMatch(val envReg: Int, val slot: Int, val valReg: Int)

    private fun decodeStoreEnv(code: ByteArray, pos: Int): StoreEnvMatch? = when (code[pos]) {
        OP_STORE_TO_ENVIRONMENT -> if (pos + 4 <= code.size) {
            StoreEnvMatch(
                envReg = code[pos + 1].toInt() and 0xff,
                slot = code[pos + 2].toInt() and 0xff,
                valReg = code[pos + 3].toInt() and 0xff,
            )
        } else null
        OP_STORE_TO_ENVIRONMENT_L -> if (pos + 5 <= code.size) {
            StoreEnvMatch(
                envReg = code[pos + 1].toInt() and 0xff,
                slot = HbcOpcodes.readU16Le(code, pos + 2),
                valReg = code[pos + 4].toInt() and 0xff,
            )
        } else null
        else -> null
    }

    private fun readLoadConstStringId(code: ByteArray, pos: Int): Int? = when (code[pos]) {
        OP_LOAD_CONST_STRING -> if (pos + 4 <= code.size) HbcOpcodes.readU16Le(code, pos + 2) else null
        OP_LOAD_CONST_STRING_LONG_INDEX -> if (pos + 6 <= code.size) HbcOpcodes.readI32Le(code, pos + 2) else null
        else -> null
    }

    private fun readBinaryJumpRegs(code: ByteArray, pos: Int): Pair<Int, Int> {
        val op = code[pos]
        return if (HbcOpcodes.isShortJumpOpcode(op)) {
            (code[pos + 2].toInt() and 0xff) to (code[pos + 3].toInt() and 0xff)
        } else {
            (code[pos + 5].toInt() and 0xff) to (code[pos + 6].toInt() and 0xff)
        }
    }

    private fun collectClosures(code: ByteArray, generatorsOnly: Boolean?): List<Int> {
        val out = ArrayList<Int>()
        var pos = 0
        while (pos < code.size) {
            HbcDecoder.decodeCreateClosure(code, pos, code.size, generatorsOnly = generatorsOnly)?.let {
                out.add(it.funcIdx)
            }
            pos += HbcOpcodes.stepInstruction(code, pos, code.size)
        }
        return out
    }

    private fun hasLoadFromEnvSlot(code: ByteArray, envLevel: Int, targetSlot: Int): Boolean {
        var envReg = -1
        var pos = 0
        while (pos < code.size) {
            val op = code[pos]
            if (op == OP_GET_ENVIRONMENT && (code[pos + 2].toInt() and 0xff) == envLevel) {
                envReg = code[pos + 1].toInt() and 0xff
            } else {
                val load = HbcDecoder.decodeLoadFromEnvironment(code, pos)
                if (load != null && load.envReg == envReg && load.slot == targetSlot) return true
            }
            pos += HbcOpcodes.stepInstruction(code, pos, code.size)
        }
        return false
    }

    private fun findEnvLevelLoadingSlot(code: ByteArray, targetSlot: Int): Int {
        val regToLevel = HashMap<Int, Int>()
        var pos = 0
        while (pos < code.size) {
            val op = code[pos]
            if (op == OP_GET_ENVIRONMENT) {
                regToLevel[code[pos + 1].toInt() and 0xff] = code[pos + 2].toInt() and 0xff
            } else {
                val load = HbcDecoder.decodeLoadFromEnvironment(code, pos)
                if (load != null && load.slot == targetSlot) {
                    regToLevel[load.envReg]?.let { return it }
                }
            }
            pos += HbcOpcodes.stepInstruction(code, pos, code.size)
        }
        return -1
    }

    private fun findFirstEnv0LoadSlot(code: ByteArray): Int {
        var env0Reg = -1
        var pos = 0
        while (pos < code.size) {
            val op = code[pos]
            if (op == OP_GET_ENVIRONMENT && (code[pos + 2].toInt() and 0xff) == 0) {
                env0Reg = code[pos + 1].toInt() and 0xff
            } else {
                val load = HbcDecoder.decodeLoadFromEnvironment(code, pos)
                if (load != null && load.envReg == env0Reg) return load.slot
            }
            pos += HbcOpcodes.stepInstruction(code, pos, code.size)
        }
        return -1
    }

    private fun findTrailingRetPc(code: ByteArray): Int {
        var lastRet = -1
        var pos = 0
        while (pos < code.size) {
            val op = code[pos]
            val len = HbcOpcodes.stepInstruction(code, pos, code.size)
            if (op == OP_RET && pos + len == code.size) {
                lastRet = pos
            }
            pos += len
        }
        return lastRet
    }
}
