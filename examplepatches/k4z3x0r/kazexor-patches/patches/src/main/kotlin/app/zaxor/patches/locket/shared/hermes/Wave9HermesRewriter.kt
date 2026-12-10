/*
 * KazeXor Patches modifications — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/shared/hermes/Wave9HermesRewriter.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Dynamic HBC v96 rewriters for Wave 9 Morphe Community Essence patches
// Clean-room dynamic rewriters inspired by toidicakhia/morphe-app-patches (GPL-3.0).
// Modified by https://github.com/k4z3x0r/kazexor-patches

package app.zaxor.patches.locket.shared.hermes

import app.zaxor.patches.locket.shared.hermes.HbcDocument.Companion.FLAG_HAS_DEBUG_INFO
import app.zaxor.patches.locket.shared.hermes.HbcDocument.Companion.MAX_SMALL_FRAME_SIZE
import app.zaxor.patches.locket.shared.hermes.HbcOpcodes.CALL2_OUTGOING_SLOTS
import app.zaxor.patches.locket.shared.hermes.HbcOpcodes.OP_CREATE_ENVIRONMENT
import app.zaxor.patches.locket.shared.hermes.HbcOpcodes.OP_GET_ENVIRONMENT
import app.zaxor.patches.locket.shared.hermes.HbcOpcodes.OP_JMP_LONG
import app.zaxor.patches.locket.shared.hermes.HbcOpcodes.OP_LESS
import app.zaxor.patches.locket.shared.hermes.HbcOpcodes.OP_LOAD_CONST_TRUE
import app.zaxor.patches.locket.shared.hermes.HbcOpcodes.OP_LOAD_CONST_UNDEFINED
import app.zaxor.patches.locket.shared.hermes.HbcOpcodes.OP_LOAD_FROM_ENVIRONMENT
import app.zaxor.patches.locket.shared.hermes.HbcOpcodes.OP_LOAD_FROM_ENVIRONMENT_L

/**
 * Dynamic, zero-hardcoded-offset Hermes HBC v96 rewriters for Wave 9:
 * - [applyKeepDeletedMoments]: guards both History `deletedMoments` splice mutators behind RNFBConfig.
 * - [applyShowEmailLogin]: guards `androidAuthConfig()` to return Locket's bundled email-first JSON.
 * - [applyCustomGoldColor]: dynamically locates & rewrites Locket's Gold theme palette value table.
 * - [applyAlwaysShowZoomButton]: guards `Home`'s `minZoom < neutralZoom` zoom-pill gate behind RNFBConfig.
 */
internal object Wave9HermesRewriter {

    private const val STOCK_GOLD_HEX = "#FFD871"
    private const val STOCK_WHITE_HEX = "#FFFFFF"

    /**
     * Guards both `addDeletedMoments` / `setDeletedMoments` mutators in Locket's History reducer
     * (`name == ""`, referencing `deletedMoments`, `moments`, `splice`, starting with `CreateEnvironment`)
     * so cached Moments remain visible after senders delete them (toggleable via Settings -> Restart).
     */
    fun applyKeepDeletedMoments(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.KeepDeletedMoments,
    ): RelocationResult {
        val requiredIds = listOf(
            stringIds.getValue("deletedMoments"),
            stringIds.getValue("moments"),
            stringIds.getValue("splice"),
        )
        val candidates = doc.functionsNamed(stringIds.getValue(""))
            .map { doc.readFunctionMeta(it.index) }
            .filter { fn ->
                !fn.overflowed &&
                    fn.codeSize > 0 &&
                    doc.byteAt(fn.codeOffset) == OP_CREATE_ENVIRONMENT &&
                    HbcDecoder.containsAllStringRefs(doc, fn, requiredIds)
            }
        require(candidates.size == 2) {
            "Expected 2 History deletedMoments mutator functions, found ${candidates.size}."
        }

        val deletedMomentsId = stringIds.getValue("deletedMoments")
        val momentsId = stringIds.getValue("moments")
        val userId = stringIds.getValue("user")
        val authUserIdId = stringIds.getValue("authUserId")
        val deletedMsgUidsId = stringIds.getValue("deletedMessageUids")
        val configKeyId = stringIds.getValue(mutation.configKey)
        val sites = ArrayList<AppliedSite>(2)
        for ((idx, orig) in candidates.withIndex()) {
            require((orig.flags and FLAG_HAS_DEBUG_INFO) == 0) {
                "fn#${orig.index} (${mutation.label}) unexpectedly carries debug info."
            }
            val origCode = doc.copySlice(orig.codeOffset, orig.codeSize)
            val (draftEnvLevel, draftEnvSlot) = findDraftEnvLocation(origCode, deletedMomentsId)
            val newFrameSize = maxOf(orig.frameSize, 3 + CALL2_OUTGOING_SLOTS)
            require(newFrameSize <= MAX_SMALL_FRAME_SIZE) {
                "Guarded fn#${orig.index} (${mutation.label}) frameSize ($newFrameSize) exceeds SmallFuncHeader max."
            }
            val baseCache = maxOf(orig.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(origCode)) + 1
            val asm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = origCode.size + 240)
            val lblGuardActive = asm.createLabel("keepDelActive")
            val lblHaveMyUid = asm.createLabel("keepDelHaveUid")
            val lblBlockDelete = asm.createLabel("keepDelBlock")
            val lblOrig = asm.createLabel("keepDelOrig")

            RNFBConfigGuardRewriter.emitCachedConfigCheck(
                asm = asm,
                doc = doc,
                stringIds = stringIds,
                r0 = 0,
                r1 = 1,
                r2 = 2,
                configKeyId = configKeyId,
                onTrue = lblGuardActive,
                onFalse = lblOrig,
            )

            asm.bind(lblOrig)
            val prefixLen = asm.pc
            asm.emitRaw(origCode)

            // Guard active: allow deleting the user's OWN moments (`draft.moments[uid].user === authUserId`),
            // and suppress deletion only for friends' moments (or when authUserId is not yet published).
            asm.bind(lblGuardActive)
            asm.getGlobalObject(0)
            asm.loadConstString(1, authUserIdId)
            asm.getByVal(2, 0, 1) // r2 = globalThis.authUserId
            asm.jmpTrue(2, lblHaveMyUid)
            asm.loadConstString(3, deletedMsgUidsId)
            asm.getByVal(3, 0, 3) // r3 = globalThis.deletedMessageUids
            asm.jmpFalse(3, lblBlockDelete)
            asm.getByVal(2, 3, 1) // r2 = deletedMessageUids.authUserId
            asm.jmpFalse(2, lblBlockDelete)

            asm.bind(lblHaveMyUid)
            asm.loadParam(3, 1) // r3 = deletedUid
            asm.jmpFalse(3, lblBlockDelete)
            asm.getEnvironment(4, draftEnvLevel)
            asm.loadFromEnv(4, 4, draftEnvSlot) // r4 = draft
            asm.jmpFalse(4, lblBlockDelete)
            asm.getProp(dst = 4, obj = 4, keyScratchReg = 5, stringId = momentsId) // r4 = draft.moments
            asm.jmpFalse(4, lblBlockDelete)
            asm.getByVal(4, 4, 3) // r4 = draft.moments[deletedUid]
            asm.jmpFalse(4, lblBlockDelete)
            asm.getProp(dst = 4, obj = 4, keyScratchReg = 5, stringId = userId) // r4 = moment.user
            asm.jStrictEqual(4, 2, lblOrig) // Own moment -> run stock delete!

            asm.bind(lblBlockDelete)
            asm.loadConstOp(OP_LOAD_CONST_UNDEFINED, 0)
            asm.ret(0)

            val res = HbcRelocator.relocateSmallFunction(
                doc = doc,
                orig = orig,
                newCode = asm.finish(),
                newFrameSize = newFrameSize,
                newHighestReadCacheIndex = maxOf(orig.highestReadCacheIndex, asm.highestReadCacheIndex),
                siteLabel = "${mutation.label}#${idx + 1}",
                exceptionHandlerDelta = prefixLen,
            )
            sites.addAll(res.sites)
        }
        return RelocationResult(sites)
    }

    /** Dynamically extracts `(envLevel, draftSlot)` from `GetEnvironment` -> `LoadFromEnvironment` before `deletedMoments`. */
    private fun findDraftEnvLocation(code: ByteArray, deletedMomentsId: Int): Pair<Int, Int> {
        var pos = 0
        var lastEnvReg = -1
        var lastEnvLevel = 0
        var draftLevel = 0
        var draftSlot = 0
        var found = false
        while (pos < code.size) {
            val op = code[pos]
            val step = HbcOpcodes.stepInstruction(code, pos, code.size)
            if (op == OP_GET_ENVIRONMENT && pos + 2 < code.size) {
                lastEnvReg = code[pos + 1].toInt() and 0xff
                lastEnvLevel = code[pos + 2].toInt() and 0xff
            } else if (op == OP_LOAD_FROM_ENVIRONMENT && pos + 3 < code.size) {
                val envReg = code[pos + 2].toInt() and 0xff
                val slot = code[pos + 3].toInt() and 0xff
                if (envReg == lastEnvReg) {
                    draftLevel = lastEnvLevel
                    draftSlot = slot
                    found = true
                }
            } else if (op == OP_LOAD_FROM_ENVIRONMENT_L && pos + 4 < code.size) {
                val envReg = code[pos + 2].toInt() and 0xff
                val slot = HbcOpcodes.readU16Le(code, pos + 3)
                if (envReg == lastEnvReg) {
                    draftLevel = lastEnvLevel
                    draftSlot = slot
                    found = true
                }
            } else if (HbcDecoder.extractStringId(code, pos, code.size) == deletedMomentsId) {
                break
            }
            pos += step
        }
        return if (found) (draftLevel to draftSlot) else (0 to 0)
    }

    /**
     * Guards `androidAuthConfig()` so Locket always receives its bundled email-first auth JSON
     * even when Remote Config tries to switch the login screen to phone-only.
     */
    fun applyShowEmailLogin(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.ShowEmailLogin,
    ): RelocationResult {
        val orig = doc.readFunctionMeta(
            RNFBConfigGuardRewriter.findUniqueTarget(
                doc = doc,
                stringIds = stringIds,
                functionName = "androidAuthConfig",
                requiredStrings = listOf("android_auth_config"),
            ).index,
        )
        val (defaultConfigStrId, defaultConfigJson) = doc.findUniqueStringContaining(
            needle = "\"sign_in_auth_type_config\": \"email_primary_phone_secondary\"",
            label = "bundled android_auth_config default",
        )
        require(defaultConfigJson.contains("\"create_account_auth_type_config\": \"email\"")) {
            "Bundled android_auth_config string #$defaultConfigStrId does not advertise email sign-up."
        }

        return RNFBConfigGuardRewriter.guardFunctionBody(
            doc = doc,
            stringIds = stringIds,
            orig = orig,
            configKey = mutation.configKey,
            siteLabel = mutation.label,
        ) { asm ->
            asm.loadConstString(0, defaultConfigStrId)
            asm.ret(0)
        }
    }

    /**
     * Dynamically locates Locket's Gold theme entry inside the Hermes object-value buffer by
     * matching its exact `#FFD871` + `#FFFFFF` + `#FFD871` small-string sequence and repoints
     * both identity & accent slots to the chosen Locket palette color string ID.
     */
    fun applyCustomGoldColor(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.CustomGoldColor,
    ): RelocationResult {
        val targetHex = mutation.replacementHex.trim().uppercase()
        if (targetHex == STOCK_GOLD_HEX) {
            return RelocationResult(emptyList())
        }
        val goldId = stringIds.getValue(STOCK_GOLD_HEX)
        val whiteId = stringIds.getValue(STOCK_WHITE_HEX)
        val replacementId = stringIds.getValue(targetHex)
        require(goldId <= 0xFFFF && whiteId <= 0xFFFF && replacementId <= 0xFFFF) {
            "Gold palette color string IDs must fit in 16-bit Hermes small-string slots " +
                "(gold=$goldId, white=$whiteId, target=$replacementId)."
        }

        // Exact Hermes object-value buffer encoding for Gold theme palette entry:
        // [0x51, u16(goldId), 0x01, 0x53, u16(whiteId), u16(goldId), 0x09, 0x04]
        val pattern = byteArrayOf(
            0x51,
            (goldId and 0xFF).toByte(),
            ((goldId ushr 8) and 0xFF).toByte(),
            0x01,
            0x53,
            (whiteId and 0xFF).toByte(),
            ((whiteId ushr 8) and 0xFF).toByte(),
            (goldId and 0xFF).toByte(),
            ((goldId ushr 8) and 0xFF).toByte(),
            0x09,
            0x04,
        )

        val scanEnd = doc.origContentEnd - pattern.size
        var matchOffset = -1
        var matchCount = 0
        var off = 0
        while (off <= scanEnd) {
            if (doc.byteAt(off) == pattern[0]) {
                var ok = true
                for (k in 1 until pattern.size) {
                    if (doc.byteAt(off + k) != pattern[k]) {
                        ok = false
                        break
                    }
                }
                if (ok) {
                    matchCount++
                    matchOffset = off
                }
            }
            off++
        }
        require(matchCount == 1 && matchOffset >= 0) {
            "Expected 1 Gold theme palette entry in Hermes object-value buffer, found $matchCount."
        }

        doc.writeU16Le(matchOffset + 1, replacementId)
        doc.writeU16Le(matchOffset + 7, replacementId)
        return RelocationResult(
            listOf(
                AppliedSite(
                    label = mutation.label,
                    functionIndex = -1,
                    patchOffset = matchOffset,
                    byteCount = pattern.size,
                    register = -1,
                ),
            ),
        )
    }

    /**
     * Dynamically locates `Home`'s `minZoom < neutralZoom` render check and appends a compact
     * RNFBConfig-guarded trampoline so devices without an ultra-wide lens (`minZoom == neutralZoom`)
     * still render Locket's camera zoom pill whenever the feature is enabled.
     */
    fun applyAlwaysShowZoomButton(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.AlwaysShowZoomButton,
    ): RelocationResult {
        val homeRef = RNFBConfigGuardRewriter.findUniqueTarget(
            doc = doc,
            stringIds = stringIds,
            functionName = "Home",
            requiredStrings = listOf("useCameraDevice", "HomeCaptureStage", "minZoom", "neutralZoom"),
        )
        val fn = doc.readFunctionMeta(homeRef.index)
        require(!fn.overflowed && (fn.flags and FLAG_HAS_DEBUG_INFO) == 0) {
            "Home fn#${fn.index} uses unsupported header/debug flags for AlwaysShowZoomButton."
        }

        val origCode = doc.copySlice(fn.codeOffset, fn.codeSize)
        val excHandlers = HbcRelocator.readExceptionHandlers(doc, fn)
        val minZoomId = stringIds.getValue("minZoom")
        val neutralZoomId = stringIds.getValue("neutralZoom")
        val configKeyId = stringIds.getValue(mutation.configKey)

        // 1. Dynamically discover the register pair (rMin, rNeutral) loaded from the same camera device object.
        val minZoomByObj = HashMap<Int, MutableList<Int>>()
        val neutralZoomByObj = HashMap<Int, MutableList<Int>>()
        var pos = 0
        while (pos < origCode.size) {
            val step = HbcOpcodes.stepInstruction(origCode, pos, origCode.size)
            val get = HbcDecoder.decodeGetById(origCode, pos)
            if (get != null) {
                if (get.stringId == minZoomId) {
                    minZoomByObj.getOrPut(get.objReg) { ArrayList() }.add(get.dstReg)
                } else if (get.stringId == neutralZoomId) {
                    neutralZoomByObj.getOrPut(get.objReg) { ArrayList() }.add(get.dstReg)
                }
            }
            pos += step
        }
        val candidatePairs = HashSet<Pair<Int, Int>>()
        for ((objReg, minRegs) in minZoomByObj) {
            val neuRegs = neutralZoomByObj[objReg] ?: continue
            for (mr in minRegs) {
                for (nr in neuRegs) {
                    candidatePairs.add(mr to nr)
                }
            }
        }
        require(candidatePairs.isNotEmpty()) {
            "Could not locate paired device.minZoom / device.neutralZoom reads in Home fn#${fn.index}."
        }

        // 2. Find the unique `Less dst, rMin, rNeutral` instruction in Home.
        var lessPc = -1
        var dstReg = -1
        var lessMatches = 0
        pos = 0
        while (pos < origCode.size) {
            val step = HbcOpcodes.stepInstruction(origCode, pos, origCode.size)
            if (origCode[pos] == OP_LESS && step == 4) {
                val dst = origCode[pos + 1].toInt() and 0xFF
                val lhs = origCode[pos + 2].toInt() and 0xFF
                val rhs = origCode[pos + 3].toInt() and 0xFF
                if ((lhs to rhs) in candidatePairs) {
                    lessMatches++
                    lessPc = pos
                    dstReg = dst
                }
            }
            pos += step
        }
        require(lessMatches == 1 && lessPc >= 0 && dstReg >= 0) {
            "Expected 1 `Less dst, minZoom, neutralZoom` in Home fn#${fn.index}, found $lessMatches."
        }

        val insertOff = lessPc + 4
        val (s0, s1, s2) = MomentSaveShareRewriter.findDeadLowRegisters(
            code = origCode,
            atPc = insertOff,
            frameSize = fn.frameSize,
            exclude = setOf(dstReg),
            count = 3,
            exceptionHandlers = excHandlers,
        )

        val jumpStub = byteArrayOf(OP_JMP_LONG, 0, 0, 0, 0)
        val insertion = HbcRelocator.insertAndAdjustJumpsWithMap(
            origCode = origCode,
            insertOff = insertOff,
            insertedBlock = jumpStub,
            label = "${mutation.label}:Home",
        )
        val body = insertion.code
        val stubOff = insertion.insertedAtPc
        val trampolineOff = body.size
        HbcOpcodes.writeU32Le(body, stubOff + 1, (trampolineOff - stubOff).toLong() and 0xFFFFFFFFL)
        val resumePc = insertion.origToNewPc.getValue(insertOff)

        val baseCache = maxOf(fn.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(body)) + 1
        val asm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = body.size + 180)
        asm.emitRaw(body)

        val lblForceTrue = asm.createLabel("zoomShowTrue")
        val lblResume = asm.createLabel("zoomShowResume")

        // Fast skip if camera already has an ultra-wide lens (`dstReg === true`).
        asm.jmpTrue(dstReg, lblResume)

        RNFBConfigGuardRewriter.emitCachedConfigCheck(
            asm = asm,
            doc = doc,
            stringIds = stringIds,
            r0 = s0,
            r1 = s1,
            r2 = s2,
            configKeyId = configKeyId,
            onTrue = lblForceTrue,
            onFalse = lblResume,
        )

        asm.bind(lblForceTrue)
        asm.loadConstOp(OP_LOAD_CONST_TRUE, dstReg)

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
            siteLabel = "${mutation.label}:Home",
            exceptionHandlerMap = insertion.origToNewPc,
        )
    }
}
