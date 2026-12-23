/*
 * Copyright 2026 HushTumblr contributors
 * https://github.com/SysAdminDoc/HushTumblr
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.tumblr.timeline

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableField.Companion.toMutable
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patches.tumblr.lookup.instructionList
import app.morphe.patches.tumblr.lookup.isStatic
import app.morphe.patches.tumblr.lookup.methodRef
import app.morphe.patches.tumblr.lookup.moshiReader
import app.morphe.patches.tumblr.lookup.mutableOf
import app.morphe.patches.tumblr.lookup.only
import app.morphe.patches.tumblr.lookup.requireShape
import app.morphe.patches.tumblr.lookup.stringRef
import app.morphe.patches.tumblr.misc.extension.freeLocalsAt
import app.morphe.patches.tumblr.misc.extension.tumblrExtensionPatch
import app.morphe.util.ControlFlow
import app.morphe.util.addInstructionsAtControlFlowLabel
import app.morphe.util.namedRegisters
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.SwitchPayload
import com.android.tools.smali.dexlib2.iface.instruction.ThreeRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableField
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

private const val PATCH = "Post JSON presence"
private const val ADAPTER = "Lcom/tumblr/rumblr/model/post/PostJsonAdapter;"
internal const val POST_JSON_SET = "$POST->hushSetJsonPresence(II)V"
internal const val POST_PAID_KNOWN = "$POST->hushPaidContextKnown:Z"
internal const val POST_TRAIL_PRESENT = "$POST->hushRootTrailPresent:Z"

internal data class PostJsonPresencePlan(
    val reader: MutableMethod,
    val returnIndex: Int,
    val postRegister: Int,
    val paidMaskRegister: Int,
    val trailMaskRegister: Int,
    val paidPresenceMask: Int,
    val trailAbsentBit: Int,
    val scratch: List<Int>,
)

/** One parser hook shared by paid-placement and canonical-root readers. Unparsed fields stay unknown. */
internal val postJsonPresencePatch = bytecodePatch {
    dependsOn(tumblrExtensionPatch)
    execute { applyPostJsonPresence(resolvePostJsonPresence()) }
}

internal fun BytecodePatchContext.resolvePostJsonPresence(): PostJsonPresencePlan {
    val model = classDefByOrNull(POST)
    requireShape(PATCH, model != null && model.fields.none { it.name in setOf("hushRootTrailPresent", "hushPaidContextKnown") }
        && model.methods.none { it.name == "hushSetJsonPresence" }, "the shared presence bridge already exists or Post is missing")
    val adapterClass = classDefByOrNull(ADAPTER)
    requireShape(PATCH, adapterClass != null, "PostJsonAdapter is missing")
    val options = parseAdapterOptions(adapterClass!!)
    val followedKey = options["followed"]
    val canEditKey = options["can_edit"]
    val trailKey = options["trail"]
    requireShape(PATCH, followedKey != null && canEditKey != null && trailKey != null,
        "PostJsonAdapter.<init> options table is missing followed, can_edit or trail")

    val method = moshiReader(PATCH, ADAPTER)
    val body = method.instructionList()
    val flow = ControlFlow.of(method)
    val preds = Array(body.size) { mutableListOf<Int>() }
    for (i in body.indices) {
        for (target in flow.normal[i]) preds[target].add(i)
        for (target in flow.exceptional[i]) preds[target].add(i)
    }

    val codeOffsets = IntArray(body.size)
    val offsetToIndex = HashMap<Int, Int>(body.size * 2)
    var offset = 0
    for (i in body.indices) {
        codeOffsets[i] = offset
        offsetToIndex[offset] = i
        offset += body[i].codeUnits
    }

    // Resolve the single packed-switch dispatching JSON keys from JsonReader.selectName(options).
    val switchIdx = body.indices.filter { body[it].opcode == Opcode.PACKED_SWITCH }.only(PATCH, "PostJsonAdapter.fromJson packed-switch")
    val payloadIdx = offsetToIndex[codeOffsets[switchIdx] + (body[switchIdx] as OffsetInstruction).codeOffset]
    val payload = payloadIdx?.let { body.getOrNull(it) as? SwitchPayload }
    requireShape(PATCH, payload != null, "PostJsonAdapter.fromJson packed-switch payload is missing")
    val caseTargets = payload!!.switchElements.associate { element ->
        element.key to (offsetToIndex[codeOffsets[switchIdx] + element.offset]
            ?: throw PatchException("$PATCH: invalid switch target for key ${element.key}"))
    }
    val caseEntries = caseTargets.values.toSet()

    // Compute the straight-line dominating entry block 0..entryEnd before any branch, loop header, or catch.
    var entryEnd = -1
    for (i in 0 until switchIdx) {
        val expectedPreds = if (i == 0) emptyList() else listOf(i - 1)
        if (preds[i] != expectedPreds || flow.exceptional[i].isNotEmpty() || flow.normal[i] != listOf(i + 1)) break
        entryEnd = i
    }
    requireShape(PATCH, entryEnd >= 0, "PostJsonAdapter.fromJson entry initialization block changed")

    // Map constant int registers unconditionally equal to a fixed literal at switchIdx and untouched afterward:
    // either defined in switchIdx's own straight-line basic block or once in the dominating entry block 0..entryEnd.
    val constMasks = resolveImmutableConstIntsAtSwitch(body, flow, preds, entryEnd, switchIdx)

    // Trace each target field's switch case to its loop mask register and cleared bit position.
    val followedClear = resolveBitClearInCase(body, flow, codeOffsets, offsetToIndex, caseTargets[followedKey], caseEntries, constMasks)
    val canEditClear = resolveBitClearInCase(body, flow, codeOffsets, offsetToIndex, caseTargets[canEditKey], caseEntries, constMasks)
    val trailClear = resolveBitClearInCase(body, flow, codeOffsets, offsetToIndex, caseTargets[trailKey], caseEntries, constMasks)
    requireShape(PATCH, followedClear != null && canEditClear != null && trailClear != null,
        "could not resolve followed, can_edit or trail default-mask bit clears in PostJsonAdapter.fromJson")
    requireShape(PATCH, followedClear!!.maskRegister == canEditClear!!.maskRegister && followedClear.bit != canEditClear.bit,
        "followed and can_edit no longer share one default mask with distinct bits")
    val paidLoopMaskReg = followedClear.maskRegister
    val trailLoopMaskReg = trailClear!!.maskRegister
    val paidPresenceMask = (1 shl followedClear.bit) or (1 shl canEditClear.bit)
    val trailAbsentBit = trailClear.bit

    // Verify both loop mask registers start at -1 in the dominating entry block and are untouched on all pre-switch paths.
    requireShape(PATCH, initializedToMinusOneBefore(body, flow, preds, entryEnd, switchIdx, paidLoopMaskReg)
        && initializedToMinusOneBefore(body, flow, preds, entryEnd, switchIdx, trailLoopMaskReg),
        "default mask registers are not initialized to -1 before the parse loop")

    // Locate the single Post allocation, constructor call, and trailing default-mask argument range.
    val allocIdx = body.indices.filter {
        body[it].opcode == Opcode.NEW_INSTANCE && (body[it] as? ReferenceInstruction)?.reference.toString() == POST
    }.only(PATCH, "Post allocation")
    val postReg = (body[allocIdx] as OneRegisterInstruction).registerA
    val ctorIdx = body.indices.filter {
        body[it].methodRef()?.let { r -> r.definingClass == POST && r.name == "<init>" } == true
    }.only(PATCH, "Post constructor call")
    val ctor = body[ctorIdx] as? RegisterRangeInstruction
    val ctorRef = body[ctorIdx].methodRef()
    val paramTypes = ctorRef?.parameterTypes?.map { it.toString() }.orEmpty()
    val markerType = paramTypes.lastOrNull()
    val maskParamCount = paramTypes.dropLast(1).takeLastWhile { it == "I" }.size
    requireShape(PATCH, allocIdx < ctorIdx && ctor?.opcode == Opcode.INVOKE_DIRECT_RANGE
        && ctor.startRegister == postReg && markerType != null && markerType.startsWith("L")
        && !markerType.startsWith("Ljava/") && !markerType.startsWith("Landroid/") && maskParamCount >= 2,
        "Post synthetic default constructor call shape changed")
    val maskArgEnd = ctor!!.startRegister + ctor.registerCount - 2
    val maskArgStart = maskArgEnd - maskParamCount + 1

    // Verify the two return paths: one successful Post return immediately after <init>, and one
    // null return on a linear missing-fields error chain entered only from a single guard branch.
    val returns = body.indices.filter { body[it].opcode == Opcode.RETURN_OBJECT }
    val successReturnIdx = ctorIdx + 1
    requireShape(PATCH, returns.size == 2 && returns[0] == successReturnIdx
        && (body[successReturnIdx] as OneRegisterInstruction).registerA == postReg,
        "PostJsonAdapter.fromJson return paths changed")
    val errorReturnIdx = returns[1]
    val nullReg = (body[errorReturnIdx] as OneRegisterInstruction).registerA
    requireShape(PATCH, preds[successReturnIdx] == listOf(ctorIdx),
        "the successful Post return no longer follows its only constructor")

    val errorEntryIdx = successReturnIdx + 1
    requireShape(PATCH, preds[errorEntryIdx].size == 1, "the missing-fields error block has unexpected predecessors")
    val guardIdx = preds[errorEntryIdx].single()
    val guardOp = body[guardIdx].opcode
    requireShape(PATCH, guardIdx < allocIdx && (guardOp == Opcode.IF_NEZ || guardOp == Opcode.IF_EQZ),
        "the missing-fields guard branch changed")
    requireShape(PATCH, (errorEntryIdx..errorReturnIdx).all { target ->
        val expected = if (target == errorEntryIdx) guardIdx else target - 1
        preds[target] == listOf(expected)
    }, "the null error return no longer follows only its missing-fields branch")
    requireShape(PATCH, isNullAtErrorReturn(body, flow, preds, entryEnd, guardIdx, errorEntryIdx, errorReturnIdx, nullReg),
        "the missing-fields error return no longer returns null")

    // Verify control flow from after guardIdx through ctorIdx is strictly straight-line with no side entries or branches.
    requireShape(PATCH, ((guardIdx + 1)..ctorIdx).all { k ->
        preds[k] == listOf(k - 1) && flow.exceptional[k].isEmpty()
            && (k == ctorIdx || flow.normal[k] == listOf(k + 1))
    }, "control flow between missing-fields guard and Post constructor changed")

    // Trace which constructor mask argument registers receive paidLoopMaskReg and trailLoopMaskReg
    // along the verified straight-line block guardIdx+1..ctorIdx, untouched through the constructor.
    val paidCtorMaskReg = resolveCtorMaskRegister(body, guardIdx, ctorIdx, paidLoopMaskReg, maskArgStart..maskArgEnd)
    val trailCtorMaskReg = resolveCtorMaskRegister(body, guardIdx, ctorIdx, trailLoopMaskReg, maskArgStart..maskArgEnd)
    requireShape(PATCH, paidCtorMaskReg != null && trailCtorMaskReg != null
        && (paidLoopMaskReg == trailLoopMaskReg || paidCtorMaskReg != trailCtorMaskReg),
        "could not resolve constructor mask registers for followed/can_edit and trail")

    val scratch = method.freeLocalsAt(PATCH, successReturnIdx, 3, reads = listOf(postReg, paidCtorMaskReg!!, trailCtorMaskReg!!))
    return PostJsonPresencePlan(
        reader = mutableOf(method),
        returnIndex = successReturnIdx,
        postRegister = postReg,
        paidMaskRegister = paidCtorMaskReg,
        trailMaskRegister = trailCtorMaskReg,
        paidPresenceMask = paidPresenceMask,
        trailAbsentBit = trailAbsentBit,
        scratch = scratch,
    )
}

internal fun BytecodePatchContext.applyPostJsonPresence(plan: PostJsonPresencePlan) {
    val model = mutableClassDefBy(POST)
    for (name in listOf("hushRootTrailPresent", "hushPaidContextKnown")) model.fields.add(
        ImmutableField(POST, name, "Z", AccessFlags.PRIVATE.value, null, null, null).toMutable(),
    )
    model.methods.add(ImmutableMethod(POST, "hushSetJsonPresence", listOf(
        ImmutableMethodParameter("I", null, null),
        ImmutableMethodParameter("I", null, null),
    ), "V", AccessFlags.PUBLIC.value or AccessFlags.SYNTHETIC.value, null, null, MutableMethodImplementation(4)).toMutable().apply {
        addInstructions(0, """
            const v0, ${smaliIntLiteral(plan.paidPresenceMask)}
            and-int/2addr p1, v0
            if-nez p1, :unknown
            const/4 v0, 0x1
            goto :paid
            :unknown
            const/4 v0, 0x0
            :paid
            iput-boolean v0, p0, $POST_PAID_KNOWN
            shr-int/lit8 v0, p2, ${plan.trailAbsentBit}
            and-int/lit8 v0, v0, 0x1
            xor-int/lit8 v0, v0, 0x1
            iput-boolean v0, p0, $POST_TRAIL_PRESENT
            return-void
        """)
    })
    val (post, first, trail) = plan.scratch
    plan.reader.addInstructionsAtControlFlowLabel(plan.returnIndex, """
        move-object/from16 v$post, v${plan.postRegister}
        move/from16 v$first, v${plan.paidMaskRegister}
        move/from16 v$trail, v${plan.trailMaskRegister}
        invoke-virtual { v$post, v$first, v$trail }, $POST_JSON_SET
    """)
}

private data class BitClear(val maskRegister: Int, val bit: Int)

private class TrackedArray(
    val length: Int,
    val entries: LinkedHashMap<Int, String> = LinkedHashMap(),
    var tainted: Boolean = false,
)

/** Formats a 32-bit int as valid smali hex (`-0x...` for negative values, including bit 31). */
private fun smaliIntLiteral(value: Int): String =
    if (value < 0) "-0x${(-value.toLong()).toString(16)}" else "0x${value.toString(16)}"

/** All register numbers written by [ins], including the upper half of 64-bit wide writes. */
private fun writtenRegisters(ins: Instruction): IntArray {
    if (!ins.opcode.setsRegister() || ins !is OneRegisterInstruction) return IntArray(0)
    return if (ins.opcode.setsWideRegister()) intArrayOf(ins.registerA, ins.registerA + 1)
    else intArrayOf(ins.registerA)
}

/**
 * Extracts JSON key -> switch index from `PostJsonAdapter.<init>`'s unique `Options.of(String[])` call.
 * Requires straight-line flow up to the call, full register invalidation on writes, and exact array tracking.
 */
private fun parseAdapterOptions(adapter: ClassDef): Map<String, Int> {
    val init = adapter.methods.singleOrNull { it.name == "<init>" && !it.isStatic() } ?: return emptyMap()
    val body = init.instructionList()
    val flow = ControlFlow.of(init)
    val preds = Array(body.size) { mutableListOf<Int>() }
    for (i in body.indices) {
        for (target in flow.normal[i]) preds[target].add(i)
        for (target in flow.exceptional[i]) preds[target].add(i)
    }

    val strings = HashMap<Int, String>()
    val ints = HashMap<Int, Int>()
    val arrays = HashMap<Int, TrackedArray>()
    var pendingFilled: TrackedArray? = null
    val candidates = mutableListOf<Map<String, Int>>()

    for (i in body.indices) {
        val expectedPreds = if (i == 0) emptyList() else listOf(i - 1)
        if (preds[i] != expectedPreds || flow.exceptional[i].isNotEmpty()) break

        val ins = body[i]
        val op = ins.opcode
        val filled = pendingFilled
        pendingFilled = null

        if (filled != null && op == Opcode.MOVE_RESULT_OBJECT && ins is OneRegisterInstruction) {
            val dst = ins.registerA
            strings.remove(dst)
            ints.remove(dst)
            arrays[dst] = filled
            continue
        }

        if (op == Opcode.FILLED_NEW_ARRAY_RANGE && ins is RegisterRangeInstruction
            && (ins as? ReferenceInstruction)?.reference.toString() == "[Ljava/lang/String;"
        ) {
            val entries = LinkedHashMap<Int, String>(ins.registerCount)
            var complete = ins.registerCount > 0
            for (k in 0 until ins.registerCount) {
                val key = strings[ins.startRegister + k]
                if (key == null) {
                    complete = false
                    break
                }
                entries[k] = key
            }
            if (complete) pendingFilled = TrackedArray(ins.registerCount, entries)
            continue
        }
        if (op == Opcode.FILLED_NEW_ARRAY && ins is FiveRegisterInstruction
            && (ins as? ReferenceInstruction)?.reference.toString() == "[Ljava/lang/String;"
        ) {
            val regs = intArrayOf(ins.registerC, ins.registerD, ins.registerE, ins.registerF, ins.registerG)
            val entries = LinkedHashMap<Int, String>(ins.registerCount)
            var complete = ins.registerCount > 0
            for (k in 0 until ins.registerCount) {
                val key = strings[regs[k]]
                if (key == null) {
                    complete = false
                    break
                }
                entries[k] = key
            }
            if (complete) pendingFilled = TrackedArray(ins.registerCount, entries)
            continue
        }

        if (op == Opcode.APUT_OBJECT && ins is ThreeRegisterInstruction) {
            arrays[ins.registerA]?.let { it.tainted = true }
            val arr = arrays[ins.registerB]
            if (arr != null) {
                val key = strings[ins.registerA]
                val idx = ints[ins.registerC]
                if (key == null || idx == null || idx < 0 || idx >= arr.length || idx in arr.entries) {
                    arr.tainted = true
                } else {
                    arr.entries[idx] = key
                }
            }
            continue
        }

        if ((op == Opcode.INVOKE_STATIC || op == Opcode.INVOKE_STATIC_RANGE)
            && ins.methodRef()?.parameterTypes?.map { it.toString() } == listOf("[Ljava/lang/String;")
        ) {
            val argReg = when (ins) {
                is FiveRegisterInstruction -> if (ins.registerCount == 1) ins.registerC else -1
                is RegisterRangeInstruction -> if (ins.registerCount == 1) ins.startRegister else -1
                else -> -1
            }
            val arr = arrays[argReg]
            if (arr != null && !arr.tainted && arr.length > 0 && arr.entries.size == arr.length) {
                val inverted = LinkedHashMap<String, Int>(arr.length)
                var valid = true
                for (k in 0 until arr.length) {
                    val key = arr.entries[k]
                    if (key == null || key in inverted) {
                        valid = false
                        break
                    }
                    inverted[key] = k
                }
                if (valid) candidates.add(inverted)
            }
            if (arr != null) arr.tainted = true
            continue
        }

        // Any other instruction that reads a tracked array register (calls, heap stores, etc.) escapes it.
        if (!op.isObjectMove()) {
            val writtenSet = writtenRegisters(ins)
            for (reg in ins.namedRegisters()) {
                if (reg !in writtenSet || op == Opcode.CHECK_CAST) {
                    arrays[reg]?.let { it.tainted = true }
                }
            }
        }

        // Invalidate any register written by this instruction (including wide upper halves),
        // then record new constant/array bindings.
        val written = writtenRegisters(ins)
        if (written.isNotEmpty()) {
            val savedSrcStr = if (op.isObjectMove() && ins is TwoRegisterInstruction) strings[ins.registerB] else null
            val savedSrcInt = if (op.isIntMove() && ins is TwoRegisterInstruction) ints[ins.registerB] else null
            val savedSrcArr = if (op.isObjectMove() && ins is TwoRegisterInstruction) arrays[ins.registerB] else null
            val newArrayLen = if (op == Opcode.NEW_ARRAY && ins is TwoRegisterInstruction) ints[ins.registerB] else null
            for (r in written) {
                strings.remove(r)
                ints.remove(r)
                arrays.remove(r)
            }
            when {
                ins.stringRef() != null && ins is OneRegisterInstruction ->
                    strings[ins.registerA] = ins.stringRef()!!
                op.isConstInt() && ins is OneRegisterInstruction && ins is NarrowLiteralInstruction ->
                    ints[ins.registerA] = ins.narrowLiteral
                op == Opcode.NEW_ARRAY && ins is TwoRegisterInstruction
                    && (ins as? ReferenceInstruction)?.reference.toString() == "[Ljava/lang/String;" ->
                    arrays[ins.registerA] = TrackedArray(newArrayLen ?: -1, tainted = newArrayLen == null || newArrayLen <= 0)
                op.isIntMove() && ins is TwoRegisterInstruction && savedSrcInt != null ->
                    ints[ins.registerA] = savedSrcInt
                op.isObjectMove() && ins is TwoRegisterInstruction -> {
                    if (savedSrcStr != null) strings[ins.registerA] = savedSrcStr
                    if (savedSrcArr != null) arrays[ins.registerA] = savedSrcArr
                }
            }
        }
        if (i < body.lastIndex && flow.normal[i] != listOf(i + 1)) break
    }
    return candidates.singleOrNull().orEmpty()
}

/**
 * Finds constant int registers unconditionally equal to a fixed literal at [switchIdx] and never
 * overwritten anywhere after [switchIdx] (including wide upper-half clobbers). Accepts either:
 * 1. A `const` written in [switchIdx]'s own straight-line basic block `switchBlockStart until switchIdx`
 *    (as R8 emits right before `packed-switch`), untouched in `switchIdx + 1 until body.size`.
 * 2. A `const` defined once in the dominating straight-line entry block `0..entryEnd`, untouched
 *    in `entryEnd + 1 until body.size`.
 */
private fun resolveImmutableConstIntsAtSwitch(
    body: List<Instruction>,
    flow: ControlFlow,
    preds: Array<MutableList<Int>>,
    entryEnd: Int,
    switchIdx: Int,
): Map<Int, Int> {
    val result = HashMap<Int, Int>()

    // 1. Dominating entry block 0..entryEnd, untouched anywhere in entryEnd+1 until body.size.
    val entryValues = HashMap<Int, Int>()
    val entryTainted = HashSet<Int>()
    for (i in 0..entryEnd) {
        val ins = body[i]
        if (ins.opcode.isConstInt() && ins is OneRegisterInstruction && ins is NarrowLiteralInstruction) {
            val reg = ins.registerA
            if (reg in entryValues || reg in entryTainted) {
                entryValues.remove(reg)
                entryTainted.add(reg)
            } else {
                entryValues[reg] = ins.narrowLiteral
            }
        } else {
            for (r in writtenRegisters(ins)) {
                entryValues.remove(r)
                entryTainted.add(r)
            }
        }
    }
    for ((reg, value) in entryValues) {
        if ((entryEnd + 1 until body.size).none { reg in writtenRegisters(body[it]) }) {
            result[reg] = value
        }
    }

    // 2. Straight-line basic block immediately dominating switchIdx, untouched after switchIdx.
    var switchBlockStart = switchIdx
    while (switchBlockStart > 0) {
        if (preds[switchBlockStart] != listOf(switchBlockStart - 1) || flow.exceptional[switchBlockStart].isNotEmpty()) break
        switchBlockStart--
    }
    if (switchBlockStart < switchIdx) {
        val blockValues = HashMap<Int, Int>()
        for (i in switchBlockStart until switchIdx) {
            val ins = body[i]
            val written = writtenRegisters(ins)
            if (written.isEmpty()) continue
            for (r in written) blockValues.remove(r)
            if (ins.opcode.isConstInt() && ins is OneRegisterInstruction && ins is NarrowLiteralInstruction) {
                blockValues[ins.registerA] = ins.narrowLiteral
            }
        }
        for ((reg, value) in blockValues) {
            if ((entryEnd + 1 until switchBlockStart).none { reg in writtenRegisters(body[it]) }
                && (switchIdx + 1 until body.size).none { reg in writtenRegisters(body[it]) }
            ) {
                result[reg] = value
            }
        }
    }
    return result
}

/** Resolves the single bit cleared on a default-mask register inside a packed-switch case without crossing case/control boundaries. */
private fun resolveBitClearInCase(
    body: List<Instruction>,
    flow: ControlFlow,
    codeOffsets: IntArray,
    offsetToIndex: Map<Int, Int>,
    caseStart: Int?,
    caseEntries: Set<Int>,
    constMasks: Map<Int, Int>,
): BitClear? {
    val start = caseStart ?: return null
    var scanStart: Int? = null
    var fallthroughGotoTarget: Int? = null
    val preAndIndices = mutableListOf<Int>()
    for (i in start until minOf(body.size, start + 16)) {
        if (i > start && i in caseEntries) return null
        val op = body[i].opcode
        if (op == Opcode.AND_INT || op == Opcode.AND_INT_2ADDR || op == Opcode.AND_INT_LIT8 || op == Opcode.AND_INT_LIT16) {
            scanStart = i
            break
        }
        preAndIndices.add(i)
        if (op == Opcode.IF_NEZ) {
            val target = offsetToIndex[codeOffsets[i] + (body[i] as OffsetInstruction).codeOffset] ?: return null
            if (target in caseEntries) return null
            // Confirm this is a non-null guard whose straight-line fall-through either throws or jumps
            // directly to the bit-clear AND instruction (as Moshi's missingFields error recorder does).
            var fallthroughExits = false
            val limit = if (target > i) minOf(target, i + 16) else minOf(body.size, i + 16)
            for (j in i + 1 until limit) {
                if (j in caseEntries) break
                val fop = body[j].opcode
                if (fop == Opcode.THROW) {
                    fallthroughExits = true
                    break
                }
                if (fop.isGoto()) {
                    fallthroughGotoTarget = offsetToIndex[codeOffsets[j] + (body[j] as OffsetInstruction).codeOffset] ?: return null
                    fallthroughExits = true
                    break
                }
                if (flow.normal[j] != listOf(j + 1)) break
            }
            if (!fallthroughExits) return null
            scanStart = target
            break
        }
        if (flow.normal[i] != listOf(i + 1)) return null
    }
    val scan = scanStart ?: return null
    for (i in scan until minOf(body.size, scan + 16)) {
        if (i > scan && i in caseEntries) return null
        val ins = body[i]
        val op = ins.opcode
        val (dst, src, maskLiteral) = when (op) {
            Opcode.AND_INT -> {
                val r = ins as ThreeRegisterInstruction
                val c = constMasks[r.registerC] ?: return null
                Triple(r.registerA, r.registerB, c)
            }
            Opcode.AND_INT_2ADDR -> {
                val r = ins as TwoRegisterInstruction
                val c = constMasks[r.registerB] ?: return null
                Triple(r.registerA, r.registerA, c)
            }
            Opcode.AND_INT_LIT8, Opcode.AND_INT_LIT16 -> {
                val r = ins as TwoRegisterInstruction
                val lit = (ins as NarrowLiteralInstruction).narrowLiteral
                Triple(r.registerA, r.registerB, lit)
            }
            else -> {
                preAndIndices.add(i)
                if (flow.normal[i] != listOf(i + 1)) return null
                continue
            }
        }
        if (fallthroughGotoTarget != null && fallthroughGotoTarget != i) return null
        if (preAndIndices.any { src in writtenRegisters(body[it]) }) return null
        val bit = singleClearedBit(maskLiteral) ?: return null
        if (dst == src) return BitClear(src, bit)
        val nextIdx = i + 1
        val moveIdx = when {
            nextIdx < body.size && body[nextIdx].opcode.isGoto() ->
                offsetToIndex[codeOffsets[nextIdx] + (body[nextIdx] as OffsetInstruction).codeOffset]
            else -> nextIdx
        } ?: return null
        val moveInsn = body.getOrNull(moveIdx)
        if (moveInsn != null && moveInsn.opcode.isIntMove() && moveInsn is TwoRegisterInstruction
            && moveInsn.registerA == src && moveInsn.registerB == dst
        ) {
            return BitClear(src, bit)
        }
        return null
    }
    return null
}

/** Returns `bit` in `0..31` iff [mask] equals `(1 shl bit).inv()`, or null otherwise. */
private fun singleClearedBit(mask: Int): Int? {
    val inverted = mask.inv()
    if (inverted == 0 || (inverted and (inverted - 1)) != 0) return null
    return Integer.numberOfTrailingZeros(inverted)
}

/**
 * True iff [register] holds `-1` at the end of the dominating straight-line entry block `0..entryEnd`
 * and is never written on any CFG path from `entryEnd + 1` to [switchIdx] (not expanding past [switchIdx]).
 */
private fun initializedToMinusOneBefore(
    body: List<Instruction>,
    flow: ControlFlow,
    preds: Array<MutableList<Int>>,
    entryEnd: Int,
    switchIdx: Int,
    register: Int,
): Boolean {
    val known = HashMap<Int, Int>()
    for (i in 0..entryEnd) {
        val ins = body[i]
        val op = ins.opcode
        val written = writtenRegisters(ins)
        if (written.isEmpty()) continue
        val movedVal = if (op.isIntMove() && ins is TwoRegisterInstruction) known[ins.registerB] else null
        for (r in written) known.remove(r)
        when {
            op.isConstInt() && ins is OneRegisterInstruction && ins is NarrowLiteralInstruction ->
                known[ins.registerA] = ins.narrowLiteral
            op.isIntMove() && ins is TwoRegisterInstruction && movedVal != null ->
                known[ins.registerA] = movedVal
        }
    }
    if (known[register] != -1) return false

    val startNode = entryEnd + 1
    if (startNode == switchIdx) return true

    // Forward reachability from entryEnd + 1 without expanding past switchIdx.
    val forward = HashSet<Int>()
    val queue = ArrayDeque<Int>()
    forward.add(startNode)
    queue.addLast(startNode)
    while (queue.isNotEmpty()) {
        val node = queue.removeFirst()
        if (node == switchIdx) continue
        for (next in flow.normal[node]) {
            if (next > entryEnd && forward.add(next)) queue.addLast(next)
        }
        for (next in flow.exceptional[node]) {
            if (next > entryEnd && forward.add(next)) queue.addLast(next)
        }
    }
    if (switchIdx !in forward) return false

    // Backward reachability from switchIdx restricted to forward nodes gives all nodes on pre-switch paths.
    val onPreSwitchPath = HashSet<Int>()
    onPreSwitchPath.add(switchIdx)
    queue.addLast(switchIdx)
    while (queue.isNotEmpty()) {
        val node = queue.removeFirst()
        if (node == startNode) continue
        for (prev in preds[node]) {
            if (prev in forward && onPreSwitchPath.add(prev)) queue.addLast(prev)
        }
    }
    onPreSwitchPath.remove(switchIdx)
    return onPreSwitchPath.none { register in writtenRegisters(body[it]) }
}

/**
 * True iff [nullReg] is guaranteed zero at [errorReturnIdx]: untouched across `errorEntryIdx..errorReturnIdx`
 * and either defined as `const 0` within [guardIdx]'s own straight-line basic block or as an immutable `0`
 * in the dominating entry block `0..entryEnd`.
 */
private fun isNullAtErrorReturn(
    body: List<Instruction>,
    flow: ControlFlow,
    preds: Array<MutableList<Int>>,
    entryEnd: Int,
    guardIdx: Int,
    errorEntryIdx: Int,
    errorReturnIdx: Int,
    nullReg: Int,
): Boolean {
    if ((errorEntryIdx..errorReturnIdx).any { nullReg in writtenRegisters(body[it]) }) return false
    var i = guardIdx
    while (i > 0) {
        if (preds[i] != listOf(i - 1) || flow.exceptional[i].isNotEmpty()) break
        i--
        val ins = body[i]
        if (nullReg in writtenRegisters(ins)) {
            return ins.opcode.isConstInt() && ins is NarrowLiteralInstruction && ins.narrowLiteral == 0
        }
    }
    // Fall back to a zero constant defined in the dominating entry block 0..entryEnd and never overwritten afterward.
    var entryZero = false
    for (k in 0..entryEnd) {
        val ins = body[k]
        if (nullReg !in writtenRegisters(ins)) continue
        entryZero = ins.opcode.isConstInt() && ins is NarrowLiteralInstruction && ins.narrowLiteral == 0
    }
    return entryZero && (entryEnd + 1 until body.size).none { nullReg in writtenRegisters(body[it]) }
}

/**
 * Finds the unique constructor mask argument register in [maskArgRange] that receives [loopMaskReg]
 * along the verified straight-line block `guardIdx + 1 .. ctorIdx - 1`, untouched through `ctorIdx`.
 */
private fun resolveCtorMaskRegister(
    body: List<Instruction>,
    guardIdx: Int,
    ctorIdx: Int,
    loopMaskReg: Int,
    maskArgRange: IntRange,
): Int? {
    val matches = mutableListOf<Int>()
    for (argReg in maskArgRange) {
        var copyIdx = -1
        for (i in ctorIdx - 1 downTo guardIdx + 1) {
            if (argReg !in writtenRegisters(body[i])) continue
            val ins = body[i]
            if (ins.opcode.isIntMove() && ins is TwoRegisterInstruction && ins.registerB == loopMaskReg) {
                copyIdx = i
            }
            break
        }
        if (copyIdx < 0) continue
        if ((guardIdx + 1 until copyIdx).none { loopMaskReg in writtenRegisters(body[it]) }
            && (copyIdx + 1 until ctorIdx).none { argReg in writtenRegisters(body[it]) }
        ) {
            matches.add(argReg)
        }
    }
    return matches.singleOrNull()
}

private fun Opcode.isConstInt(): Boolean =
    this == Opcode.CONST_4 || this == Opcode.CONST_16 || this == Opcode.CONST || this == Opcode.CONST_HIGH16

private fun Opcode.isIntMove(): Boolean =
    this == Opcode.MOVE || this == Opcode.MOVE_FROM16 || this == Opcode.MOVE_16

private fun Opcode.isObjectMove(): Boolean =
    this == Opcode.MOVE_OBJECT || this == Opcode.MOVE_OBJECT_FROM16 || this == Opcode.MOVE_OBJECT_16

private fun Opcode.isGoto(): Boolean =
    this == Opcode.GOTO || this == Opcode.GOTO_16 || this == Opcode.GOTO_32
