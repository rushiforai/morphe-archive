// patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/shared/hermes/CommunityEnhancementsRewriter.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Monthly Rewind 24/7, friend-list @username & camera fallback HBC v96 rewriters
// Adapted with GPL-3.0 attribution from k4z3x0r/kazexor-patches & toidicakhia/morphe-app-patches.

package io.github.ryuuseiakira.locket.patches.shared.hermes

import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcDocument.Companion.FLAG_HAS_DEBUG_INFO
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcDocument.Companion.MAX_SMALL_FRAME_SIZE
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.CALL2_OUTGOING_SLOTS
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.CALL_HEADER_SLOTS
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_DEFINE_OWN_BY_INDEX
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_GET_ENVIRONMENT
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_JMP
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_JMP_FALSE
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_JMP_FALSE_LONG
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_JMP_LONG
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_CONST_NULL
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_CONST_TRUE
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_CONST_UNDEFINED
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_PARAM
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_NEW_ARRAY
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_UNREACHABLE

/**
 * Structured HBC v96 rewriters for community-inspired enhancements integrated into the single-pass
 * [HermesPatcher] session (GPL-3.0 credit: `k4z3x0r/kazexor-patches` and
 * `toidicakhia/morphe-app-patches`):
 *
 * 1. [applyUnlockMonthlyRewind247]: guards `androidWidgetRewindMonthlySchedule()` behind
 *    `RNFBConfigModule[configKey]`, loading a schema-validated 24/7 monthly schedule JSON string
 *    from `RNFBConfigModule[scheduleValueKey]` directly into Locket's own
 *    `RewindScheduleJsonCodec.safeParse(...)` path.
 * 2. [applyShowUsernamesInFriendLists]: structurally locates the `mutualCount !== undefined &&
 *    mutualCount <= 0` short-circuit guard preceding `<LocketText>{username}</LocketText>` inside
 *    `AddFriendFromContact` via [HbcDecoder] (zero raw byte-pattern matching) and rewrites it to
 *    branch straight to the `!!username` check so every friend result renders its `@username`.
 * 3. [applyCapCameraPhotoResolution]: structurally locates `CommonResolutions.UHD_4_3` inside
 *    `usePhotoOutput` via [HbcDecoder.decodeGetById] and rewrites its identifier operand in-place
 *    to `FHD_4_3` (1440x1920), validated with [HbcValidator].
 * 4. [applyFasterPhotoFallback]: structurally locates the `"balanced"` string literal fallback for
 *    `qualityPrioritization` inside `usePhotoOutput` via [HbcDecoder.matchLoadConstString] and
 *    rewrites its string operand in-place to `"speed"`, validated with [HbcValidator].
 */
internal object CommunityEnhancementsRewriter {

    private const val CALL3_OUTGOING_SLOTS = CALL_HEADER_SLOTS + 3 // 9 slots
    private const val MAX_DELETED_MOMENT_UIDS = 2000
    private const val OP_NOT: Byte = 0x0b
    private const val OP_LESS_EQ: Byte = 0x13

    private data class DecodedInsn(val pc: Int, val len: Int)

    /**
     * Guards `androidWidgetRewindMonthlySchedule()` behind `RNFBConfigModule[configKey]`: when
     * active, reads the dynamic 24/7 schedule JSON string from `RNFBConfigModule[scheduleValueKey]`
     * into the `safeParse` argument register, initializes `envReg = GetEnvironment(0)`, and jumps
     * directly into Locket's own `RewindScheduleJsonCodec.safeParse(...)` path.
     */
    fun applyUnlockMonthlyRewind247(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.UnlockMonthlyRewind247,
    ): RelocationResult {
        val orig = RNFBConfigGuardRewriter.findUniqueTarget(
            doc = doc,
            stringIds = stringIds,
            functionName = "androidWidgetRewindMonthlySchedule",
            requiredStrings = listOf("widget_rewind_monthly_schedule", "RewindScheduleJsonCodec", "safeParse"),
        )
        require(!orig.overflowed) {
            "fn#${orig.index} (androidWidgetRewindMonthlySchedule) unexpectedly uses overflowed header."
        }
        require((orig.flags and FLAG_HAS_DEBUG_INFO) == 0) {
            "fn#${orig.index} (androidWidgetRewindMonthlySchedule) unexpectedly carries debug info."
        }

        val origCode = doc.copySlice(orig.codeOffset, orig.codeSize)
        val codecStrId = stringIds.getValue("RewindScheduleJsonCodec")
        val safeParseStrId = stringIds.getValue("safeParse")
        val insns = decodeAll(origCode)

        // Locate LoadFromEnvironment -> GetById(RewindScheduleJsonCodec) -> GetById(safeParse) -> Call2(..., jsonReg).
        var parseStartOffset = -1
        var envReg = -1
        var jsonReg = -1
        for (i in 1 until insns.size - 2) {
            val codecGet = HbcDecoder.decodeGetById(origCode, insns[i].pc) ?: continue
            if (codecGet.stringId != codecStrId) continue

            val loadEnv = HbcDecoder.decodeLoadFromEnvironment(origCode, insns[i - 1].pc)
                ?: throw IllegalArgumentException(
                    "Expected LoadFromEnvironment before RewindScheduleJsonCodec in androidWidgetRewindMonthlySchedule.",
                )
            val safeParseGet = HbcDecoder.decodeGetById(origCode, insns[i + 1].pc)
            require(safeParseGet != null && safeParseGet.stringId == safeParseStrId) {
                "Expected GetById(safeParse) after RewindScheduleJsonCodec in androidWidgetRewindMonthlySchedule."
            }
            val safeParseCall = HbcDecoder.decodeCall(origCode, insns[i + 2].pc)
            require(safeParseCall != null && safeParseCall.argRegs.size >= 2) {
                "Expected Call2 invoking RewindScheduleJsonCodec.safeParse in androidWidgetRewindMonthlySchedule."
            }
            require(parseStartOffset < 0) {
                "Ambiguous RewindScheduleJsonCodec.safeParse site in androidWidgetRewindMonthlySchedule."
            }
            parseStartOffset = insns[i - 1].pc
            envReg = loadEnv.envReg
            jsonReg = safeParseCall.argRegs[1]
        }
        require(parseStartOffset > 0 && envReg >= 0 && jsonReg >= 0) {
            "Could not locate RewindScheduleJsonCodec.safeParse entry in androidWidgetRewindMonthlySchedule."
        }
        require(jsonReg != envReg) {
            "Unexpected register collision between envReg (r$envReg) and safeParse jsonReg (r$jsonReg)."
        }

        val prefixWrites = LinkedHashMap<Int, MutableList<Byte>>()
        for (insn in insns) {
            if (insn.pc >= parseStartOffset) break
            val access = HbcOpcodes.instructionRegAccess(origCode, insn.pc, origCode.size)
            val op = origCode[insn.pc]
            for (r in access.writes) {
                prefixWrites.getOrPut(r) { ArrayList(2) }.add(op)
            }
        }
        val skippedWrites = (prefixWrites.keys + setOf(0, 1, 2)) - setOf(envReg, jsonReg)
        val undefinedRegsToInit = ArrayList<Int>()
        for (r in skippedWrites) {
            if (HbcDecoder.canReadBeforeWrite(origCode, listOf(parseStartOffset), r, orig.frameSize)) {
                val writes = prefixWrites[r]
                val exclusivelyUndefined = !writes.isNullOrEmpty() && writes.all { it == OP_LOAD_CONST_UNDEFINED }
                require(exclusivelyUndefined) {
                    "Skipped prefix in androidWidgetRewindMonthlySchedule writes live register r$r with non-undefined value before safeParse."
                }
                undefinedRegsToInit.add(r)
            }
        }

        val configKeyId = stringIds.getValue(mutation.configKey)
        val scheduleKeyId = stringIds.getValue(mutation.scheduleValueKey)
        val maxUndefReg = undefinedRegsToInit.maxOrNull() ?: -1
        val minNeededFrame = maxOf(3, jsonReg + 1, envReg + 1, maxUndefReg + 1) + CALL2_OUTGOING_SLOTS
        val newFrameSize = maxOf(orig.frameSize, minNeededFrame)
        require(newFrameSize <= MAX_SMALL_FRAME_SIZE) {
            "Guarded androidWidgetRewindMonthlySchedule frameSize ($newFrameSize) exceeds SmallFuncHeader max."
        }
        if (HbcDecoder.containsStackTopCallOp(origCode)) {
            require(newFrameSize == orig.frameSize) {
                "androidWidgetRewindMonthlySchedule contains stack-top call/construct op and cannot change frameSize " +
                    "(${orig.frameSize} -> $newFrameSize)."
            }
        }

        val baseCache = maxOf(orig.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(origCode)) + 1
        val asm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = origCode.size + 180)
        val lblStub = asm.createLabel("rewindStub")
        val lblOrig = asm.createLabel("rewindOrig")
        val lblParse = asm.createLabel("rewindParse")

        RNFBConfigGuardRewriter.emitCachedConfigCheck(
            asm = asm,
            doc = doc,
            stringIds = stringIds,
            r0 = 0,
            r1 = 1,
            r2 = 2,
            configKeyId = configKeyId,
            onTrue = lblStub,
            onFalse = lblOrig,
        )

        // Emit stock origCode contiguously so all internal short jumps inside origCode remain exact.
        asm.bind(lblOrig)
        for (r in 0 until minOf(3, orig.frameSize)) {
            asm.loadConstOp(OP_LOAD_CONST_UNDEFINED, r)
        }
        val prefixLen = asm.pc
        asm.emitRaw(origCode, 0, parseStartOffset)
        asm.bind(lblParse)
        asm.emitRaw(origCode, parseStartOffset, origCode.size - parseStartOffset)

        asm.bind(lblStub)
        // r1 holds cached RNFBConfigModule constants; load dynamic 24/7 JSON string into jsonReg.
        asm.loadConstString(2, scheduleKeyId)
        asm.getByVal(jsonReg, 1, 2)
        asm.jmpFalse(jsonReg, lblOrig)
        // Initialize environment register expected by LoadFromEnvironment at lblParse, plus any undefined-only prefix registers.
        asm.emitRaw(byteArrayOf(OP_GET_ENVIRONMENT, envReg.toByte(), 0x00))
        for (undefReg in undefinedRegsToInit) {
            asm.loadConstOp(OP_LOAD_CONST_UNDEFINED, undefReg)
        }
        asm.jmp(lblParse)

        return HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = orig,
            newCode = asm.finish(),
            newFrameSize = newFrameSize,
            newHighestReadCacheIndex = maxOf(orig.highestReadCacheIndex, asm.highestReadCacheIndex),
            siteLabel = mutation.label,
            exceptionHandlerDelta = prefixLen,
        )
    }

    /**
     * Removes the `mutualCount !== undefined && mutualCount <= 0` guard in `AddFriendFromContact`
     * so every friend search result and contact suggestion displays its `@username` whenever the
     * contact has a truthy `username` field.
     *
     * Locates the exact guard structurally via [HbcDecoder]:
     * 1. Finds the unique `GetById*` loading `"username"` into `usernameReg`.
     * 2. Finds the unique `PutNewOwnById*` storing `usernameReg` into `"children"` (`<LocketText>`).
     * 3. Matches the unique preceding short-circuit chain:
     *    `JmpFalse -> jmp2 ; LessEq boolReg, ... ; JmpFalse(boolReg) -> jmp3 ; Not tmp, usernameReg ;
     *     Not boolReg, tmp ; JmpFalse(boolReg) -> afterRender`.
     * 4. Rewrites the first `JmpFalse` in-place to an unconditional `Jmp` to `Not tmp, usernameReg`
     *    (preserving the earlier `StrictNeq` result used by sibling JSX elements) and validates the
     *    resulting function with [HbcValidator].
     */
    fun applyShowUsernamesInFriendLists(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.ShowUsernamesInFriendLists,
    ): AppliedSite {
        val orig = RNFBConfigGuardRewriter.findUniqueTarget(
            doc = doc,
            stringIds = stringIds,
            functionName = "AddFriendFromContact",
            requiredStrings = listOf("username", "mutualFriendCount", "LocketText", "children"),
        )
        val origCode = doc.copySlice(orig.codeOffset, orig.codeSize)
        val insns = decodeAll(origCode)
        val usernameStrId = stringIds.getValue("username")
        val childrenStrId = stringIds.getValue("children")

        // 1. Locate unique `GetById* usernameReg, ..., "username"`.
        var usernameLoadIdx = -1
        var usernameReg = -1
        for (i in insns.indices) {
            val g = HbcDecoder.decodeGetById(origCode, insns[i].pc) ?: continue
            if (g.stringId == usernameStrId) {
                require(usernameLoadIdx < 0) {
                    "Ambiguous 'username' GetById site in AddFriendFromContact fn#${orig.index}."
                }
                usernameLoadIdx = i
                usernameReg = g.dstReg
            }
        }
        require(usernameLoadIdx >= 0) {
            "Could not locate 'username' property load in AddFriendFromContact fn#${orig.index}."
        }

        // 2. Locate unique `PutNewOwnById* ..., usernameReg, "children"` rendering the username text.
        var childrenPutIdx = -1
        for (i in (usernameLoadIdx + 1) until insns.size) {
            val p = HbcDecoder.decodePutNewOwnById(origCode, insns[i].pc) ?: continue
            if (p.stringId == childrenStrId && p.valReg == usernameReg) {
                require(childrenPutIdx < 0) {
                    "Ambiguous 'children' PutNewOwnById site for username r$usernameReg in AddFriendFromContact fn#${orig.index}."
                }
                childrenPutIdx = i
            }
        }
        require(childrenPutIdx > usernameLoadIdx) {
            "Could not locate <LocketText>{username}</LocketText> children prop in AddFriendFromContact fn#${orig.index}."
        }
        val childrenPutPc = insns[childrenPutIdx].pc

        // 3. Locate the unique `Not tmp, usernameReg ; Not boolReg, tmp ; JmpFalse(boolReg) -> afterRender`
        //    guard chain preceded by `JmpFalse -> jmp2 ; LessEq boolReg ; JmpFalse(boolReg) -> jmp3`.
        var matchedGuardIdx = -1
        var matchedNot1Pc = -1
        for (i in (usernameLoadIdx + 4) until (childrenPutIdx - 2)) {
            val not1Pc = insns[i].pc
            if (origCode[not1Pc] != OP_NOT) continue
            val not1Dst = origCode[not1Pc + 1].toInt() and 0xff
            val not1Src = origCode[not1Pc + 2].toInt() and 0xff
            if (not1Src != usernameReg) continue

            val not2Pc = insns[i + 1].pc
            if (origCode[not2Pc] != OP_NOT) continue
            val boolReg = origCode[not2Pc + 1].toInt() and 0xff
            val not2Src = origCode[not2Pc + 2].toInt() and 0xff
            if (not2Src != not1Dst) continue

            val jmp3Pc = insns[i + 2].pc
            val jmp3 = decodeJmpFalse(origCode, jmp3Pc) ?: continue
            if (jmp3.condReg != boolReg || jmp3.targetRelPc <= childrenPutPc) continue

            val jmp2Pc = insns[i - 1].pc
            val jmp2 = decodeJmpFalse(origCode, jmp2Pc) ?: continue
            if (jmp2.condReg != boolReg || jmp2.targetRelPc != jmp3Pc) continue

            val lessEqPc = insns[i - 2].pc
            if (origCode[lessEqPc] != OP_LESS_EQ) continue
            val lessEqDst = origCode[lessEqPc + 1].toInt() and 0xff
            if (lessEqDst != boolReg) continue

            val jmp1Pc = insns[i - 3].pc
            val jmp1 = decodeJmpFalse(origCode, jmp1Pc) ?: continue
            if (jmp1.targetRelPc != jmp2Pc) continue

            require(matchedGuardIdx < 0) {
                "Ambiguous username visibility guard in AddFriendFromContact fn#${orig.index}."
            }
            matchedGuardIdx = i - 3
            matchedNot1Pc = not1Pc
        }
        require(matchedGuardIdx >= 0) {
            "Could not locate mutual-friends username guard in AddFriendFromContact fn#${orig.index}."
        }

        val jmp1Pc = insns[matchedGuardIdx].pc
        val jmp1Len = insns[matchedGuardIdx].len
        val jmp1Op = origCode[jmp1Pc]
        val delta = matchedNot1Pc - jmp1Pc

        val replacement = when (jmp1Op) {
            OP_JMP_FALSE -> {
                require(jmp1Len == 3) { "Unexpected JmpFalse instruction length ($jmp1Len)." }
                require(delta in Byte.MIN_VALUE..Byte.MAX_VALUE) {
                    "Username guard Jmp delta ($delta) exceeds Addr8 range."
                }
                byteArrayOf(OP_JMP, delta.toByte(), OP_UNREACHABLE)
            }
            OP_JMP_FALSE_LONG -> {
                require(jmp1Len == 6) { "Unexpected JmpFalseLong instruction length ($jmp1Len)." }
                ByteArray(6).also { out ->
                    out[0] = OP_JMP_LONG
                    HbcOpcodes.writeU32Le(out, 1, delta.toLong() and 0xffffffffL)
                    out[5] = OP_UNREACHABLE
                }
            }
            else -> throw IllegalArgumentException(
                "Unexpected opcode 0x${(jmp1Op.toInt() and 0xff).toString(16)} at username guard +$jmp1Pc.",
            )
        }

        val patchedCode = origCode.copyOf()
        replacement.copyInto(patchedCode, destinationOffset = jmp1Pc)
        require(!HbcDecoder.hasBranchIntoRange(patchedCode, jmp1Pc + 1, matchedNot1Pc)) {
            "External branch targets bypassed mutual-friends check [+$jmp1Pc..+$matchedNot1Pc) in AddFriendFromContact."
        }
        HbcValidator.validateFunction(
            doc = doc,
            code = patchedCode,
            frameSize = orig.frameSize,
            highestReadCacheIndex = orig.highestReadCacheIndex,
            exceptionHandlers = HbcRelocator.readExceptionHandlers(doc, orig),
            highestWriteCacheIndex = orig.highestWriteCacheIndex,
        )

        val patchOffset = orig.codeOffset + jmp1Pc
        doc.writeBytes(patchOffset, replacement)
        return AppliedSite(
            label = mutation.label,
            functionIndex = orig.index,
            patchOffset = patchOffset,
            byteCount = replacement.size,
            register = usernameReg,
        )
    }

    /**
     * Replaces VisionCamera's `CommonResolutions.UHD_4_3` (12MP+) fallback inside `usePhotoOutput()`
     * with `CommonResolutions.FHD_4_3` (1440x1920) in-place, cutting intermediate bitmap allocation
     * and capture latency ~4x while allowing explicit camera-config `photo.resolution` overrides.
     *
     * Locates the property lookup structurally via [HbcDecoder.decodeGetById] (zero raw byte
     * patterns) and validates the mutated bytecode with [HbcValidator] before committing.
     */
    fun applyCapCameraPhotoResolution(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.CapCameraPhotoResolution,
    ): AppliedSite {
        val orig = RNFBConfigGuardRewriter.findUniqueTarget(
            doc = doc,
            stringIds = stringIds,
            functionName = "usePhotoOutput",
            requiredStrings = listOf("CommonResolutions", "UHD_4_3"),
        )
        val uhdId = stringIds.getValue("UHD_4_3")
        val fhdId = stringIds.getValue("FHD_4_3")
        require(doc.isIdentifier(fhdId)) {
            "Replacement string 'FHD_4_3' (id=$fhdId) is not StringKind::Identifier."
        }

        val origCode = doc.copySlice(orig.codeOffset, orig.codeSize)
        val insns = decodeAll(origCode)
        var matched: GetByIdMatch? = null
        var matchedPc = -1
        for (insn in insns) {
            val getById = HbcDecoder.decodeGetById(origCode, insn.pc) ?: continue
            if (getById.stringId == uhdId) {
                require(matched == null) {
                    "Ambiguous UHD_4_3 GetById site in usePhotoOutput fn#${orig.index}."
                }
                matched = getById
                matchedPc = insn.pc
            }
        }
        val target = requireNotNull(matched) {
            "Could not locate CommonResolutions.UHD_4_3 fallback inside usePhotoOutput fn#${orig.index}."
        }

        val fitsInPlace = (target.idWidth == 1 && fhdId <= 0xff) ||
            (target.idWidth == 2 && fhdId <= 0xffff) ||
            target.idWidth == 4
        if (fitsInPlace) {
            val patchedCode = origCode.copyOf()
            writeStringIdToSlice(patchedCode, target.idOffset, target.idWidth, fhdId, "FHD_4_3")
            HbcValidator.validateFunction(
                doc = doc,
                code = patchedCode,
                frameSize = orig.frameSize,
                highestReadCacheIndex = orig.highestReadCacheIndex,
                exceptionHandlers = HbcRelocator.readExceptionHandlers(doc, orig),
                highestWriteCacheIndex = orig.highestWriteCacheIndex,
            )

            val patchOffset = orig.codeOffset + target.idOffset
            doc.writeStringIdOperand(patchOffset, target.idWidth, fhdId, "FHD_4_3")
            return AppliedSite(
                label = mutation.label,
                functionIndex = orig.index,
                patchOffset = patchOffset,
                byteCount = target.idWidth,
                register = target.dstReg,
            )
        }

        val longGet = ByteArray(8)
        longGet[0] = HbcOpcodes.OP_GET_BY_ID_LONG
        longGet[1] = target.dstReg.toByte()
        longGet[2] = target.objReg.toByte()
        longGet[3] = target.cacheIdx.toByte()
        HbcOpcodes.writeU32Le(longGet, 4, fhdId.toLong() and 0xffffffffL)
        val outcome = HbcRelocator.replaceInstructionAndAdjustJumps(
            origCode = origCode,
            replaceOff = matchedPc,
            replacementBlock = longGet,
            label = mutation.label,
        )
        return HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = orig,
            newCode = outcome.code,
            newFrameSize = orig.frameSize,
            newHighestReadCacheIndex = orig.highestReadCacheIndex,
            siteLabel = mutation.label,
            exceptionHandlerMap = outcome.origToNewPc,
            exceptionHandlerEndMap = outcome.origEndToNewPc,
        ).sites.single()
    }

    /**
     * Guards VisionCamera's `qualityPrioritization` fallback inside `usePhotoOutput()` behind
     * `RNFBConfigModule[mutation.configKey]` (`"qualityPrioritization"`): when active, overrides the
     * `"balanced"` default to `"speed"` so CameraX uses its fastest ZSL capture path while keeping
     * explicit caller overrides intact; when toggled OFF or Master Paused, preserves stock `"balanced"`
     * live on the next render without restart.
     *
     * Composes bidirectionally (`FWD` & `REV`) with [applyCapCameraPhotoResolution] on `usePhotoOutput`.
     */
    fun applyFasterPhotoFallback(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.FasterPhotoFallback,
    ): RelocationResult {
        val orig = RNFBConfigGuardRewriter.findUniqueTarget(
            doc = doc,
            stringIds = stringIds,
            functionName = "usePhotoOutput",
            requiredStrings = listOf("qualityPrioritization", "balanced"),
        )
        require(!orig.overflowed && (orig.flags and FLAG_HAS_DEBUG_INFO) == 0) {
            "usePhotoOutput fn#${orig.index} uses unsupported header/debug flags."
        }
        val balancedId = stringIds.getValue("balanced")
        val speedId = stringIds.getValue("speed")
        val configKeyId = stringIds.getValue(mutation.configKey)
        val origCode = doc.copySlice(orig.codeOffset, orig.codeSize)
        require(!HbcDecoder.containsStackTopCallOp(origCode)) {
            "usePhotoOutput fn#${orig.index} unexpectedly contains a stack-top call/construct op."
        }
        val insns = decodeAll(origCode)

        var matchPc = -1
        var matchLen = 0
        for (insn in insns) {
            val matchedLen = HbcDecoder.matchLoadConstString(origCode, insn.pc, balancedId)
            if (matchedLen != null) {
                require(matchPc < 0) {
                    "Ambiguous 'balanced' LoadConstString site in usePhotoOutput fn#${orig.index}."
                }
                matchPc = insn.pc
                matchLen = matchedLen
            }
        }
        require(matchPc >= 0) {
            "Could not locate qualityPrioritization 'balanced' fallback inside usePhotoOutput fn#${orig.index}."
        }

        val dstReg = origCode[matchPc + 1].toInt() and 0xff
        val insertOff = matchPc + matchLen

        val maxReg = HbcDecoder.maxUsedLocalRegister(origCode)
        val s0 = maxReg + 1
        val s1 = maxReg + 2
        val s2 = maxReg + 3
        val newFrameSize = maxOf(orig.frameSize, s2 + 1 + CALL2_OUTGOING_SLOTS)
        require(newFrameSize <= MAX_SMALL_FRAME_SIZE) {
            "usePhotoOutput fn#${orig.index} frameSize=$newFrameSize exceeds small header."
        }

        val jumpStub = byteArrayOf(OP_JMP_LONG, 0, 0, 0, 0)
        val inserted = HbcRelocator.insertAndAdjustJumpsWithMap(
            origCode = origCode,
            insertOff = insertOff,
            insertedBlock = jumpStub,
            label = mutation.label,
            redirectTargetsAtInsertOff = true,
        )
        val body = inserted.code
        val stubOff = inserted.insertedAtPc
        val resumePc = inserted.origToNewPc.getValue(insertOff)

        val baseCache = maxOf(orig.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(body)) + 1
        val asm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = body.size + 140)
        asm.emitRaw(body)

        val trampPc = asm.pc
        val lblSetSpeed = asm.createLabel("fasterPhotoSpeed")
        val lblBack = asm.createLabel("fasterPhotoBack")
        RNFBConfigGuardRewriter.emitCachedConfigCheck(
            asm = asm,
            doc = doc,
            stringIds = stringIds,
            r0 = s0,
            r1 = s1,
            r2 = s2,
            configKeyId = configKeyId,
            onTrue = lblSetSpeed,
            onFalse = lblBack,
        )
        asm.bind(lblSetSpeed)
        asm.loadConstString(dstReg, speedId)
        asm.bind(lblBack)
        val backOff = asm.pc
        asm.emitByte(OP_JMP_LONG)
        asm.emitI32Le(resumePc - backOff)

        val finalCode = asm.finish()
        HbcOpcodes.writeU32Le(finalCode, stubOff + 1, (trampPc - stubOff).toLong() and 0xffffffffL)

        return HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = orig,
            newCode = finalCode,
            newFrameSize = newFrameSize,
            newHighestReadCacheIndex = maxOf(orig.highestReadCacheIndex, asm.highestReadCacheIndex),
            siteLabel = mutation.label,
            exceptionHandlerMap = inserted.origToNewPc,
            exceptionHandlerEndMap = inserted.origEndToNewPc,
        )
    }

    /**
     * Implements **Keep deleted Lockets** with self-delete passthrough, durable native persistence,
     * live Immer re-rendering, and a top-left crimson **`Deleted`** visual pill badge across 4 sites:
     *
     * 1. **Self-delete passthrough (`deleteMoment` generator `fn#38400`, `frame=19`)**: records
     *    `globalThis["deleteMoment"][canonical_uid] = 1` using zero-call dead low registers (`< 10`),
     *    preserving `frameSize = 19` (required for `Construct`) and shifting its exception handler.
     * 2. **Reducer mutators (`fn#43651` & `fn#43653`)**: when `RNFBConfigModule[configKey]` is
     *    active and `!globalThis["deleteMoment"]?.[uid]`, lazily hydrates `globalThis["deletedMomentUids"]`
     *    from `RNFBConfigModule[uidsDataKey]`, records `map[uid] = 1` (bounded at 2000 keys), emits
     *    `VolumeKeyModule.addListener("locket:Deleted:" + uid)`, sets
     *    `draft.moments[uid].deleted_moment = true` for immediate on-screen re-rendering, and returns
     *    `undefined` so the moment stays in History.
     * 3. **Visual badge (`HistoryCell` `fn#51707`, preserving `frameSize = 59`)**: expands the card
     *    children array `2 -> 3` and renders a top-left `pointerEvents="none"` crimson `Deleted`
     *    pill when `configKey` && `badgeValueKey` && (`moment.deleted_moment` ||
     *    `deletedMap[moment.canonical_uid]`) are truthy. Composes commutatively (`FWD` & `REV`) with
     *    `GhostModePatch` and `VideoPlaybackControlPatch`.
     *
     * Concept & upstream attribution (GPL-3.0): `toidicakhia/morphe-app-patches` (`79ee42de`).
     */
    fun applyKeepDeletedLockets(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.KeepDeletedLockets,
    ): RelocationResult {
        val parentIds = listOf(
            stringIds.getValue("addDeletedMoments"),
            stringIds.getValue("setDeletedMoments"),
            stringIds.getValue("deletedMomentsInitTimestamp"),
        )
        val reducerMatches = ArrayList<FunctionMeta>(1)
        for (idx in 0 until doc.functionCount) {
            val meta = doc.readFunctionMeta(idx)
            if (HbcDecoder.containsAllStringRefs(doc, meta, parentIds)) {
                reducerMatches.add(meta)
            }
        }
        require(reducerMatches.size == 1) {
            "Expected 1 History deletedMoments reducer parent, found ${reducerMatches.size}."
        }

        val reducer = reducerMatches.single()
        val reducerCode = doc.copySlice(reducer.codeOffset, reducer.codeSize)
        val mutatorReqIds = listOf(
            stringIds.getValue("deletedMoments"),
            stringIds.getValue("unsortedMoments"),
            stringIds.getValue("filteredAndSorted"),
            stringIds.getValue("momentsByFriend"),
            stringIds.getValue("splice"),
        )

        val seenFuncIds = LinkedHashSet<Int>(2)
        val mutators = ArrayList<FunctionMeta>(2)
        var pos = 0
        while (pos < reducerCode.size) {
            val cl = HbcDecoder.decodeCreateClosure(reducerCode, pos, reducerCode.size, generatorsOnly = false)
            if (cl != null && cl.funcIdx in 0 until doc.functionCount && seenFuncIds.add(cl.funcIdx)) {
                val cm = doc.readFunctionMeta(cl.funcIdx)
                if (HbcDecoder.containsAllStringRefs(doc, cm, mutatorReqIds)) {
                    mutators.add(cm)
                }
            }
            pos += HbcOpcodes.stepInstruction(reducerCode, pos, reducerCode.size)
        }
        require(mutators.size == 2) {
            "Expected 2 deletedMoments mutator closures inside fn#${reducer.index}, found ${mutators.size}."
        }

        val sites = ArrayList<AppliedSite>(4)
        sites.addAll(patchDeleteMomentSelfPassthrough(doc, stringIds, mutation).sites)
        for (mutator in mutators) {
            sites.addAll(patchDeletedMomentsMutator(doc, stringIds, mutator, mutation).sites)
        }
        sites.addAll(patchHistoryCellDeletedBadge(doc, stringIds, mutation).sites)
        return RelocationResult(sites)
    }

    /**
     * Marks `globalThis["deleteMoment"][canonical_uid] = 1` inside Locket's user-initiated
     * `deleteMoment` generator (`fn#38400`, `frame=19`, `flags=0x0e`) right after
     * `GetById(..., 'canonical_uid')` using 4 zero-call dead low registers (`< 10`), preserving
     * `frameSize = 19` (required for `Construct` at `+0270`) and remapping its exception handler.
     */
    private fun patchDeleteMomentSelfPassthrough(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.KeepDeletedLockets,
    ): RelocationResult {
        val deleteMomentV2Id = stringIds.getValue("deleteMomentV2")
        val addDeletedMomentsId = stringIds.getValue("addDeletedMoments")
        val canonicalUidId = stringIds.getValue("canonical_uid")
        val deleteMomentId = stringIds.getValue("deleteMoment") // StringKind::String -> LoadConstString + GetByVal/PutByVal only!

        val reqIds = listOf(deleteMomentV2Id, addDeletedMomentsId, canonicalUidId)
        val matches = ArrayList<FunctionMeta>(1)
        for (idx in 0 until doc.functionCount) {
            val meta = doc.readFunctionMeta(idx)
            if (HbcDecoder.containsAllStringRefs(doc, meta, reqIds)) {
                matches.add(meta)
            }
        }
        require(matches.size == 1) {
            "Expected 1 deleteMoment generator referencing deleteMomentV2 + addDeletedMoments + canonical_uid, found ${matches.size}."
        }
        val orig = matches.single()
        require(!orig.overflowed && (orig.flags and FLAG_HAS_DEBUG_INFO) == 0) {
            "deleteMoment fn#${orig.index} uses unsupported header/debug flags."
        }
        val origCode = doc.copySlice(orig.codeOffset, orig.codeSize)
        val insns = decodeAll(origCode)

        var uidReg = -1
        var insertPc = -1
        for (insn in insns) {
            val g = HbcDecoder.decodeGetById(origCode, insn.pc, origCode.size) ?: continue
            if (g.stringId == canonicalUidId) {
                require(insertPc < 0) {
                    "Ambiguous GetById('canonical_uid') inside deleteMoment fn#${orig.index}."
                }
                uidReg = g.dstReg
                insertPc = insn.pc + g.len
            }
        }
        require(uidReg >= 0 && insertPc > 0) {
            "Could not locate GetById('canonical_uid') anchor inside deleteMoment fn#${orig.index}."
        }

        val excHandlers = HbcRelocator.readExceptionHandlers(doc, orig)
        val dead = MomentSaveShareRewriter.findDeadLowRegisters(
            code = origCode,
            atPc = insertPc,
            frameSize = orig.frameSize,
            exclude = setOf(uidReg),
            count = 4,
            exceptionHandlers = excHandlers,
        )
        val d0 = dead[0]
        val d1 = dead[1]
        val d2 = dead[2]
        val d3 = dead[3]

        val jumpStub = byteArrayOf(OP_JMP_LONG, 0, 0, 0, 0)
        val inserted = HbcRelocator.insertAndAdjustJumpsWithMap(
            origCode = origCode,
            insertOff = insertPc,
            insertedBlock = jumpStub,
            label = "${mutation.label}:selfDelete",
            redirectTargetsAtInsertOff = false,
        )
        val body = inserted.code
        val stubOff = inserted.insertedAtPc
        val resumePc = inserted.origToNewPc.getValue(insertPc)

        val baseCache = maxOf(orig.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(body)) + 1
        val asm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = body.size + 64)
        asm.emitRaw(body)

        val trampPc = asm.pc
        val lblHaveMap = asm.createLabel("dmSelfHaveMap")
        val lblBack = asm.createLabel("dmSelfBack")

        // Zero Call* ops, zero GetById ops: globalThis["deleteMoment"][uid] = 1
        asm.jmpFalse(uidReg, lblBack)
        asm.getGlobalObject(d0)
        asm.loadConstString(d1, deleteMomentId)
        asm.getByVal(d2, d0, d1)
        asm.jmpTrue(d2, lblHaveMap)
        asm.newObject(d2)
        asm.putByVal(d0, d1, d2)
        asm.bind(lblHaveMap)
        asm.loadConstInt(d3, 1)
        asm.putByVal(d2, uidReg, d3)

        asm.bind(lblBack)
        val backOff = asm.pc
        asm.emitByte(OP_JMP_LONG)
        asm.emitI32Le(resumePc - backOff)

        val finalCode = asm.finish()
        HbcOpcodes.writeU32Le(finalCode, stubOff + 1, (trampPc - stubOff).toLong() and 0xffffffffL)

        return HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = orig,
            newCode = finalCode,
            newFrameSize = orig.frameSize, // MUST stay 19 because fn#38400 contains stack-top Construct!
            newHighestReadCacheIndex = maxOf(orig.highestReadCacheIndex, asm.highestReadCacheIndex),
            siteLabel = "${mutation.label}:selfDelete",
            exceptionHandlerMap = inserted.origToNewPc,
            exceptionHandlerEndMap = inserted.origEndToNewPc,
        )
    }

    /**
     * Guards one deleted-moment reducer mutator (`fn#43651` or `fn#43653`): when
     * `RNFBConfigModule[configKey]` is truthy and `!globalThis["deleteMoment"]?.[uid]`, hydrates
     * `globalThis["deletedMomentUids"]`, records `map[uid] = 1` (capped at 2000 keys), emits
     * `VolumeKeyModule.addListener("locket:Deleted:" + uid)`, marks
     * `draft.moments[uid].deleted_moment = true` for immediate Immer re-render, and returns
     * `undefined`.
     */
    private fun patchDeletedMomentsMutator(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        orig: FunctionMeta,
        mutation: HermesMutation.KeepDeletedLockets,
    ): RelocationResult {
        require(!orig.overflowed && (orig.flags and FLAG_HAS_DEBUG_INFO) == 0) {
            "deletedMoments mutator fn#${orig.index} uses unsupported header/debug flags."
        }
        val origCode = doc.copySlice(orig.codeOffset, orig.codeSize)
        require(!HbcDecoder.containsStackTopCallOp(origCode)) {
            "deletedMoments mutator fn#${orig.index} unexpectedly contains a stack-top call opcode."
        }

        val configKeyId = stringIds.getValue(mutation.configKey)
        val badgeValueKeyId = stringIds.getValue(mutation.badgeValueKey)
        val uidsDataKeyId = stringIds.getValue(mutation.uidsDataKey)
        val deleteMomentId = stringIds.getValue("deleteMoment")
        val deletedMomentUidsId = stringIds.getValue("deletedMomentUids")
        val deletedWordId = stringIds.getValue("Deleted")
        val deletedMomentsId = stringIds.getValue("deletedMoments")
        val momentsId = stringIds.getValue("moments")
        val objectId = stringIds.getValue("Object")
        val keysId = stringIds.getValue("keys")
        val lengthId = stringIds.getValue("length")

        // Dynamically resolve the Immer `draft` env slot (level 0) feeding GetById('deletedMoments' / 'moments').
        val insns = decodeAll(origCode)
        var env0Reg = -1
        val regToSlot = HashMap<Int, Int>()
        var draftEnvSlot = -1
        var maxOutgoing = CALL2_OUTGOING_SLOTS
        for (insn in insns) {
            val op = origCode[insn.pc]
            val out = HbcOpcodes.fixedCallOutgoingSlots(op)
            if (out > maxOutgoing) maxOutgoing = out
            if (op == OP_GET_ENVIRONMENT && (origCode[insn.pc + 2].toInt() and 0xff) == 0) {
                env0Reg = origCode[insn.pc + 1].toInt() and 0xff
            } else {
                val load = HbcDecoder.decodeLoadFromEnvironment(origCode, insn.pc)
                if (load != null && load.envReg == env0Reg) {
                    regToSlot[load.dstReg] = load.slot
                }
                val g = HbcDecoder.decodeGetById(origCode, insn.pc, origCode.size)
                if (draftEnvSlot < 0 && g != null && (g.stringId == deletedMomentsId || g.stringId == momentsId)) {
                    regToSlot[g.objReg]?.let { draftEnvSlot = it }
                }
            }
        }
        require(draftEnvSlot >= 0) {
            "Could not resolve Immer draft env slot in deletedMoments mutator fn#${orig.index}."
        }

        // Prologue uses r0..r7 (8 locals) + maxOutgoing (9 for stock Call3) = 17 <= 127.
        val newFrameSize = maxOf(orig.frameSize, 8 + maxOutgoing)
        require(newFrameSize <= MAX_SMALL_FRAME_SIZE) {
            "deletedMoments mutator fn#${orig.index} frameSize=$newFrameSize exceeds small header."
        }

        val baseCache = maxOf(orig.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(origCode)) + 1
        val asm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = origCode.size + 360)

        val lblEnabled = asm.createLabel("kdlEnabled")
        val lblNotSelfDeleted = asm.createLabel("kdlNotSelf")
        val lblPutUid = asm.createLabel("kdlPutUid")
        val lblMarkDraft = asm.createLabel("kdlMarkDraft")
        val lblRetUndef = asm.createLabel("kdlRetUndef")
        val lblOrig = asm.createLabel("kdlOrig")

        RNFBConfigGuardRewriter.emitCachedConfigCheck(
            asm = asm,
            doc = doc,
            stringIds = stringIds,
            r0 = 0,
            r1 = 1,
            r2 = 2,
            configKeyId = configKeyId,
            onTrue = lblEnabled,
            onFalse = lblOrig,
        )

        asm.bind(lblEnabled)
        // r1 = cached RNFBConfigModule constants; r3 = uid (param 1).
        asm.loadParam(3, 1)
        asm.jmpFalse(3, lblOrig)

        // Self-delete passthrough: if globalThis["deleteMoment"]?.[uid] is truthy, run stock removal!
        asm.getGlobalObject(0)
        asm.loadConstString(2, deleteMomentId)
        asm.getByVal(4, 0, 2)
        asm.jmpFalse(4, lblNotSelfDeleted)
        asm.getByVal(4, 4, 3)
        asm.jmpTrue(4, lblOrig)

        asm.bind(lblNotSelfDeleted)
        // Lazily hydrate globalThis["deletedMomentUids"] into r4 (r0=globalThis, r1=constants, r3=uid preserved).
        val jsonParseHandler = emitHydrateDeletedMomentUidsMap(
            asm = asm,
            stringIds = stringIds,
            rConst = 1,
            rMapDst = 4,
            rGlobal = 0,
            rTmp0 = 2,
            rTmp1 = 5,
            rTmp2 = 6,
            uidsDataKeyId = uidsDataKeyId,
            labelPrefix = "kdlMut",
        )

        // If uid is already recorded in map, skip duplicate bridge call (still mark live draft.moments[uid]).
        asm.getByVal(5, 4, 3)
        asm.jmpTrue(5, lblMarkDraft)

        // Bounded cap (2000 keys): reset map if Object.keys(map).length > 2000 before inserting.
        asm.getProp(5, 0, 6, objectId)
        asm.jmpFalse(5, lblPutUid)
        asm.getProp(6, 5, 7, keysId)
        asm.jmpFalse(6, lblPutUid)
        asm.call2(6, 6, 5, 4)
        asm.jmpFalse(6, lblPutUid)
        asm.getProp(6, 6, 7, lengthId)
        asm.loadConstInt(7, MAX_DELETED_MOMENT_UIDS)
        asm.jLessEqual(6, 7, lblPutUid)
        asm.newObject(4)
        asm.loadConstString(2, deletedMomentUidsId)
        asm.putByVal(0, 2, 4)

        asm.bind(lblPutUid)
        asm.loadConstInt(5, 1)
        asm.putByVal(4, 3, 5) // map[uid] = 1
        // Persist across restarts via VolumeKeyModule.addListener("locket:Deleted:" + uid).
        asm.loadConstString(2, deletedWordId)
        Wave5Stage1Rewriter.emitVolumeBridgeTaggedPayload(
            asm = asm,
            stringIds = stringIds,
            rTagStr = 2,
            rPayloadStr = 3,
            rMod = 4,
            rTmp0 = 5,
            rTmp1 = 6,
            rTmp2 = 7,
        )

        // Live Immer re-render: if draft.moments && draft.moments[uid], set deleted_moment = true.
        asm.bind(lblMarkDraft)
        asm.getEnvironment(4, 0)
        asm.loadFromEnv(4, 4, draftEnvSlot)
        asm.jmpFalse(4, lblRetUndef)
        asm.getProp(4, 4, 5, momentsId)
        asm.jmpFalse(4, lblRetUndef)
        asm.getByVal(4, 4, 3)
        asm.jmpFalse(4, lblRetUndef)
        asm.loadConstString(5, badgeValueKeyId)
        asm.loadConstOp(OP_LOAD_CONST_TRUE, 6)
        asm.putByVal(4, 5, 6)

        asm.bind(lblRetUndef)
        asm.loadConstOp(OP_LOAD_CONST_UNDEFINED, 0)
        asm.ret(0)

        asm.bind(lblOrig)
        for (r in 0 until minOf(7, orig.frameSize)) {
            asm.loadConstOp(OP_LOAD_CONST_UNDEFINED, r)
        }
        val prefixLen = asm.pc
        asm.emitRaw(origCode)

        val explicitHandlers = HbcRelocator.remapExceptionHandlers(doc, orig, delta = prefixLen) + jsonParseHandler
        return HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = orig,
            newCode = asm.finish(),
            newFrameSize = newFrameSize,
            newHighestReadCacheIndex = maxOf(orig.highestReadCacheIndex, asm.highestReadCacheIndex),
            siteLabel = "${mutation.label}:fn#${orig.index}",
            explicitExceptionHandlers = explicitHandlers,
        )
    }

    /**
     * Injects the top-left crimson `Deleted` badge into `HistoryCell` (`fn#51707`) while preserving
     * `orig.frameSize` (`59`, required for `CallBuiltin` / stack-top `Call`):
     * 1. Expands the card children array `NewArray rArr, 2 -> 3`.
     * 2. Splices a `JmpLong` trampoline right after `PutOwnByIndex rArr, _, 1` (before
     *    `PutNewOwnByIdShort _, rArr, 'children'`) using 8 provably dead `Call3`-safe low registers
     *    (`< 50`).
     * 3. When `RNFBConfigModule[configKey]` && `RNFBConfigModule[badgeValueKey]` &&
     *    (`moment.deleted_moment` || `deletedMap[moment.canonical_uid]`) are truthy, stores the
     *    top-left `pointerEvents="none"` crimson pill into `rArr[2]`; otherwise `null`.
     */
    private fun patchHistoryCellDeletedBadge(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.KeepDeletedLockets,
    ): RelocationResult {
        val anchorNames = setOf(
            "currentMomentIndex",
            "shouldVideoPlay",
            "VideoMoment",
            "FadeInFastImage",
            "AbusiveContentPreview",
            "HistoryCellBottomData",
            "item",
        )
        val resolvedAnchors = doc.resolveStringIds(anchorNames)
        val missingAnchors = anchorNames.filter { it !in resolvedAnchors }
        require(missingAnchors.isEmpty()) {
            "HistoryCell anchor string(s) missing from bundle: ${missingAnchors.joinToString(", ")}."
        }
        val hcReqIds = listOf(
            resolvedAnchors.getValue("currentMomentIndex"),
            resolvedAnchors.getValue("shouldVideoPlay"),
            resolvedAnchors.getValue("VideoMoment"),
            resolvedAnchors.getValue("FadeInFastImage"),
            resolvedAnchors.getValue("AbusiveContentPreview"),
            resolvedAnchors.getValue("HistoryCellBottomData"),
        )
        val hcMatches = ArrayList<FunctionMeta>(1)
        for (idx in 0 until doc.functionCount) {
            val meta = doc.readFunctionMeta(idx)
            if (HbcDecoder.containsAllStringRefs(doc, meta, hcReqIds)) {
                hcMatches.add(meta)
            }
        }
        require(hcMatches.size == 1) {
            "Expected 1 HistoryCell function for Deleted badge, found ${hcMatches.size}."
        }
        val orig = hcMatches.single()
        require(!orig.overflowed && (orig.flags and FLAG_HAS_DEBUG_INFO) == 0) {
            "HistoryCell fn#${orig.index} uses unsupported header/debug flags."
        }
        val origCode = doc.copySlice(orig.codeOffset, orig.codeSize)
        val insns = decodeAll(origCode)

        val itemId = resolvedAnchors.getValue("item")
        val abusiveId = resolvedAnchors.getValue("AbusiveContentPreview")
        val bottomDataId = resolvedAnchors.getValue("HistoryCellBottomData")
        val defaultId = stringIds.getValue("default")
        val viewId = stringIds.getValue("View")
        val textId = stringIds.getValue("Text")
        val jsxId = stringIds.getValue("jsx")
        val childrenId = stringIds.getValue("children")

        // Dynamically resolve props/env/module slots and the card children array anchors.
        var propsParamReg = -1
        var momentReg = -1
        var modEnvReg = -1
        var rnModSlot = -1
        var jsxModSlot = -1
        var abusivePc = -1
        var bottomDataPc = -1

        for (i in insns.indices) {
            val pc = insns[i].pc
            val op = origCode[pc]
            if (propsParamReg < 0 && op == OP_LOAD_PARAM && (origCode[pc + 2].toInt() and 0xff) == 1) {
                propsParamReg = origCode[pc + 1].toInt() and 0xff
            }
            if (modEnvReg < 0 && op == OP_GET_ENVIRONMENT && (origCode[pc + 2].toInt() and 0xff) == 0) {
                modEnvReg = origCode[pc + 1].toInt() and 0xff
            }
            val g = HbcDecoder.decodeGetById(origCode, pc, origCode.size) ?: continue
            when (g.stringId) {
                itemId -> if (momentReg < 0 && g.objReg == propsParamReg) {
                    momentReg = g.dstReg
                }
                abusiveId -> if (abusivePc < 0) abusivePc = pc
                bottomDataId -> if (bottomDataPc < 0) bottomDataPc = pc
                jsxId -> if (jsxModSlot < 0 && i > 0 && modEnvReg >= 0) {
                    val prevLoad = HbcDecoder.decodeLoadFromEnvironment(origCode, insns[i - 1].pc)
                    if (prevLoad != null && prevLoad.envReg == modEnvReg && prevLoad.dstReg == g.objReg) {
                        jsxModSlot = prevLoad.slot
                    }
                }
                viewId, textId -> if (rnModSlot < 0 && i >= 2 && modEnvReg >= 0) {
                    val prevDef = HbcDecoder.decodeGetById(origCode, insns[i - 1].pc, origCode.size)
                    val prevLoad = HbcDecoder.decodeLoadFromEnvironment(origCode, insns[i - 2].pc)
                    if (prevDef != null && prevDef.stringId == defaultId && prevDef.dstReg == g.objReg &&
                        prevLoad != null && prevLoad.envReg == modEnvReg && prevLoad.dstReg == prevDef.objReg
                    ) {
                        rnModSlot = prevLoad.slot
                    }
                }
            }
        }
        require(
            momentReg >= 0 && modEnvReg >= 0 && rnModSlot >= 0 && jsxModSlot >= 0 &&
                abusivePc > 0 && bottomDataPc > abusivePc,
        ) {
            "Could not resolve HistoryCell Deleted badge anchors in fn#${orig.index}."
        }

        // Between AbusiveContentPreview and HistoryCellBottomData, locate unique
        // `PutOwnByIndex rArr, _, 1` -> `PutNewOwnById* _, rArr, 'children'` and its `NewArray rArr, 2`.
        var cardChildrenReg = -1
        var insertPc = -1
        for (i in 0 until insns.size - 1) {
            val pc = insns[i].pc
            if (pc <= abusivePc || pc >= bottomDataPc) continue
            if (origCode[pc] == OP_DEFINE_OWN_BY_INDEX && (origCode[pc + 3].toInt() and 0xff) == 1) {
                val arrReg = origCode[pc + 1].toInt() and 0xff
                val nextPc = insns[i + 1].pc
                val putCh = HbcDecoder.decodePutNewOwnById(origCode, nextPc, origCode.size)
                if (putCh != null && putCh.stringId == childrenId && putCh.valReg == arrReg) {
                    require(insertPc < 0) {
                        "Ambiguous card children PutOwnByIndex(1) -> children anchor in HistoryCell fn#${orig.index}."
                    }
                    cardChildrenReg = arrReg
                    insertPc = nextPc
                }
            }
        }
        require(cardChildrenReg >= 0 && insertPc > abusivePc) {
            "Could not locate card children PutOwnByIndex(1) -> children anchor in HistoryCell fn#${orig.index}."
        }

        var newArrayPc = -1
        for (insn in insns) {
            if (insn.pc <= abusivePc || insn.pc >= insertPc) continue
            if (origCode[insn.pc] == OP_NEW_ARRAY &&
                (origCode[insn.pc + 1].toInt() and 0xff) == cardChildrenReg &&
                HbcOpcodes.readU16Le(origCode, insn.pc + 2) == 2
            ) {
                require(newArrayPc < 0) {
                    "Ambiguous NewArray(r$cardChildrenReg, 2) anchor in HistoryCell fn#${orig.index}."
                }
                newArrayPc = insn.pc
            }
        }
        require(newArrayPc > abusivePc) {
            "Could not locate NewArray(r$cardChildrenReg, 2) anchor in HistoryCell fn#${orig.index}."
        }

        // Find 8 provably dead Call3-safe low registers (< frameSize - CALL3_OUTGOING_SLOTS = 50) at insertPc.
        val excHandlers = HbcRelocator.readExceptionHandlers(doc, orig)
        val maxCall3Reg = orig.frameSize - CALL3_OUTGOING_SLOTS - 1
        require(maxCall3Reg >= 7) {
            "HistoryCell fn#${orig.index} frameSize=${orig.frameSize} lacks Call3-safe register headroom."
        }
        val excludeRegs = buildSet {
            add(modEnvReg)
            add(momentReg)
            add(cardChildrenReg)
            for (r in (maxCall3Reg + 1) until orig.frameSize) add(r)
        }
        val dead = MomentSaveShareRewriter.findDeadLowRegisters(
            code = origCode,
            atPc = insertPc,
            frameSize = orig.frameSize,
            exclude = excludeRegs,
            count = 8,
            exceptionHandlers = excHandlers,
        )
        require(dead.all { it <= maxCall3Reg }) {
            "Selected non-Call3-safe scratch registers $dead in HistoryCell fn#${orig.index} (max=$maxCall3Reg)."
        }
        val s0 = dead[0]
        val s1 = dead[1]
        val s2 = dead[2]
        val s3 = dead[3]
        val s4 = dead[4]
        val s5 = dead[5]
        val s6 = dead[6]
        val s7 = dead[7]

        // Bump `NewArray cardChildrenReg, 2 -> 3` on a copy before inserting the trampoline stub.
        val patchedOrig = origCode.copyOf()
        HbcOpcodes.writeU16Le(patchedOrig, newArrayPc + 2, 3)

        val jumpStub = byteArrayOf(OP_JMP_LONG, 0, 0, 0, 0)
        val inserted = HbcRelocator.insertAndAdjustJumpsWithMap(
            origCode = patchedOrig,
            insertOff = insertPc,
            insertedBlock = jumpStub,
            label = "${mutation.label}:HistoryCellBadge",
            redirectTargetsAtInsertOff = true,
        )
        val body = inserted.code
        val stubOff = inserted.insertedAtPc
        val resumePc = inserted.origToNewPc.getValue(insertPc)

        val configKeyId = stringIds.getValue(mutation.configKey)
        val badgeValueKeyId = stringIds.getValue(mutation.badgeValueKey)
        val uidsDataKeyId = stringIds.getValue(mutation.uidsDataKey)
        val canonicalUidId = stringIds.getValue("canonical_uid")
        val deletedWordId = stringIds.getValue("Deleted")
        val styleId = stringIds.getValue("style")
        val pointerEventsId = stringIds.getValue("pointerEvents")
        val noneId = stringIds.getValue("none")
        val positionId = stringIds.getValue("position")
        val absoluteId = stringIds.getValue("absolute")
        val topId = stringIds.getValue("top")
        val leftId = stringIds.getValue("left")
        val flexDirectionId = stringIds.getValue("flexDirection")
        val rowId = stringIds.getValue("row")
        val alignItemsId = stringIds.getValue("alignItems")
        val centerId = stringIds.getValue("center")
        val backgroundColorId = stringIds.getValue("backgroundColor")
        val crimsonHexId = stringIds.getValue("#d32f2f")
        val opacityId = stringIds.getValue("opacity")
        val borderRadiusId = stringIds.getValue("borderRadius")
        val paddingHorizontalId = stringIds.getValue("paddingHorizontal")
        val paddingVerticalId = stringIds.getValue("paddingVertical")
        val colorId = stringIds.getValue("color")
        val whiteHexId = stringIds.getValue("#FFFFFF")
        val fontSizeId = stringIds.getValue("fontSize")
        val fontWeightId = stringIds.getValue("fontWeight")
        val boldWeightId = stringIds.getValue("700")

        val baseCache = maxOf(orig.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(body)) + 1
        val asm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = body.size + 480)
        asm.emitRaw(body)

        val trampPc = asm.pc
        val lblCfgOk = asm.createLabel("hcDelCfgOk")
        val lblRenderBadge = asm.createLabel("hcDelRender")
        val lblNoBadge = asm.createLabel("hcDelNone")
        val lblPutBadge = asm.createLabel("hcDelPut")

        // 1. Require RNFBConfigModule[configKey] ("deletedMoments") && RNFBConfigModule[badgeValueKey] ("deleted_moment").
        RNFBConfigGuardRewriter.emitCachedConfigCheck(
            asm = asm,
            doc = doc,
            stringIds = stringIds,
            r0 = s0,
            r1 = s1,
            r2 = s2,
            configKeyId = configKeyId,
            onTrue = lblCfgOk,
            onFalse = lblNoBadge,
        )

        asm.bind(lblCfgOk)
        asm.loadConstString(s2, badgeValueKeyId)
        asm.getByVal(s0, s1, s2)
        asm.jmpFalse(s0, lblNoBadge)
        asm.jmpFalse(momentReg, lblNoBadge)

        // 2. Fast path: moment.deleted_moment is truthy (live Immer flag set by fn#43651/fn#43653).
        asm.loadConstString(s2, badgeValueKeyId)
        asm.getByVal(s0, momentReg, s2)
        asm.jmpTrue(s0, lblRenderBadge)

        // 3. Persistent path: globalThis["deletedMomentUids"][moment.canonical_uid] (lazily hydrated from native store).
        asm.getProp(s3, momentReg, s2, canonicalUidId)
        asm.jmpFalse(s3, lblNoBadge)
        val badgeJsonParseHandler = emitHydrateDeletedMomentUidsMap(
            asm = asm,
            stringIds = stringIds,
            rConst = s1,
            rMapDst = s4,
            rGlobal = s0,
            rTmp0 = s2,
            rTmp1 = s5,
            rTmp2 = s6,
            uidsDataKeyId = uidsDataKeyId,
            labelPrefix = "hcDel",
        )
        asm.getByVal(s0, s4, s3)
        asm.jmpFalse(s0, lblNoBadge)

        // 4. Render top-left crimson "Deleted" pill badge via modEnv[6].default.View / .default.Text.
        asm.bind(lblRenderBadge)
        asm.loadConstOp(OP_LOAD_CONST_UNDEFINED, s6)
        asm.loadFromEnv(s0, modEnvReg, jsxModSlot)
        asm.getProp(s0, s0, s4, jsxId)
        asm.loadFromEnv(s1, modEnvReg, rnModSlot)
        asm.getProp(s1, s1, s4, defaultId)
        asm.getProp(s2, s1, s4, viewId)
        asm.getProp(s3, s1, s4, textId)

        // <Text style={{ color: "#FFFFFF", fontSize: 12, fontWeight: "700" }}>Deleted</Text>
        asm.newObject(s4)
        asm.loadConstString(s1, whiteHexId)
        asm.putNewOwnById(s4, s1, colorId)
        asm.loadConstInt(s1, 12)
        asm.putNewOwnById(s4, s1, fontSizeId)
        asm.loadConstString(s1, boldWeightId)
        asm.putNewOwnById(s4, s1, fontWeightId)

        asm.newObject(s5)
        asm.putNewOwnById(s5, s4, styleId)
        asm.loadConstString(s1, deletedWordId)
        asm.putNewOwnById(s5, s1, childrenId)
        asm.call3(s7, s0, s6, s3, s5)

        // <View pointerEvents="none" style={{ position: "absolute", top: 14, left: 14, flexDirection: "row",
        //   alignItems: "center", backgroundColor: "#d32f2f", opacity: 0.92, borderRadius: 999,
        //   paddingHorizontal: 10, paddingVertical: 4 }}>{textEl}</View>
        asm.newObject(s4)
        asm.loadConstString(s1, absoluteId)
        asm.putNewOwnById(s4, s1, positionId)
        asm.loadConstInt(s1, 14)
        asm.putNewOwnById(s4, s1, topId)
        asm.putNewOwnById(s4, s1, leftId)
        asm.loadConstString(s1, rowId)
        asm.putNewOwnById(s4, s1, flexDirectionId)
        asm.loadConstString(s1, centerId)
        asm.putNewOwnById(s4, s1, alignItemsId)
        asm.loadConstString(s1, crimsonHexId)
        asm.putNewOwnById(s4, s1, backgroundColorId)
        asm.loadConstDouble(s1, 0.92)
        asm.putNewOwnById(s4, s1, opacityId)
        asm.loadConstInt(s1, 999)
        asm.putNewOwnById(s4, s1, borderRadiusId)
        asm.loadConstInt(s1, 10)
        asm.putNewOwnById(s4, s1, paddingHorizontalId)
        asm.loadConstInt(s1, 4)
        asm.putNewOwnById(s4, s1, paddingVerticalId)

        asm.newObject(s5)
        asm.loadConstString(s1, noneId)
        asm.putNewOwnById(s5, s1, pointerEventsId)
        asm.putNewOwnById(s5, s4, styleId)
        asm.putNewOwnById(s5, s7, childrenId)
        asm.call3(s7, s0, s6, s2, s5)
        asm.jmp(lblPutBadge)

        asm.bind(lblNoBadge)
        asm.loadConstOp(OP_LOAD_CONST_NULL, s7)

        asm.bind(lblPutBadge)
        asm.putOwnByIndex(cardChildrenReg, s7, 2)
        val backOff = asm.pc
        asm.emitByte(OP_JMP_LONG)
        asm.emitI32Le(resumePc - backOff)

        val finalCode = asm.finish()
        HbcOpcodes.writeU32Le(finalCode, stubOff + 1, (trampPc - stubOff).toLong() and 0xffffffffL)

        val explicitHandlers = HbcRelocator.remapExceptionHandlers(
            doc = doc,
            orig = orig,
            origToNewPc = inserted.origToNewPc,
            origEndToNewPc = inserted.origEndToNewPc,
        ) + badgeJsonParseHandler

        return HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = orig,
            newCode = finalCode,
            newFrameSize = orig.frameSize, // MUST stay 59 because HistoryCell contains CallBuiltin/stack-top Call!
            newHighestReadCacheIndex = maxOf(orig.highestReadCacheIndex, asm.highestReadCacheIndex),
            siteLabel = "${mutation.label}:HistoryCellBadge",
            explicitExceptionHandlers = explicitHandlers,
        )
    }

    /**
     * Lazily hydrates `globalThis["deletedMomentUids"]` into [rMapDst] from `rConst[uidsDataKeyId]`
     * (via `JSON.parse` with null/string guard and `{}` fallback). Leaves [rGlobal] holding
     * `globalThis` and preserves [rConst].
     */
    private fun emitHydrateDeletedMomentUidsMap(
        asm: HbcAssembler,
        stringIds: Map<String, Int>,
        rConst: Int,
        rMapDst: Int,
        rGlobal: Int,
        rTmp0: Int,
        rTmp1: Int,
        rTmp2: Int,
        uidsDataKeyId: Int,
        labelPrefix: String,
    ): Triple<Int, Int, Int> {
        val deletedMomentUidsId = stringIds.getValue("deletedMomentUids")
        val jsonId = stringIds.getValue("JSON")
        val parseId = stringIds.getValue("parse")
        val stringWordId = stringIds.getValue("string")
        val objectWordId = stringIds.getValue("object")

        val lblInitEmpty = asm.createLabel("${labelPrefix}InitEmpty")
        val lblStoreMap = asm.createLabel("${labelPrefix}StoreMap")
        val lblHaveMap = asm.createLabel("${labelPrefix}HaveMap")

        asm.getGlobalObject(rGlobal)
        asm.loadConstString(rTmp0, deletedMomentUidsId)
        asm.getByVal(rMapDst, rGlobal, rTmp0)
        asm.jmpTrue(rMapDst, lblHaveMap)

        asm.loadConstString(rTmp1, uidsDataKeyId)
        asm.getByVal(rTmp1, rConst, rTmp1)
        asm.jmpFalse(rTmp1, lblInitEmpty)
        asm.typeOf(rTmp2, rTmp1)
        asm.loadConstString(rMapDst, stringWordId)
        asm.jStrictNotEqual(rTmp2, rMapDst, lblInitEmpty)
        val parseHandler = asm.emitSafeJsonParse(
            rDst = rMapDst,
            rInput = rTmp1,
            rTmp0 = rTmp2,
            rTmp1 = rTmp0,
            jsonStrId = jsonId,
            parseStrId = parseId,
            onError = lblInitEmpty,
        )
        asm.jmpFalse(rMapDst, lblInitEmpty)
        asm.typeOf(rTmp2, rMapDst)
        asm.loadConstString(rTmp0, objectWordId)
        asm.jStrictEqual(rTmp2, rTmp0, lblStoreMap)

        asm.bind(lblInitEmpty)
        asm.newObject(rMapDst)

        asm.bind(lblStoreMap)
        asm.loadConstString(rTmp0, deletedMomentUidsId)
        asm.putByVal(rGlobal, rTmp0, rMapDst)

        asm.bind(lblHaveMap)
        return parseHandler
    }

    /**
     * Structurally locates the unique `GetById(..., "startDate")` check inside `isItemEnabled`
     * (after the `source === "local"` branch) and splices a non-clobbering `RNFBConfig` guard
     * trampoline that returns `true` when enabled so holiday/dated Remote Config captions remain
     * available year-round. Composes bidirectionally with `UnlockAllCaptionOverlays`.
     *
     * Concept & upstream attribution (GPL-3.0): `toidicakhia/morphe-app-patches` (`79ee42de`).
     */
    fun applyKeepHolidayCaptions(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.KeepHolidayCaptions,
    ): RelocationResult {
        val orig = RNFBConfigGuardRewriter.findUniqueTarget(
            doc = doc,
            stringIds = stringIds,
            functionName = "isItemEnabled",
            requiredStrings = listOf("startDate", "endDate", "local", "source"),
        )
        require(!orig.overflowed && (orig.flags and FLAG_HAS_DEBUG_INFO) == 0) {
            "isItemEnabled fn#${orig.index} uses unsupported header/debug flags."
        }
        val origCode = doc.copySlice(orig.codeOffset, orig.codeSize)
        val startDateId = stringIds.getValue("startDate")
        val localId = stringIds.getValue("local")
        val configKeyId = stringIds.getValue(mutation.configKey)

        // Structurally verify that the `source === "local"` (and preceding enabled/experiment checks)
        // run BEFORE `startDate`, so returning `true` at `startDatePc` bypasses ONLY the date/hour
        // comparisons (`startDate`/`endDate`/`startAt`/`endAt`/`dailyStartHour`/`dailyEndHour`)
        // while keeping earlier enabled/MUSIC/local checks intact when `UnlockAllCaptionOverlays` is OFF.
        var firstLocalPc = -1
        var startDatePc = -1
        var pos = 0
        while (pos < origCode.size) {
            if (firstLocalPc < 0 && HbcDecoder.matchLoadConstString(origCode, pos, localId) != null) {
                firstLocalPc = pos
            }
            val g = HbcDecoder.decodeGetById(origCode, pos, origCode.size)
            if (g != null && g.stringId == startDateId) {
                require(startDatePc < 0) {
                    "Ambiguous GetById('startDate') site in isItemEnabled fn#${orig.index}."
                }
                startDatePc = pos
            }
            pos += HbcOpcodes.stepInstruction(origCode, pos, origCode.size)
        }
        require(startDatePc > 0) {
            "Could not locate GetById('startDate') anchor in isItemEnabled fn#${orig.index}."
        }
        require(firstLocalPc in 0 until startDatePc) {
            "Expected source === 'local' check ($firstLocalPc) to precede GetById('startDate') ($startDatePc) " +
                "in isItemEnabled fn#${orig.index}."
        }

        val maxReg = HbcDecoder.maxUsedLocalRegister(origCode)
        val s0 = maxReg + 1
        val s1 = maxReg + 2
        val s2 = maxReg + 3
        val newFrameSize = maxOf(orig.frameSize, s2 + 1 + CALL2_OUTGOING_SLOTS)
        require(newFrameSize <= MAX_SMALL_FRAME_SIZE) {
            "isItemEnabled fn#${orig.index} frameSize=$newFrameSize exceeds small header."
        }

        val jumpStub = byteArrayOf(OP_JMP_LONG, 0, 0, 0, 0)
        val inserted = HbcRelocator.insertAndAdjustJumpsWithMap(
            origCode = origCode,
            insertOff = startDatePc,
            insertedBlock = jumpStub,
            label = mutation.label,
            redirectTargetsAtInsertOff = true,
        )
        val body = inserted.code
        val stubOff = inserted.insertedAtPc
        val resumePc = inserted.origToNewPc.getValue(startDatePc)

        val baseCache = maxOf(orig.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(body)) + 1
        val asm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = body.size + 128)
        asm.emitRaw(body)

        val trampPc = asm.pc
        val lblBypass = asm.createLabel("holidayBypass")
        val lblResume = asm.createLabel("holidayResume")
        RNFBConfigGuardRewriter.emitCachedConfigCheck(
            asm = asm,
            doc = doc,
            stringIds = stringIds,
            r0 = s0,
            r1 = s1,
            r2 = s2,
            configKeyId = configKeyId,
            onTrue = lblBypass,
            onFalse = lblResume,
        )
        asm.bind(lblBypass)
        asm.loadConstOp(OP_LOAD_CONST_TRUE, s0)
        asm.ret(s0)

        asm.bind(lblResume)
        val backOff = asm.pc
        asm.emitByte(OP_JMP_LONG)
        asm.emitI32Le(resumePc - backOff)

        val finalCode = asm.finish()
        HbcOpcodes.writeU32Le(finalCode, stubOff + 1, (trampPc - stubOff).toLong() and 0xffffffffL)

        return HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = orig,
            newCode = finalCode,
            newFrameSize = newFrameSize,
            newHighestReadCacheIndex = maxOf(orig.highestReadCacheIndex, asm.highestReadCacheIndex),
            siteLabel = mutation.label,
            exceptionHandlerMap = inserted.origToNewPc,
            exceptionHandlerEndMap = inserted.origEndToNewPc,
        )
    }

    /**
     * Structurally locates the Gold theme object inside the HBC v96 object-value buffer (`#FFD871`
     * identity + accent pair `[0x51, goldLo, goldHi, 0x01, 0x53, <labelLo>, <labelHi>, goldLo, goldHi]`)
     * and replaces both 16-bit string IDs in-place with the target built-in palette color string ID.
     *
     * Concept & upstream attribution (GPL-3.0): `toidicakhia/morphe-app-patches` (`79ee42de`).
     */
    fun applyReplaceGoldAccentColor(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.ReplaceGoldAccentColor,
    ): AppliedSite? {
        val target = mutation.targetHex.trim().uppercase()
        require(target in HermesMutation.ALLOWED_GOLD_HEX_COLORS) {
            "Unsupported Gold accent colour '$target'."
        }
        if (target == HermesMutation.STOCK_GOLD_HEX) {
            return null
        }

        val stockId = stringIds.getValue(HermesMutation.STOCK_GOLD_HEX)
        val targetId = stringIds.getValue(target)
        require(stockId <= 0xffff && targetId <= 0xffff) {
            "Gold colour string ID exceeds 16-bit object-value buffer width (stock=$stockId, target=$targetId)."
        }
        require(doc.objValueBufferSize >= 9) {
            "Bundle lacks a valid HBC v96 object-value buffer for Gold colour patching."
        }

        val stockLo = (stockId and 0xff).toByte()
        val stockHi = ((stockId ushr 8) and 0xff).toByte()
        val buf = doc.copySlice(doc.objValueBufferOff, doc.objValueBufferSize)

        var matchRel = -1
        for (i in 0..(buf.size - 9)) {
            if (buf[i] == 0x51.toByte() &&
                buf[i + 1] == stockLo &&
                buf[i + 2] == stockHi &&
                buf[i + 3] == 0x01.toByte() &&
                buf[i + 4] == 0x53.toByte() &&
                buf[i + 7] == stockLo &&
                buf[i + 8] == stockHi
            ) {
                require(matchRel < 0) {
                    "Ambiguous Gold theme object-value buffer match inside HBC bundle."
                }
                matchRel = i
            }
        }
        require(matchRel >= 0) {
            "Could not locate Gold theme (#FFD871) entry inside HBC object-value buffer."
        }

        val absOff = doc.objValueBufferOff + matchRel
        doc.writeU16Le(absOff + 1, targetId)
        doc.writeU16Le(absOff + 7, targetId)
        return AppliedSite(
            label = mutation.label,
            functionIndex = -1,
            patchOffset = absOff + 1,
            byteCount = 4,
            register = 0,
        )
    }

    private fun writeStringIdToSlice(
        code: ByteArray,
        offset: Int,
        width: Int,
        stringId: Int,
        label: String,
    ) {
        when (width) {
            1 -> {
                require(stringId <= 0xff) {
                    "Replacement string '$label' ID $stringId exceeds 8-bit short operand width."
                }
                code[offset] = stringId.toByte()
            }
            2 -> {
                require(stringId <= 0xffff) {
                    "Replacement string '$label' ID $stringId exceeds 16-bit operand width."
                }
                code[offset] = (stringId and 0xff).toByte()
                code[offset + 1] = ((stringId ushr 8) and 0xff).toByte()
            }
            4 -> {
                HbcOpcodes.writeU32Le(code, offset, stringId.toLong() and 0xffffffffL)
            }
            else -> error("Unsupported string operand width $width.")
        }
    }

    private data class JmpFalseMatch(val condReg: Int, val targetRelPc: Int, val len: Int)

    private fun decodeJmpFalse(code: ByteArray, pos: Int): JmpFalseMatch? = when (code[pos]) {
        OP_JMP_FALSE -> {
            val jmp = HbcDecoder.decodeJump(code, pos) ?: return null
            JmpFalseMatch(condReg = code[pos + 2].toInt() and 0xff, targetRelPc = jmp.targetRelPc, len = jmp.len)
        }
        OP_JMP_FALSE_LONG -> {
            val jmp = HbcDecoder.decodeJump(code, pos) ?: return null
            JmpFalseMatch(condReg = code[pos + 5].toInt() and 0xff, targetRelPc = jmp.targetRelPc, len = jmp.len)
        }
        else -> null
    }

    private fun decodeAll(code: ByteArray): List<DecodedInsn> {
        val out = ArrayList<DecodedInsn>(code.size / 3 + 1)
        var pos = 0
        while (pos < code.size) {
            val len = HbcOpcodes.stepInstruction(code, pos, code.size)
            out.add(DecodedInsn(pos, len))
            pos += len
        }
        return out
    }
}
