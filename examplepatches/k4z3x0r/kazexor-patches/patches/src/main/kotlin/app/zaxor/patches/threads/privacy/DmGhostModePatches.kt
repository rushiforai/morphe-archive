/*
 * Copyright 2026 KazeXor Patches contributors (Threads X0R)
 * Licensed under GPL-3.0.
 */
package app.zaxor.patches.threads.privacy

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.string
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.threads.compat.AppCompatibilities
import app.zaxor.patches.threads.misc.extension.EXTENSION_PACKAGE
import app.zaxor.patches.threads.misc.extension.enableStatus
import app.zaxor.patches.threads.misc.extension.parameterRegister
import app.zaxor.patches.threads.misc.extension.parameterRegisterNumber
import app.zaxor.patches.threads.misc.extension.requireLocals
import app.zaxor.patches.threads.misc.extension.requireStatusMethod
import app.zaxor.patches.threads.misc.extension.threadsExtensionPatch
import app.zaxor.patches.threads.misc.settings.EXTENSION_ROOT
import app.zaxor.patches.threads.misc.settings.settingsPatch
import app.zaxor.patches.threads.util.findMutableMethodOf
import app.zaxor.patches.threads.util.getReference
import app.zaxor.patches.threads.util.singleOrPatchException
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.SwitchPayload
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val DM_GHOST = "$EXTENSION_PACKAGE/privacy/DmGhostMode;"
private const val TYPING_PATCH = "DM ghost mode — Hide typing indicator"
private const val READ_PATCH = "DM ghost mode — Hide read receipts"

internal object PublishTypingIndicatorFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(
        string("BcnPublishTypingIndicatorEventMutation"),
        string("slide_publish_typing_indicator_event_mutation"),
    ),
)

internal object MarkThreadSeenLegacyFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(string("mark_thread_seen-")),
)

internal object MarkThreadReadChatRepoFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Ljava/lang/String;"),
    filters = listOf(string("mark_thread_read-")),
)

internal object MarkUserActiveProcessorFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(string("BcnMarkUserActiveInThreadProcessor")),
)

internal object MarkThreadReadCoroutineFingerprint : Fingerprint(
    name = "invokeSuspend",
    returnType = "Ljava/lang/Object;",
    filters = listOf(string("BcnMarkThreadReadMutationProcessor")),
)

@Suppress("unused")
val dmHideTypingPatch = bytecodePatch(
    name = TYPING_PATCH,
    description = "Suppresses outgoing DM typing indicator mutations so contacts never see when you are typing. " +
        "Starts off. Turn it on in Threads X0R settings > Privacy.",
    default = true,
) {
    category("Privacy")
    dependsOn(settingsPatch)
    dependsOn(threadsExtensionPatch)
    compatibleWith(*AppCompatibilities.threads())

    execute {
        requireStatusMethod("dmHideTyping")
        val method = PublishTypingIndicatorFingerprint.method
        method.injectVoidGuard(TYPING_PATCH, "$DM_GHOST->blockTypingIndicator()Z")
        enableStatus("dmHideTyping")
    }
}

@Suppress("unused")
val dmHideReadReceiptsPatch = bytecodePatch(
    name = READ_PATCH,
    description = "Suppresses Slide DM read receipts, active-in-thread presence beacons, and Direct mark-thread-seen " +
        "requests so messages remain unread to senders. Starts off. Turn it on in Threads X0R settings > Privacy.",
    default = true,
) {
    category("Privacy")
    dependsOn(settingsPatch)
    dependsOn(threadsExtensionPatch)
    compatibleWith(*AppCompatibilities.threads())

    execute {
        requireStatusMethod("dmHideReadReceipts")

        // 1. Direct legacy mark-seen static void entry
        val legacySeen = MarkThreadSeenLegacyFingerprint.method
        // 2. ChatRepository mark_thread_read- entry (stops read receipts before mutation enqueue)
        val chatRepoMarkRead = MarkThreadReadChatRepoFingerprint.method
        // 3. Slide active-in-thread processor void entry (completes SendMutation callback cleanly)
        val activeProc = MarkUserActiveProcessorFingerprint.method
        // 4. Slide BcnMarkThreadReadMutationProcessor void entry (completes SendMutation callback cleanly)
        val slideReadProc = findSlideMarkReadProcessor()

        legacySeen.injectVoidGuard(READ_PATCH, "$DM_GHOST->blockReadReceipt()Z")
        chatRepoMarkRead.injectVoidGuard(READ_PATCH, "$DM_GHOST->blockReadReceipt()Z")
        activeProc.injectSlideMutationGuard(READ_PATCH, "$DM_GHOST->blockReadReceipt()Z")
        slideReadProc.injectSlideMutationGuard(READ_PATCH, "$DM_GHOST->blockReadReceipt()Z")

        enableStatus("dmHideReadReceipts")
    }
}

private fun MutableMethod.injectVoidGuard(patch: String, checkDescriptor: String) {
    requireLocals(patch, 1)
    addInstructionsWithLabels(
        0,
        """
            invoke-static { }, $checkDescriptor
            move-result v0
            if-eqz v0, :proceed
            return-void
        """,
        ExternalLabel("proceed", getInstruction(0)),
    )
}

/**
 * Blocks a Slide/Direct mutation processor (`EjH(Config, Callback, Mutation)`) AND invokes the
 * completion callback parameter with `null` (success / no error) before returning, so Meta's
 * `SendMutationManager` immediately retires the blocked mutation without hanging or retrying.
 */
private fun MutableMethod.injectSlideMutationGuard(patch: String, checkDescriptor: String) {
    val insns = implementation?.instructions?.toList()
        ?: throw PatchException("$patch: $definingClass->$name has no body")

    // Map each parameter register number -> parameter index for reference-typed params.
    val paramRegToIdx = parameterTypes.indices
        .filter { parameterTypes[it].toString().startsWith("L") }
        .associateBy { parameterRegisterNumber(it) }

    // Locate the unique invoke-interface(callbackParam, errorArg)V completion call inside EjH.
    val cbCalls = insns.mapNotNull { ins ->
        if (ins.opcode != Opcode.INVOKE_INTERFACE && ins.opcode != Opcode.INVOKE_INTERFACE_RANGE) return@mapNotNull null
        val ref = ins.getReference<MethodReference>() ?: return@mapNotNull null
        if (ref.returnType != "V" || ref.parameterTypes.size != 1) return@mapNotNull null
        if (!ref.parameterTypes[0].toString().startsWith("L")) return@mapNotNull null
        val receiver = when (ins) {
            is FiveRegisterInstruction -> ins.registerC
            is RegisterRangeInstruction -> ins.startRegister
            else -> return@mapNotNull null
        }
        val paramIdx = paramRegToIdx[receiver] ?: return@mapNotNull null
        if (parameterTypes[paramIdx].toString() != ref.definingClass) return@mapNotNull null
        paramIdx to ref
    }.distinctBy { "${it.first}:${it.second}" }

    if (cbCalls.size != 1) {
        // Fallback safety: if signature changed unexpectedly, still fail fast rather than corrupting queue.
        throw PatchException(
            "$patch: expected 1 Slide completion callback call in $definingClass->$name, found ${cbCalls.size}",
        )
    }

    val (cbParamIdx, cbRef) = cbCalls.single()
    val cbReg = parameterRegister(cbParamIdx)
    requireLocals(patch, 2)
    addInstructionsWithLabels(
        0,
        """
            invoke-static { }, $checkDescriptor
            move-result v0
            if-eqz v0, :proceed
            move-object/16 v1, $cbReg
            if-eqz v1, :ret
            const/4 v0, 0x0
            invoke-interface { v1, v0 }, $cbRef
            :ret
            return-void
        """,
        ExternalLabel("proceed", getInstruction(0)),
    )
}

/**
 * Resolves the void processor method that spawns the BcnMarkThreadReadMutationProcessor coroutine:
 * finds the packed/sparse switch arm key `k` inside invokeSuspend containing the processor string,
 * then finds the unique void method outside the extension constructing that coroutine class with
 * `$t == k` loaded into the exact `I` argument register passed to `<init>`.
 */
private fun BytecodePatchContext.findSlideMarkReadProcessor(): MutableMethod {
    val coroutineMethod = MarkThreadReadCoroutineFingerprint.method
    val coroutineClass = coroutineMethod.definingClass
    val switchKey = coroutineMethod.findSwitchKeyForString("BcnMarkThreadReadMutationProcessor")
        ?: throw PatchException("$READ_PATCH: could not map switch arm for BcnMarkThreadReadMutationProcessor in $coroutineClass")

    val matches = mutableListOf<Method>()
    classDefForEach { cd ->
        if (cd.type.startsWith(EXTENSION_ROOT) || cd.type == coroutineClass) return@classDefForEach
        for (m in cd.methods) {
            if (m.returnType != "V" || m.implementation == null) continue
            val insns = m.implementation!!.instructions.toList()
            for (i in insns.indices) {
                val ins = insns[i]
                val ref = ins.getReference<MethodReference>() ?: continue
                if (ref.definingClass != coroutineClass || ref.name != "<init>") continue
                val intParamIndex = ref.parameterTypes.indexOfLast { it.toString() == "I" }
                if (intParamIndex < 0) continue

                // Compute exact argument register passed for the `$t` int parameter.
                val argSlot = 1 + ref.parameterTypes.take(intParamIndex).sumOf {
                    if (it.toString() == "J" || it.toString() == "D") 2 else 1
                }
                val switchKeyReg = when (ins) {
                    is FiveRegisterInstruction -> when (argSlot) {
                        0 -> ins.registerC
                        1 -> ins.registerD
                        2 -> ins.registerE
                        3 -> ins.registerF
                        4 -> ins.registerG
                        else -> -1
                    }
                    is RegisterRangeInstruction -> ins.startRegister + argSlot
                    else -> -1
                }
                if (switchKeyReg < 0) continue

                // Trace backward to the last write of switchKeyReg before `<init>`.
                val windowStart = maxOf(0, i - 16)
                val lastWrite = (i - 1 downTo windowStart).firstOrNull { idx ->
                    val w = insns[idx]
                    w.opcode.setsRegister() && (w as? OneRegisterInstruction)?.registerA == switchKeyReg
                }
                if (lastWrite != null && (insns[lastWrite] as? NarrowLiteralInstruction)?.narrowLiteral == switchKey) {
                    matches += m
                    break
                }
            }
        }
    }
    val chosen = matches.singleOrPatchException(
        "$READ_PATCH: void processor spawning $coroutineClass with switch key $switchKey",
    )
    return mutableClassDefBy(chosen.definingClass).findMutableMethodOf(chosen)
}

private fun Method.findSwitchKeyForString(needle: String): Int? {
    val insns = implementation?.instructions?.toList() ?: return null
    val offsets = IntArray(insns.size)
    var cur = 0
    for (i in insns.indices) {
        offsets[i] = cur
        cur += insns[i].codeUnits
    }
    val offsetToIdx = HashMap<Int, Int>(insns.size * 2)
    for (i in insns.indices) offsetToIdx[offsets[i]] = i

    val arms = mutableListOf<Pair<Int, Int>>() // (codeOffset, switchKey)
    for (i in insns.indices) {
        val op = insns[i].opcode
        if (op == Opcode.PACKED_SWITCH || op == Opcode.SPARSE_SWITCH) {
            val swOff = offsets[i]
            val payloadIdx = offsetToIdx[swOff + (insns[i] as OffsetInstruction).codeOffset] ?: continue
            val payload = insns[payloadIdx] as? SwitchPayload ?: continue
            for (el in payload.switchElements) {
                arms += (swOff + el.offset) to el.key
            }
        }
    }
    if (arms.isEmpty()) return null
    arms.sortBy { it.first }

    val hitIdx = insns.indexOfFirst {
        (it.opcode == Opcode.CONST_STRING || it.opcode == Opcode.CONST_STRING_JUMBO) &&
            it.getReference<StringReference>()?.string == needle
    }
    if (hitIdx < 0) return null
    val hitOff = offsets[hitIdx]
    return arms.lastOrNull { it.first <= hitOff }?.second
}
