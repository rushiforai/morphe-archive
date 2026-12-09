// patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/shared/hermes/CameraEnhancementsRewriter.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Wave-3 camera shutter, facing & async-override HBC v96 rewriters

package io.github.ryuuseiakira.locket.patches.shared.hermes

import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcDocument.Companion.FLAG_HAS_DEBUG_INFO
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_CALL
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_CALL2
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_CATCH
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_GET_BY_ID
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_GET_BY_ID_LONG
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_GET_BY_ID_SHORT
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_JMP_LONG
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_JMP_TRUE
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_JMP_TRUE_LONG
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_CONST_FALSE
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_CONST_STRING
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_CONST_STRING_LONG_INDEX
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_CONST_TRUE
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_RET
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_STRICT_EQ

/**
 * Implements Wave-3 camera/shutter Hermes HBC v96 mutations with 100% dynamic derivation and clean
 * multi-patch composability on shared functions (`captureButtonOnPress` and `Home`):
 *
 * 1. **`BypassCaptureMethodTakePhoto`**: clears the `captureMethod === "takePhoto"` comparison
 *    register inside `captureButtonOnPress` (`?anon_0_`) when `take_photo_api_levels` is active.
 * 2. **`GuardInitialCameraFacing`**: guards `useState("front")` in `Home` behind
 *    `RNFBConfigModule["cameraPosition"]` so **Default back camera** is toggleable at runtime.
 * 3. **`ReturnTrueFromAsyncCaptureOverrides`**: inserts `LoadConstTrue rDst` right before trailing
 *    `Ret rDst` in `applyCaptureOverrides` (preserving exact `frameSize` for its stack-top `Call`).
 * 4. **`FilterSnapshotFallbackCatch`**: redirects only the inner `takeSnapshot` catch handler in
 *    `captureButtonOnPress` to a filter that falls back to `capturePhoto` only when
 *    `err?.message === "Camera is not ready for a snapshot"`, routing all other errors to the
 *    shared outer failure handler without firing the shutter a second time.
 */
internal object CameraEnhancementsRewriter {

    fun applyBypassCaptureMethodTakePhoto(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.BypassCaptureMethodTakePhoto,
    ): RelocationResult {
        val fn = RNFBConfigGuardRewriter.findUniqueTarget(
            doc = doc,
            stringIds = stringIds,
            functionName = "?anon_0_",
            requiredStrings = listOf(
                "Camera ref is null in captureButtonOnPress",
                "isApiLevelInRange",
                "captureMethod",
                "takePhoto",
            ),
        )
        require(!fn.overflowed && (fn.flags and FLAG_HAS_DEBUG_INFO) == 0) {
            "captureButtonOnPress fn#${fn.index} uses unsupported header/debug flags."
        }

        val origCode = doc.copySlice(fn.codeOffset, fn.codeSize)
        val captureMethodId = stringIds.getValue("captureMethod")
        val takePhotoId = stringIds.getValue("takePhoto")
        val configKeyId = stringIds.getValue(mutation.configKey)

        // Match: GetById*(rMethod, _, "captureMethod") -> LoadConstString*(rLit, "takePhoto")
        //        -> StrictEq(rCmp, rMethod, rLit) -> JmpTrue*(..., rCmp)
        var insertOff = -1
        var cmpReg = -1
        var pos = 0
        while (pos < origCode.size) {
            val op1 = origCode[pos]
            val step1 = HbcOpcodes.stepInstruction(origCode, pos, origCode.size)
            val isGetMethod = (op1 == OP_GET_BY_ID_SHORT || op1 == OP_GET_BY_ID || op1 == OP_GET_BY_ID_LONG) &&
                HbcDecoder.extractStringId(origCode, pos, origCode.size) == captureMethodId
            if (isGetMethod) {
                val p2 = pos + step1
                if (p2 < origCode.size) {
                    val op2 = origCode[p2]
                    val step2 = HbcOpcodes.stepInstruction(origCode, p2, origCode.size)
                    val isLoadTakePhoto = (op2 == OP_LOAD_CONST_STRING || op2 == OP_LOAD_CONST_STRING_LONG_INDEX) &&
                        HbcDecoder.extractStringId(origCode, p2, origCode.size) == takePhotoId
                    val p3 = p2 + step2
                    if (isLoadTakePhoto && p3 + 4 <= origCode.size && origCode[p3] == OP_STRICT_EQ) {
                        val methodReg = origCode[pos + 1].toInt() and 0xff
                        val litReg = origCode[p2 + 1].toInt() and 0xff
                        val dstReg = origCode[p3 + 1].toInt() and 0xff
                        val lhsReg = origCode[p3 + 2].toInt() and 0xff
                        val rhsReg = origCode[p3 + 3].toInt() and 0xff
                        val matchesOperands = (lhsReg == methodReg && rhsReg == litReg) ||
                            (lhsReg == litReg && rhsReg == methodReg)
                        val p4 = p3 + 4
                        if (matchesOperands && p4 < origCode.size) {
                            val op4 = origCode[p4]
                            val jmpCondReg = when (op4) {
                                OP_JMP_TRUE -> if (p4 + 2 < origCode.size) origCode[p4 + 2].toInt() and 0xff else -1
                                OP_JMP_TRUE_LONG -> if (p4 + 5 < origCode.size) origCode[p4 + 5].toInt() and 0xff else -1
                                else -> -1
                            }
                            if (jmpCondReg == dstReg) {
                                require(insertOff < 0) {
                                    "Ambiguous captureMethod === 'takePhoto' site in fn#${fn.index}."
                                }
                                insertOff = p4
                                cmpReg = dstReg
                            }
                        }
                    }
                }
            }
            pos += step1
        }
        require(insertOff >= 0) {
            "Could not locate captureMethod === 'takePhoto' check in fn#${fn.index}."
        }

        val excHandlers = HbcRelocator.readExceptionHandlers(doc, fn)
        val (s0, s1, s2) = MomentSaveShareRewriter.findDeadLowRegisters(
            code = origCode,
            atPc = insertOff,
            frameSize = fn.frameSize,
            exclude = setOf(cmpReg),
            count = 3,
            exceptionHandlers = excHandlers,
        )

        val jumpStub = byteArrayOf(OP_JMP_LONG, 0, 0, 0, 0)
        val insertion = HbcRelocator.insertAndAdjustJumpsWithMap(
            origCode = origCode,
            insertOff = insertOff,
            insertedBlock = jumpStub,
            label = mutation.label,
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

        val lblOverride = asm.createLabel("clearTakePhoto")
        val lblResume = asm.createLabel("resume")
        RNFBConfigGuardRewriter.emitCachedConfigCheck(
            asm = asm,
            doc = doc,
            stringIds = stringIds,
            r0 = s0,
            r1 = s1,
            r2 = s2,
            configKeyId = configKeyId,
            onTrue = lblOverride,
            onFalse = lblResume,
        )

        asm.bind(lblOverride)
        asm.loadConstOp(OP_LOAD_CONST_FALSE, cmpReg)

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
            siteLabel = mutation.label,
            exceptionHandlerMap = insertion.origToNewPc,
            exceptionHandlerEndMap = insertion.origEndToNewPc,
        )
    }

    fun applyGuardInitialCameraFacing(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.GuardInitialCameraFacing,
    ): RelocationResult {
        val fn = RNFBConfigGuardRewriter.findUniqueTarget(
            doc = doc,
            stringIds = stringIds,
            functionName = "Home",
            requiredStrings = listOf("useCameraDevice", "cameraPosition", "front", "back"),
        )
        require(!fn.overflowed && (fn.flags and FLAG_HAS_DEBUG_INFO) == 0) {
            "Home fn#${fn.index} uses unsupported header/debug flags."
        }

        val origCode = doc.copySlice(fn.codeOffset, fn.codeSize)
        val useStateId = stringIds.getValue("useState")
        val frontId = stringIds.getValue("front")
        val backId = stringIds.getValue("back")
        val configKeyId = stringIds.getValue(mutation.configKey)

        // Match unique: GetById*(calleeReg, _, "useState") + LoadConstString*(argReg, "front") + Call2(dstReg, calleeReg, thisReg, argReg)
        // in either GetById->LoadConstString or LoadConstString->GetById order.
        var callOff = -1
        var dstReg = -1
        var calleeReg = -1
        var thisReg = -1
        var argReg = -1

        val insnPcs = ArrayList<Int>(origCode.size / 3)
        run {
            var p = 0
            while (p < origCode.size) {
                insnPcs.add(p)
                p += HbcOpcodes.stepInstruction(origCode, p, origCode.size)
            }
        }
        for (i in 0 until insnPcs.size - 2) {
            val p0 = insnPcs[i]
            val p1 = insnPcs[i + 1]
            val p2 = insnPcs[i + 2]
            if (origCode[p2] != OP_CALL2 || p2 + 5 > origCode.size) continue

            val cDst = origCode[p2 + 1].toInt() and 0xff
            val cCallee = origCode[p2 + 2].toInt() and 0xff
            val cThis = origCode[p2 + 3].toInt() and 0xff
            val cArg = origCode[p2 + 4].toInt() and 0xff

            fun isUseStateGet(pc: Int): Boolean {
                val op = origCode[pc]
                return (op == OP_GET_BY_ID_SHORT || op == OP_GET_BY_ID || op == OP_GET_BY_ID_LONG) &&
                    (origCode[pc + 1].toInt() and 0xff) == cCallee &&
                    HbcDecoder.extractStringId(origCode, pc, origCode.size) == useStateId
            }

            fun isFrontLoad(pc: Int): Boolean {
                val op = origCode[pc]
                return (op == OP_LOAD_CONST_STRING || op == OP_LOAD_CONST_STRING_LONG_INDEX) &&
                    (origCode[pc + 1].toInt() and 0xff) == cArg &&
                    HbcDecoder.extractStringId(origCode, pc, origCode.size) == frontId
            }

            if ((isUseStateGet(p0) && isFrontLoad(p1)) || (isFrontLoad(p0) && isUseStateGet(p1))) {
                require(callOff < 0) { "Ambiguous useState('front') site in Home fn#${fn.index}." }
                callOff = p2
                dstReg = cDst
                calleeReg = cCallee
                thisReg = cThis
                argReg = cArg
            }
        }
        require(callOff >= 0) {
            "Could not locate useState('front') call in Home fn#${fn.index}."
        }

        // Preserve argReg ('front') untouched! Hermes reuses argReg later in Home for
        // `cameraPosition === 'front'` (flashAvailable & fauxFlash), so mutating argReg in-place
        // hides the front-camera flash button and breaks selfie screen-flash. Replace the 5-byte
        // Call2 in-place with a 5-byte JmpLong to a tail trampoline that calls useState('back')
        // via scratch s0 when active, or useState(argReg) when disabled, then jumps to callOff + 5.
        val excHandlers = HbcRelocator.readExceptionHandlers(doc, fn)
        val (s0, s1, s2) = MomentSaveShareRewriter.findDeadLowRegisters(
            code = origCode,
            atPc = callOff,
            frameSize = fn.frameSize,
            exclude = setOf(dstReg, calleeReg, thisReg, argReg),
            count = 3,
            exceptionHandlers = excHandlers,
        )

        val body = origCode.copyOf()
        val trampolineOff = body.size
        body[callOff] = OP_JMP_LONG
        HbcOpcodes.writeU32Le(body, callOff + 1, (trampolineOff - callOff).toLong() and 0xffffffffL)
        val resumeAfterCallPc = callOff + 5

        val baseCache = maxOf(fn.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(origCode)) + 1
        val asm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = body.size + 160)
        asm.emitRaw(body)

        val lblUseBack = asm.createLabel("useBack")
        val lblUseFront = asm.createLabel("useFront")
        val lblResume = asm.createLabel("resume")
        RNFBConfigGuardRewriter.emitCachedConfigCheck(
            asm = asm,
            doc = doc,
            stringIds = stringIds,
            r0 = s0,
            r1 = s1,
            r2 = s2,
            configKeyId = configKeyId,
            onTrue = lblUseBack,
            onFalse = lblUseFront,
        )

        asm.bind(lblUseBack)
        asm.loadConstString(s0, backId)
        asm.call2(dstReg, calleeReg, thisReg, s0)
        asm.jmp(lblResume)

        asm.bind(lblUseFront)
        asm.call2(dstReg, calleeReg, thisReg, argReg)

        asm.bind(lblResume)
        val backOff = asm.pc
        asm.emitByte(OP_JMP_LONG)
        asm.emitI32Le(resumeAfterCallPc - backOff)

        return HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = fn,
            newCode = asm.finish(),
            newFrameSize = fn.frameSize,
            newHighestReadCacheIndex = maxOf(fn.highestReadCacheIndex, asm.highestReadCacheIndex),
            siteLabel = mutation.label,
        )
    }

    fun applyReturnTrueFromAsyncCaptureOverrides(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.ReturnTrueFromAsyncCaptureOverrides,
    ): RelocationResult {
        val fn = RNFBConfigGuardRewriter.findUniqueTarget(
            doc = doc,
            stringIds = stringIds,
            functionName = "applyCaptureOverrides",
            requiredStrings = listOf("CameraConfig", "setCaptureOverrides"),
        )
        require(!fn.overflowed && (fn.flags and FLAG_HAS_DEBUG_INFO) == 0) {
            "applyCaptureOverrides fn#${fn.index} uses unsupported header/debug flags."
        }

        val origCode = doc.copySlice(fn.codeOffset, fn.codeSize)
        var retOff = -1
        var retReg = -1
        var prevOp: Byte = 0
        var prevDst = -1
        var pos = 0
        while (pos < origCode.size) {
            val op = origCode[pos]
            val step = HbcOpcodes.stepInstruction(origCode, pos, origCode.size)
            if (op == OP_RET && pos + 2 == origCode.size && prevOp == OP_CALL) {
                val r = origCode[pos + 1].toInt() and 0xff
                if (r == prevDst) {
                    retOff = pos
                    retReg = r
                }
            }
            prevOp = op
            prevDst = if (op == OP_CALL && pos + 1 < origCode.size) origCode[pos + 1].toInt() and 0xff else -1
            pos += step
        }
        require(retOff >= 0) {
            "Could not locate trailing Call + Ret in applyCaptureOverrides fn#${fn.index}."
        }

        // Insert LoadConstTrue rDst right before trailing Ret rDst, preserving exact frameSize for stack-top Call.
        val inserted = byteArrayOf(OP_LOAD_CONST_TRUE, retReg.toByte())
        val insertion = HbcRelocator.insertAndAdjustJumpsWithMap(origCode, retOff, inserted, mutation.label)

        return HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = fn,
            newCode = insertion.code,
            newFrameSize = fn.frameSize,
            newHighestReadCacheIndex = fn.highestReadCacheIndex,
            siteLabel = mutation.label,
            exceptionHandlerMap = insertion.origToNewPc,
            exceptionHandlerEndMap = insertion.origEndToNewPc,
        )
    }

    fun applyFilterSnapshotFallbackCatch(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.FilterSnapshotFallbackCatch,
    ): RelocationResult {
        val fn = RNFBConfigGuardRewriter.findUniqueTarget(
            doc = doc,
            stringIds = stringIds,
            functionName = "?anon_0_",
            requiredStrings = listOf(
                "Camera ref is null in captureButtonOnPress",
                "takeSnapshotFallback",
            ),
        )
        require(!fn.overflowed && (fn.flags and FLAG_HAS_DEBUG_INFO) == 0) {
            "captureButtonOnPress fn#${fn.index} uses unsupported header/debug flags."
        }

        val origCode = doc.copySlice(fn.codeOffset, fn.codeSize)
        val excHandlers = HbcRelocator.readExceptionHandlers(doc, fn)
        require(excHandlers.size >= 2) {
            "Expected >= 2 exception handlers in captureButtonOnPress fn#${fn.index}, found ${excHandlers.size}."
        }

        val fallbackStrId = stringIds.getValue("takeSnapshotFallback")
        val messageId = stringIds.getValue("message")
        val notReadyId = stringIds.getValue("Camera is not ready for a snapshot")
        val configKeyId = stringIds.getValue(mutation.configKey)

        // Identify shared outer failure handler target (referenced by >= 2 exception entries, starts with Catch rOuter).
        val targetCounts = excHandlers.groupingBy { it.third }.eachCount()
        val outerCandidates = targetCounts.filterValues { it >= 2 }.keys.toList()
        require(outerCandidates.size == 1) {
            "Expected 1 shared outer catch target in fn#${fn.index}, found ${outerCandidates.size}."
        }
        val outerTarget = outerCandidates.single()
        require(outerTarget + 2 <= origCode.size && origCode[outerTarget] == OP_CATCH) {
            "Outer catch target +$outerTarget in fn#${fn.index} does not start with Catch."
        }
        val rOuter = origCode[outerTarget + 1].toInt() and 0xff

        // Identify the unique inner snapshot handler whose catch block references "takeSnapshotFallback".
        var innerIdx = -1
        for ((idx, triple) in excHandlers.withIndex()) {
            val target = triple.third
            if (target == outerTarget) continue
            if (target + 2 > origCode.size || origCode[target] != OP_CATCH) continue
            val blockEnd = excHandlers.firstOrNull { it.first == target && it.third == outerTarget }?.second
                ?: outerTarget
            if (containsStringRefInRange(origCode, target, blockEnd.coerceAtMost(origCode.size), fallbackStrId)) {
                require(innerIdx < 0) { "Ambiguous inner snapshot catch handler in fn#${fn.index}." }
                innerIdx = idx
            }
        }
        require(innerIdx >= 0) {
            "Could not locate inner takeSnapshotFallback catch handler in fn#${fn.index}."
        }

        val origInnerCatchPc = excHandlers[innerIdx].third
        val rInner = origCode[origInnerCatchPc + 1].toInt() and 0xff
        val origInnerBodyPc = origInnerCatchPc + 2
        val outerBodyPc = outerTarget + 2

        val (s0, s1, s2) = MomentSaveShareRewriter.findDeadLowRegistersAtAll(
            code = origCode,
            atPcs = listOf(origInnerBodyPc, outerBodyPc),
            frameSize = fn.frameSize,
            exclude = setOf(rInner, rOuter),
            count = 3,
            exceptionHandlers = excHandlers,
        )

        val baseCache = maxOf(fn.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(origCode)) + 1
        val asm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = origCode.size + 180)
        asm.emitRaw(origCode)

        val filterPc = asm.pc
        asm.catchReg(rInner)

        val lblFilter = asm.createLabel("filterErr")
        val lblRunFallback = asm.createLabel("runFallback")
        val lblRouteOuter = asm.createLabel("routeOuter")

        RNFBConfigGuardRewriter.emitCachedConfigCheck(
            asm = asm,
            doc = doc,
            stringIds = stringIds,
            r0 = s0,
            r1 = s1,
            r2 = s2,
            configKeyId = configKeyId,
            onTrue = lblFilter,
            onFalse = lblRunFallback,
        )

        // Active: only fall back to capturePhoto when err?.message === "Camera is not ready for a snapshot".
        asm.bind(lblFilter)
        asm.jmpFalse(rInner, lblRouteOuter)
        asm.getProp(dst = s0, obj = rInner, keyScratchReg = s1, stringId = messageId)
        asm.loadConstString(s1, notReadyId)
        asm.jStrictEqual(s0, s1, lblRunFallback)

        // All other snapshot errors skip capturePhoto fallback and route directly to the outer failure handler.
        asm.bind(lblRouteOuter)
        if (rOuter != rInner) {
            asm.mov(rOuter, rInner)
        }
        val toOuterOff = asm.pc
        asm.emitByte(OP_JMP_LONG)
        asm.emitI32Le(outerBodyPc - toOuterOff)

        // Stock fallback path (rInner already populated by Catch at filterPc).
        asm.bind(lblRunFallback)
        val toInnerOff = asm.pc
        asm.emitByte(OP_JMP_LONG)
        asm.emitI32Le(origInnerBodyPc - toInnerOff)

        val updatedHandlers = excHandlers.mapIndexed { idx, triple ->
            if (idx == innerIdx) Triple(triple.first, triple.second, filterPc) else triple
        } + Triple(filterPc + 2, asm.pc, outerTarget)

        return HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = fn,
            newCode = asm.finish(),
            newFrameSize = fn.frameSize,
            newHighestReadCacheIndex = maxOf(fn.highestReadCacheIndex, asm.highestReadCacheIndex),
            siteLabel = mutation.label,
            explicitExceptionHandlers = updatedHandlers,
        )
    }

    private fun containsStringRefInRange(code: ByteArray, start: Int, end: Int, targetStrId: Int): Boolean {
        var pos = start
        while (pos < end) {
            if (HbcDecoder.extractStringId(code, pos, end) == targetStrId) return true
            pos += HbcOpcodes.stepInstruction(code, pos, end)
        }
        return false
    }
}
