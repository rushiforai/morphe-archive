// patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/shared/hermes/SettingsMenuRewriter.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Injects "Akira Patches" cell into AccountManagementSheet

package io.github.ryuuseiakira.locket.patches.shared.hermes

import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcDocument.Companion.FLAG_HAS_DEBUG_INFO
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcDocument.Companion.FLAG_HAS_EXCEPTION_HANDLER
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.CALL_HEADER_SLOTS
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_CALL1
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_CALL3
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_DEFINE_OWN_BY_INDEX
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_JMP_FALSE
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_JMP_FALSE_LONG
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_MOV
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_NEW_ARRAY
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_PUT_BY_VAL

internal object SettingsMenuRewriter {

    internal val SETTINGS_TITLE_CANDIDATES = listOf(
        "build-outline",
        "flame-outline",
        "flask-outline",
        "forum-outline",
        "moped-outline",
        "mouse-outline",
        "movie-outline",
    )

    val SETTINGS_URL_CANDIDATES = listOf(
        "credit-card-wireless-outline",
    )

    fun applyInjectSettingsRow(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.InjectSettingsRowInAccountManagementSheet,
    ): RelocationResult {
        val amsCandidates = doc.functionsNamed(stringIds.getValue("AccountManagementSheet"))
        require(amsCandidates.size == 1) {
            "Expected 1 AccountManagementSheet function, found ${amsCandidates.size}."
        }
        val fn = amsCandidates.single()
        require(!fn.overflowed) { "AccountManagementSheet unexpectedly uses overflowed header." }
        require((fn.flags and FLAG_HAS_EXCEPTION_HANDLER) == 0) {
            "AccountManagementSheet unexpectedly carries exception handlers."
        }
        require((fn.flags and FLAG_HAS_DEBUG_INFO) == 0) {
            "AccountManagementSheet unexpectedly carries debug info."
        }

        val code = doc.copySlice(fn.codeOffset, fn.codeSize)
        val activityIndId = stringIds.getValue("ActivityIndicator")
        val betaFnStrId = stringIds.getValue("betaFeaturesEnabled")
        val jsxId = stringIds.getValue("jsx")
        val cellId = stringIds.getValue("Cell")
        val drawableId = stringIds.getValue("LocketVectorDrawable")
        val giftIconId = stringIds.getValue("giftIcon")
        val icSettingsId = stringIds.getValue("ic_settings")
        val resourceNameId = stringIds.getValue("resourceName")
        val styleId = stringIds.getValue("style")
        val iconPropId = stringIds.getValue("icon")
        val titlePropId = stringIds.getValue("title")
        val onPressPropId = stringIds.getValue("onPress")
        val linkingId = stringIds.getValue("Linking")
        val openUrlId = stringIds.getValue("openURL")
        val bindId = stringIds.getValue("bind")
        val titleStrId = stringIds.getValue(mutation.rowTitle)
        val urlStrId = stringIds.getValue(mutation.deepLinkUrl)

        // 1. Resolve react-native env slot from LoadFromEnv + GetById("ActivityIndicator").
        var rnSlot = -1
        var rnEnvReg = -1
        var pos = 0
        while (pos < code.size) {
            val env = HbcDecoder.decodeLoadFromEnvironment(code, pos)
            if (env != null) {
                val g = HbcDecoder.decodeGetById(code, pos + env.len)
                if (g != null && g.objReg == env.dstReg && g.stringId == activityIndId) {
                    rnSlot = env.slot
                    rnEnvReg = env.envReg
                    break
                }
            }
            pos += HbcOpcodes.stepInstruction(code, pos, code.size)
        }
        require(rnSlot >= 0) { "Unable to locate react-native environment slot in AccountManagementSheet." }

        // 2. Locate betaFeaturesEnabled check + JmpFalse block.
        var betaBlockStart = -1
        var betaBlockEnd = -1
        pos = 0
        while (pos < code.size) {
            val env = HbcDecoder.decodeLoadFromEnvironment(code, pos)
            if (env != null) {
                val pGet = pos + env.len
                val get = HbcDecoder.decodeGetById(code, pGet)
                if (get != null && get.objReg == env.dstReg && get.stringId == betaFnStrId) {
                    val pCall = pGet + get.len
                    val call = HbcDecoder.decodeCall(code, pCall)
                    if (call != null && code[pCall] == OP_CALL1 && call.calleeReg == get.dstReg) {
                        val pJmp = pCall + call.len
                        val jmp = HbcDecoder.decodeJump(code, pJmp)
                        if (jmp != null && (code[pJmp] == OP_JMP_FALSE || code[pJmp] == OP_JMP_FALSE_LONG)) {
                            betaBlockStart = pJmp + jmp.len
                            betaBlockEnd = jmp.targetRelPc
                            break
                        }
                    }
                }
            }
            pos += HbcOpcodes.stepInstruction(code, pos, code.size)
        }
        require(betaBlockStart in 0 until betaBlockEnd && betaBlockEnd <= code.size) {
            "Unable to locate betaFeaturesEnabled Cell block in AccountManagementSheet."
        }

        // 3. Extract JSX, Cell, LocketVectorDrawable, giftIcon slots, rUndef, rBetaOut inside beta block.
        var slotJsx = -1
        var slotCell = -1
        var slotDrawable = -1
        var slotGiftIcon = -1
        var rEnvBase = rnEnvReg
        var rUndef = -1
        var rBetaOut = -1
        val betaScratchRegs = LinkedHashSet<Int>()

        pos = betaBlockStart
        var lastEnv: LoadEnvMatch? = null
        while (pos < betaBlockEnd) {
            val insLen = HbcOpcodes.stepInstruction(code, pos, betaBlockEnd)
            val access = HbcOpcodes.instructionRegAccess(code, pos, betaBlockEnd)
            for (w in access.writes) betaScratchRegs.add(w)
            val env = HbcDecoder.decodeLoadFromEnvironment(code, pos, betaBlockEnd)
            if (env != null) {
                rEnvBase = env.envReg
                lastEnv = env
                pos += env.len
                continue
            }
            val get = HbcDecoder.decodeGetById(code, pos, betaBlockEnd)
            if (get != null && lastEnv != null && get.objReg == lastEnv.dstReg) {
                when (get.stringId) {
                    jsxId -> if (slotJsx < 0) slotJsx = lastEnv.slot
                    cellId -> if (slotCell < 0) slotCell = lastEnv.slot
                    drawableId -> if (slotDrawable < 0) slotDrawable = lastEnv.slot
                    giftIconId -> if (slotGiftIcon < 0) slotGiftIcon = lastEnv.slot
                }
                lastEnv = null
                pos += get.len
                continue
            }
            lastEnv = null
            val call = HbcDecoder.decodeCall(code, pos, betaBlockEnd)
            if (call != null && code[pos] == OP_CALL3 && pos + call.len == betaBlockEnd) {
                rUndef = call.argRegs[0]
                rBetaOut = call.dstReg
            }
            pos += insLen
        }
        require(slotJsx >= 0 && slotCell >= 0 && slotDrawable >= 0 && slotGiftIcon >= 0 && rUndef >= 0 && rBetaOut >= 0) {
            "Missing JSX/Cell/Icon anchors in AccountManagementSheet betaFeaturesEnabled block " +
                "(jsx=$slotJsx, cell=$slotCell, drawable=$slotDrawable, gift=$slotGiftIcon, rUndef=$rUndef, rBetaOut=$rBetaOut)."
        }

        // 4. Find memo store after betaBlockEnd: PutByVal(rMemoArr, rSlotReg, rBetaOut); Mov(rMemoTarget, rBetaOut).
        var rMemoArr = -1
        var rSlotReg = -1
        var rMemoTarget = -1
        var insertOff = -1

        pos = betaBlockEnd
        var scanSteps = 0
        while (pos < code.size && scanSteps < 16) {
            if (code[pos] == OP_PUT_BY_VAL &&
                pos + 7 <= code.size &&
                (code[pos + 3].toInt() and 0xff) == rBetaOut &&
                code[pos + 4] == OP_MOV &&
                (code[pos + 6].toInt() and 0xff) == rBetaOut
            ) {
                rMemoArr = code[pos + 1].toInt() and 0xff
                rSlotReg = code[pos + 2].toInt() and 0xff
                rMemoTarget = code[pos + 5].toInt() and 0xff
                insertOff = pos + 7
                break
            }
            pos += HbcOpcodes.stepInstruction(code, pos, code.size)
            scanSteps++
        }
        require(insertOff > 0) {
            "Unable to locate memoization PutByVal/Mov after betaFeaturesEnabled block in AccountManagementSheet."
        }

        // 5. Select 7 dead scratch registers strictly below Call3's outgoing frame (`frameSize - 9`).
        val safeCall3Limit = (fn.frameSize - (CALL_HEADER_SLOTS + 3)).coerceAtLeast(0)
        val excluded = setOf(rEnvBase, rUndef, rMemoArr, rSlotReg, rMemoTarget, rBetaOut)
        val deadRegs = ArrayList<Int>(7)
        val candidatePool = betaScratchRegs.filter { it < safeCall3Limit && it !in excluded } +
            ((safeCall3Limit - 1) downTo 0).filter { it !in excluded }
        for (cand in candidatePool.distinct()) {
            if (!HbcDecoder.canReadBeforeWrite(code, listOf(insertOff), cand, fn.frameSize)) {
                deadRegs.add(cand)
                if (deadRegs.size == 7) break
            }
        }
        require(deadRegs.size == 7) {
            "Unable to allocate 7 dead scratch registers below $safeCall3Limit in AccountManagementSheet at +$insertOff."
        }
        val (rProps, rJsxFn, rComp, rIcon, rTmp1, rTmp2, rTmp3) = deadRegs

        val baseCache = maxOf(fn.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(code)) + 1
        val asm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = 192)

        // Build icon: jsx(LocketVectorDrawable, { resourceName: "ic_settings", style: giftIcon })
        asm.loadFromEnv(rTmp1, rEnvBase, slotJsx)
        asm.getById(rJsxFn, rTmp1, jsxId)
        asm.loadFromEnv(rTmp1, rEnvBase, slotDrawable)
        asm.getById(rComp, rTmp1, drawableId)
        asm.newObject(rProps)
        asm.loadConstString(rTmp1, icSettingsId)
        asm.putNewOwnById(rProps, rTmp1, resourceNameId)
        asm.loadFromEnv(rTmp1, rEnvBase, slotGiftIcon)
        asm.getById(rTmp1, rTmp1, giftIconId)
        asm.putNewOwnById(rProps, rTmp1, styleId)
        asm.call3(dst = rIcon, callee = rJsxFn, thisArg = rUndef, arg0 = rComp, arg1 = rProps)

        // Build onPress: Linking.openURL.bind(Linking, url)
        asm.loadFromEnv(rTmp1, rEnvBase, rnSlot)
        asm.getById(rTmp1, rTmp1, linkingId)
        asm.getById(rTmp2, rTmp1, openUrlId)
        asm.getById(rComp, rTmp2, bindId)
        asm.loadConstString(rTmp3, urlStrId)
        asm.call3(dst = rTmp1, callee = rComp, thisArg = rTmp2, arg0 = rTmp1, arg1 = rTmp3)

        // Build patchesRow: jsx(Cell, { title, onPress, icon })
        asm.newObject(rProps)
        asm.loadConstString(rTmp2, titleStrId)
        asm.putNewOwnById(rProps, rTmp2, titlePropId)
        asm.putNewOwnById(rProps, rTmp1, onPressPropId)
        asm.putNewOwnById(rProps, rIcon, iconPropId)
        asm.loadFromEnv(rTmp1, rEnvBase, slotCell)
        asm.getById(rComp, rTmp1, cellId)
        asm.call3(dst = rTmp1, callee = rJsxFn, thisArg = rUndef, arg0 = rComp, arg1 = rProps)

        // Replace row value with [betaRow, patchesRow] in memo slot and target register.
        asm.emitByte(OP_NEW_ARRAY); asm.emitByte(rProps); asm.emitU16Le(2)
        asm.emitByte(OP_DEFINE_OWN_BY_INDEX); asm.emitByte(rProps); asm.emitByte(rBetaOut); asm.emitByte(0)
        asm.emitByte(OP_DEFINE_OWN_BY_INDEX); asm.emitByte(rProps); asm.emitByte(rTmp1); asm.emitByte(1)
        asm.putByVal(rMemoArr, rSlotReg, rProps)
        asm.mov(rMemoTarget, rProps)

        val inserted = HbcRelocator.insertAndAdjustJumpsWithMap(
            origCode = code,
            insertOff = insertOff,
            insertedBlock = asm.finish(),
            label = "AccountManagementSheet",
        )

        return HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = fn,
            newCode = inserted.code,
            newFrameSize = fn.frameSize,
            newHighestReadCacheIndex = maxOf(fn.highestReadCacheIndex, asm.highestReadCacheIndex),
            siteLabel = mutation.label,
            exceptionHandlerMap = inserted.origToNewPc,
            exceptionHandlerEndMap = inserted.origEndToNewPc,
        )
    }

    private operator fun <T> List<T>.component6(): T = this[5]
    private operator fun <T> List<T>.component7(): T = this[6]
}
