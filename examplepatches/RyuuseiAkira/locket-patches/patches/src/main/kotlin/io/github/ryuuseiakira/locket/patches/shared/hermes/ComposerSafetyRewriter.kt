// patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/shared/hermes/ComposerSafetyRewriter.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Composer recipient presets & 2-tap Send confirmation guard

package io.github.ryuuseiakira.locket.patches.shared.hermes

import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcDocument.Companion.FLAG_HAS_DEBUG_INFO
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcDocument.Companion.MAX_SMALL_FRAME_SIZE
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.CALL2_OUTGOING_SLOTS
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.CALL3_OUTGOING_SLOTS
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_CALL1
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_CALL3
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_CATCH
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_COMPLETE_GENERATOR
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_GET_ENVIRONMENT
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_JMP_LONG
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_JSTRICT_NOT_EQUAL
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_JSTRICT_NOT_EQUAL_LONG
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_CONST_NULL
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_CONST_UNDEFINED
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_RET
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcRewriterUtils.extractCaptureStageEnvSlot
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcRewriterUtils.findEnvSlotBeforeGetById
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcRewriterUtils.requireSmallMutableFn

/**
 * Hermes HBC v96 rewriter for QoL composer safety & recipient memory:
 *
 * - [applyRememberRecipients]: patches `HomeFriendsList` `t2` (stage `useEffect`) to mirror state
 *   onto `globalThis.recipients`, restore remembered/preset recipients on transition into
 *   `POSTCAPTURE`, and record sent recipients on transition into `SENDING`, plus `HomeFriendsList`
 *   `t6` (recipient tap handler) to reset `globalThis.confirm = 0` on selection changes.
 * - [applyConfirmBeforeSend]: patches `handleOptimisticSend` (`?anon_0_`) at `+0060` (before
 *   `finish("send_intended")` and strictly outside `EH#0`) while keeping `frameSize == 24`
 *   unchanged for `Construct` stack-top safety, calling `resetCaptureButton()` on cancel so
 *   Reanimated's Send checkmark resets immediately.
 */
internal object ComposerSafetyRewriter {

    private const val CONFIRM_WINDOW_MS = 3000

    fun applyRememberRecipients(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.RememberRecipients,
    ): RelocationResult {
        val hfl = RNFBConfigGuardRewriter.findUniqueTarget(
            doc = doc,
            stringIds = stringIds,
            functionName = "HomeFriendsList",
            requiredStrings = listOf(
                "selectedFriends",
                "setSelectedFriends",
                "selectedGroupId",
                "setSelectedGroupId",
                "useCaptureStage",
            ),
        )
        val hflCode = doc.copySlice(hfl.codeOffset, hfl.codeSize)
        val propSlots = extractHomeFriendsListSlots(hflCode, stringIds)

        val t2NameId = stringIds.getValue("t2")
        val t6NameId = stringIds.getValue("t6")
        val t2Req = listOf(
            stringIds.getValue("HomeCaptureStage"),
            stringIds.getValue("PRECAPTURE"),
            stringIds.getValue("scrollToOffset"),
        )
        val t6Req = listOf(
            stringIds.getValue("scrollToIndex"),
            stringIds.getValue("viewPosition"),
            stringIds.getValue("has"),
        )

        var t2Meta: FunctionMeta? = null
        var t6Meta: FunctionMeta? = null
        for (childIdx in HbcRewriterUtils.collectClosures(hflCode, generatorsOnly = false)) {
            val child = doc.readFunctionMeta(childIdx)
            if (child.nameId == t2NameId && HbcDecoder.containsAllStringRefs(doc, child, t2Req)) {
                require(t2Meta == null) { "Ambiguous HomeFriendsList t2 closure (fn#${t2Meta!!.index}, fn#${child.index})." }
                t2Meta = child
            } else if (child.nameId == t6NameId && HbcDecoder.containsAllStringRefs(doc, child, t6Req)) {
                require(t6Meta == null) { "Ambiguous HomeFriendsList t6 closure (fn#${t6Meta!!.index}, fn#${child.index})." }
                t6Meta = child
            }
        }
        val t2 = requireNotNull(t2Meta) { "Could not locate HomeFriendsList t2 captureStage effect closure." }
        val t6 = requireNotNull(t6Meta) { "Could not locate HomeFriendsList t6 selection handler closure." }

        val sites = ArrayList<AppliedSite>(2)
        sites.addAll(patchHomeFriendsListEffect(doc, stringIds, t2, propSlots, mutation).sites)
        sites.addAll(patchHomeFriendsListTapHandler(doc, stringIds, t6, mutation).sites)
        return RelocationResult(sites)
    }

    private data class HomeFriendsListSlots(
        val selectedFriendsSlot: Int,
        val setSelectedFriendsSlot: Int,
        val selectedGroupIdSlot: Int,
        val setSelectedGroupIdSlot: Int,
    )

    private fun extractHomeFriendsListSlots(
        code: ByteArray,
        stringIds: Map<String, Int>,
    ): HomeFriendsListSlots {
        val sfId = stringIds.getValue("selectedFriends")
        val setSfId = stringIds.getValue("setSelectedFriends")
        val sgId = stringIds.getValue("selectedGroupId")
        val setSgId = stringIds.getValue("setSelectedGroupId")

        var sfReg = -1
        var setSfReg = -1
        var sgReg = -1
        var setSgReg = -1

        var sfSlot = -1
        var setSfSlot = -1
        var sgSlot = -1
        var setSgSlot = -1

        var pos = 0
        while (pos < code.size) {
            val len = HbcOpcodes.stepInstruction(code, pos, code.size)
            val get = HbcDecoder.decodeGetById(code, pos, code.size)
            if (get != null) {
                when (get.stringId) {
                    sfId -> if (sfReg < 0) sfReg = get.dstReg
                    setSfId -> if (setSfReg < 0) setSfReg = get.dstReg
                    sgId -> if (sgReg < 0) sgReg = get.dstReg
                    setSgId -> if (setSgReg < 0) setSgReg = get.dstReg
                }
            }
            val store = HbcDecoder.decodeStoreEnv(code, pos, code.size)
            if (store != null) {
                if (sfSlot < 0 && store.valReg == sfReg) sfSlot = store.slot
                if (setSfSlot < 0 && store.valReg == setSfReg) setSfSlot = store.slot
                if (sgSlot < 0 && store.valReg == sgReg) sgSlot = store.slot
                if (setSgSlot < 0 && store.valReg == setSgReg) setSgSlot = store.slot
            }
            pos += len
        }

        require(sfSlot >= 0 && setSfSlot >= 0 && sgSlot >= 0 && setSgSlot >= 0) {
            "Could not resolve HomeFriendsList env slots (sf=$sfSlot, setSf=$setSfSlot, sg=$sgSlot, setSg=$setSgSlot)."
        }
        return HomeFriendsListSlots(sfSlot, setSfSlot, sgSlot, setSgSlot)
    }

    private fun patchHomeFriendsListEffect(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        orig: FunctionMeta,
        slots: HomeFriendsListSlots,
        mutation: HermesMutation.RememberRecipients,
    ): RelocationResult {
        val origCode = doc.copySlice(orig.codeOffset, orig.codeSize)
        requireSmallMutableFn(orig, "HomeFriendsList.t2", rejectStackTopCalls = true, code = origCode)

        val homeCaptureStageId = stringIds.getValue("HomeCaptureStage")
        val precaptureId = stringIds.getValue("PRECAPTURE")
        val postcaptureId = stringIds.getValue("POSTCAPTURE")
        val sendingId = stringIds.getValue("SENDING")
        val selectedFriendsId = stringIds.getValue("selectedFriends")
        val setSelectedFriendsId = stringIds.getValue("setSelectedFriends")
        val selectedGroupIdId = stringIds.getValue("selectedGroupId")
        val setSelectedGroupIdId = stringIds.getValue("setSelectedGroupId")
        val recipientsId = stringIds.getValue("recipients")
        val presetId = stringIds.getValue("preset")
        val confirmId = stringIds.getValue("confirm")
        val friendsId = stringIds.getValue("friends")
        val groupIdId = stringIds.getValue("groupId")
        val jsonId = stringIds.getValue("JSON")
        val parseId = stringIds.getValue("parse")
        val stringifyId = stringIds.getValue("stringify")
        val arrayId = stringIds.getValue("Array")
        val isArrayId = stringIds.getValue("isArray")
        val stringWordId = stringIds.getValue("string")
        val objectWordId = stringIds.getValue("object")
        val lengthId = stringIds.getValue("length")
        val configKeyId = stringIds.getValue(mutation.configKey)
        val payloadKeyId = stringIds.getValue(mutation.payloadKey)

        val captureStageSlot = extractCaptureStageEnvSlot(origCode, precaptureId)
        require(captureStageSlot >= 0) { "Could not resolve captureStage env slot in HomeFriendsList.t2 fn#${orig.index}." }
        val stageModEnvSlot = findEnvSlotBeforeGetById(origCode, envLevel = 1, targetStringId = homeCaptureStageId)
        require(stageModEnvSlot >= 0) { "Could not resolve HomeCaptureStage module env slot in HomeFriendsList.t2 fn#${orig.index}." }

        // Uses r0..r11 (12 locals) + Call2/Call3 outgoing slots <= 21 <= 127.
        val newFrameSize = maxOf(
            orig.frameSize,
            12 + maxOf(CALL3_OUTGOING_SLOTS, HbcOpcodes.maxFixedCallOutgoingSlots(origCode)),
        )
        require(newFrameSize <= MAX_SMALL_FRAME_SIZE) {
            "HomeFriendsList.t2 expanded frameSize=$newFrameSize exceeds $MAX_SMALL_FRAME_SIZE."
        }

        val baseCache = maxOf(orig.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(origCode)) + 1
        val asm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = origCode.size + 640)
        val extraHandlers = ArrayList<Triple<Int, Int, Int>>(1)

        val lblHaveRec = asm.createLabel("recHaveObj")
        val lblPostCfg = asm.createLabel("recPostCfg")
        val lblHaveRaw = asm.createLabel("recHaveRaw")
        val lblTryFriends = asm.createLabel("recTryFriends")
        val lblCheckSending = asm.createLabel("recCheckSending")
        val lblSendCfg = asm.createLabel("recSendCfg")
        val lblOrig = asm.createLabel("recOrig")

        // r0 = HomeFriendsList env(0), r1 = globalThis, r2 = globalThis.recipients ||= {}
        asm.getEnvironment(0, 0)
        asm.getGlobalObject(1)
        asm.loadConstString(3, recipientsId)
        asm.getByVal(2, 1, 3)
        asm.jmpTrue(2, lblHaveRec)
        asm.newObject(2)
        asm.putByVal(1, 3, 2)
        asm.bind(lblHaveRec)

        // Mirror current props & setters onto globalThis.recipients.
        asm.loadFromEnv(3, 0, slots.selectedFriendsSlot)
        asm.loadConstString(4, selectedFriendsId)
        asm.putByVal(2, 4, 3)
        asm.loadFromEnv(3, 0, slots.setSelectedFriendsSlot)
        asm.loadConstString(4, setSelectedFriendsId)
        asm.putByVal(2, 4, 3)
        asm.loadFromEnv(3, 0, slots.selectedGroupIdSlot)
        asm.loadConstString(4, selectedGroupIdId)
        asm.putByVal(2, 4, 3)
        asm.loadFromEnv(3, 0, slots.setSelectedGroupIdSlot)
        asm.loadConstString(4, setSelectedGroupIdId)
        asm.putByVal(2, 4, 3)

        // Track last stage on rec["HomeCaptureStage"]; act only on transitions.
        asm.loadFromEnv(3, 0, captureStageSlot) // r3 = current captureStage
        asm.loadConstString(5, homeCaptureStageId)
        asm.getByVal(4, 2, 5) // r4 = prevStage
        asm.putByVal(2, 5, 3) // rec["HomeCaptureStage"] = current stage
        asm.jStrictEqual(3, 4, lblOrig)

        // Any captureStage transition invalidates any pending 2-tap send confirmation window.
        asm.loadConstString(6, confirmId)
        asm.loadConstInt(7, 0)
        asm.putByVal(1, 6, 7)

        // r5 = HomeCaptureStage enum object
        asm.getEnvironment(6, 1)
        asm.loadFromEnv(6, 6, stageModEnvSlot)
        asm.jmpFalse(6, lblOrig)
        asm.getProp(5, 6, 7, homeCaptureStageId)
        asm.jmpFalse(5, lblOrig)

        // Case 1: Transition into POSTCAPTURE (excluding SENDING -> POSTCAPTURE error retry)
        asm.getProp(6, 5, 7, postcaptureId)
        asm.jStrictNotEqual(3, 6, lblCheckSending)
        asm.getProp(6, 5, 7, sendingId)
        asm.jStrictEqual(4, 6, lblOrig)

        RNFBConfigGuardRewriter.emitLoadConfigObject(
            asm = asm,
            doc = doc,
            stringIds = stringIds,
            r0 = 6,
            r1 = 7,
            r2 = 8,
            onLoaded = lblPostCfg,
            onMissing = lblOrig,
        )
        asm.bind(lblPostCfg)
        asm.loadConstString(6, configKeyId)
        asm.getByVal(8, 7, 6)
        asm.jmpFalse(8, lblOrig)

        // Prefer live-pushed rec.preset (when typeof === "string"), else startup RNFBConfigModule[payloadKey].
        asm.loadConstString(8, presetId)
        asm.getByVal(6, 2, 8)
        asm.typeOf(8, 6)
        asm.loadConstString(9, stringWordId)
        asm.jStrictEqual(8, 9, lblHaveRaw)

        asm.loadConstString(8, payloadKeyId)
        asm.getByVal(6, 7, 8)
        asm.typeOf(8, 6)
        asm.loadConstString(9, stringWordId)
        asm.jStrictNotEqual(8, 9, lblOrig)

        asm.bind(lblHaveRaw)
        asm.jmpFalse(6, lblOrig)

        extraHandlers.add(
            asm.emitSafeJsonParse(
                rDst = 6,
                rInput = 6,
                rTmp0 = 7,
                rTmp1 = 8,
                jsonStrId = jsonId,
                parseStrId = parseId,
                onError = lblOrig,
            ),
        )
        asm.jmpFalse(6, lblOrig)
        asm.typeOf(7, 6)
        asm.loadConstString(8, objectWordId)
        asm.jStrictNotEqual(7, 8, lblOrig)

        // If parsed.groupId is a non-empty string -> setSelectedGroupId(gid); setSelectedFriends([])
        asm.loadConstString(8, groupIdId)
        asm.getByVal(7, 6, 8)
        asm.jmpFalse(7, lblTryFriends)
        asm.typeOf(8, 7)
        asm.loadConstString(9, stringWordId)
        asm.jStrictNotEqual(8, 9, lblTryFriends)

        asm.loadFromEnv(8, 0, slots.setSelectedGroupIdSlot)
        asm.jmpFalse(8, lblOrig)
        asm.loadConstOp(OP_LOAD_CONST_UNDEFINED, 9)
        asm.call2(8, 8, 9, 7)
        asm.loadFromEnv(8, 0, slots.setSelectedFriendsSlot)
        asm.jmpFalse(8, lblOrig)
        asm.newArray(7, 0)
        asm.call2(8, 8, 9, 7)
        asm.jmp(lblOrig)

        // Else if Array.isArray(parsed.friends) && parsed.friends.length > 0 -> setSelectedFriends(friends); setSelectedGroupId(null)
        asm.bind(lblTryFriends)
        asm.loadConstString(8, friendsId)
        asm.getByVal(7, 6, 8)
        asm.jmpFalse(7, lblOrig)
        asm.getGlobalObject(8)
        asm.getProp(9, 8, 10, arrayId)
        asm.jmpFalse(9, lblOrig)
        asm.getProp(10, 9, 11, isArrayId)
        asm.jmpFalse(10, lblOrig)
        asm.call2(8, 10, 9, 7)
        asm.jmpFalse(8, lblOrig)
        asm.getProp(8, 7, 9, lengthId)
        asm.jmpFalse(8, lblOrig)

        asm.loadFromEnv(8, 0, slots.setSelectedFriendsSlot)
        asm.jmpFalse(8, lblOrig)
        asm.loadConstOp(OP_LOAD_CONST_UNDEFINED, 9)
        asm.call2(8, 8, 9, 7)
        asm.loadFromEnv(8, 0, slots.setSelectedGroupIdSlot)
        asm.jmpFalse(8, lblOrig)
        asm.loadConstOp(OP_LOAD_CONST_NULL, 7)
        asm.call2(8, 8, 9, 7)
        asm.jmp(lblOrig)

        // Case 2: Transition into SENDING -> emit "locket:recipients:" + JSON.stringify({ friends, groupId })
        asm.bind(lblCheckSending)
        asm.getProp(6, 5, 7, sendingId)
        asm.jStrictNotEqual(3, 6, lblOrig)

        RNFBConfigGuardRewriter.emitLoadConfigObject(
            asm = asm,
            doc = doc,
            stringIds = stringIds,
            r0 = 6,
            r1 = 7,
            r2 = 8,
            onLoaded = lblSendCfg,
            onMissing = lblOrig,
        )
        asm.bind(lblSendCfg)
        asm.loadConstString(6, configKeyId)
        asm.getByVal(8, 7, 6)
        asm.jmpFalse(8, lblOrig)

        asm.newObject(6)
        asm.loadFromEnv(7, 0, slots.selectedFriendsSlot)
        asm.loadConstString(8, friendsId)
        asm.putByVal(6, 8, 7)
        asm.loadFromEnv(7, 0, slots.selectedGroupIdSlot)
        asm.loadConstString(8, groupIdId)
        asm.putByVal(6, 8, 7)

        asm.getGlobalObject(7)
        asm.getProp(8, 7, 9, jsonId)
        asm.jmpFalse(8, lblOrig)
        asm.getProp(9, 8, 10, stringifyId)
        asm.jmpFalse(9, lblOrig)
        asm.call2(6, 9, 8, 6)
        asm.jmpFalse(6, lblOrig)

        asm.loadConstString(7, recipientsId)
        CommandChannelRewriter.emitVolumeBridgeTaggedPayload(
            asm = asm,
            stringIds = stringIds,
            rTagStr = 7,
            rPayloadStr = 6,
            rMod = 8,
            rTmp0 = 9,
            rTmp1 = 10,
            rTmp2 = 11,
        )

        asm.bind(lblOrig)
        for (r in 0 until minOf(12, orig.frameSize)) {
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
            siteLabel = "${mutation.label}:effect",
            explicitExceptionHandlers = allHandlers,
        )
    }

    private fun patchHomeFriendsListTapHandler(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        orig: FunctionMeta,
        mutation: HermesMutation.RememberRecipients,
    ): RelocationResult {
        val origCode = doc.copySlice(orig.codeOffset, orig.codeSize)
        requireSmallMutableFn(orig, "HomeFriendsList.t6", rejectStackTopCalls = true, code = origCode)

        val confirmId = stringIds.getValue("confirm")
        val baseCache = maxOf(orig.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(origCode)) + 1
        val asm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = origCode.size + 32)

        // Reset globalThis.confirm = 0 whenever the user changes recipient selection.
        asm.getGlobalObject(0)
        asm.loadConstString(1, confirmId)
        asm.loadConstInt(2, 0)
        asm.putByVal(0, 1, 2)
        asm.loadConstOp(OP_LOAD_CONST_UNDEFINED, 0)
        asm.loadConstOp(OP_LOAD_CONST_UNDEFINED, 1)
        asm.loadConstOp(OP_LOAD_CONST_UNDEFINED, 2)
        val prefixLen = asm.pc
        asm.emitRaw(origCode)

        return HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = orig,
            newCode = asm.finish(),
            newFrameSize = orig.frameSize,
            newHighestReadCacheIndex = maxOf(orig.highestReadCacheIndex, asm.highestReadCacheIndex),
            siteLabel = "${mutation.label}:tapReset",
            exceptionHandlerDelta = prefixLen,
        )
    }

    fun applyConfirmBeforeSend(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.ConfirmBeforeSend,
    ): RelocationResult {
        val orig = RNFBConfigGuardRewriter.findUniqueTarget(
            doc = doc,
            stringIds = stringIds,
            functionName = "?anon_0_",
            requiredStrings = listOf(
                "send_intended",
                "HomeCaptureStage",
                "SENDING",
                "error_sending_photo",
                "ToastAndroid",
            ),
        )
        require(!orig.overflowed && (orig.flags and FLAG_HAS_DEBUG_INFO) == 0) {
            "handleOptimisticSend fn#${orig.index} uses unsupported header/debug flags."
        }
        val origCode = doc.copySlice(orig.codeOffset, orig.codeSize)
        val origHandlers = HbcRelocator.readExceptionHandlers(doc, orig)
        val info = inspectHandleOptimisticSend(origCode, origHandlers, stringIds, orig.index)

        // CRITICAL Review Focus #2: handleOptimisticSend contains Construct @ +765 (stackTop = true),
        // so we MUST preserve orig.frameSize (24) unchanged and use only Call2-safe dead low registers!
        val scratch = MomentSaveShareRewriter.findDeadLowRegistersAtAll(
            code = origCode,
            atPcs = listOf(info.insertOff),
            frameSize = orig.frameSize,
            exclude = setOf(info.undefReg, info.homeEnvReg),
            count = 6,
            exceptionHandlers = origHandlers,
        )
        val maxCall2Reg = orig.frameSize - CALL2_OUTGOING_SLOTS - 1
        for (r in scratch) {
            require(r in 0..maxCall2Reg) {
                "Scratch reg r$r exceeds Call2-safe bound 0..$maxCall2Reg in handleOptimisticSend fn#${orig.index}."
            }
        }
        val s0 = scratch[0]
        val s1 = scratch[1]
        val s2 = scratch[2]
        val s3 = scratch[3]
        val s4 = scratch[4]
        val s5 = scratch[5]

        val configKeyId = stringIds.getValue(mutation.configKey)
        val everyoneOnlyKeyId = stringIds.getValue(mutation.everyoneOnlyKey)
        val lengthId = stringIds.getValue("length")
        val includesId = stringIds.getValue("includes")
        val allFriendsSentinelId = stringIds.getValue("__ALL_FRIENDS__")
        val dateId = stringIds.getValue("Date")
        val nowId = stringIds.getValue("now")
        val confirmId = stringIds.getValue("confirm")
        val allId = stringIds.getValue("all")
        val customId = stringIds.getValue("custom")

        val jumpStub = byteArrayOf(OP_JMP_LONG, 0, 0, 0, 0)
        val insertion = HbcRelocator.insertAndAdjustJumpsWithMap(
            origCode = origCode,
            insertOff = info.insertOff,
            insertedBlock = jumpStub,
            label = "handleOptimisticSend",
            redirectTargetsAtInsertOff = true,
        )
        val body = insertion.code
        val stubOff = insertion.insertedAtPc
        val trampolineOff = body.size
        HbcOpcodes.writeU32Le(body, stubOff + 1, (trampolineOff - stubOff).toLong() and 0xffffffffL)
        val resumePc = insertion.origToNewPc.getValue(info.insertOff)

        val baseCache = maxOf(orig.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(origCode)) + 1
        val asm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = body.size + 420)
        asm.emitRaw(body)

        val lblCfgLoaded = asm.createLabel("cfmCfgLoaded")
        val lblNotEveryone = asm.createLabel("cfmNotEveryone")
        val lblIsEveryone = asm.createLabel("cfmIsEveryone")
        val lblAfterEveryone = asm.createLabel("cfmAfterEveryone")
        val lblNeedConfirm = asm.createLabel("cfmNeedConfirm")
        val lblCheckUpper = asm.createLabel("cfmCheckUpper")
        val lblConfirmed = asm.createLabel("cfmConfirmed")
        val lblBlockFirstTap = asm.createLabel("cfmBlockFirstTap")
        val lblAfterReset = asm.createLabel("cfmAfterReset")
        val lblTagAll = asm.createLabel("cfmTagAll")
        val lblEmitToast = asm.createLabel("cfmEmitToast")
        val lblAllow = asm.createLabel("cfmAllow")

        // 1. Load RNFBConfigModule constants into s1; if CONFIRM_BEFORE_SEND is OFF, allow immediately.
        RNFBConfigGuardRewriter.emitLoadConfigObject(
            asm = asm,
            doc = doc,
            stringIds = stringIds,
            r0 = s0,
            r1 = s1,
            r2 = s2,
            onLoaded = lblCfgLoaded,
            onMissing = lblAllow,
        )
        asm.bind(lblCfgLoaded)
        asm.loadConstString(s0, configKeyId)
        asm.getByVal(s2, s1, s0)
        asm.jmpFalse(s2, lblAllow)

        // 2. Compute s5 = isEveryone (1 if selectedGroupId === null && (len === 0 || includes("__ALL_FRIENDS__")), else 0).
        asm.loadFromEnv(s0, info.homeEnvReg, info.selectedGroupIdSlot)
        asm.loadConstOp(OP_LOAD_CONST_NULL, s2)
        asm.jStrictNotEqual(s0, s2, lblNotEveryone)

        asm.loadFromEnv(s0, info.homeEnvReg, info.selectedFriendsSlot)
        asm.jmpFalse(s0, lblIsEveryone)
        asm.getProp(s2, s0, s3, lengthId)
        asm.loadConstInt(s3, 0)
        asm.jStrictEqual(s2, s3, lblIsEveryone)
        asm.getProp(s2, s0, s3, includesId)
        asm.jmpFalse(s2, lblNotEveryone)
        asm.loadConstString(s3, allFriendsSentinelId)
        asm.call2(s2, s2, s0, s3)
        asm.jmpTrue(s2, lblIsEveryone)

        asm.bind(lblNotEveryone)
        asm.loadConstInt(s5, 0)
        asm.jmp(lblAfterEveryone)

        asm.bind(lblIsEveryone)
        asm.loadConstInt(s5, 1)

        asm.bind(lblAfterEveryone)
        // 3. If everyoneOnly (RNFBConfigModule[everyoneOnlyKey]) is truthy and !isEveryone -> allow immediately.
        asm.loadConstString(s0, everyoneOnlyKeyId)
        asm.getByVal(s2, s1, s0)
        asm.jmpFalse(s2, lblNeedConfirm)
        asm.jmpFalse(s5, lblAllow)

        // 4. Require second tap within 3000ms using Date.now() and globalThis["confirm"].
        asm.bind(lblNeedConfirm)
        asm.getGlobalObject(s0)
        asm.getProp(s1, s0, s2, dateId)
        asm.jmpFalse(s1, lblAllow)
        asm.getProp(s2, s1, s3, nowId)
        asm.jmpFalse(s2, lblAllow)
        asm.call1(s3, s2, s1) // s3 = now

        asm.loadConstString(s1, confirmId)
        asm.getByVal(s2, s0, s1) // s2 = prev timestamp
        asm.jmpFalse(s2, lblBlockFirstTap)
        asm.sub(s4, s3, s2) // s4 = now - prev
        // Fail closed on NaN, negative skew, or elapsed >= 3000ms: only allow when 0 <= elapsed < 3000.
        asm.loadConstInt(s2, 0)
        asm.jGreaterEqual(s4, s2, lblCheckUpper)
        asm.jmp(lblBlockFirstTap)
        asm.bind(lblCheckUpper)
        asm.loadConstInt(s2, CONFIRM_WINDOW_MS)
        asm.jLess(s4, s2, lblConfirmed)
        asm.jmp(lblBlockFirstTap)

        // Confirmed second tap! Reset globalThis["confirm"] = 0 and allow send.
        asm.bind(lblConfirmed)
        asm.loadConstInt(s2, 0)
        asm.putByVal(s0, s1, s2)
        asm.jmp(lblAllow)

        // 5. First tap cancelled: arm globalThis["confirm"] = now, call resetCaptureButton(),
        //    emit "locket:confirm:all|custom" Toast, and complete generator cleanly.
        asm.bind(lblBlockFirstTap)
        asm.putByVal(s0, s1, s3) // globalThis["confirm"] = now

        asm.loadFromEnv(s0, info.homeEnvReg, info.resetCaptureButtonSlot)
        asm.jmpFalse(s0, lblAfterReset)
        asm.call1(s0, s0, info.undefReg) // resetCaptureButton() resets Reanimated SendSubState.Sent checkmark!
        asm.bind(lblAfterReset)

        asm.loadConstString(s1, confirmId) // tag = "confirm"
        asm.jmpTrue(s5, lblTagAll)
        asm.loadConstString(s2, customId)
        asm.jmp(lblEmitToast)
        asm.bind(lblTagAll)
        asm.loadConstString(s2, allId)
        asm.bind(lblEmitToast)
        CommandChannelRewriter.emitVolumeBridgeTaggedPayload(
            asm = asm,
            stringIds = stringIds,
            rTagStr = s1,
            rPayloadStr = s2,
            rMod = s0,
            rTmp0 = s3,
            rTmp1 = s4,
            rTmp2 = s5,
        )
        asm.emitByte(OP_COMPLETE_GENERATOR)
        asm.ret(info.undefReg)

        // 6. Allow send -> jump back to finish("send_intended") at resumePc.
        asm.bind(lblAllow)
        asm.jmpAbsolute(resumePc)

        return HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = orig,
            newCode = asm.finish(),
            newFrameSize = orig.frameSize, // STRICTLY PRESERVED == 24 (Construct stack-top safe!)
            newHighestReadCacheIndex = maxOf(orig.highestReadCacheIndex, asm.highestReadCacheIndex),
            siteLabel = mutation.label,
            exceptionHandlerMap = insertion.origToNewPc,
            exceptionHandlerEndMap = insertion.origEndToNewPc,
        )
    }

    private data class HandleOptimisticSendInfo(
        val undefReg: Int,
        val homeEnvReg: Int,
        val selectedFriendsSlot: Int,
        val selectedGroupIdSlot: Int,
        val resetCaptureButtonSlot: Int,
        val insertOff: Int,
    )

    private fun inspectHandleOptimisticSend(
        code: ByteArray,
        handlers: List<Triple<Int, Int, Int>>,
        stringIds: Map<String, Int>,
        fnIdx: Int,
    ): HandleOptimisticSendInfo {
        val lengthId = stringIds.getValue("length")
        val sendIntendedId = stringIds.getValue("send_intended")
        val toastAndroidId = stringIds.getValue("ToastAndroid")

        val pcs = HbcRewriterUtils.collectInsnPcs(code)
        var homeEnvReg = -1
        var selectedFriendsSlot = -1
        var selectedGroupIdSlot = -1
        var undefReg = -1
        var insertOff = -1

        // 1. Resolve homeEnvReg, selectedFriendsSlot, selectedGroupIdSlot, undefReg, and insertOff before send_intended.
        var sendIntendedIdx = -1
        for (i in pcs.indices) {
            val p = pcs[i]
            if (HbcRewriterUtils.readLoadConstStringId(code, p, code.size) == sendIntendedId) {
                sendIntendedIdx = i
                break
            }
        }
        require(sendIntendedIdx >= 2) { "Could not locate 'send_intended' in handleOptimisticSend fn#$fnIdx." }

        // Walk back from send_intended to find the enclosing LoadFromEnv before GetById('finish') -> insertOff.
        // Specifically, locate the last `CompleteGenerator; Ret rUndef` strictly before send_intended.
        for (i in sendIntendedIdx - 1 downTo 1) {
            val pPrev = pcs[i - 1]
            val pRet = pcs[i]
            if (code[pPrev] == OP_COMPLETE_GENERATOR && code[pRet] == OP_RET) {
                undefReg = code[pRet + 1].toInt() and 0xff
                insertOff = pcs[i + 1]
                break
            }
        }
        require(insertOff >= 0 && undefReg >= 0) {
            "Could not locate post-mediaToUpload guard insertion point in handleOptimisticSend fn#$fnIdx."
        }
        for ((start, end, _) in handlers) {
            require(insertOff !in start until end) {
                "Insertion point +$insertOff unexpectedly falls inside exception handler [$start, $end) in fn#$fnIdx."
            }
        }

        for (i in 0 until sendIntendedIdx) {
            val p = pcs[i]
            val op = code[p]
            if (homeEnvReg < 0 && op == OP_GET_ENVIRONMENT && (code[p + 2].toInt() and 0xff) == 1) {
                homeEnvReg = code[p + 1].toInt() and 0xff
                continue
            }
            if (homeEnvReg >= 0) {
                val load = HbcDecoder.decodeLoadFromEnvironment(code, p)
                if (load != null && load.envReg == homeEnvReg && i + 1 < sendIntendedIdx) {
                    val nextPc = pcs[i + 1]
                    val nextGet = HbcDecoder.decodeGetById(code, nextPc, code.size)
                    if (selectedFriendsSlot < 0 && nextGet != null && nextGet.stringId == lengthId && nextGet.objReg == load.dstReg) {
                        selectedFriendsSlot = load.slot
                    } else if (selectedFriendsSlot >= 0 && selectedGroupIdSlot < 0 &&
                        code[nextPc] == OP_LOAD_CONST_NULL && i + 2 < sendIntendedIdx
                    ) {
                        val cmpOp = code[pcs[i + 2]]
                        if (cmpOp == OP_JSTRICT_NOT_EQUAL || cmpOp == OP_JSTRICT_NOT_EQUAL_LONG) {
                            selectedGroupIdSlot = load.slot
                        }
                    }
                }
            }
        }
        require(homeEnvReg >= 0 && selectedFriendsSlot >= 0 && selectedGroupIdSlot >= 0) {
            "Could not resolve Home env slots in handleOptimisticSend fn#$fnIdx " +
                "(env=r$homeEnvReg, sf=$selectedFriendsSlot, sg=$selectedGroupIdSlot)."
        }

        // 2. Resolve resetCaptureButtonSlot from Catch block after ToastAndroid.show(...) Call3 before CompleteGenerator.
        val catchTargets = handlers.map { it.third }.toSet()
        var resetSlot = -1
        for (i in pcs.indices) {
            val p = pcs[i]
            if (p !in catchTargets || code[p] != OP_CATCH) continue
            var sawToastShowCall = false
            for (j in i + 1 until pcs.size) {
                val q = pcs[j]
                val get = HbcDecoder.decodeGetById(code, q, code.size)
                if (get != null && get.stringId == toastAndroidId) {
                    sawToastShowCall = true
                }
                if (sawToastShowCall && code[q] == OP_CALL3) {
                    // Find next LoadFromEnvironment(homeEnvReg) followed immediately by Call1(_, _, undefReg).
                    for (k in j + 1 until pcs.size - 1) {
                        val pk = pcs[k]
                        if (code[pk] == OP_COMPLETE_GENERATOR) break
                        val load = HbcDecoder.decodeLoadFromEnvironment(code, pk)
                        val nextPc = pcs[k + 1]
                        if (load != null && load.envReg == homeEnvReg && code[nextPc] == OP_CALL1) {
                            val callee = code[nextPc + 2].toInt() and 0xff
                            val thisArg = code[nextPc + 3].toInt() and 0xff
                            if (callee == load.dstReg && thisArg == undefReg) {
                                resetSlot = load.slot
                                break
                            }
                        }
                    }
                    break
                }
            }
            if (resetSlot >= 0) break
        }
        require(resetSlot >= 0) {
            "Could not resolve resetCaptureButton env slot from Catch block in handleOptimisticSend fn#$fnIdx."
        }

        return HandleOptimisticSendInfo(
            undefReg = undefReg,
            homeEnvReg = homeEnvReg,
            selectedFriendsSlot = selectedFriendsSlot,
            selectedGroupIdSlot = selectedGroupIdSlot,
            resetCaptureButtonSlot = resetSlot,
            insertOff = insertOff,
        )
    }
}
