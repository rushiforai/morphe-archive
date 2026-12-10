/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/shared/hermes/Wave11HermesRewriter.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Dynamic HBC v96 rewriters for Wave 11 native Hermes features

package app.zaxor.patches.locket.shared.hermes

import app.zaxor.patches.locket.shared.hermes.HbcDocument.Companion.FLAG_HAS_DEBUG_INFO
import app.zaxor.patches.locket.shared.hermes.HbcDocument.Companion.MAX_SMALL_FRAME_SIZE
import app.zaxor.patches.locket.shared.hermes.HbcOpcodes.CALL2_OUTGOING_SLOTS
import app.zaxor.patches.locket.shared.hermes.HbcOpcodes.CALL_HEADER_SLOTS
import app.zaxor.patches.locket.shared.hermes.HbcOpcodes.OP_CALL2
import app.zaxor.patches.locket.shared.hermes.HbcOpcodes.OP_CREATE_CLOSURE
import app.zaxor.patches.locket.shared.hermes.HbcOpcodes.OP_CREATE_CLOSURE_LONG_INDEX
import app.zaxor.patches.locket.shared.hermes.HbcOpcodes.OP_JMP_LONG
import app.zaxor.patches.locket.shared.hermes.HbcOpcodes.OP_LOAD_CONST_NULL
import app.zaxor.patches.locket.shared.hermes.HbcOpcodes.OP_LOAD_CONST_STRING
import app.zaxor.patches.locket.shared.hermes.HbcOpcodes.OP_LOAD_CONST_STRING_LONG_INDEX
import app.zaxor.patches.locket.shared.hermes.HbcOpcodes.OP_LOAD_CONST_TRUE
import app.zaxor.patches.locket.shared.hermes.HbcOpcodes.OP_LOAD_CONST_UNDEFINED
import app.zaxor.patches.locket.shared.hermes.HbcOpcodes.OP_LOAD_FROM_ENVIRONMENT
import app.zaxor.patches.locket.shared.hermes.HbcOpcodes.OP_LOAD_FROM_ENVIRONMENT_L
import app.zaxor.patches.locket.shared.hermes.HbcOpcodes.OP_MOV
import app.zaxor.patches.locket.shared.hermes.HbcOpcodes.OP_STORE_TO_ENVIRONMENT
import app.zaxor.patches.locket.shared.hermes.HbcOpcodes.OP_STORE_TO_ENVIRONMENT_L

/**
 * Dynamic, zero-hardcoded-offset Hermes HBC v96 rewriters for Wave 11:
 * 1. [applySpoofMusicCaption]: intercepts BOTH `NowPlayingButton.onPress` (`t5`) and
 *    `MusicInfo.onPress` (`t4`) inside `MusicCaptionOverlayWritePath`, bridging live via
 *    `RNFBFunctionsModule.httpsCallable("getMomentOverlayData", { data: { request_type: "music", ... } })`
 *    into `LocketOverlayFallback` / `LocketLiveMusicReader` (live YouTube Music / Universal detection
 *    + live custom Studio tracks with zero restart), and extends `isValidMusicUrl` for HTTPS
 *    `music.youtube.com` / `youtube.com` and `soundcloud.com`.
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

    private const val CALL3_OUTGOING_SLOTS: Int = CALL_HEADER_SLOTS + 3

    /**
     * Dynamically locates `setMusicCaptionData`, `currentMusicProvider`,
     * `setIsChooseMusicProviderSheetOpen`, and `t3` environment slots inside
     * `MusicCaptionOverlayWritePath`, then hooks BOTH:
     * - `t5` (`NowPlayingButton.onPress`, rendered before any song is attached), AND
     * - `t4` (`MusicInfo.onPress`, rendered after a song pill is already shown)
     * to call `RNFBFunctionsModule.httpsCallable("DEFAULT", "us-central1", null, null,
     * "getMomentOverlayData", { data: { request_type: "music", provider: currentMusicProvider } }, {})`
     * `.then(setMusicCaptionData, fallback)` — enabling instant live YouTube Music / Spotify /
     * SoundCloud / Zing MP3 detection AND live custom song spoofing with zero app restart.
     *
     * Also extends `isValidMusicUrl` (`PreviewSongSheet` allowlist) to permit HTTPS
     * `youtube.com` / `*.youtube.com` (`music.youtube.com`) and `soundcloud.com` / `*.soundcloud.com`.
     */
    fun applySpoofMusicCaption(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.SpoofMusicCaption,
    ): RelocationResult {
        val outerFn = RNFBConfigGuardRewriter.findUniqueTarget(
            doc = doc,
            stringIds = stringIds,
            functionName = "MusicCaptionOverlayWritePath",
            requiredStrings = listOf(
                "setMusicCaptionData",
                "currentMusicProvider",
                "setIsChooseMusicProviderSheetOpen",
            ),
        )
        val outerCode = doc.copySlice(outerFn.codeOffset, outerFn.codeSize)
        val setMusicSlot = findStoredEnvSlotAfterGetById(outerCode, stringIds.getValue("setMusicCaptionData"))
        val providerSlot = findStoredEnvSlotAfterGetById(outerCode, stringIds.getValue("currentMusicProvider"))
        val openSheetSlot = findStoredEnvSlotAfterGetById(outerCode, stringIds.getValue("setIsChooseMusicProviderSheetOpen"))
        require(setMusicSlot >= 0 && providerSlot >= 0 && openSheetSlot >= 0) {
            "Could not locate MusicCaptionOverlayWritePath env slots (set=$setMusicSlot, prov=$providerSlot, sheet=$openSheetSlot)."
        }

        val closures = collectClosuresInFunction(outerCode)
        val logPickId = stringIds.getValue("logMusicCaptionPickSongTapped")
        val appleId = stringIds.getValue("apple")
        val appleMusicId = stringIds.getValue("apple_music")
        val t4Fn = closures
            .map { doc.readFunctionMeta(it.targetFuncIdx) }
            .distinctBy { it.index }
            .singleOrNull { HbcDecoder.containsAllStringRefs(doc, it, listOf(logPickId, appleId, appleMusicId)) }
            ?: throw IllegalArgumentException(
                "Could not locate MusicInfo.onPress (t4) closure inside MusicCaptionOverlayWritePath fn#${outerFn.index}.",
            )

        // Discover the fetch closure (t3) env slot (stored to env[fetchFnSlot] after CreateClosure)
        // and NowPlayingButton.onPress (t5) closure (loads env[openSheetSlot] + env[providerSlot]).
        val fetchFnSlot = findStoredClosureEnvSlot(outerCode, closures, doc, t4Fn.index)
        require(fetchFnSlot >= 0) {
            "Could not locate fetch callback env slot (t3) in MusicCaptionOverlayWritePath fn#${outerFn.index}."
        }
        val t5Fn = closures
            .map { doc.readFunctionMeta(it.targetFuncIdx) }
            .distinctBy { it.index }
            .singleOrNull { cand ->
                cand.index != t4Fn.index && loadsEnvSlots(doc, cand, setOf(providerSlot, openSheetSlot, fetchFnSlot))
            }
            ?: throw IllegalArgumentException(
                "Could not locate NowPlayingButton.onPress (t5) closure inside MusicCaptionOverlayWritePath fn#${outerFn.index}.",
            )

        val sites = ArrayList<AppliedSite>(3)
        sites.addAll(
            patchMusicPressHandler(
                doc = doc,
                stringIds = stringIds,
                fn = doc.readFunctionMeta(t5Fn.index),
                setMusicSlot = setMusicSlot,
                providerSlot = providerSlot,
                openSheetSlot = openSheetSlot,
                fetchFnSlot = fetchFnSlot,
                isMusicInfoRefresh = false,
                siteLabel = "${mutation.label}:NowPlayingButton.onPress(t5,slot=$setMusicSlot)",
            ).sites,
        )
        sites.addAll(
            patchMusicPressHandler(
                doc = doc,
                stringIds = stringIds,
                fn = doc.readFunctionMeta(t4Fn.index),
                setMusicSlot = setMusicSlot,
                providerSlot = providerSlot,
                openSheetSlot = openSheetSlot,
                fetchFnSlot = fetchFnSlot,
                isMusicInfoRefresh = true,
                siteLabel = "${mutation.label}:MusicInfo.onPress(t4,slot=$setMusicSlot)",
            ).sites,
        )
        sites.addAll(
            patchIsValidMusicUrl(
                doc = doc,
                stringIds = stringIds,
                siteLabel = "${mutation.label}:isValidMusicUrl",
            ).sites,
        )
        return RelocationResult(sites)
    }

    private fun patchMusicPressHandler(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        fn: FunctionMeta,
        setMusicSlot: Int,
        providerSlot: Int,
        openSheetSlot: Int,
        fetchFnSlot: Int,
        isMusicInfoRefresh: Boolean,
        siteLabel: String,
    ): RelocationResult {
        require(!fn.overflowed && (fn.flags and FLAG_HAS_DEBUG_INFO) == 0) {
            "$siteLabel fn#${fn.index} uses unsupported header/debug flags."
        }
        val origCode = doc.copySlice(fn.codeOffset, fn.codeSize)
        val httpsCallableId = stringIds.getValue("httpsCallable")
        val applyId = stringIds.getValue("apply")
        val bindId = stringIds.getValue("bind")
        val thenId = stringIds.getValue("then")
        val requestTypeId = stringIds.getValue("request_type")
        val musicId = stringIds.getValue("music")
        val providerId = stringIds.getValue("provider")
        val sourceId = stringIds.getValue("source")
        val sourceValId = stringIds.getValue(if (isMusicInfoRefresh) "auto" else "tap")
        val objectId = stringIds.getValue("Object")
        val dataId = stringIds.getValue("data")
        val defaultAppId = stringIds.getValue("DEFAULT")
        val regionId = stringIds.getValue("us-central1")
        val overlayFnNameId = stringIds.getValue("getMomentOverlayData")

        // Locals r0..r9 (10 regs) + Call3 outgoing slots (9) = 19 (<= 127 SmallFuncHeader max).
        val newFrameSize = maxOf(fn.frameSize, 10 + CALL3_OUTGOING_SLOTS)
        require(newFrameSize <= MAX_SMALL_FRAME_SIZE) {
            "$siteLabel fn#${fn.index} frameSize ($newFrameSize) exceeds SmallFuncHeader max."
        }

        val baseCache = maxOf(fn.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(origCode)) + 1
        val asm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = origCode.size + 380)
        val lblHaveMod = asm.createLabel("musicHaveMod")
        val lblUseFetchFn = asm.createLabel("musicUseFetchFn")
        val lblHaveReject = asm.createLabel("musicHaveReject")
        val lblOrig = asm.createLabel("musicOrig")

        emitLoadFunctionsModule(
            asm = asm,
            stringIds = stringIds,
            rMod = 0,
            rTmp0 = 1,
            rTmp1 = 2,
            onLoaded = lblHaveMod,
            onMissing = lblOrig,
        )

        asm.bind(lblHaveMod)
        asm.getById(1, 0, httpsCallableId)
        asm.jmpFalse(1, lblOrig)
        asm.getById(2, 1, applyId)
        asm.jmpFalse(2, lblOrig)

        // Load parent MusicCaptionOverlayWritePath environment slots.
        asm.getEnvironment(3, 0)
        asm.loadFromEnv(4, 3, setMusicSlot)
        asm.jmpFalse(4, lblOrig)
        asm.loadFromEnv(5, 3, providerSlot)

        // Build rejection fallback:
        // - If currentMusicProvider is set -> t3() (stock Spotify/Apple refresh).
        // - Else on t5 (NowPlayingButton): setIsChooseMusicProviderSheetOpen.bind(undefined, true).
        // - Else on t4 (MusicInfo refresh): safe no-op global.Object so NO_CHANGE never clears an attached song card!
        asm.jmpTrue(5, lblUseFetchFn)
        if (isMusicInfoRefresh) {
            asm.getGlobalObject(7)
            asm.getProp(dst = 6, obj = 7, keyScratchReg = 8, stringId = objectId)
            asm.jmpFalse(6, lblOrig)
            asm.jmp(lblHaveReject)
        } else {
            asm.loadFromEnv(7, 3, openSheetSlot)
            asm.jmpFalse(7, lblOrig)
            asm.getById(8, 7, bindId)
            asm.jmpFalse(8, lblOrig)
            asm.loadConstOp(OP_LOAD_CONST_UNDEFINED, 9)
            asm.loadConstOp(OP_LOAD_CONST_TRUE, 6)
            asm.call3(6, 8, 7, 9, 6)
            asm.jmp(lblHaveReject)
        }

        asm.bind(lblUseFetchFn)
        asm.loadFromEnv(6, 3, fetchFnSlot)
        asm.jmpFalse(6, lblOrig)

        asm.bind(lblHaveReject)
        // Build wrapper = { data: { request_type: "music", provider: currentMusicProvider, source: "tap"|"auto" } }, opts = {}
        asm.newObject(7)
        asm.loadConstString(8, musicId)
        asm.putNewOwnById(7, 8, requestTypeId)
        asm.putNewOwnById(7, 5, providerId)
        asm.loadConstString(8, sourceValId)
        asm.putNewOwnById(7, 8, sourceId)

        asm.newObject(8)
        asm.putNewOwnById(8, 7, dataId)
        asm.newObject(9)

        // args = ["DEFAULT", "us-central1", null, null, "getMomentOverlayData", wrapper, opts]
        asm.newArray(7, 7)
        asm.loadConstString(5, defaultAppId)
        asm.putOwnByIndex(7, 5, 0)
        asm.loadConstString(5, regionId)
        asm.putOwnByIndex(7, 5, 1)
        asm.loadConstOp(OP_LOAD_CONST_NULL, 5)
        asm.putOwnByIndex(7, 5, 2)
        asm.putOwnByIndex(7, 5, 3)
        asm.loadConstString(5, overlayFnNameId)
        asm.putOwnByIndex(7, 5, 4)
        asm.putOwnByIndex(7, 8, 5)
        asm.putOwnByIndex(7, 9, 6)

        // r0 = RNFBFunctionsModule.httpsCallable.apply(RNFBFunctionsModule, args)
        asm.call3(0, 2, 1, 0, 7)
        asm.jmpFalse(0, lblOrig)
        asm.getById(1, 0, thenId)
        asm.jmpFalse(1, lblOrig)
        asm.call3(2, 1, 0, 4, 6)
        asm.loadConstOp(OP_LOAD_CONST_UNDEFINED, 0)
        asm.ret(0)

        // Fallback to original stock press handler if native bridge is unavailable.
        asm.bind(lblOrig)
        val prefixLen = asm.pc
        asm.emitRaw(origCode)

        return HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = fn,
            newCode = asm.finish(),
            newFrameSize = newFrameSize,
            newHighestReadCacheIndex = maxOf(fn.highestReadCacheIndex, asm.highestReadCacheIndex),
            siteLabel = siteLabel,
            exceptionHandlerDelta = prefixLen,
        )
    }

    /**
     * Extends `isValidMusicUrl(url)` (after stock `protocol === 'https:'` and Spotify/Apple checks)
     * to also trust `youtube.com` / `*.youtube.com` (`music.youtube.com`) and `soundcloud.com` /
     * `*.soundcloud.com` while preserving exact domain-boundary matching and the existing try/catch.
     */
    private fun patchIsValidMusicUrl(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        siteLabel: String,
    ): RelocationResult {
        val targetRef = RNFBConfigGuardRewriter.findUniqueTarget(
            doc = doc,
            stringIds = stringIds,
            functionName = "isValidMusicUrl",
            requiredStrings = listOf("URL", "protocol", "hostname", "https:", "spotify.com", ".spotify.com", "music.apple.com", ".music.apple.com", "endsWith"),
        )
        val fn = doc.readFunctionMeta(targetRef.index)
        require(!fn.overflowed && (fn.flags and FLAG_HAS_DEBUG_INFO) == 0) {
            "isValidMusicUrl fn#${fn.index} uses unsupported header/debug flags."
        }
        val origCode = doc.copySlice(fn.codeOffset, fn.codeSize)
        val excHandlers = HbcRelocator.readExceptionHandlers(doc, fn)
        val httpsId = stringIds.getValue("https:")
        val dotAppleId = stringIds.getValue(".music.apple.com")
        val dotSpotifyId = stringIds.getValue(".spotify.com")
        val sliceId = stringIds.getValue("slice")
        val dotId = stringIds.getValue(".")
        val musicId = stringIds.getValue("music")
        val youtubeId = stringIds.getValue("youtube")
        val soundcloudId = stringIds.getValue("soundcloud")

        // Dynamically locate `LoadConstString* rArg, ".music.apple.com"` -> `Call2 rRes, rEndsWith, rHost, rArg`,
        // verifying that stock `"https:"` protocol enforcement precedes insertOff.
        var pos = 0
        var sawHttpsBeforeInsert = false
        var dotAppleReg = -1
        var insertOff = -1
        var rRes = -1
        var rEndsWith = -1
        var rHost = -1
        while (pos < origCode.size) {
            val op = origCode[pos]
            val step = HbcOpcodes.stepInstruction(origCode, pos, origCode.size)
            if (op == OP_LOAD_CONST_STRING && step == 4) {
                val sid = HbcOpcodes.readU16Le(origCode, pos + 2)
                if (sid == httpsId) sawHttpsBeforeInsert = true
                if (sid == dotAppleId) {
                    dotAppleReg = origCode[pos + 1].toInt() and 0xFF
                }
            } else if (op == OP_LOAD_CONST_STRING_LONG_INDEX && step == 6) {
                val sid = HbcOpcodes.readI32Le(origCode, pos + 2)
                if (sid == httpsId) sawHttpsBeforeInsert = true
                if (sid == dotAppleId) {
                    dotAppleReg = origCode[pos + 1].toInt() and 0xFF
                }
            } else if (op == OP_CALL2 && dotAppleReg >= 0) {
                val arg0 = origCode[pos + 4].toInt() and 0xFF
                if (arg0 == dotAppleReg) {
                    rRes = origCode[pos + 1].toInt() and 0xFF
                    rEndsWith = origCode[pos + 2].toInt() and 0xFF
                    rHost = origCode[pos + 3].toInt() and 0xFF
                    insertOff = pos + step
                    break
                }
            }
            pos += step
        }
        require(sawHttpsBeforeInsert && insertOff > 0 && rRes >= 0 && rEndsWith >= 0 && rHost >= 0) {
            "Could not locate .music.apple.com endsWith Call2 after 'https:' check in isValidMusicUrl fn#${fn.index}."
        }
        require(rRes != rHost && rRes != rEndsWith) {
            "isValidMusicUrl fn#${fn.index} aliases Call2 destination r$rRes with rHost=r$rHost or rEndsWith=r$rEndsWith."
        }

        // Preserve fn.frameSize (contains `Construct` stack-top call!). Allocate 4 dead low regs.
        val dead = MomentSaveShareRewriter.findDeadLowRegisters(
            code = origCode,
            atPc = insertOff,
            frameSize = fn.frameSize,
            exclude = setOf(rRes, rEndsWith, rHost),
            count = 4,
            exceptionHandlers = excHandlers,
        )
        require(dead.all { it <= fn.frameSize - CALL2_OUTGOING_SLOTS - 1 }) {
            "isValidMusicUrl dead regs $dead exceed Call2 local budget (frameSize=${fn.frameSize})."
        }
        val t0 = dead[0]
        val t1 = dead[1]
        val t2 = dead[2]
        val t3 = dead[3]

        val jumpStub = byteArrayOf(OP_JMP_LONG, 0, 0, 0, 0)
        val insertion = HbcRelocator.insertAndAdjustJumpsWithMap(
            origCode = origCode,
            insertOff = insertOff,
            insertedBlock = jumpStub,
            label = siteLabel,
            redirectTargetsAtInsertOff = false,
        )
        val body = insertion.code
        val stubOff = insertion.insertedAtPc
        val trampOff = body.size
        HbcOpcodes.writeU32Le(body, stubOff + 1, (trampOff - stubOff).toLong() and 0xFFFFFFFFL)
        val resumePc = insertion.origToNewPc.getValue(insertOff)

        val baseCache = maxOf(fn.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(body)) + 1
        val asm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = body.size + 200)
        asm.emitRaw(body)

        val lblAllow = asm.createLabel("musicUrlAllow")
        val lblBack = asm.createLabel("musicUrlBack")

        // If stock Spotify/Apple already matched, keep true immediately.
        asm.jmpTrue(rRes, lblBack)

        // t3 = ".spotify.com".slice(8) -> ".com"; t2 = "."
        asm.loadConstString(t0, dotSpotifyId)
        asm.getProp(dst = t1, obj = t0, keyScratchReg = t2, stringId = sliceId)
        asm.loadConstInt(t2, 8)
        asm.call2(dst = t3, callee = t1, thisArg = t0, arg0 = t2)
        asm.loadConstString(t2, dotId)

        // Allow exact "youtube.com" or "music.youtube.com" (narrowed vs broad *.youtube.com).
        asm.loadConstString(t0, youtubeId)
        asm.add(t1, t0, t3) // t1 = "youtube.com"
        asm.jStrictEqual(rHost, t1, lblAllow)
        asm.add(t1, t2, t1) // t1 = ".youtube.com"
        asm.loadConstString(t0, musicId)
        asm.add(t1, t0, t1) // t1 = "music.youtube.com"
        asm.jStrictEqual(rHost, t1, lblAllow)

        // Allow exact "soundcloud.com" or "*.soundcloud.com".
        asm.loadConstString(t0, soundcloudId)
        asm.add(t1, t0, t3)
        asm.jStrictEqual(rHost, t1, lblAllow)
        asm.add(t1, t2, t1)
        asm.call2(dst = rRes, callee = rEndsWith, thisArg = rHost, arg0 = t1)
        asm.jmp(lblBack)

        asm.bind(lblAllow)
        asm.loadConstOp(OP_LOAD_CONST_TRUE, rRes)

        asm.bind(lblBack)
        val backOff = asm.pc
        asm.emitByte(OP_JMP_LONG)
        asm.emitI32Le(resumePc - backOff)

        val finalCode = asm.finish()
        // Extend stock try/catch exception handlers so the appended trampoline executes inside the same catch block.
        val explicitHandlers = if (excHandlers.isNotEmpty()) {
            ArrayList<Triple<Int, Int, Int>>(excHandlers.size * 2).apply {
                for ((start, end, target) in excHandlers) {
                    val mappedStart = insertion.origToNewPc.getValue(start)
                    val mappedEnd = insertion.origToNewPc.getValue(end)
                    val mappedTarget = insertion.origToNewPc.getValue(target)
                    add(Triple(mappedStart, mappedEnd, mappedTarget))
                    if (insertOff in start..end) {
                        add(Triple(trampOff, finalCode.size, mappedTarget))
                    }
                }
            }
        } else {
            null
        }

        return HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = fn,
            newCode = finalCode,
            newFrameSize = fn.frameSize,
            newHighestReadCacheIndex = maxOf(fn.highestReadCacheIndex, asm.highestReadCacheIndex),
            siteLabel = siteLabel,
            exceptionHandlerMap = insertion.origToNewPc,
            explicitExceptionHandlers = explicitHandlers,
        )
    }

    private fun emitLoadFunctionsModule(
        asm: HbcAssembler,
        stringIds: Map<String, Int>,
        rMod: Int,
        rTmp0: Int,
        rTmp1: Int,
        onLoaded: HbcAssembler.Label,
        onMissing: HbcAssembler.Label,
    ) {
        val turboProxyId = stringIds["__turboModuleProxy"]
        val legacyProxyId = stringIds["nativeModuleProxy"]
        val modNameId = stringIds.getValue("RNFBFunctionsModule")
        require(turboProxyId != null || legacyProxyId != null) {
            "Bundle lacks both '__turboModuleProxy' and 'nativeModuleProxy'."
        }

        val lblTryLegacy = asm.createLabel("fnModTryLegacy")
        val lblCacheMod = asm.createLabel("fnModCache")

        asm.getGlobalObject(rTmp0)
        asm.loadConstString(rTmp1, modNameId)
        asm.getByVal(rMod, rTmp0, rTmp1)
        asm.jmpTrue(rMod, onLoaded)

        if (turboProxyId != null) {
            asm.getProp(dst = rMod, obj = rTmp0, keyScratchReg = rTmp1, stringId = turboProxyId)
            asm.jmpFalse(rMod, if (legacyProxyId != null) lblTryLegacy else onMissing)
            asm.loadConstString(rTmp1, modNameId)
            asm.call2(dst = rMod, callee = rMod, thisArg = rTmp0, arg0 = rTmp1)
            if (legacyProxyId != null) {
                asm.jmpTrue(rMod, lblCacheMod)
            } else {
                asm.jmpFalse(rMod, onMissing)
                asm.jmp(lblCacheMod)
            }
        }

        if (legacyProxyId != null) {
            asm.bind(lblTryLegacy)
            asm.getProp(dst = rMod, obj = rTmp0, keyScratchReg = rTmp1, stringId = legacyProxyId)
            asm.jmpFalse(rMod, onMissing)
            asm.loadConstString(rTmp1, modNameId)
            asm.getByVal(rMod, rMod, rTmp1)
            asm.jmpFalse(rMod, onMissing)
        }

        asm.bind(lblCacheMod)
        asm.getGlobalObject(rTmp0)
        asm.loadConstString(rTmp1, modNameId)
        asm.putByVal(rTmp0, rTmp1, rMod)
        asm.jmp(onLoaded)
    }

    private data class ClosureCreation(val pc: Int, val dstReg: Int, val targetFuncIdx: Int)

    private fun collectClosuresInFunction(code: ByteArray): List<ClosureCreation> {
        val out = ArrayList<ClosureCreation>(6)
        var pos = 0
        while (pos < code.size) {
            val op = code[pos]
            val step = HbcOpcodes.stepInstruction(code, pos, code.size)
            if (op == OP_CREATE_CLOSURE && step == 5) {
                val dst = code[pos + 1].toInt() and 0xFF
                val idx = HbcOpcodes.readU16Le(code, pos + 3)
                out.add(ClosureCreation(pos, dst, idx))
            } else if (op == OP_CREATE_CLOSURE_LONG_INDEX && step == 7) {
                val dst = code[pos + 1].toInt() and 0xFF
                val idx = HbcOpcodes.readI32Le(code, pos + 3)
                out.add(ClosureCreation(pos, dst, idx))
            }
            pos += step
        }
        return out
    }

    private fun findStoredClosureEnvSlot(
        outerCode: ByteArray,
        closures: List<ClosureCreation>,
        doc: HbcDocument,
        t4Index: Int,
    ): Int {
        // Track which closure registers (including React Compiler memo-cache Mov aliases) are stored to env[0].
        for (c in closures) {
            if (c.targetFuncIdx == t4Index) continue
            val trackedRegs = HashSet<Int>(4)
            trackedRegs.add(c.dstReg)
            var pos = c.pc + HbcOpcodes.stepInstruction(outerCode, c.pc, outerCode.size)
            var scanned = 0
            while (pos < outerCode.size && scanned < 12) {
                val op = outerCode[pos]
                val step = HbcOpcodes.stepInstruction(outerCode, pos, outerCode.size)
                if (op == OP_MOV && step == 3) {
                    val dst = outerCode[pos + 1].toInt() and 0xFF
                    val src = outerCode[pos + 2].toInt() and 0xFF
                    if (src in trackedRegs) trackedRegs.add(dst)
                } else if (op == OP_STORE_TO_ENVIRONMENT && step == 4) {
                    val valReg = outerCode[pos + 3].toInt() and 0xFF
                    if (valReg in trackedRegs) {
                        return outerCode[pos + 2].toInt() and 0xFF
                    }
                } else if (op == OP_STORE_TO_ENVIRONMENT_L && step == 5) {
                    val valReg = outerCode[pos + 4].toInt() and 0xFF
                    if (valReg in trackedRegs) {
                        return HbcOpcodes.readU16Le(outerCode, pos + 2)
                    }
                }
                pos += step
                scanned++
            }
        }
        return -1
    }

    private fun loadsEnvSlots(doc: HbcDocument, fn: FunctionMeta, requiredSlots: Set<Int>): Boolean {
        if (fn.overflowed || fn.codeSize <= 0) return false
        val code = doc.copySlice(fn.codeOffset, fn.codeSize)
        val seen = HashSet<Int>(requiredSlots.size)
        var pos = 0
        while (pos < code.size) {
            val op = code[pos]
            val step = HbcOpcodes.stepInstruction(code, pos, code.size)
            if (op == OP_LOAD_FROM_ENVIRONMENT && step == 4) {
                seen.add(code[pos + 3].toInt() and 0xFF)
            } else if (op == OP_LOAD_FROM_ENVIRONMENT_L && step == 5) {
                seen.add(HbcOpcodes.readU16Le(code, pos + 3))
            }
            pos += step
        }
        return seen.containsAll(requiredSlots)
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
