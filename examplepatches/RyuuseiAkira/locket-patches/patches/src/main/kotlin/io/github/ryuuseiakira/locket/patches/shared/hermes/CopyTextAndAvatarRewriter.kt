// patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/shared/hermes/CopyTextAndAvatarRewriter.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Copy text (caption & chat long-press) and avatar long-press save Hermes HBC v96 rewriter

package io.github.ryuuseiakira.locket.patches.shared.hermes

import io.github.ryuuseiakira.locket.patches.shared.hermes.CommandChannelRewriter.emitLoadVolumeKeyModule
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcDocument.Companion.MAX_SMALL_FRAME_SIZE
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.CALL2_OUTGOING_SLOTS
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.CALL3_OUTGOING_SLOTS
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_CALL3
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_GET_ENVIRONMENT
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_JMP_LONG
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_CONST_STRING
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_CONST_STRING_LONG_INDEX
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_CONST_TRUE
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_CONST_UNDEFINED
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_FROM_ENVIRONMENT
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_FROM_ENVIRONMENT_L
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_RET
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcRewriterUtils.allocateFreshScratchRegs
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcRewriterUtils.guardWithFallback
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcRewriterUtils.readGetByIdStringId
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcRewriterUtils.readPutNewOwnByIdStringId
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcRewriterUtils.requireSmallMutableFn

/**
 * Hermes HBC v96 rewriter for long-press text copy, clean DM copy, and avatar save:
 *
 * - [applyCopyText]: attaches `onLongPress` copy trampolines to `DynamicAnimatedText`,
 *   `ReplyMomentMessage` legacy captions, and chat body text while suppressing copy on non-text overlays.
 * - [applyCleanDmCopy]: strips Anti-Unsend's badge prefix inside `Conversation` `t24` right before
 *   `Clipboard.setStringAsync(...)` without touching `MessageBubble` gestures or `t25`.
 * - [applyAvatarSave]: attaches `onLongPress` avatar-save trampolines to `Avatar` `FastImage`
 *   components, forwarding image URIs to the native extension via `VolumeKeyModule`.
 */
internal object CopyTextAndAvatarRewriter {

    fun applyCopyText(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.CopyText,
    ): RelocationResult {
        val sites = ArrayList<AppliedSite>(5)
        sites.addAll(patchOverlayItemSuppressCopy(doc, stringIds, mutation).sites)
        sites.addAll(patchCaptionForwardSuppressCopy(doc, stringIds, mutation).sites)
        sites.addAll(patchDynamicAnimatedText(doc, stringIds, mutation).sites)
        sites.addAll(patchGetBodyText(doc, stringIds, mutation).sites)
        sites.addAll(patchReplyMomentLegacyCaption(doc, stringIds, mutation).sites)
        return RelocationResult(sites)
    }

    /**
     * Hooks `Conversation` `t24` (native DM Copy handler) right before `Clipboard.setStringAsync(msg.body)`
     * so when Anti-Unsend is active and `RNFBConfigModule[badgeTextKey]` is a non-empty string prefix
     * (e.g. `"[unsent] "`), that leading prefix is stripped from the clipboard text non-destructively.
     */
    fun applyCleanDmCopy(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.CleanDmCopy,
    ): RelocationResult {
        val orig = RNFBConfigGuardRewriter.findUniqueTarget(
            doc = doc,
            stringIds = stringIds,
            functionName = "t24",
            requiredStrings = listOf("setStringAsync", "body", "ToastAndroid", "show", "message_copied", "SHORT"),
        )
        require(orig.paramCount == 2) {
            "Conversation t24 fn#${orig.index} has unexpected paramCount=${orig.paramCount}."
        }
        val origCode = doc.copySlice(orig.codeOffset, orig.codeSize)
        requireSmallMutableFn(orig, "Conversation.t24", rejectStackTopCalls = true, code = origCode)

        val setStringAsyncId = stringIds.getValue("setStringAsync")
        val stringWordId = stringIds.getValue("string")
        val startsWithId = stringIds.getValue("startsWith")
        val sliceId = stringIds.getValue("slice")
        val lengthId = stringIds.getValue("length")
        val antiUnsendKeyId = stringIds.getValue(mutation.antiUnsendConfigKey)
        val badgeTextKeyId = stringIds.getValue(mutation.badgeTextKey)

        // Locate `GetById rFn, ..., 'setStringAsync'` followed by `Call2 rOut, rFn, rClipboard, rBody`.
        var pos = 0
        var setStringFnReg = -1
        var callPc = -1
        var bodyReg = -1
        while (pos < origCode.size) {
            val g = HbcDecoder.decodeGetById(origCode, pos, origCode.size)
            if (g != null && g.stringId == setStringAsyncId) {
                setStringFnReg = g.dstReg
            } else if (setStringFnReg >= 0) {
                val call = HbcDecoder.decodeCall(origCode, pos, origCode.size)
                if (call != null && call.calleeReg == setStringFnReg && call.argRegs.size == 2) {
                    callPc = pos
                    bodyReg = call.argRegs[1]
                    break
                }
            }
            pos += HbcOpcodes.stepInstruction(origCode, pos, origCode.size)
        }
        require(callPc >= 0 && bodyReg >= 0) {
            "Could not locate Clipboard.setStringAsync Call2 site in Conversation t24 fn#${orig.index}."
        }

        val scratch = allocateFreshScratchRegs(orig, origCode, count = 4, callSlots = CALL2_OUTGOING_SLOTS)
        val placeholder = byteArrayOf(OP_JMP_LONG, 0, 0, 0, 0)
        val inserted = HbcRelocator.insertAndAdjustJumpsWithMap(
            origCode = origCode,
            insertOff = callPc,
            insertedBlock = placeholder,
            label = "${mutation.label}:t24",
            redirectTargetsAtInsertOff = true,
        )
        val newBody = inserted.code
        val jmpSitePc = inserted.insertedAtPc
        val callMovedPc = inserted.origToNewPc.getValue(callPc)

        val baseCache = maxOf(orig.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(newBody)) + 1
        val asm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = newBody.size + 192)
        asm.emitRaw(newBody)

        val trampStartPc = asm.pc
        val lblReadBadge = asm.createLabel("cleanDmReadBadge")
        val lblReturn = asm.createLabel("cleanDmRet")

        // Require typeof bodyReg === "string" && bodyReg (non-empty)
        asm.typeOf(scratch.r0, bodyReg)
        asm.loadConstString(scratch.r1, stringWordId)
        asm.jStrictNotEqual(scratch.r0, scratch.r1, lblReturn)
        asm.jmpFalse(bodyReg, lblReturn)

        // Check RNFBConfigModule[antiUnsendConfigKey] is truthy (scratch.r1 receives cached constants)
        RNFBConfigGuardRewriter.emitCachedConfigCheck(
            asm = asm,
            doc = doc,
            stringIds = stringIds,
            r0 = scratch.r0,
            r1 = scratch.r1,
            r2 = scratch.r2,
            configKeyId = antiUnsendKeyId,
            onTrue = lblReadBadge,
            onFalse = lblReturn,
        )

        asm.bind(lblReadBadge)
        // scratch.r2 = constants[badgeTextKey]; require typeof === "string" && non-empty
        asm.loadConstString(scratch.r0, badgeTextKeyId)
        asm.getByVal(scratch.r2, scratch.r1, scratch.r0)
        asm.typeOf(scratch.r0, scratch.r2)
        asm.loadConstString(scratch.r3, stringWordId)
        asm.jStrictNotEqual(scratch.r0, scratch.r3, lblReturn)
        asm.jmpFalse(scratch.r2, lblReturn)

        // If bodyReg.startsWith(badge) -> bodyReg = bodyReg.slice(badge.length)
        asm.getById(scratch.r0, bodyReg, startsWithId)
        asm.jmpFalse(scratch.r0, lblReturn)
        asm.call2(scratch.r0, scratch.r0, bodyReg, scratch.r2)
        asm.jmpFalse(scratch.r0, lblReturn)
        asm.getById(scratch.r0, bodyReg, sliceId)
        asm.jmpFalse(scratch.r0, lblReturn)
        asm.getById(scratch.r3, scratch.r2, lengthId)
        asm.call2(bodyReg, scratch.r0, bodyReg, scratch.r3)

        asm.bind(lblReturn)
        asm.jmpAbsolute(callMovedPc)

        val finalCode = asm.finish()
        HbcOpcodes.writeU32Le(finalCode, jmpSitePc + 1, (trampStartPc - jmpSitePc).toLong() and 0xffffffffL)

        return HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = orig,
            newCode = finalCode,
            newFrameSize = scratch.newFrameSize,
            newHighestReadCacheIndex = maxOf(orig.highestReadCacheIndex, asm.highestReadCacheIndex),
            siteLabel = "${mutation.label}:t24",
            exceptionHandlerMap = inserted.origToNewPc,
            exceptionHandlerEndMap = inserted.origEndToNewPc,
        )
    }

    /**
     * Attaches the `VolumeKeyModule` `"locket:copy:"` long-press trampoline to the legacy caption
     * `<Text>` element inside `ReplyMomentMessage` (`replyMomentLegacyCaption`).
     */
    private fun patchReplyMomentLegacyCaption(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.CopyText,
    ): RelocationResult {
        val orig = RNFBConfigGuardRewriter.findUniqueTarget(
            doc = doc,
            stringIds = stringIds,
            functionName = "ReplyMomentMessage",
            requiredStrings = listOf("replyMomentLegacyCaption", "replyMomentCaptionPositioning"),
        )
        require(orig.paramCount == 2) {
            "ReplyMomentMessage fn#${orig.index} has unexpected paramCount=${orig.paramCount}."
        }
        val origCode = doc.copySlice(orig.codeOffset, orig.codeSize)
        requireSmallMutableFn(orig, "ReplyMomentMessage", rejectStackTopCalls = true, code = origCode)

        val legacyCaptionStyleId = stringIds.getValue("replyMomentLegacyCaption")
        val childrenId = stringIds.getValue("children")

        // Find the unique `GetById(..., 'replyMomentLegacyCaption')`, then scan forward to
        // `PutNewOwnById*(propsReg, captionReg, 'children')` -> `Call3(..., jsx, undef, Text, propsReg)`.
        var callPc = -1
        var propsReg = -1
        var captionReg = -1
        var matchCount = 0
        var pos = 0
        while (pos < origCode.size) {
            val g = HbcDecoder.decodeGetById(origCode, pos, origCode.size)
            if (g != null && g.stringId == legacyCaptionStyleId) {
                var scan = pos + g.len
                var steps = 0
                var foundProps = -1
                var foundCaption = -1
                while (scan < origCode.size && steps < 18) {
                    val put = HbcDecoder.decodePutNewOwnById(origCode, scan, origCode.size)
                    if (put != null && put.stringId == childrenId) {
                        foundProps = put.objReg
                        foundCaption = put.valReg
                    } else if (foundProps >= 0) {
                        val call = HbcDecoder.decodeCall(origCode, scan, origCode.size)
                        if (call != null && call.argRegs.size == 3 && call.argRegs[2] == foundProps) {
                            callPc = scan
                            propsReg = foundProps
                            captionReg = foundCaption
                            matchCount++
                            break
                        }
                    }
                    if (origCode[scan] == OP_RET || HbcDecoder.decodeJump(origCode, scan, origCode.size) != null) break
                    scan += HbcOpcodes.stepInstruction(origCode, scan, origCode.size)
                    steps++
                }
            }
            pos += HbcOpcodes.stepInstruction(origCode, pos, origCode.size)
        }
        require(matchCount == 1 && callPc >= 0 && propsReg >= 0 && captionReg >= 0) {
            "Expected 1 replyMomentLegacyCaption Text jsx Call3 site in ReplyMomentMessage fn#${orig.index}, found $matchCount."
        }

        val scratch = allocateFreshScratchRegs(orig, origCode, count = 4, callSlots = CALL3_OUTGOING_SLOTS)
        val placeholder = byteArrayOf(OP_JMP_LONG, 0, 0, 0, 0)
        val inserted = HbcRelocator.insertAndAdjustJumpsWithMap(
            origCode = origCode,
            insertOff = callPc,
            insertedBlock = placeholder,
            label = "${mutation.label}:ReplyMomentMessage",
        )
        val newBody = inserted.code
        val jmpSitePc = inserted.insertedAtPc
        val callMovedPc = inserted.origToNewPc.getValue(callPc)

        val baseCache = maxOf(orig.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(newBody)) + 1
        val asm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = newBody.size + 220)
        asm.emitRaw(newBody)

        val trampStartPc = asm.pc
        emitAttachBridgeLongPressTrampoline(
            asm = asm,
            doc = doc,
            stringIds = stringIds,
            propsReg = propsReg,
            payloadReg = captionReg,
            tagStrId = stringIds.getValue("copy"),
            requireNoExistingHandler = true,
            suppressPropStrId = null,
            s0 = scratch.r0,
            s1 = scratch.r1,
            s2 = scratch.r2,
            s3 = scratch.r3,
            returnPc = callMovedPc,
        )

        val finalCode = asm.finish()
        HbcOpcodes.writeU32Le(finalCode, jmpSitePc + 1, (trampStartPc - jmpSitePc).toLong() and 0xffffffffL)

        return HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = orig,
            newCode = finalCode,
            newFrameSize = scratch.newFrameSize,
            newHighestReadCacheIndex = maxOf(orig.highestReadCacheIndex, asm.highestReadCacheIndex),
            siteLabel = "${mutation.label}:ReplyMomentMessage",
            exceptionHandlerMap = inserted.origToNewPc,
            exceptionHandlerEndMap = inserted.origEndToNewPc,
        )
    }

    private data class JsxComponentCallSite(
        val callPc: Int,
        val calleeReg: Int,
        val undefReg: Int,
        val compReg: Int,
        val propsReg: Int,
    )

    private fun findUniqueJsxCallForComponent(
        code: ByteArray,
        componentId: Int,
        label: String,
    ): JsxComponentCallSite {
        val matches = ArrayList<JsxComponentCallSite>()
        var pos = 0
        while (pos < code.size) {
            val g = HbcDecoder.decodeGetById(code, pos, code.size)
            if (g != null && g.stringId == componentId) {
                val compReg = g.dstReg
                var scan = pos + HbcOpcodes.stepInstruction(code, pos, code.size)
                var steps = 0
                while (scan < code.size && steps < 28) {
                    val call = HbcDecoder.decodeCall(code, scan, code.size)
                    if (call != null && call.argRegs.size == 3 && call.argRegs[1] == compReg) {
                        matches.add(
                            JsxComponentCallSite(
                                callPc = scan,
                                calleeReg = call.calleeReg,
                                undefReg = call.argRegs[0],
                                compReg = compReg,
                                propsReg = call.argRegs[2],
                            ),
                        )
                        break
                    }
                    if (code[scan] == OP_RET || HbcDecoder.decodeJump(code, scan, code.size) != null) break
                    val access = HbcOpcodes.instructionRegAccess(code, scan, code.size)
                    if (compReg in access.writes) break
                    scan += HbcOpcodes.stepInstruction(code, scan, code.size)
                    steps++
                }
            }
            pos += HbcOpcodes.stepInstruction(code, pos, code.size)
        }
        require(matches.size == 1) {
            "Expected 1 Call3 jsx(component=$componentId, props) site in $label, found ${matches.size}."
        }
        return matches.single()
    }

    private fun patchOverlayItemSuppressCopy(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.CopyText,
    ): RelocationResult {
        val emptyId = stringIds.getValue("")
        val toBeShowedId = stringIds.getValue("toBeShowedOnCaptionsSheet")
        val captionId = stringIds.getValue("Caption")
        val requiredIds = listOf(
            toBeShowedId,
            stringIds.getValue("CAPTIONS_SHEET"),
            stringIds.getValue("CAPTION_PADDING_VERTICAL"),
            stringIds.getValue("textColorOverride"),
            captionId,
        )
        val candidates = doc.functionsNamed(emptyId).filter { fn ->
            fn.paramCount == 2 && HbcDecoder.containsAllStringRefs(doc, fn, requiredIds)
        }
        require(candidates.size == 1) {
            "Expected 1 OverlayItem function, found ${candidates.size}."
        }
        val orig = doc.readFunctionMeta(candidates.single().index)
        requireSmallMutableFn(orig, "OverlayItem")
        require(doc.isIdentifier(toBeShowedId)) {
            "Expected 'toBeShowedOnCaptionsSheet' ($toBeShowedId) to be an HBC Identifier."
        }

        val origCode = doc.copySlice(orig.codeOffset, orig.codeSize)
        val site = findUniqueJsxCallForComponent(origCode, captionId, "${mutation.label}:OverlayItem")
        val excHandlers = HbcRelocator.readExceptionHandlers(doc, orig)

        // OverlayItem contains Construct stack-top call ops -> frameSize MUST remain orig.frameSize!
        val deadRegs = MomentSaveShareRewriter.findDeadLowRegisters(
            code = origCode,
            atPc = site.callPc,
            frameSize = orig.frameSize,
            exclude = setOf(site.propsReg, site.calleeReg, site.undefReg, site.compReg),
            count = 2,
            exceptionHandlers = excHandlers,
        )
        val s0 = deadRegs[0]
        val s1 = deadRegs[1]
        require(maxOf(s0, s1) <= orig.frameSize - CALL3_OUTGOING_SLOTS - 1) {
            "OverlayItem dead regs $deadRegs exceed Call3 local budget (frameSize=${orig.frameSize})."
        }

        val insAsm = HbcAssembler(doc, initialReadCacheIndex = 1, initialCapacity = 24)
        insAsm.loadConstString(s0, toBeShowedId)
        insAsm.loadConstOp(OP_LOAD_CONST_TRUE, s1)
        insAsm.putByVal(site.propsReg, s0, s1)

        val outcome = HbcRelocator.insertAndAdjustJumpsWithMap(
            origCode = origCode,
            insertOff = site.callPc,
            insertedBlock = insAsm.finish(),
            label = "${mutation.label}:OverlayItem",
        )

        return HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = orig,
            newCode = outcome.code,
            newFrameSize = orig.frameSize,
            newHighestReadCacheIndex = orig.highestReadCacheIndex,
            siteLabel = "${mutation.label}:OverlayItem",
            exceptionHandlerMap = outcome.origToNewPc,
            exceptionHandlerEndMap = outcome.origEndToNewPc,
        )
    }

    private fun patchCaptionForwardSuppressCopy(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.CopyText,
    ): RelocationResult {
        val orig = RNFBConfigGuardRewriter.findUniqueTarget(
            doc = doc,
            stringIds = stringIds,
            functionName = "Caption",
            requiredStrings = listOf(
                "DynamicAnimatedText",
                "captionContainer",
                "captionInnerContent",
                "EmojiChecker",
            ),
        )
        require(orig.paramCount == 2) { "Caption fn#${orig.index} has unexpected paramCount=${orig.paramCount}." }
        val origCode = doc.copySlice(orig.codeOffset, orig.codeSize)
        requireSmallMutableFn(orig, "Caption", rejectStackTopCalls = true, code = origCode)

        val dynTextId = stringIds.getValue("DynamicAnimatedText")
        val toBeShowedId = stringIds.getValue("toBeShowedOnCaptionsSheet")
        require(doc.isIdentifier(toBeShowedId)) {
            "Expected 'toBeShowedOnCaptionsSheet' ($toBeShowedId) to be an HBC Identifier."
        }

        val site = findUniqueJsxCallForComponent(origCode, dynTextId, "${mutation.label}:Caption")
        val excHandlers = HbcRelocator.readExceptionHandlers(doc, orig)
        val deadRegs = MomentSaveShareRewriter.findDeadLowRegisters(
            code = origCode,
            atPc = site.callPc,
            frameSize = orig.frameSize,
            exclude = setOf(site.propsReg, site.calleeReg, site.undefReg, site.compReg),
            count = 2,
            exceptionHandlers = excHandlers,
        )
        val s0 = deadRegs[0]
        val s1 = deadRegs[1]
        val outgoingSlots = maxOf(CALL3_OUTGOING_SLOTS, HbcOpcodes.maxFixedCallOutgoingSlots(origCode))
        val newFrameSize = maxOf(orig.frameSize, maxOf(s0, s1) + 1 + outgoingSlots)
        require(newFrameSize <= MAX_SMALL_FRAME_SIZE) {
            "Caption fn#${orig.index} frameSize=$newFrameSize exceeds small header."
        }

        val baseCache = maxOf(orig.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(origCode)) + 1
        val insAsm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = 32)
        val lblSkip = insAsm.createLabel("capSuppressSkip")
        insAsm.loadParam(s0, 1)
        insAsm.getById(s1, s0, toBeShowedId)
        insAsm.jmpFalse(s1, lblSkip)
        insAsm.loadConstString(s0, toBeShowedId)
        insAsm.putByVal(site.propsReg, s0, s1)
        insAsm.bind(lblSkip)

        val outcome = HbcRelocator.insertAndAdjustJumpsWithMap(
            origCode = origCode,
            insertOff = site.callPc,
            insertedBlock = insAsm.finish(),
            label = "${mutation.label}:Caption",
        )

        return HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = orig,
            newCode = outcome.code,
            newFrameSize = newFrameSize,
            newHighestReadCacheIndex = maxOf(orig.highestReadCacheIndex, insAsm.highestReadCacheIndex),
            siteLabel = "${mutation.label}:Caption",
            exceptionHandlerMap = outcome.origToNewPc,
            exceptionHandlerEndMap = outcome.origEndToNewPc,
        )
    }

    private fun patchDynamicAnimatedText(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.CopyText,
    ): RelocationResult {
        val orig = RNFBConfigGuardRewriter.findUniqueTarget(
            doc = doc,
            stringIds = stringIds,
            functionName = "DynamicAnimatedText",
            requiredStrings = listOf("isAnimated", "children", "Text", "FadeIn", "FadeOut"),
        )
        requireSmallMutableFn(orig, "DynamicAnimatedText")

        val origCode = doc.copySlice(orig.codeOffset, orig.codeSize)
        val childrenId = stringIds.getValue("children")

        // Find both `PutOwnByVal rProps, rChildren, rKey('children')` -> `Call3 rOut, rJsx, rUndef, rTextComp, rProps`.
        val sites = findDynamicTextJsxCallSites(origCode, childrenId)
        require(sites.size == 2) {
            "Expected 2 jsx(Text, props) call sites in DynamicAnimatedText, found ${sites.size}."
        }

        // Insert two 5-byte JmpLong placeholders (from highest PC to lowest so earlier PCs stay valid).
        // NOTE: DynamicAnimatedText contains CallBuiltin -> frameSize MUST remain orig.frameSize (21)!
        val excHandlers = HbcRelocator.readExceptionHandlers(doc, orig)
        val deadPerSite = sites.map { site ->
            MomentSaveShareRewriter.findDeadLowRegisters(
                code = origCode,
                atPc = site.callPc,
                frameSize = orig.frameSize,
                exclude = setOf(site.propsReg, site.childrenReg, site.jsxReg, site.undefReg, site.compReg),
                count = 4,
                exceptionHandlers = excHandlers,
            ).also { regs ->
                // Call3 uses 9 outgoing slots; with frameSize=21, locals must stay in r0..r11 (<= 11).
                require(regs.all { it <= orig.frameSize - CALL3_OUTGOING_SLOTS - 1 }) {
                    "DynamicAnimatedText dead regs $regs exceed Call3 local budget (frameSize=${orig.frameSize})."
                }
            }
        }

        val placeholder = byteArrayOf(OP_JMP_LONG, 0, 0, 0, 0)
        val multi = HbcRelocator.insertMultipleAndAdjustJumps(
            origCode = origCode,
            insertions = listOf(
                InsertionSite(sites[0].callPc, placeholder),
                InsertionSite(sites[1].callPc, placeholder),
            ),
            label = "${mutation.label}:DynamicAnimatedText",
        )

        val newBody = multi.code
        val jmpPc0 = multi.insertedAtPc.getValue(sites[0].callPc)
        val callMovedPc0 = multi.origToNewPc.getValue(sites[0].callPc)
        val jmpPc1 = multi.insertedAtPc.getValue(sites[1].callPc)
        val callMovedPc1 = multi.origToNewPc.getValue(sites[1].callPc)

        val baseCache = maxOf(orig.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(newBody)) + 1
        val asm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = newBody.size + 360)
        asm.emitRaw(newBody)

        val trampPcs = IntArray(2)
        val movedCallPcs = intArrayOf(callMovedPc0, callMovedPc1)
        for (i in 0..1) {
            val site = sites[i]
            val (s0, s1, s2, s3) = Quad(deadPerSite[i][0], deadPerSite[i][1], deadPerSite[i][2], deadPerSite[i][3])
            trampPcs[i] = asm.pc
            emitAttachBridgeLongPressTrampoline(
                asm = asm,
                doc = doc,
                stringIds = stringIds,
                propsReg = site.propsReg,
                payloadReg = site.childrenReg,
                tagStrId = stringIds.getValue("copy"),
                requireNoExistingHandler = true,
                suppressPropStrId = stringIds.getValue("toBeShowedOnCaptionsSheet"),
                s0 = s0,
                s1 = s1,
                s2 = s2,
                s3 = s3,
                returnPc = movedCallPcs[i],
            )
        }

        val finalCode = asm.finish()
        HbcOpcodes.writeU32Le(finalCode, jmpPc0 + 1, (trampPcs[0] - jmpPc0).toLong() and 0xffffffffL)
        HbcOpcodes.writeU32Le(finalCode, jmpPc1 + 1, (trampPcs[1] - jmpPc1).toLong() and 0xffffffffL)

        return HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = orig,
            newCode = finalCode,
            newFrameSize = orig.frameSize,
            newHighestReadCacheIndex = maxOf(orig.highestReadCacheIndex, asm.highestReadCacheIndex),
            siteLabel = "${mutation.label}:DynamicAnimatedText",
            exceptionHandlerMap = multi.origToNewPc,
            exceptionHandlerEndMap = multi.origEndToNewPc,
        )
    }

    private fun patchGetBodyText(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.CopyText,
    ): RelocationResult {
        val orig = RNFBConfigGuardRewriter.findUniqueTarget(
            doc = doc,
            stringIds = stringIds,
            functionName = "getBodyText",
            requiredStrings = listOf("type", "text", "content"),
        )
        val typeId = stringIds.getValue("type")
        val textId = stringIds.getValue("text")
        val momentId = stringIds.getValue("moment")
        val captionId = stringIds.getValue("caption")
        val contentId = stringIds.getValue("content")
        val emptyId = stringIds.getValue("")
        val stringWordId = stringIds.getValue("string")

        return guardWithFallback(
            doc = doc,
            stringIds = stringIds,
            orig = orig,
            configKey = mutation.configKey,
            siteLabel = "${mutation.label}:getBodyText",
            minFrameSize = 6 + CALL2_OUTGOING_SLOTS,
        ) { asm, lblOrig ->
            val lblCheckMoment = asm.createLabel("checkMoment")
            val lblCheckDirectCap = asm.createLabel("checkDirectCap")
            val lblRetEmpty = asm.createLabel("retEmpty")

            // r3 = param1 (body)
            asm.loadParam(3, 1)
            asm.jmpFalse(3, lblRetEmpty)

            // If body.type === "text" -> fall through to stock origCode
            asm.getById(4, 3, typeId)
            asm.loadConstString(5, textId)
            asm.jStrictEqual(4, 5, lblOrig)

            // If body.type !== "moment" -> return ""
            asm.loadConstString(5, momentId)
            asm.jStrictNotEqual(4, 5, lblRetEmpty)

            // Check body.moment?.caption
            asm.getById(4, 3, momentId)
            asm.jmpFalse(4, lblCheckDirectCap)
            asm.getById(5, 4, captionId)
            asm.typeOf(0, 5)
            asm.loadConstString(2, stringWordId)
            asm.jStrictNotEqual(0, 2, lblCheckDirectCap)
            asm.ret(5)

            // Fallback: check body.caption or body.content
            asm.bind(lblCheckDirectCap)
            asm.getById(5, 3, captionId)
            asm.typeOf(0, 5)
            asm.loadConstString(2, stringWordId)
            asm.jStrictNotEqual(0, 2, lblCheckMoment)
            asm.ret(5)

            asm.bind(lblCheckMoment)
            asm.getById(5, 3, contentId)
            asm.typeOf(0, 5)
            asm.loadConstString(2, stringWordId)
            asm.jStrictNotEqual(0, 2, lblRetEmpty)
            asm.ret(5)

            asm.bind(lblRetEmpty)
            asm.loadConstString(0, emptyId)
            asm.ret(0)
        }
    }

    fun applyAvatarSave(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.FullResAvatarSave,
    ): RelocationResult {
        val orig = RNFBConfigGuardRewriter.findUniqueTarget(
            doc = doc,
            stringIds = stringIds,
            functionName = "AvatarV2InnerCircle",
            requiredStrings = listOf("contactOrUser", "profile_picture_url", "LocketVectorDrawable", "Image"),
        )
        requireSmallMutableFn(orig, "AvatarV2InnerCircle")

        val origCode = doc.copySlice(orig.codeOffset, orig.codeSize)
        val profileUrlId = stringIds.getValue("profile_picture_url")
        val uriId = stringIds.getValue("uri")
        val sourceId = stringIds.getValue("source")
        val imageId = stringIds.getValue("Image")
        val jsxId = stringIds.getValue("jsx")
        val viewId = stringIds.getValue("View")
        val onTouchStartId = stringIds.getValue("onTouchStart")
        val childrenId = stringIds.getValue("children")
        val stringWordId = stringIds.getValue("string")
        val locketId = stringIds.getValue("locket")
        val colonId = stringIds.getValue(":")
        val avatarTagId = stringIds.getValue("avatar")
        val addListenerId = stringIds.getValue("addListener")
        val applyId = stringIds.getValue("apply")
        val bindId = stringIds.getValue("bind")

        // Discover the `profile_picture_url` FastImage render site and RN / jsx-runtime env slots structurally.
        val site = findAvatarFastImageSite(origCode, profileUrlId, uriId, sourceId, imageId, jsxId)

        // AvatarV2InnerCircle has NO stack-top calls, so allocate 6 dedicated scratch registers
        // dynamically above maxUsedLocalRegister + max outgoing call slots.
        val base = HbcDecoder.maxUsedLocalRegister(origCode) + 1
        val s0 = base
        val s1 = base + 1
        val s2 = base + 2
        val s3 = base + 3
        val s4 = base + 4
        val s5 = base + 5
        val outgoingSlots = maxOf(CALL3_OUTGOING_SLOTS, HbcOpcodes.maxFixedCallOutgoingSlots(origCode))
        val newFrameSize = maxOf(orig.frameSize, s5 + 1 + outgoingSlots)
        require(newFrameSize <= MAX_SMALL_FRAME_SIZE) {
            "AvatarV2InnerCircle newFrameSize=$newFrameSize exceeds SmallFuncHeader max."
        }

        val placeholder = byteArrayOf(OP_JMP_LONG, 0, 0, 0, 0)
        val inserted = HbcRelocator.insertAndAdjustJumpsWithMap(
            origCode = origCode,
            insertOff = site.afterCallPc,
            insertedBlock = placeholder,
            label = mutation.label,
        )
        val newBody = inserted.code
        val jmpSitePc = inserted.insertedAtPc
        val resumePc = inserted.origToNewPc.getValue(site.afterCallPc)

        val baseCache = maxOf(orig.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(newBody)) + 1
        val asm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = newBody.size + 320)
        asm.emitRaw(newBody)

        val trampStartPc = asm.pc
        val lblBack = asm.createLabel("avatarBack")
        val lblHaveMod = asm.createLabel("avatarHaveMod")

        // s0 = sourceObj.uri; require typeof s0 === "string" && truthy
        asm.jmpFalse(site.sourceObjReg, lblBack)
        asm.getById(s0, site.sourceObjReg, uriId)
        asm.typeOf(s1, s0)
        asm.loadConstString(s2, stringWordId)
        asm.jStrictNotEqual(s1, s2, lblBack)
        asm.jmpFalse(s0, lblBack)

        // Resolve VolumeKeyModule into s1 (uses s2, s3 as scratch)
        emitLoadVolumeKeyModule(
            asm = asm,
            stringIds = stringIds,
            rMod = s1,
            rTmp0 = s2,
            rTmp1 = s3,
            onLoaded = lblHaveMod,
            onMissing = lblBack,
        )

        asm.bind(lblHaveMod)
        // s2 = "locket:avatar:" + url
        asm.loadConstString(s2, locketId)
        asm.loadConstString(s3, colonId)
        asm.add(s2, s2, s3)
        asm.loadConstString(s4, avatarTagId)
        asm.add(s2, s2, s4)
        asm.add(s2, s2, s3)
        asm.add(s2, s2, s0)

        // s0 = [payload] (1-element args array so Function.prototype.apply drops RN's trailing SyntheticEvent!)
        asm.newArray(s0, 1)
        asm.putOwnByIndex(s0, s2, 0)

        // s3 = mod.addListener.apply.bind(mod.addListener, mod).bind(undefined, [payload])
        // TurboModule addListener(String) rejects >1 arg; apply(thisArg, argsArray) ignores extra event args.
        asm.getById(s2, s1, addListenerId)
        asm.jmpFalse(s2, lblBack)
        asm.getById(s4, s2, applyId)
        asm.jmpFalse(s4, lblBack)
        asm.getById(s5, s4, bindId)
        asm.jmpFalse(s5, lblBack)
        asm.call3(s1, s5, s4, s2, s1)
        asm.getById(s5, s1, bindId)
        asm.jmpFalse(s5, lblBack)
        asm.loadConstOp(OP_LOAD_CONST_UNDEFINED, s4)
        asm.call3(s3, s5, s1, s4, s0)

        // Re-emit GetEnvironment(0) into s0 so we never depend on site.envReg surviving stock code.
        asm.getEnvironment(s0, 0)
        // s4 = env[rnSlot].View (passive container — never steals responder from parent Pressable/Touchable!)
        asm.loadFromEnv(s4, s0, site.rnEnvSlot)
        asm.getById(s4, s4, viewId)
        asm.jmpFalse(s4, lblBack)

        // s5 = env[jsxSlot].jsx
        asm.loadFromEnv(s5, s0, site.jsxEnvSlot)
        asm.getById(s5, s5, jsxId)
        asm.jmpFalse(s5, lblBack)

        // props = { onTouchStart: bound, children: imageElement } (passive touch arm; native tracks 520ms hold!)
        asm.newObject(s2)
        asm.putNewOwnById(s2, s3, onTouchStartId)
        asm.putNewOwnById(s2, site.resultElemReg, childrenId)

        // resultElemReg = jsx(View, props)
        asm.loadConstOp(OP_LOAD_CONST_UNDEFINED, s0)
        asm.call3(site.resultElemReg, s5, s0, s4, s2)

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
            siteLabel = mutation.label,
            exceptionHandlerMap = inserted.origToNewPc,
            exceptionHandlerEndMap = inserted.origEndToNewPc,
        )
    }

    private fun emitAttachBridgeLongPressTrampoline(
        asm: HbcAssembler,
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        propsReg: Int,
        payloadReg: Int,
        tagStrId: Int,
        requireNoExistingHandler: Boolean,
        suppressPropStrId: Int? = null,
        s0: Int,
        s1: Int,
        s2: Int,
        s3: Int,
        returnPc: Int,
    ) {
        val lblBack = asm.createLabel("copyBack")
        val lblHaveMod = asm.createLabel("copyHaveMod")
        val stringWordId = stringIds.getValue("string")
        val onLongPressId = stringIds.getValue("onLongPress")
        val locketId = stringIds.getValue("locket")
        val colonId = stringIds.getValue(":")
        val addListenerId = stringIds.getValue("addListener")
        val applyId = stringIds.getValue("apply")
        val bindId = stringIds.getValue("bind")

        // Require typeof payloadReg === "string" && payloadReg.length > 0 (truthy)
        asm.typeOf(s0, payloadReg)
        asm.loadConstString(s1, stringWordId)
        asm.jStrictNotEqual(s0, s1, lblBack)
        asm.jmpFalse(payloadReg, lblBack)

        if (requireNoExistingHandler) {
            asm.loadConstString(s1, onLongPressId)
            asm.getByVal(s0, propsReg, s1)
            asm.jmpTrue(s0, lblBack)
        }

        if (suppressPropStrId != null) {
            asm.loadConstString(s1, suppressPropStrId)
            asm.getByVal(s0, propsReg, s1)
            asm.jmpTrue(s0, lblBack)
        }

        emitLoadVolumeKeyModule(
            asm = asm,
            stringIds = stringIds,
            rMod = s0,
            rTmp0 = s1,
            rTmp1 = s2,
            onLoaded = lblHaveMod,
            onMissing = lblBack,
        )

        asm.bind(lblHaveMod)
        // Step 1: s0 = mod.addListener.apply.bind(mod.addListener, mod)
        // Using Function.prototype.apply discards RN's trailing SyntheticEvent so TurboModule addListener(String)
        // always receives exactly 1 argument instead of crashing with "called with 2 arguments (expected: 1)".
        asm.getById(s1, s0, addListenerId)
        asm.jmpFalse(s1, lblBack)
        asm.getById(s2, s1, applyId)
        asm.jmpFalse(s2, lblBack)
        asm.getById(s3, s2, bindId)
        asm.jmpFalse(s3, lblBack)
        asm.call3(s0, s3, s2, s1, s0)

        // Step 2: s1 = "locket:<tag>:" + payloadReg; s2 = [s1]
        asm.loadConstString(s1, locketId)
        asm.loadConstString(s2, colonId)
        asm.add(s1, s1, s2)
        asm.loadConstString(s3, tagStrId)
        asm.add(s1, s1, s3)
        asm.add(s1, s1, s2)
        asm.add(s1, s1, payloadReg)
        asm.newArray(s2, 1)
        asm.putOwnByIndex(s2, s1, 0)

        // Step 3: s1 = step1.bind(undefined, [payload])
        asm.getById(s3, s0, bindId)
        asm.jmpFalse(s3, lblBack)
        asm.loadConstOp(OP_LOAD_CONST_UNDEFINED, s1)
        asm.call3(s1, s3, s0, s1, s2)

        // props["onLongPress"] = handler
        asm.loadConstString(s2, onLongPressId)
        asm.putByVal(propsReg, s2, s1)

        asm.bind(lblBack)
        asm.jmpAbsolute(returnPc)
    }

    private data class DynamicTextCallSite(
        val callPc: Int,
        val jsxReg: Int,
        val undefReg: Int,
        val compReg: Int,
        val propsReg: Int,
        val childrenReg: Int,
    )

    private fun findDynamicTextJsxCallSites(code: ByteArray, childrenId: Int): List<DynamicTextCallSite> {
        val result = ArrayList<DynamicTextCallSite>(2)
        var pos = 0
        var lastChildrenKeyReg = -1
        var lastPropsReg = -1
        var lastChildrenReg = -1

        while (pos < code.size) {
            val op = code[pos]
            val len = HbcOpcodes.stepInstruction(code, pos, code.size)
            if (op == HbcOpcodes.OP_LOAD_CONST_STRING) {
                val dst = code[pos + 1].toInt() and 0xff
                val sid = HbcOpcodes.readU16Le(code, pos + 2)
                if (sid == childrenId) lastChildrenKeyReg = dst
            } else if (op == HbcOpcodes.OP_LOAD_CONST_STRING_LONG_INDEX) {
                val dst = code[pos + 1].toInt() and 0xff
                val sid = HbcOpcodes.readI32Le(code, pos + 2)
                if (sid == childrenId) lastChildrenKeyReg = dst
            } else if (op == 0x46.toByte()) { // PutOwnByVal obj, val, key, enum
                val obj = code[pos + 1].toInt() and 0xff
                val value = code[pos + 2].toInt() and 0xff
                val key = code[pos + 3].toInt() and 0xff
                if (key == lastChildrenKeyReg) {
                    lastPropsReg = obj
                    lastChildrenReg = value
                }
            } else if (op == OP_CALL3 && lastPropsReg >= 0) {
                val jsxReg = code[pos + 2].toInt() and 0xff
                val undefReg = code[pos + 3].toInt() and 0xff
                val compReg = code[pos + 4].toInt() and 0xff
                val arg1 = code[pos + 5].toInt() and 0xff
                if (arg1 == lastPropsReg) {
                    result.add(
                        DynamicTextCallSite(
                            callPc = pos,
                            jsxReg = jsxReg,
                            undefReg = undefReg,
                            compReg = compReg,
                            propsReg = lastPropsReg,
                            childrenReg = lastChildrenReg,
                        ),
                    )
                    lastPropsReg = -1
                    lastChildrenReg = -1
                }
            }
            pos += len
        }
        return result
    }

    private data class AvatarFastImageSite(
        val afterCallPc: Int,
        val resultElemReg: Int,
        val sourceObjReg: Int,
        val envReg: Int,
        val rnEnvSlot: Int,
        val jsxEnvSlot: Int,
    )

    private fun findAvatarFastImageSite(
        code: ByteArray,
        profileUrlId: Int,
        uriId: Int,
        sourceId: Int,
        imageId: Int,
        jsxId: Int,
    ): AvatarFastImageSite {
        var pos = 0
        var envReg = -1
        var rnEnvSlot = -1
        var jsxEnvSlot = -1
        var lastEnvLoadedReg = -1
        var lastEnvLoadedSlot = -1
        var sawProfileUrlUri = false
        var lastSourceValReg = -1
        var lastPropsObjReg = -1

        while (pos < code.size) {
            val op = code[pos]
            val len = HbcOpcodes.stepInstruction(code, pos, code.size)
            when (op) {
                OP_GET_ENVIRONMENT -> {
                    val dst = code[pos + 1].toInt() and 0xff
                    val lvl = code[pos + 2].toInt() and 0xff
                    if (lvl == 0) envReg = dst
                }
                OP_LOAD_FROM_ENVIRONMENT -> {
                    val dst = code[pos + 1].toInt() and 0xff
                    val env = code[pos + 2].toInt() and 0xff
                    val slot = code[pos + 3].toInt() and 0xff
                    if (env == envReg) {
                        lastEnvLoadedReg = dst
                        lastEnvLoadedSlot = slot
                    }
                }
                OP_LOAD_FROM_ENVIRONMENT_L -> {
                    val dst = code[pos + 1].toInt() and 0xff
                    val env = code[pos + 2].toInt() and 0xff
                    val slot = HbcOpcodes.readU16Le(code, pos + 3)
                    if (env == envReg) {
                        lastEnvLoadedReg = dst
                        lastEnvLoadedSlot = slot
                    }
                }
            }
            val getSid = readGetByIdStringId(code, pos)
            if (getSid != null) {
                val obj = code[pos + 2].toInt() and 0xff
                if (getSid == imageId && obj == lastEnvLoadedReg && rnEnvSlot < 0) {
                    rnEnvSlot = lastEnvLoadedSlot
                }
                if (getSid == jsxId && obj == lastEnvLoadedReg && jsxEnvSlot < 0) {
                    jsxEnvSlot = lastEnvLoadedSlot
                }
            }
            val putSid = readPutNewOwnByIdStringId(code, pos)
            if (putSid != null) {
                val obj = code[pos + 1].toInt() and 0xff
                val valReg = code[pos + 2].toInt() and 0xff
                if (putSid == uriId) {
                    sawProfileUrlUri = true
                } else if (putSid == sourceId && sawProfileUrlUri) {
                    lastPropsObjReg = obj
                    lastSourceValReg = valReg
                }
            }
            if (op == OP_CALL3 && sawProfileUrlUri && lastPropsObjReg >= 0) {
                val dst = code[pos + 1].toInt() and 0xff
                val propsArg = code[pos + 5].toInt() and 0xff
                if (propsArg == lastPropsObjReg && envReg >= 0 && rnEnvSlot >= 0 && jsxEnvSlot >= 0) {
                    return AvatarFastImageSite(
                        afterCallPc = pos + len,
                        resultElemReg = dst,
                        sourceObjReg = lastSourceValReg,
                        envReg = envReg,
                        rnEnvSlot = rnEnvSlot,
                        jsxEnvSlot = jsxEnvSlot,
                    )
                }
            }
            pos += len
        }
        throw IllegalArgumentException("Could not locate profile_picture_url FastImage jsx Call3 in AvatarV2InnerCircle.")
    }

    private data class Quad(val a: Int, val b: Int, val c: Int, val d: Int)
}
