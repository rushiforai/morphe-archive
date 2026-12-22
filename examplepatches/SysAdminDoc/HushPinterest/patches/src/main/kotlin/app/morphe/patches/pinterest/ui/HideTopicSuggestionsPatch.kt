/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.pinterest.ui

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.pinterest.misc.extension.enableCapability
import app.morphe.patches.pinterest.misc.extension.enableStatus
import app.morphe.patches.pinterest.misc.extension.parameterRegister
import app.morphe.patches.pinterest.misc.extension.pinterestExtensionPatch
import app.morphe.patches.pinterest.misc.extension.requireParameterIntact
import app.morphe.patches.pinterest.misc.extension.requireStatusMethod
import app.morphe.patches.pinterest.misc.settings.EXTENSION_ROOT
import app.morphe.patches.pinterest.misc.settings.settingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.util.ControlFlow
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderInstruction
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.builder.instruction.BuilderPackedSwitchPayload
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val PATCH = "Hide topic suggestions"

/**
 * Pinterest's log line for a topic row whose presenter is the wrong kind. It sits in the topic arm
 * of the binder, so it names the binder and, by the one arm whose code reaches it, the topic arm.
 */
internal const val TOPIC_BINDER_ANCHOR = "Presenter bound to BubblesListView must be of type BubblesListPresenter"

/** How the binder reads its discriminator: an int field through 14.45.0, a byte tag on 14.46.0. */
private val DISCRIMINATOR_READS = mapOf(Opcode.IGET to "I", Opcode.IGET_BYTE to "B")

/** Constant loads that may sit between the discriminator's read and its switch. */
private val CONSTANT_LOADS = setOf(Opcode.CONST_4, Opcode.CONST_16, Opcode.CONST, Opcode.CONST_HIGH16)

internal const val TOPIC_ROW_HOOK = "$UI_HOOKS->topicSuggestions(Ljava/lang/Object;)V"
internal const val TOPIC_MEASURE_HOOK = "$UI_HOOKS->topicSuggestionsMeasureSpec(Landroid/view/View;I)I"

private val ANDROID_VIEWS = listOf("Landroid/view/", "Landroid/widget/")

private fun CharSequence.width() = if (toString() == "J" || toString() == "D") 2 else 1

/**
 * Where the binder's packed-switch sits: the first one after the discriminator's read at 0, on the
 * register that read wrote, with only constant loads into other registers between them (none
 * through 14.45.0, a `const/4 v0` on 14.46.0). -1 when there's none. A discriminator with no case
 * of its own runs the instruction right after it.
 */
internal fun topicSwitchAt(body: List<Instruction>): Int {
    val read = body.firstOrNull() as? TwoRegisterInstruction ?: return -1
    for (at in 1 until body.size) {
        val instruction = body[at]
        if (instruction.opcode == Opcode.PACKED_SWITCH) {
            return if ((instruction as OneRegisterInstruction).registerA == read.registerA) at else -1
        }
        if (instruction.opcode !in CONSTANT_LOADS || (instruction as OneRegisterInstruction).registerA == read.registerA) return -1
    }
    return -1
}

/**
 * The binder's shape: an instance method answering nothing that first reads a discriminator field
 * of its own class from `this` (an int through 14.45.0, R8's byte tag on 14.46.0's merged `yv6.c`),
 * switches on it with the packed-switch [topicSwitchAt] finds, and logs [TOPIC_BINDER_ANCHOR]. One
 * binder class serves several closeup sections, told apart by that field. Its packed-switch has a
 * case for every section but one, which falls through to the instruction after the switch.
 */
internal fun Method.isTopicBinder(): Boolean {
    val implementation = implementation ?: return false
    if (AccessFlags.STATIC.isSet(accessFlags) || returnType != "V" || parameterTypes.isEmpty()) return false
    if (!parameterTypes[0].startsWith("L")) return false
    val body = instructions()
    val read = body.firstOrNull() ?: return false
    val field = (read as? ReferenceInstruction)?.reference as? FieldReference ?: return false
    if (DISCRIMINATOR_READS[read.opcode] != field.type || field.definingClass != definingClass) return false
    val self = implementation.registerCount - parameterTypes.sumOf { it.width() } - 1
    if ((read as TwoRegisterInstruction).registerB != self) return false
    val switchAt = topicSwitchAt(body)
    if (switchAt < 0 || switchAt + 1 >= body.size) return false
    return TOPIC_BINDER_ANCHOR in strings()
}

internal class TopicSuggestions(val binder: MutableMethod, val view: String, val row: MutableClass, val hookAt: Int)

/**
 * The binder, the row's view class and the places for both hooks, all found and checked before
 * anything changes.
 *
 * Every arm starts by casting the binder's view parameter to an interface. The topic arm is the
 * one place the switch starts an arm whose code reaches [TOPIC_BINDER_ANCHOR]: 14.39.0 gives the
 * row the arm with no case, 14.40.0 a case of its own, and 14.43.0 the arm with no case again. The
 * row's view is the one class implementing the interface that arm casts to; 14.43.0 renamed it,
 * and an earlier rule that named a search cell instead hooked an arm the row never runs. The hook
 * goes right after the cast: a case lands on the cast itself, so anything put before it would be
 * jumped over. Pinterest adds the row straight to its grid, a RecyclerView, which lays out a GONE
 * child like any other, so hiding the row takes a zero measure as well as GONE. No declared build
 * gives that class an onMeasure of its own.
 */
internal fun topicSuggestions(): TopicSuggestions {
    val found = methodsWithString(TOPIC_BINDER_ANCHOR).filter { it.isTopicBinder() }
    val binder = mutable(found.one("$PATCH: topic row binder"))
    val instructions = binder.implementation!!.instructions
    val view = binder.parameterRegister(0)
    val viewRegister = binder.implementation!!.registerCount - binder.parameterTypes.sumOf { it.width() }
    val switchAt = topicSwitchAt(instructions)
    val payload = (instructions.getOrNull(switchAt) as? BuilderOffsetInstruction)?.target?.location?.instruction as? BuilderPackedSwitchPayload
        ?: throw PatchException("$PATCH: the binder's switch has no packed-switch table")
    val starts = (listOf(switchAt + 1) + payload.switchElements.map { it.target.location.index }).distinct()
    val anchors = instructions.indices.filter { at ->
        ((instructions[at] as? ReferenceInstruction)?.reference as? StringReference)?.string == TOPIC_BINDER_ANCHOR
    }.toSet()
    val arm = ControlFlow.of(binder).armsReaching(starts, anchors).one("$PATCH: topic arm")
    val cast = instructions[arm]
    if (cast.opcode != Opcode.CHECK_CAST || (cast as OneRegisterInstruction).registerA != viewRegister) {
        throw PatchException("$PATCH: the topic arm doesn't start by casting the view parameter")
    }
    val face = ((cast as ReferenceInstruction).reference as TypeReference).type
    if (classDefByOrNull(face)?.let { AccessFlags.INTERFACE.isSet(it.accessFlags) } != true) {
        throw PatchException("$PATCH: the topic arm casts its view to $face, which is not an interface")
    }
    val implementers = mutableListOf<ClassDef>()
    classDefForEach { owner ->
        if (!owner.type.startsWith(EXTENSION_ROOT) && face in owner.interfaces) implementers += owner
    }
    val row = mutableClassDefBy(implementers.one("$PATCH: topic row view").type)
    val hookAt = arm + 1
    if ((instructions[hookAt] as BuilderInstruction).location.labels.isNotEmpty()) {
        throw PatchException("$PATCH: the instruction after the topic arm's cast is also a branch target")
    }
    // The hook reads the view parameter just after its cast, which keeps the same object and only
    // narrows its type, so nothing that runs before the cast may have put anything else there.
    binder.requireParameterIntact(PATCH, 0, listOf(arm))
    if (!isFrameworkView(row)) throw PatchException("$PATCH: the topic row ${row.type} is not an Android view")
    requireOverride(row, "onMeasure", listOf("I", "I"))
    if (row.methods.any { it.name == "onMeasure" && it.parameters() == listOf("I", "I") }) {
        throw PatchException("$PATCH: the topic row ${row.type} measures itself, so its own onMeasure would need a different hook")
    }
    return TopicSuggestions(binder, view, row, hookAt)
}

/**
 * The [starts] whose arm reaches one of [anchors]: from the start along branches, cases and
 * handlers, until a return, a throw or another arm's start.
 */
internal fun ControlFlow.armsReaching(starts: List<Int>, anchors: Set<Int>): List<Int> = starts.filter { start ->
    val seen = BooleanArray(instructions.size)
    val pending = ArrayDeque(listOf(start))
    var reached = false
    while (pending.isNotEmpty() && !reached) {
        val at = pending.removeFirst()
        if (seen[at]) continue
        seen[at] = true
        reached = at in anchors
        (normal[at] + exceptional[at]).filterTo(pending) { it !in starts }
    }
    reached
}

/** True when the class's first ancestor outside the APK is one of Android's view classes. */
internal fun isFrameworkView(type: ClassDef): Boolean {
    val visited = mutableSetOf<String>()
    var ancestor = type.superclass
    while (ancestor != null && visited.add(ancestor)) {
        val outside = ancestor
        val owner = classDefByOrNull(outside) ?: return ANDROID_VIEWS.any { outside.startsWith(it) }
        ancestor = owner.superclass
    }
    return false
}

@Suppress("unused")
val hideTopicSuggestionsPatch = patch(
    name = PATCH,
    description = "Hides the Ideas you might love row of topic bubbles under pins, without leaving a gap. Comments " +
        "and related pins stay. Starts off. Turn it on in HushPinterest settings > Interface.",
) {
    category("Pin page")
    dependsOn(settingsPatch, pinterestExtensionPatch)
    compatibleWith(*AppCompatibilities.pinterest())

    execute {
        requireStatusMethod("hideTopicSuggestions")
        requireStatusMethod("topicSuggestions")
        val found = topicSuggestions()
        found.binder.addInstructions(found.hookAt, "invoke-static/range { ${found.view} .. ${found.view} }, $TOPIC_ROW_HOOK")
        addOverride(found.row, "onMeasure", listOf("I", "I"), """
            invoke-static { p0, p1 }, $TOPIC_MEASURE_HOOK
            move-result p1
            invoke-static { p0, p2 }, $TOPIC_MEASURE_HOOK
            move-result p2
        """)
        enableCapability("topicSuggestions")
        enableStatus("hideTopicSuggestions")
    }
}
