// patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/shared/hermes/ChatGhostRewriter.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Chat Ghost Mode + Moment Ghost Mode with manual Mark-as-Read / Mark-as-Viewed icons

package io.github.ryuuseiakira.locket.patches.shared.hermes

import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcDocument.Companion.FLAG_HAS_DEBUG_INFO
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.CALL2_OUTGOING_SLOTS
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.CALL_HEADER_SLOTS
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_CALL3
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_CALL4
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_CREATE_CLOSURE
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_CREATE_CLOSURE_LONG_INDEX
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_DEFINE_OWN_BY_INDEX
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_GET_ENVIRONMENT
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_JMP_LONG
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_JSTRICT_EQUAL_LONG
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_CONST_FALSE
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_CONST_NULL
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_CONST_TRUE
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_CONST_UNDEFINED
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_FROM_ENVIRONMENT
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_FROM_ENVIRONMENT_L
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_MOV
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_NEW_ARRAY
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_RESUME_GENERATOR
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_RET
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_STORE_TO_ENVIRONMENT
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_STORE_TO_ENVIRONMENT_L
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcDocument.Companion.MAX_SMALL_FRAME_SIZE

/**
 * Rewrites both Ghost privacy stacks in Locket (`1.247.1` / `1.247.3`) so automatic read/viewed
 * receipts remain suppressed while exposing native-styled manual **Mark as read** / **Mark as viewed**
 * eye icons (`ic_eye_slash` -> dimmed `ic_eye`) whenever Ghost mode is active:
 *
 * 1. **Chat Ghost Mode (`GuardChatReadReceipts`, `RNFBConfigModule["read_receipts"]`):**
 *    - `ConversationScreen` DM `t7` (`fn#55458`): caches `markAsRead` API and suppresses auto RPC.
 *    - `createGroupsClient` generator (`fn#44567`): honors one-shot manual bypass; otherwise records
 *      ghost-skipped timestamp per `groupId` and jumps straight to local `storage.setLastRead`.
 *    - `GroupConversation` `t24` (`fn#56118`): caches `{ actions, timestamp }` per `groupId`.
 *    - `ConversationHeader` (`fn#56577`) + `ConversationBaseHeader` (`fn#56570`) + shared `headerRight`
 *      (`fn#56568`) + `ExistingGroupHeader` (`fn#56585`): renders top-right `ic_eye_slash` / `ic_eye`.
 *
 * 2. **Moment Ghost Mode (`GhostMomentManualView`, `RNFBConfigModule["android_mark_moment_as_viewed"]`):**
 *    - `androidMarkMomentAsViewed` (`fn#16919`): honors one-shot manual bypass, else returns `false`.
 *    - `HistoryProvider` (`fn#38679`): publishes `historyDispatchV2` & `viewedMomentUids`.
 *    - `HistoryCell` metadata builder (`fn#51730`): attaches `momentUid` (`canonical_uid`) & `itsMe`.
 *    - `HistoryCellMetadata` (`fn#44172`): renders trailing `ic_eye_slash` / `ic_eye` beside the sender
 *      & timestamp on friend (1-on-1 & Group) moments.
 *
 * Both stacks share the isolated zero-env universal action closure (`fn#56567`, relocated away from
 * the 577-way shared `0x40346d` noop offset) invoked via `Function.prototype.bind(null, mode, payload)`.
 */
internal object ChatGhostRewriter {

    private const val CALL3_OUTGOING_SLOTS: Int = CALL_HEADER_SLOTS + 3
    private const val CALL4_OUTGOING_SLOTS: Int = CALL_HEADER_SLOTS + 4
    private const val OP_JSTRICT_EQUAL: Byte = 0xbc.toByte()
    private const val OP_DEL_BY_VAL: Byte = 0x4b
    private const val MAX_MOMENT_SETTER_ENTRIES: Int = 64

    private const val MODE_DM_READ: Int = 1
    private const val MODE_GROUP_READ: Int = 2
    private const val MODE_MOMENT_VIEWED: Int = 3

    private data class BaseHeaderClosures(
        val baseHeaderFn: FunctionMeta,
        val headerRightFn: FunctionMeta,
        val dispatcherFn: FunctionMeta,
    )

    private data class EnvLoadOrigin(
        val envReg: Int,
        val envLevel: Int,
        val slot: Int,
        val loadPc: Int,
    )

    // =========================================================================
    // PUBLIC ENTRYPOINTS
    // =========================================================================

    fun applyGuardChatReadReceipts(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.GuardChatReadReceipts,
    ): RelocationResult {
        val sites = ArrayList<AppliedSite>(8)
        val configKeyId = stringIds.getValue(mutation.configKey)
        val closures = findConversationBaseHeaderClosures(doc, stringIds)

        // Shared universal action dispatcher (fn#56567, isolated from shared 0x40346d).
        sites.addAll(ensureUniversalDispatcher(doc, stringIds, closures.dispatcherFn, mutation.label))

        // 1. DM markAsRead effect (fn#55458): cache markAsRead API + suppress auto RPC when active.
        sites.addAll(patchDmMarkAsReadEffect(doc, stringIds, configKeyId, mutation.label))

        // 2. Group markAsRead generator (fn#44567): honor one-shot manual bypass, else track skipped ts + local setLastRead.
        sites.addAll(patchGroupMarkAsReadGenerator(doc, stringIds, configKeyId, mutation.label))

        // 3. GroupConversation t24 (fn#56118): cache { actions, timestamp } per groupId.
        sites.addAll(patchGroupTrackReadAction(doc, stringIds, mutation.label))

        // 4. Shared headerRight renderer (fn#56568): clean body (zero CallBuiltin / zero GetEnvironment).
        sites.addAll(patchChatHeaderRightRenderer(doc, stringIds, closures.headerRightFn, mutation.label))

        // 5. ConversationHeader (fn#56577): forward uid + live conversation data when active.
        sites.addAll(patchConversationHeader(doc, stringIds, configKeyId, mutation.label))

        // 6. ConversationBaseHeader (fn#56570): bind headerRight descriptor & bypass memo hit when active.
        sites.addAll(
            patchConversationBaseHeader(
                doc = doc,
                stringIds = stringIds,
                baseHeaderFn = closures.baseHeaderFn,
                headerRightFnIdx = closures.headerRightFn.index,
                dispatcherFnIdx = closures.dispatcherFn.index,
                configKeyId = configKeyId,
                label = mutation.label,
            ),
        )

        // 7. ExistingGroupHeader (fn#56585): track pre-open unread/skipped vs server-acked & render headerRight.
        sites.addAll(
            patchExistingGroupHeader(
                doc = doc,
                stringIds = stringIds,
                headerRightFnIdx = closures.headerRightFn.index,
                dispatcherFnIdx = closures.dispatcherFn.index,
                configKeyId = configKeyId,
                label = mutation.label,
            ),
        )

        return RelocationResult(sites)
    }

    fun applyGhostMomentManualView(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.GhostMomentManualView,
    ): RelocationResult {
        val sites = ArrayList<AppliedSite>(5)
        val configKeyId = stringIds.getValue(mutation.configKey)
        val closures = findConversationBaseHeaderClosures(doc, stringIds)

        // Shared universal action dispatcher (fn#56567, isolated from shared 0x40346d).
        sites.addAll(ensureUniversalDispatcher(doc, stringIds, closures.dispatcherFn, mutation.label))

        // 1. androidMarkMomentAsViewed (fn#16919): honor one-shot manual bypass, else return false when active.
        sites.addAll(patchAndroidMarkMomentAsViewed(doc, stringIds, configKeyId, mutation.label))

        // 2. HistoryProvider (fn#38679): publish historyDispatchV2 + viewedMomentUids to global.
        sites.addAll(patchHistoryProviderViewedSync(doc, stringIds, mutation.label))

        // 3. HistoryCell metadata builder (fn#51730): attach momentUid (canonical_uid) & itsMe to metadata.
        sites.addAll(patchHistoryCellMetadataProps(doc, stringIds, mutation.label))

        // 4. HistoryCellMetadata (fn#44172): render trailing ic_eye_slash / ic_eye on friend moments when active.
        sites.addAll(
            patchHistoryCellMetadataView(
                doc = doc,
                stringIds = stringIds,
                dispatcherFnIdx = closures.dispatcherFn.index,
                configKeyId = configKeyId,
                label = mutation.label,
            ),
        )

        return RelocationResult(sites)
    }

    /**
     * Instruments the History (`fn#50224`, `t3` in `ReactionSelectorWithEmojiPicker`) and Catch-Up
     * (`fn#50749`, `t0` in `useCatchUpReactionSend`) reaction-dispatch handlers so when Moment Ghost
     * Mode (`ghostMomentsConfigKey`) is ON and **React without marking as viewed** (`reactUnseenConfigKey`)
     * is OFF, reacting to a friend's moment invokes the shared universal dispatcher (`fn#56567`,
     * `MODE_MOMENT_VIEWED`) with `{ id: moment.canonical_uid }` to mark it as viewed.
     *
     * When `reactUnseenConfigKey` is ON (default) or `ghostMomentsConfigKey` is OFF, both hooks are
     * no-ops so reacting keeps the moment unviewed. Leaves `fn#50216` (`FixHistoryReactionsPatch`),
     * Poll votes (`fn#51738`), and own-moment `markReactionAsViewed` (`fn#51717`) completely untouched.
     */
    fun applyGhostReactWithoutViewing(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.GhostReactWithoutViewing,
    ): RelocationResult {
        val sites = ArrayList<AppliedSite>(3)
        val ghostMomentsKeyId = stringIds.getValue(mutation.ghostMomentsConfigKey)
        val reactUnseenKeyId = stringIds.getValue(mutation.reactUnseenConfigKey)
        val closures = findConversationBaseHeaderClosures(doc, stringIds)

        // Shared universal action dispatcher (fn#56567, idempotent with GhostMomentManualView / GuardChatReadReceipts).
        sites.addAll(ensureUniversalDispatcher(doc, stringIds, closures.dispatcherFn, mutation.label))

        // 1. History reaction handler (fn#50224, t3 in ReactionSelectorWithEmojiPicker).
        sites.addAll(
            patchHistoryReactionMarkViewed(
                doc = doc,
                stringIds = stringIds,
                dispatcherFnIdx = closures.dispatcherFn.index,
                ghostMomentsKeyId = ghostMomentsKeyId,
                reactUnseenKeyId = reactUnseenKeyId,
                label = mutation.label,
            ),
        )

        // 2. Catch-Up reaction handler (fn#50749, t0 in useCatchUpReactionSend).
        sites.addAll(
            patchCatchUpReactionMarkViewed(
                doc = doc,
                stringIds = stringIds,
                dispatcherFnIdx = closures.dispatcherFn.index,
                ghostMomentsKeyId = ghostMomentsKeyId,
                reactUnseenKeyId = reactUnseenKeyId,
                label = mutation.label,
            ),
        )

        return RelocationResult(sites)
    }

    // =========================================================================
    // UNIVERSAL ZERO-ENV ACTION DISPATCHER (fn#56567, isolated from 0x40346d)
    // =========================================================================

    private fun ensureUniversalDispatcher(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        orig: FunctionMeta,
        label: String,
    ): List<AppliedSite> {
        // Idempotent when both GhostMode and ChatGhostMode run in the same single-pass batch:
        // stock fn#56567 is 4 bytes (LoadConstUndefined r0; Ret r0); relocated dispatcher is >100 bytes.
        val current = doc.readFunctionMeta(orig.index)
        if (current.codeSize > 16) return emptyList()

        require(!current.overflowed && (current.flags and FLAG_HAS_DEBUG_INFO) == 0) {
            "Universal ghost action dispatcher fn#${current.index} uses unsupported header/debug flags."
        }

        val markAsReadId = stringIds.getValue("markAsRead")
        val readReceiptsId = stringIds.getValue("read_receipts")
        val conversationsId = stringIds.getValue("conversations")
        val convUidId = stringIds.getValue("conversation_uid")
        val groupIdKeyId = stringIds.getValue("group_id")
        val lastReadAtId = stringIds.getValue("lastReadAt")
        val unreadId = stringIds.getValue("unread")
        val navigationId = stringIds.getValue("navigation")
        val setParamsId = stringIds.getValue("setParams")
        val createdAtId = stringIds.getValue("createdAt")
        val actionsId = stringIds.getValue("actions")
        val timestampId = stringIds.getValue("timestamp")
        val idKeyId = stringIds.getValue("id")
        val dataKeyId = stringIds.getValue("data")
        val setKeyId = stringIds.getValue("set")
        val dateId = stringIds.getValue("Date")
        val nowId = stringIds.getValue("now")
        val markMomentId = stringIds.getValue("markMomentAsViewed")
        val momentBypassId = stringIds.getValue("android_mark_moment_as_viewed")
        val addViewedId = stringIds.getValue("addViewedMoment")
        val typeId = stringIds.getValue("type")
        val momentUidId = stringIds.getValue("momentUid")

        // Uses r0..r10 + Call3 (9 outgoing slots) = 20. Zero GetEnvironment!
        val asm = HbcAssembler(doc, initialReadCacheIndex = 0, initialCapacity = 512)
        val lblCheckGroup = asm.createLabel("dispCheckGroup")
        val lblCheckMoment = asm.createLabel("dispCheckMoment")
        val lblDmFallbackTs = asm.createLabel("dispDmFallbackTs")
        val lblDmHaveTs = asm.createLabel("dispDmHaveTs")
        val lblDmHaveAcks = asm.createLabel("dispDmHaveAcks")
        val lblDmSkipNav = asm.createLabel("dispDmSkipNav")
        val lblGrpHaveTs = asm.createLabel("dispGrpHaveTs")
        val lblGrpUseExtra = asm.createLabel("dispGrpUseExtra")
        val lblGrpUseNow = asm.createLabel("dispGrpUseNow")
        val lblGrpHaveAckMap = asm.createLabel("dispGrpHaveAckMap")
        val lblGrpSkipClearUnread = asm.createLabel("dispGrpSkipClearUnread")
        val lblGrpSkipSetter = asm.createLabel("dispGrpSkipSetter")
        val lblMomHaveSetter = asm.createLabel("dispMomHaveSetter")
        val lblRet = asm.createLabel("dispRet")

        // param1 = mode (1=DM, 2=Group, 3=Moment), param2 = payload { id, data, set }
        asm.loadParam(0, 1)
        asm.loadParam(1, 2)
        asm.jmpFalse(1, lblRet)
        asm.getById(2, 1, idKeyId) // r2 = targetId (uid / groupId / momentUid)
        asm.jmpFalse(2, lblRet)

        // --- MODE 1: 1-on-1 DM Mark as Read ---
        asm.loadConstInt(3, MODE_DM_READ)
        asm.jStrictNotEqual(0, 3, lblCheckGroup)

        emitGetOrCreateGlobalBucket(asm, rObj = 4, rTmp0 = 5, rTmp1 = 6, keyId = markAsReadId)
        // r3 = payload.data ({ navigation, createdAt })
        asm.getById(3, 1, dataKeyId)
        asm.jmpFalse(3, lblDmFallbackTs)
        asm.getById(5, 3, createdAtId)
        asm.loadConstInt(6, 0)
        asm.jGreater(5, 6, lblDmHaveTs)
        asm.bind(lblDmFallbackTs)
        asm.getGlobalObject(6)
        asm.getById(6, 6, dateId)
        asm.getById(7, 6, nowId)
        asm.call1(5, 7, 6)
        asm.bind(lblDmHaveTs)

        // S.conversations[uid] = createdAt
        asm.loadConstString(6, conversationsId)
        asm.getByVal(7, 4, 6)
        asm.jmpTrue(7, lblDmHaveAcks)
        asm.newObject(7)
        asm.putByVal(4, 6, 7)
        asm.bind(lblDmHaveAcks)
        asm.putByVal(7, 2, 5)

        // extra?.navigation?.setParams?.({}) for instant <16ms header flip
        asm.jmpFalse(3, lblDmSkipNav)
        asm.getById(6, 3, navigationId)
        asm.jmpFalse(6, lblDmSkipNav)
        asm.getById(7, 6, setParamsId)
        asm.jmpFalse(7, lblDmSkipNav)
        asm.newObject(8)
        asm.call2(8, 7, 6, 8)
        asm.bind(lblDmSkipNav)

        // S.markAsRead?.({ conversation_uid: uid })
        asm.loadConstString(6, markAsReadId)
        asm.getByVal(7, 4, 6)
        asm.jmpFalse(7, lblRet)
        asm.newObject(8)
        asm.putNewOwnById(8, 2, convUidId)
        asm.loadConstOp(OP_LOAD_CONST_UNDEFINED, 9)
        asm.call2(8, 7, 9, 8)
        asm.jmp(lblRet)

        // --- MODE 2: Group Chat Mark as Read ---
        asm.bind(lblCheckGroup)
        asm.loadConstInt(3, MODE_GROUP_READ)
        asm.jStrictNotEqual(0, 3, lblCheckMoment)

        emitGetOrCreateGlobalBucket(asm, rObj = 4, rTmp0 = 5, rTmp1 = 6, keyId = markAsReadId)
        // r3 = entry = S.group_id?.[groupId]
        asm.loadConstString(5, groupIdKeyId)
        asm.getByVal(6, 4, 5)
        asm.loadConstOp(OP_LOAD_CONST_UNDEFINED, 3)
        asm.jmpFalse(6, lblGrpUseExtra)
        asm.getByVal(3, 6, 2)
        asm.jmpFalse(3, lblGrpUseExtra)
        // r5 = entry.timestamp, r6 = payload.data (extra ts)
        asm.getById(5, 3, timestampId)
        asm.getById(6, 1, dataKeyId)
        asm.jGreaterEqual(5, 6, lblGrpHaveTs)
        asm.mov(5, 6)
        asm.jmp(lblGrpHaveTs)

        asm.bind(lblGrpUseExtra)
        asm.getById(5, 1, dataKeyId)
        asm.loadConstInt(6, 0)
        asm.jGreater(5, 6, lblGrpHaveTs)
        asm.bind(lblGrpUseNow)
        asm.getGlobalObject(6)
        asm.getById(6, 6, dateId)
        asm.getById(7, 6, nowId)
        asm.call1(5, 7, 6)
        asm.bind(lblGrpHaveTs)
        // r5 = final timestamp to mark read on server!

        // S.lastReadAt[groupId] = r5
        asm.loadConstString(6, lastReadAtId)
        asm.getByVal(7, 4, 6)
        asm.jmpTrue(7, lblGrpHaveAckMap)
        asm.newObject(7)
        asm.putByVal(4, 6, 7)
        asm.bind(lblGrpHaveAckMap)
        asm.putByVal(7, 2, 5)

        // Clear S.unread[groupId] = 0 if present
        asm.loadConstString(6, unreadId)
        asm.getByVal(7, 4, 6)
        asm.jmpFalse(7, lblGrpSkipClearUnread)
        asm.loadConstInt(8, 0)
        asm.putByVal(7, 2, 8)
        asm.bind(lblGrpSkipClearUnread)

        // payload.set?.(r5) for instant <16ms ExistingGroupHeader re-render
        asm.getById(6, 1, setKeyId)
        asm.jmpFalse(6, lblGrpSkipSetter)
        asm.loadConstOp(OP_LOAD_CONST_UNDEFINED, 7)
        asm.call2(7, 6, 7, 5)
        asm.bind(lblGrpSkipSetter)

        // Set one-shot S.read_receipts = 1 and call entry.actions.markAsRead(ts, groupId)
        asm.jmpFalse(3, lblRet)
        asm.getById(6, 3, actionsId)
        asm.jmpFalse(6, lblRet)
        asm.getById(7, 6, markAsReadId)
        asm.jmpFalse(7, lblRet)
        asm.loadConstString(8, readReceiptsId)
        asm.loadConstInt(9, 1)
        asm.putByVal(4, 8, 9)
        asm.call3(9, 7, 6, 5, 2)
        asm.jmp(lblRet)

        // --- MODE 3: Locket Moment Mark as Viewed ---
        asm.bind(lblCheckMoment)
        asm.loadConstInt(3, MODE_MOMENT_VIEWED)
        asm.jStrictNotEqual(0, 3, lblRet)

        asm.getGlobalObject(4)
        asm.loadConstString(5, markMomentId)
        asm.getByVal(4, 4, 5) // r4 = M = global.markMomentAsViewed
        asm.jmpFalse(4, lblRet)
        asm.loadConstString(5, addViewedId)
        asm.getByVal(6, 4, 5) // r6 = historyDispatchV2
        asm.jmpFalse(6, lblRet)

        // One-shot bypass: M["android_mark_moment_as_viewed"] = 1
        asm.loadConstString(7, momentBypassId)
        asm.loadConstInt(8, 1)
        asm.putByVal(4, 7, 8)

        // historyDispatchV2({ type: "addViewedMoment", momentUid: r2 }).
        // Leave M["android_mark_moment_as_viewed"] = 1 intact until androidMarkMomentAsViewed()
        // consumes and clears it atomically, because React useImmerReducer may invoke
        // historyStateReducerV2 asynchronously on the next render rather than synchronously inside dispatch().
        asm.newObject(9)
        asm.loadConstString(10, addViewedId)
        asm.putNewOwnById(9, 10, typeId)
        asm.putNewOwnById(9, 2, momentUidId)
        asm.loadConstOp(OP_LOAD_CONST_UNDEFINED, 10)
        asm.call2(9, 6, 10, 9)

        // (payload.set || M.set?.[momentUid])?.(momentUid) for instant <16ms HistoryCellMetadata re-render
        asm.getById(6, 1, setKeyId)
        asm.jmpTrue(6, lblMomHaveSetter)
        asm.loadConstString(7, setKeyId)
        asm.getByVal(7, 4, 7)
        asm.jmpFalse(7, lblRet)
        asm.getByVal(6, 7, 2)
        asm.jmpFalse(6, lblRet)
        asm.bind(lblMomHaveSetter)
        asm.loadConstOp(OP_LOAD_CONST_UNDEFINED, 7)
        asm.call2(7, 6, 7, 2)
        // Release the React state setter reference from M.set[momentUid] immediately after marking viewed
        // so unmounted FlashList cells are never retained in global.markMomentAsViewed.set.
        asm.loadConstString(7, setKeyId)
        asm.getByVal(7, 4, 7)
        asm.jmpFalse(7, lblRet)
        asm.emitByte(OP_DEL_BY_VAL)
        asm.emitByte(8) // unused boolean result
        asm.emitByte(7) // obj = M.set
        asm.emitByte(2) // key = momentUid

        asm.bind(lblRet)
        asm.loadConstOp(OP_LOAD_CONST_UNDEFINED, 0)
        asm.ret(0)

        return HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = current,
            newCode = asm.finish(),
            newFrameSize = 11 + CALL3_OUTGOING_SLOTS,
            newHighestReadCacheIndex = asm.highestReadCacheIndex,
            siteLabel = "$label:ghostActionDispatcher",
            newParamCount = 3,
        ).sites
    }

    // =========================================================================
    // CHAT GHOST SITES
    // =========================================================================

    private fun patchDmMarkAsReadEffect(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        configKeyId: Int,
        label: String,
    ): List<AppliedSite> {
        val dmEffectFn = RNFBConfigGuardRewriter.findUniqueTarget(
            doc = doc,
            stringIds = stringIds,
            functionName = "t7",
            requiredStrings = listOf("active", "markAsRead", "conversation_uid"),
        )
        require(!dmEffectFn.overflowed && (dmEffectFn.flags and FLAG_HAS_DEBUG_INFO) == 0) {
            "DM markAsRead fn#${dmEffectFn.index} uses unsupported header/debug flags."
        }
        val origCode = doc.copySlice(dmEffectFn.codeOffset, dmEffectFn.codeSize)
        val markAsReadId = stringIds.getValue("markAsRead")
        val (apiEnvLevel, apiEnvSlot) = findEnvLoadBeforeProp(origCode, markAsReadId)

        val baseCache = maxOf(dmEffectFn.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(origCode)) + 1
        val asm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = origCode.size + 180)
        val lblReturnUndef = asm.createLabel("dmGhostSkip")
        val lblRunStock = asm.createLabel("dmGhostStock")

        // 1. Always cache the real DM markAsRead API function into global["markAsRead"]["markAsRead"].
        emitGetOrCreateGlobalBucket(asm, rObj = 0, rTmp0 = 1, rTmp1 = 2, keyId = markAsReadId)
        asm.getEnvironment(1, apiEnvLevel)
        asm.loadFromEnv(1, 1, apiEnvSlot)
        asm.getById(2, 1, markAsReadId)
        asm.loadConstString(1, markAsReadId)
        asm.putByVal(0, 1, 2)

        // 2. Suppress automatic markAsRead when Chat Ghost Mode is active.
        RNFBConfigGuardRewriter.emitCachedConfigCheck(
            asm = asm,
            doc = doc,
            stringIds = stringIds,
            r0 = 0,
            r1 = 1,
            r2 = 2,
            configKeyId = configKeyId,
            onTrue = lblReturnUndef,
            onFalse = lblRunStock,
        )

        asm.bind(lblReturnUndef)
        asm.loadConstOp(OP_LOAD_CONST_UNDEFINED, 0)
        asm.ret(0)

        asm.bind(lblRunStock)
        val prefixLen = asm.pc
        asm.emitRaw(origCode)

        val newFrameSize = maxOf(dmEffectFn.frameSize, 3 + CALL2_OUTGOING_SLOTS)
        return HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = dmEffectFn,
            newCode = asm.finish(),
            newFrameSize = newFrameSize,
            newHighestReadCacheIndex = maxOf(dmEffectFn.highestReadCacheIndex, asm.highestReadCacheIndex),
            siteLabel = "$label:dmMarkAsRead",
            exceptionHandlerDelta = prefixLen,
        ).sites
    }

    private fun patchGroupMarkAsReadGenerator(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        configKeyId: Int,
        label: String,
    ): List<AppliedSite> {
        val groupFn = RNFBConfigGuardRewriter.findUniqueTarget(
            doc = doc,
            stringIds = stringIds,
            functionName = "?anon_0_",
            requiredStrings = listOf("groupChatOp", "markAsRead", "group_id", "setLastRead"),
        )
        require(!groupFn.overflowed && (groupFn.flags and FLAG_HAS_DEBUG_INFO) == 0) {
            "Group markAsRead fn#${groupFn.index} uses unsupported header/debug flags."
        }
        val origCode = doc.copySlice(groupFn.codeOffset, groupFn.codeSize)
        val setLastReadId = stringIds.getValue("setLastRead")
        val markAsReadId = stringIds.getValue("markAsRead")
        val readReceiptsId = stringIds.getValue("read_receipts")
        val lastReadAtId = stringIds.getValue("lastReadAt")
        val unreadId = stringIds.getValue("unread")

        // Locate ResumeGenerator; JmpTrue[Long], param regs (timestamp = param1, groupId = param2),
        // and the GetEnvironment block that calls storage.setLastRead(group_id, timestamp).
        var insertOff = -1
        var localSetLastReadOff = -1
        var undefinedReg = -1
        var tsParamReg = -1
        var groupIdParamReg = -1
        var pos = 0
        var lastGetEnvOff = -1
        while (pos < origCode.size) {
            val op = origCode[pos]
            val step = HbcOpcodes.stepInstruction(origCode, pos, origCode.size)
            if (op == HbcOpcodes.OP_LOAD_PARAM && insertOff < 0) {
                val dst = origCode[pos + 1].toInt() and 0xff
                val idx = origCode[pos + 2].toInt() and 0xff
                if (idx == 1) tsParamReg = dst
                if (idx == 2) groupIdParamReg = dst
            }
            if (op == OP_RESUME_GENERATOR && insertOff < 0) {
                val jmpPos = pos + step
                val jmp = HbcDecoder.decodeJump(origCode, jmpPos, origCode.size)
                require(jmp != null) { "Expected jump after ResumeGenerator in fn#${groupFn.index}." }
                insertOff = jmpPos + jmp.len
            }
            if (op == OP_GET_ENVIRONMENT) {
                lastGetEnvOff = pos
            }
            if (op == OP_LOAD_CONST_UNDEFINED && undefinedReg < 0 && pos >= insertOff) {
                undefinedReg = origCode[pos + 1].toInt() and 0xff
            }
            if (HbcDecoder.extractStringId(origCode, pos, origCode.size) == setLastReadId) {
                require(lastGetEnvOff > insertOff) {
                    "Expected GetEnvironment before setLastRead in fn#${groupFn.index}."
                }
                localSetLastReadOff = lastGetEnvOff
                break
            }
            pos += step
        }
        require(
            insertOff >= 0 && localSetLastReadOff > insertOff && undefinedReg >= 0 &&
                tsParamReg >= 0 && groupIdParamReg >= 0,
        ) {
            "Could not locate groupChatOp/setLastRead split in fn#${groupFn.index} " +
                "(insertOff=$insertOff, localOff=$localSetLastReadOff, undefReg=$undefinedReg, ts=$tsParamReg, gid=$groupIdParamReg)."
        }

        val scratch = MomentSaveShareRewriter.findDeadLowRegisters(
            code = origCode,
            atPc = insertOff,
            frameSize = groupFn.frameSize,
            exclude = setOf(tsParamReg, groupIdParamReg),
            count = 4,
            exceptionHandlers = HbcRelocator.readExceptionHandlers(doc, groupFn),
        )
        val (s0, s1, s2, s3) = scratch

        val jumpStub = byteArrayOf(OP_JMP_LONG, 0, 0, 0, 0)
        val insertion = HbcRelocator.insertAndAdjustJumpsWithMap(origCode, insertOff, jumpStub, "groupMarkAsRead")
        val body = insertion.code
        val stubOff = insertion.insertedAtPc
        val trampolineOff = body.size
        HbcOpcodes.writeU32Le(body, stubOff + 1, (trampolineOff - stubOff).toLong() and 0xffffffffL)

        val origRpcPc = insertion.origToNewPc.getValue(insertOff)
        val localOnlyPc = insertion.origToNewPc.getValue(localSetLastReadOff)

        val baseCache = maxOf(groupFn.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(origCode)) + 1
        val asm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = body.size + 280)
        asm.emitRaw(body)

        val lblCheckGhost = asm.createLabel("grpCheckGhost")
        val lblSkipRpc = asm.createLabel("grpSkipRpc")
        val lblMarkUnread = asm.createLabel("grpMarkUnread")
        val lblHaveUnreadMap = asm.createLabel("grpHaveUnreadMap")
        val lblJumpLocal = asm.createLabel("grpJumpLocal")
        val lblRunRpc = asm.createLabel("grpRunRpc")

        // 1. Check one-shot manual bypass: S = global.markAsRead; if (S?.read_receipts === 1) { S.read_receipts = 0; goto origRpc; }
        asm.getGlobalObject(s0)
        asm.loadConstString(s1, markAsReadId)
        asm.getByVal(s0, s0, s1)
        asm.jmpFalse(s0, lblCheckGhost)
        asm.loadConstString(s1, readReceiptsId)
        asm.getByVal(s2, s0, s1)
        asm.loadConstInt(s3, 1)
        asm.jStrictNotEqual(s2, s3, lblCheckGhost)
        asm.loadConstInt(s3, 0)
        asm.putByVal(s0, s1, s3)
        asm.jmp(lblRunRpc)

        // 2. Check Chat Ghost Mode config flag.
        asm.bind(lblCheckGhost)
        RNFBConfigGuardRewriter.emitCachedConfigCheck(
            asm = asm,
            doc = doc,
            stringIds = stringIds,
            r0 = s0,
            r1 = s1,
            r2 = s2,
            configKeyId = configKeyId,
            onTrue = lblSkipRpc,
            onFalse = lblRunRpc,
        )

        // 3. Suppressed: record S.unread[groupId] = ts unless S.lastReadAt[groupId] >= ts.
        asm.bind(lblSkipRpc)
        emitGetOrCreateGlobalBucket(asm, rObj = s0, rTmp0 = s1, rTmp1 = s2, keyId = markAsReadId)
        asm.loadConstString(s1, lastReadAtId)
        asm.getByVal(s2, s0, s1)
        asm.jmpFalse(s2, lblMarkUnread)
        asm.getByVal(s3, s2, groupIdParamReg)
        asm.jmpFalse(s3, lblMarkUnread)
        asm.jGreaterEqual(s3, tsParamReg, lblJumpLocal)

        asm.bind(lblMarkUnread)
        asm.loadConstString(s1, unreadId)
        asm.getByVal(s2, s0, s1)
        asm.jmpTrue(s2, lblHaveUnreadMap)
        asm.newObject(s2)
        asm.putByVal(s0, s1, s2)
        asm.bind(lblHaveUnreadMap)
        asm.putByVal(s2, groupIdParamReg, tsParamReg)

        asm.bind(lblJumpLocal)
        asm.loadConstOp(OP_LOAD_CONST_UNDEFINED, undefinedReg)
        val jmpLocalOff = asm.pc
        asm.emitByte(OP_JMP_LONG)
        asm.emitI32Le(localOnlyPc - jmpLocalOff)

        asm.bind(lblRunRpc)
        val jmpOrigOff = asm.pc
        asm.emitByte(OP_JMP_LONG)
        asm.emitI32Le(origRpcPc - jmpOrigOff)

        return HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = groupFn,
            newCode = asm.finish(),
            newFrameSize = groupFn.frameSize,
            newHighestReadCacheIndex = maxOf(groupFn.highestReadCacheIndex, asm.highestReadCacheIndex),
            siteLabel = "$label:groupMarkAsRead",
            exceptionHandlerMap = insertion.origToNewPc,
        ).sites
    }

    /**
     * Instruments `GroupConversation`'s `t24` effect (`fn#56118`) right before `actions.markAsRead(ts, groupId)`
     * so `{ actions, timestamp }` is cached in `global.markAsRead.group_id[groupId]` for the header button.
     */
    private fun patchGroupTrackReadAction(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        label: String,
    ): List<AppliedSite> {
        val markAsReadId = stringIds.getValue("markAsRead")
        val groupIdKeyId = stringIds.getValue("group_id")
        val actionsId = stringIds.getValue("actions")
        val timestampId = stringIds.getValue("timestamp")

        val t24Fn = RNFBConfigGuardRewriter.findUniqueTarget(
            doc = doc,
            stringIds = stringIds,
            functionName = "t24",
            requiredStrings = listOf("markAsRead"),
        )
        require(!t24Fn.overflowed && (t24Fn.flags and FLAG_HAS_DEBUG_INFO) == 0) {
            "GroupConversation t24 fn#${t24Fn.index} uses unsupported header/debug flags."
        }
        val origCode = doc.copySlice(t24Fn.codeOffset, t24Fn.codeSize)

        // Locate `Call3 dst, callee, actionsReg, tsReg, groupIdReg` following `GetById callee, actionsReg, 'markAsRead'`.
        var seenMarkAsRead = false
        var call3Pc = -1
        var actionsReg = -1
        var tsReg = -1
        var groupIdReg = -1
        var pos = 0
        while (pos < origCode.size) {
            val op = origCode[pos]
            val step = HbcOpcodes.stepInstruction(origCode, pos, origCode.size)
            if (HbcDecoder.extractStringId(origCode, pos, origCode.size) == markAsReadId) {
                seenMarkAsRead = true
            } else if (seenMarkAsRead && op == OP_CALL3) {
                call3Pc = pos
                actionsReg = origCode[pos + 3].toInt() and 0xff
                tsReg = origCode[pos + 4].toInt() and 0xff
                groupIdReg = origCode[pos + 5].toInt() and 0xff
                break
            }
            pos += step
        }
        require(call3Pc >= 0 && actionsReg >= 0 && tsReg >= 0 && groupIdReg >= 0) {
            "Could not locate actions.markAsRead Call3 in GroupConversation t24 fn#${t24Fn.index}."
        }

        val jumpStub = byteArrayOf(OP_JMP_LONG, 0, 0, 0, 0)
        val inserted = HbcRelocator.insertAndAdjustJumpsWithMap(origCode, call3Pc, jumpStub, "$label:groupTrackReadAction")
        val body = inserted.code
        val stubOff = inserted.insertedAtPc
        val resumePc = inserted.origToNewPc.getValue(call3Pc)

        // Dedicated high registers r5..r8 + Call3 (9 outgoing slots) = 18.
        val newFrameSize = maxOf(t24Fn.frameSize, 9 + CALL3_OUTGOING_SLOTS)
        val baseCache = maxOf(t24Fn.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(body)) + 1
        val asm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = body.size + 96)
        asm.emitRaw(body)

        val trampPc = asm.pc
        val lblHaveMap = asm.createLabel("grpTrackHaveMap")
        emitGetOrCreateGlobalBucket(asm, rObj = 5, rTmp0 = 6, rTmp1 = 7, keyId = markAsReadId)
        asm.loadConstString(6, groupIdKeyId)
        asm.getByVal(7, 5, 6)
        asm.jmpTrue(7, lblHaveMap)
        asm.newObject(7)
        asm.putByVal(5, 6, 7)
        asm.bind(lblHaveMap)
        asm.newObject(8)
        asm.putNewOwnById(8, actionsReg, actionsId)
        asm.putNewOwnById(8, tsReg, timestampId)
        asm.putByVal(7, groupIdReg, 8)
        val jmpBackOff = asm.pc
        asm.emitByte(OP_JMP_LONG)
        asm.emitI32Le(resumePc - jmpBackOff)

        val finalCode = asm.finish()
        HbcOpcodes.writeU32Le(finalCode, stubOff + 1, (trampPc - stubOff).toLong() and 0xffffffffL)

        return HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = t24Fn,
            newCode = finalCode,
            newFrameSize = newFrameSize,
            newHighestReadCacheIndex = maxOf(t24Fn.highestReadCacheIndex, asm.highestReadCacheIndex),
            siteLabel = "$label:groupTrackReadAction",
            exceptionHandlerMap = inserted.origToNewPc,
        ).sites
    }

    /**
     * Clean zero-env, zero-CallBuiltin body replacement for `ConversationBaseHeader`'s `headerRight`
     * callback (`fn#56568`), shared by both 1-on-1 DMs and Group Chats via `.bind(null, descriptor)`.
     */
    private fun patchChatHeaderRightRenderer(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        orig: FunctionMeta,
        label: String,
    ): List<AppliedSite> {
        require(!orig.overflowed && (orig.flags and FLAG_HAS_DEBUG_INFO) == 0) {
            "Chat headerRight fn#${orig.index} uses unsupported header/debug flags."
        }

        val typeId = stringIds.getValue("type")
        val activeId = stringIds.getValue("active")
        val idKeyId = stringIds.getValue("id")
        val dataKeyId = stringIds.getValue("data")
        val setKeyId = stringIds.getValue("set")
        val jsxId = stringIds.getValue("jsx")
        val touchableId = stringIds.getValue("TouchableOpacity")
        val vectorId = stringIds.getValue("LocketVectorDrawable")
        val tintColorId = stringIds.getValue("tintColor")
        val onPressId = stringIds.getValue("onPress")
        val resourceNameId = stringIds.getValue("resourceName")
        val styleId = stringIds.getValue("style")
        val widthId = stringIds.getValue("width")
        val heightId = stringIds.getValue("height")
        val opacityId = stringIds.getValue("opacity")
        val activeOpacityId = stringIds.getValue("activeOpacity")
        val disabledId = stringIds.getValue("disabled")
        val paddingId = stringIds.getValue("padding")
        val hitSlopId = stringIds.getValue("hitSlop")
        val topId = stringIds.getValue("top")
        val bottomId = stringIds.getValue("bottom")
        val leftId = stringIds.getValue("left")
        val rightId = stringIds.getValue("right")
        val childrenId = stringIds.getValue("children")
        val bindId = stringIds.getValue("bind")
        val icEyeId = stringIds.getValue("ic_eye")
        val icEyeSlashId = stringIds.getValue("ic_eye_slash")

        // Uses r0..r10 + Call4 (10 outgoing slots) = 21. Zero CallBuiltin / zero GetEnvironment!
        val asm = HbcAssembler(doc, initialReadCacheIndex = 0, initialCapacity = 360)
        val lblReturnNull = asm.createLabel("hrRetNull")
        val lblReadIcon = asm.createLabel("hrReadIcon")
        val lblHaveIconName = asm.createLabel("hrHaveIconName")
        val lblDisabledBtn = asm.createLabel("hrDisabledBtn")
        val lblRenderBtn = asm.createLabel("hrRenderBtn")

        // param1 = descriptor { type, id, active, data, set, jsx, TouchableOpacity, LocketVectorDrawable, tintColor, onPress }
        asm.loadParam(0, 1)
        asm.jmpFalse(0, lblReturnNull)
        asm.getById(1, 0, typeId)
        asm.jmpFalse(1, lblReturnNull)

        asm.getById(2, 0, activeId) // r2 = unread boolean
        asm.getById(3, 0, jsxId) // r3 = jsx
        asm.loadConstOp(OP_LOAD_CONST_UNDEFINED, 4) // r4 = undefined

        // 1. Build <LocketVectorDrawable resourceName={unread ? "ic_eye_slash" : "ic_eye"} style={{ width: 22, height: 22, tintColor }} />
        asm.jmpFalse(2, lblReadIcon)
        asm.loadConstString(5, icEyeSlashId)
        asm.jmp(lblHaveIconName)
        asm.bind(lblReadIcon)
        asm.loadConstString(5, icEyeId)
        asm.bind(lblHaveIconName)

        asm.newObject(6)
        asm.loadConstInt(7, 22)
        asm.putNewOwnById(6, 7, widthId)
        asm.putNewOwnById(6, 7, heightId)
        asm.getById(7, 0, tintColorId)
        asm.putNewOwnById(6, 7, tintColorId)

        asm.newObject(7)
        asm.putNewOwnById(7, 5, resourceNameId)
        asm.putNewOwnById(7, 6, styleId)
        asm.getById(8, 0, vectorId)
        asm.call3(5, 3, 4, 8, 7) // r5 = iconEl

        // 2. Build <TouchableOpacity ...>{iconEl}</TouchableOpacity>
        asm.newObject(6) // r6 = touchable props
        asm.newObject(7) // r7 = style
        asm.loadConstInt(8, 4)
        asm.putNewOwnById(7, 8, paddingId)

        asm.jmpFalse(2, lblDisabledBtn)

        // Unread (active): opacity 1.0, activeOpacity 0.6, hitSlop 10, onPress = dispatcher.bind(null, mode, payload)
        asm.loadConstInt(8, 1)
        asm.putNewOwnById(7, 8, opacityId)
        asm.putNewOwnById(6, 7, styleId)
        asm.loadConstDouble(8, 0.6)
        asm.putNewOwnById(6, 8, activeOpacityId)
        emitHitSlopObject(asm, dst = 8, valReg = 9, px = 10, topId = topId, bottomId = bottomId, leftId = leftId, rightId = rightId)
        asm.putNewOwnById(6, 8, hitSlopId)

        // payload = { id: r0.id, data: r0.data, set: r0.set }
        asm.newObject(8)
        asm.getById(9, 0, idKeyId)
        asm.putNewOwnById(8, 9, idKeyId)
        asm.getById(9, 0, dataKeyId)
        asm.putNewOwnById(8, 9, dataKeyId)
        asm.getById(9, 0, setKeyId)
        asm.putNewOwnById(8, 9, setKeyId)

        asm.getById(9, 0, onPressId) // dispatcherFn
        asm.getById(10, 9, bindId) // dispatcherFn.bind
        asm.loadConstOp(OP_LOAD_CONST_NULL, 7)
        asm.call4(7, 10, 9, 7, 1, 8) // r7 = dispatcherFn.bind(null, mode, payload)
        asm.putNewOwnById(6, 7, onPressId)
        asm.jmp(lblRenderBtn)

        // Already read (disabled): opacity 0.4, disabled = true
        asm.bind(lblDisabledBtn)
        asm.loadConstDouble(8, 0.4)
        asm.putNewOwnById(7, 8, opacityId)
        asm.putNewOwnById(6, 7, styleId)
        asm.loadConstOp(OP_LOAD_CONST_TRUE, 8)
        asm.putNewOwnById(6, 8, disabledId)

        asm.bind(lblRenderBtn)
        asm.putNewOwnById(6, 5, childrenId)
        asm.getById(8, 0, touchableId)
        asm.call3(0, 3, 4, 8, 6)
        asm.ret(0)

        asm.bind(lblReturnNull)
        asm.loadConstOp(OP_LOAD_CONST_NULL, 0)
        asm.ret(0)

        return HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = orig,
            newCode = asm.finish(),
            newFrameSize = 11 + CALL4_OUTGOING_SLOTS,
            newHighestReadCacheIndex = asm.highestReadCacheIndex,
            siteLabel = "$label:chatHeaderRight",
        ).sites
    }

    /**
     * Instruments `ConversationHeader` (`fn#56577`) so when `read_receipts` is active:
     * - skips the final `<ConversationBaseHeader>` memo-cache hit (ensuring `isRead` updates re-render),
     * - forwards `uid: route.params.uid` and `data: conversations[uid]` on `<ConversationBaseHeader>` props.
     */
    private fun patchConversationHeader(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        configKeyId: Int,
        label: String,
    ): List<AppliedSite> {
        val convHeaderFn = RNFBConfigGuardRewriter.findUniqueTarget(
            doc = doc,
            stringIds = stringIds,
            functionName = "ConversationHeader",
            requiredStrings = listOf("useConversations", "useAuthState", "ConversationBaseHeader"),
        )
        require(!convHeaderFn.overflowed && (convHeaderFn.flags and FLAG_HAS_DEBUG_INFO) == 0) {
            "ConversationHeader fn#${convHeaderFn.index} uses unsupported header/debug flags."
        }
        val origCode = doc.copySlice(convHeaderFn.codeOffset, convHeaderFn.codeSize)
        val conversationsId = stringIds.getValue("conversations")
        val baseHeaderStrId = stringIds.getValue("ConversationBaseHeader")
        val uidId = stringIds.getValue("uid")
        val dataId = stringIds.getValue("data")
        val routeId = stringIds.getValue("route")
        val paramsId = stringIds.getValue("params")

        // 1. Find `GetById convReg, ..., 'conversations'`, memo-hit `Jmp -> ret`, and `Call3 jsx(ConversationBaseHeader, propsReg)`.
        var afterConvsPc = -1
        var convsReg = -1
        var baseHeaderBlockStartPc = -1
        var memoCheckPc = -1
        var call3Pc = -1
        var propsReg = -1
        var pos = 0
        while (pos < origCode.size) {
            val op = origCode[pos]
            val step = HbcOpcodes.stepInstruction(origCode, pos, origCode.size)
            val sid = HbcDecoder.extractStringId(origCode, pos, origCode.size)
            if (sid == conversationsId && afterConvsPc < 0) {
                convsReg = origCode[pos + 1].toInt() and 0xff
                afterConvsPc = pos + step
            }
            if (sid == baseHeaderStrId) {
                // Walk backwards slightly: the Jmp immediately before LoadFromEnvironment/GetById 'jsx' is the memo-hit Jmp.
                // Find the preceding Jmp right before this render block.
                var scan = 0
                var lastJmpEnd = -1
                while (scan < pos) {
                    val sStep = HbcOpcodes.stepInstruction(origCode, scan, origCode.size)
                    val jmp = HbcDecoder.decodeJump(origCode, scan, origCode.size)
                    val sOp = origCode[scan]
                    if (jmp != null && (sOp == HbcOpcodes.OP_JMP || sOp == OP_JMP_LONG)) {
                        lastJmpEnd = scan + sStep
                    }
                    scan += sStep
                }
                baseHeaderBlockStartPc = lastJmpEnd
            }
            if (baseHeaderBlockStartPc > 0 && call3Pc < 0 && op == OP_CALL3) {
                call3Pc = pos
                propsReg = origCode[pos + 5].toInt() and 0xff
            }
            pos += step
        }
        // Find memoCheckPc: highest jump target strictly before baseHeaderBlockStartPc (start of final memo check).
        run {
            var scan = 0
            while (scan < baseHeaderBlockStartPc) {
                val sStep = HbcOpcodes.stepInstruction(origCode, scan, origCode.size)
                val jmp = HbcDecoder.decodeJump(origCode, scan, origCode.size)
                val sOp = origCode[scan]
                if (jmp != null && (sOp == HbcOpcodes.OP_JMP || sOp == OP_JMP_LONG) &&
                    jmp.targetRelPc < baseHeaderBlockStartPc && jmp.targetRelPc > memoCheckPc
                ) {
                    memoCheckPc = jmp.targetRelPc
                }
                scan += sStep
            }
        }
        require(afterConvsPc > 0 && convsReg >= 0 && memoCheckPc > 0 && baseHeaderBlockStartPc > memoCheckPc && call3Pc > baseHeaderBlockStartPc && propsReg >= 0) {
            "Could not locate ConversationHeader anchors in fn#${convHeaderFn.index} " +
                "(afterConvs=$afterConvsPc, memo=$memoCheckPc, block=$baseHeaderBlockStartPc, call3=$call3Pc)."
        }
        require(origCode[memoCheckPc] == HbcOpcodes.OP_LOAD_CONST_UINT8) {
            "Expected LoadConstUInt8 memo-slot initializer at +$memoCheckPc in fn#${convHeaderFn.index}."
        }
        // Insert memo-bypass AFTER `LoadConstUInt8 r2, <slot>` so `r2` stays initialized for end-of-block cache writes.
        val memoBypassPc = memoCheckPc + HbcOpcodes.stepInstruction(origCode, memoCheckPc, origCode.size)

        // Dedicated high registers: r15 = saved props (LoadParam 1), r16 = saved conversations, r17..r19 = scratch.
        // frameSize = max(24, 20 + CALL3_OUTGOING_SLOTS = 29).
        val rSavedProps = 15
        val rSavedConvs = 16
        val rS0 = 17
        val rS1 = 18
        val rS2 = 19

        // Chain 3 clean insertions on origCode:
        // (a) Mov rSavedConvs, convsReg right after `GetById convsReg, ..., 'conversations'`
        val movBytes = byteArrayOf(OP_MOV, rSavedConvs.toByte(), convsReg.toByte())
        val ins1 = HbcRelocator.insertAndAdjustJumpsWithMap(origCode, afterConvsPc, movBytes, "$label:convHeaderSaveConvs")
        val memoPc1 = ins1.origToNewPc.getValue(memoBypassPc)
        val blockPc1 = ins1.origToNewPc.getValue(baseHeaderBlockStartPc)
        val call3Pc1 = ins1.origToNewPc.getValue(call3Pc)

        // (b) JmpLong stub right after `LoadConstUInt8 r2, <slot>` at memoBypassPc
        val stub1 = byteArrayOf(OP_JMP_LONG, 0, 0, 0, 0)
        val ins2 = HbcRelocator.insertAndAdjustJumpsWithMap(
            origCode = ins1.code,
            insertOff = memoPc1,
            insertedBlock = stub1,
            label = "$label:convHeaderMemoBypass",
        )
        val memoStubRelPc = ins2.insertedAtPc
        val memoResumeRelPc = ins2.origToNewPc.getValue(memoPc1)
        val blockPc2 = ins2.origToNewPc.getValue(blockPc1)
        val call3Pc2 = ins2.origToNewPc.getValue(call3Pc1)

        // (c) JmpLong stub right before Call3 jsx(ConversationBaseHeader, propsReg)
        val stub2 = byteArrayOf(OP_JMP_LONG, 0, 0, 0, 0)
        val ins3 = HbcRelocator.insertAndAdjustJumpsWithMap(ins2.code, call3Pc2, stub2, "$label:convHeaderAttachProps")
        val body = ins3.code
        val memoStubFinalRel = ins3.origToNewPc.getValue(memoStubRelPc)
        val memoResumeFinalRel = ins3.origToNewPc.getValue(memoResumeRelPc)
        val blockFinalRel = ins3.origToNewPc.getValue(blockPc2)
        val callStubFinalRel = ins3.insertedAtPc
        val callResumeFinalRel = ins3.origToNewPc.getValue(call3Pc2)

        val baseCache = maxOf(convHeaderFn.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(body)) + 1
        val asm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = body.size + 180)

        // Prologue: save props in rSavedProps (3 bytes!)
        asm.loadParam(rSavedProps, 1)
        val prefixLen = asm.pc
        asm.emitRaw(body)

        // Trampoline 1 (at memoCheckPc): if read_receipts active -> jump to blockFinalRel, else memoResumeFinalRel
        val tramp1Pc = asm.pc
        val lblSkipMemo = asm.createLabel("chSkipMemo")
        val lblRunMemo = asm.createLabel("chRunMemo")
        RNFBConfigGuardRewriter.emitCachedConfigCheck(
            asm = asm,
            doc = doc,
            stringIds = stringIds,
            r0 = rS0,
            r1 = rS1,
            r2 = rS2,
            configKeyId = configKeyId,
            onTrue = lblSkipMemo,
            onFalse = lblRunMemo,
        )
        asm.bind(lblSkipMemo)
        val jmpBlockOff = asm.pc
        asm.emitByte(OP_JMP_LONG)
        asm.emitI32Le((prefixLen + blockFinalRel) - jmpBlockOff)
        asm.bind(lblRunMemo)
        val jmpMemoResumeOff = asm.pc
        asm.emitByte(OP_JMP_LONG)
        asm.emitI32Le((prefixLen + memoResumeFinalRel) - jmpMemoResumeOff)

        // Trampoline 2 (before Call3 jsx(ConversationBaseHeader, propsReg)): attach uid & data when active
        val tramp2Pc = asm.pc
        val lblAttach = asm.createLabel("chAttach")
        val lblResumeCall = asm.createLabel("chResumeCall")
        RNFBConfigGuardRewriter.emitCachedConfigCheck(
            asm = asm,
            doc = doc,
            stringIds = stringIds,
            r0 = rS0,
            r1 = rS1,
            r2 = rS2,
            configKeyId = configKeyId,
            onTrue = lblAttach,
            onFalse = lblResumeCall,
        )
        asm.bind(lblAttach)
        asm.getById(rS0, rSavedProps, routeId)
        asm.jmpFalse(rS0, lblResumeCall)
        asm.getById(rS0, rS0, paramsId)
        asm.jmpFalse(rS0, lblResumeCall)
        asm.getById(rS1, rS0, uidId) // rS1 = conversation uid
        asm.jmpFalse(rS1, lblResumeCall)
        asm.putNewOwnById(propsReg, rS1, uidId)
        asm.getByVal(rS2, rSavedConvs, rS1) // rS2 = conversations[uid]
        asm.putNewOwnById(propsReg, rS2, dataId)

        asm.bind(lblResumeCall)
        val jmpCallResumeOff = asm.pc
        asm.emitByte(OP_JMP_LONG)
        asm.emitI32Le((prefixLen + callResumeFinalRel) - jmpCallResumeOff)

        val finalCode = asm.finish()
        val absMemoStub = prefixLen + memoStubFinalRel
        HbcOpcodes.writeU32Le(finalCode, absMemoStub + 1, (tramp1Pc - absMemoStub).toLong() and 0xffffffffL)
        val absCallStub = prefixLen + callStubFinalRel
        HbcOpcodes.writeU32Le(finalCode, absCallStub + 1, (tramp2Pc - absCallStub).toLong() and 0xffffffffL)

        val newFrameSize = maxOf(convHeaderFn.frameSize, 20 + CALL3_OUTGOING_SLOTS)
        return HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = convHeaderFn,
            newCode = finalCode,
            newFrameSize = newFrameSize,
            newHighestReadCacheIndex = maxOf(convHeaderFn.highestReadCacheIndex, asm.highestReadCacheIndex),
            siteLabel = "$label:dmConversationHeader",
            exceptionHandlerDelta = prefixLen,
        ).sites
    }

    /**
     * Instruments `ConversationBaseHeader` (`fn#56570`) so when `read_receipts` is active and `props.uid`
     * is present (live 1-on-1 DM, not Draft/Empty):
     * - skips `<Header>` memo-cache hit,
     * - replaces `headerRight` (`r13`) with `headerRightFn.bind(null, dmDescriptor)`.
     */
    private fun patchConversationBaseHeader(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        baseHeaderFn: FunctionMeta,
        headerRightFnIdx: Int,
        dispatcherFnIdx: Int,
        configKeyId: Int,
        label: String,
    ): List<AppliedSite> {
        require(!baseHeaderFn.overflowed && (baseHeaderFn.flags and FLAG_HAS_DEBUG_INFO) == 0) {
            "ConversationBaseHeader fn#${baseHeaderFn.index} uses unsupported header/debug flags."
        }
        val origCode = doc.copySlice(baseHeaderFn.codeOffset, baseHeaderFn.codeSize)
        val headerRightId = stringIds.getValue("headerRight")
        val headerStrId = stringIds.getValue("Header")
        val uidId = stringIds.getValue("uid")
        val dataId = stringIds.getValue("data")
        val navigationId = stringIds.getValue("navigation")
        val isReadId = stringIds.getValue("isRead")
        val latestMessageId = stringIds.getValue("latestMessage")
        val createdAtId = stringIds.getValue("createdAt")
        val markAsReadId = stringIds.getValue("markAsRead")
        val conversationsId = stringIds.getValue("conversations")
        val typeId = stringIds.getValue("type")
        val idKeyId = stringIds.getValue("id")
        val activeId = stringIds.getValue("active")
        val jsxId = stringIds.getValue("jsx")
        val touchableId = stringIds.getValue("TouchableOpacity")
        val vectorId = stringIds.getValue("LocketVectorDrawable")
        val defaultId = stringIds.getValue("default")
        val whiteId = stringIds.getValue("WHITE")
        val tintColorId = stringIds.getValue("tintColor")
        val onPressId = stringIds.getValue("onPress")
        val bindId = stringIds.getValue("bind")

        // Dynamically derive module env slots from ConversationBaseHeader and its sibling headerRight closure:
        // jsx slot, Colors slot from ConversationBaseHeader; TouchableOpacity & LocketVectorDrawable from fn#56564/56572.
        val jsxEnvSlot = findEnvLoadBeforeProp(origCode, jsxId).second
        val colorsEnvSlot = findEnvLoadBeforeProp(origCode, whiteId).second
        // Find module env slots for react-native (View/TouchableOpacity) and LocketVectorDrawable from fn#56564's child closures.
        val rnEnvSlot = findSiblingEnvSlotForProp(doc, baseHeaderFn, stringIds.getValue("View"), parentEnvLevel = 1)
        val vectorEnvSlot = findSiblingEnvSlotForProp(doc, baseHeaderFn, vectorId, parentEnvLevel = 0)

        // Locate `<Header>` memo-check block start, `<Header>` render block start, and `PutNewOwnById propsReg, hrReg, 'headerRight'`.
        var headerBlockStartPc = -1
        var memoCheckPc = -1
        var putHrPc = -1
        var hrValReg = -1
        var pos = 0
        while (pos < origCode.size) {
            val step = HbcOpcodes.stepInstruction(origCode, pos, origCode.size)
            val sid = HbcDecoder.extractStringId(origCode, pos, origCode.size)
            if (sid == headerStrId && headerBlockStartPc < 0) {
                var scan = 0
                var lastJmpEnd = -1
                while (scan < pos) {
                    val sStep = HbcOpcodes.stepInstruction(origCode, scan, origCode.size)
                    val jmp = HbcDecoder.decodeJump(origCode, scan, origCode.size)
                    val sOp = origCode[scan]
                    if (jmp != null && (sOp == HbcOpcodes.OP_JMP || sOp == OP_JMP_LONG)) {
                        lastJmpEnd = scan + sStep
                    }
                    scan += sStep
                }
                headerBlockStartPc = lastJmpEnd
            }
            if (sid == headerRightId) {
                putHrPc = pos
                hrValReg = origCode[pos + 2].toInt() and 0xff
            }
            pos += step
        }
        run {
            var scan = 0
            while (scan < headerBlockStartPc) {
                val sStep = HbcOpcodes.stepInstruction(origCode, scan, origCode.size)
                val jmp = HbcDecoder.decodeJump(origCode, scan, origCode.size)
                val sOp = origCode[scan]
                if (jmp != null && (sOp == HbcOpcodes.OP_JMP || sOp == OP_JMP_LONG) &&
                    jmp.targetRelPc < headerBlockStartPc && jmp.targetRelPc > memoCheckPc
                ) {
                    memoCheckPc = jmp.targetRelPc
                }
                scan += sStep
            }
        }
        require(memoCheckPc > 0 && headerBlockStartPc > memoCheckPc && putHrPc > headerBlockStartPc && hrValReg >= 0) {
            "Could not locate ConversationBaseHeader anchors in fn#${baseHeaderFn.index} " +
                "(memo=$memoCheckPc, block=$headerBlockStartPc, putHr=$putHrPc)."
        }
        require(origCode[memoCheckPc] == HbcOpcodes.OP_LOAD_CONST_UINT8) {
            "Expected LoadConstUInt8 memo-slot initializer at +$memoCheckPc in fn#${baseHeaderFn.index}."
        }
        val memoBypassPc = memoCheckPc + HbcOpcodes.stepInstruction(origCode, memoCheckPc, origCode.size)

        // Dedicated high registers: r19 = saved props (LoadParam 1), r20..r26 = scratch.
        // frameSize = max(28, 27 + CALL3_OUTGOING_SLOTS = 36).
        val rProps = 19
        val rM = 20 // moduleEnv / scratch
        val rA = 21
        val rB = 22
        val rC = 23
        val rD = 24
        val rE = 25
        val rF = 26

        val stub1 = byteArrayOf(OP_JMP_LONG, 0, 0, 0, 0)
        val ins1 = HbcRelocator.insertAndAdjustJumpsWithMap(
            origCode = origCode,
            insertOff = memoBypassPc,
            insertedBlock = stub1,
            label = "$label:dmBaseMemoBypass",
        )
        val memoStubRel = ins1.insertedAtPc
        val memoResumeRel = ins1.origToNewPc.getValue(memoBypassPc)
        val blockRel1 = ins1.origToNewPc.getValue(headerBlockStartPc)
        val putHrRel1 = ins1.origToNewPc.getValue(putHrPc)

        val stub2 = byteArrayOf(OP_JMP_LONG, 0, 0, 0, 0)
        val ins2 = HbcRelocator.insertAndAdjustJumpsWithMap(ins1.code, putHrRel1, stub2, "$label:dmBaseHeaderRight")
        val body = ins2.code
        val memoStubFinal = ins2.origToNewPc.getValue(memoStubRel)
        val memoResumeFinal = ins2.origToNewPc.getValue(memoResumeRel)
        val blockFinal = ins2.origToNewPc.getValue(blockRel1)
        val hrStubFinal = ins2.insertedAtPc
        val hrResumeFinal = ins2.origToNewPc.getValue(putHrRel1)

        val baseCache = maxOf(baseHeaderFn.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(body)) + 1
        val asm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = body.size + 420)

        asm.loadParam(rProps, 1)
        val prefixLen = asm.pc
        asm.emitRaw(body)

        // Trampoline 1 (memoCheckPc): if read_receipts && props.uid -> skip memo hit
        val tramp1Pc = asm.pc
        val lblCheckUid1 = asm.createLabel("dmBaseCheckUid1")
        val lblRunMemo = asm.createLabel("dmBaseRunMemo")
        RNFBConfigGuardRewriter.emitCachedConfigCheck(
            asm = asm,
            doc = doc,
            stringIds = stringIds,
            r0 = rM,
            r1 = rA,
            r2 = rB,
            configKeyId = configKeyId,
            onTrue = lblCheckUid1,
            onFalse = lblRunMemo,
        )
        asm.bind(lblCheckUid1)
        asm.getById(rA, rProps, uidId)
        asm.jmpFalse(rA, lblRunMemo)
        val jmpBlockOff = asm.pc
        asm.emitByte(OP_JMP_LONG)
        asm.emitI32Le((prefixLen + blockFinal) - jmpBlockOff)
        asm.bind(lblRunMemo)
        val jmpMemoResumeOff = asm.pc
        asm.emitByte(OP_JMP_LONG)
        asm.emitI32Le((prefixLen + memoResumeFinal) - jmpMemoResumeOff)

        // Trampoline 2 (before PutNewOwnById 'headerRight'): compute unread & bind descriptor onto headerRightFn!
        val tramp2Pc = asm.pc
        val lblCheckUid2 = asm.createLabel("dmBaseCheckUid2")
        val lblIsReadFalse = asm.createLabel("dmBaseUnreadCheck")
        val lblHaveUnread = asm.createLabel("dmBaseHaveUnread")
        val lblResumeHr = asm.createLabel("dmBaseResumeHr")
        RNFBConfigGuardRewriter.emitCachedConfigCheck(
            asm = asm,
            doc = doc,
            stringIds = stringIds,
            r0 = rM,
            r1 = rA,
            r2 = rB,
            configKeyId = configKeyId,
            onTrue = lblCheckUid2,
            onFalse = lblResumeHr,
        )
        asm.bind(lblCheckUid2)
        asm.getById(rA, rProps, uidId) // rA = conversation uid
        asm.jmpFalse(rA, lblResumeHr)

        // rB = unread (default false), rC = latestMessage.createdAt (default 0)
        asm.loadConstOp(OP_LOAD_CONST_FALSE, rB)
        asm.loadConstInt(rC, 0)
        asm.getById(rD, rProps, dataId) // rD = conversations[uid]
        asm.jmpFalse(rD, lblHaveUnread)
        asm.getById(rE, rD, latestMessageId)
        asm.jmpFalse(rE, lblIsReadFalse)
        asm.getById(rC, rE, createdAtId)
        asm.bind(lblIsReadFalse)
        asm.getById(rE, rD, isReadId)
        asm.loadConstOp(OP_LOAD_CONST_FALSE, rF)
        asm.jStrictNotEqual(rE, rF, lblHaveUnread)
        // Check optimistic DM ack: if (S?.conversations?.[uid] >= rC && rC > 0) -> already read!
        asm.getGlobalObject(rE)
        asm.loadConstString(rF, markAsReadId)
        asm.getByVal(rE, rE, rF)
        asm.loadConstOp(OP_LOAD_CONST_TRUE, rB)
        asm.jmpFalse(rE, lblHaveUnread)
        asm.loadConstString(rF, conversationsId)
        asm.getByVal(rE, rE, rF)
        asm.jmpFalse(rE, lblHaveUnread)
        asm.getByVal(rE, rE, rA) // rE = optimisticAckTs
        asm.jmpFalse(rE, lblHaveUnread)
        asm.jLess(rE, rC, lblHaveUnread)
        asm.loadConstOp(OP_LOAD_CONST_FALSE, rB)

        asm.bind(lblHaveUnread)
        // Build extra = { navigation: props.navigation, createdAt: rC }
        asm.newObject(rD)
        asm.getById(rE, rProps, navigationId)
        asm.putNewOwnById(rD, rE, navigationId)
        asm.putNewOwnById(rD, rC, createdAtId)

        // Build descriptor in rE using fresh moduleEnv in rM
        asm.getEnvironment(rM, 0)
        asm.newObject(rE)
        asm.loadConstInt(rF, MODE_DM_READ)
        asm.putNewOwnById(rE, rF, typeId)
        asm.putNewOwnById(rE, rA, idKeyId)
        asm.putNewOwnById(rE, rB, activeId)
        asm.putNewOwnById(rE, rD, dataId)
        asm.loadFromEnv(rF, rM, jsxEnvSlot)
        asm.getById(rF, rF, jsxId)
        asm.putNewOwnById(rE, rF, jsxId)
        asm.loadFromEnv(rF, rM, rnEnvSlot)
        asm.getById(rF, rF, touchableId)
        asm.putNewOwnById(rE, rF, touchableId)
        asm.loadFromEnv(rF, rM, vectorEnvSlot)
        asm.getById(rF, rF, vectorId)
        asm.putNewOwnById(rE, rF, vectorId)
        asm.loadFromEnv(rF, rM, colorsEnvSlot)
        asm.getById(rF, rF, defaultId)
        asm.getById(rF, rF, whiteId)
        asm.putNewOwnById(rE, rF, tintColorId)
        asm.createClosure(rF, rM, dispatcherFnIdx)
        asm.putNewOwnById(rE, rF, onPressId)

        // hrValReg = CreateClosure(headerRightFnIdx).bind(null, descriptor)
        asm.createClosure(rC, rM, headerRightFnIdx)
        asm.getById(rD, rC, bindId)
        asm.loadConstOp(OP_LOAD_CONST_NULL, rF)
        asm.call3(hrValReg, rD, rC, rF, rE)

        asm.bind(lblResumeHr)
        val jmpHrResumeOff = asm.pc
        asm.emitByte(OP_JMP_LONG)
        asm.emitI32Le((prefixLen + hrResumeFinal) - jmpHrResumeOff)

        val finalCode = asm.finish()
        val absMemoStub = prefixLen + memoStubFinal
        HbcOpcodes.writeU32Le(finalCode, absMemoStub + 1, (tramp1Pc - absMemoStub).toLong() and 0xffffffffL)
        val absHrStub = prefixLen + hrStubFinal
        HbcOpcodes.writeU32Le(finalCode, absHrStub + 1, (tramp2Pc - absHrStub).toLong() and 0xffffffffL)

        val newFrameSize = maxOf(baseHeaderFn.frameSize, 27 + CALL3_OUTGOING_SLOTS)
        return HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = baseHeaderFn,
            newCode = finalCode,
            newFrameSize = newFrameSize,
            newHighestReadCacheIndex = maxOf(baseHeaderFn.highestReadCacheIndex, asm.highestReadCacheIndex),
            siteLabel = "$label:dmBaseHeader",
            exceptionHandlerDelta = prefixLen,
        ).sites
    }

    /**
     * Instruments `ExistingGroupHeader` (`fn#56585`) so when `read_receipts` is active and `isGroupMember`:
     * - calls `React.useState(0)` unconditionally for instant `<16ms` re-render on tap,
     * - tracks pre-open unread / ghost-skipped vs server-acked activity (ignoring own messages),
     * - bypasses `<Header>` memo-cache hit and attaches `headerRight = headerRightFn.bind(null, descriptor)`.
     */
    private fun patchExistingGroupHeader(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        headerRightFnIdx: Int,
        dispatcherFnIdx: Int,
        configKeyId: Int,
        label: String,
    ): List<AppliedSite> {
        val groupHeaderFn = RNFBConfigGuardRewriter.findUniqueTarget(
            doc = doc,
            stringIds = stringIds,
            functionName = "ExistingGroupHeader",
            requiredStrings = listOf("useGroupById", "isGroupMember", "useAuthState", "Header"),
        )
        require(!groupHeaderFn.overflowed && (groupHeaderFn.flags and FLAG_HAS_DEBUG_INFO) == 0) {
            "ExistingGroupHeader fn#${groupHeaderFn.index} uses unsupported header/debug flags."
        }
        val origCode = doc.copySlice(groupHeaderFn.codeOffset, groupHeaderFn.codeSize)

        val groupIdStrId = stringIds.getValue("groupId")
        val useGroupByIdStrId = stringIds.getValue("useGroupById")
        val authUserIdStrId = stringIds.getValue("authUserId")
        val isGroupMemberStrId = stringIds.getValue("isGroupMember")
        val useStateId = stringIds.getValue("useState")
        val headerStrId = stringIds.getValue("Header")
        val headerRightId = stringIds.getValue("headerRight")
        val latestMessageId = stringIds.getValue("latestMessage")
        val userIdStrId = stringIds.getValue("userId")
        val createdAtId = stringIds.getValue("createdAt")
        val lastReadAtId = stringIds.getValue("lastReadAt")
        val markAsReadId = stringIds.getValue("markAsRead")
        val groupIdKeyId = stringIds.getValue("group_id")
        val timestampId = stringIds.getValue("timestamp")
        val unreadId = stringIds.getValue("unread")
        val typeId = stringIds.getValue("type")
        val idKeyId = stringIds.getValue("id")
        val activeId = stringIds.getValue("active")
        val dataId = stringIds.getValue("data")
        val setId = stringIds.getValue("set")
        val jsxId = stringIds.getValue("jsx")
        val touchableId = stringIds.getValue("TouchableOpacity")
        val vectorId = stringIds.getValue("LocketVectorDrawable")
        val defaultId = stringIds.getValue("default")
        val whiteId = stringIds.getValue("WHITE")
        val tintColorId = stringIds.getValue("tintColor")
        val onPressId = stringIds.getValue("onPress")
        val bindId = stringIds.getValue("bind")

        val reactEnvSlot = findEnvLoadBeforeProp(origCode, useStateId).second
        val jsxEnvSlot = findEnvLoadBeforeProp(origCode, jsxId).second
        val colorsEnvSlot = findEnvLoadBeforeProp(origCode, whiteId).second
        val rnEnvSlot = findSiblingEnvSlotForProp(doc, groupHeaderFn, touchableId, parentEnvLevel = 1)
        val vectorEnvSlot = findSiblingEnvSlotForProp(doc, groupHeaderFn, vectorId, parentEnvLevel = 1)

        // Locate anchors in ExistingGroupHeader:
        // 1. groupIdReg (from GetById ..., 'groupId')
        // 2. afterGroupPc + groupReg (from Call2 after 'useGroupById')
        // 3. afterAuthPc + authReg (from GetById ..., 'authUserId')
        // 4. afterMemberPc + memberReg (from StoreToEnvironment r0, 2, r11 after 'isGroupMember')
        // 5. memoCheckPc + headerBlockStartPc + headerCall3Pc + headerPropsReg
        var groupIdReg = -1
        var seenUseGroup = false
        var afterGroupPc = -1
        var groupReg = -1
        var afterAuthPc = -1
        var authReg = -1
        var seenIsMember = false
        var afterMemberPc = -1
        var memberReg = -1
        var headerBlockStartPc = -1
        var memoCheckPc = -1
        var headerCall3Pc = -1
        var headerPropsReg = -1
        var pos = 0
        while (pos < origCode.size) {
            val op = origCode[pos]
            val step = HbcOpcodes.stepInstruction(origCode, pos, origCode.size)
            val sid = HbcDecoder.extractStringId(origCode, pos, origCode.size)
            if (sid == groupIdStrId && groupIdReg < 0) {
                groupIdReg = origCode[pos + 1].toInt() and 0xff
            }
            if (sid == useGroupByIdStrId) seenUseGroup = true
            if (seenUseGroup && afterGroupPc < 0 && op == HbcOpcodes.OP_CALL2) {
                groupReg = origCode[pos + 1].toInt() and 0xff
                afterGroupPc = pos + step
            }
            if (sid == authUserIdStrId && afterAuthPc < 0) {
                authReg = origCode[pos + 1].toInt() and 0xff
                afterAuthPc = pos + step
            }
            if (sid == isGroupMemberStrId) seenIsMember = true
            if (seenIsMember && afterMemberPc < 0 && (op == OP_STORE_TO_ENVIRONMENT || op == OP_STORE_TO_ENVIRONMENT_L)) {
                memberReg = if (op == OP_STORE_TO_ENVIRONMENT) origCode[pos + 3].toInt() and 0xff else origCode[pos + 4].toInt() and 0xff
                afterMemberPc = pos + step
            }
            if (sid == headerStrId && headerBlockStartPc < 0) {
                var scan = 0
                var lastJmpEnd = -1
                while (scan < pos) {
                    val sStep = HbcOpcodes.stepInstruction(origCode, scan, origCode.size)
                    val jmp = HbcDecoder.decodeJump(origCode, scan, origCode.size)
                    val sOp = origCode[scan]
                    if (jmp != null && (sOp == HbcOpcodes.OP_JMP || sOp == OP_JMP_LONG)) {
                        lastJmpEnd = scan + sStep
                    }
                    scan += sStep
                }
                headerBlockStartPc = lastJmpEnd
            }
            if (headerBlockStartPc > 0 && headerCall3Pc < 0 && op == OP_CALL3) {
                headerCall3Pc = pos
                headerPropsReg = origCode[pos + 5].toInt() and 0xff
            }
            pos += step
        }
        run {
            var scan = 0
            while (scan < headerBlockStartPc) {
                val sStep = HbcOpcodes.stepInstruction(origCode, scan, origCode.size)
                val jmp = HbcDecoder.decodeJump(origCode, scan, origCode.size)
                val sOp = origCode[scan]
                if (jmp != null && (sOp == HbcOpcodes.OP_JMP || sOp == OP_JMP_LONG) &&
                    jmp.targetRelPc < headerBlockStartPc && jmp.targetRelPc > memoCheckPc
                ) {
                    memoCheckPc = jmp.targetRelPc
                }
                scan += sStep
            }
        }
        require(
            groupIdReg >= 0 && afterGroupPc > 0 && groupReg >= 0 && afterAuthPc > 0 && authReg >= 0 &&
                afterMemberPc > 0 && memberReg >= 0 && memoCheckPc > 0 &&
                headerBlockStartPc > memoCheckPc && headerCall3Pc > headerBlockStartPc && headerPropsReg >= 0,
        ) {
            "Could not locate ExistingGroupHeader anchors in fn#${groupHeaderFn.index}."
        }
        require(origCode[memoCheckPc] == HbcOpcodes.OP_LOAD_CONST_UINT8) {
            "Expected LoadConstUInt8 memo-slot initializer at +$memoCheckPc in fn#${groupHeaderFn.index}."
        }
        val memoBypassPc = memoCheckPc + HbcOpcodes.stepInstruction(origCode, memoCheckPc, origCode.size)

        // Dedicated high registers:
        // r21 = saved group, r22 = saved authUserId, r23 = saved isGroupMember, r24 = setAckedTs, r25..r32 = scratch.
        // frameSize = max(30, 33 + CALL3_OUTGOING_SLOTS = 42).
        val rGroup = 21
        val rAuth = 22
        val rMember = 23
        val rSetAck = 24
        val rM = 25
        val rA = 26
        val rB = 27
        val rC = 28
        val rD = 29
        val rE = 30
        val rF = 31
        val rG = 32

        // Chain insertions:
        // (1) Mov rGroup, groupReg after useGroupById
        val ins1 = HbcRelocator.insertAndAdjustJumpsWithMap(
            origCode, afterGroupPc, byteArrayOf(OP_MOV, rGroup.toByte(), groupReg.toByte()), "$label:grpHdrSaveGroup",
        )
        // (2) Mov rAuth, authReg after useAuthState
        val ins2 = HbcRelocator.insertAndAdjustJumpsWithMap(
            ins1.code, ins1.origToNewPc.getValue(afterAuthPc), byteArrayOf(OP_MOV, rAuth.toByte(), authReg.toByte()), "$label:grpHdrSaveAuth",
        )
        // (3) JmpLong stub right after StoreToEnvironment isGroupMember -> saves rMember AND calls React.useState(0) unconditionally!
        val hookStub = byteArrayOf(OP_JMP_LONG, 0, 0, 0, 0)
        val afterMember2 = ins2.origToNewPc.getValue(ins1.origToNewPc.getValue(afterMemberPc))
        val ins3 = HbcRelocator.insertAndAdjustJumpsWithMap(ins2.code, afterMember2, hookStub, "$label:grpHdrHook")
        // (4) JmpLong stub right after `LoadConstUInt8 r2, <slot>` at memoBypassPc
        val memo3 = ins3.origToNewPc.getValue(ins2.origToNewPc.getValue(ins1.origToNewPc.getValue(memoBypassPc)))
        val ins4 = HbcRelocator.insertAndAdjustJumpsWithMap(
            ins3.code, memo3, byteArrayOf(OP_JMP_LONG, 0, 0, 0, 0), "$label:grpHdrMemoBypass",
        )
        // (5) JmpLong stub right before Call3 jsx(Header, headerPropsReg)
        val call3_4 = ins4.origToNewPc.getValue(ins3.origToNewPc.getValue(ins2.origToNewPc.getValue(ins1.origToNewPc.getValue(headerCall3Pc))))
        val ins5 = HbcRelocator.insertAndAdjustJumpsWithMap(ins4.code, call3_4, byteArrayOf(OP_JMP_LONG, 0, 0, 0, 0), "$label:grpHdrRight")

        val body = ins5.code
        val hookStubPc = ins5.origToNewPc.getValue(ins4.origToNewPc.getValue(ins3.insertedAtPc))
        val hookResumePc = ins5.origToNewPc.getValue(ins4.origToNewPc.getValue(ins3.origToNewPc.getValue(afterMember2)))
        val memoStubPc = ins5.origToNewPc.getValue(ins4.insertedAtPc)
        val memoResumePc = ins5.origToNewPc.getValue(ins4.origToNewPc.getValue(memo3))
        val blockFinalPc = ins5.origToNewPc.getValue(
            ins4.origToNewPc.getValue(ins3.origToNewPc.getValue(ins2.origToNewPc.getValue(ins1.origToNewPc.getValue(headerBlockStartPc)))),
        )
        val callStubPc = ins5.insertedAtPc
        val callResumePc = ins5.origToNewPc.getValue(call3_4)

        val baseCache = maxOf(groupHeaderFn.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(body)) + 1
        val asm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = body.size + 520)
        asm.emitRaw(body)

        // Trampoline 1: save rMember + unconditional React.useState(0) -> rSetAck
        val tramp1Pc = asm.pc
        asm.mov(rMember, memberReg)
        asm.getEnvironment(rM, 0)
        asm.loadFromEnv(rA, rM, reactEnvSlot)
        asm.getById(rA, rA, useStateId)
        asm.loadConstOp(OP_LOAD_CONST_UNDEFINED, rB)
        asm.loadConstInt(rC, 0)
        asm.call2(rA, rA, rB, rC) // rA = [ackedTs, setAckedTs]
        asm.loadConstInt(rC, 1)
        asm.getByVal(rSetAck, rA, rC)
        val jmpHookBackOff = asm.pc
        asm.emitByte(OP_JMP_LONG)
        asm.emitI32Le(hookResumePc - jmpHookBackOff)

        // Trampoline 2 (memoCheckPc): if read_receipts && rMember -> jump to blockFinalPc
        val tramp2Pc = asm.pc
        val lblMemoCheckMember = asm.createLabel("grpHdrMemoMember")
        val lblMemoResume = asm.createLabel("grpHdrMemoResume")
        RNFBConfigGuardRewriter.emitCachedConfigCheck(
            asm = asm,
            doc = doc,
            stringIds = stringIds,
            r0 = rM,
            r1 = rA,
            r2 = rB,
            configKeyId = configKeyId,
            onTrue = lblMemoCheckMember,
            onFalse = lblMemoResume,
        )
        asm.bind(lblMemoCheckMember)
        asm.jmpFalse(rMember, lblMemoResume)
        val jmpBlockOff = asm.pc
        asm.emitByte(OP_JMP_LONG)
        asm.emitI32Le(blockFinalPc - jmpBlockOff)
        asm.bind(lblMemoResume)
        val jmpMemoBackOff = asm.pc
        asm.emitByte(OP_JMP_LONG)
        asm.emitI32Le(memoResumePc - jmpMemoBackOff)

        // Trampoline 3 (before Call3 jsx(Header, headerPropsReg)): compute Group unread state & attach headerRight
        val tramp3Pc = asm.pc
        val lblCheckMember3 = asm.createLabel("grpHdrCheckMem3")
        val lblSkipMapTs = asm.createLabel("grpHdrSkipMapTs")
        val lblCheckPreOpen = asm.createLabel("grpHdrCheckPreOpen")
        val lblRecordUnread = asm.createLabel("grpHdrRecUnread")
        val lblHaveUnreadMap = asm.createLabel("grpHdrHaveUnreadMap")
        val lblEvalUnread = asm.createLabel("grpHdrEvalUnread")
        val lblHaveServerAck = asm.createLabel("grpHdrHaveServerAck")
        val lblClearOwnUnread = asm.createLabel("grpHdrClearOwn")
        val lblBuildDesc = asm.createLabel("grpHdrBuildDesc")
        val lblResumeCall = asm.createLabel("grpHdrResumeCall")

        RNFBConfigGuardRewriter.emitCachedConfigCheck(
            asm = asm,
            doc = doc,
            stringIds = stringIds,
            r0 = rM,
            r1 = rA,
            r2 = rB,
            configKeyId = configKeyId,
            onTrue = lblCheckMember3,
            onFalse = lblResumeCall,
        )
        asm.bind(lblCheckMember3)
        asm.jmpFalse(rMember, lblResumeCall)

        // Default rB = unread (false), rC = latestTs (0)
        asm.loadConstOp(OP_LOAD_CONST_FALSE, rB)
        asm.loadConstInt(rC, 0)
        asm.jmpFalse(rGroup, lblBuildDesc)
        asm.getById(rD, rGroup, latestMessageId) // rD = group.latestMessage
        asm.jmpFalse(rD, lblBuildDesc)

        // Check if own message (latestMessage.userId === authUserId): if so, clear stale unread and keep unread = false
        asm.getById(rE, rD, userIdStrId)
        asm.jStrictEqual(rE, rAuth, lblClearOwnUnread)

        // rC = msgTs = latestMessage.createdAt || 0
        asm.getById(rC, rD, createdAtId)
        asm.jmpTrue(rC, lblSkipMapTs)
        asm.loadConstInt(rC, 0)
        asm.bind(lblSkipMapTs)

        // Ensure S = global.markAsRead
        emitGetOrCreateGlobalBucket(asm, rObj = rA, rTmp0 = rE, rTmp1 = rF, keyId = markAsReadId)

        // Merge cached t24 latest activity ts (includes reactions!): if S.group_id?.[groupId]?.timestamp > rC -> rC = that ts
        asm.loadConstString(rE, groupIdKeyId)
        asm.getByVal(rF, rA, rE)
        asm.jmpFalse(rF, lblCheckPreOpen)
        asm.getByVal(rF, rF, groupIdReg)
        asm.jmpFalse(rF, lblCheckPreOpen)
        asm.getById(rG, rF, timestampId)
        asm.jmpFalse(rG, lblCheckPreOpen)
        asm.jLessEqual(rG, rC, lblCheckPreOpen)
        asm.mov(rC, rG)

        // Capture pre-open unread state BEFORE t24 updates local SQLite lastReadAt:
        // if (group.lastReadAt == null || group.lastReadAt < rC) -> S.unread[groupId] = rC
        asm.bind(lblCheckPreOpen)
        asm.getById(rE, rGroup, lastReadAtId)
        asm.loadConstOp(OP_LOAD_CONST_NULL, rF)
        asm.jEqual(rE, rF, lblRecordUnread)
        asm.jGreaterEqual(rE, rC, lblEvalUnread)

        asm.bind(lblRecordUnread)
        asm.loadConstString(rE, unreadId)
        asm.getByVal(rF, rA, rE)
        asm.jmpTrue(rF, lblHaveUnreadMap)
        asm.newObject(rF)
        asm.putByVal(rA, rE, rF)
        asm.bind(lblHaveUnreadMap)
        asm.putByVal(rF, groupIdReg, rC)

        // Evaluate unread: serverAck = S.lastReadAt?.[groupId] || 0; skipped = S.unread?.[groupId] || 0
        // unread = (rC > 0 && serverAck < rC && skipped > serverAck)
        asm.bind(lblEvalUnread)
        asm.loadConstInt(rE, 0) // rE = serverAck
        asm.loadConstString(rF, lastReadAtId)
        asm.getByVal(rG, rA, rF)
        asm.jmpFalse(rG, lblHaveServerAck)
        asm.getByVal(rG, rG, groupIdReg)
        asm.jmpFalse(rG, lblHaveServerAck)
        asm.mov(rE, rG)
        asm.bind(lblHaveServerAck)

        asm.loadConstInt(rF, 0)
        asm.jLessEqual(rC, rF, lblBuildDesc)
        asm.jGreaterEqual(rE, rC, lblBuildDesc)
        asm.loadConstString(rF, unreadId)
        asm.getByVal(rG, rA, rF)
        asm.jmpFalse(rG, lblBuildDesc)
        asm.getByVal(rG, rG, groupIdReg)
        asm.jmpFalse(rG, lblBuildDesc)
        asm.jLessEqual(rG, rE, lblBuildDesc)
        asm.loadConstOp(OP_LOAD_CONST_TRUE, rB)
        asm.jmp(lblBuildDesc)

        asm.bind(lblClearOwnUnread)
        asm.getGlobalObject(rE)
        asm.loadConstString(rF, markAsReadId)
        asm.getByVal(rE, rE, rF)
        asm.jmpFalse(rE, lblBuildDesc)
        asm.loadConstString(rF, unreadId)
        asm.getByVal(rE, rE, rF)
        asm.jmpFalse(rE, lblBuildDesc)
        asm.loadConstInt(rF, 0)
        asm.putByVal(rE, groupIdReg, rF)

        asm.bind(lblBuildDesc)
        // Build descriptor in rE using fresh moduleEnv in rM
        asm.getEnvironment(rM, 0)
        asm.newObject(rE)
        asm.loadConstInt(rF, MODE_GROUP_READ)
        asm.putNewOwnById(rE, rF, typeId)
        asm.putNewOwnById(rE, groupIdReg, idKeyId)
        asm.putNewOwnById(rE, rB, activeId)
        asm.putNewOwnById(rE, rC, dataId)
        asm.putNewOwnById(rE, rSetAck, setId)
        asm.loadFromEnv(rF, rM, jsxEnvSlot)
        asm.getById(rF, rF, jsxId)
        asm.putNewOwnById(rE, rF, jsxId)
        asm.loadFromEnv(rF, rM, rnEnvSlot)
        asm.getById(rF, rF, touchableId)
        asm.putNewOwnById(rE, rF, touchableId)
        asm.loadFromEnv(rF, rM, vectorEnvSlot)
        asm.getById(rF, rF, vectorId)
        asm.putNewOwnById(rE, rF, vectorId)
        asm.loadFromEnv(rF, rM, colorsEnvSlot)
        asm.getById(rF, rF, defaultId)
        asm.getById(rF, rF, whiteId)
        asm.putNewOwnById(rE, rF, tintColorId)
        asm.createClosure(rF, rM, dispatcherFnIdx)
        asm.putNewOwnById(rE, rF, onPressId)

        // headerPropsReg.headerRight = CreateClosure(headerRightFnIdx).bind(null, descriptor)
        asm.createClosure(rC, rM, headerRightFnIdx)
        asm.getById(rD, rC, bindId)
        asm.loadConstOp(OP_LOAD_CONST_NULL, rF)
        asm.call3(rC, rD, rC, rF, rE)
        asm.putNewOwnById(headerPropsReg, rC, headerRightId)

        asm.bind(lblResumeCall)
        val jmpCallBackOff = asm.pc
        asm.emitByte(OP_JMP_LONG)
        asm.emitI32Le(callResumePc - jmpCallBackOff)

        val finalCode = asm.finish()
        HbcOpcodes.writeU32Le(finalCode, hookStubPc + 1, (tramp1Pc - hookStubPc).toLong() and 0xffffffffL)
        HbcOpcodes.writeU32Le(finalCode, memoStubPc + 1, (tramp2Pc - memoStubPc).toLong() and 0xffffffffL)
        HbcOpcodes.writeU32Le(finalCode, callStubPc + 1, (tramp3Pc - callStubPc).toLong() and 0xffffffffL)

        val newFrameSize = maxOf(groupHeaderFn.frameSize, 33 + CALL3_OUTGOING_SLOTS)
        return HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = groupHeaderFn,
            newCode = finalCode,
            newFrameSize = newFrameSize,
            newHighestReadCacheIndex = maxOf(groupHeaderFn.highestReadCacheIndex, asm.highestReadCacheIndex),
            siteLabel = "$label:existingGroupHeader",
            exceptionHandlerMap = ins5.origToNewPc,
        ).sites
    }

    // =========================================================================
    // MOMENT GHOST SITES (LOCKET VIEW)
    // =========================================================================

    private fun patchAndroidMarkMomentAsViewed(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        configKeyId: Int,
        label: String,
    ): List<AppliedSite> {
        val fn = RNFBConfigGuardRewriter.findUniqueTarget(
            doc = doc,
            stringIds = stringIds,
            functionName = "androidMarkMomentAsViewed",
            requiredStrings = emptyList(),
        )
        require(!fn.overflowed && (fn.flags and FLAG_HAS_DEBUG_INFO) == 0) {
            "androidMarkMomentAsViewed fn#${fn.index} uses unsupported header/debug flags."
        }
        val origCode = doc.copySlice(fn.codeOffset, fn.codeSize)
        val markMomentId = stringIds.getValue("markMomentAsViewed")

        val baseCache = maxOf(fn.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(origCode)) + 1
        val asm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = origCode.size + 160)
        val lblCheckGhost = asm.createLabel("momentCheckGhost")
        val lblReturnFalse = asm.createLabel("momentRetFalse")
        val lblStock = asm.createLabel("momentStock")

        // 1. One-shot manual bypass: M = global.markMomentAsViewed; if (M?.[configKey] === 1) { M[configKey] = 0; return true; }
        asm.getGlobalObject(0)
        asm.loadConstString(1, markMomentId)
        asm.getByVal(0, 0, 1)
        asm.jmpFalse(0, lblCheckGhost)
        asm.loadConstString(1, configKeyId)
        asm.getByVal(2, 0, 1)
        asm.loadConstInt(3, 1)
        asm.jStrictNotEqual(2, 3, lblCheckGhost)
        asm.loadConstInt(3, 0)
        asm.putByVal(0, 1, 3)
        asm.loadConstOp(OP_LOAD_CONST_TRUE, 0)
        asm.ret(0)

        // 2. When Ghost mode is active, return false so auto-viewed dispatches are suppressed.
        asm.bind(lblCheckGhost)
        RNFBConfigGuardRewriter.emitCachedConfigCheck(
            asm = asm,
            doc = doc,
            stringIds = stringIds,
            r0 = 0,
            r1 = 1,
            r2 = 2,
            configKeyId = configKeyId,
            onTrue = lblReturnFalse,
            onFalse = lblStock,
        )

        asm.bind(lblReturnFalse)
        asm.loadConstOp(OP_LOAD_CONST_FALSE, 0)
        asm.ret(0)

        asm.bind(lblStock)
        val prefixLen = asm.pc
        asm.emitRaw(origCode)

        val newFrameSize = maxOf(fn.frameSize, 4 + CALL2_OUTGOING_SLOTS)
        return HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = fn,
            newCode = asm.finish(),
            newFrameSize = newFrameSize,
            newHighestReadCacheIndex = maxOf(fn.highestReadCacheIndex, asm.highestReadCacheIndex),
            siteLabel = "$label:androidMarkMomentAsViewed",
            exceptionHandlerDelta = prefixLen,
        ).sites
    }

    /**
     * Instruments `HistoryProvider` (`fn#38679`) right after `viewedMomentUids` is stored into `env`
     * to publish `historyDispatchV2` and `viewedMomentUids` into `global.markMomentAsViewed`.
     */
    private fun patchHistoryProviderViewedSync(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        label: String,
    ): List<AppliedSite> {
        val providerFn = RNFBConfigGuardRewriter.findUniqueTarget(
            doc = doc,
            stringIds = stringIds,
            functionName = "HistoryProvider",
            requiredStrings = listOf("viewedMomentUids", "historyDispatchV2"),
        )
        require(!providerFn.overflowed && (providerFn.flags and FLAG_HAS_DEBUG_INFO) == 0) {
            "HistoryProvider fn#${providerFn.index} uses unsupported header/debug flags."
        }
        val origCode = doc.copySlice(providerFn.codeOffset, providerFn.codeSize)

        val viewedUidsId = stringIds.getValue("viewedMomentUids")
        val dispatchStrId = stringIds.getValue("historyDispatchV2")
        val markMomentId = stringIds.getValue("markMomentAsViewed")
        val addViewedId = stringIds.getValue("addViewedMoment")

        // Find `GetById viewedReg, stateReg, 'viewedMomentUids'` and the register put into `'historyDispatchV2'`.
        var viewedReg = -1
        var afterViewedPc = -1
        var dispatchReg = -1
        var pos = 0
        while (pos < origCode.size) {
            val step = HbcOpcodes.stepInstruction(origCode, pos, origCode.size)
            val sid = HbcDecoder.extractStringId(origCode, pos, origCode.size)
            if (sid == viewedUidsId && afterViewedPc < 0) {
                viewedReg = origCode[pos + 1].toInt() and 0xff
                afterViewedPc = pos + step
            }
            if (sid == dispatchStrId && dispatchReg < 0) {
                // `PutNewOwnById objReg, valReg, 'historyDispatchV2'`
                dispatchReg = origCode[pos + 2].toInt() and 0xff
            }
            pos += step
        }
        require(viewedReg >= 0 && afterViewedPc > 0 && dispatchReg >= 0) {
            "Could not locate viewedMomentUids/historyDispatchV2 registers in HistoryProvider fn#${providerFn.index}."
        }

        val scratch = MomentSaveShareRewriter.findDeadLowRegisters(
            code = origCode,
            atPc = afterViewedPc,
            frameSize = providerFn.frameSize,
            exclude = setOf(viewedReg, dispatchReg),
            count = 3,
            exceptionHandlers = HbcRelocator.readExceptionHandlers(doc, providerFn),
        )
        val (s0, s1, s2) = scratch

        val stub = byteArrayOf(OP_JMP_LONG, 0, 0, 0, 0)
        val inserted = HbcRelocator.insertAndAdjustJumpsWithMap(origCode, afterViewedPc, stub, "$label:historyProviderSync")
        val body = inserted.code
        val stubOff = inserted.insertedAtPc
        val resumePc = inserted.origToNewPc.getValue(afterViewedPc)

        val baseCache = maxOf(providerFn.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(body)) + 1
        val asm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = body.size + 80)
        asm.emitRaw(body)

        val trampPc = asm.pc
        emitGetOrCreateGlobalBucket(asm, rObj = s0, rTmp0 = s1, rTmp1 = s2, keyId = markMomentId)
        asm.loadConstString(s1, addViewedId)
        asm.putByVal(s0, s1, dispatchReg)
        asm.loadConstString(s1, viewedUidsId)
        asm.putByVal(s0, s1, viewedReg)
        val jmpBackOff = asm.pc
        asm.emitByte(OP_JMP_LONG)
        asm.emitI32Le(resumePc - jmpBackOff)

        val finalCode = asm.finish()
        HbcOpcodes.writeU32Le(finalCode, stubOff + 1, (trampPc - stubOff).toLong() and 0xffffffffL)

        return HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = providerFn,
            newCode = finalCode,
            newFrameSize = providerFn.frameSize,
            newHighestReadCacheIndex = maxOf(providerFn.highestReadCacheIndex, asm.highestReadCacheIndex),
            siteLabel = "$label:historyProviderViewedSync",
            exceptionHandlerMap = inserted.origToNewPc,
        ).sites
    }

    /**
     * Instruments `HistoryCell`'s `metadata` memo closure (`fn#51730`) to attach `momentUid`
     * (`item.canonical_uid`) and ensure `itsMe` is present on both 1-on-1 and Group moment metadata objects.
     */
    private fun patchHistoryCellMetadataProps(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        label: String,
    ): List<AppliedSite> {
        val metaFn = RNFBConfigGuardRewriter.findUniqueTarget(
            doc = doc,
            stringIds = stringIds,
            functionName = "",
            requiredStrings = listOf(
                "showGoldBadge",
                "showCelebrityBadge",
                "senderFirstName",
                "senderUserId",
                "itsMe",
                "captionOverlay",
            ),
        )
        require(!metaFn.overflowed && (metaFn.flags and FLAG_HAS_DEBUG_INFO) == 0) {
            "HistoryCell metadata builder fn#${metaFn.index} uses unsupported header/debug flags."
        }
        val origCode = doc.copySlice(metaFn.codeOffset, metaFn.codeSize)

        val groupIdStrId = stringIds.getValue("group_id")
        val itsMeStrId = stringIds.getValue("itsMe")
        val canonicalUidId = stringIds.getValue("canonical_uid")
        val momentUidId = stringIds.getValue("momentUid")

        // Dynamically derive item env slot (loaded before 'group_id') and itsMe env slot (loaded before PutNewOwnById 'itsMe').
        val itemEnvSlot = findEnvLoadBeforeProp(origCode, groupIdStrId).second
        val itsMeEnvSlot = findEnvLoadBeforeProp(origCode, itsMeStrId).second

        // Find all `Ret r0` sites (both regular and group moment exits).
        val retPositions = ArrayList<Int>(2)
        var retReg = -1
        var pos = 0
        while (pos < origCode.size) {
            val op = origCode[pos]
            val step = HbcOpcodes.stepInstruction(origCode, pos, origCode.size)
            if (op == OP_RET) {
                retPositions.add(pos)
                retReg = origCode[pos + 1].toInt() and 0xff
            }
            pos += step
        }
        require(retPositions.size >= 2 && retReg >= 0) {
            "Expected >= 2 Ret instructions in HistoryCell metadata builder fn#${metaFn.index}, found ${retPositions.size}."
        }

        // Replace each `Ret` with a 5-byte `JmpLong` to our shared epilogue tail.
        var curCode = origCode
        val stubPcs = ArrayList<Int>(retPositions.size)
        val trackedOrigPcs = retPositions.toMutableList()
        for (i in retPositions.indices) {
            val targetOff = trackedOrigPcs[i]
            // Replace the 2-byte `Ret r0` by inserting 5-byte `JmpLong` BEFORE it (Ret becomes dead 2 bytes after JmpLong).
            val ins = HbcRelocator.insertAndAdjustJumpsWithMap(
                curCode, targetOff, byteArrayOf(OP_JMP_LONG, 0, 0, 0, 0), "$label:metaPropsRet$i",
                redirectTargetsAtInsertOff = true,
            )
            curCode = ins.code
            for (j in 0 until stubPcs.size) {
                stubPcs[j] = ins.origToNewPc.getValue(stubPcs[j])
            }
            stubPcs.add(ins.insertedAtPc)
            for (j in i + 1 until trackedOrigPcs.size) {
                trackedOrigPcs[j] = ins.origToNewPc.getValue(trackedOrigPcs[j])
            }
        }

        // Dedicated scratch registers r4..r6 (orig frameSize = 4, stackTop = 0).
        val baseCache = maxOf(metaFn.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(curCode)) + 1
        val asm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = curCode.size + 96)
        asm.emitRaw(curCode)

        val epiloguePc = asm.pc
        val lblSkipUid = asm.createLabel("metaSkipUid")
        val lblHaveItsMe = asm.createLabel("metaHaveItsMe")
        asm.getEnvironment(4, 0)
        // r5 = item = env[0][itemEnvSlot]; if (item) r0.momentUid = item.canonical_uid
        asm.loadFromEnv(5, 4, itemEnvSlot)
        asm.jmpFalse(5, lblSkipUid)
        asm.getById(6, 5, canonicalUidId)
        asm.loadConstString(5, momentUidId)
        asm.putByVal(retReg, 5, 6)
        asm.bind(lblSkipUid)

        // Ensure `itsMe` is populated on Group moment metadata as well: if (r0.itsMe === undefined) r0.itsMe = env[0][itsMeEnvSlot]
        asm.getById(5, retReg, itsMeStrId)
        asm.loadConstOp(OP_LOAD_CONST_UNDEFINED, 6)
        asm.jStrictNotEqual(5, 6, lblHaveItsMe)
        asm.loadFromEnv(5, 4, itsMeEnvSlot)
        asm.loadConstString(6, itsMeStrId)
        asm.putByVal(retReg, 6, 5)
        asm.bind(lblHaveItsMe)
        asm.ret(retReg)

        val finalCode = asm.finish()
        for (stubPc in stubPcs) {
            HbcOpcodes.writeU32Le(finalCode, stubPc + 1, (epiloguePc - stubPc).toLong() and 0xffffffffL)
        }

        val sites = ArrayList<AppliedSite>(2)
        sites.addAll(
            HbcRelocator.relocateSmallFunction(
                doc = doc,
                orig = metaFn,
                newCode = finalCode,
                newFrameSize = maxOf(metaFn.frameSize, 7),
                newHighestReadCacheIndex = maxOf(metaFn.highestReadCacheIndex, asm.highestReadCacheIndex),
                siteLabel = "$label:historyCellMetadataProps",
            ).sites,
        )
        sites.addAll(patchHistoryCellMetadataDeps(doc, stringIds, metaFn.index, label))
        return sites
    }

    /**
     * Expands `HistoryCell`'s (`fn#51707`) 12-item `metadataProps` `useMemo` dependency array
     * from `12 -> 13` and appends `canonical_uid` (loaded dynamically from the `StoreToEnvironment`
     * slot of `item.canonical_uid`) into `deps[12]` so recycled `FlashList` cells never reuse a
     * stale `momentUid` from another friend's moment.
     *
     * Preserves `orig.frameSize` (`59`, required because `HistoryCell` contains `CallBuiltin`) by
     * reusing a provably dead low register at `CreateClosure(metaFnIdx)`, and composes cleanly in
     * both `FWD` and `REV` orders with `Wave5Stage2Rewriter.patchHistoryCellVideoFocus`.
     */
    private fun patchHistoryCellMetadataDeps(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        metaFnIdx: Int,
        label: String,
    ): List<AppliedSite> {
        val emptyId = stringIds.getValue("")
        val canonicalUidId = stringIds.getValue("canonical_uid")

        val candidates = ArrayList<FunctionMeta>(1)
        for (fn in doc.functionsNamed(emptyId)) {
            val code = doc.copySlice(fn.codeOffset, fn.codeSize)
            var p = 0
            while (p < code.size) {
                val cl = HbcDecoder.decodeCreateClosure(code, p, code.size, generatorsOnly = false)
                if (cl != null && cl.funcIdx == metaFnIdx) {
                    candidates.add(fn)
                    break
                }
                p += HbcOpcodes.stepInstruction(code, p, code.size)
            }
        }
        require(candidates.size == 1) {
            "Expected 1 HistoryCell function creating metadata closure fn#$metaFnIdx, found ${candidates.size}."
        }
        val orig = candidates.single()
        require(!orig.overflowed && (orig.flags and FLAG_HAS_DEBUG_INFO) == 0) {
            "HistoryCell fn#${orig.index} uses unsupported header/debug flags."
        }
        val origCode = doc.copySlice(orig.codeOffset, orig.codeSize)

        val insnPcs = ArrayList<Int>(origCode.size / 4 + 1)
        var pos = 0
        while (pos < origCode.size) {
            insnPcs.add(pos)
            pos += HbcOpcodes.stepInstruction(origCode, pos, origCode.size)
        }

        // 1. Dynamically locate `GetById dst, ..., 'canonical_uid'` followed by `StoreToEnvironment envReg, slot, dst`.
        var canonEnvReg = -1
        var canonEnvSlot = -1
        for (i in 0 until insnPcs.size - 1) {
            val g = HbcDecoder.decodeGetById(origCode, insnPcs[i], origCode.size) ?: continue
            if (g.stringId != canonicalUidId) continue
            val nextPc = insnPcs[i + 1]
            val nextOp = origCode[nextPc]
            val (envReg, slot, valReg) = when (nextOp) {
                OP_STORE_TO_ENVIRONMENT -> Triple(
                    origCode[nextPc + 1].toInt() and 0xff,
                    origCode[nextPc + 2].toInt() and 0xff,
                    origCode[nextPc + 3].toInt() and 0xff,
                )
                OP_STORE_TO_ENVIRONMENT_L -> Triple(
                    origCode[nextPc + 1].toInt() and 0xff,
                    HbcOpcodes.readU16Le(origCode, nextPc + 2),
                    origCode[nextPc + 4].toInt() and 0xff,
                )
                else -> continue
            }
            if (valReg == g.dstReg) {
                require(canonEnvSlot < 0) {
                    "Ambiguous canonical_uid StoreToEnvironment in HistoryCell fn#${orig.index}."
                }
                canonEnvReg = envReg
                canonEnvSlot = slot
            }
        }
        require(canonEnvReg >= 0 && canonEnvSlot >= 0) {
            "Could not locate canonical_uid StoreToEnvironment slot in HistoryCell fn#${orig.index}."
        }

        // 2. Locate `CreateClosure closureReg, envReg, metaFnIdx` followed by `Call3 ..., closureReg, depsReg`.
        var createIdx = -1
        var closureReg = -1
        var depsReg = -1
        for (i in 0 until insnPcs.size - 1) {
            val pc = insnPcs[i]
            val cl = HbcDecoder.decodeCreateClosure(origCode, pc, origCode.size, generatorsOnly = false) ?: continue
            if (cl.funcIdx != metaFnIdx) continue
            require(createIdx < 0) {
                "Ambiguous CreateClosure fn#$metaFnIdx in HistoryCell fn#${orig.index}."
            }
            val envReg = origCode[pc + 2].toInt() and 0xff
            require(envReg == canonEnvReg) {
                "HistoryCell fn#${orig.index} metadata closure envReg=r$envReg mismatches canonical_uid envReg=r$canonEnvReg."
            }
            val callPc = insnPcs[i + 1]
            require(origCode[callPc] == OP_CALL3) {
                "Expected Call3 useMemo immediately after CreateClosure fn#$metaFnIdx at +$callPc in HistoryCell fn#${orig.index}."
            }
            val arg0 = origCode[callPc + 4].toInt() and 0xff
            val arg1 = origCode[callPc + 5].toInt() and 0xff
            require(arg0 == cl.dstReg) {
                "Expected useMemo arg0=r$arg0 to equal closureReg=r${cl.dstReg} in HistoryCell fn#${orig.index}."
            }
            createIdx = i
            closureReg = cl.dstReg
            depsReg = arg1
        }
        require(createIdx > 0 && closureReg >= 0 && depsReg >= 0) {
            "Could not locate useMemo CreateClosure fn#$metaFnIdx in HistoryCell fn#${orig.index}."
        }
        val createClosurePc = insnPcs[createIdx]

        // 3. Walk backward to the matching `NewArray depsReg, depCount` and verify the trailing `PutOwnByIndex`.
        var newArrayPc = -1
        var depCount = -1
        for (k in (createIdx - 1) downTo maxOf(0, createIdx - 48)) {
            val pc = insnPcs[k]
            if (origCode[pc] == OP_NEW_ARRAY && (origCode[pc + 1].toInt() and 0xff) == depsReg) {
                newArrayPc = pc
                depCount = HbcOpcodes.readU16Le(origCode, pc + 2)
                break
            }
        }
        require(newArrayPc >= 0 && depCount in 1..254) {
            "Could not locate metadataProps useMemo NewArray r$depsReg in HistoryCell fn#${orig.index} (depCount=$depCount)."
        }
        val lastPutPc = insnPcs[createIdx - 1]
        require(
            origCode[lastPutPc] == OP_DEFINE_OWN_BY_INDEX &&
                (origCode[lastPutPc + 1].toInt() and 0xff) == depsReg &&
                (origCode[lastPutPc + 3].toInt() and 0xff) == depCount - 1,
        ) {
            "Expected PutOwnByIndex r$depsReg, ..., ${depCount - 1} right before CreateClosure at +$createClosurePc " +
                "in HistoryCell fn#${orig.index}."
        }

        // 4. Pick 1 dead low register at createClosurePc so orig.frameSize (59, CallBuiltin-sensitive) is preserved.
        val tmpReg = MomentSaveShareRewriter.findDeadLowRegisters(
            code = origCode,
            atPc = createClosurePc,
            frameSize = orig.frameSize,
            exclude = setOf(depsReg, canonEnvReg),
            count = 1,
            exceptionHandlers = HbcRelocator.readExceptionHandlers(doc, orig),
        ).single()

        val inlineAsm = HbcAssembler(doc, initialReadCacheIndex = 0, initialCapacity = 16)
        inlineAsm.loadFromEnv(tmpReg, canonEnvReg, canonEnvSlot)
        inlineAsm.putOwnByIndex(depsReg, tmpReg, depCount)
        val inlineBytes = inlineAsm.finish()

        val patchedOrig = origCode.copyOf()
        HbcOpcodes.writeU16Le(patchedOrig, newArrayPc + 2, depCount + 1)

        val inserted = HbcRelocator.insertAndAdjustJumpsWithMap(
            origCode = patchedOrig,
            insertOff = createClosurePc,
            insertedBlock = inlineBytes,
            label = "$label:historyCellMetadataDeps",
            redirectTargetsAtInsertOff = true,
        )

        return HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = orig,
            newCode = inserted.code,
            newFrameSize = orig.frameSize,
            newHighestReadCacheIndex = orig.highestReadCacheIndex,
            siteLabel = "$label:historyCellMetadataDeps",
            exceptionHandlerMap = inserted.origToNewPc,
        ).sites
    }

    /**
     * Clean zero-CallBuiltin body replacement for `HistoryCellMetadata` (`fn#44172`).
     * Renders `RegularHistoryCellMetadata` or `GroupHistoryCellMetadata` identically to stock, and when
     * Ghost mode is active on a friend's moment (`!props.itsMe && props.momentUid`), wraps `[inner, eyeButton]`
     * in a centered horizontal `<View>` with `React.useState(null)` (`localViewedUid`) for instant `<16ms` flip
     * and FlatList recycling safety.
     */
    private fun patchHistoryCellMetadataView(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        dispatcherFnIdx: Int,
        configKeyId: Int,
        label: String,
    ): List<AppliedSite> {
        val metaCompFn = RNFBConfigGuardRewriter.findUniqueTarget(
            doc = doc,
            stringIds = stringIds,
            functionName = "HistoryCellMetadata",
            requiredStrings = listOf("groupId", "senderFirstName", "senderUserId", "groupName"),
        )
        require(!metaCompFn.overflowed && (metaCompFn.flags and FLAG_HAS_DEBUG_INFO) == 0) {
            "HistoryCellMetadata fn#${metaCompFn.index} uses unsupported header/debug flags."
        }
        val origCode = doc.copySlice(metaCompFn.codeOffset, metaCompFn.codeSize)

        val groupIdStrId = stringIds.getValue("groupId")
        val firstNameId = stringIds.getValue("firstName")
        val groupNameId = stringIds.getValue("groupName")
        val senderFirstNameId = stringIds.getValue("senderFirstName")
        val senderUserIdId = stringIds.getValue("senderUserId")
        val createdAtId = stringIds.getValue("createdAt")
        val itsMeId = stringIds.getValue("itsMe")
        val momentUidId = stringIds.getValue("momentUid")
        val useStateId = stringIds.getValue("useState")
        val jsxId = stringIds.getValue("jsx")
        val jsxsId = stringIds.getValue("jsxs")
        val viewId = stringIds.getValue("View")
        val touchableId = stringIds.getValue("TouchableOpacity")
        val vectorId = stringIds.getValue("LocketVectorDrawable")
        val defaultId = stringIds.getValue("default")
        val whiteId = stringIds.getValue("WHITE")
        val white40Id = stringIds.getValue("WHITE40")
        val markMomentId = stringIds.getValue("markMomentAsViewed")
        val viewedUidsId = stringIds.getValue("viewedMomentUids")
        val includesId = stringIds.getValue("includes")
        val icEyeId = stringIds.getValue("ic_eye")
        val icEyeSlashId = stringIds.getValue("ic_eye_slash")
        val resourceNameId = stringIds.getValue("resourceName")
        val styleId = stringIds.getValue("style")
        val widthId = stringIds.getValue("width")
        val heightId = stringIds.getValue("height")
        val tintColorId = stringIds.getValue("tintColor")
        val marginLeftId = stringIds.getValue("marginLeft")
        val paddingId = stringIds.getValue("padding")
        val opacityId = stringIds.getValue("opacity")
        val activeOpacityId = stringIds.getValue("activeOpacity")
        val disabledId = stringIds.getValue("disabled")
        val hitSlopId = stringIds.getValue("hitSlop")
        val topId = stringIds.getValue("top")
        val bottomId = stringIds.getValue("bottom")
        val leftId = stringIds.getValue("left")
        val rightId = stringIds.getValue("right")
        val onPressId = stringIds.getValue("onPress")
        val bindId = stringIds.getValue("bind")
        val idKeyId = stringIds.getValue("id")
        val setKeyId = stringIds.getValue("set")
        val objectId = stringIds.getValue("Object")
        val keysId = stringIds.getValue("keys")
        val lengthId = stringIds.getValue("length")
        val childrenId = stringIds.getValue("children")
        val flexDirectionId = stringIds.getValue("flexDirection")
        val rowId = stringIds.getValue("row")
        val alignItemsId = stringIds.getValue("alignItems")
        val centerId = stringIds.getValue("center")
        val justifyContentId = stringIds.getValue("justifyContent")

        // Dynamically derive module env slots from HistoryCellMetadata & its sibling components in module fn#44160!
        val jsxEnvSlot = findEnvLoadBeforeProp(origCode, jsxId).second
        val (regularCompSlot, groupCompSlot) = findHistoryMetadataComponentSlots(origCode, jsxId)
        val reactEnvSlot = findSiblingEnvSlotForProp(doc, metaCompFn, useStateId, parentEnvLevel = 0)
        val rnEnvSlot = findSiblingEnvSlotForProp(doc, metaCompFn, viewId, parentEnvLevel = 0)
        val vectorEnvSlot = findSiblingEnvSlotForProp(doc, metaCompFn, vectorId, parentEnvLevel = 0)
        val colorsEnvSlot = findSiblingEnvSlotForProp(doc, metaCompFn, whiteId, parentEnvLevel = 0)

        // Registers:
        // r0 = props, r1 = moduleEnv, r2 = undefined, r3 = localViewedUid, r4 = setLocalViewedUid,
        // r5 = innerElement, r6 = momentUid, r7 = isViewed, r8..r14 = scratch.
        // frameSize = 15 + CALL4_OUTGOING_SLOTS (10) = 25. Zero CallBuiltin!
        val asm = HbcAssembler(doc, initialReadCacheIndex = 0, initialCapacity = 540)
        val lblGroupBranch = asm.createLabel("hcmGroup")
        val lblHaveInner = asm.createLabel("hcmHaveInner")
        val lblCheckEligibility = asm.createLabel("hcmCheckElig")
        val lblCheckGlobalViewed = asm.createLabel("hcmCheckGlobal")
        val lblMaybeRegisterSetter = asm.createLabel("hcmMaybeRegSet")
        val lblCheckSetCap = asm.createLabel("hcmCheckSetCap")
        val lblInsertSetter = asm.createLabel("hcmInsertSet")
        val lblHaveViewedFlag = asm.createLabel("hcmHaveViewed")
        val lblViewedGlyph = asm.createLabel("hcmViewedGlyph")
        val lblHaveGlyph = asm.createLabel("hcmHaveGlyph")
        val lblViewedBtn = asm.createLabel("hcmViewedBtn")
        val lblRenderRow = asm.createLabel("hcmRenderRow")
        val lblReturnInner = asm.createLabel("hcmRetInner")

        asm.loadParam(0, 1) // r0 = props
        asm.getEnvironment(1, 0) // r1 = moduleEnv
        asm.loadConstOp(OP_LOAD_CONST_UNDEFINED, 2) // r2 = undefined

        // 1. Unconditional React.useState(null) -> r3 = localViewedUid, r4 = setLocalViewedUid
        asm.loadFromEnv(8, 1, reactEnvSlot)
        asm.getById(8, 8, useStateId)
        asm.loadConstOp(OP_LOAD_CONST_NULL, 9)
        asm.call2(8, 8, 2, 9)
        asm.loadConstInt(9, 0)
        asm.getByVal(3, 8, 9)
        asm.loadConstInt(9, 1)
        asm.getByVal(4, 8, 9)

        // 2. Render stock inner element: GroupHistoryCellMetadata if props.groupId, else RegularHistoryCellMetadata
        asm.getById(8, 0, groupIdStrId)
        asm.jmpTrue(8, lblGroupBranch)

        // Regular 1-on-1 moment: jsx(RegularHistoryCellMetadata, props)
        asm.loadFromEnv(9, 1, jsxEnvSlot)
        asm.getById(9, 9, jsxId)
        asm.loadFromEnv(10, 1, regularCompSlot)
        asm.call3(5, 9, 2, 10, 0)
        asm.jmp(lblHaveInner)

        // Group moment: jsx(GroupHistoryCellMetadata, { groupId, groupName: firstName, senderFirstName, senderUserId, createdAt })
        asm.bind(lblGroupBranch)
        asm.newObject(11)
        asm.putNewOwnById(11, 8, groupIdStrId)
        asm.getById(12, 0, firstNameId)
        asm.putNewOwnById(11, 12, groupNameId)
        asm.getById(12, 0, senderFirstNameId)
        asm.putNewOwnById(11, 12, senderFirstNameId)
        asm.getById(12, 0, senderUserIdId)
        asm.putNewOwnById(11, 12, senderUserIdId)
        asm.getById(12, 0, createdAtId)
        asm.putNewOwnById(11, 12, createdAtId)
        asm.loadFromEnv(9, 1, jsxEnvSlot)
        asm.getById(9, 9, jsxId)
        asm.loadFromEnv(10, 1, groupCompSlot)
        asm.call3(5, 9, 2, 10, 11)

        // 3. Gate on Ghost mode config active
        asm.bind(lblHaveInner)
        RNFBConfigGuardRewriter.emitCachedConfigCheck(
            asm = asm,
            doc = doc,
            stringIds = stringIds,
            r0 = 8,
            r1 = 9,
            r2 = 10,
            configKeyId = configKeyId,
            onTrue = lblCheckEligibility,
            onFalse = lblReturnInner,
        )

        // 4. Only show on friend moments with a real server canonical_uid (`!props.itsMe && props.momentUid`)
        asm.bind(lblCheckEligibility)
        asm.getById(8, 0, itsMeId)
        asm.jmpTrue(8, lblReturnInner)
        asm.getById(6, 0, momentUidId)
        asm.jmpFalse(6, lblReturnInner)

        // 5. Compute isViewed (r7) BEFORE registering M.set[momentUid]:
        //    localViewedUid === momentUid || global.markMomentAsViewed?.viewedMomentUids?.includes(momentUid)
        asm.loadConstOp(OP_LOAD_CONST_TRUE, 7)
        asm.jStrictEqual(3, 6, lblHaveViewedFlag)
        asm.bind(lblCheckGlobalViewed)
        asm.loadConstOp(OP_LOAD_CONST_FALSE, 7)
        asm.getGlobalObject(8)
        asm.loadConstString(9, markMomentId)
        asm.getByVal(8, 8, 9)
        asm.jmpFalse(8, lblMaybeRegisterSetter)
        asm.loadConstString(9, viewedUidsId)
        asm.getByVal(8, 8, 9)
        asm.jmpFalse(8, lblMaybeRegisterSetter)
        asm.getById(9, 8, includesId)
        asm.jmpFalse(9, lblMaybeRegisterSetter)
        asm.call2(7, 9, 8, 6)

        // 5b. Register setLocalViewedUid onto global.markMomentAsViewed.set[momentUid] ONLY when
        //     !itsMe && momentUid && !isViewed, and reset M.set = {} if Object.keys(M.set).length > 64
        //     so unmounted FlashList cells never retain React Fibers unboundedly.
        asm.bind(lblMaybeRegisterSetter)
        asm.jmpTrue(7, lblHaveViewedFlag)
        emitGetOrCreateGlobalBucket(asm, rObj = 8, rTmp0 = 9, rTmp1 = 10, keyId = markMomentId)
        asm.loadConstString(9, setKeyId)
        asm.getByVal(10, 8, 9)
        asm.jmpTrue(10, lblCheckSetCap)
        asm.newObject(10)
        asm.putByVal(8, 9, 10)
        asm.jmp(lblInsertSetter)

        asm.bind(lblCheckSetCap)
        asm.getGlobalObject(11)
        asm.getById(11, 11, objectId)
        asm.jmpFalse(11, lblInsertSetter)
        asm.getById(12, 11, keysId)
        asm.jmpFalse(12, lblInsertSetter)
        asm.call2(11, 12, 11, 10)
        asm.jmpFalse(11, lblInsertSetter)
        asm.getById(11, 11, lengthId)
        asm.loadConstInt(12, MAX_MOMENT_SETTER_ENTRIES)
        asm.jLessEqual(11, 12, lblInsertSetter)
        asm.newObject(10)
        asm.putByVal(8, 9, 10)

        asm.bind(lblInsertSetter)
        asm.putByVal(10, 6, 4)

        // 6. Build <LocketVectorDrawable resourceName={isViewed ? "ic_eye" : "ic_eye_slash"} style={{ width: 18, height: 18, tintColor }} />
        asm.bind(lblHaveViewedFlag)
        asm.loadFromEnv(8, 1, colorsEnvSlot)
        asm.getById(8, 8, defaultId)
        asm.jmpTrue(7, lblViewedGlyph)
        asm.loadConstString(9, icEyeSlashId)
        asm.getById(10, 8, whiteId)
        asm.jmp(lblHaveGlyph)

        asm.bind(lblViewedGlyph)
        asm.loadConstString(9, icEyeId)
        asm.getById(10, 8, white40Id)

        asm.bind(lblHaveGlyph)
        asm.newObject(11)
        asm.loadConstInt(12, 18)
        asm.putNewOwnById(11, 12, widthId)
        asm.putNewOwnById(11, 12, heightId)
        asm.putNewOwnById(11, 10, tintColorId)

        asm.newObject(12)
        asm.putNewOwnById(12, 9, resourceNameId)
        asm.putNewOwnById(12, 11, styleId)

        asm.loadFromEnv(8, 1, jsxEnvSlot)
        asm.getById(8, 8, jsxId) // r8 = jsx
        asm.loadFromEnv(13, 1, vectorEnvSlot)
        asm.getById(13, 13, vectorId)
        asm.call3(9, 8, 2, 13, 12) // r9 = iconEl

        // 7. Build <TouchableOpacity ...>{iconEl}</TouchableOpacity>
        asm.newObject(10) // r10 = touchable props
        asm.newObject(11) // r11 = touchable style
        asm.loadConstInt(12, 8)
        asm.putNewOwnById(11, 12, marginLeftId)
        asm.loadConstInt(12, 4)
        asm.putNewOwnById(11, 12, paddingId)

        asm.jmpTrue(7, lblViewedBtn)

        // Unviewed (tappable)
        asm.loadConstDouble(12, 0.95)
        asm.putNewOwnById(11, 12, opacityId)
        asm.putNewOwnById(10, 11, styleId)
        asm.loadConstDouble(12, 0.6)
        asm.putNewOwnById(10, 12, activeOpacityId)
        emitHitSlopObject(asm, dst = 12, valReg = 13, px = 10, topId = topId, bottomId = bottomId, leftId = leftId, rightId = rightId)
        asm.putNewOwnById(10, 12, hitSlopId)

        // payload = { id: momentUid, set: setLocalViewedUid }
        asm.newObject(12)
        asm.putNewOwnById(12, 6, idKeyId)
        asm.putNewOwnById(12, 4, setKeyId)
        asm.createClosure(13, 1, dispatcherFnIdx)
        asm.getById(14, 13, bindId)
        asm.loadConstOp(OP_LOAD_CONST_NULL, 11)
        asm.loadConstInt(7, MODE_MOMENT_VIEWED)
        asm.call4(11, 14, 13, 11, 7, 12) // r11 = dispatcher.bind(null, 3, payload)
        asm.putNewOwnById(10, 11, onPressId)
        asm.jmp(lblRenderRow)

        // Viewed (dimmed, disabled)
        asm.bind(lblViewedBtn)
        asm.loadConstDouble(12, 0.5)
        asm.putNewOwnById(11, 12, opacityId)
        asm.putNewOwnById(10, 11, styleId)
        asm.loadConstOp(OP_LOAD_CONST_TRUE, 12)
        asm.putNewOwnById(10, 12, disabledId)

        asm.bind(lblRenderRow)
        asm.putNewOwnById(10, 9, childrenId)
        asm.loadFromEnv(11, 1, rnEnvSlot)
        asm.getById(12, 11, touchableId)
        asm.call3(9, 8, 2, 12, 10) // r9 = eyeBtn

        // 8. Wrap [innerElement, eyeBtn] in centered horizontal <View>
        asm.newObject(10)
        asm.newObject(12)
        asm.loadConstString(13, rowId)
        asm.putNewOwnById(12, 13, flexDirectionId)
        asm.loadConstString(13, centerId)
        asm.putNewOwnById(12, 13, alignItemsId)
        asm.putNewOwnById(12, 13, justifyContentId)
        asm.putNewOwnById(10, 12, styleId)

        asm.newArray(12, 2)
        asm.putOwnByIndex(12, 5, 0)
        asm.putOwnByIndex(12, 9, 1)
        asm.putNewOwnById(10, 12, childrenId)

        asm.loadFromEnv(8, 1, jsxEnvSlot)
        asm.getById(8, 8, jsxsId)
        asm.getById(11, 11, viewId)
        asm.call3(0, 8, 2, 11, 10)
        asm.ret(0)

        asm.bind(lblReturnInner)
        asm.ret(5)

        return HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = metaCompFn,
            newCode = asm.finish(),
            newFrameSize = 15 + CALL4_OUTGOING_SLOTS,
            newHighestReadCacheIndex = asm.highestReadCacheIndex,
            siteLabel = "$label:historyCellMetadataView",
        ).sites
    }

    // =========================================================================
    // GHOST REACT-WITHOUT-VIEWING SITES (HISTORY t3 + CATCH-UP t0)
    // =========================================================================

    /**
     * Hooks `ReactionSelectorWithEmojiPicker`'s `t3` handler (`fn#50224`) immediately after the
     * friend-only `Call4 sendReaction(moment, emoji, intensity)` (with `redirectTargetsAtInsertOff = false`
     * so the own-moment `JStrictEqual` branch skips directly past our stub to the local emoji animation).
     */
    private fun patchHistoryReactionMarkViewed(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        dispatcherFnIdx: Int,
        ghostMomentsKeyId: Int,
        reactUnseenKeyId: Int,
        label: String,
    ): List<AppliedSite> {
        val reactFn = RNFBConfigGuardRewriter.findUniqueTarget(
            doc = doc,
            stringIds = stringIds,
            functionName = "t3",
            requiredStrings = listOf("canonical_uid", "user", "currentUser", "uid"),
        )
        require(!reactFn.overflowed && (reactFn.flags and FLAG_HAS_DEBUG_INFO) == 0) {
            "History reaction handler fn#${reactFn.index} uses unsupported header/debug flags."
        }
        val origCode = doc.copySlice(reactFn.codeOffset, reactFn.codeSize)
        require(!HbcDecoder.containsStackTopCallOp(origCode)) {
            "History reaction handler fn#${reactFn.index} unexpectedly contains stack-top call opcode."
        }

        val canonicalUidId = stringIds.getValue("canonical_uid")
        val uidId = stringIds.getValue("uid")
        val idKeyId = stringIds.getValue("id")

        // 1. Dynamically resolve (envReg, momentEnvSlot) from LoadFromEnvironment -> GetById 'canonical_uid'
        //    (requiring g.objReg == load.dstReg), and locate the own-moment guard `GetById 'uid' ... JStrictEqual -> targetPc`
        //    wrapping `Call4 sendReaction(...)`.
        val envRegLevel = HashMap<Int, Int>()
        val regEnvOrigin = HashMap<Int, EnvLoadOrigin>()
        var envReg = -1
        var momentEnvSlot = -1
        var momentLoadPc = -1
        var seenUidGet = false
        var ownGuardEndPc = -1
        var sendCallEndPc = -1
        var pos = 0
        while (pos < origCode.size) {
            val op = origCode[pos]
            val step = HbcOpcodes.stepInstruction(origCode, pos, origCode.size)
            val load = HbcDecoder.decodeLoadFromEnvironment(origCode, pos)
            val g = HbcDecoder.decodeGetById(origCode, pos)
            if (g != null) {
                if (g.stringId == canonicalUidId && momentEnvSlot < 0) {
                    val origin = regEnvOrigin[g.objReg]
                    if (origin != null) {
                        envReg = origin.envReg
                        momentEnvSlot = origin.slot
                        momentLoadPc = origin.loadPc
                    }
                } else if (g.stringId == uidId) {
                    seenUidGet = true
                }
            }
            if (seenUidGet && ownGuardEndPc < 0 && (op == OP_JSTRICT_EQUAL || op == OP_JSTRICT_EQUAL_LONG)) {
                val jmp = HbcDecoder.decodeJump(origCode, pos)
                    ?: throw IllegalArgumentException("Failed to decode own-moment JStrictEqual in fn#${reactFn.index}.")
                ownGuardEndPc = jmp.targetRelPc
            } else if (ownGuardEndPc > 0 && pos < ownGuardEndPc && op == OP_CALL4) {
                sendCallEndPc = pos + step
            }
            val loadEnvLvl = if (load != null) envRegLevel[load.envReg] ?: -1 else -1
            val movSrc = if (op == OP_MOV && pos + 3 <= origCode.size) origCode[pos + 2].toInt() and 0xff else -1
            val movEnvLvl = if (movSrc >= 0) envRegLevel[movSrc] else null
            val movOrigin = if (movSrc >= 0) regEnvOrigin[movSrc] else null
            val access = HbcOpcodes.instructionRegAccess(origCode, pos, origCode.size)
            for (w in access.writes) {
                envRegLevel.remove(w)
                regEnvOrigin.remove(w)
            }
            when {
                op == OP_GET_ENVIRONMENT && pos + 3 <= origCode.size -> {
                    val dst = origCode[pos + 1].toInt() and 0xff
                    envRegLevel[dst] = origCode[pos + 2].toInt() and 0xff
                }
                load != null -> {
                    regEnvOrigin[load.dstReg] = EnvLoadOrigin(load.envReg, loadEnvLvl, load.slot, pos)
                }
                movSrc >= 0 -> {
                    val dst = origCode[pos + 1].toInt() and 0xff
                    if (movEnvLvl != null) envRegLevel[dst] = movEnvLvl
                    if (movOrigin != null) regEnvOrigin[dst] = movOrigin
                }
            }
            pos += step
        }
        require(envReg >= 0 && momentEnvSlot >= 0 && momentLoadPc >= 0 && ownGuardEndPc > 0 && sendCallEndPc == ownGuardEndPc) {
            "Could not locate friend-only Call4 reaction send anchor in History t3 fn#${reactFn.index} " +
                "(envReg=$envReg, slot=$momentEnvSlot, loadPc=$momentLoadPc, guardEnd=$ownGuardEndPc, callEnd=$sendCallEndPc)."
        }
        var scanPc = momentLoadPc
        while (scanPc < sendCallEndPc) {
            val access = HbcOpcodes.instructionRegAccess(origCode, scanPc, origCode.size)
            require(envReg !in access.writes) {
                "Environment register r$envReg clobbered at +$scanPc before sendCallEndPc +$sendCallEndPc in History t3 fn#${reactFn.index}."
            }
            scanPc += HbcOpcodes.stepInstruction(origCode, scanPc, origCode.size)
        }

        // Dedicated high registers completely disjoint from stock r0..maxReg; stock fn uses Call4.
        val maxReg = HbcDecoder.maxUsedLocalRegister(origCode)
        val s0 = maxReg + 1
        val s1 = maxReg + 2
        val s2 = maxReg + 3
        val s3 = maxReg + 4
        val s4 = maxReg + 5
        val s5 = maxReg + 6
        val s6 = maxReg + 7
        val newFrameSize = maxOf(reactFn.frameSize, s6 + 1 + CALL4_OUTGOING_SLOTS)
        require(newFrameSize <= MAX_SMALL_FRAME_SIZE) {
            "History reaction handler fn#${reactFn.index} frameSize=$newFrameSize exceeds small header."
        }

        // redirectTargetsAtInsertOff = false: own-moment JStrictEqual jumps to resumePc (skipping hook),
        // while fallthrough after Call4 executes our stub -> trampoline -> resumePc!
        val stub = byteArrayOf(OP_JMP_LONG, 0, 0, 0, 0)
        val inserted = HbcRelocator.insertAndAdjustJumpsWithMap(
            origCode = origCode,
            insertOff = sendCallEndPc,
            insertedBlock = stub,
            label = "$label:historyReactMarkViewed",
            redirectTargetsAtInsertOff = false,
        )
        val body = inserted.code
        val stubOff = inserted.insertedAtPc
        val resumePc = inserted.origToNewPc.getValue(sendCallEndPc)

        val baseCache = maxOf(reactFn.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(body)) + 1
        val asm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = body.size + 180)
        asm.emitRaw(body)

        val trampPc = asm.pc
        val lblCfgLoaded = asm.createLabel("hrMvCfgLoaded")
        val lblBack = asm.createLabel("hrMvBack")

        RNFBConfigGuardRewriter.emitLoadConfigObject(
            asm = asm,
            doc = doc,
            stringIds = stringIds,
            r0 = s0,
            r1 = s1,
            r2 = s2,
            onLoaded = lblCfgLoaded,
            onMissing = lblBack,
        )
        asm.bind(lblCfgLoaded)
        // Fire ONLY when Moment Ghost Mode is ON AND React-without-viewing is OFF.
        asm.loadConstString(s2, ghostMomentsKeyId)
        asm.getByVal(s0, s1, s2)
        asm.jmpFalse(s0, lblBack)
        asm.loadConstString(s2, reactUnseenKeyId)
        asm.getByVal(s0, s1, s2)
        asm.jmpTrue(s0, lblBack)

        asm.loadFromEnv(s0, envReg, momentEnvSlot)
        asm.jmpFalse(s0, lblBack)
        asm.getById(s1, s0, canonicalUidId)
        asm.jmpFalse(s1, lblBack)

        asm.newObject(s2)
        asm.putNewOwnById(s2, s1, idKeyId)
        asm.loadConstInt(s3, MODE_MOMENT_VIEWED)
        asm.loadConstOp(OP_LOAD_CONST_UNDEFINED, s4)
        asm.createClosure(s5, envReg, dispatcherFnIdx)
        asm.call3(s6, s5, s4, s3, s2)

        asm.bind(lblBack)
        val backOff = asm.pc
        asm.emitByte(OP_JMP_LONG)
        asm.emitI32Le(resumePc - backOff)

        val finalCode = asm.finish()
        HbcOpcodes.writeU32Le(finalCode, stubOff + 1, (trampPc - stubOff).toLong() and 0xffffffffL)

        return HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = reactFn,
            newCode = finalCode,
            newFrameSize = newFrameSize,
            newHighestReadCacheIndex = maxOf(reactFn.highestReadCacheIndex, asm.highestReadCacheIndex),
            siteLabel = "$label:historyReactMarkViewed",
            exceptionHandlerMap = inserted.origToNewPc,
        ).sites
    }

    /**
     * Hooks `useCatchUpReactionSend`'s `t0` handler (`fn#50749`) immediately before its friend-send
     * success return (`LoadConstTrue r0; Ret r0` right after the async reaction sender closure call).
     *
     * Preserves `frameSize = orig.frameSize` (`29`) because `fn#50749` contains a stack-top `OP_CALL`
     * (`Call r4, r11, 9`) — all registers `r0..r7` are provably dead at the insertion point and well
     * below `frameSize - CALL3_OUTGOING_SLOTS` (`20`).
     */
    private fun patchCatchUpReactionMarkViewed(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        dispatcherFnIdx: Int,
        ghostMomentsKeyId: Int,
        reactUnseenKeyId: Int,
        label: String,
    ): List<AppliedSite> {
        val reactFn = RNFBConfigGuardRewriter.findUniqueTarget(
            doc = doc,
            stringIds = stringIds,
            functionName = "t0",
            requiredStrings = listOf("canonical_uid", "getCatchUpViewedReceipt", "logSentReaction", "catch_up"),
        )
        require(!reactFn.overflowed && (reactFn.flags and FLAG_HAS_DEBUG_INFO) == 0) {
            "Catch-Up reaction handler fn#${reactFn.index} uses unsupported header/debug flags."
        }
        val origCode = doc.copySlice(reactFn.codeOffset, reactFn.codeSize)
        val canonicalUidId = stringIds.getValue("canonical_uid")
        val pollCaptionId = stringIds.getValue("poll_caption")
        val idKeyId = stringIds.getValue("id")

        // 1. Locate the unique CreateClosure invoking the async reaction sender IIFE, capture the
        //    moment env slot from the preceding level-0 LoadFromEnvironment -> GetById 'canonical_uid'
        //    (requiring g.objReg == load.dstReg && envLevel == 0), and anchor right before the first
        //    `LoadConstTrue rRet; Ret rRet` immediately following it.
        val envRegLevel = HashMap<Int, Int>()
        val regEnvOrigin = HashMap<Int, EnvLoadOrigin>()
        var momentEnvSlot = -1
        var sendClosurePc = -1
        var successRetPc = -1
        var pos = 0
        while (pos < origCode.size) {
            val op = origCode[pos]
            val step = HbcOpcodes.stepInstruction(origCode, pos, origCode.size)
            val load = HbcDecoder.decodeLoadFromEnvironment(origCode, pos)
            val g = HbcDecoder.decodeGetById(origCode, pos)
            if (g != null && g.stringId == canonicalUidId) {
                val origin = regEnvOrigin[g.objReg]
                if (origin != null) {
                    require(origin.envLevel == 0) {
                        "Expected envLevel == 0 for 'canonical_uid' base register r${g.objReg} in Catch-Up t0 fn#${reactFn.index}, got ${origin.envLevel}."
                    }
                    momentEnvSlot = origin.slot
                }
            }
            val cl = HbcDecoder.decodeCreateClosure(origCode, pos, generatorsOnly = false)
            if (cl != null) {
                require(sendClosurePc < 0) {
                    "Ambiguous reaction-dispatch CreateClosure in Catch-Up t0 fn#${reactFn.index}."
                }
                sendClosurePc = pos
            } else if (sendClosurePc > 0 && successRetPc < 0 && op == OP_LOAD_CONST_TRUE) {
                val retReg = origCode[pos + 1].toInt() and 0xff
                val nextPc = pos + step
                if (nextPc + 2 <= origCode.size &&
                    origCode[nextPc] == OP_RET &&
                    (origCode[nextPc + 1].toInt() and 0xff) == retReg
                ) {
                    successRetPc = pos
                }
            }
            val loadEnvLvl = if (load != null) envRegLevel[load.envReg] ?: -1 else -1
            val movSrc = if (op == OP_MOV && pos + 3 <= origCode.size) origCode[pos + 2].toInt() and 0xff else -1
            val movEnvLvl = if (movSrc >= 0) envRegLevel[movSrc] else null
            val movOrigin = if (movSrc >= 0) regEnvOrigin[movSrc] else null
            val access = HbcOpcodes.instructionRegAccess(origCode, pos, origCode.size)
            for (w in access.writes) {
                envRegLevel.remove(w)
                regEnvOrigin.remove(w)
            }
            when {
                op == OP_GET_ENVIRONMENT && pos + 3 <= origCode.size -> {
                    val dst = origCode[pos + 1].toInt() and 0xff
                    envRegLevel[dst] = origCode[pos + 2].toInt() and 0xff
                }
                load != null -> {
                    regEnvOrigin[load.dstReg] = EnvLoadOrigin(load.envReg, loadEnvLvl, load.slot, pos)
                }
                movSrc >= 0 -> {
                    val dst = origCode[pos + 1].toInt() and 0xff
                    if (movEnvLvl != null) envRegLevel[dst] = movEnvLvl
                    if (movOrigin != null) regEnvOrigin[dst] = movOrigin
                }
            }
            pos += step
        }
        require(momentEnvSlot >= 0 && sendClosurePc > 0 && successRetPc > sendClosurePc) {
            "Could not locate friend-send success return in Catch-Up t0 fn#${reactFn.index} " +
                "(slot=$momentEnvSlot, closurePc=$sendClosurePc, retPc=$successRetPc)."
        }
        require(reactFn.frameSize >= 8 + CALL3_OUTGOING_SLOTS) {
            "Catch-Up t0 fn#${reactFn.index} frameSize=${reactFn.frameSize} too small for in-frame Call3 hook."
        }
        for (r in 0..7) {
            require(!HbcDecoder.canReadBeforeWrite(origCode, listOf(successRetPc), r)) {
                "Register r$r unexpectedly live at Catch-Up t0 fn#${reactFn.index} +$successRetPc."
            }
        }

        // redirectTargetsAtInsertOff = false so no external early-return jump can enter our hook.
        val stub = byteArrayOf(OP_JMP_LONG, 0, 0, 0, 0)
        val inserted = HbcRelocator.insertAndAdjustJumpsWithMap(
            origCode = origCode,
            insertOff = successRetPc,
            insertedBlock = stub,
            label = "$label:catchUpReactMarkViewed",
            redirectTargetsAtInsertOff = false,
        )
        val body = inserted.code
        val stubOff = inserted.insertedAtPc
        val resumePc = inserted.origToNewPc.getValue(successRetPc)

        val baseCache = maxOf(reactFn.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(body)) + 1
        val asm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = body.size + 180)
        asm.emitRaw(body)

        val trampPc = asm.pc
        val lblCfgLoaded = asm.createLabel("cuMvCfgLoaded")
        val lblBack = asm.createLabel("cuMvBack")

        // Skip poll votes (param2 === "poll_caption") so Catch-Up and History poll votes stay consistently untouched.
        asm.loadParam(0, 2)
        asm.loadConstString(1, pollCaptionId)
        asm.jStrictEqual(0, 1, lblBack)

        RNFBConfigGuardRewriter.emitLoadConfigObject(
            asm = asm,
            doc = doc,
            stringIds = stringIds,
            r0 = 0,
            r1 = 1,
            r2 = 2,
            onLoaded = lblCfgLoaded,
            onMissing = lblBack,
        )
        asm.bind(lblCfgLoaded)
        // Fire ONLY when Moment Ghost Mode is ON AND React-without-viewing is OFF.
        asm.loadConstString(2, ghostMomentsKeyId)
        asm.getByVal(0, 1, 2)
        asm.jmpFalse(0, lblBack)
        asm.loadConstString(2, reactUnseenKeyId)
        asm.getByVal(0, 1, 2)
        asm.jmpTrue(0, lblBack)

        // Reload parent env (level 0) -> moment = env[momentEnvSlot] -> moment.canonical_uid.
        asm.getEnvironment(0, 0)
        asm.loadFromEnv(1, 0, momentEnvSlot)
        asm.jmpFalse(1, lblBack)
        asm.getById(2, 1, canonicalUidId)
        asm.jmpFalse(2, lblBack)

        asm.newObject(3)
        asm.putNewOwnById(3, 2, idKeyId)
        asm.loadConstInt(4, MODE_MOMENT_VIEWED)
        asm.loadConstOp(OP_LOAD_CONST_UNDEFINED, 5)
        asm.createClosure(6, 0, dispatcherFnIdx)
        asm.call3(7, 6, 5, 4, 3)

        asm.bind(lblBack)
        val backOff = asm.pc
        asm.emitByte(OP_JMP_LONG)
        asm.emitI32Le(resumePc - backOff)

        val finalCode = asm.finish()
        HbcOpcodes.writeU32Le(finalCode, stubOff + 1, (trampPc - stubOff).toLong() and 0xffffffffL)

        return HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = reactFn,
            newCode = finalCode,
            newFrameSize = reactFn.frameSize, // MUST stay unchanged (29) due to stack-top OP_CALL!
            newHighestReadCacheIndex = maxOf(reactFn.highestReadCacheIndex, asm.highestReadCacheIndex),
            siteLabel = "$label:catchUpReactMarkViewed",
            exceptionHandlerMap = inserted.origToNewPc,
        ).sites
    }

    // =========================================================================
    // SHARED EMITTERS & STRUCTURAL DISCOVERY HELPERS
    // =========================================================================

    private fun emitGetOrCreateGlobalBucket(
        asm: HbcAssembler,
        rObj: Int,
        rTmp0: Int,
        rTmp1: Int,
        keyId: Int,
    ) {
        val lblExists = asm.createLabel("bucketExists")
        asm.getGlobalObject(rTmp0)
        asm.loadConstString(rTmp1, keyId)
        asm.getByVal(rObj, rTmp0, rTmp1)
        asm.jmpTrue(rObj, lblExists)
        asm.newObject(rObj)
        asm.putByVal(rTmp0, rTmp1, rObj)
        asm.bind(lblExists)
    }

    private fun emitHitSlopObject(
        asm: HbcAssembler,
        dst: Int,
        valReg: Int,
        px: Int,
        topId: Int,
        bottomId: Int,
        leftId: Int,
        rightId: Int,
    ) {
        asm.newObject(dst)
        asm.loadConstInt(valReg, px)
        asm.putNewOwnById(dst, valReg, topId)
        asm.putNewOwnById(dst, valReg, bottomId)
        asm.putNewOwnById(dst, valReg, leftId)
        asm.putNewOwnById(dst, valReg, rightId)
    }

    /**
     * Structurally discovers `ConversationBaseHeader` (`fn#56570`), its `headerRight` closure (`fn#56568`),
     * and its unused noop closure (`fn#56567`) from the `ConversationBaseHeader` module (`fn#56564`) without
     * depending on mutable body strings of `fn#56568` (safe regardless of patch ordering!).
     */
    private fun findConversationBaseHeaderClosures(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
    ): BaseHeaderClosures {
        val baseHeaderFn = RNFBConfigGuardRewriter.findUniqueTarget(
            doc = doc,
            stringIds = stringIds,
            functionName = "ConversationBaseHeader",
            requiredStrings = listOf("useFriends", "useContacts", "HEADER_HEIGHT", "headerRight"),
        )
        val baseHeaderCode = doc.copySlice(baseHeaderFn.codeOffset, baseHeaderFn.codeSize)
        val headerRightId = stringIds.getValue("headerRight")

        // In ConversationBaseHeader: `LoadFromEnvironment r13, r14, headerRightSlot` ... `PutNewOwnById r1, r13, 'headerRight'`.
        var hrReg = -1
        var hrEnvSlot = -1
        var pos = 0
        val regLastEnvSlot = HashMap<Int, Int>()
        while (pos < baseHeaderCode.size) {
            val op = baseHeaderCode[pos]
            val step = HbcOpcodes.stepInstruction(baseHeaderCode, pos, baseHeaderCode.size)
            if (op == OP_LOAD_FROM_ENVIRONMENT || op == OP_LOAD_FROM_ENVIRONMENT_L) {
                val dst = baseHeaderCode[pos + 1].toInt() and 0xff
                val slot = if (op == OP_LOAD_FROM_ENVIRONMENT) {
                    baseHeaderCode[pos + 3].toInt() and 0xff
                } else {
                    HbcOpcodes.readU16Le(baseHeaderCode, pos + 3)
                }
                regLastEnvSlot[dst] = slot
            }
            if (HbcDecoder.extractStringId(baseHeaderCode, pos, baseHeaderCode.size) == headerRightId) {
                hrReg = baseHeaderCode[pos + 2].toInt() and 0xff
                hrEnvSlot = regLastEnvSlot[hrReg] ?: -1
                break
            }
            pos += step
        }
        require(hrEnvSlot > 0) {
            "Could not resolve headerRight module env slot in ConversationBaseHeader fn#${baseHeaderFn.index}."
        }

        // Find ConversationBaseHeader's module function (fn#56564) by unique strings.
        val modFn = RNFBConfigGuardRewriter.findUniqueTarget(
            doc = doc,
            stringIds = stringIds,
            functionName = "",
            requiredStrings = listOf("ConversationBaseHeader", "avatarTitleSpacer", "titleSpinner"),
        )
        val modCode = doc.copySlice(modFn.codeOffset, modFn.codeSize)

        // Map `StoreToEnvironment env, slot, closureReg` from preceding `CreateClosure closureReg, env, fnIdx`.
        val slotToFnIdx = HashMap<Int, Int>()
        var lastClosureReg = -1
        var lastClosureFnIdx = -1
        pos = 0
        while (pos < modCode.size) {
            val op = modCode[pos]
            val step = HbcOpcodes.stepInstruction(modCode, pos, modCode.size)
            if (op == OP_CREATE_CLOSURE || op == OP_CREATE_CLOSURE_LONG_INDEX) {
                lastClosureReg = modCode[pos + 1].toInt() and 0xff
                lastClosureFnIdx = if (op == OP_CREATE_CLOSURE) {
                    HbcOpcodes.readU16Le(modCode, pos + 3)
                } else {
                    HbcOpcodes.readU32Le(modCode, pos + 3).toInt()
                }
            } else if (op == OP_STORE_TO_ENVIRONMENT || op == OP_STORE_TO_ENVIRONMENT_L) {
                val slot = if (op == OP_STORE_TO_ENVIRONMENT) {
                    modCode[pos + 2].toInt() and 0xff
                } else {
                    HbcOpcodes.readU16Le(modCode, pos + 2)
                }
                val valReg = if (op == OP_STORE_TO_ENVIRONMENT) {
                    modCode[pos + 3].toInt() and 0xff
                } else {
                    modCode[pos + 4].toInt() and 0xff
                }
                if (valReg == lastClosureReg && lastClosureFnIdx >= 0) {
                    slotToFnIdx[slot] = lastClosureFnIdx
                }
            }
            pos += step
        }

        val headerRightFnIdx = requireNotNull(slotToFnIdx[hrEnvSlot]) {
            "ConversationBaseHeader module fn#${modFn.index} missing CreateClosure for headerRight slot $hrEnvSlot."
        }
        // The noop closure `_temp2` (`fn#56567`) is stored immediately before `headerRight` (`hrEnvSlot - 1`).
        val dispatcherFnIdx = requireNotNull(slotToFnIdx[hrEnvSlot - 1]) {
            "ConversationBaseHeader module fn#${modFn.index} missing CreateClosure for noop slot ${hrEnvSlot - 1}."
        }
        return BaseHeaderClosures(
            baseHeaderFn = baseHeaderFn,
            headerRightFn = doc.readFunctionMeta(headerRightFnIdx),
            dispatcherFn = doc.readFunctionMeta(dispatcherFnIdx),
        )
    }

    /**
     * Scans [code] for the last `LoadFromEnvironment` (and its preceding `GetEnvironment` level)
     * immediately preceding the first instruction referencing [targetStringId].
     */
    private fun findEnvLoadBeforeProp(code: ByteArray, targetStringId: Int): Pair<Int, Int> {
        var lastEnvLevel = 0
        var lastSlot = -1
        var pos = 0
        while (pos < code.size) {
            val op = code[pos]
            val step = HbcOpcodes.stepInstruction(code, pos, code.size)
            when (op) {
                OP_GET_ENVIRONMENT -> lastEnvLevel = code[pos + 2].toInt() and 0xff
                OP_LOAD_FROM_ENVIRONMENT -> lastSlot = code[pos + 3].toInt() and 0xff
                OP_LOAD_FROM_ENVIRONMENT_L -> lastSlot = HbcOpcodes.readU16Le(code, pos + 3)
            }
            if (HbcDecoder.extractStringId(code, pos, code.size) == targetStringId && lastSlot >= 0) {
                return lastEnvLevel to lastSlot
            }
            pos += step
        }
        throw IllegalArgumentException("Could not find LoadFromEnvironment preceding stringId=$targetStringId.")
    }

    /**
     * Finds the two component `LoadFromEnvironment` slots (`RegularHistoryCellMetadata`, `GroupHistoryCellMetadata`)
     * right after the two `GetById ..., 'jsx'` loads inside `HistoryCellMetadata`.
     */
    private fun findHistoryMetadataComponentSlots(code: ByteArray, jsxId: Int): Pair<Int, Int> {
        val slots = ArrayList<Int>(2)
        var afterJsx = false
        var pos = 0
        while (pos < code.size) {
            val op = code[pos]
            val step = HbcOpcodes.stepInstruction(code, pos, code.size)
            if (HbcDecoder.extractStringId(code, pos, code.size) == jsxId) {
                afterJsx = true
            } else if (afterJsx && (op == OP_LOAD_FROM_ENVIRONMENT || op == OP_LOAD_FROM_ENVIRONMENT_L)) {
                val slot = if (op == OP_LOAD_FROM_ENVIRONMENT) {
                    code[pos + 3].toInt() and 0xff
                } else {
                    HbcOpcodes.readU16Le(code, pos + 3)
                }
                slots.add(slot)
                afterJsx = false
            }
            pos += step
        }
        require(slots.size >= 2) {
            "Expected 2 metadata component slots in HistoryCellMetadata, found $slots."
        }
        return slots[0] to slots[1]
    }

    /**
     * Scans sibling functions within ±15 function indices of [anchorFn] to find the module environment
     * slot whose `LoadFromEnvironment` (from [parentEnvLevel]) precedes [propStringId].
     */
    private fun findSiblingEnvSlotForProp(
        doc: HbcDocument,
        anchorFn: FunctionMeta,
        propStringId: Int,
        parentEnvLevel: Int,
    ): Int {
        val start = (anchorFn.index - 15).coerceAtLeast(0)
        val end = (anchorFn.index + 15).coerceAtMost(doc.functionCount - 1)
        for (idx in start..end) {
            val meta = doc.readFunctionMeta(idx)
            if (meta.codeSize == 0 || meta.codeSize > 4096) continue
            val code = doc.copySlice(meta.codeOffset, meta.codeSize)
            val envRegLevel = HashMap<Int, Int>()
            val regEnvSlot = HashMap<Int, Pair<Int, Int>>() // reg -> (envLevel, slot)
            var pos = 0
            while (pos < code.size) {
                val op = code[pos]
                val step = HbcOpcodes.stepInstruction(code, pos, code.size)
                when (op) {
                    OP_GET_ENVIRONMENT -> {
                        val dst = code[pos + 1].toInt() and 0xff
                        envRegLevel[dst] = code[pos + 2].toInt() and 0xff
                    }
                    OP_LOAD_FROM_ENVIRONMENT -> {
                        val dst = code[pos + 1].toInt() and 0xff
                        val envR = code[pos + 2].toInt() and 0xff
                        val slot = code[pos + 3].toInt() and 0xff
                        envRegLevel[envR]?.let { lvl -> regEnvSlot[dst] = lvl to slot }
                    }
                    OP_LOAD_FROM_ENVIRONMENT_L -> {
                        val dst = code[pos + 1].toInt() and 0xff
                        val envR = code[pos + 2].toInt() and 0xff
                        val slot = HbcOpcodes.readU16Le(code, pos + 3)
                        envRegLevel[envR]?.let { lvl -> regEnvSlot[dst] = lvl to slot }
                    }
                }
                if (HbcDecoder.extractStringId(code, pos, code.size) == propStringId) {
                    val objReg = code[pos + 2].toInt() and 0xff
                    val hit = regEnvSlot[objReg]
                    if (hit != null && hit.first == parentEnvLevel) {
                        return hit.second
                    }
                    // Also handle `Colors.default.WHITE` where objReg came from `GetById objReg, baseReg, 'default'`.
                    val prevSlot = regEnvSlot.values.lastOrNull { it.first == parentEnvLevel }
                    if (prevSlot != null && propStringId != 0 && step >= 4) {
                        // Look back one instruction for `GetById objReg, srcReg, ...`
                        var scan = 0
                        var lastBaseObj = -1
                        while (scan < pos) {
                            val sOp = code[scan]
                            val sStep = HbcOpcodes.stepInstruction(code, scan, code.size)
                            if (sOp == HbcOpcodes.OP_GET_BY_ID_SHORT || sOp == HbcOpcodes.OP_GET_BY_ID || sOp == HbcOpcodes.OP_GET_BY_ID_LONG) {
                                if ((code[scan + 1].toInt() and 0xff) == objReg) {
                                    lastBaseObj = code[scan + 2].toInt() and 0xff
                                }
                            }
                            scan += sStep
                        }
                        val baseHit = regEnvSlot[lastBaseObj]
                        if (baseHit != null && baseHit.first == parentEnvLevel) {
                            return baseHit.second
                        }
                    }
                }
                pos += step
            }
        }
        throw IllegalArgumentException(
            "Could not find module env slot for stringId=$propStringId near fn#${anchorFn.index} (level=$parentEnvLevel).",
        )
    }
}
