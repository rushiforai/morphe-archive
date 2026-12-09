// patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/shared/hermes/UnsendDeleteRewriter.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Group Chat unsend, DM >24h unsend, History canDelete & optional 1-tap skip-confirm

package io.github.ryuuseiakira.locket.patches.shared.hermes

import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcDocument.Companion.FLAG_HAS_DEBUG_INFO
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_CALL1
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_CALL2
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_CREATE_CLOSURE
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_CREATE_CLOSURE_LONG_INDEX
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_GET_BY_ID
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_GET_BY_ID_LONG
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_GET_BY_ID_SHORT
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_GET_ENVIRONMENT
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_JMP_FALSE
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_JMP_FALSE_LONG
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_JMP_LONG
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_JMP_TRUE
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_JMP_TRUE_LONG
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_CONST_FALSE
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_CONST_NULL
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_CONST_STRING
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_CONST_STRING_LONG_INDEX
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_CONST_TRUE
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_CONST_UNDEFINED
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_FROM_ENVIRONMENT
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_FROM_ENVIRONMENT_L
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_PUT_NEW_OWN_BY_ID
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_PUT_NEW_OWN_BY_ID_LONG
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_PUT_NEW_OWN_BY_ID_SHORT

/**
 * Unlocks Unsend & Delete capabilities across all three Locket surfaces behind `RNFBConfigModule[configKey]`:
 *
 * 1. **1-on-1 DMs (`fn#55495` `'t25'`)**: bypasses the hardcoded 24-hour (`86_400_000` ms) cutoff so
 *    `"Unsend"` is exposed on all sent DMs regardless of age.
 * 2. **Group Chats (`fn#56090` `GroupConversation`, `fn#56137` `_t0`, `fn#44571` `deleteMessage`)**:
 *    wires Locket's shipped `useGroupsActions().deleteMessage(messageId, groupId)` RPC into the
 *    Group Chat long-press menu (reusing the memoized destructive action slot) with a native
 *    localized confirmation dialog (or instant 1-tap unsend when `skipConfirmation = true`) and
 *    triggers `syncGroup(groupId)` after deletion for immediate local UI updates.
 * 3. **Moments / History (`fn#38601` `useCurrentHistoryMoment`)**: forces `canDelete = true` so
 *    even unmerged/stuck local moments expose `Delete` in `HistoryOverflowMenu` and Share tiles.
 * 4. **Optional `skipConfirmation = true` (`fn#55481` DM confirm, `fn#38426` History confirmDelete)**:
 *    skips confirmation modals for instant 1-tap unsend/delete.
 */
internal object UnsendDeleteRewriter {

    private const val OP_NOT: Byte = 0x0b
    private const val OP_JNOT_GREATER: Byte = 0xaa.toByte()
    private const val OP_JNOT_GREATER_LONG: Byte = 0xab.toByte()
    private const val OP_STORE_TO_ENV: Byte = 0x2a.toByte()
    private const val OP_STORE_TO_ENV_L: Byte = 0x2b.toByte()
    private const val OP_STORE_NP_TO_ENV: Byte = 0x2c.toByte()
    private const val OP_STORE_NP_TO_ENV_L: Byte = 0x2d.toByte()

    fun applyUnlockUnsendAndDelete(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.UnlockUnsendAndDelete,
    ): RelocationResult {
        val sites = ArrayList<AppliedSite>(7)
        val configKeyId = stringIds.getValue(mutation.configKey)
        val skipConfirmKeyId = stringIds.getValue(mutation.skipConfirmKey)

        sites.addAll(patchDmUnsend24hCutoff(doc, stringIds, configKeyId, mutation.label))
        sites.addAll(patchGroupChatUnsend(doc, stringIds, configKeyId, skipConfirmKeyId, mutation.label))
        sites.addAll(patchGroupDeleteSync(doc, stringIds, mutation.label))
        sites.addAll(patchHistoryCanDelete(doc, stringIds, configKeyId, mutation.label))

        // Always install runtime-guarded skip-confirmation hooks keyed on `skipConfirmKey` so users
        // can toggle confirmation prompts in-app without repatching.
        sites.addAll(patchDmSkipConfirmation(doc, stringIds, mutation.skipConfirmKey, mutation.label))
        sites.addAll(patchHistorySkipConfirmation(doc, stringIds, skipConfirmKeyId, mutation.label))

        return RelocationResult(sites)
    }

    /**
     * In `ConversationScreen` message long-press menu (`fn#55495` `'t25'`), bypasses the
     * `createdAt <= Date.now() - 86_400_000` (`JNotGreater`) check when active.
     */
    private fun patchDmUnsend24hCutoff(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        configKeyId: Int,
        label: String,
    ): List<AppliedSite> {
        val fn = RNFBConfigGuardRewriter.findUniqueTarget(
            doc = doc,
            stringIds = stringIds,
            functionName = "t25",
            requiredStrings = listOf("androidUnsendMessageEnabled", "unsend", "report_message"),
        )
        require(!fn.overflowed && (fn.flags and FLAG_HAS_DEBUG_INFO) == 0) {
            "DM long-press menu fn#${fn.index} uses unsupported header/debug flags."
        }
        val origCode = doc.copySlice(fn.codeOffset, fn.codeSize)
        val createdAtId = stringIds.getValue("createdAt")

        var jNotGreaterOff = -1
        var jNotGreaterLen = 0
        var lhsReg = -1
        var rhsReg = -1
        var pos = 0
        while (pos < origCode.size) {
            val op = origCode[pos]
            val step = HbcOpcodes.stepInstruction(origCode, pos, origCode.size)
            val isGetById = op == OP_GET_BY_ID_SHORT || op == OP_GET_BY_ID || op == OP_GET_BY_ID_LONG
            if (isGetById && HbcDecoder.extractStringId(origCode, pos, origCode.size) == createdAtId) {
                val nextPos = pos + step
                if (nextPos < origCode.size) {
                    val nextOp = origCode[nextPos]
                    if (nextOp == OP_JNOT_GREATER || nextOp == OP_JNOT_GREATER_LONG) {
                        require(jNotGreaterOff < 0) { "Ambiguous createdAt -> JNotGreater in fn#${fn.index}." }
                        jNotGreaterOff = nextPos
                        jNotGreaterLen = HbcOpcodes.stepInstruction(origCode, nextPos, origCode.size)
                        val isLong = nextOp == OP_JNOT_GREATER_LONG
                        lhsReg = origCode[nextPos + if (isLong) 5 else 2].toInt() and 0xff
                        rhsReg = origCode[nextPos + if (isLong) 6 else 3].toInt() and 0xff
                    }
                }
            }
            pos += step
        }
        require(jNotGreaterOff >= 0) {
            "Could not locate createdAt -> JNotGreater 24h cutoff in DM menu fn#${fn.index}."
        }

        val hasStackTop = HbcDecoder.containsStackTopCallOp(origCode)
        val s0: Int
        val s1: Int
        val s2: Int
        val newFrameSize: Int
        if (hasStackTop) {
            val scratch = MomentSaveShareRewriter.findDeadLowRegisters(
                code = origCode,
                atPc = jNotGreaterOff,
                frameSize = fn.frameSize,
                exclude = setOf(lhsReg, rhsReg),
                count = 3,
                exceptionHandlers = HbcRelocator.readExceptionHandlers(doc, fn),
            )
            s0 = scratch[0]; s1 = scratch[1]; s2 = scratch[2]
            newFrameSize = fn.frameSize
        } else {
            s0 = fn.frameSize
            s1 = fn.frameSize + 1
            s2 = fn.frameSize + 2
            newFrameSize = s2 + 1 + HbcOpcodes.CALL2_OUTGOING_SLOTS
        }

        val jumpStub = byteArrayOf(OP_JMP_LONG, 0, 0, 0, 0)
        val insertion = HbcRelocator.insertAndAdjustJumpsWithMap(origCode, jNotGreaterOff, jumpStub, "dmUnsend24h")
        val body = insertion.code
        val stubOff = insertion.insertedAtPc
        val trampolineOff = body.size
        HbcOpcodes.writeU32Le(body, stubOff + 1, (trampolineOff - stubOff).toLong() and 0xffffffffL)

        val stockCheckPc = insertion.origToNewPc.getValue(jNotGreaterOff)
        val bypassCutoffPc = insertion.origToNewPc.getValue(jNotGreaterOff + jNotGreaterLen)

        val baseCache = maxOf(fn.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(origCode)) + 1
        val asm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = body.size + 140)
        asm.emitRaw(body)

        val lblBypass = asm.createLabel("bypass24h")
        val lblStock = asm.createLabel("stock24h")
        RNFBConfigGuardRewriter.emitCachedConfigCheck(
            asm = asm,
            doc = doc,
            stringIds = stringIds,
            r0 = s0,
            r1 = s1,
            r2 = s2,
            configKeyId = configKeyId,
            onTrue = lblBypass,
            onFalse = lblStock,
        )

        asm.bind(lblBypass)
        val jmpBypassOff = asm.pc
        asm.emitByte(OP_JMP_LONG)
        asm.emitI32Le(bypassCutoffPc - jmpBypassOff)

        asm.bind(lblStock)
        val jmpStockOff = asm.pc
        asm.emitByte(OP_JMP_LONG)
        asm.emitI32Le(stockCheckPc - jmpStockOff)

        return HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = fn,
            newCode = asm.finish(),
            newFrameSize = newFrameSize,
            newHighestReadCacheIndex = maxOf(fn.highestReadCacheIndex, asm.highestReadCacheIndex),
            siteLabel = "$label:dmBypass24h",
            exceptionHandlerMap = insertion.origToNewPc,
            exceptionHandlerEndMap = insertion.origEndToNewPc,
        ).sites
    }

    /**
     * Wires Group Chat unsend into `GroupConversation` (`fn#56090`) and its destructive menu handler
     * `_t0` (`fn#56137`). Dynamically resolves all lexical environment slots so Locket updates
     * never silently drift.
     */
    private fun patchGroupChatUnsend(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        configKeyId: Int,
        skipConfirmKeyId: Int,
        label: String,
    ): List<AppliedSite> {
        val groupConvFn = RNFBConfigGuardRewriter.findUniqueTarget(
            doc = doc,
            stringIds = stringIds,
            functionName = "GroupConversation",
            requiredStrings = listOf("useGroupsActions", "report_message", "report_message_in_process"),
        )
        require(!groupConvFn.overflowed && (groupConvFn.flags and FLAG_HAS_DEBUG_INFO) == 0) {
            "GroupConversation fn#${groupConvFn.index} uses unsupported header/debug flags."
        }
        val origCode = doc.copySlice(groupConvFn.codeOffset, groupConvFn.codeSize)

        val useGroupsActionsId = stringIds.getValue("useGroupsActions")
        val authUserIdId = stringIds.getValue("authUserId")
        val draftIdId = stringIds.getValue("draftId")
        val reportMsgId = stringIds.getValue("report_message")
        val reportInProcId = stringIds.getValue("report_message_in_process")
        val unsendId = stringIds.getValue("unsend")

        var actionsSlot = -1
        var authUserIdSlot = -1
        var groupIdSlot = -1
        var seenDraftId = false
        var jmpTrueOwnOff = -1
        var isOwnReg = -1
        var labelKeyReg = -1
        var isDisabledReg = -1
        var afterLabelOff = -1
        var t0FnIdx = -1
        var seenReportInProc = false

        var prevOp: Byte = 0
        var prevPos = -1
        var pos = 0
        while (pos < origCode.size) {
            val op = origCode[pos]
            val step = HbcOpcodes.stepInstruction(origCode, pos, origCode.size)
            val sid = HbcDecoder.extractStringId(origCode, pos, origCode.size)

            if (sid == draftIdId) seenDraftId = true
            if (seenDraftId && groupIdSlot < 0 && isStoreToEnv(op)) {
                groupIdSlot = readEnvSlot(origCode, pos)
            }

            if (sid == useGroupsActionsId && actionsSlot < 0) {
                actionsSlot = findNextStoreToEnvSlot(origCode, pos + step, maxInsns = 3)
            }
            if (sid == authUserIdId && authUserIdSlot < 0) {
                authUserIdSlot = findNextStoreToEnvSlot(origCode, pos + step, maxInsns = 2)
            }

            if ((op == OP_LOAD_CONST_STRING || op == OP_LOAD_CONST_STRING_LONG_INDEX) &&
                sid == reportMsgId && jmpTrueOwnOff < 0
            ) {
                require(prevPos >= 0 && (prevOp == OP_JMP_TRUE || prevOp == OP_JMP_TRUE_LONG)) {
                    "Expected JmpTrue[Long] before 'report_message' in GroupConversation fn#${groupConvFn.index}."
                }
                jmpTrueOwnOff = prevPos
                isOwnReg = origCode[prevPos + if (prevOp == OP_JMP_TRUE_LONG) 5 else 2].toInt() and 0xff
                labelKeyReg = origCode[pos + 1].toInt() and 0xff

                val nextPos = pos + step
                require(nextPos < origCode.size && (origCode[nextPos] == OP_JMP_FALSE || origCode[nextPos] == OP_JMP_FALSE_LONG)) {
                    "Expected JmpFalse[Long] after 'report_message' in GroupConversation fn#${groupConvFn.index}."
                }
                val jmpFalse = HbcDecoder.decodeJump(origCode, nextPos, origCode.size)
                    ?: error("Failed to decode JmpFalse after 'report_message' in fn#${groupConvFn.index}.")
                isDisabledReg = origCode[nextPos + if (jmpFalse.isLong) 5 else 2].toInt() and 0xff
                afterLabelOff = jmpFalse.targetRelPc
            }

            if (sid == reportInProcId) seenReportInProc = true
            if (seenReportInProc && t0FnIdx < 0 && (op == OP_CREATE_CLOSURE || op == OP_CREATE_CLOSURE_LONG_INDEX)) {
                t0FnIdx = if (op == OP_CREATE_CLOSURE) {
                    HbcOpcodes.readU16Le(origCode, pos + 3)
                } else {
                    HbcOpcodes.readU32Le(origCode, pos + 3).toInt()
                }
            }

            prevOp = op
            prevPos = pos
            pos += step
        }

        require(
            actionsSlot >= 0 && authUserIdSlot >= 0 && groupIdSlot >= 0 &&
                jmpTrueOwnOff >= 0 && isOwnReg >= 0 && labelKeyReg >= 0 &&
                isDisabledReg >= 0 && afterLabelOff > jmpTrueOwnOff && t0FnIdx >= 0,
        ) {
            "Failed to resolve GroupConversation unsend anchors in fn#${groupConvFn.index} " +
                "(actions=$actionsSlot, auth=$authUserIdSlot, grp=$groupIdSlot, jmp=$jmpTrueOwnOff, t0=$t0FnIdx)."
        }

        // 1. Patch GroupConversation menu builder to show destructive "Unsend" on own messages.
        val scratch = MomentSaveShareRewriter.findDeadLowRegisters(
            code = origCode,
            atPc = jmpTrueOwnOff,
            frameSize = groupConvFn.frameSize,
            exclude = setOf(isOwnReg, labelKeyReg, isDisabledReg),
            count = 3,
            exceptionHandlers = HbcRelocator.readExceptionHandlers(doc, groupConvFn),
        )
        val (s0, s1, s2) = scratch

        val jumpStub = byteArrayOf(OP_JMP_LONG, 0, 0, 0, 0)
        val insertion = HbcRelocator.insertAndAdjustJumpsWithMap(origCode, jmpTrueOwnOff, jumpStub, "groupUnsendMenu")
        val body = insertion.code
        val stubOff = insertion.insertedAtPc
        val trampolineOff = body.size
        HbcOpcodes.writeU32Le(body, stubOff + 1, (trampolineOff - stubOff).toLong() and 0xffffffffL)

        val origJmpTruePc = insertion.origToNewPc.getValue(jmpTrueOwnOff)
        val buildItemPc = insertion.origToNewPc.getValue(afterLabelOff)

        val baseCache = maxOf(groupConvFn.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(origCode)) + 1
        val asm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = body.size + 160)
        asm.emitRaw(body)

        val lblOrig = asm.createLabel("origMenu")
        val lblInjectUnsend = asm.createLabel("injectGroupUnsend")
        asm.jmpFalse(isOwnReg, lblOrig)
        RNFBConfigGuardRewriter.emitCachedConfigCheck(
            asm = asm,
            doc = doc,
            stringIds = stringIds,
            r0 = s0,
            r1 = s1,
            r2 = s2,
            configKeyId = configKeyId,
            onTrue = lblInjectUnsend,
            onFalse = lblOrig,
        )

        asm.bind(lblInjectUnsend)
        asm.loadConstString(labelKeyReg, unsendId)
        asm.loadConstOp(OP_LOAD_CONST_FALSE, isDisabledReg)
        val jmpBuildOff = asm.pc
        asm.emitByte(OP_JMP_LONG)
        asm.emitI32Le(buildItemPc - jmpBuildOff)

        asm.bind(lblOrig)
        val jmpOrigOff = asm.pc
        asm.emitByte(OP_JMP_LONG)
        asm.emitI32Le(origJmpTruePc - jmpOrigOff)

        val menuSites = HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = groupConvFn,
            newCode = asm.finish(),
            newFrameSize = groupConvFn.frameSize,
            newHighestReadCacheIndex = maxOf(groupConvFn.highestReadCacheIndex, asm.highestReadCacheIndex),
            siteLabel = "$label:groupUnsendMenu",
            exceptionHandlerMap = insertion.origToNewPc,
            exceptionHandlerEndMap = insertion.origEndToNewPc,
        ).sites

        // 2. Resolve modalSlot & i18nSlot from GroupConversation's leave-group modal (`t18`).
        val (modalSlot, i18nSlot) = resolveGroupModalAndI18nSlots(doc, stringIds)

        // 3. Rewrite `_t0` (`t0FnIdx`) to handle Unsend (with optional confirmation modal) vs stock Report.
        val handlerSites = patchGroupActionHandler(
            doc = doc,
            stringIds = stringIds,
            t0FnIdx = t0FnIdx,
            configKeyId = configKeyId,
            actionsSlot = actionsSlot,
            authUserIdSlot = authUserIdSlot,
            groupIdSlot = groupIdSlot,
            modalSlot = modalSlot,
            i18nSlot = i18nSlot,
            skipConfirmKeyId = skipConfirmKeyId,
            label = label,
        )

        return menuSites + handlerSites
    }

    private fun resolveGroupModalAndI18nSlots(doc: HbcDocument, stringIds: Map<String, Int>): Pair<Int, Int> {
        val modalFn = RNFBConfigGuardRewriter.findUniqueTarget(
            doc = doc,
            stringIds = stringIds,
            functionName = "t18",
            requiredStrings = listOf("group_leave_title", "deleteMessages"),
        )
        val code = doc.copySlice(modalFn.codeOffset, modalFn.codeSize)
        val tId = stringIds.getValue("t")
        var modalSlot = -1
        var i18nSlot = -1
        var curDepth = -1
        var pos = 0
        while (pos < code.size) {
            val op = code[pos]
            val step = HbcOpcodes.stepInstruction(code, pos, code.size)
            if (op == OP_GET_ENVIRONMENT) {
                curDepth = code[pos + 2].toInt() and 0xff
            } else if (op == OP_LOAD_FROM_ENVIRONMENT || op == OP_LOAD_FROM_ENVIRONMENT_L) {
                val slot = readEnvSlot(code, pos)
                if (curDepth == 0 && modalSlot < 0) {
                    modalSlot = slot
                } else if (curDepth == 1 && i18nSlot < 0) {
                    val nextPos = pos + step
                    if (nextPos < code.size && HbcDecoder.extractStringId(code, nextPos, code.size) == tId) {
                        i18nSlot = slot
                    }
                }
            }
            pos += step
        }
        require(modalSlot >= 0 && i18nSlot >= 0) {
            "Could not resolve modalSlot ($modalSlot) / i18nSlot ($i18nSlot) in GroupConversation t18 fn#${modalFn.index}."
        }
        return modalSlot to i18nSlot
    }

    private fun patchGroupActionHandler(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        t0FnIdx: Int,
        configKeyId: Int,
        actionsSlot: Int,
        authUserIdSlot: Int,
        groupIdSlot: Int,
        modalSlot: Int,
        i18nSlot: Int,
        skipConfirmKeyId: Int,
        label: String,
    ): List<AppliedSite> {
        val fn = doc.readFunctionMeta(t0FnIdx)
        require(!fn.overflowed && (fn.flags and FLAG_HAS_DEBUG_INFO) == 0) {
            "Group action handler fn#${fn.index} uses unsupported header/debug flags."
        }
        val origCode = doc.copySlice(fn.codeOffset, fn.codeSize)

        // Extract the 3 env0 slots from `_t0`: [dismissSlot, reportSlot, selectedMsgSlot].
        val env0Slots = ArrayList<Int>(3)
        var pos = 0
        while (pos < origCode.size) {
            val op = origCode[pos]
            val step = HbcOpcodes.stepInstruction(origCode, pos, origCode.size)
            if (op == OP_LOAD_FROM_ENVIRONMENT || op == OP_LOAD_FROM_ENVIRONMENT_L) {
                env0Slots.add(readEnvSlot(origCode, pos))
            }
            pos += step
        }
        require(env0Slots.size == 3) {
            "Expected 3 env loads in GroupConversation _t0 fn#${fn.index}, found ${env0Slots.size}."
        }
        val dismissSlot = env0Slots[0]
        val reportSlot = env0Slots[1]
        val selectedMsgSlot = env0Slots[2]

        val unsendId = stringIds.getValue("unsend")
        val idStrId = stringIds.getValue("id")
        val senderIdStrId = stringIds.getValue("senderId")
        val deleteMsgId = stringIds.getValue("deleteMessage")
        val bindId = stringIds.getValue("bind")
        val tId = stringIds.getValue("t")
        val titleId = stringIds.getValue("title")
        val messageId = stringIds.getValue("message")
        val textId = stringIds.getValue("text")
        val typeId = stringIds.getValue("type")
        val buttonsId = stringIds.getValue("buttons")
        val onPressId = stringIds.getValue("onPress")
        val confirmTitleId = stringIds.getValue("unsend_message_confirmation_title")
        val confirmBodyId = stringIds.getValue("unsend_message_confirmation_body")
        val cancelId = stringIds.getValue("cancel")
        val destructiveId = stringIds.getValue("destructive")

        // Locals r0..r9 (10) + Call4 outgoing (10) = frameSize 20 (SmallFuncHeader safe, no stack-top ops).
        val newFrameSize = maxOf(fn.frameSize, 20)
        val asm = HbcAssembler(doc, initialReadCacheIndex = 1, initialCapacity = 360)

        val lblMenuTap = asm.createLabel("menuTap")
        val lblReport = asm.createLabel("report")
        val lblDeleteNow = asm.createLabel("deleteNow")
        val lblCheckOwn = asm.createLabel("checkOwn")
        val lblReturnUndef = asm.createLabel("returnUndef")

        // Fast-path: confirmation modal calls `_t0.bind(null, "unsend", msgId)` -> param1 === "unsend", param2 = msgId.
        asm.loadParam(0, 1)
        asm.loadConstString(1, unsendId)
        asm.jStrictNotEqual(0, 1, lblMenuTap)
        asm.getEnvironment(3, 0)
        asm.loadParam(5, 2) // msgId
        asm.jmp(lblDeleteNow)

        // Normal long-press menu tap: dismissMenu(), load selectedMessage.
        asm.bind(lblMenuTap)
        asm.getEnvironment(3, 0)
        asm.loadFromEnv(0, 3, dismissSlot)
        asm.loadConstOp(OP_LOAD_CONST_UNDEFINED, 4)
        asm.call1(0, 0, 4)

        asm.loadFromEnv(6, 3, selectedMsgSlot)
        asm.jmpFalse(6, lblReturnUndef)
        asm.getById(5, 6, idStrId) // r5 = selectedMessage.id

        RNFBConfigGuardRewriter.emitCachedConfigCheck(
            asm = asm,
            doc = doc,
            stringIds = stringIds,
            r0 = 0,
            r1 = 1,
            r2 = 2,
            configKeyId = configKeyId,
            onTrue = lblCheckOwn,
            onFalse = lblReport,
        )

        asm.bind(lblCheckOwn)
        asm.getById(0, 6, senderIdStrId)
        asm.loadFromEnv(1, 3, authUserIdSlot)
        asm.jStrictNotEqual(0, 1, lblReport)

        val lblConfirmModal = asm.createLabel("confirmModal")
        RNFBConfigGuardRewriter.emitCachedConfigCheck(
            asm = asm,
            doc = doc,
            stringIds = stringIds,
            r0 = 0,
            r1 = 1,
            r2 = 2,
            configKeyId = skipConfirmKeyId,
            onTrue = lblDeleteNow,
            onFalse = lblConfirmModal,
        )

        asm.bind(lblConfirmModal)
        // Open GroupConversation's native confirmation modal via env0[modalSlot]({ title, message, buttons }).
        asm.loadConstOp(OP_LOAD_CONST_UNDEFINED, 4)
        asm.getEnvironment(7, 1)
        asm.loadFromEnv(7, 7, i18nSlot)
        asm.getById(7, 7, tId) // r7 = i18n.t

        asm.newObject(6) // r6 = modalConfig
        asm.loadConstString(0, confirmTitleId)
        asm.call2(0, 7, 4, 0)
        asm.putNewOwnById(6, 0, titleId)

        asm.loadConstString(0, confirmBodyId)
        asm.call2(0, 7, 4, 0)
        asm.putNewOwnById(6, 0, messageId)

        asm.newArray(8, 2) // r8 = buttons

        // buttons[0] = { text: t("cancel") }
        asm.newObject(9)
        asm.loadConstString(0, cancelId)
        asm.call2(0, 7, 4, 0)
        asm.putNewOwnById(9, 0, textId)
        asm.putOwnByIndex(8, 9, 0)

        // buttons[1] = { text: t("unsend"), type: "destructive", onPress: _t0.bind(null, "unsend", msgId) }
        asm.newObject(9)
        asm.loadConstString(0, unsendId)
        asm.call2(0, 7, 4, 0)
        asm.putNewOwnById(9, 0, textId)
        asm.loadConstString(0, destructiveId)
        asm.putNewOwnById(9, 0, typeId)

        asm.createClosure(0, 3, t0FnIdx)
        asm.getById(1, 0, bindId)
        asm.loadConstOp(OP_LOAD_CONST_NULL, 2)
        asm.loadConstString(7, unsendId)
        asm.call4(0, 1, 0, 2, 7, 5) // r0 = _t0.bind(null, "unsend", msgId)
        asm.putNewOwnById(9, 0, onPressId)
        asm.putOwnByIndex(8, 9, 1)

        asm.putNewOwnById(6, 8, buttonsId)
        asm.loadFromEnv(0, 3, modalSlot)
        asm.call2(0, 0, 4, 6)
        asm.jmp(lblReturnUndef)

        // Execute deleteMessage(msgId, groupId): expects r3 = env0, r5 = msgId.
        asm.bind(lblDeleteNow)
        asm.loadFromEnv(0, 3, actionsSlot)
        asm.getById(1, 0, deleteMsgId)
        asm.loadFromEnv(2, 3, groupIdSlot)
        asm.call3(0, 1, 0, 5, 2)
        asm.jmp(lblReturnUndef)

        // Stock Report path for other members' messages: env0[reportSlot](msgId).
        asm.bind(lblReport)
        asm.loadConstOp(OP_LOAD_CONST_UNDEFINED, 4)
        asm.loadFromEnv(0, 3, reportSlot)
        asm.call2(0, 0, 4, 5)

        asm.bind(lblReturnUndef)
        asm.loadConstOp(OP_LOAD_CONST_UNDEFINED, 0)
        asm.ret(0)

        return HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = fn,
            newCode = asm.finish(),
            newFrameSize = newFrameSize,
            newHighestReadCacheIndex = maxOf(fn.highestReadCacheIndex, asm.highestReadCacheIndex),
            siteLabel = "$label:groupUnsendHandler",
            explicitExceptionHandlers = emptyList(),
        ).sites
    }

    /**
     * In `createGroupsClient.deleteMessage` generator (`fn#44571`), triggers `env2[syncGroupSlot](groupId)`
     * right after `validateFunctionResponseWithNestedData(res)` so local SQLite updates immediately
     * without waiting for a push event.
     */
    private fun patchGroupDeleteSync(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        label: String,
    ): List<AppliedSite> {
        val fn = RNFBConfigGuardRewriter.findUniqueTarget(
            doc = doc,
            stringIds = stringIds,
            functionName = "?anon_0_",
            requiredStrings = listOf("groupChatOp", "deleteMessage", "group_id", "message_id"),
        )
        require(!fn.overflowed && (fn.flags and FLAG_HAS_DEBUG_INFO) == 0) {
            "createGroupsClient.deleteMessage fn#${fn.index} uses unsupported header/debug flags."
        }
        val syncGroupSlot = resolveSyncGroupSlot(doc, stringIds)
        val origCode = doc.copySlice(fn.codeOffset, fn.codeSize)
        val validateId = stringIds.getValue("validateFunctionResponseWithNestedData")

        var insertOff = -1
        var seenValidate = false
        var pos = 0
        while (pos < origCode.size) {
            val op = origCode[pos]
            val step = HbcOpcodes.stepInstruction(origCode, pos, origCode.size)
            if (HbcDecoder.extractStringId(origCode, pos, origCode.size) == validateId) {
                seenValidate = true
            } else if (seenValidate && op == OP_CALL2) {
                insertOff = pos + step
                break
            }
            pos += step
        }
        require(insertOff >= 0) {
            "Could not locate validateFunctionResponseWithNestedData Call2 in fn#${fn.index}."
        }

        // Preserve frameSize if stack-top calls exist; otherwise expand safely for scratch regs.
        val hasStackTop = HbcDecoder.containsStackTopCallOp(origCode)
        val s0: Int
        val s1: Int
        val s2: Int
        val newFrameSize: Int
        if (hasStackTop) {
            val dead = MomentSaveShareRewriter.findDeadLowRegisters(
                code = origCode,
                atPc = insertOff,
                frameSize = fn.frameSize,
                exclude = emptySet(),
                count = 3,
                exceptionHandlers = HbcRelocator.readExceptionHandlers(doc, fn),
            )
            s0 = dead[0]; s1 = dead[1]; s2 = dead[2]
            newFrameSize = fn.frameSize
        } else {
            s0 = fn.frameSize
            s1 = fn.frameSize + 1
            s2 = fn.frameSize + 2
            newFrameSize = s2 + 1 + HbcOpcodes.CALL2_OUTGOING_SLOTS
        }

        val jumpStub = byteArrayOf(OP_JMP_LONG, 0, 0, 0, 0)
        val insertion = HbcRelocator.insertAndAdjustJumpsWithMap(origCode, insertOff, jumpStub, "groupDeleteSync")
        val body = insertion.code
        val stubOff = insertion.insertedAtPc
        val trampolineOff = body.size
        HbcOpcodes.writeU32Le(body, stubOff + 1, (trampolineOff - stubOff).toLong() and 0xffffffffL)
        val resumePc = insertion.origToNewPc.getValue(insertOff)

        val baseCache = maxOf(fn.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(origCode)) + 1
        val asm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = body.size + 64)
        asm.emitRaw(body)

        // Fire-and-forget syncGroup(groupId) (param 2 = group_id).
        asm.getEnvironment(s0, 2)
        asm.loadFromEnv(s0, s0, syncGroupSlot)
        asm.loadConstOp(OP_LOAD_CONST_UNDEFINED, s1)
        asm.loadParam(s2, 2)
        asm.call2(s0, s0, s1, s2)

        val backOff = asm.pc
        asm.emitByte(OP_JMP_LONG)
        asm.emitI32Le(resumePc - backOff)

        return HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = fn,
            newCode = asm.finish(),
            newFrameSize = newFrameSize,
            newHighestReadCacheIndex = maxOf(fn.highestReadCacheIndex, asm.highestReadCacheIndex),
            siteLabel = "$label:groupDeleteSync",
            exceptionHandlerMap = insertion.origToNewPc,
            exceptionHandlerEndMap = insertion.origEndToNewPc,
        ).sites
    }

    /** Resolves `syncGroup` env2 slot (`17`) dynamically from `createGroupsClient.addReaction` (`fn#44575`). */
    private fun resolveSyncGroupSlot(doc: HbcDocument, stringIds: Map<String, Int>): Int {
        val addReactionFn = RNFBConfigGuardRewriter.findUniqueTarget(
            doc = doc,
            stringIds = stringIds,
            functionName = "?anon_0_",
            requiredStrings = listOf("applyOptimisticReactionAdded", "Failed to add group reaction"),
        )
        val code = doc.copySlice(addReactionFn.codeOffset, addReactionFn.codeSize)
        val optimisticId = stringIds.getValue("applyOptimisticReactionAdded")
        var seenOptimistic = false
        var pos = 0
        while (pos < code.size) {
            val op = code[pos]
            val step = HbcOpcodes.stepInstruction(code, pos, code.size)
            if (HbcDecoder.extractStringId(code, pos, code.size) == optimisticId) {
                seenOptimistic = true
            } else if (seenOptimistic && (op == OP_LOAD_FROM_ENVIRONMENT || op == OP_LOAD_FROM_ENVIRONMENT_L)) {
                val slot = readEnvSlot(code, pos)
                // Skip `env[0]` (storage); the first non-zero load after applyOptimisticReactionAdded is `syncGroup` (17).
                if (slot != 0) return slot
            }
            pos += step
        }
        error("Could not resolve syncGroup env slot from addReaction fn#${addReactionFn.index}.")
    }

    /**
     * In `useCurrentHistoryMoment` (`fn#38601`), intercepts `canDelete` (`r5`) immediately after
     * its defining `OP_NOT` instruction (before React Compiler's memo-cache comparison) and sets
     * `rVal = true` when active so unmerged/stuck local moments expose `Delete` with zero memo
     * thrashing. Preserves `orig.frameSize` (`22`, stack-top `Call`-safe) and composes cleanly in
     * both `FWD` and `REV` orders with `MomentSaveShareRewriter.patchUseCurrentHistoryMoment` (`canShare`).
     */
    private fun patchHistoryCanDelete(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        configKeyId: Int,
        label: String,
    ): List<AppliedSite> {
        val fn = RNFBConfigGuardRewriter.findUniqueTarget(
            doc = doc,
            stringIds = stringIds,
            functionName = "useCurrentHistoryMoment",
            requiredStrings = listOf("celebrity", "canShare", "isOwnMoment"),
        )
        require(!fn.overflowed && (fn.flags and FLAG_HAS_DEBUG_INFO) == 0) {
            "useCurrentHistoryMoment fn#${fn.index} uses unsupported header/debug flags."
        }
        val origCode = doc.copySlice(fn.codeOffset, fn.codeSize)
        val canDeleteId = stringIds.getValue("canDelete")

        var putCanDeleteOff = -1
        var valReg = -1
        val insnPcs = ArrayList<Int>(origCode.size / 3 + 1)
        var pos = 0
        while (pos < origCode.size) {
            insnPcs.add(pos)
            val op = origCode[pos]
            val step = HbcOpcodes.stepInstruction(origCode, pos, origCode.size)
            val isPut = op == OP_PUT_NEW_OWN_BY_ID_SHORT || op == OP_PUT_NEW_OWN_BY_ID || op == OP_PUT_NEW_OWN_BY_ID_LONG
            if (isPut && HbcDecoder.extractStringId(origCode, pos, origCode.size) == canDeleteId) {
                require(putCanDeleteOff < 0) { "Ambiguous PutNewOwnById 'canDelete' in fn#${fn.index}." }
                putCanDeleteOff = pos
                valReg = origCode[pos + 2].toInt() and 0xff
            }
            pos += step
        }
        require(putCanDeleteOff >= 0 && valReg >= 0) {
            "Could not locate PutNewOwnById 'canDelete' in fn#${fn.index}."
        }

        // Walk backward from PutNewOwnById('canDelete') to locate its defining `OP_NOT valReg, ...`
        // BEFORE React Compiler's memo-slot comparison so canDelete never causes memo cache thrashing.
        var notPc = -1
        for (i in insnPcs.indices.reversed()) {
            val pc = insnPcs[i]
            if (pc >= putCanDeleteOff) continue
            if (origCode[pc] == OP_NOT && (origCode[pc + 1].toInt() and 0xff) == valReg) {
                notPc = pc
                break
            }
        }
        require(notPc >= 0) {
            "Could not locate defining OP_NOT for canDelete r$valReg before +$putCanDeleteOff in fn#${fn.index}."
        }
        val insertOff = notPc + 3

        val scratch = MomentSaveShareRewriter.findDeadLowRegisters(
            code = origCode,
            atPc = insertOff,
            frameSize = fn.frameSize,
            exclude = setOf(valReg),
            count = 3,
            exceptionHandlers = HbcRelocator.readExceptionHandlers(doc, fn),
        )
        val (s0, s1, s2) = scratch

        val jumpStub = byteArrayOf(OP_JMP_LONG, 0, 0, 0, 0)
        val insertion = HbcRelocator.insertAndAdjustJumpsWithMap(
            origCode = origCode,
            insertOff = insertOff,
            insertedBlock = jumpStub,
            label = "historyCanDelete",
            redirectTargetsAtInsertOff = true,
        )
        val body = insertion.code
        val stubOff = insertion.insertedAtPc
        val trampolineOff = body.size
        HbcOpcodes.writeU32Le(body, stubOff + 1, (trampolineOff - stubOff).toLong() and 0xffffffffL)
        val resumePc = insertion.origToNewPc.getValue(insertOff)

        val baseCache = maxOf(fn.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(origCode)) + 1
        val asm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = body.size + 140)
        asm.emitRaw(body)

        val lblForce = asm.createLabel("forceCanDelete")
        val lblResume = asm.createLabel("resume")
        RNFBConfigGuardRewriter.emitCachedConfigCheck(
            asm = asm,
            doc = doc,
            stringIds = stringIds,
            r0 = s0,
            r1 = s1,
            r2 = s2,
            configKeyId = configKeyId,
            onTrue = lblForce,
            onFalse = lblResume,
        )

        asm.bind(lblForce)
        asm.loadConstOp(OP_LOAD_CONST_TRUE, valReg)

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
            siteLabel = "$label:historyCanDelete",
            exceptionHandlerMap = insertion.origToNewPc,
            exceptionHandlerEndMap = insertion.origEndToNewPc,
        ).sites
    }

    /**
     * When `skipConfirmation = true`, wraps DM unsend confirmation modal (`fn#55481` `'t16'`) so
     * it invokes `env0[deleteChatMsgSlot](messageUid)` directly when active.
     */
    private fun patchDmSkipConfirmation(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        configKey: String,
        label: String,
    ): List<AppliedSite> {
        val fn = RNFBConfigGuardRewriter.findUniqueTarget(
            doc = doc,
            stringIds = stringIds,
            functionName = "t16",
            requiredStrings = listOf("unsend_message_confirmation_title", "unsend_message_confirmation_body"),
        )
        val code = doc.copySlice(fn.codeOffset, fn.codeSize)
        var onPressFnIdx = -1
        var pos = 0
        while (pos < code.size) {
            val op = code[pos]
            val step = HbcOpcodes.stepInstruction(code, pos, code.size)
            if (op == OP_CREATE_CLOSURE || op == OP_CREATE_CLOSURE_LONG_INDEX) {
                onPressFnIdx = if (op == OP_CREATE_CLOSURE) {
                    HbcOpcodes.readU16Le(code, pos + 3)
                } else {
                    HbcOpcodes.readU32Le(code, pos + 3).toInt()
                }
            }
            pos += step
        }
        require(onPressFnIdx >= 0) { "Could not locate DM unsend onPress closure in fn#${fn.index}." }

        val onPressMeta = doc.readFunctionMeta(onPressFnIdx)
        val onPressCode = doc.copySlice(onPressMeta.codeOffset, onPressMeta.codeSize)
        val deleteChatMsgSlot = findFirstEnvLoadAtDepth(onPressCode, targetDepth = 1)

        return RNFBConfigGuardRewriter.guardFunctionBody(
            doc = doc,
            stringIds = stringIds,
            orig = fn,
            configKey = configKey,
            siteLabel = "$label:dmSkipConfirm",
        ) { asm ->
            asm.getEnvironment(0, 0)
            asm.loadFromEnv(0, 0, deleteChatMsgSlot)
            asm.loadConstOp(OP_LOAD_CONST_UNDEFINED, 1)
            asm.loadParam(2, 1) // messageUid
            asm.call2(0, 0, 1, 2)
            asm.loadConstOp(OP_LOAD_CONST_UNDEFINED, 0)
            asm.ret(0)
        }.sites
    }

    /**
     * When `skipConfirmation = true`, bypasses the History delete confirmation modals in
     * `confirmDelete` (`fn#38426`) and calls `env2[deleteMomentSlot](moment, isOwnMoment)` directly.
     */
    private fun patchHistorySkipConfirmation(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        configKeyId: Int,
        label: String,
    ): List<AppliedSite> {
        val fn = RNFBConfigGuardRewriter.findUniqueTarget(
            doc = doc,
            stringIds = stringIds,
            functionName = "?anon_0_",
            requiredStrings = listOf("hasDeletedFirstPhoto", "user"),
        )
        require(!fn.overflowed && (fn.flags and FLAG_HAS_DEBUG_INFO) == 0) {
            "History confirmDelete fn#${fn.index} uses unsupported header/debug flags."
        }
        val deleteMomentSlot = resolveHistoryDeleteMomentSlot(doc, stringIds)
        val origCode = doc.copySlice(fn.codeOffset, fn.codeSize)
        val userId = stringIds.getValue("user")

        // Find `GetByIdShort rUser, rMoment, "user"` (`+0025`) and the preceding `LoadFromEnvironment ..., authSlot`
        // loaded specifically from `GetEnvironment env2Reg, 2`.
        var insertOff = -1
        var momentReg = -1
        var env2Reg = -1
        var authSlot = -1
        var completeOff = -1
        var pos = 0
        while (pos < origCode.size) {
            val op = origCode[pos]
            val step = HbcOpcodes.stepInstruction(origCode, pos, origCode.size)
            if (op == OP_GET_ENVIRONMENT && (origCode[pos + 2].toInt() and 0xff) == 2) {
                env2Reg = origCode[pos + 1].toInt() and 0xff
            }
            val load = HbcDecoder.decodeLoadFromEnvironment(origCode, pos, origCode.size)
            if (load != null && load.envReg == env2Reg && authSlot < 0) {
                authSlot = load.slot
            }
            if ((op == OP_GET_BY_ID_SHORT || op == OP_GET_BY_ID || op == OP_GET_BY_ID_LONG) &&
                HbcDecoder.extractStringId(origCode, pos, origCode.size) == userId && insertOff < 0
            ) {
                insertOff = pos
                momentReg = origCode[pos + 2].toInt() and 0xff
            }
            if (op == HbcOpcodes.OP_COMPLETE_GENERATOR && completeOff < 0) {
                // Use the earliest clean `LoadConstUndefined; CompleteGenerator; Ret` exit or `+0020`.
                completeOff = pos
            }
            pos += step
        }
        require(insertOff >= 0 && momentReg >= 0 && authSlot >= 0 && completeOff >= 0) {
            "Could not locate History confirmDelete bypass anchors in fn#${fn.index}."
        }

        // Expand frameSize cleanly (no stack-top calls in fn#38426): allocate 5 scratch regs for Call3.
        val base = fn.frameSize
        val newFrameSize = base + 5 + HbcOpcodes.CALL_HEADER_SLOTS + 3 // Call3 = 9 outgoing slots
        val jumpStub = byteArrayOf(OP_JMP_LONG, 0, 0, 0, 0)
        val insertion = HbcRelocator.insertAndAdjustJumpsWithMap(origCode, insertOff, jumpStub, "historySkipConfirm")
        val body = insertion.code
        val stubOff = insertion.insertedAtPc
        val trampolineOff = body.size
        HbcOpcodes.writeU32Le(body, stubOff + 1, (trampolineOff - stubOff).toLong() and 0xffffffffL)
        val resumePc = insertion.origToNewPc.getValue(insertOff)

        val baseCache = maxOf(fn.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(origCode)) + 1
        val asm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = body.size + 180)
        asm.emitRaw(body)

        val lblSkip = asm.createLabel("skipConfirm")
        val lblResume = asm.createLabel("resume")
        RNFBConfigGuardRewriter.emitCachedConfigCheck(
            asm = asm,
            doc = doc,
            stringIds = stringIds,
            r0 = base,
            r1 = base + 1,
            r2 = base + 2,
            configKeyId = configKeyId,
            onTrue = lblSkip,
            onFalse = lblResume,
        )

        asm.bind(lblSkip)
        // Compute isOwn = (moment.user === env2[authSlot]), call env2[deleteMomentSlot](moment, isOwn), CompleteGenerator, Ret undef.
        val lblOwnTrue = asm.createLabel("ownTrue")
        val lblDoDelete = asm.createLabel("doDelete")
        asm.getEnvironment(base, 2)
        asm.getById(base + 1, momentReg, userId)
        asm.loadFromEnv(base + 2, base, authSlot)
        asm.loadConstOp(OP_LOAD_CONST_FALSE, base + 3)
        asm.jStrictEqual(base + 1, base + 2, lblOwnTrue)
        asm.jmp(lblDoDelete)
        asm.bind(lblOwnTrue)
        asm.loadConstOp(OP_LOAD_CONST_TRUE, base + 3)
        asm.bind(lblDoDelete)
        asm.loadFromEnv(base + 1, base, deleteMomentSlot)
        asm.loadConstOp(OP_LOAD_CONST_UNDEFINED, base + 4)
        asm.call3(base + 1, base + 1, base + 4, momentReg, base + 3)
        asm.emitByte(HbcOpcodes.OP_COMPLETE_GENERATOR)
        asm.ret(base + 4)

        asm.bind(lblResume)
        val backOff = asm.pc
        asm.emitByte(OP_JMP_LONG)
        asm.emitI32Le(resumePc - backOff)

        return HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = fn,
            newCode = asm.finish(),
            newFrameSize = newFrameSize,
            newHighestReadCacheIndex = maxOf(fn.highestReadCacheIndex, asm.highestReadCacheIndex),
            siteLabel = "$label:historySkipConfirm",
            exceptionHandlerMap = insertion.origToNewPc,
            exceptionHandlerEndMap = insertion.origEndToNewPc,
        ).sites
    }

    /** Resolves `deleteMoment` env slot (`44`) dynamically from `delete_first_photo_alert_title` modal's `onPress`. */
    private fun resolveHistoryDeleteMomentSlot(doc: HbcDocument, stringIds: Map<String, Int>): Int {
        val alertFn = RNFBConfigGuardRewriter.findUniqueTarget(
            doc = doc,
            stringIds = stringIds,
            functionName = "",
            requiredStrings = listOf("delete_first_photo_alert_title", "delete_photo_globally_confirmation"),
        )
        val code = doc.copySlice(alertFn.codeOffset, alertFn.codeSize)
        var lastClosureFnIdx = -1
        var pos = 0
        while (pos < code.size) {
            val op = code[pos]
            val step = HbcOpcodes.stepInstruction(code, pos, code.size)
            if (op == OP_CREATE_CLOSURE || op == OP_CREATE_CLOSURE_LONG_INDEX) {
                lastClosureFnIdx = if (op == OP_CREATE_CLOSURE) {
                    HbcOpcodes.readU16Le(code, pos + 3)
                } else {
                    HbcOpcodes.readU32Le(code, pos + 3).toInt()
                }
            }
            pos += step
        }
        require(lastClosureFnIdx >= 0) { "Could not locate delete onPress closure in fn#${alertFn.index}." }
        val onPressMeta = doc.readFunctionMeta(lastClosureFnIdx)
        val onPressCode = doc.copySlice(onPressMeta.codeOffset, onPressMeta.codeSize)
        return findFirstEnvLoadAtDepth(onPressCode, targetDepth = 1)
    }

    private fun isStoreToEnv(op: Byte): Boolean =
        op == OP_STORE_TO_ENV || op == OP_STORE_TO_ENV_L || op == OP_STORE_NP_TO_ENV || op == OP_STORE_NP_TO_ENV_L

    private fun readEnvSlot(code: ByteArray, pos: Int): Int {
        val op = code[pos]
        return when (op) {
            OP_LOAD_FROM_ENVIRONMENT -> code[pos + 3].toInt() and 0xff
            OP_LOAD_FROM_ENVIRONMENT_L -> HbcOpcodes.readU16Le(code, pos + 3)
            OP_STORE_TO_ENV, OP_STORE_NP_TO_ENV -> code[pos + 2].toInt() and 0xff
            OP_STORE_TO_ENV_L, OP_STORE_NP_TO_ENV_L -> HbcOpcodes.readU16Le(code, pos + 2)
            else -> error("Not an environment load/store opcode at +$pos.")
        }
    }

    private fun findNextStoreToEnvSlot(code: ByteArray, startPos: Int, maxInsns: Int): Int {
        var pos = startPos
        var count = 0
        while (pos < code.size && count < maxInsns) {
            val op = code[pos]
            if (isStoreToEnv(op)) return readEnvSlot(code, pos)
            pos += HbcOpcodes.stepInstruction(code, pos, code.size)
            count++
        }
        return -1
    }

    private fun findFirstEnvLoadAtDepth(code: ByteArray, targetDepth: Int): Int {
        var curDepth = -1
        var pos = 0
        while (pos < code.size) {
            val op = code[pos]
            val step = HbcOpcodes.stepInstruction(code, pos, code.size)
            if (op == OP_GET_ENVIRONMENT) {
                curDepth = code[pos + 2].toInt() and 0xff
            } else if ((op == OP_LOAD_FROM_ENVIRONMENT || op == OP_LOAD_FROM_ENVIRONMENT_L) && curDepth == targetDepth) {
                return readEnvSlot(code, pos)
            }
            pos += step
        }
        error("Could not find LoadFromEnvironment at depth $targetDepth.")
    }
}
