// patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/shared/hermes/Wave5Stage1Rewriter.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Wave-5 Stage 1 Hermes rewriters (CommandChannel, AppChatLock, DefaultStartTab, SelfieScreenFlash)

package io.github.ryuuseiakira.locket.patches.shared.hermes

import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcDocument.Companion.FLAG_HAS_DEBUG_INFO
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcDocument.Companion.MAX_SMALL_FRAME_SIZE
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.CALL2_OUTGOING_SLOTS
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.CALL_HEADER_SLOTS
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_CALL1
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_CALL2
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_CALL3
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_COMPLETE_GENERATOR
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_CREATE_CLOSURE
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_CREATE_CLOSURE_LONG_INDEX
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_GET_BY_ID
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_GET_BY_ID_LONG
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_GET_BY_ID_SHORT
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_GET_ENVIRONMENT
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_JMP_LONG
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_CONST_INT
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_CONST_STRING
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_CONST_STRING_LONG_INDEX
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_CONST_TRUE
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_CONST_UINT8
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_CONST_UNDEFINED
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_FROM_ENVIRONMENT
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_FROM_ENVIRONMENT_L
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_NEW_ARRAY
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_PUT_BY_ID
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_PUT_BY_ID_LONG
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_PUT_NEW_OWN_BY_ID
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_PUT_NEW_OWN_BY_ID_LONG
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_PUT_NEW_OWN_BY_ID_SHORT
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_RESUME_GENERATOR
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_STRICT_EQ
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_STORE_TO_ENVIRONMENT
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_STORE_TO_ENVIRONMENT_L

/**
 * Hermes HBC v96 rewriters for Wave-5 Stage 1:
 * - [applyCommandChannel]: session-wide Native->JS command dispatcher mounted inside
 *   `MainNavigator`'s `AppState` `useEffect` (`fn#36103`) and handler (`fn#36102`) with direct
 *   `navigationRef` access, fully disjoint from `useVolumeKeys` (`VolumeZoomAndTimer`).
 * - [applyAppChatLock]: emits `locket:lock:chat` to `VolumeKeyModule.addListener` when entering
 *   `ConversationStack` in `HomeTabs` `focus` (`fn#49661`) or a deep-linked chat thread in
 *   `HomeTabs` (`fn#49659`).
 * - [applyDefaultStartTab]: redirects plain cold launcher starts to `ConversationStack` (Chat) via
 *   `HomeTabs` (`fn#49659`) `Navigator` `initialRouteName`, or to History via `Home`'s mount-only
 *   `useEffect([], ...)` (`fn#52261`) calling `scrollToHistory`.
 * - [applySelfieScreenFlash]: overrides `HomeFauxFlash` (`fn#54282`) `backgroundColor` with the
 *   configured tone hex from `RNFBConfigModule["fauxFlash"]`, and signals `locket:flash:1` /
 *   `locket:flash:0` around front-camera faux-flash capture (`fn#52301` / `fn#52304`).
 */
internal object Wave5Stage1Rewriter {

    private const val CALL3_OUTGOING_SLOTS = CALL_HEADER_SLOTS + 3 // 9 slots
    private const val OP_NOT: Byte = 0x0b
    private const val HISTORY_SCROLL_DELAY_MS = 120
    private const val MOMENTS_CHUNK_SIZE = 80
    private const val CONVERSATIONS_CHUNK_SIZE = 25

    // =========================================================================
    // 1. SESSION-WIDE NATIVE->JS COMMAND CHANNEL
    // =========================================================================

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
        require(!orig.overflowed) { "MainNavigator useEffect fn#${orig.index} uses overflowed header." }
        require((orig.flags and FLAG_HAS_DEBUG_INFO) == 0) { "MainNavigator useEffect fn#${orig.index} carries debug info." }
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
        require(!orig.overflowed) { "MainNavigator handler fn#${orig.index} uses overflowed header." }
        require((orig.flags and FLAG_HAS_DEBUG_INFO) == 0) { "MainNavigator handler fn#${orig.index} carries debug info." }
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
        val lblFallbackCmds = asm.createLabel("cmdFallback")
        val lblRet = asm.createLabel("cmdHandlerRet")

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
        asm.jStrictNotEqual(1, 2, lblCheckOverlays ?: lblCheckHeader ?: lblFallbackCmds)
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
            asm.jStrictNotEqual(1, 2, lblCheckHeader ?: lblFallbackCmds)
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
            asm.jStrictNotEqual(1, 2, lblFallbackCmds)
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

    // =========================================================================
    // 2. APP & CHAT BIOMETRIC LOCK (CHAT ROUTE ENTRY SIGNAL)
    // =========================================================================

    fun applyAppChatLock(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.AppChatLock,
    ): RelocationResult {
        val homeTabs = findHomeTabs(doc, stringIds)
        val sites = ArrayList<AppliedSite>(2)
        sites.addAll(patchHomeTabsFocusChatGuard(doc, stringIds, homeTabs, mutation).sites)
        sites.addAll(patchHomeTabsActiveChatGuard(doc, stringIds, homeTabs, mutation).sites)
        return RelocationResult(sites)
    }

    /**
     * Hooks `HomeTabs` `focus` listener (`fn#49661`) right after resolving `routes[index]?.name`
     * to emit `locket:lock:chat` whenever the user enters `ConversationStack`.
     */
    private fun patchHomeTabsFocusChatGuard(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        homeTabs: FunctionMeta,
        mutation: HermesMutation.AppChatLock,
    ): RelocationResult {
        val homeTabsCode = doc.copySlice(homeTabs.codeOffset, homeTabs.codeSize)
        val focusId = stringIds.getValue("focus")
        val logTabId = stringIds.getValue("logNavigationTabFocused")
        val nameId = stringIds.getValue("name")
        val convStackId = stringIds.getValue("ConversationStack")
        val homeId = stringIds.getValue("Home")

        // HomeTabs -> t4 (screenListeners factory, fn#49660) -> focus (fn#49661)
        val factoryCandidates = collectCreateClosureTargets(homeTabsCode).distinct().map { doc.readFunctionMeta(it) }
            .filter { fn -> HbcDecoder.containsAllStringRefs(doc, fn, listOf(focusId)) }
        require(factoryCandidates.size == 1) {
            "Expected 1 screenListeners factory closure in HomeTabs, found ${factoryCandidates.size}."
        }
        val factoryCode = doc.copySlice(factoryCandidates.single().codeOffset, factoryCandidates.single().codeSize)
        val focusCandidates = collectCreateClosureTargets(factoryCode).distinct().map { doc.readFunctionMeta(it) }
            .filter { fn -> HbcDecoder.containsAllStringRefs(doc, fn, listOf(logTabId, nameId)) }
        require(focusCandidates.size == 1) {
            "Expected 1 focus listener closure in HomeTabs screenListeners, found ${focusCandidates.size}."
        }
        val orig = focusCandidates.single()
        require(!orig.overflowed) { "HomeTabs focus fn#${orig.index} uses overflowed header." }
        require((orig.flags and FLAG_HAS_DEBUG_INFO) == 0) { "HomeTabs focus fn#${orig.index} carries debug info." }
        val origCode = doc.copySlice(orig.codeOffset, orig.codeSize)

        // Locate `GetByIdShort nameReg, ..., 'name'` -> insert trampoline immediately after it.
        var pos = 0
        var nameReg = -1
        var insertPc = -1
        while (pos < origCode.size) {
            val len = HbcOpcodes.stepInstruction(origCode, pos, origCode.size)
            val sid = readGetByIdStringId(origCode, pos)
            if (sid == nameId) {
                nameReg = origCode[pos + 1].toInt() and 0xff
                insertPc = pos + len
                break
            }
            pos += len
        }
        require(nameReg >= 0 && insertPc > 0) { "Could not locate route.name lookup in HomeTabs focus fn#${orig.index}." }

        val (s0, s1, s2, s3, newFrameSize) = allocateFreshScratchRegs(orig, origCode, count = 4, callSlots = CALL2_OUTGOING_SLOTS)

        val placeholderJmp = byteArrayOf(OP_JMP_LONG, 0, 0, 0, 0)
        val inserted = HbcRelocator.insertAndAdjustJumpsWithMap(
            origCode = origCode,
            insertOff = insertPc,
            insertedBlock = placeholderJmp,
            label = "${mutation.label}:focusTab",
        )
        val newBody = inserted.code
        val jmpSitePc = inserted.insertedAtPc
        val resumePc = inserted.origToNewPc.getValue(insertPc)

        val baseCache = maxOf(orig.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(newBody)) + 1
        val asm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = newBody.size + 320)
        asm.emitRaw(newBody)

        val trampStartPc = asm.pc
        val lblCheckHome = asm.createLabel("focusLockCheckHome")
        val lblBack = asm.createLabel("focusLockBack")
        asm.loadConstString(s0, convStackId)
        asm.jStrictNotEqual(nameReg, s0, lblCheckHome)
        emitVolumeBridgeSignal(
            asm = asm,
            doc = doc,
            stringIds = stringIds,
            rMod = s0,
            rTmp0 = s1,
            rTmp1 = s2,
            rTmp2 = s3,
            parts = listOf("locket", ":", "lock", ":", "chat"),
        )
        asm.jmp(lblBack)

        asm.bind(lblCheckHome)
        asm.loadConstString(s0, homeId)
        asm.jStrictNotEqual(nameReg, s0, lblBack)
        emitVolumeBridgeSignal(
            asm = asm,
            doc = doc,
            stringIds = stringIds,
            rMod = s0,
            rTmp0 = s1,
            rTmp1 = s2,
            rTmp2 = s3,
            parts = listOf("locket", ":", "lock", ":", "Home"),
        )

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
            siteLabel = "${mutation.label}:focusTab",
            exceptionHandlerMap = inserted.origToNewPc,
            exceptionHandlerEndMap = inserted.origEndToNewPc,
        )
    }

    /**
     * Hooks `HomeTabs` (`fn#49659`) right after computing the `isChatRoute` boolean (`r18`, covering
     * `Conversation`, `ConversationEmptyState`, `DraftConversation`, `GroupConversation`) so
     * deep-linked chat threads also trigger `locket:lock:chat` once per entry.
     */
    private fun patchHomeTabsActiveChatGuard(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        homeTabs: FunctionMeta,
        mutation: HermesMutation.AppChatLock,
    ): RelocationResult {
        val orig = doc.readFunctionMeta(homeTabs.index)
        require(!orig.overflowed) { "HomeTabs fn#${orig.index} uses overflowed header." }
        require((orig.flags and FLAG_HAS_DEBUG_INFO) == 0) { "HomeTabs fn#${orig.index} carries debug info." }
        val origCode = doc.copySlice(orig.codeOffset, orig.codeSize)

        val groupConvId = stringIds.getValue("GroupConversation")
        val lockWordId = stringIds.getValue("lock")

        // Find the first `LoadConstString ..., 'GroupConversation'` followed by `StrictEq isChatReg, ...`.
        var pos = 0
        var sawGroupConvStr = false
        var isChatReg = -1
        var insertPc = -1
        while (pos < origCode.size) {
            val op = origCode[pos]
            val len = HbcOpcodes.stepInstruction(origCode, pos, origCode.size)
            val strId = readLoadConstStringId(origCode, pos)
            if (strId == groupConvId && !sawGroupConvStr) {
                sawGroupConvStr = true
            } else if (sawGroupConvStr && op == OP_STRICT_EQ) {
                isChatReg = origCode[pos + 1].toInt() and 0xff
                insertPc = pos + len
                break
            }
            pos += len
        }
        require(isChatReg >= 0 && insertPc > 0) {
            "Could not locate GroupConversation StrictEq anchor in HomeTabs fn#${orig.index}."
        }

        val (s0, s1, s2, s3, newFrameSize) = allocateFreshScratchRegs(orig, origCode, count = 4, callSlots = CALL2_OUTGOING_SLOTS)

        val placeholderJmp = byteArrayOf(OP_JMP_LONG, 0, 0, 0, 0)
        val inserted = HbcRelocator.insertAndAdjustJumpsWithMap(
            origCode = origCode,
            insertOff = insertPc,
            insertedBlock = placeholderJmp,
            label = "${mutation.label}:chatRoute",
            redirectTargetsAtInsertOff = true,
        )
        val newBody = inserted.code
        val jmpSitePc = inserted.insertedAtPc
        val resumePc = inserted.origToNewPc.getValue(insertPc)

        val baseCache = maxOf(orig.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(newBody)) + 1
        val asm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = newBody.size + 360)
        asm.emitRaw(newBody)

        val trampStartPc = asm.pc
        val lblClearFlag = asm.createLabel("chatLockClear")
        val lblBack = asm.createLabel("chatLockBack")

        // Edge-triggered on globalThis["lock"] so re-renders inside an open chat don't spam native bridge,
        // and exiting a chat thread (1 -> 0) notifies native so Chat-only recents/cancel state stays accurate.
        asm.getGlobalObject(s0)
        asm.loadConstString(s1, lockWordId)
        asm.jmpFalse(isChatReg, lblClearFlag)
        asm.getByVal(s2, s0, s1)
        asm.jmpTrue(s2, lblBack)
        asm.loadConstInt(s2, 1)
        asm.putByVal(s0, s1, s2)
        emitVolumeBridgeSignal(
            asm = asm,
            doc = doc,
            stringIds = stringIds,
            rMod = s0,
            rTmp0 = s1,
            rTmp1 = s2,
            rTmp2 = s3,
            parts = listOf("locket", ":", "lock", ":", "1"),
        )
        asm.jmp(lblBack)

        asm.bind(lblClearFlag)
        asm.getByVal(s2, s0, s1)
        asm.jmpFalse(s2, lblBack)
        asm.loadConstInt(s2, 0)
        asm.putByVal(s0, s1, s2)
        emitVolumeBridgeSignal(
            asm = asm,
            doc = doc,
            stringIds = stringIds,
            rMod = s0,
            rTmp0 = s1,
            rTmp1 = s2,
            rTmp2 = s3,
            parts = listOf("locket", ":", "lock", ":", "0"),
        )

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
            siteLabel = "${mutation.label}:chatRoute",
            exceptionHandlerMap = inserted.origToNewPc,
            exceptionHandlerEndMap = inserted.origEndToNewPc,
        )
    }

    // =========================================================================
    // 3. DEFAULT START TAB (CAMERA / HISTORY / CHAT)
    // =========================================================================

    fun applyDefaultStartTab(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.DefaultStartTab,
    ): RelocationResult {
        val sites = ArrayList<AppliedSite>(2)
        sites.addAll(patchHomeTabsInitialRoute(doc, stringIds, mutation).sites)
        sites.addAll(patchHomeMountScrollToHistory(doc, stringIds, mutation).sites)
        return RelocationResult(sites)
    }

    /**
     * Hooks `HomeTabs` (`fn#49659`) right before `jsxs(Navigator, props)` so plain cold launcher
     * starts configured for `"chat"` set `props.initialRouteName = "ConversationStack"` once.
     */
    private fun patchHomeTabsInitialRoute(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.DefaultStartTab,
    ): RelocationResult {
        val orig = findHomeTabs(doc, stringIds)
        require(!orig.overflowed) { "HomeTabs fn#${orig.index} uses overflowed header." }
        require((orig.flags and FLAG_HAS_DEBUG_INFO) == 0) { "HomeTabs fn#${orig.index} carries debug info." }
        val origCode = doc.copySlice(orig.codeOffset, orig.codeSize)

        val tabBarId = stringIds.getValue("tabBar")
        val initialRouteKeyId = stringIds.getValue(mutation.configKey)
        val coldStartKeyId = stringIds.getValue(mutation.coldStartKey)
        val targetKeyId = stringIds.getValue(mutation.targetValueKey)
        val chatWordId = stringIds.getValue("chat")
        val initRouteNameId = stringIds.getValue("initialRouteName")
        val convStackId = stringIds.getValue("ConversationStack")

        // Find `PutById propsReg, ..., 'tabBar'` followed by `Call3 ..., ..., ..., ..., propsReg`.
        var pos = 0
        var propsReg = -1
        var insertPc = -1
        while (pos < origCode.size) {
            val op = origCode[pos]
            val len = HbcOpcodes.stepInstruction(origCode, pos, origCode.size)
            val putSid = readPutByIdStringId(origCode, pos)
            if (putSid == tabBarId) {
                propsReg = origCode[pos + 1].toInt() and 0xff
            } else if (propsReg >= 0 && op == OP_CALL3) {
                val arg1 = origCode[pos + 5].toInt() and 0xff
                if (arg1 == propsReg) {
                    insertPc = pos
                    break
                }
            }
            pos += len
        }
        require(propsReg >= 0 && insertPc > 0) {
            "Could not locate Navigator props Call3 anchor in HomeTabs fn#${orig.index}."
        }

        val (s0, s1, s2, s3, newFrameSize) = allocateFreshScratchRegs(orig, origCode, count = 4, callSlots = CALL2_OUTGOING_SLOTS)

        val placeholderJmp = byteArrayOf(OP_JMP_LONG, 0, 0, 0, 0)
        val inserted = HbcRelocator.insertAndAdjustJumpsWithMap(
            origCode = origCode,
            insertOff = insertPc,
            insertedBlock = placeholderJmp,
            label = "${mutation.label}:chatInitialRoute",
        )
        val newBody = inserted.code
        val jmpSitePc = inserted.insertedAtPc
        val resumePc = inserted.origToNewPc.getValue(insertPc)

        val baseCache = maxOf(orig.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(newBody)) + 1
        val asm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = newBody.size + 260)
        asm.emitRaw(newBody)

        val trampStartPc = asm.pc
        val lblCheck = asm.createLabel("startTabCheck")
        val lblBack = asm.createLabel("startTabBack")

        // 1. Feature enabled? (RNFBConfigModule.getConstants()[configKey] -> s1 holds constants map)
        RNFBConfigGuardRewriter.emitCachedConfigCheck(
            asm = asm,
            doc = doc,
            stringIds = stringIds,
            r0 = s0,
            r1 = s1,
            r2 = s2,
            configKeyId = initialRouteKeyId,
            onTrue = lblCheck,
            onFalse = lblBack,
        )

        asm.bind(lblCheck)
        // 2. Plain cold launcher start? (constants["coldStart"] === true)
        asm.loadConstString(s2, coldStartKeyId)
        asm.getByVal(s0, s1, s2)
        asm.jmpFalse(s0, lblBack)

        // 3. Target === "chat"?
        asm.loadConstString(s2, targetKeyId)
        asm.getByVal(s0, s1, s2)
        asm.loadConstString(s3, chatWordId)
        asm.jStrictNotEqual(s0, s3, lblBack)

        // 4. One-shot guard on globalThis["initialRoute"]
        asm.getGlobalObject(s0)
        asm.loadConstString(s2, initialRouteKeyId)
        asm.getByVal(s3, s0, s2)
        asm.jmpTrue(s3, lblBack)
        asm.loadConstOp(OP_LOAD_CONST_TRUE, s3)
        asm.putByVal(s0, s2, s3)

        // 5. Override props.initialRouteName = "ConversationStack"
        asm.loadConstString(s2, initRouteNameId)
        asm.loadConstString(s3, convStackId)
        asm.putByVal(propsReg, s2, s3)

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
            siteLabel = "${mutation.label}:chatInitialRoute",
            exceptionHandlerMap = inserted.origToNewPc,
            exceptionHandlerEndMap = inserted.origEndToNewPc,
        )
    }

    /**
     * Hooks `Home`'s unique mount-only `useEffect([], ...)` (`fn#52261`) so plain cold launcher
     * starts configured for `"history"` invoke `setTimeout(scrollToHistory, 120)` once on mount.
     */
    private fun patchHomeMountScrollToHistory(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.DefaultStartTab,
    ): RelocationResult {
        val home = RNFBConfigGuardRewriter.findUniqueTarget(
            doc = doc,
            stringIds = stringIds,
            functionName = "Home",
            requiredStrings = listOf("scrollToHistory", "HomeFauxFlash", "useCameraDevice"),
        )
        val homeCode = doc.copySlice(home.codeOffset, home.codeSize)
        val scrollToHistoryId = stringIds.getValue("scrollToHistory")
        val useEffectId = stringIds.getValue("useEffect")

        var scrollReg = -1
        var scrollEnvSlot = -1
        var sawUseEffect = false
        var lastClosureFnIdx = -1
        var mountEffectFnIdx = -1

        var pos = 0
        while (pos < homeCode.size) {
            val op = homeCode[pos]
            val len = HbcOpcodes.stepInstruction(homeCode, pos, homeCode.size)
            val se = HbcDecoder.decodeStoreEnv(homeCode, pos)
            val getSid = readGetByIdStringId(homeCode, pos)
            if (getSid == scrollToHistoryId && scrollReg < 0) {
                scrollReg = homeCode[pos + 1].toInt() and 0xff
            } else if (scrollReg >= 0 && scrollEnvSlot < 0 && se != null) {
                if (se.valReg == scrollReg) {
                    scrollEnvSlot = se.slot
                }
            }

            if (getSid == useEffectId) {
                sawUseEffect = true
                lastClosureFnIdx = -1
            } else if (sawUseEffect && (op == OP_CREATE_CLOSURE || op == OP_CREATE_CLOSURE_LONG_INDEX)) {
                lastClosureFnIdx = if (op == OP_CREATE_CLOSURE) {
                    HbcOpcodes.readU16Le(homeCode, pos + 3)
                } else {
                    HbcOpcodes.readI32Le(homeCode, pos + 3)
                }
            } else if (sawUseEffect && lastClosureFnIdx >= 0 && op == OP_NEW_ARRAY) {
                val sizeHint = HbcOpcodes.readU16Le(homeCode, pos + 2)
                if (sizeHint == 0) {
                    require(mountEffectFnIdx < 0) { "Found multiple empty-deps useEffect hooks in Home." }
                    mountEffectFnIdx = lastClosureFnIdx
                    sawUseEffect = false
                    lastClosureFnIdx = -1
                }
            } else if (sawUseEffect && op == OP_CALL3) {
                sawUseEffect = false
                lastClosureFnIdx = -1
            }
            pos += len
        }

        require(scrollEnvSlot >= 0) { "Could not resolve scrollToHistory env slot in Home fn#${home.index}." }
        require(mountEffectFnIdx >= 0) { "Could not locate mount-only useEffect([], ...) closure in Home fn#${home.index}." }

        val orig = doc.readFunctionMeta(mountEffectFnIdx)
        require(!orig.overflowed) { "Home mount useEffect fn#${orig.index} uses overflowed header." }
        require((orig.flags and FLAG_HAS_DEBUG_INFO) == 0) { "Home mount useEffect fn#${orig.index} carries debug info." }
        val origCode = doc.copySlice(orig.codeOffset, orig.codeSize)

        val initialRouteKeyId = stringIds.getValue(mutation.configKey)
        val coldStartKeyId = stringIds.getValue(mutation.coldStartKey)
        val targetKeyId = stringIds.getValue(mutation.targetValueKey)
        val historyWordId = stringIds.getValue("history")
        val setTimeoutId = stringIds.getValue("setTimeout")

        val newFrameSize = maxOf(orig.frameSize, 5 + CALL3_OUTGOING_SLOTS)
        require(newFrameSize <= MAX_SMALL_FRAME_SIZE) { "Home mount useEffect frameSize=$newFrameSize exceeds small header." }

        val baseCache = maxOf(orig.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(origCode)) + 1
        val asm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = origCode.size + 260)

        val lblCheck = asm.createLabel("histStartCheck")
        val lblOrig = asm.createLabel("histStartOrig")

        RNFBConfigGuardRewriter.emitCachedConfigCheck(
            asm = asm,
            doc = doc,
            stringIds = stringIds,
            r0 = 0,
            r1 = 1,
            r2 = 2,
            configKeyId = initialRouteKeyId,
            onTrue = lblCheck,
            onFalse = lblOrig,
        )

        asm.bind(lblCheck)
        asm.loadConstString(2, coldStartKeyId)
        asm.getByVal(0, 1, 2)
        asm.jmpFalse(0, lblOrig)

        asm.loadConstString(2, targetKeyId)
        asm.getByVal(0, 1, 2)
        asm.loadConstString(3, historyWordId)
        asm.jStrictNotEqual(0, 3, lblOrig)

        // One-shot guard on globalThis["initialRoute"]
        asm.getGlobalObject(0)
        asm.loadConstString(2, initialRouteKeyId)
        asm.getByVal(3, 0, 2)
        asm.jmpTrue(3, lblOrig)
        asm.loadConstOp(OP_LOAD_CONST_TRUE, 3)
        asm.putByVal(0, 2, 3)

        // setTimeout(env[0][scrollEnvSlot], 120)
        asm.getEnvironment(3, 0)
        asm.loadFromEnv(3, 3, scrollEnvSlot)
        asm.jmpFalse(3, lblOrig)
        asm.getProp(1, 0, 2, setTimeoutId)
        asm.jmpFalse(1, lblOrig)
        asm.loadConstOp(OP_LOAD_CONST_UNDEFINED, 2)
        asm.loadConstInt(4, HISTORY_SCROLL_DELAY_MS)
        asm.call3(0, 1, 2, 3, 4)

        asm.bind(lblOrig)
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
            siteLabel = "${mutation.label}:historyMount",
            exceptionHandlerDelta = prefixLen,
        )
    }

    // =========================================================================
    // 4. SELFIE SCREEN-FLASH BOOST (TONE COLOR + PEAK BRIGHTNESS SIGNALS)
    // =========================================================================

    fun applySelfieScreenFlash(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.SelfieScreenFlash,
    ): RelocationResult {
        val sites = ArrayList<AppliedSite>(4)
        sites.addAll(patchHomeFauxFlashTone(doc, stringIds, mutation).sites)
        sites.addAll(patchShowFauxFlashBypassExpoBrightness(doc, stringIds, mutation).sites)
        sites.addAll(patchFauxFlashStartSignal(doc, stringIds, mutation).sites)
        sites.addAll(patchFauxFlashEndSignal(doc, stringIds, mutation).sites)
        return RelocationResult(sites)
    }

    /**
     * Hooks `HomeFauxFlash` module init (`fn#54282`) right before `PutNewOwnByIdShort style, color, 'backgroundColor'`
     * to replace `WHITE` with the resolved hex color string from `RNFBConfigModule["fauxFlash"]`.
     */
    private fun patchHomeFauxFlashTone(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.SelfieScreenFlash,
    ): RelocationResult {
        val orig = RNFBConfigGuardRewriter.findUniqueTarget(
            doc = doc,
            stringIds = stringIds,
            functionName = "",
            requiredStrings = listOf("HomeFauxFlash", "fauxFlash", "WHITE", "backgroundColor", "StyleSheet"),
        )
        require(!orig.overflowed) { "HomeFauxFlash module fn#${orig.index} uses overflowed header." }
        require((orig.flags and FLAG_HAS_DEBUG_INFO) == 0) { "HomeFauxFlash module fn#${orig.index} carries debug info." }
        val origCode = doc.copySlice(orig.codeOffset, orig.codeSize)

        val whiteId = stringIds.getValue("WHITE")
        val bgColorId = stringIds.getValue("backgroundColor")
        val configKeyId = stringIds.getValue(mutation.configKey)
        val toneKeyId = stringIds.getValue(mutation.toneValueKey)
        val stringWordId = stringIds.getValue("string")

        var pos = 0
        var colorReg = -1
        var insertPc = -1
        while (pos < origCode.size) {
            val len = HbcOpcodes.stepInstruction(origCode, pos, origCode.size)
            val getSid = readGetByIdStringId(origCode, pos)
            if (getSid == whiteId) {
                colorReg = origCode[pos + 1].toInt() and 0xff
            }
            val putSid = readPutNewOwnByIdStringId(origCode, pos)
            if (putSid == bgColorId && colorReg >= 0) {
                val valReg = origCode[pos + 2].toInt() and 0xff
                if (valReg == colorReg) {
                    insertPc = pos
                    break
                }
            }
            pos += len
        }
        require(colorReg >= 0 && insertPc > 0) {
            "Could not locate backgroundColor: WHITE anchor in HomeFauxFlash module fn#${orig.index}."
        }

        val (s0, s1, s2, s3, newFrameSize) = allocateFreshScratchRegs(orig, origCode, count = 4, callSlots = CALL2_OUTGOING_SLOTS)

        val placeholderJmp = byteArrayOf(OP_JMP_LONG, 0, 0, 0, 0)
        val inserted = HbcRelocator.insertAndAdjustJumpsWithMap(
            origCode = origCode,
            insertOff = insertPc,
            insertedBlock = placeholderJmp,
            label = "${mutation.label}:tone",
        )
        val newBody = inserted.code
        val jmpSitePc = inserted.insertedAtPc
        val resumePc = inserted.origToNewPc.getValue(insertPc)

        val baseCache = maxOf(orig.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(newBody)) + 1
        val asm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = newBody.size + 220)
        asm.emitRaw(newBody)

        val trampStartPc = asm.pc
        val lblReadTone = asm.createLabel("flashReadTone")
        val lblBack = asm.createLabel("flashToneBack")

        RNFBConfigGuardRewriter.emitCachedConfigCheck(
            asm = asm,
            doc = doc,
            stringIds = stringIds,
            r0 = s0,
            r1 = s1,
            r2 = s2,
            configKeyId = configKeyId,
            onTrue = lblReadTone,
            onFalse = lblBack,
        )

        asm.bind(lblReadTone)
        asm.loadConstString(s2, toneKeyId)
        asm.getByVal(s0, s1, s2)
        asm.jmpFalse(s0, lblBack)
        asm.typeOf(s2, s0)
        asm.loadConstString(s3, stringWordId)
        asm.jStrictNotEqual(s2, s3, lblBack)
        asm.mov(colorReg, s0)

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
            siteLabel = "${mutation.label}:tone",
            exceptionHandlerMap = inserted.origToNewPc,
            exceptionHandlerEndMap = inserted.origEndToNewPc,
        )
    }

    /**
     * Hooks `showFauxFlash` (`fn#52273`) right before `Brightness.setBrightnessAsync(1)` to skip
     * stock `ExpoBrightness` when `SelfieScreenFlash` is active so `LocketScreenFlash` is the sole
     * authoritative brightness owner (preventing the dual-writer race that could capture `1.0f` as
     * `savedBrightness` and leave the screen stuck at max brightness).
     */
    private fun patchShowFauxFlashBypassExpoBrightness(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.SelfieScreenFlash,
    ): RelocationResult {
        val orig = RNFBConfigGuardRewriter.findUniqueTarget(
            doc = doc,
            stringIds = stringIds,
            functionName = "?anon_0_",
            requiredStrings = listOf("setBrightnessAsync", "set"),
        )
        require(!orig.overflowed) { "showFauxFlash generator fn#${orig.index} uses overflowed header." }
        require((orig.flags and FLAG_HAS_DEBUG_INFO) == 0) { "showFauxFlash generator fn#${orig.index} carries debug info." }
        val origCode = doc.copySlice(orig.codeOffset, orig.codeSize)
        val setBrightnessId = stringIds.getValue("setBrightnessAsync")
        val configKeyId = stringIds.getValue(mutation.configKey)

        var pos = 0
        var lastGetEnvPc = -1
        var insertPc = -1
        var sawSecondResume = false
        var resumeCount = 0
        var lastLoadUndefPc = -1
        var completePc = -1
        while (pos < origCode.size) {
            val op = origCode[pos]
            val len = HbcOpcodes.stepInstruction(origCode, pos, origCode.size)
            if (op == OP_GET_ENVIRONMENT) {
                lastGetEnvPc = pos
            } else if (insertPc < 0 && readGetByIdStringId(origCode, pos) == setBrightnessId && lastGetEnvPc >= 0) {
                insertPc = lastGetEnvPc
            }
            if (op == OP_RESUME_GENERATOR) {
                resumeCount++
                if (resumeCount >= 2) sawSecondResume = true
            } else if (sawSecondResume && op == OP_LOAD_CONST_UNDEFINED) {
                lastLoadUndefPc = pos
            } else if (sawSecondResume && op == OP_COMPLETE_GENERATOR && lastLoadUndefPc >= 0 && completePc < 0) {
                completePc = lastLoadUndefPc
            }
            pos += len
        }
        require(insertPc > 0 && completePc > insertPc) {
            "Could not locate setBrightnessAsync / CompleteGenerator anchors in showFauxFlash fn#${orig.index} (insert=$insertPc, complete=$completePc)."
        }

        val (s0, s1, s2, _, newFrameSize) = allocateFreshScratchRegs(orig, origCode, count = 4, callSlots = CALL2_OUTGOING_SLOTS)

        val placeholderJmp = byteArrayOf(OP_JMP_LONG, 0, 0, 0, 0)
        val inserted = HbcRelocator.insertAndAdjustJumpsWithMap(
            origCode = origCode,
            insertOff = insertPc,
            insertedBlock = placeholderJmp,
            label = "${mutation.label}:skipExpoBrightness",
        )
        val newBody = inserted.code
        val jmpSitePc = inserted.insertedAtPc
        val resumeOrigPc = inserted.origToNewPc.getValue(insertPc)
        val skipCompletePc = inserted.origToNewPc.getValue(completePc)

        val baseCache = maxOf(orig.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(newBody)) + 1
        val asm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = newBody.size + 180)
        asm.emitRaw(newBody)

        val trampStartPc = asm.pc
        val lblSkip = asm.createLabel("skipExpoBrightness")
        val lblOrig = asm.createLabel("runExpoBrightness")

        RNFBConfigGuardRewriter.emitCachedConfigCheck(
            asm = asm,
            doc = doc,
            stringIds = stringIds,
            r0 = s0,
            r1 = s1,
            r2 = s2,
            configKeyId = configKeyId,
            onTrue = lblSkip,
            onFalse = lblOrig,
        )

        asm.bind(lblSkip)
        val skipJmpPc = asm.pc
        asm.emitByte(OP_JMP_LONG)
        asm.emitI32Le(skipCompletePc - skipJmpPc)

        asm.bind(lblOrig)
        val origJmpPc = asm.pc
        asm.emitByte(OP_JMP_LONG)
        asm.emitI32Le(resumeOrigPc - origJmpPc)

        val finalCode = asm.finish()
        HbcOpcodes.writeU32Le(finalCode, jmpSitePc + 1, (trampStartPc - jmpSitePc).toLong() and 0xffffffffL)

        return HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = orig,
            newCode = finalCode,
            newFrameSize = newFrameSize,
            newHighestReadCacheIndex = maxOf(orig.highestReadCacheIndex, asm.highestReadCacheIndex),
            siteLabel = "${mutation.label}:skipExpoBrightness",
            exceptionHandlerMap = inserted.origToNewPc,
            exceptionHandlerEndMap = inserted.origEndToNewPc,
        )
    }

    /**
     * Hooks `Home` capture trigger (`fn#52301`):
     * 1. Emits `locket:flash:1` immediately BEFORE `showFauxFlash()` so native peak brightness
     *    ramps up as early as possible.
     * 2. Replaces stock `setTimeout(capture, 200)` with the configured warm-up settle delay from
     *    `RNFBConfigModule[settleDelayValueKey]` (clamped `200..1000`, default `500 ms`).
     * 3. Scales stock `setTimeout(restoreSystemBrightness, 800)` to `settleDelay + 1200 ms` so
     *    the fallback restore timer never cuts off brightness mid-capture.
     */
    private fun patchFauxFlashStartSignal(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.SelfieScreenFlash,
    ): RelocationResult {
        val orig = RNFBConfigGuardRewriter.findUniqueTarget(
            doc = doc,
            stringIds = stringIds,
            functionName = "?anon_0_",
            requiredStrings = listOf("capture_with_flash", "CAPTURE_BUTTON_SHOULD_RESET", "setTimeout"),
        )
        require(!orig.overflowed) { "Home flash-start generator fn#${orig.index} uses overflowed header." }
        require((orig.flags and FLAG_HAS_DEBUG_INFO) == 0) { "Home flash-start generator fn#${orig.index} carries debug info." }
        val origCode = doc.copySlice(orig.codeOffset, orig.codeSize)
        val captureWithFlashId = stringIds.getValue("capture_with_flash")
        val configKeyId = stringIds.getValue(mutation.configKey)
        val settleKeyId = stringIds.getValue(mutation.settleDelayValueKey)
        val numberWordId = stringIds.getValue("number")

        var pos = 0
        var sawStr = false
        var flashOnInsertPc = -1
        var sawShowCall = false
        var captureDelayInsertPc = -1
        var captureDelayReg = -1
        var restoreDelayInsertPc = -1
        var restoreDelayReg = -1
        while (pos < origCode.size) {
            val op = origCode[pos]
            val len = HbcOpcodes.stepInstruction(origCode, pos, origCode.size)
            if (readLoadConstStringId(origCode, pos) == captureWithFlashId) {
                sawStr = true
            } else if (sawStr && flashOnInsertPc < 0 && op == OP_CALL2) {
                // Immediately after startTrace('capture_with_flash'), BEFORE showFauxFlash().
                flashOnInsertPc = pos + len
            } else if (flashOnInsertPc > 0 && !sawShowCall && op == OP_CALL1) {
                sawShowCall = true
            } else if (sawShowCall && captureDelayInsertPc < 0 &&
                (op == OP_LOAD_CONST_UINT8 || op == OP_LOAD_CONST_INT)
            ) {
                val valNum = if (op == OP_LOAD_CONST_UINT8) origCode[pos + 2].toInt() and 0xff else HbcOpcodes.readI32Le(origCode, pos + 2)
                if (valNum == 200) {
                    captureDelayReg = origCode[pos + 1].toInt() and 0xff
                    captureDelayInsertPc = pos + len
                }
            } else if (captureDelayInsertPc > 0 && restoreDelayInsertPc < 0 &&
                (op == OP_LOAD_CONST_INT || op == OP_LOAD_CONST_UINT8)
            ) {
                val valNum = if (op == OP_LOAD_CONST_UINT8) origCode[pos + 2].toInt() and 0xff else HbcOpcodes.readI32Le(origCode, pos + 2)
                if (valNum == 800) {
                    restoreDelayReg = origCode[pos + 1].toInt() and 0xff
                    restoreDelayInsertPc = pos + len
                    break
                }
            }
            pos += len
        }
        require(flashOnInsertPc > 0 && captureDelayInsertPc > flashOnInsertPc && restoreDelayInsertPc > captureDelayInsertPc) {
            "Could not locate capture_with_flash / 200ms / 800ms timer anchors in fn#${orig.index} " +
                "(on=$flashOnInsertPc, cap=$captureDelayInsertPc, rst=$restoreDelayInsertPc)."
        }

        val maxExisting = maxReferencedReg(origCode, orig.frameSize)
        val s0 = maxExisting + 1
        val s1 = maxExisting + 2
        val s2 = maxExisting + 3
        val s3 = maxExisting + 4
        val sDelay = maxExisting + 5
        val outgoingSlots = maxOf(CALL3_OUTGOING_SLOTS, HbcOpcodes.maxFixedCallOutgoingSlots(origCode))
        val newFrameSize = maxOf(orig.frameSize, sDelay + 1 + outgoingSlots)
        require(newFrameSize <= MAX_SMALL_FRAME_SIZE) {
            "Expanded frameSize=$newFrameSize for fn#${orig.index} exceeds SmallFuncHeader limit ($MAX_SMALL_FRAME_SIZE)."
        }

        val placeholderJmp = byteArrayOf(OP_JMP_LONG, 0, 0, 0, 0)
        val multi = HbcRelocator.insertMultipleAndAdjustJumps(
            origCode = origCode,
            insertions = listOf(
                InsertionSite(flashOnInsertPc, placeholderJmp),
                InsertionSite(captureDelayInsertPc, placeholderJmp),
                InsertionSite(restoreDelayInsertPc, placeholderJmp),
            ),
            label = "${mutation.label}:flashOn",
        )

        val newBody = multi.code
        val jmp1Pc = multi.insertedAtPc.getValue(flashOnInsertPc)
        val resume1Pc = multi.origToNewPc.getValue(flashOnInsertPc)
        val jmp2Pc = multi.insertedAtPc.getValue(captureDelayInsertPc)
        val resume2Pc = multi.origToNewPc.getValue(captureDelayInsertPc)
        val jmp3Pc = multi.insertedAtPc.getValue(restoreDelayInsertPc)
        val resume3Pc = multi.origToNewPc.getValue(restoreDelayInsertPc)

        val baseCache = maxOf(orig.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(newBody)) + 1
        val asm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = newBody.size + 420)
        asm.emitRaw(newBody)

        // Trampoline 1: emit locket:flash:1 BEFORE showFauxFlash().
        val tramp1Pc = asm.pc
        emitVolumeBridgeSignal(
            asm = asm,
            doc = doc,
            stringIds = stringIds,
            rMod = s0,
            rTmp0 = s1,
            rTmp1 = s2,
            rTmp2 = s3,
            parts = listOf("locket", ":", "flash", ":", "1"),
        )
        val back1Pc = asm.pc
        asm.emitByte(OP_JMP_LONG)
        asm.emitI32Le(resume1Pc - back1Pc)

        // Trampoline 2: override 200ms pre-capture delay with RNFBConfigModule["brightness"] (default 500ms, clamped 200..1000).
        val tramp2Pc = asm.pc
        val lblOverrideDelay = asm.createLabel("sfOverrideDelay")
        val lblDefaultDelay = asm.createLabel("sfDefaultDelay")
        val lblClampMin = asm.createLabel("sfClampMin")
        val lblClampMax = asm.createLabel("sfClampMax")
        val lblApplyDelay = asm.createLabel("sfApplyDelay")
        val lblStockDelay = asm.createLabel("sfStockDelay")
        val lblDone2 = asm.createLabel("sfDelayDone")

        RNFBConfigGuardRewriter.emitCachedConfigCheck(
            asm = asm,
            doc = doc,
            stringIds = stringIds,
            r0 = s0,
            r1 = s1,
            r2 = s2,
            configKeyId = configKeyId,
            onTrue = lblOverrideDelay,
            onFalse = lblStockDelay,
        )

        asm.bind(lblOverrideDelay)
        asm.loadConstString(s2, settleKeyId)
        asm.getByVal(s0, s1, s2)
        asm.typeOf(s2, s0)
        asm.loadConstString(s3, numberWordId)
        asm.jStrictNotEqual(s2, s3, lblDefaultDelay)
        asm.loadConstInt(s2, 200)
        asm.jLess(s0, s2, lblClampMin)
        asm.loadConstInt(s2, 1000)
        asm.jGreater(s0, s2, lblClampMax)
        asm.jmp(lblApplyDelay)

        asm.bind(lblDefaultDelay)
        asm.loadConstInt(s0, 500)
        asm.jmp(lblApplyDelay)

        asm.bind(lblClampMin)
        asm.loadConstInt(s0, 200)
        asm.jmp(lblApplyDelay)

        asm.bind(lblClampMax)
        asm.loadConstInt(s0, 1000)

        asm.bind(lblApplyDelay)
        asm.mov(captureDelayReg, s0)
        asm.mov(sDelay, s0)
        asm.jmp(lblDone2)

        asm.bind(lblStockDelay)
        asm.mov(sDelay, captureDelayReg)

        asm.bind(lblDone2)
        val back2Pc = asm.pc
        asm.emitByte(OP_JMP_LONG)
        asm.emitI32Le(resume2Pc - back2Pc)

        // Trampoline 3: scale 800ms restore fallback timer to sDelay + 1200ms when active.
        val tramp3Pc = asm.pc
        val lblOverrideRestore = asm.createLabel("sfOverrideRestore")
        val lblDone3 = asm.createLabel("sfRestoreDone")

        RNFBConfigGuardRewriter.emitCachedConfigCheck(
            asm = asm,
            doc = doc,
            stringIds = stringIds,
            r0 = s0,
            r1 = s1,
            r2 = s2,
            configKeyId = configKeyId,
            onTrue = lblOverrideRestore,
            onFalse = lblDone3,
        )

        asm.bind(lblOverrideRestore)
        asm.loadConstInt(s0, 1200)
        asm.add(restoreDelayReg, sDelay, s0)

        asm.bind(lblDone3)
        val back3Pc = asm.pc
        asm.emitByte(OP_JMP_LONG)
        asm.emitI32Le(resume3Pc - back3Pc)

        val finalCode = asm.finish()
        HbcOpcodes.writeU32Le(finalCode, jmp1Pc + 1, (tramp1Pc - jmp1Pc).toLong() and 0xffffffffL)
        HbcOpcodes.writeU32Le(finalCode, jmp2Pc + 1, (tramp2Pc - jmp2Pc).toLong() and 0xffffffffL)
        HbcOpcodes.writeU32Le(finalCode, jmp3Pc + 1, (tramp3Pc - jmp3Pc).toLong() and 0xffffffffL)

        return HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = orig,
            newCode = finalCode,
            newFrameSize = newFrameSize,
            newHighestReadCacheIndex = maxOf(orig.highestReadCacheIndex, asm.highestReadCacheIndex),
            siteLabel = "${mutation.label}:flashOn",
            exceptionHandlerMap = multi.origToNewPc,
            exceptionHandlerEndMap = multi.origEndToNewPc,
        )
    }

    /**
     * Hooks `Home` flash-capture completion (`fn#52304`):
     * 1. Tightens stock `withDelay(500, withTiming(0, { duration: 650 }))` to `80 ms` hold + `250 ms`
     *    fade when `SelfieScreenFlash` is active so the white overlay clears promptly after capture.
     * 2. Emits `locket:flash:0` on BOTH normal completion and generator error/reject exit so peak
     *    brightness always restores immediately.
     */
    private fun patchFauxFlashEndSignal(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.SelfieScreenFlash,
    ): RelocationResult {
        val orig = RNFBConfigGuardRewriter.findUniqueTarget(
            doc = doc,
            stringIds = stringIds,
            functionName = "?anon_0_",
            requiredStrings = listOf("capture_with_flash", "withDelay", "withTiming", "capture-preview"),
        )
        require(!orig.overflowed) { "Home flash-end generator fn#${orig.index} uses overflowed header." }
        require((orig.flags and FLAG_HAS_DEBUG_INFO) == 0) { "Home flash-end generator fn#${orig.index} carries debug info." }
        val origCode = doc.copySlice(orig.codeOffset, orig.codeSize)
        val valueId = stringIds.getValue("value")
        val durationId = stringIds.getValue("duration")
        val configKeyId = stringIds.getValue(mutation.configKey)

        var pos = 0
        var resumeCount = 0
        var errorExitPc = -1
        var lastLoadIntPc = -1
        var lastLoadIntEndPc = -1
        var lastLoadIntReg = -1
        var lastLoadIntVal = -1
        var durationInsertPc = -1
        var durationReg = -1
        var delayInsertPc = -1
        var delayReg = -1
        var normalOffInsertPc = -1

        while (pos < origCode.size) {
            val op = origCode[pos]
            val len = HbcOpcodes.stepInstruction(origCode, pos, origCode.size)
            if (op == OP_RESUME_GENERATOR) {
                resumeCount++
            } else if (resumeCount == 2 && errorExitPc < 0) {
                val jmp = HbcDecoder.decodeJump(origCode, pos, origCode.size)
                if (jmp != null && origCode[jmp.targetRelPc] == OP_COMPLETE_GENERATOR) {
                    errorExitPc = jmp.targetRelPc
                }
            }
            if (op == OP_LOAD_CONST_INT) {
                lastLoadIntPc = pos
                lastLoadIntEndPc = pos + len
                lastLoadIntReg = origCode[pos + 1].toInt() and 0xff
                lastLoadIntVal = HbcOpcodes.readI32Le(origCode, pos + 2)
                if (durationInsertPc > 0 && delayInsertPc < 0 && lastLoadIntVal == 500) {
                    delayInsertPc = pos + len
                    delayReg = lastLoadIntReg
                }
            } else if (durationInsertPc < 0 && readPutNewOwnByIdStringId(origCode, pos) == durationId && lastLoadIntPc >= 0) {
                durationInsertPc = lastLoadIntEndPc
                durationReg = lastLoadIntReg
            } else if (normalOffInsertPc < 0 && readPutByIdStringId(origCode, pos) == valueId) {
                normalOffInsertPc = pos + len
            }
            pos += len
        }
        require(
            durationInsertPc > 0 && delayInsertPc > durationInsertPc &&
                normalOffInsertPc > delayInsertPc && errorExitPc > normalOffInsertPc,
        ) {
            "Could not locate fade/error anchors in fn#${orig.index} " +
                "(dur=$durationInsertPc, dly=$delayInsertPc, off=$normalOffInsertPc, err=$errorExitPc)."
        }

        val (s0, s1, s2, s3, newFrameSize) = allocateFreshScratchRegs(orig, origCode, count = 4, callSlots = CALL2_OUTGOING_SLOTS)

        val placeholderJmp = byteArrayOf(OP_JMP_LONG, 0, 0, 0, 0)
        val multi = HbcRelocator.insertMultipleAndAdjustJumps(
            origCode = origCode,
            insertions = listOf(
                InsertionSite(durationInsertPc, placeholderJmp),
                InsertionSite(delayInsertPc, placeholderJmp),
                InsertionSite(normalOffInsertPc, placeholderJmp),
                InsertionSite(errorExitPc, placeholderJmp, redirectTargetsAtInsertOff = true),
            ),
            label = "${mutation.label}:flashOff",
        )

        val newBody = multi.code
        val jmpDurPc = multi.insertedAtPc.getValue(durationInsertPc)
        val resumeDurPc = multi.origToNewPc.getValue(durationInsertPc)
        val jmpDelayPc = multi.insertedAtPc.getValue(delayInsertPc)
        val resumeDelayPc = multi.origToNewPc.getValue(delayInsertPc)
        val jmpOffPc = multi.insertedAtPc.getValue(normalOffInsertPc)
        val resumeOffPc = multi.origToNewPc.getValue(normalOffInsertPc)
        val jmpErrPc = multi.insertedAtPc.getValue(errorExitPc)
        val resumeErrPc = multi.origToNewPc.getValue(errorExitPc)

        val baseCache = maxOf(orig.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(newBody)) + 1
        val asm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = newBody.size + 420)
        asm.emitRaw(newBody)

        // Trampoline 1: withTiming duration 650ms -> 250ms when active.
        val trampDurPc = asm.pc
        val lblSetDur = asm.createLabel("sfSetFadeDur")
        val lblBackDur = asm.createLabel("sfBackFadeDur")
        RNFBConfigGuardRewriter.emitCachedConfigCheck(
            asm = asm, doc = doc, stringIds = stringIds,
            r0 = s0, r1 = s1, r2 = s2,
            configKeyId = configKeyId, onTrue = lblSetDur, onFalse = lblBackDur,
        )
        asm.bind(lblSetDur)
        asm.loadConstInt(durationReg, 250)
        asm.bind(lblBackDur)
        val backDurPc = asm.pc
        asm.emitByte(OP_JMP_LONG)
        asm.emitI32Le(resumeDurPc - backDurPc)

        // Trampoline 2: withDelay hold 500ms -> 80ms when active.
        val trampDelayPc = asm.pc
        val lblSetDelay = asm.createLabel("sfSetFadeDelay")
        val lblBackDelay = asm.createLabel("sfBackFadeDelay")
        RNFBConfigGuardRewriter.emitCachedConfigCheck(
            asm = asm, doc = doc, stringIds = stringIds,
            r0 = s0, r1 = s1, r2 = s2,
            configKeyId = configKeyId, onTrue = lblSetDelay, onFalse = lblBackDelay,
        )
        asm.bind(lblSetDelay)
        asm.loadConstInt(delayReg, 80)
        asm.bind(lblBackDelay)
        val backDelayPc = asm.pc
        asm.emitByte(OP_JMP_LONG)
        asm.emitI32Le(resumeDelayPc - backDelayPc)

        // Trampoline 3: emit locket:flash:0 on normal completion.
        val trampOffPc = asm.pc
        emitVolumeBridgeSignal(
            asm = asm, doc = doc, stringIds = stringIds,
            rMod = s0, rTmp0 = s1, rTmp1 = s2, rTmp2 = s3,
            parts = listOf("locket", ":", "flash", ":", "0"),
        )
        val backOffPc = asm.pc
        asm.emitByte(OP_JMP_LONG)
        asm.emitI32Le(resumeOffPc - backOffPc)

        // Trampoline 4: emit locket:flash:0 on error/reject exit before CompleteGenerator; Ret r1.
        val trampErrPc = asm.pc
        emitVolumeBridgeSignal(
            asm = asm, doc = doc, stringIds = stringIds,
            rMod = s0, rTmp0 = s1, rTmp1 = s2, rTmp2 = s3,
            parts = listOf("locket", ":", "flash", ":", "0"),
        )
        val backErrPc = asm.pc
        asm.emitByte(OP_JMP_LONG)
        asm.emitI32Le(resumeErrPc - backErrPc)

        val finalCode = asm.finish()
        HbcOpcodes.writeU32Le(finalCode, jmpDurPc + 1, (trampDurPc - jmpDurPc).toLong() and 0xffffffffL)
        HbcOpcodes.writeU32Le(finalCode, jmpDelayPc + 1, (trampDelayPc - jmpDelayPc).toLong() and 0xffffffffL)
        HbcOpcodes.writeU32Le(finalCode, jmpOffPc + 1, (trampOffPc - jmpOffPc).toLong() and 0xffffffffL)
        HbcOpcodes.writeU32Le(finalCode, jmpErrPc + 1, (trampErrPc - jmpErrPc).toLong() and 0xffffffffL)

        return HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = orig,
            newCode = finalCode,
            newFrameSize = newFrameSize,
            newHighestReadCacheIndex = maxOf(orig.highestReadCacheIndex, asm.highestReadCacheIndex),
            siteLabel = "${mutation.label}:flashOff",
            exceptionHandlerMap = multi.origToNewPc,
            exceptionHandlerEndMap = multi.origEndToNewPc,
        )
    }

    // =========================================================================
    // SHARED HELPERS
    // =========================================================================

    private fun findHomeTabs(doc: HbcDocument, stringIds: Map<String, Int>): FunctionMeta =
        RNFBConfigGuardRewriter.findUniqueTarget(
            doc = doc,
            stringIds = stringIds,
            functionName = "HomeTabs",
            requiredStrings = listOf("HomeTabsProvider", "ConversationStack", "Conversation", "GroupConversation"),
        )

    private data class ScratchQuad(
        val r0: Int,
        val r1: Int,
        val r2: Int,
        val r3: Int,
        val newFrameSize: Int,
    )

    /**
     * Allocates [count] = 4 guaranteed-dead fresh registers above the highest register referenced
     * anywhere in [origCode], expanding `frameSize` to accommodate outgoing call slots. This keeps
     * multi-mutation relocations on the same function (e.g. `HomeTabs`) 100% commutative.
     */
    private fun allocateFreshScratchRegs(
        orig: FunctionMeta,
        origCode: ByteArray,
        count: Int,
        callSlots: Int,
    ): ScratchQuad {
        require(count == 4)
        val maxExisting = maxReferencedReg(origCode, orig.frameSize)
        val base = maxExisting + 1
        val effectiveCallSlots = maxOf(callSlots, HbcOpcodes.maxFixedCallOutgoingSlots(origCode))
        val newFrameSize = maxOf(orig.frameSize, base + count + effectiveCallSlots)
        require(newFrameSize <= MAX_SMALL_FRAME_SIZE) {
            "Expanded frameSize=$newFrameSize for fn#${orig.index} exceeds SmallFuncHeader limit ($MAX_SMALL_FRAME_SIZE)."
        }
        return ScratchQuad(base, base + 1, base + 2, base + 3, newFrameSize)
    }

    /**
     * Scans every instruction in [origCode] to compute the exact highest register operand index
     * referenced anywhere in the function, preventing unnecessary `frameSize` inflation across
     * multi-pass relocations on shared functions (e.g. `HomeTabs`).
     */
    private fun maxReferencedReg(origCode: ByteArray, frameSize: Int): Int {
        var maxReg = -1
        var pos = 0
        while (pos < origCode.size) {
            val access = HbcOpcodes.instructionRegAccess(origCode, pos, origCode.size)
            for (r in access.writes) {
                if (r > maxReg) maxReg = r
            }
            for (r in access.reads) {
                if (r > maxReg) maxReg = r
            }
            pos += HbcOpcodes.stepInstruction(origCode, pos, origCode.size)
        }
        return if (maxReg >= 0) minOf(maxReg, (frameSize - 1).coerceAtLeast(0)) else (frameSize - 1).coerceAtLeast(0)
    }

    /**
     * Emits a fail-safe JS->Native bridge call:
     * `VolumeKeyModule.addListener(parts[0] + parts[1] + ...)` via `__turboModuleProxy` / `nativeModuleProxy`.
     */
    private fun emitVolumeBridgeSignal(
        asm: HbcAssembler,
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        rMod: Int,
        rTmp0: Int,
        rTmp1: Int,
        rTmp2: Int,
        parts: List<String>,
    ) {
        val turboId = stringIds["__turboModuleProxy"]
        val nativeProxyId = stringIds["nativeModuleProxy"]
        val volModId = stringIds.getValue("VolumeKeyModule")
        val addListenerId = stringIds.getValue("addListener")

        val lblHaveMod = asm.createLabel("vbHaveMod")
        val lblTryLegacy = asm.createLabel("vbTryLegacy")
        val lblDone = asm.createLabel("vbDone")

        asm.getGlobalObject(rTmp0)
        if (turboId != null) {
            asm.getProp(rTmp1, rTmp0, rTmp2, turboId)
            asm.jmpFalse(rTmp1, lblTryLegacy)
            asm.loadConstString(rTmp2, volModId)
            asm.call2(rMod, rTmp1, rTmp0, rTmp2)
            asm.jmpTrue(rMod, lblHaveMod)
        }
        asm.bind(lblTryLegacy)
        if (nativeProxyId != null) {
            asm.getProp(rTmp1, rTmp0, rTmp2, nativeProxyId)
            asm.jmpFalse(rTmp1, lblDone)
            asm.getProp(rMod, rTmp1, rTmp2, volModId)
            asm.jmpTrue(rMod, lblHaveMod)
        }
        asm.jmp(lblDone)

        asm.bind(lblHaveMod)
        asm.getProp(rTmp0, rMod, rTmp2, addListenerId)
        asm.jmpFalse(rTmp0, lblDone)
        asm.loadConstString(rTmp1, stringIds.getValue(parts[0]))
        for (i in 1 until parts.size) {
            asm.loadConstString(rTmp2, stringIds.getValue(parts[i]))
            asm.add(rTmp1, rTmp1, rTmp2)
        }
        asm.call2(rTmp2, rTmp0, rMod, rTmp1)

        asm.bind(lblDone)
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
        val nativeModulesId = stringIds["NativeModules"]
        val turboId = stringIds["__turboModuleProxy"]
        val nativeProxyId = stringIds["nativeModuleProxy"]
        val volModId = stringIds.getValue("VolumeKeyModule")
        val addListenerId = stringIds.getValue("addListener")
        val locketWordId = stringIds.getValue("locket")
        val colonId = stringIds.getValue(":")

        val lblTryTurbo = asm.createLabel("vbpTryTurbo")
        val lblTryLegacy = asm.createLabel("vbpTryLegacy")
        val lblHaveMod = asm.createLabel("vbpHaveMod")
        val lblDone = asm.createLabel("vbpDone")

        asm.getGlobalObject(rTmp0)
        if (nativeModulesId != null) {
            asm.getProp(rTmp1, rTmp0, rTmp2, nativeModulesId)
            asm.jmpFalse(rTmp1, lblTryTurbo)
            asm.getProp(rMod, rTmp1, rTmp2, volModId)
            asm.jmpTrue(rMod, lblHaveMod)
        }
        asm.bind(lblTryTurbo)
        if (turboId != null) {
            asm.getProp(rTmp1, rTmp0, rTmp2, turboId)
            asm.jmpFalse(rTmp1, lblTryLegacy)
            asm.loadConstString(rTmp2, volModId)
            asm.call2(rMod, rTmp1, rTmp0, rTmp2)
            asm.jmpTrue(rMod, lblHaveMod)
        }
        asm.bind(lblTryLegacy)
        if (nativeProxyId != null) {
            asm.getProp(rTmp1, rTmp0, rTmp2, nativeProxyId)
            asm.jmpFalse(rTmp1, lblDone)
            asm.getProp(rMod, rTmp1, rTmp2, volModId)
            asm.jmpTrue(rMod, lblHaveMod)
        }
        asm.jmp(lblDone)

        asm.bind(lblHaveMod)
        asm.getProp(rTmp0, rMod, rTmp2, addListenerId)
        asm.jmpFalse(rTmp0, lblDone)
        asm.loadConstString(rTmp1, locketWordId) // "locket" (StringKind::String — LoadConstString only)
        asm.loadConstString(rTmp2, colonId)
        asm.add(rTmp1, rTmp1, rTmp2)
        asm.add(rTmp1, rTmp1, rTagStr)
        asm.add(rTmp1, rTmp1, rTmp2)
        asm.add(rTmp1, rTmp1, rPayloadStr)
        asm.call2(rTmp2, rTmp0, rMod, rTmp1)

        asm.bind(lblDone)
    }

    private fun collectCreateClosureTargets(code: ByteArray): List<Int> {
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

    private fun hasLoadFromEnvSlot(code: ByteArray, envLevel: Int, targetSlot: Int): Boolean {
        var pos = 0
        var envReg = -1
        while (pos < code.size) {
            val op = code[pos]
            val len = HbcOpcodes.stepInstruction(code, pos, code.size)
            when (op) {
                OP_GET_ENVIRONMENT -> {
                    val dst = code[pos + 1].toInt() and 0xff
                    val lvl = code[pos + 2].toInt() and 0xff
                    if (lvl == envLevel) envReg = dst
                }
                OP_LOAD_FROM_ENVIRONMENT -> {
                    val env = code[pos + 2].toInt() and 0xff
                    val slot = code[pos + 3].toInt() and 0xff
                    if (env == envReg && slot == targetSlot) return true
                }
                OP_LOAD_FROM_ENVIRONMENT_L -> {
                    val env = code[pos + 2].toInt() and 0xff
                    val slot = HbcOpcodes.readU16Le(code, pos + 3)
                    if (env == envReg && slot == targetSlot) return true
                }
            }
            pos += len
        }
        return false
    }

    private fun findEnvSlotBeforeGetById(code: ByteArray, envLevel: Int, targetStringId: Int): Int {
        var pos = 0
        var envReg = -1
        var lastReg = -1
        var lastSlot = -1
        while (pos < code.size) {
            val op = code[pos]
            val len = HbcOpcodes.stepInstruction(code, pos, code.size)
            when (op) {
                OP_GET_ENVIRONMENT -> {
                    val dst = code[pos + 1].toInt() and 0xff
                    val lvl = code[pos + 2].toInt() and 0xff
                    if (lvl == envLevel) envReg = dst
                }
                OP_LOAD_FROM_ENVIRONMENT -> {
                    val dst = code[pos + 1].toInt() and 0xff
                    val env = code[pos + 2].toInt() and 0xff
                    if (env == envReg) {
                        lastReg = dst
                        lastSlot = code[pos + 3].toInt() and 0xff
                    }
                }
                OP_LOAD_FROM_ENVIRONMENT_L -> {
                    val dst = code[pos + 1].toInt() and 0xff
                    val env = code[pos + 2].toInt() and 0xff
                    if (env == envReg) {
                        lastReg = dst
                        lastSlot = HbcOpcodes.readU16Le(code, pos + 3)
                    }
                }
            }
            val sid = readGetByIdStringId(code, pos)
            if (sid == targetStringId && (code[pos + 2].toInt() and 0xff) == lastReg && lastSlot >= 0) {
                return lastSlot
            }
            pos += len
        }
        return -1
    }

    private fun readStoreEnvSlot(code: ByteArray, pos: Int): Int =
        HbcDecoder.decodeStoreEnv(code, pos)?.slot ?: -1

    private fun readStoreEnvValueReg(code: ByteArray, pos: Int): Int =
        HbcDecoder.decodeStoreEnv(code, pos)?.valReg ?: -1

    private fun readLoadConstStringId(code: ByteArray, pos: Int): Int? = when (code[pos]) {
        OP_LOAD_CONST_STRING -> HbcOpcodes.readU16Le(code, pos + 2)
        OP_LOAD_CONST_STRING_LONG_INDEX -> HbcOpcodes.readI32Le(code, pos + 2)
        else -> null
    }

    private fun readGetByIdStringId(code: ByteArray, pos: Int): Int? = when (code[pos]) {
        OP_GET_BY_ID_SHORT -> code[pos + 4].toInt() and 0xff
        OP_GET_BY_ID -> HbcOpcodes.readU16Le(code, pos + 4)
        OP_GET_BY_ID_LONG -> HbcOpcodes.readI32Le(code, pos + 4)
        else -> null
    }

    private fun readPutByIdStringId(code: ByteArray, pos: Int): Int? = when (code[pos]) {
        OP_PUT_BY_ID -> HbcOpcodes.readU16Le(code, pos + 4)
        OP_PUT_BY_ID_LONG -> HbcOpcodes.readI32Le(code, pos + 4)
        else -> null
    }

    private fun readPutNewOwnByIdStringId(code: ByteArray, pos: Int): Int? = when (code[pos]) {
        OP_PUT_NEW_OWN_BY_ID_SHORT -> code[pos + 3].toInt() and 0xff
        OP_PUT_NEW_OWN_BY_ID -> HbcOpcodes.readU16Le(code, pos + 3)
        OP_PUT_NEW_OWN_BY_ID_LONG -> HbcOpcodes.readI32Le(code, pos + 3)
        else -> null
    }
}
