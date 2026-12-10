// patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/shared/hermes/AntiUnsendRewriter.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Anti-unsend Hermes HBC v96 rewriter (DM & group chat unsend vault + reducer hooks)

package io.github.ryuuseiakira.locket.patches.shared.hermes

import io.github.ryuuseiakira.locket.patches.shared.hermes.CommandChannelRewriter.emitLoadVolumeKeyModule
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.CALL2_OUTGOING_SLOTS
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.CALL3_OUTGOING_SLOTS
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.CALL4_OUTGOING_SLOTS
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_CALL2
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_CALL3
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_GET_ENVIRONMENT
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_JMP_LONG
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_CONST_FALSE
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_CONST_NULL
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_CONST_TRUE
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_CONST_UNDEFINED
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcRewriterUtils.collectCreateClosureTargets
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcRewriterUtils.findFirstEnv0LoadSlot
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcRewriterUtils.findUniqueRet
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcRewriterUtils.readGetByIdStringId
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcRewriterUtils.requireSmallMutableFn

/**
 * Hermes HBC v96 rewriter for Anti-Unsend (`applyAntiUnsend`):
 *
 * Preserves unsent DM and group messages in an in-memory per-conversation vault, caps vault growth
 * per conversation, wires auth-sync, reducer/snapshot hooks, and group SQLite query/row mappers,
 * and bridges unsent payloads to the native extension via `VolumeKeyModule`.
 */
internal object AntiUnsendRewriter {

    private const val ANTI_UNSEND_MAX_ENTRIES_PER_CONV = 60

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
        requireSmallMutableFn(provider, "ConversationsProvider")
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
        asm.jmpAbsolute(resumePc)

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
        requireSmallMutableFn(reducer, "conversationsStateReducer")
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
        requireSmallMutableFn(orig, "DM anti-unsend hub")
        val origCode = doc.copySlice(orig.codeOffset, orig.codeSize)
        val predFuncIdx = collectCreateClosureTargets(origCode).singleOrNull()
            ?: throw IllegalArgumentException("Expected 1 findIndex predicate closure in DM unsend fn#${orig.index}.")
        val messagesEnvSlot = findFirstEnv0LoadSlot(origCode)
        require(messagesEnvSlot >= 0) { "Could not resolve env[0] messages slot in DM unsend closure." }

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
        requireSmallMutableFn(orig, "DM anti-unsend delegate")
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
        requireSmallMutableFn(orig, "modifyConversations closure")
        val origCode = doc.copySlice(orig.codeOffset, orig.codeSize)
        val (retPc, _) = findUniqueRet(origCode, "dmModifyConversations fn#${orig.index}")
        val stateEnvSlot = findFirstEnv0LoadSlot(origCode)
        require(stateEnvSlot >= 0) { "Could not resolve env[0] messages slot in DM unsend closure." }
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
        asm.jmpAbsolute(resumePc)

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
        asm.jmpAbsolute(delResumePc)

        // Trampoline 2 (syncMessages entry): hubFn(5, syncConvUidReg)
        val tramp2Pc = asm.pc
        asm.createClosure(t2Dead[0], 1, hubFnIdx)
        asm.loadConstOp(OP_LOAD_CONST_UNDEFINED, t2Dead[1])
        asm.loadConstInt(t2Dead[2], 5)
        asm.call3(t2Dead[0], t2Dead[0], t2Dead[1], t2Dead[2], syncConvUidReg)
        asm.jmpAbsolute(entryResumePc)

        // Trampoline 3 (syncMessages post-push): hubFn(1, r2 /* action */, r0 /* state */)
        val tramp3Pc = asm.pc
        asm.createClosure(t3Dead[0], 1, hubFnIdx)
        asm.loadConstInt(t3Dead[1], 1)
        asm.call4(t3Dead[0], t3Dead[0], 5, t3Dead[1], 2, 0)
        asm.jmpAbsolute(postResumePc)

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
        requireSmallMutableFn(pageFn, "pageMessages")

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
        asm.jmpAbsolute(whereCallMovedPc)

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
        requireSmallMutableFn(orig, "Group row mapper")
        val origCode = doc.copySlice(orig.codeOffset, orig.codeSize)
        val (retPc, retReg) = findUniqueRet(origCode, "groupRowMapper fn#${orig.index}")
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
}
