// patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/shared/hermes/CommandChannelRewriter.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Command channel & shared VolumeKeyModule native bridge emitters

package io.github.ryuuseiakira.locket.patches.shared.hermes

import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcDocument.Companion.MAX_SMALL_FRAME_SIZE
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.CALL3_OUTGOING_SLOTS
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_CALL1
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_CREATE_CLOSURE
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_CREATE_CLOSURE_LONG_INDEX
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_CONST_UNDEFINED
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_NOT
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcRewriterUtils.findEnvSlotBeforeGetById
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcRewriterUtils.hasLoadFromEnvSlot
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcRewriterUtils.readGetByIdStringId
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcRewriterUtils.requireSmallMutableFn

/**
 * Hermes HBC v96 rewriter for the native-to-JS command channel (`MainNavigator` subscription and
 * dispatcher) plus shared `VolumeKeyModule` native bridge emitters used across domain rewriters:
 *
 * - [applyCommandChannel]: subscribes `MainNavigator` to `VolumeKeyModule` native commands
 *   (navigation, bulk media export, chat export, and moment draft delivery).
 * - [emitLoadVolumeKeyModule]: resolves and caches `VolumeKeyModule` onto `global["VolumeKeyModule"]`.
 * - [emitVolumeBridgeSignal]: emits a fail-safe `VolumeKeyModule.addListener(parts...)` signal.
 * - [emitVolumeBridgeTaggedPayload]: emits `"locket:" + tag + ":" + payload` via `VolumeKeyModule`.
 */
internal object CommandChannelRewriter {

    private const val MOMENTS_CHUNK_SIZE = 80

    private const val CONVERSATIONS_CHUNK_SIZE = 25

    fun applyCommandChannel(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.CommandChannel,
    ): RelocationResult {
        val mainNav = RNFBConfigGuardRewriter.findUniqueTarget(
            doc = doc,
            stringIds = stringIds,
            functionName = "MainNavigator",
            requiredStrings = listOf("useNavigationContainerRef", "useAuthState", "useNavigationMode", "main_navigation"),
        )
        val mainNavCode = doc.copySlice(mainNav.codeOffset, mainNav.codeSize)
        val slots = extractMainNavigatorSlots(doc, mainNavCode, stringIds)

        val sites = ArrayList<AppliedSite>(2)
        sites.addAll(patchMainNavEffectSubscribe(doc, stringIds, slots, mutation).sites)
        sites.addAll(patchMainNavCommandHandler(doc, stringIds, slots, mutation).sites)
        return RelocationResult(sites)
    }

    private data class MainNavigatorSlots(
        val navRefEnvSlot: Int,
        val handlerEnvSlot: Int,
        val rnModEnvSlot: Int,
        val handlerFn: FunctionMeta,
        val effectFn: FunctionMeta,
    )

    private fun extractMainNavigatorSlots(
        doc: HbcDocument,
        code: ByteArray,
        stringIds: Map<String, Int>,
    ): MainNavigatorSlots {
        val useNavRefId = stringIds.getValue("useNavigationContainerRef")
        val activeId = stringIds.getValue("active")
        val incSessionId = stringIds.getValue("incrementSessionCount")
        val appStateId = stringIds.getValue("AppState")
        val addEventListenerId = stringIds.getValue("addEventListener")

        var navRefEnvSlot = -1
        var sawUseNavRef = false
        var navRefReg = -1

        var handlerFn: FunctionMeta? = null
        var handlerReg = -1
        var handlerEnvSlot = -1
        var effectFn: FunctionMeta? = null

        var pos = 0
        while (pos < code.size) {
            val op = code[pos]
            val len = HbcOpcodes.stepInstruction(code, pos, code.size)
            val se = HbcDecoder.decodeStoreEnv(code, pos)
            val getSid = readGetByIdStringId(code, pos)
            if (getSid == useNavRefId) {
                sawUseNavRef = true
            } else if (sawUseNavRef && navRefReg < 0 && op == OP_CALL1) {
                navRefReg = code[pos + 1].toInt() and 0xff
            } else if (navRefReg >= 0 && navRefEnvSlot < 0 && se != null) {
                if (se.valReg == navRefReg) {
                    navRefEnvSlot = se.slot
                }
            }

            if (op == OP_CREATE_CLOSURE || op == OP_CREATE_CLOSURE_LONG_INDEX) {
                val dstReg = code[pos + 1].toInt() and 0xff
                val fnIdx = if (op == OP_CREATE_CLOSURE) {
                    HbcOpcodes.readU16Le(code, pos + 3)
                } else {
                    HbcOpcodes.readI32Le(code, pos + 3)
                }
                val meta = doc.readFunctionMeta(fnIdx)
                if (handlerFn == null && meta.paramCount == 2 &&
                    HbcDecoder.containsAllStringRefs(doc, meta, listOf(activeId, incSessionId))
                ) {
                    handlerFn = meta
                    handlerReg = dstReg
                } else if (effectFn == null && meta.paramCount == 1 &&
                    HbcDecoder.containsAllStringRefs(doc, meta, listOf(appStateId, addEventListenerId))
                ) {
                    effectFn = meta
                }
            } else if (handlerReg >= 0 && handlerEnvSlot < 0 && se != null) {
                // MainNavigator caches handlerReg in memo slot then moves to r12 before StoreToEnvironment;
                // accept the first StoreToEnvironment between handlerFn creation and effectFn creation.
                if (effectFn == null) {
                    handlerEnvSlot = se.slot
                }
            }
            pos += len
        }

        require(navRefEnvSlot >= 0) { "Could not resolve navigationRef env slot in MainNavigator." }
        require(handlerFn != null && handlerEnvSlot >= 0) { "Could not resolve AppState handler closure/slot in MainNavigator." }
        require(effectFn != null) { "Could not resolve AppState useEffect closure in MainNavigator." }

        val effectCode = doc.copySlice(effectFn.codeOffset, effectFn.codeSize)
        val rnModEnvSlot = findEnvSlotBeforeGetById(effectCode, envLevel = 1, targetStringId = appStateId)
        require(rnModEnvSlot >= 0) { "Could not resolve react-native module env slot in MainNavigator useEffect fn#${effectFn.index}." }
        require(hasLoadFromEnvSlot(effectCode, envLevel = 0, targetSlot = handlerEnvSlot)) {
            "Resolved MainNavigator handlerEnvSlot=$handlerEnvSlot is not loaded by useEffect fn#${effectFn.index}."
        }

        return MainNavigatorSlots(
            navRefEnvSlot = navRefEnvSlot,
            handlerEnvSlot = handlerEnvSlot,
            rnModEnvSlot = rnModEnvSlot,
            handlerFn = handlerFn,
            effectFn = effectFn,
        )
    }

    private fun patchMainNavEffectSubscribe(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        slots: MainNavigatorSlots,
        mutation: HermesMutation.CommandChannel,
    ): RelocationResult {
        val orig = slots.effectFn
        requireSmallMutableFn(orig, "MainNavigator useEffect")
        val origCode = doc.copySlice(orig.codeOffset, orig.codeSize)

        val volEventId = stringIds.getValue("VolumeKeyEvent")
        val removeId = stringIds.getValue("remove")
        val emitterId = stringIds.getValue("DeviceEventEmitter")
        val addListenerId = stringIds.getValue("addListener")

        val newFrameSize = maxOf(orig.frameSize, 6 + CALL3_OUTGOING_SLOTS)
        require(newFrameSize <= MAX_SMALL_FRAME_SIZE) { "CommandChannel subscribe frameSize=$newFrameSize exceeds small header." }

        val baseCache = maxOf(orig.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(origCode)) + 1
        val asm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = origCode.size + 160)

        val lblSub = asm.createLabel("cmdSub")
        val lblOrig = asm.createLabel("cmdOrig")

        // Remove any previous subscription stored on globalThis["VolumeKeyEvent"] to stay leak-free across re-runs.
        asm.getGlobalObject(0)
        asm.loadConstString(1, volEventId)
        asm.getByVal(2, 0, 1)
        asm.jmpFalse(2, lblSub)
        asm.getProp(3, 2, 4, removeId)
        asm.jmpFalse(3, lblSub)
        asm.call1(3, 3, 2)

        asm.bind(lblSub)
        asm.getEnvironment(2, 1) // MainNavigator module env
        asm.loadFromEnv(2, 2, slots.rnModEnvSlot) // react-native module
        asm.jmpFalse(2, lblOrig)
        val nativeModulesId = stringIds["NativeModules"]
        if (nativeModulesId != null) {
            val lblAfterNm = asm.createLabel("cmdAfterNm")
            asm.getProp(3, 2, 4, nativeModulesId)
            asm.jmpFalse(3, lblAfterNm)
            asm.loadConstString(4, nativeModulesId)
            asm.putByVal(0, 4, 3) // globalThis["NativeModules"] = rnMod.NativeModules
            asm.bind(lblAfterNm)
        }
        asm.getProp(3, 2, 4, emitterId) // DeviceEventEmitter
        asm.jmpFalse(3, lblOrig)
        asm.getProp(4, 3, 5, addListenerId) // addListener
        asm.jmpFalse(4, lblOrig)
        asm.getEnvironment(5, 0) // MainNavigator component env
        asm.loadFromEnv(5, 5, slots.handlerEnvSlot) // fn#36102 handler
        asm.jmpFalse(5, lblOrig)
        asm.call3(2, 4, 3, 1, 5) // sub = DeviceEventEmitter.addListener("VolumeKeyEvent", handler)
        asm.putByVal(0, 1, 2) // globalThis["VolumeKeyEvent"] = sub

        asm.bind(lblOrig)
        for (r in 0 until minOf(6, orig.frameSize)) {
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
            siteLabel = "${mutation.label}:subscribe",
            exceptionHandlerDelta = prefixLen,
        )
    }

    private fun patchMainNavCommandHandler(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        slots: MainNavigatorSlots,
        mutation: HermesMutation.CommandChannel,
    ): RelocationResult {
        val orig = slots.handlerFn
        requireSmallMutableFn(orig, "MainNavigator handler")
        val origCode = doc.copySlice(orig.codeOffset, orig.codeSize)

        val objectWordId = stringIds.getValue("object")
        val stringWordId = stringIds.getValue("string")
        val functionWordId = stringIds.getValue("function")
        val typeId = stringIds.getValue("type")
        val keyId = stringIds.getValue("key")
        val valueId = stringIds.getValue("value")
        val navigateId = stringIds.getValue("navigate")
        val isReadyId = stringIds.getValue("isReady")
        val cellularId = stringIds.getValue("cellular")
        val configId = stringIds.getValue("config")
        val friendsId = stringIds.getValue("friends")
        val momentsId = stringIds.getValue("moments")
        val conversationsId = stringIds.getValue("conversations")
        val chatId = stringIds.getValue("chat")
        val commandsId = stringIds.getValue("commands")
        val emptyArrJsonId = stringIds.getValue("[]")
        val emptyStrId = stringIds.getValue("")
        val jsonId = stringIds.getValue("JSON")
        val parseId = stringIds.getValue("parse")
        val stringifyId = stringIds.getValue("stringify")
        val objectCtorId = stringIds.getValue("Object")
        val valuesId = stringIds.getValue("values")
        val sliceId = stringIds.getValue("slice")
        val lengthId = stringIds.getValue("length")
        val authUserIdId = stringIds.getValue("authUserId")
        val hiddenFriendUidsId = stringIds.getValue("hiddenFriendUids")
        val indexId = stringIds.getValue("index")
        val totalId = stringIds.getValue("total")
        val uidId = stringIds.getValue("uid")
        val itemsId = stringIds.getValue("items")
        val draftStrId = stringIds.getValue("draft")
        val draftsStrId = stringIds.getValue("drafts")
        val postcaptureId = stringIds.getValue("POSTCAPTURE")
        val captionId = stringIds.getValue("caption")
        val setTextCaptionId = stringIds.getValue("setTextCaption")
        val setMediaToUploadId = stringIds.getValue("setMediaToUpload")
        val goToCaptureStageId = stringIds.getValue("goToCaptureStage")
        val resetId = stringIds.getValue("reset")
        val overlaysId = stringIds["overlays"]
        val overlayItemsKeyId = stringIds["overlay_items"]
        val overlayItemsFnId = stringIds["overlayItems"]
        val hasLiveOverlaysBranch = overlaysId != null && overlayItemsKeyId != null && overlayItemsFnId != null
        val headerId = stringIds["header"]
        val layoutStateId = stringIds["layoutState"]
        val hasHeaderBranch = headerId != null && layoutStateId != null
        val recipientsId = stringIds["recipients"]
        val presetId = stringIds["preset"]
        val hasRecipientsBranch = recipientsId != null && presetId != null
        val reactionEmojiId = stringIds["reactionEmoji"]
        val hasReactionEmojiBranch = reactionEmojiId != null
        val historyId = stringIds["history"]
        val filterCapId = stringIds["Filter"]
        val filterId = stringIds["filter"]
        val filteredHistoryId = stringIds["filteredHistory"]
        val revId = stringIds["rev"]
        val hasHistoryFilterBranch = historyId != null && filterCapId != null &&
            filterId != null && filteredHistoryId != null && revId != null
        val bookmarksId = stringIds["bookmarks"]
        val hasBookmarksBranch = bookmarksId != null && filteredHistoryId != null && revId != null
        val pillId = stringIds["pill"]
        val hasPillBranch = pillId != null && filteredHistoryId != null && revId != null
        val snapshotsId = stringIds["snapshots"]
        val hasSnapshotsBranch = snapshotsId != null && filteredHistoryId != null && revId != null
        val savedId = stringIds["saved"]
        val hasSavedBranch = savedId != null && filteredHistoryId != null && revId != null
        val modeId = stringIds["mode"]

        // Uses r0..r15 (16 locals) + Call3 (9 outgoing slots) = 25 <= 127.
        val newFrameSize = maxOf(
            orig.frameSize,
            16 + maxOf(CALL3_OUTGOING_SLOTS, HbcOpcodes.maxFixedCallOutgoingSlots(origCode)),
        )
        require(newFrameSize <= MAX_SMALL_FRAME_SIZE) { "CommandChannel handler frameSize=$newFrameSize exceeds small header." }

        val baseCache = maxOf(orig.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(origCode)) + 1
        val asm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = origCode.size + 640)
        val extraHandlers = ArrayList<Triple<Int, Int, Int>>(2)

        val lblOrig = asm.createLabel("cmdHandlerOrig")
        val lblNav = asm.createLabel("cmdHandlerNav")
        val lblCheckCellular = asm.createLabel("cmdCheckCellular")
        val lblCheckConfig = asm.createLabel("cmdCheckConfig")
        val lblCheckFriends = asm.createLabel("cmdCheckFriends")
        val lblParseFriends = asm.createLabel("cmdParseFriends")
        val lblCheckMoments = asm.createLabel("cmdCheckMoments")
        val lblCheckConversations = asm.createLabel("cmdCheckConversations")
        val lblEmitChunked = asm.createLabel("cmdEmitChunked")
        val lblCheckDraft = asm.createLabel("cmdCheckDraft")
        val lblLoadDraft = asm.createLabel("cmdLoadDraft")
        val lblCallSetCaption = asm.createLabel("cmdDraftSetCap")
        val lblAfterCaption = asm.createLabel("cmdDraftAfterCap")
        val lblAfterMedia = asm.createLabel("cmdDraftAfterMedia")
        val lblCheckOverlays = if (hasLiveOverlaysBranch) asm.createLabel("cmdCheckOverlays") else null
        val lblCheckHeader = if (hasHeaderBranch) asm.createLabel("cmdCheckHeader") else null
        val lblCheckRecipients = if (hasRecipientsBranch) asm.createLabel("cmdCheckRecipients") else null
        val lblCheckReactionEmoji = if (hasReactionEmojiBranch) asm.createLabel("cmdCheckReactionEmoji") else null
        val jsonUpdateSpecs = buildList {
            if (hasHistoryFilterBranch) {
                add(
                    JsonGlobalUpdateSpec(
                        tag = "HistoryFilter",
                        targetKeyId = filterId!!,
                        fallbackIsArray = false,
                        emitType = { r ->
                            asm.loadConstString(r, historyId!!)
                            asm.loadConstString(3, filterCapId!!)
                            asm.add(r, r, 3) // "historyFilter" (0 new HBC strings)
                        },
                    ),
                )
            }
            if (hasBookmarksBranch) {
                add(
                    JsonGlobalUpdateSpec(
                        tag = "Bookmarks",
                        targetKeyId = bookmarksId!!,
                        fallbackIsArray = false,
                        emitType = { r -> asm.loadConstString(r, bookmarksId) },
                    ),
                )
            }
            if (hasPillBranch) {
                add(
                    JsonGlobalUpdateSpec(
                        tag = "Pill",
                        targetKeyId = pillId!!,
                        fallbackIsArray = false,
                        emitType = { r -> asm.loadConstString(r, pillId) },
                    ),
                )
            }
            if (hasSnapshotsBranch) {
                add(
                    JsonGlobalUpdateSpec(
                        tag = "Snapshots",
                        targetKeyId = snapshotsId!!,
                        fallbackIsArray = true,
                        emitType = { r -> asm.loadConstString(r, snapshotsId) },
                    ),
                )
            }
            if (hasSavedBranch) {
                add(
                    JsonGlobalUpdateSpec(
                        tag = "Saved",
                        targetKeyId = savedId!!,
                        fallbackIsArray = false,
                        emitType = { r -> asm.loadConstString(r, savedId) },
                    ),
                )
            }
        }
        val jsonUpdateLabels = jsonUpdateSpecs.map { asm.createLabel("cmdCheck${it.tag}") }
        val firstJsonUpdateLabel = jsonUpdateLabels.firstOrNull()
        val lblJsonRevNotify = if (jsonUpdateSpecs.isNotEmpty()) asm.createLabel("cmdJsonRevNotify") else null
        val lblFallbackCmds = asm.createLabel("cmdFallback")
        val lblRet = asm.createLabel("cmdHandlerRet")
        val nextAfterDraft = lblCheckOverlays ?: lblCheckHeader ?: lblCheckRecipients
            ?: lblCheckReactionEmoji ?: firstJsonUpdateLabel ?: lblFallbackCmds
        val nextAfterOverlays = lblCheckHeader ?: lblCheckRecipients
            ?: lblCheckReactionEmoji ?: firstJsonUpdateLabel ?: lblFallbackCmds
        val nextAfterHeader = lblCheckRecipients
            ?: lblCheckReactionEmoji ?: firstJsonUpdateLabel ?: lblFallbackCmds
        val nextAfterRecipients = lblCheckReactionEmoji
            ?: firstJsonUpdateLabel ?: lblFallbackCmds
        val nextAfterReactionEmoji = firstJsonUpdateLabel ?: lblFallbackCmds

        // If param1 is a non-null object, treat as Native->JS CommandChannel event and return early.
        // Stock AppState "change" events pass a string ("active"/"background"/"inactive") and fall straight through.
        asm.loadParam(0, 1)
        asm.jmpFalse(0, lblOrig)
        asm.typeOf(1, 0)
        asm.loadConstString(2, objectWordId)
        asm.jStrictNotEqual(1, 2, lblOrig)

        asm.getProp(1, 0, 2, typeId)

        // 1. { type: "navigate", key: "<RouteName>" } -> navigationRef.navigate(key)
        asm.loadConstString(2, navigateId)
        asm.jStrictNotEqual(1, 2, lblCheckCellular)

        asm.getProp(1, 0, 2, keyId)
        asm.typeOf(2, 1)
        asm.loadConstString(3, stringWordId)
        asm.jStrictNotEqual(2, 3, lblRet)

        asm.getEnvironment(2, 0) // MainNavigator component env
        asm.loadFromEnv(2, 2, slots.navRefEnvSlot) // navigationRef
        asm.jmpFalse(2, lblRet)
        asm.getProp(3, 2, 4, isReadyId)
        asm.jmpFalse(3, lblNav)
        asm.call1(3, 3, 2)
        asm.jmpFalse(3, lblRet)

        asm.bind(lblNav)
        asm.getProp(3, 2, 4, navigateId)
        asm.jmpFalse(3, lblRet)
        asm.call2(3, 3, 2, 1)
        asm.jmp(lblRet)

        // 2. { type: "cellular", value: 0|1 } -> globalThis["cellular"] = Boolean(event.value)
        asm.bind(lblCheckCellular)
        asm.loadConstString(2, cellularId)
        asm.jStrictNotEqual(1, 2, lblCheckConfig)
        asm.getProp(3, 0, 4, valueId)
        asm.emitByte(OP_NOT); asm.emitByte(3); asm.emitByte(3)
        asm.emitByte(OP_NOT); asm.emitByte(3); asm.emitByte(3)
        asm.getGlobalObject(4)
        asm.putByVal(4, 2, 3)
        asm.jmp(lblRet)

        // 2b. { type: "config", key: "<rnfbKey>", value: 0|1 } -> globalThis["RNFBConfigModule"][key] = (value !== 0)
        asm.bind(lblCheckConfig)
        asm.loadConstString(2, configId)
        asm.jStrictNotEqual(1, 2, lblCheckFriends)
        val lblCfgSet = asm.createLabel("cmdCfgSet")
        RNFBConfigGuardRewriter.emitLoadConfigObject(
            asm = asm,
            doc = doc,
            stringIds = stringIds,
            r0 = 2,
            r1 = 3,
            r2 = 4,
            onLoaded = lblCfgSet,
            onMissing = lblRet,
        )
        asm.bind(lblCfgSet)
        asm.getProp(4, 0, 2, keyId)
        asm.typeOf(2, 4)
        asm.loadConstString(5, stringWordId)
        asm.jStrictNotEqual(2, 5, lblRet)
        asm.jmpFalse(4, lblRet)
        asm.getProp(5, 0, 2, valueId)
        asm.emitByte(OP_NOT); asm.emitByte(5); asm.emitByte(5)
        asm.emitByte(OP_NOT); asm.emitByte(5); asm.emitByte(5)
        asm.putByVal(3, 4, 5)
        asm.jmp(lblRet)

        // 3. { type: "friends", key: "[...]" } -> globalThis["hiddenFriendUids"] = JSON.parse(event.key || "[]")
        asm.bind(lblCheckFriends)
        asm.loadConstString(2, friendsId)
        asm.jStrictNotEqual(1, 2, lblCheckMoments)
        asm.getProp(3, 0, 4, keyId)
        asm.jmpTrue(3, lblParseFriends)
        asm.loadConstString(3, emptyArrJsonId) // "[]" (StringKind::String — LoadConstString only)
        asm.bind(lblParseFriends)
        extraHandlers.add(
            asm.emitSafeJsonParse(
                rDst = 3,
                rInput = 3,
                rTmp0 = 4,
                rTmp1 = 5,
                jsonStrId = jsonId,
                parseStrId = parseId,
                onError = lblRet,
            ),
        )
        asm.getGlobalObject(2)
        asm.loadConstString(4, hiddenFriendUidsId)
        asm.putByVal(2, 4, 3)
        asm.jmp(lblRet)

        // 4. { type: "moments" } -> chunk Object.values(globalThis.moments || {}) by 80 over "locket:moments:"
        asm.bind(lblCheckMoments)
        asm.loadConstString(6, momentsId)
        asm.jStrictNotEqual(1, 6, lblCheckConversations)
        asm.loadConstInt(7, MOMENTS_CHUNK_SIZE)
        asm.mov(8, 6) // tag = "moments"
        asm.jmp(lblEmitChunked)

        // 5. { type: "conversations" } -> chunk Object.values(globalThis.conversations || {}) by 25 over "locket:chat:"
        asm.bind(lblCheckConversations)
        asm.loadConstString(6, conversationsId)
        asm.jStrictNotEqual(1, 6, lblCheckDraft)
        asm.loadConstInt(7, CONVERSATIONS_CHUNK_SIZE)
        asm.loadConstString(8, chatId) // tag = "chat"

        // Shared chunked emitter: r6 = globalPropName, r7 = chunkSize, r8 = bridgeTag
        asm.bind(lblEmitChunked)
        val lblHaveMap = asm.createLabel("cmdHaveMap")
        val lblHaveUid = asm.createLabel("cmdHaveUid")
        val lblChunkLoopInit = asm.createLabel("cmdChunkLoopInit")
        val lblChunkLoop = asm.createLabel("cmdChunkLoop")

        asm.getGlobalObject(2)
        asm.getByVal(3, 2, 6)
        asm.jmpTrue(3, lblHaveMap)
        asm.newObject(3)
        asm.bind(lblHaveMap)
        asm.getProp(4, 2, 5, objectCtorId)
        asm.jmpFalse(4, lblRet)
        asm.getProp(5, 4, 9, valuesId)
        asm.jmpFalse(5, lblRet)
        asm.call2(9, 5, 4, 3) // r9 = Object.values(mapObj)
        asm.jmpFalse(9, lblRet)

        asm.loadConstString(4, authUserIdId)
        asm.getByVal(10, 2, 4) // r10 = globalThis["authUserId"] || ""
        asm.jmpTrue(10, lblHaveUid)
        asm.loadConstString(10, emptyStrId)
        asm.bind(lblHaveUid)

        asm.getProp(4, 2, 5, jsonId)
        asm.jmpFalse(4, lblRet)
        asm.getProp(11, 4, 5, stringifyId)
        asm.jmpFalse(11, lblRet)

        asm.getProp(12, 9, 5, lengthId) // r12 = total
        asm.loadConstInt(5, 0)
        asm.jGreater(12, 5, lblChunkLoopInit)

        // Empty snapshot (total == 0): always emit 1 empty chunk so native never waits on timeout.
        asm.newObject(13)
        asm.loadConstInt(5, 0)
        asm.putNewOwnById(13, 5, indexId)
        asm.putNewOwnById(13, 5, totalId)
        asm.putNewOwnById(13, 10, uidId)
        asm.newArray(5, 0)
        asm.putNewOwnById(13, 5, itemsId)
        asm.call2(13, 11, 4, 13)
        emitVolumeBridgeTaggedPayload(
            asm = asm,
            stringIds = stringIds,
            rTagStr = 8,
            rPayloadStr = 13,
            rMod = 2,
            rTmp0 = 3,
            rTmp1 = 4,
            rTmp2 = 5,
        )
        asm.jmp(lblRet)

        asm.bind(lblChunkLoopInit)
        asm.loadConstInt(14, 0) // r14 = index

        asm.bind(lblChunkLoop)
        asm.jGreaterEqual(14, 12, lblRet)
        asm.add(15, 14, 7) // r15 = index + chunkSize
        asm.getProp(5, 9, 3, sliceId)
        asm.jmpFalse(5, lblRet)
        asm.call3(15, 5, 9, 14, 15) // r15 = arr.slice(index, index + chunkSize)

        asm.newObject(13)
        asm.putNewOwnById(13, 14, indexId)
        asm.putNewOwnById(13, 12, totalId)
        asm.putNewOwnById(13, 10, uidId)
        asm.putNewOwnById(13, 15, itemsId)
        asm.getGlobalObject(2)
        asm.getProp(4, 2, 5, jsonId)
        asm.jmpFalse(4, lblRet)
        asm.call2(13, 11, 4, 13)
        emitVolumeBridgeTaggedPayload(
            asm = asm,
            stringIds = stringIds,
            rTagStr = 8,
            rPayloadStr = 13,
            rMod = 2,
            rTmp0 = 3,
            rTmp1 = 4,
            rTmp2 = 5,
        )
        asm.add(14, 14, 7)
        asm.jmp(lblChunkLoop)

        // 5b. { type: "draft", key: "<json>", value: 0|2 } -> reload saved draft into POSTCAPTURE or reset camera.
        asm.bind(lblCheckDraft)
        asm.loadConstString(2, draftStrId)
        asm.jStrictNotEqual(1, 2, nextAfterDraft)
        asm.getGlobalObject(2)
        asm.getProp(3, 2, 4, draftsStrId) // r3 = ctx = globalThis.drafts
        asm.jmpFalse(3, lblRet)
        asm.getProp(4, 0, 5, valueId)
        asm.loadConstInt(5, 2)
        asm.jStrictNotEqual(4, 5, lblLoadDraft)
        asm.getProp(4, 3, 5, resetId)
        asm.jmpFalse(4, lblRet)
        asm.loadConstOp(OP_LOAD_CONST_UNDEFINED, 5)
        asm.call1(4, 4, 5)
        asm.jmp(lblRet)

        asm.bind(lblLoadDraft)
        asm.getProp(4, 0, 5, keyId)
        asm.jmpFalse(4, lblRet)
        extraHandlers.add(
            asm.emitSafeJsonParse(
                rDst = 4,
                rInput = 4,
                rTmp0 = 5,
                rTmp1 = 6,
                jsonStrId = jsonId,
                parseStrId = parseId,
                onError = lblRet,
            ),
        )
        asm.jmpFalse(4, lblRet)

        // ctx.setTextCaption(p.caption || "")
        asm.getProp(5, 3, 6, setTextCaptionId)
        asm.jmpFalse(5, lblAfterCaption)
        asm.getProp(6, 4, 7, captionId)
        asm.jmpTrue(6, lblCallSetCaption)
        asm.loadConstString(6, emptyStrId)
        asm.bind(lblCallSetCaption)
        asm.loadConstOp(OP_LOAD_CONST_UNDEFINED, 7)
        asm.call2(5, 5, 7, 6)

        asm.bind(lblAfterCaption)
        // ctx.setMediaToUpload(p)
        asm.getProp(5, 3, 6, setMediaToUploadId)
        asm.jmpFalse(5, lblAfterMedia)
        asm.loadConstOp(OP_LOAD_CONST_UNDEFINED, 7)
        asm.call2(5, 5, 7, 4)

        asm.bind(lblAfterMedia)
        // ctx.goToCaptureStage("POSTCAPTURE")
        asm.getProp(5, 3, 6, goToCaptureStageId)
        asm.jmpFalse(5, lblRet)
        asm.loadConstString(6, postcaptureId)
        asm.loadConstOp(OP_LOAD_CONST_UNDEFINED, 7)
        asm.call2(5, 5, 7, 6)
        asm.jmp(lblRet)

        // 5c. { type: "overlays", key: "<mergedJson|\"\">" } ->
        //     globalThis["overlay_items"] = event.key;
        //     const fn = globalThis["overlayItems"]; if (typeof fn === "function") fn();
        if (lblCheckOverlays != null) {
            asm.bind(lblCheckOverlays)
            asm.loadConstString(2, overlaysId!!)
            asm.jStrictNotEqual(1, 2, nextAfterOverlays)
            asm.getProp(3, 0, 4, keyId)
            asm.typeOf(4, 3)
            asm.loadConstString(5, stringWordId)
            asm.jStrictNotEqual(4, 5, lblRet)
            asm.getGlobalObject(2)
            asm.loadConstString(4, overlayItemsKeyId!!)
            asm.putByVal(2, 4, 3)
            asm.getProp(3, 2, 4, overlayItemsFnId!!)
            asm.typeOf(4, 3)
            asm.loadConstString(5, functionWordId)
            asm.jStrictNotEqual(4, 5, lblRet)
            asm.loadConstOp(OP_LOAD_CONST_UNDEFINED, 4)
            asm.call1(3, 3, 4)
            asm.jmp(lblRet)
        }

        // 5d. { type: "header", value: 0|1 } -> globalThis.layoutState?.header?.(Boolean(event.value))
        if (lblCheckHeader != null) {
            asm.bind(lblCheckHeader)
            asm.loadConstString(2, headerId!!)
            asm.jStrictNotEqual(1, 2, nextAfterHeader)
            asm.getGlobalObject(2)
            asm.getProp(3, 2, 4, layoutStateId!!)
            asm.jmpFalse(3, lblRet)
            asm.getProp(3, 3, 4, headerId)
            asm.typeOf(4, 3)
            asm.loadConstString(5, functionWordId)
            asm.jStrictNotEqual(4, 5, lblRet)
            asm.getProp(4, 0, 5, valueId)
            asm.emitByte(OP_NOT); asm.emitByte(4); asm.emitByte(4)
            asm.emitByte(OP_NOT); asm.emitByte(4); asm.emitByte(4)
            asm.loadConstOp(OP_LOAD_CONST_UNDEFINED, 5)
            asm.call2(3, 3, 5, 4)
            asm.jmp(lblRet)
        }

        // 5e. { type: "recipients", key: "<json|\"\">" } -> (globalThis.recipients ||= {}).preset = event.key
        if (lblCheckRecipients != null) {
            val lblHaveRecObj = asm.createLabel("cmdHaveRecObj")
            asm.bind(lblCheckRecipients)
            asm.loadConstString(2, recipientsId!!)
            asm.jStrictNotEqual(1, 2, nextAfterRecipients)
            asm.getProp(3, 0, 4, keyId)
            asm.typeOf(4, 3)
            asm.loadConstString(5, stringWordId)
            asm.jStrictNotEqual(4, 5, lblRet)
            asm.getGlobalObject(4)
            asm.getByVal(5, 4, 2)
            asm.jmpTrue(5, lblHaveRecObj)
            asm.newObject(5)
            asm.putByVal(4, 2, 5)
            asm.bind(lblHaveRecObj)
            asm.loadConstString(4, presetId!!)
            asm.putByVal(5, 4, 3)
            asm.jmp(lblRet)
        }

        // 5f. { type: "reactionEmoji", key: "<emoji>" } -> globalThis["RNFBConfigModule"]["reactionEmoji"] = event.key
        if (lblCheckReactionEmoji != null) {
            val lblEmojiCfgSet = asm.createLabel("cmdEmojiCfgSet")
            asm.bind(lblCheckReactionEmoji)
            asm.loadConstString(2, reactionEmojiId!!)
            asm.jStrictNotEqual(1, 2, nextAfterReactionEmoji)
            RNFBConfigGuardRewriter.emitLoadConfigObject(
                asm = asm,
                doc = doc,
                stringIds = stringIds,
                r0 = 2,
                r1 = 3,
                r2 = 4,
                onLoaded = lblEmojiCfgSet,
                onMissing = lblRet,
            )
            asm.bind(lblEmojiCfgSet)
            asm.getProp(4, 0, 2, keyId)
            asm.typeOf(2, 4)
            asm.loadConstString(5, stringWordId)
            asm.jStrictNotEqual(2, 5, lblRet)
            asm.jmpFalse(4, lblRet)
            asm.loadConstString(5, reactionEmojiId)
            asm.putByVal(3, 5, 4)
            asm.jmp(lblRet)
        }

        // 5g..5k. JSON state updates with monotonic globalThis["rev"] bump + filteredHistory / mode rev signals:
        //   "historyFilter" -> globalThis["filter"] = parse || {}
        //   "bookmarks"     -> globalThis["bookmarks"] = parse || {}
        //   "pill"          -> globalThis["pill"] = parse || {}
        //   "snapshots"     -> globalThis["snapshots"] = parse || []
        //   "saved"         -> globalThis["saved"] = parse || {} (non-Identifier: LoadConstString + PutByVal only)
        if (lblJsonRevNotify != null) {
            for (i in jsonUpdateSpecs.indices) {
                val spec = jsonUpdateSpecs[i]
                val nextLabel = if (i + 1 < jsonUpdateLabels.size) jsonUpdateLabels[i + 1] else lblFallbackCmds
                emitJsonGlobalUpdateBranch(
                    asm = asm,
                    spec = spec,
                    lblSelf = jsonUpdateLabels[i],
                    lblNext = nextLabel,
                    lblNotify = lblJsonRevNotify,
                    keyId = keyId,
                    stringWordId = stringWordId,
                    jsonId = jsonId,
                    parseId = parseId,
                    extraHandlers = extraHandlers,
                )
            }

            // Shared monotonic rev bump + filteredHistory?.(rev) + mode?.(rev) dispatch tail.
            val lblHaveRev = asm.createLabel("cmdJsonHaveRev")
            val lblAfterFilteredHistory = asm.createLabel("cmdAfterFilteredHistory")
            asm.bind(lblJsonRevNotify)
            asm.getGlobalObject(2)
            asm.loadConstString(4, revId!!)
            asm.getByVal(5, 2, 4)
            asm.jmpTrue(5, lblHaveRev)
            asm.loadConstInt(5, 0)
            asm.bind(lblHaveRev)
            asm.loadConstInt(6, 1)
            asm.add(5, 5, 6)
            asm.putByVal(2, 4, 5) // globalThis["rev"] = newRev

            emitGlobalRevCallbackCall(
                asm = asm,
                rGlobal = 2,
                rRev = 5,
                callbackNameId = filteredHistoryId!!,
                functionWordId = functionWordId,
                onSkip = lblAfterFilteredHistory,
            )
            asm.bind(lblAfterFilteredHistory)
            if (modeId != null) {
                asm.getGlobalObject(2)
                emitGlobalRevCallbackCall(
                    asm = asm,
                    rGlobal = 2,
                    rRev = 5,
                    callbackNameId = modeId,
                    functionWordId = functionWordId,
                    onSkip = lblRet,
                )
            }
            asm.jmp(lblRet)
        }

        // 6. Extensible Stage 3+ fallback: globalThis.commands?.[event.type]?.(event)
        asm.bind(lblFallbackCmds)
        asm.getGlobalObject(2)
        asm.getProp(2, 2, 3, commandsId)
        asm.jmpFalse(2, lblRet)
        asm.getByVal(3, 2, 1)
        asm.typeOf(4, 3)
        asm.loadConstString(5, functionWordId)
        asm.jStrictNotEqual(4, 5, lblRet)
        asm.loadConstOp(OP_LOAD_CONST_UNDEFINED, 2)
        asm.call2(2, 3, 2, 0)

        asm.bind(lblRet)
        asm.loadConstOp(OP_LOAD_CONST_UNDEFINED, 0)
        asm.ret(0)

        asm.bind(lblOrig)
        for (r in 0..2) {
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
            siteLabel = "${mutation.label}:handler",
            explicitExceptionHandlers = allHandlers,
        )
    }

    private class JsonGlobalUpdateSpec(
        val tag: String,
        val targetKeyId: Int,
        val fallbackIsArray: Boolean,
        val emitType: (reg: Int) -> Unit,
    )

    private fun emitJsonGlobalUpdateBranch(
        asm: HbcAssembler,
        spec: JsonGlobalUpdateSpec,
        lblSelf: HbcAssembler.Label,
        lblNext: HbcAssembler.Label,
        lblNotify: HbcAssembler.Label,
        keyId: Int,
        stringWordId: Int,
        jsonId: Int,
        parseId: Int,
        extraHandlers: MutableList<Triple<Int, Int, Int>>,
    ) {
        val lblEmpty = asm.createLabel("cmd${spec.tag}Empty")
        val lblStore = asm.createLabel("cmd${spec.tag}Store")
        asm.bind(lblSelf)
        spec.emitType(2)
        asm.jStrictNotEqual(1, 2, lblNext)

        asm.getProp(3, 0, 4, keyId)
        asm.jmpFalse(3, lblEmpty)
        asm.typeOf(4, 3)
        asm.loadConstString(5, stringWordId)
        asm.jStrictNotEqual(4, 5, lblEmpty)
        extraHandlers.add(
            asm.emitSafeJsonParse(
                rDst = 3,
                rInput = 3,
                rTmp0 = 4,
                rTmp1 = 5,
                jsonStrId = jsonId,
                parseStrId = parseId,
                onError = lblEmpty,
            ),
        )
        asm.jmpTrue(3, lblStore)

        asm.bind(lblEmpty)
        if (spec.fallbackIsArray) {
            asm.newArray(3, 0)
        } else {
            asm.newObject(3)
        }

        asm.bind(lblStore)
        asm.getGlobalObject(2)
        asm.loadConstString(4, spec.targetKeyId)
        asm.putByVal(2, 4, 3)
        asm.jmp(lblNotify)
    }

    private fun emitGlobalRevCallbackCall(
        asm: HbcAssembler,
        rGlobal: Int,
        rRev: Int,
        callbackNameId: Int,
        functionWordId: Int,
        onSkip: HbcAssembler.Label,
    ) {
        asm.loadConstString(4, callbackNameId)
        asm.getByVal(3, rGlobal, 4)
        asm.typeOf(4, 3)
        asm.loadConstString(6, functionWordId)
        asm.jStrictNotEqual(4, 6, onSkip)
        asm.loadConstOp(OP_LOAD_CONST_UNDEFINED, 4)
        asm.call2(3, 3, 4, rRev)
    }

    /**
     * Resolves and caches `VolumeKeyModule` onto `global["VolumeKeyModule"]` (trying Bridgeless
     * `__turboModuleProxy("VolumeKeyModule")` then Old Arch `nativeModuleProxy["VolumeKeyModule"]`).
     */
    private fun emitLookupVolumeKeyModule(
        asm: HbcAssembler,
        stringIds: Map<String, Int>,
        rMod: Int,
        rGlobal: Int,
        rProxy: Int,
        rKey: Int,
        includeNativeModules: Boolean,
        legacyUsesByVal: Boolean,
        onFound: HbcAssembler.Label,
        onMissing: HbcAssembler.Label,
    ) {
        val nativeModulesId = if (includeNativeModules) stringIds["NativeModules"] else null
        val turboId = stringIds["__turboModuleProxy"]
        val nativeProxyId = stringIds["nativeModuleProxy"]
        val volModId = stringIds.getValue("VolumeKeyModule")
        require(nativeModulesId != null || turboId != null || nativeProxyId != null) {
            "Bundle lacks NativeModules, '__turboModuleProxy', and 'nativeModuleProxy'."
        }

        val lblTryTurbo = asm.createLabel("vkTryTurbo")
        val lblTryLegacy = asm.createLabel("vkTryLegacy")

        if (nativeModulesId != null) {
            asm.getProp(rProxy, rGlobal, rKey, nativeModulesId)
            asm.jmpFalse(rProxy, lblTryTurbo)
            asm.getProp(rMod, rProxy, rKey, volModId)
            asm.jmpTrue(rMod, onFound)
        }
        asm.bind(lblTryTurbo)
        if (turboId != null) {
            val onTurboMiss = if (nativeProxyId != null) lblTryLegacy else onMissing
            asm.getProp(rProxy, rGlobal, rKey, turboId)
            asm.jmpFalse(rProxy, onTurboMiss)
            asm.loadConstString(rKey, volModId)
            asm.call2(rMod, rProxy, rGlobal, rKey)
            if (nativeProxyId != null) {
                asm.jmpTrue(rMod, onFound)
            } else {
                asm.jmpFalse(rMod, onMissing)
                asm.jmp(onFound)
            }
        }
        if (nativeProxyId != null) {
            asm.bind(lblTryLegacy)
            asm.getProp(rProxy, rGlobal, rKey, nativeProxyId)
            asm.jmpFalse(rProxy, onMissing)
            if (legacyUsesByVal) {
                asm.loadConstString(rKey, volModId)
                asm.getByVal(rMod, rProxy, rKey)
            } else {
                asm.getProp(rMod, rProxy, rKey, volModId)
            }
            asm.jmpTrue(rMod, onFound)
        }
        asm.jmp(onMissing)
    }

    private inline fun emitVolumeBridgeAddListener(
        asm: HbcAssembler,
        stringIds: Map<String, Int>,
        rMod: Int,
        rTmp0: Int,
        rTmp1: Int,
        rTmp2: Int,
        includeNativeModules: Boolean,
        emitPayload: () -> Unit,
    ) {
        val addListenerId = stringIds.getValue("addListener")
        val lblHaveMod = asm.createLabel("vbHaveMod")
        val lblDone = asm.createLabel("vbDone")

        asm.getGlobalObject(rTmp0)
        emitLookupVolumeKeyModule(
            asm = asm,
            stringIds = stringIds,
            rMod = rMod,
            rGlobal = rTmp0,
            rProxy = rTmp1,
            rKey = rTmp2,
            includeNativeModules = includeNativeModules,
            legacyUsesByVal = false,
            onFound = lblHaveMod,
            onMissing = lblDone,
        )

        asm.bind(lblHaveMod)
        asm.getProp(rTmp0, rMod, rTmp2, addListenerId)
        asm.jmpFalse(rTmp0, lblDone)
        emitPayload()
        asm.call2(rTmp2, rTmp0, rMod, rTmp1)

        asm.bind(lblDone)
    }

    /**
     * Resolves and caches `VolumeKeyModule` onto `global["VolumeKeyModule"]` (trying Bridgeless
     * `__turboModuleProxy("VolumeKeyModule")` then Old Arch `nativeModuleProxy["VolumeKeyModule"]`).
     */
    internal fun emitLoadVolumeKeyModule(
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
        val modNameId = stringIds.getValue("VolumeKeyModule")
        require(turboProxyId != null || legacyProxyId != null) {
            "Bundle lacks both '__turboModuleProxy' and 'nativeModuleProxy'."
        }

        val lblCacheMod = asm.createLabel("vkCacheMod")

        // Fast path: rMod = global["VolumeKeyModule"]; if (rMod) goto onLoaded
        asm.getGlobalObject(rTmp0)
        asm.loadConstString(rTmp1, modNameId)
        asm.getByVal(rMod, rTmp0, rTmp1)
        asm.jmpTrue(rMod, onLoaded)

        emitLookupVolumeKeyModule(
            asm = asm,
            stringIds = stringIds,
            rMod = rMod,
            rGlobal = rTmp0,
            rProxy = rMod,
            rKey = rTmp1,
            includeNativeModules = false,
            legacyUsesByVal = true,
            onFound = lblCacheMod,
            onMissing = onMissing,
        )

        asm.bind(lblCacheMod)
        asm.getGlobalObject(rTmp0)
        asm.loadConstString(rTmp1, modNameId)
        asm.putByVal(rTmp0, rTmp1, rMod)
        asm.jmp(onLoaded)
    }

    /**
     * Emits a fail-safe JS->Native bridge call:
     * `VolumeKeyModule.addListener(parts[0] + parts[1] + ...)` via `__turboModuleProxy` / `nativeModuleProxy`.
     */
    internal fun emitVolumeBridgeSignal(
        asm: HbcAssembler,
        stringIds: Map<String, Int>,
        rMod: Int,
        rTmp0: Int,
        rTmp1: Int,
        rTmp2: Int,
        parts: List<String>,
    ) {
        emitVolumeBridgeAddListener(
            asm = asm,
            stringIds = stringIds,
            rMod = rMod,
            rTmp0 = rTmp0,
            rTmp1 = rTmp1,
            rTmp2 = rTmp2,
            includeNativeModules = false,
        ) {
            asm.loadConstString(rTmp1, stringIds.getValue(parts[0]))
            for (i in 1 until parts.size) {
                asm.loadConstString(rTmp2, stringIds.getValue(parts[i]))
                asm.add(rTmp1, rTmp1, rTmp2)
            }
        }
    }

    /**
     * Emits `"locket:" + rTagStr + ":" + rPayloadStr` to `VolumeKeyModule.addListener(...)`,
     * checking `globalThis.NativeModules`, `__turboModuleProxy`, and `nativeModuleProxy`.
     * Preserves [rTagStr] and [rPayloadStr] across the call.
     */
    internal fun emitVolumeBridgeTaggedPayload(
        asm: HbcAssembler,
        stringIds: Map<String, Int>,
        rTagStr: Int,
        rPayloadStr: Int,
        rMod: Int,
        rTmp0: Int,
        rTmp1: Int,
        rTmp2: Int,
    ) {
        val locketWordId = stringIds.getValue("locket")
        val colonId = stringIds.getValue(":")

        emitVolumeBridgeAddListener(
            asm = asm,
            stringIds = stringIds,
            rMod = rMod,
            rTmp0 = rTmp0,
            rTmp1 = rTmp1,
            rTmp2 = rTmp2,
            includeNativeModules = true,
        ) {
            asm.loadConstString(rTmp1, locketWordId) // "locket" (StringKind::String — LoadConstString only)
            asm.loadConstString(rTmp2, colonId)
            asm.add(rTmp1, rTmp1, rTmp2)
            asm.add(rTmp1, rTmp1, rTagStr)
            asm.add(rTmp1, rTmp1, rTmp2)
            asm.add(rTmp1, rTmp1, rPayloadStr)
        }
    }
}
