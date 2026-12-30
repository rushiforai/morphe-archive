package app.template.patches.flashscore.misc.clock

import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.template.patches.flashscore.controls.FlashscoreControlsCategory
import app.template.patches.flashscore.controls.flashscoreControls
import app.template.patches.shared.Constants.COMPATIBILITY_FLASHSCORE
import app.template.patches.shared.addInstructionsWithLabelsChecked
import app.template.patches.shared.hevalcontrols.HevalFeature
import app.template.patches.shared.hevalcontrols.featurePatch
import app.template.patches.shared.requireNoBranchTargetAt
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

internal const val CLOCK_TEXT = "Lapp/template/extension/flashscore/ClockText;"

internal val TIME_12_HOUR = HevalFeature(
    id = "flashscore.time_12_hour",
    name = "12-hour time",
    description = "Shows match times like 8:45 PM.",
    category = FlashscoreControlsCategory.DISPLAY,
    default = false,
    restartRequired = true,
    icon = "clock",
)

/** The "Date order" choice, with the options of Sofascore's; "Normal" is the app's own 31.12.2026. */
internal val FLASHSCORE_DATE_ORDER_FEATURES: List<HevalFeature> = listOf(
    "day" to "Day first (31/12/2026)",
    "month" to "Month first (12/31/2026)",
    "year" to "Year first (2026-12-31)",
).map { (id, title) ->
    HevalFeature(
        id = "flashscore.date_order_$id",
        name = title,
        description = "Shows dates in this order.",
        category = FlashscoreControlsCategory.DISPLAY,
        default = false,
        restartRequired = true,
        icon = "clock",
        choice = "Date order",
    )
}

private const val KOTLIN_DATE_TIME = "Lkotlinx/datetime/LocalDateTime;"
private const val JAVA_DATE_TIME = "Ljava/time/LocalDateTime;"
private const val STRING = "Ljava/lang/String;"

/** How many formatters the app has: two of the time, two of day and month, two with the year (26.12.2). */
internal const val TIME_FORMATTERS = 2
internal const val SHORT_DATE_FORMATTERS = 2
internal const val LONG_DATE_FORMATTERS = 2

internal fun Method.isDateTimeText() =
    returnType == STRING && implementation != null && parameterTypes.map(CharSequence::toString) == listOf(KOTLIN_DATE_TIME)

private fun Instruction.methodRef() = (this as? ReferenceInstruction)?.reference as? MethodReference

private fun Method.reads(getter: String) =
    implementation!!.instructions.any { insn -> insn.methodRef()?.let { it.definingClass == JAVA_DATE_TIME && it.name == getter } == true }

internal class DateTimeTexts(val times: List<Method>, val shortDates: List<Method>, val longDates: List<Method>)

/**
 * The app's hand-written formatters, among [methods]' (kotlinx LocalDateTime)String ones, by the java.time getters they
 * call. A long date either writes day, month and year itself or adds the year to a short one's answer. The one that
 * writes the year alone stays stock.
 */
internal fun dateTimeTexts(methods: List<Method>): DateTimeTexts {
    val times = methods.filter { it.reads("getHour") }
    val dates = methods.filter { it.reads("getDayOfMonth") }
    val (whole, short) = dates.partition { it.reads("getYear") }
    val composed = methods.filter { method ->
        method !in dates && method.reads("getYear") && method.implementation!!.instructions.any { insn ->
            insn.methodRef()?.let { ref -> short.any { it.definingClass == ref.definingClass && it.name == ref.name && ref.returnType == STRING } } == true
        }
    }
    return DateTimeTexts(times, short, whole + composed)
}

private fun BytecodePatchContext.findDateTimeTexts(): DateTimeTexts {
    val methods = mutableListOf<Method>()
    classDefForEach { classDef -> methods += classDef.methods.filter { it.isDateTimeText() } }
    return dateTimeTexts(methods)
}

/** kotlinx LocalDateTime's field with the java.time value (a library class that keeps its name; its field does not). */
private fun BytecodePatchContext.javaValue(): FieldReference = classDefBy(KOTLIN_DATE_TIME).fields
    .filter { it.type == JAVA_DATE_TIME && !AccessFlags.STATIC.isSet(it.accessFlags) }
    .let { found -> found.singleOrNull() ?: throw PatchException("$KOTLIN_DATE_TIME has ${found.size} $JAVA_DATE_TIME fields, expected one") }

private fun BytecodePatchContext.mutable(method: Method): MutableMethod = mutableClassDefBy(method.definingClass).methods.single {
    it.name == method.name && it.returnType == STRING && it.isDateTimeText()
}

/** Refuses the site when it has no local register at entry or a jump back to its start. */
private fun MutableMethod.checkSite(what: String) = apply {
    // The date is the last (or only) parameter; a virtual formatter has `this` before it.
    val parameters = if (AccessFlags.STATIC.isSet(accessFlags)) 1 else 2
    if (implementation!!.registerCount <= parameters) throw PatchException("$definingClass->$name has no local register for the $what hook")
    requireNoBranchTargetAt(0, "$what hook")
}

/** At entry: return ClockText.[answer](date), unless it is null (stock). v0 is a local; nothing is live yet. */
private fun MutableMethod.answer(answer: String, value: FieldReference) {
    val date = if (AccessFlags.STATIC.isSet(accessFlags)) "p0" else "p1"
    addInstructionsWithLabelsChecked(
        0,
        """
            iget-object v0, $date, $KOTLIN_DATE_TIME->${value.name}:$JAVA_DATE_TIME
            invoke-static { v0 }, $CLOCK_TEXT->$answer($JAVA_DATE_TIME)$STRING
            move-result-object v0
            if-eqz v0, :heval_stock
            return-object v0
        """,
        ExternalLabel("heval_stock", getInstruction(0)),
    )
}

private fun requireCount(found: List<Method>, count: Int, what: String) {
    if (found.size != count) {
        throw PatchException("${found.size} $what formatters, expected $count: ${found.map { "${it.definingClass}->${it.name}" }}")
    }
}

// 12-hour time and Date order (2026-12-24, owner request). The app ignores the phone's 24-hour setting and date format: it
// writes "20:45", "31.12." and "31.12.2026" by hand from kotlinx's LocalDateTime, in one formatter each for the View and
// the Compose screens (26.12.2: ei9.k, pi9.Y; bi9.k, mi9.u; ai9.k, mi9.t). Each starts with a call that answers the
// user's form, or null for the stock code. Their texts are only shown, joined or compared with a text of the same
// formatter; nothing reads them back (all callers checked in 26.12.2).
@Suppress("unused")
val twelveHourTimePatch = flashscoreControls.featurePatch(
    TIME_12_HOUR,
    description = "Shows match times with AM and PM.",
    default = true,
) {
    classDefBy(CLOCK_TEXT)
    val value = javaValue()
    val times = findDateTimeTexts().times
    requireCount(times, TIME_FORMATTERS, "time")
    times.map { mutable(it).checkSite("12-hour time") }.forEach { it.answer("time", value) }
}

@Suppress("unused")
val flashscoreDateOrderPatch = bytecodePatch(
    name = "Date order",
    description = "Adds a setting to show dates in the order you choose.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FLASHSCORE)

    dependsOn(flashscoreControls.patch)

    execute {
        classDefBy(CLOCK_TEXT)
        val value = javaValue()
        val texts = findDateTimeTexts()
        requireCount(texts.shortDates, SHORT_DATE_FORMATTERS, "day and month")
        requireCount(texts.longDates, LONG_DATE_FORMATTERS, "full date")
        val short = texts.shortDates.map { mutable(it).checkSite("Date order") }
        val long = texts.longDates.map { mutable(it).checkSite("Date order") }
        short.forEach { it.answer("shortDate", value) }
        long.forEach { it.answer("longDate", value) }

        FLASHSCORE_DATE_ORDER_FEATURES.forEach { flashscoreControls.register(it) }
    }
}
