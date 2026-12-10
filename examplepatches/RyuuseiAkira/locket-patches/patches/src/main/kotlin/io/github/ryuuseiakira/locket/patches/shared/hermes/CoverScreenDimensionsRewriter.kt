// patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/shared/hermes/CoverScreenDimensionsRewriter.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Cover screen Sites 1–2: useDimensions module init & hook rewriter

package io.github.ryuuseiakira.locket.patches.shared.hermes

import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcDocument.Companion.MAX_SMALL_FRAME_SIZE
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.CALL2_OUTGOING_SLOTS
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_CREATE_ENVIRONMENT
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_GET_ENVIRONMENT
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LESS
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_CONST_FALSE
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_CONST_TRUE
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_CONST_UNDEFINED
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcRewriterUtils.collectInsnPcs
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcRewriterUtils.requireSmallMutableFn

internal object CoverScreenDimensionsRewriter {

    fun apply(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.CoverScreenLayout,
        label: String,
    ): List<AppliedSite> {
        val sites = ArrayList<AppliedSite>(2)
        val dimCtx = extractDimensionsContext(doc, stringIds)
        sites.addAll(patchDimensionsModuleInit(doc, dimCtx, label).sites)
        sites.addAll(patchUseDimensionsHook(doc, stringIds, dimCtx, mutation, label).sites)
        return sites
    }

    // =========================================================================
    // SITE 1 & 2: useDimensions MODULE INIT + HOOK
    // =========================================================================

    private data class DimensionsContext(
        val moduleInitFn: FunctionMeta,
        val useDimensionsFn: FunctionMeta,
        val moduleEnvReg: Int,
        val rnModReg: Int,
        val getDimensionsPc: Int,
        val rnModSlot: Int,
        val compilerModSlot: Int,
        val safeAreaModSlot: Int,
        val appHeightSlot: Int,
        val appWidthSlot: Int,
    )

    private fun extractDimensionsContext(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
    ): DimensionsContext {
        val emptyId = stringIds.getValue("")
        val headerHeightConstId = stringIds.getValue("HEADER_HEIGHT")
        val borderDivisorId = stringIds.getValue("IMAGE_BORDER_RADIUS_DIVISOR")
        val useDimId = stringIds.getValue("useDimensions")
        val dimensionsId = stringIds.getValue("Dimensions")

        val modCandidates = doc.functionsNamed(emptyId).filter { fn ->
            fn.paramCount == 8 && HbcDecoder.containsAllStringRefs(
                doc,
                fn,
                listOf(headerHeightConstId, borderDivisorId, useDimId, dimensionsId),
            )
        }
        require(modCandidates.size == 1) {
            "Expected 1 useDimensions module init function, found ${modCandidates.size}."
        }
        val modFn = modCandidates.single()
        requireSmallMutableFn(modFn, "useDimensions module init")
        val modCode = doc.copySlice(modFn.codeOffset, modFn.codeSize)
        val modPcs = collectInsnPcs(modCode)

        var moduleEnvReg = -1
        var rnModReg = -1
        var getDimensionsPc = -1
        var useDimFn: FunctionMeta? = null

        for (pc in modPcs) {
            if (modCode[pc] == OP_CREATE_ENVIRONMENT && moduleEnvReg < 0) {
                moduleEnvReg = modCode[pc + 1].toInt() and 0xff
            }
            val g = HbcDecoder.decodeGetById(modCode, pc)
            if (g != null && g.stringId == dimensionsId && getDimensionsPc < 0) {
                getDimensionsPc = pc
                rnModReg = g.objReg
            }
            val cl = HbcDecoder.decodeCreateClosure(modCode, pc, generatorsOnly = false)
            if (cl != null) {
                val target = doc.readFunctionMeta(cl.funcIdx)
                if (target.nameId == useDimId) {
                    require(useDimFn == null || useDimFn.index == target.index) {
                        "Ambiguous useDimensions closures in fn#${modFn.index}."
                    }
                    useDimFn = target
                }
            }
        }
        require(moduleEnvReg >= 0 && rnModReg >= 0 && getDimensionsPc > 0) {
            "Could not resolve module env ($moduleEnvReg) / react-native reg ($rnModReg) / Dimensions PC ($getDimensionsPc) in fn#${modFn.index}."
        }
        require(useDimFn != null) {
            "Could not locate useDimensions closure inside module init fn#${modFn.index}."
        }
        requireSmallMutableFn(useDimFn, "useDimensions")
        val rnModSlot = modFn.envSize
        require(rnModSlot < 0xff) {
            "useDimensions module init fn#${modFn.index} envSize=${modFn.envSize} has no free slot."
        }

        // Inspect stock useDimensions hook to dynamically resolve its env slots.
        val hookCode = doc.copySlice(useDimFn.codeOffset, useDimFn.codeSize)
        val hookPcs = collectInsnPcs(hookCode)
        val cId = stringIds.getValue("c")
        val useSafeAreaId = stringIds.getValue("useSafeAreaInsets")
        val appHeightId = stringIds.getValue("appHeight")
        val appWidthId = stringIds.getValue("appWidth")

        var hookEnv0Reg = -1
        var compilerModSlot = -1
        var safeAreaModSlot = -1
        var appHeightSlot = -1
        var appWidthSlot = -1

        for (i in hookPcs.indices) {
            val pc = hookPcs[i]
            if (hookCode[pc] == OP_GET_ENVIRONMENT && (hookCode[pc + 2].toInt() and 0xff) == 0) {
                hookEnv0Reg = hookCode[pc + 1].toInt() and 0xff
            }
            val load = HbcDecoder.decodeLoadFromEnvironment(hookCode, pc)
            if (load != null && load.envReg == hookEnv0Reg && i + 1 < hookPcs.size) {
                val nextPc = hookPcs[i + 1]
                val nextGet = HbcDecoder.decodeGetById(hookCode, nextPc)
                if (nextGet != null && nextGet.objReg == load.dstReg) {
                    if (nextGet.stringId == cId && compilerModSlot < 0) compilerModSlot = load.slot
                    if (nextGet.stringId == useSafeAreaId && safeAreaModSlot < 0) safeAreaModSlot = load.slot
                }
                val nextPut = HbcDecoder.decodePutNewOwnById(hookCode, nextPc)
                if (nextPut != null && nextPut.valReg == load.dstReg) {
                    if (nextPut.stringId == appHeightId && appHeightSlot < 0) appHeightSlot = load.slot
                    if (nextPut.stringId == appWidthId && appWidthSlot < 0) appWidthSlot = load.slot
                }
            }
        }
        require(compilerModSlot >= 0 && safeAreaModSlot >= 0 && appHeightSlot >= 0 && appWidthSlot >= 0) {
            "Could not resolve env slots in useDimensions fn#${useDimFn.index} " +
                "(c=$compilerModSlot, safeArea=$safeAreaModSlot, appHeight=$appHeightSlot, appWidth=$appWidthSlot)."
        }

        return DimensionsContext(
            moduleInitFn = modFn,
            useDimensionsFn = useDimFn,
            moduleEnvReg = moduleEnvReg,
            rnModReg = rnModReg,
            getDimensionsPc = getDimensionsPc,
            rnModSlot = rnModSlot,
            compilerModSlot = compilerModSlot,
            safeAreaModSlot = safeAreaModSlot,
            appHeightSlot = appHeightSlot,
            appWidthSlot = appWidthSlot,
        )
    }

    private fun patchDimensionsModuleInit(
        doc: HbcDocument,
        ctx: DimensionsContext,
        label: String,
    ): RelocationResult {
        val orig = doc.readFunctionMeta(ctx.moduleInitFn.index)
        val origCode = doc.copySlice(orig.codeOffset, orig.codeSize)
        val insAsm = HbcAssembler(doc, initialReadCacheIndex = 1, initialCapacity = 8)
        insAsm.storeToEnv(ctx.moduleEnvReg, ctx.rnModSlot, ctx.rnModReg)
        val outcome = HbcRelocator.insertAndAdjustJumpsWithMap(
            origCode = origCode,
            insertOff = ctx.getDimensionsPc,
            insertedBlock = insAsm.finish(),
            label = "$label:useDimensionsModuleInit",
            redirectTargetsAtInsertOff = true,
        )
        return HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = orig,
            newCode = outcome.code,
            newFrameSize = orig.frameSize,
            newHighestReadCacheIndex = orig.highestReadCacheIndex,
            siteLabel = "$label:useDimensionsModuleInit",
            exceptionHandlerMap = outcome.origToNewPc,
            exceptionHandlerEndMap = outcome.origEndToNewPc,
            newEnvSize = ctx.rnModSlot + 1,
        )
    }

    private fun patchUseDimensionsHook(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        ctx: DimensionsContext,
        mutation: HermesMutation.CoverScreenLayout,
        label: String,
    ): RelocationResult {
        val orig = doc.readFunctionMeta(ctx.useDimensionsFn.index)

        // String IDs
        val cId = stringIds.getValue("c")
        val useSafeAreaId = stringIds.getValue("useSafeAreaInsets")
        val useWindowDimId = stringIds.getValue("useWindowDimensions")
        val topId = stringIds.getValue("top")
        val bottomId = stringIds.getValue("bottom")
        val widthId = stringIds.getValue("width")
        val heightId = stringIds.getValue("height")
        val emptyStrId = stringIds.getValue("")
        val colonStrId = stringIds.getValue(":")
        val configKeyId = stringIds.getValue(mutation.configKey)
        val modeValueKeyId = stringIds.getValue(mutation.modeValueKey)
        val layoutValueKeyId = stringIds.getValue(mutation.layoutValueKey)
        val navBarValueKeyId = stringIds.getValue(mutation.navBarValueKey)
        val autoId = stringIds.getValue("auto")
        val alwaysId = stringIds.getValue("always")
        val offId = stringIds.getValue("off")
        val splitId = stringIds.getValue("split")
        val verticalId = stringIds.getValue("vertical")
        val hiddenId = stringIds.getValue("hidden")
        val compactId = stringIds.getValue("compact")
        val mathId = stringIds.getValue("Math")
        val roundId = stringIds.getValue("round")
        val floorId = stringIds.getValue("floor")
        val layoutStateId = stringIds.getValue("layoutState")
        val headerId = stringIds.getValue("header")
        val activeId = stringIds.getValue("active")
        val barStyleId = stringIds.getValue("barStyle")
        val cameraWidthId = stringIds.getValue("cameraWidth")
        val headerHeightId = stringIds.getValue("headerHeight")
        val borderRadiusId = stringIds.getValue("borderRadius")
        val borderWidthId = stringIds.getValue("borderWidth")
        val scaleId = stringIds.getValue("scale")
        val sizeId = stringIds.getValue("size")
        val appWidthId = stringIds.getValue("appWidth")
        val appHeightId = stringIds.getValue("appHeight")
        val flexId = stringIds.getValue("flex")
        val marginBottomId = stringIds.getValue("marginBottom")
        val aspectRatioId = stringIds.getValue("aspectRatio")
        val isVerticallyShortId = stringIds.getValue("isVerticallyShort")
        val insetsId = stringIds.getValue("insets")

        // Register map (r0..r22 = 23 locals + Call2 8 outgoing slots = 31 <= 127)
        val rEnv = 0
        val rUndef = 1
        val rCache = 2
        val rTop = 3
        val rBottom = 4
        val rAppW = 5
        val rAppH = 6
        val rAspect = 7
        val rMode = 8
        val rLayout = 9
        val rNavMode = 10
        val rDimKey = 11
        val rStateKey = 12
        val rMath = 13
        val rUsableH = 14
        val rHeaderH = 15
        val rCamW = 16
        val rNavRes = 17
        val rShutterPx = 18
        val rT0 = 19
        val rT1 = 20
        val rT2 = 21
        val rT3 = 22
        val newFrameSize = maxOf(orig.frameSize, 23 + CALL2_OUTGOING_SLOTS)
        require(newFrameSize <= MAX_SMALL_FRAME_SIZE) {
            "useDimensions fn#${orig.index} frameSize=$newFrameSize exceeds small header."
        }

        val asm = HbcAssembler(doc, initialReadCacheIndex = 1, initialCapacity = 960)

        val lblHaveAppW = asm.createLabel("dimHaveAppW")
        val lblHaveAppH = asm.createLabel("dimHaveAppH")
        val lblCfgLoaded = asm.createLabel("dimCfgLoaded")
        val lblCfgDisabled = asm.createLabel("dimCfgDisabled")
        val lblIsCover = asm.createLabel("dimIsCover")
        val lblCheckCache = asm.createLabel("dimCheckCache")
        val lblCacheMiss = asm.createLabel("dimCacheMiss")
        val lblStockCompute = asm.createLabel("dimStockCompute")
        val lblNavNotHidden = asm.createLabel("dimNavNotHidden")
        val lblNavNotCompact = asm.createLabel("dimNavNotCompact")
        val lblNavDone = asm.createLabel("dimNavDone")
        val lblSplitNavDone = asm.createLabel("dimSplitNavDone")
        val lblVertNavDone = asm.createLabel("dimVertNavDone")
        val lblVerticalPreset = asm.createLabel("dimVerticalPreset")
        val lblBuildCoverState = asm.createLabel("dimBuildCoverState")
        val lblSplitFlagFalse = asm.createLabel("dimSplitFlagFalse")
        val lblSplitFlagDone = asm.createLabel("dimSplitFlagDone")
        val lblStockNotShort = asm.createLabel("dimStockNotShort")
        val lblBuildResult = asm.createLabel("dimBuildResult")

        // 1. Unconditional React hooks (invariant order across every render and fold/unfold!)
        asm.getEnvironment(rEnv, 0)
        asm.loadConstOp(OP_LOAD_CONST_UNDEFINED, rUndef)

        // Hook #1: rCache = c(3)
        asm.loadFromEnv(rT0, rEnv, ctx.compilerModSlot)
        asm.getProp(rT1, rT0, rT2, cId)
        asm.loadConstInt(rT2, 3)
        asm.call2(rCache, rT1, rUndef, rT2)

        // Hook #2: insets = useSafeAreaInsets()
        asm.loadFromEnv(rT0, rEnv, ctx.safeAreaModSlot)
        asm.getProp(rT1, rT0, rT2, useSafeAreaId)
        asm.call1(rT0, rT1, rUndef)
        asm.getProp(rTop, rT0, rT2, topId)
        asm.getProp(rBottom, rT0, rT2, bottomId)

        // Hook #3: win = rn.useWindowDimensions() (live fold/unfold reactivity!)
        asm.loadFromEnv(rT0, rEnv, ctx.rnModSlot)
        asm.getProp(rT1, rT0, rT2, useWindowDimId)
        asm.call1(rT0, rT1, rT0)
        asm.getProp(rAppW, rT0, rT2, widthId)
        asm.getProp(rAppH, rT0, rT2, heightId)

        // Defensive fallback if width/height is <= 0
        asm.loadConstInt(rT0, 0)
        asm.jGreater(rAppW, rT0, lblHaveAppW)
        asm.loadFromEnv(rAppW, rEnv, ctx.appWidthSlot)
        asm.bind(lblHaveAppW)
        asm.jGreater(rAppH, rT0, lblHaveAppH)
        asm.loadFromEnv(rAppH, rEnv, ctx.appHeightSlot)
        asm.bind(lblHaveAppH)

        // aspectRatio = appHeight / appWidth
        asm.div(rAspect, rAppH, rAppW)

        // 2. Read RNFBConfigModule synchronously (screenLayout, displayMode, containerLayout, barStyle)
        RNFBConfigGuardRewriter.emitLoadConfigObject(
            asm = asm,
            doc = doc,
            stringIds = stringIds,
            r0 = rT0,
            r1 = rT1,
            r2 = rT2,
            onLoaded = lblCfgLoaded,
            onMissing = lblCfgDisabled,
        )

        asm.bind(lblCfgLoaded)
        // rT1 = constants object
        asm.loadConstString(rT2, configKeyId)
        asm.getByVal(rT0, rT1, rT2)
        asm.jmpFalse(rT0, lblCfgDisabled)

        RNFBConfigGuardRewriter.emitReadConfigValue(asm, rConst = rT1, rDst = rMode, rTmp = rT2, valueKeyId = modeValueKeyId) { dst ->
            asm.loadConstString(dst, autoId)
        }
        RNFBConfigGuardRewriter.emitReadConfigValue(asm, rConst = rT1, rDst = rLayout, rTmp = rT2, valueKeyId = layoutValueKeyId) { dst ->
            asm.loadConstString(dst, splitId)
        }
        RNFBConfigGuardRewriter.emitReadConfigValue(asm, rConst = rT1, rDst = rNavMode, rTmp = rT2, valueKeyId = navBarValueKeyId) { dst ->
            asm.loadConstString(dst, hiddenId)
        }

        // isCover = mode === 'always' || (mode === 'auto' && (aspectRatio < 1.35 || appHeight < 560))
        asm.loadConstString(rT0, alwaysId)
        asm.jStrictEqual(rMode, rT0, lblIsCover)
        asm.loadConstString(rT0, autoId)
        asm.jStrictNotEqual(rMode, rT0, lblCfgDisabled)
        asm.loadConstDouble(rT0, 1.35)
        asm.jLess(rAspect, rT0, lblIsCover)
        asm.loadConstInt(rT0, 560)
        asm.jLess(rAppH, rT0, lblIsCover)
        // fall through to lblCfgDisabled

        asm.bind(lblCfgDisabled)
        asm.loadConstString(rStateKey, offId)
        asm.jmp(lblCheckCache)

        asm.bind(lblIsCover)
        asm.add(rStateKey, rLayout, rNavMode)

        // 3. Build dimKey = "" + appWidth + ":" + appHeight + ":" + top + ":" + bottom & check c(3)
        asm.bind(lblCheckCache)
        asm.loadConstString(rT0, emptyStrId)
        asm.loadConstString(rT1, colonStrId)
        asm.add(rDimKey, rT0, rAppW)
        asm.add(rDimKey, rDimKey, rT1)
        asm.add(rDimKey, rDimKey, rAppH)
        asm.add(rDimKey, rDimKey, rT1)
        asm.add(rDimKey, rDimKey, rTop)
        asm.add(rDimKey, rDimKey, rT1)
        asm.add(rDimKey, rDimKey, rBottom)

        asm.loadConstInt(rT0, 0)
        asm.getByVal(rT1, rCache, rT0)
        asm.jStrictNotEqual(rT1, rDimKey, lblCacheMiss)
        asm.loadConstInt(rT0, 1)
        asm.getByVal(rT1, rCache, rT0)
        asm.jStrictNotEqual(rT1, rStateKey, lblCacheMiss)
        asm.loadConstInt(rT0, 2)
        asm.getByVal(rT0, rCache, rT0)
        asm.ret(rT0)

        // 4. Cache miss: branch between cover layout and 100% stock tall layout
        asm.bind(lblCacheMiss)
        asm.loadConstString(rT0, offId)
        asm.jStrictEqual(rStateKey, rT0, lblStockCompute)

        // --- Cover Screen Math ---
        asm.getGlobalObject(rT0)
        asm.getProp(rMath, rT0, rT1, mathId)

        // Reclaim excessive Android 15 edge-to-edge bottom gesture inset on cover screens while keeping 14dp
        // clearance for the system gesture bar:
        // effBottom (rT1) = Math.min(bottom, 14); usableH = Math.max(240, appHeight - top - effBottom)
        asm.loadConstInt(rT0, 14)
        emitMin(asm, rT1, rBottom, rT0)
        asm.sub(rUsableH, rAppH, rTop)
        asm.sub(rUsableH, rUsableH, rT1)
        emitMaxConst(asm, rUsableH, 240, rT0)

        // headerHeight = 0 (FloatingHeader & HomeHeader are hidden on cover screens to maximize viewfinder size)
        asm.loadConstInt(rHeaderH, 0)

        // navReserved = hidden ? 6 : (compact ? 50 : 78)
        asm.loadConstString(rT0, hiddenId)
        asm.jStrictNotEqual(rNavMode, rT0, lblNavNotHidden)
        asm.loadConstInt(rNavRes, 6)
        asm.jmp(lblNavDone)
        asm.bind(lblNavNotHidden)
        asm.loadConstString(rT0, compactId)
        asm.jStrictNotEqual(rNavMode, rT0, lblNavNotCompact)
        asm.loadConstInt(rNavRes, 50)
        asm.jmp(lblNavDone)
        asm.bind(lblNavNotCompact)
        asm.loadConstInt(rNavRes, 78)
        asm.bind(lblNavDone)

        // Branch on layout === 'vertical'
        asm.loadConstString(rT0, verticalId)
        asm.jStrictEqual(rLayout, rT0, lblVerticalPreset)

        // --- Split Studio Preset (no top bar -> big viewfinder + bold 56-82dp thumb shutter rail) ---
        // railW (rT2) = clamp(Math.round(appWidth * 0.235), 84, 102)
        asm.loadConstDouble(rT0, 0.235)
        asm.mul(rT0, rAppW, rT0)
        emitMathCall1(asm, rT2, rMath, roundId, rT0, rT1)
        emitClamp(asm, rT2, 84, 102, rT0)

        // candA (rT0) = appWidth - railW - 4 (marginLeft = 4 leaves railW dp for the right thumb rail)
        asm.sub(rT0, rAppW, rT2)
        asm.loadConstInt(rT1, 4)
        asm.sub(rT0, rT0, rT1)

        // navOff (rT3) = (navMode === 'hidden') ? 4 : (navMode === 'compact' ? navReserved + 8 : navReserved + 12)
        // Extra headroom in 'compact' (+8dp) and 'stock' (+12dp) clears the FloatingNavBar pill beneath the 0.82x HomeFriendsList.
        val lblSplitNavStock = asm.createLabel("dimSplitNavStock")
        asm.loadConstInt(rT3, 4)
        asm.loadConstString(rT1, hiddenId)
        asm.jStrictEqual(rNavMode, rT1, lblSplitNavDone)
        asm.loadConstString(rT1, compactId)
        asm.jStrictNotEqual(rNavMode, rT1, lblSplitNavStock)
        asm.loadConstInt(rT1, 8)
        asm.add(rT3, rNavRes, rT1)
        asm.jmp(lblSplitNavDone)
        asm.bind(lblSplitNavStock)
        asm.loadConstInt(rT1, 12)
        asm.add(rT3, rNavRes, rT1)
        asm.bind(lblSplitNavDone)

        // candB (rT1) = usableH - headerHeight - 54 - navOff (leaves room for black-gap dots + 0.82x friends strip)
        asm.sub(rT1, rUsableH, rHeaderH)
        asm.loadConstInt(rT2, 54)
        asm.sub(rT1, rT1, rT2)
        asm.sub(rT1, rT1, rT3)

        // cameraWidth = clamp(Math.floor(Math.min(candA, candB)), 160, 360)
        emitMin(asm, rT0, rT0, rT1)
        emitMathCall1(asm, rCamW, rMath, floorId, rT0, rT1)
        emitClamp(asm, rCamW, 160, 360, rT0)

        // shutterPx = clamp(Math.round(Math.min((appWidth - cameraWidth - 4) * 0.85, cameraWidth * 0.28)), 56, 82)
        // Bounds shutter against both horizontal rail width and vertical rail height (72dp Flip 5/6 hidden,
        // 82dp Flip 7 hidden, 63dp Flip 5/6 compact, 56dp Flip 5/6 stock with zero vertical overflow).
        asm.sub(rT0, rAppW, rCamW)
        asm.loadConstInt(rT1, 4)
        asm.sub(rT0, rT0, rT1)
        asm.loadConstDouble(rT1, 0.85)
        asm.mul(rT0, rT0, rT1)
        asm.loadConstDouble(rT2, 0.28)
        asm.mul(rT2, rCamW, rT2)
        emitMin(asm, rT0, rT0, rT2)
        emitMathCall1(asm, rShutterPx, rMath, roundId, rT0, rT1)
        emitClamp(asm, rShutterPx, 56, 82, rT0)
        asm.jmp(lblBuildCoverState)

        // --- Compact Vertical Preset (larger centered viewfinder + bolder horizontal shutter) ---
        asm.bind(lblVerticalPreset)
        // shutterPx = clamp(Math.round(usableH * 0.175), 58, 68)
        asm.loadConstDouble(rT0, 0.175)
        asm.mul(rT0, rUsableH, rT0)
        emitMathCall1(asm, rShutterPx, rMath, roundId, rT0, rT1)
        emitClamp(asm, rShutterPx, 58, 68, rT0)

        // shutterRowH (rT2) = shutterPx + 6
        asm.loadConstInt(rT0, 6)
        asm.add(rT2, rShutterPx, rT0)

        // navOff (rT3) = (navMode === 'hidden') ? 8 : (navReserved + 6)
        asm.loadConstInt(rT3, 8)
        asm.loadConstString(rT1, hiddenId)
        asm.jStrictEqual(rNavMode, rT1, lblVertNavDone)
        asm.loadConstInt(rT1, 6)
        asm.add(rT3, rNavRes, rT1)
        asm.bind(lblVertNavDone)

        // candA (rT0) = appWidth - 24
        asm.loadConstInt(rT1, 24)
        asm.sub(rT0, rAppW, rT1)

        // candB (rT1) = usableH - headerHeight - shutterRowH - 50 - navOff
        asm.sub(rT1, rUsableH, rHeaderH)
        asm.sub(rT1, rT1, rT2)
        asm.loadConstInt(rT2, 50)
        asm.sub(rT1, rT1, rT2)
        asm.sub(rT1, rT1, rT3)

        // cameraWidth = clamp(Math.floor(Math.min(candA, candB)), 150, 320)
        emitMin(asm, rT0, rT0, rT1)
        emitMathCall1(asm, rCamW, rMath, floorId, rT0, rT1)
        emitClamp(asm, rCamW, 150, 320, rT0)

        // --- Publish globalThis.layoutState ---
        asm.bind(lblBuildCoverState)
        asm.newObject(rT2)
        asm.loadConstOp(OP_LOAD_CONST_TRUE, rT0)
        asm.putNewOwnById(rT2, rT0, activeId)

        // split = (layout !== 'vertical')
        asm.loadConstString(rT1, verticalId)
        asm.jStrictEqual(rLayout, rT1, lblSplitFlagFalse)
        asm.loadConstOp(OP_LOAD_CONST_TRUE, rT0)
        asm.jmp(lblSplitFlagDone)
        asm.bind(lblSplitFlagFalse)
        asm.loadConstOp(OP_LOAD_CONST_FALSE, rT0)
        asm.bind(lblSplitFlagDone)
        asm.putNewOwnById(rT2, rT0, splitId)

        asm.putNewOwnById(rT2, rNavMode, barStyleId)
        asm.putNewOwnById(rT2, rCamW, cameraWidthId)

        // width (railWidth) = Math.floor(appWidth - cameraWidth - 4) (matches marginLeft: 4)
        asm.sub(rT0, rAppW, rCamW)
        asm.loadConstInt(rT1, 4)
        asm.sub(rT0, rT0, rT1)
        emitMathCall1(asm, rT0, rMath, floorId, rT0, rT1)
        asm.putNewOwnById(rT2, rT0, widthId)

        asm.putNewOwnById(rT2, rHeaderH, headerHeightId)
        asm.putNewOwnById(rT2, rNavRes, heightId)

        // borderRadius = Math.round(cameraWidth / 6.9)
        asm.loadConstDouble(rT1, 6.9)
        asm.div(rT0, rCamW, rT1)
        emitMathCall1(asm, rT0, rMath, roundId, rT0, rT1)
        asm.putNewOwnById(rT2, rT0, borderRadiusId)

        // stockSafeH (rT3) = Math.max(200, appHeight - top - bottom)
        // Matches stock CaptureButton's exact height multiplier so rendered diameter equals shutterPx!
        asm.sub(rT3, rAppH, rTop)
        asm.sub(rT3, rT3, rBottom)
        emitMaxConst(asm, rT3, 200, rT0)

        // scale (shutterRatio) = shutterPx / stockSafeH
        asm.div(rT0, rShutterPx, rT3)
        asm.putNewOwnById(rT2, rT0, scaleId)

        // borderWidth (CAPTURE_BUTTON_BORDER_RATIO override) = Math.max(0.0055, 3.8 / stockSafeH)
        // Crisp ~3.8dp gold shutter ring stroke matched to the larger 72-82dp cover capture button.
        val lblBorderRatioDone = asm.createLabel("dimBorderRatioDone")
        asm.loadConstDouble(rT0, 3.8)
        asm.div(rT0, rT0, rT3)
        asm.loadConstDouble(rT1, 0.0055)
        asm.jGreaterEqual(rT0, rT1, lblBorderRatioDone)
        asm.mov(rT0, rT1)
        asm.bind(lblBorderRatioDone)
        asm.putNewOwnById(rT2, rT0, borderWidthId)

        asm.putNewOwnById(rT2, rShutterPx, sizeId)
        asm.putNewOwnById(rT2, rAppW, appWidthId)
        asm.putNewOwnById(rT2, rAppH, appHeightId)

        // flex = usableH (appHeight - top - effBottom), marginBottom = effBottom (Math.min(bottom, 14))
        asm.putNewOwnById(rT2, rUsableH, flexId)
        asm.loadConstInt(rT0, 14)
        emitMin(asm, rT0, rBottom, rT0)
        asm.putNewOwnById(rT2, rT0, marginBottomId)

        // bottom (bottomStripH for Split Studio Row 3) =
        //   Math.max(46, Math.floor(usableH - headerHeight - cameraWidth - 4 - (navMode === 'hidden' ? 0 : navReserved)))
        val lblBottomKeepNav = asm.createLabel("dimBottomKeepNav")
        asm.sub(rT0, rUsableH, rHeaderH)
        asm.sub(rT0, rT0, rCamW)
        asm.loadConstInt(rT1, 4)
        asm.sub(rT0, rT0, rT1)
        asm.loadConstString(rT1, hiddenId)
        asm.jStrictEqual(rNavMode, rT1, lblBottomKeepNav)
        asm.sub(rT0, rT0, rNavRes)
        asm.bind(lblBottomKeepNav)
        emitMathCall1(asm, rT0, rMath, floorId, rT0, rT1)
        emitMaxConst(asm, rT0, 46, rT1)
        asm.putNewOwnById(rT2, rT0, bottomId)

        // top (historyImgSize for HistoryCell) =
        //   clamp(Math.floor(Math.min(appWidth - 84, stockSafeH - headerHeight - navReserved - 44)), 150, 340)
        // Reserves an 84dp right column (6dp left pad + 8dp gutter + 64dp vertical reaction rail + 6dp right edge)
        // and uses true stockSafeH (appHeight - top - bottom) so the photo + 30dp metadata strip never overlap
        // the right vertical reaction rail or Android 15 bottom gesture insets.
        asm.sub(rT0, rT3, rHeaderH)
        asm.sub(rT0, rT0, rNavRes)
        asm.loadConstInt(rT1, 44)
        asm.sub(rT0, rT0, rT1)
        asm.loadConstInt(rT1, 84)
        asm.sub(rT1, rAppW, rT1)
        emitMin(asm, rT0, rT0, rT1)
        emitMathCall1(asm, rT0, rMath, floorId, rT0, rT1)
        emitClamp(asm, rT0, 150, 340, rT1)
        asm.putNewOwnById(rT2, rT0, topId)

        val lblNoPrevCoverHdr = asm.createLabel("dimNoPrevCoverHdr")
        asm.getGlobalObject(rT0)
        asm.loadConstString(rT1, layoutStateId)
        asm.getByVal(rT3, rT0, rT1)
        asm.jmpFalse(rT3, lblNoPrevCoverHdr)
        asm.getProp(rT3, rT3, rT1, headerId)
        asm.jmpFalse(rT3, lblNoPrevCoverHdr)
        asm.putNewOwnById(rT2, rT3, headerId)
        asm.bind(lblNoPrevCoverHdr)
        asm.loadConstString(rT1, layoutStateId)
        asm.putByVal(rT0, rT1, rT2)

        // Publish dimKey (always truthy non-empty string) as isVerticallyShort on cover screens so
        // Home's mainButtonsMemo (memoized on [isVerticallyShort]) always re-runs with fresh
        // railW & cameraWidth whenever cover dimensions/DPI update (fixes stale rail height on refold/Z Flip 7).
        asm.mov(rT3, rDimKey)
        asm.jmp(lblBuildResult)

        // --- 100% Stock Unfolded / Disabled Math ---
        asm.bind(lblStockCompute)
        val lblNoPrevStockHdr = asm.createLabel("dimNoPrevStockHdr")
        asm.newObject(rT2)
        asm.loadConstOp(OP_LOAD_CONST_FALSE, rT0)
        asm.putNewOwnById(rT2, rT0, activeId)
        asm.getGlobalObject(rT0)
        asm.loadConstString(rT1, layoutStateId)
        asm.getByVal(rT3, rT0, rT1)
        asm.jmpFalse(rT3, lblNoPrevStockHdr)
        asm.getProp(rT3, rT3, rT1, headerId)
        asm.jmpFalse(rT3, lblNoPrevStockHdr)
        asm.putNewOwnById(rT2, rT3, headerId)
        asm.bind(lblNoPrevStockHdr)
        asm.loadConstString(rT1, layoutStateId)
        asm.putByVal(rT0, rT1, rT2)

        asm.loadConstDouble(rT0, 1.8)
        asm.less(rT3, rAspect, rT0) // isVerticallyShort = aspectRatio < 1.8
        asm.mov(rCamW, rAppW)
        asm.loadConstInt(rHeaderH, 72)
        asm.jmpFalse(rT3, lblStockNotShort)
        asm.loadConstInt(rT0, 40)
        asm.sub(rCamW, rAppW, rT0)
        asm.loadConstInt(rHeaderH, 45)
        asm.bind(lblStockNotShort)

        // --- Build & Cache Result Object ---
        asm.bind(lblBuildResult)
        asm.newObject(rT0)
        asm.putNewOwnById(rT0, rAppH, appHeightId)
        asm.putNewOwnById(rT0, rAppW, appWidthId)
        asm.putNewOwnById(rT0, rAspect, aspectRatioId)
        asm.putNewOwnById(rT0, rT3, isVerticallyShortId)
        asm.putNewOwnById(rT0, rCamW, cameraWidthId)
        asm.putNewOwnById(rT0, rHeaderH, headerHeightId)
        asm.newObject(rT1)
        asm.putNewOwnById(rT1, rBottom, bottomId)
        asm.putNewOwnById(rT1, rTop, topId)
        asm.putNewOwnById(rT0, rT1, insetsId)

        asm.loadConstInt(rT1, 0)
        asm.putByVal(rCache, rT1, rDimKey)
        asm.loadConstInt(rT1, 1)
        asm.putByVal(rCache, rT1, rStateKey)
        asm.loadConstInt(rT1, 2)
        asm.putByVal(rCache, rT1, rT0)
        asm.ret(rT0)

        return HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = orig,
            newCode = asm.finish(),
            newFrameSize = newFrameSize,
            newHighestReadCacheIndex = maxOf(orig.highestReadCacheIndex, asm.highestReadCacheIndex),
            siteLabel = "$label:useDimensions",
            explicitExceptionHandlers = emptyList(),
        )
    }

    // =========================================================================
    // DIMENSIONS ARITHMETIC HELPERS
    // =========================================================================

    private fun HbcAssembler.less(dst: Int, lhs: Int, rhs: Int) {
        emitByte(OP_LESS)
        emitByte(dst)
        emitByte(lhs)
        emitByte(rhs)
    }

    private fun emitMathCall1(
        asm: HbcAssembler,
        rDst: Int,
        rMath: Int,
        methodId: Int,
        rArg: Int,
        rFnTmp: Int,
    ) {
        asm.getProp(rFnTmp, rMath, rFnTmp, methodId)
        asm.call2(rDst, rFnTmp, rMath, rArg)
    }

    private fun emitClamp(
        asm: HbcAssembler,
        rVal: Int,
        minInt: Int,
        maxInt: Int,
        rTmp: Int,
    ) {
        val lblNotLow = asm.createLabel("clampNotLow")
        val lblNotHigh = asm.createLabel("clampNotHigh")
        asm.loadConstInt(rTmp, minInt)
        asm.jGreaterEqual(rVal, rTmp, lblNotLow)
        asm.mov(rVal, rTmp)
        asm.bind(lblNotLow)
        asm.loadConstInt(rTmp, maxInt)
        asm.jLessEqual(rVal, rTmp, lblNotHigh)
        asm.mov(rVal, rTmp)
        asm.bind(lblNotHigh)
    }

    private fun emitMaxConst(
        asm: HbcAssembler,
        rVal: Int,
        minInt: Int,
        rTmp: Int,
    ) {
        val lblDone = asm.createLabel("maxConstDone")
        asm.loadConstInt(rTmp, minInt)
        asm.jGreaterEqual(rVal, rTmp, lblDone)
        asm.mov(rVal, rTmp)
        asm.bind(lblDone)
    }

    private fun emitMin(
        asm: HbcAssembler,
        rDst: Int,
        rA: Int,
        rB: Int,
    ) {
        val lblDone = asm.createLabel("minDone")
        if (rDst != rA) asm.mov(rDst, rA)
        asm.jLessEqual(rA, rB, lblDone)
        asm.mov(rDst, rB)
        asm.bind(lblDone)
    }
}
