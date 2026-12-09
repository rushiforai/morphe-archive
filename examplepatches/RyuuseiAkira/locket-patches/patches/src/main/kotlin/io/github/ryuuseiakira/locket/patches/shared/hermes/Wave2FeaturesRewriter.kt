// patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/shared/hermes/Wave2FeaturesRewriter.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / QR code profile & scanner unlock + Custom quick-reaction bar rewriter

package io.github.ryuuseiakira.locket.patches.shared.hermes

import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcDocument.Companion.FLAG_HAS_DEBUG_INFO
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcDocument.Companion.FLAG_HAS_EXCEPTION_HANDLER
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.CALL2_OUTGOING_SLOTS
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.CALL_HEADER_SLOTS
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_CALL3
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_JMP_FALSE
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_JMP_FALSE_LONG
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_JSTRICT_NOT_EQUAL
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_JSTRICT_NOT_EQUAL_LONG
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_CONST_FALSE
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_CONST_STRING
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_CONST_STRING_LONG_INDEX
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_CONST_TRUE
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_MOV
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_PUT_BY_VAL
import java.text.BreakIterator
import java.util.Locale

/**
 * Implements Wave-2 Hermes mutations:
 *
 * 1. **`UnlockQrCode`**: guards `androidQrCodeConfig` (`fn#16892`) to return
 *    `{ profileEnabled: true, scanningEnabled: true }` (matching `QrCodeConfigJsonCodec`'s
 *    camelCase output schema) while preserving `orig.frameSize` (`17`) for its error `Construct` op.
 * 2. **`CustomQuickReactions`**: guards `quickReactionParams` (`fn#16956`) to construct any
 *    user-configured emoji list at runtime via `global.String.fromCodePoint(...)` (chaining
 *    `.concat(...)` for multi-codepoint emojis) using strictly `Call2` instructions so
 *    `orig.frameSize` (`17`) and exception handler tables remain 100% valid.
 * 3. **`UnlockCatchUpPreview`**: exposes the `"Catch-Up Preview"` Settings row in
 *    `AccountManagementSheet` when `debugMenuEnabled` is `false` (guarded by `androidCatchUpEnabled()`)
 *    and bypasses the release-build `expoConfig?.extra?.isBeta === true` early return inside
 *    `requestCatchUpDebugPreview` (`t2`), guarded behind `RNFBConfigModule[configKey]`.
 */
internal object Wave2FeaturesRewriter {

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

            val loadedStrId = decodeLoadConstStringId(code, pos, debugBlockEnd)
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

    private fun decodeLoadConstStringId(code: ByteArray, pos: Int, codeEnd: Int): Int = when (code[pos]) {
        OP_LOAD_CONST_STRING -> if (pos + 4 <= codeEnd) HbcOpcodes.readU16Le(code, pos + 2) else -1
        OP_LOAD_CONST_STRING_LONG_INDEX -> if (pos + 6 <= codeEnd) HbcOpcodes.readU32Le(code, pos + 2).toInt() else -1
        else -> -1
    }

    private operator fun <T> List<T>.component6(): T = this[5]
}
