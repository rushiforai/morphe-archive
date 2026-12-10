// patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/shared/hermes/FeedAndSocialRewriter.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Feed, history, and social Hermes HBC v96 rewriter (QR unlock, quick reactions, catch-up preview, exact timestamps, streak silencer, friend sync/mute, bulk export)

package io.github.ryuuseiakira.locket.patches.shared.hermes

import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcDocument.Companion.FLAG_HAS_DEBUG_INFO
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcDocument.Companion.FLAG_HAS_EXCEPTION_HANDLER
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcDocument.Companion.MAX_SMALL_FRAME_SIZE
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.CALL2_OUTGOING_SLOTS
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.CALL3_OUTGOING_SLOTS
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.CALL_HEADER_SLOTS
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_CALL2
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_CALL3
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_GET_BY_ID
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_GET_BY_ID_LONG
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_GET_BY_ID_SHORT
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_GET_BY_VAL
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_GET_ENVIRONMENT
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_JMP_FALSE
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_JMP_FALSE_LONG
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_JMP_LONG
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_JSTRICT_NOT_EQUAL
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_JSTRICT_NOT_EQUAL_LONG
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_CONST_FALSE
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_CONST_NULL
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_CONST_TRUE
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_CONST_UINT8
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_CONST_UNDEFINED
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_FROM_ENVIRONMENT
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_FROM_ENVIRONMENT_L
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_MOV
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_PUT_BY_ID
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_PUT_BY_ID_LONG
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_PUT_BY_VAL
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_RET
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcRewriterUtils.allocateFreshScratchRegs
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcRewriterUtils.collectInsnPcs
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcRewriterUtils.findEnvSlotBeforeGetById
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcRewriterUtils.guardWithFallback
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcRewriterUtils.readLoadConstStringId
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcRewriterUtils.requireSmallMutableFn
import java.text.BreakIterator
import java.util.Locale

/**
 * Hermes HBC v96 rewriter for feed, history, friend, and social features:
 *
 * - [applyUnlockQrCode]: unlocks profile QR code & scanner config (`androidQrCodeConfig`).
 * - [applyCustomQuickReactions] (+ [parseEmojiCodePoints]): customizes `quickReactionParams` emojis.
 * - [applyUnlockCatchUpPreview]: exposes Catch-Up Preview in Settings and bypasses the beta gate.
 * - [applyExactTimestamps]: replaces coarse relative timestamps with exact formatted times.
 * - [applyStreakNudgeSilencer]: silences streak reminder notifications and streak nudges.
 * - [applyFriendDirectorySync]: bridges the friends directory to native storage via `VolumeKeyModule`.
 * - [applyLocalFriendMute]: hides muted friends' moments from History and Catch-Up eligibility.
 * - [applyBulkSaveMoments]: caches History moments for native bulk download.
 * - [applyChatExport]: caches conversations and messages for native chat export.
 */
internal object FeedAndSocialRewriter {

    /** Locals `r0..r8` used by the quick-reaction stub (`r8` holds cached RNFBConfigModule constants). */
    private const val QUICK_REACTION_STUB_LOCALS = 9

    private val DELIMITER_REGEX = Regex("[\\s,]+")

    /**
     * Parses a user-supplied emoji configuration string (e.g. `"❤️ 🔥 😂 😭 💀"` or `"❤️🔥😂"`)
     * into 1..9 non-empty Unicode codepoint sequences (`IntArray` per emoji).
     */
    fun parseEmojiCodePoints(raw: String): List<IntArray> {
        val trimmed = raw.trim()
        require(trimmed.isNotEmpty()) { "Quick-reaction emojis string must not be blank." }

        val rawTokens = trimmed
            .split(DELIMITER_REGEX)
            .filter { it.isNotEmpty() }
            .flatMap(::splitGraphemeClusters)

        val emojis = rawTokens.map { token ->
            val cps = ArrayList<Int>(4)
            var i = 0
            while (i < token.length) {
                val cp = Character.codePointAt(token, i)
                cps.add(cp)
                i += Character.charCount(cp)
            }
            cps.toIntArray()
        }.filter { it.isNotEmpty() }

        require(emojis.size in 1..9) {
            "Expected between 1 and 9 quick-reaction emojis, got ${emojis.size}."
        }
        return emojis
    }

    /**
     * Validates that [raw] trims to exactly 1 emoji grapheme cluster (at most 16 UTF-16 code units,
     * no whitespace/comma/pipe separators, matching `LocketEmojiParser` single-emoji bounds) and
     * rejects plain ASCII strings or multi-emoji sequences.
     */
    fun isValidSingleEmoji(raw: String): Boolean {
        val trimmed = raw.trim()
        if (trimmed.isEmpty() || trimmed.length > 16) return false
        if (trimmed.any { it.isWhitespace() || it == ',' || it == '|' }) return false
        val clusters = runCatching { parseEmojiCodePoints(trimmed) }.getOrNull() ?: return false
        if (clusters.size != 1) return false
        return isEmojiCluster(clusters[0])
    }

    private fun isEmojiCluster(cps: IntArray): Boolean {
        if (cps.isEmpty()) return false
        val first = cps[0]
        for (cp in cps) {
            if (cp >= 0x1F000) return true
            if (cp in 0x2600..0x27BF || cp in 0x2300..0x23FF || cp in 0x2B00..0x2BFF) return true
            if (cp == 0x20E3 && (first in 0x30..0x39 || first == 0x23 || first == 0x2A)) return true
            if (cp == 0x00A9 || cp == 0x00AE || cp == 0x203C || cp == 0x2049 ||
                cp == 0x2122 || cp == 0x2139 || cp in 0x2194..0x21AA ||
                cp in 0x25AA..0x25FE || cp == 0x3030 || cp == 0x303D ||
                cp == 0x3297 || cp == 0x3299
            ) {
                return true
            }
        }
        return false
    }

    private fun splitGraphemeClusters(text: String): List<String> {
        val iter = BreakIterator.getCharacterInstance(Locale.ROOT)
        iter.setText(text)
        val rawClusters = ArrayList<String>()
        var start = iter.first()
        var end = iter.next()
        while (end != BreakIterator.DONE) {
            val sub = text.substring(start, end).trim()
            if (sub.isNotEmpty()) rawClusters.add(sub)
            start = end
            end = iter.next()
        }

        // Coalesce ZWJ (U+200D), variation selectors, and Fitzpatrick skin-tone modifiers across older ICU tables.
        val merged = ArrayList<String>(rawClusters.size)
        for (cluster in rawClusters) {
            val firstCp = Character.codePointAt(cluster, 0)
            val prevEndsZwj = merged.isNotEmpty() &&
                Character.codePointBefore(merged.last(), merged.last().length) == 0x200D
            val isContinuation = firstCp == 0x200D ||
                firstCp in 0xFE0E..0xFE0F ||
                firstCp == 0x20E3 ||
                firstCp in 0x1F3FB..0x1F3FF
            if (merged.isNotEmpty() && (prevEndsZwj || isContinuation)) {
                merged[merged.lastIndex] = merged.last() + cluster
            } else {
                merged.add(cluster)
            }
        }
        return merged
    }

    fun applyUnlockQrCode(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.UnlockQrCode,
    ): RelocationResult {
        val fn = RNFBConfigGuardRewriter.findUniqueTarget(
            doc = doc,
            stringIds = stringIds,
            functionName = "androidQrCodeConfig",
            requiredStrings = listOf("android_qr_code_config", "QrCodeConfigJsonCodec"),
        )
        val profileEnabledId = stringIds.getValue("profileEnabled")
        val scanningEnabledId = stringIds.getValue("scanningEnabled")

        return RNFBConfigGuardRewriter.guardFunctionBody(
            doc = doc,
            stringIds = stringIds,
            orig = fn,
            configKey = mutation.configKey,
            siteLabel = mutation.label,
        ) { asm ->
            asm.newObject(0)
            asm.loadConstOp(OP_LOAD_CONST_TRUE, 1)
            asm.putNewOwnById(0, 1, profileEnabledId)
            asm.putNewOwnById(0, 1, scanningEnabledId)
            asm.ret(0)
        }
    }

    fun applyCustomQuickReactions(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.CustomQuickReactions,
    ): RelocationResult {
        require(mutation.emojiCodePoints.size in 1..9) {
            "CustomQuickReactions requires 1..9 emojis, got ${mutation.emojiCodePoints.size}."
        }
        val fn = RNFBConfigGuardRewriter.findUniqueTarget(
            doc = doc,
            stringIds = stringIds,
            functionName = "quickReactionParams",
            requiredStrings = listOf("quick_reaction_params", "Invalid JSON in quick_reaction_params"),
        )

        val stringCtorId = stringIds.getValue("String")
        val fromCodePointId = stringIds.getValue("fromCodePoint")
        val concatId = stringIds.getValue("concat")
        val suggestionsEnabledId = stringIds.getValue("suggestions_enabled")
        val defaultReactionsId = stringIds.getValue("default_reactions")
        val defaultBonusId = stringIds.getValue("default_bonus_count")
        val freqWeightId = stringIds.getValue("frequency_weight")
        val timeWeightId = stringIds.getValue("time_weight")
        val splitId = stringIds.getValue("split")
        val pipeId = stringIds.getValue("|")
        val emojisValueKeyId = stringIds.getValue(mutation.emojisValueKey)
        val suggestionsValueKeyId = stringIds.getValue(mutation.suggestionsValueKey)

        // Note: fn#16956 has frameSize = 17 and a stack-top `Construct` in its Catch handler.
        // Using strictly `Call2` (8 outgoing slots) with locals r0..r8 needs frameSize >= 17, so
        // `orig.frameSize` (`17`) is preserved with zero stack-top register displacement.
        return RNFBConfigGuardRewriter.guardFunctionBody(
            doc = doc,
            stringIds = stringIds,
            orig = fn,
            configKey = mutation.configKey,
            siteLabel = mutation.label,
            minFrameSize = QUICK_REACTION_STUB_LOCALS + CALL2_OUTGOING_SLOTS,
        ) { asm ->
            // r1 holds cached RNFBConfigModule constants on stub entry; stash in r8.
            asm.mov(8, 1)

            val lblBakedEmojis = asm.createLabel("bakedEmojis")
            val lblBuildResult = asm.createLabel("buildResult")

            // Fast runtime path: if typeof constants[emojisValueKey] === "string" && non-empty, r1 = value.split("|").
            val stringWordId = stringIds.getValue("string")
            asm.loadConstString(5, emojisValueKeyId)
            asm.getByVal(4, 8, 5)
            asm.jmpFalse(4, lblBakedEmojis)
            asm.typeOf(5, 4)
            asm.loadConstString(6, stringWordId)
            asm.jStrictNotEqual(5, 6, lblBakedEmojis)
            asm.getById(5, 4, splitId)
            asm.loadConstString(6, pipeId)
            asm.call2(1, 5, 4, 6)
            asm.jmp(lblBuildResult)

            // Fallback path: construct baked patch-time emoji array via String.fromCodePoint(...).
            asm.bind(lblBakedEmojis)
            // r2 = global.String, r3 = String.fromCodePoint
            asm.getGlobalObject(2)
            asm.getById(2, 2, stringCtorId)
            asm.getById(3, 2, fromCodePointId)

            // r1 = []
            asm.newArray(1, mutation.emojiCodePoints.size)

            for ((idx, cps) in mutation.emojiCodePoints.withIndex()) {
                require(cps.isNotEmpty()) { "Emoji #$idx has empty codepoint sequence." }
                // r4 = String.fromCodePoint(cps[0])
                asm.loadConstInt(5, cps[0])
                asm.call2(4, 3, 2, 5)
                for (k in 1 until cps.size) {
                    // r6 = String.fromCodePoint(cps[k]); r4 = r4.concat(r6)
                    asm.loadConstInt(5, cps[k])
                    asm.call2(6, 3, 2, 5)
                    asm.getById(7, 4, concatId)
                    asm.call2(4, 7, 4, 6)
                }
                asm.putOwnByIndex(1, 4, idx)
            }

            // r0 = { suggestions_enabled: runtime || !pinOrder, default_reactions: r1, default_bonus_count: 10, frequency_weight: 1, time_weight: 1 }
            asm.bind(lblBuildResult)
            asm.newObject(0)
            RNFBConfigGuardRewriter.emitReadConfigValue(asm, rConst = 8, rDst = 4, rTmp = 5, valueKeyId = suggestionsValueKeyId) { dst ->
                asm.loadConstOp(if (mutation.pinOrder) OP_LOAD_CONST_FALSE else OP_LOAD_CONST_TRUE, dst)
            }
            asm.putNewOwnById(0, 4, suggestionsEnabledId)
            asm.putNewOwnById(0, 1, defaultReactionsId)
            asm.loadConstInt(4, 10)
            asm.putNewOwnById(0, 4, defaultBonusId)
            asm.loadConstInt(4, 1)
            asm.putNewOwnById(0, 4, freqWeightId)
            asm.putNewOwnById(0, 4, timeWeightId)
            asm.ret(0)
        }
    }

    fun applyUnlockCatchUpPreview(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.UnlockCatchUpPreview,
    ): RelocationResult {
        val settingsRes = exposeCatchUpPreviewInSettings(doc, stringIds, mutation)
        val previewRes = bypassCatchUpPreviewBetaGate(doc, stringIds, mutation)
        return RelocationResult(sites = settingsRes.sites + previewRes.sites)
    }

    private fun exposeCatchUpPreviewInSettings(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.UnlockCatchUpPreview,
    ): RelocationResult {
        val amsCandidates = doc.functionsNamed(stringIds.getValue("AccountManagementSheet"))
        require(amsCandidates.size == 1) {
            "Expected 1 AccountManagementSheet function, found ${amsCandidates.size}."
        }
        val fn = amsCandidates.single()
        require(!fn.overflowed) { "AccountManagementSheet unexpectedly uses overflowed header." }
        require((fn.flags and FLAG_HAS_EXCEPTION_HANDLER) == 0) {
            "AccountManagementSheet unexpectedly carries exception handlers."
        }
        require((fn.flags and FLAG_HAS_DEBUG_INFO) == 0) {
            "AccountManagementSheet unexpectedly carries debug info."
        }

        val code = doc.copySlice(fn.codeOffset, fn.codeSize)
        val debugMenuEnabledId = stringIds.getValue("debugMenuEnabled")
        val debugTitleId = stringIds.getValue("Debug")
        val androidCatchUpEnabledId = stringIds.getValue("androidCatchUpEnabled")
        val catchUpPreviewId = stringIds.getValue("Catch-Up Preview")
        val jsxId = stringIds.getValue("jsx")
        val sectionId = stringIds.getValue("Section")
        val cellId = stringIds.getValue("Cell")
        val drawableId = stringIds.getValue("LocketVectorDrawable")
        val icPhotoLibraryId = stringIds.getValue("ic_photo_library")
        val catchUpPreviewIconId = stringIds.getValue("catchUpPreviewIcon")
        val resourceNameId = stringIds.getValue("resourceName")
        val styleId = stringIds.getValue("style")
        val iconPropId = stringIds.getValue("icon")
        val titlePropId = stringIds.getValue("title")
        val onPressPropId = stringIds.getValue("onPress")
        val childrenPropId = stringIds.getValue("children")

        // 1. Locate `debugMenuEnabled` check + JmpFalse/JmpFalseLong around the Debug section.
        var debugBlockStart = -1
        var debugBlockEnd = -1
        var rDebugOut = -1
        var pos = 0
        while (pos < code.size) {
            val get = HbcDecoder.decodeGetById(code, pos)
            if (get != null && get.stringId == debugMenuEnabledId) {
                val pJmp = pos + get.len
                val jmp = HbcDecoder.decodeJump(code, pJmp)
                if (jmp != null && (code[pJmp] == OP_JMP_FALSE || code[pJmp] == OP_JMP_FALSE_LONG)) {
                    rDebugOut = get.dstReg
                    debugBlockStart = pJmp + jmp.len
                    debugBlockEnd = jmp.targetRelPc
                    break
                }
            }
            pos += HbcOpcodes.stepInstruction(code, pos, code.size)
        }
        require(rDebugOut >= 0 && debugBlockStart in 0 until debugBlockEnd && debugBlockEnd <= code.size) {
            "Unable to locate debugMenuEnabled Section block in AccountManagementSheet."
        }

        // 2. Extract env slots, undefined reg, and Catch-Up Preview onPress handler from inside the Debug block.
        var rEnvBase = -1
        var slotJsx = -1
        var slotSection = -1
        var slotCell = -1
        var slotDrawable = -1
        var slotStyles = -1
        var slotCatchUpConfig = -1
        var rUndef = -1
        var rOnPress = -1
        var sawCatchUpTitle = false
        val debugScratchRegs = LinkedHashSet<Int>()

        pos = debugBlockStart
        var lastEnv: LoadEnvMatch? = null
        while (pos < debugBlockEnd) {
            val insLen = HbcOpcodes.stepInstruction(code, pos, debugBlockEnd)
            val access = HbcOpcodes.instructionRegAccess(code, pos, debugBlockEnd)
            for (w in access.writes) debugScratchRegs.add(w)

            val env = HbcDecoder.decodeLoadFromEnvironment(code, pos, debugBlockEnd)
            if (env != null) {
                rEnvBase = env.envReg
                lastEnv = env
                pos += env.len
                continue
            }
            val get = HbcDecoder.decodeGetById(code, pos, debugBlockEnd)
            if (get != null && lastEnv != null && get.objReg == lastEnv.dstReg) {
                when (get.stringId) {
                    jsxId -> if (slotJsx < 0) slotJsx = lastEnv.slot
                    sectionId -> if (slotSection < 0) slotSection = lastEnv.slot
                    cellId -> if (slotCell < 0) slotCell = lastEnv.slot
                    drawableId -> if (slotDrawable < 0) slotDrawable = lastEnv.slot
                    catchUpPreviewIconId -> if (slotStyles < 0) slotStyles = lastEnv.slot
                    androidCatchUpEnabledId -> if (slotCatchUpConfig < 0) slotCatchUpConfig = lastEnv.slot
                }
                lastEnv = null
                pos += get.len
                continue
            }
            lastEnv = null

            val loadedStrId = readLoadConstStringId(code, pos, debugBlockEnd) ?: -1
            if (loadedStrId == catchUpPreviewId) {
                sawCatchUpTitle = true
            }
            if (sawCatchUpTitle && rOnPress < 0) {
                val put = HbcDecoder.decodePutNewOwnById(code, pos, debugBlockEnd)
                if (put != null && put.stringId == onPressPropId) {
                    rOnPress = put.valReg
                }
            }
            val call = HbcDecoder.decodeCall(code, pos, debugBlockEnd)
            if (call != null && code[pos] == OP_CALL3 && pos + call.len == debugBlockEnd) {
                require(call.dstReg == rDebugOut) {
                    "Unexpected Debug Section Call3 dstReg=${call.dstReg}, expected r$rDebugOut."
                }
                rUndef = call.argRegs[0]
            }
            pos += insLen
        }
        require(
            rEnvBase >= 0 && slotJsx >= 0 && slotSection >= 0 && slotCell >= 0 &&
                slotDrawable >= 0 && slotStyles >= 0 && slotCatchUpConfig >= 0 &&
                rUndef >= 0 && rOnPress >= 0,
        ) {
            "Missing Catch-Up Preview anchors in AccountManagementSheet Debug block " +
                "(env=$rEnvBase, jsx=$slotJsx, section=$slotSection, cell=$slotCell, " +
                "drawable=$slotDrawable, styles=$slotStyles, cfg=$slotCatchUpConfig, " +
                "undef=$rUndef, onPress=$rOnPress)."
        }

        // 3. Locate the React Compiler memo store `PutByVal(rMemoArr, rSlotReg, rDebugOut); Mov(rMemoTarget, rDebugOut)`.
        var rMemoArr = -1
        var rSlotReg = -1
        var rMemoTarget = -1
        var insertOff = -1
        pos = debugBlockEnd
        var scanSteps = 0
        while (pos < code.size && scanSteps < 32) {
            if (code[pos] == OP_PUT_BY_VAL &&
                pos + 7 <= code.size &&
                (code[pos + 3].toInt() and 0xff) == rDebugOut &&
                code[pos + 4] == OP_MOV &&
                (code[pos + 6].toInt() and 0xff) == rDebugOut
            ) {
                rMemoArr = code[pos + 1].toInt() and 0xff
                rSlotReg = code[pos + 2].toInt() and 0xff
                rMemoTarget = code[pos + 5].toInt() and 0xff
                insertOff = pos
                break
            }
            pos += HbcOpcodes.stepInstruction(code, pos, code.size)
            scanSteps++
        }
        require(insertOff > debugBlockEnd) {
            "Unable to locate Debug section memo PutByVal/Mov in AccountManagementSheet."
        }

        // Verify no jump lands directly on `insertOff` (so both `debugMenuEnabled` branches execute our fallback check).
        pos = 0
        while (pos < code.size) {
            val jmp = HbcDecoder.decodeJump(code, pos, code.size)
            if (jmp != null) {
                require(jmp.targetRelPc != insertOff) {
                    "Unexpected jump at +$pos targeting Catch-Up Preview insertion point +$insertOff."
                }
            }
            pos += HbcOpcodes.stepInstruction(code, pos, code.size)
        }

        // 4. Allocate 6 dead scratch registers below Call3's outgoing frame (`frameSize - 9`).
        val safeCall3Limit = (fn.frameSize - (CALL_HEADER_SLOTS + 3)).coerceAtLeast(0)
        val excluded = setOf(rEnvBase, rUndef, rOnPress, rMemoArr, rSlotReg, rDebugOut, rMemoTarget)
        val deadRegs = ArrayList<Int>(6)
        val candidatePool = debugScratchRegs.filter { it < safeCall3Limit && it !in excluded } +
            ((safeCall3Limit - 1) downTo 0).filter { it !in excluded }
        for (cand in candidatePool.distinct()) {
            if (!HbcDecoder.canReadBeforeWrite(code, listOf(insertOff), cand, fn.frameSize)) {
                deadRegs.add(cand)
                if (deadRegs.size == 6) break
            }
        }
        require(deadRegs.size == 6) {
            "Unable to allocate 6 dead scratch registers below $safeCall3Limit in AccountManagementSheet at +$insertOff."
        }
        val (rProps, rJsxFn, rComp, rIcon, rTmp1, rTmp2) = deadRegs

        val baseCache = maxOf(fn.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(code)) + 1
        val asm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = 224)
        val lblDone = asm.createLabel("catchUpPreviewDone")

        // If full Debug section already rendered (debugMenuEnabled === true), keep it unchanged.
        asm.jmpTrue(rDebugOut, lblDone)

        // Check `androidCatchUpEnabled()` (respects Locket Patches toggle + Master Pause).
        asm.loadFromEnv(rTmp1, rEnvBase, slotCatchUpConfig)
        asm.getById(rTmp1, rTmp1, androidCatchUpEnabledId)
        asm.call1(dst = rTmp1, callee = rTmp1, thisArg = rUndef)
        asm.jmpFalse(rTmp1, lblDone)

        // rJsxFn = env[slotJsx].jsx
        asm.loadFromEnv(rTmp1, rEnvBase, slotJsx)
        asm.getById(rJsxFn, rTmp1, jsxId)

        // rIcon = jsx(LocketVectorDrawable, { resourceName: "ic_photo_library", style: styles.catchUpPreviewIcon })
        asm.loadFromEnv(rTmp1, rEnvBase, slotDrawable)
        asm.getById(rComp, rTmp1, drawableId)
        asm.newObject(rProps)
        asm.loadConstString(rTmp1, icPhotoLibraryId)
        asm.putNewOwnById(rProps, rTmp1, resourceNameId)
        asm.loadFromEnv(rTmp1, rEnvBase, slotStyles)
        asm.getById(rTmp1, rTmp1, catchUpPreviewIconId)
        asm.putNewOwnById(rProps, rTmp1, styleId)
        asm.call3(dst = rIcon, callee = rJsxFn, thisArg = rUndef, arg0 = rComp, arg1 = rProps)

        // rTmp2 = jsx(Cell, { title: "Catch-Up Preview", onPress: rOnPress, icon: rIcon })
        asm.newObject(rProps)
        asm.loadConstString(rTmp1, catchUpPreviewId)
        asm.putNewOwnById(rProps, rTmp1, titlePropId)
        asm.putNewOwnById(rProps, rOnPress, onPressPropId)
        asm.putNewOwnById(rProps, rIcon, iconPropId)
        asm.loadFromEnv(rTmp1, rEnvBase, slotCell)
        asm.getById(rComp, rTmp1, cellId)
        asm.call3(dst = rTmp2, callee = rJsxFn, thisArg = rUndef, arg0 = rComp, arg1 = rProps)

        // rDebugOut = jsx(Section, { title: "Debug", children: rTmp2 })
        asm.newObject(rProps)
        asm.loadConstString(rTmp1, debugTitleId)
        asm.putNewOwnById(rProps, rTmp1, titlePropId)
        asm.putNewOwnById(rProps, rTmp2, childrenPropId)
        asm.loadFromEnv(rTmp1, rEnvBase, slotSection)
        asm.getById(rComp, rTmp1, sectionId)
        asm.call3(dst = rDebugOut, callee = rJsxFn, thisArg = rUndef, arg0 = rComp, arg1 = rProps)

        asm.bind(lblDone)

        val inserted = HbcRelocator.insertAndAdjustJumpsWithMap(
            origCode = code,
            insertOff = insertOff,
            insertedBlock = asm.finish(),
            label = "AccountManagementSheet.catchUpPreview",
        )

        return HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = fn,
            newCode = inserted.code,
            newFrameSize = fn.frameSize,
            newHighestReadCacheIndex = maxOf(fn.highestReadCacheIndex, asm.highestReadCacheIndex),
            siteLabel = "${mutation.label}:AccountManagementSheet",
            exceptionHandlerMap = inserted.origToNewPc,
            exceptionHandlerEndMap = inserted.origEndToNewPc,
        )
    }

    private fun bypassCatchUpPreviewBetaGate(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.UnlockCatchUpPreview,
    ): RelocationResult {
        val fn = RNFBConfigGuardRewriter.findUniqueTarget(
            doc = doc,
            stringIds = stringIds,
            functionName = "t2",
            requiredStrings = listOf(
                "expoConfig",
                "extra",
                "isBeta",
                "flatMap",
                "momentTimestampMillis",
                "lastSeenMs",
                "latestMomentTimestampMs",
            ),
        )
        require(!fn.overflowed) { "requestCatchUpDebugPreview (fn#${fn.index}) uses overflowed header." }
        require((fn.flags and FLAG_HAS_EXCEPTION_HANDLER) == 0) {
            "requestCatchUpDebugPreview (fn#${fn.index}) unexpectedly carries exception handlers."
        }
        require((fn.flags and FLAG_HAS_DEBUG_INFO) == 0) {
            "requestCatchUpDebugPreview (fn#${fn.index}) unexpectedly carries debug info."
        }

        val code = doc.copySlice(fn.codeOffset, fn.codeSize)
        val isBetaId = stringIds.getValue("isBeta")
        val configKeyId = stringIds.getValue(mutation.configKey)

        // Locate `GetById(rIsBeta, ..., "isBeta"); LoadConstTrue(rTrue); JStrictNotEqual[Long](..., rIsBeta, rTrue)`.
        var rIsBeta = -1
        var rTrue = -1
        var insertOff = -1
        var pos = 0
        while (pos < code.size) {
            val get = HbcDecoder.decodeGetById(code, pos)
            if (get != null && get.stringId == isBetaId) {
                val pTrue = pos + get.len
                if (pTrue + 2 <= code.size && code[pTrue] == OP_LOAD_CONST_TRUE) {
                    val candTrue = code[pTrue + 1].toInt() and 0xff
                    val pJmp = pTrue + 2
                    val jmp = HbcDecoder.decodeJump(code, pJmp)
                    val jmpOp = if (pJmp < code.size) code[pJmp] else 0
                    val regPairMatches = when (jmpOp) {
                        OP_JSTRICT_NOT_EQUAL -> pJmp + 4 <= code.size &&
                            setOf(code[pJmp + 2].toInt() and 0xff, code[pJmp + 3].toInt() and 0xff) == setOf(get.dstReg, candTrue)
                        OP_JSTRICT_NOT_EQUAL_LONG -> pJmp + 7 <= code.size &&
                            setOf(code[pJmp + 5].toInt() and 0xff, code[pJmp + 6].toInt() and 0xff) == setOf(get.dstReg, candTrue)
                        else -> false
                    }
                    if (jmp != null && regPairMatches) {
                        rIsBeta = get.dstReg
                        rTrue = candTrue
                        insertOff = pJmp
                        break
                    }
                }
            }
            pos += HbcOpcodes.stepInstruction(code, pos, code.size)
        }
        require(insertOff > 0 && rIsBeta >= 0 && rTrue >= 0) {
            "Unable to locate isBeta !== true guard in requestCatchUpDebugPreview (fn#${fn.index})."
        }

        // Allocate 3 dead scratch registers strictly below Call2's outgoing frame (`frameSize - 8`).
        val safeCall2Limit = (fn.frameSize - CALL2_OUTGOING_SLOTS).coerceAtLeast(0)
        val excluded = setOf(rIsBeta, rTrue)
        val scratch = ArrayList<Int>(3)
        for (cand in 0 until safeCall2Limit) {
            if (cand !in excluded && !HbcDecoder.canReadBeforeWrite(code, listOf(insertOff), cand, fn.frameSize)) {
                scratch.add(cand)
                if (scratch.size == 3) break
            }
        }
        require(scratch.size == 3) {
            "Unable to allocate 3 dead scratch registers below $safeCall2Limit in requestCatchUpDebugPreview (fn#${fn.index}) at +$insertOff."
        }

        val baseCache = maxOf(fn.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(code)) + 1
        val asm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = 96)
        val lblForce = asm.createLabel("forceCatchUpPreview")
        val lblDone = asm.createLabel("keepStockBetaCheck")

        RNFBConfigGuardRewriter.emitCachedConfigCheck(
            asm = asm,
            doc = doc,
            stringIds = stringIds,
            r0 = scratch[0],
            r1 = scratch[1],
            r2 = scratch[2],
            configKeyId = configKeyId,
            onTrue = lblForce,
            onFalse = lblDone,
        )
        asm.bind(lblForce)
        asm.loadConstOp(OP_LOAD_CONST_TRUE, rIsBeta)
        asm.bind(lblDone)

        val inserted = HbcRelocator.insertAndAdjustJumpsWithMap(
            origCode = code,
            insertOff = insertOff,
            insertedBlock = asm.finish(),
            label = "requestCatchUpDebugPreview",
        )

        return HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = fn,
            newCode = inserted.code,
            newFrameSize = fn.frameSize,
            newHighestReadCacheIndex = maxOf(fn.highestReadCacheIndex, asm.highestReadCacheIndex),
            siteLabel = "${mutation.label}:requestCatchUpDebugPreview",
            exceptionHandlerMap = inserted.origToNewPc,
            exceptionHandlerEndMap = inserted.origEndToNewPc,
        )
    }

    private operator fun <T> List<T>.component6(): T = this[5]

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
        requireSmallMutableFn(orig, "conversationsStateReducer")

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
        // Redirect existing jumps targeting PutById (e.g. single-message branch JmpFalse -> putPc)
        // so BOTH 1-message and multi-message branches enter our trampoline before PutById.
        val inserted = HbcRelocator.insertAndAdjustJumpsWithMap(
            origCode = origCode,
            insertOff = putSite.pc,
            insertedBlock = placeholderJmp,
            label = "${mutation.label}:conversationsStateReducer",
            redirectTargetsAtInsertOff = true,
        )
        val newBody = inserted.code
        val jmpSitePc = inserted.insertedAtPc
        val putMovedPc = inserted.origToNewPc.getValue(putSite.pc)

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
        asm.jmpAbsolute(putMovedPc)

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
            exceptionHandlerEndMap = inserted.origEndToNewPc,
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

    private const val HIDDEN_STREAK_THRESHOLD = 999_999

    fun applyStreakNudgeSilencer(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.StreakNudgeSilencer,
    ): RelocationResult {
        val sites = ArrayList<AppliedSite>(2)
        sites.addAll(patchAvailableNotificationSettings(doc, stringIds, mutation).sites)
        sites.addAll(patchGetStreakConfig(doc, stringIds, mutation).sites)
        return RelocationResult(sites)
    }

    /**
     * Unlocks Locket's built-in server-synced `NotificationPreferencesSheet` in Settings when
     * `STREAK_NUDGE_SILENCER` is active by returning all 5 Android notification toggles enabled
     * from `getAvailableNotificationSettings(uid)`.
     */
    private fun patchAvailableNotificationSettings(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.StreakNudgeSilencer,
    ): RelocationResult {
        val orig = RNFBConfigGuardRewriter.findUniqueTarget(
            doc = doc,
            stringIds = stringIds,
            functionName = "getAvailableNotificationSettings",
            requiredStrings = listOf(
                "androidNotificationPreferences",
                "new_rollcall_posts",
                "live_activities",
                "rollcall_prompt",
            ),
        )
        return guardWithFallback(
            doc = doc,
            stringIds = stringIds,
            orig = orig,
            configKey = mutation.configKey,
            siteLabel = "${mutation.label}:notifPrefsSheet",
            minFrameSize = 6 + CALL2_OUTGOING_SLOTS,
        ) { asm, _ ->
            asm.newObject(3)
            asm.loadConstOp(OP_LOAD_CONST_TRUE, 4)
            asm.loadConstOp(OP_LOAD_CONST_FALSE, 5)
            for (key in listOf("new_moments", "memory_moments", "rollcall_prompt", "new_rollcall_posts", "daily_reminder")) {
                asm.loadConstString(2, stringIds.getValue(key))
                asm.putByVal(3, 2, 4)
            }
            asm.loadConstString(2, stringIds.getValue("live_activities"))
            asm.putByVal(3, 2, 5)
            asm.ret(3)
        }
    }

    /**
     * Rewrites `getStreakConfig()` (`fn#16960`) without growing `frameSize` (preserving the
     * stack-top `Construct` in its Catch handler):
     * 1. When `STREAK_NUDGE_SILENCER` and `HIDE_STREAK_COUNTERS_UI` (`RNFBConfigModule["enableStreakRecord"]`)
     *    are both enabled, returns a suppressed config (`enabled=false`, `enableStreakRecord=false`,
     *    `minimumDisplayCount=999_999`, `calendarMinimumStreakVisualizationCount=999_999`).
     * 2. When `STREAK_NUDGE_SILENCER` is enabled and `HIDE_STREAK_COUNTERS_UI` is `false`, runs
     *    stock `getStreakConfig()` and hardens the JSON-parsed return object right before `Ret`
     *    against server rollback (`widgetStreakVisibilitySettingEnabled = true`,
     *    `calendarMinimumStreakVisualizationCount = 1`).
     * 3. When `STREAK_NUDGE_SILENCER` is OFF / Master Pause is ON, executes stock `getStreakConfig()`
     *    completely unmodified.
     */
    private fun patchGetStreakConfig(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.StreakNudgeSilencer,
    ): RelocationResult {
        val orig = RNFBConfigGuardRewriter.findUniqueTarget(
            doc = doc,
            stringIds = stringIds,
            functionName = "getStreakConfig",
            requiredStrings = listOf(
                "streak_config",
                "enabled",
                "enableStreakRecord",
                "minimumDisplayCount",
                "widgetStreakVisibilitySettingEnabled",
                "calendarMinimumStreakVisualizationCount",
            ),
        )
        requireSmallMutableFn(orig, "${mutation.label}:streakConfig")

        val origCode = doc.copySlice(orig.codeOffset, orig.codeSize)
        val origHandlers = HbcRelocator.readExceptionHandlers(doc, orig)
        val minFrameSize = 6 + CALL2_OUTGOING_SLOTS
        val newFrameSize = maxOf(orig.frameSize, minFrameSize)
        require(newFrameSize <= MAX_SMALL_FRAME_SIZE) {
            "getStreakConfig fn#${orig.index} frameSize ($newFrameSize) exceeds SmallFuncHeader max."
        }
        if (orig.frameSize < newFrameSize) {
            require(!HbcDecoder.containsStackTopCallOp(origCode)) {
                "Cannot grow frameSize (${orig.frameSize} -> $newFrameSize) on getStreakConfig fn#${orig.index} containing stack-top call ops."
            }
        }

        val configKeyId = stringIds.getValue(mutation.configKey)
        val hideKeyId = stringIds.getValue(mutation.hideStreakCountersValueKey)
        val widgetVisId = stringIds.getValue("widgetStreakVisibilitySettingEnabled")
        val calMinId = stringIds.getValue("calendarMinimumStreakVisualizationCount")

        // Locate the JSON-parsed return site (`PutNewOwnById*(objReg, ..., 'calendarMinimumStreakVisualizationCount')`
        // immediately followed by `Ret objReg`); fall back to unique `Ret` on minimal synthetic fixtures.
        var hardenRetPc = -1
        var hardenRetReg = -1
        var singleRetPc = -1
        var singleRetReg = -1
        var retCount = 0
        var pos = 0
        while (pos < origCode.size) {
            val len = HbcOpcodes.stepInstruction(origCode, pos, origCode.size)
            val put = HbcDecoder.decodePutNewOwnById(origCode, pos, origCode.size)
            if (put != null && put.stringId == calMinId) {
                val nextPc = pos + len
                if (nextPc + 2 <= origCode.size && origCode[nextPc] == OP_RET) {
                    val rr = origCode[nextPc + 1].toInt() and 0xff
                    if (rr == put.objReg) {
                        hardenRetPc = nextPc
                        hardenRetReg = rr
                    }
                }
            }
            if (origCode[pos] == OP_RET) {
                retCount++
                singleRetPc = pos
                singleRetReg = origCode[pos + 1].toInt() and 0xff
            }
            pos += len
        }
        if (hardenRetPc < 0 && retCount == 1) {
            hardenRetPc = singleRetPc
            hardenRetReg = singleRetReg
        }
        require(hardenRetPc >= 0 && hardenRetReg >= 0) {
            "Could not locate getStreakConfig return site to harden in fn#${orig.index}."
        }

        // Compute 4 Call2-safe dead low registers respecting stock CFG & try/catch handlers so
        // hardening never clobbers registers live in the Catch block (e.g. defaultConfig r0, env r2).
        val livenessPcs = (
            listOf(hardenRetPc) +
                origHandlers.filter { hardenRetPc in it.first..it.second }.map { it.third }
            ).distinct()
        val scratch = MomentSaveShareRewriter.findDeadLowRegistersAtAll(
            code = origCode,
            atPcs = livenessPcs,
            frameSize = newFrameSize,
            exclude = setOf(hardenRetReg),
            count = 4,
            exceptionHandlers = origHandlers,
        )
        val (s0, s1, s2, s3) = scratch

        val baseCache = maxOf(orig.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(origCode)) + 1
        val hardenAsm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = 112)
        val lblApplyHarden = hardenAsm.createLabel("streakHarden")
        val lblKeepStock = hardenAsm.createLabel("streakKeepStock")
        RNFBConfigGuardRewriter.emitCachedConfigCheck(
            asm = hardenAsm,
            doc = doc,
            stringIds = stringIds,
            r0 = s0,
            r1 = s1,
            r2 = s2,
            configKeyId = configKeyId,
            onTrue = lblApplyHarden,
            onFalse = lblKeepStock,
        )
        hardenAsm.bind(lblApplyHarden)
        hardenAsm.loadConstOp(OP_LOAD_CONST_TRUE, s3)
        hardenAsm.loadConstString(s2, widgetVisId)
        hardenAsm.putByVal(hardenRetReg, s2, s3)
        hardenAsm.loadConstInt(s3, 1)
        hardenAsm.loadConstString(s2, calMinId)
        hardenAsm.putByVal(hardenRetReg, s2, s3)
        hardenAsm.bind(lblKeepStock)

        val inserted = HbcRelocator.insertAndAdjustJumpsWithMap(
            origCode = origCode,
            insertOff = hardenRetPc,
            insertedBlock = hardenAsm.finish(),
            label = "${mutation.label}:streakConfigHarden",
            redirectTargetsAtInsertOff = true,
        )
        val hardenedOrigCode = inserted.code

        val asm = HbcAssembler(
            doc,
            initialReadCacheIndex = maxOf(baseCache, hardenAsm.highestReadCacheIndex + 1),
            initialCapacity = hardenedOrigCode.size + 256,
        )
        val lblStub = asm.createLabel("streakStub")
        val lblOrig = asm.createLabel("streakOrig")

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
        for (r in 0 until minOf(6, newFrameSize)) {
            asm.loadConstOp(OP_LOAD_CONST_UNDEFINED, r)
        }
        val prefixLen = asm.pc
        asm.emitRaw(hardenedOrigCode)

        asm.bind(lblStub)
        RNFBConfigGuardRewriter.emitReadConfigValue(
            asm = asm,
            rConst = 1,
            rDst = 0,
            rTmp = 2,
            valueKeyId = hideKeyId,
        ) { dst ->
            asm.loadConstOp(if (mutation.hideStreakCountersDefault) OP_LOAD_CONST_TRUE else OP_LOAD_CONST_FALSE, dst)
        }
        asm.jmpFalse(0, lblOrig)

        asm.newObject(3)
        asm.loadConstOp(OP_LOAD_CONST_FALSE, 4)
        asm.loadConstOp(OP_LOAD_CONST_TRUE, 5)

        asm.loadConstString(2, stringIds.getValue("enabled"))
        asm.putByVal(3, 2, 4)
        asm.loadConstString(2, stringIds.getValue("enableStreakRecord"))
        asm.putByVal(3, 2, 4)
        asm.loadConstString(2, widgetVisId)
        asm.putByVal(3, 2, 5)

        asm.loadConstInt(4, HIDDEN_STREAK_THRESHOLD)
        asm.loadConstString(2, stringIds.getValue("minimumDisplayCount"))
        asm.putByVal(3, 2, 4)
        asm.loadConstString(2, calMinId)
        asm.putByVal(3, 2, 4)
        asm.ret(3)

        val remappedHandlers = if (origHandlers.isNotEmpty()) {
            origHandlers.map { (start, end, target) ->
                Triple(
                    inserted.origToNewPc.getValue(start) + prefixLen,
                    inserted.origEndToNewPc.getValue(end) + prefixLen,
                    inserted.origToNewPc.getValue(target) + prefixLen,
                )
            }
        } else {
            null
        }

        return HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = orig,
            newCode = asm.finish(),
            newFrameSize = newFrameSize,
            newHighestReadCacheIndex = maxOf(orig.highestReadCacheIndex, hardenAsm.highestReadCacheIndex, asm.highestReadCacheIndex),
            siteLabel = "${mutation.label}:streakConfig",
            explicitExceptionHandlers = remappedHandlers,
        )
    }

    /**
     * Forces `obj["hideInviteFriends"] = true` inside `BannerGroup` (`fn#46484`/`46485`) right after
     * `PutNewOwnById(obj, valReg, 'hideInviteFriends')` when `RNFBConfigModule[configKey]`
     * (`HIDE_UPSELLS`) is truthy, hiding the regular Settings Invite Friends banner even when
     * `rewardedReferralsConfig` is nulled out without ever mutating `valReg`.
     */
    fun applyHideSettingsInviteBanner(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.HideSettingsInviteBanner,
    ): RelocationResult {
        val orig = RNFBConfigGuardRewriter.findUniqueTarget(
            doc = doc,
            stringIds = stringIds,
            functionName = "BannerGroup",
            requiredStrings = listOf("hideInviteFriends", "getVisibleBannerKeys"),
        )
        require(orig.paramCount == 2) {
            "BannerGroup fn#${orig.index} has unexpected paramCount=${orig.paramCount}."
        }
        val origCode = doc.copySlice(orig.codeOffset, orig.codeSize)
        requireSmallMutableFn(orig, "BannerGroup", rejectStackTopCalls = true, code = origCode)

        val hideInviteId = stringIds.getValue("hideInviteFriends")
        val configKeyId = stringIds.getValue(mutation.configKey)

        var afterPutPc = -1
        var objReg = -1
        var matches = 0
        var pos = 0
        while (pos < origCode.size) {
            val put = HbcDecoder.decodePutNewOwnById(origCode, pos, origCode.size)
            if (put != null && put.stringId == hideInviteId) {
                afterPutPc = pos + put.len
                objReg = put.objReg
                matches++
            }
            pos += HbcOpcodes.stepInstruction(origCode, pos, origCode.size)
        }
        require(matches == 1 && afterPutPc in 1 until origCode.size && objReg >= 0) {
            "Expected 1 PutNewOwnById(..., 'hideInviteFriends') in BannerGroup fn#${orig.index}, found $matches."
        }

        val scratch = allocateFreshScratchRegs(orig, origCode, count = 4, callSlots = CALL2_OUTGOING_SLOTS)
        val placeholder = byteArrayOf(OP_JMP_LONG, 0, 0, 0, 0)
        val inserted = HbcRelocator.insertAndAdjustJumpsWithMap(
            origCode = origCode,
            insertOff = afterPutPc,
            insertedBlock = placeholder,
            label = "${mutation.label}:BannerGroup",
        )
        val newBody = inserted.code
        val jmpSitePc = inserted.insertedAtPc
        val resumePc = inserted.origToNewPc.getValue(afterPutPc)

        val baseCache = maxOf(orig.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(newBody)) + 1
        val asm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = newBody.size + 128)
        asm.emitRaw(newBody)

        val trampStartPc = asm.pc
        val lblForce = asm.createLabel("hideInviteForce")
        val lblReturn = asm.createLabel("hideInviteRet")

        RNFBConfigGuardRewriter.emitCachedConfigCheck(
            asm = asm,
            doc = doc,
            stringIds = stringIds,
            r0 = scratch.r0,
            r1 = scratch.r1,
            r2 = scratch.r2,
            configKeyId = configKeyId,
            onTrue = lblForce,
            onFalse = lblReturn,
        )
        asm.bind(lblForce)
        asm.loadConstString(scratch.r0, hideInviteId)
        asm.loadConstOp(OP_LOAD_CONST_TRUE, scratch.r1)
        asm.putByVal(objReg, scratch.r0, scratch.r1)
        asm.bind(lblReturn)
        asm.jmpAbsolute(resumePc)

        val finalCode = asm.finish()
        HbcOpcodes.writeU32Le(finalCode, jmpSitePc + 1, (trampStartPc - jmpSitePc).toLong() and 0xffffffffL)

        return HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = orig,
            newCode = finalCode,
            newFrameSize = scratch.newFrameSize,
            newHighestReadCacheIndex = maxOf(orig.highestReadCacheIndex, asm.highestReadCacheIndex),
            siteLabel = "${mutation.label}:BannerGroup",
            exceptionHandlerMap = inserted.origToNewPc,
            exceptionHandlerEndMap = inserted.origEndToNewPc,
        )
    }

    fun applyFriendDirectorySync(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.FriendDirectorySync,
    ): RelocationResult {
        val sites = ArrayList<AppliedSite>(2)
        sites.addAll(patchMainNavNativeModulesCache(doc, stringIds, mutation).sites)
        sites.addAll(patchFriendsProviderSyncHelper(doc, stringIds, mutation).sites)
        return RelocationResult(sites)
    }

    /**
     * Caches `globalThis["NativeModules"] = rnMod.NativeModules` at entry of `MainNavigator`
     * so top-down rendering populates `NativeModules` before child `useEffect`s fire.
     */
    private fun patchMainNavNativeModulesCache(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.FriendDirectorySync,
    ): RelocationResult {
        val orig = RNFBConfigGuardRewriter.findUniqueTarget(
            doc = doc,
            stringIds = stringIds,
            functionName = "MainNavigator",
            requiredStrings = listOf("useNavigationContainerRef", "useAuthState", "useNavigationMode", "main_navigation"),
        )
        requireSmallMutableFn(orig, "MainNavigator")
        val origCode = doc.copySlice(orig.codeOffset, orig.codeSize)

        val appStateId = stringIds.getValue("AppState")
        val addEventListenerId = stringIds.getValue("addEventListener")
        val nativeModulesId = stringIds.getValue("NativeModules")

        val effectFn = HbcDecoder.collectChildClosures(origCode, generatorsOnly = false)
            .distinct()
            .map(doc::readFunctionMeta)
            .firstOrNull { fn ->
                fn.paramCount == 1 && HbcDecoder.containsAllStringRefs(doc, fn, listOf(appStateId, addEventListenerId))
            } ?: throw IllegalArgumentException("Could not locate AppState useEffect closure in MainNavigator fn#${orig.index}.")

        val effectCode = doc.copySlice(effectFn.codeOffset, effectFn.codeSize)
        val rnModEnvSlot = findEnvSlotBeforeGetById(effectCode, envLevel = 1, targetStringId = appStateId)
        require(rnModEnvSlot >= 0) {
            "Could not resolve react-native module env slot from MainNavigator useEffect fn#${effectFn.index}."
        }

        // Stock MainNavigator begins with CreateEnvironment r1; GetEnvironment r13, 0; LoadFromEnvironment r0, r13, 1;
        // GetByIdShort r2, ... -> r0, r1, r2 are dead on entry and require zero extra frame slots.
        val baseCache = maxOf(orig.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(origCode)) + 1
        val asm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = origCode.size + 48)
        val lblOrig = asm.createLabel("mnOrig")

        asm.getEnvironment(0, 0)
        asm.loadFromEnv(0, 0, rnModEnvSlot)
        asm.jmpFalse(0, lblOrig)
        asm.getProp(1, 0, 2, nativeModulesId)
        asm.jmpFalse(1, lblOrig)
        asm.getGlobalObject(0)
        asm.loadConstString(2, nativeModulesId)
        asm.putByVal(0, 2, 1)

        asm.bind(lblOrig)
        for (r in 0 until minOf(3, orig.frameSize)) {
            asm.loadConstOp(OP_LOAD_CONST_UNDEFINED, r)
        }
        val prefixLen = asm.pc
        asm.emitRaw(origCode)

        return HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = orig,
            newCode = asm.finish(),
            newFrameSize = orig.frameSize,
            newHighestReadCacheIndex = maxOf(orig.highestReadCacheIndex, asm.highestReadCacheIndex),
            siteLabel = "${mutation.label}:nativeModules",
            exceptionHandlerDelta = prefixLen,
        )
    }

    /**
     * Hooks `FriendsProvider`'s persistence closure right after `JSON.stringify(friendsArr)` to
     * emit `"locket:friends:" + json` whenever the serialized directory changes.
     */
    private fun patchFriendsProviderSyncHelper(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.FriendDirectorySync,
    ): RelocationResult {
        val provider = RNFBConfigGuardRewriter.findUniqueTarget(
            doc = doc,
            stringIds = stringIds,
            functionName = "FriendsProvider",
            requiredStrings = listOf("useAuthState", "authUserId", "friends", "friendsMinusHidden", "hiddenFriendUids"),
        )
        val providerCode = doc.copySlice(provider.codeOffset, provider.codeSize)

        val setFriendsCountId = stringIds.getValue("setFriendsCount")
        val mmkvId = stringIds.getValue("MMKVStorage")
        val sharedKeysId = stringIds.getValue("WIDGET_SHARED_STORAGE_KEYS")
        val friendsObjectsId = stringIds.getValue("FRIENDS_OBJECTS")
        val stringifyId = stringIds.getValue("stringify")
        val friendsId = stringIds.getValue("friends")

        val syncCandidates = HbcDecoder.collectChildClosures(providerCode, generatorsOnly = false)
            .distinct()
            .map(doc::readFunctionMeta)
            .filter { fn ->
                fn.paramCount == 4 &&
                    HbcDecoder.containsAllStringRefs(
                        doc,
                        fn,
                        listOf(setFriendsCountId, mmkvId, sharedKeysId, friendsObjectsId),
                    )
            }
        require(syncCandidates.size == 1) {
            "Expected 1 paramCount=4 sync closure in FriendsProvider fn#${provider.index}, found ${syncCandidates.size}."
        }
        val orig = syncCandidates.single()
        requireSmallMutableFn(orig, "FriendsProvider sync")
        val origCode = doc.copySlice(orig.codeOffset, orig.codeSize)

        var pos = 0
        var stringifyReg = -1
        var jsonReg = -1
        var insertPc = -1
        while (pos < origCode.size) {
            val op = origCode[pos]
            val len = HbcOpcodes.stepInstruction(origCode, pos, origCode.size)
            val g = HbcDecoder.decodeGetById(origCode, pos)
            if (g != null && g.stringId == stringifyId) {
                stringifyReg = g.dstReg
            } else if (stringifyReg >= 0 && op == OP_CALL2 && (origCode[pos + 2].toInt() and 0xff) == stringifyReg) {
                jsonReg = origCode[pos + 1].toInt() and 0xff
                insertPc = pos + len
                break
            }
            pos += len
        }
        require(jsonReg >= 0 && insertPc > 0) {
            "Could not locate JSON.stringify Call2 anchor in FriendsProvider sync fn#${orig.index}."
        }

        // Allocate 5 fresh scratch registers above stock maxReg; stock fn ends with Call3.
        val maxReg = HbcDecoder.maxUsedLocalRegister(origCode)
        val s0 = maxReg + 1
        val s1 = maxReg + 2
        val s2 = maxReg + 3
        val s3 = maxReg + 4
        val s4 = maxReg + 5
        val newFrameSize = maxOf(
            orig.frameSize,
            s4 + 1 + maxOf(CALL3_OUTGOING_SLOTS, HbcOpcodes.maxFixedCallOutgoingSlots(origCode)),
        )
        require(newFrameSize <= MAX_SMALL_FRAME_SIZE) {
            "FriendsProvider sync fn#${orig.index} frameSize=$newFrameSize exceeds small header."
        }

        val jumpStub = byteArrayOf(OP_JMP_LONG, 0, 0, 0, 0)
        val inserted = HbcRelocator.insertAndAdjustJumpsWithMap(
            origCode = origCode,
            insertOff = insertPc,
            insertedBlock = jumpStub,
            label = "${mutation.label}:sync",
        )
        val body = inserted.code
        val stubOff = inserted.insertedAtPc
        val resumePc = inserted.origToNewPc.getValue(insertPc)

        val baseCache = maxOf(orig.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(body)) + 1
        val asm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = body.size + 180)
        asm.emitRaw(body)

        val trampPc = asm.pc
        val lblSkip = asm.createLabel("fdsSkip")
        asm.getGlobalObject(s0)
        asm.loadConstString(s1, friendsId)
        asm.getByVal(s2, s0, s1)
        asm.jStrictEqual(jsonReg, s2, lblSkip)
        asm.putByVal(s0, s1, jsonReg) // globalThis["friends"] = jsonStr

        CommandChannelRewriter.emitVolumeBridgeTaggedPayload(
            asm = asm,
            stringIds = stringIds,
            rTagStr = s1, // "friends"
            rPayloadStr = jsonReg,
            rMod = s0,
            rTmp0 = s2,
            rTmp1 = s3,
            rTmp2 = s4,
        )

        asm.bind(lblSkip)
        asm.jmpAbsolute(resumePc)

        val finalCode = asm.finish()
        HbcOpcodes.writeU32Le(finalCode, stubOff + 1, (trampPc - stubOff).toLong() and 0xffffffffL)

        return HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = orig,
            newCode = finalCode,
            newFrameSize = newFrameSize,
            newHighestReadCacheIndex = maxOf(orig.highestReadCacheIndex, asm.highestReadCacheIndex),
            siteLabel = "${mutation.label}:sync",
            exceptionHandlerMap = inserted.origToNewPc,
            exceptionHandlerEndMap = inserted.origEndToNewPc,
        )
    }

    fun applyLocalFriendMute(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.LocalFriendMute,
    ): RelocationResult {
        val sites = ArrayList<AppliedSite>(2)
        sites.addAll(patchIsVisibleInHistory(doc, stringIds, mutation).sites)
        sites.addAll(patchCatchUpIsEligible(doc, stringIds, mutation).sites)
        return RelocationResult(sites)
    }

    private fun patchIsVisibleInHistory(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.LocalFriendMute,
    ): RelocationResult {
        val orig = RNFBConfigGuardRewriter.findUniqueTarget(
            doc = doc,
            stringIds = stringIds,
            functionName = "isVisibleInHistory",
            requiredStrings = listOf("user", "group_id", "friendsUids", "hiddenFriendUids"),
        )
        return prependMutedMomentGuard(
            doc = doc,
            stringIds = stringIds,
            orig = orig,
            momentParamIdx = 3,
            extraOwnUidEnvSlot = -1,
            mutation = mutation,
            siteLabel = "${mutation.label}:isVisibleInHistory",
        )
    }

    private fun patchCatchUpIsEligible(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.LocalFriendMute,
    ): RelocationResult {
        val resolveFn = RNFBConfigGuardRewriter.findUniqueTarget(
            doc = doc,
            stringIds = stringIds,
            functionName = "resolveCatchUpStack",
            requiredStrings = listOf("enabled", "lastSeenMs", "cachedMoment", "historyMoments", "currentUserUid"),
        )
        val resolveCode = doc.copySlice(resolveFn.codeOffset, resolveFn.codeSize)
        val userId = stringIds.getValue("user")
        val curUserUidId = stringIds.getValue("currentUserUid")

        val ownUidSlot = findStoredEnvSlotAfterGetById(resolveCode, curUserUidId)
        require(ownUidSlot >= 0) {
            "Could not resolve currentUserUid env slot in resolveCatchUpStack fn#${resolveFn.index}."
        }

        // In HBC, 2 JS parameters = paramCount 3 (including implicit `this` at param 0).
        val eligibleCandidates = HbcDecoder.collectChildClosures(resolveCode, generatorsOnly = false)
            .distinct()
            .map(doc::readFunctionMeta)
            .filter { fn ->
                fn.paramCount == 3 && HbcDecoder.containsAllStringRefs(doc, fn, listOf(userId))
            }
        require(eligibleCandidates.size == 1) {
            "Expected 1 isEligible child closure in resolveCatchUpStack fn#${resolveFn.index}, found ${eligibleCandidates.size}."
        }

        return prependMutedMomentGuard(
            doc = doc,
            stringIds = stringIds,
            orig = eligibleCandidates.single(),
            momentParamIdx = 1,
            extraOwnUidEnvSlot = ownUidSlot,
            mutation = mutation,
            siteLabel = "${mutation.label}:isEligible",
        )
    }

    /**
     * Prepends a lazy-initialized `globalThis.hiddenFriendUids` (`Array<string>`) membership guard
     * at entry of [orig], returning `false` when `param[momentParamIdx]?.user` belongs to a
     * locally muted friend (never muting `authUserId` / `currentUserUid`).
     */
    private fun prependMutedMomentGuard(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        orig: FunctionMeta,
        momentParamIdx: Int,
        extraOwnUidEnvSlot: Int,
        mutation: HermesMutation.LocalFriendMute,
        siteLabel: String,
    ): RelocationResult {
        requireSmallMutableFn(orig, siteLabel)
        val origCode = doc.copySlice(orig.codeOffset, orig.codeSize)

        val configKeyId = stringIds.getValue(mutation.configKey)
        val mutedUidsKeyId = stringIds.getValue(mutation.mutedUidsValueKey)
        val hiddenFriendUidsId = stringIds.getValue("hiddenFriendUids")
        val authUserIdId = stringIds.getValue("authUserId")
        val userId = stringIds.getValue("user")
        val arrayId = stringIds.getValue("Array")
        val isArrayId = stringIds.getValue("isArray")
        val includesId = stringIds.getValue("includes")
        val lengthId = stringIds.getValue("length")
        val stringWordId = stringIds.getValue("string")
        val jsonId = stringIds.getValue("JSON")
        val parseId = stringIds.getValue("parse")

        // Uses r0..r6 (7 locals) + max outgoing call slots.
        val newFrameSize = maxOf(
            orig.frameSize,
            7 + maxOf(CALL2_OUTGOING_SLOTS, HbcOpcodes.maxFixedCallOutgoingSlots(origCode)),
        )
        require(newFrameSize <= MAX_SMALL_FRAME_SIZE) {
            "Muted moment guard frameSize=$newFrameSize exceeds small header on fn#${orig.index}."
        }

        val baseCache = maxOf(orig.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(origCode)) + 1
        val asm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = origCode.size + 280)

        val lblEnabled = asm.createLabel("lfmEnabled")
        val lblHaveArr = asm.createLabel("lfmHaveArr")
        val lblParseInit = asm.createLabel("lfmParseInit")
        val lblInitEmpty = asm.createLabel("lfmInitEmpty")
        val lblStoreArr = asm.createLabel("lfmStoreArr")
        val lblOrig = asm.createLabel("lfmOrig")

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
        // r1 holds cached constants; check if Array.isArray(globalThis["hiddenFriendUids"]).
        asm.getGlobalObject(0)
        asm.loadConstString(2, hiddenFriendUidsId)
        asm.getByVal(3, 0, 2)
        asm.getProp(4, 0, 5, arrayId)
        asm.jmpFalse(4, lblOrig)
        asm.getProp(5, 4, 6, isArrayId)
        asm.jmpFalse(5, lblOrig)
        asm.call2(5, 5, 4, 3)
        asm.jmpTrue(5, lblHaveArr)

        // Lazy cold-init from RNFBConfigModule[mutedUidsValueKey] JSON array.
        asm.loadConstString(4, mutedUidsKeyId)
        asm.getByVal(4, 1, 4)
        asm.typeOf(5, 4)
        asm.loadConstString(6, stringWordId)
        asm.jStrictEqual(5, 6, lblParseInit)
        asm.jmp(lblInitEmpty)

        asm.bind(lblParseInit)
        val parseHandler = asm.emitSafeJsonParse(
            rDst = 3,
            rInput = 4,
            rTmp0 = 5,
            rTmp1 = 6,
            jsonStrId = jsonId,
            parseStrId = parseId,
            onError = lblInitEmpty,
        )
        asm.getGlobalObject(0)
        asm.getProp(4, 0, 5, arrayId)
        asm.jmpFalse(4, lblInitEmpty)
        asm.getProp(5, 4, 6, isArrayId)
        asm.jmpFalse(5, lblInitEmpty)
        asm.call2(5, 5, 4, 3)
        asm.jmpTrue(5, lblStoreArr)

        asm.bind(lblInitEmpty)
        asm.newArray(3, 0)

        asm.bind(lblStoreArr)
        asm.getGlobalObject(0)
        asm.loadConstString(2, hiddenFriendUidsId)
        asm.putByVal(0, 2, 3)

        asm.bind(lblHaveArr)
        asm.getProp(4, 3, 5, lengthId)
        asm.jmpFalse(4, lblOrig)

        asm.loadParam(4, momentParamIdx)
        asm.jmpFalse(4, lblOrig)
        asm.getProp(4, 4, 5, userId)
        asm.jmpFalse(4, lblOrig)

        // Never mute the signed-in user's own moments.
        asm.getGlobalObject(0)
        asm.loadConstString(5, authUserIdId)
        asm.getByVal(5, 0, 5)
        asm.jStrictEqual(4, 5, lblOrig)
        if (extraOwnUidEnvSlot >= 0) {
            asm.getEnvironment(5, 0)
            asm.loadFromEnv(5, 5, extraOwnUidEnvSlot)
            asm.jStrictEqual(4, 5, lblOrig)
        }

        asm.getProp(5, 3, 6, includesId)
        asm.jmpFalse(5, lblOrig)
        asm.call2(5, 5, 3, 4)
        asm.jmpFalse(5, lblOrig)

        asm.loadConstOp(OP_LOAD_CONST_FALSE, 0)
        asm.ret(0)

        asm.bind(lblOrig)
        val resetCount = minOf(7, orig.frameSize)
        for (r in 0 until resetCount) {
            asm.loadConstOp(OP_LOAD_CONST_UNDEFINED, r)
        }
        val prefixLen = asm.pc
        asm.emitRaw(origCode)

        val allHandlers = HbcRelocator.remapExceptionHandlers(doc, orig, delta = prefixLen) + listOf(parseHandler)
        return HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = orig,
            newCode = asm.finish(),
            newFrameSize = newFrameSize,
            newHighestReadCacheIndex = maxOf(orig.highestReadCacheIndex, asm.highestReadCacheIndex),
            siteLabel = siteLabel,
            explicitExceptionHandlers = allHandlers,
        )
    }

    fun applyBulkSaveMoments(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.BulkSaveMoments,
    ): RelocationResult {
        val orig = RNFBConfigGuardRewriter.findUniqueTarget(
            doc = doc,
            stringIds = stringIds,
            functionName = "HistoryProvider",
            requiredStrings = listOf("useAuthState", "authUserId", "moments", "filteredAndSorted"),
        )
        requireSmallMutableFn(orig, "HistoryProvider")
        val origCode = doc.copySlice(orig.codeOffset, orig.codeSize)
        val authUserIdId = stringIds.getValue("authUserId")
        val momentsId = stringIds.getValue("moments")

        var pos = 0
        var envReg = -1
        var authGetReg = -1
        var authEnvSlot = -1
        var momentsGetReg = -1
        var insertPc = -1
        while (pos < origCode.size) {
            val op = origCode[pos]
            val len = HbcOpcodes.stepInstruction(origCode, pos, origCode.size)
            val se = HbcDecoder.decodeStoreEnv(origCode, pos)
            val g = HbcDecoder.decodeGetById(origCode, pos)
            if (g != null && g.stringId == authUserIdId && authGetReg < 0) {
                authGetReg = g.dstReg
            } else if (authGetReg >= 0 && authEnvSlot < 0 && se != null) {
                if (se.valReg == authGetReg) {
                    envReg = se.envReg
                    authEnvSlot = se.slot
                }
            }

            if (g != null && g.stringId == momentsId && momentsGetReg < 0) {
                momentsGetReg = g.dstReg
            } else if (momentsGetReg >= 0 && insertPc < 0 && se != null) {
                if (se.envReg == envReg && se.valReg == momentsGetReg) {
                    insertPc = pos + len
                    break
                }
            }
            pos += len
        }
        require(envReg >= 0 && authEnvSlot >= 0 && momentsGetReg >= 0 && insertPc > 0) {
            "Could not locate authUserId/moments StoreToEnvironment anchors in HistoryProvider fn#${orig.index}."
        }

        val excHandlers = HbcRelocator.readExceptionHandlers(doc, orig)
        val (s0, s1, s2) = MomentSaveShareRewriter.findDeadLowRegisters(
            code = origCode,
            atPc = insertPc,
            frameSize = orig.frameSize,
            exclude = setOf(envReg, momentsGetReg),
            count = 3,
            exceptionHandlers = excHandlers,
        )

        val jumpStub = byteArrayOf(OP_JMP_LONG, 0, 0, 0, 0)
        val inserted = HbcRelocator.insertAndAdjustJumpsWithMap(
            origCode = origCode,
            insertOff = insertPc,
            insertedBlock = jumpStub,
            label = "${mutation.label}:HistoryProvider",
        )
        val body = inserted.code
        val stubOff = inserted.insertedAtPc
        val resumePc = inserted.origToNewPc.getValue(insertPc)

        val baseCache = maxOf(orig.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(body)) + 1
        val asm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = body.size + 64)
        asm.emitRaw(body)

        val trampPc = asm.pc
        asm.getGlobalObject(s0)
        asm.loadConstString(s1, momentsId)
        asm.putByVal(s0, s1, momentsGetReg)
        asm.loadFromEnv(s2, envReg, authEnvSlot)
        asm.loadConstString(s1, authUserIdId)
        asm.putByVal(s0, s1, s2)

        asm.jmpAbsolute(resumePc)

        val finalCode = asm.finish()
        HbcOpcodes.writeU32Le(finalCode, stubOff + 1, (trampPc - stubOff).toLong() and 0xffffffffL)

        return HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = orig,
            newCode = finalCode,
            newFrameSize = orig.frameSize,
            newHighestReadCacheIndex = maxOf(orig.highestReadCacheIndex, asm.highestReadCacheIndex),
            siteLabel = "${mutation.label}:HistoryProvider",
            exceptionHandlerMap = inserted.origToNewPc,
            exceptionHandlerEndMap = inserted.origEndToNewPc,
        )
    }

    fun applyChatExport(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.ChatExport,
    ): RelocationResult {
        val orig = RNFBConfigGuardRewriter.findUniqueTarget(
            doc = doc,
            stringIds = stringIds,
            functionName = "ConversationsProvider",
            requiredStrings = listOf("useAuthState", "authUserId", "conversations"),
        )
        requireSmallMutableFn(orig, "ConversationsProvider")
        val origCode = doc.copySlice(orig.codeOffset, orig.codeSize)
        val authUserIdId = stringIds.getValue("authUserId")
        val conversationsId = stringIds.getValue("conversations")

        var pos = 0
        var authReg = -1
        var convReg = -1
        var insertPc = -1
        while (pos < origCode.size) {
            val len = HbcOpcodes.stepInstruction(origCode, pos, origCode.size)
            val g = HbcDecoder.decodeGetById(origCode, pos)
            if (g != null && g.stringId == authUserIdId && authReg < 0) {
                authReg = g.dstReg
            } else if (g != null && g.stringId == conversationsId && convReg < 0) {
                convReg = g.dstReg
                insertPc = pos + len
                break
            }
            pos += len
        }
        require(authReg >= 0 && convReg >= 0 && insertPc > 0) {
            "Could not locate authUserId/conversations GetById anchors in ConversationsProvider fn#${orig.index}."
        }

        val excHandlers = HbcRelocator.readExceptionHandlers(doc, orig)
        val dead = MomentSaveShareRewriter.findDeadLowRegisters(
            code = origCode,
            atPc = insertPc,
            frameSize = orig.frameSize,
            exclude = setOf(authReg, convReg),
            count = 2,
            exceptionHandlers = excHandlers,
        )
        val s0 = dead[0]
        val s1 = dead[1]

        val jumpStub = byteArrayOf(OP_JMP_LONG, 0, 0, 0, 0)
        val inserted = HbcRelocator.insertAndAdjustJumpsWithMap(
            origCode = origCode,
            insertOff = insertPc,
            insertedBlock = jumpStub,
            label = "${mutation.label}:ConversationsProvider",
        )
        val body = inserted.code
        val stubOff = inserted.insertedAtPc
        val resumePc = inserted.origToNewPc.getValue(insertPc)

        val baseCache = maxOf(orig.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(body)) + 1
        val asm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = body.size + 64)
        asm.emitRaw(body)

        val trampPc = asm.pc
        asm.getGlobalObject(s0)
        asm.loadConstString(s1, conversationsId)
        asm.putByVal(s0, s1, convReg)
        asm.loadConstString(s1, authUserIdId)
        asm.putByVal(s0, s1, authReg)

        asm.jmpAbsolute(resumePc)

        val finalCode = asm.finish()
        HbcOpcodes.writeU32Le(finalCode, stubOff + 1, (trampPc - stubOff).toLong() and 0xffffffffL)

        return HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = orig,
            newCode = finalCode,
            newFrameSize = orig.frameSize,
            newHighestReadCacheIndex = maxOf(orig.highestReadCacheIndex, asm.highestReadCacheIndex),
            siteLabel = "${mutation.label}:ConversationsProvider",
            exceptionHandlerMap = inserted.origToNewPc,
            exceptionHandlerEndMap = inserted.origEndToNewPc,
        )
    }

    private fun findStoredEnvSlotAfterGetById(code: ByteArray, targetStringId: Int): Int {
        var pos = 0
        var targetReg = -1
        while (pos < code.size) {
            val op = code[pos]
            val len = HbcOpcodes.stepInstruction(code, pos, code.size)
            val se = HbcDecoder.decodeStoreEnv(code, pos)
            val g = HbcDecoder.decodeGetById(code, pos)
            if (g != null && g.stringId == targetStringId && targetReg < 0) {
                targetReg = g.dstReg
            } else if (targetReg >= 0 && se != null && se.valReg == targetReg) {
                return se.slot
            }
            pos += len
        }
        return -1
    }

    /**
     * Enables live-toggleable Double-Tap to Quick-React on History moments (default OFF):
     *
     * 1. `ReactionSelectorWithEmojiPicker` (stack-top `Call`, **`frameSize == 44` preserved!**):
     *    publishes the active friend moment's `t3(emoji, intensity)` reaction handler onto
     *    `globalThis["reactToMoment"]` right after `StoreToEnvironment(slot=8)`.
     * 2. `ActivityPill` (`targetMomentUid` truthy iff viewing user's own moment):
     *    clears `globalThis["reactToMoment"] = null` and sets `globalThis.tap.disabled = true`
     *    when an own moment is active (and `false` on friends' moments) so double-tapping an own
     *    moment never fires a stale friend's `t3` closure.
     * 3. `ZoomRotateSnapView` (wraps both photos and videos inside `HistoryCell`):
     *    expands React Compiler's `c(3)` memo cache to `c(4)` tracking `props.isActive`, attaches
     *    cached passive `onTouchStart` / `onTouchEnd` handlers only on the active moment, reloads
     *    `globalThis` on cold/warm `onTouchEnd` entry, guards own-moment / multi-touch / speaker
     *    mute cooldown (`< 350ms`) / tap slop (`<= 20px`, `0..350ms`), detects double-taps
     *    (`0..300ms`, `<= 45px`), cancels any pending video single-tap timer
     *    (`globalThis.tap.timeoutId`), and fires `globalThis.reactToMoment(emoji, 1)`.
     */
    fun applyDoubleTapQuickReact(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.DoubleTapQuickReact,
    ): RelocationResult {
        val sites = ArrayList<AppliedSite>(3)
        sites.addAll(patchReactionSelectorExposeReactToMoment(doc, stringIds, mutation).sites)
        sites.addAll(patchActivityPillClearOwnMomentReact(doc, stringIds, mutation).sites)
        sites.addAll(patchZoomRotateSnapViewDoubleTap(doc, stringIds, mutation).sites)
        return RelocationResult(sites)
    }

    private fun patchReactionSelectorExposeReactToMoment(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.DoubleTapQuickReact,
    ): RelocationResult {
        val orig = RNFBConfigGuardRewriter.findUniqueTarget(
            doc = doc,
            stringIds = stringIds,
            functionName = "ReactionSelectorWithEmojiPicker",
            requiredStrings = listOf("moment", "playReactions", "useReactions", "useEmojiFrequency", "LocketEmojiPicker"),
        )
        requireSmallMutableFn(orig, "ReactionSelectorWithEmojiPicker")
        val origCode = doc.copySlice(orig.codeOffset, orig.codeSize)
        val insnPcs = collectInsnPcs(origCode)

        val reactToMomentId = stringIds.getValue("reactToMoment")
        val t3ReqIds = listOf(
            stringIds.getValue("canonical_uid"),
            stringIds.getValue("user"),
            stringIds.getValue("reactions"),
            stringIds.getValue("bottom"),
            stringIds.getValue("intensity"),
        )

        var closureIdx = -1
        var closureDstReg = -1
        for (i in insnPcs.indices) {
            val cl = HbcDecoder.decodeCreateClosure(origCode, insnPcs[i], generatorsOnly = false) ?: continue
            val targetMeta = doc.readFunctionMeta(cl.funcIdx)
            if (targetMeta.paramCount == 3 && HbcDecoder.containsAllStringRefs(doc, targetMeta, t3ReqIds)) {
                require(closureIdx < 0) {
                    "Ambiguous t3 reaction closure in ReactionSelectorWithEmojiPicker fn#${orig.index}."
                }
                closureIdx = i
                closureDstReg = cl.dstReg
            }
        }
        require(closureIdx >= 0 && closureDstReg >= 0) {
            "Could not locate t3 reaction closure in ReactionSelectorWithEmojiPicker fn#${orig.index}."
        }

        // Locate StoreToEnvironment storing the t3 closure (tracking Mov chains from CreateClosure dstReg).
        var insertOff = -1
        var rT3 = -1
        val t3Regs = HashSet<Int>(4).apply { add(closureDstReg) }
        for (j in (closureIdx + 1) until minOf(insnPcs.size, closureIdx + 16)) {
            val pc = insnPcs[j]
            if (origCode[pc] == OP_MOV) {
                val dst = origCode[pc + 1].toInt() and 0xff
                val src = origCode[pc + 2].toInt() and 0xff
                if (src in t3Regs) {
                    t3Regs.add(dst)
                } else {
                    t3Regs.remove(dst)
                }
                continue
            }
            val se = HbcDecoder.decodeStoreEnv(origCode, pc)
            if (se != null && se.valReg in t3Regs) {
                rT3 = se.valReg
                insertOff = pc + se.len
                break
            }
        }
        require(insertOff > 0 && rT3 >= 0) {
            "Could not locate t3 StoreToEnvironment anchor in ReactionSelectorWithEmojiPicker fn#${orig.index}."
        }

        // CRITICAL: ReactionSelectorWithEmojiPicker contains stack-top `Call` (+965), so frameSize MUST stay unchanged!
        // Allocate 2 exception-aware dead low scratch registers strictly below the call stack-top region.
        val excHandlers = HbcRelocator.readExceptionHandlers(doc, orig)
        val dead = MomentSaveShareRewriter.findDeadLowRegistersAtAll(
            code = origCode,
            atPcs = listOf(insertOff),
            frameSize = orig.frameSize,
            exclude = setOf(rT3),
            count = 2,
            exceptionHandlers = excHandlers,
        )
        val s0 = dead[0]
        val s1 = dead[1]

        // Expose t3 onto globalThis["reactToMoment"] using 0 read-cache slots, 0 calls,
        // and strictly the 2 dead low registers -> frameSize stays 44!
        val asm = HbcAssembler(doc, initialReadCacheIndex = 1, initialCapacity = 24)
        asm.getGlobalObject(s0)
        asm.loadConstString(s1, reactToMomentId)
        asm.putByVal(s0, s1, rT3)

        val inserted = HbcRelocator.insertAndAdjustJumpsWithMap(
            origCode = origCode,
            insertOff = insertOff,
            insertedBlock = asm.finish(),
            label = "${mutation.label}:ReactionSelectorWithEmojiPicker",
            redirectTargetsAtInsertOff = true,
        )

        return HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = orig,
            newCode = inserted.code,
            newFrameSize = orig.frameSize, // MUST preserve exact frameSize (44) for stack-top Call!
            newHighestReadCacheIndex = orig.highestReadCacheIndex,
            siteLabel = "${mutation.label}:ReactionSelectorWithEmojiPicker",
            exceptionHandlerMap = inserted.origToNewPc,
            exceptionHandlerEndMap = inserted.origEndToNewPc,
        )
    }

    /**
     * Prepends an own-moment guard onto `ActivityPill` (`fn#51621` on 1.247.2 / `fn#51623` on
     * 1.247.3): History passes `targetMomentUid = isOwnMoment ? currentMoment.canonical_uid : null`.
     * Whenever `props?.targetMomentUid` is truthy, clears `globalThis["reactToMoment"] = null` and
     * sets `globalThis.tap.disabled = true` so double-tapping the user's own moment can never fire
     * a stale friend's `t3` closure; clears `globalThis.tap.disabled = false` on friends' moments.
     */
    private fun patchActivityPillClearOwnMomentReact(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.DoubleTapQuickReact,
    ): RelocationResult {
        val orig = RNFBConfigGuardRewriter.findUniqueTarget(
            doc = doc,
            stringIds = stringIds,
            functionName = "ActivityPill",
            requiredStrings = listOf("targetMomentUid", "activeReactionsToPlay", "activitySheetVisible"),
        )
        val origCode = doc.copySlice(orig.codeOffset, orig.codeSize)
        requireSmallMutableFn(orig, "ActivityPill", rejectStackTopCalls = true, code = origCode)

        val tapId = stringIds.getValue("tap")
        val targetMomentUidId = stringIds.getValue("targetMomentUid")
        val reactToMomentId = stringIds.getValue("reactToMoment")
        val disabledId = stringIds.getValue("disabled")

        val origMaxReg = HbcDecoder.maxUsedLocalRegister(origCode)
        val s0 = origMaxReg + 1
        val s1 = origMaxReg + 2
        val s2 = origMaxReg + 3
        val s3 = origMaxReg + 4
        val newFrameSize = maxOf(orig.frameSize, s3 + 1 + HbcOpcodes.maxFixedCallOutgoingSlots(origCode))
        require(newFrameSize <= MAX_SMALL_FRAME_SIZE) {
            "ActivityPill fn#${orig.index} frameSize=$newFrameSize exceeds small header."
        }

        // Uses 0 read-cache slots, 0 calls, and strictly high registers disjoint from stock r0..origMaxReg.
        val asm = HbcAssembler(doc, initialReadCacheIndex = 1, initialCapacity = origCode.size + 96)
        val lblHaveTap = asm.createLabel("apHaveTap")
        val lblNotOwn = asm.createLabel("apNotOwn")
        val lblStock = asm.createLabel("apStock")

        asm.getGlobalObject(s0)
        asm.loadConstString(s2, tapId)
        asm.getByVal(s1, s0, s2)
        asm.jmpTrue(s1, lblHaveTap)
        asm.newObject(s1)
        asm.putByVal(s0, s2, s1)

        asm.bind(lblHaveTap)
        asm.loadParam(s2, 1)
        asm.jmpFalse(s2, lblNotOwn)
        asm.loadConstString(s3, targetMomentUidId)
        asm.getByVal(s2, s2, s3)
        asm.jmpFalse(s2, lblNotOwn)

        // Own moment active: wipe stale reactToMoment and disable double-tap react.
        asm.loadConstString(s2, reactToMomentId)
        asm.loadConstOp(OP_LOAD_CONST_NULL, s3)
        asm.putByVal(s0, s2, s3)
        asm.loadConstString(s2, disabledId)
        asm.loadConstOp(OP_LOAD_CONST_TRUE, s3)
        asm.putByVal(s1, s2, s3)
        asm.jmp(lblStock)

        // Friend moment active: re-enable double-tap react.
        asm.bind(lblNotOwn)
        asm.loadConstString(s2, disabledId)
        asm.loadConstOp(OP_LOAD_CONST_FALSE, s3)
        asm.putByVal(s1, s2, s3)

        asm.bind(lblStock)
        val prefixLen = asm.pc
        asm.emitRaw(origCode)

        return HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = orig,
            newCode = asm.finish(),
            newFrameSize = newFrameSize,
            newHighestReadCacheIndex = orig.highestReadCacheIndex,
            siteLabel = "${mutation.label}:ActivityPill",
            exceptionHandlerDelta = prefixLen,
        )
    }

    private fun patchZoomRotateSnapViewDoubleTap(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.DoubleTapQuickReact,
    ): RelocationResult {
        val orig = RNFBConfigGuardRewriter.findUniqueTarget(
            doc = doc,
            stringIds = stringIds,
            functionName = "ZoomRotateSnapView",
            requiredStrings = listOf("useAnimatedStyle", "isActive", "scale", "rotation", "View"),
        )
        val origCode = doc.copySlice(orig.codeOffset, orig.codeSize)
        requireSmallMutableFn(orig, "ZoomRotateSnapView", rejectStackTopCalls = true, code = origCode)
        require((orig.flags and 0x04) != 0) {
            "ZoomRotateSnapView fn#${orig.index} must be strict-mode for unboxed primitive this dispatch."
        }
        require(HbcRelocator.readExceptionHandlers(doc, orig).isEmpty()) {
            "ZoomRotateSnapView fn#${orig.index} unexpectedly carries exception handlers."
        }
        val insnPcs = collectInsnPcs(origCode)

        val cId = stringIds.getValue("c")
        val isActiveId = stringIds.getValue("isActive")
        val childrenId = stringIds.getValue("children")
        val onTouchStartId = stringIds.getValue("onTouchStart")
        val onTouchEndId = stringIds.getValue("onTouchEnd")
        val nativeEventId = stringIds.getValue("nativeEvent")
        val pageXId = stringIds.getValue("pageX")
        val pageYId = stringIds.getValue("pageY")
        val touchesId = stringIds.getValue("touches")
        val changedTouchesId = stringIds.getValue("changedTouches")
        val lengthId = stringIds.getValue("length")
        val tapId = stringIds.getValue("tap")
        val startXId = stringIds.getValue("startX")
        val startYId = stringIds.getValue("startY")
        val startTimeId = stringIds.getValue("startTime")
        val xId = stringIds.getValue("x")
        val yId = stringIds.getValue("y")
        val tsId = stringIds.getValue("ts")
        val muteId = stringIds.getValue("mute")
        val disabledId = stringIds.getValue("disabled")
        val timeoutIdStrId = stringIds.getValue("timeoutId")
        val clearTimeoutId = stringIds.getValue("clearTimeout")
        val bindId = stringIds.getValue("bind")
        val dateId = stringIds.getValue("Date")
        val nowId = stringIds.getValue("now")
        val mathId = stringIds.getValue("Math")
        val absId = stringIds.getValue("abs")
        val numberWordId = stringIds.getValue("number")
        val stringWordId = stringIds.getValue("string")
        val functionWordId = stringIds.getValue("function")
        val stringCtorId = stringIds.getValue("String")
        val fromCodePointId = stringIds.getValue("fromCodePoint")
        val concatId = stringIds.getValue("concat")
        val reactToMomentId = stringIds.getValue("reactToMoment")
        val configKeyId = stringIds.getValue(mutation.configKey)
        val emojiKeyId = stringIds.getValue(mutation.emojiKey)

        // 1. Dynamically extract ZoomRotateSnapView anchors and registers.
        var getEnvEndPc = -1
        var rModEnv = -1
        var cGetIdx = -1
        var cSizePc = -1
        var cSizeReg = -1
        var memoSize = -1
        var rMemo = -1
        var isActiveEndPc = -1
        var rIsActive = -1
        var retPc = -1

        for (i in insnPcs.indices) {
            val pc = insnPcs[i]
            val op = origCode[pc]
            if (getEnvEndPc < 0 && op == OP_GET_ENVIRONMENT && (origCode[pc + 2].toInt() and 0xff) == 0) {
                rModEnv = origCode[pc + 1].toInt() and 0xff
                getEnvEndPc = pc + HbcOpcodes.stepInstruction(origCode, pc, origCode.size)
            }
            val g = HbcDecoder.decodeGetById(origCode, pc)
            if (g != null) {
                if (cGetIdx < 0 && g.stringId == cId) cGetIdx = i
                if (isActiveEndPc < 0 && g.stringId == isActiveId) {
                    rIsActive = g.dstReg
                    isActiveEndPc = pc + g.len
                }
            }
            if (op == OP_RET) {
                retPc = pc
            }
        }
        require(getEnvEndPc > 0 && rModEnv >= 0 && cGetIdx >= 0 && isActiveEndPc > 0 && rIsActive >= 0 && retPc > 0) {
            "Could not resolve core anchors in ZoomRotateSnapView fn#${orig.index}."
        }

        // Resolve `LoadConstUInt8 cSizeReg, memoSize; Call2 rMemo, ..., cSizeReg`.
        for (i in (cGetIdx + 1) until minOf(insnPcs.size - 1, cGetIdx + 6)) {
            val pSize = insnPcs[i]
            val pCall = insnPcs[i + 1]
            if (origCode[pSize] == OP_LOAD_CONST_UINT8 && origCode[pCall] == OP_CALL2) {
                val candReg = origCode[pSize + 1].toInt() and 0xff
                val candSize = origCode[pSize + 2].toInt() and 0xff
                val callArg0 = origCode[pCall + 4].toInt() and 0xff
                if (callArg0 == candReg && candSize in 2..250) {
                    cSizePc = pSize
                    cSizeReg = candReg
                    memoSize = candSize
                    rMemo = origCode[pCall + 1].toInt() and 0xff
                    break
                }
            }
        }
        require(cSizePc > 0 && memoSize >= 2 && rMemo >= 0) {
            "Could not resolve React Compiler c(N) memo cache in ZoomRotateSnapView fn#${orig.index}."
        }

        // Locate memo-hit jump to retPc -> memoHitCheckPc (+119) and memoMissPc (+128).
        var memoHitCheckPc = -1
        var memoMissPc = -1
        for (i in 3 until insnPcs.size) {
            val pc = insnPcs[i]
            val jmp = HbcDecoder.decodeJump(origCode, pc, origCode.size) ?: continue
            if (jmp.targetRelPc != retPc) continue
            val pSlotLoad = insnPcs[i - 2]
            val pGet = insnPcs[i - 1]
            val pPrevCmp = insnPcs[i - 3]
            val prevJmp = HbcDecoder.decodeJump(origCode, pPrevCmp, origCode.size)
            val candMissPc = pc + jmp.len
            if (origCode[pSlotLoad] == OP_LOAD_CONST_UINT8 &&
                (origCode[pSlotLoad + 2].toInt() and 0xff) == memoSize - 1 &&
                origCode[pGet] == OP_GET_BY_VAL &&
                prevJmp != null && prevJmp.targetRelPc == candMissPc
            ) {
                memoHitCheckPc = pSlotLoad
                memoMissPc = candMissPc
                break
            }
        }
        require(memoHitCheckPc > 0 && memoMissPc > memoHitCheckPc) {
            "Could not locate React Compiler memo-hit check in ZoomRotateSnapView fn#${orig.index}."
        }

        // Inside [memoMissPc..retPc), locate `PutNewOwnById(rProps, _, 'children') -> Call3(rElem, ..., rProps)`
        // and final `PutByVal(rMemo, _, rElem)` before `Mov r0, rElem; Ret r0`.
        var jsxCallPc = -1
        var rProps = -1
        var rElem = -1
        var afterMemoStorePc = -1
        for (i in insnPcs.indices) {
            val pc = insnPcs[i]
            if (pc < memoMissPc || pc >= retPc) continue
            if (jsxCallPc < 0 && i + 1 < insnPcs.size) {
                val put = HbcDecoder.decodePutNewOwnById(origCode, pc, origCode.size)
                val nextPc = insnPcs[i + 1]
                if (put != null && put.stringId == childrenId && origCode[nextPc] == OP_CALL3) {
                    val callArg1 = origCode[nextPc + 5].toInt() and 0xff
                    if (callArg1 == put.objReg) {
                        rProps = put.objReg
                        rElem = origCode[nextPc + 1].toInt() and 0xff
                        jsxCallPc = nextPc
                    }
                }
            } else if (jsxCallPc > 0 && pc > jsxCallPc && origCode[pc] == OP_PUT_BY_VAL) {
                val arrReg = origCode[pc + 1].toInt() and 0xff
                val valReg = origCode[pc + 3].toInt() and 0xff
                if (arrReg == rMemo && valReg == rElem) {
                    afterMemoStorePc = pc + HbcOpcodes.stepInstruction(origCode, pc, origCode.size)
                }
            }
        }
        require(jsxCallPc > memoMissPc && rProps >= 0 && rElem >= 0 && afterMemoStorePc > jsxCallPc) {
            "Could not locate Animated.View jsx props / memo store anchors in ZoomRotateSnapView fn#${orig.index}."
        }

        // 2. Allocate 12 dedicated high registers strictly above stock origMaxReg (0 stock register clobber!).
        val origMaxReg = HbcDecoder.maxUsedLocalRegister(origCode)
        val rSavedModEnv = origMaxReg + 1
        val rSavedActive = origMaxReg + 2
        val rS0 = origMaxReg + 3
        val rS1 = origMaxReg + 4
        val rS2 = origMaxReg + 5
        val rS3 = origMaxReg + 6
        val rS4 = origMaxReg + 7
        val rS5 = origMaxReg + 8
        val rS6 = origMaxReg + 9
        val rS7 = origMaxReg + 10
        val rS8 = origMaxReg + 11
        val rS9 = origMaxReg + 12
        val newFrameSize = maxOf(
            orig.frameSize,
            rS9 + 1 + maxOf(CALL3_OUTGOING_SLOTS, HbcOpcodes.maxFixedCallOutgoingSlots(origCode)),
        )
        require(newFrameSize <= MAX_SMALL_FRAME_SIZE) {
            "ZoomRotateSnapView fn#${orig.index} frameSize=$newFrameSize exceeds small header."
        }

        val baseCache = maxOf(orig.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(origCode)) + 1
        val asm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = origCode.size + 720)

        // Pre-bind symbolic labels for every stock jump target + memoMissPc.
        val jumpTargetLabels = HashMap<Int, HbcAssembler.Label>()
        for (pc in insnPcs) {
            val jmp = HbcDecoder.decodeJump(origCode, pc, origCode.size) ?: continue
            jumpTargetLabels.getOrPut(jmp.targetRelPc) { asm.createLabel("zrsOrig_${jmp.targetRelPc}") }
        }
        val lblMemoMiss = jumpTargetLabels.getOrPut(memoMissPc) { asm.createLabel("zrsOrig_$memoMissPc") }

        val lblTouchStart = asm.createLabel("zrsTouchStart")
        val lblTouchEnd = asm.createLabel("zrsTouchEnd")
        val lblHandlerRet = asm.createLabel("zrsHandlerRet")

        // 3. Entry dispatch (strict mode: `this === 1` -> onTouchStart, `this === 2` -> onTouchEnd).
        //    Normal React component render has `this === undefined` and touches ZERO stock registers!
        asm.loadParam(rS0, 0)
        asm.loadConstInt(rS1, 1)
        asm.jStrictEqual(rS0, rS1, lblTouchStart)
        asm.loadConstInt(rS1, 2)
        asm.jStrictEqual(rS0, rS1, lblTouchEnd)

        // 4. Re-emit stock ZoomRotateSnapView with c(N+1) isActive tracking + active-only touch props.
        var cursor = 0
        while (cursor < origCode.size) {
            jumpTargetLabels[cursor]?.let(asm::bind)

            if (cursor == getEnvEndPc) {
                asm.mov(rSavedModEnv, rModEnv)
            }
            if (cursor == isActiveEndPc) {
                asm.mov(rSavedActive, rIsActive)
            }
            if (cursor == memoHitCheckPc) {
                // Invalidate React Compiler memo hit whenever props.isActive changed.
                asm.loadConstInt(rS0, memoSize)
                asm.getByVal(rS1, rMemo, rS0)
                asm.jStrictNotEqual(rS1, rSavedActive, lblMemoMiss)
            }
            if (cursor == jsxCallPc) {
                // Attach cached passive onTouchStart & onTouchEnd handlers ONLY when props.isActive is truthy.
                val lblSkipTouchProps = asm.createLabel("zrsSkipTouchProps")
                val lblHaveTapObj = asm.createLabel("zrsHaveTapObj")
                val lblHaveStartFn = asm.createLabel("zrsHaveStartFn")
                val lblHaveEndFn = asm.createLabel("zrsHaveEndFn")

                asm.jmpFalse(rSavedActive, lblSkipTouchProps)
                asm.getGlobalObject(rS0)
                asm.getProp(rS1, rS0, rS2, tapId)
                asm.jmpTrue(rS1, lblHaveTapObj)
                asm.newObject(rS1)
                asm.loadConstString(rS2, tapId)
                asm.putByVal(rS0, rS2, rS1)

                asm.bind(lblHaveTapObj)
                asm.getProp(rS2, rS1, rS3, onTouchStartId)
                asm.jmpTrue(rS2, lblHaveStartFn)
                asm.createClosure(rS3, rSavedModEnv, orig.index)
                asm.getProp(rS4, rS3, rS5, bindId)
                asm.jmpFalse(rS4, lblSkipTouchProps)
                asm.loadConstInt(rS5, 1)
                asm.call2(rS2, rS4, rS3, rS5)
                asm.loadConstString(rS5, onTouchStartId)
                asm.putByVal(rS1, rS5, rS2)

                asm.bind(lblHaveStartFn)
                asm.getProp(rS3, rS1, rS4, onTouchEndId)
                asm.jmpTrue(rS3, lblHaveEndFn)
                asm.createClosure(rS4, rSavedModEnv, orig.index)
                asm.getProp(rS5, rS4, rS6, bindId)
                asm.jmpFalse(rS5, lblSkipTouchProps)
                asm.loadConstInt(rS6, 2)
                asm.call2(rS3, rS5, rS4, rS6)
                asm.loadConstString(rS6, onTouchEndId)
                asm.putByVal(rS1, rS6, rS3)

                asm.bind(lblHaveEndFn)
                asm.putNewOwnById(rProps, rS2, onTouchStartId)
                asm.putNewOwnById(rProps, rS3, onTouchEndId)

                asm.bind(lblSkipTouchProps)
            }
            if (cursor == afterMemoStorePc) {
                asm.loadConstInt(rS0, memoSize)
                asm.putByVal(rMemo, rS0, rSavedActive)
            }

            val insnLen = HbcOpcodes.stepInstruction(origCode, cursor, origCode.size)
            if (cursor == cSizePc) {
                asm.loadConstInt(cSizeReg, memoSize + 1)
            } else {
                val jmp = HbcDecoder.decodeJump(origCode, cursor, origCode.size)
                if (jmp != null) {
                    asm.emitReboundJump(origCode, cursor, jmp, jumpTargetLabels.getValue(jmp.targetRelPc))
                } else {
                    asm.emitRaw(origCode, cursor, insnLen)
                }
            }
            cursor += insnLen
        }

        // 5. Passive onTouchStart(e) handler (this === 1).
        val lblTsActive = asm.createLabel("zrsTsActive")
        val lblTsHaveTap = asm.createLabel("zrsTsHaveTap")
        val lblTsClearMulti = asm.createLabel("zrsTsClearMulti")
        val lblTsSingleTouch = asm.createLabel("zrsTsSingleTouch")

        asm.bind(lblTouchStart)
        RNFBConfigGuardRewriter.emitCachedConfigCheck(
            asm = asm,
            doc = doc,
            stringIds = stringIds,
            r0 = rS0,
            r1 = rS1,
            r2 = rS2,
            configKeyId = configKeyId,
            onTrue = lblTsActive,
            onFalse = lblHandlerRet,
        )

        asm.bind(lblTsActive)
        asm.loadParam(rS1, 1)
        asm.jmpFalse(rS1, lblHandlerRet)
        asm.getProp(rS2, rS1, rS3, nativeEventId)
        asm.jmpFalse(rS2, lblHandlerRet)

        asm.getGlobalObject(rS0)
        asm.getProp(rS3, rS0, rS4, tapId)
        asm.jmpTrue(rS3, lblTsHaveTap)
        asm.newObject(rS3)
        asm.loadConstString(rS4, tapId)
        asm.putByVal(rS0, rS4, rS3)

        asm.bind(lblTsHaveTap)
        asm.getProp(rS4, rS2, rS5, touchesId)
        asm.jmpFalse(rS4, lblTsSingleTouch)
        asm.getProp(rS4, rS4, rS5, lengthId)
        asm.loadConstInt(rS5, 1)
        asm.jGreater(rS4, rS5, lblTsClearMulti)
        asm.jmp(lblTsSingleTouch)

        asm.bind(lblTsClearMulti)
        asm.loadConstInt(rS4, 0)
        asm.loadConstString(rS5, startTimeId)
        asm.putByVal(rS3, rS5, rS4)
        asm.loadConstString(rS5, tsId)
        asm.putByVal(rS3, rS5, rS4)
        asm.jmp(lblHandlerRet)

        asm.bind(lblTsSingleTouch)
        asm.getProp(rS4, rS2, rS5, pageXId)
        asm.loadConstString(rS5, startXId)
        asm.putByVal(rS3, rS5, rS4)
        asm.getProp(rS4, rS2, rS5, pageYId)
        asm.loadConstString(rS5, startYId)
        asm.putByVal(rS3, rS5, rS4)
        asm.getProp(rS4, rS0, rS5, dateId)
        asm.jmpFalse(rS4, lblHandlerRet)
        asm.getProp(rS5, rS4, rS6, nowId)
        asm.jmpFalse(rS5, lblHandlerRet)
        asm.call1(rS4, rS5, rS4)
        asm.loadConstString(rS5, startTimeId)
        asm.putByVal(rS3, rS5, rS4)
        asm.jmp(lblHandlerRet)

        // 6. Passive onTouchEnd(e) handler (this === 2).
        val lblTeActive = asm.createLabel("zrsTeActive")
        val lblTeCheckChanged = asm.createLabel("zrsTeCheckChanged")
        val lblTeCheckStartTime = asm.createLabel("zrsTeCheckStartTime")
        val lblTeStOk = asm.createLabel("zrsTeStOk")
        val lblTeDtMinOk = asm.createLabel("zrsTeDtMinOk")
        val lblTeDtMaxOk = asm.createLabel("zrsTeDtMaxOk")
        val lblTeMutePos = asm.createLabel("zrsTeMutePos")
        val lblTeMuteOk = asm.createLabel("zrsTeMuteOk")
        val lblTeDxOk = asm.createLabel("zrsTeDxOk")
        val lblTeDyOk = asm.createLabel("zrsTeDyOk")
        val lblTePrevTsOk = asm.createLabel("zrsTePrevTsOk")
        val lblTeGapMinOk = asm.createLabel("zrsTeGapMinOk")
        val lblTeGapMaxOk = asm.createLabel("zrsTeGapMaxOk")
        val lblTeDistXOk = asm.createLabel("zrsTeDistXOk")
        val lblTeFirstTap = asm.createLabel("zrsTeFirstTap")
        val lblTeFireReact = asm.createLabel("zrsTeFireReact")
        val lblTeReadEmoji = asm.createLabel("zrsTeReadEmoji")
        val lblTeFallbackEmoji = asm.createLabel("zrsTeFallbackEmoji")
        val lblTeCallReact = asm.createLabel("zrsTeCallReact")

        asm.bind(lblTouchEnd)
        // rS0 = globalThis, rS1 = RNFBConfigModule constants (preserved until emoji lookup!)
        RNFBConfigGuardRewriter.emitCachedConfigCheck(
            asm = asm,
            doc = doc,
            stringIds = stringIds,
            r0 = rS0,
            r1 = rS1,
            r2 = rS2,
            configKeyId = configKeyId,
            onTrue = lblTeActive,
            onFalse = lblHandlerRet,
        )

        asm.bind(lblTeActive)
        // Reload globalThis into rS0 explicitly: emitLoadConfigObject overwrites r0 on its cold path.
        asm.getGlobalObject(rS0)
        asm.loadParam(rS2, 1)
        asm.jmpFalse(rS2, lblHandlerRet)
        asm.getProp(rS2, rS2, rS3, nativeEventId)
        asm.jmpFalse(rS2, lblHandlerRet)
        asm.getProp(rS3, rS0, rS4, tapId)
        asm.jmpFalse(rS3, lblHandlerRet)

        // Own-moment guard: never quick-react (or cancel own video tap) while ActivityPill owns the active moment.
        asm.getProp(rS4, rS3, rS5, disabledId)
        asm.jmpTrue(rS4, lblHandlerRet)

        // Multi-touch guards: ignore if touches.length > 0 or changedTouches.length > 1.
        asm.getProp(rS4, rS2, rS5, touchesId)
        asm.jmpFalse(rS4, lblTeCheckChanged)
        asm.getProp(rS4, rS4, rS5, lengthId)
        asm.loadConstInt(rS5, 0)
        asm.jGreater(rS4, rS5, lblTsClearMulti)

        asm.bind(lblTeCheckChanged)
        asm.getProp(rS4, rS2, rS5, changedTouchesId)
        asm.jmpFalse(rS4, lblTeCheckStartTime)
        asm.getProp(rS4, rS4, rS5, lengthId)
        asm.loadConstInt(rS5, 1)
        asm.jGreater(rS4, rS5, lblTsClearMulti)

        // Validate & consume tap.startTime (> 0, NaN-safe positive branch).
        asm.bind(lblTeCheckStartTime)
        asm.getProp(rS5, rS3, rS6, startTimeId)
        asm.typeOf(rS6, rS5)
        asm.loadConstString(rS7, numberWordId)
        asm.jStrictNotEqual(rS6, rS7, lblHandlerRet)
        asm.loadConstInt(rS6, 0)
        asm.jGreater(rS5, rS6, lblTeStOk)
        asm.jmp(lblHandlerRet)

        asm.bind(lblTeStOk)
        asm.loadConstString(rS7, startTimeId)
        asm.putByVal(rS3, rS7, rS6)

        // rS4 = now = Date.now()
        asm.getProp(rS6, rS0, rS7, dateId)
        asm.jmpFalse(rS6, lblHandlerRet)
        asm.getProp(rS7, rS6, rS8, nowId)
        asm.jmpFalse(rS7, lblHandlerRet)
        asm.call1(rS4, rS7, rS6)

        // Tap hold guard: 0 <= (now - startTime) <= 350 (NaN & negative skew fail-closed).
        asm.sub(rS6, rS4, rS5)
        asm.loadConstInt(rS7, 0)
        asm.jGreaterEqual(rS6, rS7, lblTeDtMinOk)
        asm.jmp(lblHandlerRet)
        asm.bind(lblTeDtMinOk)
        asm.loadConstInt(rS7, 350)
        asm.jLessEqual(rS6, rS7, lblTeDtMaxOk)
        asm.jmp(lblHandlerRet)
        asm.bind(lblTeDtMaxOk)

        // Speaker mute cooldown guard: ignore if 0 <= (now - tap.mute) < 350.
        asm.getProp(rS6, rS3, rS7, muteId)
        asm.typeOf(rS7, rS6)
        asm.loadConstString(rS8, numberWordId)
        asm.jStrictNotEqual(rS7, rS8, lblTeMuteOk)
        asm.sub(rS6, rS4, rS6)
        asm.loadConstInt(rS7, 0)
        asm.jGreaterEqual(rS6, rS7, lblTeMutePos)
        asm.jmp(lblTeMuteOk)
        asm.bind(lblTeMutePos)
        asm.loadConstInt(rS7, 350)
        asm.jLess(rS6, rS7, lblHandlerRet)
        asm.bind(lblTeMuteOk)

        // Load pageX (rS5), pageY (rS6), Math (rS7), Math.abs (rS8).
        asm.getProp(rS5, rS2, rS9, pageXId)
        asm.getProp(rS6, rS2, rS9, pageYId)
        asm.getProp(rS7, rS0, rS9, mathId)
        asm.jmpFalse(rS7, lblHandlerRet)
        asm.getProp(rS8, rS7, rS9, absId)
        asm.jmpFalse(rS8, lblHandlerRet)

        // Movement slop guard: |pageX - startX| <= 20 && |pageY - startY| <= 20 (NaN-safe).
        asm.getProp(rS9, rS3, rS2, startXId)
        asm.sub(rS9, rS5, rS9)
        asm.call2(rS9, rS8, rS7, rS9)
        asm.loadConstInt(rS2, 20)
        asm.jLessEqual(rS9, rS2, lblTeDxOk)
        asm.jmp(lblHandlerRet)
        asm.bind(lblTeDxOk)

        asm.getProp(rS9, rS3, rS2, startYId)
        asm.sub(rS9, rS6, rS9)
        asm.call2(rS9, rS8, rS7, rS9)
        asm.loadConstInt(rS2, 20)
        asm.jLessEqual(rS9, rS2, lblTeDyOk)
        asm.jmp(lblHandlerRet)
        asm.bind(lblTeDyOk)

        // Double-tap check: prevTs > 0 && 0 <= (now - prevTs) <= 300 && |x - prevX| <= 45 && |y - prevY| <= 45.
        asm.getProp(rS9, rS3, rS2, tsId)
        asm.loadConstInt(rS2, 0)
        asm.jGreater(rS9, rS2, lblTePrevTsOk)
        asm.jmp(lblTeFirstTap)
        asm.bind(lblTePrevTsOk)

        asm.sub(rS9, rS4, rS9)
        asm.loadConstInt(rS2, 0)
        asm.jGreaterEqual(rS9, rS2, lblTeGapMinOk)
        asm.jmp(lblTeFirstTap)
        asm.bind(lblTeGapMinOk)

        asm.loadConstInt(rS2, 300)
        asm.jLessEqual(rS9, rS2, lblTeGapMaxOk)
        asm.jmp(lblTeFirstTap)
        asm.bind(lblTeGapMaxOk)

        asm.getProp(rS9, rS3, rS2, xId)
        asm.sub(rS9, rS5, rS9)
        asm.call2(rS9, rS8, rS7, rS9)
        asm.loadConstInt(rS2, 45)
        asm.jLessEqual(rS9, rS2, lblTeDistXOk)
        asm.jmp(lblTeFirstTap)
        asm.bind(lblTeDistXOk)

        asm.getProp(rS9, rS3, rS2, yId)
        asm.sub(rS9, rS6, rS9)
        asm.call2(rS9, rS8, rS7, rS9)
        asm.loadConstInt(rS2, 45)
        asm.jLessEqual(rS9, rS2, lblTeFireReact)

        // First tap: record (ts, x, y).
        asm.bind(lblTeFirstTap)
        asm.loadConstString(rS2, tsId)
        asm.putByVal(rS3, rS2, rS4)
        asm.loadConstString(rS2, xId)
        asm.putByVal(rS3, rS2, rS5)
        asm.loadConstString(rS2, yId)
        asm.putByVal(rS3, rS2, rS6)
        asm.jmp(lblHandlerRet)

        // Double-tap confirmed: clear ts (no triple-tap double-send), cancel video single-tap timer, fire reactToMoment(emoji, 1).
        asm.bind(lblTeFireReact)
        asm.loadConstInt(rS2, 0)
        asm.loadConstString(rS9, tsId)
        asm.putByVal(rS3, rS9, rS2)

        asm.getProp(rS4, rS3, rS9, timeoutIdStrId)
        asm.jmpFalse(rS4, lblTeReadEmoji)
        asm.loadConstString(rS9, timeoutIdStrId)
        asm.putByVal(rS3, rS9, rS2)
        asm.getProp(rS5, rS0, rS9, clearTimeoutId)
        asm.jmpFalse(rS5, lblTeReadEmoji)
        asm.call2(rS5, rS5, rS0, rS4)

        asm.bind(lblTeReadEmoji)
        asm.loadConstString(rS5, emojiKeyId)
        asm.getByVal(rS4, rS1, rS5)
        asm.jmpFalse(rS4, lblTeFallbackEmoji)
        asm.typeOf(rS5, rS4)
        asm.loadConstString(rS6, stringWordId)
        asm.jStrictEqual(rS5, rS6, lblTeCallReact)

        // Fallback emoji "❤️" via String.fromCodePoint(0x2764).concat(String.fromCodePoint(0xFE0F)).
        asm.bind(lblTeFallbackEmoji)
        asm.getProp(rS5, rS0, rS6, stringCtorId)
        asm.jmpFalse(rS5, lblHandlerRet)
        asm.getProp(rS6, rS5, rS7, fromCodePointId)
        asm.jmpFalse(rS6, lblHandlerRet)
        asm.loadConstInt(rS7, 0x2764)
        asm.call2(rS4, rS6, rS5, rS7)
        asm.loadConstInt(rS7, 0xFE0F)
        asm.call2(rS7, rS6, rS5, rS7)
        asm.getProp(rS8, rS4, rS9, concatId)
        asm.jmpFalse(rS8, lblTeCallReact)
        asm.call2(rS4, rS8, rS4, rS7)

        asm.bind(lblTeCallReact)
        asm.getProp(rS5, rS0, rS6, reactToMomentId)
        asm.typeOf(rS6, rS5)
        asm.loadConstString(rS7, functionWordId)
        asm.jStrictNotEqual(rS6, rS7, lblHandlerRet)
        asm.loadConstOp(OP_LOAD_CONST_UNDEFINED, rS6)
        asm.loadConstInt(rS7, 1)
        asm.call3(rS5, rS5, rS6, rS4, rS7)

        asm.bind(lblHandlerRet)
        asm.loadConstOp(OP_LOAD_CONST_UNDEFINED, rS0)
        asm.ret(rS0)

        return HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = orig,
            newCode = asm.finish(),
            newFrameSize = newFrameSize,
            newHighestReadCacheIndex = maxOf(orig.highestReadCacheIndex, asm.highestReadCacheIndex),
            siteLabel = "${mutation.label}:ZoomRotateSnapView",
            explicitExceptionHandlers = emptyList(),
        )
    }
}
