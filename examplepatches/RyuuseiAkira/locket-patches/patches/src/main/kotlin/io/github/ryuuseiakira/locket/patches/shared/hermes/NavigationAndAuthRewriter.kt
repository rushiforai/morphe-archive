// patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/shared/hermes/NavigationAndAuthRewriter.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Navigation and authentication Hermes HBC v96 rewriter (app/chat lock, default start tab, email login)

package io.github.ryuuseiakira.locket.patches.shared.hermes

import io.github.ryuuseiakira.locket.patches.shared.hermes.CommandChannelRewriter.emitVolumeBridgeSignal
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcDocument.Companion.MAX_SMALL_FRAME_SIZE
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.CALL2_OUTGOING_SLOTS
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.CALL3_OUTGOING_SLOTS
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_CALL3
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_CREATE_CLOSURE
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_CREATE_CLOSURE_LONG_INDEX
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_JMP_LONG
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_CONST_TRUE
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_CONST_UNDEFINED
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_NEW_ARRAY
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_STRICT_EQ
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcRewriterUtils.allocateFreshScratchRegs
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcRewriterUtils.collectPlainCreateClosureTargets
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcRewriterUtils.readGetByIdStringId
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcRewriterUtils.readLoadConstStringId
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcRewriterUtils.readPutByIdStringId
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcRewriterUtils.requireSmallMutableFn

/**
 * Hermes HBC v96 rewriter for app navigation and authentication flows:
 *
 * - [applyAppChatLock]: guards `HomeTabs` chat focus/active navigation with the native lock bridge.
 * - [applyDefaultStartTab]: configures initial route (`HomeTabs`) and mount-time history scroll.
 * - [applyShowEmailLogin]: guards `androidAuthConfig()` to return Locket's bundled email-first
 *   `auth_config` JSON so Remote Config cannot hide email sign-in / sign-up.
 */
internal object NavigationAndAuthRewriter {

    private const val HISTORY_SCROLL_DELAY_MS = 120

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
        val factoryCandidates = collectPlainCreateClosureTargets(homeTabsCode).distinct().map { doc.readFunctionMeta(it) }
            .filter { fn -> HbcDecoder.containsAllStringRefs(doc, fn, listOf(focusId)) }
        require(factoryCandidates.size == 1) {
            "Expected 1 screenListeners factory closure in HomeTabs, found ${factoryCandidates.size}."
        }
        val factoryCode = doc.copySlice(factoryCandidates.single().codeOffset, factoryCandidates.single().codeSize)
        val focusCandidates = collectPlainCreateClosureTargets(factoryCode).distinct().map { doc.readFunctionMeta(it) }
            .filter { fn -> HbcDecoder.containsAllStringRefs(doc, fn, listOf(logTabId, nameId)) }
        require(focusCandidates.size == 1) {
            "Expected 1 focus listener closure in HomeTabs screenListeners, found ${focusCandidates.size}."
        }
        val orig = focusCandidates.single()
        requireSmallMutableFn(orig, "HomeTabs focus")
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
            stringIds = stringIds,
            rMod = s0,
            rTmp0 = s1,
            rTmp1 = s2,
            rTmp2 = s3,
            parts = listOf("locket", ":", "lock", ":", "Home"),
        )

        asm.bind(lblBack)
        asm.jmpAbsolute(resumePc)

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
        requireSmallMutableFn(orig, "HomeTabs")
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
            stringIds = stringIds,
            rMod = s0,
            rTmp0 = s1,
            rTmp1 = s2,
            rTmp2 = s3,
            parts = listOf("locket", ":", "lock", ":", "0"),
        )

        asm.bind(lblBack)
        asm.jmpAbsolute(resumePc)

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
        requireSmallMutableFn(orig, "HomeTabs")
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
        asm.jmpAbsolute(resumePc)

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
        requireSmallMutableFn(orig, "Home mount useEffect")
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

    private fun findHomeTabs(doc: HbcDocument, stringIds: Map<String, Int>): FunctionMeta =
        RNFBConfigGuardRewriter.findUniqueTarget(
            doc = doc,
            stringIds = stringIds,
            functionName = "HomeTabs",
            requiredStrings = listOf("HomeTabsProvider", "ConversationStack", "Conversation", "GroupConversation"),
        )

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
}
