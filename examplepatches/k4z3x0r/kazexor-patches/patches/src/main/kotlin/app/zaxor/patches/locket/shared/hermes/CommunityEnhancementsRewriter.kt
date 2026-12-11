/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/shared/hermes/CommunityEnhancementsRewriter.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Dynamic structural HBC v96 rewriters for Locket community enhancements

package app.zaxor.patches.locket.shared.hermes

import app.zaxor.patches.locket.shared.hermes.HbcDocument.Companion.FLAG_HAS_DEBUG_INFO
import app.zaxor.patches.locket.shared.hermes.HbcDocument.Companion.MAX_SMALL_FRAME_SIZE
import app.zaxor.patches.locket.shared.hermes.HbcOpcodes.CALL2_OUTGOING_SLOTS
import app.zaxor.patches.locket.shared.hermes.HbcOpcodes.OP_GET_BY_ID
import app.zaxor.patches.locket.shared.hermes.HbcOpcodes.OP_GET_BY_ID_LONG
import app.zaxor.patches.locket.shared.hermes.HbcOpcodes.OP_GET_ENVIRONMENT
import app.zaxor.patches.locket.shared.hermes.HbcOpcodes.OP_JMP
import app.zaxor.patches.locket.shared.hermes.HbcOpcodes.OP_JMP_FALSE
import app.zaxor.patches.locket.shared.hermes.HbcOpcodes.OP_JMP_FALSE_LONG
import app.zaxor.patches.locket.shared.hermes.HbcOpcodes.OP_JMP_LONG
import app.zaxor.patches.locket.shared.hermes.HbcOpcodes.OP_LESS_EQ
import app.zaxor.patches.locket.shared.hermes.HbcOpcodes.OP_LOAD_CONST_STRING
import app.zaxor.patches.locket.shared.hermes.HbcOpcodes.OP_LOAD_CONST_STRING_LONG_INDEX
import app.zaxor.patches.locket.shared.hermes.HbcOpcodes.OP_LOAD_CONST_TRUE
import app.zaxor.patches.locket.shared.hermes.HbcOpcodes.OP_LOAD_FROM_ENVIRONMENT
import app.zaxor.patches.locket.shared.hermes.HbcOpcodes.OP_LOAD_FROM_ENVIRONMENT_L
import app.zaxor.patches.locket.shared.hermes.HbcOpcodes.OP_MOV
import app.zaxor.patches.locket.shared.hermes.HbcOpcodes.OP_NOT
import app.zaxor.patches.locket.shared.hermes.HbcOpcodes.OP_STRICT_NEQ
import app.zaxor.patches.locket.shared.hermes.HbcOpcodes.OP_UNREACHABLE

/**
 * Clean-room structural HBC v96 rewriters for Locket community enhancements integrated into the
 * single-pass [HermesPatcher] pipeline.
 *
 * Every matcher operates strictly via Hermes v96 instruction decoding, register/dataflow analysis,
 * and symbolic string-table resolution — zero version-pinned byte blobs or hardcoded string IDs.
 */
internal object CommunityEnhancementsRewriter {

    private data class CaptionPreset(
        val id: String,
        val emoji: String,
        val text: String,
        val from: String,
        val to: String,
        val textColor: String,
    ) {
        fun json(): String =
            """{"overlay_id":"caption:$id","source":"remote","caption":{"background":{"colors":["$from","$to"]},"icon":{"data":"$emoji","type":"emoji"},"max_lines":1,"text":"$text","text_color":"$textColor","type":"static_content"}}"""
    }

    private data class UsernameGuardCandidate(
        val fn: FunctionMeta,
        val p2: Int,
        val p2IsLong: Boolean,
        val p5: Int,
        val condReg1: Int,
        val countReg: Int,
        val accReg: Int,
        val usernameReg: Int,
        val tailSkipDelta: Int,
    )

    private data class EmojiTimingCandidate(
        val fn: FunctionMeta,
        val spanStart: Int,
        val spanEnd: Int,
        val modReg: Int,
        val envReg: Int,
        val envSlot: Int,
        val easingCacheIdx: Int,
        val quadCacheIdx: Int,
        val valReg: Int,
        val cfgObjReg: Int,
    )

    private val EXTRA_PRESETS = listOf(
        CaptionPreset("fit_check", "\uD83D\uDC55", "Fit check", "#0F2027", "#2C5364", "#FFFFFFE6"),
        CaptionPreset("coffee_run", "\u2615", "Coffee run", "#3E2723", "#6D4C41", "#FFF8E1E6"),
        CaptionPreset("on_my_way", "\uD83C\uDFC3", "On my way", "#16222A", "#3A6073", "#E3F2FDE6"),
        CaptionPreset("weekend", "\uD83C\uDF34", "Weekend", "#134E5E", "#71B280", "#FFFFFFE6"),
        CaptionPreset("good_vibes", "\u2728", "Good vibes", "#42275A", "#734B6D", "#FCE4ECE6"),
        CaptionPreset("photo_dump", "\uD83D\uDCF8", "Photo dump", "#232526", "#414345", "#F5F5F5E6"),
        CaptionPreset("sunset", "\uD83C\uDF05", "Sunset", "#FF512F", "#F09819", "#FFFFFFE6"),
        CaptionPreset("late_night", "\uD83C\uDF19", "Late night", "#0B0F1A", "#243B55", "#DDE6F0E6"),
    )

    /**
     * Structurally locates the `mutualFriends !== sentinel && mutualFriends <= 0 && Boolean(username)`
     * short-circuit CFG diamond (`StrictNeq -> Mov -> JmpFalse -> LessEq -> JmpFalse -> Not -> Not -> JmpFalse`)
     * and rewires the first branch unconditionally to the `!!username` check so `@username` rows
     * render regardless of mutual-friend counts.
     */
    fun applyShowUsernamesInFriendLists(
        doc: HbcDocument,
        mutation: HermesMutation.ShowUsernamesInFriendLists,
    ): AppliedSite {
        val candidates = ArrayList<UsernameGuardCandidate>(2)
        for (fnIdx in 0 until doc.functionCount) {
            val fn = doc.readFunctionMeta(fnIdx)
            if (fn.codeSize < 26) continue
            val code = doc.copySlice(fn.codeOffset, fn.codeSize)
            collectUsernameGuardCandidates(fn, code, candidates)
        }

        val chosen = selectUsernameGuardCandidate(doc, candidates)
        val jumpDelta = chosen.p5 - chosen.p2
        val patchOffset = chosen.fn.codeOffset + chosen.p2
        val patchLen: Int
        if (!chosen.p2IsLong) {
            require(jumpDelta in -128..127) {
                "ShowUsernamesInFriendLists short jump delta ($jumpDelta) out of Addr8 range in fn#${chosen.fn.index}."
            }
            doc.setByte(patchOffset, OP_JMP)
            doc.setByte(patchOffset + 1, jumpDelta.toByte())
            doc.setByte(patchOffset + 2, OP_UNREACHABLE)
            patchLen = 3
        } else {
            doc.setByte(patchOffset, OP_JMP_LONG)
            doc.writeU32Le(patchOffset + 1, jumpDelta.toLong() and 0xffffffffL)
            doc.setByte(patchOffset + 5, OP_UNREACHABLE)
            patchLen = 6
        }

        return AppliedSite(
            label = mutation.label,
            functionIndex = chosen.fn.index,
            patchOffset = patchOffset,
            byteCount = patchLen,
            register = chosen.condReg1,
        )
    }

    /**
     * Minifies the bundled `overlay_items` JSON string in-place, appends KazeXor's 8 extra emoji
     * gradient presets, and structurally rewrites `overlayItems()` by symbolic function lookup
     * (no hardcoded getter bytecode or pinned string IDs).
     */
    fun applyInjectExtraCaptionPresets(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.InjectExtraCaptionPresets,
    ): AppliedSite {
        val (overlayStrId, original) = doc.findUniqueStringContaining(
            needle = "\"overlay_id\": \"caption:standard\"",
            label = "bundled overlay_items JSON",
        )
        val minified = minifyJson(original)
        require(minified.endsWith("]")) {
            "Unexpected overlay_items JSON shape (missing closing ']')."
        }
        val section = EXTRA_PRESETS.joinToString(
            prefix = """{"section":"\u2728 Ideas","items":[""",
            separator = ",",
            postfix = "]}",
        ) { it.json() }
        val updated = minified.dropLast(1) + "," + section + "]"
        doc.overwriteStringInPlace(overlayStrId, updated, "bundled overlay_items JSON")

        val orig = RNFBConfigGuardRewriter.findUniqueTarget(
            doc = doc,
            stringIds = stringIds,
            functionName = "overlayItems",
            requiredStrings = emptyList(),
        )
        val replacement = HbcAssembler(doc).apply {
            loadConstString(0, overlayStrId)
            ret(0)
        }.finish()

        if (replacement.size <= orig.codeSize) {
            doc.writeBytes(orig.codeOffset, replacement)
            for (i in replacement.size until orig.codeSize) {
                doc.setByte(orig.codeOffset + i, OP_UNREACHABLE)
            }
            return AppliedSite(
                label = mutation.label,
                functionIndex = orig.index,
                patchOffset = orig.codeOffset,
                byteCount = replacement.size,
                register = 0,
            )
        }

        val relocated = HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = orig,
            newCode = replacement,
            newFrameSize = maxOf(orig.frameSize, 1),
            newHighestReadCacheIndex = orig.highestReadCacheIndex,
            siteLabel = mutation.label,
        )
        doc.refreshFunction(doc.readFunctionMeta(orig.index))
        return relocated.sites.single()
    }

    /**
     * Keeps reaction emoji rain visible when Android's system animation scale is 0 (e.g. Samsung
     * "Remove animations") by dynamically matching the `Easing.<fn>(Easing.quad)` timing-config
     * instruction DAG (`LoadFromEnvironment -> GetById("Easing") -> GetById(<fn>) -> GetById("Easing")
     * -> GetById("quad") -> Call2 -> PutNewOwnById("easing")`) and rewriting it in-place with the
     * function's own discovered registers & read-cache slots to `{ easing: Easing.quad, reduceMotion: true }`.
     */
    fun applyKeepReactionAnimations(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.KeepReactionAnimations,
    ): AppliedSite {
        val easingId = stringIds.getValue("Easing")
        val quadId = stringIds.getValue("quad")
        val easingKeyId = stringIds.getValue("easing")
        val reduceMotionId = stringIds.getValue("reduceMotion")

        val candidates = ArrayList<EmojiTimingCandidate>(2)
        for (fnIdx in 0 until doc.functionCount) {
            val fn = doc.readFunctionMeta(fnIdx)
            if (fn.codeSize < 28) continue
            val code = doc.copySlice(fn.codeOffset, fn.codeSize)
            collectEmojiTimingCandidates(fn, code, easingId, quadId, easingKeyId, candidates)
        }

        val chosen = selectEmojiTimingCandidate(doc, candidates)
        val spanLen = chosen.spanEnd - chosen.spanStart

        val bodyBytes = HbcAssembler(doc).apply {
            loadFromEnv(chosen.modReg, chosen.envReg, chosen.envSlot)
            getById(chosen.valReg, chosen.modReg, easingId, explicitCacheIdx = chosen.easingCacheIdx)
            getById(chosen.valReg, chosen.valReg, quadId, explicitCacheIdx = chosen.quadCacheIdx)
            putNewOwnById(chosen.cfgObjReg, chosen.valReg, easingKeyId)
            loadConstOp(OP_LOAD_CONST_TRUE, chosen.valReg)
            putNewOwnById(chosen.cfgObjReg, chosen.valReg, reduceMotionId)
        }.finish()

        val gap = spanLen - bodyBytes.size
        require(gap == 0 || gap >= 2) {
            "KeepReactionAnimations replacement body (${bodyBytes.size}B) cannot fit inside ${spanLen}B timing span in fn#${chosen.fn.index}."
        }

        val replacement = when {
            gap == 0 -> bodyBytes
            gap < 5 -> HbcAssembler(doc).apply {
                emitByte(OP_JMP)
                emitByte(gap)
                if (gap > 2) emitRaw(ByteArray(gap - 2))
                emitRaw(bodyBytes)
            }.finish()
            else -> HbcAssembler(doc).apply {
                val body = createLabel("emojiTimingBody")
                jmp(body)
                if (gap > 5) emitRaw(ByteArray(gap - 5))
                bind(body)
                emitRaw(bodyBytes)
            }.finish()
        }

        require(replacement.size == spanLen) {
            "KeepReactionAnimations replacement size mismatch (${replacement.size} != $spanLen)."
        }

        val patchOffset = chosen.fn.codeOffset + chosen.spanStart
        doc.writeBytes(patchOffset, replacement)
        return AppliedSite(
            label = mutation.label,
            functionIndex = chosen.fn.index,
            patchOffset = patchOffset,
            byteCount = replacement.size,
            register = chosen.valReg,
        )
    }

    /**
     * Guards `overlayItems()` behind `RNFBConfigModule[configKey]`: when active, returns the full
     * dynamic JSON string published by `LocketPatchesRuntime` (combining Stock + Trend VN + Extra
     * Ideas + custom captions with no 4026-char UTF-16LE cap); when OFF, falls back to the original
     * or `ExtraCaptionPresets` body.
     */
    fun applyInjectVietnameseCaptionPresets(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.InjectVietnameseCaptionPresets,
    ): RelocationResult {
        val orig = RNFBConfigGuardRewriter.findUniqueTarget(
            doc = doc,
            stringIds = stringIds,
            functionName = "overlayItems",
            requiredStrings = emptyList(),
        )
        require(!orig.overflowed) { "fn#${orig.index} (overlayItems) unexpectedly uses overflowed header." }
        require((orig.flags and FLAG_HAS_DEBUG_INFO) == 0) {
            "fn#${orig.index} (overlayItems) unexpectedly carries debug info."
        }

        val origCode = doc.copySlice(orig.codeOffset, orig.codeSize)
        val configKeyId = stringIds.getValue(mutation.configKey)
        val payloadKeyId = stringIds.getValue(mutation.payloadValueKey)
        val newFrameSize = maxOf(orig.frameSize, 3 + CALL2_OUTGOING_SLOTS)
        require(newFrameSize <= MAX_SMALL_FRAME_SIZE) {
            "Guarded overlayItems frameSize ($newFrameSize) exceeds SmallFuncHeader max."
        }

        val baseCache = maxOf(orig.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(origCode)) + 1
        val asm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = origCode.size + 180)
        val lblStub = asm.createLabel("vnStub")
        val lblOrig = asm.createLabel("vnOrig")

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

        asm.bind(lblOrig)
        val prefixLen = asm.pc
        asm.emitRaw(origCode)

        asm.bind(lblStub)
        // r1 holds the cached RNFBConfigModule constants snapshot.
        asm.loadConstString(2, payloadKeyId)
        asm.getByVal(0, 1, 2)
        asm.jmpFalse(0, lblOrig)
        asm.ret(0)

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
     * Guards `androidWidgetRewindMonthlySchedule()` behind `RNFBConfigModule[configKey]`:
     * when active, reads the dynamic 24/7 schedule JSON string from `RNFBConfigModule[scheduleValueKey]`
     * into `r3`, initializes `r2 = GetEnv(0)`, and jumps straight into Locket's own
     * `RewindScheduleJsonCodec.safeParse(r3)` path so Monthly Rewind stays active 24/7/365.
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
            requiredStrings = listOf("widget_rewind_monthly_schedule", "RewindScheduleJsonCodec"),
        )
        require(!orig.overflowed) {
            "fn#${orig.index} (androidWidgetRewindMonthlySchedule) unexpectedly uses overflowed header."
        }
        require((orig.flags and FLAG_HAS_DEBUG_INFO) == 0) {
            "fn#${orig.index} (androidWidgetRewindMonthlySchedule) unexpectedly carries debug info."
        }

        val origCode = doc.copySlice(orig.codeOffset, orig.codeSize)
        val codecStrId = stringIds.getValue("RewindScheduleJsonCodec")

        // Dynamically locate the LoadFromEnvironment immediately preceding GetById(..., RewindScheduleJsonCodec).
        var parseStartOffset = -1
        var prevOffset = -1
        var prevOpcode: Byte = 0
        var pos = 0
        while (pos < origCode.size) {
            val op = origCode[pos]
            val len = HbcOpcodes.stepInstruction(origCode, pos, origCode.size)
            val isCodecGet = (op == OP_GET_BY_ID && pos + 6 <= origCode.size &&
                HbcOpcodes.readU16Le(origCode, pos + 4) == codecStrId) ||
                (op == OP_GET_BY_ID_LONG && pos + 8 <= origCode.size &&
                    HbcOpcodes.readU32Le(origCode, pos + 4).toInt() == codecStrId)
            if (isCodecGet) {
                require(
                    prevOffset >= 0 &&
                        (prevOpcode == OP_LOAD_FROM_ENVIRONMENT || prevOpcode == OP_LOAD_FROM_ENVIRONMENT_L),
                ) {
                    "Expected LoadFromEnvironment before RewindScheduleJsonCodec in androidWidgetRewindMonthlySchedule."
                }
                parseStartOffset = prevOffset
                break
            }
            prevOffset = pos
            prevOpcode = op
            pos += len
        }
        require(parseStartOffset > 0) {
            "Could not locate RewindScheduleJsonCodec.safeParse entry in androidWidgetRewindMonthlySchedule."
        }

        val envReg = origCode[parseStartOffset + 2].toInt() and 0xff
        val configKeyId = stringIds.getValue(mutation.configKey)
        val scheduleKeyId = stringIds.getValue(mutation.scheduleValueKey)
        val newFrameSize = maxOf(orig.frameSize, 4 + CALL2_OUTGOING_SLOTS)
        require(newFrameSize <= MAX_SMALL_FRAME_SIZE) {
            "Guarded androidWidgetRewindMonthlySchedule frameSize ($newFrameSize) exceeds SmallFuncHeader max."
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
        val prefixLen = asm.pc
        asm.emitRaw(origCode, 0, parseStartOffset)
        asm.bind(lblParse)
        asm.emitRaw(origCode, parseStartOffset, origCode.size - parseStartOffset)

        asm.bind(lblStub)
        // r1 holds cached RNFBConfigModule constants; load dynamic 24/7 JSON string into r3.
        asm.loadConstString(2, scheduleKeyId)
        asm.getByVal(3, 1, 2)
        asm.jmpFalse(3, lblOrig)
        // Initialize environment register expected by LoadFromEnvironment at lblParse.
        asm.emitRaw(byteArrayOf(OP_GET_ENVIRONMENT, envReg.toByte(), 0x00))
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
     * Replaces VisionCamera's `CommonResolutions.UHD_4_3` (12MP+) fallback inside `usePhotoOutput()`
     * with `CommonResolutions.FHD_4_3` (1440x1920) in-place, cutting intermediate bitmap allocation
     * and capture latency ~4x while allowing explicit camera-config `photo.resolution` overrides.
     */
    fun applyCapCameraPhotoResolution(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.CapCameraPhotoResolution,
    ): AppliedSite {
        val fn = RNFBConfigGuardRewriter.findUniqueTarget(
            doc = doc,
            stringIds = stringIds,
            functionName = "usePhotoOutput",
            requiredStrings = listOf("CommonResolutions", "UHD_4_3"),
        )
        val uhdId = stringIds.getValue("UHD_4_3")
        val fhdId = stringIds.getValue("FHD_4_3")
        val code = doc.copySlice(fn.codeOffset, fn.codeSize)

        var matchOff = -1
        var isLong = false
        var pos = 0
        while (pos < code.size) {
            val op = code[pos]
            val len = HbcOpcodes.stepInstruction(code, pos, code.size)
            if (op == OP_GET_BY_ID && pos + 6 <= code.size && HbcOpcodes.readU16Le(code, pos + 4) == uhdId) {
                require(matchOff < 0) { "Ambiguous UHD_4_3 GetById site in usePhotoOutput fn#${fn.index}." }
                matchOff = pos
                isLong = false
            } else if (op == OP_GET_BY_ID_LONG && pos + 8 <= code.size &&
                HbcOpcodes.readU32Le(code, pos + 4).toInt() == uhdId
            ) {
                require(matchOff < 0) { "Ambiguous UHD_4_3 GetByIdLong site in usePhotoOutput fn#${fn.index}." }
                matchOff = pos
                isLong = true
            }
            pos += len
        }
        require(matchOff >= 0) { "Could not locate CommonResolutions.UHD_4_3 fallback inside usePhotoOutput fn#${fn.index}." }

        val patchOffset = fn.codeOffset + matchOff + 4
        if (isLong) {
            doc.writeBytes(
                patchOffset,
                byteArrayOf(
                    (fhdId and 0xff).toByte(),
                    ((fhdId ushr 8) and 0xff).toByte(),
                    ((fhdId ushr 16) and 0xff).toByte(),
                    ((fhdId ushr 24) and 0xff).toByte(),
                ),
            )
            return AppliedSite(mutation.label, fn.index, patchOffset, 4, code[matchOff + 1].toInt() and 0xff)
        }
        require(fhdId <= 0xffff) { "FHD_4_3 string ID ($fhdId) does not fit in GetById u16." }
        doc.setByte(patchOffset, (fhdId and 0xff).toByte())
        doc.setByte(patchOffset + 1, ((fhdId ushr 8) and 0xff).toByte())
        return AppliedSite(mutation.label, fn.index, patchOffset, 2, code[matchOff + 1].toInt() and 0xff)
    }

    /**
     * Rewrites VisionCamera's `qualityPrioritization` fallback inside `usePhotoOutput()` from
     * `"balanced"` to `"speed"` in-place so CameraX uses its fastest ZSL capture path whenever
     * Remote Config leaves `photo.qualityPrioritization` unset.
     */
    fun applyFasterPhotoFallback(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.FasterPhotoFallback,
    ): AppliedSite {
        val fn = RNFBConfigGuardRewriter.findUniqueTarget(
            doc = doc,
            stringIds = stringIds,
            functionName = "usePhotoOutput",
            requiredStrings = listOf("qualityPrioritization", "balanced"),
        )
        val balancedId = stringIds.getValue("balanced")
        val speedId = stringIds.getValue("speed")
        val code = doc.copySlice(fn.codeOffset, fn.codeSize)

        var matchOff = -1
        var isLong = false
        var pos = 0
        while (pos < code.size) {
            val op = code[pos]
            val len = HbcOpcodes.stepInstruction(code, pos, code.size)
            if (op == OP_LOAD_CONST_STRING && pos + 4 <= code.size &&
                HbcOpcodes.readU16Le(code, pos + 2) == balancedId
            ) {
                require(matchOff < 0) { "Ambiguous 'balanced' LoadConstString site in usePhotoOutput fn#${fn.index}." }
                matchOff = pos
                isLong = false
            } else if (op == OP_LOAD_CONST_STRING_LONG_INDEX && pos + 6 <= code.size &&
                HbcOpcodes.readU32Le(code, pos + 2).toInt() == balancedId
            ) {
                require(matchOff < 0) { "Ambiguous 'balanced' LoadConstStringLongIndex site in usePhotoOutput fn#${fn.index}." }
                matchOff = pos
                isLong = true
            }
            pos += len
        }
        require(matchOff >= 0) {
            "Could not locate qualityPrioritization 'balanced' fallback inside usePhotoOutput fn#${fn.index}."
        }

        val patchOffset = fn.codeOffset + matchOff + 2
        if (isLong) {
            doc.writeBytes(
                patchOffset,
                byteArrayOf(
                    (speedId and 0xff).toByte(),
                    ((speedId ushr 8) and 0xff).toByte(),
                    ((speedId ushr 16) and 0xff).toByte(),
                    ((speedId ushr 24) and 0xff).toByte(),
                ),
            )
            return AppliedSite(mutation.label, fn.index, patchOffset, 4, code[matchOff + 1].toInt() and 0xff)
        }
        require(speedId <= 0xffff) { "speed string ID ($speedId) does not fit in LoadConstString u16." }
        doc.setByte(patchOffset, (speedId and 0xff).toByte())
        doc.setByte(patchOffset + 1, ((speedId ushr 8) and 0xff).toByte())
        return AppliedSite(mutation.label, fn.index, patchOffset, 2, code[matchOff + 1].toInt() and 0xff)
    }

    private fun collectUsernameGuardCandidates(
        fn: FunctionMeta,
        code: ByteArray,
        out: MutableList<UsernameGuardCandidate>,
    ) {
        var pos = 0
        while (pos < code.size) {
            val step = HbcOpcodes.stepInstruction(code, pos, code.size)
            if (code[pos] == OP_STRICT_NEQ && pos + 26 <= code.size) {
                matchUsernameGuardAt(fn, code, pos)?.let(out::add)
            }
            pos += step
        }
    }

    private fun matchUsernameGuardAt(
        fn: FunctionMeta,
        code: ByteArray,
        p0: Int,
    ): UsernameGuardCandidate? {
        // p0: StrictNeq condReg1, countReg, sentinelReg (4B)
        if (p0 + 4 > code.size || code[p0] != OP_STRICT_NEQ) return null
        val condReg1 = code[p0 + 1].toInt() and 0xff
        val countReg = code[p0 + 2].toInt() and 0xff

        // p1: Mov accReg, condReg1 (3B)
        val p1 = p0 + 4
        if (p1 + 3 > code.size || code[p1] != OP_MOV) return null
        val accReg = code[p1 + 1].toInt() and 0xff
        if ((code[p1 + 2].toInt() and 0xff) != condReg1) return null

        // p2: JmpFalse[Long] -> p4, condReg1
        val p2 = p1 + 3
        val j2 = decodeJmpFalse(code, p2) ?: return null
        if (j2.condReg != condReg1) return null

        // p3: LessEq accReg, countReg, boundReg (4B)
        val p3 = p2 + j2.len
        if (p3 + 4 > code.size || code[p3] != OP_LESS_EQ) return null
        if ((code[p3 + 1].toInt() and 0xff) != accReg) return null
        if ((code[p3 + 2].toInt() and 0xff) != countReg) return null

        // p4: JmpFalse[Long] -> p7, accReg
        val p4 = p3 + 4
        if (j2.targetRelPc != p4) return null
        val j4 = decodeJmpFalse(code, p4) ?: return null
        if (j4.condReg != accReg) return null

        // p5: Not tmpNotReg, usernameReg (3B)
        val p5 = p4 + j4.len
        if (p5 + 3 > code.size || code[p5] != OP_NOT) return null
        val tmpNotReg = code[p5 + 1].toInt() and 0xff
        val usernameReg = code[p5 + 2].toInt() and 0xff

        // p6: Not accReg, tmpNotReg (3B)
        val p6 = p5 + 3
        if (p6 + 3 > code.size || code[p6] != OP_NOT) return null
        if ((code[p6 + 1].toInt() and 0xff) != accReg) return null
        if ((code[p6 + 2].toInt() and 0xff) != tmpNotReg) return null

        // p7: JmpFalse[Long] -> skipBlock (> p7), accReg
        val p7 = p6 + 3
        if (j4.targetRelPc != p7) return null
        val j7 = decodeJmpFalse(code, p7) ?: return null
        if (j7.condReg != accReg || j7.targetRelPc <= p7) return null

        return UsernameGuardCandidate(
            fn = fn,
            p2 = p2,
            p2IsLong = j2.isLong,
            p5 = p5,
            condReg1 = condReg1,
            countReg = countReg,
            accReg = accReg,
            usernameReg = usernameReg,
            tailSkipDelta = j7.targetRelPc - p7,
        )
    }

    private fun selectUsernameGuardCandidate(
        doc: HbcDocument,
        candidates: List<UsernameGuardCandidate>,
    ): UsernameGuardCandidate {
        require(candidates.isNotEmpty()) {
            "Could not locate AddFriendFromContact username guard CFG diamond in Hermes bundle."
        }
        if (candidates.size == 1) return candidates.single()

        val hintIds = doc.resolveStringIds(setOf("AddFriendFromContact", "username"))
        val fnNameId = hintIds["AddFriendFromContact"]
        if (fnNameId != null) {
            val byName = candidates.filter { it.fn.nameId == fnNameId }
            if (byName.size == 1) return byName.single()
        }
        val usernameId = hintIds["username"]
        if (usernameId != null) {
            val byRef = candidates.filter { HbcDecoder.containsAllStringRefs(doc, it.fn, listOf(usernameId)) }
            if (byRef.size == 1) return byRef.single()
        }
        val byShape = candidates.filter {
            it.condReg1 == 17 && it.countReg == 20 && it.accReg == 23 && it.usernameReg == 24 && it.tailSkipDelta == 0x2d
        }
        if (byShape.size == 1) return byShape.single()

        throw IllegalArgumentException(
            "Ambiguous AddFriendFromContact username guard (${candidates.size} candidates: " +
                "${candidates.joinToString { "fn#${it.fn.index}+${it.p2}" }}).",
        )
    }

    private fun collectEmojiTimingCandidates(
        fn: FunctionMeta,
        code: ByteArray,
        easingId: Int,
        quadId: Int,
        easingKeyId: Int,
        out: MutableList<EmojiTimingCandidate>,
    ) {
        var pos = 0
        while (pos < code.size) {
            val step = HbcOpcodes.stepInstruction(code, pos, code.size)
            val env = HbcDecoder.decodeLoadFromEnvironment(code, pos, code.size)
            if (env != null) {
                matchEmojiTimingAt(fn, code, pos, env, easingId, quadId, easingKeyId)?.let(out::add)
            }
            pos += step
        }
    }

    private fun matchEmojiTimingAt(
        fn: FunctionMeta,
        code: ByteArray,
        p0: Int,
        i0: LoadEnvMatch,
        easingId: Int,
        quadId: Int,
        easingKeyId: Int,
    ): EmojiTimingCandidate? {
        val p1 = p0 + i0.len
        if (p1 >= code.size) return null
        val i1 = HbcDecoder.decodeGetById(code, p1, code.size) ?: return null
        if (i1.objReg != i0.dstReg || i1.stringId != easingId) return null

        val p2 = p1 + i1.len
        if (p2 >= code.size) return null
        val i2 = HbcDecoder.decodeGetById(code, p2, code.size) ?: return null
        if (i2.objReg != i1.dstReg) return null

        val p3 = p2 + i2.len
        if (p3 >= code.size) return null
        val i3 = HbcDecoder.decodeGetById(code, p3, code.size) ?: return null
        if (i3.objReg != i0.dstReg || i3.stringId != easingId) return null

        val p4 = p3 + i3.len
        if (p4 >= code.size) return null
        val i4 = HbcDecoder.decodeGetById(code, p4, code.size) ?: return null
        if (i4.objReg != i3.dstReg || i4.stringId != quadId) return null

        val p5 = p4 + i4.len
        if (p5 >= code.size) return null
        val i5 = HbcDecoder.decodeCall(code, p5, code.size) ?: return null
        if (i5.calleeReg != i2.dstReg || i5.argRegs.size != 2 ||
            i5.argRegs[0] != i1.dstReg || i5.argRegs[1] != i4.dstReg
        ) {
            return null
        }

        val p6 = p5 + i5.len
        if (p6 >= code.size) return null
        val i6 = HbcDecoder.decodePutNewOwnById(code, p6, code.size) ?: return null
        if (i6.valReg != i5.dstReg || i6.stringId != easingKeyId) return null

        return EmojiTimingCandidate(
            fn = fn,
            spanStart = p0,
            spanEnd = p6 + i6.len,
            modReg = i0.dstReg,
            envReg = i0.envReg,
            envSlot = i0.slot,
            easingCacheIdx = i1.cacheIdx,
            quadCacheIdx = i4.cacheIdx,
            valReg = i5.dstReg,
            cfgObjReg = i6.objReg,
        )
    }

    private fun selectEmojiTimingCandidate(
        doc: HbcDocument,
        candidates: List<EmojiTimingCandidate>,
    ): EmojiTimingCandidate {
        require(candidates.isNotEmpty()) {
            "Could not locate AnimatedEmojiV2.play() Easing.quad timing config in Hermes bundle."
        }
        if (candidates.size == 1) return candidates.single()

        val hintIds = doc.resolveStringIds(setOf("play", "AnimatedEmojiV2"))
        val playId = hintIds["play"]
        if (playId != null) {
            val byPlay = candidates.filter { it.fn.nameId == playId }
            if (byPlay.size == 1) return byPlay.single()
        }
        val byShape = candidates.filter {
            it.modReg == 9 && it.envReg == 10 && it.envSlot == 4 && it.valReg == 8 && it.cfgObjReg == 5
        }
        if (byShape.size == 1) return byShape.single()

        throw IllegalArgumentException(
            "Ambiguous AnimatedEmojiV2.play() reaction timing config (${candidates.size} candidates: " +
                "${candidates.joinToString { "fn#${it.fn.index}+${it.spanStart}" }}).",
        )
    }

    private class JmpFalseDecoded(
        val isLong: Boolean,
        val condReg: Int,
        val targetRelPc: Int,
        val len: Int,
    )

    private fun decodeJmpFalse(code: ByteArray, pos: Int): JmpFalseDecoded? {
        if (pos >= code.size) return null
        return when (code[pos]) {
            OP_JMP_FALSE -> if (pos + 3 <= code.size) {
                JmpFalseDecoded(
                    isLong = false,
                    condReg = code[pos + 2].toInt() and 0xff,
                    targetRelPc = pos + code[pos + 1].toInt(),
                    len = 3,
                )
            } else null
            OP_JMP_FALSE_LONG -> if (pos + 6 <= code.size) {
                JmpFalseDecoded(
                    isLong = true,
                    condReg = code[pos + 5].toInt() and 0xff,
                    targetRelPc = pos + HbcOpcodes.readI32Le(code, pos + 1),
                    len = 6,
                )
            } else null
            else -> null
        }
    }

    internal fun minifyJson(value: String): String {
        val output = StringBuilder(value.length)
        var inString = false
        var escaped = false
        for (ch in value) {
            if (inString) {
                output.append(ch)
                when {
                    escaped -> escaped = false
                    ch == '\\' -> escaped = true
                    ch == '"' -> inString = false
                }
            } else {
                when (ch) {
                    '"' -> {
                        inString = true
                        output.append(ch)
                    }
                    ' ', '\n', '\r', '\t' -> Unit
                    else -> output.append(ch)
                }
            }
        }
        return output.toString()
    }
}
