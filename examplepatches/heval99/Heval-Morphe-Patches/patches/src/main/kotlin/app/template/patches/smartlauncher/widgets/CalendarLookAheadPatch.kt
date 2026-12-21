package app.template.patches.smartlauncher.widgets

import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resource.resourceId
import app.template.patches.shared.Constants.COMPATIBILITY_SMARTLAUNCHER
import app.template.patches.smartlauncher.misc.argumentRegisters
import app.template.patches.smartlauncher.misc.constantArgument
import app.template.patches.smartlauncher.misc.replaceConstantArgument
import app.template.patches.smartlauncher.misc.signature.spoofSignaturePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/** The calendar widget options' "look-ahead days" slider title. */
internal const val CALENDAR_LOOK_AHEAD_TITLE = "prefCalendarLookaheadDaysTitle"

/** Stock slider: 7 to 21 days in steps of 7 (the widget's default is 14). */
internal const val STOCK_LOOK_AHEAD_MIN = 7
internal const val STOCK_LOOK_AHEAD_MAX = 21
internal const val LOOK_AHEAD_STEP = 7

/** 13 weeks, about three months. */
internal const val LONGER_LOOK_AHEAD_MAX = 91

/** Slider row constructor arguments, `this` first: (setting, title, min, max, step, formatter, defaults mask). */
private const val TITLE_ARG = 2
private const val MIN_ARG = 3
private const val MAX_ARG = 4
private const val STEP_ARG = 5

private val CONSTS = setOf(Opcode.CONST_4, Opcode.CONST_16, Opcode.CONST)

private fun Instruction.methodRef() = (this as? ReferenceInstruction)?.reference as? MethodReference

/** A slider row constructor: (setting object, title, min, max, step, formatter object, defaults mask). */
private fun Instruction.isSliderRow(): Boolean {
    val ref = methodRef() ?: return false
    val params = ref.parameterTypes.map(CharSequence::toString)
    return (opcode == Opcode.INVOKE_DIRECT || opcode == Opcode.INVOKE_DIRECT_RANGE) && ref.name == "<init>" &&
        params.size == 7 && params[0].startsWith("L") && params.subList(1, 5) == listOf("I", "I", "I", "I") &&
        params[5].startsWith("L") && params[6] == "I"
}

private fun Method.loadsLiteralAndBuildsSlider(literal: Int): Boolean {
    val code = implementation?.instructions ?: return false
    return code.any { it.opcode in CONSTS && (it as NarrowLiteralInstruction).narrowLiteral == literal } && code.any { it.isSliderRow() }
}

/**
 * Each calendar widget keeps its own look-ahead setting (default 14 days), and its options offer a slider for it that
 * stops at 21 days, so events further ahead are never listed. The slider row is built as `new SliderRow(setting, title,
 * 7, 21, 7, ...)`; its maximum becomes 91 days (13 weeks). The widget's default and any value already chosen stay as
 * they are, and the event query adds the number of days to today as it is.
 */
@Suppress("unused")
val calendarLookAheadPatch = bytecodePatch(
    name = "Longer calendar look-ahead",
    description = "Lets the calendar widget show events up to 13 weeks ahead.",
) {
    compatibleWith(COMPATIBILITY_SMARTLAUNCHER)

    // The app exits at start when its signature is not the original one.
    dependsOn(spoofSignaturePatch)

    execute {
        val what = "Longer calendar look-ahead"
        val title = resourceId(ResourceType.STRING, CALENDAR_LOOK_AHEAD_TITLE).toInt()
        val candidates = mutableListOf<Pair<String, Method>>()
        classDefForEach { classDef ->
            classDef.methods.filter { it.loadsLiteralAndBuildsSlider(title) }.forEach { candidates += classDef.type to it }
        }
        if (candidates.size != 1) {
            throw PatchException("$what: expected one method that builds a slider titled string/$CALENDAR_LOOK_AHEAD_TITLE, found ${candidates.size}")
        }
        val (type, found) = candidates.single()
        val method = mutableClassDefBy(type).methods.single {
            it.name == found.name && it.returnType == found.returnType &&
                it.parameterTypes.map(CharSequence::toString) == found.parameterTypes.map(CharSequence::toString)
        }

        // The slider row whose title argument is that string.
        val code = method.instructions.toList()
        val rows = code.indices.filter { index ->
            code[index].isSliderRow() && runCatching { method.constantArgument(index, TITLE_ARG, what).second }.getOrNull() == title
        }
        if (rows.size != 1) throw PatchException("$what: expected one slider row titled string/$CALENDAR_LOOK_AHEAD_TITLE in $type, found ${rows.size}")
        val row = rows.single()
        if (code[row].argumentRegisters().size != 8) throw PatchException("$what: the slider row in $type does not take 7 arguments")

        val min = method.constantArgument(row, MIN_ARG, what).second
        val step = method.constantArgument(row, STEP_ARG, what).second
        if (min != STOCK_LOOK_AHEAD_MIN || step != LOOK_AHEAD_STEP) {
            throw PatchException("$what: the slider in $type goes from $min in steps of $step, expected $STOCK_LOOK_AHEAD_MIN and $LOOK_AHEAD_STEP")
        }
        method.replaceConstantArgument(row, MAX_ARG, expected = STOCK_LOOK_AHEAD_MAX, replacement = LONGER_LOOK_AHEAD_MAX, what = what)
    }
}
