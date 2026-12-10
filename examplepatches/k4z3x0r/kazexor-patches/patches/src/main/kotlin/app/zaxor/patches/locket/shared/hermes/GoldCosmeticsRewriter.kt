/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/shared/hermes/GoldCosmeticsRewriter.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Gold avatar ring & self-only Gold heart badge rewriters

package app.zaxor.patches.locket.shared.hermes

import app.zaxor.patches.locket.shared.hermes.HbcDocument.Companion.FLAG_HAS_DEBUG_INFO
import app.zaxor.patches.locket.shared.hermes.HbcDocument.Companion.FLAG_HAS_EXCEPTION_HANDLER
import app.zaxor.patches.locket.shared.hermes.HbcDocument.Companion.MAX_SMALL_FRAME_SIZE
import app.zaxor.patches.locket.shared.hermes.HbcOpcodes.CALL2_OUTGOING_SLOTS
import app.zaxor.patches.locket.shared.hermes.HbcOpcodes.OP_JMP_LONG
import app.zaxor.patches.locket.shared.hermes.HbcOpcodes.OP_JMP_TRUE
import app.zaxor.patches.locket.shared.hermes.HbcOpcodes.OP_JMP_TRUE_LONG
import app.zaxor.patches.locket.shared.hermes.HbcOpcodes.OP_RET

internal object GoldCosmeticsRewriter {

    fun applyForceGoldAvatarRing(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.ForceGoldAvatarRing,
    ): RelocationResult {
        val requiredIds = listOf(
            stringIds.getValue("OUTER_CIRCLE_SIZE_VARIANTS"),
            stringIds.getValue("withBorderInGold"),
            stringIds.getValue("DEFAULT_BORDER_COLOR"),
            stringIds.getValue("YELLOW"),
        )
        val candidates = doc.functionsNamed(stringIds.getValue("getDynamicStyles"))
            .filter { HbcDecoder.containsAllStringRefs(doc, it, requiredIds) }
        require(candidates.size == 1) {
            "Expected 1 AvatarV2 getDynamicStyles function, found ${candidates.size}."
        }
        val fn = candidates.single()
        require(!fn.overflowed) { "AvatarV2 getDynamicStyles unexpectedly uses overflowed header." }
        require((fn.flags and FLAG_HAS_EXCEPTION_HANDLER) == 0) {
            "AvatarV2 getDynamicStyles unexpectedly carries exception handlers."
        }
        require((fn.flags and FLAG_HAS_DEBUG_INFO) == 0) {
            "AvatarV2 getDynamicStyles unexpectedly carries debug info."
        }

        val origCode = doc.copySlice(fn.codeOffset, fn.codeSize)
        val defaultBorderId = stringIds.getValue("DEFAULT_BORDER_COLOR")
        val yellowId = stringIds.getValue("YELLOW")
        val configKeyId = stringIds.getValue(mutation.configKey)

        var insertOff = -1
        var origYellowTarget = -1
        var matchCount = 0

        var pos = 0
        while (pos < origCode.size) {
            val insLen = HbcOpcodes.stepInstruction(origCode, pos, origCode.size)
            val op = origCode[pos]
            if (op == OP_JMP_TRUE || op == OP_JMP_TRUE_LONG) {
                val jmp = HbcDecoder.decodeJump(origCode, pos, origCode.size)
                if (jmp != null && jmp.targetRelPc > pos && jmp.targetRelPc < origCode.size) {
                    val yellowEnd = minOf(origCode.size, jmp.targetRelPc + 32)
                    if (HbcDecoder.containsAllStringRefs(origCode, listOf(defaultBorderId), pos + jmp.len, jmp.targetRelPc) &&
                        HbcDecoder.containsAllStringRefs(origCode, listOf(yellowId), jmp.targetRelPc, yellowEnd)
                    ) {
                        matchCount++
                        insertOff = pos
                        origYellowTarget = jmp.targetRelPc
                    }
                }
            }
            pos += insLen
        }
        require(matchCount == 1 && insertOff >= 0 && origYellowTarget > insertOff) {
            "Expected 1 withBorderInGold -> YELLOW branch in getDynamicStyles, found $matchCount."
        }

        // Keep frameSize unchanged (getDynamicStyles contains CallBuiltin) by reusing 3 dead regs
        // strictly below Call2's outgoing StackFrameLayout (`frameSize - 8`).
        val safeLimit = (fn.frameSize - CALL2_OUTGOING_SLOTS).coerceAtLeast(0)
        val freeRegs = HbcDecoder.findUnusedRegistersInRange(
            code = origCode,
            hasExceptionHandlers = false,
            fromRelPc = insertOff,
            maxLocalRegs = safeLimit,
            count = 3,
            excluded = emptySet(),
        )
        val (r0, r1, r2) = freeRegs

        // Insert a compact 5-byte JmpLong trampoline at insertOff so nearby short branches stay intact,
        // using InsertionOutcome's exact PC map so pre-insert jump widening never skews offsets.
        val jumpStub = byteArrayOf(OP_JMP_LONG, 0, 0, 0, 0)
        val insertion = HbcRelocator.insertAndAdjustJumpsWithMap(
            origCode = origCode,
            insertOff = insertOff,
            insertedBlock = jumpStub,
            label = "getDynamicStyles",
            redirectTargetsAtInsertOff = true,
        )
        val bodyWithStub = insertion.code
        val stubOff = insertion.insertedAtPc
        val trampolineOff = bodyWithStub.size
        HbcOpcodes.writeU32Le(bodyWithStub, stubOff + 1, (trampolineOff - stubOff).toLong() and 0xffffffffL)

        val shiftedOrigJmp = insertion.origToNewPc.getValue(insertOff)
        val shiftedYellowTarget = insertion.origToNewPc.getValue(origYellowTarget)

        val baseCache = maxOf(fn.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(origCode)) + 1
        val asm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = bodyWithStub.size + 160)
        asm.emitRaw(bodyWithStub)

        val lblGold = asm.createLabel("gold")
        val lblFallback = asm.createLabel("fallback")

        RNFBConfigGuardRewriter.emitCachedConfigCheck(
            asm = asm,
            doc = doc,
            stringIds = stringIds,
            r0 = r0,
            r1 = r1,
            r2 = r2,
            configKeyId = configKeyId,
            onTrue = lblGold,
            onFalse = lblFallback,
        )

        // Jump back into shifted YELLOW branch or original JmpTrue instruction.
        asm.bind(lblGold)
        val goldJmpOff = asm.pc
        asm.emitByte(OP_JMP_LONG)
        asm.emitI32Le(shiftedYellowTarget - goldJmpOff)

        asm.bind(lblFallback)
        val fallJmpOff = asm.pc
        asm.emitByte(OP_JMP_LONG)
        asm.emitI32Le(shiftedOrigJmp - fallJmpOff)

        return HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = fn,
            newCode = asm.finish(),
            newFrameSize = fn.frameSize,
            newHighestReadCacheIndex = maxOf(fn.highestReadCacheIndex, asm.highestReadCacheIndex),
            siteLabel = mutation.label,
        )
    }

    fun applyForceSelfGoldBadge(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.ForceSelfGoldBadge,
    ): RelocationResult {
        val currentUserId = stringIds.getValue("currentUser")
        val mutateUserId = stringIds.getValue("mutateUser")
        val updateCurrentUserId = stringIds.getValue("updateCurrentUser")
        val requiredIds = listOf(currentUserId, mutateUserId, updateCurrentUserId)

        val candidates = doc.functionsNamed(stringIds.getValue(""))
            .filter { HbcDecoder.containsAllStringRefs(doc, it, requiredIds) }
        require(candidates.size == 1) {
            "Expected 1 CurrentUserProvider memo factory matching (currentUser, mutateUser, updateCurrentUser), found ${candidates.size}."
        }
        val orig = candidates.single()
        require(!orig.overflowed) { "CurrentUserProvider memo factory fn#${orig.index} unexpectedly uses overflowed header." }
        require((orig.flags and FLAG_HAS_EXCEPTION_HANDLER) == 0) {
            "CurrentUserProvider memo factory fn#${orig.index} unexpectedly carries exception handlers."
        }
        require((orig.flags and FLAG_HAS_DEBUG_INFO) == 0) {
            "CurrentUserProvider memo factory fn#${orig.index} unexpectedly carries debug info."
        }

        val origCode = doc.copySlice(orig.codeOffset, orig.codeSize)
        require(origCode.size >= 2 && origCode[origCode.size - 2] == OP_RET) {
            "CurrentUserProvider memo factory fn#${orig.index} does not terminate with OP_RET."
        }

        val retReg = origCode[origCode.size - 1].toInt() and 0xff
        val configKeyId = stringIds.getValue(mutation.configKey)
        val objectStrId = stringIds.getValue("Object")
        val assignStrId = stringIds.getValue("assign")
        val badgeStrId = stringIds.getValue("badge")
        val badgeValueStrId = stringIds.getValue(mutation.badgeValue)

        // Uses r0..r5 (6 locals) + Call3 (9 outgoing StackFrameLayout slots) = frameSize >= 15.
        val newFrameSize = maxOf(orig.frameSize, 6 + CALL2_OUTGOING_SLOTS + 1)
        require(newFrameSize <= MAX_SMALL_FRAME_SIZE) {
            "Relocated CurrentUserProvider memo factory frameSize ($newFrameSize) exceeds SmallFuncHeader max."
        }

        val baseCache = maxOf(orig.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(origCode)) + 1
        val asm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = origCode.size + 220)

        // Original memo body without trailing Ret.
        asm.emitRaw(origCode, 0, origCode.size - 2)

        val lblApply = asm.createLabel("applyBadge")
        val lblDone = asm.createLabel("done")

        // r3 = memo result, r4 = result.currentUser; bail early if null/undefined.
        asm.mov(3, retReg)
        asm.getProp(dst = 4, obj = 3, keyScratchReg = 5, stringId = currentUserId)
        asm.jmpFalse(4, lblDone)

        RNFBConfigGuardRewriter.emitCachedConfigCheck(
            asm = asm,
            doc = doc,
            stringIds = stringIds,
            r0 = 0,
            r1 = 1,
            r2 = 2,
            configKeyId = configKeyId,
            onTrue = lblApply,
            onFalse = lblDone,
        )

        // Clone currentUser via Object.assign({}, currentUser), set badge = "locket_gold", update memo.
        asm.bind(lblApply)
        asm.getGlobalObject(0)
        asm.getProp(dst = 1, obj = 0, keyScratchReg = 5, stringId = objectStrId)
        asm.jmpFalse(1, lblDone)
        asm.getProp(dst = 2, obj = 1, keyScratchReg = 5, stringId = assignStrId)
        asm.jmpFalse(2, lblDone)

        asm.newObject(5)
        asm.call3(dst = 4, callee = 2, thisArg = 1, arg0 = 5, arg1 = 4)

        asm.loadConstString(5, badgeStrId)
        asm.loadConstString(0, badgeValueStrId)
        asm.putByVal(obj = 4, keyReg = 5, valReg = 0)

        asm.loadConstString(5, currentUserId)
        asm.putByVal(obj = 3, keyReg = 5, valReg = 4)

        asm.bind(lblDone)
        asm.ret(3)

        return HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = orig,
            newCode = asm.finish(),
            newFrameSize = newFrameSize,
            newHighestReadCacheIndex = maxOf(orig.highestReadCacheIndex, asm.highestReadCacheIndex),
            siteLabel = mutation.label,
        )
    }
}
