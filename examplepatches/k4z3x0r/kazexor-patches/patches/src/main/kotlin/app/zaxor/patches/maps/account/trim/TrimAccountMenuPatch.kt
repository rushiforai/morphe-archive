package app.zaxor.patches.maps.account.trim

import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction35c
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.maps.shared.Constants.COMPATIBILITY_MAPS
import app.zaxor.patches.maps.microg.MicrogSelection

/**
 * Every row before its own call is set up identically: `move-object vN, v6`
 * then `check-cast vN, Lolm;`. Cutting a span whose end anchor is the NEXT
 * kept row's own call must therefore stop two instructions short of that
 * call, so the next row's own (identical-looking, but unique BY POSITION
 * since it is the one right before its own distinctly-named call) setup
 * survives.
 */
private const val ROW_SETUP_LENGTH = 2

/**
 * Removes [start, end) and checks, before touching anything, that the span is
 * made of WHOLE rows: the instruction in front of it finishes a row (its list
 * add) or builds the list, and the span's own last instruction is a row's list
 * add. A cut that ends one row short would otherwise leave that row's
 * move-result behind with no call in front of it -- which the dex verifier
 * rejects, taking the whole builder class (and Maps' startup) with it. An
 * earlier version of this patch shipped exactly that in the legacy builder,
 * where rows have no setup instructions and ROW_SETUP_LENGTH does not apply.
 */
private fun MutableMethod.removeWholeRows(
    start: Int,
    end: Int,
    what: String,
    listType: String,
    listCtorType: String = listType,
) {
    if (end <= start) throw PatchException("$what span is empty or inverted ($start..$end)")
    val instructions = implementation!!.instructions
    fun call(i: Int) = ((instructions[i] as? ReferenceInstruction)?.reference as? MethodReference)
    fun isRowAdd(i: Int) = call(i)?.let { it.definingClass == listType && it.name == "i" } == true
    fun isListCtor(i: Int) = call(i)?.let { it.definingClass == listCtorType && it.name == "<init>" } == true
    if (!isRowAdd(start - 1) && !isListCtor(start - 1)) throw PatchException("$what span does not start at a row boundary")
    if (!isRowAdd(end - 1)) throw PatchException("$what span does not end with a whole row")
    removeInstructions(start, end - start)
}

/**
 * Removes, from [start] to [end], every whole row built by a call [builtBy] matches, and
 * only those: Customization screen adds its own row right after Settings, and depending on
 * the order patches run in it may already be there. A row runs from just after the previous
 * row's add to its own add on the same list; [start] must be right after Settings' own add.
 */
private fun MutableMethod.removeRowsBuilt(start: Int, end: Int, expected: Int, what: String, listType: String, builtBy: (MethodReference) -> Boolean) {
    val instructions = implementation!!.instructions
    fun call(i: Int) = ((instructions[i] as? ReferenceInstruction)?.reference as? MethodReference)
    val list = (instructions[start - 1] as Instruction35c).registerC
    val rows = mutableListOf<IntRange>()
    var rowStart = start
    for (i in start until end) {
        val c = call(i) ?: continue
        if (c.definingClass == listType && c.name == "i" && (instructions[i] as Instruction35c).registerC == list) {
            rows += rowStart..i
            rowStart = i + 1
        }
    }
    if (rowStart != end) throw PatchException("$what: code after the last row before the list is finished")
    val doomed = rows.filter { row -> row.any { i -> call(i)?.let(builtBy) == true } }
    if (doomed.size != expected) throw PatchException("$what: expected $expected rows to remove, found ${doomed.size}")
    doomed.asReversed().forEach { removeWholeRows(it.first, it.last + 1, what, listType) }
}

private val HELP_AND_FEEDBACK: (MethodReference) -> Boolean = { it.definingClass == "Lbruq;" && it.name == "aa" }
private val HELP_AND_FEEDBACK_2647: (MethodReference) -> Boolean = { it.definingClass == "Lbtto;" && it.name == "aD" }
private val HELP_AND_FEEDBACK_2649: (MethodReference) -> Boolean = { it.definingClass == "Lbuqi;" && it.name == "bk" }
private val YOUR_DATA: (MethodReference) -> Boolean =
    { it.definingClass == "Lomf;" && it.name == "a" && it.parameterTypes.isEmpty() && it.returnType == "Lbrdm;" }
private val YOUR_DATA_2647: (MethodReference) -> Boolean =
    { it.definingClass == "Lool;" && it.name == "a" && it.parameterTypes.isEmpty() && it.returnType == "Lbrlr;" }
private val YOUR_DATA_2649: (MethodReference) -> Boolean =
    { it.definingClass == "Lopj;" && it.name == "a" && it.parameterTypes.isEmpty() && it.returnType == "Lbrnx;" }

@Suppress("unused")
val trimAccountMenuPatch = bytecodePatch(
    name = "Trim account menu",
    description = "Removes Your Timeline, Location sharing, Your data in Maps and Help & feedback " +
        "from the account sheet. Left out with Add microG-RE support, whose account features need them.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)

    execute {
        if (MicrogSelection.replaces(this, "Trim account menu")) return@execute
        val is2647 = packageMetadata.versionName == "26.47.00.1022347503"
        val is2649 = packageMetadata.versionName == "26.49.00.1032234246"
        val listType = when {
            is2649 -> "Lbxcc;"
            is2647 -> "Lbwzs;"
            else -> "Lbwpw;"
        }
        val listCtorType = if (is2649) "Lbxbv;" else listType
        val help = when {
            is2649 -> HELP_AND_FEEDBACK_2649
            is2647 -> HELP_AND_FEEDBACK_2647
            else -> HELP_AND_FEEDBACK
        }
        val yourData = when {
            is2649 -> YOUR_DATA_2649
            is2647 -> YOUR_DATA_2647
            else -> YOUR_DATA
        }
        fun <T> pick(v2644: T, v2647: T, v2649: T): T = when {
            is2649 -> v2649
            is2647 -> v2647
            else -> v2644
        }
        // Modern builder: three independent cuts, each a pure removal -- the
        // rows on both sides of every cut are left completely alone, so
        // nothing needs to be reconstructed.
        pick(CustomActionsListFingerprint, CustomActionsListFingerprint2647, CustomActionsListFingerprint2649).let { fp ->
            val m = fp.instructionMatches
            val start = m.first().index + 1
            val end = m.last().index - ROW_SETUP_LENGTH
            fp.method.removeWholeRows(start, end, "custom-actions", listType, listCtorType)
        }
        pick(CommonActionsListFingerprint, CommonActionsListFingerprint2647, CommonActionsListFingerprint2649).let { fp ->
            val m = fp.instructionMatches
            val start = m[1].index + 1 // right after the list's OWN constructor call, m[0]
            val end = m.last().index - ROW_SETUP_LENGTH
            fp.method.removeWholeRows(start, end, "common-actions", listType, listCtorType)
        }
        pick(SettingsRowAddFingerprint, SettingsRowAddFingerprint2647, SettingsRowAddFingerprint2649).let { fp ->
            val m = fp.instructionMatches
            val start = m[2].index + 1 // right after Settings' own row-add
            val end = m.last().index   // right at the list finalize
            fp.method.removeRowsBuilt(start, end, 1, "Help & feedback", listType, help)
        }

        // Legacy builder: neither span references the ambiguous constructor
        // call, so ordering between these two and the modern builder's three
        // above does not matter -- each computes its own indices fresh, in
        // its own class's method, right before applying its own mutation.
        pick(LegacySettingsRowAddFingerprint, LegacySettingsRowAddFingerprint2647, LegacySettingsRowAddFingerprint2649).let { fp ->
            val m = fp.instructionMatches
            val start = m[2].index + 1 // right after Settings' own row-add
            val end = m.last().index   // right at the list finalize
            fp.method.removeRowsBuilt(start, end, 2, "legacy Settings", listType) { help(it) || yourData(it) }
        }
        pick(LegacyYourProfileFingerprint, LegacyYourProfileFingerprint2647, LegacyYourProfileFingerprint2649).let { fp ->
            val m = fp.instructionMatches
            val start = m[2].index + 1 // right after Your profile's own row-add
            // Legacy rows call straight through a typed register -- no setup
            // instructions -- so the kept row starts AT its own call.
            val end = m.last().index
            fp.method.removeWholeRows(start, end, "legacy Your-profile", listType, listCtorType)
        }
    }
}
