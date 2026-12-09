// patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/shared/hermes/MomentDraftsRewriter.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Moment drafts HBC v96 rewriter (5 compact sites, zero bytes in Home)

package io.github.ryuuseiakira.locket.patches.shared.hermes

import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcDocument.Companion.FLAG_HAS_DEBUG_INFO
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcDocument.Companion.MAX_SMALL_FRAME_SIZE
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.CALL2_OUTGOING_SLOTS
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.CALL_HEADER_SLOTS
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_CALL3
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_CREATE_ENVIRONMENT
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_GET_ENVIRONMENT
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_JMP_LONG
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_JSTRICT_NOT_EQUAL
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_JSTRICT_NOT_EQUAL_LONG
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_CONST_FALSE
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_CONST_NULL
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_CONST_UNDEFINED
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_STORE_TO_ENVIRONMENT
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_STORE_TO_ENVIRONMENT_L

/**
 * Implements the **Moment drafts** Hermes HBC v96 rewriter across 5 compact relocated functions
 * with **zero bytes modified in `Home` (`fn#52236`)** and 100% dynamic structural discovery:
 *
 * 1. **`Home` `captureStage` `useEffect` (`fn#52263`)**: mirrors `setMediaToUpload`,
 *    `setTextCaption`, `goToCaptureStage`, `reset` (`handleRetake`), and `mediaToUpload` onto
 *    `globalThis.drafts` (preserving `.caption`, never referencing `PRECAPTURE` so it composes
 *    commutatively in `FWD`/`REV` with `ViewfinderDrawerStageSync` and `AlwaysOnTorch`). When
 *    `captureStage === "SENT"` and `mediaToUpload?.draftId` is truthy under `configKey`, clears
 *    `mediaToUpload.draftId = null` and emits `locket:draft:{"action":"delete","id":...}`.
 * 2. **`Home` `textCaptionOverlayProps` `useMemo` (`fn#52332`)**: mirrors live `textCaption` onto
 *    `(globalThis.drafts ??= {}).caption` without changing `frameSize`.
 * 3. **`HomeHeader` (`fn#54313`)**: when `RNFBConfigModule[configKey]` is truthy, bypasses the
 *    outer `<View>` memo cache hit and appends a gold-accented left `DRAFT` `<TouchableOpacity>`
 *    bound via `onDownloadPress.bind(globalThis.drafts)` to the header container children.
 * 4. **`HomeHeader` `onDownloadPress` (`fn#54318`)**: when `this === globalThis.drafts`, reads
 *    `mediaToUpload` from `env[1]`, emits `locket:draft:{"action":"save",...}` with live
 *    `this.caption || ""`, and either invokes `this.reset()` (when `returnToCameraValueKey` is
 *    truthy) or stamps `media.draftId = media.draftId || "DRAFT"` in-place.
 * 5. **`HomeMediaPreview` (`fn#53938`)**: wraps only the outer `<View ref={ref} collapsable={false}>`
 *    return site (zero overlap with `CaptionAndMirrorRewriter`) to overlay a top-left
 *    `pointerEvents="none"` gold `DRAFT` badge whenever `RNFBConfigModule[configKey]` and
 *    `mediaToUpload?.draftId` are truthy, without mutating the memoized child register.
 */
internal object MomentDraftsRewriter {

    private const val CALL3_OUTGOING_SLOTS = CALL_HEADER_SLOTS + 3 // 9 slots

    fun applyMomentDrafts(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.MomentDrafts,
        label: String = mutation.label,
    ): RelocationResult {
        val homeCtx = extractHomeDraftsContext(doc, stringIds)
        val sites = ArrayList<AppliedSite>(6)

        // Site 1: Home captureStage useEffect (fn#52263)
        sites.addAll(patchCaptureStageEffect(doc, stringIds, homeCtx, mutation, label).sites)

        // Site 2: Home textCaptionOverlayProps useMemo (fn#52332)
        sites.addAll(patchTextCaptionMemo(doc, stringIds, homeCtx, label).sites)

        // Site 3 & 4: HomeHeader (fn#54313) & onDownloadPress (fn#54318)
        val headerCtx = extractHomeHeaderContext(doc, stringIds)
        sites.addAll(patchHomeHeader(doc, stringIds, headerCtx, mutation, label).sites)
        sites.addAll(patchOnDownloadPress(doc, stringIds, headerCtx, mutation, label).sites)

        // Site 5: HomeMediaPreview (fn#53938) — unfolded non-interactive DRAFT badge
        sites.addAll(patchHomeMediaPreview(doc, stringIds, mutation, label).sites)

        // Site 6: CaptureOverlaysSection (fn#53104) — interactive cover-screen top-left DRAFT pill above OverlayFlatList
        sites.addAll(patchCaptureOverlaysSection(doc, stringIds, mutation, label).sites)

        return RelocationResult(sites)
    }

    // =========================================================================
    // HOME DYNAMIC CONTEXT EXTRACTION (READ-ONLY — ZERO BYTES TOUCHED IN Home)
    // =========================================================================

    private data class HomeDraftsContext(
        val captureStageEffectFn: FunctionMeta,
        val textCaptionMemoFn: FunctionMeta,
        val captureStageEnvSlot: Int,
        val mediaToUploadEnvSlot: Int,
        val setMediaToUploadEnvSlot: Int,
        val textCaptionEnvSlot: Int,
        val setTextCaptionEnvSlot: Int,
        val goToCaptureStageEnvSlot: Int,
        val handleRetakeEnvSlot: Int,
    )

    private fun extractHomeDraftsContext(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
    ): HomeDraftsContext {
        val homeFn = RNFBConfigGuardRewriter.findUniqueTarget(
            doc = doc,
            stringIds = stringIds,
            functionName = "Home",
            requiredStrings = listOf("HomeCaptureStage", "mediaToUpload", "setMediaToUpload", "goToCaptureStage"),
        )
        val homeCode = doc.copySlice(homeFn.codeOffset, homeFn.codeSize)
        val insnPcs = collectInsnPcs(homeCode)

        val homeCaptureStageId = stringIds.getValue("HomeCaptureStage")
        val precaptureId = stringIds.getValue("PRECAPTURE")
        val runOnUiId = stringIds.getValue("runOnUI")
        val mediaToUploadId = stringIds.getValue("mediaToUpload")
        val setMediaToUploadId = stringIds.getValue("setMediaToUpload")
        val textCaptionId = stringIds.getValue("textCaption")
        val setTextCaptionId = stringIds.getValue("setTextCaption")
        val goToCaptureStageId = stringIds.getValue("goToCaptureStage")
        val resetId = stringIds.getValue("reset")
        val durationId = stringIds.getValue("duration")
        val captionId = stringIds.getValue("caption")

        // 1. Find Home's component environment register (`CreateEnvironment rEnv`).
        var homeEnvReg = -1
        for (pc in insnPcs) {
            if (homeCode[pc] == OP_CREATE_ENVIRONMENT) {
                homeEnvReg = homeCode[pc + 1].toInt() and 0xff
                break
            }
        }
        require(homeEnvReg >= 0) { "Could not locate CreateEnvironment in Home fn#${homeFn.index}." }

        // 2. Scan Home linearly to resolve env slots for textCaption, setTextCaption, mediaToUpload,
        //    setMediaToUpload, goToCaptureStage, and handleRetake.
        val lastStoreSlotByReg = HashMap<Int, Int>(128)
        var pendingTextCaptionReg = -1
        var pendingSetTextCaptionReg = -1
        var textCaptionEnvSlot = -1
        var setTextCaptionEnvSlot = -1
        var mediaToUploadEnvSlot = -1
        var setMediaToUploadEnvSlot = -1
        var goToCaptureStageEnvSlot = -1
        var handleRetakeEnvSlot = -1
        var retakeClosureMatches = 0

        for (i in insnPcs.indices) {
            val pc = insnPcs[i]

            val g = HbcDecoder.decodeGetById(homeCode, pc)
            if (g != null) {
                if (g.stringId == textCaptionId && textCaptionEnvSlot < 0) {
                    pendingTextCaptionReg = g.dstReg
                } else if (g.stringId == setTextCaptionId && setTextCaptionEnvSlot < 0) {
                    pendingSetTextCaptionReg = g.dstReg
                }
            }

            val store = decodeStoreEnv(homeCode, pc)
            if (store != null && store.envReg == homeEnvReg) {
                lastStoreSlotByReg[store.valReg] = store.slot
                if (store.valReg == pendingTextCaptionReg && textCaptionEnvSlot < 0) {
                    textCaptionEnvSlot = store.slot
                } else if (store.valReg == pendingSetTextCaptionReg && setTextCaptionEnvSlot < 0) {
                    setTextCaptionEnvSlot = store.slot
                }
            }

            val put = HbcDecoder.decodePutNewOwnById(homeCode, pc)
            if (put != null) {
                when (put.stringId) {
                    mediaToUploadId -> if (mediaToUploadEnvSlot < 0) {
                        lastStoreSlotByReg[put.valReg]?.let { mediaToUploadEnvSlot = it }
                    }
                    setMediaToUploadId -> if (setMediaToUploadEnvSlot < 0) {
                        lastStoreSlotByReg[put.valReg]?.let { setMediaToUploadEnvSlot = it }
                    }
                    goToCaptureStageId -> if (goToCaptureStageEnvSlot < 0) {
                        lastStoreSlotByReg[put.valReg]?.let { goToCaptureStageEnvSlot = it }
                    }
                }
            }

            // Locate handleRetake useCallback closure (fn#52280): CreateClosure -> Call3 -> StoreToEnvironment.
            val cl = HbcDecoder.decodeCreateClosure(homeCode, pc, generatorsOnly = false)
            if (cl != null && cl.envReg == homeEnvReg) {
                val meta = doc.readFunctionMeta(cl.funcIdx)
                if (meta.paramCount == 1 &&
                    HbcDecoder.containsAllStringRefs(doc, meta, listOf(homeCaptureStageId, precaptureId, resetId, durationId))
                ) {
                    retakeClosureMatches++
                    var cbResReg = -1
                    for (j in i + 1 until minOf(insnPcs.size, i + 6)) {
                        val p = insnPcs[j]
                        if (cbResReg < 0 && homeCode[p] == OP_CALL3 && (homeCode[p + 4].toInt() and 0xff) == cl.dstReg) {
                            cbResReg = homeCode[p + 1].toInt() and 0xff
                        } else if (cbResReg >= 0) {
                            val st = decodeStoreEnv(homeCode, p)
                            if (st != null && st.envReg == homeEnvReg && st.valReg == cbResReg) {
                                handleRetakeEnvSlot = st.slot
                                break
                            }
                        }
                    }
                }
            }
        }

        require(textCaptionEnvSlot >= 0 && setTextCaptionEnvSlot >= 0) {
            "Could not resolve textCaption ($textCaptionEnvSlot) / setTextCaption ($setTextCaptionEnvSlot) env slots in Home fn#${homeFn.index}."
        }
        require(mediaToUploadEnvSlot >= 0 && setMediaToUploadEnvSlot >= 0) {
            "Could not resolve mediaToUpload ($mediaToUploadEnvSlot) / setMediaToUpload ($setMediaToUploadEnvSlot) env slots in Home fn#${homeFn.index}."
        }
        require(goToCaptureStageEnvSlot >= 0) {
            "Could not resolve goToCaptureStage env slot in Home fn#${homeFn.index}."
        }
        require(retakeClosureMatches == 1 && handleRetakeEnvSlot >= 0) {
            "Could not resolve unique handleRetake env slot in Home fn#${homeFn.index} (matches=$retakeClosureMatches, slot=$handleRetakeEnvSlot)."
        }

        // 3. Locate captureStage useEffect closure (fn#52263) — exact same finder as ViewfinderDrawerStageSync / AlwaysOnTorch.
        val directClosures = collectClosures(homeCode, generatorsOnly = false).distinct()
        val effectCandidates = directClosures.map { doc.readFunctionMeta(it) }.filter { m ->
            m.paramCount == 1 && HbcDecoder.containsAllStringRefs(doc, m, listOf(homeCaptureStageId, precaptureId, runOnUiId))
        }
        require(effectCandidates.size == 1) {
            "Expected 1 captureStage useEffect closure in Home fn#${homeFn.index}, found ${effectCandidates.size}."
        }
        val captureStageEffectFn = effectCandidates.single()
        val captureStageEnvSlot = extractCaptureStageEnvSlot(doc, captureStageEffectFn, precaptureId)

        // 4. Locate textCaptionOverlayProps useMemo closure (fn#52332):
        //    unique direct closure with paramCount==1 that loads BOTH textCaptionEnvSlot and setTextCaptionEnvSlot
        //    from env[0] and puts env[0][textCaptionEnvSlot] onto property 'caption'.
        val memoCandidates = directClosures.map { doc.readFunctionMeta(it) }.filter { m ->
            m.paramCount == 1 &&
                matchesTextCaptionMemoClosure(
                    code = doc.copySlice(m.codeOffset, m.codeSize),
                    textCaptionSlot = textCaptionEnvSlot,
                    setTextCaptionSlot = setTextCaptionEnvSlot,
                    captionId = captionId,
                )
        }
        require(memoCandidates.size == 1) {
            "Expected 1 textCaptionOverlayProps useMemo closure in Home fn#${homeFn.index}, found ${memoCandidates.size}."
        }

        return HomeDraftsContext(
            captureStageEffectFn = captureStageEffectFn,
            textCaptionMemoFn = memoCandidates.single(),
            captureStageEnvSlot = captureStageEnvSlot,
            mediaToUploadEnvSlot = mediaToUploadEnvSlot,
            setMediaToUploadEnvSlot = setMediaToUploadEnvSlot,
            textCaptionEnvSlot = textCaptionEnvSlot,
            setTextCaptionEnvSlot = setTextCaptionEnvSlot,
            goToCaptureStageEnvSlot = goToCaptureStageEnvSlot,
            handleRetakeEnvSlot = handleRetakeEnvSlot,
        )
    }

    private fun extractCaptureStageEnvSlot(
        doc: HbcDocument,
        effectFn: FunctionMeta,
        precaptureId: Int,
    ): Int {
        val code = doc.copySlice(effectFn.codeOffset, effectFn.codeSize)
        var env0Reg = -1
        val regToSlot = HashMap<Int, Int>()
        var precaptureReg = -1
        var captureStageEnvSlot = -1
        var pos = 0
        while (pos < code.size && captureStageEnvSlot < 0) {
            val op = code[pos]
            val len = HbcOpcodes.stepInstruction(code, pos, code.size)
            if (op == OP_GET_ENVIRONMENT) {
                val dst = code[pos + 1].toInt() and 0xff
                val lvl = code[pos + 2].toInt() and 0xff
                if (lvl == 0) env0Reg = dst
            } else {
                val load = HbcDecoder.decodeLoadFromEnvironment(code, pos)
                if (load != null && load.envReg == env0Reg) {
                    regToSlot[load.dstReg] = load.slot
                }
                val g = HbcDecoder.decodeGetById(code, pos)
                if (g != null && g.stringId == precaptureId) {
                    precaptureReg = g.dstReg
                }
                if ((op == OP_JSTRICT_NOT_EQUAL || op == OP_JSTRICT_NOT_EQUAL_LONG) && precaptureReg >= 0) {
                    val (lhs, rhs) = readBinaryJumpRegs(code, pos)
                    val stageReg = when {
                        lhs == precaptureReg -> rhs
                        rhs == precaptureReg -> lhs
                        else -> -1
                    }
                    if (stageReg >= 0) {
                        regToSlot[stageReg]?.let { captureStageEnvSlot = it }
                    }
                }
            }
            pos += len
        }
        require(captureStageEnvSlot >= 0) {
            "Could not resolve captureStage env slot in useEffect fn#${effectFn.index}."
        }
        return captureStageEnvSlot
    }

    private fun matchesTextCaptionMemoClosure(
        code: ByteArray,
        textCaptionSlot: Int,
        setTextCaptionSlot: Int,
        captionId: Int,
    ): Boolean {
        var env0Reg = -1
        var textCaptionReg = -1
        var sawSetTextCaptionLoad = false
        var sawCaptionPutFromSlot = false
        var pos = 0
        while (pos < code.size) {
            val op = code[pos]
            val len = HbcOpcodes.stepInstruction(code, pos, code.size)
            if (op == OP_GET_ENVIRONMENT) {
                if ((code[pos + 2].toInt() and 0xff) == 0) {
                    env0Reg = code[pos + 1].toInt() and 0xff
                }
            } else {
                val load = HbcDecoder.decodeLoadFromEnvironment(code, pos)
                if (load != null && load.envReg == env0Reg) {
                    if (load.slot == textCaptionSlot) textCaptionReg = load.dstReg
                    if (load.slot == setTextCaptionSlot) sawSetTextCaptionLoad = true
                }
                val put = HbcDecoder.decodePutNewOwnById(code, pos)
                if (put != null && put.stringId == captionId && put.valReg == textCaptionReg) {
                    sawCaptionPutFromSlot = true
                }
            }
            pos += len
        }
        return sawSetTextCaptionLoad && sawCaptionPutFromSlot
    }

    // =========================================================================
    // SITE 1: Home captureStage useEffect (fn#52263)
    // =========================================================================

    private fun patchCaptureStageEffect(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        ctx: HomeDraftsContext,
        mutation: HermesMutation.MomentDrafts,
        label: String,
    ): RelocationResult {
        val orig = doc.readFunctionMeta(ctx.captureStageEffectFn.index)
        require(!orig.overflowed && (orig.flags and FLAG_HAS_DEBUG_INFO) == 0) {
            "captureStage useEffect fn#${orig.index} uses unsupported header/debug flags."
        }
        val origCode = doc.copySlice(orig.codeOffset, orig.codeSize)
        require(!HbcDecoder.containsStackTopCallOp(origCode)) {
            "captureStage useEffect fn#${orig.index} unexpectedly contains stack-top call opcode."
        }

        val configKeyId = stringIds.getValue(mutation.configKey)
        val draftsId = stringIds.getValue("drafts")
        val draftStrId = stringIds.getValue("draft")
        val draftIdStrId = stringIds.getValue("draftId")
        val setMediaToUploadId = stringIds.getValue("setMediaToUpload")
        val setTextCaptionId = stringIds.getValue("setTextCaption")
        val goToCaptureStageId = stringIds.getValue("goToCaptureStage")
        val resetId = stringIds.getValue("reset")
        val mediaToUploadId = stringIds.getValue("mediaToUpload")
        val sentId = stringIds.getValue("SENT")
        val actionId = stringIds.getValue("action")
        val deleteId = stringIds.getValue("delete")
        val idStrId = stringIds.getValue("id")
        val jsonId = stringIds.getValue("JSON")
        val stringifyId = stringIds.getValue("stringify")

        // Uses r0..r6 (7 locals) + Call2 (8 outgoing slots) = 15 <= 127.
        val newFrameSize = maxOf(orig.frameSize, 7 + CALL2_OUTGOING_SLOTS)
        require(newFrameSize <= MAX_SMALL_FRAME_SIZE) {
            "captureStage useEffect fn#${orig.index} frameSize=$newFrameSize exceeds small header."
        }

        val baseCache = maxOf(orig.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(origCode)) + 1
        val asm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = origCode.size + 360)

        val lblHaveDrafts = asm.createLabel("draftsHaveObj")
        val lblEmitDelete = asm.createLabel("draftsEmitDelete")
        val lblOrig = asm.createLabel("draftsOrig")

        // 1. Ensure globalThis.drafts exists (preserving any existing .caption property).
        asm.getGlobalObject(0)
        asm.loadConstString(1, draftsId)
        asm.getByVal(2, 0, 1) // r2 = globalThis.drafts
        asm.jmpTrue(2, lblHaveDrafts)
        asm.newObject(2)
        asm.putByVal(0, 1, 2)
        asm.bind(lblHaveDrafts)

        // 2. Mirror Home's live closures & mediaToUpload onto globalThis.drafts.
        //    Does NOT reference PRECAPTURE so ViewfinderDrawerStageSync & AlwaysOnTorch compose commutatively.
        asm.getEnvironment(3, 0)
        asm.loadFromEnv(4, 3, ctx.setMediaToUploadEnvSlot)
        asm.loadConstString(1, setMediaToUploadId)
        asm.putByVal(2, 1, 4)

        asm.loadFromEnv(4, 3, ctx.setTextCaptionEnvSlot)
        asm.loadConstString(1, setTextCaptionId)
        asm.putByVal(2, 1, 4)

        asm.loadFromEnv(4, 3, ctx.goToCaptureStageEnvSlot)
        asm.loadConstString(1, goToCaptureStageId)
        asm.putByVal(2, 1, 4)

        asm.loadFromEnv(4, 3, ctx.handleRetakeEnvSlot)
        asm.loadConstString(1, resetId)
        asm.putByVal(2, 1, 4)

        asm.loadFromEnv(4, 3, ctx.mediaToUploadEnvSlot) // r4 = mediaToUpload
        asm.loadConstString(1, mediaToUploadId)
        asm.putByVal(2, 1, 4)

        // 3. Auto-clear draft on SENT: if (mediaToUpload && captureStage === "SENT" && mediaToUpload.draftId && configKey)
        asm.jmpFalse(4, lblOrig)
        asm.loadFromEnv(5, 3, ctx.captureStageEnvSlot)
        asm.loadConstString(6, sentId)
        asm.jStrictNotEqual(5, 6, lblOrig)

        asm.getProp(dst = 5, obj = 4, keyScratchReg = 6, stringId = draftIdStrId) // r5 = savedDraftId
        asm.jmpFalse(5, lblOrig)

        // Check RNFBConfigModule[configKey] (uses r0..r2; preserves r4=mediaToUpload, r5=savedDraftId).
        RNFBConfigGuardRewriter.emitCachedConfigCheck(
            asm = asm,
            doc = doc,
            stringIds = stringIds,
            r0 = 0,
            r1 = 1,
            r2 = 2,
            configKeyId = configKeyId,
            onTrue = lblEmitDelete,
            onFalse = lblOrig,
        )

        asm.bind(lblEmitDelete)
        // Dedup: mediaToUpload.draftId = null
        asm.loadConstString(0, draftIdStrId)
        asm.loadConstOp(OP_LOAD_CONST_NULL, 1)
        asm.putByVal(4, 0, 1)

        // payload = { action: "delete", id: savedDraftId }
        asm.newObject(4)
        asm.loadConstString(0, deleteId)
        asm.putNewOwnById(4, 0, actionId)
        asm.putNewOwnById(4, 5, idStrId)

        // r5 = JSON.stringify(payload)
        asm.getGlobalObject(0)
        asm.getProp(dst = 1, obj = 0, keyScratchReg = 2, stringId = jsonId)
        asm.jmpFalse(1, lblOrig)
        asm.getProp(dst = 2, obj = 1, keyScratchReg = 3, stringId = stringifyId)
        asm.jmpFalse(2, lblOrig)
        asm.call2(5, 2, 1, 4)
        asm.jmpFalse(5, lblOrig)

        // Emit VolumeKeyModule.addListener("locket:draft:" + jsonStr)
        asm.loadConstString(4, draftStrId)
        Wave5Stage1Rewriter.emitVolumeBridgeTaggedPayload(
            asm = asm,
            stringIds = stringIds,
            rTagStr = 4,
            rPayloadStr = 5,
            rMod = 0,
            rTmp0 = 1,
            rTmp1 = 2,
            rTmp2 = 3,
        )

        asm.bind(lblOrig)
        for (r in 0 until minOf(4, orig.frameSize)) {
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
            siteLabel = "$label:captureStageEffect",
            exceptionHandlerDelta = prefixLen,
        )
    }

    // =========================================================================
    // SITE 2: Home textCaptionOverlayProps useMemo (fn#52332)
    // =========================================================================

    private fun patchTextCaptionMemo(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        ctx: HomeDraftsContext,
        label: String,
    ): RelocationResult {
        val orig = doc.readFunctionMeta(ctx.textCaptionMemoFn.index)
        require(!orig.overflowed && (orig.flags and FLAG_HAS_DEBUG_INFO) == 0) {
            "textCaptionOverlayProps useMemo fn#${orig.index} uses unsupported header/debug flags."
        }
        val origCode = doc.copySlice(orig.codeOffset, orig.codeSize)

        val draftsId = stringIds.getValue("drafts")
        val captionId = stringIds.getValue("caption")

        // Uses r0..r2 (zero calls), preserving orig.frameSize == 3.
        val newFrameSize = maxOf(orig.frameSize, 3)
        require(newFrameSize <= MAX_SMALL_FRAME_SIZE) {
            "textCaptionOverlayProps useMemo fn#${orig.index} frameSize=$newFrameSize exceeds small header."
        }

        val baseCache = maxOf(orig.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(origCode)) + 1
        val asm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = origCode.size + 64)
        val lblHaveDrafts = asm.createLabel("capMemoHaveDrafts")

        asm.getGlobalObject(0)
        asm.loadConstString(1, draftsId)
        asm.getByVal(2, 0, 1)
        asm.jmpTrue(2, lblHaveDrafts)
        asm.newObject(2)
        asm.putByVal(0, 1, 2)

        asm.bind(lblHaveDrafts)
        asm.getEnvironment(0, 0)
        asm.loadFromEnv(1, 0, ctx.textCaptionEnvSlot)
        asm.loadConstString(0, captionId)
        asm.putByVal(2, 0, 1)

        for (r in 0 until minOf(3, orig.frameSize)) {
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
            siteLabel = "$label:textCaptionMemo",
            exceptionHandlerDelta = prefixLen,
        )
    }

    // =========================================================================
    // SITE 3 & 4: HomeHeader (fn#54313) & onDownloadPress (fn#54318)
    // =========================================================================

    private data class HomeHeaderContext(
        val headerFn: FunctionMeta,
        val onDownloadPressFn: FunctionMeta,
        val mediaToUploadEnvSlot: Int,
        val rnModSlot: Int,
        val jsxModSlot: Int,
        val disabledReg: Int,
        val onPressReg: Int,
        val childrenReg: Int,
        val cacheHitPc: Int,
        val rebuildPc: Int,
        val insertChildrenPc: Int,
    )

    private fun extractHomeHeaderContext(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
    ): HomeHeaderContext {
        val headerFn = RNFBConfigGuardRewriter.findUniqueTarget(
            doc = doc,
            stringIds = stringIds,
            functionName = "HomeHeader",
            requiredStrings = listOf("enableDownload", "DownloadButton", "friendSelectionTitle"),
        )
        require(!headerFn.overflowed && (headerFn.flags and FLAG_HAS_DEBUG_INFO) == 0) {
            "HomeHeader fn#${headerFn.index} uses unsupported header/debug flags."
        }
        val code = doc.copySlice(headerFn.codeOffset, headerFn.codeSize)
        val insnPcs = collectInsnPcs(code)

        val mediaToUploadId = stringIds.getValue("mediaToUpload")
        val downloadBtnId = stringIds.getValue("DownloadButton")
        val viewId = stringIds.getValue("View")
        val jsxsId = stringIds.getValue("jsxs")
        val disabledId = stringIds.getValue("disabled")
        val onPressId = stringIds.getValue("onPress")
        val childrenId = stringIds.getValue("children")

        // 1. Resolve HomeHeader's component env, module env, and mediaToUpload env slot.
        var compEnvReg = -1
        var modEnvReg = -1
        var mediaReg = -1
        var mediaToUploadEnvSlot = -1
        var rnModSlot = -1
        var jsxModSlot = -1
        var rebuildPc = -1
        var sawDownloadBtn = false
        var disabledReg = -1
        var onPressReg = -1
        var childrenReg = -1
        var insertChildrenPc = -1

        for (i in insnPcs.indices) {
            val pc = insnPcs[i]
            val op = code[pc]
            if (op == OP_CREATE_ENVIRONMENT && compEnvReg < 0) {
                compEnvReg = code[pc + 1].toInt() and 0xff
            } else if (op == OP_GET_ENVIRONMENT && modEnvReg < 0 && (code[pc + 2].toInt() and 0xff) == 0) {
                modEnvReg = code[pc + 1].toInt() and 0xff
            }

            val g = HbcDecoder.decodeGetById(code, pc)
            if (g != null) {
                if (g.stringId == mediaToUploadId && mediaReg < 0) {
                    mediaReg = g.dstReg
                } else if (g.stringId == downloadBtnId) {
                    sawDownloadBtn = true
                }
            }

            val st = decodeStoreEnv(code, pc)
            if (st != null && st.envReg == compEnvReg && st.valReg == mediaReg && mediaToUploadEnvSlot < 0) {
                mediaToUploadEnvSlot = st.slot
            }

            // LoadFromEnvironment rX, modEnvReg, slot -> GetById ..., rX, 'jsxs' / 'View'
            val load = HbcDecoder.decodeLoadFromEnvironment(code, pc)
            if (load != null && load.envReg == modEnvReg && i + 1 < insnPcs.size) {
                val nextGet = HbcDecoder.decodeGetById(code, insnPcs[i + 1])
                if (nextGet != null && nextGet.objReg == load.dstReg) {
                    if (nextGet.stringId == jsxsId && jsxModSlot < 0) {
                        jsxModSlot = load.slot
                        rebuildPc = pc
                    } else if (nextGet.stringId == viewId && rnModSlot < 0) {
                        rnModSlot = load.slot
                    }
                }
            }

            if (sawDownloadBtn) {
                val put = HbcDecoder.decodePutNewOwnById(code, pc)
                if (put != null) {
                    when (put.stringId) {
                        disabledId -> if (disabledReg < 0) disabledReg = put.valReg
                        onPressId -> if (onPressReg < 0) onPressReg = put.valReg
                        childrenId -> if (insertChildrenPc < 0) {
                            childrenReg = put.valReg
                            insertChildrenPc = pc
                        }
                    }
                }
            }
        }

        require(mediaToUploadEnvSlot >= 0) {
            "Could not resolve mediaToUpload env slot in HomeHeader fn#${headerFn.index}."
        }
        require(rnModSlot >= 0 && jsxModSlot >= 0 && rebuildPc > 0) {
            "Could not resolve react-native ($rnModSlot) / jsx-runtime ($jsxModSlot) slots or rebuildPc ($rebuildPc) in HomeHeader fn#${headerFn.index}."
        }
        require(disabledReg >= 0 && onPressReg >= 0 && childrenReg >= 0 && insertChildrenPc > rebuildPc) {
            "Could not resolve DownloadButton/children registers in HomeHeader fn#${headerFn.index} " +
                "(disabled=r$disabledReg, onPress=r$onPressReg, children=r$childrenReg, insert=$insertChildrenPc)."
        }

        // 2. Find cacheHitPc: the instruction immediately following the last JStrictNotEqual jumping to rebuildPc.
        var cacheHitPc = -1
        for (i in insnPcs.indices) {
            val pc = insnPcs[i]
            if (pc >= rebuildPc) break
            val jmp = HbcDecoder.decodeJump(code, pc) ?: continue
            if ((code[pc] == OP_JSTRICT_NOT_EQUAL || code[pc] == OP_JSTRICT_NOT_EQUAL_LONG) &&
                jmp.targetRelPc == rebuildPc
            ) {
                cacheHitPc = pc + jmp.len
            }
        }
        require(cacheHitPc in 1 until rebuildPc) {
            "Could not resolve outer View cacheHitPc before rebuildPc=+$rebuildPc in HomeHeader fn#${headerFn.index}."
        }

        // 3. Locate onDownloadPress closure: HomeHeader creates 1 factory closure (fn#54314),
        //    which creates 1 non-generator wrapper closure (fn#54318).
        val factoryTargets = collectClosures(code, generatorsOnly = false).distinct()
        require(factoryTargets.size == 1) {
            "Expected 1 onDownloadPress factory closure in HomeHeader fn#${headerFn.index}, found ${factoryTargets.size}."
        }
        val factoryFn = doc.readFunctionMeta(factoryTargets.single())
        val factoryCode = doc.copySlice(factoryFn.codeOffset, factoryFn.codeSize)
        val wrapperTargets = collectClosures(factoryCode, generatorsOnly = false).distinct()
        require(wrapperTargets.size == 1) {
            "Expected 1 onDownloadPress wrapper closure in factory fn#${factoryFn.index}, found ${wrapperTargets.size}."
        }
        val onDownloadPressFn = doc.readFunctionMeta(wrapperTargets.single())

        return HomeHeaderContext(
            headerFn = headerFn,
            onDownloadPressFn = onDownloadPressFn,
            mediaToUploadEnvSlot = mediaToUploadEnvSlot,
            rnModSlot = rnModSlot,
            jsxModSlot = jsxModSlot,
            disabledReg = disabledReg,
            onPressReg = onPressReg,
            childrenReg = childrenReg,
            cacheHitPc = cacheHitPc,
            rebuildPc = rebuildPc,
            insertChildrenPc = insertChildrenPc,
        )
    }

    private fun patchHomeHeader(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        ctx: HomeHeaderContext,
        mutation: HermesMutation.MomentDrafts,
        label: String,
    ): RelocationResult {
        val orig = doc.readFunctionMeta(ctx.headerFn.index)
        val origCode = doc.copySlice(orig.codeOffset, orig.codeSize)
        require(!HbcDecoder.containsStackTopCallOp(origCode)) {
            "HomeHeader fn#${orig.index} unexpectedly contains stack-top call opcode."
        }

        val configKeyId = stringIds.getValue(mutation.configKey)
        val draftsId = stringIds.getValue("drafts")
        val saveId = stringIds.getValue("save")
        val draftLabelId = stringIds.getValue("DRAFT")
        val bindId = stringIds.getValue("bind")
        val jsxId = stringIds.getValue("jsx")
        val touchableOpacityId = stringIds.getValue("TouchableOpacity")
        val textCompId = stringIds.getValue("Text")
        val styleId = stringIds.getValue("style")
        val childrenId = stringIds.getValue("children")
        val disabledId = stringIds.getValue("disabled")
        val onPressId = stringIds.getValue("onPress")
        val positionId = stringIds.getValue("position")
        val absoluteId = stringIds.getValue("absolute")
        val leftId = stringIds.getValue("left")
        val backgroundColorId = stringIds.getValue("backgroundColor")
        val bgRgbaId = stringIds.getValue("rgba(0, 0, 0, 0.5)")
        val borderWidthId = stringIds.getValue("borderWidth")
        val borderColorId = stringIds.getValue("borderColor")
        val goldHexId = stringIds.getValue("#FFB800")
        val borderRadiusId = stringIds.getValue("borderRadius")
        val paddingHorizontalId = stringIds.getValue("paddingHorizontal")
        val paddingVerticalId = stringIds.getValue("paddingVertical")
        val colorId = stringIds.getValue("color")
        val fontSizeId = stringIds.getValue("fontSize")
        val fontWeightId = stringIds.getValue("fontWeight")
        val boldId = stringIds.getValue("bold")

        // Allocate 8 fresh scratch registers above maxReferencedReg (leaves all stock registers r0..r14 intact!).
        val baseReg = maxReferencedReg(origCode, orig.frameSize) + 1
        val (s0, s1, s2, s3) = listOf(baseReg, baseReg + 1, baseReg + 2, baseReg + 3)
        val (s4, s5, s6, s7) = listOf(baseReg + 4, baseReg + 5, baseReg + 6, baseReg + 7)
        val newFrameSize = maxOf(orig.frameSize, baseReg + 8 + CALL3_OUTGOING_SLOTS)
        require(newFrameSize <= MAX_SMALL_FRAME_SIZE) {
            "HomeHeader fn#${orig.index} frameSize=$newFrameSize exceeds small header."
        }

        val bypassStub = byteArrayOf(OP_JMP_LONG, 0, 0, 0, 0)
        val childrenStub = byteArrayOf(OP_JMP_LONG, 0, 0, 0, 0)
        val outcome = insertMultipleAndAdjustJumps(
            origCode = origCode,
            insertions = listOf(
                InsertionSite(ctx.cacheHitPc, bypassStub, redirectTargetsAtInsertOff = false),
                InsertionSite(ctx.insertChildrenPc, childrenStub, redirectTargetsAtInsertOff = false),
            ),
            label = "$label:HomeHeader",
        )
        val body = outcome.code
        val bypassStubPc = outcome.insertedAtPc.getValue(ctx.cacheHitPc)
        val childrenStubPc = outcome.insertedAtPc.getValue(ctx.insertChildrenPc)
        val resumeCacheHitPc = outcome.origToNewPc.getValue(ctx.cacheHitPc)
        val rebuildNewPc = outcome.origToNewPc.getValue(ctx.rebuildPc)
        val resumeChildrenPc = outcome.origToNewPc.getValue(ctx.insertChildrenPc)

        val baseCache = maxOf(orig.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(body)) + 1
        val asm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = body.size + 460)
        asm.emitRaw(body)

        // Trampoline A: bypass outer <View> memo cache hit whenever RNFBConfigModule[configKey] is truthy.
        val trampBypassPc = asm.pc
        val lblBypassHit = asm.createLabel("hdrBypassHit")
        val lblStockHit = asm.createLabel("hdrStockHit")
        RNFBConfigGuardRewriter.emitCachedConfigCheck(
            asm = asm,
            doc = doc,
            stringIds = stringIds,
            r0 = s0,
            r1 = s1,
            r2 = s2,
            configKeyId = configKeyId,
            onTrue = lblBypassHit,
            onFalse = lblStockHit,
        )
        asm.bind(lblBypassHit)
        run {
            val jmpPc = asm.pc
            asm.emitByte(OP_JMP_LONG)
            asm.emitI32Le(rebuildNewPc - jmpPc)
        }
        asm.bind(lblStockHit)
        run {
            val jmpPc = asm.pc
            asm.emitByte(OP_JMP_LONG)
            asm.emitI32Le(resumeCacheHitPc - jmpPc)
        }

        // Trampoline B: append left gold DRAFT button onto childrenReg[2] when RNFBConfigModule[configKey] is truthy.
        val trampChildrenPc = asm.pc
        val lblBuildDraftBtn = asm.createLabel("hdrBuildDraftBtn")
        val lblHaveDraftsObj = asm.createLabel("hdrHaveDraftsObj")
        val lblResumeChildren = asm.createLabel("hdrResumeChildren")

        RNFBConfigGuardRewriter.emitCachedConfigCheck(
            asm = asm,
            doc = doc,
            stringIds = stringIds,
            r0 = s0,
            r1 = s1,
            r2 = s2,
            configKeyId = configKeyId,
            onTrue = lblBuildDraftBtn,
            onFalse = lblResumeChildren,
        )

        asm.bind(lblBuildDraftBtn)
        // Ensure globalThis.drafts exists so `this` in onDownloadPress.bind(globalThis.drafts) is always a real object.
        asm.getGlobalObject(s1)
        asm.loadConstString(s2, draftsId)
        asm.getByVal(s0, s1, s2)
        asm.jmpTrue(s0, lblHaveDraftsObj)
        asm.newObject(s0)
        asm.putByVal(s1, s2, s0)

        asm.bind(lblHaveDraftsObj)
        // s1 = onDownloadPress.bind(globalThis.drafts)
        asm.getProp(dst = s2, obj = ctx.onPressReg, keyScratchReg = s3, stringId = bindId)
        asm.jmpFalse(s2, lblResumeChildren)
        asm.call2(s1, s2, ctx.onPressReg, s0)

        // Publish save callback & disabled flag onto globalThis.drafts so CaptureOverlaysSection can
        // render an interactive cover-screen DRAFT pill even when CoverScreenLayout hides HomeHeader.
        asm.loadConstString(s2, saveId)
        asm.putByVal(s0, s2, s1)
        asm.loadConstString(s2, disabledId)
        asm.putByVal(s0, s2, ctx.disabledReg)

        // Load module env via GetEnvironment(0) (stock r14 was overwritten with styles before insertChildrenPc!).
        asm.getEnvironment(s0, 0)
        asm.loadFromEnv(s2, s0, ctx.jsxModSlot)
        asm.getProp(dst = s2, obj = s2, keyScratchReg = s3, stringId = jsxId) // s2 = jsx
        asm.loadFromEnv(s3, s0, ctx.rnModSlot) // s3 = react-native

        // Mirror RN TouchableOpacity & Text onto globalThis.drafts once (if missing) for CaptureOverlaysSection.
        val lblMirrorsReady = asm.createLabel("hhMirrorsReady")
        asm.getGlobalObject(s4)
        asm.getProp(dst = s4, obj = s4, keyScratchReg = s5, stringId = draftsId)
        asm.getProp(dst = s5, obj = s4, keyScratchReg = s6, stringId = touchableOpacityId)
        asm.jmpTrue(s5, lblMirrorsReady)
        asm.getProp(dst = s5, obj = s3, keyScratchReg = s6, stringId = touchableOpacityId)
        asm.loadConstString(s6, touchableOpacityId)
        asm.putByVal(s4, s6, s5)
        asm.getProp(dst = s5, obj = s3, keyScratchReg = s6, stringId = textCompId)
        asm.loadConstString(s6, textCompId)
        asm.putByVal(s4, s6, s5)
        asm.bind(lblMirrorsReady)

        // Build <Text style={{ color: '#FFB800', fontSize: 12, fontWeight: 'bold' }}>DRAFT</Text> into s4.
        asm.getProp(dst = s5, obj = s3, keyScratchReg = s6, stringId = textCompId)
        asm.newObject(s6)
        asm.loadConstString(s7, goldHexId)
        asm.putNewOwnById(s6, s7, colorId)
        asm.loadConstInt(s7, 12)
        asm.putNewOwnById(s6, s7, fontSizeId)
        asm.loadConstString(s7, boldId)
        asm.putNewOwnById(s6, s7, fontWeightId)

        asm.newObject(s7)
        asm.putNewOwnById(s7, s6, styleId)
        asm.loadConstString(s6, draftLabelId)
        asm.putNewOwnById(s7, s6, childrenId)
        asm.loadConstOp(OP_LOAD_CONST_UNDEFINED, s0)
        asm.call3(s4, s2, s0, s5, s7)

        // Build <TouchableOpacity disabled={!enableDownload} onPress={onDraftPress} style={{...}}>{textEl}</TouchableOpacity> into s5.
        asm.getProp(dst = s5, obj = s3, keyScratchReg = s6, stringId = touchableOpacityId)
        asm.newObject(s6)
        asm.loadConstString(s7, absoluteId)
        asm.putNewOwnById(s6, s7, positionId)
        asm.loadConstInt(s7, 0)
        asm.putNewOwnById(s6, s7, leftId)
        asm.loadConstString(s7, bgRgbaId)
        asm.putNewOwnById(s6, s7, backgroundColorId)
        asm.loadConstInt(s7, 1)
        asm.putNewOwnById(s6, s7, borderWidthId)
        asm.loadConstString(s7, goldHexId)
        asm.putNewOwnById(s6, s7, borderColorId)
        asm.loadConstInt(s7, 16)
        asm.putNewOwnById(s6, s7, borderRadiusId)
        asm.loadConstInt(s7, 12)
        asm.putNewOwnById(s6, s7, paddingHorizontalId)
        asm.loadConstInt(s7, 6)
        asm.putNewOwnById(s6, s7, paddingVerticalId)

        asm.newObject(s7)
        asm.putNewOwnById(s7, ctx.disabledReg, disabledId)
        asm.putNewOwnById(s7, s1, onPressId)
        asm.putNewOwnById(s7, s6, styleId)
        asm.putNewOwnById(s7, s4, childrenId)
        asm.loadConstOp(OP_LOAD_CONST_UNDEFINED, s0)
        asm.call3(s5, s2, s0, s5, s7)

        // Append child [2] to styles.container children array.
        asm.putOwnByIndex(ctx.childrenReg, s5, 2)

        asm.bind(lblResumeChildren)
        run {
            val jmpPc = asm.pc
            asm.emitByte(OP_JMP_LONG)
            asm.emitI32Le(resumeChildrenPc - jmpPc)
        }

        val finalCode = asm.finish()
        HbcOpcodes.writeU32Le(finalCode, bypassStubPc + 1, (trampBypassPc - bypassStubPc).toLong() and 0xffffffffL)
        HbcOpcodes.writeU32Le(finalCode, childrenStubPc + 1, (trampChildrenPc - childrenStubPc).toLong() and 0xffffffffL)

        return HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = orig,
            newCode = finalCode,
            newFrameSize = newFrameSize,
            newHighestReadCacheIndex = maxOf(orig.highestReadCacheIndex, asm.highestReadCacheIndex),
            siteLabel = "$label:HomeHeader",
            exceptionHandlerMap = outcome.origToNewPc,
            exceptionHandlerEndMap = outcome.origEndToNewPc,
        )
    }

    private fun patchOnDownloadPress(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        ctx: HomeHeaderContext,
        mutation: HermesMutation.MomentDrafts,
        label: String,
    ): RelocationResult {
        val orig = doc.readFunctionMeta(ctx.onDownloadPressFn.index)
        require(!orig.overflowed && (orig.flags and FLAG_HAS_DEBUG_INFO) == 0) {
            "HomeHeader onDownloadPress fn#${orig.index} uses unsupported header/debug flags."
        }
        val origCode = doc.copySlice(orig.codeOffset, orig.codeSize)
        require(!HbcDecoder.containsStackTopCallOp(origCode)) {
            "HomeHeader onDownloadPress fn#${orig.index} unexpectedly contains stack-top call opcode."
        }

        val draftsId = stringIds.getValue("drafts")
        val draftStrId = stringIds.getValue("draft")
        val draftLabelId = stringIds.getValue("DRAFT")
        val draftIdStrId = stringIds.getValue("draftId")
        val actionId = stringIds.getValue("action")
        val saveId = stringIds.getValue("save")
        val typeId = stringIds.getValue("type")
        val uriId = stringIds.getValue("uri")
        val croppedUriId = stringIds.getValue("croppedUri")
        val widthId = stringIds.getValue("width")
        val heightId = stringIds.getValue("height")
        val durationId = stringIds.getValue("duration")
        val fileSizeId = stringIds.getValue("fileSize")
        val isMirroredId = stringIds.getValue("isMirrored")
        val captionId = stringIds.getValue("caption")
        val emptyStrId = stringIds.getValue("")
        val jsonId = stringIds.getValue("JSON")
        val stringifyId = stringIds.getValue("stringify")
        val resetId = stringIds.getValue("reset")
        val returnToCamKeyId = stringIds.getValue(mutation.returnToCameraValueKey)

        // Uses r0..r7 (8 locals) + Call2 (8 outgoing slots) = 16 <= 127 (stock Call3 only reads r0..r3 < 16-9=7).
        val newFrameSize = maxOf(orig.frameSize, 8 + CALL2_OUTGOING_SLOTS)
        require(newFrameSize <= MAX_SMALL_FRAME_SIZE) {
            "HomeHeader onDownloadPress fn#${orig.index} frameSize=$newFrameSize exceeds small header."
        }

        val baseCache = maxOf(orig.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(origCode)) + 1
        val asm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = origCode.size + 460)

        val lblHaveCap = asm.createLabel("dlHaveCap")
        val lblAfterEmit = asm.createLabel("dlAfterEmit")
        val lblReturnToCam = asm.createLabel("dlReturnToCam")
        val lblStampDraft = asm.createLabel("dlStampDraft")
        val lblRetUndef = asm.createLabel("dlRetUndef")
        val lblOrig = asm.createLabel("dlOrig")

        // 1. Check `this != null && this === globalThis.drafts`; else fall through to stock download handler.
        asm.loadParam(0, 0) // r0 = this
        asm.jmpFalse(0, lblOrig)
        asm.getGlobalObject(1)
        asm.loadConstString(2, draftsId)
        asm.getByVal(2, 1, 2) // r2 = globalThis.drafts
        asm.jStrictNotEqual(0, 2, lblOrig)

        // 2. Read media = env[1][mediaToUploadEnvSlot]; if (!media) return undefined.
        asm.getEnvironment(3, 1) // HomeHeader component env
        asm.loadFromEnv(3, 3, ctx.mediaToUploadEnvSlot) // r3 = mediaToUpload
        asm.jmpFalse(3, lblRetUndef)

        // 3. Build payload object in r4.
        asm.newObject(4)
        asm.loadConstString(5, saveId)
        asm.putNewOwnById(4, 5, actionId)

        val mediaProps = listOf(
            typeId, uriId, croppedUriId, widthId, heightId,
            durationId, fileSizeId, isMirroredId, draftIdStrId,
        )
        for (propId in mediaProps) {
            asm.getProp(dst = 5, obj = 3, keyScratchReg = 6, stringId = propId)
            asm.putNewOwnById(4, 5, propId)
        }

        // caption: this.caption || ""
        asm.getProp(dst = 5, obj = 0, keyScratchReg = 6, stringId = captionId)
        asm.jmpTrue(5, lblHaveCap)
        asm.loadConstString(5, emptyStrId)
        asm.bind(lblHaveCap)
        asm.putNewOwnById(4, 5, captionId)

        // 4. r5 = JSON.stringify(payload)
        asm.getProp(dst = 5, obj = 1, keyScratchReg = 6, stringId = jsonId)
        asm.jmpFalse(5, lblAfterEmit)
        asm.getProp(dst = 6, obj = 5, keyScratchReg = 2, stringId = stringifyId)
        asm.jmpFalse(6, lblAfterEmit)
        asm.call2(5, 6, 5, 4)
        asm.jmpFalse(5, lblAfterEmit)

        // 5. Emit VolumeKeyModule.addListener("locket:draft:" + jsonStr) — preserves r0 (this) & r3 (media).
        asm.loadConstString(4, draftStrId)
        Wave5Stage1Rewriter.emitVolumeBridgeTaggedPayload(
            asm = asm,
            stringIds = stringIds,
            rTagStr = 4,
            rPayloadStr = 5,
            rMod = 1,
            rTmp0 = 2,
            rTmp1 = 6,
            rTmp2 = 7,
        )

        asm.bind(lblAfterEmit)
        // 6. Check RNFBConfigModule[returnToCameraValueKey] ("finishDraft") — uses r1, r2, r4 (preserves r0, r3).
        RNFBConfigGuardRewriter.emitCachedConfigCheck(
            asm = asm,
            doc = doc,
            stringIds = stringIds,
            r0 = 1,
            r1 = 2,
            r2 = 4,
            configKeyId = returnToCamKeyId,
            onTrue = lblReturnToCam,
            onFalse = lblStampDraft,
        )

        asm.bind(lblReturnToCam)
        asm.getProp(dst = 1, obj = 0, keyScratchReg = 2, stringId = resetId)
        asm.jmpFalse(1, lblStampDraft)
        asm.loadConstOp(OP_LOAD_CONST_UNDEFINED, 2)
        asm.call1(1, 1, 2)
        asm.jmp(lblRetUndef)

        asm.bind(lblStampDraft)
        // media.draftId = media.draftId || "DRAFT"
        asm.getProp(dst = 1, obj = 3, keyScratchReg = 2, stringId = draftIdStrId)
        asm.jmpTrue(1, lblRetUndef)
        asm.loadConstString(1, draftLabelId)
        asm.loadConstString(2, draftIdStrId)
        asm.putByVal(3, 2, 1)

        asm.bind(lblRetUndef)
        asm.loadConstOp(OP_LOAD_CONST_UNDEFINED, 0)
        asm.ret(0)

        asm.bind(lblOrig)
        for (r in 0 until minOf(4, orig.frameSize)) {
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
            siteLabel = "$label:onDownloadPress",
            exceptionHandlerDelta = prefixLen,
        )
    }

    // =========================================================================
    // SITE 5: HomeMediaPreview (fn#53938) — Top-Left Gold DRAFT Badge
    // =========================================================================

    private fun patchHomeMediaPreview(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.MomentDrafts,
        label: String,
    ): RelocationResult {
        val orig = RNFBConfigGuardRewriter.findUniqueTarget(
            doc = doc,
            stringIds = stringIds,
            functionName = "",
            requiredStrings = listOf("capturedImage", "capturedVideo", "cameraRollImage", "collapsable"),
        )
        require(!orig.overflowed && (orig.flags and FLAG_HAS_DEBUG_INFO) == 0) {
            "HomeMediaPreview fn#${orig.index} uses unsupported header/debug flags."
        }
        val origCode = doc.copySlice(orig.codeOffset, orig.codeSize)
        require(!HbcDecoder.containsStackTopCallOp(origCode)) {
            "HomeMediaPreview fn#${orig.index} unexpectedly contains stack-top call opcode."
        }
        val insnPcs = collectInsnPcs(origCode)

        val configKeyId = stringIds.getValue(mutation.configKey)
        val layoutStateId = stringIds.getValue("layoutState")
        val activeId = stringIds.getValue("active")
        val mediaToUploadId = stringIds.getValue("mediaToUpload")
        val draftIdStrId = stringIds.getValue("draftId")
        val draftLabelId = stringIds.getValue("DRAFT")
        val collapsableId = stringIds.getValue("collapsable")
        val refId = stringIds.getValue("ref")
        val childrenId = stringIds.getValue("children")
        val jsxId = stringIds.getValue("jsx")
        val jsxsId = stringIds.getValue("jsxs")
        val viewId = stringIds.getValue("View")
        val textCompId = stringIds.getValue("Text")
        val pointerEventsId = stringIds.getValue("pointerEvents")
        val noneId = stringIds.getValue("none")
        val styleId = stringIds.getValue("style")
        val positionId = stringIds.getValue("position")
        val absoluteId = stringIds.getValue("absolute")
        val topId = stringIds.getValue("top")
        val leftId = stringIds.getValue("left")
        val backgroundColorId = stringIds.getValue("backgroundColor")
        val bgRgbaId = stringIds.getValue("rgba(0, 0, 0, 0.5)")
        val borderWidthId = stringIds.getValue("borderWidth")
        val borderColorId = stringIds.getValue("borderColor")
        val goldHexId = stringIds.getValue("#FFB800")
        val borderRadiusId = stringIds.getValue("borderRadius")
        val paddingHorizontalId = stringIds.getValue("paddingHorizontal")
        val paddingVerticalId = stringIds.getValue("paddingVertical")
        val colorId = stringIds.getValue("color")
        val fontSizeId = stringIds.getValue("fontSize")
        val fontWeightId = stringIds.getValue("fontWeight")
        val boldId = stringIds.getValue("bold")

        // 1. Dynamically discover mediaReg, collapsable site, outer View regs, and module env slots.
        var mediaReg = -1
        var collapsableIdx = -1
        for (i in insnPcs.indices) {
            val pc = insnPcs[i]
            val g = HbcDecoder.decodeGetById(origCode, pc)
            if (g != null && g.stringId == mediaToUploadId && mediaReg < 0) {
                mediaReg = g.dstReg
            }
            val put = HbcDecoder.decodePutNewOwnById(origCode, pc)
            if (put != null && put.stringId == collapsableId) {
                require(collapsableIdx < 0) { "Ambiguous PutNewOwnById('collapsable') in HomeMediaPreview fn#${orig.index}." }
                collapsableIdx = i
            }
        }
        require(mediaReg >= 0 && collapsableIdx > 4) {
            "Could not locate mediaToUpload (r$mediaReg) / collapsable ($collapsableIdx) in HomeMediaPreview fn#${orig.index}."
        }

        // Walk backwards from collapsableIdx to find: refReg, rnModSlot ('View'), jsxModSlot ('jsx'), rebuildPc.
        var refReg = -1
        var rnModSlot = -1
        var jsxModSlot = -1
        var rebuildPc = -1
        for (j in collapsableIdx - 1 downTo maxOf(0, collapsableIdx - 12)) {
            val p = insnPcs[j]
            val put = HbcDecoder.decodePutNewOwnById(origCode, p)
            if (put != null && put.stringId == refId && refReg < 0) {
                refReg = put.valReg
            }
            val load = HbcDecoder.decodeLoadFromEnvironment(origCode, p)
            if (load != null && j + 1 < insnPcs.size) {
                val nextGet = HbcDecoder.decodeGetById(origCode, insnPcs[j + 1])
                if (nextGet != null && nextGet.objReg == load.dstReg) {
                    if (nextGet.stringId == viewId && rnModSlot < 0) {
                        rnModSlot = load.slot
                    } else if (nextGet.stringId == jsxId && jsxModSlot < 0) {
                        jsxModSlot = load.slot
                        rebuildPc = p
                    }
                }
            }
        }

        // Walk forward from collapsableIdx to find: origChildReg ('children'), Call3 -> outerElReg, undefinedReg, afterCallPc.
        var origChildReg = -1
        var outerElReg = -1
        var undefinedReg = -1
        var afterCallPc = -1
        for (j in collapsableIdx + 1 until minOf(insnPcs.size, collapsableIdx + 6)) {
            val p = insnPcs[j]
            val put = HbcDecoder.decodePutNewOwnById(origCode, p)
            if (put != null && put.stringId == childrenId && origChildReg < 0) {
                origChildReg = put.valReg
            }
            if (origCode[p] == OP_CALL3 && afterCallPc < 0) {
                outerElReg = origCode[p + 1].toInt() and 0xff
                undefinedReg = origCode[p + 3].toInt() and 0xff
                afterCallPc = p + HbcOpcodes.stepInstruction(origCode, p, origCode.size)
                break
            }
        }

        // Find cacheHitPc: immediately after the last JStrictNotEqual targeting rebuildPc.
        var cacheHitPc = -1
        for (i in insnPcs.indices) {
            val pc = insnPcs[i]
            if (pc >= rebuildPc) break
            val jmp = HbcDecoder.decodeJump(origCode, pc) ?: continue
            if ((origCode[pc] == OP_JSTRICT_NOT_EQUAL || origCode[pc] == OP_JSTRICT_NOT_EQUAL_LONG) &&
                jmp.targetRelPc == rebuildPc
            ) {
                cacheHitPc = pc + jmp.len
            }
        }

        require(
            refReg >= 0 && rnModSlot >= 0 && jsxModSlot >= 0 && rebuildPc > 0 &&
                origChildReg >= 0 && outerElReg >= 0 && undefinedReg >= 0 && afterCallPc > rebuildPc &&
                cacheHitPc in 1 until rebuildPc,
        ) {
            "Could not resolve outer View site in HomeMediaPreview fn#${orig.index} " +
                "(ref=r$refReg, rn=$rnModSlot, jsx=$jsxModSlot, rebuild=$rebuildPc, child=r$origChildReg, " +
                "outer=r$outerElReg, undef=r$undefinedReg, afterCall=$afterCallPc, cacheHit=$cacheHitPc)."
        }

        // Allocate 8 fresh scratch registers above maxReferencedReg (zero overlap with stock regs or CaptionAndMirrorRewriter!).
        val baseReg = maxReferencedReg(origCode, orig.frameSize) + 1
        val (s0, s1, s2, s3) = listOf(baseReg, baseReg + 1, baseReg + 2, baseReg + 3)
        val (s4, s5, s6, s7) = listOf(baseReg + 4, baseReg + 5, baseReg + 6, baseReg + 7)
        val newFrameSize = maxOf(orig.frameSize, baseReg + 8 + CALL3_OUTGOING_SLOTS)
        require(newFrameSize <= MAX_SMALL_FRAME_SIZE) {
            "HomeMediaPreview fn#${orig.index} frameSize=$newFrameSize exceeds small header."
        }

        val cacheBypassStub = byteArrayOf(OP_JMP_LONG, 0, 0, 0, 0)
        val rebuildStub = byteArrayOf(OP_JMP_LONG, 0, 0, 0, 0)
        val outcome = insertMultipleAndAdjustJumps(
            origCode = origCode,
            insertions = listOf(
                InsertionSite(cacheHitPc, cacheBypassStub, redirectTargetsAtInsertOff = false),
                InsertionSite(rebuildPc, rebuildStub, redirectTargetsAtInsertOff = true),
            ),
            label = "$label:HomeMediaPreview",
        )
        val body = outcome.code
        val cacheBypassStubPc = outcome.insertedAtPc.getValue(cacheHitPc)
        val rebuildStubPc = outcome.insertedAtPc.getValue(rebuildPc)
        val resumeCacheHitPc = outcome.origToNewPc.getValue(cacheHitPc)
        val stockRebuildPc = outcome.origToNewPc.getValue(rebuildPc)
        val afterCallNewPc = outcome.origToNewPc.getValue(afterCallPc)

        val baseCache = maxOf(orig.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(body)) + 1
        val asm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = body.size + 520)
        asm.emitRaw(body)

        val lblBadgeTramp = asm.createLabel("prevBadgeTramp")
        val lblStockHit = asm.createLabel("prevStockHit")
        val lblBuildBadge = asm.createLabel("prevBuildBadge")
        val lblStockRebuild = asm.createLabel("prevStockRebuild")

        // Trampoline A (from cacheHitPc): bypass outer <View> cache hit when RNFBConfigModule[configKey] is truthy
        // so in-place mediaToUpload.draftId updates are always reflected immediately.
        val trampCacheBypassPc = asm.pc
        RNFBConfigGuardRewriter.emitCachedConfigCheck(
            asm = asm,
            doc = doc,
            stringIds = stringIds,
            r0 = s0,
            r1 = s1,
            r2 = s2,
            configKeyId = configKeyId,
            onTrue = lblBadgeTramp,
            onFalse = lblStockHit,
        )
        asm.bind(lblStockHit)
        run {
            val jmpPc = asm.pc
            asm.emitByte(OP_JMP_LONG)
            asm.emitI32Le(resumeCacheHitPc - jmpPc)
        }

        // Trampoline B (from rebuildPc or cache bypass): on unfolded screens, if mediaToUpload?.draftId && configKey -> wrap [origChild, draftBadge].
        // On cover screens (layoutState?.active), CaptureOverlaysSection renders the interactive DRAFT pill above OverlayFlatList.
        asm.bind(lblBadgeTramp)
        val trampRebuildPc = asm.pc
        val lblCheckDraftId = asm.createLabel("prevCheckDraftId")
        asm.jmpFalse(mediaReg, lblStockRebuild)
        asm.getGlobalObject(s0)
        asm.getProp(dst = s0, obj = s0, keyScratchReg = s1, stringId = layoutStateId)
        asm.jmpFalse(s0, lblCheckDraftId)
        asm.getProp(dst = s0, obj = s0, keyScratchReg = s1, stringId = activeId)
        asm.jmpTrue(s0, lblStockRebuild)
        asm.bind(lblCheckDraftId)
        asm.getProp(dst = s0, obj = mediaReg, keyScratchReg = s1, stringId = draftIdStrId)
        asm.jmpFalse(s0, lblStockRebuild)

        RNFBConfigGuardRewriter.emitCachedConfigCheck(
            asm = asm,
            doc = doc,
            stringIds = stringIds,
            r0 = s0,
            r1 = s1,
            r2 = s2,
            configKeyId = configKeyId,
            onTrue = lblBuildBadge,
            onFalse = lblStockRebuild,
        )

        asm.bind(lblBuildBadge)
        // Resolve module env -> jsx, jsxs, react-native.
        asm.getEnvironment(s0, 0)
        asm.loadFromEnv(s2, s0, jsxModSlot)
        asm.getProp(dst = s1, obj = s2, keyScratchReg = s3, stringId = jsxId) // s1 = jsx
        asm.getProp(dst = s2, obj = s2, keyScratchReg = s3, stringId = jsxsId) // s2 = jsxs
        asm.loadFromEnv(s3, s0, rnModSlot) // s3 = react-native

        // Build <Text style={{ color: '#FFB800', fontSize: 12, fontWeight: 'bold' }}>DRAFT</Text> into s4.
        asm.getProp(dst = s5, obj = s3, keyScratchReg = s6, stringId = textCompId)
        asm.newObject(s6)
        asm.loadConstString(s7, goldHexId)
        asm.putNewOwnById(s6, s7, colorId)
        asm.loadConstInt(s7, 12)
        asm.putNewOwnById(s6, s7, fontSizeId)
        asm.loadConstString(s7, boldId)
        asm.putNewOwnById(s6, s7, fontWeightId)

        asm.newObject(s7)
        asm.putNewOwnById(s7, s6, styleId)
        asm.loadConstString(s6, draftLabelId)
        asm.putNewOwnById(s7, s6, childrenId)
        asm.call3(s4, s1, undefinedReg, s5, s7)

        // Build <View pointerEvents="none" style={{ position: 'absolute', top: 14, left: 14, backgroundColor: 'rgba(0, 0, 0, 0.5)',
        //   borderWidth: 1, borderColor: '#FFB800', borderRadius: 12, paddingHorizontal: 10, paddingVertical: 4 }}>{textEl}</View> into s4.
        asm.getProp(dst = s5, obj = s3, keyScratchReg = s6, stringId = viewId)
        asm.newObject(s6)
        asm.loadConstString(s7, absoluteId)
        asm.putNewOwnById(s6, s7, positionId)
        asm.loadConstInt(s7, 14)
        asm.putNewOwnById(s6, s7, topId)
        asm.putNewOwnById(s6, s7, leftId)
        asm.loadConstString(s7, bgRgbaId)
        asm.putNewOwnById(s6, s7, backgroundColorId)
        asm.loadConstInt(s7, 1)
        asm.putNewOwnById(s6, s7, borderWidthId)
        asm.loadConstString(s7, goldHexId)
        asm.putNewOwnById(s6, s7, borderColorId)
        asm.loadConstInt(s7, 12)
        asm.putNewOwnById(s6, s7, borderRadiusId)
        asm.loadConstInt(s7, 10)
        asm.putNewOwnById(s6, s7, paddingHorizontalId)
        asm.loadConstInt(s7, 4)
        asm.putNewOwnById(s6, s7, paddingVerticalId)

        asm.newObject(s7)
        asm.loadConstString(s0, noneId)
        asm.putNewOwnById(s7, s0, pointerEventsId)
        asm.putNewOwnById(s7, s6, styleId)
        asm.putNewOwnById(s7, s4, childrenId)
        asm.call3(s4, s1, undefinedReg, s5, s7) // s4 = draftBadge

        // Build [origChildReg, draftBadge] without mutating origChildReg (preserves React Compiler memo slot).
        asm.newArray(s6, 2)
        asm.putOwnByIndex(s6, origChildReg, 0)
        asm.putOwnByIndex(s6, s4, 1)

        // Build jsxs(View, { ref: refReg, collapsable: false, children: [origChildReg, draftBadge] }) into outerElReg.
        asm.newObject(s7)
        asm.putNewOwnById(s7, refReg, refId)
        asm.loadConstOp(OP_LOAD_CONST_FALSE, s0)
        asm.putNewOwnById(s7, s0, collapsableId)
        asm.putNewOwnById(s7, s6, childrenId)
        asm.call3(outerElReg, s2, undefinedReg, s5, s7)

        run {
            val jmpPc = asm.pc
            asm.emitByte(OP_JMP_LONG)
            asm.emitI32Le(afterCallNewPc - jmpPc)
        }

        asm.bind(lblStockRebuild)
        run {
            val jmpPc = asm.pc
            asm.emitByte(OP_JMP_LONG)
            asm.emitI32Le(stockRebuildPc - jmpPc)
        }

        val finalCode = asm.finish()
        HbcOpcodes.writeU32Le(finalCode, cacheBypassStubPc + 1, (trampCacheBypassPc - cacheBypassStubPc).toLong() and 0xffffffffL)
        HbcOpcodes.writeU32Le(finalCode, rebuildStubPc + 1, (trampRebuildPc - rebuildStubPc).toLong() and 0xffffffffL)

        return HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = orig,
            newCode = finalCode,
            newFrameSize = newFrameSize,
            newHighestReadCacheIndex = maxOf(orig.highestReadCacheIndex, asm.highestReadCacheIndex),
            siteLabel = "$label:HomeMediaPreview",
            exceptionHandlerMap = outcome.origToNewPc,
            exceptionHandlerEndMap = outcome.origEndToNewPc,
        )
    }

    // =========================================================================
    // SITE 6: CaptureOverlaysSection (fn#53104) — Cover Interactive DRAFT Pill
    // =========================================================================

    private fun patchCaptureOverlaysSection(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.MomentDrafts,
        label: String,
    ): RelocationResult {
        val orig = RNFBConfigGuardRewriter.findUniqueTarget(
            doc = doc,
            stringIds = stringIds,
            functionName = "CaptureOverlaysSection",
            requiredStrings = listOf("OverlayFlatList", "useCaptureStage", "captureOverlaysOpacity", "containerCapture"),
        )
        require(!orig.overflowed && (orig.flags and FLAG_HAS_DEBUG_INFO) == 0) {
            "CaptureOverlaysSection fn#${orig.index} uses unsupported header/debug flags."
        }
        val origCode = doc.copySlice(orig.codeOffset, orig.codeSize)
        require(!HbcDecoder.containsStackTopCallOp(origCode)) {
            "CaptureOverlaysSection fn#${orig.index} unexpectedly contains stack-top call opcode."
        }
        val insnPcs = collectInsnPcs(origCode)

        val configKeyId = stringIds.getValue(mutation.configKey)
        val layoutStateId = stringIds.getValue("layoutState")
        val activeId = stringIds.getValue("active")
        val draftsId = stringIds.getValue("drafts")
        val saveId = stringIds.getValue("save")
        val disabledId = stringIds.getValue("disabled")
        val onPressId = stringIds.getValue("onPress")
        val draftLabelId = stringIds.getValue("DRAFT")
        val autoId = stringIds.getValue("auto")
        val pointerEventsId = stringIds.getValue("pointerEvents")
        val styleId = stringIds.getValue("style")
        val childrenId = stringIds.getValue("children")
        val jsxId = stringIds.getValue("jsx")
        val jsxsId = stringIds.getValue("jsxs")
        val defaultId = stringIds.getValue("default")
        val viewId = stringIds.getValue("View")
        val touchableOpacityId = stringIds.getValue("TouchableOpacity")
        val textCompId = stringIds.getValue("Text")
        val positionId = stringIds.getValue("position")
        val absoluteId = stringIds.getValue("absolute")
        val topId = stringIds.getValue("top")
        val leftId = stringIds.getValue("left")
        val zIndexId = stringIds.getValue("zIndex")
        val backgroundColorId = stringIds.getValue("backgroundColor")
        val bgRgbaId = stringIds.getValue("rgba(0, 0, 0, 0.5)")
        val borderWidthId = stringIds.getValue("borderWidth")
        val borderColorId = stringIds.getValue("borderColor")
        val goldHexId = stringIds.getValue("#FFB800")
        val borderRadiusId = stringIds.getValue("borderRadius")
        val paddingHorizontalId = stringIds.getValue("paddingHorizontal")
        val paddingVerticalId = stringIds.getValue("paddingVertical")
        val colorId = stringIds.getValue("color")
        val fontSizeId = stringIds.getValue("fontSize")
        val fontWeightId = stringIds.getValue("fontWeight")
        val boldId = stringIds.getValue("bold")

        var modEnvReg = -1
        var peIdx = -1
        var pointerEventsReg = -1
        for (i in insnPcs.indices) {
            val pc = insnPcs[i]
            if (origCode[pc] == OP_GET_ENVIRONMENT && modEnvReg < 0 && (origCode[pc + 2].toInt() and 0xff) == 0) {
                modEnvReg = origCode[pc + 1].toInt() and 0xff
            }
            val put = HbcDecoder.decodePutNewOwnById(origCode, pc)
            if (put != null && put.stringId == pointerEventsId) {
                require(peIdx < 0) { "Ambiguous PutNewOwnById('pointerEvents') in CaptureOverlaysSection fn#${orig.index}." }
                peIdx = i
                pointerEventsReg = put.valReg
            }
        }
        require(modEnvReg >= 0 && peIdx > 4 && pointerEventsReg >= 0) {
            "Could not locate outer Animated.View pointerEvents site in CaptureOverlaysSection fn#${orig.index}."
        }

        var jsxModSlot = -1
        var reanimatedModSlot = -1
        var rebuildPc = -1
        for (j in peIdx - 1 downTo maxOf(0, peIdx - 10)) {
            val p = insnPcs[j]
            val load = HbcDecoder.decodeLoadFromEnvironment(origCode, p)
            if (load != null && load.envReg == modEnvReg && j + 1 < insnPcs.size) {
                val nextGet = HbcDecoder.decodeGetById(origCode, insnPcs[j + 1])
                if (nextGet != null && nextGet.objReg == load.dstReg) {
                    if (nextGet.stringId == defaultId && reanimatedModSlot < 0) {
                        reanimatedModSlot = load.slot
                    } else if (nextGet.stringId == jsxId && jsxModSlot < 0) {
                        jsxModSlot = load.slot
                        rebuildPc = p
                    }
                }
            }
        }

        var styleReg = -1
        var childReg = -1
        var outerElReg = -1
        var undefReg = -1
        var afterCallPc = -1
        for (j in peIdx + 1 until minOf(insnPcs.size, peIdx + 6)) {
            val p = insnPcs[j]
            val put = HbcDecoder.decodePutNewOwnById(origCode, p)
            if (put != null) {
                when (put.stringId) {
                    styleId -> if (styleReg < 0) styleReg = put.valReg
                    childrenId -> if (childReg < 0) childReg = put.valReg
                }
            }
            if (origCode[p] == OP_CALL3 && afterCallPc < 0) {
                outerElReg = origCode[p + 1].toInt() and 0xff
                undefReg = origCode[p + 3].toInt() and 0xff
                afterCallPc = p + HbcOpcodes.stepInstruction(origCode, p, origCode.size)
                break
            }
        }

        var cacheHitPc = -1
        for (i in insnPcs.indices) {
            val pc = insnPcs[i]
            if (pc >= rebuildPc) break
            val jmp = HbcDecoder.decodeJump(origCode, pc) ?: continue
            if ((origCode[pc] == OP_JSTRICT_NOT_EQUAL || origCode[pc] == OP_JSTRICT_NOT_EQUAL_LONG) &&
                jmp.targetRelPc == rebuildPc
            ) {
                cacheHitPc = pc + jmp.len
            }
        }

        require(
            jsxModSlot >= 0 && reanimatedModSlot >= 0 && rebuildPc > 0 &&
                styleReg >= 0 && childReg >= 0 && outerElReg >= 0 && undefReg >= 0 &&
                afterCallPc > rebuildPc && cacheHitPc in 1 until rebuildPc,
        ) {
            "Could not resolve outer Animated.View site in CaptureOverlaysSection fn#${orig.index} " +
                "(jsx=$jsxModSlot, reanim=$reanimatedModSlot, rebuild=$rebuildPc, style=r$styleReg, " +
                "child=r$childReg, outer=r$outerElReg, undef=r$undefReg, afterCall=$afterCallPc, cacheHit=$cacheHitPc)."
        }

        val baseReg = maxReferencedReg(origCode, orig.frameSize) + 1
        val (s0, s1, s2, s3) = listOf(baseReg, baseReg + 1, baseReg + 2, baseReg + 3)
        val (s4, s5, s6, s7) = listOf(baseReg + 4, baseReg + 5, baseReg + 6, baseReg + 7)
        val newFrameSize = maxOf(orig.frameSize, baseReg + 8 + CALL3_OUTGOING_SLOTS)
        require(newFrameSize <= MAX_SMALL_FRAME_SIZE) {
            "CaptureOverlaysSection fn#${orig.index} frameSize=$newFrameSize exceeds small header."
        }

        val cacheBypassStub = byteArrayOf(OP_JMP_LONG, 0, 0, 0, 0)
        val rebuildStub = byteArrayOf(OP_JMP_LONG, 0, 0, 0, 0)
        val outcome = insertMultipleAndAdjustJumps(
            origCode = origCode,
            insertions = listOf(
                InsertionSite(cacheHitPc, cacheBypassStub, redirectTargetsAtInsertOff = false),
                InsertionSite(rebuildPc, rebuildStub, redirectTargetsAtInsertOff = true),
            ),
            label = "$label:CaptureOverlaysSection",
        )
        val body = outcome.code
        val cacheBypassStubPc = outcome.insertedAtPc.getValue(cacheHitPc)
        val rebuildStubPc = outcome.insertedAtPc.getValue(rebuildPc)
        val resumeCacheHitPc = outcome.origToNewPc.getValue(cacheHitPc)
        val stockRebuildPc = outcome.origToNewPc.getValue(rebuildPc)
        val afterCallNewPc = outcome.origToNewPc.getValue(afterCallPc)

        val baseCache = maxOf(orig.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(body)) + 1
        val asm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = body.size + 520)
        asm.emitRaw(body)

        val lblCoverChecked = asm.createLabel("cosCoverChecked")
        val lblStockHit = asm.createLabel("cosStockHit")
        val lblStockRebuild = asm.createLabel("cosStockRebuild")

        // Trampoline A (cacheHitPc): bypass outer Animated.View cache hit when RNFBConfigModule[configKey]
        // is truthy so live cover <-> unfolded transitions and drafts.save updates always render immediately,
        // jumping straight to the shared post-config cover check (no redundant double config lookup).
        val trampCacheBypassPc = asm.pc
        RNFBConfigGuardRewriter.emitCachedConfigCheck(
            asm = asm,
            doc = doc,
            stringIds = stringIds,
            r0 = s0,
            r1 = s1,
            r2 = s2,
            configKeyId = configKeyId,
            onTrue = lblCoverChecked,
            onFalse = lblStockHit,
        )
        asm.bind(lblStockHit)
        run {
            val jmpPc = asm.pc
            asm.emitByte(OP_JMP_LONG)
            asm.emitI32Le(resumeCacheHitPc - jmpPc)
        }

        // Trampoline B (rebuildPc): on cache miss, check RNFBConfigModule[configKey] once before
        // falling into the shared cover/POSTCAPTURE guard at lblCoverChecked.
        val trampRebuildPc = asm.pc
        RNFBConfigGuardRewriter.emitCachedConfigCheck(
            asm = asm,
            doc = doc,
            stringIds = stringIds,
            r0 = s0,
            r1 = s1,
            r2 = s2,
            configKeyId = configKeyId,
            onTrue = lblCoverChecked,
            onFalse = lblStockRebuild,
        )

        // Shared post-config guard: when pointerEvents === 'auto' (POSTCAPTURE) && layoutState?.active
        // && globalThis.drafts?.save -> render interactive top-left gold DRAFT pill above OverlayFlatList.
        asm.bind(lblCoverChecked)
        asm.loadConstString(s0, autoId)
        asm.jStrictNotEqual(pointerEventsReg, s0, lblStockRebuild)
        asm.getGlobalObject(s0)
        asm.getProp(dst = s1, obj = s0, keyScratchReg = s2, stringId = layoutStateId)
        asm.jmpFalse(s1, lblStockRebuild)
        asm.getProp(dst = s1, obj = s1, keyScratchReg = s2, stringId = activeId)
        asm.jmpFalse(s1, lblStockRebuild)

        asm.getGlobalObject(s0)
        asm.getProp(dst = s0, obj = s0, keyScratchReg = s1, stringId = draftsId) // s0 = globalThis.drafts
        asm.jmpFalse(s0, lblStockRebuild)
        asm.getProp(dst = s4, obj = s0, keyScratchReg = s1, stringId = saveId) // s4 = drafts.save
        asm.jmpFalse(s4, lblStockRebuild)
        asm.getProp(dst = s5, obj = s0, keyScratchReg = s1, stringId = touchableOpacityId) // s5 = TouchableOpacity
        asm.jmpFalse(s5, lblStockRebuild)
        asm.getProp(dst = s6, obj = s0, keyScratchReg = s1, stringId = textCompId) // s6 = Text
        asm.jmpFalse(s6, lblStockRebuild)

        // Load jsx (s1) & jsxs (s2) from module env[0][jsxModSlot].
        asm.getEnvironment(s3, 0)
        asm.loadFromEnv(s2, s3, jsxModSlot)
        asm.getProp(dst = s1, obj = s2, keyScratchReg = s7, stringId = jsxId)
        asm.getProp(dst = s2, obj = s2, keyScratchReg = s7, stringId = jsxsId)

        // Build <Text style={{ color: '#FFB800', fontSize: 11, fontWeight: 'bold' }}>DRAFT</Text> into s6.
        asm.newObject(s3)
        asm.loadConstString(s7, goldHexId)
        asm.putNewOwnById(s3, s7, colorId)
        asm.loadConstInt(s7, 11)
        asm.putNewOwnById(s3, s7, fontSizeId)
        asm.loadConstString(s7, boldId)
        asm.putNewOwnById(s3, s7, fontWeightId)

        asm.newObject(s7)
        asm.putNewOwnById(s7, s3, styleId)
        asm.loadConstString(s3, draftLabelId)
        asm.putNewOwnById(s7, s3, childrenId)
        asm.call3(s6, s1, undefReg, s6, s7) // s6 = textEl

        // Build <TouchableOpacity disabled={drafts.disabled} onPress={drafts.save} style={{...}}>{textEl}</TouchableOpacity> into s4.
        asm.getProp(dst = s0, obj = s0, keyScratchReg = s7, stringId = disabledId) // s0 = drafts.disabled
        asm.newObject(s3)
        asm.loadConstString(s7, absoluteId)
        asm.putNewOwnById(s3, s7, positionId)
        asm.loadConstInt(s7, 10)
        asm.putNewOwnById(s3, s7, topId)
        asm.putNewOwnById(s3, s7, leftId)
        asm.loadConstInt(s7, 20)
        asm.putNewOwnById(s3, s7, zIndexId)
        asm.loadConstString(s7, bgRgbaId)
        asm.putNewOwnById(s3, s7, backgroundColorId)
        asm.loadConstInt(s7, 1)
        asm.putNewOwnById(s3, s7, borderWidthId)
        asm.loadConstString(s7, goldHexId)
        asm.putNewOwnById(s3, s7, borderColorId)
        asm.loadConstInt(s7, 14)
        asm.putNewOwnById(s3, s7, borderRadiusId)
        asm.loadConstInt(s7, 10)
        asm.putNewOwnById(s3, s7, paddingHorizontalId)
        asm.loadConstInt(s7, 5)
        asm.putNewOwnById(s3, s7, paddingVerticalId)

        asm.newObject(s7)
        asm.putNewOwnById(s7, s0, disabledId)
        asm.putNewOwnById(s7, s4, onPressId)
        asm.putNewOwnById(s7, s3, styleId)
        asm.putNewOwnById(s7, s6, childrenId)
        asm.call3(s4, s1, undefReg, s5, s7) // s4 = coverDraftBtn

        // Load Reanimated Animated.View into s5 and build jsxs(Animated.View, { pointerEvents, style, children: [childReg, coverDraftBtn] }).
        asm.getEnvironment(s0, 0)
        asm.loadFromEnv(s5, s0, reanimatedModSlot)
        asm.getProp(dst = s5, obj = s5, keyScratchReg = s7, stringId = defaultId)
        asm.getProp(dst = s5, obj = s5, keyScratchReg = s7, stringId = viewId)

        asm.newArray(s6, 2)
        asm.putOwnByIndex(s6, childReg, 0)
        asm.putOwnByIndex(s6, s4, 1)

        asm.newObject(s7)
        asm.putNewOwnById(s7, pointerEventsReg, pointerEventsId)
        asm.putNewOwnById(s7, styleReg, styleId)
        asm.putNewOwnById(s7, s6, childrenId)
        asm.call3(outerElReg, s2, undefReg, s5, s7)

        run {
            val jmpPc = asm.pc
            asm.emitByte(OP_JMP_LONG)
            asm.emitI32Le(afterCallNewPc - jmpPc)
        }

        asm.bind(lblStockRebuild)
        run {
            val jmpPc = asm.pc
            asm.emitByte(OP_JMP_LONG)
            asm.emitI32Le(stockRebuildPc - jmpPc)
        }

        val finalCode = asm.finish()
        HbcOpcodes.writeU32Le(finalCode, cacheBypassStubPc + 1, (trampCacheBypassPc - cacheBypassStubPc).toLong() and 0xffffffffL)
        HbcOpcodes.writeU32Le(finalCode, rebuildStubPc + 1, (trampRebuildPc - rebuildStubPc).toLong() and 0xffffffffL)

        return HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = orig,
            newCode = finalCode,
            newFrameSize = newFrameSize,
            newHighestReadCacheIndex = maxOf(orig.highestReadCacheIndex, asm.highestReadCacheIndex),
            siteLabel = "$label:CaptureOverlaysSection",
            exceptionHandlerMap = outcome.origToNewPc,
            exceptionHandlerEndMap = outcome.origEndToNewPc,
        )
    }

    // =========================================================================
    // SHARED STRUCTURAL HELPERS
    // =========================================================================

    private fun insertMultipleAndAdjustJumps(
        origCode: ByteArray,
        insertions: List<InsertionSite>,
        label: String,
    ): MultiInsertionOutcome = HbcRelocator.insertMultipleAndAdjustJumps(origCode, insertions, label)

    private fun maxReferencedReg(origCode: ByteArray, frameSize: Int): Int {
        var maxReg = -1
        var pos = 0
        while (pos < origCode.size) {
            val access = HbcOpcodes.instructionRegAccess(origCode, pos, origCode.size)
            for (r in access.writes) if (r > maxReg) maxReg = r
            for (r in access.reads) if (r > maxReg) maxReg = r
            pos += HbcOpcodes.stepInstruction(origCode, pos, origCode.size)
        }
        return if (maxReg >= 0) minOf(maxReg, (frameSize - 1).coerceAtLeast(0)) else (frameSize - 1).coerceAtLeast(0)
    }

    private fun collectInsnPcs(code: ByteArray): IntArray {
        val list = ArrayList<Int>(code.size / 3)
        var pos = 0
        while (pos < code.size) {
            list.add(pos)
            pos += HbcOpcodes.stepInstruction(code, pos, code.size)
        }
        return list.toIntArray()
    }

    private fun decodeStoreEnv(code: ByteArray, pos: Int): StoreEnvMatch? =
        HbcDecoder.decodeStoreEnv(code, pos, code.size)

    private fun readBinaryJumpRegs(code: ByteArray, pos: Int): Pair<Int, Int> {
        val op = code[pos]
        return if (HbcOpcodes.isShortJumpOpcode(op)) {
            (code[pos + 2].toInt() and 0xff) to (code[pos + 3].toInt() and 0xff)
        } else {
            (code[pos + 5].toInt() and 0xff) to (code[pos + 6].toInt() and 0xff)
        }
    }

    private fun collectClosures(code: ByteArray, generatorsOnly: Boolean?): List<Int> {
        val out = ArrayList<Int>()
        var pos = 0
        while (pos < code.size) {
            HbcDecoder.decodeCreateClosure(code, pos, code.size, generatorsOnly = generatorsOnly)?.let {
                out.add(it.funcIdx)
            }
            pos += HbcOpcodes.stepInstruction(code, pos, code.size)
        }
        return out
    }
}
