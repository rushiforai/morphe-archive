/*
 * Copyright 2026 HushTumblr contributors
 * https://github.com/SysAdminDoc/HushTumblr
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.tumblr.timeline

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableField.Companion.toMutable
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patches.tumblr.lookup.hasShape
import app.morphe.patches.tumblr.lookup.instructionList
import app.morphe.patches.tumblr.lookup.isStatic
import app.morphe.patches.tumblr.lookup.methodRef
import app.morphe.patches.tumblr.lookup.mutableOf
import app.morphe.patches.tumblr.lookup.requireShape
import app.morphe.patches.tumblr.misc.extension.freeLocalsAt
import app.morphe.patches.tumblr.misc.extension.tumblrExtensionPatch
import app.morphe.util.ControlFlow
import app.morphe.util.addInstructionsAtControlFlowLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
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

/** The constructor-default bit the reader leaves set when a post's JSON has no `trail` (bit 2 of its mask since 47.4.1.100). */
private const val TRAIL_ABSENT_BIT = 2
private const val TRAIL_ABSENT = 1 shl TRAIL_ABSENT_BIT

internal class PostJsonPresencePlan(val reader: MutableMethod, val scratch: List<Int>)

/** One parser hook shared by paid-placement and canonical-root readers. Unparsed fields stay unknown. */
internal val postJsonPresencePatch = bytecodePatch {
    dependsOn(tumblrExtensionPatch)
    execute { applyPostJsonPresence(resolvePostJsonPresence()) }
}

internal fun BytecodePatchContext.resolvePostJsonPresence(): PostJsonPresencePlan {
    val model = classDefByOrNull(POST)
    requireShape(PATCH, model != null && model.fields.none { it.name in setOf("hushRootTrailPresent", "hushPaidContextKnown") }
        && model.methods.none { it.name == "hushSetJsonPresence" }, "the shared presence bridge already exists or Post is missing")
    val reader = classDefByOrNull(ADAPTER)?.methods?.singleOrNull {
        it.name == "fromJson" && it.hasShape(listOf("Lijb;"), "Ljava/lang/Object;") && !it.isStatic()
    }
    requireShape(PATCH, reader?.implementation?.registerCount == 182, "the erased Post JSON reader changed")
    val method = reader!!
    val body = method.instructionList()
    fun one(at: Int, opcode: Opcode, register: Int) = body.getOrNull(at)?.let {
        it.opcode == opcode && (it as? OneRegisterInstruction)?.registerA == register
    } == true
    fun move(at: Int, opcode: Opcode, destination: Int, source: Int) = body.getOrNull(at)?.let {
        it.opcode == opcode && (it as? TwoRegisterInstruction)?.let { r -> r.registerA == destination && r.registerB == source } == true
    } == true
    fun literal(at: Int, opcode: Opcode, register: Int, value: Int) = one(at, opcode, register)
        && (body[at] as? NarrowLiteralInstruction)?.narrowLiteral == value
    fun and(at: Int, mask: Int) = body.getOrNull(at)?.let {
        it.opcode == Opcode.AND_INT && (it as? ThreeRegisterInstruction)?.let { r ->
            r.registerA == 3 && r.registerB == 10 && r.registerC == mask
        } == true
    } == true
    fun untouched(register: Int, from: Int, until: Int) = body.subList(from, until).none {
        it.opcode.setsRegister() && (it as? OneRegisterInstruction)?.let { r ->
            r.registerA == register || (it.opcode.setsWideRegister() && r.registerA + 1 == register)
        } == true
    }
    val constructors = body.indices.filter { body[it].methodRef()?.let { r -> r.definingClass == POST && r.name == "<init>" } == true }
    val allocations = body.indices.filter { body[it].opcode == Opcode.NEW_INSTANCE &&
        (body[it] as? ReferenceInstruction)?.reference.toString() == POST }
    val returns = body.indices.filter { body[it].opcode == Opcode.RETURN_OBJECT }
    // Tumblr 47.4.1.100: two more Post fields (the interstitial ad flags) put the pins past the start up to 21
    // further on and the trail flag at 0x4 of its mask. The first and trail masks reach the constructor in
    // v158 and v162 (the trail copy now comes first), and the missing-fields branch returns its null
    // straight from v161 again.
    val ctor = body.getOrNull(2205) as? RegisterRangeInstruction
    val ctorRef = body.getOrNull(2205)?.methodRef()
    val shape = body.size == 2223 && literal(10, Opcode.CONST_4, 10, -1)
        && move(66, Opcode.MOVE, 4, 10) && (67..69).all { move(it, Opcode.MOVE, it - 62, it - 63) }
        && literal(185, Opcode.CONST, 178, 0x80000.inv()) && literal(175, Opcode.CONST, 168, 0x4000000.inv())
        && and(1766, 168) && and(1899, 178) && move(1747, Opcode.MOVE, 10, 3)
        && literal(412, Opcode.AND_INT_LIT8, 3, TRAIL_ABSENT.inv()) && (body[412] as TwoRegisterInstruction).registerB == 7
        && move(229, Opcode.MOVE, 7, 3) && move(2147, Opcode.MOVE_FROM16, 158, 10)
        && move(2133, Opcode.MOVE_FROM16, 162, 7) && untouched(158, 2148, 2206) && untouched(162, 2134, 2206)
        && allocations == listOf(2132) && one(2132, Opcode.NEW_INSTANCE, 4) && constructors == listOf(2205)
        && ctor?.opcode == Opcode.INVOKE_DIRECT_RANGE && ctor.startRegister == 4 && ctor.registerCount == 160
        && ctorRef?.parameterTypes?.takeLast(6)?.map { it.toString() } == listOf("I", "I", "I", "I", "I", "Lo87;")
        && returns == listOf(2206, 2220) && one(2206, Opcode.RETURN_OBJECT, 4)
        && literal(2099, Opcode.CONST_16, 161, 0) && one(2220, Opcode.RETURN_OBJECT, 161)
        && untouched(161, 2100, 2104) && untouched(161, 2207, 2221)
        && one(2103, Opcode.IF_NEZ, 0)
        && body[2219].methodRef().toString() == "Ljhb;->a(Ljava/lang/String;)V"
    requireShape(PATCH, shape, "the explicit followed, can_edit and trail masks or complete Post return paths changed")
    val flow = ControlFlow.of(method)
    val predecessors = body.indices.filter { 2206 in flow.normal[it] || 2206 in flow.exceptional[it] }
    requireShape(PATCH, predecessors == listOf(2205), "the successful Post return no longer follows its only constructor")
    requireShape(PATCH, 2207 in flow.normal[2103] && (2207..2220).all { target ->
        body.indices.filter { target in flow.normal[it] || target in flow.exceptional[it] } == listOf(if (target == 2207) 2103 else target - 1)
    }, "the null error return no longer follows only its missing-fields branch")
    val scratch = method.freeLocalsAt(PATCH, 2206, 3, reads = listOf(4, 158, 162))
    return PostJsonPresencePlan(mutableOf(method), scratch)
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
            const v0, 0x4080000
            and-int/2addr p1, v0
            if-nez p1, :unknown
            const/4 v0, 0x1
            goto :paid
            :unknown
            const/4 v0, 0x0
            :paid
            iput-boolean v0, p0, $POST_PAID_KNOWN
            shr-int/lit8 v0, p2, $TRAIL_ABSENT_BIT
            and-int/lit8 v0, v0, 0x1
            xor-int/lit8 v0, v0, 0x1
            iput-boolean v0, p0, $POST_TRAIL_PRESENT
            return-void
        """)
    })
    val (post, first, trail) = plan.scratch
    plan.reader.addInstructionsAtControlFlowLabel(2206, """
        move-object/from16 v$post, v4
        move/from16 v$first, v158
        move/from16 v$trail, v162
        invoke-virtual { v$post, v$first, v$trail }, $POST_JSON_SET
    """)
}
