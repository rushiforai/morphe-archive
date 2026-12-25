package app.hushmessenger.patches.controls

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.addInstructionsAtControlFlowLabel
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/**
 * Discussion 299: message bubble corners. Every bubble renderer asks one holder for its four corners (the call that traces
 * as "getBubbleCorners", LX/BmN;->A00(..ZZZZZ) on 591), which picks each corner from two radii its constructor reads
 * from the app's dimens: the big outer corner and the small one where a bubble meets the next from the same person. It
 * caches what it picks, and Messenger builds it once a run.
 *
 * The hook rewrites both radii right before the constructor returns, so every corner the holder hands out follows:
 *
 *     iget v0, p0, first        iget v1, p0, second
 *     corner(first, second) -> first        corner(second, first) -> second
 *
 * BubbleCorners.corner(own, other) answers own for Messenger's corners, the bigger of the two for Round chat bubbles and
 * a few dp at most for Square chat bubbles, so it doesn't matter which field is which.
 */
internal const val BUBBLE_CORNERS = "bubble_corners"

internal const val BUBBLE_CORNERS_HELPER = "Lapp/hushmessenger/extension/BubbleCorners;->corner(II)I"
internal const val BUBBLE_CORNERS_TRACE = "getBubbleCorners"

internal val bubbleCornerTracers = MethodCheck(loadsString(BUBBLE_CORNERS_TRACE))

/** The holder's picker: an instance call returning an object that ends in five booleans. */
private fun MethodReference.isCornerPicker() = parameterTypes.size >= 5 &&
    parameterTypes.takeLast(5).all { it.toString() == "Z" } && returnType.startsWith("L")

private fun FieldReference.radiusId() = "$definingClass->$name:$type"

/** The two int fields of its own class the constructor fills straight from getDimensionPixelSize, in order. */
private fun Method.cornerRadii(): List<String>? {
    if (name != "<init>" || parameterTypes.isNotEmpty() || AccessFlags.STATIC.isSet(accessFlags)) return null
    val code = implementation?.instructions?.toList() ?: return null
    val radii = code.indices.mapNotNull { i ->
        val put = code[i]
        if (put.opcode != Opcode.IPUT) return@mapNotNull null
        val field = (put as ReferenceInstruction).reference as FieldReference
        val result = code.getOrNull(i - 1)
        val call = code.getOrNull(i - 2)
        val read = (call as? ReferenceInstruction)?.reference as? MethodReference
        if (field.definingClass != definingClass || field.type != "I" || result?.opcode != Opcode.MOVE_RESULT ||
            (result as OneRegisterInstruction).registerA != (put as TwoRegisterInstruction).registerA ||
            read?.name != "getDimensionPixelSize" || read.definingClass != "Landroid/content/res/Resources;") return@mapNotNull null
        field.radiusId()
    }
    return radii.distinct().takeIf { it.size == 2 && radii.size == 2 }
}

/** The corner holder's constructor: the picker getBubbleCorners calls, on a class whose constructor fills two radii. */
internal fun findBubbleCorners(classes: Iterable<ClassDef>): List<Method> {
    val pickers = bubbleCornerTracers.methods(classes).flatMap { tracer ->
        tracer.implementation?.instructions?.toList().orEmpty().mapNotNull { instruction ->
            val target = (instruction as? ReferenceInstruction)?.reference as? MethodReference
            target?.takeIf { (instruction.opcode == Opcode.INVOKE_VIRTUAL || instruction.opcode == Opcode.INVOKE_VIRTUAL_RANGE) && it.isCornerPicker() }
        }
    }.map { it.definingClass }.distinct()
    val holder = classes.classesByType()[pickers.singleOrNull() ?: return emptyList()] ?: return emptyList()
    val constructor = holder.methods.singleOrNull { it.name == "<init>" && it.parameterTypes.isEmpty() } ?: return emptyList()
    return if (constructor.cornerRadii() != null) listOf(constructor) else emptyList()
}

private fun MutableMethod.asksAboutCorners() = implementation!!.instructions.any {
    it.opcode == Opcode.INVOKE_STATIC && (it as ReferenceInstruction).reference.toString() == BUBBLE_CORNERS_HELPER
}

/** The two radii, with one return-void and three locals below this. */
internal fun MutableMethod.validateBubbleCorners(): List<String> {
    val radii = cornerRadii() ?: throw PatchException("Messenger controls: the bubble corner holder ${hookId()} changed its shape")
    val code = implementation!!.instructions.toList()
    if (code.count { it.opcode == Opcode.RETURN_VOID } != 1) throw PatchException("Messenger controls: the bubble corner holder ${hookId()} returns more than once")
    val self = implementation!!.registerCount - 1
    if (self < 3 || self > 15) throw PatchException("Messenger controls: no room for the bubble corners in ${hookId()}")
    return radii
}

/** Rewrites both radii right before the constructor returns. Shared by two switches, so the second finds it in place. */
internal fun MutableMethod.injectBubbleCorners() {
    val (first, second) = validateBubbleCorners()
    if (asksAboutCorners()) return
    val self = implementation!!.registerCount - 1
    val end = implementation!!.instructions.indexOfFirst { it.opcode == Opcode.RETURN_VOID }
    addInstructionsAtControlFlowLabel(end, """
        iget v0, v$self, $first
        iget v1, v$self, $second
        invoke-static {v0, v1}, $BUBBLE_CORNERS_HELPER
        move-result v2
        invoke-static {v1, v0}, $BUBBLE_CORNERS_HELPER
        move-result v1
        iput v2, v$self, $first
        iput v1, v$self, $second
    """.trimIndent())
}
