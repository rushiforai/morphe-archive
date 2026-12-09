// patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/shared/hermes/Wave6HermesRewriter.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Dynamic HBC v96 rewriters for Wave-6 features (Email Login, Always Zoom Button, Music Spoofer, 12-Zodiac Season Spoofer)

package io.github.ryuuseiakira.locket.patches.shared.hermes

import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcDocument.Companion.FLAG_HAS_DEBUG_INFO
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcDocument.Companion.MAX_SMALL_FRAME_SIZE
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.CALL2_OUTGOING_SLOTS
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.CALL_HEADER_SLOTS
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_JMP_LONG
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_CONST_NULL
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_CONST_TRUE
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_CONST_UNDEFINED
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_MOV
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_STORE_TO_ENVIRONMENT
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_STORE_TO_ENVIRONMENT_L

/**
 * Dynamic, zero-hardcoded-offset Hermes HBC v96 rewriters for Wave-6 features:
 *
 * 1. [applyShowEmailLogin]: guards `androidAuthConfig()` behind `RNFBConfigModule[configKey]` to
 *    return Locket's own bundled email-first `auth_config` JSON string so Remote Config cannot hide
 *    email sign-in / sign-up on re-signed builds.
 * 2. [applyAlwaysShowZoomButton]: locates `Home`'s `OP_LESS rDst, rMinZoom, rNeutralZoom` zoom-pill
 *    visibility gate and guards it via an end-of-function trampoline using dead local registers
 *    (strictly preserving `Home`'s `frameSize <= 127` for coexistence with all other `Home` patches).
 * 3. [applySpoofMusicCaption]: intercepts `MusicCaptionOverlayWritePath`'s `NowPlayingButton.onPress`
 *    closure so tapping "Now Playing" injects configured custom track JSON directly into
 *    `setMusicCaptionData(parsed)` without requiring Spotify/Apple Music auth.
 * 4. [applySpoofZodiacSeason]: intercepts `getStarSignSeason()` right before storing `mmdd` into
 *    `env[0]` so any of the 12 native Zodiac signs can be displayed year-round with Locket's own
 *    localized names, gradients, and CDN icons.
 */
internal object Wave6HermesRewriter {

    private const val OP_LESS: Byte = 0x12
    private const val CALL3_OUTGOING_SLOTS: Int = CALL_HEADER_SLOTS + 3

    fun applyShowEmailLogin(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.ShowEmailLogin,
    ): RelocationResult {
        val orig = RNFBConfigGuardRewriter.findUniqueTarget(
            doc = doc,
            stringIds = stringIds,
            functionName = "androidAuthConfig",
            requiredStrings = listOf("android_auth_config"),
        )
        val (bundledEmailAuthJsonId, _) = doc.findUniqueStringContaining(
            needle = "\"sign_in_auth_type_config\": \"email_primary_phone_secondary\"",
            label = "bundled email-first android_auth_config JSON",
        )
        return RNFBConfigGuardRewriter.guardFunctionBody(
            doc = doc,
            stringIds = stringIds,
            orig = orig,
            configKey = mutation.configKey,
            siteLabel = "${mutation.label}:androidAuthConfig",
        ) { asm ->
            asm.loadConstString(0, bundledEmailAuthJsonId)
            asm.ret(0)
        }
    }

    /**
     * Locates `Home`'s `Less rDst, rMinZoom, rNeutralZoom` comparison and appends a trampoline that
     * forces `rDst = true` when `RNFBConfigModule[configKey]` is enabled, while strictly keeping
     * `Home`'s `frameSize` unchanged (`<= 127`).
     */
    fun applyAlwaysShowZoomButton(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.AlwaysShowZoomButton,
    ): RelocationResult {
        val targetRef = RNFBConfigGuardRewriter.findUniqueTarget(
            doc = doc,
            stringIds = stringIds,
            functionName = "Home",
            requiredStrings = listOf("CameraZoomOverlay", "minZoom", "neutralZoom"),
        )
        val orig = doc.readFunctionMeta(targetRef.index)
        require(!orig.overflowed && (orig.flags and FLAG_HAS_DEBUG_INFO) == 0) {
            "Home fn#${orig.index} uses unsupported header/debug flags."
        }
        val origCode = doc.copySlice(orig.codeOffset, orig.codeSize)
        val excHandlers = HbcRelocator.readExceptionHandlers(doc, orig)
        val minZoomId = stringIds.getValue("minZoom")
        val neutralZoomId = stringIds.getValue("neutralZoom")
        val configKeyId = stringIds.getValue(mutation.configKey)

        // 1. Dynamically locate `rMinZoom` and `rNeutralZoom` defined via `GetById*` in `Home`.
        val minZoomRegs = LinkedHashSet<Int>()
        val neutralZoomRegs = LinkedHashSet<Int>()
        var pos = 0
        while (pos < origCode.size) {
            val g = HbcDecoder.decodeGetById(origCode, pos)
            if (g != null) {
                if (g.stringId == minZoomId) minZoomRegs.add(g.dstReg)
                if (g.stringId == neutralZoomId) neutralZoomRegs.add(g.dstReg)
            }
            pos += HbcOpcodes.stepInstruction(origCode, pos, origCode.size)
        }
        require(minZoomRegs.isNotEmpty() && neutralZoomRegs.isNotEmpty()) {
            "Could not locate minZoom ($minZoomRegs) / neutralZoom ($neutralZoomRegs) registers in Home fn#${orig.index}."
        }

        // 2. Find the unique `OP_LESS rDst, rMinZoom, rNeutralZoom` (4 bytes).
        var lessPc = -1
        var rDst = -1
        var matchCount = 0
        pos = 0
        while (pos < origCode.size) {
            val step = HbcOpcodes.stepInstruction(origCode, pos, origCode.size)
            if (origCode[pos] == OP_LESS && step == 4) {
                val dst = origCode[pos + 1].toInt() and 0xff
                val lhs = origCode[pos + 2].toInt() and 0xff
                val rhs = origCode[pos + 3].toInt() and 0xff
                if (lhs in minZoomRegs && rhs in neutralZoomRegs) {
                    matchCount++
                    lessPc = pos
                    rDst = dst
                }
            }
            pos += step
        }
        require(matchCount == 1 && lessPc >= 0 && rDst >= 0) {
            "Expected 1 Less(minZoom, neutralZoom) in Home fn#${orig.index}, found $matchCount."
        }

        val afterLessPc = lessPc + 4
        // 3. Allocate 3 dead local scratch registers WITHOUT expanding Home's frameSize (already 125/127!).
        val maxOutgoing = maxCallOutgoingSlots(origCode).coerceAtLeast(CALL2_OUTGOING_SLOTS)
        val maxLocalRegs = orig.frameSize - maxOutgoing
        require(maxLocalRegs >= 4) {
            "Home fn#${orig.index} has insufficient local registers ($maxLocalRegs) for AlwaysShowZoomButton."
        }
        val scratch = HbcDecoder.findUnusedRegistersInRange(
            code = origCode,
            hasExceptionHandlers = excHandlers.isNotEmpty(),
            fromRelPc = afterLessPc,
            maxLocalRegs = maxLocalRegs,
            count = 3,
            excluded = setOf(rDst),
            frameSize = orig.frameSize,
        )
        val (s0, s1, s2) = scratch

        val jumpStub = byteArrayOf(OP_JMP_LONG, 0, 0, 0, 0)
        val insertion = HbcRelocator.insertAndAdjustJumpsWithMap(
            origCode = origCode,
            insertOff = afterLessPc,
            insertedBlock = jumpStub,
            label = "${mutation.label}:Home",
            redirectTargetsAtInsertOff = true,
        )
        val body = insertion.code
        val stubOff = insertion.insertedAtPc
        val trampOff = body.size
        HbcOpcodes.writeU32Le(body, stubOff + 1, (trampOff - stubOff).toLong() and 0xffffffffL)
        val resumePc = insertion.origToNewPc.getValue(afterLessPc)

        val baseCache = maxOf(orig.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(body)) + 1
        val asm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = body.size + 180)
        asm.emitRaw(body)

        val lblForceTrue = asm.createLabel("zoomBtnForceTrue")
        val lblResume = asm.createLabel("zoomBtnResume")

        // Fast skip if device already has ultrawide (`minZoom < neutralZoom` is true).
        asm.jmpTrue(rDst, lblResume)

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
        asm.loadConstOp(OP_LOAD_CONST_TRUE, rDst)

        asm.bind(lblResume)
        val backOff = asm.pc
        asm.emitByte(OP_JMP_LONG)
        asm.emitI32Le(resumePc - backOff)

        return HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = orig,
            newCode = asm.finish(),
            newFrameSize = orig.frameSize,
            newHighestReadCacheIndex = maxOf(orig.highestReadCacheIndex, asm.highestReadCacheIndex),
            siteLabel = "${mutation.label}:Home",
            exceptionHandlerMap = insertion.origToNewPc,
            exceptionHandlerEndMap = insertion.origEndToNewPc,
        )
    }

    /**
     * Intercepts BOTH `NowPlayingButton.onPress` (`t5`, `source="tap"`) and `MusicInfo.onPress`
     * (`t4`, `source="refresh"`) inside `MusicCaptionOverlayWritePath`, bridging live via
     * `RNFBFunctionsModule.httpsCallable.apply(mod, ["DEFAULT", "us-central1", null, null,
     * "getMomentOverlayData", { data: { request_type: "music", provider, source } }, {}])` into
     * `LocketOverlayFallback` / `LocketLiveMusicReader` (zero restart), and extends
     * `isValidMusicUrl` (`PreviewSongSheet`) to permit HTTPS `youtube.com` / `*.youtube.com`
     * (`music.youtube.com`) and `soundcloud.com` / `*.soundcloud.com`.
     */
    fun applySpoofMusicCaption(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.SpoofMusicCaption,
    ): RelocationResult {
        val writePath = RNFBConfigGuardRewriter.findUniqueTarget(
            doc = doc,
            stringIds = stringIds,
            functionName = "MusicCaptionOverlayWritePath",
            requiredStrings = listOf(
                "NowPlayingButton",
                "MusicInfo",
                "setMusicCaptionData",
                "currentMusicProvider",
                "setIsChooseMusicProviderSheetOpen",
                "musicCaptionData",
            ),
        )
        val wpCode = doc.copySlice(writePath.codeOffset, writePath.codeSize)
        val setMusicId = stringIds.getValue("setMusicCaptionData")
        val providerPropId = stringIds.getValue("currentMusicProvider")
        val setSheetOpenId = stringIds.getValue("setIsChooseMusicProviderSheetOpen")
        val nowPlayingBtnId = stringIds.getValue("NowPlayingButton")
        val musicInfoId = stringIds.getValue("MusicInfo")
        val onPressId = stringIds.getValue("onPress")

        // 1. Dynamically discover env slots for setMusicCaptionData, currentMusicProvider,
        //    setIsChooseMusicProviderSheetOpen, and the stock fetch closure (t3), plus track
        //    the closures passed to MusicInfo.onPress (t4) and NowPlayingButton.onPress (t5).
        var setMusicReg = -1
        var providerReg = -1
        var setSheetOpenReg = -1
        var setMusicEnvSlot = -1
        var providerEnvSlot = -1
        var setSheetOpenEnvSlot = -1
        var fetchClosureEnvSlot = -1

        val regClosureFn = HashMap<Int, Int>()
        var musicInfoOnPressFnIdx = -1
        var nowPlayingOnPressFnIdx = -1
        var activeComponent = 0 // 1 = MusicInfo, 2 = NowPlayingButton

        var pos = 0
        while (pos < wpCode.size) {
            val step = HbcOpcodes.stepInstruction(wpCode, pos, wpCode.size)
            val op = wpCode[pos]

            val cl = HbcDecoder.decodeCreateClosure(wpCode, pos, generatorsOnly = false)
            if (cl != null) {
                regClosureFn[cl.dstReg] = cl.funcIdx
            } else if (op == OP_MOV && pos + 3 <= wpCode.size) {
                val dst = wpCode[pos + 1].toInt() and 0xff
                val src = wpCode[pos + 2].toInt() and 0xff
                val propagated = regClosureFn[src]
                if (propagated != null) {
                    regClosureFn[dst] = propagated
                } else {
                    regClosureFn.remove(dst)
                }
            } else {
                val access = HbcOpcodes.instructionRegAccess(wpCode, pos, wpCode.size)
                for (w in access.writes) {
                    regClosureFn.remove(w)
                }
            }

            val g = HbcDecoder.decodeGetById(wpCode, pos)
            if (g != null) {
                when (g.stringId) {
                    setMusicId -> setMusicReg = g.dstReg
                    providerPropId -> providerReg = g.dstReg
                    setSheetOpenId -> setSheetOpenReg = g.dstReg
                    musicInfoId -> activeComponent = 1
                    nowPlayingBtnId -> activeComponent = 2
                }
            } else {
                val st = HbcDecoder.decodeStoreEnv(wpCode, pos, wpCode.size)
                if (st != null) {
                    val slot = st.slot
                    val valReg = st.valReg
                    if (valReg == setMusicReg && setMusicEnvSlot < 0) {
                        setMusicEnvSlot = slot
                    } else if (valReg == providerReg && providerEnvSlot < 0) {
                        providerEnvSlot = slot
                    } else if (valReg == setSheetOpenReg && setSheetOpenEnvSlot < 0) {
                        setSheetOpenEnvSlot = slot
                    } else if (valReg in regClosureFn && fetchClosureEnvSlot < 0) {
                        fetchClosureEnvSlot = slot
                    }
                }
            }

            val put = HbcDecoder.decodePutNewOwnById(wpCode, pos)
            if (put != null && put.stringId == onPressId) {
                val fnIdx = regClosureFn[put.valReg]
                if (fnIdx != null) {
                    if (activeComponent == 1 && musicInfoOnPressFnIdx < 0) {
                        musicInfoOnPressFnIdx = fnIdx
                        activeComponent = 0
                    } else if (activeComponent == 2 && nowPlayingOnPressFnIdx < 0) {
                        nowPlayingOnPressFnIdx = fnIdx
                        activeComponent = 0
                    }
                }
            }
            pos += step
        }

        require(setMusicEnvSlot >= 0 && providerEnvSlot >= 0 && setSheetOpenEnvSlot >= 0 && fetchClosureEnvSlot >= 0) {
            "Could not resolve MusicCaptionOverlayWritePath env slots " +
                "(setMusic=$setMusicEnvSlot, provider=$providerEnvSlot, sheet=$setSheetOpenEnvSlot, fetch=$fetchClosureEnvSlot)."
        }
        require(nowPlayingOnPressFnIdx >= 0 && musicInfoOnPressFnIdx >= 0 && nowPlayingOnPressFnIdx != musicInfoOnPressFnIdx) {
            "Could not resolve NowPlayingButton/MusicInfo onPress closures " +
                "(nowPlaying=$nowPlayingOnPressFnIdx, musicInfo=$musicInfoOnPressFnIdx)."
        }

        val sites = ArrayList<AppliedSite>(3)
        sites.addAll(
            rewriteMusicOnPressHandler(
                doc = doc,
                stringIds = stringIds,
                fnIdx = nowPlayingOnPressFnIdx,
                setMusicEnvSlot = setMusicEnvSlot,
                providerEnvSlot = providerEnvSlot,
                setSheetOpenEnvSlot = setSheetOpenEnvSlot,
                fetchClosureEnvSlot = fetchClosureEnvSlot,
                isRefresh = false,
                siteLabel = "${mutation.label}:NowPlayingOnPress",
            ).sites,
        )
        sites.addAll(
            rewriteMusicOnPressHandler(
                doc = doc,
                stringIds = stringIds,
                fnIdx = musicInfoOnPressFnIdx,
                setMusicEnvSlot = setMusicEnvSlot,
                providerEnvSlot = providerEnvSlot,
                setSheetOpenEnvSlot = setSheetOpenEnvSlot,
                fetchClosureEnvSlot = fetchClosureEnvSlot,
                isRefresh = true,
                siteLabel = "${mutation.label}:MusicInfoOnPress",
            ).sites,
        )
        sites.addAll(
            extendIsValidMusicUrl(
                doc = doc,
                stringIds = stringIds,
                siteLabel = "${mutation.label}:isValidMusicUrl",
            ).sites,
        )
        return RelocationResult(sites)
    }

    private fun rewriteMusicOnPressHandler(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        fnIdx: Int,
        setMusicEnvSlot: Int,
        providerEnvSlot: Int,
        setSheetOpenEnvSlot: Int,
        fetchClosureEnvSlot: Int,
        isRefresh: Boolean,
        siteLabel: String,
    ): RelocationResult {
        val orig = doc.readFunctionMeta(fnIdx)
        require(!orig.overflowed && (orig.flags and FLAG_HAS_DEBUG_INFO) == 0) {
            "$siteLabel fn#${orig.index} uses unsupported header/debug flags."
        }
        val origCode = doc.copySlice(orig.codeOffset, orig.codeSize)
        require(!HbcDecoder.containsStackTopCallOp(origCode)) {
            "$siteLabel fn#${orig.index} unexpectedly contains stack-top call opcode."
        }

        val turboProxyId = stringIds["__turboModuleProxy"]
        val legacyProxyId = stringIds["nativeModuleProxy"]
        require(turboProxyId != null || legacyProxyId != null) {
            "Bundle lacks both '__turboModuleProxy' and 'nativeModuleProxy'."
        }
        val rnfbFuncsId = stringIds.getValue("RNFBFunctionsModule")
        val httpsCallableId = stringIds.getValue("httpsCallable")
        val applyId = stringIds.getValue("apply")
        val defaultId = stringIds.getValue("DEFAULT")
        val usCentral1Id = stringIds.getValue("us-central1")
        val getMomentOverlayDataId = stringIds.getValue("getMomentOverlayData")
        val dataId = stringIds.getValue("data")
        val requestTypeId = stringIds.getValue("request_type")
        val musicId = stringIds.getValue("music")
        val providerId = stringIds.getValue("provider")
        val sourceId = stringIds.getValue("source")
        val sourceValId = stringIds.getValue(if (isRefresh) "refresh" else "tap")
        val thenId = stringIds.getValue("then")
        val objectId = stringIds.getValue("Object")

        // Uses r0..r8 (9 locals) + Call3 (9 outgoing slots) = 18 <= 127.
        val maxOutgoing = maxCallOutgoingSlots(origCode).coerceAtLeast(CALL3_OUTGOING_SLOTS)
        val newFrameSize = maxOf(orig.frameSize, 9 + maxOutgoing)
        require(newFrameSize <= MAX_SMALL_FRAME_SIZE) {
            "$siteLabel fn#${orig.index} frameSize=$newFrameSize exceeds small header."
        }

        val baseCache = maxOf(orig.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(origCode)) + 1
        val asm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = origCode.size + 320)
        val lblTryLegacy = if (turboProxyId != null && legacyProxyId != null) asm.createLabel("fnTryLegacy") else null
        val lblHaveMod = asm.createLabel("fnHaveMod")
        val lblStock = asm.createLabel("fnStock")

        // Resolve RNFBFunctionsModule -> r1 (TurboModule primary, nativeModuleProxy fallback).
        asm.getGlobalObject(0)
        if (turboProxyId != null) {
            val onMiss = lblTryLegacy ?: lblStock
            asm.getProp(dst = 1, obj = 0, keyScratchReg = 2, stringId = turboProxyId)
            asm.jmpFalse(1, onMiss)
            asm.loadConstString(2, rnfbFuncsId)
            asm.call2(dst = 1, callee = 1, thisArg = 0, arg0 = 2)
            asm.jmpTrue(1, lblHaveMod)
            if (lblTryLegacy == null) asm.jmp(lblStock)
        }
        if (legacyProxyId != null) {
            if (lblTryLegacy != null) asm.bind(lblTryLegacy)
            asm.getProp(dst = 1, obj = 0, keyScratchReg = 2, stringId = legacyProxyId)
            asm.jmpFalse(1, lblStock)
            asm.loadConstString(2, rnfbFuncsId)
            asm.getByVal(1, 1, 2)
            asm.jmpFalse(1, lblStock)
        }

        asm.bind(lblHaveMod)
        // r2 = mod.httpsCallable; r3 = httpsCallable.apply
        asm.getProp(dst = 2, obj = 1, keyScratchReg = 3, stringId = httpsCallableId)
        asm.jmpFalse(2, lblStock)
        asm.getProp(dst = 3, obj = 2, keyScratchReg = 4, stringId = applyId)
        asm.jmpFalse(3, lblStock)

        // r5 = { request_type: "music", provider: env[providerEnvSlot], source: "tap"|"refresh" }
        asm.newObject(5)
        asm.loadConstString(6, requestTypeId)
        asm.loadConstString(7, musicId)
        asm.putByVal(5, 6, 7)

        asm.getEnvironment(8, 0)
        asm.loadFromEnv(7, 8, providerEnvSlot)
        asm.loadConstString(6, providerId)
        asm.putByVal(5, 6, 7)

        asm.loadConstString(6, sourceId)
        asm.loadConstString(7, sourceValId)
        asm.putByVal(5, 6, 7)

        // r4 = { data: r5 }; r5 = {}
        asm.newObject(4)
        asm.loadConstString(6, dataId)
        asm.putByVal(4, 6, 5)
        asm.newObject(5)

        // r6 = ["DEFAULT", "us-central1", null, null, "getMomentOverlayData", r4, r5]
        asm.newArray(6, 7)
        asm.loadConstString(7, defaultId)
        asm.putOwnByIndex(6, 7, 0)
        asm.loadConstString(7, usCentral1Id)
        asm.putOwnByIndex(6, 7, 1)
        asm.loadConstOp(OP_LOAD_CONST_NULL, 7)
        asm.putOwnByIndex(6, 7, 2)
        asm.putOwnByIndex(6, 7, 3)
        asm.loadConstString(7, getMomentOverlayDataId)
        asm.putOwnByIndex(6, 7, 4)
        asm.putOwnByIndex(6, 4, 5)
        asm.putOwnByIndex(6, 5, 6)

        // r4 = httpsCallable.apply(mod, args) -> Promise
        asm.call3(dst = 4, callee = 3, thisArg = 2, arg0 = 1, arg1 = 6)
        asm.jmpFalse(4, lblStock)

        // r5 = promise.then; r6 = env[setMusicEnvSlot]
        asm.getProp(dst = 5, obj = 4, keyScratchReg = 6, stringId = thenId)
        asm.jmpFalse(5, lblStock)
        asm.loadFromEnv(6, 8, setMusicEnvSlot)
        asm.jmpFalse(6, lblStock)

        // r7 = onRejected callback:
        // - If a stock provider is connected (`env[providerEnvSlot]` truthy), both tap and refresh
        //   fall back to `env[fetchClosureEnvSlot]` so disabling/pausing Now Playing live (or
        //   having no active local media session) still refreshes via stock Spotify / Apple Music.
        // - If no stock provider is linked:
        //   * MusicInfo.onPress (refresh): safe no-op global.Object so existing pill stays intact.
        //   * NowPlayingButton.onPress (tap): env[setSheetOpenEnvSlot] (receives truthy err object
        //     -> opens stock provider picker sheet).
        val lblNoProvider = asm.createLabel(if (isRefresh) "fnNoOpReject" else "fnUseSheet")
        val lblHaveReject = asm.createLabel("fnHaveReject")
        asm.loadFromEnv(1, 8, providerEnvSlot)
        asm.jmpFalse(1, lblNoProvider)
        asm.loadFromEnv(7, 8, fetchClosureEnvSlot)
        asm.jmp(lblHaveReject)
        asm.bind(lblNoProvider)
        if (isRefresh) {
            asm.getProp(dst = 7, obj = 0, keyScratchReg = 1, stringId = objectId)
        } else {
            asm.loadFromEnv(7, 8, setSheetOpenEnvSlot)
        }
        asm.bind(lblHaveReject)

        // promise.then(setMusicCaptionData, onRejected); return undefined
        asm.call3(dst = 0, callee = 5, thisArg = 4, arg0 = 6, arg1 = 7)
        asm.loadConstOp(OP_LOAD_CONST_UNDEFINED, 0)
        asm.ret(0)

        asm.bind(lblStock)
        for (r in 0 until minOf(5, orig.frameSize)) {
            asm.loadConstOp(OP_LOAD_CONST_UNDEFINED, r)
        }
        val prefixLen = asm.pc
        asm.emitRaw(origCode)

        return HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = orig,
            newCode = asm.finish(),
            newFrameSize = newFrameSize,
            newHighestReadCacheIndex = maxOf(orig.highestReadCacheIndex, asm.highestReadCacheIndex),
            siteLabel = siteLabel,
            exceptionHandlerDelta = prefixLen,
        )
    }

    /**
     * Extends `isValidMusicUrl(url)` right after its `protocol === 'https:'` check so HTTPS
     * `youtube.com` / `*.youtube.com` (`music.youtube.com`) and `soundcloud.com` /
     * `*.soundcloud.com` URLs pass Locket's `PreviewSongSheet` validation cleanly, keeping
     * `orig.frameSize` untouched (preserving `new URL(...)` `OP_CONSTRUCT`).
     */
    private fun extendIsValidMusicUrl(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        siteLabel: String,
    ): RelocationResult {
        val target = RNFBConfigGuardRewriter.findUniqueTarget(
            doc = doc,
            stringIds = stringIds,
            functionName = "isValidMusicUrl",
            requiredStrings = listOf("https:", "hostname", "spotify.com", "endsWith"),
        )
        val orig = doc.readFunctionMeta(target.index)
        require(!orig.overflowed && (orig.flags and FLAG_HAS_DEBUG_INFO) == 0) {
            "isValidMusicUrl fn#${orig.index} uses unsupported header/debug flags."
        }
        val origCode = doc.copySlice(orig.codeOffset, orig.codeSize)
        val excHandlers = HbcRelocator.readExceptionHandlers(doc, orig)

        val hostnameId = stringIds.getValue("hostname")
        val spotifyComId = stringIds.getValue("spotify.com")
        val sliceId = stringIds.getValue("slice")
        val youtubeId = stringIds.getValue("youtube")
        val soundcloudId = stringIds.getValue("soundcloud")
        val dotId = stringIds.getValue(".")
        val endsWithId = stringIds.getValue("endsWith")

        var hostnameReg = -1
        var insertPc = -1
        var pos = 0
        while (pos < origCode.size) {
            val step = HbcOpcodes.stepInstruction(origCode, pos, origCode.size)
            val g = HbcDecoder.decodeGetById(origCode, pos)
            if (g != null && g.stringId == hostnameId && hostnameReg < 0) {
                hostnameReg = g.dstReg
            }
            if (hostnameReg >= 0 && insertPc < 0 && HbcDecoder.matchLoadConstString(origCode, pos, spotifyComId) != null) {
                insertPc = pos
                break
            }
            pos += step
        }
        require(hostnameReg >= 0 && insertPc > 0) {
            "Could not locate hostname/spotify.com check in isValidMusicUrl fn#${orig.index} (host=$hostnameReg, insert=$insertPc)."
        }

        val maxLocalRegs = orig.frameSize - CALL2_OUTGOING_SLOTS
        require(maxLocalRegs >= 5 && hostnameReg < maxLocalRegs) {
            "isValidMusicUrl fn#${orig.index} has insufficient local registers ($maxLocalRegs) for domain extension."
        }
        val scratch = HbcDecoder.findUnusedRegistersInRange(
            code = origCode,
            hasExceptionHandlers = excHandlers.isNotEmpty(),
            fromRelPc = insertPc,
            maxLocalRegs = maxLocalRegs,
            count = 4,
            excluded = setOf(hostnameReg),
            frameSize = orig.frameSize,
        )
        val (s0, s1, s2, s3) = scratch

        val jumpStub = byteArrayOf(OP_JMP_LONG, 0, 0, 0, 0)
        val insertion = HbcRelocator.insertAndAdjustJumpsWithMap(
            origCode = origCode,
            insertOff = insertPc,
            insertedBlock = jumpStub,
            label = siteLabel,
            redirectTargetsAtInsertOff = false,
        )
        val body = insertion.code
        val stubOff = insertion.insertedAtPc
        val trampOff = body.size
        HbcOpcodes.writeU32Le(body, stubOff + 1, (trampOff - stubOff).toLong() and 0xffffffffL)
        val resumePc = insertion.origToNewPc.getValue(insertPc)

        val baseCache = maxOf(orig.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(body)) + 1
        val asm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = body.size + 160)
        asm.emitRaw(body)

        val lblAllow = asm.createLabel("musicUrlAllow")
        val lblResume = asm.createLabel("musicUrlResume")

        val trampTryStart = asm.pc
        // s0 = "spotify.com".slice(-4) -> ".com"
        asm.loadConstString(s0, spotifyComId)
        asm.getProp(dst = s1, obj = s0, keyScratchReg = s2, stringId = sliceId)
        asm.jmpFalse(s1, lblResume)
        asm.loadConstInt(s2, -4)
        asm.call2(dst = s0, callee = s1, thisArg = s0, arg0 = s2)

        // Permit youtube.com / *.youtube.com and soundcloud.com / *.soundcloud.com (already https:).
        for (brandId in intArrayOf(youtubeId, soundcloudId)) {
            asm.loadConstString(s1, brandId)
            asm.add(s1, s1, s0) // "<brand>.com"
            asm.jStrictEqual(hostnameReg, s1, lblAllow)

            asm.loadConstString(s2, dotId)
            asm.add(s1, s2, s1) // ".<brand>.com"
            asm.getProp(dst = s2, obj = hostnameReg, keyScratchReg = s3, stringId = endsWithId)
            asm.jmpFalse(s2, lblResume)
            asm.call2(dst = s3, callee = s2, thisArg = hostnameReg, arg0 = s1)
            asm.jmpTrue(s3, lblAllow)
        }
        val trampTryEnd = asm.pc

        asm.bind(lblResume)
        val backOff = asm.pc
        asm.emitByte(OP_JMP_LONG)
        asm.emitI32Le(resumePc - backOff)

        asm.bind(lblAllow)
        asm.loadConstOp(OP_LOAD_CONST_TRUE, s0)
        asm.ret(s0)

        // Mirror stock isValidMusicUrl's try { ... } catch { return false; } semantics for the trampoline.
        val trampCatchPc = asm.pc
        asm.catchReg(s0)
        asm.loadConstOp(HbcOpcodes.OP_LOAD_CONST_FALSE, s0)
        asm.ret(s0)

        val allHandlers = HbcRelocator.remapExceptionHandlers(
            doc = doc,
            orig = orig,
            origToNewPc = insertion.origToNewPc,
            origEndToNewPc = insertion.origEndToNewPc,
        ) + listOf(Triple(trampTryStart, trampTryEnd, trampCatchPc))

        return HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = orig,
            newCode = asm.finish(),
            newFrameSize = orig.frameSize,
            newHighestReadCacheIndex = maxOf(orig.highestReadCacheIndex, asm.highestReadCacheIndex),
            siteLabel = siteLabel,
            explicitExceptionHandlers = allHandlers,
        )
    }

    /**
     * Overrides `getStarSignSeason()`'s computed `mmdd = (month + 1) * 100 + day` right before it
     * is stored into `env[0]`: when `RNFBConfigModule[configKey]` is active and
     * `RNFBConfigModule[mmddValueKey]` is a truthy number (e.g. `401` for Aries .. `301` for Pisces),
     * substitutes that `mmdd` so Locket renders the chosen Zodiac sign with its real native assets.
     */
    fun applySpoofZodiacSeason(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.SpoofZodiacSeason,
    ): RelocationResult {
        val targetRef = RNFBConfigGuardRewriter.findUniqueTarget(
            doc = doc,
            stringIds = stringIds,
            functionName = "getStarSignSeason",
            requiredStrings = listOf("getMonth", "getDate", "starSignCaptionImageUrl", "iconUrl"),
        )
        val orig = doc.readFunctionMeta(targetRef.index)
        require(!orig.overflowed && (orig.flags and FLAG_HAS_DEBUG_INFO) == 0) {
            "getStarSignSeason fn#${orig.index} uses unsupported header/debug flags."
        }
        val origCode = doc.copySlice(orig.codeOffset, orig.codeSize)
        val excHandlers = HbcRelocator.readExceptionHandlers(doc, orig)

        // Dynamically locate the first StoreToEnvironment into slot 0 (stores computed mmdd).
        var storePc = -1
        var mmddReg = -1
        var envReg = -1
        var pos = 0
        while (pos < origCode.size) {
            val step = HbcOpcodes.stepInstruction(origCode, pos, origCode.size)
            val st = HbcDecoder.decodeStoreEnv(origCode, pos, origCode.size)
            if (st != null && st.slot == 0) {
                storePc = pos
                envReg = st.envReg
                mmddReg = st.valReg
                break
            }
            pos += step
        }
        require(storePc > 0 && mmddReg >= 0 && envReg >= 0) {
            "Could not locate StoreToEnvironment(slot=0) for mmdd in getStarSignSeason fn#${orig.index}."
        }

        val maxOutgoing = maxCallOutgoingSlots(origCode).coerceAtLeast(CALL2_OUTGOING_SLOTS)
        val maxLocalRegs = orig.frameSize - maxOutgoing
        val scratch = HbcDecoder.findUnusedRegistersInRange(
            code = origCode,
            hasExceptionHandlers = excHandlers.isNotEmpty(),
            fromRelPc = storePc,
            maxLocalRegs = maxLocalRegs,
            count = 3,
            excluded = setOf(envReg, mmddReg),
            frameSize = orig.frameSize,
        )
        val (s0, s1, s2) = scratch

        val configKeyId = stringIds.getValue(mutation.configKey)
        val mmddKeyId = stringIds.getValue(mutation.mmddValueKey)

        val jumpStub = byteArrayOf(OP_JMP_LONG, 0, 0, 0, 0)
        val insertion = HbcRelocator.insertAndAdjustJumpsWithMap(
            origCode = origCode,
            insertOff = storePc,
            insertedBlock = jumpStub,
            label = "${mutation.label}:getStarSignSeason",
            redirectTargetsAtInsertOff = true,
        )
        val body = insertion.code
        val stubOff = insertion.insertedAtPc
        val trampOff = body.size
        HbcOpcodes.writeU32Le(body, stubOff + 1, (trampOff - stubOff).toLong() and 0xffffffffL)
        val resumePc = insertion.origToNewPc.getValue(storePc)

        val baseCache = maxOf(orig.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(body)) + 1
        val asm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = body.size + 180)
        asm.emitRaw(body)

        val lblOverride = asm.createLabel("zodiacOverride")
        val lblResume = asm.createLabel("zodiacResume")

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
        // r1 (s1) holds cached RNFBConfigModule constants; read integer mmdd override (0 = Auto/current).
        asm.loadConstString(s2, mmddKeyId)
        asm.getByVal(s0, s1, s2)
        asm.jmpFalse(s0, lblResume)
        asm.mov(mmddReg, s0)

        asm.bind(lblResume)
        val backOff = asm.pc
        asm.emitByte(OP_JMP_LONG)
        asm.emitI32Le(resumePc - backOff)

        return HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = orig,
            newCode = asm.finish(),
            newFrameSize = orig.frameSize,
            newHighestReadCacheIndex = maxOf(orig.highestReadCacheIndex, asm.highestReadCacheIndex),
            siteLabel = "${mutation.label}:getStarSignSeason",
            exceptionHandlerMap = insertion.origToNewPc,
            exceptionHandlerEndMap = insertion.origEndToNewPc,
        )
    }

    private fun maxCallOutgoingSlots(code: ByteArray): Int {
        var maxOut = 0
        var pos = 0
        while (pos < code.size) {
            val out = HbcOpcodes.fixedCallOutgoingSlots(code[pos])
            if (out > maxOut) maxOut = out
            pos += HbcOpcodes.stepInstruction(code, pos, code.size)
        }
        return maxOut
    }
}
