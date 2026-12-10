// patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/shared/hermes/CoverScreenRewriter.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Reactive cover screen & Galaxy Z Flip Flex Window HBC v96 coordinator + shared helpers

package io.github.ryuuseiakira.locket.patches.shared.hermes

import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcDocument.Companion.MAX_SMALL_FRAME_SIZE
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.CALL4_OUTGOING_SLOTS
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_CREATE_ENVIRONMENT
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_DIV
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_GET_ENVIRONMENT
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_CONST_NULL
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_CONST_TRUE
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_CONST_UNDEFINED
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_RET
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcRewriterUtils.collectInsnPcs
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcRewriterUtils.decodeStoreEnv
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcRewriterUtils.findUniqueRet
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcRewriterUtils.maxReferencedReg
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcRewriterUtils.requireSmallMutableFn

/**
 * Implements the **Cover screen & Z Flip layout** Hermes HBC v96 rewriter with **zero bytes
 * modified in `Home` (`fn#52236`)** and 100% dynamic structural discovery across Locket bundles:
 *
 * 1. **`useDimensions` module init (`fn#30265`/`30266`)**: persists the already-required
 *    `react-native` module object into a new environment slot (`envSize + 1`) so `useDimensions`
 *    can subscribe to `rn.useWindowDimensions()` live.
 * 2. **`useDimensions` hook (`fn#30270`/`30271`)**: calls `rn.useWindowDimensions()` alongside
 *    `useSafeAreaInsets()`, reads `RNFBConfigModule` (`screenLayout`, `displayMode`,
 *    `containerLayout`, `barStyle`), computes Split Studio / Compact Vertical or 100% stock tall
 *    dimensions, caches by `(dimKey, stateKey)` in `c(3)`, and publishes the live snapshot onto
 *    `globalThis.layoutState` using only pre-existing HBC identifiers (zero new strings).
 * 3. **`Home` module init `styles` (`fn#52216`) + `Home` export getter (`fn#52221`)**: installs
 *    sentinel-bound `Object.defineProperty` getters on `styles.dotsContainer` and `styles.bottom`
 *    so Split Studio lifts `dotsContainer` into `position: 'absolute'` inside the viewfinder bottom
 *    edge and trims `styles.bottom`'s hardcoded `paddingBottom: 40` down to `4`.
 * 4. **`Home`'s 4 compact style `useMemo` closures (`container`, `image`, `mainButtons`,
 *    `mainButton`)**: keep `container` in stock `flexDirection: 'column'` at all times (never
 *    mutating `flexDirection` / `flexWrap` on Reanimated's `Animated.View`, avoiding Fabric/Yoga
 *    `row -> column` `computedFlexBasis` retention on unfold), position Split Studio's right thumb
 *    rail cleanly beside the left-aligned 1:1 viewfinder via `position: 'absolute'`, and explicitly
 *    reset every cover-added Yoga property (`position`, `top`, `right`, `left`, `width`, `height`,
 *    `alignSelf`, `marginLeft`, `marginTop`, `flex`/`flexGrow`/`flexShrink`/`flexBasis`,
 *    `paddingTop`, `justifyContent`, `alignItems`, `transform`) when unfolded.
 * 5. **`CAPTURE_BUTTON_WIDTH_RATIO` & `CAPTURE_BUTTON_BORDER_RATIO` getters**: return
 *    `layoutState.scale` (`shutterPx / stockSafeH`) and `layoutState.borderWidth` (`max(0.0055, 3.8 / stockSafeH)`)
 *    on cover screens for bold `56–82 dp` Split Studio (`58–68 dp` Vertical) touch targets with a crisp `~3.8 dp` gold ring.
 * 6. **`NAV_BAR_RESERVED_HEIGHT` getter & `FloatingNavBar`**: returns `layoutState.height`
 *    (`6` / `50` / `78`), hides `FloatingNavBar` AFTER all React hooks run (at the final `Ret`,
 *    preserving hook order across live fold/unfold), and scales the `compact` pill to `0.86x`
 *    without overriding Reanimated's animated opacity/transform style.
 * 7. **Cover polish & History right-rail sites**: `HistoryCell`'s 3 style `useMemo` closures,
 *    `FloatingNavBarAccessories`, `HomeBottomSection`, `QrCodeDiscoveryTooltip`, `FloatingHeader`
 *    (hidden by default on cover, revealable on demand via cover swipe-down gesture as a `54 dp`
 *    frosted top bar), `HomeHeader`, `REACTION_BAR_NAV_GAP` (`24 -> 6`), `REACTION_BAR_HEIGHT`
 *    (`56 -> 0`), live module-init style getters for `SendReaction` (56 dp vertical glass capsule,
 *    hidden text label), `HistoryScreen` (vertically centered right rail, stock `overflow: 'hidden'`
 *    on wrapper), `HistoryCell` (left-aligned photo + compact captions), `HistoryCellBottomData`
 *    (compact `30 dp` regular & group metadata strips), `ReactionSelectorWithEmojiPicker` (vertical
 *    5-icon column with `22 sp` emojis, zero double-scaling), `ActivitySharedStyles`, `ActivityPill`
 *    (incl. vertical `loadingContent`), `StackedAvatars` (vertical `1.0x` crescent-cutout overlap),
 *    and `HomeTabHeader` (`54 dp` height + `14 dp` cover horizontal padding when revealed), plus live
 *    fold/unfold remount keys on `History` `reactionBar` & `HistoryCell` `HistoryCellBottomData` and
 *    `SendReaction`'s `hideTextReply: !(layoutState?.active)` prop — `44` relocated sites total,
 *    `0` bytes touched in `Home`, `0` new HBC strings.
 */
internal object CoverScreenRewriter {

    fun applyCoverScreenLayout(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.CoverScreenLayout,
        label: String = mutation.label,
    ): RelocationResult {
        val sites = ArrayList<AppliedSite>(44)

        // Sites 1–2: useDimensions module init + useDimensions hook
        sites.addAll(CoverScreenDimensionsRewriter.apply(doc, stringIds, mutation, label))

        // Sites 3–6b: Home module init/getter, Home style memos, capture/nav getters, FloatingNavBar
        sites.addAll(CoverScreenHomeRewriter.applyPrimarySites(doc, stringIds, label))

        // Site 7: HistoryCell's 3 compact style useMemo closures (0 bytes modified in HistoryCell!)
        sites.addAll(CoverScreenHistoryRewriter.applyHistoryCellMemos(doc, stringIds, label))

        // Sites 8–12: FloatingNavBarAccessories, HomeBottomSection, QrCodeDiscoveryTooltip, FloatingHeader, HomeHeader
        sites.addAll(CoverScreenHomeRewriter.applyOverlayAndHeaderSites(doc, stringIds, label))

        // Sites 13a–23: REACTION_BAR_HEIGHT, right-rail module styles, remount keys, SendReaction hideTextReply
        sites.addAll(CoverScreenHistoryRewriter.applyReactionAndRailSites(doc, stringIds, label))

        // Site 24: HomeTabHeader + HomeTabHeaderStyles
        sites.addAll(CoverScreenHomeRewriter.applyHomeTabHeaderSites(doc, stringIds, label))

        return RelocationResult(sites)
    }

    // =========================================================================
    // SHARED STYLE MEMO, EXPORTED GETTER & POST-HOOK HELPERS
    // =========================================================================

    internal fun patchStyleMemoClosure(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        targetFn: FunctionMeta,
        siteLabel: String,
        emitInactiveReset: ((asm: HbcAssembler, rRet: Int, s1: Int, s2: Int, s3: Int) -> Unit)? = null,
        emitCoverOverride: (asm: HbcAssembler, rRet: Int, rState: Int, s1: Int, s2: Int, s3: Int, lblDone: HbcAssembler.Label) -> Unit,
    ): RelocationResult {
        val orig = doc.readFunctionMeta(targetFn.index)
        val origCode = doc.copySlice(orig.codeOffset, orig.codeSize)
        requireSmallMutableFn(orig, siteLabel, rejectStackTopCalls = true, code = origCode)
        val (retPc, retReg) = findUniqueRet(origCode, siteLabel)

        val layoutStateId = stringIds.getValue("layoutState")
        val activeId = stringIds.getValue("active")

        val baseReg = maxReferencedReg(origCode, orig.frameSize) + 1
        val (s0, s1, s2, s3) = listOf(baseReg, baseReg + 1, baseReg + 2, baseReg + 3)
        val newFrameSize = maxOf(orig.frameSize, baseReg + 4)
        require(newFrameSize <= MAX_SMALL_FRAME_SIZE) {
            "$siteLabel fn#${orig.index} frameSize=$newFrameSize exceeds small header."
        }

        val baseCache = maxOf(orig.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(origCode)) + 1
        val insAsm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = 256)
        val lblInactive = insAsm.createLabel("memoInactive")
        val lblDone = insAsm.createLabel("memoDone")

        // s0 = globalThis.layoutState; if (!s0 || !s0.active) goto lblInactive
        emitGuardLayoutStateActive(insAsm, layoutStateId, activeId, rState = s0, rTmp1 = s1, rTmp2 = s2, lblSkip = lblInactive)

        emitCoverOverride(insAsm, retReg, s0, s1, s2, s3, lblDone)
        if (emitInactiveReset != null) {
            insAsm.jmp(lblDone)
            insAsm.bind(lblInactive)
            emitInactiveReset(insAsm, retReg, s1, s2, s3)
        } else {
            insAsm.bind(lblInactive)
        }
        insAsm.bind(lblDone)

        val outcome = HbcRelocator.insertAndAdjustJumpsWithMap(
            origCode = origCode,
            insertOff = retPc,
            insertedBlock = insAsm.finish(),
            label = siteLabel,
            redirectTargetsAtInsertOff = true,
        )

        return HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = orig,
            newCode = outcome.code,
            newFrameSize = newFrameSize,
            newHighestReadCacheIndex = maxOf(orig.highestReadCacheIndex, insAsm.highestReadCacheIndex),
            siteLabel = siteLabel,
            exceptionHandlerMap = outcome.origToNewPc,
            exceptionHandlerEndMap = outcome.origEndToNewPc,
        )
    }

    // =========================================================================
    // SITE 5 & 6a: CAPTURE_BUTTON_WIDTH_RATIO & NAV_BAR_RESERVED_HEIGHT GETTERS
    // =========================================================================

    internal fun findExportedGetter(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        moduleRequiredStrings: List<String>,
        exportName: String,
    ): FunctionMeta {
        val emptyId = stringIds.getValue("")
        val getId = stringIds.getValue("get")
        val exportId = stringIds.getValue(exportName)
        val reqIds = moduleRequiredStrings.map(stringIds::getValue)

        val modCandidates = doc.functionsNamed(emptyId).filter { fn ->
            fn.paramCount == 8 && HbcDecoder.containsAllStringRefs(doc, fn, reqIds)
        }
        require(modCandidates.size == 1) {
            "Expected 1 module init defining '$exportName', found ${modCandidates.size}."
        }
        val modFn = modCandidates.single()
        val code = doc.copySlice(modFn.codeOffset, modFn.codeSize)
        val pcs = collectInsnPcs(code)

        var getterFn: FunctionMeta? = null
        for (i in 0 until pcs.size - 2) {
            val cl = HbcDecoder.decodeCreateClosure(code, pcs[i], generatorsOnly = false) ?: continue
            val put = HbcDecoder.decodePutNewOwnById(code, pcs[i + 1]) ?: continue
            if (put.stringId == getId &&
                put.valReg == cl.dstReg &&
                HbcDecoder.matchLoadConstString(code, pcs[i + 2], exportId) != null
            ) {
                require(getterFn == null) { "Multiple '$exportName' getters in fn#${modFn.index}." }
                getterFn = doc.readFunctionMeta(cl.funcIdx)
            }
        }
        require(getterFn != null) {
            "Could not locate exported getter for '$exportName' in fn#${modFn.index}."
        }
        return getterFn
    }

    internal fun patchLayoutStateNumberGetter(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        orig: FunctionMeta,
        statePropName: String,
        siteLabel: String,
    ): RelocationResult {
        val meta = doc.readFunctionMeta(orig.index)
        val origCode = doc.copySlice(meta.codeOffset, meta.codeSize)
        requireSmallMutableFn(meta, siteLabel, rejectStackTopCalls = true, code = origCode)

        val layoutStateId = stringIds.getValue("layoutState")
        val activeId = stringIds.getValue("active")
        val propId = stringIds.getValue(statePropName)

        val newFrameSize = maxOf(meta.frameSize, 4)
        val baseCache = maxOf(meta.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(origCode)) + 1
        val asm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = origCode.size + 64)
        val lblOrig = asm.createLabel("getterOrig")

        emitGuardLayoutStateActive(asm, layoutStateId, activeId, rState = 0, rTmp1 = 1, rTmp2 = 2, lblSkip = lblOrig)
        asm.getProp(0, 0, 2, propId)
        asm.ret(0)

        asm.bind(lblOrig)
        for (r in 0 until minOf(3, orig.frameSize)) {
            asm.loadConstOp(OP_LOAD_CONST_UNDEFINED, r)
        }
        val prefixLen = asm.pc
        asm.emitRaw(origCode)

        return HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = meta,
            newCode = asm.finish(),
            newFrameSize = newFrameSize,
            newHighestReadCacheIndex = maxOf(meta.highestReadCacheIndex, asm.highestReadCacheIndex),
            siteLabel = siteLabel,
            exceptionHandlerDelta = prefixLen,
        )
    }

    internal fun patchCoverConstNumberGetter(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        orig: FunctionMeta,
        coverValue: Int,
        siteLabel: String,
    ): RelocationResult {
        val meta = doc.readFunctionMeta(orig.index)
        val origCode = doc.copySlice(meta.codeOffset, meta.codeSize)
        requireSmallMutableFn(meta, siteLabel, rejectStackTopCalls = true, code = origCode)

        val layoutStateId = stringIds.getValue("layoutState")
        val activeId = stringIds.getValue("active")

        val newFrameSize = maxOf(meta.frameSize, 4)
        val baseCache = maxOf(meta.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(origCode)) + 1
        val asm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = origCode.size + 64)
        val lblOrig = asm.createLabel("constGetterOrig")

        emitGuardLayoutStateActive(asm, layoutStateId, activeId, rState = 0, rTmp1 = 1, rTmp2 = 2, lblSkip = lblOrig)
        asm.loadConstInt(0, coverValue)
        asm.ret(0)

        asm.bind(lblOrig)
        for (r in 0 until minOf(3, orig.frameSize)) {
            asm.loadConstOp(OP_LOAD_CONST_UNDEFINED, r)
        }
        val prefixLen = asm.pc
        asm.emitRaw(origCode)

        return HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = meta,
            newCode = asm.finish(),
            newFrameSize = newFrameSize,
            newHighestReadCacheIndex = maxOf(meta.highestReadCacheIndex, asm.highestReadCacheIndex),
            siteLabel = siteLabel,
            exceptionHandlerDelta = prefixLen,
        )
    }

    // =========================================================================
    // SITES 9 & 10: POST-HOOK active -> null (HomeBottomSection & QrCodeDiscoveryTooltip)
    // =========================================================================

    internal fun patchPostHookNullWhenCoverActive(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        functionName: String,
        requiredStrings: List<String>,
        siteLabel: String,
        onlyWhenNavVisible: Boolean = false,
    ): RelocationResult {
        val targetFn = RNFBConfigGuardRewriter.findUniqueTarget(
            doc = doc,
            stringIds = stringIds,
            functionName = functionName,
            requiredStrings = requiredStrings,
        )
        val origCode = doc.copySlice(targetFn.codeOffset, targetFn.codeSize)
        requireSmallMutableFn(targetFn, functionName, rejectStackTopCalls = true, code = origCode)
        val (retPc, retReg) = findUniqueRet(origCode, siteLabel)

        val layoutStateId = stringIds.getValue("layoutState")
        val activeId = stringIds.getValue("active")

        val baseReg = maxReferencedReg(origCode, targetFn.frameSize) + 1
        val (s0, s1, s2, s3) = listOf(baseReg, baseReg + 1, baseReg + 2, baseReg + 3)
        val newFrameSize = maxOf(targetFn.frameSize, baseReg + if (onlyWhenNavVisible) 4 else 3)
        require(newFrameSize <= MAX_SMALL_FRAME_SIZE) {
            "$functionName fn#${targetFn.index} frameSize=$newFrameSize exceeds small header."
        }

        val baseCache = maxOf(targetFn.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(origCode)) + 1
        val insAsm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = 96)
        val lblKeep = insAsm.createLabel("coverNullKeep")

        emitGuardLayoutStateActive(insAsm, layoutStateId, activeId, rState = s1, rTmp1 = s0, rTmp2 = s2, lblSkip = lblKeep)
        if (onlyWhenNavVisible) {
            val barStyleId = stringIds.getValue("barStyle")
            val hiddenId = stringIds.getValue("hidden")
            insAsm.getProp(s2, s1, s3, barStyleId)
            insAsm.loadConstString(s3, hiddenId)
            insAsm.jStrictEqual(s2, s3, lblKeep)
        }
        insAsm.loadConstOp(OP_LOAD_CONST_NULL, retReg)
        insAsm.bind(lblKeep)

        val outcome = HbcRelocator.insertAndAdjustJumpsWithMap(
            origCode = origCode,
            insertOff = retPc,
            insertedBlock = insAsm.finish(),
            label = siteLabel,
            redirectTargetsAtInsertOff = true,
        )

        return HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = targetFn,
            newCode = outcome.code,
            newFrameSize = newFrameSize,
            newHighestReadCacheIndex = maxOf(targetFn.highestReadCacheIndex, insAsm.highestReadCacheIndex),
            siteLabel = siteLabel,
            exceptionHandlerMap = outcome.origToNewPc,
            exceptionHandlerEndMap = outcome.origEndToNewPc,
        )
    }

    // =========================================================================
    // REUSABLE MULTI-STYLE MODULE-INIT GETTER HELPER
    // =========================================================================

    internal class StylePropOverride(
        val propName: String,
        val emitInactiveProps: ((asm: HbcAssembler, rObj: Int, rTmp1: Int, rTmp2: Int, rTmp3: Int) -> Unit)? = null,
        val emitCoverProps: (asm: HbcAssembler, rObj: Int, rTmp1: Int, rTmp2: Int, rTmp3: Int) -> Unit,
    )

    internal fun emitTransformScale(
        asm: HbcAssembler,
        rObj: Int,
        scale: Double,
        transformId: Int,
        scaleId: Int,
        rTmp1: Int,
        rTmp2: Int,
        rTmp3: Int,
    ) {
        asm.newObject(rTmp1)
        if (scale == 1.0) {
            asm.loadConstInt(rTmp2, 1)
        } else {
            asm.loadConstDouble(rTmp2, scale)
        }
        asm.putNewOwnById(rTmp1, rTmp2, scaleId)
        asm.newArray(rTmp3, 1)
        asm.putOwnByIndex(rTmp3, rTmp1, 0)
        asm.putNewOwnById(rObj, rTmp3, transformId)
    }

    internal fun patchModuleStyleGetters(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        moduleRequiredStrings: List<String>,
        exportName: String,
        siteLabelPrefix: String,
        overrides: List<StylePropOverride>,
    ): RelocationResult {
        require(overrides.isNotEmpty()) { "$siteLabelPrefix requires at least one style property override." }
        val emptyId = stringIds.getValue("")
        val getId = stringIds.getValue("get")
        val styleSheetId = stringIds.getValue("StyleSheet")
        val exportId = stringIds.getValue(exportName)
        val reqIds = moduleRequiredStrings.map(stringIds::getValue)
        val overridePropIds = overrides.map { stringIds.getValue(it.propName) }

        val modCandidates = doc.functionsNamed(emptyId).filter { fn ->
            fn.paramCount == 8 && HbcDecoder.containsAllStringRefs(doc, fn, reqIds)
        }
        require(modCandidates.size == 1) {
            "Expected 1 module init for $siteLabelPrefix, found ${modCandidates.size}."
        }
        val modFn = doc.readFunctionMeta(modCandidates.single().index)
        val modCode = doc.copySlice(modFn.codeOffset, modFn.codeSize)
        requireSmallMutableFn(modFn, "$siteLabelPrefix module init", rejectStackTopCalls = true, code = modCode)
        val pcs = collectInsnPcs(modCode)

        var envReg = -1
        var exportGetterFn: FunctionMeta? = null
        var sawStyleSheet = false
        val pendingStyleProps = ArrayList<Int>(overrides.size)
        val propToStylesSlot = HashMap<Int, Int>(overrides.size)
        var retPc = -1
        var retReg = -1

        for (i in pcs.indices) {
            val pc = pcs[i]
            if (modCode[pc] == OP_CREATE_ENVIRONMENT && envReg < 0) {
                envReg = modCode[pc + 1].toInt() and 0xff
            }
            val cl = HbcDecoder.decodeCreateClosure(modCode, pc, generatorsOnly = false)
            if (cl != null && exportGetterFn == null && i + 2 < pcs.size) {
                val put = HbcDecoder.decodePutNewOwnById(modCode, pcs[i + 1])
                val strMatch = HbcDecoder.matchLoadConstString(modCode, pcs[i + 2], exportId)
                if (put != null && put.stringId == getId && put.valReg == cl.dstReg && strMatch != null) {
                    exportGetterFn = doc.readFunctionMeta(cl.funcIdx)
                }
            }
            if (!sawStyleSheet) {
                val g = HbcDecoder.decodeGetById(modCode, pc, modCode.size)
                if (g != null && g.stringId == styleSheetId) {
                    sawStyleSheet = true
                }
            } else {
                val put = HbcDecoder.decodePutNewOwnById(modCode, pc)
                if (put != null && put.stringId in overridePropIds && put.stringId !in propToStylesSlot) {
                    pendingStyleProps.add(put.stringId)
                }
                if (pendingStyleProps.isNotEmpty()) {
                    val st = decodeStoreEnv(modCode, pc)
                    if (st != null && st.envReg == envReg) {
                        for (pid in pendingStyleProps) {
                            propToStylesSlot[pid] = st.slot
                        }
                        pendingStyleProps.clear()
                    }
                }
            }
            if (modCode[pc] == OP_RET) {
                retPc = pc
                retReg = modCode[pc + 1].toInt() and 0xff
            }
        }

        val overrideSlots = overridePropIds.map { pid ->
            propToStylesSlot[pid] ?: -1
        }
        require(envReg >= 0 && overrideSlots.all { it >= 0 } && retPc > 0 && retReg >= 0 && exportGetterFn != null) {
            "Could not resolve $siteLabelPrefix module init structure in fn#${modFn.index} " +
                "(env=$envReg, slots=$overrideSlots, retPc=$retPc, getter=${exportGetterFn?.index})."
        }
        val getterMeta = doc.readFunctionMeta(exportGetterFn.index)
        requireSmallMutableFn(getterMeta, "$siteLabelPrefix export getter")
        val firstSentinelSlot = modFn.envSize
        val newEnvSize = firstSentinelSlot + overrides.size
        require(newEnvSize <= 0xff) {
            "$siteLabelPrefix module init fn#${modFn.index} envSize=${modFn.envSize} lacks ${overrides.size} spare slots."
        }

        val styleId = stringIds.getValue("style")
        val objectId = stringIds.getValue("Object")
        val definePropertyId = stringIds.getValue("defineProperty")
        val enumerableId = stringIds.getValue("enumerable")
        val configurableId = stringIds.getValue("configurable")
        val bindId = stringIds.getValue("bind")

        // 1. Patch module init right before Ret: reload each StyleSheet env slot and install live getters.
        val reserved = setOf(envReg, retReg)
        val scratch = (0..31).filter { it !in reserved }.take(9)
        val (s0, s1, s2, s3) = scratch.subList(0, 4)
        val (s4, s5, s6, s7) = scratch.subList(4, 8)
        val sStyles = scratch[8]
        val modFrameSize = maxOf(modFn.frameSize, maxOf(reserved.max(), scratch.max()) + 1 + CALL4_OUTGOING_SLOTS)
        require(modFrameSize <= MAX_SMALL_FRAME_SIZE) {
            "$siteLabelPrefix module init fn#${modFn.index} frameSize=$modFrameSize exceeds small header."
        }

        val modBaseCache = maxOf(modFn.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(modCode)) + 1
        val insAsm = HbcAssembler(doc, initialReadCacheIndex = modBaseCache, initialCapacity = 128 + overrides.size * 96)
        insAsm.getGlobalObject(s4)
        insAsm.getProp(s0, s4, s5, objectId)
        insAsm.getProp(s1, s0, s5, definePropertyId)
        insAsm.createClosure(s2, envReg, getterMeta.index)
        insAsm.getProp(s3, s2, s5, bindId)

        var loadedStylesSlot = -1
        for ((idx, spec) in overrides.withIndex()) {
            val stylePropId = overridePropIds[idx]
            val targetSlot = overrideSlots[idx]
            if (targetSlot != loadedStylesSlot) {
                insAsm.loadFromEnv(sStyles, envReg, targetSlot)
                loadedStylesSlot = targetSlot
            }
            val sentinelSlot = firstSentinelSlot + idx
            insAsm.getProp(s4, sStyles, s5, stylePropId)
            insAsm.newObject(s5)
            insAsm.putNewOwnById(s5, s4, styleId)
            insAsm.storeToEnv(envReg, sentinelSlot, s5)
            insAsm.call2(s6, s3, s2, s5)
            insAsm.newObject(s7)
            insAsm.loadConstOp(OP_LOAD_CONST_TRUE, s4)
            insAsm.putNewOwnById(s7, s4, enumerableId)
            insAsm.putNewOwnById(s7, s4, configurableId)
            insAsm.putNewOwnById(s7, s6, getId)
            insAsm.loadConstString(s5, stylePropId)
            insAsm.call4(s4, s1, s0, sStyles, s5, s7)
        }

        val modOutcome = HbcRelocator.insertAndAdjustJumpsWithMap(
            origCode = modCode,
            insertOff = retPc,
            insertedBlock = insAsm.finish(),
            label = "${siteLabelPrefix}ModuleInit",
            redirectTargetsAtInsertOff = true,
        )
        val modSite = HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = modFn,
            newCode = modOutcome.code,
            newFrameSize = modFrameSize,
            newHighestReadCacheIndex = maxOf(modFn.highestReadCacheIndex, insAsm.highestReadCacheIndex),
            siteLabel = "${siteLabelPrefix}ModuleInit",
            exceptionHandlerMap = modOutcome.origToNewPc,
            exceptionHandlerEndMap = modOutcome.origEndToNewPc,
            newEnvSize = newEnvSize,
        )

        // 2. Patch export getter: dispatch each sentinel slot to cover/inactive style or fall through to stock export.
        val getterOrigCode = doc.copySlice(getterMeta.codeOffset, getterMeta.codeSize)
        require(!HbcDecoder.containsStackTopCallOp(getterOrigCode)) {
            "$siteLabelPrefix export getter fn#${getterMeta.index} unexpectedly contains stack-top call opcode."
        }
        val layoutStateId = stringIds.getValue("layoutState")
        val activeId = stringIds.getValue("active")

        val getterFrameSize = maxOf(getterMeta.frameSize, 8)
        val getterBaseCache = maxOf(getterMeta.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(getterOrigCode)) + 1
        val gAsm = HbcAssembler(
            doc,
            initialReadCacheIndex = getterBaseCache,
            initialCapacity = getterOrigCode.size + 96 + overrides.size * 112,
        )

        gAsm.loadParam(0, 0)
        gAsm.getEnvironment(1, 0)

        for ((idx, spec) in overrides.withIndex()) {
            val lblNext = gAsm.createLabel("msgNext_$idx")
            val lblInactive = gAsm.createLabel("msgInactive_$idx")

            gAsm.loadFromEnv(2, 1, firstSentinelSlot + idx)
            gAsm.jStrictNotEqual(0, 2, lblNext)

            emitGuardLayoutStateActive(gAsm, layoutStateId, activeId, rState = 3, rTmp1 = 4, rTmp2 = 5, lblSkip = lblInactive)

            gAsm.getProp(3, 0, 5, styleId) // this.style
            gAsm.newObject(4)
            spec.emitCoverProps(gAsm, 4, 5, 6, 7)
            gAsm.newArray(6, 2)
            gAsm.putOwnByIndex(6, 3, 0)
            gAsm.putOwnByIndex(6, 4, 1)
            gAsm.ret(6)

            gAsm.bind(lblInactive)
            if (spec.emitInactiveProps != null) {
                gAsm.getProp(3, 0, 5, styleId)
                gAsm.newObject(4)
                spec.emitInactiveProps.invoke(gAsm, 4, 5, 6, 7)
                gAsm.newArray(6, 2)
                gAsm.putOwnByIndex(6, 3, 0)
                gAsm.putOwnByIndex(6, 4, 1)
                gAsm.ret(6)
            } else {
                gAsm.getProp(3, 0, 5, styleId)
                gAsm.ret(3)
            }

            gAsm.bind(lblNext)
        }

        val prefixLen = gAsm.pc
        gAsm.emitRaw(getterOrigCode)

        val getterSite = HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = getterMeta,
            newCode = gAsm.finish(),
            newFrameSize = getterFrameSize,
            newHighestReadCacheIndex = maxOf(getterMeta.highestReadCacheIndex, gAsm.highestReadCacheIndex),
            siteLabel = "${siteLabelPrefix}StylesGetter",
            exceptionHandlerDelta = prefixLen,
        )

        return RelocationResult(modSite.sites + getterSite.sites)
    }

    // =========================================================================
    // SMALL BYTECODE & ARITHMETIC HELPERS
    // =========================================================================

    /**
     * Emits `rState = globalThis.layoutState; if (!rState || !rState.active) goto lblSkip`.
     * Leaves `rState` holding `globalThis.layoutState` on fallthrough; clobbers `rTmp1` and `rTmp2`.
     */
    internal fun emitGuardLayoutStateActive(
        asm: HbcAssembler,
        layoutStateId: Int,
        activeId: Int,
        rState: Int,
        rTmp1: Int,
        rTmp2: Int,
        lblSkip: HbcAssembler.Label,
    ) {
        asm.getGlobalObject(rTmp1)
        asm.getProp(rState, rTmp1, rTmp2, layoutStateId)
        asm.jmpFalse(rState, lblSkip)
        asm.getProp(rTmp1, rState, rTmp2, activeId)
        asm.jmpFalse(rTmp1, lblSkip)
    }

    internal fun hasModuleEnvRead(doc: HbcDocument, fn: FunctionMeta): Boolean {
        val code = doc.copySlice(fn.codeOffset, fn.codeSize)
        var pos = 0
        while (pos < code.size) {
            if (code[pos] == OP_GET_ENVIRONMENT && (code[pos + 2].toInt() and 0xff) == 1) return true
            pos += HbcOpcodes.stepInstruction(code, pos, code.size)
        }
        return false
    }
}

internal fun HbcAssembler.div(dst: Int, lhs: Int, rhs: Int) {
    emitByte(OP_DIV)
    emitByte(dst)
    emitByte(lhs)
    emitByte(rhs)
}
