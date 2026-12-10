/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/shared/hermes/CommunityEnhancementsRewriter.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Username visibility & extra caption presets in HBC v96

package app.zaxor.patches.locket.shared.hermes

import app.zaxor.patches.locket.shared.hermes.HbcDocument.Companion.FLAG_HAS_DEBUG_INFO
import app.zaxor.patches.locket.shared.hermes.HbcDocument.Companion.MAX_SMALL_FRAME_SIZE
import app.zaxor.patches.locket.shared.hermes.HbcOpcodes.CALL2_OUTGOING_SLOTS
import app.zaxor.patches.locket.shared.hermes.HbcOpcodes.OP_GET_BY_ID
import app.zaxor.patches.locket.shared.hermes.HbcOpcodes.OP_GET_BY_ID_LONG
import app.zaxor.patches.locket.shared.hermes.HbcOpcodes.OP_GET_ENVIRONMENT
import app.zaxor.patches.locket.shared.hermes.HbcOpcodes.OP_LOAD_CONST_STRING
import app.zaxor.patches.locket.shared.hermes.HbcOpcodes.OP_LOAD_CONST_STRING_LONG_INDEX
import app.zaxor.patches.locket.shared.hermes.HbcOpcodes.OP_LOAD_CONST_TRUE
import app.zaxor.patches.locket.shared.hermes.HbcOpcodes.OP_LOAD_FROM_ENVIRONMENT
import app.zaxor.patches.locket.shared.hermes.HbcOpcodes.OP_LOAD_FROM_ENVIRONMENT_L

/**
 * Structured HBC v96 rewriters for community enhancements integrated into the single-pass
 * [HermesPatcher] session:
 *
 * 1. [applyShowUsernamesInFriendLists]: makes `AddFriendFromContact` always render the `@username`
 *    row in search results and friend suggestions (not only when mutual friends == 0).
 * 2. [applyInjectExtraCaptionPresets]: minifies the bundled `overlay_items` JSON string in-place,
 *    appends 8 decorative emoji/gradient caption cards, and rewrites `overlayItems()` to return it.
 */
internal object CommunityEnhancementsRewriter {

    private val USERNAME_GUARD = hexToBytes("11111403081711920711131714169209170b19180b1719922d17")
    private val OVERLAY_ITEMS_GETTER =
        hexToBytes("2900002e000002360100015c7600510201003701020288947300adcc53000102005c00")
    // Timing config inside AnimatedEmojiV2.play() in Locket 1.247.3 (toidicakhia/morphe-app-patches@34a226fd, GPL-3.0).
    private val EMOJI_TIMING_CONFIG =
        hexToBytes("2e090a04370c0907b894370b0c08e15b37080907b8943708080923a753080b0c08400508be62")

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

    fun applyShowUsernamesInFriendLists(
        doc: HbcDocument,
        mutation: HermesMutation.ShowUsernamesInFriendLists,
    ): AppliedSite {
        val offset = findUniqueBytePattern(doc, USERNAME_GUARD, "AddFriendFromContact username guard")
        require(
            doc.byteAt(offset + 7) == 0x92.toByte() &&
                doc.byteAt(offset + 8) == 0x07.toByte() &&
                doc.byteAt(offset + 9) == 0x11.toByte(),
        ) {
            "Unexpected AddFriendFromContact username guard opcodes at offset $offset."
        }
        // Replace 3-byte JmpFalse (+7) with 2-byte Jmp (+10 -> username build block) + 1-byte Unreachable.
        doc.setByte(offset + 7, HbcOpcodes.OP_JMP)
        doc.setByte(offset + 8, 0x0A.toByte())
        doc.setByte(offset + 9, 0x00.toByte())
        return AppliedSite(
            label = mutation.label,
            functionIndex = -1,
            patchOffset = offset + 7,
            byteCount = 3,
            register = 0,
        )
    }

    fun applyInjectExtraCaptionPresets(
        doc: HbcDocument,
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

        val getterOffset = findUniqueBytePattern(doc, OVERLAY_ITEMS_GETTER, "overlayItems() getter")
        val asm = HbcAssembler(doc).apply {
            loadConstString(0, overlayStrId)
            ret(0)
        }
        val replacement = asm.finish()
        require(replacement.size <= OVERLAY_ITEMS_GETTER.size) {
            "Replacement overlayItems() (${replacement.size}B) exceeds original (${OVERLAY_ITEMS_GETTER.size}B)."
        }
        doc.writeBytes(getterOffset, replacement)
        for (i in replacement.size until OVERLAY_ITEMS_GETTER.size) {
            doc.setByte(getterOffset + i, 0x00.toByte())
        }
        return AppliedSite(
            label = mutation.label,
            functionIndex = -1,
            patchOffset = getterOffset,
            byteCount = replacement.size,
            register = 0,
        )
    }

    /**
     * Keeps reaction emoji rain visible when Android's system animation scale is 0 (e.g. Samsung
     * "Remove animations") by rewriting `AnimatedEmojiV2.play()`'s timing config in-place to
     * `{ easing: Easing.quad, reduceMotion: true }` (credit: toidicakhia/morphe-app-patches, GPL-3.0).
     */
    fun applyKeepReactionAnimations(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.KeepReactionAnimations,
    ): AppliedSite {
        val offset = findUniqueBytePattern(doc, EMOJI_TIMING_CONFIG, "AnimatedEmojiV2.play() reaction timing config")
        val easingId = stringIds.getValue("Easing")
        val quadId = stringIds.getValue("quad")
        val easingKeyId = stringIds.getValue("easing")
        val reduceMotionId = stringIds.getValue("reduceMotion")

        val bodyBytes = HbcAssembler(doc).apply {
            loadFromEnv(9, 10, 4)
            // Preserve the exact read-cache slots (7 & 9) already allocated in AnimatedEmojiV2.play().
            getById(8, 9, easingId, explicitCacheIdx = 7)
            getById(8, 8, quadId, explicitCacheIdx = 9)
            putNewOwnById(5, 8, easingKeyId)
            loadConstOp(OP_LOAD_CONST_TRUE, 8)
            putNewOwnById(5, 8, reduceMotionId)
        }.finish()

        val padBytes = EMOJI_TIMING_CONFIG.size - 5 - bodyBytes.size
        require(padBytes >= 0) {
            "KeepReactionAnimations replacement body (${bodyBytes.size}B + 5B jmp) exceeds ${EMOJI_TIMING_CONFIG.size}B."
        }

        val replacement = HbcAssembler(doc).apply {
            val body = createLabel("emojiTimingBody")
            jmp(body)
            if (padBytes > 0) emitRaw(ByteArray(padBytes))
            bind(body)
            emitRaw(bodyBytes)
        }.finish()

        require(replacement.size == EMOJI_TIMING_CONFIG.size) {
            "KeepReactionAnimations replacement size mismatch (${replacement.size} != ${EMOJI_TIMING_CONFIG.size})."
        }

        doc.writeBytes(offset, replacement)
        return AppliedSite(
            label = mutation.label,
            functionIndex = -1,
            patchOffset = offset,
            byteCount = replacement.size,
            register = 8,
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
     * Guards `androidWidgetRewindMonthlySchedule()` (`func#17007`) behind `RNFBConfigModule[configKey]`:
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

    private fun findUniqueBytePattern(doc: HbcDocument, pattern: ByteArray, label: String): Int {
        val limit = doc.origContentEnd - pattern.size
        var found = -1
        var i = HbcDocument.HEADER_SIZE
        val first = pattern[0]
        while (i <= limit) {
            if (doc.byteAt(i) == first) {
                var match = true
                for (j in 1 until pattern.size) {
                    if (doc.byteAt(i + j) != pattern[j]) {
                        match = false
                        break
                    }
                }
                if (match) {
                    require(found < 0) { "Ambiguous match for $label (multiple sites found)." }
                    found = i
                }
            }
            i++
        }
        require(found >= 0) { "Could not locate $label in Hermes bundle." }
        return found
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

    private fun hexToBytes(hex: String): ByteArray {
        require(hex.length % 2 == 0)
        return ByteArray(hex.length / 2) { idx ->
            hex.substring(idx * 2, idx * 2 + 2).toInt(16).toByte()
        }
    }
}
