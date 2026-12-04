// patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/shared/hermes/ChatGhostRewriter.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Suppress 1-on-1 DM and Group Chat read-receipt RPCs while clearing local badges

package io.github.ryuuseiakira.locket.patches.shared.hermes

import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcDocument.Companion.FLAG_HAS_DEBUG_INFO
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_GET_ENVIRONMENT
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_JMP_LONG
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_CONST_UNDEFINED
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_RESUME_GENERATOR

/**
 * Guards both messaging stacks in Locket `1.247.1` behind `RNFBConfigModule[configKey]`:
 *
 * 1. **1-on-1 DMs (`ConversationScreen` effect `t7`, `fn#55458`)**: returns `undefined` before
 *    `markAsRead({ conversation_uid })` when active.
 * 2. **Group Chats (`createGroupsClient` generator `fn#44567`)**: skips the remote
 *    `groupChatOp({ type: "markAsRead", group_id, timestamp })` RPC and jumps directly to local
 *    SQLite `storage.setLastRead(group_id, timestamp)` so your local unread badge clears while
 *    other group members never receive your read receipt.
 */
internal object ChatGhostRewriter {

    fun applyGuardChatReadReceipts(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.GuardChatReadReceipts,
    ): RelocationResult {
        val sites = ArrayList<AppliedSite>(2)
        val configKeyId = stringIds.getValue(mutation.configKey)

        // 1. 1-on-1 DM ConversationScreen markAsRead effect (`t7`, fn#55458).
        val dmEffectFn = RNFBConfigGuardRewriter.findUniqueTarget(
            doc = doc,
            stringIds = stringIds,
            functionName = "t7",
            requiredStrings = listOf("active", "markAsRead", "conversation_uid"),
        )
        sites.addAll(
            RNFBConfigGuardRewriter.guardFunctionBody(
                doc = doc,
                stringIds = stringIds,
                orig = dmEffectFn,
                configKey = mutation.configKey,
                siteLabel = "${mutation.label}:dmMarkAsRead",
            ) { asm ->
                asm.loadConstOp(OP_LOAD_CONST_UNDEFINED, 0)
                asm.ret(0)
            }.sites,
        )

        // 2. Group chat markAsRead generator (fn#44567): skip remote groupChatOp, preserve local setLastRead.
        val groupFn = RNFBConfigGuardRewriter.findUniqueTarget(
            doc = doc,
            stringIds = stringIds,
            functionName = "?anon_0_",
            requiredStrings = listOf("groupChatOp", "markAsRead", "group_id", "setLastRead"),
        )
        require(!groupFn.overflowed && (groupFn.flags and FLAG_HAS_DEBUG_INFO) == 0) {
            "Group markAsRead fn#${groupFn.index} uses unsupported header/debug flags."
        }
        val origCode = doc.copySlice(groupFn.codeOffset, groupFn.codeSize)
        val setLastReadId = stringIds.getValue("setLastRead")

        // Find insertOff immediately after the opening `ResumeGenerator; JmpTrue[Long]` prologue,
        // and locate the `GetEnvironment` block that calls `storage.setLastRead(group_id, timestamp)`.
        var insertOff = -1
        var localSetLastReadOff = -1
        var undefinedReg = -1
        var pos = 0
        var lastGetEnvOff = -1
        while (pos < origCode.size) {
            val op = origCode[pos]
            val step = HbcOpcodes.stepInstruction(origCode, pos, origCode.size)
            if (op == OP_RESUME_GENERATOR && insertOff < 0) {
                val jmpPos = pos + step
                val jmp = HbcDecoder.decodeJump(origCode, jmpPos, origCode.size)
                require(jmp != null) { "Expected jump after ResumeGenerator in fn#${groupFn.index}." }
                insertOff = jmpPos + jmp.len
            }
            if (op == OP_GET_ENVIRONMENT) {
                lastGetEnvOff = pos
            }
            if (op == OP_LOAD_CONST_UNDEFINED && undefinedReg < 0 && pos >= insertOff) {
                undefinedReg = origCode[pos + 1].toInt() and 0xff
            }
            if (HbcDecoder.extractStringId(origCode, pos, origCode.size) == setLastReadId) {
                require(lastGetEnvOff > insertOff) {
                    "Expected GetEnvironment before setLastRead in fn#${groupFn.index}."
                }
                localSetLastReadOff = lastGetEnvOff
                break
            }
            pos += step
        }
        require(insertOff >= 0 && localSetLastReadOff > insertOff && undefinedReg >= 0) {
            "Could not locate groupChatOp/setLastRead split in fn#${groupFn.index} " +
                "(insertOff=$insertOff, localOff=$localSetLastReadOff, undefReg=$undefinedReg)."
        }

        // At insertOff, only the loaded params (r6=group_id, r7=timestamp) are live; r0..r2 are dead.
        val scratch = MomentSaveShareRewriter.findDeadLowRegisters(
            code = origCode,
            atPc = insertOff,
            frameSize = groupFn.frameSize,
            exclude = emptySet(),
            count = 3,
            exceptionHandlers = HbcRelocator.readExceptionHandlers(doc, groupFn),
        )
        val (s0, s1, s2) = scratch

        val jumpStub = byteArrayOf(OP_JMP_LONG, 0, 0, 0, 0)
        val insertion = HbcRelocator.insertAndAdjustJumpsWithMap(origCode, insertOff, jumpStub, "groupMarkAsRead")
        val body = insertion.code
        val stubOff = insertion.insertedAtPc
        val trampolineOff = body.size
        HbcOpcodes.writeU32Le(body, stubOff + 1, (trampolineOff - stubOff).toLong() and 0xffffffffL)

        val origRpcPc = insertion.origToNewPc.getValue(insertOff)
        val localOnlyPc = insertion.origToNewPc.getValue(localSetLastReadOff)

        val baseCache = maxOf(groupFn.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(origCode)) + 1
        val asm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = body.size + 140)
        asm.emitRaw(body)

        val lblSkipRpc = asm.createLabel("skipGroupRpc")
        val lblRunRpc = asm.createLabel("runGroupRpc")
        RNFBConfigGuardRewriter.emitCachedConfigCheck(
            asm = asm,
            doc = doc,
            stringIds = stringIds,
            r0 = s0,
            r1 = s1,
            r2 = s2,
            configKeyId = configKeyId,
            onTrue = lblSkipRpc,
            onFalse = lblRunRpc,
        )

        asm.bind(lblSkipRpc)
        // Downstream `Call1 r3, r3, r4` and `Ret r4` expect the undefined register populated by the skipped block.
        asm.loadConstOp(OP_LOAD_CONST_UNDEFINED, undefinedReg)
        val jmpLocalOff = asm.pc
        asm.emitByte(OP_JMP_LONG)
        asm.emitI32Le(localOnlyPc - jmpLocalOff)

        asm.bind(lblRunRpc)
        val jmpOrigOff = asm.pc
        asm.emitByte(OP_JMP_LONG)
        asm.emitI32Le(origRpcPc - jmpOrigOff)

        sites.addAll(
            HbcRelocator.relocateSmallFunction(
                doc = doc,
                orig = groupFn,
                newCode = asm.finish(),
                newFrameSize = groupFn.frameSize,
                newHighestReadCacheIndex = maxOf(groupFn.highestReadCacheIndex, asm.highestReadCacheIndex),
                siteLabel = "${mutation.label}:groupMarkAsRead",
                exceptionHandlerMap = insertion.origToNewPc,
            ).sites,
        )

        return RelocationResult(sites)
    }
}
