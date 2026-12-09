// patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/shared/hermes/Wave4Phase2Rewriter.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Wave-4 Phase 2 Hermes rewriters (Anti-unsend, Copy text, Avatar save, Volume zoom & self-timer)

package io.github.ryuuseiakira.locket.patches.shared.hermes

import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcDocument.Companion.FLAG_HAS_DEBUG_INFO
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcDocument.Companion.MAX_SMALL_FRAME_SIZE
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.CALL2_OUTGOING_SLOTS
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.CALL_HEADER_SLOTS
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_CALL2
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_CALL3
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_CREATE_CLOSURE
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_CREATE_CLOSURE_LONG_INDEX
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_CREATE_GENERATOR
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_CREATE_GENERATOR_CLOSURE
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_CREATE_GENERATOR_CLOSURE_LONG_INDEX
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_CREATE_GENERATOR_LONG_INDEX
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_GET_BY_ID
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_GET_BY_ID_LONG
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_GET_BY_ID_SHORT
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_GET_ENVIRONMENT
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_JMP_LONG
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_CONST_NULL
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_CONST_TRUE
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_CONST_UNDEFINED
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_FROM_ENVIRONMENT
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_FROM_ENVIRONMENT_L
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_PUT_NEW_OWN_BY_ID
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_PUT_NEW_OWN_BY_ID_LONG
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_PUT_NEW_OWN_BY_ID_SHORT
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_RET
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_STORE_TO_ENVIRONMENT
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_STORE_TO_ENVIRONMENT_L

/**
 * Hermes HBC v96 rewriters for Wave-4 Phase 2 features:
 * - [applyAntiUnsend]: preserves remote-unsent DM messages in `conversationsStateReducer`'s two
 *   `deletedMessageUids` closures and soft-deleted Group Chat rows in SQLite `pageMessages` + its
 *   row mapper, optionally prefixing `[unsent] ` via `RNFBConfigModule["deletedAt"]`.
 * - [applyCopyText]: attaches live long-press copy (`VolumeKeyModule.addListener("locket:copy:...")`)
 *   to `DynamicAnimatedText` (used exclusively by `Caption`), tags interactive `OverlayItem` renders
 *   via `toBeShowedOnCaptionsSheet` -> `Caption` -> `DynamicAnimatedText` so Captions-sheet /
 *   `NowPlayingButton` / Post-Capture carousel pills skip `onLongPress` and never swallow short taps,
 *   and extends `getBodyText` for group moment captions.
 * - [applyAvatarSave]: wraps `AvatarV2InnerCircle`'s `profile_picture_url` `FastImage` element in
 *   a passive `<View onTouchStart=...>` -> `VolumeKeyModule.addListener("locket:avatar:<url>")`
 *   paired with `MainActivity.dispatchTouchEvent` hold-and-cancel tracking so short taps on parent
 *   buttons (Settings avatar, friend cells, chat headers) are never stolen.
 * - [applyVolumeZoomAndTimer]: extends `useVolumeKeys` listener + `Home`'s volume `onPress` for
 *   live Volume Zoom (custom stops / smooth ±0.5x) and live timer config sync, and relocates
 *   `Home`'s capture wrapper (`fn#52298`) for 3/5/10 s self-timer countdown with re-tap cancel.
 */
internal object Wave4Phase2Rewriter {

    private const val CALL3_OUTGOING_SLOTS = CALL_HEADER_SLOTS + 3 // 9 slots
    private const val CALL4_OUTGOING_SLOTS = CALL_HEADER_SLOTS + 4 // 10 slots

    // =========================================================================
    // 1. ANTI-UNSEND
    // =========================================================================

    fun applyAntiUnsend(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.AntiUnsend,
    ): RelocationResult {
        val sites = ArrayList<AppliedSite>(7)
        sites.addAll(patchConversationsProviderAuthSync(doc, stringIds, mutation).sites)
        sites.addAll(patchDmAntiUnsendPipeline(doc, stringIds, mutation).sites)
        sites.addAll(patchGroupPageMessages(doc, stringIds, mutation).sites)
        return RelocationResult(sites)
    }

    /**
     * Captures `authUserId` inside `ConversationsProvider` (`fn#44936`) onto
     * `globalThis.deletedMessageUids.authUserId` so 1-on-1 DM vault caching only stores
     * incoming messages from the other person and never caches or restores your own messages.
     */
    private fun patchConversationsProviderAuthSync(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.AntiUnsend,
    ): RelocationResult {
        val provider = RNFBConfigGuardRewriter.findUniqueTarget(
            doc = doc,
            stringIds = stringIds,
            functionName = "ConversationsProvider",
            requiredStrings = listOf("useAuthState", "authUserId", "conversations"),
        )
        require(!provider.overflowed) { "ConversationsProvider fn#${provider.index} uses overflowed header." }
        require((provider.flags and FLAG_HAS_DEBUG_INFO) == 0) {
            "ConversationsProvider fn#${provider.index} carries debug info."
        }
        val origCode = doc.copySlice(provider.codeOffset, provider.codeSize)
        val authUserIdId = stringIds.getValue("authUserId")
        val deletedUidsId = stringIds.getValue("deletedMessageUids")

        // Find `GetById authReg, ..., 'authUserId'` followed by `StoreToEnvironment ..., authReg`.
        var pos = 0
        var authReg = -1
        var insertPc = -1
        while (pos < origCode.size) {
            val op = origCode[pos]
            val len = HbcOpcodes.stepInstruction(origCode, pos, origCode.size)
            val sid = readGetByIdStringId(origCode, pos)
            if (sid == authUserIdId && authReg < 0) {
                authReg = origCode[pos + 1].toInt() and 0xff
            } else if (authReg >= 0 && insertPc < 0) {
                val se = HbcDecoder.decodeStoreEnv(origCode, pos)
                if (se != null && se.valReg == authReg) {
                    insertPc = pos + len
                    break
                }
            }
            pos += len
        }
        require(authReg >= 0 && insertPc > 0) {
            "Could not locate authUserId StoreToEnvironment anchor in ConversationsProvider fn#${provider.index}."
        }

        val excHandlers = HbcRelocator.readExceptionHandlers(doc, provider)
        val dead = MomentSaveShareRewriter.findDeadLowRegisters(
            code = origCode,
            atPc = insertPc,
            frameSize = provider.frameSize,
            exclude = setOf(authReg),
            count = 3,
            exceptionHandlers = excHandlers,
        )
        val (s0, s1, s2) = Triple(dead[0], dead[1], dead[2])

        val placeholderJmp = byteArrayOf(OP_JMP_LONG, 0, 0, 0, 0)
        val inserted = HbcRelocator.insertAndAdjustJumpsWithMap(
            origCode = origCode,
            insertOff = insertPc,
            insertedBlock = placeholderJmp,
            label = "${mutation.label}:authSync",
        )
        val newBody = inserted.code
        val jmpSitePc = inserted.insertedAtPc
        val resumePc = inserted.origToNewPc.getValue(insertPc)

        val baseCache = maxOf(provider.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(newBody)) + 1
        val asm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = newBody.size + 64)
        asm.emitRaw(newBody)

        val trampStartPc = asm.pc
        val lblHaveVault = asm.createLabel("authHaveVault")
        asm.getGlobalObject(s0)
        asm.loadConstString(s1, deletedUidsId)
        asm.getByVal(s2, s0, s1)
        asm.jmpTrue(s2, lblHaveVault)
        asm.newObject(s2)
        asm.putByVal(s0, s1, s2)
        asm.bind(lblHaveVault)
        asm.loadConstString(s1, authUserIdId)
        asm.putByVal(s2, s1, authReg)
        val backJmpPc = asm.pc
        asm.emitByte(OP_JMP_LONG)
        asm.emitI32Le(resumePc - backJmpPc)

        val finalCode = asm.finish()
        HbcOpcodes.writeU32Le(finalCode, jmpSitePc + 1, (trampStartPc - jmpSitePc).toLong() and 0xffffffffL)

        return HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = provider,
            newCode = finalCode,
            newFrameSize = provider.frameSize,
            newHighestReadCacheIndex = maxOf(provider.highestReadCacheIndex, asm.highestReadCacheIndex),
            siteLabel = "${mutation.label}:authSync",
            exceptionHandlerMap = inserted.origToNewPc,
            exceptionHandlerEndMap = inserted.origEndToNewPc,
        )
    }

    /**
     * Rewrites the 1-on-1 DM anti-unsend pipeline:
     * 1. Turns `deletedMessageUids` closure #0 (`fn#44907`) into a multi-mode persistence hub
     *    (`param1 = string uid` for live unsends; `1` = syncMessages vault detect/cache/rehydrate;
     *    `2` = deleteMessage/start self-delete purge; `3` = modifyConversations preview capture/keep;
     *    `5` = active convUid sync).
     * 2. Delegates `deletedMessageUids` closure #1 (`fn#44909`) directly to closure #0.
     * 3. Hooks `conversationsStateReducer` (`fn#44894`) at `deleteMessage/start`, `syncMessages`
     *    entry, and `syncMessages` post-push (preserving `frameSize = 24` and composing cleanly with
     *    `ExactTimestamps` on `sendReply`).
     * 4. Hooks `modifyConversations` inner closure (`fn#44895`) to capture incoming `latestMessage`
     *    previews in Full Vault mode and keep inbox previews for saved unsent DMs across restarts.
     */
    private fun patchDmAntiUnsendPipeline(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.AntiUnsend,
    ): RelocationResult {
        val reducer = RNFBConfigGuardRewriter.findUniqueTarget(
            doc = doc,
            stringIds = stringIds,
            functionName = "conversationsStateReducer",
            requiredStrings = listOf("deletedMessageUids", "showsTimestamp", "pendingDeletions"),
        )
        require(!reducer.overflowed) { "conversationsStateReducer fn#${reducer.index} uses overflowed header." }
        require((reducer.flags and FLAG_HAS_DEBUG_INFO) == 0) {
            "conversationsStateReducer fn#${reducer.index} carries debug info."
        }
        val reducerCode = doc.copySlice(reducer.codeOffset, reducer.codeSize)
        val findIndexId = stringIds.getValue("findIndex")
        val spliceId = stringIds.getValue("splice")
        val latestMsgId = stringIds.getValue("latestMessage")
        val isReadId = stringIds.getValue("isRead")

        val allReducerClosures = collectCreateClosureTargets(reducerCode).distinct().map { doc.readFunctionMeta(it) }
        val spliceTargets = allReducerClosures.filter { fn ->
            fn.paramCount == 2 &&
                HbcDecoder.containsAllStringRefs(doc, fn, listOf(findIndexId, spliceId))
        }
        require(spliceTargets.size == 2) {
            "Expected 2 deletedMessageUids splice closures inside conversationsStateReducer, found ${spliceTargets.size}."
        }
        val hubFn = spliceTargets[0]
        val delegateFn = spliceTargets[1]

        val modifyConvCandidates = allReducerClosures.filter { fn ->
            fn.paramCount == 2 &&
                HbcDecoder.containsAllStringRefs(doc, fn, listOf(latestMsgId, isReadId))
        }
        require(modifyConvCandidates.size == 1) {
            "Expected 1 modifyConversations closure inside conversationsStateReducer, found ${modifyConvCandidates.size}."
        }
        val modifyConvFn = modifyConvCandidates.single()

        val sites = ArrayList<AppliedSite>(4)
        sites.addAll(patchDmAntiUnsendHub(doc, stringIds, hubFn, mutation).sites)
        sites.addAll(patchDmClosureDelegate(doc, delegateFn, hubFn.index, mutation).sites)
        sites.addAll(patchDmModifyConversationsClosure(doc, modifyConvFn, hubFn.index, mutation).sites)
        sites.addAll(patchDmReducerHooks(doc, stringIds, reducer, hubFn.index, mutation).sites)
        return RelocationResult(sites)
    }

    private fun patchDmAntiUnsendHub(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        orig: FunctionMeta,
        mutation: HermesMutation.AntiUnsend,
    ): RelocationResult {
        require(!orig.overflowed) { "DM anti-unsend hub fn#${orig.index} uses overflowed header." }
        require((orig.flags and FLAG_HAS_DEBUG_INFO) == 0) { "DM anti-unsend hub fn#${orig.index} carries debug info." }
        val origCode = doc.copySlice(orig.codeOffset, orig.codeSize)
        val predFuncIdx = collectCreateClosureTargets(origCode).singleOrNull()
            ?: throw IllegalArgumentException("Expected 1 findIndex predicate closure in DM unsend fn#${orig.index}.")
        val messagesEnvSlot = findFirstEnv0LoadSlot(origCode)

        val numberWordId = stringIds.getValue("number")
        val stringWordId = stringIds.getValue("string")
        val deletedUidsId = stringIds.getValue("deletedMessageUids")
        val authUserIdId = stringIds.getValue("authUserId")
        val conversationsId = stringIds.getValue("conversations")
        val messagesId = stringIds.getValue("messages")
        val pendingDelId = stringIds.getValue("pendingDeletions")
        val latestMsgId = stringIds.getValue("latestMessage")
        val fromSnapId = stringIds.getValue("fromSnapshot")
        val oldestTsId = stringIds.getValue("snapshotWindowOldestTimestamp")
        val uidId = stringIds.getValue("uid")
        val senderId = stringIds.getValue("sender")
        val bodyId = stringIds.getValue("body")
        val createdAtId = stringIds.getValue("createdAt")
        val reactionsId = stringIds.getValue("reactions")
        val findIndexId = stringIds.getValue("findIndex")
        val spliceId = stringIds.getValue("splice")
        val pushId = stringIds.getValue("push")
        val sliceId = stringIds.getValue("slice")
        val lengthId = stringIds.getValue("length")
        val startsWithId = stringIds.getValue("startsWith")
        val objectId = stringIds.getValue("Object")
        val assignId = stringIds.getValue("assign")
        val dateId = stringIds.getValue("Date")
        val nowId = stringIds.getValue("now")
        val opId = stringIds.getValue("op")
        val cId = stringIds.getValue("c")
        val mId = stringIds.getValue("m")
        val uId = stringIds.getValue("u")
        val tId = stringIds.getValue("t")
        val dId = stringIds.getValue("d")
        val sId = stringIds.getValue("s")
        val idId = stringIds.getValue("id")
        val listId = stringIds.getValue("list")
        val dataId = stringIds.getValue("data")
        val colonId = stringIds.getValue(":")

        val badgeKeyId = stringIds.getValue(mutation.badgeValueKey)
        val modeKeyId = stringIds.getValue(mutation.modeValueKey)
        val ttlKeyId = stringIds.getValue(mutation.retentionValueKey)
        val vaultKeyId = stringIds.getValue(mutation.vaultDataKey)
        val defaultRetentionMs = mutation.defaultRetentionHours.toDouble() * 3_600_000.0

        // Registers r0..r21 + max outgoing call slots.
        val newFrameSize = maxOf(
            orig.frameSize,
            22 + maxOf(CALL3_OUTGOING_SLOTS, HbcOpcodes.maxFixedCallOutgoingSlots(origCode)),
        )
        val baseCache = maxOf(orig.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(origCode)) + 1
        val asm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = origCode.size + 1800)
        val extraHandlers = ArrayList<Triple<Int, Int, Int>>(4)

        val lblLiveUnsend = asm.createLabel("hubLiveUnsend")
        val lblOrigStock = asm.createLabel("hubOrigStock")
        val lblRetUndef = asm.createLabel("hubRetUndef")
        val lblModeSync = asm.createLabel("hubModeSync")
        val lblModeDelete = asm.createLabel("hubModeDelete")
        val lblModePreview = asm.createLabel("hubModePreview")
        val lblModeSetConv = asm.createLabel("hubModeSetConv")

        // Dispatch on typeof param1 === "number":
        //   5 -> setActiveConvUid(convUid)
        //   1 -> syncMessagesVault(action, state)
        //   2 -> selfDeletePurge(convUid, msgUid)
        //   3 -> modifyConversationsPreview(changedConv, state)
        //   else (string uid) -> live unsend handler
        asm.loadParam(0, 1)
        asm.typeOf(1, 0)
        asm.loadConstString(2, numberWordId)
        asm.jStrictNotEqual(1, 2, lblLiveUnsend)

        asm.loadConstInt(2, 5)
        asm.jStrictEqual(0, 2, lblModeSetConv)
        asm.loadConstInt(2, 1)
        asm.jStrictEqual(0, 2, lblModeSync)
        asm.loadConstInt(2, 2)
        asm.jStrictEqual(0, 2, lblModeDelete)
        asm.loadConstInt(2, 3)
        asm.jStrictEqual(0, 2, lblModePreview)
        asm.jmp(lblRetUndef)

        // -----------------------------------------------------------------
        // MODE 5: setActiveConvUid(convUid) — fastest path, sets V.c = p2
        // -----------------------------------------------------------------
        asm.bind(lblModeSetConv)
        val lblM5HaveV = asm.createLabel("m5HaveV")
        asm.getGlobalObject(3)
        asm.loadConstString(4, deletedUidsId)
        asm.getByVal(5, 3, 4)
        asm.jmpTrue(5, lblM5HaveV)
        asm.newObject(5)
        asm.putByVal(3, 4, 5)
        asm.bind(lblM5HaveV)
        asm.loadParam(6, 2)
        asm.loadConstString(4, cId)
        asm.putByVal(5, 4, 6)
        asm.jmp(lblRetUndef)

        // -----------------------------------------------------------------
        // LIVE UNSEND (param1 = string uid from deletedMessageUids.forEach)
        // -----------------------------------------------------------------
        asm.bind(lblLiveUnsend)
        val lblLiveActive = asm.createLabel("liveActive")
        RNFBConfigGuardRewriter.emitCachedConfigCheck(
            asm = asm,
            doc = doc,
            stringIds = stringIds,
            r0 = 0,
            r1 = 1,
            r2 = 2,
            configKeyId = stringIds.getValue(mutation.configKey),
            onTrue = lblLiveActive,
            onFalse = lblOrigStock,
        )

        asm.bind(lblLiveActive)
        // r1 = cfg constants (preserved in r10)
        asm.mov(10, 1)
        // Create child env r4 with param1 (uid) in slot 0 for findIndex predicate.
        asm.createEnvironment(4)
        asm.loadParam(5, 1)
        asm.storeToEnv(4, 0, 5)
        // r5 = env[0][messagesEnvSlot] (messages array)
        asm.getEnvironment(3, 0)
        asm.loadFromEnv(5, 3, messagesEnvSlot)
        // r6 = messages.findIndex(pred)
        asm.getById(6, 5, findIndexId)
        asm.createClosure(7, 4, predFuncIdx)
        asm.call2(6, 6, 5, 7)
        asm.loadConstInt(7, -1)
        asm.jStrictEqual(6, 7, lblRetUndef)
        // r7 = messages[r6] (keep in place — do NOT splice!)
        asm.getByVal(7, 5, 6)
        asm.jmpFalse(7, lblRetUndef)

        // r8 = badge string, r11 = modeCode (0=memory, 1=live_unsent, 2=vault)
        emitReadBadgeStringPreserve(asm, stringIds, rConst = 10, rDst = 8, rTmp0 = 2, rTmp1 = 3, badgeKeyId = badgeKeyId, defaultShowBadge = mutation.showBadge)
        emitReadModeCode(asm, stringIds, rConst = 10, rDst = 11, rTmp0 = 2, rTmp1 = 3, modeKeyId = modeKeyId, defaultMode = mutation.defaultModeCode)

        // If mode >= 1, persist clean unbadged message into V.data[convUid] and bridge to native.
        val lblLiveBadgeOnly = asm.createLabel("liveBadgeOnly")
        asm.loadConstInt(2, 1)
        asm.jLess(11, 2, lblLiveBadgeOnly)

        extraHandlers.add(
            emitEnsureUnsendVault(asm, stringIds, rConst = 10, rVault = 12, rT0 = 2, rT1 = 3, rT2 = 4, vaultKeyId = vaultKeyId),
        )
        // r13 = V.c (convUid)
        asm.getById(13, 12, cId)
        asm.jmpFalse(13, lblLiveBadgeOnly)
        // Skip own messages: if (V.authUserId && msg.sender === V.authUserId) skip persist
        val lblLivePersistOk = asm.createLabel("livePersistOk")
        asm.getById(2, 12, authUserIdId)
        asm.jmpFalse(2, lblLivePersistOk)
        asm.getById(3, 7, senderId)
        asm.jStrictEqual(2, 3, lblLiveBadgeOnly)
        asm.bind(lblLivePersistOk)

        // r14 = Object.assign({}, msg)
        asm.getGlobalObject(2)
        asm.getById(3, 2, objectId)
        asm.getById(4, 3, assignId)
        asm.newObject(14)
        asm.call3(14, 4, 3, 14, 7)

        // Strip badge prefix from r14.body if already prefixed so disk copy is always clean.
        val lblCleanBodyDone = asm.createLabel("liveCleanDone")
        asm.jmpFalse(8, lblCleanBodyDone)
        asm.getById(9, 14, bodyId)
        asm.typeOf(2, 9)
        asm.loadConstString(3, stringWordId)
        asm.jStrictNotEqual(2, 3, lblCleanBodyDone)
        asm.getById(2, 9, startsWithId)
        asm.call2(2, 2, 9, 8)
        asm.jmpFalse(2, lblCleanBodyDone)
        asm.getById(2, 9, sliceId)
        asm.getById(3, 8, lengthId)
        asm.call2(9, 2, 9, 3)
        asm.loadConstString(2, bodyId)
        asm.putByVal(14, 2, 9)
        asm.bind(lblCleanBodyDone)

        // r15 = Date.now()
        asm.getGlobalObject(2)
        asm.getById(3, 2, dateId)
        asm.getById(4, 3, nowId)
        asm.call1(15, 4, 3)

        // Upsert { m: r14, u: true, t: r15 } into V.data[r13]
        asm.getById(16, 12, dataId)
        asm.getByVal(17, 16, 13)
        val lblLiveHaveList = asm.createLabel("liveHaveList")
        asm.jmpTrue(17, lblLiveHaveList)
        asm.newArray(17, 0)
        asm.putByVal(16, 13, 17)
        asm.bind(lblLiveHaveList)

        asm.getById(18, 14, uidId) // r18 = clean.uid
        asm.loadConstInt(19, 0)    // i = 0
        asm.getById(20, 17, lengthId)
        val lblLiveLoop = asm.createLabel("liveLoop")
        val lblLiveNotFound = asm.createLabel("liveNotFound")
        val lblLiveUpsertDone = asm.createLabel("liveUpsertDone")
        asm.bind(lblLiveLoop)
        asm.jGreaterEqual(19, 20, lblLiveNotFound)
        asm.getByVal(21, 17, 19)
        val lblLiveNext = asm.createLabel("liveNext")
        asm.jmpFalse(21, lblLiveNext)
        asm.getById(2, 21, mId)
        asm.jmpFalse(2, lblLiveNext)
        asm.getById(3, 2, uidId)
        asm.jStrictNotEqual(3, 18, lblLiveNext)
        // Update existing entry in place
        asm.loadConstString(2, mId)
        asm.putByVal(21, 2, 14)
        asm.loadConstString(2, uId)
        asm.loadConstOp(HbcOpcodes.OP_LOAD_CONST_TRUE, 3)
        asm.putByVal(21, 2, 3)
        asm.loadConstString(2, tId)
        asm.putByVal(21, 2, 15)
        asm.jmp(lblLiveUpsertDone)
        asm.bind(lblLiveNext)
        asm.loadConstInt(2, 1)
        asm.add(19, 19, 2)
        asm.jmp(lblLiveLoop)

        asm.bind(lblLiveNotFound)
        asm.newObject(21)
        asm.putNewOwnById(21, 14, mId)
        asm.loadConstOp(HbcOpcodes.OP_LOAD_CONST_TRUE, 2)
        asm.putNewOwnById(21, 2, uId)
        asm.putNewOwnById(21, 15, tId)
        asm.getById(2, 17, pushId)
        asm.call2(2, 2, 17, 21)

        asm.bind(lblLiveUpsertDone)
        // Send bridge payload { op: "u", c: convUid, m: clean, t: now }
        asm.newObject(18)
        asm.loadConstString(2, uId)
        asm.putNewOwnById(18, 2, opId)
        asm.putNewOwnById(18, 13, cId)
        asm.putNewOwnById(18, 14, mId)
        asm.putNewOwnById(18, 15, tId)
        emitSendUnsendBridge(asm, doc, stringIds, rPayload = 18, rT0 = 2, rT1 = 3, rT2 = 4, rT3 = 6)

        // Apply [unsent] badge to live in-memory r7.body
        asm.bind(lblLiveBadgeOnly)
        asm.jmpFalse(8, lblRetUndef)
        asm.getById(9, 7, bodyId)
        asm.typeOf(2, 9)
        asm.loadConstString(3, stringWordId)
        asm.jStrictNotEqual(2, 3, lblRetUndef)
        asm.getById(2, 9, startsWithId)
        asm.call2(2, 2, 9, 8)
        asm.jmpTrue(2, lblRetUndef)
        asm.add(9, 8, 9)
        asm.loadConstString(2, bodyId)
        asm.putByVal(7, 2, 9)
        asm.jmp(lblRetUndef)

        // -----------------------------------------------------------------
        // MODE 2: selfDeletePurge(convUid=p2, msgUid=p3)
        // -----------------------------------------------------------------
        asm.bind(lblModeDelete)
        val lblDelActive = asm.createLabel("delActive")
        RNFBConfigGuardRewriter.emitCachedConfigCheck(
            asm = asm,
            doc = doc,
            stringIds = stringIds,
            r0 = 0,
            r1 = 10,
            r2 = 2,
            configKeyId = stringIds.getValue(mutation.configKey),
            onTrue = lblDelActive,
            onFalse = lblRetUndef,
        )
        asm.bind(lblDelActive)
        emitReadModeCode(asm, stringIds, rConst = 10, rDst = 11, rTmp0 = 2, rTmp1 = 3, modeKeyId = modeKeyId, defaultMode = mutation.defaultModeCode)
        asm.loadConstInt(2, 1)
        asm.jLess(11, 2, lblRetUndef)
        asm.loadParam(13, 2) // convUid
        asm.loadParam(14, 3) // msgUid
        asm.jmpFalse(13, lblRetUndef)
        asm.jmpFalse(14, lblRetUndef)
        extraHandlers.add(
            emitEnsureUnsendVault(asm, stringIds, rConst = 10, rVault = 12, rT0 = 2, rT1 = 3, rT2 = 4, vaultKeyId = vaultKeyId),
        )
        asm.getById(15, 12, dataId)
        asm.getByVal(16, 15, 13)
        val lblDelBridge = asm.createLabel("delBridge")
        asm.jmpFalse(16, lblDelBridge)
        // Backward loop splice matching entries from V.data[convUid]
        asm.getById(17, 16, lengthId)
        asm.loadConstInt(2, 1)
        asm.sub(17, 17, 2)
        val lblDelLoop = asm.createLabel("delLoop")
        asm.bind(lblDelLoop)
        asm.loadConstInt(2, 0)
        asm.jLess(17, 2, lblDelBridge)
        asm.getByVal(18, 16, 17)
        val lblDelNext = asm.createLabel("delNext")
        asm.jmpFalse(18, lblDelNext)
        asm.getById(2, 18, mId)
        asm.jmpFalse(2, lblDelNext)
        asm.getById(3, 2, uidId)
        asm.jStrictNotEqual(3, 14, lblDelNext)
        asm.getById(2, 16, spliceId)
        asm.loadConstInt(3, 1)
        asm.call3(2, 2, 16, 17, 3)
        asm.bind(lblDelNext)
        asm.loadConstInt(2, 1)
        asm.sub(17, 17, 2)
        asm.jmp(lblDelLoop)

        asm.bind(lblDelBridge)
        asm.newObject(18)
        asm.loadConstString(2, dId)
        asm.putNewOwnById(18, 2, opId)
        asm.putNewOwnById(18, 13, cId)
        asm.putNewOwnById(18, 14, idId)
        emitSendUnsendBridge(asm, doc, stringIds, rPayload = 18, rT0 = 2, rT1 = 3, rT2 = 4, rT3 = 6)
        asm.jmp(lblRetUndef)

        // -----------------------------------------------------------------
        // MODE 1: syncMessagesVault(action=p2, state=p3)
        // -----------------------------------------------------------------
        asm.bind(lblModeSync)
        val lblSyncActive = asm.createLabel("syncActive")
        RNFBConfigGuardRewriter.emitCachedConfigCheck(
            asm = asm,
            doc = doc,
            stringIds = stringIds,
            r0 = 0,
            r1 = 10,
            r2 = 2,
            configKeyId = stringIds.getValue(mutation.configKey),
            onTrue = lblSyncActive,
            onFalse = lblRetUndef,
        )
        asm.bind(lblSyncActive)
        // r10 = cfg; r11 = mode; r9 = ttlMs; r8 = badge
        emitReadModeCode(asm, stringIds, rConst = 10, rDst = 11, rTmp0 = 2, rTmp1 = 3, modeKeyId = modeKeyId, defaultMode = mutation.defaultModeCode)
        asm.loadConstInt(2, 1)
        asm.jLess(11, 2, lblRetUndef)
        emitReadRetentionMs(asm, stringIds, rConst = 10, rDst = 9, rTmp0 = 2, rTmp1 = 3, ttlKeyId = ttlKeyId, defaultRetentionMs = defaultRetentionMs)
        emitReadBadgeStringPreserve(asm, stringIds, rConst = 10, rDst = 8, rTmp0 = 2, rTmp1 = 3, badgeKeyId = badgeKeyId, defaultShowBadge = mutation.showBadge)
        extraHandlers.add(
            emitEnsureUnsendVault(asm, stringIds, rConst = 10, rVault = 12, rT0 = 2, rT1 = 3, rT2 = 4, vaultKeyId = vaultKeyId),
        )

        // r5 = action, r6 = state, r13 = convUid, r14 = conv, r15 = conv.messages
        asm.loadParam(5, 2)
        asm.loadParam(6, 3)
        asm.jmpFalse(5, lblRetUndef)
        asm.jmpFalse(6, lblRetUndef)
        asm.getById(13, 5, uidId)
        asm.jmpFalse(13, lblRetUndef)
        asm.getById(2, 6, conversationsId)
        asm.jmpFalse(2, lblRetUndef)
        asm.getByVal(14, 2, 13)
        asm.jmpFalse(14, lblRetUndef)
        asm.getById(15, 14, messagesId)
        asm.jmpFalse(15, lblRetUndef)

        // r16 = V.data[convUid] (create [] if missing)
        asm.getById(2, 12, dataId)
        asm.getByVal(16, 2, 13)
        val lblSyncHaveList = asm.createLabel("syncHaveList")
        asm.jmpTrue(16, lblSyncHaveList)
        asm.newArray(16, 0)
        asm.putByVal(2, 13, 16)
        asm.bind(lblSyncHaveList)

        // r17 = Date.now(), r7 = V.authUserId
        asm.getGlobalObject(2)
        asm.getById(3, 2, dateId)
        asm.getById(4, 3, nowId)
        asm.call1(17, 4, 3)
        asm.getById(7, 12, authUserIdId)

        // Step B (Full Vault mode === 2 && action.fromSnapshot === true):
        //   B1) Detect cached friend messages missing from snapshot -> promote to u=true & bridge op="u"
        //   B2) Cache newly seen incoming friend messages -> bridge op="s"
        val lblSyncRehydrate = asm.createLabel("syncRehydrate")
        asm.loadConstInt(2, 2)
        asm.jStrictNotEqual(11, 2, lblSyncRehydrate)
        asm.getById(2, 5, fromSnapId)
        asm.jmpFalse(2, lblSyncRehydrate)

        // r18 = action.messages (snap), r19 = snap.length
        asm.getById(18, 5, messagesId)
        asm.jmpFalse(18, lblSyncRehydrate)
        asm.getById(19, 18, lengthId)

        // --- Step B1: Offline unsend detection ---
        asm.loadConstInt(20, 0) // i = 0
        val lblB1Loop = asm.createLabel("b1Loop")
        val lblB1Done = asm.createLabel("b1Done")
        asm.bind(lblB1Loop)
        asm.getById(2, 16, lengthId)
        asm.jGreaterEqual(20, 2, lblB1Done)
        asm.getByVal(21, 16, 20) // e = list[i]
        val lblB1Next = asm.createLabel("b1Next")
        asm.jmpFalse(21, lblB1Next)
        asm.getById(2, 21, uId)
        asm.jmpTrue(2, lblB1Next) // already unsent
        asm.getById(0, 21, mId)   // r0 = em = e.m
        asm.jmpFalse(0, lblB1Next)
        asm.getById(1, 0, uidId)  // r1 = em.uid
        asm.jmpFalse(1, lblB1Next)
        // Skip own messages
        val lblB1CheckWin = asm.createLabel("b1CheckWin")
        asm.jmpFalse(7, lblB1CheckWin)
        asm.getById(2, 0, senderId)
        asm.jStrictEqual(2, 7, lblB1Next)
        asm.bind(lblB1CheckWin)
        // Window guard: if (snapLen >= 45 && oldestTs > 0 && em.createdAt <= oldestTs) continue
        val lblB1CheckPending = asm.createLabel("b1CheckPending")
        asm.loadConstInt(2, 45)
        asm.jLess(19, 2, lblB1CheckPending)
        asm.getById(2, 14, oldestTsId)
        asm.jmpFalse(2, lblB1CheckPending)
        asm.getById(3, 0, createdAtId)
        asm.jLessEqual(3, 2, lblB1Next)
        asm.bind(lblB1CheckPending)
        // Skip if in state.pendingDeletions[em.uid]
        asm.getById(2, 6, pendingDelId)
        val lblB1SearchSnap = asm.createLabel("b1SearchSnap")
        asm.jmpFalse(2, lblB1SearchSnap)
        asm.getByVal(3, 2, 1)
        asm.jmpTrue(3, lblB1Next)
        asm.bind(lblB1SearchSnap)
        // Search snap (j = 0 .. snapLen - 1) for uid match OR (createdAt && sender) match
        asm.loadConstInt(2, 0) // j = 0
        val lblB1SnapLoop = asm.createLabel("b1SnapLoop")
        val lblB1Promote = asm.createLabel("b1Promote")
        asm.bind(lblB1SnapLoop)
        asm.jGreaterEqual(2, 19, lblB1Promote)
        asm.getByVal(3, 18, 2) // sm = snap[j]
        val lblB1SnapNext = asm.createLabel("b1SnapNext")
        asm.jmpFalse(3, lblB1SnapNext)
        asm.getById(4, 3, uidId)
        asm.jStrictEqual(4, 1, lblB1Next) // present in snapshot -> not unsent
        // Also match synthetic preview entry (latest_message.created_at.seconds * 1000 vs toMillis())
        // by |a.createdAt - b.createdAt| < 2000 && same sender && same body.
        asm.getById(4, 3, createdAtId)
        asm.getById(10, 0, createdAtId)
        asm.sub(4, 4, 10)
        asm.loadConstInt(10, -2000)
        asm.jLessEqual(4, 10, lblB1SnapNext)
        asm.loadConstInt(10, 2000)
        asm.jGreaterEqual(4, 10, lblB1SnapNext)
        asm.getById(4, 3, senderId)
        asm.getById(10, 0, senderId)
        asm.jStrictNotEqual(4, 10, lblB1SnapNext)
        asm.getById(4, 3, bodyId)
        asm.getById(10, 0, bodyId)
        asm.jStrictEqual(4, 10, lblB1Next)
        asm.bind(lblB1SnapNext)
        asm.loadConstInt(4, 1)
        asm.add(2, 2, 4)
        asm.jmp(lblB1SnapLoop)

        // Missing from authoritative snapshot -> promote to unsent & persist!
        asm.bind(lblB1Promote)
        asm.loadConstString(2, uId)
        asm.loadConstOp(HbcOpcodes.OP_LOAD_CONST_TRUE, 3)
        asm.putByVal(21, 2, 3)
        asm.loadConstString(2, tId)
        asm.putByVal(21, 2, 17)
        asm.newObject(10)
        asm.loadConstString(2, uId)
        asm.putNewOwnById(10, 2, opId)
        asm.putNewOwnById(10, 13, cId)
        asm.putNewOwnById(10, 0, mId)
        asm.putNewOwnById(10, 17, tId)
        emitSendUnsendBridge(asm, doc, stringIds, rPayload = 10, rT0 = 2, rT1 = 3, rT2 = 4, rT3 = 1)

        asm.bind(lblB1Next)
        asm.loadConstInt(2, 1)
        asm.add(20, 20, 2)
        asm.jmp(lblB1Loop)
        asm.bind(lblB1Done)

        // --- Step B2: Cache newly seen incoming friend messages (up to 30 per sync) ---
        asm.newArray(10, 0)    // r10 = toSync[]
        asm.loadConstInt(20, 0) // j = 0
        val lblB2Loop = asm.createLabel("b2Loop")
        val lblB2Done = asm.createLabel("b2Done")
        asm.bind(lblB2Loop)
        asm.jGreaterEqual(20, 19, lblB2Done)
        asm.getByVal(0, 18, 20) // sm = snap[j]
        val lblB2Next = asm.createLabel("b2Next")
        asm.jmpFalse(0, lblB2Next)
        asm.getById(1, 0, uidId)
        asm.jmpFalse(1, lblB2Next)
        val lblB2CheckList = asm.createLabel("b2CheckList")
        asm.jmpFalse(7, lblB2CheckList)
        asm.getById(2, 0, senderId)
        asm.jStrictEqual(2, 7, lblB2Next) // skip own sent messages
        asm.bind(lblB2CheckList)
        // Scan list (k = 0 .. list.length - 1)
        asm.loadConstInt(2, 0)
        asm.getById(21, 16, lengthId)
        val lblB2Scan = asm.createLabel("b2Scan")
        val lblB2Add = asm.createLabel("b2Add")
        asm.bind(lblB2Scan)
        asm.jGreaterEqual(2, 21, lblB2Add)
        asm.getByVal(3, 16, 2)
        val lblB2ScanNext = asm.createLabel("b2ScanNext")
        asm.jmpFalse(3, lblB2ScanNext)
        asm.getById(4, 3, mId)
        asm.jmpFalse(4, lblB2ScanNext)
        asm.getById(11, 4, uidId)
        asm.jStrictEqual(11, 1, lblB2Next) // already cached with real uid
        // Upgrade synthetic preview entry (|createdAt diff| < 2000 && same sender && same body) to real full message
        asm.getById(11, 4, createdAtId)
        asm.getById(4, 0, createdAtId)
        asm.sub(11, 11, 4)
        asm.loadConstInt(4, -2000)
        asm.jLessEqual(11, 4, lblB2ScanNext)
        asm.loadConstInt(4, 2000)
        asm.jGreaterEqual(11, 4, lblB2ScanNext)
        asm.getById(4, 3, mId)
        asm.getById(11, 4, senderId)
        asm.getById(4, 0, senderId)
        asm.jStrictNotEqual(11, 4, lblB2ScanNext)
        asm.getById(4, 3, mId)
        asm.getById(11, 4, bodyId)
        asm.getById(4, 0, bodyId)
        asm.jStrictNotEqual(11, 4, lblB2ScanNext)
        asm.loadConstString(4, mId)
        asm.putByVal(3, 4, 0)
        asm.getById(4, 10, lengthId)
        asm.loadConstInt(11, 30)
        asm.jGreaterEqual(4, 11, lblB2Next)
        asm.getById(4, 10, pushId)
        asm.call2(4, 4, 10, 0)
        asm.jmp(lblB2Next)
        asm.bind(lblB2ScanNext)
        asm.loadConstInt(4, 1)
        asm.add(2, 2, 4)
        asm.jmp(lblB2Scan)

        asm.bind(lblB2Add)
        asm.newObject(3)
        asm.putNewOwnById(3, 0, mId)
        asm.loadConstOp(HbcOpcodes.OP_LOAD_CONST_FALSE, 4)
        asm.putNewOwnById(3, 4, uId)
        asm.putNewOwnById(3, 17, tId)
        asm.getById(4, 16, pushId)
        asm.call2(4, 4, 16, 3)
        // Enforce V.data[convUid].length <= 60 (evict oldest !e.u, else index 0).
        emitCapVaultList(
            asm = asm,
            rList = 16,
            uId = uId,
            lengthId = lengthId,
            spliceId = spliceId,
            rLen = 2,
            rIdx = 3,
            rItem = 4,
            rTmp = 21,
        )
        asm.getById(4, 10, lengthId)
        asm.loadConstInt(11, 30)
        asm.jGreaterEqual(4, 11, lblB2Next)
        asm.getById(4, 10, pushId)
        asm.call2(4, 4, 10, 0)

        asm.bind(lblB2Next)
        asm.loadConstInt(2, 1)
        asm.add(20, 20, 2)
        asm.jmp(lblB2Loop)

        asm.bind(lblB2Done)
        asm.getById(2, 10, lengthId)
        asm.loadConstInt(3, 0)
        asm.jLessEqual(2, 3, lblSyncRehydrate)
        asm.newObject(21)
        asm.loadConstString(2, sId)
        asm.putNewOwnById(21, 2, opId)
        asm.putNewOwnById(21, 13, cId)
        asm.putNewOwnById(21, 10, listId)
        emitSendUnsendBridge(asm, doc, stringIds, rPayload = 21, rT0 = 2, rT1 = 3, rT2 = 4, rT3 = 1)

        // --- Step C & D: Rehydrate non-expired u===true entries into conv.messages + sync latestMessage ---
        asm.bind(lblSyncRehydrate)
        asm.loadConstInt(20, 0) // i = 0
        val lblCLoop = asm.createLabel("cLoop")
        asm.bind(lblCLoop)
        asm.getById(2, 16, lengthId)
        asm.jGreaterEqual(20, 2, lblRetUndef)
        asm.getByVal(21, 16, 20)
        val lblCNext = asm.createLabel("cNext")
        asm.jmpFalse(21, lblCNext)
        // TTL filter: if (ttl > 0 && e.t > 0 && (now - e.t) > ttl), splice entry out of V.data[convUid]
        // and re-check the same index i (equivalent to decrementing i before advancing).
        val lblCTtlOk = asm.createLabel("cTtlOk")
        asm.loadConstInt(2, 0)
        asm.jLessEqual(9, 2, lblCTtlOk)
        asm.getById(3, 21, tId)
        asm.jLessEqual(3, 2, lblCTtlOk)
        asm.sub(3, 17, 3)
        asm.jLessEqual(3, 9, lblCTtlOk)
        asm.getById(2, 16, spliceId)
        asm.loadConstInt(3, 1)
        asm.call3(2, 2, 16, 20, 3)
        asm.dec(20, 20)
        asm.jmp(lblCNext)
        asm.bind(lblCTtlOk)
        asm.getById(2, 21, uId)
        asm.jmpFalse(2, lblCNext) // only rehydrate confirmed unsent messages

        asm.getById(0, 21, mId) // r0 = em
        asm.jmpFalse(0, lblCNext)
        asm.getById(1, 0, uidId)
        asm.jmpFalse(1, lblCNext)
        // Skip if in state.pendingDeletions[em.uid]
        asm.getById(2, 6, pendingDelId)
        val lblCDedupe = asm.createLabel("cDedupe")
        asm.jmpFalse(2, lblCDedupe)
        asm.getByVal(3, 2, 1)
        asm.jmpTrue(3, lblCNext)

        // Dedupe against existing conv.messages (r15)
        asm.bind(lblCDedupe)
        asm.loadConstInt(2, 0)
        asm.getById(3, 15, lengthId)
        val lblCDedLoop = asm.createLabel("cDedLoop")
        val lblCPush = asm.createLabel("cPush")
        asm.bind(lblCDedLoop)
        asm.jGreaterEqual(2, 3, lblCPush)
        asm.getByVal(4, 15, 2)
        val lblCDedNext = asm.createLabel("cDedNext")
        asm.jmpFalse(4, lblCDedNext)
        asm.getById(10, 4, uidId)
        asm.jStrictEqual(10, 1, lblCNext) // already present in conv.messages
        asm.bind(lblCDedNext)
        asm.loadConstInt(10, 1)
        asm.add(2, 2, 10)
        asm.jmp(lblCDedLoop)

        // Clone em with dynamic [unsent] badge and push into conv.messages
        asm.bind(lblCPush)
        asm.getGlobalObject(2)
        asm.getById(3, 2, objectId)
        asm.getById(4, 3, assignId)
        asm.newObject(10)
        asm.call3(10, 4, 3, 10, 0) // r10 = clone
        val lblCBadgeDone = asm.createLabel("cBadgeDone")
        asm.jmpFalse(8, lblCBadgeDone)
        asm.getById(11, 10, bodyId)
        asm.typeOf(2, 11)
        asm.loadConstString(3, stringWordId)
        asm.jStrictNotEqual(2, 3, lblCBadgeDone)
        asm.getById(2, 11, startsWithId)
        asm.call2(2, 2, 11, 8)
        asm.jmpTrue(2, lblCBadgeDone)
        asm.add(11, 8, 11)
        asm.loadConstString(2, bodyId)
        asm.putByVal(10, 2, 11)
        asm.bind(lblCBadgeDone)
        asm.getById(2, 15, pushId)
        asm.call2(2, 2, 15, 10)

        // Sync conv.latestMessage if clone.createdAt > (conv.latestMessage?.createdAt || 0)
        asm.getById(2, 10, createdAtId)
        asm.getById(3, 14, latestMsgId)
        val lblCSetLatest = asm.createLabel("cSetLatest")
        asm.jmpFalse(3, lblCSetLatest)
        asm.getById(4, 3, createdAtId)
        asm.jLessEqual(2, 4, lblCNext)
        asm.bind(lblCSetLatest)
        asm.loadConstString(2, latestMsgId)
        asm.putByVal(14, 2, 10)

        asm.bind(lblCNext)
        asm.loadConstInt(2, 1)
        asm.add(20, 20, 2)
        asm.jmp(lblCLoop)

        // -----------------------------------------------------------------
        // MODE 3: modifyConversationsPreview(changedConv=p2, state=p3)
        // -----------------------------------------------------------------
        asm.bind(lblModePreview)
        val lblPrevActive = asm.createLabel("prevActive")
        RNFBConfigGuardRewriter.emitCachedConfigCheck(
            asm = asm,
            doc = doc,
            stringIds = stringIds,
            r0 = 0,
            r1 = 10,
            r2 = 2,
            configKeyId = stringIds.getValue(mutation.configKey),
            onTrue = lblPrevActive,
            onFalse = lblRetUndef,
        )
        asm.bind(lblPrevActive)
        emitReadModeCode(asm, stringIds, rConst = 10, rDst = 11, rTmp0 = 2, rTmp1 = 3, modeKeyId = modeKeyId, defaultMode = mutation.defaultModeCode)
        asm.loadConstInt(2, 1)
        asm.jLess(11, 2, lblRetUndef)
        emitReadRetentionMs(asm, stringIds, rConst = 10, rDst = 9, rTmp0 = 2, rTmp1 = 3, ttlKeyId = ttlKeyId, defaultRetentionMs = defaultRetentionMs)
        emitReadBadgeStringPreserve(asm, stringIds, rConst = 10, rDst = 8, rTmp0 = 2, rTmp1 = 3, badgeKeyId = badgeKeyId, defaultShowBadge = mutation.showBadge)
        extraHandlers.add(
            emitEnsureUnsendVault(asm, stringIds, rConst = 10, rVault = 12, rT0 = 2, rT1 = 3, rT2 = 4, vaultKeyId = vaultKeyId),
        )

        asm.loadParam(5, 2) // changedConv
        asm.loadParam(6, 3) // state
        asm.jmpFalse(5, lblRetUndef)
        asm.jmpFalse(6, lblRetUndef)
        asm.getById(13, 5, uidId) // convUid
        asm.jmpFalse(13, lblRetUndef)
        asm.getById(2, 6, conversationsId)
        asm.jmpFalse(2, lblRetUndef)
        asm.getByVal(14, 2, 13) // stateConv
        asm.jmpFalse(14, lblRetUndef)

        asm.getById(2, 12, dataId)
        asm.getByVal(16, 2, 13)
        val lblPrevHaveList = asm.createLabel("prevHaveList")
        asm.jmpTrue(16, lblPrevHaveList)
        asm.newArray(16, 0)
        asm.putByVal(2, 13, 16)
        asm.bind(lblPrevHaveList)

        asm.getGlobalObject(2)
        asm.getById(3, 2, dateId)
        asm.getById(4, 3, nowId)
        asm.call1(17, 4, 3) // now
        asm.getById(7, 12, authUserIdId)

        // In Full Vault (mode === 2), capture incoming friend latestMessage preview
        val lblPrevKeepLatest = asm.createLabel("prevKeepLatest")
        asm.loadConstInt(2, 2)
        asm.jStrictNotEqual(11, 2, lblPrevKeepLatest)
        asm.getById(18, 5, latestMsgId)
        asm.jmpFalse(18, lblPrevKeepLatest)
        asm.getById(19, 18, createdAtId)
        asm.loadConstInt(2, 0)
        asm.jLessEqual(19, 2, lblPrevKeepLatest)
        asm.getById(20, 18, senderId)
        asm.jmpFalse(20, lblPrevKeepLatest)
        val lblPrevCheckDup = asm.createLabel("prevCheckDup")
        asm.jmpFalse(7, lblPrevCheckDup)
        asm.jStrictEqual(20, 7, lblPrevKeepLatest)
        asm.bind(lblPrevCheckDup)
        // Check if list already has entry with |createdAt diff| < 2000 && same sender && same body
        asm.loadConstInt(2, 0)
        asm.getById(3, 16, lengthId)
        val lblPrevScan = asm.createLabel("prevScan")
        val lblPrevSave = asm.createLabel("prevSave")
        asm.bind(lblPrevScan)
        asm.jGreaterEqual(2, 3, lblPrevSave)
        asm.getByVal(4, 16, 2)
        val lblPrevScanNext = asm.createLabel("prevScanNext")
        asm.jmpFalse(4, lblPrevScanNext)
        asm.getById(0, 4, mId)
        asm.jmpFalse(0, lblPrevScanNext)
        asm.getById(1, 0, createdAtId)
        asm.sub(1, 1, 19)
        asm.loadConstInt(4, -2000)
        asm.jLessEqual(1, 4, lblPrevScanNext)
        asm.loadConstInt(4, 2000)
        asm.jGreaterEqual(1, 4, lblPrevScanNext)
        asm.getById(1, 0, senderId)
        asm.jStrictNotEqual(1, 20, lblPrevScanNext)
        asm.getById(1, 0, bodyId)
        asm.getById(4, 18, bodyId)
        asm.jStrictEqual(1, 4, lblPrevKeepLatest)
        asm.bind(lblPrevScanNext)
        asm.loadConstInt(1, 1)
        asm.add(2, 2, 1)
        asm.jmp(lblPrevScan)

        asm.bind(lblPrevSave)
        // Build synthetic preview msg { uid: sender + ":" + createdAt, body, createdAt, sender, reactions }
        asm.loadConstString(2, colonId)
        asm.add(0, 20, 2)
        asm.add(0, 0, 19) // synth uid
        asm.newObject(1)
        asm.putNewOwnById(1, 0, uidId)
        asm.getById(2, 18, bodyId)
        asm.putNewOwnById(1, 2, bodyId)
        asm.putNewOwnById(1, 19, createdAtId)
        asm.putNewOwnById(1, 20, senderId)
        asm.getById(2, 18, reactionsId)
        val lblPrevHaveReact = asm.createLabel("prevHaveReact")
        asm.jmpTrue(2, lblPrevHaveReact)
        asm.newArray(2, 0)
        asm.bind(lblPrevHaveReact)
        asm.putNewOwnById(1, 2, reactionsId)

        asm.newObject(3)
        asm.putNewOwnById(3, 1, mId)
        asm.loadConstOp(HbcOpcodes.OP_LOAD_CONST_FALSE, 4)
        asm.putNewOwnById(3, 4, uId)
        asm.putNewOwnById(3, 17, tId)
        asm.getById(4, 16, pushId)
        asm.call2(4, 4, 16, 3)
        // Enforce V.data[convUid].length <= 60 (evict oldest !e.u, else index 0).
        emitCapVaultList(
            asm = asm,
            rList = 16,
            uId = uId,
            lengthId = lengthId,
            spliceId = spliceId,
            rLen = 2,
            rIdx = 3,
            rItem = 4,
            rTmp = 21,
        )

        asm.newObject(21)
        asm.loadConstString(2, sId)
        asm.putNewOwnById(21, 2, opId)
        asm.putNewOwnById(21, 13, cId)
        asm.putNewOwnById(21, 1, mId)
        emitSendUnsendBridge(asm, doc, stringIds, rPayload = 21, rT0 = 2, rT1 = 3, rT2 = 4, rT3 = 0)

        // Preserve inbox preview if a newer confirmed unsent entry exists in V.data[convUid]
        asm.bind(lblPrevKeepLatest)
        asm.loadConstInt(18, 0) // bestTs = 0
        asm.loadConstOp(OP_LOAD_CONST_NULL, 19) // bestMsg = null
        asm.getById(2, 14, latestMsgId)
        val lblPrevFindBest = asm.createLabel("prevFindBest")
        asm.jmpFalse(2, lblPrevFindBest)
        asm.getById(18, 2, createdAtId)
        asm.bind(lblPrevFindBest)
        asm.loadConstInt(20, 0)
        val lblPrevBestLoop = asm.createLabel("prevBestLoop")
        val lblPrevBestDone = asm.createLabel("prevBestDone")
        asm.bind(lblPrevBestLoop)
        asm.getById(2, 16, lengthId)
        asm.jGreaterEqual(20, 2, lblPrevBestDone)
        asm.getByVal(21, 16, 20)
        val lblPrevBestNext = asm.createLabel("prevBestNext")
        asm.jmpFalse(21, lblPrevBestNext)
        asm.getById(2, 21, uId)
        asm.jmpFalse(2, lblPrevBestNext)
        val lblPrevTtlOk = asm.createLabel("prevTtlOk")
        asm.loadConstInt(2, 0)
        asm.jLessEqual(9, 2, lblPrevTtlOk)
        asm.getById(3, 21, tId)
        asm.jLessEqual(3, 2, lblPrevTtlOk)
        asm.sub(3, 17, 3)
        asm.jGreater(3, 9, lblPrevBestNext)
        asm.bind(lblPrevTtlOk)
        asm.getById(0, 21, mId)
        asm.jmpFalse(0, lblPrevBestNext)
        asm.getById(1, 0, createdAtId)
        asm.jLessEqual(1, 18, lblPrevBestNext)
        asm.mov(18, 1)
        asm.mov(19, 0)
        asm.bind(lblPrevBestNext)
        asm.loadConstInt(2, 1)
        asm.add(20, 20, 2)
        asm.jmp(lblPrevBestLoop)

        asm.bind(lblPrevBestDone)
        asm.jmpFalse(19, lblRetUndef)
        asm.getGlobalObject(2)
        asm.getById(3, 2, objectId)
        asm.getById(4, 3, assignId)
        asm.newObject(10)
        asm.call3(10, 4, 3, 10, 19)
        val lblPrevBadgeDone = asm.createLabel("prevBadgeDone")
        asm.jmpFalse(8, lblPrevBadgeDone)
        asm.getById(11, 10, bodyId)
        asm.typeOf(2, 11)
        asm.loadConstString(3, stringWordId)
        asm.jStrictNotEqual(2, 3, lblPrevBadgeDone)
        asm.getById(2, 11, startsWithId)
        asm.call2(2, 2, 11, 8)
        asm.jmpTrue(2, lblPrevBadgeDone)
        asm.add(11, 8, 11)
        asm.loadConstString(2, bodyId)
        asm.putByVal(10, 2, 11)
        asm.bind(lblPrevBadgeDone)
        asm.loadConstString(2, latestMsgId)
        asm.putByVal(14, 2, 10)

        asm.bind(lblRetUndef)
        asm.loadConstOp(OP_LOAD_CONST_UNDEFINED, 0)
        asm.ret(0)

        // Stock fallback when Anti-unsend is toggled OFF
        asm.bind(lblOrigStock)
        val resetCount = minOf(3, orig.frameSize)
        for (r in 0 until resetCount) {
            asm.loadConstOp(OP_LOAD_CONST_UNDEFINED, r)
        }
        val prefixLen = asm.pc
        asm.emitRaw(origCode)

        val allHandlers = HbcRelocator.remapExceptionHandlers(doc, orig, delta = prefixLen) + extraHandlers
        return HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = orig,
            newCode = asm.finish(),
            newFrameSize = newFrameSize,
            newHighestReadCacheIndex = maxOf(orig.highestReadCacheIndex, asm.highestReadCacheIndex),
            siteLabel = "${mutation.label}:dmClosure#0",
            explicitExceptionHandlers = allHandlers,
        )
    }

    private const val ANTI_UNSEND_MAX_ENTRIES_PER_CONV = 60

    /**
     * Enforces `list.length <= ANTI_UNSEND_MAX_ENTRIES_PER_CONV` (60, matching native
     * `LocketUnsentStore.MAX_PER_CONVERSATION`) after pushing into `V.data[convUid]`,
     * evicting the oldest unconfirmed (`!e.u`) entry first, or index `0` if all entries
     * are confirmed unsent (`e.u === true`).
     */
    private fun emitCapVaultList(
        asm: HbcAssembler,
        rList: Int,
        uId: Int,
        lengthId: Int,
        spliceId: Int,
        rLen: Int,
        rIdx: Int,
        rItem: Int,
        rTmp: Int,
    ) {
        val lblCapLoop = asm.createLabel("capLoop")
        val lblCapDone = asm.createLabel("capDone")
        val lblCapScan = asm.createLabel("capScan")
        val lblCapEvict0 = asm.createLabel("capEvict0")
        val lblCapEvict = asm.createLabel("capEvict")

        asm.bind(lblCapLoop)
        asm.getById(rLen, rList, lengthId)
        asm.loadConstInt(rTmp, ANTI_UNSEND_MAX_ENTRIES_PER_CONV)
        asm.jLessEqual(rLen, rTmp, lblCapDone)

        asm.loadConstInt(rIdx, 0)
        asm.bind(lblCapScan)
        asm.jGreaterEqual(rIdx, rLen, lblCapEvict0)
        asm.getByVal(rItem, rList, rIdx)
        asm.jmpFalse(rItem, lblCapEvict)
        asm.getById(rTmp, rItem, uId)
        asm.jmpFalse(rTmp, lblCapEvict)
        asm.inc(rIdx, rIdx)
        asm.jmp(lblCapScan)

        asm.bind(lblCapEvict0)
        asm.loadConstInt(rIdx, 0)

        asm.bind(lblCapEvict)
        asm.getById(rItem, rList, spliceId)
        asm.loadConstInt(rTmp, 1)
        asm.call3(rTmp, rItem, rList, rIdx, rTmp)
        asm.jmp(lblCapLoop)

        asm.bind(lblCapDone)
    }

    private fun patchDmClosureDelegate(
        doc: HbcDocument,
        orig: FunctionMeta,
        hubFnIdx: Int,
        mutation: HermesMutation.AntiUnsend,
    ): RelocationResult {
        require(!orig.overflowed) { "DM anti-unsend delegate fn#${orig.index} uses overflowed header." }
        require((orig.flags and FLAG_HAS_DEBUG_INFO) == 0) {
            "DM anti-unsend delegate fn#${orig.index} carries debug info."
        }
        val asm = HbcAssembler(doc, initialReadCacheIndex = 0, initialCapacity = 32)
        // Delegates deletedMessageUids.forEach(uid) directly to hubFn with the same outer env[0].
        asm.getEnvironment(0, 0)
        asm.createClosure(1, 0, hubFnIdx)
        asm.loadParam(2, 1)
        asm.loadConstOp(OP_LOAD_CONST_UNDEFINED, 3)
        asm.call2(0, 1, 3, 2)
        asm.ret(3)

        return HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = orig,
            newCode = asm.finish(),
            newFrameSize = maxOf(orig.frameSize, 4 + CALL2_OUTGOING_SLOTS),
            newHighestReadCacheIndex = orig.highestReadCacheIndex,
            siteLabel = "${mutation.label}:dmClosure#1",
            explicitExceptionHandlers = emptyList(),
        )
    }

    private fun patchDmModifyConversationsClosure(
        doc: HbcDocument,
        orig: FunctionMeta,
        hubFnIdx: Int,
        mutation: HermesMutation.AntiUnsend,
    ): RelocationResult {
        require(!orig.overflowed) { "modifyConversations closure fn#${orig.index} uses overflowed header." }
        require((orig.flags and FLAG_HAS_DEBUG_INFO) == 0) {
            "modifyConversations closure fn#${orig.index} carries debug info."
        }
        val origCode = doc.copySlice(orig.codeOffset, orig.codeSize)
        val retPc = findSingleRetPc(origCode, "dmModifyConversations fn#${orig.index}")
        val stateEnvSlot = findFirstEnv0LoadSlot(origCode)
        // Insert right before the trailing `Ret` via JmpLong trampoline, using fresh high scratch regs
        // so the stock return register is always preserved.
        val placeholderJmp = byteArrayOf(OP_JMP_LONG, 0, 0, 0, 0)
        val inserted = HbcRelocator.insertAndAdjustJumpsWithMap(
            origCode = origCode,
            insertOff = retPc,
            insertedBlock = placeholderJmp,
            label = "${mutation.label}:dmModifyConversations",
            redirectTargetsAtInsertOff = true,
        )
        val newBody = inserted.code
        val jmpSitePc = inserted.insertedAtPc
        val resumePc = inserted.origToNewPc.getValue(retPc)

        val base = HbcDecoder.maxUsedLocalRegister(origCode) + 1
        val rEnv = base
        val rHub = base + 1
        val rUndef = base + 2
        val rMode = base + 3
        val rConv = base + 4
        val rState = base + 5
        val outgoingSlots = maxOf(CALL4_OUTGOING_SLOTS, HbcOpcodes.maxFixedCallOutgoingSlots(origCode))
        val newFrameSize = maxOf(orig.frameSize, rState + 1 + outgoingSlots)
        val baseCache = maxOf(orig.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(newBody)) + 1
        val asm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = newBody.size + 48)
        asm.emitRaw(newBody)

        val trampStartPc = asm.pc
        // Call hubFn(3, param1 /* changedConv */, env[0][stateEnvSlot] /* state */)
        asm.getEnvironment(rEnv, 0)
        asm.createClosure(rHub, rEnv, hubFnIdx)
        asm.loadConstOp(OP_LOAD_CONST_UNDEFINED, rUndef)
        asm.loadConstInt(rMode, 3)
        asm.loadParam(rConv, 1)
        asm.loadFromEnv(rState, rEnv, stateEnvSlot)
        asm.call4(rHub, rHub, rUndef, rMode, rConv, rState)
        val backJmpPc = asm.pc
        asm.emitByte(OP_JMP_LONG)
        asm.emitI32Le(resumePc - backJmpPc)

        val finalCode = asm.finish()
        HbcOpcodes.writeU32Le(finalCode, jmpSitePc + 1, (trampStartPc - jmpSitePc).toLong() and 0xffffffffL)

        return HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = orig,
            newCode = finalCode,
            newFrameSize = newFrameSize,
            newHighestReadCacheIndex = maxOf(orig.highestReadCacheIndex, asm.highestReadCacheIndex),
            siteLabel = "${mutation.label}:dmModifyConversations",
            exceptionHandlerMap = inserted.origToNewPc,
            exceptionHandlerEndMap = inserted.origEndToNewPc,
        )
    }

    /**
     * Hooks `conversationsStateReducer` (`fn#44894`) at 3 non-overlapping anchors (keeping
     * `frameSize = 24` intact because of stack-top `Construct`/`CallBuiltin` ops, and composing
     * cleanly with `ExactTimestamps` on `sendReply`):
     * 1. `deleteMessage/start`: purges your own deleted message UID from the local vault.
     * 2. `syncMessages` entry: sets `V.c = convUid` before live-unsend closures execute.
     * 3. `syncMessages` post-push (right before `isNewestFirst` + `sort` + `calculateMessageFormatting`):
     *    runs vault offline-unsend detection, rolling cache sync, kept-message rehydration, and
     *    `latestMessage` sync.
     */
    private fun patchDmReducerHooks(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        reducer: FunctionMeta,
        hubFnIdx: Int,
        mutation: HermesMutation.AntiUnsend,
    ): RelocationResult {
        val origCode = doc.copySlice(reducer.codeOffset, reducer.codeSize)
        val uidId = stringIds.getValue("uid")
        val msgUidId = stringIds.getValue("messageUid")
        val deletedUidsId = stringIds.getValue("deletedMessageUids")
        val sortId = stringIds.getValue("sort")
        val lengthId = stringIds.getValue("length")

        // Anchor 1: `deleteMessage/start` — `GetByIdShort uidReg, r2, 'uid'` followed immediately by
        // `GetById msgUidReg, r2, 'messageUid'` and `StoreToEnvironment r1, ..., msgUidReg`.
        var delInsertPc = -1
        var delUidReg = -1
        var delMsgUidReg = -1
        // Anchor 2: `syncMessages` entry — `GetByIdShort convUidReg, r2, 'uid'` shortly before
        // `GetById ..., r2, 'deletedMessageUids'`.
        var syncEntryInsertPc = -1
        var syncConvUidReg = -1
        // Anchor 3: `syncMessages` post-push — `GetEnvironment r3, 0` right before `isNewestFirst`
        // call + `GetById ..., 'sort'` + `GetByIdShort ..., 'length'` after `deletedMessageUids`.
        var syncPostPushPc = -1

        var pos = 0
        var lastUidReg = -1
        var lastUidEndPc = -1
        var deletedUidsPc = -1
        var lastGetEnv0Pc = -1
        while (pos < origCode.size) {
            val op = origCode[pos]
            val len = HbcOpcodes.stepInstruction(origCode, pos, origCode.size)
            val sid = readGetByIdStringId(origCode, pos)
            if (sid == uidId) {
                val obj = origCode[pos + 2].toInt() and 0xff
                if (obj == 2) {
                    lastUidReg = origCode[pos + 1].toInt() and 0xff
                    lastUidEndPc = pos + len
                }
            } else if (sid == msgUidId && delInsertPc < 0 && lastUidEndPc == pos) {
                val obj = origCode[pos + 2].toInt() and 0xff
                if (obj == 2) {
                    delUidReg = lastUidReg
                    delMsgUidReg = origCode[pos + 1].toInt() and 0xff
                    delInsertPc = pos + len
                }
            } else if (sid == deletedUidsId && deletedUidsPc < 0 && lastUidReg >= 0 && lastUidEndPc > 0) {
                deletedUidsPc = pos
                syncConvUidReg = lastUidReg
                syncEntryInsertPc = lastUidEndPc
            } else if (deletedUidsPc > 0 && op == OP_GET_ENVIRONMENT &&
                (origCode[pos + 2].toInt() and 0xff) == 0 && syncPostPushPc < 0
            ) {
                lastGetEnv0Pc = pos
            } else if (deletedUidsPc > 0 && sid == sortId && lastGetEnv0Pc > deletedUidsPc && syncPostPushPc < 0) {
                // Verify this is the final post-push sort (followed by 'length' check, not the earlier snapshot sort).
                var look = pos + len
                var sawLen = false
                var steps = 0
                while (look < origCode.size && steps < 8) {
                    val lLen = HbcOpcodes.stepInstruction(origCode, look, origCode.size)
                    if (readGetByIdStringId(origCode, look) == lengthId) {
                        sawLen = true
                        break
                    }
                    look += lLen
                    steps++
                }
                if (sawLen) {
                    syncPostPushPc = lastGetEnv0Pc
                }
            }
            pos += len
        }
        require(delInsertPc > 0 && delUidReg >= 0 && delMsgUidReg >= 0) {
            "Could not locate deleteMessage/start anchor in conversationsStateReducer fn#${reducer.index}."
        }
        require(syncEntryInsertPc > 0 && syncConvUidReg >= 0 && syncPostPushPc > syncEntryInsertPc) {
            "Could not locate syncMessages anchors in conversationsStateReducer fn#${reducer.index} " +
                "(entry=$syncEntryInsertPc, postPush=$syncPostPushPc)."
        }

        // Pick dead low registers dynamically at each anchor (keeping reducer.frameSize intact because
        // of stack-top Construct/CallBuiltin ops) so Trampolines 1/2/3 can never collide with live values.
        val excHandlers = HbcRelocator.readExceptionHandlers(doc, reducer)
        val maxCall4Local = reducer.frameSize - CALL4_OUTGOING_SLOTS - 1
        val maxCall3Local = reducer.frameSize - CALL3_OUTGOING_SLOTS - 1
        val t1Dead = MomentSaveShareRewriter.findDeadLowRegisters(
            code = origCode,
            atPc = delInsertPc,
            frameSize = reducer.frameSize,
            exclude = setOf(1, delUidReg, delMsgUidReg),
            count = 3,
            exceptionHandlers = excHandlers,
        )
        require(t1Dead.all { it <= maxCall4Local }) {
            "conversationsStateReducer deleteMessage dead regs $t1Dead exceed Call4 local budget ($maxCall4Local)."
        }
        val t2Dead = MomentSaveShareRewriter.findDeadLowRegisters(
            code = origCode,
            atPc = syncEntryInsertPc,
            frameSize = reducer.frameSize,
            exclude = setOf(1, syncConvUidReg),
            count = 3,
            exceptionHandlers = excHandlers,
        )
        require(t2Dead.all { it <= maxCall3Local }) {
            "conversationsStateReducer syncEntry dead regs $t2Dead exceed Call3 local budget ($maxCall3Local)."
        }
        val t3Dead = MomentSaveShareRewriter.findDeadLowRegisters(
            code = origCode,
            atPc = syncPostPushPc,
            frameSize = reducer.frameSize,
            exclude = setOf(0, 1, 2, 5),
            count = 2,
            exceptionHandlers = excHandlers,
        )
        require(t3Dead.all { it <= maxCall4Local }) {
            "conversationsStateReducer syncPostPush dead regs $t3Dead exceed Call4 local budget ($maxCall4Local)."
        }

        // Insert all 3 5-byte JmpLong stubs in one pass so every jump & exception handler adjusts cleanly.
        val stub = byteArrayOf(OP_JMP_LONG, 0, 0, 0, 0)
        val sites = listOf(
            InsertionSite(delInsertPc, stub),
            InsertionSite(syncEntryInsertPc, stub),
            InsertionSite(syncPostPushPc, stub),
        ).sortedBy { it.origPc }
        val multi = HbcRelocator.insertMultipleAndAdjustJumps(
            origCode = origCode,
            insertions = sites,
            label = "${mutation.label}:dmReducerVault",
        )

        val body = multi.code
        val delStubPc = multi.insertedAtPc.getValue(delInsertPc)
        val delResumePc = multi.origToNewPc.getValue(delInsertPc)
        val entryStubPc = multi.insertedAtPc.getValue(syncEntryInsertPc)
        val entryResumePc = multi.origToNewPc.getValue(syncEntryInsertPc)
        val postStubPc = multi.insertedAtPc.getValue(syncPostPushPc)
        val postResumePc = multi.origToNewPc.getValue(syncPostPushPc)

        val baseCache = maxOf(reducer.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(body)) + 1
        val asm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = body.size + 96)
        asm.emitRaw(body)

        // Trampoline 1 (deleteMessage/start): hubFn(2, delUidReg, delMsgUidReg)
        val tramp1Pc = asm.pc
        asm.createClosure(t1Dead[0], 1, hubFnIdx)
        asm.loadConstOp(OP_LOAD_CONST_UNDEFINED, t1Dead[1])
        asm.loadConstInt(t1Dead[2], 2)
        asm.call4(t1Dead[0], t1Dead[0], t1Dead[1], t1Dead[2], delUidReg, delMsgUidReg)
        val jmp1Off = asm.pc
        asm.emitByte(OP_JMP_LONG)
        asm.emitI32Le(delResumePc - jmp1Off)

        // Trampoline 2 (syncMessages entry): hubFn(5, syncConvUidReg)
        val tramp2Pc = asm.pc
        asm.createClosure(t2Dead[0], 1, hubFnIdx)
        asm.loadConstOp(OP_LOAD_CONST_UNDEFINED, t2Dead[1])
        asm.loadConstInt(t2Dead[2], 5)
        asm.call3(t2Dead[0], t2Dead[0], t2Dead[1], t2Dead[2], syncConvUidReg)
        val jmp2Off = asm.pc
        asm.emitByte(OP_JMP_LONG)
        asm.emitI32Le(entryResumePc - jmp2Off)

        // Trampoline 3 (syncMessages post-push): hubFn(1, r2 /* action */, r0 /* state */)
        val tramp3Pc = asm.pc
        asm.createClosure(t3Dead[0], 1, hubFnIdx)
        asm.loadConstInt(t3Dead[1], 1)
        asm.call4(t3Dead[0], t3Dead[0], 5, t3Dead[1], 2, 0)
        val jmp3Off = asm.pc
        asm.emitByte(OP_JMP_LONG)
        asm.emitI32Le(postResumePc - jmp3Off)

        val finalCode = asm.finish()
        HbcOpcodes.writeU32Le(finalCode, delStubPc + 1, (tramp1Pc - delStubPc).toLong() and 0xffffffffL)
        HbcOpcodes.writeU32Le(finalCode, entryStubPc + 1, (tramp2Pc - entryStubPc).toLong() and 0xffffffffL)
        HbcOpcodes.writeU32Le(finalCode, postStubPc + 1, (tramp3Pc - postStubPc).toLong() and 0xffffffffL)

        return HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = reducer,
            newCode = finalCode,
            newFrameSize = reducer.frameSize,
            newHighestReadCacheIndex = maxOf(reducer.highestReadCacheIndex, asm.highestReadCacheIndex),
            siteLabel = "${mutation.label}:dmReducerVault",
            exceptionHandlerMap = multi.origToNewPc,
            exceptionHandlerEndMap = multi.origEndToNewPc,
        )
    }

    private fun patchGroupPageMessages(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.AntiUnsend,
    ): RelocationResult {
        val pageFn = RNFBConfigGuardRewriter.findUniqueTarget(
            doc = doc,
            stringIds = stringIds,
            functionName = "?anon_0_",
            requiredStrings = listOf(
                "select", "from", "messages", "where", "and", "eq",
                "groupId", "isNull", "deletedAt", "orderBy", "desc", "sentAt", "limit", "reachedBeginning",
            ),
        )
        require(!pageFn.overflowed) { "pageMessages fn#${pageFn.index} uses overflowed header." }
        require((pageFn.flags and FLAG_HAS_DEBUG_INFO) == 0) { "pageMessages fn#${pageFn.index} carries debug info." }

        val origCode = doc.copySlice(pageFn.codeOffset, pageFn.codeSize)
        val isNullId = stringIds.getValue("isNull")
        val deletedAtId = stringIds.getValue("deletedAt")
        val andId = stringIds.getValue("and")
        val eqId = stringIds.getValue("eq")
        val orId = stringIds.getValue("or")
        val gteId = stringIds.getValue("gte")
        val messagesId = stringIds.getValue("messages")
        val dateId = stringIds.getValue("Date")
        val nowId = stringIds.getValue("now")
        val ttlKeyId = stringIds.getValue(mutation.retentionValueKey)
        val defaultRetentionMs = mutation.defaultRetentionHours.toDouble() * 3_600_000.0

        // Locate the `.where(and(eq(messages.groupId, p1), isNull(messages.deletedAt)))` sequence.
        val whereSite = findGroupWhereClauseSite(origCode, eqId, andId, isNullId, deletedAtId, messagesId)

        val placeholderJmp = byteArrayOf(OP_JMP_LONG, 0, 0, 0, 0)
        val inserted = HbcRelocator.insertAndAdjustJumpsWithMap(
            origCode = origCode,
            insertOff = whereSite.whereCallPc,
            insertedBlock = placeholderJmp,
            label = "${mutation.label}:groupPageMessages",
        )
        val newBody = inserted.code
        val jmpSitePc = inserted.insertedAtPc
        val whereCallMovedPc = inserted.origToNewPc.getValue(whereSite.whereCallPc)

        // Dynamic high registers above stock maxReg + outgoing call slots (zero stack-top calls).
        val base = HbcDecoder.maxUsedLocalRegister(origCode) + 1
        val rS0 = base
        val rS1 = base + 1
        val rS2 = base + 2
        val rTtl = base + 3
        val rCol = base + 4
        val rTmp = base + 5
        val outgoingSlots = maxOf(CALL3_OUTGOING_SLOTS, HbcOpcodes.maxFixedCallOutgoingSlots(origCode))
        val newFrameSize = maxOf(pageFn.frameSize, rTmp + 1 + outgoingSlots)

        val baseCache = maxOf(pageFn.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(newBody)) + 1
        val asm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = newBody.size + 280)
        asm.emitRaw(newBody)

        val trampStartPc = asm.pc
        val lblAntiUnsendOn = asm.createLabel("grpAntiUnsendOn")
        val lblKeepForever = asm.createLabel("grpKeepForever")
        val lblReturn = asm.createLabel("retToWhere")

        RNFBConfigGuardRewriter.emitCachedConfigCheck(
            asm = asm,
            doc = doc,
            stringIds = stringIds,
            r0 = rS0,
            r1 = rS1,
            r2 = rS2,
            configKeyId = stringIds.getValue(mutation.configKey),
            onTrue = lblAntiUnsendOn,
            onFalse = lblReturn,
        )

        asm.bind(lblAntiUnsendOn)
        emitReadRetentionMs(asm, stringIds, rConst = rS1, rDst = rTtl, rTmp0 = rS0, rTmp1 = rS2, ttlKeyId = ttlKeyId, defaultRetentionMs = defaultRetentionMs)
        asm.loadConstInt(rS0, 0)
        asm.jLessEqual(rTtl, rS0, lblKeepForever)

        // Auto-delete active (ttl > 0):
        //   cond = and(eq(groupId, p1), or(isNull(messages.deletedAt), gte(messages.deletedAt, Date.now() - ttl)))
        asm.getGlobalObject(rS0)
        asm.getById(rS2, rS0, dateId)
        asm.getById(rTmp, rS2, nowId)
        asm.call1(rS0, rTmp, rS2)        // rS0 = Date.now()
        asm.sub(rS0, rS0, rTtl)          // rS0 = cutoff = Date.now() - ttlMs
        asm.getById(rCol, whereSite.schemaReg, messagesId)
        asm.getById(rCol, rCol, deletedAtId)
        // rS2 = drizzle.isNull(col)
        asm.getById(rTmp, whereSite.drizzleOpsReg, isNullId)
        asm.call2(rS2, rTmp, whereSite.undefReg, rCol)
        // rS0 = drizzle.gte(col, cutoff)
        asm.getById(rTmp, whereSite.drizzleOpsReg, gteId)
        asm.call3(rS0, rTmp, whereSite.undefReg, rCol, rS0)
        // rS2 = drizzle.or(rS2, rS0)
        asm.getById(rTmp, whereSite.drizzleOpsReg, orId)
        asm.call3(rS2, rTmp, whereSite.undefReg, rS2, rS0)
        // condReg = drizzle.and(eqReg, rS2)
        asm.getById(rTmp, whereSite.drizzleOpsReg, andId)
        asm.call3(whereSite.condReg, rTmp, whereSite.undefReg, whereSite.eqReg, rS2)
        asm.jmp(lblReturn)

        asm.bind(lblKeepForever)
        asm.mov(whereSite.condReg, whereSite.eqReg)

        asm.bind(lblReturn)
        val backJmpPc = asm.pc
        asm.emitByte(OP_JMP_LONG)
        asm.emitI32Le(whereCallMovedPc - backJmpPc)

        val finalCode = asm.finish()
        HbcOpcodes.writeU32Le(finalCode, jmpSitePc + 1, (trampStartPc - jmpSitePc).toLong() and 0xffffffffL)

        val pageResult = HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = pageFn,
            newCode = finalCode,
            newFrameSize = newFrameSize,
            newHighestReadCacheIndex = maxOf(pageFn.highestReadCacheIndex, asm.highestReadCacheIndex),
            siteLabel = "${mutation.label}:groupPageMessages",
            exceptionHandlerMap = inserted.origToNewPc,
            exceptionHandlerEndMap = inserted.origEndToNewPc,
        )

        // Also locate the row-mapper closure inside pageMessages (fn#33781) to badge deletedAt != null rows.
        val bodyJsonId = stringIds.getValue("bodyJson")
        val mapperCandidates = collectCreateClosureTargets(origCode)
            .distinct()
            .map { doc.readFunctionMeta(it) }
            .filter { fn ->
                fn.paramCount == 2 &&
                    HbcDecoder.containsAllStringRefs(doc, fn, listOf(bodyJsonId))
            }
        require(mapperCandidates.size == 1) {
            "Expected 1 group message row mapper closure in pageMessages, found ${mapperCandidates.size}."
        }
        val mapperResult = patchGroupRowMapper(doc, stringIds, mapperCandidates.single(), mutation)
        return RelocationResult(pageResult.sites + mapperResult.sites)
    }

    private fun patchGroupRowMapper(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        orig: FunctionMeta,
        mutation: HermesMutation.AntiUnsend,
    ): RelocationResult {
        require(!orig.overflowed) { "Group row mapper fn#${orig.index} uses overflowed header." }
        require((orig.flags and FLAG_HAS_DEBUG_INFO) == 0) { "Group row mapper fn#${orig.index} carries debug info." }
        val origCode = doc.copySlice(orig.codeOffset, orig.codeSize)
        val retPc = findSingleRetPc(origCode, "groupRowMapper fn#${orig.index}")
        val retReg = origCode[retPc + 1].toInt() and 0xff
        require(retReg == 0) { "Expected group row mapper Ret r0, got r$retReg." }

        val prefix = origCode.copyOfRange(0, retPc)
        val deletedAtId = stringIds.getValue("deletedAt")
        val badgeKeyId = stringIds.getValue(mutation.badgeValueKey)
        val bodyJsonId = stringIds.getValue("bodyJson")
        val jsonId = stringIds.getValue("JSON")
        val parseId = stringIds.getValue("parse")
        val stringifyId = stringIds.getValue("stringify")
        val typeId = stringIds.getValue("type")
        val textId = stringIds.getValue("text")
        val contentId = stringIds.getValue("content")
        val stringWordId = stringIds.getValue("string")
        val startsWithId = stringIds.getValue("startsWith")

        // Use r1..r7 as scratch after original mapping completes (r0 = mapped object).
        val newFrameSize = maxOf(
            orig.frameSize,
            8 + maxOf(CALL2_OUTGOING_SLOTS, HbcOpcodes.maxFixedCallOutgoingSlots(origCode)),
        )
        val baseCache = maxOf(orig.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(origCode)) + 1
        val asm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = origCode.size + 260)
        asm.emitRaw(prefix)

        val lblRet = asm.createLabel("mapperRet")
        val lblApplyBadge = asm.createLabel("mapperApplyBadge")

        // Fast check: r1 = param1 (SQLite row); if (r1.deletedAt == null) return r0
        asm.loadParam(1, 1)
        asm.jmpFalse(1, lblRet)
        asm.getById(2, 1, deletedAtId)
        asm.loadConstOp(OP_LOAD_CONST_NULL, 3)
        asm.jEqual(2, 3, lblRet)

        // Check Anti-Unsend config guard (r1=cfg, r2/r3 scratch — preserves r0!).
        RNFBConfigGuardRewriter.emitCachedConfigCheck(
            asm = asm,
            doc = doc,
            stringIds = stringIds,
            r0 = 2,
            r1 = 1,
            r2 = 3,
            configKeyId = stringIds.getValue(mutation.configKey),
            onTrue = lblApplyBadge,
            onFalse = lblRet,
        )

        asm.bind(lblApplyBadge)
        // Read badge string into r4
        emitReadBadgeString(asm, stringIds, rConst = 1, rDst = 4, rTmp = 2, badgeKeyId = badgeKeyId, defaultShowBadge = mutation.showBadge)
        asm.jmpFalse(4, lblRet)

        // r5 = mapped.bodyJson; require typeof r5 === "string" && r5.length > 0
        asm.getById(5, 0, bodyJsonId)
        asm.typeOf(2, 5)
        asm.loadConstString(3, stringWordId)
        asm.jStrictNotEqual(2, 3, lblRet)
        asm.jmpFalse(5, lblRet)

        // r6 = JSON.parse(r5) wrapped in native Catch handler so malformed JSON falls back cleanly.
        val parseHandler = asm.emitSafeJsonParse(
            rDst = 6,
            rInput = 5,
            rTmp0 = 2,
            rTmp1 = 3,
            jsonStrId = jsonId,
            parseStrId = parseId,
            onError = lblRet,
        )
        asm.jmpFalse(6, lblRet)

        // Require parsed.type === "text"
        asm.getById(2, 6, typeId)
        asm.loadConstString(3, textId)
        asm.jStrictNotEqual(2, 3, lblRet)

        // r7 = parsed.content; require typeof === "string" and !startsWith(badge)
        asm.getById(7, 6, contentId)
        asm.typeOf(2, 7)
        asm.loadConstString(3, stringWordId)
        asm.jStrictNotEqual(2, 3, lblRet)
        asm.getById(2, 7, startsWithId)
        asm.call2(2, 2, 7, 4)
        asm.jmpTrue(2, lblRet)

        // parsed["content"] = badge + r7; mapped["bodyJson"] = JSON.stringify(parsed)
        asm.add(7, 4, 7)
        asm.loadConstString(2, contentId)
        asm.putByVal(6, 2, 7)

        asm.getGlobalObject(2)
        asm.getById(5, 2, jsonId)
        asm.getById(3, 5, stringifyId)
        asm.call2(5, 3, 5, 6)
        asm.loadConstString(2, bodyJsonId)
        asm.putByVal(0, 2, 5)

        asm.bind(lblRet)
        asm.ret(0)

        val allHandlers = HbcRelocator.readExceptionHandlers(doc, orig) + listOf(parseHandler)
        return HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = orig,
            newCode = asm.finish(),
            newFrameSize = newFrameSize,
            newHighestReadCacheIndex = maxOf(orig.highestReadCacheIndex, asm.highestReadCacheIndex),
            siteLabel = "${mutation.label}:groupRowMapper",
            explicitExceptionHandlers = allHandlers,
        )
    }

    // =========================================================================
    // 2. COPY TEXT
    // =========================================================================

    fun applyCopyText(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.CopyText,
    ): RelocationResult {
        val sites = ArrayList<AppliedSite>(4)
        sites.addAll(patchOverlayItemSuppressCopy(doc, stringIds, mutation).sites)
        sites.addAll(patchCaptionForwardSuppressCopy(doc, stringIds, mutation).sites)
        sites.addAll(patchDynamicAnimatedText(doc, stringIds, mutation).sites)
        sites.addAll(patchGetBodyText(doc, stringIds, mutation).sites)
        return RelocationResult(sites)
    }

    private data class JsxComponentCallSite(
        val callPc: Int,
        val calleeReg: Int,
        val undefReg: Int,
        val compReg: Int,
        val propsReg: Int,
    )

    private fun findUniqueJsxCallForComponent(
        code: ByteArray,
        componentId: Int,
        label: String,
    ): JsxComponentCallSite {
        val matches = ArrayList<JsxComponentCallSite>()
        var pos = 0
        while (pos < code.size) {
            val g = HbcDecoder.decodeGetById(code, pos, code.size)
            if (g != null && g.stringId == componentId) {
                val compReg = g.dstReg
                var scan = pos + HbcOpcodes.stepInstruction(code, pos, code.size)
                var steps = 0
                while (scan < code.size && steps < 28) {
                    val call = HbcDecoder.decodeCall(code, scan, code.size)
                    if (call != null && call.argRegs.size == 3 && call.argRegs[1] == compReg) {
                        matches.add(
                            JsxComponentCallSite(
                                callPc = scan,
                                calleeReg = call.calleeReg,
                                undefReg = call.argRegs[0],
                                compReg = compReg,
                                propsReg = call.argRegs[2],
                            ),
                        )
                        break
                    }
                    if (code[scan] == OP_RET || HbcDecoder.decodeJump(code, scan, code.size) != null) break
                    val access = HbcOpcodes.instructionRegAccess(code, scan, code.size)
                    if (compReg in access.writes) break
                    scan += HbcOpcodes.stepInstruction(code, scan, code.size)
                    steps++
                }
            }
            pos += HbcOpcodes.stepInstruction(code, pos, code.size)
        }
        require(matches.size == 1) {
            "Expected 1 Call3 jsx(component=$componentId, props) site in $label, found ${matches.size}."
        }
        return matches.single()
    }

    private fun patchOverlayItemSuppressCopy(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.CopyText,
    ): RelocationResult {
        val emptyId = stringIds.getValue("")
        val toBeShowedId = stringIds.getValue("toBeShowedOnCaptionsSheet")
        val captionId = stringIds.getValue("Caption")
        val requiredIds = listOf(
            toBeShowedId,
            stringIds.getValue("CAPTIONS_SHEET"),
            stringIds.getValue("CAPTION_PADDING_VERTICAL"),
            stringIds.getValue("textColorOverride"),
            captionId,
        )
        val candidates = doc.functionsNamed(emptyId).filter { fn ->
            fn.paramCount == 2 && HbcDecoder.containsAllStringRefs(doc, fn, requiredIds)
        }
        require(candidates.size == 1) {
            "Expected 1 OverlayItem function, found ${candidates.size}."
        }
        val orig = doc.readFunctionMeta(candidates.single().index)
        require(!orig.overflowed) { "OverlayItem fn#${orig.index} uses overflowed header." }
        require((orig.flags and FLAG_HAS_DEBUG_INFO) == 0) { "OverlayItem fn#${orig.index} carries debug info." }
        require(doc.isIdentifier(toBeShowedId)) {
            "Expected 'toBeShowedOnCaptionsSheet' ($toBeShowedId) to be an HBC Identifier."
        }

        val origCode = doc.copySlice(orig.codeOffset, orig.codeSize)
        val site = findUniqueJsxCallForComponent(origCode, captionId, "${mutation.label}:OverlayItem")
        val excHandlers = HbcRelocator.readExceptionHandlers(doc, orig)

        // OverlayItem contains Construct stack-top call ops -> frameSize MUST remain orig.frameSize!
        val deadRegs = MomentSaveShareRewriter.findDeadLowRegisters(
            code = origCode,
            atPc = site.callPc,
            frameSize = orig.frameSize,
            exclude = setOf(site.propsReg, site.calleeReg, site.undefReg, site.compReg),
            count = 2,
            exceptionHandlers = excHandlers,
        )
        val s0 = deadRegs[0]
        val s1 = deadRegs[1]
        require(maxOf(s0, s1) <= orig.frameSize - CALL3_OUTGOING_SLOTS - 1) {
            "OverlayItem dead regs $deadRegs exceed Call3 local budget (frameSize=${orig.frameSize})."
        }

        val insAsm = HbcAssembler(doc, initialReadCacheIndex = 1, initialCapacity = 24)
        insAsm.loadConstString(s0, toBeShowedId)
        insAsm.loadConstOp(OP_LOAD_CONST_TRUE, s1)
        insAsm.putByVal(site.propsReg, s0, s1)

        val outcome = HbcRelocator.insertAndAdjustJumpsWithMap(
            origCode = origCode,
            insertOff = site.callPc,
            insertedBlock = insAsm.finish(),
            label = "${mutation.label}:OverlayItem",
        )

        return HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = orig,
            newCode = outcome.code,
            newFrameSize = orig.frameSize,
            newHighestReadCacheIndex = orig.highestReadCacheIndex,
            siteLabel = "${mutation.label}:OverlayItem",
            exceptionHandlerMap = outcome.origToNewPc,
            exceptionHandlerEndMap = outcome.origEndToNewPc,
        )
    }

    private fun patchCaptionForwardSuppressCopy(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.CopyText,
    ): RelocationResult {
        val orig = RNFBConfigGuardRewriter.findUniqueTarget(
            doc = doc,
            stringIds = stringIds,
            functionName = "Caption",
            requiredStrings = listOf(
                "DynamicAnimatedText",
                "captionContainer",
                "captionInnerContent",
                "EmojiChecker",
            ),
        )
        require(orig.paramCount == 2) { "Caption fn#${orig.index} has unexpected paramCount=${orig.paramCount}." }
        require(!orig.overflowed) { "Caption fn#${orig.index} uses overflowed header." }
        require((orig.flags and FLAG_HAS_DEBUG_INFO) == 0) { "Caption fn#${orig.index} carries debug info." }

        val origCode = doc.copySlice(orig.codeOffset, orig.codeSize)
        require(!HbcDecoder.containsStackTopCallOp(origCode)) {
            "Caption fn#${orig.index} unexpectedly contains a stack-top call opcode."
        }

        val dynTextId = stringIds.getValue("DynamicAnimatedText")
        val toBeShowedId = stringIds.getValue("toBeShowedOnCaptionsSheet")
        require(doc.isIdentifier(toBeShowedId)) {
            "Expected 'toBeShowedOnCaptionsSheet' ($toBeShowedId) to be an HBC Identifier."
        }

        val site = findUniqueJsxCallForComponent(origCode, dynTextId, "${mutation.label}:Caption")
        val excHandlers = HbcRelocator.readExceptionHandlers(doc, orig)
        val deadRegs = MomentSaveShareRewriter.findDeadLowRegisters(
            code = origCode,
            atPc = site.callPc,
            frameSize = orig.frameSize,
            exclude = setOf(site.propsReg, site.calleeReg, site.undefReg, site.compReg),
            count = 2,
            exceptionHandlers = excHandlers,
        )
        val s0 = deadRegs[0]
        val s1 = deadRegs[1]
        val outgoingSlots = maxOf(CALL3_OUTGOING_SLOTS, HbcOpcodes.maxFixedCallOutgoingSlots(origCode))
        val newFrameSize = maxOf(orig.frameSize, maxOf(s0, s1) + 1 + outgoingSlots)
        require(newFrameSize <= MAX_SMALL_FRAME_SIZE) {
            "Caption fn#${orig.index} frameSize=$newFrameSize exceeds small header."
        }

        val baseCache = maxOf(orig.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(origCode)) + 1
        val insAsm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = 32)
        val lblSkip = insAsm.createLabel("capSuppressSkip")
        insAsm.loadParam(s0, 1)
        insAsm.getById(s1, s0, toBeShowedId)
        insAsm.jmpFalse(s1, lblSkip)
        insAsm.loadConstString(s0, toBeShowedId)
        insAsm.putByVal(site.propsReg, s0, s1)
        insAsm.bind(lblSkip)

        val outcome = HbcRelocator.insertAndAdjustJumpsWithMap(
            origCode = origCode,
            insertOff = site.callPc,
            insertedBlock = insAsm.finish(),
            label = "${mutation.label}:Caption",
        )

        return HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = orig,
            newCode = outcome.code,
            newFrameSize = newFrameSize,
            newHighestReadCacheIndex = maxOf(orig.highestReadCacheIndex, insAsm.highestReadCacheIndex),
            siteLabel = "${mutation.label}:Caption",
            exceptionHandlerMap = outcome.origToNewPc,
            exceptionHandlerEndMap = outcome.origEndToNewPc,
        )
    }

    private fun patchDynamicAnimatedText(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.CopyText,
    ): RelocationResult {
        val orig = RNFBConfigGuardRewriter.findUniqueTarget(
            doc = doc,
            stringIds = stringIds,
            functionName = "DynamicAnimatedText",
            requiredStrings = listOf("isAnimated", "children", "Text", "FadeIn", "FadeOut"),
        )
        require(!orig.overflowed) { "DynamicAnimatedText fn#${orig.index} uses overflowed header." }
        require((orig.flags and FLAG_HAS_DEBUG_INFO) == 0) { "DynamicAnimatedText fn#${orig.index} carries debug info." }

        val origCode = doc.copySlice(orig.codeOffset, orig.codeSize)
        val childrenId = stringIds.getValue("children")

        // Find both `PutOwnByVal rProps, rChildren, rKey('children')` -> `Call3 rOut, rJsx, rUndef, rTextComp, rProps`.
        val sites = findDynamicTextJsxCallSites(origCode, childrenId)
        require(sites.size == 2) {
            "Expected 2 jsx(Text, props) call sites in DynamicAnimatedText, found ${sites.size}."
        }

        // Insert two 5-byte JmpLong placeholders (from highest PC to lowest so earlier PCs stay valid).
        // NOTE: DynamicAnimatedText contains CallBuiltin -> frameSize MUST remain orig.frameSize (21)!
        val excHandlers = HbcRelocator.readExceptionHandlers(doc, orig)
        val deadPerSite = sites.map { site ->
            MomentSaveShareRewriter.findDeadLowRegisters(
                code = origCode,
                atPc = site.callPc,
                frameSize = orig.frameSize,
                exclude = setOf(site.propsReg, site.childrenReg, site.jsxReg, site.undefReg, site.compReg),
                count = 4,
                exceptionHandlers = excHandlers,
            ).also { regs ->
                // Call3 uses 9 outgoing slots; with frameSize=21, locals must stay in r0..r11 (<= 11).
                require(regs.all { it <= orig.frameSize - CALL3_OUTGOING_SLOTS - 1 }) {
                    "DynamicAnimatedText dead regs $regs exceed Call3 local budget (frameSize=${orig.frameSize})."
                }
            }
        }

        val placeholder = byteArrayOf(OP_JMP_LONG, 0, 0, 0, 0)
        val multi = HbcRelocator.insertMultipleAndAdjustJumps(
            origCode = origCode,
            insertions = listOf(
                InsertionSite(sites[0].callPc, placeholder),
                InsertionSite(sites[1].callPc, placeholder),
            ),
            label = "${mutation.label}:DynamicAnimatedText",
        )

        val newBody = multi.code
        val jmpPc0 = multi.insertedAtPc.getValue(sites[0].callPc)
        val callMovedPc0 = multi.origToNewPc.getValue(sites[0].callPc)
        val jmpPc1 = multi.insertedAtPc.getValue(sites[1].callPc)
        val callMovedPc1 = multi.origToNewPc.getValue(sites[1].callPc)

        val baseCache = maxOf(orig.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(newBody)) + 1
        val asm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = newBody.size + 360)
        asm.emitRaw(newBody)

        val trampPcs = IntArray(2)
        val movedCallPcs = intArrayOf(callMovedPc0, callMovedPc1)
        for (i in 0..1) {
            val site = sites[i]
            val (s0, s1, s2, s3) = Quad(deadPerSite[i][0], deadPerSite[i][1], deadPerSite[i][2], deadPerSite[i][3])
            trampPcs[i] = asm.pc
            emitAttachBridgeLongPressTrampoline(
                asm = asm,
                doc = doc,
                stringIds = stringIds,
                propsReg = site.propsReg,
                payloadReg = site.childrenReg,
                tagStrId = stringIds.getValue("copy"),
                requireNoExistingHandler = true,
                suppressPropStrId = stringIds.getValue("toBeShowedOnCaptionsSheet"),
                s0 = s0,
                s1 = s1,
                s2 = s2,
                s3 = s3,
                returnPc = movedCallPcs[i],
            )
        }

        val finalCode = asm.finish()
        HbcOpcodes.writeU32Le(finalCode, jmpPc0 + 1, (trampPcs[0] - jmpPc0).toLong() and 0xffffffffL)
        HbcOpcodes.writeU32Le(finalCode, jmpPc1 + 1, (trampPcs[1] - jmpPc1).toLong() and 0xffffffffL)

        return HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = orig,
            newCode = finalCode,
            newFrameSize = orig.frameSize,
            newHighestReadCacheIndex = maxOf(orig.highestReadCacheIndex, asm.highestReadCacheIndex),
            siteLabel = "${mutation.label}:DynamicAnimatedText",
            exceptionHandlerMap = multi.origToNewPc,
            exceptionHandlerEndMap = multi.origEndToNewPc,
        )
    }

    private fun patchGetBodyText(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.CopyText,
    ): RelocationResult {
        val orig = RNFBConfigGuardRewriter.findUniqueTarget(
            doc = doc,
            stringIds = stringIds,
            functionName = "getBodyText",
            requiredStrings = listOf("type", "text", "content"),
        )
        val typeId = stringIds.getValue("type")
        val textId = stringIds.getValue("text")
        val momentId = stringIds.getValue("moment")
        val captionId = stringIds.getValue("caption")
        val contentId = stringIds.getValue("content")
        val emptyId = stringIds.getValue("")
        val stringWordId = stringIds.getValue("string")

        return guardWithFallback(
            doc = doc,
            stringIds = stringIds,
            orig = orig,
            configKey = mutation.configKey,
            siteLabel = "${mutation.label}:getBodyText",
            minFrameSize = 6 + CALL2_OUTGOING_SLOTS,
        ) { asm, lblOrig ->
            val lblCheckMoment = asm.createLabel("checkMoment")
            val lblCheckDirectCap = asm.createLabel("checkDirectCap")
            val lblRetEmpty = asm.createLabel("retEmpty")

            // r3 = param1 (body)
            asm.loadParam(3, 1)
            asm.jmpFalse(3, lblRetEmpty)

            // If body.type === "text" -> fall through to stock origCode
            asm.getById(4, 3, typeId)
            asm.loadConstString(5, textId)
            asm.jStrictEqual(4, 5, lblOrig)

            // If body.type !== "moment" -> return ""
            asm.loadConstString(5, momentId)
            asm.jStrictNotEqual(4, 5, lblRetEmpty)

            // Check body.moment?.caption
            asm.getById(4, 3, momentId)
            asm.jmpFalse(4, lblCheckDirectCap)
            asm.getById(5, 4, captionId)
            asm.typeOf(0, 5)
            asm.loadConstString(2, stringWordId)
            asm.jStrictNotEqual(0, 2, lblCheckDirectCap)
            asm.ret(5)

            // Fallback: check body.caption or body.content
            asm.bind(lblCheckDirectCap)
            asm.getById(5, 3, captionId)
            asm.typeOf(0, 5)
            asm.loadConstString(2, stringWordId)
            asm.jStrictNotEqual(0, 2, lblCheckMoment)
            asm.ret(5)

            asm.bind(lblCheckMoment)
            asm.getById(5, 3, contentId)
            asm.typeOf(0, 5)
            asm.loadConstString(2, stringWordId)
            asm.jStrictNotEqual(0, 2, lblRetEmpty)
            asm.ret(5)

            asm.bind(lblRetEmpty)
            asm.loadConstString(0, emptyId)
            asm.ret(0)
        }
    }

    // =========================================================================
    // 3. FULL-RES AVATAR SAVE
    // =========================================================================

    fun applyAvatarSave(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.FullResAvatarSave,
    ): RelocationResult {
        val orig = RNFBConfigGuardRewriter.findUniqueTarget(
            doc = doc,
            stringIds = stringIds,
            functionName = "AvatarV2InnerCircle",
            requiredStrings = listOf("contactOrUser", "profile_picture_url", "LocketVectorDrawable", "Image"),
        )
        require(!orig.overflowed) { "AvatarV2InnerCircle fn#${orig.index} uses overflowed header." }
        require((orig.flags and FLAG_HAS_DEBUG_INFO) == 0) { "AvatarV2InnerCircle fn#${orig.index} carries debug info." }

        val origCode = doc.copySlice(orig.codeOffset, orig.codeSize)
        val profileUrlId = stringIds.getValue("profile_picture_url")
        val uriId = stringIds.getValue("uri")
        val sourceId = stringIds.getValue("source")
        val imageId = stringIds.getValue("Image")
        val jsxId = stringIds.getValue("jsx")
        val viewId = stringIds.getValue("View")
        val onTouchStartId = stringIds.getValue("onTouchStart")
        val childrenId = stringIds.getValue("children")
        val stringWordId = stringIds.getValue("string")
        val locketId = stringIds.getValue("locket")
        val colonId = stringIds.getValue(":")
        val avatarTagId = stringIds.getValue("avatar")
        val addListenerId = stringIds.getValue("addListener")
        val applyId = stringIds.getValue("apply")
        val bindId = stringIds.getValue("bind")

        // Discover the `profile_picture_url` FastImage render site and RN / jsx-runtime env slots structurally.
        val site = findAvatarFastImageSite(origCode, profileUrlId, uriId, sourceId, imageId, jsxId)

        // AvatarV2InnerCircle has NO stack-top calls, so allocate 6 dedicated scratch registers
        // dynamically above maxUsedLocalRegister + max outgoing call slots.
        val base = HbcDecoder.maxUsedLocalRegister(origCode) + 1
        val s0 = base
        val s1 = base + 1
        val s2 = base + 2
        val s3 = base + 3
        val s4 = base + 4
        val s5 = base + 5
        val outgoingSlots = maxOf(CALL3_OUTGOING_SLOTS, HbcOpcodes.maxFixedCallOutgoingSlots(origCode))
        val newFrameSize = maxOf(orig.frameSize, s5 + 1 + outgoingSlots)
        require(newFrameSize <= MAX_SMALL_FRAME_SIZE) {
            "AvatarV2InnerCircle newFrameSize=$newFrameSize exceeds SmallFuncHeader max."
        }

        val placeholder = byteArrayOf(OP_JMP_LONG, 0, 0, 0, 0)
        val inserted = HbcRelocator.insertAndAdjustJumpsWithMap(
            origCode = origCode,
            insertOff = site.afterCallPc,
            insertedBlock = placeholder,
            label = mutation.label,
        )
        val newBody = inserted.code
        val jmpSitePc = inserted.insertedAtPc
        val resumePc = inserted.origToNewPc.getValue(site.afterCallPc)

        val baseCache = maxOf(orig.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(newBody)) + 1
        val asm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = newBody.size + 320)
        asm.emitRaw(newBody)

        val trampStartPc = asm.pc
        val lblBack = asm.createLabel("avatarBack")
        val lblHaveMod = asm.createLabel("avatarHaveMod")

        // s0 = sourceObj.uri; require typeof s0 === "string" && truthy
        asm.jmpFalse(site.sourceObjReg, lblBack)
        asm.getById(s0, site.sourceObjReg, uriId)
        asm.typeOf(s1, s0)
        asm.loadConstString(s2, stringWordId)
        asm.jStrictNotEqual(s1, s2, lblBack)
        asm.jmpFalse(s0, lblBack)

        // Resolve VolumeKeyModule into s1 (uses s2, s3 as scratch)
        emitLoadVolumeKeyModule(
            asm = asm,
            doc = doc,
            stringIds = stringIds,
            rMod = s1,
            rTmp0 = s2,
            rTmp1 = s3,
            onLoaded = lblHaveMod,
            onMissing = lblBack,
        )

        asm.bind(lblHaveMod)
        // s2 = "locket:avatar:" + url
        asm.loadConstString(s2, locketId)
        asm.loadConstString(s3, colonId)
        asm.add(s2, s2, s3)
        asm.loadConstString(s4, avatarTagId)
        asm.add(s2, s2, s4)
        asm.add(s2, s2, s3)
        asm.add(s2, s2, s0)

        // s0 = [payload] (1-element args array so Function.prototype.apply drops RN's trailing SyntheticEvent!)
        asm.newArray(s0, 1)
        asm.putOwnByIndex(s0, s2, 0)

        // s3 = mod.addListener.apply.bind(mod.addListener, mod).bind(undefined, [payload])
        // TurboModule addListener(String) rejects >1 arg; apply(thisArg, argsArray) ignores extra event args.
        asm.getById(s2, s1, addListenerId)
        asm.jmpFalse(s2, lblBack)
        asm.getById(s4, s2, applyId)
        asm.jmpFalse(s4, lblBack)
        asm.getById(s5, s4, bindId)
        asm.jmpFalse(s5, lblBack)
        asm.call3(s1, s5, s4, s2, s1)
        asm.getById(s5, s1, bindId)
        asm.jmpFalse(s5, lblBack)
        asm.loadConstOp(OP_LOAD_CONST_UNDEFINED, s4)
        asm.call3(s3, s5, s1, s4, s0)

        // Re-emit GetEnvironment(0) into s0 so we never depend on site.envReg surviving stock code.
        asm.getEnvironment(s0, 0)
        // s4 = env[rnSlot].View (passive container — never steals responder from parent Pressable/Touchable!)
        asm.loadFromEnv(s4, s0, site.rnEnvSlot)
        asm.getById(s4, s4, viewId)
        asm.jmpFalse(s4, lblBack)

        // s5 = env[jsxSlot].jsx
        asm.loadFromEnv(s5, s0, site.jsxEnvSlot)
        asm.getById(s5, s5, jsxId)
        asm.jmpFalse(s5, lblBack)

        // props = { onTouchStart: bound, children: imageElement } (passive touch arm; native tracks 520ms hold!)
        asm.newObject(s2)
        asm.putNewOwnById(s2, s3, onTouchStartId)
        asm.putNewOwnById(s2, site.resultElemReg, childrenId)

        // resultElemReg = jsx(View, props)
        asm.loadConstOp(OP_LOAD_CONST_UNDEFINED, s0)
        asm.call3(site.resultElemReg, s5, s0, s4, s2)

        asm.bind(lblBack)
        val backPc = asm.pc
        asm.emitByte(OP_JMP_LONG)
        asm.emitI32Le(resumePc - backPc)

        val finalCode = asm.finish()
        HbcOpcodes.writeU32Le(finalCode, jmpSitePc + 1, (trampStartPc - jmpSitePc).toLong() and 0xffffffffL)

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

    // =========================================================================
    // 4. VOLUME ZOOM & CAMERA SELF-TIMER
    // =========================================================================

    fun applyVolumeZoomAndTimer(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.VolumeZoomAndTimer,
    ): RelocationResult {
        val sites = ArrayList<AppliedSite>(6)
        sites.addAll(patchUseVolumeKeysListener(doc, stringIds, mutation).sites)
        sites.addAll(patchHomeVolumeOnPressAndModeChange(doc, stringIds, mutation).sites)
        sites.addAll(patchCaptureSendButtonSelfTimer(doc, stringIds, mutation).sites)
        return RelocationResult(sites)
    }

    private fun patchUseVolumeKeysListener(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.VolumeZoomAndTimer,
    ): RelocationResult {
        val useVolFn = RNFBConfigGuardRewriter.findUniqueTarget(
            doc = doc,
            stringIds = stringIds,
            functionName = "useVolumeKeys",
            requiredStrings = listOf("onPress", "onLongPressStart", "onLongPressEnd", "useEffect"),
        )
        val useVolCode = doc.copySlice(useVolFn.codeOffset, useVolFn.codeSize)
        val volEventId = stringIds.getValue("VolumeKeyEvent")
        val effectFn = collectCreateClosureTargets(useVolCode)
            .distinct()
            .map { doc.readFunctionMeta(it) }
            .singleOrNull { HbcDecoder.containsAllStringRefs(doc, it, listOf(volEventId)) }
            ?: throw IllegalArgumentException("Could not locate VolumeKeyEvent effect closure in useVolumeKeys.")

        val pressId = stringIds.getValue("press")
        val lpStartId = stringIds.getValue("longPressStart")
        val lpEndId = stringIds.getValue("longPressEnd")
        val effectCode = doc.copySlice(effectFn.codeOffset, effectFn.codeSize)
        val listenerFn = collectCreateClosureTargets(effectCode)
            .distinct()
            .map { doc.readFunctionMeta(it) }
            .singleOrNull {
                HbcDecoder.containsAllStringRefs(doc, it, listOf(pressId, lpStartId, lpEndId))
            }
            ?: throw IllegalArgumentException("Could not locate VolumeKeyEvent listener closure.")

        require(!listenerFn.overflowed) { "VolumeKeyEvent listener fn#${listenerFn.index} uses overflowed header." }
        require((listenerFn.flags and FLAG_HAS_DEBUG_INFO) == 0) { "VolumeKeyEvent listener fn#${listenerFn.index} carries debug info." }

        val origCode = doc.copySlice(listenerFn.codeOffset, listenerFn.codeSize)
        val typeId = stringIds.getValue("type")
        val keyId = stringIds.getValue("key")
        val valueId = stringIds.getValue("value")
        val timerId = stringIds.getValue("timer")
        val fireId = stringIds.getValue("fire")
        val zoomId = stringIds.getValue("zoom")
        val countdownId = stringIds.getValue("countdown")

        // Uses r0..r5 + Call3 (9 outgoing slots) = 15.
        val newFrameSize = maxOf(listenerFn.frameSize, 6 + CALL3_OUTGOING_SLOTS)
        val baseCache = maxOf(listenerFn.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(origCode)) + 1
        val asm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = origCode.size + 220)

        val lblStock = asm.createLabel("volStock")
        val lblTimerSync = asm.createLabel("volTimerSync")
        val lblCheckZoom = asm.createLabel("volCheckZoom")
        val lblDone = asm.createLabel("volDone")

        // r0 = param1 (event)
        asm.loadParam(0, 1)
        asm.jmpFalse(0, lblDone)
        asm.getById(1, 0, typeId)

        // Case 1: event.type === "timer"
        //   - event.key === "fire" -> onPress("fire", 0) (triggers latest Photo capture or Video start)
        //   - otherwise            -> global["countdown"] = event.value
        asm.loadConstString(2, timerId)
        asm.jStrictNotEqual(1, 2, lblCheckZoom)
        asm.getById(4, 0, keyId)
        asm.loadConstString(2, fireId)
        asm.jStrictNotEqual(4, 2, lblTimerSync)

        asm.getEnvironment(2, 1)
        asm.loadFromEnv(3, 2, 0) // slot 0 = latest Home onPress
        asm.loadConstOp(OP_LOAD_CONST_NULL, 2)
        asm.jEqual(3, 2, lblDone)
        asm.loadConstInt(5, 0)
        asm.loadConstOp(OP_LOAD_CONST_UNDEFINED, 2)
        asm.call3(0, 3, 2, 4, 5)
        asm.jmp(lblDone)

        asm.bind(lblTimerSync)
        asm.getGlobalObject(3)
        asm.loadConstString(4, countdownId)
        asm.getById(5, 0, valueId)
        asm.putByVal(3, 4, 5)
        asm.jmp(lblDone)

        // Case 2: event.type === "zoom" -> onPress(event.key, event.value)
        asm.bind(lblCheckZoom)
        asm.loadConstString(2, zoomId)
        asm.jStrictNotEqual(1, 2, lblStock)
        asm.getEnvironment(2, 1)
        asm.loadFromEnv(3, 2, 0) // slot 0 = onPress
        asm.loadConstOp(OP_LOAD_CONST_NULL, 2)
        asm.jEqual(3, 2, lblDone)
        asm.getById(4, 0, keyId)
        asm.getById(5, 0, valueId)
        asm.loadConstOp(OP_LOAD_CONST_UNDEFINED, 2)
        asm.call3(0, 3, 2, 4, 5)

        asm.bind(lblDone)
        asm.loadConstOp(OP_LOAD_CONST_UNDEFINED, 0)
        asm.ret(0)

        // Stock path ("press" / "longPressStart" / "longPressEnd")
        asm.bind(lblStock)
        for (r in 0 until minOf(4, listenerFn.frameSize)) {
            asm.loadConstOp(OP_LOAD_CONST_UNDEFINED, r)
        }
        val prefixLen = asm.pc
        asm.emitRaw(origCode)

        return HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = listenerFn,
            newCode = asm.finish(),
            newFrameSize = newFrameSize,
            newHighestReadCacheIndex = maxOf(listenerFn.highestReadCacheIndex, asm.highestReadCacheIndex),
            siteLabel = "${mutation.label}:useVolumeKeysListener",
            exceptionHandlerDelta = prefixLen,
        )
    }

    private fun patchHomeVolumeOnPressAndModeChange(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.VolumeZoomAndTimer,
    ): RelocationResult {
        val homeFn = RNFBConfigGuardRewriter.findUniqueTarget(
            doc = doc,
            stringIds = stringIds,
            functionName = "Home",
            requiredStrings = listOf("useVolumeKeys", "useZoom", "useCameraDevice", "CameraZoomOverlay"),
        )
        val homeCode = doc.copySlice(homeFn.codeOffset, homeFn.codeSize)
        val homeSlots = extractHomeVolumeAndZoomSlots(doc, homeCode, stringIds)

        val zoomOnPressRes = patchHomeVolumeOnPress(doc, stringIds, homeSlots, mutation)
        val modeChangeRes = patchHomeCameraTypeChange(doc, stringIds, homeSlots.onCameraTypeChangeFn, mutation)
        return RelocationResult(zoomOnPressRes.sites + modeChangeRes.sites)
    }

    private fun patchHomeVolumeOnPress(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        slots: HomeVolumeZoomSlots,
        mutation: HermesMutation.VolumeZoomAndTimer,
    ): RelocationResult {
        val orig = slots.onPressFn
        require(!orig.overflowed) { "Home volume onPress fn#${orig.index} uses overflowed header." }
        require((orig.flags and FLAG_HAS_DEBUG_INFO) == 0) { "Home volume onPress fn#${orig.index} carries debug info." }

        val origCode = doc.copySlice(orig.codeOffset, orig.codeSize)
        val tapId = stringIds.getValue("tap")
        val currentId = stringIds.getValue("current")
        val tapSite = findCaptureTapBlockSite(origCode, currentId, tapId)
        val tapBlockPc = tapSite.tapBlockPc

        // Insert a 5-byte JmpLong right before the stock `captureButtonRef.current.tap()` block,
        // AFTER all stock visibility/focus/PRECAPTURE/VIDEO_RECORDING guards have already passed!
        // CRITICAL: `redirectTargetsAtInsertOff = true` so `PRECAPTURE`'s `JStrictEqual -> tapBlockPc`
        // lands on our trampoline entry instead of jumping past it onto stock shutter tap!
        val placeholder = byteArrayOf(OP_JMP_LONG, 0, 0, 0, 0)
        val inserted = HbcRelocator.insertAndAdjustJumpsWithMap(
            origCode = origCode,
            insertOff = tapBlockPc,
            insertedBlock = placeholder,
            label = "${mutation.label}:HomeVolumeOnPress",
            redirectTargetsAtInsertOff = true,
        )
        val newBody = inserted.code
        val jmpSitePc = inserted.insertedAtPc
        val stockTapPc = inserted.origToNewPc.getValue(tapBlockPc)

        // Dynamic high registers above stock maxReg so stock fallback touches ZERO stock registers!
        val base = HbcDecoder.maxUsedLocalRegister(origCode) + 1
        val rKey = base
        val rZoomObj = base + 1
        val rCurZoom = base + 2
        val rMinZoom = base + 3
        val rMaxZoom = base + 4
        val rStep = base + 5
        val rStops = base + 6
        val rTarget = base + 7
        val rT0 = base + 8
        val rT1 = base + 9
        val rT2 = base + 10
        val rT3 = base + 11
        val rHomeEnv = base + 12
        val outgoingSlots = maxOf(CALL3_OUTGOING_SLOTS, HbcOpcodes.maxFixedCallOutgoingSlots(origCode))
        val newFrameSize = maxOf(orig.frameSize, rHomeEnv + 1 + outgoingSlots)
        require(newFrameSize <= MAX_SMALL_FRAME_SIZE) {
            "Home volume onPress newFrameSize=$newFrameSize exceeds SmallFuncHeader max."
        }
        val baseCache = maxOf(orig.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(newBody)) + 1
        val asm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = newBody.size + 640)
        asm.emitRaw(newBody)

        val trampStartPc = asm.pc
        val lblStockTap = asm.createLabel("volStockTap")
        val lblTimerFire = asm.createLabel("volTimerFire")
        val lblClearFire = asm.createLabel("volClearFire")
        val lblIsZoom = asm.createLabel("volIsZoom")
        val lblZoomStops = asm.createLabel("volZoomStops")
        val lblSmoothDown = asm.createLabel("volSmoothDown")
        val lblApplyTarget = asm.createLabel("volApplyTarget")
        val lblRetUndef = asm.createLabel("volZoomRet")

        val upId = stringIds.getValue("up")
        val downId = stringIds.getValue("down")
        val fireId = stringIds.getValue("fire")
        val endKeyId = stringIds.getValue("end")
        val valueId = stringIds.getValue("value")
        val minZoomId = stringIds.getValue("minZoom")
        val maxZoomId = stringIds.getValue("maxZoom")
        val setId = stringIds.getValue("set")
        val withTimingId = stringIds.getValue("withTiming")
        val durationId = stringIds.getValue("duration")
        val stringWordId = stringIds.getValue("string")
        val jsonId = stringIds.getValue("JSON")
        val parseId = stringIds.getValue("parse")
        val arrayId = stringIds.getValue("Array")
        val isArrayId = stringIds.getValue("isArray")
        val lengthId = stringIds.getValue("length")

        // Dispatch param1 (using fresh high regs rKey/rZoomObj so lblStockTap clobbers ZERO stock regs):
        //   - "up" / "down" -> live Volume Zoom
        //   - "fire"        -> one-shot self-timer shutter fire (`global["end"] = 1; captureButtonRef.current?.tap(); global["end"] = 0`)
        //   - undefined     -> stock hardware shutter tap
        asm.loadParam(rKey, 1) // rKey = key ("up" / "down" / "fire" / undefined)
        asm.loadConstString(rZoomObj, upId)
        asm.jStrictEqual(rKey, rZoomObj, lblIsZoom)
        asm.loadConstString(rZoomObj, downId)
        asm.jStrictEqual(rKey, rZoomObj, lblIsZoom)
        asm.loadConstString(rZoomObj, fireId)
        asm.jStrictNotEqual(rKey, rZoomObj, lblStockTap)

        asm.bind(lblTimerFire)
        asm.getGlobalObject(rZoomObj)
        asm.loadConstString(rCurZoom, endKeyId)
        asm.loadConstInt(rMinZoom, 1)
        asm.putByVal(rZoomObj, rCurZoom, rMinZoom)

        asm.getEnvironment(rHomeEnv, 0)
        asm.loadFromEnv(rMaxZoom, rHomeEnv, tapSite.captureButtonRefEnvSlot)
        asm.getById(rMaxZoom, rMaxZoom, currentId)
        asm.loadConstOp(OP_LOAD_CONST_NULL, rStep)
        asm.jEqual(rMaxZoom, rStep, lblClearFire)
        asm.getById(rStep, rMaxZoom, tapId)
        asm.jmpFalse(rStep, lblClearFire)
        asm.call1(rStep, rStep, rMaxZoom)

        asm.bind(lblClearFire)
        asm.loadConstInt(rMinZoom, 0)
        asm.putByVal(rZoomObj, rCurZoom, rMinZoom)
        asm.jmp(lblRetUndef)

        asm.bind(lblIsZoom)
        asm.getEnvironment(rHomeEnv, 0)
        // rZoomObj = zoom SharedValue, rCurZoom = currentZoom (rZoomObj.value)
        asm.loadFromEnv(rZoomObj, rHomeEnv, slots.zoomEnvSlot)
        asm.jmpFalse(rZoomObj, lblRetUndef)
        asm.getById(rCurZoom, rZoomObj, valueId)

        // Read minZoom (rMinZoom) and maxZoom (rMaxZoom) from cameraDevice (env[deviceEnvSlot]), fallback 1.0..5.0
        asm.loadConstDouble(rMinZoom, 1.0)
        asm.loadConstDouble(rMaxZoom, 5.0)
        asm.loadFromEnv(rStep, rHomeEnv, slots.deviceEnvSlot)
        val lblHaveBounds = asm.createLabel("volHaveBounds")
        asm.jmpFalse(rStep, lblHaveBounds)
        asm.getById(rStops, rStep, minZoomId)
        val lblCheckMax = asm.createLabel("volCheckMax")
        asm.jmpFalse(rStops, lblCheckMax)
        asm.mov(rMinZoom, rStops)
        asm.bind(lblCheckMax)
        asm.getById(rStops, rStep, maxZoomId)
        asm.jmpFalse(rStops, lblHaveBounds)
        asm.mov(rMaxZoom, rStops)
        asm.bind(lblHaveBounds)

        // rStep = param2 (step: >0 for smooth zoom, <=0 for custom zoom stops)
        asm.loadParam(rStep, 2)
        asm.loadConstInt(rStops, 0)
        asm.jLessEqual(rStep, rStops, lblZoomStops)

        // --- Smooth zoom (±step clamped to [minZoom, maxZoom]) ---
        asm.loadConstString(rStops, upId)
        asm.jStrictNotEqual(rKey, rStops, lblSmoothDown)
        asm.add(rTarget, rCurZoom, rStep) // target = current + step
        asm.jLessEqual(rTarget, rMaxZoom, lblApplyTarget)
        asm.mov(rTarget, rMaxZoom)
        asm.jmp(lblApplyTarget)

        asm.bind(lblSmoothDown)
        asm.sub(rTarget, rCurZoom, rStep) // target = current - step
        asm.jGreaterEqual(rTarget, rMinZoom, lblApplyTarget)
        asm.mov(rTarget, rMinZoom)
        asm.jmp(lblApplyTarget)

        // --- Zoom stops mode: step UP or DOWN through RNFBConfigModule["maxZoom"] JSON stops ---
        asm.bind(lblZoomStops)
        val lblUseDefaultStops = asm.createLabel("volUseDefStops")
        val lblHaveStops = asm.createLabel("volHaveStops")
        val lblCheckCfgStops = asm.createLabel("volCheckCfgStops")

        RNFBConfigGuardRewriter.emitLoadConfigObject(
            asm = asm,
            doc = doc,
            stringIds = stringIds,
            r0 = rStops,
            r1 = rTarget,
            r2 = rT0,
            onLoaded = lblCheckCfgStops,
            onMissing = lblUseDefaultStops,
        )

        asm.bind(lblCheckCfgStops)
        asm.loadConstString(rT0, maxZoomId)
        asm.getByVal(rStops, rTarget, rT0)
        asm.typeOf(rT0, rStops)
        asm.loadConstString(rT1, stringWordId)
        asm.jStrictNotEqual(rT0, rT1, lblUseDefaultStops)
        val parseHandler = asm.emitSafeJsonParse(
            rDst = rStops,
            rInput = rStops,
            rTmp0 = rT0,
            rTmp1 = rT1,
            jsonStrId = jsonId,
            parseStrId = parseId,
            onError = lblUseDefaultStops,
        )
        asm.getGlobalObject(rT0)
        asm.getById(rT1, rT0, arrayId)
        asm.getById(rT2, rT1, isArrayId)
        asm.call2(rT0, rT2, rT1, rStops)
        asm.jmpFalse(rT0, lblUseDefaultStops)
        asm.getById(rT0, rStops, lengthId)
        asm.loadConstInt(rT1, 1)
        asm.jLess(rT0, rT1, lblUseDefaultStops)
        asm.jmp(lblHaveStops)

        asm.bind(lblUseDefaultStops)
        asm.newArray(rStops, mutation.defaultStops.size)
        for ((idx, v) in mutation.defaultStops.withIndex()) {
            asm.loadConstDouble(rT0, v)
            asm.putOwnByIndex(rStops, rT0, idx)
        }

        asm.bind(lblHaveStops)
        // rStops = stops array, rT0 = stops.length, rT1 = 0.05 epsilon
        asm.getById(rT0, rStops, lengthId)
        asm.loadConstDouble(rT1, 0.05)

        val lblStopsDown = asm.createLabel("volStopsDown")
        asm.loadConstString(rT2, upId)
        asm.jStrictNotEqual(rKey, rT2, lblStopsDown)

        // Walk UP: i = 0 .. len-1, find first clamped stop > currentZoom + 0.05
        val lblUpLoop = asm.createLabel("volUpLoop")
        val lblUpClampHi = asm.createLabel("volUpClampHi")
        val lblUpClamped = asm.createLabel("volUpClamped")
        val lblUpEnd = asm.createLabel("volUpEnd")

        asm.loadConstInt(rT2, 0) // i = 0
        asm.mov(rTarget, rCurZoom) // fallback = currentZoom (if already at max)
        asm.bind(lblUpLoop)
        asm.jGreaterEqual(rT2, rT0, lblUpEnd)
        asm.getByVal(rTarget, rStops, rT2) // s = stops[i]
        asm.jGreaterEqual(rTarget, rMinZoom, lblUpClampHi)
        asm.mov(rTarget, rMinZoom)
        asm.bind(lblUpClampHi)
        asm.jLessEqual(rTarget, rMaxZoom, lblUpClamped)
        asm.mov(rTarget, rMaxZoom)
        asm.bind(lblUpClamped)
        asm.sub(rT3, rTarget, rCurZoom) // s - currentZoom
        asm.jGreater(rT3, rT1, lblApplyTarget)
        asm.inc(rT2, rT2)
        asm.jmp(lblUpLoop)
        asm.bind(lblUpEnd)
        // Already at or above highest configured stop -> no-op (never snap backward if user pinched higher).
        asm.jmp(lblRetUndef)

        // Walk DOWN: i = len-1 .. 0, find first clamped stop < currentZoom - 0.05
        asm.bind(lblStopsDown)
        val lblDownLoop = asm.createLabel("volDownLoop")
        val lblDownClampHi = asm.createLabel("volDownClampHi")
        val lblDownClamped = asm.createLabel("volDownClamped")
        val lblDownEnd = asm.createLabel("volDownEnd")

        asm.dec(rT2, rT0) // i = len - 1
        asm.loadConstInt(rT3, 0)
        asm.mov(rTarget, rCurZoom)
        asm.bind(lblDownLoop)
        asm.loadConstInt(rT3, 0)
        asm.jLess(rT2, rT3, lblDownEnd)
        asm.getByVal(rTarget, rStops, rT2) // s = stops[i]
        asm.jGreaterEqual(rTarget, rMinZoom, lblDownClampHi)
        asm.mov(rTarget, rMinZoom)
        asm.bind(lblDownClampHi)
        asm.jLessEqual(rTarget, rMaxZoom, lblDownClamped)
        asm.mov(rTarget, rMaxZoom)
        asm.bind(lblDownClamped)
        asm.sub(rT3, rCurZoom, rTarget) // currentZoom - s
        asm.jGreater(rT3, rT1, lblApplyTarget)
        asm.dec(rT2, rT2)
        asm.jmp(lblDownLoop)
        asm.bind(lblDownEnd)
        // Already at or below lowest configured stop -> no-op.
        asm.jmp(lblRetUndef)

        // Apply rTarget via zoom.set(withTiming(rTarget, { duration: 150 }))
        asm.bind(lblApplyTarget)
        asm.getEnvironment(rT0, 1) // Home's module env (r9)
        asm.loadFromEnv(rT0, rT0, slots.reanimatedModEnvSlot)
        asm.getById(rT1, rT0, withTimingId)
        asm.newObject(rT2)
        asm.loadConstInt(rT3, 150)
        asm.putNewOwnById(rT2, rT3, durationId)
        asm.loadConstOp(OP_LOAD_CONST_UNDEFINED, rT0)
        asm.call3(rTarget, rT1, rT0, rTarget, rT2) // rTarget = withTiming(target, { duration: 150 })
        asm.getById(rT0, rZoomObj, setId)
        asm.call2(rTarget, rT0, rZoomObj, rTarget) // zoom.set(anim)

        asm.bind(lblRetUndef)
        asm.loadConstOp(OP_LOAD_CONST_UNDEFINED, rT0)
        asm.ret(rT0)

        asm.bind(lblStockTap)
        val backPc = asm.pc
        asm.emitByte(OP_JMP_LONG)
        asm.emitI32Le(stockTapPc - backPc)

        val finalCode = asm.finish()
        HbcOpcodes.writeU32Le(finalCode, jmpSitePc + 1, (trampStartPc - jmpSitePc).toLong() and 0xffffffffL)

        val allHandlers = HbcRelocator.remapExceptionHandlers(
            doc = doc,
            orig = orig,
            origToNewPc = inserted.origToNewPc,
            origEndToNewPc = inserted.origEndToNewPc,
        ) + listOf(parseHandler)
        return HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = orig,
            newCode = finalCode,
            newFrameSize = newFrameSize,
            newHighestReadCacheIndex = maxOf(orig.highestReadCacheIndex, asm.highestReadCacheIndex),
            siteLabel = "${mutation.label}:HomeVolumeOnPress",
            explicitExceptionHandlers = allHandlers,
        )
    }

    private fun patchHomeCameraTypeChange(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        orig: FunctionMeta,
        mutation: HermesMutation.VolumeZoomAndTimer,
    ): RelocationResult {
        require(!orig.overflowed) { "Home onCameraTypeChange fn#${orig.index} uses overflowed header." }
        require((orig.flags and FLAG_HAS_DEBUG_INFO) == 0) { "Home onCameraTypeChange fn#${orig.index} carries debug info." }
        val origCode = doc.copySlice(orig.codeOffset, orig.codeSize)

        val newFrameSize = maxOf(orig.frameSize, 4 + CALL2_OUTGOING_SLOTS)
        val baseCache = maxOf(orig.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(origCode)) + 1
        val asm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = origCode.size + 180)

        // Switching Photo <-> Video mid-countdown cancels any active native timer cleanly.
        emitSendTimerBridgeCommand(
            asm = asm,
            doc = doc,
            stringIds = stringIds,
            rMod = 0,
            rTmp0 = 1,
            rTmp1 = 2,
            rTmp2 = 3,
            secReg = null,
        )

        for (r in 0 until minOf(4, orig.frameSize)) {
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
            siteLabel = "${mutation.label}:HomeCameraTypeChange",
            exceptionHandlerDelta = prefixLen,
        )
    }

    private fun patchCaptureSendButtonSelfTimer(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.VolumeZoomAndTimer,
    ): RelocationResult {
        val slots = extractCaptureSendButtonSlots(doc, stringIds)
        val sites = ArrayList<AppliedSite>(3)
        sites.addAll(patchCapturePhotoSelfTimer(doc, stringIds, slots, mutation).sites)
        sites.addAll(patchCaptureVideoSelfTimer(doc, stringIds, slots, mutation).sites)
        sites.addAll(patchCaptureButtonTap(doc, stringIds, slots, mutation).sites)
        return RelocationResult(sites)
    }

    private fun patchCapturePhotoSelfTimer(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        slots: CaptureSendButtonSlots,
        mutation: HermesMutation.VolumeZoomAndTimer,
    ): RelocationResult {
        val orig = slots.photoWrapperFn
        require(!orig.overflowed) { "CaptureSendButton handlePhotoCapture wrapper fn#${orig.index} uses overflowed header." }
        require((orig.flags and FLAG_HAS_DEBUG_INFO) == 0) { "CaptureSendButton handlePhotoCapture wrapper fn#${orig.index} carries debug info." }
        val origCode = doc.copySlice(orig.codeOffset, orig.codeSize)

        val countdownId = stringIds.getValue("countdown")
        val endKeyId = stringIds.getValue("end")

        // Uses r0..r4 + Call2 (8 outgoing slots) = 13 (orig.frameSize = 13).
        val newFrameSize = maxOf(orig.frameSize, 5 + CALL2_OUTGOING_SLOTS)
        val baseCache = maxOf(orig.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(origCode)) + 1
        val asm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = origCode.size + 260)

        val lblStock = asm.createLabel("photoTimerStock")
        val lblCheckCountdown = asm.createLabel("photoTimerCheck")
        val lblRet = asm.createLabel("photoTimerRet")

        // 1. One-shot timer-fire bypass: if (global["end"] === 1) { global["end"] = 0; goto stock; }
        asm.getGlobalObject(0)
        asm.loadConstString(1, endKeyId)
        asm.getByVal(2, 0, 1)
        asm.loadConstInt(3, 1)
        asm.jStrictNotEqual(2, 3, lblCheckCountdown)
        asm.loadConstInt(3, 0)
        asm.putByVal(0, 1, 3)
        asm.jmp(lblStock)

        // 2. If !(global["countdown"] > 0) -> stock immediate capture.
        asm.bind(lblCheckCountdown)
        asm.loadConstString(1, countdownId)
        asm.getByVal(4, 0, 1)
        asm.loadConstInt(1, 0)
        asm.jLessEqual(4, 1, lblStock)

        // 3. Toggle countdown in native LocketBridgeDispatcher (start if idle, cancel if re-tapped)
        //    and reset the depressed shutter circle without entering MEDIA_PROCESSING!
        emitSendTimerBridgeCommand(
            asm = asm,
            doc = doc,
            stringIds = stringIds,
            rMod = 0,
            rTmp0 = 1,
            rTmp1 = 2,
            rTmp2 = 3,
            secReg = 4,
        )
        asm.getEnvironment(1, 1) // CaptureSendButton env (r3)
        asm.loadFromEnv(2, 1, slots.resetEnvSlot)
        asm.loadConstOp(OP_LOAD_CONST_UNDEFINED, 0)
        asm.jmpFalse(2, lblRet)
        asm.call1(2, 2, 0)

        asm.bind(lblRet)
        asm.loadConstOp(OP_LOAD_CONST_UNDEFINED, 0)
        asm.ret(0)

        // Stock immediate capture (sec <= 0 or timer-fire bypass)
        asm.bind(lblStock)
        for (r in 0 until minOf(4, orig.frameSize)) {
            asm.loadConstOp(OP_LOAD_CONST_UNDEFINED, r)
        }
        val prefixLen = asm.pc
        asm.emitRaw(origCode)

        // Relocates ONLY orig.index header to fresh tail — original shared 0x40f770 bytes stay untouched!
        return HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = orig,
            newCode = asm.finish(),
            newFrameSize = newFrameSize,
            newHighestReadCacheIndex = maxOf(orig.highestReadCacheIndex, asm.highestReadCacheIndex),
            siteLabel = "${mutation.label}:CapturePhotoSelfTimer",
            exceptionHandlerDelta = prefixLen,
        )
    }

    private fun patchCaptureVideoSelfTimer(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        slots: CaptureSendButtonSlots,
        mutation: HermesMutation.VolumeZoomAndTimer,
    ): RelocationResult {
        val orig = slots.startVideoFn
        require(!orig.overflowed) { "CaptureSendButton handleStartVideoRecording fn#${orig.index} uses overflowed header." }
        require((orig.flags and FLAG_HAS_DEBUG_INFO) == 0) { "CaptureSendButton handleStartVideoRecording fn#${orig.index} carries debug info." }
        val origCode = doc.copySlice(orig.codeOffset, orig.codeSize)

        val countdownId = stringIds.getValue("countdown")
        val endKeyId = stringIds.getValue("end")
        val swLongPressId = stringIds.getValue("software-long-press")
        val hwLongPressId = stringIds.getValue("hardware-long-press")

        // Uses r0..r6 + Call2 (8 outgoing slots) = 15.
        val newFrameSize = maxOf(orig.frameSize, 7 + CALL2_OUTGOING_SLOTS)
        val baseCache = maxOf(orig.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(origCode)) + 1
        val asm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = origCode.size + 360)

        val lblStock = asm.createLabel("vidTimerStock")
        val lblCheckLongPress = asm.createLabel("vidTimerCheckLp")
        val lblLongPress = asm.createLabel("vidTimerLp")
        val lblRet = asm.createLabel("vidTimerRet")

        // 1. One-shot timer-fire bypass: if (global["end"] === 1) { global["end"] = 0; goto stock; }
        asm.getGlobalObject(0)
        asm.loadConstString(1, endKeyId)
        asm.getByVal(2, 0, 1)
        asm.loadConstInt(3, 1)
        asm.jStrictNotEqual(2, 3, lblCheckLongPress)
        asm.loadConstInt(3, 0)
        asm.putByVal(0, 1, 3)
        asm.jmp(lblStock)

        // 2. Press-and-hold ('software-long-press' / 'hardware-long-press') records immediately while held
        //    and cancels any pending tap countdown so the two never collide.
        asm.bind(lblCheckLongPress)
        asm.loadParam(5, 1)
        asm.loadConstString(6, swLongPressId)
        asm.jStrictEqual(5, 6, lblLongPress)
        asm.loadConstString(6, hwLongPressId)
        asm.jStrictEqual(5, 6, lblLongPress)

        // 3. If !(global["countdown"] > 0) -> stock immediate video recording.
        asm.loadConstString(1, countdownId)
        asm.getByVal(4, 0, 1)
        asm.loadConstInt(1, 0)
        asm.jLessEqual(4, 1, lblStock)

        // 4. Tap-to-record with timer ON: toggle countdown in native coordinator and restore idle circle
        //    (without morphing to red square, starting progressBar, or entering VIDEO_RECORDING yet!).
        emitSendTimerBridgeCommand(
            asm = asm,
            doc = doc,
            stringIds = stringIds,
            rMod = 0,
            rTmp0 = 1,
            rTmp1 = 2,
            rTmp2 = 3,
            secReg = 4,
        )
        asm.getEnvironment(1, 0) // CaptureSendButton env (r3)
        asm.loadFromEnv(2, 1, slots.resetEnvSlot)
        asm.loadConstOp(OP_LOAD_CONST_UNDEFINED, 0)
        asm.jmpFalse(2, lblRet)
        asm.call1(2, 2, 0)

        asm.bind(lblRet)
        asm.loadConstOp(OP_LOAD_CONST_UNDEFINED, 0)
        asm.ret(0)

        asm.bind(lblLongPress)
        emitSendTimerBridgeCommand(
            asm = asm,
            doc = doc,
            stringIds = stringIds,
            rMod = 0,
            rTmp0 = 1,
            rTmp1 = 2,
            rTmp2 = 3,
            secReg = null,
        )

        // Stock immediate video recording (putCenterCircleInRecordingMode + startProgressBar + onStartRecording)
        asm.bind(lblStock)
        for (r in 0 until minOf(4, orig.frameSize)) {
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
            siteLabel = "${mutation.label}:CaptureVideoSelfTimer",
            exceptionHandlerDelta = prefixLen,
        )
    }

    private fun patchCaptureButtonTap(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        slots: CaptureSendButtonSlots,
        mutation: HermesMutation.VolumeZoomAndTimer,
    ): RelocationResult {
        val orig = slots.tapFn
        require(!orig.overflowed) { "CaptureSendButton tap fn#${orig.index} uses overflowed header." }
        require((orig.flags and FLAG_HAS_DEBUG_INFO) == 0) { "CaptureSendButton tap fn#${orig.index} carries debug info." }
        val origCode = doc.copySlice(orig.codeOffset, orig.codeSize)

        val hwTapId = stringIds.getValue("hardware-tap")
        val endKeyId = stringIds.getValue("end")
        val countdownId = stringIds.getValue("countdown")
        val photoAfterCallPc = findPhotoTapAfterCaptureCallPc(origCode, hwTapId)
        val photoHapticsTailPc = findPhotoTapHapticsTailPc(origCode, photoAfterCallPc)

        // Dynamic high registers above stock maxReg so prologue/trampoline never clobber stock regs.
        val base = HbcDecoder.maxUsedLocalRegister(origCode) + 1
        val rIsTimerFire = base
        val rT0 = base + 1
        val rT1 = base + 2
        val rT2 = base + 3
        val rT3 = base + 4
        val outgoingSlots = maxOf(CALL2_OUTGOING_SLOTS, HbcOpcodes.maxFixedCallOutgoingSlots(origCode))
        val newFrameSize = maxOf(orig.frameSize, rT3 + 1 + outgoingSlots)
        require(newFrameSize <= MAX_SMALL_FRAME_SIZE) {
            "CaptureButtonTap newFrameSize=$newFrameSize exceeds SmallFuncHeader max."
        }

        // Assemble prologue: record `rIsTimerFire = (global["end"] === 1) ? 1 : 0`; if firing while already
        // recording, consume the flag and return early so a timer fire can NEVER stop an active recording!
        val prologueAsm = HbcAssembler(doc, initialReadCacheIndex = 1, initialCapacity = 96)
        val lblPrologueDone = prologueAsm.createLabel("tapPrologueDone")
        prologueAsm.loadConstInt(rIsTimerFire, 0)
        prologueAsm.getGlobalObject(rT0)
        prologueAsm.loadConstString(rT1, endKeyId)
        prologueAsm.getByVal(rT2, rT0, rT1)
        prologueAsm.loadConstInt(rT3, 1)
        prologueAsm.jStrictNotEqual(rT2, rT3, lblPrologueDone)
        prologueAsm.loadConstInt(rIsTimerFire, 1)
        prologueAsm.getEnvironment(rT2, 0)
        prologueAsm.loadFromEnv(rT3, rT2, slots.isRecordingEnvSlot)
        prologueAsm.jmpFalse(rT3, lblPrologueDone)
        prologueAsm.loadConstInt(rT2, 0)
        prologueAsm.putByVal(rT0, rT1, rT2)
        prologueAsm.loadConstOp(OP_LOAD_CONST_UNDEFINED, rT2)
        prologueAsm.ret(rT2)
        prologueAsm.bind(lblPrologueDone)
        val prologueBytes = prologueAsm.finish()

        // Insert prologue + 5-byte JmpLong right after `handlePhotoCapture('hardware-tap')` in one pass.
        val placeholder = byteArrayOf(OP_JMP_LONG, 0, 0, 0, 0)
        val multi = HbcRelocator.insertMultipleAndAdjustJumps(
            origCode = origCode,
            insertions = listOf(InsertionSite(photoAfterCallPc, placeholder)),
            label = "${mutation.label}:CaptureButtonTap",
            prologue = prologueBytes,
        )
        val body = multi.code
        val absJmpSitePc = multi.insertedAtPc.getValue(photoAfterCallPc)
        val resumeAbsPc = multi.origToNewPc.getValue(photoAfterCallPc)
        val hapticsTailAbsPc = multi.origToNewPc.getValue(photoHapticsTailPc)

        val baseCache = maxOf(orig.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(body)) + 1
        val asm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = body.size + 96)
        asm.emitRaw(body)

        // Trampoline after `handlePhotoCapture('hardware-tap')`:
        // If timer-fired (rIsTimerFire !== 0) or countdown <= 0 -> jump to resumeAbsPc.
        // If user pressed hardware Volume shutter with countdown > 0 -> skip depress/pulse, jump to hapticsTailAbsPc.
        val trampStartPc = asm.pc
        val lblRunDepress = asm.createLabel("tapRunDepress")
        asm.jmpTrue(rIsTimerFire, lblRunDepress)
        asm.getGlobalObject(rT0)
        asm.loadConstString(rT1, countdownId)
        asm.getByVal(rT0, rT0, rT1)
        asm.loadConstInt(rT1, 0)
        asm.jLessEqual(rT0, rT1, lblRunDepress)
        val toHapticsPc = asm.pc
        asm.emitByte(OP_JMP_LONG)
        asm.emitI32Le(hapticsTailAbsPc - toHapticsPc)

        asm.bind(lblRunDepress)
        val toResumePc = asm.pc
        asm.emitByte(OP_JMP_LONG)
        asm.emitI32Le(resumeAbsPc - toResumePc)

        val finalCode = asm.finish()
        HbcOpcodes.writeU32Le(finalCode, absJmpSitePc + 1, (trampStartPc - absJmpSitePc).toLong() and 0xffffffffL)

        return HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = orig,
            newCode = finalCode,
            newFrameSize = newFrameSize,
            newHighestReadCacheIndex = maxOf(orig.highestReadCacheIndex, asm.highestReadCacheIndex),
            siteLabel = "${mutation.label}:CaptureButtonTap",
            exceptionHandlerMap = multi.origToNewPc,
            exceptionHandlerEndMap = multi.origEndToNewPc,
        )
    }

    /**
     * Emits `VolumeKeyModule.addListener("locket:timer:" + (secReg ?: 0))` safely, skipping if the
     * native module is unavailable. Clobbers [rMod], [rTmp0], [rTmp1], [rTmp2].
     */
    private fun emitSendTimerBridgeCommand(
        asm: HbcAssembler,
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        rMod: Int,
        rTmp0: Int,
        rTmp1: Int,
        rTmp2: Int,
        secReg: Int?,
    ) {
        val locketId = stringIds.getValue("locket")
        val colonId = stringIds.getValue(":")
        val timerId = stringIds.getValue("timer")
        val addListenerId = stringIds.getValue("addListener")

        val lblHaveMod = asm.createLabel("timerBridgeMod")
        val lblSkip = asm.createLabel("timerBridgeSkip")

        emitLoadVolumeKeyModule(
            asm = asm,
            doc = doc,
            stringIds = stringIds,
            rMod = rMod,
            rTmp0 = rTmp0,
            rTmp1 = rTmp1,
            onLoaded = lblHaveMod,
            onMissing = lblSkip,
        )
        asm.bind(lblHaveMod)
        asm.loadConstString(rTmp0, locketId)
        asm.loadConstString(rTmp1, colonId)
        asm.add(rTmp0, rTmp0, rTmp1)
        asm.loadConstString(rTmp2, timerId)
        asm.add(rTmp0, rTmp0, rTmp2)
        asm.add(rTmp0, rTmp0, rTmp1)
        if (secReg != null) {
            asm.add(rTmp0, rTmp0, secReg)
        } else {
            asm.loadConstInt(rTmp2, 0)
            asm.add(rTmp0, rTmp0, rTmp2)
        }
        asm.getById(rTmp1, rMod, addListenerId)
        asm.jmpFalse(rTmp1, lblSkip)
        asm.call2(rTmp0, rTmp1, rMod, rTmp0)
        asm.bind(lblSkip)
    }

    // =========================================================================
    // SHARED EMITTERS & STRUCTURAL DISCOVERY HELPERS
    // =========================================================================

    private fun emitReadBadgeString(
        asm: HbcAssembler,
        stringIds: Map<String, Int>,
        rConst: Int,
        rDst: Int,
        rTmp: Int,
        badgeKeyId: Int,
        defaultShowBadge: Boolean,
    ) {
        val stringWordId = stringIds.getValue("string")
        val lblFallback = asm.createLabel("badgeFallback")
        val lblDone = asm.createLabel("badgeDone")

        asm.loadConstString(rTmp, badgeKeyId)
        asm.getByVal(rDst, rConst, rTmp)
        asm.typeOf(rTmp, rDst)
        asm.loadConstString(rConst, stringWordId)
        // Note: preserve rConst? Callers don't reuse rConst after emitReadBadgeString; use rTmp safely.
        // Wait: restore-free pattern using rDst + rTmp only:
        // Rewrite cleanly without clobbering rConst!
        asm.jStrictEqual(rTmp, rConst, lblDone)

        asm.bind(lblFallback)
        if (defaultShowBadge) {
            // Fallback string "[removed] " built strictly from stock HBC strings.
            asm.loadConstString(rDst, stringIds.getValue("["))
            asm.loadConstString(rTmp, stringIds.getValue("removed"))
            asm.add(rDst, rDst, rTmp)
            asm.loadConstString(rTmp, stringIds.getValue("]"))
            asm.add(rDst, rDst, rTmp)
            asm.loadConstString(rTmp, stringIds.getValue(" "))
            asm.add(rDst, rDst, rTmp)
        } else {
            asm.loadConstString(rDst, stringIds.getValue(""))
        }
        asm.bind(lblDone)
    }

    private fun emitReadBadgeStringPreserve(
        asm: HbcAssembler,
        stringIds: Map<String, Int>,
        rConst: Int,
        rDst: Int,
        rTmp0: Int,
        rTmp1: Int,
        badgeKeyId: Int,
        defaultShowBadge: Boolean,
    ) {
        val stringWordId = stringIds.getValue("string")
        val lblFallback = asm.createLabel("badgeP_fb")
        val lblDone = asm.createLabel("badgeP_done")

        asm.loadConstString(rTmp0, badgeKeyId)
        asm.getByVal(rDst, rConst, rTmp0)
        asm.typeOf(rTmp0, rDst)
        asm.loadConstString(rTmp1, stringWordId)
        asm.jStrictEqual(rTmp0, rTmp1, lblDone)

        asm.bind(lblFallback)
        if (defaultShowBadge) {
            asm.loadConstString(rDst, stringIds.getValue("["))
            asm.loadConstString(rTmp0, stringIds.getValue("removed"))
            asm.add(rDst, rDst, rTmp0)
            asm.loadConstString(rTmp0, stringIds.getValue("]"))
            asm.add(rDst, rDst, rTmp0)
            asm.loadConstString(rTmp0, stringIds.getValue(" "))
            asm.add(rDst, rDst, rTmp0)
        } else {
            asm.loadConstString(rDst, stringIds.getValue(""))
        }
        asm.bind(lblDone)
    }

    private fun emitReadModeCode(
        asm: HbcAssembler,
        stringIds: Map<String, Int>,
        rConst: Int,
        rDst: Int,
        rTmp0: Int,
        rTmp1: Int,
        modeKeyId: Int,
        defaultMode: Int,
    ) {
        val numberWordId = stringIds.getValue("number")
        val lblDone = asm.createLabel("mode_done")
        asm.loadConstString(rTmp0, modeKeyId)
        asm.getByVal(rDst, rConst, rTmp0)
        asm.typeOf(rTmp0, rDst)
        asm.loadConstString(rTmp1, numberWordId)
        asm.jStrictEqual(rTmp0, rTmp1, lblDone)
        asm.loadConstInt(rDst, defaultMode)
        asm.bind(lblDone)
    }

    private fun emitReadRetentionMs(
        asm: HbcAssembler,
        stringIds: Map<String, Int>,
        rConst: Int,
        rDst: Int,
        rTmp0: Int,
        rTmp1: Int,
        ttlKeyId: Int,
        defaultRetentionMs: Double,
    ) {
        val numberWordId = stringIds.getValue("number")
        val lblDone = asm.createLabel("ttl_done")
        asm.loadConstString(rTmp0, ttlKeyId)
        asm.getByVal(rDst, rConst, rTmp0)
        asm.typeOf(rTmp0, rDst)
        asm.loadConstString(rTmp1, numberWordId)
        asm.jStrictEqual(rTmp0, rTmp1, lblDone)
        asm.loadConstDouble(rDst, defaultRetentionMs)
        asm.bind(lblDone)
    }

    private fun emitEnsureUnsendVault(
        asm: HbcAssembler,
        stringIds: Map<String, Int>,
        rConst: Int,
        rVault: Int,
        rT0: Int,
        rT1: Int,
        rT2: Int,
        vaultKeyId: Int,
    ): Triple<Int, Int, Int> {
        val deletedUidsId = stringIds.getValue("deletedMessageUids")
        val dataId = stringIds.getValue("data")
        val conversationsId = stringIds.getValue("conversations")
        val stringWordId = stringIds.getValue("string")
        val lengthId = stringIds.getValue("length")
        val jsonId = stringIds.getValue("JSON")
        val parseId = stringIds.getValue("parse")

        val lblHaveVault = asm.createLabel("uvHaveV")
        val lblHaveData = asm.createLabel("uvHaveData")
        val lblEmptyData = asm.createLabel("uvEmptyData")
        val lblStoreData = asm.createLabel("uvStoreData")

        asm.getGlobalObject(rT0)
        asm.loadConstString(rT1, deletedUidsId)
        asm.getByVal(rVault, rT0, rT1)
        asm.jmpTrue(rVault, lblHaveVault)
        asm.newObject(rVault)
        asm.putByVal(rT0, rT1, rVault)
        asm.bind(lblHaveVault)

        asm.getById(rT0, rVault, dataId)
        asm.jmpTrue(rT0, lblHaveData)

        // Hydrate once from RNFBConfigModule["deletedMoment"] JSON string
        asm.loadConstString(rT0, vaultKeyId)
        asm.getByVal(rT1, rConst, rT0)
        asm.typeOf(rT0, rT1)
        asm.loadConstString(rT2, stringWordId)
        asm.jStrictNotEqual(rT0, rT2, lblEmptyData)
        asm.getById(rT0, rT1, lengthId)
        asm.loadConstInt(rT2, 3)
        asm.jLess(rT0, rT2, lblEmptyData)
        val parseHandler = asm.emitSafeJsonParse(
            rDst = rT0,
            rInput = rT1,
            rTmp0 = rT0,
            rTmp1 = rT2,
            jsonStrId = jsonId,
            parseStrId = parseId,
            onError = lblEmptyData,
        )
        asm.jmpFalse(rT0, lblEmptyData)
        asm.getById(rT0, rT0, conversationsId)
        asm.jmpTrue(rT0, lblStoreData)

        asm.bind(lblEmptyData)
        asm.newObject(rT0)
        asm.bind(lblStoreData)
        asm.loadConstString(rT1, dataId)
        asm.putByVal(rVault, rT1, rT0)
        asm.bind(lblHaveData)
        return parseHandler
    }

    private fun emitSendUnsendBridge(
        asm: HbcAssembler,
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        rPayload: Int,
        rT0: Int,
        rT1: Int,
        rT2: Int,
        rT3: Int,
    ) {
        val jsonId = stringIds.getValue("JSON")
        val stringifyId = stringIds.getValue("stringify")
        val locketId = stringIds.getValue("locket")
        val colonId = stringIds.getValue(":")
        val unsendId = stringIds.getValue("unsend")
        val addListenerId = stringIds.getValue("addListener")

        val lblModLoaded = asm.createLabel("ubLoaded")
        val lblDone = asm.createLabel("ubDone")

        emitLoadVolumeKeyModule(
            asm = asm,
            doc = doc,
            stringIds = stringIds,
            rMod = rT0,
            rTmp0 = rT1,
            rTmp1 = rT2,
            onLoaded = lblModLoaded,
            onMissing = lblDone,
        )
        asm.bind(lblModLoaded)
        asm.getById(rT3, rT0, addListenerId)
        asm.jmpFalse(rT3, lblDone)

        // rT1 = "locket:unsend:" + JSON.stringify(rPayload)
        asm.getGlobalObject(rT1)
        asm.getById(rT2, rT1, jsonId)
        asm.getById(rT1, rT2, stringifyId)
        asm.call2(rT2, rT1, rT2, rPayload)
        asm.jmpFalse(rT2, lblDone)
        asm.loadConstString(rT1, locketId)
        asm.loadConstString(rPayload, colonId)
        asm.add(rT1, rT1, rPayload)
        asm.loadConstString(rPayload, unsendId)
        asm.add(rT1, rT1, rPayload)
        asm.loadConstString(rPayload, colonId)
        asm.add(rT1, rT1, rPayload)
        asm.add(rT1, rT1, rT2)
        asm.call2(rT1, rT3, rT0, rT1)
        asm.bind(lblDone)
    }

    /**
     * Resolves and caches `VolumeKeyModule` onto `global["VolumeKeyModule"]` (trying Bridgeless
     * `__turboModuleProxy("VolumeKeyModule")` then Old Arch `nativeModuleProxy["VolumeKeyModule"]`).
     */
    private fun emitLoadVolumeKeyModule(
        asm: HbcAssembler,
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        rMod: Int,
        rTmp0: Int,
        rTmp1: Int,
        onLoaded: HbcAssembler.Label,
        onMissing: HbcAssembler.Label,
    ) {
        val turboProxyId = stringIds["__turboModuleProxy"]
        val legacyProxyId = stringIds["nativeModuleProxy"]
        val modNameId = stringIds.getValue("VolumeKeyModule")
        require(turboProxyId != null || legacyProxyId != null) {
            "Bundle lacks both '__turboModuleProxy' and 'nativeModuleProxy'."
        }

        val lblTryLegacy = asm.createLabel("vkTryLegacy")
        val lblCacheMod = asm.createLabel("vkCacheMod")

        // Fast path: rMod = global["VolumeKeyModule"]; if (rMod) goto onLoaded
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

    private fun emitAttachBridgeLongPressTrampoline(
        asm: HbcAssembler,
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        propsReg: Int,
        payloadReg: Int,
        tagStrId: Int,
        requireNoExistingHandler: Boolean,
        suppressPropStrId: Int? = null,
        s0: Int,
        s1: Int,
        s2: Int,
        s3: Int,
        returnPc: Int,
    ) {
        val lblBack = asm.createLabel("copyBack")
        val lblHaveMod = asm.createLabel("copyHaveMod")
        val stringWordId = stringIds.getValue("string")
        val onLongPressId = stringIds.getValue("onLongPress")
        val locketId = stringIds.getValue("locket")
        val colonId = stringIds.getValue(":")
        val addListenerId = stringIds.getValue("addListener")
        val applyId = stringIds.getValue("apply")
        val bindId = stringIds.getValue("bind")

        // Require typeof payloadReg === "string" && payloadReg.length > 0 (truthy)
        asm.typeOf(s0, payloadReg)
        asm.loadConstString(s1, stringWordId)
        asm.jStrictNotEqual(s0, s1, lblBack)
        asm.jmpFalse(payloadReg, lblBack)

        if (requireNoExistingHandler) {
            asm.loadConstString(s1, onLongPressId)
            asm.getByVal(s0, propsReg, s1)
            asm.jmpTrue(s0, lblBack)
        }

        if (suppressPropStrId != null) {
            asm.loadConstString(s1, suppressPropStrId)
            asm.getByVal(s0, propsReg, s1)
            asm.jmpTrue(s0, lblBack)
        }

        emitLoadVolumeKeyModule(
            asm = asm,
            doc = doc,
            stringIds = stringIds,
            rMod = s0,
            rTmp0 = s1,
            rTmp1 = s2,
            onLoaded = lblHaveMod,
            onMissing = lblBack,
        )

        asm.bind(lblHaveMod)
        // Step 1: s0 = mod.addListener.apply.bind(mod.addListener, mod)
        // Using Function.prototype.apply discards RN's trailing SyntheticEvent so TurboModule addListener(String)
        // always receives exactly 1 argument instead of crashing with "called with 2 arguments (expected: 1)".
        asm.getById(s1, s0, addListenerId)
        asm.jmpFalse(s1, lblBack)
        asm.getById(s2, s1, applyId)
        asm.jmpFalse(s2, lblBack)
        asm.getById(s3, s2, bindId)
        asm.jmpFalse(s3, lblBack)
        asm.call3(s0, s3, s2, s1, s0)

        // Step 2: s1 = "locket:<tag>:" + payloadReg; s2 = [s1]
        asm.loadConstString(s1, locketId)
        asm.loadConstString(s2, colonId)
        asm.add(s1, s1, s2)
        asm.loadConstString(s3, tagStrId)
        asm.add(s1, s1, s3)
        asm.add(s1, s1, s2)
        asm.add(s1, s1, payloadReg)
        asm.newArray(s2, 1)
        asm.putOwnByIndex(s2, s1, 0)

        // Step 3: s1 = step1.bind(undefined, [payload])
        asm.getById(s3, s0, bindId)
        asm.jmpFalse(s3, lblBack)
        asm.loadConstOp(OP_LOAD_CONST_UNDEFINED, s1)
        asm.call3(s1, s3, s0, s1, s2)

        // props["onLongPress"] = handler
        asm.loadConstString(s2, onLongPressId)
        asm.putByVal(propsReg, s2, s1)

        asm.bind(lblBack)
        val backPc = asm.pc
        asm.emitByte(OP_JMP_LONG)
        asm.emitI32Le(returnPc - backPc)
    }

    private fun guardWithFallback(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        orig: FunctionMeta,
        configKey: String,
        siteLabel: String,
        minFrameSize: Int,
        emitStub: (asm: HbcAssembler, lblOrig: HbcAssembler.Label) -> Unit,
    ): RelocationResult = RNFBConfigGuardRewriter.guardFunctionBodyWithFallback(
        doc = doc,
        stringIds = stringIds,
        orig = orig,
        configKey = configKey,
        siteLabel = siteLabel,
        minFrameSize = minFrameSize,
        emitStub = { asm, lblOrig, _ -> emitStub(asm, lblOrig) },
    )

    private fun collectCreateClosureTargets(code: ByteArray): List<Int> {
        val result = ArrayList<Int>()
        var pos = 0
        while (pos < code.size) {
            val op = code[pos]
            val len = HbcOpcodes.stepInstruction(code, pos, code.size)
            when (op) {
                OP_CREATE_CLOSURE, OP_CREATE_GENERATOR_CLOSURE, OP_CREATE_GENERATOR ->
                    result.add(HbcOpcodes.readU16Le(code, pos + 3))
                OP_CREATE_CLOSURE_LONG_INDEX, OP_CREATE_GENERATOR_CLOSURE_LONG_INDEX, OP_CREATE_GENERATOR_LONG_INDEX ->
                    result.add(HbcOpcodes.readI32Le(code, pos + 3))
            }
            pos += len
        }
        return result
    }

    private fun findFirstEnv0LoadSlot(code: ByteArray): Int {
        var pos = 0
        var env0Reg = -1
        while (pos < code.size) {
            val op = code[pos]
            val len = HbcOpcodes.stepInstruction(code, pos, code.size)
            when (op) {
                OP_GET_ENVIRONMENT -> {
                    val dst = code[pos + 1].toInt() and 0xff
                    val lvl = code[pos + 2].toInt() and 0xff
                    if (lvl == 0) env0Reg = dst
                }
                OP_LOAD_FROM_ENVIRONMENT -> {
                    val env = code[pos + 2].toInt() and 0xff
                    if (env == env0Reg) return code[pos + 3].toInt() and 0xff
                }
                OP_LOAD_FROM_ENVIRONMENT_L -> {
                    val env = code[pos + 2].toInt() and 0xff
                    if (env == env0Reg) return HbcOpcodes.readU16Le(code, pos + 3)
                }
            }
            pos += len
        }
        throw IllegalArgumentException("Could not resolve env[0] messages slot in DM unsend closure.")
    }

    private data class GroupWhereClauseSite(
        val whereCallPc: Int,
        val whereFnReg: Int,
        val queryReg: Int,
        val condReg: Int,
        val eqReg: Int,
        val drizzleOpsReg: Int,
        val schemaReg: Int,
        val undefReg: Int,
    )

    private fun findGroupWhereClauseSite(
        code: ByteArray,
        eqId: Int,
        andId: Int,
        isNullId: Int,
        deletedAtId: Int,
        messagesId: Int,
    ): GroupWhereClauseSite {
        var pos = 0
        var eqFnReg = -1
        var eqResultReg = -1
        var andFnReg = -1
        var drizzleOpsReg = -1
        var schemaReg = -1
        var undefReg = -1
        var sawIsNull = false
        var sawDeletedAt = false
        var andResultReg = -1

        while (pos < code.size) {
            val op = code[pos]
            val len = HbcOpcodes.stepInstruction(code, pos, code.size)
            val sid = readGetByIdStringId(code, pos)
            if (sid != null) {
                val dst = code[pos + 1].toInt() and 0xff
                val obj = code[pos + 2].toInt() and 0xff
                if (sid == eqId) {
                    eqFnReg = dst
                    drizzleOpsReg = obj
                }
                if (sid == andId) andFnReg = dst
                if (sid == messagesId && schemaReg < 0) schemaReg = obj
                if (sid == isNullId) sawIsNull = true
                if (sid == deletedAtId && sawIsNull) sawDeletedAt = true
            } else if (op == OP_LOAD_CONST_UNDEFINED && undefReg < 0) {
                undefReg = code[pos + 1].toInt() and 0xff
            } else if (op == OP_CALL3) {
                val dst = code[pos + 1].toInt() and 0xff
                val callee = code[pos + 2].toInt() and 0xff
                if (callee == eqFnReg && eqResultReg < 0) {
                    eqResultReg = dst
                } else if (callee == andFnReg && sawDeletedAt) {
                    andResultReg = dst
                }
            } else if (op == OP_CALL2 && andResultReg >= 0) {
                val callee = code[pos + 2].toInt() and 0xff
                val thisArg = code[pos + 3].toInt() and 0xff
                val arg0 = code[pos + 4].toInt() and 0xff
                if (arg0 == andResultReg && eqResultReg >= 0 && drizzleOpsReg >= 0 && schemaReg >= 0 && undefReg >= 0) {
                    return GroupWhereClauseSite(
                        whereCallPc = pos,
                        whereFnReg = callee,
                        queryReg = thisArg,
                        condReg = arg0,
                        eqReg = eqResultReg,
                        drizzleOpsReg = drizzleOpsReg,
                        schemaReg = schemaReg,
                        undefReg = undefReg,
                    )
                }
            }
            pos += len
        }
        throw IllegalArgumentException("Could not locate .where(and(eq(groupId), isNull(deletedAt))) in pageMessages.")
    }

    private fun findSingleRetPc(code: ByteArray, label: String): Int {
        var pos = 0
        var found = -1
        while (pos < code.size) {
            val op = code[pos]
            val len = HbcOpcodes.stepInstruction(code, pos, code.size)
            if (op == OP_RET) {
                require(found < 0) { "Expected single Ret in $label." }
                found = pos
            }
            pos += len
        }
        require(found >= 0) { "No Ret found in $label." }
        return found
    }

    private data class DynamicTextCallSite(
        val callPc: Int,
        val jsxReg: Int,
        val undefReg: Int,
        val compReg: Int,
        val propsReg: Int,
        val childrenReg: Int,
    )

    private fun findDynamicTextJsxCallSites(code: ByteArray, childrenId: Int): List<DynamicTextCallSite> {
        val result = ArrayList<DynamicTextCallSite>(2)
        var pos = 0
        var lastChildrenKeyReg = -1
        var lastPropsReg = -1
        var lastChildrenReg = -1

        while (pos < code.size) {
            val op = code[pos]
            val len = HbcOpcodes.stepInstruction(code, pos, code.size)
            if (op == HbcOpcodes.OP_LOAD_CONST_STRING) {
                val dst = code[pos + 1].toInt() and 0xff
                val sid = HbcOpcodes.readU16Le(code, pos + 2)
                if (sid == childrenId) lastChildrenKeyReg = dst
            } else if (op == HbcOpcodes.OP_LOAD_CONST_STRING_LONG_INDEX) {
                val dst = code[pos + 1].toInt() and 0xff
                val sid = HbcOpcodes.readI32Le(code, pos + 2)
                if (sid == childrenId) lastChildrenKeyReg = dst
            } else if (op == 0x46.toByte()) { // PutOwnByVal obj, val, key, enum
                val obj = code[pos + 1].toInt() and 0xff
                val value = code[pos + 2].toInt() and 0xff
                val key = code[pos + 3].toInt() and 0xff
                if (key == lastChildrenKeyReg) {
                    lastPropsReg = obj
                    lastChildrenReg = value
                }
            } else if (op == OP_CALL3 && lastPropsReg >= 0) {
                val jsxReg = code[pos + 2].toInt() and 0xff
                val undefReg = code[pos + 3].toInt() and 0xff
                val compReg = code[pos + 4].toInt() and 0xff
                val arg1 = code[pos + 5].toInt() and 0xff
                if (arg1 == lastPropsReg) {
                    result.add(
                        DynamicTextCallSite(
                            callPc = pos,
                            jsxReg = jsxReg,
                            undefReg = undefReg,
                            compReg = compReg,
                            propsReg = lastPropsReg,
                            childrenReg = lastChildrenReg,
                        ),
                    )
                    lastPropsReg = -1
                    lastChildrenReg = -1
                }
            }
            pos += len
        }
        return result
    }

    private data class AvatarFastImageSite(
        val afterCallPc: Int,
        val resultElemReg: Int,
        val sourceObjReg: Int,
        val envReg: Int,
        val rnEnvSlot: Int,
        val jsxEnvSlot: Int,
    )

    private fun findAvatarFastImageSite(
        code: ByteArray,
        profileUrlId: Int,
        uriId: Int,
        sourceId: Int,
        imageId: Int,
        jsxId: Int,
    ): AvatarFastImageSite {
        var pos = 0
        var envReg = -1
        var rnEnvSlot = -1
        var jsxEnvSlot = -1
        var lastEnvLoadedReg = -1
        var lastEnvLoadedSlot = -1
        var sawProfileUrlUri = false
        var lastSourceValReg = -1
        var lastPropsObjReg = -1

        while (pos < code.size) {
            val op = code[pos]
            val len = HbcOpcodes.stepInstruction(code, pos, code.size)
            when (op) {
                OP_GET_ENVIRONMENT -> {
                    val dst = code[pos + 1].toInt() and 0xff
                    val lvl = code[pos + 2].toInt() and 0xff
                    if (lvl == 0) envReg = dst
                }
                OP_LOAD_FROM_ENVIRONMENT -> {
                    val dst = code[pos + 1].toInt() and 0xff
                    val env = code[pos + 2].toInt() and 0xff
                    val slot = code[pos + 3].toInt() and 0xff
                    if (env == envReg) {
                        lastEnvLoadedReg = dst
                        lastEnvLoadedSlot = slot
                    }
                }
                OP_LOAD_FROM_ENVIRONMENT_L -> {
                    val dst = code[pos + 1].toInt() and 0xff
                    val env = code[pos + 2].toInt() and 0xff
                    val slot = HbcOpcodes.readU16Le(code, pos + 3)
                    if (env == envReg) {
                        lastEnvLoadedReg = dst
                        lastEnvLoadedSlot = slot
                    }
                }
            }
            val getSid = readGetByIdStringId(code, pos)
            if (getSid != null) {
                val obj = code[pos + 2].toInt() and 0xff
                if (getSid == imageId && obj == lastEnvLoadedReg && rnEnvSlot < 0) {
                    rnEnvSlot = lastEnvLoadedSlot
                }
                if (getSid == jsxId && obj == lastEnvLoadedReg && jsxEnvSlot < 0) {
                    jsxEnvSlot = lastEnvLoadedSlot
                }
            }
            val putSid = readPutNewOwnByIdStringId(code, pos)
            if (putSid != null) {
                val obj = code[pos + 1].toInt() and 0xff
                val valReg = code[pos + 2].toInt() and 0xff
                if (putSid == uriId) {
                    sawProfileUrlUri = true
                } else if (putSid == sourceId && sawProfileUrlUri) {
                    lastPropsObjReg = obj
                    lastSourceValReg = valReg
                }
            }
            if (op == OP_CALL3 && sawProfileUrlUri && lastPropsObjReg >= 0) {
                val dst = code[pos + 1].toInt() and 0xff
                val propsArg = code[pos + 5].toInt() and 0xff
                if (propsArg == lastPropsObjReg && envReg >= 0 && rnEnvSlot >= 0 && jsxEnvSlot >= 0) {
                    return AvatarFastImageSite(
                        afterCallPc = pos + len,
                        resultElemReg = dst,
                        sourceObjReg = lastSourceValReg,
                        envReg = envReg,
                        rnEnvSlot = rnEnvSlot,
                        jsxEnvSlot = jsxEnvSlot,
                    )
                }
            }
            pos += len
        }
        throw IllegalArgumentException("Could not locate profile_picture_url FastImage jsx Call3 in AvatarV2InnerCircle.")
    }

    private data class HomeVolumeZoomSlots(
        val onPressFn: FunctionMeta,
        val onCameraTypeChangeFn: FunctionMeta,
        val zoomEnvSlot: Int,
        val deviceEnvSlot: Int,
        val reanimatedModEnvSlot: Int,
    )

    private data class CaptureSendButtonSlots(
        val photoWrapperFn: FunctionMeta,
        val startVideoFn: FunctionMeta,
        val tapFn: FunctionMeta,
        val resetEnvSlot: Int,
        val isRecordingEnvSlot: Int,
    )

    private fun extractHomeVolumeAndZoomSlots(
        doc: HbcDocument,
        homeCode: ByteArray,
        stringIds: Map<String, Int>,
    ): HomeVolumeZoomSlots {
        val useZoomId = stringIds.getValue("useZoom")
        val zoomId = stringIds.getValue("zoom")
        val useCameraDeviceId = stringIds.getValue("useCameraDevice")
        val useSharedValueId = stringIds.getValue("useSharedValue")
        val useVolumeKeysId = stringIds.getValue("useVolumeKeys")
        val onPressId = stringIds.getValue("onPress")
        val onCameraTypeChangeId = stringIds.getValue("onCameraTypeChange")

        var pos = 0
        var modEnvReg = -1
        var homeEnvReg = -1
        var lastModLoadReg = -1
        var lastModLoadSlot = -1
        var reanimatedSlot = -1

        var useDeviceFnReg = -1
        var deviceResultReg = -1
        var deviceSlot = -1

        var sawUseZoom = false
        var zoomResultReg = -1
        var zoomSlot = -1

        var sawUseVolumeKeys = false
        var lastClosureFnIdx = -1
        var onPressFnIdx = -1
        var onCameraTypeChangeFnIdx = -1
        val regToClosureFnIdx = HashMap<Int, Int>()

        while (pos < homeCode.size) {
            val op = homeCode[pos]
            val len = HbcOpcodes.stepInstruction(homeCode, pos, homeCode.size)
            when (op) {
                HbcOpcodes.OP_CREATE_ENVIRONMENT -> {
                    if (homeEnvReg < 0) homeEnvReg = homeCode[pos + 1].toInt() and 0xff
                }
                OP_GET_ENVIRONMENT -> {
                    val dst = homeCode[pos + 1].toInt() and 0xff
                    val lvl = homeCode[pos + 2].toInt() and 0xff
                    if (lvl == 0 && modEnvReg < 0) modEnvReg = dst
                }
                OP_LOAD_FROM_ENVIRONMENT -> {
                    val dst = homeCode[pos + 1].toInt() and 0xff
                    val env = homeCode[pos + 2].toInt() and 0xff
                    val slot = homeCode[pos + 3].toInt() and 0xff
                    if (env == modEnvReg) {
                        lastModLoadReg = dst
                        lastModLoadSlot = slot
                    }
                }
                OP_LOAD_FROM_ENVIRONMENT_L -> {
                    val dst = homeCode[pos + 1].toInt() and 0xff
                    val env = homeCode[pos + 2].toInt() and 0xff
                    val slot = HbcOpcodes.readU16Le(homeCode, pos + 3)
                    if (env == modEnvReg) {
                        lastModLoadReg = dst
                        lastModLoadSlot = slot
                    }
                }
                OP_CREATE_CLOSURE, OP_CREATE_CLOSURE_LONG_INDEX -> {
                    val dst = homeCode[pos + 1].toInt() and 0xff
                    val targetIdx = if (op == OP_CREATE_CLOSURE) {
                        HbcOpcodes.readU16Le(homeCode, pos + 3)
                    } else {
                        HbcOpcodes.readI32Le(homeCode, pos + 3)
                    }
                    lastClosureFnIdx = targetIdx
                    regToClosureFnIdx[dst] = targetIdx
                }
                OP_CALL2 -> {
                    val dst = homeCode[pos + 1].toInt() and 0xff
                    val callee = homeCode[pos + 2].toInt() and 0xff
                    if (callee == useDeviceFnReg && deviceResultReg < 0) {
                        deviceResultReg = dst
                    }
                }
                OP_CALL3 -> {
                    val dst = homeCode[pos + 1].toInt() and 0xff
                    val arg0 = homeCode[pos + 4].toInt() and 0xff
                    val wrapped = regToClosureFnIdx[arg0]
                    if (wrapped != null) {
                        regToClosureFnIdx[dst] = wrapped
                    }
                }
                else -> {
                    val se = HbcDecoder.decodeStoreEnv(homeCode, pos)
                    if (se != null && se.envReg == homeEnvReg) {
                        if (se.valReg == deviceResultReg && deviceSlot < 0) deviceSlot = se.slot
                        if (se.valReg == zoomResultReg && zoomSlot < 0) zoomSlot = se.slot
                    }
                }
            }

            val getSid = readGetByIdStringId(homeCode, pos)
            if (getSid != null) {
                val dst = homeCode[pos + 1].toInt() and 0xff
                val obj = homeCode[pos + 2].toInt() and 0xff
                if (getSid == useSharedValueId && obj == lastModLoadReg && reanimatedSlot < 0) {
                    reanimatedSlot = lastModLoadSlot
                }
                if (getSid == useCameraDeviceId && useDeviceFnReg < 0) {
                    useDeviceFnReg = dst
                }
                if (getSid == useZoomId) {
                    sawUseZoom = true
                }
                if (getSid == zoomId && sawUseZoom && zoomResultReg < 0) {
                    zoomResultReg = dst
                }
                if (getSid == useVolumeKeysId) {
                    sawUseVolumeKeys = true
                }
            }

            val putSid = readPutNewOwnByIdStringId(homeCode, pos)
            if (putSid == onPressId && sawUseVolumeKeys && onPressFnIdx < 0 && lastClosureFnIdx >= 0) {
                onPressFnIdx = lastClosureFnIdx
            } else if (putSid == onCameraTypeChangeId && onCameraTypeChangeFnIdx < 0) {
                val valReg = homeCode[pos + 2].toInt() and 0xff
                regToClosureFnIdx[valReg]?.let { onCameraTypeChangeFnIdx = it }
            }

            pos += len
        }

        require(onPressFnIdx >= 0) { "Could not locate Home useVolumeKeys onPress closure." }
        require(onCameraTypeChangeFnIdx >= 0) { "Could not locate Home onCameraTypeChange closure." }
        require(zoomSlot >= 0) { "Could not locate Home zoom env slot." }
        require(deviceSlot >= 0) { "Could not locate Home cameraDevice env slot." }
        require(reanimatedSlot >= 0) { "Could not locate Home react-native-reanimated module env slot." }

        return HomeVolumeZoomSlots(
            onPressFn = doc.readFunctionMeta(onPressFnIdx),
            onCameraTypeChangeFn = doc.readFunctionMeta(onCameraTypeChangeFnIdx),
            zoomEnvSlot = zoomSlot,
            deviceEnvSlot = deviceSlot,
            reanimatedModEnvSlot = reanimatedSlot,
        )
    }

    private fun extractCaptureSendButtonSlots(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
    ): CaptureSendButtonSlots {
        val emptyNameId = stringIds.getValue("")
        val anchorIds = listOf(
            stringIds.getValue("onStartRecording"),
            stringIds.getValue("onStopRecording"),
            stringIds.getValue("putCenterCircleInRecordingMode"),
            stringIds.getValue("handleStartVideoRecording"),
            stringIds.getValue("useImperativeHandle"),
        )
        val candidates = doc.functionsNamed(emptyNameId).filter { fn ->
            fn.paramCount == 3 && HbcDecoder.containsAllStringRefs(doc, fn, anchorIds)
        }
        require(candidates.size == 1) {
            "Expected 1 CaptureSendButton render function, found ${candidates.size}."
        }
        val csbFn = candidates.single()
        val csbCode = doc.copySlice(csbFn.codeOffset, csbFn.codeSize)

        val isRecordingId = stringIds.getValue("isRecording")
        val handleStartVideoId = stringIds.getValue("handleStartVideoRecording")
        val resetId = stringIds.getValue("reset")
        val tapId = stringIds.getValue("tap")
        val startLongPressId = stringIds.getValue("startLongPress")
        val releaseFromTimeoutId = stringIds.getValue("releaseLongPressFromTimeout")
        val cameraTypeId = stringIds.getValue("HomeCameraType")
        val videoConstId = stringIds.getValue("VIDEO")
        val hwTapId = stringIds.getValue("hardware-tap")
        val shouldResetId = stringIds.getValue("CAPTURE_BUTTON_SHOULD_RESET")

        var pos = 0
        var csbEnvReg = -1
        var isRecordingReg = -1
        var isRecordingEnvSlot = -1
        var startVideoFnIdx = -1
        val regToClosureFnIdx = HashMap<Int, Int>()
        val allClosures = ArrayList<Int>()

        while (pos < csbCode.size) {
            val op = csbCode[pos]
            val len = HbcOpcodes.stepInstruction(csbCode, pos, csbCode.size)
            when (op) {
                HbcOpcodes.OP_CREATE_ENVIRONMENT -> {
                    if (csbEnvReg < 0) csbEnvReg = csbCode[pos + 1].toInt() and 0xff
                }
                OP_CREATE_CLOSURE, OP_CREATE_CLOSURE_LONG_INDEX -> {
                    val dst = csbCode[pos + 1].toInt() and 0xff
                    val targetIdx = if (op == OP_CREATE_CLOSURE) {
                        HbcOpcodes.readU16Le(csbCode, pos + 3)
                    } else {
                        HbcOpcodes.readI32Le(csbCode, pos + 3)
                    }
                    regToClosureFnIdx[dst] = targetIdx
                    allClosures.add(targetIdx)
                }
                OP_CALL3 -> {
                    val dst = csbCode[pos + 1].toInt() and 0xff
                    val arg0 = csbCode[pos + 4].toInt() and 0xff
                    regToClosureFnIdx[arg0]?.let { regToClosureFnIdx[dst] = it }
                }
                else -> {
                    val se = HbcDecoder.decodeStoreEnv(csbCode, pos)
                    if (se != null && se.envReg == csbEnvReg && se.valReg == isRecordingReg && isRecordingEnvSlot < 0) {
                        isRecordingEnvSlot = se.slot
                    }
                }
            }
            val getSid = readGetByIdStringId(csbCode, pos)
            if (getSid == isRecordingId && isRecordingReg < 0) {
                isRecordingReg = csbCode[pos + 1].toInt() and 0xff
            }
            val putSid = readPutNewOwnByIdStringId(csbCode, pos)
            if (putSid == handleStartVideoId && startVideoFnIdx < 0) {
                val valReg = csbCode[pos + 2].toInt() and 0xff
                regToClosureFnIdx[valReg]?.let { startVideoFnIdx = it }
            }
            pos += len
        }

        val distinctClosures = allClosures.distinct().map { doc.readFunctionMeta(it) }

        val imperativeHandleFn = distinctClosures.singleOrNull { fn ->
            HbcDecoder.containsAllStringRefs(doc, fn, listOf(resetId, tapId, startLongPressId, releaseFromTimeoutId))
        } ?: throw IllegalArgumentException("Could not locate CaptureSendButton useImperativeHandle closure.")
        val resetEnvSlot = findImperativeHandleEnvSlot(
            doc.copySlice(imperativeHandleFn.codeOffset, imperativeHandleFn.codeSize),
            resetId,
        )

        val tapFn = distinctClosures.singleOrNull { fn ->
            HbcDecoder.containsAllStringRefs(doc, fn, listOf(cameraTypeId, videoConstId, hwTapId))
        } ?: throw IllegalArgumentException("Could not locate CaptureSendButton tap closure.")

        var photoWrapperFn: FunctionMeta? = null
        for (cand in distinctClosures) {
            if (cand.codeSize !in 24..64) continue
            val cCode = doc.copySlice(cand.codeOffset, cand.codeSize)
            val genTargets = collectGeneratorClosureTargets(cCode)
            if (genTargets.size != 1) continue
            val genFn = doc.readFunctionMeta(genTargets.single())
            val genCode = doc.copySlice(genFn.codeOffset, genFn.codeSize)
            val innerGens = collectCreateClosureTargets(genCode)
            val matchesPhoto = HbcDecoder.containsAllStringRefs(doc, genFn, listOf(hwTapId, shouldResetId)) ||
                innerGens.any {
                    HbcDecoder.containsAllStringRefs(doc, doc.readFunctionMeta(it), listOf(hwTapId, shouldResetId))
                }
            if (matchesPhoto) {
                val wrappers = collectPlainCreateClosureTargets(cCode)
                if (wrappers.size == 1) {
                    require(photoWrapperFn == null) { "Ambiguous handlePhotoCapture wrapper in CaptureSendButton." }
                    photoWrapperFn = doc.readFunctionMeta(wrappers.single())
                }
            }
        }

        require(isRecordingEnvSlot >= 0) { "Could not locate CaptureSendButton isRecording env slot." }
        require(startVideoFnIdx >= 0) { "Could not locate CaptureSendButton handleStartVideoRecording closure." }
        val resolvedPhotoWrapper = photoWrapperFn
            ?: throw IllegalArgumentException("Could not locate CaptureSendButton handlePhotoCapture wrapper closure.")

        return CaptureSendButtonSlots(
            photoWrapperFn = resolvedPhotoWrapper,
            startVideoFn = doc.readFunctionMeta(startVideoFnIdx),
            tapFn = tapFn,
            resetEnvSlot = resetEnvSlot,
            isRecordingEnvSlot = isRecordingEnvSlot,
        )
    }

    private fun findImperativeHandleEnvSlot(code: ByteArray, propId: Int): Int {
        var pos = 0
        var env0Reg = -1
        val regToSlot = HashMap<Int, Int>()
        while (pos < code.size) {
            val op = code[pos]
            val len = HbcOpcodes.stepInstruction(code, pos, code.size)
            when (op) {
                OP_GET_ENVIRONMENT -> {
                    val dst = code[pos + 1].toInt() and 0xff
                    val lvl = code[pos + 2].toInt() and 0xff
                    if (lvl == 0) env0Reg = dst
                }
                OP_LOAD_FROM_ENVIRONMENT -> {
                    val dst = code[pos + 1].toInt() and 0xff
                    val env = code[pos + 2].toInt() and 0xff
                    val slot = code[pos + 3].toInt() and 0xff
                    if (env == env0Reg) regToSlot[dst] = slot
                }
                OP_LOAD_FROM_ENVIRONMENT_L -> {
                    val dst = code[pos + 1].toInt() and 0xff
                    val env = code[pos + 2].toInt() and 0xff
                    val slot = HbcOpcodes.readU16Le(code, pos + 3)
                    if (env == env0Reg) regToSlot[dst] = slot
                }
            }
            val putSid = readPutNewOwnByIdStringId(code, pos)
            if (putSid == propId) {
                val valReg = code[pos + 2].toInt() and 0xff
                return regToSlot[valReg]
                    ?: throw IllegalArgumentException("ImperativeHandle property $propId did not load from env[0].")
            }
            pos += len
        }
        throw IllegalArgumentException("Could not locate property $propId in CaptureSendButton useImperativeHandle.")
    }

    private fun findPhotoTapAfterCaptureCallPc(code: ByteArray, hwTapId: Int): Int {
        var pos = 0
        var lastHwTapReg = -1
        while (pos < code.size) {
            val op = code[pos]
            val len = HbcOpcodes.stepInstruction(code, pos, code.size)
            when (op) {
                HbcOpcodes.OP_LOAD_CONST_STRING -> {
                    val dst = code[pos + 1].toInt() and 0xff
                    val sid = HbcOpcodes.readU16Le(code, pos + 2)
                    if (sid == hwTapId) lastHwTapReg = dst
                }
                HbcOpcodes.OP_LOAD_CONST_STRING_LONG_INDEX -> {
                    val dst = code[pos + 1].toInt() and 0xff
                    val sid = HbcOpcodes.readI32Le(code, pos + 2)
                    if (sid == hwTapId) lastHwTapReg = dst
                }
                OP_CALL2 -> {
                    val arg0 = code[pos + 4].toInt() and 0xff
                    if (arg0 == lastHwTapReg) {
                        return pos + len
                    }
                }
            }
            pos += len
        }
        throw IllegalArgumentException("Could not locate handlePhotoCapture('hardware-tap') Call2 in CaptureSendButton.tap.")
    }

    private fun findPhotoTapHapticsTailPc(code: ByteArray, afterCallPc: Int): Int {
        // Walk from afterCallPc to the first Ret; the triggerHaptics() call is the LoadFromEnvironment
        // immediately preceding the final Call1 before that Ret.
        var pos = afterCallPc
        var lastLoadPc = -1
        var lastCall1LoadPc = -1
        while (pos < code.size) {
            val op = code[pos]
            val len = HbcOpcodes.stepInstruction(code, pos, code.size)
            when (op) {
                OP_LOAD_FROM_ENVIRONMENT, OP_LOAD_FROM_ENVIRONMENT_L -> lastLoadPc = pos
                HbcOpcodes.OP_CALL1 -> if (lastLoadPc >= 0) lastCall1LoadPc = lastLoadPc
                OP_RET -> {
                    require(lastCall1LoadPc > afterCallPc) {
                        "Could not locate triggerHaptics() tail before Photo Ret in CaptureSendButton.tap."
                    }
                    return lastCall1LoadPc
                }
            }
            pos += len
        }
        throw IllegalArgumentException("Could not locate Photo branch Ret in CaptureSendButton.tap.")
    }

    private fun collectGeneratorClosureTargets(code: ByteArray): List<Int> {
        val result = ArrayList<Int>()
        var pos = 0
        while (pos < code.size) {
            val op = code[pos]
            val len = HbcOpcodes.stepInstruction(code, pos, code.size)
            when (op) {
                OP_CREATE_GENERATOR_CLOSURE -> result.add(HbcOpcodes.readU16Le(code, pos + 3))
                OP_CREATE_GENERATOR_CLOSURE_LONG_INDEX -> result.add(HbcOpcodes.readI32Le(code, pos + 3))
            }
            pos += len
        }
        return result
    }

    private fun collectPlainCreateClosureTargets(code: ByteArray): List<Int> {
        val result = ArrayList<Int>()
        var pos = 0
        while (pos < code.size) {
            val op = code[pos]
            val len = HbcOpcodes.stepInstruction(code, pos, code.size)
            when (op) {
                OP_CREATE_CLOSURE -> result.add(HbcOpcodes.readU16Le(code, pos + 3))
                OP_CREATE_CLOSURE_LONG_INDEX -> result.add(HbcOpcodes.readI32Le(code, pos + 3))
            }
            pos += len
        }
        return result
    }

    private data class CaptureTapBlockSite(
        val tapBlockPc: Int,
        val captureButtonRefEnvSlot: Int,
    )

    private fun findCaptureTapBlockSite(code: ByteArray, currentId: Int, tapId: Int): CaptureTapBlockSite {
        var pos = 0
        var lastLoadFromEnvPc = -1
        var lastLoadFromEnvSlot = -1
        var sawCurrent = false
        while (pos < code.size) {
            val op = code[pos]
            val len = HbcOpcodes.stepInstruction(code, pos, code.size)
            if (op == OP_LOAD_FROM_ENVIRONMENT) {
                lastLoadFromEnvPc = pos
                lastLoadFromEnvSlot = code[pos + 3].toInt() and 0xff
            } else if (op == OP_LOAD_FROM_ENVIRONMENT_L) {
                lastLoadFromEnvPc = pos
                lastLoadFromEnvSlot = HbcOpcodes.readU16Le(code, pos + 3)
            }
            val sid = readGetByIdStringId(code, pos)
            if (sid == currentId) {
                sawCurrent = true
            } else if (sid == tapId && sawCurrent && lastLoadFromEnvPc >= 0 && lastLoadFromEnvSlot >= 0) {
                return CaptureTapBlockSite(lastLoadFromEnvPc, lastLoadFromEnvSlot)
            }
            pos += len
        }
        throw IllegalArgumentException("Could not locate captureButtonRef.current.tap() block in Home volume onPress.")
    }

    private fun readGetByIdStringId(code: ByteArray, pos: Int): Int? = when (code[pos]) {
        OP_GET_BY_ID_SHORT -> code[pos + 4].toInt() and 0xff
        OP_GET_BY_ID -> HbcOpcodes.readU16Le(code, pos + 4)
        OP_GET_BY_ID_LONG -> HbcOpcodes.readI32Le(code, pos + 4)
        else -> null
    }

    private fun readPutNewOwnByIdStringId(code: ByteArray, pos: Int): Int? = when (code[pos]) {
        OP_PUT_NEW_OWN_BY_ID_SHORT -> code[pos + 3].toInt() and 0xff
        OP_PUT_NEW_OWN_BY_ID -> HbcOpcodes.readU16Le(code, pos + 3)
        OP_PUT_NEW_OWN_BY_ID_LONG -> HbcOpcodes.readI32Le(code, pos + 3)
        else -> null
    }

    /**
     * Prepends a lightweight stage bridge signal to `Home`'s `captureStage` `useEffect` (`fn#52263`):
     * emits `locket:camera:0` on `PRECAPTURE`, `locket:camera:1` on `VIDEO_RECORDING`, and
     * `locket:camera:2` on any media-selected/post-capture/sending stage so `LocketGridDrawable`
     * hides and collapses the viewfinder arrow drawer whenever an image or video is selected.
     *
     * Composes commutatively with `AlwaysOnTorchRewriter.patchCaptureStageAutoOff` in either order.
     */
    fun applyViewfinderDrawerStageSync(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.ViewfinderDrawerStageSync,
    ): RelocationResult {
        val homeFn = RNFBConfigGuardRewriter.findUniqueTarget(
            doc = doc,
            stringIds = stringIds,
            functionName = "Home",
            requiredStrings = listOf("useCameraDevice", "HomeCaptureStage", "VIDEO_RECORDING", "torchMode"),
        )
        val homeCode = doc.copySlice(homeFn.codeOffset, homeFn.codeSize)
        val homeCaptureStageId = stringIds.getValue("HomeCaptureStage")
        val precaptureId = stringIds.getValue("PRECAPTURE")
        val videoRecordingId = stringIds.getValue("VIDEO_RECORDING")
        val runOnUiId = stringIds.getValue("runOnUI")
        val cameraStrId = stringIds.getValue("camera")
        val zeroStrId = stringIds.getValue("0")
        val oneStrId = stringIds.getValue("1")
        val twoStrId = stringIds.getValue("2")

        // Dynamically locate HomeCaptureStage module slot in Home.
        var homeCaptureStageModSlot = -1
        run {
            var pos = 0
            while (pos < homeCode.size) {
                val len = HbcOpcodes.stepInstruction(homeCode, pos, homeCode.size)
                val load = HbcDecoder.decodeLoadFromEnvironment(homeCode, pos)
                val nextPos = pos + len
                if (load != null && nextPos < homeCode.size) {
                    val g = HbcDecoder.decodeGetById(homeCode, nextPos)
                    if (g != null && g.objReg == load.dstReg && g.stringId == homeCaptureStageId) {
                        homeCaptureStageModSlot = load.slot
                        break
                    }
                }
                pos = nextPos
            }
        }
        require(homeCaptureStageModSlot >= 0) {
            "Could not locate HomeCaptureStage module env slot in Home fn#${homeFn.index}."
        }

        // Dynamically locate captureStage useEffect closure (fn#52263).
        val directClosures = collectPlainCreateClosureTargets(homeCode).distinct()
        val effectCandidates = directClosures.map { doc.readFunctionMeta(it) }.filter { m ->
            m.paramCount == 1 && HbcDecoder.containsAllStringRefs(doc, m, listOf(homeCaptureStageId, precaptureId, runOnUiId))
        }
        require(effectCandidates.size == 1) {
            "Expected 1 captureStage useEffect closure in Home fn#${homeFn.index}, found ${effectCandidates.size}."
        }
        val orig = effectCandidates.single()
        require(!orig.overflowed && (orig.flags and FLAG_HAS_DEBUG_INFO) == 0) {
            "captureStage useEffect fn#${orig.index} uses unsupported header/debug flags."
        }
        val origCode = doc.copySlice(orig.codeOffset, orig.codeSize)

        // Extract captureStage env slot (slot 16) from `JStrictNotEqual(stageReg, precaptureReg)`.
        var env0Reg = -1
        val regToSlot = HashMap<Int, Int>()
        var precaptureReg = -1
        var captureStageEnvSlot = -1
        run {
            var pos = 0
            while (pos < origCode.size && captureStageEnvSlot < 0) {
                val op = origCode[pos]
                val len = HbcOpcodes.stepInstruction(origCode, pos, origCode.size)
                if (op == OP_GET_ENVIRONMENT) {
                    val dst = origCode[pos + 1].toInt() and 0xff
                    val lvl = origCode[pos + 2].toInt() and 0xff
                    if (lvl == 0) env0Reg = dst
                } else {
                    val load = HbcDecoder.decodeLoadFromEnvironment(origCode, pos)
                    if (load != null && load.envReg == env0Reg) {
                        regToSlot[load.dstReg] = load.slot
                    }
                    val g = HbcDecoder.decodeGetById(origCode, pos)
                    if (g != null && g.stringId == precaptureId) {
                        precaptureReg = g.dstReg
                    }
                    if ((op == HbcOpcodes.OP_JSTRICT_NOT_EQUAL || op == HbcOpcodes.OP_JSTRICT_NOT_EQUAL_LONG) &&
                        precaptureReg >= 0
                    ) {
                        val (lhs, rhs) = if (HbcOpcodes.isShortJumpOpcode(op)) {
                            (origCode[pos + 2].toInt() and 0xff) to (origCode[pos + 3].toInt() and 0xff)
                        } else {
                            (origCode[pos + 5].toInt() and 0xff) to (origCode[pos + 6].toInt() and 0xff)
                        }
                        val stageReg = when {
                            lhs == precaptureReg -> rhs
                            rhs == precaptureReg -> lhs
                            else -> -1
                        }
                        if (stageReg >= 0) {
                            regToSlot[stageReg]?.let { captureStageEnvSlot = it }
                        }
                    }
                }
                pos += len
            }
        }
        require(captureStageEnvSlot >= 0) {
            "Could not resolve captureStage env slot in useEffect fn#${orig.index}."
        }

        // Prologue uses r0..r5 (6 locals) + Call2 (8 outgoing slots) = 14 <= 127.
        val newFrameSize = maxOf(orig.frameSize, 6 + HbcOpcodes.CALL2_OUTGOING_SLOTS)
        require(newFrameSize <= MAX_SMALL_FRAME_SIZE) {
            "captureStage useEffect frameSize=$newFrameSize exceeds small header limit."
        }

        val baseCache = maxOf(orig.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(origCode)) + 1
        val asm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = origCode.size + 260)

        val lblCheckRec = asm.createLabel("vfCheckRec")
        val lblSelected = asm.createLabel("vfSelected")
        val lblEmit = asm.createLabel("vfEmit")

        // Keep GetEnvironment(r0, 0) -> LoadFromEnvironment(r1, r0, slot) -> GetById(r3, r2, PRECAPTURE)
        // -> JStrictNotEqual(r1, r3, ...) in canonical order so AlwaysOnTorchRewriter composes cleanly after us.
        asm.getEnvironment(0, 0)
        asm.loadFromEnv(1, 0, captureStageEnvSlot)
        asm.getEnvironment(2, 1)
        asm.loadFromEnv(2, 2, homeCaptureStageModSlot)
        asm.getProp(2, 2, 3, homeCaptureStageId)

        asm.getProp(3, 2, 4, precaptureId)
        asm.jStrictNotEqual(1, 3, lblCheckRec)
        asm.loadConstString(5, zeroStrId)
        asm.jmp(lblEmit)

        asm.bind(lblCheckRec)
        asm.getProp(3, 2, 4, videoRecordingId)
        asm.jStrictNotEqual(1, 3, lblSelected)
        asm.loadConstString(5, oneStrId)
        asm.jmp(lblEmit)

        asm.bind(lblSelected)
        asm.loadConstString(5, twoStrId)

        asm.bind(lblEmit)
        asm.loadConstString(4, cameraStrId)
        Wave5Stage1Rewriter.emitVolumeBridgeTaggedPayload(
            asm = asm,
            stringIds = stringIds,
            rTagStr = 4,
            rPayloadStr = 5,
            rMod = 0,
            rTmp0 = 1,
            rTmp1 = 2,
            rTmp2 = 3,
        )

        for (r in 0 until minOf(4, orig.frameSize)) {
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
            siteLabel = "${mutation.label}:captureStageSync",
            exceptionHandlerDelta = prefixLen,
        )
    }

    private data class Quad(val a: Int, val b: Int, val c: Int, val d: Int)
}
