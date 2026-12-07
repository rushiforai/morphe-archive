// patches/src/main/kotlin/app/zaxor/patches/locket/shared/hermes/Wave11HermesRewriter.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Dynamic HBC v96 rewriters for Wave 11 native Hermes features

package app.zaxor.patches.locket.shared.hermes

import app.zaxor.patches.locket.shared.hermes.HbcDocument.Companion.FLAG_HAS_DEBUG_INFO
import app.zaxor.patches.locket.shared.hermes.HbcDocument.Companion.MAX_SMALL_FRAME_SIZE
import app.zaxor.patches.locket.shared.hermes.HbcOpcodes.CALL2_OUTGOING_SLOTS
import app.zaxor.patches.locket.shared.hermes.HbcOpcodes.OP_JMP_LONG
import app.zaxor.patches.locket.shared.hermes.HbcOpcodes.OP_LOAD_CONST_NULL
import app.zaxor.patches.locket.shared.hermes.HbcOpcodes.OP_LOAD_CONST_TRUE
import app.zaxor.patches.locket.shared.hermes.HbcOpcodes.OP_LOAD_CONST_UNDEFINED
import app.zaxor.patches.locket.shared.hermes.HbcOpcodes.OP_STORE_TO_ENVIRONMENT
import app.zaxor.patches.locket.shared.hermes.HbcOpcodes.OP_STORE_TO_ENVIRONMENT_L

/**
 * Dynamic, zero-hardcoded-offset Hermes HBC v96 rewriters for Wave 11:
 * 1. [applySpoofMusicCaption]: intercepts `NowPlayingButton.onPress` (`t4` inside
 *    `MusicCaptionOverlayWritePath`), reads custom `MusicCaptionData` JSON from
 *    `RNFBConfigModule["song_title"]`, parses via `JSON.parse`, and invokes Locket's real
 *    `setMusicCaptionData` closure slot dynamically discovered from `MusicCaptionOverlayWritePath`.
 * 2. [applySpoofStarSignSeason]: injects a compact trampoline into `getStarSignSeason` right
 *    before `StoreToEnvironment rEnv, 0, rMmdd` so selecting any of the 12 Zodiac signs in
 *    Settings (`125..1225`, or `0` for Auto) switches Locket's native Star Sign card all year.
 * 3. [applyForceSelfCelebrityBadge]: injects a compact trampoline into `RegularHistoryCellMetadata`
 *    right after `GetById rCeleb, props, "showCelebrityBadge"` to display Locket's native
 *    verified Celebrity star badge on the user's own moments (`itsMe === true`) when enabled.
 * 4. [applyUnlockHistoryCacheAndEvents]: guards `androidJournalingCachedMonths`,
 *    `androidHistoryCacheIgnoreReachedEnd`, `maxFriendsCount`, and `getBirthdayFeatureConfig`
 *    behind `RNFBConfigModule` with dynamic integer caps and a schema-valid Birthday object.
 */
internal object Wave11HermesRewriter {

    /**
     * Dynamically locates `setMusicCaptionData`'s closure environment slot in
     * `MusicCaptionOverlayWritePath`, then wraps the Now Playing button press handler (`t4`) so
     * tapping "Now Playing" injects the user's custom track JSON via `setMusicCaptionData(JSON.parse(...))`.
     */
    fun applySpoofMusicCaption(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.SpoofMusicCaption,
    ): RelocationResult {
        // 1. Dynamically discover which environment slot holds `setMusicCaptionData` in the outer component.
        val outerFn = RNFBConfigGuardRewriter.findUniqueTarget(
            doc = doc,
            stringIds = stringIds,
            functionName = "MusicCaptionOverlayWritePath",
            requiredStrings = listOf("setMusicCaptionData"),
        )
        val outerCode = doc.copySlice(outerFn.codeOffset, outerFn.codeSize)
        val setterStrId = stringIds.getValue("setMusicCaptionData")
        val setMusicSlot = findStoredEnvSlotAfterGetById(outerCode, setterStrId)
        require(setMusicSlot >= 0) {
            "Could not locate StoreToEnvironment for 'setMusicCaptionData' in MusicCaptionOverlayWritePath fn#${outerFn.index}."
        }

        // 2. Locate the unique `t4` onPress callback inside MusicCaptionOverlayWritePath.
        val targetFn = RNFBConfigGuardRewriter.findUniqueTarget(
            doc = doc,
            stringIds = stringIds,
            functionName = "t4",
            requiredStrings = listOf("logMusicCaptionPickSongTapped", "apple", "apple_music"),
        )
        val fn = doc.readFunctionMeta(targetFn.index)
        require(!fn.overflowed && (fn.flags and FLAG_HAS_DEBUG_INFO) == 0) {
            "NowPlaying onPress t4 fn#${fn.index} uses unsupported header/debug flags."
        }

        val origCode = doc.copySlice(fn.codeOffset, fn.codeSize)
        val configKeyId = stringIds.getValue(mutation.configKey)
        val payloadKeyId = stringIds.getValue(mutation.payloadKey)
        val jsonId = stringIds.getValue("JSON")
        val parseId = stringIds.getValue("parse")

        // Locals r0..r5 (6 regs) + Call2 outgoing slots (8) = 14 (matches stock frameSize=14).
        val newFrameSize = maxOf(fn.frameSize, 6 + CALL2_OUTGOING_SLOTS)
        require(newFrameSize <= MAX_SMALL_FRAME_SIZE) {
            "NowPlaying onPress t4 fn#${fn.index} frameSize ($newFrameSize) exceeds SmallFuncHeader max."
        }

        val baseCache = maxOf(fn.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(origCode)) + 1
        val asm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = origCode.size + 220)
        val lblStub = asm.createLabel("musicSpoofStub")
        val lblOrig = asm.createLabel("musicSpoofOrig")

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

        // Original stock Now Playing path (runs when feature disabled or payload absent).
        asm.bind(lblOrig)
        val prefixLen = asm.pc
        asm.emitRaw(origCode)

        // Spoof path: r1 already holds the cached RNFBConfigModule constants object!
        asm.bind(lblStub)
        asm.loadConstString(2, payloadKeyId)
        asm.getByVal(3, 1, 2) // r3 = RNFBConfigModule["song_title"] (JSON string)
        asm.jmpFalse(3, lblOrig)

        // r3 = global.JSON.parse(r3)
        asm.getGlobalObject(0)
        asm.getProp(dst = 2, obj = 0, keyScratchReg = 4, stringId = jsonId)
        asm.jmpFalse(2, lblOrig)
        asm.getProp(dst = 4, obj = 2, keyScratchReg = 5, stringId = parseId)
        asm.jmpFalse(4, lblOrig)
        asm.call2(dst = 3, callee = 4, thisArg = 2, arg0 = 3)
        asm.jmpFalse(3, lblOrig)

        // Invoke parent env[setMusicSlot](parsedMusicData) -> setMusicCaptionData(parsed)
        asm.getEnvironment(0, 0)
        asm.loadFromEnv(2, 0, setMusicSlot)
        asm.jmpFalse(2, lblOrig)
        asm.loadConstOp(OP_LOAD_CONST_UNDEFINED, 0)
        asm.call2(dst = 4, callee = 2, thisArg = 0, arg0 = 3)
        asm.loadConstOp(OP_LOAD_CONST_UNDEFINED, 0)
        asm.ret(0)

        return HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = fn,
            newCode = asm.finish(),
            newFrameSize = newFrameSize,
            newHighestReadCacheIndex = maxOf(fn.highestReadCacheIndex, asm.highestReadCacheIndex),
            siteLabel = "${mutation.label}:NowPlayingButton.onPress(slot=$setMusicSlot)",
            exceptionHandlerDelta = prefixLen,
        )
    }

    /**
     * Dynamically locates `getDate` -> `StoreToEnvironment rEnv, 0, rMmdd` inside `getStarSignSeason`
     * and inserts a trampoline overriding `rMmdd` with `RNFBConfigModule[valueKey]` (`125..1225`)
     * whenever `RNFBConfigModule[configKey]` is enabled and `overrideMmdd` is truthy (> 0).
     */
    fun applySpoofStarSignSeason(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.SpoofStarSignSeason,
    ): RelocationResult {
        val targetRef = RNFBConfigGuardRewriter.findUniqueTarget(
            doc = doc,
            stringIds = stringIds,
            functionName = "getStarSignSeason",
            requiredStrings = listOf("getMonth", "getDate", "starSignCaptionImageUrl"),
        )
        val fn = doc.readFunctionMeta(targetRef.index)
        require(!fn.overflowed && (fn.flags and FLAG_HAS_DEBUG_INFO) == 0) {
            "getStarSignSeason fn#${fn.index} uses unsupported header/debug flags."
        }

        val origCode = doc.copySlice(fn.codeOffset, fn.codeSize)
        val excHandlers = HbcRelocator.readExceptionHandlers(doc, fn)
        val getDateId = stringIds.getValue("getDate")
        val configKeyId = stringIds.getValue(mutation.configKey)
        val valueKeyId = stringIds.getValue(mutation.valueKey)

        // 1. Find `GetById* ..., "getDate"`.
        var getDateNextPc = -1
        var getDateMatches = 0
        var pos = 0
        while (pos < origCode.size) {
            val step = HbcOpcodes.stepInstruction(origCode, pos, origCode.size)
            val get = HbcDecoder.decodeGetById(origCode, pos)
            if (get != null && get.stringId == getDateId) {
                getDateMatches++
                getDateNextPc = pos + step
            }
            pos += step
        }
        require(getDateMatches == 1 && getDateNextPc >= 0) {
            "Expected 1 GetById('getDate') in getStarSignSeason fn#${fn.index}, found $getDateMatches."
        }

        // 2. Scan forward up to 10 instructions for `StoreToEnvironment rEnv, 0, rMmdd`.
        var scanPos = getDateNextPc
        var scanned = 0
        var storePc = -1
        var rEnv = -1
        var rMmdd = -1
        while (scanPos < origCode.size && scanned < 10) {
            val op = origCode[scanPos]
            val step = HbcOpcodes.stepInstruction(origCode, scanPos, origCode.size)
            if (op == OP_STORE_TO_ENVIRONMENT && step == 4) {
                val envReg = origCode[scanPos + 1].toInt() and 0xFF
                val slot = origCode[scanPos + 2].toInt() and 0xFF
                val valReg = origCode[scanPos + 3].toInt() and 0xFF
                if (slot == 0) {
                    storePc = scanPos
                    rEnv = envReg
                    rMmdd = valReg
                    break
                }
            } else if (op == OP_STORE_TO_ENVIRONMENT_L && step == 5) {
                val envReg = origCode[scanPos + 1].toInt() and 0xFF
                val slot = HbcOpcodes.readU16Le(origCode, scanPos + 2)
                val valReg = origCode[scanPos + 4].toInt() and 0xFF
                if (slot == 0) {
                    storePc = scanPos
                    rEnv = envReg
                    rMmdd = valReg
                    break
                }
            }
            scanPos += step
            scanned++
        }
        require(storePc >= 0 && rEnv >= 0 && rMmdd >= 0) {
            "Could not locate StoreToEnvironment(slot=0) after getDate in getStarSignSeason fn#${fn.index}."
        }

        val (s0, s1, s2) = MomentSaveShareRewriter.findDeadLowRegisters(
            code = origCode,
            atPc = storePc,
            frameSize = fn.frameSize,
            exclude = setOf(rEnv, rMmdd),
            count = 3,
            exceptionHandlers = excHandlers,
        )

        val jumpStub = byteArrayOf(OP_JMP_LONG, 0, 0, 0, 0)
        val insertion = HbcRelocator.insertAndAdjustJumpsWithMap(
            origCode = origCode,
            insertOff = storePc,
            insertedBlock = jumpStub,
            label = "${mutation.label}:getStarSignSeason",
            redirectTargetsAtInsertOff = false,
        )
        val body = insertion.code
        val stubOff = insertion.insertedAtPc
        val trampolineOff = body.size
        HbcOpcodes.writeU32Le(body, stubOff + 1, (trampolineOff - stubOff).toLong() and 0xFFFFFFFFL)
        val resumePc = insertion.origToNewPc.getValue(storePc)

        val baseCache = maxOf(fn.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(body)) + 1
        val asm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = body.size + 190)
        asm.emitRaw(body)

        val lblReadOverride = asm.createLabel("zodiacReadOverride")
        val lblResume = asm.createLabel("zodiacResume")

        RNFBConfigGuardRewriter.emitCachedConfigCheck(
            asm = asm,
            doc = doc,
            stringIds = stringIds,
            r0 = s0,
            r1 = s1,
            r2 = s2,
            configKeyId = configKeyId,
            onTrue = lblReadOverride,
            onFalse = lblResume,
        )

        // s1 holds the cached RNFBConfigModule constants object.
        asm.bind(lblReadOverride)
        asm.loadConstString(s2, valueKeyId)
        asm.getByVal(s2, s1, s2)
        // 0 (Auto) and undefined are both falsy -> preserve real today's date!
        asm.jmpFalse(s2, lblResume)
        asm.mov(rMmdd, s2)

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
            siteLabel = "${mutation.label}:getStarSignSeason",
            exceptionHandlerMap = insertion.origToNewPc,
        )
    }

    /**
     * Dynamically locates `props.itsMe` and `props.showCelebrityBadge` in
     * `RegularHistoryCellMetadata` and injects a trampoline forcing `rCeleb = true` for the
     * user's own moments (`itsMe === true`) when `RNFBConfigModule["showCelebrityBadge"]` is ON.
     */
    fun applyForceSelfCelebrityBadge(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.ForceSelfCelebrityBadge,
    ): RelocationResult {
        val targetRef = RNFBConfigGuardRewriter.findUniqueTarget(
            doc = doc,
            stringIds = stringIds,
            functionName = "RegularHistoryCellMetadata",
            requiredStrings = listOf("itsMe", "showCelebrityBadge", "CelebBadge", "captionOverlay"),
        )
        val fn = doc.readFunctionMeta(targetRef.index)
        require(!fn.overflowed && (fn.flags and FLAG_HAS_DEBUG_INFO) == 0) {
            "RegularHistoryCellMetadata fn#${fn.index} uses unsupported header/debug flags."
        }

        val origCode = doc.copySlice(fn.codeOffset, fn.codeSize)
        val excHandlers = HbcRelocator.readExceptionHandlers(doc, fn)
        val itsMeId = stringIds.getValue("itsMe")
        val celebId = stringIds.getValue("showCelebrityBadge")
        val configKeyId = stringIds.getValue(mutation.configKey)

        var rItsMe = -1
        var itsMeMatches = 0
        var rCeleb = -1
        var rProps = -1
        var celebNextPc = -1
        var celebMatches = 0

        var pos = 0
        while (pos < origCode.size) {
            val step = HbcOpcodes.stepInstruction(origCode, pos, origCode.size)
            val get = HbcDecoder.decodeGetById(origCode, pos)
            if (get != null) {
                if (get.stringId == itsMeId) {
                    itsMeMatches++
                    rItsMe = get.dstReg
                } else if (get.stringId == celebId) {
                    celebMatches++
                    rCeleb = get.dstReg
                    rProps = get.objReg
                    celebNextPc = pos + step
                }
            }
            pos += step
        }
        require(itsMeMatches == 1 && rItsMe >= 0) {
            "Expected 1 GetById('itsMe') in RegularHistoryCellMetadata fn#${fn.index}, found $itsMeMatches."
        }
        require(celebMatches == 1 && rCeleb >= 0 && celebNextPc > 0) {
            "Expected 1 GetById('showCelebrityBadge') in RegularHistoryCellMetadata fn#${fn.index}, found $celebMatches."
        }

        val (s0, s1, s2) = MomentSaveShareRewriter.findDeadLowRegisters(
            code = origCode,
            atPc = celebNextPc,
            frameSize = fn.frameSize,
            exclude = setOf(rProps, rItsMe, rCeleb),
            count = 3,
            exceptionHandlers = excHandlers,
        )

        val jumpStub = byteArrayOf(OP_JMP_LONG, 0, 0, 0, 0)
        val insertion = HbcRelocator.insertAndAdjustJumpsWithMap(
            origCode = origCode,
            insertOff = celebNextPc,
            insertedBlock = jumpStub,
            label = "${mutation.label}:RegularHistoryCellMetadata",
            redirectTargetsAtInsertOff = false,
        )
        val body = insertion.code
        val stubOff = insertion.insertedAtPc
        val trampolineOff = body.size
        HbcOpcodes.writeU32Le(body, stubOff + 1, (trampolineOff - stubOff).toLong() and 0xFFFFFFFFL)
        val resumePc = insertion.origToNewPc.getValue(celebNextPc)

        val baseCache = maxOf(fn.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(body)) + 1
        val asm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = body.size + 180)
        asm.emitRaw(body)

        val lblForceTrue = asm.createLabel("celebBadgeTrue")
        val lblResume = asm.createLabel("celebBadgeResume")

        // Self-only + fast-skip if already true.
        asm.jmpFalse(rItsMe, lblResume)
        asm.jmpTrue(rCeleb, lblResume)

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
        asm.loadConstOp(OP_LOAD_CONST_TRUE, rCeleb)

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
            siteLabel = "${mutation.label}:RegularHistoryCellMetadata",
            exceptionHandlerMap = insertion.origToNewPc,
        )
    }

    /**
     * Guards Locket's 4 History cache, Birthday feature, and client max-friends Remote Config
     * getters behind `RNFBConfigModule[mutation.configKey]`.
     */
    fun applyUnlockHistoryCacheAndEvents(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.UnlockHistoryCacheAndEvents,
    ): RelocationResult {
        val sites = ArrayList<AppliedSite>(4)

        // 1. androidJournalingCachedMonths() -> dynamic months (12..60, default 36).
        sites.addAll(
            RNFBConfigGuardRewriter.applyGuardIntWithRNFBConfig(
                doc = doc,
                stringIds = stringIds,
                mutation = HermesMutation.GuardIntWithRNFBConfig(
                    functionName = "androidJournalingCachedMonths",
                    configKey = mutation.configKey,
                    intValue = mutation.defaultCachedMonths,
                    requiredStrings = listOf("android_journaling_cached_months"),
                    valueKey = mutation.cachedMonthsValueKey,
                ),
            ).sites,
        )

        // 2. androidHistoryCacheIgnoreReachedEnd() -> true.
        sites.addAll(
            RNFBConfigGuardRewriter.applyGuardWithRNFBConfig(
                doc = doc,
                stringIds = stringIds,
                mutation = HermesMutation.GuardWithRNFBConfig(
                    functionName = "androidHistoryCacheIgnoreReachedEnd",
                    configKey = mutation.configKey,
                    stubReturnOpcode = OP_LOAD_CONST_TRUE,
                    requiredStrings = listOf("android_history_cache_ignore_reached_end"),
                ),
            ).sites,
        )

        // 3. maxFriendsCount() -> dynamic client cap (20..100, default 50).
        sites.addAll(
            RNFBConfigGuardRewriter.applyGuardIntWithRNFBConfig(
                doc = doc,
                stringIds = stringIds,
                mutation = HermesMutation.GuardIntWithRNFBConfig(
                    functionName = "maxFriendsCount",
                    configKey = mutation.configKey,
                    intValue = mutation.defaultMaxFriendsCap,
                    requiredStrings = listOf("max_friends_count"),
                    valueKey = mutation.maxFriendsValueKey,
                ),
            ).sites,
        )

        // 4. getBirthdayFeatureConfig() -> { profile_menu: true, prompt_interval: null, show_frame: true }.
        val bdayOrig = RNFBConfigGuardRewriter.findUniqueTarget(
            doc = doc,
            stringIds = stringIds,
            functionName = "getBirthdayFeatureConfig",
            requiredStrings = listOf("birthday_feature_config"),
        )
        val profileMenuId = stringIds.getValue("profile_menu")
        val promptIntervalId = stringIds.getValue("prompt_interval")
        val showFrameId = stringIds.getValue("show_frame")
        sites.addAll(
            RNFBConfigGuardRewriter.guardFunctionBody(
                doc = doc,
                stringIds = stringIds,
                orig = bdayOrig,
                configKey = mutation.configKey,
                siteLabel = "${mutation.label}:getBirthdayFeatureConfig",
            ) { asm ->
                asm.newObject(0)
                asm.loadConstOp(OP_LOAD_CONST_TRUE, 1)
                asm.putNewOwnById(0, 1, profileMenuId)
                asm.loadConstOp(OP_LOAD_CONST_NULL, 2)
                asm.putNewOwnById(0, 2, promptIntervalId)
                asm.putNewOwnById(0, 1, showFrameId)
                asm.ret(0)
            }.sites,
        )

        return RelocationResult(sites)
    }

    /**
     * Scans [code] for `GetById* rDst, ..., targetStrId` immediately followed (within 3 instructions)
     * by `StoreToEnvironment[L] rEnv, slot, rDst`, returning `slot` or `-1` if not found.
     */
    private fun findStoredEnvSlotAfterGetById(code: ByteArray, targetStrId: Int): Int {
        var pos = 0
        while (pos < code.size) {
            val step = HbcOpcodes.stepInstruction(code, pos, code.size)
            val get = HbcDecoder.decodeGetById(code, pos)
            if (get != null && get.stringId == targetStrId) {
                var scan = pos + step
                var count = 0
                while (scan < code.size && count < 3) {
                    val op = code[scan]
                    val sStep = HbcOpcodes.stepInstruction(code, scan, code.size)
                    if (op == OP_STORE_TO_ENVIRONMENT && sStep == 4) {
                        val valReg = code[scan + 3].toInt() and 0xFF
                        if (valReg == get.dstReg) {
                            return code[scan + 2].toInt() and 0xFF
                        }
                    } else if (op == OP_STORE_TO_ENVIRONMENT_L && sStep == 5) {
                        val valReg = code[scan + 4].toInt() and 0xFF
                        if (valReg == get.dstReg) {
                            return HbcOpcodes.readU16Le(code, scan + 2)
                        }
                    }
                    scan += sStep
                    count++
                }
            }
            pos += step
        }
        return -1
    }
}
