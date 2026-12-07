// patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/shared/hermes/Wave5Stage2Rewriter.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Wave-5 Stage 2 Hermes rewriters (FriendDirectorySync, LocalFriendMute, BulkSaveMoments, ChatExport, VideoPlaybackControl)

package io.github.ryuuseiakira.locket.patches.shared.hermes

import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcDocument.Companion.FLAG_HAS_DEBUG_INFO
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcDocument.Companion.MAX_SMALL_FRAME_SIZE
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.CALL2_OUTGOING_SLOTS
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.CALL_HEADER_SLOTS
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_ASYNC_BREAK_CHECK
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_CALL2
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_CALL3
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_COMPLETE_GENERATOR
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_CREATE_ENVIRONMENT
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_DEFINE_OWN_BY_INDEX
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_GET_ENVIRONMENT
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_JEQUAL
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_JEQUAL_LONG
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_JGREATER
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_JGREATER_EQUAL
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_JGREATER_EQUAL_LONG
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_JGREATER_LONG
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_JLESS
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_JLESS_EQUAL
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_JLESS_EQUAL_LONG
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_JLESS_LONG
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_JMP
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_JMP_FALSE
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_JMP_FALSE_LONG
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_JMP_LONG
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_JMP_TRUE
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_JMP_TRUE_LONG
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_JNOT_EQUAL_LONG
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_JSTRICT_EQUAL_LONG
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_JSTRICT_NOT_EQUAL
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_JSTRICT_NOT_EQUAL_LONG
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_CONST_FALSE
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_CONST_NULL
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_CONST_STRING
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_CONST_STRING_LONG_INDEX
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_CONST_TRUE
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_CONST_UNDEFINED
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_FROM_ENVIRONMENT
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_NEW_ARRAY
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_NEW_OBJECT
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_RET
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_STORE_TO_ENVIRONMENT
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_STORE_TO_ENVIRONMENT_L
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_STRICT_EQ
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_SUB

/**
 * Hermes HBC v96 rewriters for Wave-5 Stage 2 ("Feed, Friends & Data"):
 *
 * - [applyFriendDirectorySync]: caches `globalThis.NativeModules` at entry of `MainNavigator` and
 *   emits throttled `"locket:friends:" + json` updates from `FriendsProvider`'s sync helper.
 * - [applyLocalFriendMute]: filters feed-muted friend UIDs out of `isVisibleInHistory` and
 *   `resolveCatchUpStack` -> `isEligible` (never filtering `authUserId` or touching recipient pickers).
 * - [applyBulkSaveMoments]: publishes live `globalThis.moments` and `globalThis.authUserId` from
 *   `HistoryProvider` within its existing `frameSize` (composing cleanly with `GhostMomentManualView`).
 * - [applyChatExport]: publishes live `globalThis.conversations` and `globalThis.authUserId` from
 *   `ConversationsProvider` within its existing `frameSize` (composing bidirectionally with `AntiUnsend`).
 * - [applyVideoPlaybackControl]: gates `useCatchUpPrefetch`, `VideoMoment` playback (`env[shouldPlaySlot]`),
 *   `_cacheVideoAsync` `.mp4` downloads (`env[canDownloadSlot]`, preserving `frameSize = 18` for `Construct`),
 *   and `RewindVideoCard` playback audio; wires `<Video paused={!effectiveShouldPlay} muted={effectiveMuted}>`
 *   (default unmuted on full-screen cards, muted on 3-column grid thumbnails and chat replies), places a
 *   `collapsable={false}` full-card touch-catcher `<View>` above `<Video>` (stopping Fabric `TouchTargetHelper`
 *   before it can descend into Media3 `PlayerView` `R.id.exo_*`) with slop-checked `onTouchStart` / `onTouchEnd`
 *   tap-to-play/pause handlers, renders the frosted bottom-right play badge (when paused), and promotes the
 *   top-right geometric speaker mute/unmute badge on full-screen audio cards to a sibling `<TouchableOpacity>`
 *   bound to a dedicated `onPress` mute-toggle handler (repurposing freed `fn#33307`).
 */
internal object Wave5Stage2Rewriter {

    val AUDIO_TRACKS_CANDIDATES = listOf(
        "house-crack",
        "funnel-plot",
        "cup-outline",
        "feed-merged",
        "format-size",
    )

    private const val CALL3_OUTGOING_SLOTS = CALL_HEADER_SLOTS + 3 // 9 slots
    private const val CALL4_OUTGOING_SLOTS = CALL_HEADER_SLOTS + 4 // 10 slots
    private const val OP_NOT: Byte = 0x0b
    private const val OP_STRICT_NEQ: Byte = 0x11
    private const val OP_JNOT_EQUAL: Byte = 0xba.toByte()
    private const val OP_JSTRICT_EQUAL: Byte = 0xbc.toByte()

    private const val TAP_SLOP_PX = 20
    private const val TAP_MAX_DURATION_MS = 400
    private const val FULL_CARD_MIN_SIZE_DP = 200

    private data class VideoMomentEnvLayout(
        val videoUrlSlot: Int,
        val shouldPlaySlot: Int,
        val isLocalSlot: Int,
        val sizeEnvSlot: Int,
        val canDownloadSlot: Int,
        val touchXSlot: Int,
        val touchYSlot: Int,
        val touchTsSlot: Int,
        val setPlayOverrideSlot: Int,
        val setMutedSlot: Int,
        val mutedSlot: Int,
        val rawShouldPlaySlot: Int,
        val isChatReplySlot: Int,
        val hasAudioUrlSlot: Int,
        val setHasAudioUrlSlot: Int,
        val newEnvSize: Int,
    )

    // =========================================================================
    // 1. FRIEND DIRECTORY SYNC (MainNavigator + FriendsProvider sync helper)
    // =========================================================================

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
        require(!orig.overflowed && (orig.flags and FLAG_HAS_DEBUG_INFO) == 0) {
            "MainNavigator fn#${orig.index} uses unsupported header/debug flags."
        }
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
        require(!orig.overflowed && (orig.flags and FLAG_HAS_DEBUG_INFO) == 0) {
            "FriendsProvider sync fn#${orig.index} uses unsupported header/debug flags."
        }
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
        val newFrameSize = maxOf(orig.frameSize, s4 + 1 + CALL3_OUTGOING_SLOTS)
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

        Wave5Stage1Rewriter.emitVolumeBridgeTaggedPayload(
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
            siteLabel = "${mutation.label}:sync",
            exceptionHandlerMap = inserted.origToNewPc,
        )
    }

    // =========================================================================
    // 2. LOCAL FRIEND FEED MUTE (isVisibleInHistory + CatchUp isEligible)
    // =========================================================================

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
        require(!orig.overflowed && (orig.flags and FLAG_HAS_DEBUG_INFO) == 0) {
            "Target fn#${orig.index} ($siteLabel) uses unsupported header/debug flags."
        }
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

        // Uses r0..r6 (7 locals) + Call2 (8 outgoing slots) = 15 <= 127.
        val newFrameSize = maxOf(orig.frameSize, 7 + CALL2_OUTGOING_SLOTS)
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
        asm.getProp(5, 0, 6, jsonId)
        asm.jmpFalse(5, lblInitEmpty)
        asm.getProp(6, 5, 3, parseId)
        asm.jmpFalse(6, lblInitEmpty)
        asm.call2(3, 6, 5, 4)
        asm.jmpTrue(3, lblStoreArr)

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

    // =========================================================================
    // 3. BULK SAVE MOMENTS (HistoryProvider snapshot publisher)
    // =========================================================================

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
        require(!orig.overflowed && (orig.flags and FLAG_HAS_DEBUG_INFO) == 0) {
            "HistoryProvider fn#${orig.index} uses unsupported header/debug flags."
        }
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
            val g = HbcDecoder.decodeGetById(origCode, pos)
            if (g != null && g.stringId == authUserIdId && authGetReg < 0) {
                authGetReg = g.dstReg
            } else if (authGetReg >= 0 && authEnvSlot < 0 &&
                (op == OP_STORE_TO_ENVIRONMENT || op == OP_STORE_TO_ENVIRONMENT_L)
            ) {
                val valReg = origCode[pos + if (op == OP_STORE_TO_ENVIRONMENT) 3 else 4].toInt() and 0xff
                if (valReg == authGetReg) {
                    envReg = origCode[pos + 1].toInt() and 0xff
                    authEnvSlot = if (op == OP_STORE_TO_ENVIRONMENT) {
                        origCode[pos + 2].toInt() and 0xff
                    } else {
                        HbcOpcodes.readU16Le(origCode, pos + 2)
                    }
                }
            }

            if (g != null && g.stringId == momentsId && momentsGetReg < 0) {
                momentsGetReg = g.dstReg
            } else if (momentsGetReg >= 0 && insertPc < 0 &&
                (op == OP_STORE_TO_ENVIRONMENT || op == OP_STORE_TO_ENVIRONMENT_L)
            ) {
                val sEnv = origCode[pos + 1].toInt() and 0xff
                val valReg = origCode[pos + if (op == OP_STORE_TO_ENVIRONMENT) 3 else 4].toInt() and 0xff
                if (sEnv == envReg && valReg == momentsGetReg) {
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

        val backOff = asm.pc
        asm.emitByte(OP_JMP_LONG)
        asm.emitI32Le(resumePc - backOff)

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
        )
    }

    // =========================================================================
    // 4. CHAT CONVERSATION EXPORT (ConversationsProvider snapshot publisher)
    // =========================================================================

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
        require(!orig.overflowed && (orig.flags and FLAG_HAS_DEBUG_INFO) == 0) {
            "ConversationsProvider fn#${orig.index} uses unsupported header/debug flags."
        }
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

        val backOff = asm.pc
        asm.emitByte(OP_JMP_LONG)
        asm.emitI32Le(resumePc - backOff)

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
        )
    }

    // =========================================================================
    // 5. VIDEO AUTOPLAY & DATA SAVER (useCatchUpPrefetch + VideoMoment suite)
    // =========================================================================

    fun applyVideoPlaybackControl(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.VideoPlaybackControl,
    ): RelocationResult {
        val sites = ArrayList<AppliedSite>(8)
        sites.addAll(patchUseCatchUpPrefetch(doc, stringIds, mutation).sites)
        sites.addAll(patchVideoMomentSuite(doc, stringIds, mutation).sites)
        sites.addAll(patchRewindVideoCard(doc, stringIds, mutation).sites)
        sites.addAll(patchHistoryCellVideoFocus(doc, stringIds, mutation).sites)
        return RelocationResult(sites)
    }

    /**
     * Gates `useCatchUpPrefetch` (`fn#50729`) right before storing `videoUrlsJoined` into `env[1]`
     * so `FastImage.preload(imageUrls)` stays intact while `.mp4` prefetching is skipped whenever
     * `!autoAllowed` (and automatically resumes if `autoAllowed` becomes true on Wi-Fi).
     */
    private fun patchUseCatchUpPrefetch(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.VideoPlaybackControl,
    ): RelocationResult {
        val orig = RNFBConfigGuardRewriter.findUniqueTarget(
            doc = doc,
            stringIds = stringIds,
            functionName = "useCatchUpPrefetch",
            requiredStrings = listOf("getCatchUpPrefetchMedia", "PixelRatio", "getPixelSizeForLayoutSize"),
        )
        require(!orig.overflowed && (orig.flags and FLAG_HAS_DEBUG_INFO) == 0) {
            "useCatchUpPrefetch fn#${orig.index} uses unsupported header/debug flags."
        }
        val origCode = doc.copySlice(orig.codeOffset, orig.codeSize)
        val pixelRatioId = stringIds.getValue("PixelRatio")
        val emptyStrId = stringIds.getValue("")

        // Locate `StoreToEnvironment envReg, 1, videoUrlsReg` immediately preceding `PixelRatio`.
        var pos = 0
        var lastStoreSlot1Pc = -1
        var lastStoreSlot1ValReg = -1
        var insertPc = -1
        var videoUrlsReg = -1
        while (pos < origCode.size) {
            val op = origCode[pos]
            val len = HbcOpcodes.stepInstruction(origCode, pos, origCode.size)
            if (op == OP_STORE_TO_ENVIRONMENT && (origCode[pos + 2].toInt() and 0xff) == 1) {
                lastStoreSlot1Pc = pos
                lastStoreSlot1ValReg = origCode[pos + 3].toInt() and 0xff
            }
            val g = HbcDecoder.decodeGetById(origCode, pos)
            if (g != null && g.stringId == pixelRatioId && lastStoreSlot1Pc >= 0) {
                insertPc = lastStoreSlot1Pc
                videoUrlsReg = lastStoreSlot1ValReg
                break
            }
            pos += len
        }
        require(insertPc > 0 && videoUrlsReg >= 0) {
            "Could not locate videoUrlsJoined StoreToEnvironment(slot=1) anchor in useCatchUpPrefetch fn#${orig.index}."
        }

        // Stock fn#50729 contains Call4 at +0095 -> reserve CALL4_OUTGOING_SLOTS at frame top.
        val maxReg = HbcDecoder.maxUsedLocalRegister(origCode)
        val s0 = maxReg + 1
        val s1 = maxReg + 2
        val s2 = maxReg + 3
        val s3 = maxReg + 4
        val newFrameSize = maxOf(orig.frameSize, s3 + 1 + CALL4_OUTGOING_SLOTS)
        require(newFrameSize <= MAX_SMALL_FRAME_SIZE) {
            "useCatchUpPrefetch fn#${orig.index} frameSize=$newFrameSize exceeds small header."
        }

        val jumpStub = byteArrayOf(OP_JMP_LONG, 0, 0, 0, 0)
        val inserted = HbcRelocator.insertAndAdjustJumpsWithMap(
            origCode = origCode,
            insertOff = insertPc,
            insertedBlock = jumpStub,
            label = "${mutation.label}:useCatchUpPrefetch",
            redirectTargetsAtInsertOff = true,
        )
        val body = inserted.code
        val stubOff = inserted.insertedAtPc
        val resumePc = inserted.origToNewPc.getValue(insertPc)

        val baseCache = maxOf(orig.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(body)) + 1
        val asm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = body.size + 180)
        asm.emitRaw(body)

        val trampPc = asm.pc
        val lblBack = asm.createLabel("cupBack")
        val lblDisallowed = asm.createLabel("cupDisallowed")
        emitBranchOnAutoAllowed(
            asm = asm,
            doc = doc,
            stringIds = stringIds,
            mutation = mutation,
            r0 = s0,
            r1 = s1,
            r2 = s2,
            r3 = s3,
            onAllowed = lblBack,
            onDisallowed = lblDisallowed,
        )

        asm.bind(lblDisallowed)
        asm.loadConstString(videoUrlsReg, emptyStrId)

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
            siteLabel = "${mutation.label}:useCatchUpPrefetch",
            exceptionHandlerMap = inserted.origToNewPc,
        )
    }

    private fun patchVideoMomentSuite(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.VideoPlaybackControl,
    ): RelocationResult {
        val cjsModule = RNFBConfigGuardRewriter.findUniqueTarget(
            doc = doc,
            stringIds = stringIds,
            functionName = "",
            requiredStrings = listOf("videosBeingCachedAtom", "VideoMoment", "cacheVideoAsync", "purgeVideoCache"),
        )
        val cjsCode = doc.copySlice(cjsModule.codeOffset, cjsModule.codeSize)

        val cacheSizeMbId = stringIds.getValue("cacheSizeMB")
        val videoUrlId = stringIds.getValue("videoUrl")
        val thumbnailUrlId = stringIds.getValue("thumbnailUrl")
        val shouldVideoPlayId = stringIds.getValue("shouldVideoPlay")
        val isLocalMomentId = stringIds.getValue("isLocalMoment")
        val onPlaybackStateChangedId = stringIds.getValue("onPlaybackStateChanged")
        val disableFocusId = stringIds.getValue("disableFocus")

        // 1. Discover getVideoBufferConfig (fn#33297) and its module env slot (13), plus VideoMoment (fn#33298).
        var bufferCfgFn: FunctionMeta? = null
        var bufferCfgModSlot = -1
        var videoMomentFn: FunctionMeta? = null

        var pos = 0
        var pendingBufferClosureReg = -1
        while (pos < cjsCode.size) {
            val op = cjsCode[pos]
            val len = HbcOpcodes.stepInstruction(cjsCode, pos, cjsCode.size)
            val cl = HbcDecoder.decodeCreateClosure(cjsCode, pos, generatorsOnly = false)
            if (cl != null) {
                val meta = doc.readFunctionMeta(cl.funcIdx)
                if (meta.paramCount == 1 && HbcDecoder.containsAllStringRefs(doc, meta, listOf(cacheSizeMbId))) {
                    require(bufferCfgFn == null) { "Ambiguous getVideoBufferConfig closure in VideoMoment module fn#${cjsModule.index}." }
                    bufferCfgFn = meta
                    pendingBufferClosureReg = cl.dstReg
                } else if (meta.paramCount == 2 &&
                    HbcDecoder.containsAllStringRefs(
                        doc,
                        meta,
                        listOf(
                            videoUrlId,
                            thumbnailUrlId,
                            shouldVideoPlayId,
                            isLocalMomentId,
                            onPlaybackStateChangedId,
                            disableFocusId,
                        ),
                    )
                ) {
                    require(videoMomentFn == null) { "Ambiguous VideoMoment memo closure in fn#${cjsModule.index}." }
                    videoMomentFn = meta
                }
            } else if (pendingBufferClosureReg >= 0 && bufferCfgModSlot < 0 &&
                (op == OP_STORE_TO_ENVIRONMENT || op == OP_STORE_TO_ENVIRONMENT_L)
            ) {
                val valReg = cjsCode[pos + if (op == OP_STORE_TO_ENVIRONMENT) 3 else 4].toInt() and 0xff
                if (valReg == pendingBufferClosureReg) {
                    bufferCfgModSlot = if (op == OP_STORE_TO_ENVIRONMENT) {
                        cjsCode[pos + 2].toInt() and 0xff
                    } else {
                        HbcOpcodes.readU16Le(cjsCode, pos + 2)
                    }
                    pendingBufferClosureReg = -1
                }
            }
            pos += len
        }
        val touchStartTarget = requireNotNull(bufferCfgFn) {
            "Could not locate getVideoBufferConfig closure in VideoMoment module fn#${cjsModule.index}."
        }
        require(bufferCfgModSlot >= 0) {
            "Could not resolve getVideoBufferConfig module env slot in fn#${cjsModule.index}."
        }
        val vmTarget = requireNotNull(videoMomentFn) {
            "Could not locate VideoMoment inner component in fn#${cjsModule.index}."
        }

        // 2. Patch VideoMoment (fn#33298) and discover loadVideo generator (fn#33304) + source memo (fn#33312).
        val vmPatch = patchVideoMomentComponent(
            doc = doc,
            stringIds = stringIds,
            orig = vmTarget,
            bufferCfgModSlot = bufferCfgModSlot,
            touchStartFnIdx = touchStartTarget.index,
            mutation = mutation,
        )

        val sites = ArrayList<AppliedSite>(7)
        sites.addAll(vmPatch.relocation.sites)
        sites.addAll(patchFocusEffectClosure(doc, stringIds, vmPatch.focusEffectFn, vmPatch.envLayout, mutation).sites)
        sites.addAll(patchVideoCacheGenerator(doc, vmPatch.cacheGenFn, vmPatch.envLayout, mutation).sites)
        sites.addAll(patchVideoOnLoadClosure(doc, stringIds, vmPatch.onLoadFn, vmPatch.envLayout, mutation).sites)
        sites.addAll(patchTouchStartHandler(doc, stringIds, touchStartTarget, vmPatch.envLayout, mutation).sites)
        sites.addAll(patchTouchEndHandler(doc, stringIds, vmPatch.sourceMemoFn, vmPatch.envLayout, mutation).sites)
        sites.addAll(patchMuteToggleHandler(doc, vmPatch.muteToggleFn, vmPatch.envLayout, mutation).sites)
        return RelocationResult(sites)
    }

    private class VideoMomentPatchOutcome(
        val relocation: RelocationResult,
        val focusEffectFn: FunctionMeta,
        val cacheGenFn: FunctionMeta,
        val onLoadFn: FunctionMeta,
        val sourceMemoFn: FunctionMeta,
        val muteToggleFn: FunctionMeta,
        val envLayout: VideoMomentEnvLayout,
    )

    private fun patchVideoMomentComponent(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        orig: FunctionMeta,
        bufferCfgModSlot: Int,
        touchStartFnIdx: Int,
        mutation: HermesMutation.VideoPlaybackControl,
    ): VideoMomentPatchOutcome {
        require(!orig.overflowed && (orig.flags and FLAG_HAS_DEBUG_INFO) == 0) {
            "VideoMoment fn#${orig.index} uses unsupported header/debug flags."
        }
        require(HbcRelocator.readExceptionHandlers(doc, orig).isEmpty()) {
            "VideoMoment fn#${orig.index} unexpectedly carries exception handlers."
        }
        val origCode = doc.copySlice(orig.codeOffset, orig.codeSize)
        val insnPcs = collectInsnPcs(origCode)

        val videoUrlId = stringIds.getValue("videoUrl")
        val sizeId = stringIds.getValue("size")
        val styleId = stringIds.getValue("style")
        val cameraWidthId = stringIds.getValue("cameraWidth")
        val appWidthId = stringIds.getValue("appWidth")
        val shouldVideoPlayId = stringIds.getValue("shouldVideoPlay")
        val isLocalMomentId = stringIds.getValue("isLocalMoment")
        val useStateId = stringIds.getValue("useState")
        val useEffectId = stringIds.getValue("useEffect")
        val useMemoId = stringIds.getValue("useMemo")
        val useCallbackId = stringIds.getValue("useCallback")
        val onLoadId = stringIds.getValue("onLoad")
        val viewId = stringIds.getValue("View")
        val jsxsId = stringIds.getValue("jsxs")
        val childrenId = stringIds.getValue("children")
        val disableFocusId = stringIds.getValue("disableFocus")
        val cacheSizeMbId = stringIds.getValue("cacheSizeMB")
        val uriId = stringIds.getValue("uri")
        val pausedId = stringIds.getValue("paused")
        val mutedId = stringIds.getValue("muted")
        val videoLoadingErrId = stringIds.getValue("Video loading error")
        val videoMomentNameId = stringIds.getValue("VideoMoment")

        // Dynamically extract VideoMoment registers, environment slots, and anchor PCs.
        require(origCode[0] == OP_CREATE_ENVIRONMENT) {
            "Expected CreateEnvironment at +0 in VideoMoment fn#${orig.index}."
        }
        val compEnvInitReg = origCode[1].toInt() and 0xff
        val afterEnvCreatePc = HbcOpcodes.stepInstruction(origCode, 0, origCode.size)

        var videoUrlReg = -1
        var videoUrlSlot = -1
        var shouldPlayReg = -1
        var shouldPlaySlot = -1
        var isLocalReg = -1
        var isLocalSlot = -1
        var rawSizeReg = -1
        var rawSizeEndPc = -1
        var styleReg = -1
        var dimsObjReg = -1
        var cameraWidthPc = -1
        var sizeEnvSlot = -1
        var reactReg = -1
        var undefReg = -1
        var firstUseEffectPc = -1
        var firstUseEffectIdx = -1
        var secondUseEffectIdx = -1
        var onLoadPropValReg = -1

        for (i in insnPcs.indices) {
            val pc = insnPcs[i]
            val op = origCode[pc]
            if (op == OP_LOAD_CONST_UNDEFINED && undefReg < 0) {
                undefReg = origCode[pc + 1].toInt() and 0xff
            }
            if (op == OP_STORE_TO_ENVIRONMENT || op == OP_STORE_TO_ENVIRONMENT_L) {
                val envReg = origCode[pc + 1].toInt() and 0xff
                if (envReg == compEnvInitReg) {
                    val slot = if (op == OP_STORE_TO_ENVIRONMENT) {
                        origCode[pc + 2].toInt() and 0xff
                    } else {
                        HbcOpcodes.readU16Le(origCode, pc + 2)
                    }
                    val valReg = origCode[pc + if (op == OP_STORE_TO_ENVIRONMENT) 3 else 4].toInt() and 0xff
                    if (videoUrlReg >= 0 && videoUrlSlot < 0 && valReg == videoUrlReg) {
                        videoUrlSlot = slot
                    }
                    if (shouldPlayReg >= 0 && shouldPlaySlot < 0 && valReg == shouldPlayReg) {
                        shouldPlaySlot = slot
                    }
                    if (isLocalReg >= 0 && isLocalSlot < 0 && valReg == isLocalReg) {
                        isLocalSlot = slot
                    }
                    if (rawSizeReg >= 0 && sizeEnvSlot < 0 && valReg == rawSizeReg) {
                        sizeEnvSlot = slot
                    }
                }
            }
            val g = HbcDecoder.decodeGetById(origCode, pc)
            if (g != null) {
                when (g.stringId) {
                    videoUrlId -> if (videoUrlReg < 0) videoUrlReg = g.dstReg
                    shouldVideoPlayId -> if (shouldPlayReg < 0) shouldPlayReg = g.dstReg
                    isLocalMomentId -> if (isLocalReg < 0) isLocalReg = g.dstReg
                    sizeId -> if (rawSizeReg < 0) {
                        rawSizeReg = g.dstReg
                        rawSizeEndPc = pc + g.len
                    }
                    styleId -> if (styleReg < 0) {
                        styleReg = g.dstReg
                    }
                    cameraWidthId -> if (cameraWidthPc < 0) {
                        dimsObjReg = g.objReg
                        cameraWidthPc = pc
                    }
                    useStateId -> if (reactReg < 0) reactReg = g.objReg
                    useEffectId -> if (firstUseEffectPc < 0) {
                        firstUseEffectPc = pc
                        firstUseEffectIdx = i
                    } else if (secondUseEffectIdx < 0) {
                        secondUseEffectIdx = i
                    }
                }
            }
            if (onLoadPropValReg < 0) {
                val pb = HbcDecoder.decodePutById(origCode, pc)
                if (pb != null && pb.stringId == onLoadId) {
                    onLoadPropValReg = pb.valReg
                } else {
                    val pn = HbcDecoder.decodePutNewOwnById(origCode, pc)
                    if (pn != null && pn.stringId == onLoadId) {
                        onLoadPropValReg = pn.valReg
                    }
                }
            }
        }
        require(
            videoUrlReg >= 0 && videoUrlSlot >= 0 &&
                shouldPlayReg >= 0 && shouldPlaySlot >= 0 &&
                isLocalReg >= 0 && isLocalSlot >= 0 &&
                rawSizeReg >= 0 && rawSizeEndPc > 0 && styleReg >= 0 &&
                dimsObjReg >= 0 && cameraWidthPc > 0 && sizeEnvSlot >= 0 &&
                reactReg >= 0 && undefReg >= 0 && firstUseEffectPc > 0 && firstUseEffectIdx >= 0 &&
                secondUseEffectIdx > 0 && onLoadPropValReg >= 0,
        ) {
            "Could not resolve core prop/hook registers or env slots in VideoMoment fn#${orig.index}."
        }

        val baseExtraSlot = orig.envSize
        val envLayout = VideoMomentEnvLayout(
            videoUrlSlot = videoUrlSlot,
            shouldPlaySlot = shouldPlaySlot,
            isLocalSlot = isLocalSlot,
            sizeEnvSlot = sizeEnvSlot,
            canDownloadSlot = baseExtraSlot + 0,
            touchXSlot = baseExtraSlot + 1,
            touchYSlot = baseExtraSlot + 2,
            touchTsSlot = baseExtraSlot + 3,
            setPlayOverrideSlot = baseExtraSlot + 4,
            setMutedSlot = baseExtraSlot + 5,
            mutedSlot = baseExtraSlot + 6,
            rawShouldPlaySlot = baseExtraSlot + 7,
            isChatReplySlot = baseExtraSlot + 8,
            hasAudioUrlSlot = baseExtraSlot + 9,
            setHasAudioUrlSlot = baseExtraSlot + 10,
            newEnvSize = baseExtraSlot + 11,
        )
        require(envLayout.newEnvSize <= 0xff) {
            "VideoMoment fn#${orig.index} newEnvSize=${envLayout.newEnvSize} exceeds 8-bit HBC env limit."
        }

        // First useEffect: GetById(useEffect) -> NewArray(focusDepsReg, 1) -> DefineOwnByIndex(focusDepsReg, shouldPlayReg, 0) -> CreateClosure(_, _, focusEffectFn).
        require(firstUseEffectIdx + 3 < insnPcs.size) {
            "Truncated focus useEffect sequence in VideoMoment fn#${orig.index}."
        }
        val focusDepsArrayPc = insnPcs[firstUseEffectIdx + 1]
        val focusDepsPutPc = insnPcs[firstUseEffectIdx + 2]
        val focusClosurePc = insnPcs[firstUseEffectIdx + 3]
        require(
            origCode[focusDepsArrayPc] == OP_NEW_ARRAY &&
                HbcOpcodes.readU16Le(origCode, focusDepsArrayPc + 2) == 1 &&
                origCode[focusDepsPutPc] == OP_DEFINE_OWN_BY_INDEX &&
                (origCode[focusDepsPutPc + 2].toInt() and 0xff) == shouldPlayReg &&
                (origCode[focusDepsPutPc + 3].toInt() and 0xff) == 0,
        ) {
            "Expected [shouldVideoPlay] dependency array on focus useEffect in VideoMoment fn#${orig.index}."
        }
        val focusDepsReg = origCode[focusDepsArrayPc + 1].toInt() and 0xff
        val focusEffectClosure = HbcDecoder.decodeCreateClosure(origCode, focusClosurePc, generatorsOnly = false)
            ?: throw IllegalArgumentException("Expected CreateClosure for focus useEffect in fn#${orig.index}.")
        val focusEffectFn = doc.readFunctionMeta(focusEffectClosure.funcIdx)

        // Second useEffect: GetById(useEffect) -> NewArray(depsReg, 2) -> PutOwnByIndex*2 -> CreateClosure(_, _, fn#33300).
        val loadDepsArrayPc = insnPcs[secondUseEffectIdx + 1]
        require(origCode[loadDepsArrayPc] == OP_NEW_ARRAY && HbcOpcodes.readU16Le(origCode, loadDepsArrayPc + 2) == 2) {
            "Expected NewArray(size=2) after second useEffect in VideoMoment fn#${orig.index}."
        }
        val loadDepsReg = origCode[loadDepsArrayPc + 1].toInt() and 0xff
        val loadClosurePc = insnPcs[secondUseEffectIdx + 4]
        val loadEffectClosure = HbcDecoder.decodeCreateClosure(origCode, loadClosurePc, generatorsOnly = false)
            ?: throw IllegalArgumentException("Expected CreateClosure for video load useEffect in fn#${orig.index}.")

        // Follow loadEffectClosure (fn#33300) -> _loadVideo (fn#33302) -> wrapper (fn#33303) -> ?anon_0_ (fn#33304).
        val cacheGenFn = resolveVideoCacheGenerator(
            doc = doc,
            loadEffectFnIdx = loadEffectClosure.funcIdx,
            requiredIds = listOf(videoLoadingErrId, videoMomentNameId),
        )

        // Locate onLoad useCallback(fn#33308, [shouldVideoPlay]) whose result feeds videoProps.onLoad.
        var onLoadDepsArrayPc = -1
        var onLoadDepsReg = -1
        var onLoadClosurePc = -1
        var onLoadFn: FunctionMeta? = null
        for (i in 0 until insnPcs.size - 4) {
            val g0 = HbcDecoder.decodeGetById(origCode, insnPcs[i]) ?: continue
            if (g0.stringId != useCallbackId) continue
            val pArr = insnPcs[i + 1]
            val pPut = insnPcs[i + 2]
            val pCl = insnPcs[i + 3]
            val pCall = insnPcs[i + 4]
            val cl = HbcDecoder.decodeCreateClosure(origCode, pCl, generatorsOnly = false)
            if (origCode[pArr] == OP_NEW_ARRAY &&
                HbcOpcodes.readU16Le(origCode, pArr + 2) == 1 &&
                origCode[pPut] == OP_DEFINE_OWN_BY_INDEX &&
                (origCode[pPut + 3].toInt() and 0xff) == 0 &&
                cl != null &&
                origCode[pCall] == OP_CALL3 &&
                (origCode[pCall + 1].toInt() and 0xff) == onLoadPropValReg
            ) {
                require(onLoadFn == null) {
                    "Ambiguous onLoad useCallback site in VideoMoment fn#${orig.index}."
                }
                onLoadDepsArrayPc = pArr
                onLoadDepsReg = origCode[pArr + 1].toInt() and 0xff
                onLoadClosurePc = pCl
                onLoadFn = doc.readFunctionMeta(cl.funcIdx)
            }
        }
        val resolvedOnLoadFn = requireNotNull(onLoadFn) {
            "Could not locate onLoad useCallback closure (dst=r$onLoadPropValReg) in VideoMoment fn#${orig.index}."
        }
        require(onLoadDepsArrayPc > 0 && onLoadDepsReg >= 0 && onLoadClosurePc > onLoadDepsArrayPc) {
            "Invalid onLoad useCallback anchors in VideoMoment fn#${orig.index}."
        }

        // Locate bufferConfig useMemo (loads bufferCfgModSlot), style-array useMemo (fn#33307: () => [env[11]]),
        // and source useMemo (fn#33312: creates closure referencing 'uri').
        var bufMemoStartPc = -1
        var bufMemoEndPc = -1
        var bufDstReg = -1
        var styleArrMemoStartPc = -1
        var styleArrMemoEndPc = -1
        var styleArrDstReg = -1
        var styleArrElemReg = -1
        var muteToggleFn: FunctionMeta? = null
        var srcMemoStartPc = -1
        var srcMemoEndPc = -1
        var srcDstReg = -1
        var localUriReg = -1
        var sourceMemoFn: FunctionMeta? = null

        for (i in 0 until insnPcs.size - 4) {
            val p0 = insnPcs[i]
            val g0 = HbcDecoder.decodeGetById(origCode, p0) ?: continue
            if (g0.stringId != useMemoId) continue

            // Pattern 1: GetById(useMemo) -> LoadFromEnvironment(_, _, bufferCfgModSlot) -> NewArray(_, 0) -> Call3(bufDstReg, ...)
            val loadEnv = HbcDecoder.decodeLoadFromEnvironment(origCode, insnPcs[i + 1])
            val pArr1 = insnPcs[i + 2]
            val pCall1 = insnPcs[i + 3]
            if (loadEnv != null && loadEnv.slot == bufferCfgModSlot &&
                origCode[pArr1] == OP_NEW_ARRAY && origCode[pCall1] == OP_CALL3
            ) {
                bufMemoStartPc = p0
                bufMemoEndPc = pCall1 + HbcOpcodes.stepInstruction(origCode, pCall1, origCode.size)
                bufDstReg = origCode[pCall1 + 1].toInt() and 0xff
                continue
            }

            // Pattern 2/3: GetById(useMemo) -> NewArray(_, 1) -> PutOwnByIndex(_, depReg, 0) -> CreateClosure(_, _, fn) -> Call3(dstReg, ...)
            if (i + 4 < insnPcs.size) {
                val pArr2 = insnPcs[i + 1]
                val pPut2 = insnPcs[i + 2]
                val pCl2 = insnPcs[i + 3]
                val pCall2 = insnPcs[i + 4]
                val cl2 = HbcDecoder.decodeCreateClosure(origCode, pCl2, generatorsOnly = false)
                if (origCode[pArr2] == OP_NEW_ARRAY &&
                    HbcOpcodes.readU16Le(origCode, pArr2 + 2) == 1 &&
                    origCode[pPut2] == OP_DEFINE_OWN_BY_INDEX &&
                    (origCode[pPut2 + 3].toInt() and 0xff) == 0 &&
                    cl2 != null &&
                    origCode[pCall2] == OP_CALL3
                ) {
                    val candMeta = doc.readFunctionMeta(cl2.funcIdx)
                    if (candMeta.paramCount == 1 && HbcDecoder.containsAllStringRefs(doc, candMeta, listOf(uriId))) {
                        srcMemoStartPc = p0
                        srcMemoEndPc = pCall2 + HbcOpcodes.stepInstruction(origCode, pCall2, origCode.size)
                        localUriReg = origCode[pPut2 + 2].toInt() and 0xff
                        srcDstReg = origCode[pCall2 + 1].toInt() and 0xff
                        sourceMemoFn = candMeta
                    } else if (isSingleElementArrayMemoClosure(doc, candMeta, uriId)) {
                        require(muteToggleFn == null) {
                            "Ambiguous 1-element array useMemo closure in VideoMoment fn#${orig.index}."
                        }
                        styleArrMemoStartPc = p0
                        styleArrMemoEndPc = pCall2 + HbcOpcodes.stepInstruction(origCode, pCall2, origCode.size)
                        styleArrElemReg = origCode[pPut2 + 2].toInt() and 0xff
                        styleArrDstReg = origCode[pCall2 + 1].toInt() and 0xff
                        muteToggleFn = candMeta
                    }
                }
            }
        }
        require(bufMemoStartPc > 0 && bufDstReg >= 0) {
            "Could not locate bufferConfig useMemo in VideoMoment fn#${orig.index}."
        }
        val resolvedMuteToggleFn = requireNotNull(muteToggleFn) {
            "Could not locate 1-element array style useMemo (fn#33307) in VideoMoment fn#${orig.index}."
        }
        require(styleArrMemoStartPc > 0 && styleArrDstReg >= 0 && styleArrElemReg >= 0) {
            "Invalid 1-element array style useMemo registers in VideoMoment fn#${orig.index}."
        }
        val resolvedSourceMemoFn = requireNotNull(sourceMemoFn) {
            "Could not locate source { uri } useMemo in VideoMoment fn#${orig.index}."
        }
        require(srcMemoStartPc > 0 && srcDstReg >= 0 && localUriReg >= 0) {
            "Invalid source useMemo registers in VideoMoment fn#${orig.index}."
        }

        // Locate root `<View>` props, jsxRuntime/react-native module slots, root children `NewArray(..., 2)`,
        // `<Video>` `PutNewOwnById(..., 'disableFocus')`, and final `PutNewOwnById(viewPropsReg, childrenReg, 'children')`.
        var jsxModSlot = -1
        var rnModSlot = -1
        var rootViewPropsEndPc = -1
        var viewPropsReg = -1
        var rootViewCompReg = -1
        var rootChildrenArrayPc = -1
        var rootChildrenArrayReg = -1
        var videoDisableFocusEndPc = -1
        var videoPropsReg = -1
        var rootChildrenPutPc = -1
        for (i in insnPcs.indices) {
            val pc = insnPcs[i]
            if (pc < srcMemoEndPc) continue
            val g = HbcDecoder.decodeGetById(origCode, pc)
            if (jsxModSlot < 0 && g != null && g.stringId == jsxsId && i > 0) {
                val prevLoad = HbcDecoder.decodeLoadFromEnvironment(origCode, insnPcs[i - 1])
                if (prevLoad != null && prevLoad.dstReg == g.objReg) {
                    jsxModSlot = prevLoad.slot
                }
            }
            if (rootViewPropsEndPc < 0 && g != null && g.stringId == viewId && i + 1 < insnPcs.size) {
                val nextPc = insnPcs[i + 1]
                if (origCode[nextPc] == OP_NEW_OBJECT) {
                    if (i > 0) {
                        val prevLoad = HbcDecoder.decodeLoadFromEnvironment(origCode, insnPcs[i - 1])
                        if (prevLoad != null && prevLoad.dstReg == g.objReg) {
                            rnModSlot = prevLoad.slot
                        }
                    }
                    rootViewCompReg = g.dstReg
                    viewPropsReg = origCode[nextPc + 1].toInt() and 0xff
                    rootViewPropsEndPc = nextPc + HbcOpcodes.stepInstruction(origCode, nextPc, origCode.size)
                }
            }
            if (rootViewPropsEndPc > 0 && rootChildrenArrayPc < 0 &&
                origCode[pc] == OP_NEW_ARRAY && HbcOpcodes.readU16Le(origCode, pc + 2) == 2
            ) {
                rootChildrenArrayPc = pc
                rootChildrenArrayReg = origCode[pc + 1].toInt() and 0xff
            }
            val put = HbcDecoder.decodePutNewOwnById(origCode, pc)
            if (put != null && put.stringId == disableFocusId) {
                videoPropsReg = put.objReg
                videoDisableFocusEndPc = pc + put.len
            }
            if (put != null && put.stringId == childrenId &&
                put.objReg == viewPropsReg && put.valReg == rootChildrenArrayReg
            ) {
                rootChildrenPutPc = pc
            }
        }
        require(
            jsxModSlot >= 0 && rnModSlot >= 0 &&
                rootViewPropsEndPc > 0 && viewPropsReg >= 0 && rootViewCompReg >= 0 &&
                rootChildrenArrayPc > rootViewPropsEndPc && rootChildrenArrayReg >= 0 &&
                videoDisableFocusEndPc > rootChildrenArrayPc && videoPropsReg >= 0 &&
                rootChildrenPutPc > videoDisableFocusEndPc,
        ) {
            "Could not locate root View / children / Video props anchors in VideoMoment fn#${orig.index}."
        }

        // Allocate 14 dedicated high registers completely disjoint from stock r0..maxReg.
        val maxReg = HbcDecoder.maxUsedLocalRegister(origCode)
        val rEnv = maxReg + 1
        val rEnabled = maxReg + 2
        val rCanDl = maxReg + 3
        val rRawShouldPlay = maxReg + 4
        val rAutoAllowed = maxReg + 5
        val rRawSize = maxReg + 6
        val rS0 = maxReg + 7
        val rS1 = maxReg + 8
        val rS2 = maxReg + 9
        val rS3 = maxReg + 10
        val rS4 = maxReg + 11
        val rS5 = maxReg + 12
        val rS6 = maxReg + 13
        val rAppWidth = maxReg + 14
        val newFrameSize = maxOf(orig.frameSize, rAppWidth + 1 + CALL3_OUTGOING_SLOTS)
        require(newFrameSize <= MAX_SMALL_FRAME_SIZE) {
            "VideoMoment fn#${orig.index} frameSize=$newFrameSize exceeds small header."
        }

        val baseCache = maxOf(orig.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(origCode)) + 1
        val asm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = origCode.size + 1400)

        // Pre-bind symbolic labels for every jump target in origCode.
        val jumpTargetLabels = HashMap<Int, HbcAssembler.Label>()
        for (pc in insnPcs) {
            val jmp = HbcDecoder.decodeJump(origCode, pc, origCode.size) ?: continue
            require(
                jmp.targetRelPc !in (bufMemoStartPc + 1) until bufMemoEndPc &&
                    jmp.targetRelPc !in (styleArrMemoStartPc + 1) until styleArrMemoEndPc &&
                    jmp.targetRelPc !in (srcMemoStartPc + 1) until srcMemoEndPc,
            ) {
                "Unexpected jump into inlined useMemo range at +$pc -> +${jmp.targetRelPc} in VideoMoment fn#${orig.index}."
            }
            jumpTargetLabels.getOrPut(jmp.targetRelPc) { asm.createLabel("vmOrig_${jmp.targetRelPc}") }
        }

        var cursor = 0
        while (cursor < origCode.size) {
            jumpTargetLabels[cursor]?.let(asm::bind)

            if (cursor == afterEnvCreatePc) {
                asm.mov(rEnv, compEnvInitReg)
            }
            if (cursor == rawSizeEndPc) {
                // Capture props.size BEFORE stock null-coalesce overwrites rawSizeReg with cameraWidth.
                asm.mov(rRawSize, rawSizeReg)
            }
            if (cursor == cameraWidthPc) {
                // Capture useDimensions().appWidth BEFORE GetById('cameraWidth') overwrites dimsObjReg.
                asm.getById(rAppWidth, dimsObjReg, appWidthId)
            }
            if (cursor == firstUseEffectPc) {
                emitVideoMomentStateAndGateBlock(
                    asm = asm,
                    doc = doc,
                    stringIds = stringIds,
                    mutation = mutation,
                    envLayout = envLayout,
                    reactReg = reactReg,
                    undefReg = undefReg,
                    shouldPlayReg = shouldPlayReg,
                    isLocalReg = isLocalReg,
                    rawSizeReg = rawSizeReg,
                    styleReg = styleReg,
                    rAppWidth = rAppWidth,
                    rEnv = rEnv,
                    rEnabled = rEnabled,
                    rCanDl = rCanDl,
                    rRawShouldPlay = rRawShouldPlay,
                    rAutoAllowed = rAutoAllowed,
                    rRawSize = rRawSize,
                    rS0 = rS0,
                    rS1 = rS1,
                    rS2 = rS2,
                    rS3 = rS3,
                    rS4 = rS4,
                    rS5 = rS5,
                    useStateId = useStateId,
                )
            }
            if (cursor == focusClosurePc) {
                asm.putOwnByIndex(focusDepsReg, rRawShouldPlay, 1)
            }
            if (cursor == loadClosurePc) {
                asm.putOwnByIndex(loadDepsReg, rCanDl, 2)
            }
            if (cursor == onLoadClosurePc) {
                // Append videoUrl to onLoad's useCallback deps ([shouldVideoPlay, videoUrl]) so FlatList
                // cell recycling always re-binds fn#33308 over the current videoUrl env slot.
                asm.loadFromEnv(rS0, rEnv, envLayout.videoUrlSlot)
                asm.putOwnByIndex(onLoadDepsReg, rS0, 1)
            }
            if (cursor == videoDisableFocusEndPc) {
                val lblSkipVideoProps = asm.createLabel("vmSkipVideoProps")
                val lblSizeOkMute = asm.createLabel("vmSizeOkMute")
                val lblMuteTrue = asm.createLabel("vmMuteTrue")
                val lblSetMuted = asm.createLabel("vmSetMuted")
                asm.jmpFalse(rEnabled, lblSkipVideoProps)
                // 1. paused = !effectiveShouldPlay (new own prop on videoProps).
                asm.loadFromEnv(rS0, rEnv, envLayout.shouldPlaySlot)
                asm.emitByte(OP_NOT); asm.emitByte(rS1.toByte()); asm.emitByte(rS0.toByte())
                asm.putNewOwnById(videoPropsReg, rS1, pausedId)
                // 2. effectiveMuted = (resolvedSize < 200 || NaN) || !effectiveShouldPlay || mutedState.
                //    Overwrite existing 'muted' from NewObjectWithBuffer via PutByVal (NEVER PutNewOwnById!).
                asm.loadFromEnv(rS1, rEnv, envLayout.sizeEnvSlot)
                asm.loadConstInt(rS2, FULL_CARD_MIN_SIZE_DP)
                asm.jGreaterEqual(rS1, rS2, lblSizeOkMute)
                asm.jmp(lblMuteTrue)
                asm.bind(lblSizeOkMute)
                asm.jmpFalse(rS0, lblMuteTrue)
                asm.loadFromEnv(rS1, rEnv, envLayout.mutedSlot)
                asm.jmpTrue(rS1, lblMuteTrue)
                asm.loadConstOp(OP_LOAD_CONST_FALSE, rS2)
                asm.jmp(lblSetMuted)
                asm.bind(lblMuteTrue)
                asm.loadConstOp(OP_LOAD_CONST_TRUE, rS2)
                asm.bind(lblSetMuted)
                asm.loadConstString(rS1, mutedId)
                asm.putByVal(videoPropsReg, rS1, rS2)
                asm.bind(lblSkipVideoProps)
            }
            if (cursor == rootChildrenPutPc) {
                emitTouchCatcherChild(
                    asm = asm,
                    stringIds = stringIds,
                    jsxModSlot = jsxModSlot,
                    envLayout = envLayout,
                    rootViewCompReg = rootViewCompReg,
                    undefReg = undefReg,
                    rootChildrenArrayReg = rootChildrenArrayReg,
                    rEnv = rEnv,
                    rEnabled = rEnabled,
                    touchStartFnIdx = touchStartFnIdx,
                    touchEndFnIdx = resolvedSourceMemoFn.index,
                    rS0 = rS0,
                    rS1 = rS1,
                    rS2 = rS2,
                    rS3 = rS3,
                    rS4 = rS4,
                )
                emitPausedIndicatorBadgeChild(
                    asm = asm,
                    stringIds = stringIds,
                    jsxModSlot = jsxModSlot,
                    envLayout = envLayout,
                    rootViewCompReg = rootViewCompReg,
                    undefReg = undefReg,
                    rootChildrenArrayReg = rootChildrenArrayReg,
                    rEnv = rEnv,
                    rEnabled = rEnabled,
                    rRawShouldPlay = rRawShouldPlay,
                    rAutoAllowed = rAutoAllowed,
                    rS0 = rS0,
                    rS1 = rS1,
                    rS2 = rS2,
                    rS3 = rS3,
                    rS4 = rS4,
                )
                emitSpeakerBadgeChild(
                    asm = asm,
                    stringIds = stringIds,
                    jsxModSlot = jsxModSlot,
                    rnModSlot = rnModSlot,
                    envLayout = envLayout,
                    rootViewCompReg = rootViewCompReg,
                    undefReg = undefReg,
                    rootChildrenArrayReg = rootChildrenArrayReg,
                    rEnv = rEnv,
                    rEnabled = rEnabled,
                    muteToggleFnIdx = resolvedMuteToggleFn.index,
                    rS0 = rS0,
                    rS1 = rS1,
                    rS2 = rS2,
                    rS3 = rS3,
                    rS4 = rS4,
                    rS5 = rS5,
                    rS6 = rS6,
                )
            }

            if (cursor == styleArrMemoStartPc) {
                asm.newArray(styleArrDstReg, 1)
                asm.putOwnByIndex(styleArrDstReg, styleArrElemReg, 0)
                cursor = styleArrMemoEndPc
                continue
            }
            if (cursor == bufMemoStartPc) {
                asm.newObject(bufDstReg)
                asm.loadConstInt(rS0, 0)
                asm.putNewOwnById(bufDstReg, rS0, cacheSizeMbId)
                cursor = bufMemoEndPc
                continue
            }
            if (cursor == srcMemoStartPc) {
                val lblUriReady = asm.createLabel("vmUriReady")
                asm.newObject(srcDstReg)
                asm.mov(rS0, localUriReg)
                asm.loadConstOp(OP_LOAD_CONST_NULL, rS1)
                asm.jNotEqual(rS0, rS1, lblUriReady)
                asm.loadConstOp(OP_LOAD_CONST_UNDEFINED, rS0)
                asm.bind(lblUriReady)
                asm.putNewOwnById(srcDstReg, rS0, uriId)
                cursor = srcMemoEndPc
                continue
            }

            val len = HbcOpcodes.stepInstruction(origCode, cursor, origCode.size)
            if (cursor == focusDepsArrayPc) {
                asm.newArray(focusDepsReg, 2)
            } else if (cursor == loadDepsArrayPc) {
                asm.newArray(loadDepsReg, 3)
            } else if (cursor == onLoadDepsArrayPc) {
                asm.newArray(onLoadDepsReg, 2)
            } else if (cursor == rootChildrenArrayPc) {
                asm.newArray(rootChildrenArrayReg, 5)
            } else {
                val jmp = HbcDecoder.decodeJump(origCode, cursor, origCode.size)
                if (jmp != null) {
                    emitReboundJump(asm, origCode, cursor, jmp, jumpTargetLabels.getValue(jmp.targetRelPc))
                } else {
                    asm.emitRaw(origCode, cursor, len)
                }
            }
            cursor += len
        }
        jumpTargetLabels[origCode.size]?.let(asm::bind)

        val reloc = HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = orig,
            newCode = asm.finish(),
            newFrameSize = newFrameSize,
            newHighestReadCacheIndex = maxOf(orig.highestReadCacheIndex, asm.highestReadCacheIndex),
            siteLabel = "${mutation.label}:VideoMoment",
            newEnvSize = envLayout.newEnvSize,
        )
        return VideoMomentPatchOutcome(
            relocation = reloc,
            focusEffectFn = focusEffectFn,
            cacheGenFn = cacheGenFn,
            onLoadFn = resolvedOnLoadFn,
            sourceMemoFn = resolvedSourceMemoFn,
            muteToggleFn = resolvedMuteToggleFn,
            envLayout = envLayout,
        )
    }

    private fun emitVideoMomentStateAndGateBlock(
        asm: HbcAssembler,
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.VideoPlaybackControl,
        envLayout: VideoMomentEnvLayout,
        reactReg: Int,
        undefReg: Int,
        shouldPlayReg: Int,
        isLocalReg: Int,
        rawSizeReg: Int,
        styleReg: Int,
        rAppWidth: Int,
        rEnv: Int,
        rEnabled: Int,
        rCanDl: Int,
        rRawShouldPlay: Int,
        rAutoAllowed: Int,
        rRawSize: Int,
        rS0: Int,
        rS1: Int,
        rS2: Int,
        rS3: Int,
        rS4: Int,
        rS5: Int,
        useStateId: Int,
    ) {
        val configKeyId = stringIds.getValue(mutation.configKey)
        val autoplayModeKeyId = stringIds.getValue(mutation.autoplayModeValueKey)
        val startMutedKeyId = stringIds.getValue(mutation.startMutedValueKey)
        val cellularKeyId = stringIds.getValue(mutation.cellularValueKey)
        val alwaysId = stringIds.getValue("always") // StringKind::String — LoadConstString only!
        val offId = stringIds.getValue("off")
        val mathId = stringIds.getValue("Math")
        val roundId = stringIds.getValue("round")

        val lblCfgLoaded = asm.createLabel("vmCfgLoaded")
        val lblStartMutedDone = asm.createLabel("vmStartMutedDone")
        val lblHaveCel = asm.createLabel("vmHaveCel")
        val lblAutoDisallowed = asm.createLabel("vmAutoDisallowed")
        val lblCfgDone = asm.createLabel("vmCfgDone")
        val lblNotChatReply = asm.createLabel("vmNotChatReply")

        asm.mov(rRawShouldPlay, shouldPlayReg)
        asm.storeToEnv(rEnv, envLayout.rawShouldPlaySlot, rRawShouldPlay)
        asm.loadConstOp(OP_LOAD_CONST_FALSE, rEnabled)
        asm.loadConstOp(OP_LOAD_CONST_TRUE, rAutoAllowed)
        asm.loadConstOp(OP_LOAD_CONST_FALSE, rS4) // startMutedInit = false (unmuted by default)

        RNFBConfigGuardRewriter.emitLoadConfigObject(
            asm = asm,
            doc = doc,
            stringIds = stringIds,
            r0 = rS0,
            r1 = rS1,
            r2 = rS2,
            onLoaded = lblCfgLoaded,
            onMissing = lblCfgDone,
        )

        asm.bind(lblCfgLoaded)
        asm.loadConstString(rS2, configKeyId)
        asm.getByVal(rS0, rS1, rS2)
        asm.jmpFalse(rS0, lblCfgDone)
        asm.loadConstOp(OP_LOAD_CONST_TRUE, rEnabled)

        // Read startMutedInit = Boolean(RNFBConfigModule[startMutedValueKey]) into rS4.
        asm.loadConstString(rS2, startMutedKeyId)
        asm.getByVal(rS0, rS1, rS2)
        asm.jmpFalse(rS0, lblStartMutedDone)
        asm.loadConstOp(OP_LOAD_CONST_TRUE, rS4)
        asm.bind(lblStartMutedDone)

        asm.loadConstString(rS2, autoplayModeKeyId)
        asm.getByVal(rS0, rS1, rS2)
        asm.jStrictEqual(rS0, undefReg, lblCfgDone)
        asm.loadConstString(rS2, alwaysId)
        asm.jStrictEqual(rS0, rS2, lblCfgDone)
        asm.loadConstString(rS2, offId)
        asm.jStrictEqual(rS0, rS2, lblAutoDisallowed)

        // Wi-Fi / unmetered only: prefer live globalThis["cellular"] over startup cfg["cellular"].
        asm.getGlobalObject(rS0)
        asm.loadConstString(rS2, cellularKeyId)
        asm.getByVal(rS0, rS0, rS2)
        asm.jStrictNotEqual(rS0, undefReg, lblHaveCel)
        asm.getByVal(rS0, rS1, rS2)

        asm.bind(lblHaveCel)
        asm.jmpFalse(rS0, lblCfgDone)

        asm.bind(lblAutoDisallowed)
        asm.loadConstOp(OP_LOAD_CONST_FALSE, rAutoAllowed)

        asm.bind(lblCfgDone)
        // Unconditional Hook #1: [playOverride, setPlayOverride] = React.useState(null)
        // null = follow autoAllowed, true = user tapped play, false = user tapped pause.
        asm.getById(rS0, reactReg, useStateId)
        asm.loadConstOp(OP_LOAD_CONST_NULL, rS1)
        asm.call2(rS0, rS0, undefReg, rS1)
        asm.loadConstInt(rS2, 0)
        asm.getByVal(rS1, rS0, rS2) // rS1 = playOverride (preserved across Hook #2)
        asm.loadConstInt(rS2, 1)
        asm.getByVal(rS2, rS0, rS2) // rS2 = setPlayOverride
        asm.storeToEnv(rEnv, envLayout.setPlayOverrideSlot, rS2)

        // Unconditional Hook #2: [mutedState, setMutedState] = React.useState(isChatReply ? true : startMutedInit)
        // Across all 5 VideoMoment callers, ONLY ReplyMomentMessage omits props.size, props.style, and props.isLocalMoment.
        // When isChatReply is true, update env[sizeEnvSlot] (and rawSizeReg for style useMemo) to Math.round(appWidth - 16)
        // matching ReplyMomentMessage's replyMomentImageContainer so the top-right speaker badge & 68x68 hit zone align.
        val lblStoreReplySize = asm.createLabel("vmStoreReplySize")
        asm.loadConstOp(OP_LOAD_CONST_FALSE, rS3)
        asm.loadConstOp(OP_LOAD_CONST_NULL, rS2)
        asm.jNotEqual(rRawSize, rS2, lblNotChatReply)
        asm.jNotEqual(styleReg, rS2, lblNotChatReply)
        asm.jStrictNotEqual(isLocalReg, undefReg, lblNotChatReply)
        asm.loadConstOp(OP_LOAD_CONST_TRUE, rS3)
        asm.loadConstOp(OP_LOAD_CONST_TRUE, rS4)
        asm.loadConstInt(rS0, 16)
        asm.jLessEqual(rAppWidth, rS0, lblNotChatReply)
        asm.sub(rS2, rAppWidth, rS0)
        asm.getGlobalObject(rS0)
        asm.getById(rS0, rS0, mathId)
        asm.jmpFalse(rS0, lblStoreReplySize)
        asm.getById(rS5, rS0, roundId)
        asm.jmpFalse(rS5, lblStoreReplySize)
        asm.call2(rS2, rS5, rS0, rS2)
        asm.bind(lblStoreReplySize)
        asm.mov(rawSizeReg, rS2)
        asm.storeToEnv(rEnv, envLayout.sizeEnvSlot, rS2)
        asm.bind(lblNotChatReply)
        asm.storeToEnv(rEnv, envLayout.isChatReplySlot, rS3)
        asm.getById(rS0, reactReg, useStateId)
        asm.call2(rS0, rS0, undefReg, rS4)
        asm.loadConstInt(rS2, 0)
        asm.getByVal(rS3, rS0, rS2) // rS3 = mutedState
        asm.storeToEnv(rEnv, envLayout.mutedSlot, rS3)
        asm.loadConstInt(rS2, 1)
        asm.getByVal(rS2, rS0, rS2) // rS2 = setMutedState
        asm.storeToEnv(rEnv, envLayout.setMutedSlot, rS2)

        // Unconditional Hook #3: [audioVideoUrl, setAudioVideoUrl] = React.useState(null)
        // Tracks the videoUrl for which onLoad reported audioTracks.length > 0 (rS1 = playOverride stays intact!).
        asm.getById(rS0, reactReg, useStateId)
        asm.loadConstOp(OP_LOAD_CONST_NULL, rS3)
        asm.call2(rS0, rS0, undefReg, rS3)
        asm.loadConstInt(rS2, 0)
        asm.getByVal(rS3, rS0, rS2) // rS3 = audioVideoUrl
        asm.storeToEnv(rEnv, envLayout.hasAudioUrlSlot, rS3)
        asm.loadConstInt(rS2, 1)
        asm.getByVal(rS2, rS0, rS2) // rS2 = setAudioVideoUrl
        // Store null when VideoPlaybackControl is OFF so fn#33308's jmpFalse bails out without re-rendering.
        val lblStoreAudioSetter = asm.createLabel("vmStoreAudioSetter")
        asm.jmpTrue(rEnabled, lblStoreAudioSetter)
        asm.loadConstOp(OP_LOAD_CONST_NULL, rS2)
        asm.bind(lblStoreAudioSetter)
        asm.storeToEnv(rEnv, envLayout.setHasAudioUrlSlot, rS2)

        // Treat effectivePlayOverride = null locally during render when !rRawShouldPlay so off-screen
        // cards silence on the very first frame without calling setPlayOverride(null) mid-render.
        val lblComputeCanDl = asm.createLabel("vmComputeCanDl")
        val lblCanDlTrue = asm.createLabel("vmCanDlTrue")
        val lblCanDlDone = asm.createLabel("vmCanDlDone")
        val lblEffTrue = asm.createLabel("vmEffTrue")
        val lblEffFalse = asm.createLabel("vmEffFalse")
        val lblEffDone = asm.createLabel("vmEffDone")

        asm.jmpTrue(rRawShouldPlay, lblComputeCanDl)
        asm.loadConstOp(OP_LOAD_CONST_NULL, rS1)

        // canDownload = isLocalMoment || autoAllowed || (playOverride === true).
        asm.bind(lblComputeCanDl)
        asm.jmpTrue(isLocalReg, lblCanDlTrue)
        asm.jmpTrue(rAutoAllowed, lblCanDlTrue)
        asm.loadConstOp(OP_LOAD_CONST_TRUE, rS3)
        asm.jStrictEqual(rS1, rS3, lblCanDlTrue)
        asm.loadConstOp(OP_LOAD_CONST_FALSE, rCanDl)
        asm.jmp(lblCanDlDone)

        asm.bind(lblCanDlTrue)
        asm.loadConstOp(OP_LOAD_CONST_TRUE, rCanDl)

        asm.bind(lblCanDlDone)
        asm.storeToEnv(rEnv, envLayout.canDownloadSlot, rCanDl)

        // effectiveShouldPlay = rRawShouldPlay && (!rEnabled || (playOverride === null ? (isLocal || autoAllowed) : playOverride === true))
        asm.jmpFalse(rRawShouldPlay, lblEffFalse)
        asm.jmpFalse(rEnabled, lblEffTrue)
        asm.loadConstOp(OP_LOAD_CONST_TRUE, rS3)
        asm.jStrictEqual(rS1, rS3, lblEffTrue)
        asm.loadConstOp(OP_LOAD_CONST_FALSE, rS3)
        asm.jStrictEqual(rS1, rS3, lblEffFalse)
        asm.jmpTrue(isLocalReg, lblEffTrue)
        asm.jmpTrue(rAutoAllowed, lblEffTrue)

        asm.bind(lblEffFalse)
        asm.loadConstOp(OP_LOAD_CONST_FALSE, shouldPlayReg)
        asm.jmp(lblEffDone)

        asm.bind(lblEffTrue)
        asm.loadConstOp(OP_LOAD_CONST_TRUE, shouldPlayReg)

        asm.bind(lblEffDone)
        asm.storeToEnv(rEnv, envLayout.shouldPlaySlot, shouldPlayReg)
    }

    /**
     * Emits index `2` of `VideoMoment`'s root `<View>` children array: a transparent full-card
     * touch-catcher `<View collapsable={false} style={{ position: "absolute", top: 0, left: 0,
     * right: 0, bottom: 0 }} onTouchStart={fn#33297} onTouchEnd={fn#33312} />` on full-size cards
     * (`rEnabled && resolvedSize >= 200`), stopping Fabric `TouchTargetHelper` on a real `RCTView`
     * so touches never descend into Media3 `PlayerView` (`R.id.exo_content_frame`).
     */
    private fun emitTouchCatcherChild(
        asm: HbcAssembler,
        stringIds: Map<String, Int>,
        jsxModSlot: Int,
        envLayout: VideoMomentEnvLayout,
        rootViewCompReg: Int,
        undefReg: Int,
        rootChildrenArrayReg: Int,
        rEnv: Int,
        rEnabled: Int,
        touchStartFnIdx: Int,
        touchEndFnIdx: Int,
        rS0: Int,
        rS1: Int,
        rS2: Int,
        rS3: Int,
        rS4: Int,
    ) {
        val jsxId = stringIds.getValue("jsx")
        val collapsableId = stringIds.getValue("collapsable")
        val styleId = stringIds.getValue("style")
        val positionId = stringIds.getValue("position")
        val absoluteId = stringIds.getValue("absolute")
        val topId = stringIds.getValue("top")
        val leftId = stringIds.getValue("left")
        val rightId = stringIds.getValue("right")
        val bottomId = stringIds.getValue("bottom")
        val onTouchStartId = stringIds.getValue("onTouchStart")
        val onTouchEndId = stringIds.getValue("onTouchEnd")

        val lblSizeOk = asm.createLabel("vmCatchSizeOk")
        val lblHideCatcher = asm.createLabel("vmCatchHide")
        val lblPutCatcher = asm.createLabel("vmCatchPut")

        asm.jmpFalse(rEnabled, lblHideCatcher)
        asm.loadFromEnv(rS0, rEnv, envLayout.sizeEnvSlot)
        asm.loadConstInt(rS1, FULL_CARD_MIN_SIZE_DP)
        asm.jGreaterEqual(rS0, rS1, lblSizeOk)
        asm.jmp(lblHideCatcher)

        asm.bind(lblSizeOk)
        asm.getEnvironment(rS0, 0)
        asm.loadFromEnv(rS0, rS0, jsxModSlot)
        asm.getById(rS0, rS0, jsxId)

        // style = { position: "absolute", top: 0, left: 0, right: 0, bottom: 0 }
        asm.newObject(rS3)
        asm.loadConstString(rS1, absoluteId)
        asm.putNewOwnById(rS3, rS1, positionId)
        asm.loadConstInt(rS1, 0)
        asm.putNewOwnById(rS3, rS1, topId)
        asm.putNewOwnById(rS3, rS1, leftId)
        asm.putNewOwnById(rS3, rS1, rightId)
        asm.putNewOwnById(rS3, rS1, bottomId)

        // props = { collapsable: false, style, onTouchStart, onTouchEnd }
        asm.newObject(rS2)
        asm.loadConstOp(OP_LOAD_CONST_FALSE, rS1)
        asm.putNewOwnById(rS2, rS1, collapsableId)
        asm.putNewOwnById(rS2, rS3, styleId)
        asm.createClosure(rS1, rEnv, touchStartFnIdx)
        asm.putNewOwnById(rS2, rS1, onTouchStartId)
        asm.createClosure(rS1, rEnv, touchEndFnIdx)
        asm.putNewOwnById(rS2, rS1, onTouchEndId)
        asm.call3(rS4, rS0, undefReg, rootViewCompReg, rS2)
        asm.jmp(lblPutCatcher)

        asm.bind(lblHideCatcher)
        asm.loadConstOp(OP_LOAD_CONST_NULL, rS4)

        asm.bind(lblPutCatcher)
        asm.putOwnByIndex(rootChildrenArrayReg, rS4, 2)
    }

    /**
     * Emits index `3` of `VideoMoment`'s root `<View>` children array: a frosted bottom-right
     * `36x36` circular play badge (`right: 20, bottom: 20`, clearing Locket's rounded card corner)
     * whenever a full-size video card (`resolvedSize >= 200`, covering History, Catch Up, Pager,
     * and chat replies while excluding 3-column grid thumbnails) is paused, or `null` while playing / disabled.
     */
    private fun emitPausedIndicatorBadgeChild(
        asm: HbcAssembler,
        stringIds: Map<String, Int>,
        jsxModSlot: Int,
        envLayout: VideoMomentEnvLayout,
        rootViewCompReg: Int,
        undefReg: Int,
        rootChildrenArrayReg: Int,
        rEnv: Int,
        rEnabled: Int,
        rRawShouldPlay: Int,
        rAutoAllowed: Int,
        rS0: Int,
        rS1: Int,
        rS2: Int,
        rS3: Int,
        rS4: Int,
    ) {
        val jsxId = stringIds.getValue("jsx")
        val styleId = stringIds.getValue("style")
        val childrenId = stringIds.getValue("children")
        val pointerEventsId = stringIds.getValue("pointerEvents")
        val noneId = stringIds.getValue("none")
        val positionId = stringIds.getValue("position")
        val absoluteId = stringIds.getValue("absolute")
        val rightId = stringIds.getValue("right")
        val bottomId = stringIds.getValue("bottom")
        val widthId = stringIds.getValue("width")
        val heightId = stringIds.getValue("height")
        val borderRadiusId = stringIds.getValue("borderRadius")
        val backgroundColorId = stringIds.getValue("backgroundColor")
        val borderWidthId = stringIds.getValue("borderWidth")
        val borderColorId = stringIds.getValue("borderColor")
        val alignItemsId = stringIds.getValue("alignItems")
        val justifyContentId = stringIds.getValue("justifyContent")
        val centerId = stringIds.getValue("center")
        val marginLeftId = stringIds.getValue("marginLeft")
        val borderStyleId = stringIds.getValue("borderStyle")
        val solidId = stringIds.getValue("solid")
        val borderLeftWidthId = stringIds.getValue("borderLeftWidth")
        val borderTopWidthId = stringIds.getValue("borderTopWidth")
        val borderBottomWidthId = stringIds.getValue("borderBottomWidth")
        val borderLeftColorId = stringIds.getValue("borderLeftColor")
        val borderTopColorId = stringIds.getValue("borderTopColor")
        val borderBottomColorId = stringIds.getValue("borderBottomColor")
        val transparentId = stringIds.getValue("transparent")
        val pillBgId = stringIds.getValue("rgba(0, 0, 0, 0.6)")
        val pillBorderId = stringIds.getValue("rgba(255, 255, 255, 0.25)")
        val whiteHexId = stringIds.getValue("#FFFFFF")

        val lblSizeOk = asm.createLabel("vmBadgeSizeOk")
        val lblCheckOffscreen = asm.createLabel("vmBadgeCheckOffscreen")
        val lblRenderBadge = asm.createLabel("vmBadgeRender")
        val lblHideBadge = asm.createLabel("vmBadgeHide")
        val lblPutBadge = asm.createLabel("vmBadgePut")

        // Only show on full-size cards (rEnabled && resolvedSize >= 200; NaN-safe positive branch).
        asm.jmpFalse(rEnabled, lblHideBadge)
        asm.loadFromEnv(rS0, rEnv, envLayout.sizeEnvSlot)
        asm.loadConstInt(rS1, FULL_CARD_MIN_SIZE_DP)
        asm.jGreaterEqual(rS0, rS1, lblSizeOk)
        asm.jmp(lblHideBadge)
        asm.bind(lblSizeOk)

        // When focused (rRawShouldPlay): show iff !effectiveShouldPlay.
        // When off-screen during swipe (!rRawShouldPlay): show iff !isLocalMoment && !autoAllowed (prevents flash on Always mode).
        asm.jmpFalse(rRawShouldPlay, lblCheckOffscreen)
        asm.loadFromEnv(rS0, rEnv, envLayout.shouldPlaySlot)
        asm.jmpTrue(rS0, lblHideBadge)
        asm.jmp(lblRenderBadge)

        asm.bind(lblCheckOffscreen)
        asm.jmpTrue(rAutoAllowed, lblHideBadge)
        asm.loadFromEnv(rS0, rEnv, envLayout.isLocalSlot)
        asm.jmpTrue(rS0, lblHideBadge)

        asm.bind(lblRenderBadge)
        // rS0 = moduleEnv[jsxModSlot].jsx
        asm.getEnvironment(rS0, 0)
        asm.loadFromEnv(rS0, rS0, jsxModSlot)
        asm.getById(rS0, rS0, jsxId)

        // Inner play triangle: pure RN border triangle <View style={...} />
        asm.newObject(rS3)
        asm.loadConstInt(rS1, 0)
        asm.putNewOwnById(rS3, rS1, widthId)
        asm.putNewOwnById(rS3, rS1, heightId)
        asm.loadConstInt(rS1, 3)
        asm.putNewOwnById(rS3, rS1, marginLeftId)
        asm.loadConstString(rS1, solidId)
        asm.putNewOwnById(rS3, rS1, borderStyleId)
        asm.loadConstInt(rS1, 11)
        asm.putNewOwnById(rS3, rS1, borderLeftWidthId)
        asm.loadConstInt(rS1, 7)
        asm.putNewOwnById(rS3, rS1, borderTopWidthId)
        asm.putNewOwnById(rS3, rS1, borderBottomWidthId)
        asm.loadConstString(rS1, whiteHexId)
        asm.putNewOwnById(rS3, rS1, borderLeftColorId)
        asm.loadConstString(rS1, transparentId)
        asm.putNewOwnById(rS3, rS1, borderTopColorId)
        asm.putNewOwnById(rS3, rS1, borderBottomColorId)

        asm.newObject(rS2)
        asm.putNewOwnById(rS2, rS3, styleId)
        asm.call3(rS4, rS0, undefReg, rootViewCompReg, rS2)

        // Outer circular frosted pill: <View pointerEvents="none" style={...}>{triangle}</View>
        asm.newObject(rS3)
        asm.loadConstString(rS1, absoluteId)
        asm.putNewOwnById(rS3, rS1, positionId)
        asm.loadConstInt(rS1, 20)
        asm.putNewOwnById(rS3, rS1, rightId)
        asm.putNewOwnById(rS3, rS1, bottomId)
        asm.loadConstInt(rS1, 36)
        asm.putNewOwnById(rS3, rS1, widthId)
        asm.putNewOwnById(rS3, rS1, heightId)
        asm.loadConstInt(rS1, 18)
        asm.putNewOwnById(rS3, rS1, borderRadiusId)
        asm.loadConstString(rS1, pillBgId)
        asm.putNewOwnById(rS3, rS1, backgroundColorId)
        asm.loadConstInt(rS1, 1)
        asm.putNewOwnById(rS3, rS1, borderWidthId)
        asm.loadConstString(rS1, pillBorderId)
        asm.putNewOwnById(rS3, rS1, borderColorId)
        asm.loadConstString(rS1, centerId)
        asm.putNewOwnById(rS3, rS1, alignItemsId)
        asm.putNewOwnById(rS3, rS1, justifyContentId)

        asm.newObject(rS2)
        asm.loadConstString(rS1, noneId)
        asm.putNewOwnById(rS2, rS1, pointerEventsId)
        asm.putNewOwnById(rS2, rS3, styleId)
        asm.putNewOwnById(rS2, rS4, childrenId)
        asm.call3(rS4, rS0, undefReg, rootViewCompReg, rS2)
        asm.jmp(lblPutBadge)

        asm.bind(lblHideBadge)
        asm.loadConstOp(OP_LOAD_CONST_NULL, rS4)

        asm.bind(lblPutBadge)
        asm.putOwnByIndex(rootChildrenArrayReg, rS4, 3)
    }

    /**
     * Emits index `4` of `VideoMoment`'s root `<View>` children array: a frosted top-right
     * `36x36` circular `<TouchableOpacity>` speaker mute/unmute button (`right: 16, top: 16`,
     * `activeOpacity={0.7}`, `hitSlop={{ top: 16, right: 16, bottom: 16, left: 16 }}`,
     * `onPress={fn#33307}`, and NO `pointerEvents="none"`) on full-size audio cards
     * (`rEnabled && resolvedSize >= 200 && hasAudio`), containing a pure-RN monochrome `#FFFFFF`
     * geometric speaker cone + 2 vertical wave bars when unmuted or a crisp `x` (`45deg` / `-45deg`)
     * when muted.
     */
    private fun emitSpeakerBadgeChild(
        asm: HbcAssembler,
        stringIds: Map<String, Int>,
        jsxModSlot: Int,
        rnModSlot: Int,
        envLayout: VideoMomentEnvLayout,
        rootViewCompReg: Int,
        undefReg: Int,
        rootChildrenArrayReg: Int,
        rEnv: Int,
        rEnabled: Int,
        muteToggleFnIdx: Int,
        rS0: Int,
        rS1: Int,
        rS2: Int,
        rS3: Int,
        rS4: Int,
        rS5: Int,
        rS6: Int,
    ) {
        val jsxId = stringIds.getValue("jsx")
        val jsxsId = stringIds.getValue("jsxs")
        val touchableOpacityId = stringIds.getValue("TouchableOpacity")
        val activeOpacityId = stringIds.getValue("activeOpacity")
        val hitSlopId = stringIds.getValue("hitSlop")
        val onPressId = stringIds.getValue("onPress")
        val styleId = stringIds.getValue("style")
        val childrenId = stringIds.getValue("children")
        val positionId = stringIds.getValue("position")
        val absoluteId = stringIds.getValue("absolute")
        val rightId = stringIds.getValue("right")
        val topId = stringIds.getValue("top")
        val leftId = stringIds.getValue("left")
        val bottomId = stringIds.getValue("bottom")
        val widthId = stringIds.getValue("width")
        val heightId = stringIds.getValue("height")
        val borderRadiusId = stringIds.getValue("borderRadius")
        val backgroundColorId = stringIds.getValue("backgroundColor")
        val borderWidthId = stringIds.getValue("borderWidth")
        val borderColorId = stringIds.getValue("borderColor")
        val alignItemsId = stringIds.getValue("alignItems")
        val justifyContentId = stringIds.getValue("justifyContent")
        val flexDirectionId = stringIds.getValue("flexDirection")
        val rowId = stringIds.getValue("row")
        val centerId = stringIds.getValue("center")
        val marginLeftId = stringIds.getValue("marginLeft")
        val marginRightId = stringIds.getValue("marginRight")
        val borderStyleId = stringIds.getValue("borderStyle")
        val solidId = stringIds.getValue("solid")
        val borderRightWidthId = stringIds.getValue("borderRightWidth")
        val borderTopWidthId = stringIds.getValue("borderTopWidth")
        val borderBottomWidthId = stringIds.getValue("borderBottomWidth")
        val borderRightColorId = stringIds.getValue("borderRightColor")
        val borderTopColorId = stringIds.getValue("borderTopColor")
        val borderBottomColorId = stringIds.getValue("borderBottomColor")
        val transparentId = stringIds.getValue("transparent")
        val transformId = stringIds.getValue("transform")
        val rotateId = stringIds.getValue("rotate")
        val deg45Id = stringIds.getValue("45deg") // StringKind::String — LoadConstString only!
        val negDeg45Id = stringIds.getValue("-45deg") // StringKind::String — LoadConstString only!
        val pillBgId = stringIds.getValue("rgba(0, 0, 0, 0.6)")
        val pillBorderId = stringIds.getValue("rgba(255, 255, 255, 0.25)")
        val whiteHexId = stringIds.getValue("#FFFFFF")

        val lblSizeOk = asm.createLabel("vmSpkSizeOk")
        val lblSpeakerMuted = asm.createLabel("vmSpkMuted")
        val lblPutRight = asm.createLabel("vmSpkPutRight")
        val lblHideSpeaker = asm.createLabel("vmSpkHide")
        val lblPutSpeaker = asm.createLabel("vmSpkPut")

        // Show iff rEnabled && resolvedSize >= 200 (NaN-safe positive branch)
        // && Boolean(videoUrl) && hasAudioUrl === videoUrl (hides mute icon on silent videos).
        asm.jmpFalse(rEnabled, lblHideSpeaker)
        asm.loadFromEnv(rS0, rEnv, envLayout.sizeEnvSlot)
        asm.loadConstInt(rS1, FULL_CARD_MIN_SIZE_DP)
        asm.jGreaterEqual(rS0, rS1, lblSizeOk)
        asm.jmp(lblHideSpeaker)
        asm.bind(lblSizeOk)
        asm.loadFromEnv(rS0, rEnv, envLayout.videoUrlSlot)
        asm.jmpFalse(rS0, lblHideSpeaker)
        asm.loadFromEnv(rS1, rEnv, envLayout.hasAudioUrlSlot)
        asm.jStrictNotEqual(rS1, rS0, lblHideSpeaker)

        // rS0 = jsx, rS6 = jsxs (both from moduleEnv[jsxModSlot]).
        asm.getEnvironment(rS1, 0)
        asm.loadFromEnv(rS1, rS1, jsxModSlot)
        asm.getById(rS0, rS1, jsxId)
        asm.getById(rS6, rS1, jsxsId)

        // rS5 = iconRow children [speakerBase, speakerCone, rightIndicator].
        asm.newArray(rS5, 3)

        // [0] speakerBase: 5x6 white rect with marginRight: -3 overlapping left apex of cone triangle.
        asm.newObject(rS3)
        asm.loadConstInt(rS1, 5)
        asm.putNewOwnById(rS3, rS1, widthId)
        asm.loadConstInt(rS1, 6)
        asm.putNewOwnById(rS3, rS1, heightId)
        asm.loadConstInt(rS1, 1)
        asm.putNewOwnById(rS3, rS1, borderRadiusId)
        asm.loadConstInt(rS1, -3)
        asm.putNewOwnById(rS3, rS1, marginRightId)
        asm.loadConstString(rS1, whiteHexId)
        asm.putNewOwnById(rS3, rS1, backgroundColorId)
        asm.newObject(rS2)
        asm.putNewOwnById(rS2, rS3, styleId)
        asm.call3(rS4, rS0, undefReg, rootViewCompReg, rS2)
        asm.putOwnByIndex(rS5, rS4, 0)

        // [1] speakerCone: left-pointing border triangle flaring right (6px wide, 12px tall).
        asm.newObject(rS3)
        asm.loadConstInt(rS1, 0)
        asm.putNewOwnById(rS3, rS1, widthId)
        asm.putNewOwnById(rS3, rS1, heightId)
        asm.loadConstString(rS1, solidId)
        asm.putNewOwnById(rS3, rS1, borderStyleId)
        asm.loadConstInt(rS1, 6)
        asm.putNewOwnById(rS3, rS1, borderRightWidthId)
        asm.putNewOwnById(rS3, rS1, borderTopWidthId)
        asm.putNewOwnById(rS3, rS1, borderBottomWidthId)
        asm.loadConstString(rS1, whiteHexId)
        asm.putNewOwnById(rS3, rS1, borderRightColorId)
        asm.loadConstString(rS1, transparentId)
        asm.putNewOwnById(rS3, rS1, borderTopColorId)
        asm.putNewOwnById(rS3, rS1, borderBottomColorId)
        asm.newObject(rS2)
        asm.putNewOwnById(rS2, rS3, styleId)
        asm.call3(rS4, rS0, undefReg, rootViewCompReg, rS2)
        asm.putOwnByIndex(rS5, rS4, 1)

        // [2] rightIndicator: 2 wave bars when !mutedState, or crisp 'x' when mutedState.
        asm.loadFromEnv(rS1, rEnv, envLayout.mutedSlot)
        asm.jmpTrue(rS1, lblSpeakerMuted)

        // Unmuted: [waveBar1 (2x6), waveBar2 (2x10)] inside a row View.
        asm.newArray(rS4, 2)
        asm.newObject(rS3)
        asm.loadConstInt(rS1, 2)
        asm.putNewOwnById(rS3, rS1, widthId)
        asm.putNewOwnById(rS3, rS1, marginRightId)
        asm.loadConstInt(rS1, 6)
        asm.putNewOwnById(rS3, rS1, heightId)
        asm.loadConstInt(rS1, 1)
        asm.putNewOwnById(rS3, rS1, borderRadiusId)
        asm.loadConstString(rS1, whiteHexId)
        asm.putNewOwnById(rS3, rS1, backgroundColorId)
        asm.newObject(rS2)
        asm.putNewOwnById(rS2, rS3, styleId)
        asm.call3(rS2, rS0, undefReg, rootViewCompReg, rS2)
        asm.putOwnByIndex(rS4, rS2, 0)

        asm.newObject(rS3)
        asm.loadConstInt(rS1, 2)
        asm.putNewOwnById(rS3, rS1, widthId)
        asm.loadConstInt(rS1, 10)
        asm.putNewOwnById(rS3, rS1, heightId)
        asm.loadConstInt(rS1, 1)
        asm.putNewOwnById(rS3, rS1, borderRadiusId)
        asm.loadConstString(rS1, whiteHexId)
        asm.putNewOwnById(rS3, rS1, backgroundColorId)
        asm.newObject(rS2)
        asm.putNewOwnById(rS2, rS3, styleId)
        asm.call3(rS2, rS0, undefReg, rootViewCompReg, rS2)
        asm.putOwnByIndex(rS4, rS2, 1)

        asm.newObject(rS3)
        asm.loadConstString(rS1, rowId)
        asm.putNewOwnById(rS3, rS1, flexDirectionId)
        asm.loadConstString(rS1, centerId)
        asm.putNewOwnById(rS3, rS1, alignItemsId)
        asm.loadConstInt(rS1, 3)
        asm.putNewOwnById(rS3, rS1, marginLeftId)
        asm.newObject(rS2)
        asm.putNewOwnById(rS2, rS3, styleId)
        asm.putNewOwnById(rS2, rS4, childrenId)
        asm.call3(rS4, rS6, undefReg, rootViewCompReg, rS2)
        asm.jmp(lblPutRight)

        // Muted: crossed 45deg / -45deg bars inside an 8x8 centered container.
        asm.bind(lblSpeakerMuted)
        asm.newArray(rS4, 2)
        for ((idx, angleStrId) in listOf(0 to deg45Id, 1 to negDeg45Id)) {
            asm.newObject(rS2)
            asm.loadConstString(rS1, angleStrId)
            asm.putNewOwnById(rS2, rS1, rotateId)
            asm.newArray(rS1, 1)
            asm.putOwnByIndex(rS1, rS2, 0)

            asm.newObject(rS3)
            asm.putNewOwnById(rS3, rS1, transformId)
            asm.loadConstString(rS1, absoluteId)
            asm.putNewOwnById(rS3, rS1, positionId)
            asm.loadConstInt(rS1, 9)
            asm.putNewOwnById(rS3, rS1, widthId)
            asm.loadConstInt(rS1, 2)
            asm.putNewOwnById(rS3, rS1, heightId)
            asm.loadConstInt(rS1, 1)
            asm.putNewOwnById(rS3, rS1, borderRadiusId)
            asm.loadConstString(rS1, whiteHexId)
            asm.putNewOwnById(rS3, rS1, backgroundColorId)
            asm.newObject(rS2)
            asm.putNewOwnById(rS2, rS3, styleId)
            asm.call3(rS2, rS0, undefReg, rootViewCompReg, rS2)
            asm.putOwnByIndex(rS4, rS2, idx)
        }

        asm.newObject(rS3)
        asm.loadConstInt(rS1, 8)
        asm.putNewOwnById(rS3, rS1, widthId)
        asm.putNewOwnById(rS3, rS1, heightId)
        asm.loadConstString(rS1, centerId)
        asm.putNewOwnById(rS3, rS1, alignItemsId)
        asm.putNewOwnById(rS3, rS1, justifyContentId)
        asm.loadConstInt(rS1, 3)
        asm.putNewOwnById(rS3, rS1, marginLeftId)
        asm.newObject(rS2)
        asm.putNewOwnById(rS2, rS3, styleId)
        asm.putNewOwnById(rS2, rS4, childrenId)
        asm.call3(rS4, rS6, undefReg, rootViewCompReg, rS2)

        asm.bind(lblPutRight)
        asm.putOwnByIndex(rS5, rS4, 2)

        // Icon row container: jsxs(View, { style: { flexDirection: "row", alignItems: "center", justifyContent: "center" }, children: rS5 })
        asm.newObject(rS3)
        asm.loadConstString(rS1, rowId)
        asm.putNewOwnById(rS3, rS1, flexDirectionId)
        asm.loadConstString(rS1, centerId)
        asm.putNewOwnById(rS3, rS1, alignItemsId)
        asm.putNewOwnById(rS3, rS1, justifyContentId)
        asm.newObject(rS2)
        asm.putNewOwnById(rS2, rS3, styleId)
        asm.putNewOwnById(rS2, rS5, childrenId)
        asm.call3(rS4, rS6, undefReg, rootViewCompReg, rS2)

        // Outer top-right circular frosted TouchableOpacity: right: 16, top: 16, 36x36,
        // activeOpacity={0.7}, hitSlop={16 all sides}, onPress={muteToggleFn}, NO pointerEvents="none".
        asm.newObject(rS3)
        asm.loadConstString(rS1, absoluteId)
        asm.putNewOwnById(rS3, rS1, positionId)
        asm.loadConstInt(rS1, 16)
        asm.putNewOwnById(rS3, rS1, rightId)
        asm.putNewOwnById(rS3, rS1, topId)
        asm.loadConstInt(rS1, 36)
        asm.putNewOwnById(rS3, rS1, widthId)
        asm.putNewOwnById(rS3, rS1, heightId)
        asm.loadConstInt(rS1, 18)
        asm.putNewOwnById(rS3, rS1, borderRadiusId)
        asm.loadConstString(rS1, pillBgId)
        asm.putNewOwnById(rS3, rS1, backgroundColorId)
        asm.loadConstInt(rS1, 1)
        asm.putNewOwnById(rS3, rS1, borderWidthId)
        asm.loadConstString(rS1, pillBorderId)
        asm.putNewOwnById(rS3, rS1, borderColorId)
        asm.loadConstString(rS1, centerId)
        asm.putNewOwnById(rS3, rS1, alignItemsId)
        asm.putNewOwnById(rS3, rS1, justifyContentId)

        // rS5 = hitSlop { top: 16, right: 16, bottom: 16, left: 16 } (rS5 is free after iconRow Call3)
        asm.newObject(rS5)
        asm.loadConstInt(rS1, 16)
        asm.putNewOwnById(rS5, rS1, topId)
        asm.putNewOwnById(rS5, rS1, rightId)
        asm.putNewOwnById(rS5, rS1, bottomId)
        asm.putNewOwnById(rS5, rS1, leftId)

        // rS6 = react-native.TouchableOpacity (rS6 is free after iconRow Call3)
        asm.getEnvironment(rS1, 0)
        asm.loadFromEnv(rS1, rS1, rnModSlot)
        asm.getById(rS6, rS1, touchableOpacityId)

        asm.newObject(rS2)
        asm.loadConstDouble(rS1, 0.7)
        asm.putNewOwnById(rS2, rS1, activeOpacityId)
        asm.putNewOwnById(rS2, rS5, hitSlopId)
        asm.createClosure(rS1, rEnv, muteToggleFnIdx)
        asm.putNewOwnById(rS2, rS1, onPressId)
        asm.putNewOwnById(rS2, rS3, styleId)
        asm.putNewOwnById(rS2, rS4, childrenId)
        asm.call3(rS4, rS0, undefReg, rS6, rS2)
        asm.jmp(lblPutSpeaker)

        asm.bind(lblHideSpeaker)
        asm.loadConstOp(OP_LOAD_CONST_NULL, rS4)

        asm.bind(lblPutSpeaker)
        asm.putOwnByIndex(rootChildrenArrayReg, rS4, 4)
    }

    /**
     * Patches `VideoMoment`'s focus `useEffect` closure (`fn#33299` in `1.247.1`, `fn#33300` in
     * `1.247.3`) so whenever a card leaves focus (`!env[rawShouldPlaySlot]`), it resets both
     * `setPlayOverride(null)` and `setMutedState(isChatReply ? true : Boolean(cfg[startMutedValueKey]))`
     * inside `useEffect` (never calling state setters synchronously during render).
     */
    private fun patchFocusEffectClosure(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        orig: FunctionMeta,
        envLayout: VideoMomentEnvLayout,
        mutation: HermesMutation.VideoPlaybackControl,
    ): RelocationResult {
        require(!orig.overflowed && (orig.flags and FLAG_HAS_DEBUG_INFO) == 0) {
            "VideoMoment focus useEffect fn#${orig.index} uses unsupported header/debug flags."
        }
        val origCode = doc.copySlice(orig.codeOffset, orig.codeSize)
        require(!HbcDecoder.containsStackTopCallOp(origCode)) {
            "VideoMoment focus useEffect fn#${orig.index} unexpectedly contains stack-top call opcode."
        }
        val configKeyId = stringIds.getValue(mutation.configKey)
        val startMutedKeyId = stringIds.getValue(mutation.startMutedValueKey)

        var maxOutgoing = CALL2_OUTGOING_SLOTS
        var scanPos = 0
        while (scanPos < origCode.size) {
            val out = HbcOpcodes.fixedCallOutgoingSlots(origCode[scanPos])
            if (out > maxOutgoing) maxOutgoing = out
            scanPos += HbcOpcodes.stepInstruction(origCode, scanPos, origCode.size)
        }

        val maxReg = HbcDecoder.maxUsedLocalRegister(origCode)
        val sEnv = maxReg + 1
        val s0 = maxReg + 2
        val s1 = maxReg + 3
        val s2 = maxReg + 4
        val s3 = maxReg + 5
        val newFrameSize = maxOf(orig.frameSize, s3 + 1 + maxOutgoing)
        require(newFrameSize <= MAX_SMALL_FRAME_SIZE) {
            "VideoMoment focus useEffect fn#${orig.index} frameSize=$newFrameSize exceeds small header."
        }

        val baseCache = maxOf(orig.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(origCode)) + 1
        val asm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = origCode.size + 180)
        val lblReset = asm.createLabel("feReset")
        val lblResetMuted = asm.createLabel("feResetMuted")
        val lblMutedTrue = asm.createLabel("feMutedTrue")
        val lblCallSetMuted = asm.createLabel("feCallSetMuted")
        val lblStock = asm.createLabel("feStock")

        // GetEnvironment depth inside VideoMoment's direct child closure = 0.
        asm.getEnvironment(sEnv, 0)
        asm.loadFromEnv(s0, sEnv, envLayout.rawShouldPlaySlot)
        asm.jmpTrue(s0, lblStock)

        RNFBConfigGuardRewriter.emitCachedConfigCheck(
            asm = asm,
            doc = doc,
            stringIds = stringIds,
            r0 = s0,
            r1 = s1,
            r2 = s2,
            configKeyId = configKeyId,
            onTrue = lblReset,
            onFalse = lblStock,
        )

        asm.bind(lblReset)
        asm.loadFromEnv(s0, sEnv, envLayout.setPlayOverrideSlot)
        asm.jmpFalse(s0, lblResetMuted)
        asm.loadConstOp(OP_LOAD_CONST_UNDEFINED, s2)
        asm.loadConstOp(OP_LOAD_CONST_NULL, s3)
        asm.call2(s0, s0, s2, s3)

        asm.bind(lblResetMuted)
        asm.loadFromEnv(s0, sEnv, envLayout.setMutedSlot)
        asm.jmpFalse(s0, lblStock)
        asm.loadFromEnv(s3, sEnv, envLayout.isChatReplySlot)
        asm.jmpTrue(s3, lblMutedTrue)
        asm.loadConstString(s2, startMutedKeyId)
        asm.getByVal(s3, s1, s2)
        asm.jmpTrue(s3, lblMutedTrue)
        asm.loadConstOp(OP_LOAD_CONST_FALSE, s3)
        asm.jmp(lblCallSetMuted)

        asm.bind(lblMutedTrue)
        asm.loadConstOp(OP_LOAD_CONST_TRUE, s3)

        asm.bind(lblCallSetMuted)
        asm.loadConstOp(OP_LOAD_CONST_UNDEFINED, s2)
        asm.call2(s0, s0, s2, s3)

        asm.bind(lblStock)
        val prefixLen = asm.pc
        asm.emitRaw(origCode)

        return HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = orig,
            newCode = asm.finish(),
            newFrameSize = newFrameSize,
            newHighestReadCacheIndex = maxOf(orig.highestReadCacheIndex, asm.highestReadCacheIndex),
            siteLabel = "${mutation.label}:focusEffect",
            exceptionHandlerDelta = prefixLen,
        )
    }

    /**
     * Inserts a 10-byte zero-call `!canDownload` early-completion check into `_cacheVideoAsync`
     * (`fn#33304`), preserving `newFrameSize = orig.frameSize` (`18`) because `fn#33304` contains
     * stack-top `Construct`.
     */
    private fun patchVideoCacheGenerator(
        doc: HbcDocument,
        orig: FunctionMeta,
        envLayout: VideoMomentEnvLayout,
        mutation: HermesMutation.VideoPlaybackControl,
    ): RelocationResult {
        require(!orig.overflowed && (orig.flags and FLAG_HAS_DEBUG_INFO) == 0) {
            "_cacheVideoAsync generator fn#${orig.index} uses unsupported header/debug flags."
        }
        require(envLayout.canDownloadSlot <= 0xff) {
            "canDownloadSlot=${envLayout.canDownloadSlot} exceeds 8-bit LoadFromEnvironment limit."
        }
        val origCode = doc.copySlice(orig.codeOffset, orig.codeSize)
        val insnPcs = collectInsnPcs(origCode)

        // Locate `LoadConstUndefined undefReg` followed by `GetEnvironment envReg, 3` -> `LoadFromEnvironment isLocalReg, envReg, envLayout.isLocalSlot` -> `JmpTrue*`.
        var undefReg = -1
        var vmEnvReg = -1
        var isLocalReg = -1
        var insertOff = -1
        var completeGenOrigPc = -1

        for (i in insnPcs.indices) {
            val pc = insnPcs[i]
            val op = origCode[pc]
            if (op == OP_LOAD_CONST_UNDEFINED && undefReg < 0) {
                undefReg = origCode[pc + 1].toInt() and 0xff
            }
            if (insertOff < 0 && i + 2 < insnPcs.size &&
                op == OP_GET_ENVIRONMENT && (origCode[pc + 2].toInt() and 0xff) == 3
            ) {
                val candEnvReg = origCode[pc + 1].toInt() and 0xff
                val load = HbcDecoder.decodeLoadFromEnvironment(origCode, insnPcs[i + 1])
                val pJmp = insnPcs[i + 2]
                val opJmp = origCode[pJmp]
                if (load != null && load.envReg == candEnvReg && load.slot == envLayout.isLocalSlot &&
                    (opJmp == OP_JMP_TRUE || opJmp == OP_JMP_TRUE_LONG)
                ) {
                    vmEnvReg = candEnvReg
                    isLocalReg = load.dstReg
                    insertOff = pJmp + HbcOpcodes.stepInstruction(origCode, pJmp, origCode.size)
                }
            }
            if (completeGenOrigPc < 0 && undefReg >= 0 && op == OP_COMPLETE_GENERATOR && i + 1 < insnPcs.size) {
                val pRet = insnPcs[i + 1]
                if (origCode[pRet] == OP_RET && (origCode[pRet + 1].toInt() and 0xff) == undefReg) {
                    completeGenOrigPc = pc
                }
            }
        }
        require(vmEnvReg >= 0 && isLocalReg >= 0 && insertOff > 0 && completeGenOrigPc > insertOff) {
            "Could not locate isLocalMoment / CompleteGenerator anchors in _cacheVideoAsync fn#${orig.index}."
        }

        // 10-byte inline check: LoadFromEnvironment isLocalReg, vmEnvReg, canDownloadSlot; JmpFalseLong ->completeGenOrigPc, isLocalReg.
        val gateBytes = byteArrayOf(
            OP_LOAD_FROM_ENVIRONMENT,
            isLocalReg.toByte(),
            vmEnvReg.toByte(),
            envLayout.canDownloadSlot.toByte(),
            OP_JMP_FALSE_LONG,
            0, 0, 0, 0,
            isLocalReg.toByte(),
        )
        val inserted = HbcRelocator.insertAndAdjustJumpsWithMap(
            origCode = origCode,
            insertOff = insertOff,
            insertedBlock = gateBytes,
            label = "${mutation.label}:cacheVideoAsync",
            redirectTargetsAtInsertOff = false,
        )
        val jmpFalsePc = inserted.insertedAtPc + 4
        val newCompletePc = inserted.origToNewPc.getValue(completeGenOrigPc)
        HbcOpcodes.writeU32Le(
            inserted.code,
            jmpFalsePc + 1,
            (newCompletePc - jmpFalsePc).toLong() and 0xffffffffL,
        )

        return HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = orig,
            newCode = inserted.code,
            newFrameSize = orig.frameSize, // MUST stay 18 because fn#33304 contains Construct!
            newHighestReadCacheIndex = orig.highestReadCacheIndex,
            siteLabel = "${mutation.label}:cacheVideoAsync",
            exceptionHandlerMap = inserted.origToNewPc,
        )
    }

    /**
     * Repurposes `fn#33297` (`newParamCount = 2`) as `VideoMoment`'s passive `onTouchStart(e)`
     * handler recording `pageX`, `pageY`, and `timestamp` into `env[touchX..touchTs]`.
     */
    private fun patchTouchStartHandler(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        orig: FunctionMeta,
        envLayout: VideoMomentEnvLayout,
        mutation: HermesMutation.VideoPlaybackControl,
    ): RelocationResult {
        require(!orig.overflowed && (orig.flags and FLAG_HAS_DEBUG_INFO) == 0) {
            "onTouchStart target fn#${orig.index} uses unsupported header/debug flags."
        }
        val nativeEventId = stringIds.getValue("nativeEvent")
        val pageXId = stringIds.getValue("pageX")
        val pageYId = stringIds.getValue("pageY")
        val timestampId = stringIds.getValue("timestamp")

        val newFrameSize = maxOf(orig.frameSize, 5)
        val asm = HbcAssembler(doc, initialReadCacheIndex = 1, initialCapacity = 64)
        val lblRet = asm.createLabel("tsRet")

        asm.loadParam(0, 1)
        asm.jmpFalse(0, lblRet)
        asm.getProp(1, 0, 2, nativeEventId)
        asm.jmpFalse(1, lblRet)
        asm.getEnvironment(2, 0)
        asm.getProp(3, 1, 4, pageXId)
        asm.storeToEnv(2, envLayout.touchXSlot, 3)
        asm.getProp(3, 1, 4, pageYId)
        asm.storeToEnv(2, envLayout.touchYSlot, 3)
        asm.getProp(3, 1, 4, timestampId)
        asm.storeToEnv(2, envLayout.touchTsSlot, 3)

        asm.bind(lblRet)
        asm.loadConstOp(OP_LOAD_CONST_UNDEFINED, 0)
        asm.ret(0)

        return HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = orig,
            newCode = asm.finish(),
            newFrameSize = newFrameSize,
            newHighestReadCacheIndex = maxOf(orig.highestReadCacheIndex, asm.highestReadCacheIndex),
            siteLabel = "${mutation.label}:onTouchStart",
            newParamCount = 2,
        )
    }

    /**
     * Repurposes `fn#33312` (`newParamCount = 2`) as `VideoMoment`'s passive tap-to-play/pause
     * `onTouchEnd(e)` handler on the child `[2]` touch-catcher `<View>`: when `|dx| <= 20`,
     * `|dy| <= 20`, and `0 <= dt <= 400`, toggles playback via
     * `setPlayOverride(!effectiveShouldPlay)`. Mute toggling is handled independently by the
     * sibling child `[4]` `<TouchableOpacity>` (`fn#33307`).
     */
    private fun patchTouchEndHandler(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        orig: FunctionMeta,
        envLayout: VideoMomentEnvLayout,
        mutation: HermesMutation.VideoPlaybackControl,
    ): RelocationResult {
        require(!orig.overflowed && (orig.flags and FLAG_HAS_DEBUG_INFO) == 0) {
            "onTouchEnd target fn#${orig.index} uses unsupported header/debug flags."
        }
        val nativeEventId = stringIds.getValue("nativeEvent")
        val pageXId = stringIds.getValue("pageX")
        val pageYId = stringIds.getValue("pageY")
        val timestampId = stringIds.getValue("timestamp")
        val numberWordId = stringIds.getValue("number")
        val mathId = stringIds.getValue("Math")
        val absId = stringIds.getValue("abs")

        // Uses r0..r8 (9 locals) + Call2 (8 outgoing slots) = 17 <= 127.
        val newFrameSize = maxOf(orig.frameSize, 9 + CALL2_OUTGOING_SLOTS)
        val asm = HbcAssembler(doc, initialReadCacheIndex = 1, initialCapacity = 192)

        val lblXOk = asm.createLabel("teXOk")
        val lblYOk = asm.createLabel("teYOk")
        val lblDtMinOk = asm.createLabel("teDtMinOk")
        val lblDtMaxOk = asm.createLabel("teDtMaxOk")
        val lblRet = asm.createLabel("teRet")

        asm.loadParam(0, 1)
        asm.jmpFalse(0, lblRet)
        asm.getProp(1, 0, 2, nativeEventId)
        asm.jmpFalse(1, lblRet)

        asm.getEnvironment(2, 0)
        asm.loadFromEnv(3, 2, envLayout.touchXSlot)
        asm.typeOf(4, 3)
        asm.loadConstString(5, numberWordId)
        asm.jStrictNotEqual(4, 5, lblRet)

        asm.getGlobalObject(4)
        asm.getProp(4, 4, 5, mathId)
        asm.jmpFalse(4, lblRet)
        asm.getProp(5, 4, 6, absId)
        asm.jmpFalse(5, lblRet)

        // Check Math.abs(pageX - startX) <= 20 (NaN-safe positive branch).
        asm.getProp(6, 1, 7, pageXId)
        asm.sub(6, 6, 3)
        asm.call2(6, 5, 4, 6)
        asm.loadConstInt(7, TAP_SLOP_PX)
        asm.jLessEqual(6, 7, lblXOk)
        asm.jmp(lblRet)
        asm.bind(lblXOk)

        // Check Math.abs(pageY - startY) <= 20.
        asm.loadFromEnv(3, 2, envLayout.touchYSlot)
        asm.getProp(6, 1, 8, pageYId)
        asm.sub(6, 6, 3)
        asm.call2(6, 5, 4, 6)
        asm.jLessEqual(6, 7, lblYOk)
        asm.jmp(lblRet)
        asm.bind(lblYOk)

        // Check 0 <= (timestamp - startTs) <= 400.
        asm.loadFromEnv(3, 2, envLayout.touchTsSlot)
        asm.getProp(6, 1, 8, timestampId)
        asm.sub(6, 6, 3)
        asm.loadConstInt(7, 0)
        asm.jGreaterEqual(6, 7, lblDtMinOk)
        asm.jmp(lblRet)
        asm.bind(lblDtMinOk)
        asm.loadConstInt(7, TAP_MAX_DURATION_MS)
        asm.jLessEqual(6, 7, lblDtMaxOk)
        asm.jmp(lblRet)
        asm.bind(lblDtMaxOk)

        // Short tap on touch-catcher -> setPlayOverride(!effectiveShouldPlay).
        asm.loadFromEnv(4, 2, envLayout.setPlayOverrideSlot)
        asm.jmpFalse(4, lblRet)
        asm.loadFromEnv(6, 2, envLayout.shouldPlaySlot)
        asm.emitByte(OP_NOT); asm.emitByte(6); asm.emitByte(6)
        asm.loadConstOp(OP_LOAD_CONST_UNDEFINED, 5)
        asm.call2(0, 4, 5, 6)

        asm.bind(lblRet)
        asm.loadConstOp(OP_LOAD_CONST_UNDEFINED, 0)
        asm.ret(0)

        return HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = orig,
            newCode = asm.finish(),
            newFrameSize = newFrameSize,
            newHighestReadCacheIndex = maxOf(orig.highestReadCacheIndex, asm.highestReadCacheIndex),
            siteLabel = "${mutation.label}:onTouchEnd",
            newParamCount = 2,
        )
    }

    /**
     * Repurposes freed `fn#33307` as `VideoMoment`'s sibling `<TouchableOpacity>` speaker mute
     * button `onPress` handler, synchronously toggling `setMutedState(!mutedState)` without ever
     * bubbling to the child `[2]` touch-catcher `<View>`.
     */
    private fun patchMuteToggleHandler(
        doc: HbcDocument,
        orig: FunctionMeta,
        envLayout: VideoMomentEnvLayout,
        mutation: HermesMutation.VideoPlaybackControl,
    ): RelocationResult {
        require(!orig.overflowed && (orig.flags and FLAG_HAS_DEBUG_INFO) == 0) {
            "speaker onPress target fn#${orig.index} uses unsupported header/debug flags."
        }
        // Uses r0..r3 (4 locals) + Call2 (8 outgoing slots) = 12 <= 127.
        val newFrameSize = maxOf(orig.frameSize, 4 + CALL2_OUTGOING_SLOTS)
        val asm = HbcAssembler(doc, initialReadCacheIndex = 1, initialCapacity = 48)
        val lblRet = asm.createLabel("mtRet")

        asm.getEnvironment(0, 0)
        asm.loadFromEnv(1, 0, envLayout.setMutedSlot)
        asm.jmpFalse(1, lblRet)
        asm.loadFromEnv(2, 0, envLayout.mutedSlot)
        asm.emitByte(OP_NOT); asm.emitByte(2); asm.emitByte(2)
        asm.loadConstOp(OP_LOAD_CONST_UNDEFINED, 3)
        asm.call2(0, 1, 3, 2)

        asm.bind(lblRet)
        asm.loadConstOp(OP_LOAD_CONST_UNDEFINED, 0)
        asm.ret(0)

        return HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = orig,
            newCode = asm.finish(),
            newFrameSize = newFrameSize,
            newHighestReadCacheIndex = maxOf(orig.highestReadCacheIndex, asm.highestReadCacheIndex),
            siteLabel = "${mutation.label}:onPressMute",
        )
    }

    private fun isSingleElementArrayMemoClosure(doc: HbcDocument, fn: FunctionMeta, uriId: Int): Boolean {
        if (fn.paramCount != 1 || fn.codeSize > 32) return false
        if (HbcDecoder.containsAllStringRefs(doc, fn, listOf(uriId))) return false
        val code = doc.copySlice(fn.codeOffset, fn.codeSize)
        var hasNewArr1 = false
        var hasPutIdx0 = false
        var pos = 0
        while (pos < code.size) {
            val op = code[pos]
            val len = HbcOpcodes.stepInstruction(code, pos, code.size)
            if (op == OP_NEW_ARRAY && HbcOpcodes.readU16Le(code, pos + 2) == 1) {
                hasNewArr1 = true
            } else if (op == OP_DEFINE_OWN_BY_INDEX && (code[pos + 3].toInt() and 0xff) == 0) {
                hasPutIdx0 = true
            }
            pos += len
        }
        return hasNewArr1 && hasPutIdx0
    }

    /**
     * Prepends native `audioTracks` detection to `VideoMoment`'s `<Video onLoad>` closure (`fn#33308`,
     * relocated with `newParamCount = 2` so `LoadParam r3, 1` reads the `react-native-video` `onLoad`
     * event): sets `audioVideoUrl` to `env[videoUrlSlot]` iff `e?.audioTracks?.length > 0`, else
     * `null`, then falls through cleanly to the stock `onLoad` body.
     */
    private fun patchVideoOnLoadClosure(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        orig: FunctionMeta,
        envLayout: VideoMomentEnvLayout,
        mutation: HermesMutation.VideoPlaybackControl,
    ): RelocationResult {
        require(!orig.overflowed && (orig.flags and FLAG_HAS_DEBUG_INFO) == 0) {
            "VideoMoment onLoad fn#${orig.index} uses unsupported header/debug flags."
        }
        val origCode = doc.copySlice(orig.codeOffset, orig.codeSize)
        require(!HbcDecoder.containsStackTopCallOp(origCode)) {
            "VideoMoment onLoad fn#${orig.index} unexpectedly contains stack-top call opcode."
        }
        val audioTracksId = stringIds.getValue("audioTracks")
        val lengthId = stringIds.getValue("length")

        var maxOutgoing = CALL2_OUTGOING_SLOTS
        var scanPos = 0
        while (scanPos < origCode.size) {
            val out = HbcOpcodes.fixedCallOutgoingSlots(origCode[scanPos])
            if (out > maxOutgoing) maxOutgoing = out
            scanPos += HbcOpcodes.stepInstruction(origCode, scanPos, origCode.size)
        }

        // Uses r0..r4 (5 locals) + Call2 outgoing slots; stock origCode immediately overwrites r0..r2.
        val newFrameSize = maxOf(orig.frameSize, 5 + maxOutgoing)
        require(newFrameSize <= MAX_SMALL_FRAME_SIZE) {
            "VideoMoment onLoad fn#${orig.index} frameSize=$newFrameSize exceeds small header."
        }

        val baseCache = maxOf(orig.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(origCode)) + 1
        val asm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = origCode.size + 96)
        val lblHasAudio = asm.createLabel("olHasAudio")
        val lblCallSet = asm.createLabel("olCallSet")
        val lblStock = asm.createLabel("olStock")

        asm.getEnvironment(0, 0)
        asm.loadFromEnv(1, 0, envLayout.setHasAudioUrlSlot)
        asm.jmpFalse(1, lblStock)
        asm.loadConstOp(OP_LOAD_CONST_NULL, 2) // default: null (silent / unknown)
        asm.loadParam(3, 1) // r3 = onLoad event e
        asm.jmpFalse(3, lblCallSet)
        asm.loadConstString(4, audioTracksId) // repurposed string -> LoadConstString + GetByVal only!
        asm.getByVal(3, 3, 4) // r3 = e["audioTracks"]
        asm.jmpFalse(3, lblCallSet)
        asm.getProp(3, 3, 4, lengthId) // r3 = tracks.length
        asm.loadConstInt(4, 0) // LoadConstZero r4
        asm.jGreater(3, 4, lblHasAudio)
        asm.jmp(lblCallSet)

        asm.bind(lblHasAudio)
        asm.loadFromEnv(2, 0, envLayout.videoUrlSlot)

        asm.bind(lblCallSet)
        asm.loadConstOp(OP_LOAD_CONST_UNDEFINED, 3)
        asm.call2(4, 1, 3, 2) // setAudioVideoUrl(hasAudio ? videoUrl : null)

        asm.bind(lblStock)
        val prefixLen = asm.pc
        asm.emitRaw(origCode)

        return HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = orig,
            newCode = asm.finish(),
            newFrameSize = newFrameSize,
            newHighestReadCacheIndex = maxOf(orig.highestReadCacheIndex, asm.highestReadCacheIndex),
            siteLabel = "${mutation.label}:onLoad",
            exceptionHandlerDelta = prefixLen,
            newParamCount = 2,
        )
    }

    /**
     * Fixes video audio bleed in `HistoryCell` (`fn#51707`) behind `RNFBConfigModule[mutation.configKey]`
     * (`"videoPlaybackEnabled"`): when active, computes
     * `shouldVideoPlay = (index === currentMomentIndex) && (currentScreen === 'history')` and jumps
     * directly to `blockEndPc`; when toggled OFF or Master Paused, jumps back to the unmodified stock
     * `(index === 0 && currentScreen !== 'capture') || currentScreen === 'history'` block.
     *
     * Uses a `JmpLong` trampoline at `blockStartPc` (`+0939`) with `redirectTargetsAtInsertOff = true`
     * (preserving `+0909: JmpFalse -> +0939`) and reuses 3 provably dead low registers so `orig.frameSize`
     * (`59`, required for `CallBuiltin`) is preserved. Composes cleanly in both `FWD` and `REV` orders
     * with `ChatGhostRewriter.patchHistoryCellMetadataDeps` on the same `HistoryCell` function.
     */
    private fun patchHistoryCellVideoFocus(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.VideoPlaybackControl,
    ): RelocationResult {
        val orig = RNFBConfigGuardRewriter.findUniqueTarget(
            doc = doc,
            stringIds = stringIds,
            functionName = "",
            requiredStrings = listOf(
                "currentMomentIndex",
                "shouldVideoPlay",
                "VideoMoment",
                "FadeInFastImage",
                "androidVideoPlayerEnabled",
                "capture",
                "history",
            ),
        )
        require(!orig.overflowed && (orig.flags and FLAG_HAS_DEBUG_INFO) == 0) {
            "HistoryCell fn#${orig.index} uses unsupported header/debug flags."
        }
        val origCode = doc.copySlice(orig.codeOffset, orig.codeSize)
        val insnPcs = collectInsnPcs(origCode)
        val captureId = stringIds.getValue("capture")
        val historyId = stringIds.getValue("history")
        val configKeyId = stringIds.getValue(mutation.configKey)

        var matchCount = 0
        var matchedIdx = -1
        var rPlay = -1
        var rEqLhs = -1
        var rEqRhs = -1
        var rTmp = -1
        var rScreen = -1
        var blockStartPc = -1
        var blockEndPc = -1

        for (i in 0 until insnPcs.size - 6) {
            val pc0 = insnPcs[i]
            val pc1 = insnPcs[i + 1]
            val pc2 = insnPcs[i + 2]
            val pc3 = insnPcs[i + 3]
            val pc4 = insnPcs[i + 4]
            val pc5 = insnPcs[i + 5]
            val pc6 = insnPcs[i + 6]

            // 0: StrictEq rPlay, rIdx, rZero (or rZero, rIdx)
            if (origCode[pc0] != OP_STRICT_EQ) continue
            val candPlay = origCode[pc0 + 1].toInt() and 0xff
            val candEqLhs = origCode[pc0 + 2].toInt() and 0xff
            val candEqRhs = origCode[pc0 + 3].toInt() and 0xff

            // 1: JmpFalse -> pc4, rPlay
            if (origCode[pc1] != OP_JMP_FALSE) continue
            val jmp1 = HbcDecoder.decodeJump(origCode, pc1) ?: continue
            if ((origCode[pc1 + 2].toInt() and 0xff) != candPlay || jmp1.targetRelPc != pc4) continue

            // 2: LoadConstString[LongIndex] rTmp, 'capture'
            val loadCapLen = HbcDecoder.matchLoadConstString(origCode, pc2, captureId)
            if (loadCapLen <= 0) continue
            val candTmp = origCode[pc2 + 1].toInt() and 0xff

            // 3: StrictNeq rPlay, rScreen, rTmp (or rTmp, rScreen)
            if (origCode[pc3] != OP_STRICT_NEQ) continue
            if ((origCode[pc3 + 1].toInt() and 0xff) != candPlay) continue
            val neqLhs = origCode[pc3 + 2].toInt() and 0xff
            val neqRhs = origCode[pc3 + 3].toInt() and 0xff
            val candScreen = when {
                neqRhs == candTmp -> neqLhs
                neqLhs == candTmp -> neqRhs
                else -> continue
            }

            // 4: JmpTrue -> blockEndPc, rPlay
            if (origCode[pc4] != OP_JMP_TRUE) continue
            val candEndPc = pc6 + HbcOpcodes.stepInstruction(origCode, pc6, origCode.size)
            val jmp2 = HbcDecoder.decodeJump(origCode, pc4) ?: continue
            if ((origCode[pc4 + 2].toInt() and 0xff) != candPlay || jmp2.targetRelPc != candEndPc) continue

            // 5: LoadConstString[LongIndex] rTmp, 'history'
            val loadHistLen = HbcDecoder.matchLoadConstString(origCode, pc5, historyId)
            if (loadHistLen <= 0 || (origCode[pc5 + 1].toInt() and 0xff) != candTmp) continue

            // 6: StrictEq rPlay, rScreen, rTmp (or rTmp, rScreen)
            if (origCode[pc6] != OP_STRICT_EQ) continue
            if ((origCode[pc6 + 1].toInt() and 0xff) != candPlay) continue
            val eqLhs = origCode[pc6 + 2].toInt() and 0xff
            val eqRhs = origCode[pc6 + 3].toInt() and 0xff
            val matchesScreen = (eqLhs == candScreen && eqRhs == candTmp) || (eqLhs == candTmp && eqRhs == candScreen)
            if (!matchesScreen) continue

            matchCount++
            matchedIdx = i
            rPlay = candPlay
            rEqLhs = candEqLhs
            rEqRhs = candEqRhs
            rTmp = candTmp
            rScreen = candScreen
            blockStartPc = pc0
            blockEndPc = candEndPc
        }
        require(matchCount == 1 && matchedIdx > 0 && blockStartPc >= 0 && blockEndPc > blockStartPc) {
            "Expected 1 HistoryCell shouldVideoPlay block in fn#${orig.index}, found $matchCount."
        }

        // Extract (rIdx, rCurrIdx) symmetrically from the preceding `Sub _, rCurrIdx, rIdx`.
        var rIdx = -1
        var rCurrIdx = -1
        for (j in (matchedIdx - 1) downTo maxOf(0, matchedIdx - 10)) {
            val pc = insnPcs[j]
            if (origCode[pc] == OP_SUB) {
                val lhs = origCode[pc + 2].toInt() and 0xff
                val rhs = origCode[pc + 3].toInt() and 0xff
                val eqLhsInSub = lhs == rEqLhs || rhs == rEqLhs
                val eqRhsInSub = lhs == rEqRhs || rhs == rEqRhs
                if (eqLhsInSub != eqRhsInSub) {
                    rIdx = if (eqLhsInSub) rEqLhs else rEqRhs
                    rCurrIdx = if (rhs == rIdx) lhs else rhs
                    break
                }
            }
        }
        require(rIdx >= 0 && rCurrIdx >= 0 && rIdx != rCurrIdx) {
            "Could not extract (rIdx, currentMomentIndex) registers from preceding Sub in HistoryCell fn#${orig.index} " +
                "(rEqLhs=$rEqLhs, rEqRhs=$rEqRhs)."
        }

        // Guard rTmp liveness after blockEndPc so skipping `LoadConstString rTmp, 'history'` when
        // index !== currentMomentIndex can never expose a stale value on future bundles.
        require(!HbcDecoder.canReadBeforeWrite(origCode, listOf(blockEndPc), rTmp)) {
            "Register r$rTmp unexpectedly live at +$blockEndPc after HistoryCell shouldVideoPlay block in fn#${orig.index}."
        }

        // Ensure no external jump enters the interior of the stock block (jumps to blockStartPc are redirected).
        for (pc in insnPcs) {
            if (pc in blockStartPc until blockEndPc) continue
            val jmp = HbcDecoder.decodeJump(origCode, pc) ?: continue
            require(jmp.targetRelPc !in (blockStartPc + 1) until blockEndPc) {
                "External jump at +$pc targets interior +${jmp.targetRelPc} of HistoryCell shouldVideoPlay block [+$blockStartPc..+$blockEndPc)."
            }
        }

        // Reuse 3 provably dead low registers at blockStartPc so orig.frameSize (59, CallBuiltin-safe) is preserved!
        val excHandlers = HbcRelocator.readExceptionHandlers(doc, orig)
        val scratch = MomentSaveShareRewriter.findDeadLowRegisters(
            code = origCode,
            atPc = blockStartPc,
            frameSize = orig.frameSize,
            exclude = setOf(rPlay, rIdx, rCurrIdx, rTmp, rScreen),
            count = 3,
            exceptionHandlers = excHandlers,
        )
        val (s0, s1, s2) = scratch

        val jumpStub = byteArrayOf(OP_JMP_LONG, 0, 0, 0, 0)
        val inserted = HbcRelocator.insertAndAdjustJumpsWithMap(
            origCode = origCode,
            insertOff = blockStartPc,
            insertedBlock = jumpStub,
            label = "${mutation.label}:HistoryCell",
            redirectTargetsAtInsertOff = true,
        )
        val body = inserted.code
        val stubOff = inserted.insertedAtPc
        val resumeStockPc = inserted.origToNewPc.getValue(blockStartPc)
        val afterBlockPc = inserted.origToNewPc.getValue(blockEndPc)

        val baseCache = maxOf(orig.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(body)) + 1
        val asm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = body.size + 160)
        asm.emitRaw(body)

        val trampPc = asm.pc
        val lblActive = asm.createLabel("hcFocusActive")
        val lblStock = asm.createLabel("hcFocusStock")
        val lblDone = asm.createLabel("hcFocusDone")

        RNFBConfigGuardRewriter.emitCachedConfigCheck(
            asm = asm,
            doc = doc,
            stringIds = stringIds,
            r0 = s0,
            r1 = s1,
            r2 = s2,
            configKeyId = configKeyId,
            onTrue = lblActive,
            onFalse = lblStock,
        )

        // Active: shouldVideoPlay = (index === currentMomentIndex) && (currentScreen === 'history')
        asm.bind(lblActive)
        asm.emitByte(OP_STRICT_EQ)
        asm.emitByte(rPlay)
        asm.emitByte(rIdx)
        asm.emitByte(rCurrIdx)
        asm.jmpFalse(rPlay, lblDone)
        asm.loadConstString(rTmp, historyId)
        asm.emitByte(OP_STRICT_EQ)
        asm.emitByte(rPlay)
        asm.emitByte(rScreen)
        asm.emitByte(rTmp)

        asm.bind(lblDone)
        val doneOff = asm.pc
        asm.emitByte(OP_JMP_LONG)
        asm.emitI32Le(afterBlockPc - doneOff)

        // Inactive (toggled OFF or Master Paused): jump to stock focus block.
        asm.bind(lblStock)
        val stockOff = asm.pc
        asm.emitByte(OP_JMP_LONG)
        asm.emitI32Le(resumeStockPc - stockOff)

        val finalCode = asm.finish()
        HbcOpcodes.writeU32Le(finalCode, stubOff + 1, (trampPc - stubOff).toLong() and 0xffffffffL)

        return HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = orig,
            newCode = finalCode,
            newFrameSize = orig.frameSize,
            newHighestReadCacheIndex = maxOf(orig.highestReadCacheIndex, asm.highestReadCacheIndex),
            siteLabel = "${mutation.label}:HistoryCell",
            exceptionHandlerMap = inserted.origToNewPc,
        )
    }

    /**
     * Unmutes `RewindVideoCard` (`fn#49638`) via an end-of-function trampoline right after its
     * `<Video>` props `PutNewOwnById(..., 'muted')` / `PutNewOwnById(..., 'paused')` definitions.
     * Never mutates stock `rTrue` (reused for `repeat` and `disableFocus`).
     */
    private fun patchRewindVideoCard(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.VideoPlaybackControl,
    ): RelocationResult {
        val orig = RNFBConfigGuardRewriter.findUniqueTarget(
            doc = doc,
            stringIds = stringIds,
            functionName = "RewindVideoCard",
            requiredStrings = listOf(
                "videoPath",
                "lastMoment",
                "shrunkProgress",
                "hideShutterView",
                "muted",
                "disableFocus",
            ),
        )
        require(!orig.overflowed && (orig.flags and FLAG_HAS_DEBUG_INFO) == 0) {
            "RewindVideoCard fn#${orig.index} uses unsupported header/debug flags."
        }
        val origCode = doc.copySlice(orig.codeOffset, orig.codeSize)
        val mutedId = stringIds.getValue("muted")
        val pausedId = stringIds.getValue("paused")
        val configKeyId = stringIds.getValue(mutation.configKey)
        val startMutedKeyId = stringIds.getValue(mutation.startMutedValueKey)

        var mutedPropsReg = -1
        var mutedEndPc = -1
        var pausedPropsReg = -1
        var pausedReg = -1
        var pausedEndPc = -1
        var maxOutgoing = CALL3_OUTGOING_SLOTS
        var pos = 0
        while (pos < origCode.size) {
            val out = HbcOpcodes.fixedCallOutgoingSlots(origCode[pos])
            if (out > maxOutgoing) maxOutgoing = out
            val len = HbcOpcodes.stepInstruction(origCode, pos, origCode.size)
            val put = HbcDecoder.decodePutNewOwnById(origCode, pos)
            if (put != null) {
                if (put.stringId == mutedId && mutedPropsReg < 0) {
                    mutedPropsReg = put.objReg
                    mutedEndPc = pos + put.len
                } else if (put.stringId == pausedId && pausedPropsReg < 0) {
                    pausedPropsReg = put.objReg
                    pausedReg = put.valReg
                    pausedEndPc = pos + put.len
                }
            }
            pos += len
        }
        require(
            mutedPropsReg >= 0 && pausedPropsReg == mutedPropsReg &&
                pausedReg >= 0 && mutedEndPc > 0 && pausedEndPc > 0,
        ) {
            "Could not locate muted/paused PutNewOwnById anchors on same props object in RewindVideoCard fn#${orig.index}."
        }
        val propsReg = mutedPropsReg
        val insertPc = maxOf(mutedEndPc, pausedEndPc)

        val maxReg = HbcDecoder.maxUsedLocalRegister(origCode)
        val s0 = maxReg + 1
        val s1 = maxReg + 2
        val s2 = maxReg + 3
        val s3 = maxReg + 4
        val newFrameSize = maxOf(orig.frameSize, s3 + 1 + maxOutgoing)
        require(newFrameSize <= MAX_SMALL_FRAME_SIZE) {
            "RewindVideoCard fn#${orig.index} frameSize=$newFrameSize exceeds small header."
        }

        val jumpStub = byteArrayOf(OP_JMP_LONG, 0, 0, 0, 0)
        val inserted = HbcRelocator.insertAndAdjustJumpsWithMap(
            origCode = origCode,
            insertOff = insertPc,
            insertedBlock = jumpStub,
            label = "${mutation.label}:RewindVideoCard",
        )
        val body = inserted.code
        val stubOff = inserted.insertedAtPc
        val resumePc = inserted.origToNewPc.getValue(insertPc)

        val baseCache = maxOf(orig.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(body)) + 1
        val asm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = body.size + 160)
        asm.emitRaw(body)

        val trampPc = asm.pc
        val lblEnabled = asm.createLabel("rwcEnabled")
        val lblMuteTrue = asm.createLabel("rwcMuteTrue")
        val lblPutMuted = asm.createLabel("rwcPutMuted")
        val lblBack = asm.createLabel("rwcBack")

        RNFBConfigGuardRewriter.emitCachedConfigCheck(
            asm = asm,
            doc = doc,
            stringIds = stringIds,
            r0 = s0,
            r1 = s1,
            r2 = s2,
            configKeyId = configKeyId,
            onTrue = lblEnabled,
            onFalse = lblBack,
        )

        asm.bind(lblEnabled)
        // s1 holds cached constants; compute effMuted = rPaused || Boolean(cfg[startMutedValueKey]).
        asm.jmpTrue(pausedReg, lblMuteTrue)
        asm.loadConstString(s2, startMutedKeyId)
        asm.getByVal(s0, s1, s2)
        asm.jmpTrue(s0, lblMuteTrue)
        asm.loadConstOp(OP_LOAD_CONST_FALSE, s3)
        asm.jmp(lblPutMuted)

        asm.bind(lblMuteTrue)
        asm.loadConstOp(OP_LOAD_CONST_TRUE, s3)

        asm.bind(lblPutMuted)
        asm.loadConstString(s2, mutedId)
        asm.putByVal(propsReg, s2, s3)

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
            siteLabel = "${mutation.label}:RewindVideoCard",
            exceptionHandlerMap = inserted.origToNewPc,
        )
    }

    // =========================================================================
    // SHARED INTERNAL HELPERS
    // =========================================================================

    private fun emitBranchOnAutoAllowed(
        asm: HbcAssembler,
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.VideoPlaybackControl,
        r0: Int,
        r1: Int,
        r2: Int,
        r3: Int,
        onAllowed: HbcAssembler.Label,
        onDisallowed: HbcAssembler.Label,
    ) {
        val configKeyId = stringIds.getValue(mutation.configKey)
        val autoplayModeKeyId = stringIds.getValue(mutation.autoplayModeValueKey)
        val cellularKeyId = stringIds.getValue(mutation.cellularValueKey)
        val alwaysId = stringIds.getValue("always") // StringKind::String — LoadConstString only!
        val offId = stringIds.getValue("off")

        val lblEnabled = asm.createLabel("vpEnabled")
        val lblHaveCel = asm.createLabel("vpHaveCel")

        RNFBConfigGuardRewriter.emitCachedConfigCheck(
            asm = asm,
            doc = doc,
            stringIds = stringIds,
            r0 = r0,
            r1 = r1,
            r2 = r2,
            configKeyId = configKeyId,
            onTrue = lblEnabled,
            onFalse = onAllowed,
        )

        asm.bind(lblEnabled)
        asm.loadConstOp(OP_LOAD_CONST_UNDEFINED, r3)
        asm.loadConstString(r2, autoplayModeKeyId)
        asm.getByVal(r0, r1, r2)
        asm.jStrictEqual(r0, r3, onAllowed)
        asm.loadConstString(r2, alwaysId)
        asm.jStrictEqual(r0, r2, onAllowed)
        asm.loadConstString(r2, offId)
        asm.jStrictEqual(r0, r2, onDisallowed)

        asm.getGlobalObject(r0)
        asm.loadConstString(r2, cellularKeyId)
        asm.getByVal(r0, r0, r2)
        asm.jStrictNotEqual(r0, r3, lblHaveCel)
        asm.getByVal(r0, r1, r2)

        asm.bind(lblHaveCel)
        asm.jmpTrue(r0, onDisallowed)
        asm.jmp(onAllowed)
    }

    private fun resolveVideoCacheGenerator(
        doc: HbcDocument,
        loadEffectFnIdx: Int,
        requiredIds: List<Int>,
    ): FunctionMeta {
        val effectMeta = doc.readFunctionMeta(loadEffectFnIdx)
        val effectCode = doc.copySlice(effectMeta.codeOffset, effectMeta.codeSize)
        val matches = ArrayList<FunctionMeta>(1)
        for (l1 in HbcDecoder.collectChildClosures(effectCode, generatorsOnly = false).distinct()) {
            val m1 = doc.readFunctionMeta(l1)
            val c1 = doc.copySlice(m1.codeOffset, m1.codeSize)
            for (l2 in HbcDecoder.collectChildClosures(c1, generatorsOnly = true).distinct()) {
                val m2 = doc.readFunctionMeta(l2)
                val c2 = doc.copySlice(m2.codeOffset, m2.codeSize)
                for (l3 in HbcDecoder.collectChildClosures(c2, generatorsOnly = true).distinct()) {
                    val m3 = doc.readFunctionMeta(l3)
                    if (HbcDecoder.containsAllStringRefs(doc, m3, requiredIds)) {
                        matches.add(m3)
                    }
                }
            }
        }
        require(matches.size == 1) {
            "Expected 1 _cacheVideoAsync generator reachable from VideoMoment useEffect fn#$loadEffectFnIdx, found ${matches.size}."
        }
        return matches.single()
    }

    private fun emitReboundJump(
        asm: HbcAssembler,
        origCode: ByteArray,
        pos: Int,
        jmp: JumpMatch,
        target: HbcAssembler.Label,
    ) {
        val op = origCode[pos]
        val regOff = if (jmp.isLong) 5 else 2
        when (op) {
            OP_JMP, OP_JMP_LONG -> asm.jmp(target)
            OP_JMP_TRUE, OP_JMP_TRUE_LONG -> asm.jmpTrue(origCode[pos + regOff].toInt() and 0xff, target)
            OP_JMP_FALSE, OP_JMP_FALSE_LONG -> asm.jmpFalse(origCode[pos + regOff].toInt() and 0xff, target)
            OP_JLESS, OP_JLESS_LONG -> asm.jLess(
                origCode[pos + regOff].toInt() and 0xff,
                origCode[pos + regOff + 1].toInt() and 0xff,
                target,
            )
            OP_JLESS_EQUAL, OP_JLESS_EQUAL_LONG -> asm.jLessEqual(
                origCode[pos + regOff].toInt() and 0xff,
                origCode[pos + regOff + 1].toInt() and 0xff,
                target,
            )
            OP_JGREATER, OP_JGREATER_LONG -> asm.jGreater(
                origCode[pos + regOff].toInt() and 0xff,
                origCode[pos + regOff + 1].toInt() and 0xff,
                target,
            )
            OP_JGREATER_EQUAL, OP_JGREATER_EQUAL_LONG -> asm.jGreaterEqual(
                origCode[pos + regOff].toInt() and 0xff,
                origCode[pos + regOff + 1].toInt() and 0xff,
                target,
            )
            OP_JEQUAL, OP_JEQUAL_LONG -> asm.jEqual(
                origCode[pos + regOff].toInt() and 0xff,
                origCode[pos + regOff + 1].toInt() and 0xff,
                target,
            )
            OP_JNOT_EQUAL, OP_JNOT_EQUAL_LONG -> asm.jNotEqual(
                origCode[pos + regOff].toInt() and 0xff,
                origCode[pos + regOff + 1].toInt() and 0xff,
                target,
            )
            OP_JSTRICT_EQUAL, OP_JSTRICT_EQUAL_LONG -> asm.jStrictEqual(
                origCode[pos + regOff].toInt() and 0xff,
                origCode[pos + regOff + 1].toInt() and 0xff,
                target,
            )
            OP_JSTRICT_NOT_EQUAL, OP_JSTRICT_NOT_EQUAL_LONG -> asm.jStrictNotEqual(
                origCode[pos + regOff].toInt() and 0xff,
                origCode[pos + regOff + 1].toInt() and 0xff,
                target,
            )
            else -> error("Unsupported jump opcode 0x${(op.toInt() and 0xff).toString(16)} at +$pos.")
        }
    }

    private fun collectInsnPcs(code: ByteArray): IntArray {
        val pcs = ArrayList<Int>(code.size / 3 + 1)
        var pos = 0
        while (pos < code.size) {
            pcs.add(pos)
            pos += HbcOpcodes.stepInstruction(code, pos, code.size)
        }
        return pcs.toIntArray()
    }

    private fun findEnvSlotBeforeGetById(code: ByteArray, envLevel: Int, targetStringId: Int): Int {
        var pos = 0
        var envReg = -1
        var lastReg = -1
        var lastSlot = -1
        while (pos < code.size) {
            val op = code[pos]
            val len = HbcOpcodes.stepInstruction(code, pos, code.size)
            if (op == OP_GET_ENVIRONMENT) {
                val dst = code[pos + 1].toInt() and 0xff
                val lvl = code[pos + 2].toInt() and 0xff
                if (lvl == envLevel) envReg = dst
            } else {
                val load = HbcDecoder.decodeLoadFromEnvironment(code, pos)
                if (load != null && load.envReg == envReg) {
                    lastReg = load.dstReg
                    lastSlot = load.slot
                }
            }
            val g = HbcDecoder.decodeGetById(code, pos)
            if (g != null && g.stringId == targetStringId && g.objReg == lastReg && lastSlot >= 0) {
                return lastSlot
            }
            pos += len
        }
        return -1
    }

    private fun findStoredEnvSlotAfterGetById(code: ByteArray, targetStringId: Int): Int {
        var pos = 0
        var targetReg = -1
        while (pos < code.size) {
            val op = code[pos]
            val len = HbcOpcodes.stepInstruction(code, pos, code.size)
            val g = HbcDecoder.decodeGetById(code, pos)
            if (g != null && g.stringId == targetStringId && targetReg < 0) {
                targetReg = g.dstReg
            } else if (targetReg >= 0 && (op == OP_STORE_TO_ENVIRONMENT || op == OP_STORE_TO_ENVIRONMENT_L)) {
                val valReg = code[pos + if (op == OP_STORE_TO_ENVIRONMENT) 3 else 4].toInt() and 0xff
                if (valReg == targetReg) {
                    return if (op == OP_STORE_TO_ENVIRONMENT) {
                        code[pos + 2].toInt() and 0xff
                    } else {
                        HbcOpcodes.readU16Le(code, pos + 2)
                    }
                }
            }
            pos += len
        }
        return -1
    }
}
