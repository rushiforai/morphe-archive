package app.template.patches.truecaller.layout

import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.template.patches.shared.addInstructionsChecked
import app.template.patches.shared.hevalcontrols.HevalFeature
import app.template.patches.shared.hevalcontrols.featurePatch
import app.template.patches.truecaller.controls.TruecallerControlsCategory
import app.template.patches.truecaller.controls.truecallerControls
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

internal const val CALL_LOG_TIME = "Lapp/template/extension/truecaller/CallLogTime;"
internal const val CALL_LOG_TIME_HELPER = "morpheCallLogTime"

private const val CONTEXT = "Landroid/content/Context;"
private const val STRING = "Ljava/lang/String;"

/** The call log row's data class prints this first (R8 renames the class). */
private const val ROW_TO_STRING = "CallLogHistoryEntryData(primaryHistoryEventId="

// The new call log's row builder makes each row's time text with one static (Context, long)String call, which answers
// the time for today and otherwise "Yesterday", the weekday or the date. That one call goes to a new helper with the same
// parameters instead: it asks the stock method and passes the text through the extension, which adds the time while the
// feature is on. The stock method itself has another caller and stays as it is.
@Suppress("unused")
val showTimeOnOlderCallsPatch = truecallerControls.featurePatch(
    HevalFeature(
        id = "truecaller.call_log_exact_time",
        name = "Show the time on older calls",
        description = "Shows the time next to the day on older calls in the new call log.",
        category = TruecallerControlsCategory.CALL_LOG,
        default = false,
    ),
    default = true,
) {
    // 1. The row data class, and the method that returns it and formats a time.
    val rows = mutableSetOf<String>()
    classDefForEach { classDef ->
        if (classDef.methods.any { it.name == "toString" && it.parameterTypes.isEmpty() && it.prints(ROW_TO_STRING) }) rows += classDef.type
    }
    val row = rows.singleOrNull() ?: throw PatchException("Expected one class printing \"$ROW_TO_STRING\", found $rows")
    val builders = mutableListOf<Method>()
    classDefForEach { classDef -> builders += classDef.methods.filter { it.returnType == row && it.timeCalls().isNotEmpty() } }
    val stockBuilder = builders.singleOrNull()
        ?: throw PatchException("Expected one call log row builder with a time text, found ${builders.map { "${it.definingClass}->${it.name}" }}")

    // 2. Its one time call, with plain (4-bit) registers.
    val owner = mutableClassDefBy(stockBuilder.definingClass)
    val builder = owner.methods.single {
        it.name == stockBuilder.name && it.returnType == row &&
            it.parameterTypes.map(CharSequence::toString) == stockBuilder.parameterTypes.map(CharSequence::toString)
    }
    val label = "${owner.type}->${builder.name}"
    val call = builder.timeCalls().singleOrNull() ?: throw PatchException("$label formats more than one time")
    val invoke = builder.instructions.elementAt(call)
    val stock = invoke.staticCall()!!
    if (invoke !is FiveRegisterInstruction) throw PatchException("$label: the time call is ${invoke.opcode}, expected invoke-static")

    // 3. The helper (Context, long): the stock text, passed through the extension.
    if (owner.methods.any { it.name == CALL_LOG_TIME_HELPER }) throw PatchException("${owner.type} already has $CALL_LOG_TIME_HELPER")
    val helper = ImmutableMethod(
        owner.type,
        CALL_LOG_TIME_HELPER,
        listOf(CONTEXT, "J").map { ImmutableMethodParameter(it, null, null) },
        STRING,
        AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
        null,
        null,
        MutableMethodImplementation(4),
    ).toMutable().apply {
        addInstructionsChecked(
            0,
            """
                invoke-static { p0, p1, p2 }, ${stock.definingClass}->${stock.name}(${CONTEXT}J)$STRING
                move-result-object v0
                invoke-static { p0, p1, p2, v0 }, $CALL_LOG_TIME->withTime(${CONTEXT}J$STRING)$STRING
                move-result-object v0
                return-object v0
            """,
        )
    }

    owner.methods.add(helper)

    // 4. The row's call asks the helper, with the registers it already has.
    builder.replaceInstruction(
        call,
        "invoke-static { v${invoke.registerC}, v${invoke.registerD}, v${invoke.registerE} }, " +
            "${owner.type}->$CALL_LOG_TIME_HELPER(${CONTEXT}J)$STRING",
    )
}

private fun Method.prints(prefix: String) = implementation?.instructions?.any {
    ((it as? ReferenceInstruction)?.reference as? StringReference)?.string?.startsWith(prefix) == true
} == true

/** Indices of the static (Context, long)String calls. */
private fun Method.timeCalls(): List<Int> = implementation?.instructions?.withIndex()
    ?.filter { (_, instruction) -> instruction.staticCall() != null }?.map { it.index }.orEmpty()

private fun Instruction.staticCall(): MethodReference? {
    if (opcode != Opcode.INVOKE_STATIC && opcode != Opcode.INVOKE_STATIC_RANGE) return null
    val call = (this as? ReferenceInstruction)?.reference as? MethodReference ?: return null
    return call.takeIf { it.returnType == STRING && it.parameterTypes.map(CharSequence::toString) == listOf(CONTEXT, "J") }
}
