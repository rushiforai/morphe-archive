// patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/shared/hermes/CoverScreenHomeRewriter.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Cover screen Sites 3–6, 8–12, 24: Home, viewfinder, nav bar & headers

package io.github.ryuuseiakira.locket.patches.shared.hermes

import io.github.ryuuseiakira.locket.patches.shared.hermes.CoverScreenRewriter.StylePropOverride
import io.github.ryuuseiakira.locket.patches.shared.hermes.CoverScreenRewriter.emitGuardLayoutStateActive
import io.github.ryuuseiakira.locket.patches.shared.hermes.CoverScreenRewriter.findExportedGetter
import io.github.ryuuseiakira.locket.patches.shared.hermes.CoverScreenRewriter.hasModuleEnvRead
import io.github.ryuuseiakira.locket.patches.shared.hermes.CoverScreenRewriter.patchCoverConstNumberGetter
import io.github.ryuuseiakira.locket.patches.shared.hermes.CoverScreenRewriter.patchLayoutStateNumberGetter
import io.github.ryuuseiakira.locket.patches.shared.hermes.CoverScreenRewriter.patchModuleStyleGetters
import io.github.ryuuseiakira.locket.patches.shared.hermes.CoverScreenRewriter.patchPostHookNullWhenCoverActive
import io.github.ryuuseiakira.locket.patches.shared.hermes.CoverScreenRewriter.patchStyleMemoClosure
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcDocument.Companion.MAX_SMALL_FRAME_SIZE
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.CALL3_OUTGOING_SLOTS
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.CALL4_OUTGOING_SLOTS
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_CREATE_ENVIRONMENT
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_GET_ENVIRONMENT
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_JMP
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_JMP_LONG
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_CONST_FALSE
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_CONST_NULL
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_CONST_TRUE
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_CONST_UNDEFINED
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_RET
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcRewriterUtils.collectClosures
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcRewriterUtils.collectInsnPcs
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcRewriterUtils.decodeStoreEnv
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcRewriterUtils.findUniqueRet
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcRewriterUtils.insertMultipleAndAdjustJumps
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcRewriterUtils.maxReferencedReg
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcRewriterUtils.requireSmallMutableFn
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcRewriterUtils.writeI32Le

internal object CoverScreenHomeRewriter {

    fun applyPrimarySites(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        label: String,
    ): List<AppliedSite> {
        val sites = ArrayList<AppliedSite>(11)

        // Site 3: Home module init styles + Home export getter (live dotsContainer & bottom getters)
        val homeModCtx = extractHomeModuleContext(doc, stringIds)
        sites.addAll(patchHomeModuleInit(doc, stringIds, homeModCtx, label).sites)
        sites.addAll(patchHomeStylesGetter(doc, stringIds, homeModCtx, label).sites)

        // Site 4: Home's 4 tiny style useMemo closures (0 bytes modified in Home itself!)
        val memos = extractHomeStyleMemos(doc, stringIds)
        sites.addAll(patchContainerMemo(doc, stringIds, memos.containerFn, label).sites)
        sites.addAll(patchImageMemo(doc, stringIds, memos.imageFn, label).sites)
        sites.addAll(patchMainButtonsMemo(doc, stringIds, memos.mainButtonsFn, label).sites)
        sites.addAll(patchMainButtonMemo(doc, stringIds, memos.mainButtonFn, label).sites)

        // Site 5a & 5b: CAPTURE_BUTTON_WIDTH_RATIO & CAPTURE_BUTTON_BORDER_RATIO getters
        val captureConstsRequired = listOf(
            "CAPTURE_BUTTON_WIDTH_RATIO",
            "CAPTURE_BUTTON_BORDER_RATIO",
            "CAPTURE_BUTTON_SHOULD_RESET",
        )
        val shutterRatioGetterFn = findExportedGetter(
            doc = doc,
            stringIds = stringIds,
            moduleRequiredStrings = captureConstsRequired,
            exportName = "CAPTURE_BUTTON_WIDTH_RATIO",
        )
        sites.addAll(
            patchLayoutStateNumberGetter(
                doc = doc,
                stringIds = stringIds,
                orig = shutterRatioGetterFn,
                statePropName = "scale",
                siteLabel = "$label:captureButtonRatio",
            ).sites,
        )
        val shutterBorderRatioGetterFn = findExportedGetter(
            doc = doc,
            stringIds = stringIds,
            moduleRequiredStrings = captureConstsRequired,
            exportName = "CAPTURE_BUTTON_BORDER_RATIO",
        )
        sites.addAll(
            patchLayoutStateNumberGetter(
                doc = doc,
                stringIds = stringIds,
                orig = shutterBorderRatioGetterFn,
                statePropName = "borderWidth",
                siteLabel = "$label:captureButtonBorderRatio",
            ).sites,
        )

        // Site 6a & 6c: NAV_BAR_RESERVED_HEIGHT & REACTION_BAR_NAV_GAP getters
        val navConstsRequired = listOf(
            "NAV_BAR_RESERVED_HEIGHT",
            "NAV_BAR_HEIGHT",
            "NAV_BAR_VERTICAL_MARGIN",
            "REACTION_BAR_NAV_GAP",
            "FloatingNavBar",
        )
        val navReservedGetterFn = findExportedGetter(
            doc = doc,
            stringIds = stringIds,
            moduleRequiredStrings = navConstsRequired,
            exportName = "NAV_BAR_RESERVED_HEIGHT",
        )
        sites.addAll(
            patchLayoutStateNumberGetter(
                doc = doc,
                stringIds = stringIds,
                orig = navReservedGetterFn,
                statePropName = "height",
                siteLabel = "$label:navBarReservedHeight",
            ).sites,
        )
        val reactionBarNavGapGetterFn = findExportedGetter(
            doc = doc,
            stringIds = stringIds,
            moduleRequiredStrings = navConstsRequired,
            exportName = "REACTION_BAR_NAV_GAP",
        )
        sites.addAll(
            patchCoverConstNumberGetter(
                doc = doc,
                stringIds = stringIds,
                orig = reactionBarNavGapGetterFn,
                coverValue = 6,
                siteLabel = "$label:reactionBarNavGap",
            ).sites,
        )

        // Site 6b: FloatingNavBar component (post-hook hidden return null + compact bottom/scale)
        sites.addAll(patchFloatingNavBar(doc, stringIds, label).sites)

        return sites
    }

    fun applyOverlayAndHeaderSites(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        label: String,
    ): List<AppliedSite> {
        val sites = ArrayList<AppliedSite>(5)

        // Site 8: FloatingNavBarAccessories (post-hook hidden return null so Grid/Share never collide with MomentReplyBar)
        sites.addAll(patchFloatingNavBarAccessories(doc, stringIds, label).sites)

        // Site 9: HomeBottomSection (keep slim 'History v' cue when nav bar is hidden so Pre-Capture has
        // a recognizable History affordance; hide when compact/stock FloatingNavBar already occupies the bottom)
        sites.addAll(
            patchPostHookNullWhenCoverActive(
                doc = doc,
                stringIds = stringIds,
                functionName = "HomeBottomSection",
                requiredStrings = listOf("HistoryButton", "historyButtonWrapper"),
                siteLabel = "$label:HomeBottomSection",
                onlyWhenNavVisible = true,
            ).sites,
        )

        // Site 10: QrCodeDiscoveryTooltip (post-hook active -> null to prevent QR tooltip clipping off cover screen)
        sites.addAll(
            patchPostHookNullWhenCoverActive(
                doc = doc,
                stringIds = stringIds,
                functionName = "QrCodeDiscoveryTooltip",
                requiredStrings = listOf("qr_code_discovery_tooltip_home", "ic_qr_code"),
                siteLabel = "$label:QrCodeDiscoveryTooltip",
            ).sites,
        )

        // Site 11: FloatingHeader (Polls, Friends, Avatar) — hidden by default on cover screens
        // (headerHeight = 0), revealable on demand via cover swipe-down gesture (54dp frosted top bar)
        // while keeping 100% stock rendering on unfold.
        sites.addAll(patchFloatingHeader(doc, stringIds, label).sites)
        // Site 12: Hide HomeHeader (Post-Capture header) post-hook on cover screens so headerHeight = 0
        // maximizes viewfinder size without overflow (MomentDrafts renders an interactive cover DRAFT pill).
        sites.addAll(
            patchPostHookNullWhenCoverActive(
                doc = doc,
                stringIds = stringIds,
                functionName = "HomeHeader",
                requiredStrings = listOf("mediaToUpload", "enableDownload", "DownloadButton", "send_to"),
                siteLabel = "$label:HomeHeader",
            ).sites,
        )

        return sites
    }

    fun applyHomeTabHeaderSites(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        label: String,
    ): List<AppliedSite> {
        val sites = ArrayList<AppliedSite>(3)
        val paddingHorizontalId = stringIds.getValue("paddingHorizontal")

        // Site 24: HomeTabHeader — restore 54dp height & compact 14dp horizontal padding when the
        // cover swipe-down top bar is revealed (100% stock on unfolded screens).
        sites.addAll(patchHomeTabHeader(doc, stringIds, label).sites)
        sites.addAll(
            patchModuleStyleGetters(
                doc = doc,
                stringIds = stringIds,
                moduleRequiredStrings = listOf(
                    "StyleSheet",
                    "HomeTabHeader",
                    "headerRow",
                ),
                exportName = "HomeTabHeader",
                siteLabelPrefix = "$label:HomeTabHeaderStyles",
                overrides = listOf(
                    StylePropOverride("headerRow") { asm, rObj, rTmp1, _, _ ->
                        asm.loadConstInt(rTmp1, 14)
                        asm.putNewOwnById(rObj, rTmp1, paddingHorizontalId)
                    },
                ),
            ).sites,
        )

        return sites
    }

    // =========================================================================
    // SITE 3: Home MODULE INIT styles + LIVE GETTERS VIA Home EXPORT GETTER
    // =========================================================================

    private data class HomeModuleContext(
        val moduleInitFn: FunctionMeta,
        val exportGetterFn: FunctionMeta,
        val envReg: Int,
        val stylesEnvSlot: Int,
        val retPc: Int,
        val retReg: Int,
        val dotsSentinelSlot: Int,
        val bottomSentinelSlot: Int,
    )

    private fun extractHomeModuleContext(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
    ): HomeModuleContext {
        val emptyId = stringIds.getValue("")
        val styleSheetId = stringIds.getValue("StyleSheet")
        val dotsId = stringIds.getValue("dotsContainer")
        val mainButtonsId = stringIds.getValue("mainButtons")
        val cameraOverlayId = stringIds.getValue("cameraOverlay")
        val homeId = stringIds.getValue("Home")
        val getId = stringIds.getValue("get")

        val candidates = doc.functionsNamed(emptyId).filter { fn ->
            fn.paramCount == 8 && HbcDecoder.containsAllStringRefs(
                doc,
                fn,
                listOf(styleSheetId, dotsId, mainButtonsId, cameraOverlayId, homeId),
            )
        }
        require(candidates.size == 1) {
            "Expected 1 Home module init function, found ${candidates.size}."
        }
        val modFn = candidates.single()
        val code = doc.copySlice(modFn.codeOffset, modFn.codeSize)
        requireSmallMutableFn(modFn, "Home module init", rejectStackTopCalls = true, code = code)
        val pcs = collectInsnPcs(code)

        var envReg = -1
        var exportGetterFn: FunctionMeta? = null
        var sawDotsPut = false
        var stylesEnvSlot = -1
        var retPc = -1
        var retReg = -1

        for (i in pcs.indices) {
            val pc = pcs[i]
            if (code[pc] == OP_CREATE_ENVIRONMENT && envReg < 0) {
                envReg = code[pc + 1].toInt() and 0xff
            }

            // Locate export getter: CreateClosure -> PutNewOwnById(..., 'get') -> LoadConstString(..., 'Home')
            val cl = HbcDecoder.decodeCreateClosure(code, pc, generatorsOnly = false)
            if (cl != null && exportGetterFn == null && i + 2 < pcs.size) {
                val put = HbcDecoder.decodePutNewOwnById(code, pcs[i + 1])
                val strMatch = HbcDecoder.matchLoadConstString(code, pcs[i + 2], homeId)
                if (put != null && put.stringId == getId && put.valReg == cl.dstReg && strMatch != null) {
                    exportGetterFn = doc.readFunctionMeta(cl.funcIdx)
                }
            }

            val put = HbcDecoder.decodePutNewOwnById(code, pc)
            if (put != null && put.stringId == dotsId) {
                sawDotsPut = true
            }
            if (sawDotsPut && stylesEnvSlot < 0) {
                val st = decodeStoreEnv(code, pc)
                if (st != null && st.envReg == envReg) {
                    stylesEnvSlot = st.slot
                }
            }
            if (code[pc] == OP_RET) {
                retPc = pc
                retReg = code[pc + 1].toInt() and 0xff
            }
        }

        require(envReg >= 0 && stylesEnvSlot >= 0 && retPc > 0 && retReg >= 0) {
            "Could not resolve Home module init registers in fn#${modFn.index} " +
                "(env=$envReg, stylesSlot=$stylesEnvSlot, retPc=$retPc, retReg=$retReg)."
        }
        require(exportGetterFn != null) {
            "Could not resolve Home export getter closure in fn#${modFn.index}."
        }
        requireSmallMutableFn(exportGetterFn, "Home export getter")
        require(modFn.envSize + 2 <= 0xff) {
            "Home module init fn#${modFn.index} envSize=${modFn.envSize} lacks 2 spare slots."
        }

        return HomeModuleContext(
            moduleInitFn = modFn,
            exportGetterFn = exportGetterFn,
            envReg = envReg,
            stylesEnvSlot = stylesEnvSlot,
            retPc = retPc,
            retReg = retReg,
            dotsSentinelSlot = modFn.envSize,
            bottomSentinelSlot = modFn.envSize + 1,
        )
    }

    private fun patchHomeModuleInit(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        ctx: HomeModuleContext,
        label: String,
    ): RelocationResult {
        val orig = doc.readFunctionMeta(ctx.moduleInitFn.index)
        val origCode = doc.copySlice(orig.codeOffset, orig.codeSize)

        val dotsId = stringIds.getValue("dotsContainer")
        val bottomId = stringIds.getValue("bottom")
        val styleId = stringIds.getValue("style")
        val objectId = stringIds.getValue("Object")
        val definePropertyId = stringIds.getValue("defineProperty")
        val enumerableId = stringIds.getValue("enumerable")
        val configurableId = stringIds.getValue("configurable")
        val getId = stringIds.getValue("get")
        val bindId = stringIds.getValue("bind")

        // Pick 9 dead scratch registers disjoint from {envReg, retReg} and reload styles from env[stylesEnvSlot]
        // right before Ret so later module-init writes cannot clobber the styles register.
        val reserved = setOf(ctx.envReg, ctx.retReg)
        val scratch = (0..31).filter { it !in reserved }.take(9)
        val (s0, s1, s2, s3) = scratch.subList(0, 4)
        val (s4, s5, s6, s7) = scratch.subList(4, 8)
        val sStyles = scratch[8]
        val maxUsed = maxOf(reserved.max(), scratch.max())
        val newFrameSize = maxOf(orig.frameSize, maxUsed + 1 + CALL4_OUTGOING_SLOTS)
        require(newFrameSize <= MAX_SMALL_FRAME_SIZE) {
            "Home module init fn#${orig.index} frameSize=$newFrameSize exceeds small header."
        }

        val baseCache = maxOf(orig.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(origCode)) + 1
        val insAsm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = 228)

        // sStyles = env[stylesEnvSlot], s0 = Object, s1 = Object.defineProperty, s2 = exportGetter, s3 = exportGetter.bind
        insAsm.loadFromEnv(sStyles, ctx.envReg, ctx.stylesEnvSlot)
        insAsm.getGlobalObject(s4)
        insAsm.getProp(s0, s4, s5, objectId)
        insAsm.getProp(s1, s0, s5, definePropertyId)
        insAsm.createClosure(s2, ctx.envReg, ctx.exportGetterFn.index)
        insAsm.getProp(s3, s2, s5, bindId)

        // 1. dotsContainer sentinel & getter
        insAsm.getProp(s4, sStyles, s5, dotsId)
        insAsm.newObject(s5)
        insAsm.putNewOwnById(s5, s4, styleId)
        insAsm.storeToEnv(ctx.envReg, ctx.dotsSentinelSlot, s5)
        insAsm.call2(s6, s3, s2, s5) // boundDots = getter.bind(dotsSentinel)
        insAsm.newObject(s7)
        insAsm.loadConstOp(OP_LOAD_CONST_TRUE, s4)
        insAsm.putNewOwnById(s7, s4, enumerableId)
        insAsm.putNewOwnById(s7, s4, configurableId)
        insAsm.putNewOwnById(s7, s6, getId)
        insAsm.loadConstString(s5, dotsId)
        insAsm.call4(s4, s1, s0, sStyles, s5, s7)

        // 2. bottom sentinel & getter
        insAsm.getProp(s4, sStyles, s5, bottomId)
        insAsm.newObject(s5)
        insAsm.putNewOwnById(s5, s4, styleId)
        insAsm.storeToEnv(ctx.envReg, ctx.bottomSentinelSlot, s5)
        insAsm.call2(s6, s3, s2, s5) // boundBottom = getter.bind(bottomSentinel)
        insAsm.newObject(s7)
        insAsm.loadConstOp(OP_LOAD_CONST_TRUE, s4)
        insAsm.putNewOwnById(s7, s4, enumerableId)
        insAsm.putNewOwnById(s7, s4, configurableId)
        insAsm.putNewOwnById(s7, s6, getId)
        insAsm.loadConstString(s5, bottomId)
        insAsm.call4(s4, s1, s0, sStyles, s5, s7)

        val insertedBlock = insAsm.finish()
        val outcome = HbcRelocator.insertAndAdjustJumpsWithMap(
            origCode = origCode,
            insertOff = ctx.retPc,
            insertedBlock = insertedBlock,
            label = "$label:HomeModuleInit",
            redirectTargetsAtInsertOff = true,
        )

        return HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = orig,
            newCode = outcome.code,
            newFrameSize = newFrameSize,
            newHighestReadCacheIndex = maxOf(orig.highestReadCacheIndex, insAsm.highestReadCacheIndex),
            siteLabel = "$label:HomeModuleInit",
            exceptionHandlerMap = outcome.origToNewPc,
            exceptionHandlerEndMap = outcome.origEndToNewPc,
            newEnvSize = ctx.bottomSentinelSlot + 1,
        )
    }

    private fun patchHomeStylesGetter(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        ctx: HomeModuleContext,
        label: String,
    ): RelocationResult {
        val orig = doc.readFunctionMeta(ctx.exportGetterFn.index)
        val origCode = doc.copySlice(orig.codeOffset, orig.codeSize)
        require(!HbcDecoder.containsStackTopCallOp(origCode)) {
            "Home export getter fn#${orig.index} unexpectedly contains stack-top call opcode."
        }

        val layoutStateId = stringIds.getValue("layoutState")
        val activeId = stringIds.getValue("active")
        val splitId = stringIds.getValue("split")
        val styleId = stringIds.getValue("style")
        val cameraWidthId = stringIds.getValue("cameraWidth")
        val headerHeightId = stringIds.getValue("headerHeight")
        val positionId = stringIds.getValue("position")
        val absoluteId = stringIds.getValue("absolute")
        val relativeId = stringIds.getValue("relative")
        val leftId = stringIds.getValue("left")
        val widthId = stringIds.getValue("width")
        val topId = stringIds.getValue("top")
        val bottomId = stringIds.getValue("bottom")
        val heightId = stringIds.getValue("height")
        val marginTopId = stringIds.getValue("marginTop")
        val alignItemsId = stringIds.getValue("alignItems")
        val alignSelfId = stringIds.getValue("alignSelf")
        val justifyContentId = stringIds.getValue("justifyContent")
        val centerId = stringIds.getValue("center")
        val flexStartId = stringIds.getValue("flex-start")
        val stretchId = stringIds.getValue("stretch")
        val flexId = stringIds.getValue("flex")
        val flexGrowId = stringIds.getValue("flexGrow")
        val flexShrinkId = stringIds.getValue("flexShrink")
        val flexBasisId = stringIds.getValue("flexBasis")
        val autoId = stringIds.getValue("auto")
        val fullPctId = stringIds.getValue("100%")
        val paddingTopId = stringIds.getValue("paddingTop")
        val paddingBottomId = stringIds.getValue("paddingBottom")
        val transformId = stringIds.getValue("transform")
        val scaleId = stringIds.getValue("scale")
        val appWidthId = stringIds.getValue("appWidth")
        val appHeightId = stringIds.getValue("appHeight")

        val newFrameSize = maxOf(orig.frameSize, 9)
        val baseCache = maxOf(orig.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(origCode)) + 1
        val asm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = origCode.size + 640)

        val lblCheckBottom = asm.createLabel("stylesCheckBottom")
        val lblDotsReset = asm.createLabel("stylesDotsReset")
        val lblBottomReset = asm.createLabel("stylesBottomReset")
        val lblDotsVertical = asm.createLabel("stylesDotsVert")
        val lblBottomVertical = asm.createLabel("stylesBottomVert")
        val lblSplitBottomNoScale = asm.createLabel("stylesSplitBotNoScale")
        val lblVertBottomNoScale = asm.createLabel("stylesVertBotNoScale")
        val lblOrig = asm.createLabel("stylesOrig")

        // r0 = this, r1 = env[0]
        asm.loadParam(0, 0)
        asm.getEnvironment(1, 0)

        // Check dotsContainer sentinel
        asm.loadFromEnv(2, 1, ctx.dotsSentinelSlot)
        asm.jStrictNotEqual(0, 2, lblCheckBottom)

        // r3 = globalThis.layoutState
        emitGuardLayoutStateActive(asm, layoutStateId, activeId, rState = 3, rTmp1 = 4, rTmp2 = 5, lblSkip = lblDotsReset)

        asm.getProp(4, 3, 5, splitId)
        asm.jmpFalse(4, lblDotsVertical)

        // Split dotsContainer:
        // Placed cleanly in the pure #000000 black gap directly beneath the viewfinder (top = cameraWidth + 3)
        // for guaranteed high contrast on bright photos and zero collision with "Add a message" or friends strip:
        // { position: 'absolute', left: 4, width: s.cameraWidth, top: s.headerHeight + s.cameraWidth + 3,
        //   height: 8, marginTop: 0, alignItems: 'center', justifyContent: 'center' }
        asm.newObject(4)
        asm.loadConstString(5, absoluteId)
        asm.putNewOwnById(4, 5, positionId)
        asm.loadConstInt(5, 4)
        asm.putNewOwnById(4, 5, leftId)
        asm.getProp(5, 3, 6, cameraWidthId)
        asm.putNewOwnById(4, 5, widthId)
        asm.getProp(6, 3, 7, headerHeightId)
        asm.add(6, 6, 5)
        asm.loadConstInt(7, 3)
        asm.add(6, 6, 7)
        asm.putNewOwnById(4, 6, topId)
        asm.loadConstInt(5, 8)
        asm.putNewOwnById(4, 5, heightId)
        asm.loadConstInt(5, 0)
        asm.putNewOwnById(4, 5, marginTopId)
        asm.loadConstString(5, centerId)
        asm.putNewOwnById(4, 5, alignItemsId)
        asm.putNewOwnById(4, 5, justifyContentId)
        asm.ret(4)

        // Vertical dotsContainer (explicitly clears Split's absolute positioning):
        // { position: 'relative', left: 0, top: 0, width: 'auto',
        //   height: 6, marginTop: 0, alignItems: 'center', justifyContent: 'center' }
        asm.bind(lblDotsVertical)
        asm.newObject(4)
        asm.loadConstString(5, relativeId)
        asm.putNewOwnById(4, 5, positionId)
        asm.loadConstInt(5, 0)
        asm.putNewOwnById(4, 5, leftId)
        asm.putNewOwnById(4, 5, topId)
        asm.loadConstString(5, autoId)
        asm.putNewOwnById(4, 5, widthId)
        asm.loadConstInt(5, 6)
        asm.putNewOwnById(4, 5, heightId)
        asm.loadConstInt(5, 0)
        asm.putNewOwnById(4, 5, marginTopId)
        asm.loadConstString(5, centerId)
        asm.putNewOwnById(4, 5, alignItemsId)
        asm.putNewOwnById(4, 5, justifyContentId)
        asm.ret(4)

        // Inactive dotsContainer reset so Reanimated Animated.View never retains Cover Split's position: 'absolute':
        // [this.style, { position: 'relative', left: 0, top: 0, width: 'auto' }]
        asm.bind(lblDotsReset)
        asm.getProp(4, 0, 5, styleId)
        asm.newObject(5)
        asm.loadConstString(6, relativeId)
        asm.putNewOwnById(5, 6, positionId)
        asm.loadConstInt(6, 0)
        asm.putNewOwnById(5, 6, leftId)
        asm.putNewOwnById(5, 6, topId)
        asm.loadConstString(6, autoId)
        asm.putNewOwnById(5, 6, widthId)
        asm.newArray(6, 2)
        asm.putOwnByIndex(6, 4, 0)
        asm.putOwnByIndex(6, 5, 1)
        asm.ret(6)

        // Check bottom sentinel
        asm.bind(lblCheckBottom)
        asm.loadFromEnv(2, 1, ctx.bottomSentinelSlot)
        asm.jStrictNotEqual(0, 2, lblOrig)

        emitGuardLayoutStateActive(asm, layoutStateId, activeId, rState = 3, rTmp1 = 4, rTmp2 = 5, lblSkip = lblBottomReset)

        // Cover bottom:
        // Home appends { paddingBottom: NAV_BAR_RESERVED_HEIGHT } (= s.height) AFTER styles.bottom, so
        // compensate outer height by +s.height so the FlatList inner content height stays a full 76dp
        // across hidden (6dp), compact (50dp), and stock (78dp) nav modes without clipping avatars/labels!
        // On compact strips (<72dp), scale(0.82) keeps friend chips ~44dp while width = appWidth * 1.22
        // (alignSelf: 'center') keeps the scaled strip full edge-to-edge width without right-edge sliver clip.
        // Center-origin scale(0.82) shifts top down by outerH * 0.09, so marginTop = 2 - outerH * 0.09
        // positions the avatars cleanly beneath the black-gap dotsContainer with 0dp overflow.
        asm.getProp(4, 3, 5, splitId)
        asm.jmpFalse(4, lblBottomVertical)

        asm.newObject(4)
        asm.loadConstInt(5, 0)
        asm.putNewOwnById(4, 5, flexId)
        asm.loadConstInt(6, 0)
        asm.putNewOwnById(4, 6, paddingTopId)
        asm.putNewOwnById(4, 6, paddingBottomId)
        asm.loadConstString(6, centerId)
        asm.putNewOwnById(4, 6, justifyContentId)
        asm.putNewOwnById(4, 6, alignItemsId)
        asm.putNewOwnById(4, 6, alignSelfId)
        asm.getProp(8, 3, 6, heightId) // r8 = s.height (NAV_BAR_RESERVED_HEIGHT)
        asm.getProp(5, 3, 6, bottomId) // r5 = s.bottom
        asm.loadConstInt(6, 72)
        asm.jGreaterEqual(5, 6, lblSplitBottomNoScale)
        asm.getProp(6, 3, 7, appWidthId)
        asm.loadConstDouble(7, 1.22)
        asm.mul(6, 6, 7) // width = appWidth * 1.22 -> 100% edge-to-edge after scale(0.82)
        asm.putNewOwnById(4, 6, widthId)
        asm.loadConstInt(6, 76)
        asm.add(6, 6, 8) // outerH = 76 + navReserved
        asm.putNewOwnById(4, 6, heightId)
        asm.loadConstDouble(7, 0.09)
        asm.mul(7, 6, 7)
        asm.loadConstInt(6, 9)
        asm.sub(6, 6, 7) // marginTop = 9 - outerH * 0.09 (clears black-gap dotsContainer above & gesture bar below)
        asm.putNewOwnById(4, 6, marginTopId)
        asm.newObject(6)
        asm.loadConstDouble(7, 0.82)
        asm.putNewOwnById(6, 7, scaleId)
        asm.newArray(7, 1)
        asm.putOwnByIndex(7, 6, 0)
        asm.putNewOwnById(4, 7, transformId)
        asm.ret(4)

        asm.bind(lblSplitBottomNoScale)
        asm.loadConstString(6, fullPctId)
        asm.putNewOwnById(4, 6, widthId)
        asm.add(5, 5, 8) // outerH = s.bottom + navReserved
        asm.putNewOwnById(4, 5, heightId)
        asm.loadConstInt(6, 0)
        asm.putNewOwnById(4, 6, marginTopId)
        asm.newArray(7, 0)
        asm.putNewOwnById(4, 7, transformId)
        asm.ret(4)

        asm.bind(lblBottomVertical)
        asm.newObject(4)
        asm.loadConstInt(5, 0)
        asm.putNewOwnById(4, 5, paddingTopId)
        asm.putNewOwnById(4, 5, paddingBottomId)
        asm.loadConstString(5, centerId)
        asm.putNewOwnById(4, 5, justifyContentId)
        asm.putNewOwnById(4, 5, alignItemsId)
        asm.putNewOwnById(4, 5, alignSelfId)
        asm.getProp(8, 3, 6, heightId) // r8 = s.height (NAV_BAR_RESERVED_HEIGHT)
        asm.getProp(5, 3, 6, appHeightId)
        asm.loadConstInt(6, 424)
        asm.jGreaterEqual(5, 6, lblVertBottomNoScale)
        asm.getProp(6, 3, 7, appWidthId)
        asm.loadConstDouble(7, 1.22)
        asm.mul(6, 6, 7)
        asm.putNewOwnById(4, 6, widthId)
        asm.loadConstInt(6, 0)
        asm.putNewOwnById(4, 6, flexId)
        asm.loadConstInt(6, 76)
        asm.add(6, 6, 8) // outerH = 76 + navReserved
        asm.putNewOwnById(4, 6, heightId)
        asm.loadConstDouble(7, 0.09)
        asm.mul(7, 6, 7)
        asm.loadConstInt(6, 0)
        asm.sub(6, 6, 7) // marginTop = -(outerH * 0.09)
        asm.putNewOwnById(4, 6, marginTopId)
        asm.newObject(6)
        asm.loadConstDouble(7, 0.82)
        asm.putNewOwnById(6, 7, scaleId)
        asm.newArray(7, 1)
        asm.putOwnByIndex(7, 6, 0)
        asm.putNewOwnById(4, 7, transformId)
        asm.ret(4)

        asm.bind(lblVertBottomNoScale)
        asm.loadConstString(6, fullPctId)
        asm.putNewOwnById(4, 6, widthId)
        asm.loadConstInt(6, 1)
        asm.putNewOwnById(4, 6, flexId)
        asm.putNewOwnById(4, 6, flexGrowId)
        asm.putNewOwnById(4, 6, flexShrinkId)
        asm.loadConstInt(6, 0)
        asm.putNewOwnById(4, 6, flexBasisId)
        asm.putNewOwnById(4, 6, marginTopId)
        asm.loadConstString(6, autoId)
        asm.putNewOwnById(4, 6, heightId)
        asm.newArray(7, 0)
        asm.putNewOwnById(4, 7, transformId)
        asm.ret(4)

        // Inactive bottom reset so Fabric/Yoga clears Cover's cached width/height/flexBasis/alignSelf
        // when unfolding back to the tall main screen:
        // [this.style, { flex: 1, flexGrow: 1, flexShrink: 1, flexBasis: 0, width: 'auto', height: 'auto',
        //                alignSelf: 'auto', paddingTop: 0, marginTop: 0, justifyContent: 'flex-start',
        //                alignItems: 'stretch', transform: [] }]
        asm.bind(lblBottomReset)
        asm.getProp(4, 0, 5, styleId)
        asm.newObject(5)
        asm.loadConstInt(6, 1)
        asm.putNewOwnById(5, 6, flexId)
        asm.putNewOwnById(5, 6, flexGrowId)
        asm.putNewOwnById(5, 6, flexShrinkId)
        asm.loadConstInt(6, 0)
        asm.putNewOwnById(5, 6, flexBasisId)
        asm.putNewOwnById(5, 6, paddingTopId)
        asm.putNewOwnById(5, 6, marginTopId)
        asm.loadConstString(6, autoId)
        asm.putNewOwnById(5, 6, widthId)
        asm.putNewOwnById(5, 6, heightId)
        asm.putNewOwnById(5, 6, alignSelfId)
        asm.loadConstString(6, flexStartId)
        asm.putNewOwnById(5, 6, justifyContentId)
        asm.loadConstString(6, stretchId)
        asm.putNewOwnById(5, 6, alignItemsId)
        asm.newArray(6, 0)
        asm.putNewOwnById(5, 6, transformId)
        asm.newArray(6, 2)
        asm.putOwnByIndex(6, 4, 0)
        asm.putOwnByIndex(6, 5, 1)
        asm.ret(6)

        // Stock export getter (returns Home component)
        asm.bind(lblOrig)
        for (r in 0 until minOf(7, orig.frameSize)) {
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
            siteLabel = "$label:HomeStylesGetter",
            exceptionHandlerDelta = prefixLen,
        )
    }

    // =========================================================================
    // SITE 4: Home's 4 STYLE useMemo CLOSURES (0 BYTES TOUCHED IN Home)
    // =========================================================================

    private data class HomeStyleMemos(
        val containerFn: FunctionMeta,
        val imageFn: FunctionMeta,
        val mainButtonsFn: FunctionMeta,
        val mainButtonFn: FunctionMeta,
    )

    private fun extractHomeStyleMemos(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
    ): HomeStyleMemos {
        val homeFn = RNFBConfigGuardRewriter.findUniqueTarget(
            doc = doc,
            stringIds = stringIds,
            functionName = "Home",
            requiredStrings = listOf("HomeCaptureStage", "mediaToUpload", "setMediaToUpload", "goToCaptureStage"),
        )
        val homeCode = doc.copySlice(homeFn.codeOffset, homeFn.codeSize)
        val closures = collectClosures(homeCode, generatorsOnly = false)
            .distinct()
            .map { doc.readFunctionMeta(it) }
            .filter { it.paramCount == 1 && it.codeSize <= 220 }

        val containerId = stringIds.getValue("container")
        val imageId = stringIds.getValue("image")
        val mainButtonsId = stringIds.getValue("mainButtons")
        val mainButtonId = stringIds.getValue("mainButton")
        val heightId = stringIds.getValue("height")
        val widthId = stringIds.getValue("width")
        val marginTopId = stringIds.getValue("marginTop")
        val marginBottomId = stringIds.getValue("marginBottom")
        val aspectRatioId = stringIds.getValue("aspectRatio")
        val paddingVerticalId = stringIds.getValue("paddingVertical")

        fun findUniqueMemo(name: String, predicate: (FunctionMeta) -> Boolean): FunctionMeta {
            val hits = closures.filter { hasModuleEnvRead(doc, it) && predicate(it) }
            require(hits.size == 1) {
                "Expected 1 Home '$name' style useMemo closure, found ${hits.size}."
            }
            return hits.single()
        }

        return HomeStyleMemos(
            containerFn = findUniqueMemo("container") { fn ->
                HbcDecoder.containsAllStringRefs(doc, fn, listOf(containerId, heightId, marginTopId, marginBottomId))
            },
            imageFn = findUniqueMemo("image") { fn ->
                HbcDecoder.containsAllStringRefs(doc, fn, listOf(imageId, widthId, marginTopId, aspectRatioId))
            },
            mainButtonsFn = findUniqueMemo("mainButtons") { fn ->
                HbcDecoder.containsAllStringRefs(doc, fn, listOf(mainButtonsId, paddingVerticalId))
            },
            mainButtonFn = findUniqueMemo("mainButton") { fn ->
                HbcDecoder.containsAllStringRefs(doc, fn, listOf(mainButtonId, widthId)) &&
                    !HbcDecoder.containsAllStringRefs(doc, fn, listOf(marginTopId))
            },
        )
    }

    private fun patchContainerMemo(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        fn: FunctionMeta,
        label: String,
    ): RelocationResult {
        val heightId = stringIds.getValue("height")
        val flexId = stringIds.getValue("flex")
        val marginBottomId = stringIds.getValue("marginBottom")

        // Keep container in stock flexDirection:'column' / flexWrap:'nowrap' at all times (both Split
        // Studio and Compact Vertical) so Reanimated Animated.View never suffers Fabric/Yoga
        // row->column computedFlexBasis retention when unfolding back to the main screen!
        return patchStyleMemoClosure(
            doc = doc,
            stringIds = stringIds,
            targetFn = fn,
            siteLabel = "$label:containerMemo",
        ) { asm, rRet, rState, s1, s2, s3, _ ->
            // Reclaim excessive Android 15 bottom gesture inset on cover screens (both Split & Vertical).
            asm.newObject(s1)
            asm.getProp(s2, rState, s3, flexId) // usableH = appHeight - top - min(bottom, 14)
            asm.putNewOwnById(s1, s2, heightId)
            asm.getProp(s2, rState, s3, marginBottomId) // effBottom = min(bottom, 14)
            asm.putNewOwnById(s1, s2, marginBottomId)

            asm.newArray(s3, 2)
            asm.putOwnByIndex(s3, rRet, 0)
            asm.putOwnByIndex(s3, s1, 1)
            asm.mov(rRet, s3)
        }
    }

    private fun patchImageMemo(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        fn: FunctionMeta,
        label: String,
    ): RelocationResult {
        val splitId = stringIds.getValue("split")
        val marginTopId = stringIds.getValue("marginTop")
        val marginLeftId = stringIds.getValue("marginLeft")
        val alignSelfId = stringIds.getValue("alignSelf")
        val flexStartId = stringIds.getValue("flex-start")
        val centerId = stringIds.getValue("center")
        val borderRadiusId = stringIds.getValue("borderRadius")

        return patchStyleMemoClosure(
            doc = doc,
            stringIds = stringIds,
            targetFn = fn,
            siteLabel = "$label:imageMemo",
            emitInactiveReset = { asm, rRet, s1, s2, s3 ->
                asm.newObject(s1)
                asm.loadConstInt(s2, 0)
                asm.putNewOwnById(s1, s2, marginLeftId)
                asm.loadConstString(s2, centerId)
                asm.putNewOwnById(s1, s2, alignSelfId)
                asm.newArray(s3, 2)
                asm.putOwnByIndex(s3, rRet, 0)
                asm.putOwnByIndex(s3, s1, 1)
                asm.mov(rRet, s3)
            },
        ) { asm, rRet, rState, s1, s2, s3, _ ->
            val lblNoMarginLeft = asm.createLabel("imgNoMarginLeft")
            val lblWrap = asm.createLabel("imgWrap")
            asm.newObject(s1)
            asm.loadConstInt(s2, 4)
            asm.putNewOwnById(s1, s2, marginTopId)
            asm.getProp(s2, rState, s3, borderRadiusId)
            asm.putNewOwnById(s1, s2, borderRadiusId)

            asm.getProp(s2, rState, s3, splitId)
            asm.jmpFalse(s2, lblNoMarginLeft)
            asm.loadConstString(s2, flexStartId)
            asm.putNewOwnById(s1, s2, alignSelfId)
            asm.loadConstInt(s2, 4)
            asm.putNewOwnById(s1, s2, marginLeftId)
            asm.jmp(lblWrap)
            asm.bind(lblNoMarginLeft)
            asm.loadConstString(s2, centerId)
            asm.putNewOwnById(s1, s2, alignSelfId)
            asm.loadConstInt(s2, 0)
            asm.putNewOwnById(s1, s2, marginLeftId)

            asm.bind(lblWrap)
            asm.newArray(s3, 2)
            asm.putOwnByIndex(s3, rRet, 0)
            asm.putOwnByIndex(s3, s1, 1)
            asm.mov(rRet, s3)
        }
    }

    private fun patchMainButtonsMemo(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        fn: FunctionMeta,
        label: String,
    ): RelocationResult {
        val splitId = stringIds.getValue("split")
        val positionId = stringIds.getValue("position")
        val absoluteId = stringIds.getValue("absolute")
        val relativeId = stringIds.getValue("relative")
        val topId = stringIds.getValue("top")
        val rightId = stringIds.getValue("right")
        val flexDirectionId = stringIds.getValue("flexDirection")
        val columnId = stringIds.getValue("column")
        val rowId = stringIds.getValue("row")
        val flexId = stringIds.getValue("flex")
        val flexGrowId = stringIds.getValue("flexGrow")
        val flexShrinkId = stringIds.getValue("flexShrink")
        val flexBasisId = stringIds.getValue("flexBasis")
        val widthId = stringIds.getValue("width")
        val cameraWidthId = stringIds.getValue("cameraWidth")
        val fullPctId = stringIds.getValue("100%")
        val autoId = stringIds.getValue("auto")
        val alignSelfId = stringIds.getValue("alignSelf")
        val heightId = stringIds.getValue("height")
        val sizeId = stringIds.getValue("size")
        val marginTopId = stringIds.getValue("marginTop")
        val paddingHorizontalId = stringIds.getValue("paddingHorizontal")
        val paddingVerticalId = stringIds.getValue("paddingVertical")
        val justifyContentId = stringIds.getValue("justifyContent")
        val spaceBetweenId = stringIds.getValue("space-between")
        val alignItemsId = stringIds.getValue("alignItems")
        val centerId = stringIds.getValue("center")

        return patchStyleMemoClosure(
            doc = doc,
            stringIds = stringIds,
            targetFn = fn,
            siteLabel = "$label:mainButtonsMemo",
            emitInactiveReset = { asm, rRet, s1, s2, s3 ->
                asm.newObject(s1)
                asm.loadConstString(s2, relativeId)
                asm.putNewOwnById(s1, s2, positionId)
                asm.loadConstInt(s2, 0)
                asm.putNewOwnById(s1, s2, topId)
                asm.putNewOwnById(s1, s2, flexBasisId)
                asm.putNewOwnById(s1, s2, marginTopId)
                asm.loadConstString(s2, autoId)
                asm.putNewOwnById(s1, s2, rightId)
                asm.putNewOwnById(s1, s2, alignSelfId)
                asm.putNewOwnById(s1, s2, heightId)
                asm.loadConstString(s2, rowId)
                asm.putNewOwnById(s1, s2, flexDirectionId)
                asm.loadConstString(s2, fullPctId)
                asm.putNewOwnById(s1, s2, widthId)
                asm.loadConstInt(s2, 1)
                asm.putNewOwnById(s1, s2, flexId)
                asm.putNewOwnById(s1, s2, flexGrowId)
                asm.putNewOwnById(s1, s2, flexShrinkId)
                asm.newArray(s3, 2)
                asm.putOwnByIndex(s3, rRet, 0)
                asm.putOwnByIndex(s3, s1, 1)
                asm.mov(rRet, s3)
            },
        ) { asm, rRet, rState, s1, s2, s3, _ ->
            val lblVertical = asm.createLabel("mainBtnsVert")
            val lblWrap = asm.createLabel("mainBtnsWrap")

            asm.getProp(s1, rState, s2, splitId)
            asm.jmpFalse(s1, lblVertical)

            // Split: right vertical thumb rail positioned cleanly beside the left-aligned 1:1
            // viewfinder inside the stock flexDirection:'column' container (never wraps onto Row 3
            // and never mutates container's flexDirection/flexWrap!).
            asm.newObject(s1)
            asm.loadConstString(s2, absoluteId)
            asm.putNewOwnById(s1, s2, positionId)
            asm.loadConstInt(s2, 4)
            asm.putNewOwnById(s1, s2, topId)
            asm.loadConstInt(s2, 0)
            asm.putNewOwnById(s1, s2, rightId)
            asm.putNewOwnById(s1, s2, flexId)
            asm.putNewOwnById(s1, s2, flexGrowId)
            asm.putNewOwnById(s1, s2, marginTopId)
            asm.putNewOwnById(s1, s2, paddingHorizontalId)
            asm.loadConstInt(s2, 1)
            asm.putNewOwnById(s1, s2, flexShrinkId)
            asm.loadConstString(s2, autoId)
            asm.putNewOwnById(s1, s2, flexBasisId)
            asm.putNewOwnById(s1, s2, alignSelfId)
            asm.getProp(s2, rState, s3, widthId) // railW = Math.floor(appWidth - cameraWidth - 4)
            asm.putNewOwnById(s1, s2, widthId)
            asm.getProp(s2, rState, s3, cameraWidthId) // exact height of 1:1 viewfinder
            asm.putNewOwnById(s1, s2, heightId)
            asm.loadConstString(s2, columnId)
            asm.putNewOwnById(s1, s2, flexDirectionId)
            asm.loadConstInt(s2, 16)
            asm.putNewOwnById(s1, s2, paddingVerticalId)
            asm.loadConstString(s2, spaceBetweenId)
            asm.putNewOwnById(s1, s2, justifyContentId)
            asm.loadConstString(s2, centerId)
            asm.putNewOwnById(s1, s2, alignItemsId)
            asm.jmp(lblWrap)

            // Vertical: compact centered horizontal capture row
            asm.bind(lblVertical)
            asm.newObject(s1)
            asm.loadConstString(s2, relativeId)
            asm.putNewOwnById(s1, s2, positionId)
            asm.loadConstInt(s2, 0)
            asm.putNewOwnById(s1, s2, topId)
            asm.putNewOwnById(s1, s2, flexId)
            asm.putNewOwnById(s1, s2, flexGrowId)
            asm.putNewOwnById(s1, s2, marginTopId)
            asm.loadConstString(s2, autoId)
            asm.putNewOwnById(s1, s2, rightId)
            asm.putNewOwnById(s1, s2, flexBasisId)
            asm.putNewOwnById(s1, s2, alignSelfId)
            asm.loadConstString(s2, rowId)
            asm.putNewOwnById(s1, s2, flexDirectionId)
            asm.loadConstString(s2, fullPctId)
            asm.putNewOwnById(s1, s2, widthId)
            asm.loadConstInt(s2, 28)
            asm.putNewOwnById(s1, s2, paddingHorizontalId)
            asm.loadConstInt(s2, 2)
            asm.putNewOwnById(s1, s2, paddingVerticalId)
            asm.loadConstInt(s2, 1)
            asm.putNewOwnById(s1, s2, flexShrinkId)
            asm.getProp(s2, rState, s3, sizeId)
            asm.loadConstInt(s3, 6)
            asm.add(s2, s2, s3)
            asm.putNewOwnById(s1, s2, heightId)

            asm.bind(lblWrap)
            asm.newArray(s3, 2)
            asm.putOwnByIndex(s3, rRet, 0)
            asm.putOwnByIndex(s3, s1, 1)
            asm.mov(rRet, s3)
        }
    }

    private fun patchMainButtonMemo(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        fn: FunctionMeta,
        label: String,
    ): RelocationResult {
        val widthId = stringIds.getValue("width")
        val sizeId = stringIds.getValue("size")

        return patchStyleMemoClosure(doc, stringIds, fn, "$label:mainButtonMemo") { asm, rRet, rState, s1, s2, s3, _ ->
            asm.newObject(s1)
            asm.getProp(s2, rState, s3, sizeId)
            asm.putNewOwnById(s1, s2, widthId)

            asm.newArray(s3, 2)
            asm.putOwnByIndex(s3, rRet, 0)
            asm.putOwnByIndex(s3, s1, 1)
            asm.mov(rRet, s3)
        }
    }

    // =========================================================================
    // SITE 6b: FloatingNavBar (POST-HOOK hidden -> null + compact SCALE/BOTTOM)
    // =========================================================================

    private fun patchFloatingNavBar(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        label: String,
    ): RelocationResult {
        val navFn = RNFBConfigGuardRewriter.findUniqueTarget(
            doc = doc,
            stringIds = stringIds,
            functionName = "FloatingNavBar",
            requiredStrings = listOf("useNavBarOpacity", "useDimensions", "box-none"),
        )
        val origCode = doc.copySlice(navFn.codeOffset, navFn.codeSize)
        requireSmallMutableFn(navFn, "FloatingNavBar", rejectStackTopCalls = true, code = origCode)
        val pcs = collectInsnPcs(origCode)

        val jsxId = stringIds.getValue("jsx")
        val jsxsId = stringIds.getValue("jsxs")
        val viewId = stringIds.getValue("View")
        val pillId = stringIds.getValue("pill")
        val styleId = stringIds.getValue("style")
        val pointerEventsId = stringIds.getValue("pointerEvents")
        val childrenId = stringIds.getValue("children")
        val boxNoneId = stringIds.getValue("box-none")
        val layoutStateId = stringIds.getValue("layoutState")
        val activeId = stringIds.getValue("active")
        val barStyleId = stringIds.getValue("barStyle")
        val hiddenId = stringIds.getValue("hidden")
        val compactId = stringIds.getValue("compact")
        val bottomId = stringIds.getValue("bottom")
        val transformId = stringIds.getValue("transform")
        val scaleId = stringIds.getValue("scale")

        // 1. Resolve module env register, jsx-runtime env slot, react-native env slot.
        var modEnvReg = -1
        var jsxModSlot = -1
        var rnModSlot = -1
        for (i in pcs.indices) {
            val pc = pcs[i]
            if (origCode[pc] == OP_GET_ENVIRONMENT && modEnvReg < 0 && (origCode[pc + 2].toInt() and 0xff) == 0) {
                modEnvReg = origCode[pc + 1].toInt() and 0xff
            }
            val load = HbcDecoder.decodeLoadFromEnvironment(origCode, pc)
            if (load != null && load.envReg == modEnvReg && i + 1 < pcs.size) {
                val nextGet = HbcDecoder.decodeGetById(origCode, pcs[i + 1])
                if (nextGet != null && nextGet.objReg == load.dstReg) {
                    if (nextGet.stringId == jsxId && jsxModSlot < 0) jsxModSlot = load.slot
                    if (nextGet.stringId == viewId && rnModSlot < 0) rnModSlot = load.slot
                }
            }
        }
        require(modEnvReg >= 0 && jsxModSlot >= 0 && rnModSlot >= 0) {
            "Could not resolve env slots in FloatingNavBar fn#${navFn.index} (modEnv=$modEnvReg, jsx=$jsxModSlot, rn=$rnModSlot)."
        }

        // 2. Locate compactInsertPc (convergence point after pill <View> memo block, right before Animated.View memo check):
        //    Find the 'jsxs' + 'pill' rebuild block and take the target of the Jmp immediately before it.
        var pillRebuildIdx = -1
        for (i in 1 until pcs.size - 2) {
            val gJsxs = HbcDecoder.decodeGetById(origCode, pcs[i])
            if (gJsxs != null && gJsxs.stringId == jsxsId) {
                for (j in i + 1 until minOf(pcs.size, i + 6)) {
                    val gPill = HbcDecoder.decodeGetById(origCode, pcs[j])
                    if (gPill != null && gPill.stringId == pillId) {
                        pillRebuildIdx = i
                        break
                    }
                }
                if (pillRebuildIdx >= 0) break
            }
        }
        require(pillRebuildIdx > 0) {
            "Could not locate pill jsxs rebuild block in FloatingNavBar fn#${navFn.index}."
        }
        var compactInsertPc = -1
        for (k in pillRebuildIdx - 1 downTo maxOf(0, pillRebuildIdx - 5)) {
            val pc = pcs[k]
            if (origCode[pc] == OP_JMP || origCode[pc] == OP_JMP_LONG) {
                compactInsertPc = HbcDecoder.decodeJump(origCode, pc)?.targetRelPc ?: -1
                break
            }
        }
        require(compactInsertPc > pcs[pillRebuildIdx]) {
            "Could not locate Animated.View convergence PC after pill rebuild in FloatingNavBar fn#${navFn.index}."
        }

        // 3. Extract styleReg (r10), pillReg (r7), and undefReg (r9) from the Animated.View jsx Call3 right after compactInsertPc.
        var styleReg = -1
        var pillReg = -1
        var undefReg = -1
        var foundAnimatedView = false
        for (i in pcs.indices) {
            val pc = pcs[i]
            if (pc < compactInsertPc) continue
            val put = HbcDecoder.decodePutNewOwnById(origCode, pc)
            if (put != null) {
                when (put.stringId) {
                    styleId -> styleReg = put.valReg
                    childrenId -> pillReg = put.valReg
                }
            }
            val call = HbcDecoder.decodeCall(origCode, pc)
            if (call != null && styleReg >= 0 && pillReg >= 0 && call.argRegs.size >= 2) {
                undefReg = call.argRegs[0]
                foundAnimatedView = true
                break
            }
        }
        require(foundAnimatedView && styleReg >= 0 && pillReg >= 0 && undefReg >= 0) {
            "Could not resolve Animated.View registers in FloatingNavBar fn#${navFn.index} " +
                "(style=$styleReg, pill=$pillReg, undef=$undefReg)."
        }

        // 4. Locate the single final Ret (AFTER all React hooks!).
        val (retPc, retReg) = findUniqueRet(origCode, "$label:FloatingNavBar")
        require(retPc > compactInsertPc) {
            "Expected FloatingNavBar Ret (+$retPc) after compactInsertPc (+$compactInsertPc)."
        }

        // 5. Allocate 7 fresh scratch registers above maxReferencedReg (leaves every stock register intact!).
        val baseReg = maxReferencedReg(origCode, navFn.frameSize) + 1
        val (s0, s1, s2, s3) = listOf(baseReg, baseReg + 1, baseReg + 2, baseReg + 3)
        val (s4, s5, s6) = listOf(baseReg + 4, baseReg + 5, baseReg + 6)
        val newFrameSize = maxOf(navFn.frameSize, baseReg + 7 + CALL3_OUTGOING_SLOTS)
        require(newFrameSize <= MAX_SMALL_FRAME_SIZE) {
            "FloatingNavBar fn#${navFn.index} frameSize=$newFrameSize exceeds small header."
        }

        // 6. Insert two 5-byte JmpLong trampoline stubs at compactInsertPc and retPc.
        val compactStub = byteArrayOf(OP_JMP_LONG, 0, 0, 0, 0)
        val retStub = byteArrayOf(OP_JMP_LONG, 0, 0, 0, 0)
        val outcome = insertMultipleAndAdjustJumps(
            origCode = origCode,
            insertions = listOf(
                InsertionSite(compactInsertPc, compactStub, redirectTargetsAtInsertOff = true),
                InsertionSite(retPc, retStub, redirectTargetsAtInsertOff = true),
            ),
            label = "$label:FloatingNavBar",
        )
        val body = outcome.code
        val compactStubPc = outcome.insertedAtPc.getValue(compactInsertPc)
        val retStubPc = outcome.insertedAtPc.getValue(retPc)
        val resumeCompactPc = outcome.origToNewPc.getValue(compactInsertPc)
        val resumeRetPc = outcome.origToNewPc.getValue(retPc)

        val baseCache = maxOf(navFn.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(body)) + 1
        val asm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = body.size + 280)
        asm.emitRaw(body)

        // Trampoline A: if (layoutState?.active && layoutState.barStyle === 'compact') {
        //   styleReg = [styleReg, { bottom: 6 }];
        //   pillReg = jsx(rn.View, { style: { transform: [{ scale: 0.86 }] }, pointerEvents: 'box-none', children: pillReg });
        // }
        val trampCompactPc = asm.pc
        val lblCompactResume = asm.createLabel("navCompactResume")

        emitGuardLayoutStateActive(asm, layoutStateId, activeId, rState = s1, rTmp1 = s0, rTmp2 = s2, lblSkip = lblCompactResume)
        asm.getProp(s2, s1, s3, barStyleId)
        asm.loadConstString(s3, compactId)
        asm.jStrictNotEqual(s2, s3, lblCompactResume)

        // styleReg = [styleReg, { bottom: 6 }]
        asm.newObject(s2)
        asm.loadConstInt(s3, 6)
        asm.putNewOwnById(s2, s3, bottomId)
        asm.newArray(s3, 2)
        asm.putOwnByIndex(s3, styleReg, 0)
        asm.putOwnByIndex(s3, s2, 1)
        asm.mov(styleReg, s3)

        // pillReg = jsx(rn.View, { style: { transform: [{ scale: 0.86 }] }, pointerEvents: 'box-none', children: pillReg })
        // Re-materialize env[0] and undefined locally instead of assuming modEnvReg/undefReg stay live at compactInsertPc.
        asm.getEnvironment(s5, 0)
        asm.loadFromEnv(s0, s5, jsxModSlot)
        asm.getProp(s1, s0, s2, jsxId)
        asm.loadFromEnv(s0, s5, rnModSlot)
        asm.getProp(s2, s0, s3, viewId)

        asm.newObject(s3)
        asm.loadConstDouble(s4, 0.86)
        asm.putNewOwnById(s3, s4, scaleId)
        asm.newArray(s4, 1)
        asm.putOwnByIndex(s4, s3, 0)
        asm.newObject(s5)
        asm.putNewOwnById(s5, s4, transformId)

        asm.newObject(s6)
        asm.putNewOwnById(s6, s5, styleId)
        asm.loadConstString(s4, boxNoneId)
        asm.putNewOwnById(s6, s4, pointerEventsId)
        asm.putNewOwnById(s6, pillReg, childrenId)
        asm.loadConstOp(OP_LOAD_CONST_UNDEFINED, s4)
        asm.call3(pillReg, s1, s4, s2, s6)

        asm.bind(lblCompactResume)
        run {
            asm.jmpAbsolute(resumeCompactPc)
        }

        // Trampoline B (at final Ret AFTER all hooks!):
        // if (layoutState?.active && layoutState.barStyle === 'hidden') return null;
        val trampRetPc = asm.pc
        val lblRetStock = asm.createLabel("navRetStock")

        emitGuardLayoutStateActive(asm, layoutStateId, activeId, rState = s1, rTmp1 = s0, rTmp2 = s2, lblSkip = lblRetStock)
        asm.getProp(s2, s1, s3, barStyleId)
        asm.loadConstString(s3, hiddenId)
        asm.jStrictNotEqual(s2, s3, lblRetStock)
        asm.loadConstOp(OP_LOAD_CONST_NULL, retReg)
        asm.ret(retReg)

        asm.bind(lblRetStock)
        run {
            asm.jmpAbsolute(resumeRetPc)
        }

        val finalCode = asm.finish()
        writeI32Le(finalCode, compactStubPc + 1, trampCompactPc - compactStubPc)
        writeI32Le(finalCode, retStubPc + 1, trampRetPc - retStubPc)

        return HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = navFn,
            newCode = finalCode,
            newFrameSize = newFrameSize,
            newHighestReadCacheIndex = maxOf(navFn.highestReadCacheIndex, asm.highestReadCacheIndex),
            siteLabel = "$label:FloatingNavBar",
            exceptionHandlerMap = outcome.origToNewPc,
            exceptionHandlerEndMap = outcome.origEndToNewPc,
        )
    }

    // =========================================================================
    // SITE 8: FloatingNavBarAccessories (POST-HOOK hidden -> null)
    // =========================================================================

    private fun patchFloatingNavBarAccessories(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        label: String,
    ): RelocationResult {
        val accFn = RNFBConfigGuardRewriter.findUniqueTarget(
            doc = doc,
            stringIds = stringIds,
            functionName = "FloatingNavBarAccessories",
            requiredStrings = listOf("NAV_BAR_VERTICAL_MARGIN", "SideButton", "HistoryOverflowMenu"),
        )
        val origCode = doc.copySlice(accFn.codeOffset, accFn.codeSize)
        requireSmallMutableFn(accFn, "FloatingNavBarAccessories", rejectStackTopCalls = true, code = origCode)
        val (retPc, retReg) = findUniqueRet(origCode, "$label:FloatingNavBarAccessories")

        val layoutStateId = stringIds.getValue("layoutState")
        val activeId = stringIds.getValue("active")
        val barStyleId = stringIds.getValue("barStyle")
        val hiddenId = stringIds.getValue("hidden")

        val baseReg = maxReferencedReg(origCode, accFn.frameSize) + 1
        val (s0, s1, s2, s3) = listOf(baseReg, baseReg + 1, baseReg + 2, baseReg + 3)
        val newFrameSize = maxOf(accFn.frameSize, baseReg + 4)
        require(newFrameSize <= MAX_SMALL_FRAME_SIZE) {
            "FloatingNavBarAccessories fn#${accFn.index} frameSize=$newFrameSize exceeds small header."
        }

        val baseCache = maxOf(accFn.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(origCode)) + 1
        val insAsm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = 96)
        val lblKeep = insAsm.createLabel("navAccKeep")

        emitGuardLayoutStateActive(insAsm, layoutStateId, activeId, rState = s1, rTmp1 = s0, rTmp2 = s2, lblSkip = lblKeep)
        insAsm.getProp(s2, s1, s3, barStyleId)
        insAsm.loadConstString(s3, hiddenId)
        insAsm.jStrictNotEqual(s2, s3, lblKeep)
        insAsm.loadConstOp(OP_LOAD_CONST_NULL, retReg)
        insAsm.bind(lblKeep)

        val outcome = HbcRelocator.insertAndAdjustJumpsWithMap(
            origCode = origCode,
            insertOff = retPc,
            insertedBlock = insAsm.finish(),
            label = "$label:FloatingNavBarAccessories",
            redirectTargetsAtInsertOff = true,
        )

        return HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = accFn,
            newCode = outcome.code,
            newFrameSize = newFrameSize,
            newHighestReadCacheIndex = maxOf(accFn.highestReadCacheIndex, insAsm.highestReadCacheIndex),
            siteLabel = "$label:FloatingNavBarAccessories",
            exceptionHandlerMap = outcome.origToNewPc,
            exceptionHandlerEndMap = outcome.origEndToNewPc,
        )
    }

    // =========================================================================
    // SITE 11: FloatingHeader — COVER SWIPE-DOWN REVEALABLE TOP BAR
    // =========================================================================

    private fun patchFloatingHeader(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        label: String,
    ): RelocationResult {
        val targetFn = RNFBConfigGuardRewriter.findUniqueTarget(
            doc = doc,
            stringIds = stringIds,
            functionName = "FloatingHeader",
            requiredStrings = listOf("avatarLayer", "tabHeaderLayer", "HomeTabHeader", "innerCircleExactSize"),
        )
        val origCode = doc.copySlice(targetFn.codeOffset, targetFn.codeSize)
        requireSmallMutableFn(targetFn, "FloatingHeader", rejectStackTopCalls = true, code = origCode)
        val pcs = collectInsnPcs(origCode)

        val useDimensionsId = stringIds.getValue("useDimensions")
        val insetsId = stringIds.getValue("insets")
        val headerHeightId = stringIds.getValue("headerHeight")
        val useStateId = stringIds.getValue("useState")
        val useEffectId = stringIds.getValue("useEffect")
        val viewId = stringIds.getValue("View")
        val jsxId = stringIds.getValue("jsx")
        val jsxsId = stringIds.getValue("jsxs")
        val layoutStateId = stringIds.getValue("layoutState")
        val activeId = stringIds.getValue("active")
        val headerId = stringIds.getValue("header")
        val styleId = stringIds.getValue("style")
        val pointerEventsId = stringIds.getValue("pointerEvents")
        val childrenId = stringIds.getValue("children")
        val boxNoneId = stringIds.getValue("box-none")
        val noneId = stringIds.getValue("none")
        val positionId = stringIds.getValue("position")
        val absoluteId = stringIds.getValue("absolute")
        val topId = stringIds.getValue("top")
        val leftId = stringIds.getValue("left")
        val rightId = stringIds.getValue("right")
        val bottomId = stringIds.getValue("bottom")
        val heightId = stringIds.getValue("height")
        val backgroundColorId = stringIds.getValue("backgroundColor")
        val backdropColorId = stringIds.getValue("rgba(0, 0, 0, 0.7)")
        val borderBottomLeftRadiusId = stringIds.getValue("borderBottomLeftRadius")
        val borderBottomRightRadiusId = stringIds.getValue("borderBottomRightRadius")
        val zIndexId = stringIds.getValue("zIndex")
        val elevationId = stringIds.getValue("elevation")

        var modEnvReg = -1
        var reactModSlot = -1
        var rnModSlot = -1
        var jsxModSlot = -1
        var sawUseDimensions = false
        var insetsReg = -1
        var headerHeightReg = -1
        var afterHeaderHeightPc = -1

        for (i in pcs.indices) {
            val pc = pcs[i]
            if (origCode[pc] == OP_GET_ENVIRONMENT && modEnvReg < 0 && (origCode[pc + 2].toInt() and 0xff) == 0) {
                modEnvReg = origCode[pc + 1].toInt() and 0xff
            }
            val load = HbcDecoder.decodeLoadFromEnvironment(origCode, pc)
            if (load != null && load.envReg == modEnvReg && i + 1 < pcs.size) {
                val nextGet = HbcDecoder.decodeGetById(origCode, pcs[i + 1])
                if (nextGet != null && nextGet.objReg == load.dstReg) {
                    if ((nextGet.stringId == useEffectId || nextGet.stringId == useStateId) && reactModSlot < 0) {
                        reactModSlot = load.slot
                    } else if (nextGet.stringId == viewId && rnModSlot < 0) {
                        rnModSlot = load.slot
                    } else if ((nextGet.stringId == jsxId || nextGet.stringId == jsxsId) && jsxModSlot < 0) {
                        jsxModSlot = load.slot
                    }
                }
            }
            val g = HbcDecoder.decodeGetById(origCode, pc)
            if (g != null) {
                if (g.stringId == useDimensionsId) {
                    sawUseDimensions = true
                } else if (sawUseDimensions) {
                    if (g.stringId == insetsId && insetsReg < 0) {
                        insetsReg = g.dstReg
                    } else if (g.stringId == headerHeightId && headerHeightReg < 0) {
                        headerHeightReg = g.dstReg
                        afterHeaderHeightPc = pc + HbcOpcodes.stepInstruction(origCode, pc, origCode.size)
                    }
                }
            }
        }

        val (retPc, retReg) = findUniqueRet(origCode, "$label:FloatingHeader")
        require(
            modEnvReg >= 0 && reactModSlot >= 0 && rnModSlot >= 0 && jsxModSlot >= 0 &&
                insetsReg >= 0 && headerHeightReg >= 0 && afterHeaderHeightPc in 1 until retPc,
        ) {
            "Could not resolve FloatingHeader fn#${targetFn.index} sites " +
                "(modEnv=$modEnvReg, react=$reactModSlot, rn=$rnModSlot, jsx=$jsxModSlot, " +
                "insets=r$insetsReg, hdrH=r$headerHeightReg, afterHdr=$afterHeaderHeightPc, ret=$retPc)."
        }

        val baseReg = maxReferencedReg(origCode, targetFn.frameSize) + 1
        val sOpen = baseReg
        val sInsetsTop = baseReg + 1
        val (s0, s1, s2, s3) = listOf(baseReg + 2, baseReg + 3, baseReg + 4, baseReg + 5)
        val (s4, s5, s6) = listOf(baseReg + 6, baseReg + 7, baseReg + 8)
        val newFrameSize = maxOf(targetFn.frameSize, baseReg + 9 + CALL3_OUTGOING_SLOTS)
        require(newFrameSize <= MAX_SMALL_FRAME_SIZE) {
            "FloatingHeader fn#${targetFn.index} frameSize=$newFrameSize exceeds small header."
        }

        val hookStub = byteArrayOf(OP_JMP_LONG, 0, 0, 0, 0)
        val retStub = byteArrayOf(OP_JMP_LONG, 0, 0, 0, 0)
        val outcome = insertMultipleAndAdjustJumps(
            origCode = origCode,
            insertions = listOf(
                InsertionSite(afterHeaderHeightPc, hookStub, redirectTargetsAtInsertOff = false),
                InsertionSite(retPc, retStub, redirectTargetsAtInsertOff = true),
            ),
            label = "$label:FloatingHeader",
        )
        val body = outcome.code
        val hookStubPc = outcome.insertedAtPc.getValue(afterHeaderHeightPc)
        val retStubPc = outcome.insertedAtPc.getValue(retPc)
        val resumeHookPc = outcome.origToNewPc.getValue(afterHeaderHeightPc)
        val resumeRetPc = outcome.origToNewPc.getValue(retPc)

        val baseCache = maxOf(targetFn.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(body)) + 1
        val asm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = body.size + 420)
        asm.emitRaw(body)

        // Trampoline A (right after useDimensions()):
        //   const insetsTop = (insets && insets.top) ? insets.top : 0;
        //   const [coverHeaderOpen, setCoverHeaderOpen] = react.useState(false); // unconditional hook!
        //   if (globalThis.layoutState) {
        //     globalThis.layoutState.header = setCoverHeaderOpen;
        //     if (globalThis.layoutState.active) {
        //       if (coverHeaderOpen) headerHeight = 54;
        //     } else if (coverHeaderOpen) {
        //       setCoverHeaderOpen(false); // reset cover reveal state on unfold so refolding starts clean
        //     }
        //   }
        val trampHookPc = asm.pc
        val lblAfterInsets = asm.createLabel("fhAfterInsets")
        val lblNotActive = asm.createLabel("fhNotActive")
        val lblHookResume = asm.createLabel("fhHookResume")

        asm.loadConstInt(sInsetsTop, 0)
        asm.jmpFalse(insetsReg, lblAfterInsets)
        asm.getProp(s0, insetsReg, s1, topId)
        asm.jmpFalse(s0, lblAfterInsets)
        asm.mov(sInsetsTop, s0)
        asm.bind(lblAfterInsets)

        asm.getEnvironment(s0, 0)
        asm.loadFromEnv(s1, s0, reactModSlot)
        asm.getProp(s2, s1, s3, useStateId)
        asm.loadConstOp(OP_LOAD_CONST_FALSE, s3)
        asm.loadConstOp(OP_LOAD_CONST_UNDEFINED, s4)
        asm.call2(s0, s2, s4, s3)
        asm.loadConstInt(s1, 0)
        asm.getByVal(sOpen, s0, s1)
        asm.loadConstInt(s1, 1)
        asm.getByVal(s2, s0, s1)

        asm.getGlobalObject(s0)
        asm.getProp(s1, s0, s3, layoutStateId)
        asm.jmpFalse(s1, lblHookResume)
        asm.loadConstString(s3, headerId)
        asm.putByVal(s1, s3, s2)
        asm.getProp(s3, s1, s4, activeId)
        asm.jmpFalse(s3, lblNotActive)
        asm.jmpFalse(sOpen, lblHookResume)
        asm.loadConstInt(headerHeightReg, 54)
        asm.jmp(lblHookResume)

        asm.bind(lblNotActive)
        asm.jmpFalse(sOpen, lblHookResume)
        asm.loadConstOp(OP_LOAD_CONST_FALSE, s3)
        asm.loadConstOp(OP_LOAD_CONST_UNDEFINED, s4)
        asm.call2(s0, s2, s4, s3)

        asm.bind(lblHookResume)
        run {
            asm.jmpAbsolute(resumeHookPc)
        }

        // Trampoline B (at final Ret AFTER all hooks!):
        //   if (!layoutState?.active) return retReg; // 100% stock unfolded
        //   if (!coverHeaderOpen) return null;       // hidden by default on cover screen
        //   return (
        //     <View pointerEvents="box-none" style={{ position: 'absolute', top: 0, left: 0, right: 0, bottom: 0, zIndex: 20, elevation: 12 }}>
        //       <View pointerEvents="none" style={{ position: 'absolute', top: 0, left: 0, right: 0, height: 54 + insetsTop, backgroundColor: 'rgba(0, 0, 0, 0.7)', borderBottomLeftRadius: 18, borderBottomRightRadius: 18 }} />
        //       {retReg}
        //     </View>
        //   );
        val trampRetPc = asm.pc
        val lblRetReveal = asm.createLabel("fhRetReveal")
        val lblRetStock = asm.createLabel("fhRetStock")

        emitGuardLayoutStateActive(asm, layoutStateId, activeId, rState = s1, rTmp1 = s0, rTmp2 = s2, lblSkip = lblRetStock)
        asm.jmpTrue(sOpen, lblRetReveal)
        asm.loadConstOp(OP_LOAD_CONST_NULL, retReg)
        asm.jmp(lblRetStock)

        asm.bind(lblRetReveal)
        asm.getEnvironment(s0, 0)
        asm.loadFromEnv(s1, s0, jsxModSlot)
        asm.getProp(s2, s1, s3, jsxId)  // s2 = jsx
        asm.getProp(s1, s1, s3, jsxsId) // s1 = jsxs
        asm.loadFromEnv(s3, s0, rnModSlot)
        asm.getProp(s3, s3, s4, viewId) // s3 = View

        // Backdrop bar: height = 54 + sInsetsTop
        asm.newObject(s5)
        asm.loadConstString(s6, absoluteId)
        asm.putNewOwnById(s5, s6, positionId)
        asm.loadConstInt(s6, 0)
        asm.putNewOwnById(s5, s6, topId)
        asm.putNewOwnById(s5, s6, leftId)
        asm.putNewOwnById(s5, s6, rightId)
        asm.loadConstInt(s6, 54)
        asm.add(s6, s6, sInsetsTop)
        asm.putNewOwnById(s5, s6, heightId)
        asm.loadConstString(s6, backdropColorId)
        asm.putNewOwnById(s5, s6, backgroundColorId)
        asm.loadConstInt(s6, 18)
        asm.putNewOwnById(s5, s6, borderBottomLeftRadiusId)
        asm.putNewOwnById(s5, s6, borderBottomRightRadiusId)

        asm.newObject(s6)
        asm.loadConstString(s4, noneId)
        asm.putNewOwnById(s6, s4, pointerEventsId)
        asm.putNewOwnById(s6, s5, styleId)
        asm.loadConstOp(OP_LOAD_CONST_UNDEFINED, s0)
        asm.call3(s4, s2, s0, s3, s6) // s4 = backdropView

        // Outer overlay container: preserves full screen bottom for retReg touch hit-testing while floating above viewfinder
        asm.newObject(s5)
        asm.loadConstString(s6, absoluteId)
        asm.putNewOwnById(s5, s6, positionId)
        asm.loadConstInt(s6, 0)
        asm.putNewOwnById(s5, s6, topId)
        asm.putNewOwnById(s5, s6, leftId)
        asm.putNewOwnById(s5, s6, rightId)
        asm.putNewOwnById(s5, s6, bottomId)
        asm.loadConstInt(s6, 20)
        asm.putNewOwnById(s5, s6, zIndexId)
        asm.loadConstInt(s6, 12)
        asm.putNewOwnById(s5, s6, elevationId)

        asm.newArray(s6, 2)
        asm.putOwnByIndex(s6, s4, 0)
        asm.putOwnByIndex(s6, retReg, 1)

        asm.newObject(s4)
        asm.loadConstString(s0, boxNoneId)
        asm.putNewOwnById(s4, s0, pointerEventsId)
        asm.putNewOwnById(s4, s5, styleId)
        asm.putNewOwnById(s4, s6, childrenId)
        asm.loadConstOp(OP_LOAD_CONST_UNDEFINED, s0)
        asm.call3(retReg, s1, s0, s3, s4)

        asm.bind(lblRetStock)
        run {
            asm.jmpAbsolute(resumeRetPc)
        }

        val finalCode = asm.finish()
        writeI32Le(finalCode, hookStubPc + 1, trampHookPc - hookStubPc)
        writeI32Le(finalCode, retStubPc + 1, trampRetPc - retStubPc)

        return HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = targetFn,
            newCode = finalCode,
            newFrameSize = newFrameSize,
            newHighestReadCacheIndex = maxOf(targetFn.highestReadCacheIndex, asm.highestReadCacheIndex),
            siteLabel = "$label:FloatingHeader",
            exceptionHandlerMap = outcome.origToNewPc,
            exceptionHandlerEndMap = outcome.origEndToNewPc,
        )
    }

    // =========================================================================
    // SITE 24: HomeTabHeader — RESTORE 54dp HEADER HEIGHT ON COVER REVEAL
    // =========================================================================

    private fun patchHomeTabHeader(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        label: String,
    ): RelocationResult {
        val targetFn = RNFBConfigGuardRewriter.findUniqueTarget(
            doc = doc,
            stringIds = stringIds,
            functionName = "HomeTabHeader",
            requiredStrings = listOf("headerHeight", "headerRow", "useDimensions"),
        )
        val origCode = doc.copySlice(targetFn.codeOffset, targetFn.codeSize)
        requireSmallMutableFn(targetFn, "HomeTabHeader", rejectStackTopCalls = true, code = origCode)
        val pcs = collectInsnPcs(origCode)

        val headerHeightId = stringIds.getValue("headerHeight")
        val layoutStateId = stringIds.getValue("layoutState")
        val activeId = stringIds.getValue("active")

        var headerHeightReg = -1
        var insertPc = -1
        for (pc in pcs) {
            val g = HbcDecoder.decodeGetById(origCode, pc)
            if (g != null && g.stringId == headerHeightId) {
                headerHeightReg = g.dstReg
                insertPc = pc + HbcOpcodes.stepInstruction(origCode, pc, origCode.size)
                break
            }
        }
        require(headerHeightReg >= 0 && insertPc > 0) {
            "Could not locate headerHeight lookup in HomeTabHeader fn#${targetFn.index}."
        }

        val baseReg = maxReferencedReg(origCode, targetFn.frameSize) + 1
        val (s0, s1, s2) = listOf(baseReg, baseReg + 1, baseReg + 2)
        val newFrameSize = maxOf(targetFn.frameSize, baseReg + 3)
        require(newFrameSize <= MAX_SMALL_FRAME_SIZE) {
            "HomeTabHeader fn#${targetFn.index} frameSize=$newFrameSize exceeds small header."
        }

        val baseCache = maxOf(targetFn.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(origCode)) + 1
        val insAsm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = 64)
        val lblKeep = insAsm.createLabel("hthKeep")

        emitGuardLayoutStateActive(insAsm, layoutStateId, activeId, rState = s1, rTmp1 = s0, rTmp2 = s2, lblSkip = lblKeep)
        insAsm.loadConstInt(headerHeightReg, 54)
        insAsm.bind(lblKeep)

        val outcome = HbcRelocator.insertAndAdjustJumpsWithMap(
            origCode = origCode,
            insertOff = insertPc,
            insertedBlock = insAsm.finish(),
            label = "$label:HomeTabHeader",
            redirectTargetsAtInsertOff = false,
        )

        return HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = targetFn,
            newCode = outcome.code,
            newFrameSize = newFrameSize,
            newHighestReadCacheIndex = maxOf(targetFn.highestReadCacheIndex, insAsm.highestReadCacheIndex),
            siteLabel = "$label:HomeTabHeader",
            exceptionHandlerMap = outcome.origToNewPc,
            exceptionHandlerEndMap = outcome.origEndToNewPc,
        )
    }
}
