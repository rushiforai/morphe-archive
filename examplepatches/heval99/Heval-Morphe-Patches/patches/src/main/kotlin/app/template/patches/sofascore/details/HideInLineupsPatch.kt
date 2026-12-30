package app.template.patches.sofascore.details

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.string
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.template.patches.shared.Constants.COMPATIBILITY_SOFASCORE
import app.template.patches.shared.addInstructionsAtControlFlowLabelChecked
import app.template.patches.shared.hevalcontrols.HevalFeature
import app.template.patches.sofascore.controls.SOFASCORE_LINEUPS
import app.template.patches.sofascore.controls.SofascoreControlsCategory
import app.template.patches.sofascore.controls.sofascoreControls
import app.template.patches.sofascore.countries.methodReference
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference

private const val PLAYER_DATA = "Lcom/sofascore/model/mvvm/model/PlayerData;"
private const val STRING = "Ljava/lang/String;"
private const val INTEGER = "Ljava/lang/Integer;"
private const val DOUBLE = "Ljava/lang/Double;"

private fun inLineups(id: String, label: String, name: String, description: String) = HevalFeature(
    id = "sofascore.$id",
    name = name,
    description = description,
    category = SofascoreControlsCategory.MATCH_PAGE,
    default = false,
    icon = "eye_off",
    checklist = "Hide in line-ups",
    label = label,
)

internal val HIDE_IN_LINEUPS = listOf(
    inLineups("lineup_hide_ratings", "Ratings", "Hide ratings in line-ups", "Hides the player ratings in football line-ups."),
    inLineups(
        "lineup_hide_events", "Goals, cards and subs", "Hide goals, cards and subs in line-ups",
        "Hides the goal, assist, card and substitution icons in football line-ups.",
    ),
)

private fun dataClassText(prefix: String) = listOf(string(prefix, StringComparisonType.STARTS_WITH))

// The line-ups' three data classes, by the text of their generated toString (26.12.07: i9e, bae and gae).
internal object LineupPitchPlayerFingerprint : Fingerprint(
    name = "toString", returnType = STRING, parameters = listOf(), filters = dataClassText("LineupFieldPlayerUIModel(id="),
)
internal object LineupListChipFingerprint : Fingerprint(
    name = "toString", returnType = STRING, parameters = listOf(), filters = dataClassText("LineupsListPlayerChipData(showRating="),
)
internal object LineupListPlayerFingerprint : Fingerprint(
    name = "toString", returnType = STRING, parameters = listOf(), filters = dataClassText("LineupsListPlayerUiModel(playerId="),
)

/** The full constructors' parameters, in the order of the toString text; null is a class R8 renamed. */
private val PITCH_PARAMETERS = listOf(
    "I", STRING, INTEGER, STRING, "Z", DOUBLE, DOUBLE, "Z", STRING, STRING, STRING, STRING, STRING, STRING,
    null, INTEGER, "Z", "I", "I", "I", "Z", DOUBLE, null,
)
private val CHIP_PARAMETERS = listOf("Z", DOUBLE, DOUBLE, "Z", DOUBLE, INTEGER, STRING, STRING, STRING, STRING, STRING, STRING)
private val ROW_PARAMETERS = listOf("I", STRING, STRING, "Z", null, null, null, null, null, STRING, "Z", "I")

/** What a constructor argument passes through: its position (1 is the first after the new object) and the smali type. */
private class Value(val position: Int, val filter: String, val type: String)

private fun rating(position: Int, type: String = "Z") = Value(position, "rating", type)
private fun event(position: Int, type: String = "I") = Value(position, "event", type)

/** The one place that builds a [type] from a player ([PLAYER_DATA] is the method's first parameter) and that call. */
private fun BytecodePatchContext.playerBuilder(type: String, parameters: List<String?>): Pair<MutableMethod, Int> {
    fun MethodReference.builds(): Boolean {
        val found = parameterTypes.map(CharSequence::toString)
        return definingClass == type && name == "<init>" && found.size == parameters.size &&
            found.zip(parameters).all { (actual, expected) -> if (expected == null) actual.startsWith("L") else actual == expected }
    }
    val sites = mutableListOf<Pair<String, Method>>()
    classDefForEach { classDef ->
        classDef.methods.forEach { method ->
            if (method.parameterTypes.firstOrNull()?.toString() != PLAYER_DATA) return@forEach
            if (method.implementation?.instructions?.any { it.methodReference()?.builds() == true } == true) sites += classDef.type to method
        }
    }
    val (owner, site) = sites.singleOrNull() ?: throw PatchException("${sites.size} methods build a $type from a player, expected one")
    val method = mutableClassDefBy(owner).methods.single {
        it.name == site.name && it.returnType == site.returnType && it.parameterTypes.map(CharSequence::toString) == site.parameterTypes.map(CharSequence::toString)
    }
    val calls = method.instructions.indices.filter { method.instructions[it].methodReference()?.builds() == true }
    val call = calls.singleOrNull() ?: throw PatchException("$owner->${site.name} builds a $type ${calls.size} times, expected once")
    if (method.instructions[call].opcode != Opcode.INVOKE_DIRECT_RANGE) throw PatchException("$owner->${site.name}: unexpected call of $type.<init>")
    return method to call
}

/** The register of the new object in the constructor call at [call]; the arguments follow it one by one. */
private fun MutableMethod.newObject(call: Int) = (instructions[call] as RegisterRangeInstruction).startRegister

/** Passes [values] of the constructor call at [call], whose new object is in v[first], through Lineups right before it. */
private fun MutableMethod.filterArguments(call: Int, first: Int, values: List<Value>) {
    addInstructionsAtControlFlowLabelChecked(
        call,
        values.joinToString("\n") {
            val v = "v${first + it.position}"
            val primitive = it.type.length == 1
            val type = if (primitive) it.type else "Ljava/lang/Object;"
            "invoke-static/range { $v .. $v }, $SOFASCORE_LINEUPS->${it.filter}($type)$type\n" +
                if (primitive) "move-result $v" else "move-result-object $v\ncheck-cast $v, ${it.type}"
        },
    )
}

/**
 * The app's "copy to an immutable list" (kotlinx's toImmutableList) for its list type [type]: the static method that
 * answers an Iterable that already is one unchanged, and copies any other.
 */
internal fun BytecodePatchContext.listCopy(type: String): MethodReference {
    val found = mutableListOf<Method>()
    classDefForEach { classDef ->
        classDef.methods.forEach { method ->
            if (method.returnType == type && AccessFlags.STATIC.isSet(method.accessFlags) && method.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/Iterable;") &&
                method.implementation?.instructions?.any { it.opcode == Opcode.INSTANCE_OF && ((it as ReferenceInstruction).reference as TypeReference).type == type } == true
            ) found += method
        }
    }
    val copy = found.singleOrNull() ?: throw PatchException("${found.size} methods copy an Iterable to $type, expected one")
    return ImmutableMethodReference(copy.definingClass, copy.name, listOf("Ljava/lang/Iterable;"), type)
}

// Sofascore draws a football player on the pitch and in the line-up lists from a small model it builds out of the
// match's player data, one method each. The switches change the arguments of those constructor calls: values the
// screens already get for a player without a rating, goal or card. Other sports have their own tables (untouched).
@Suppress("unused")
val hideInLineupsPatch = bytecodePatch(
    name = "Hide in line-ups",
    description = "Adds switches to hide ratings or goals, cards and subs in football line-ups.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SOFASCORE)

    dependsOn(sofascoreControls.patch)

    execute {
        classDefBy(SOFASCORE_LINEUPS)
        val pitchType = LineupPitchPlayerFingerprint.originalMethod.definingClass
        val (pitch, pitchCall) = playerBuilder(pitchType, PITCH_PARAMETERS)
        val rowType = LineupListPlayerFingerprint.originalMethod.definingClass
        val (row, rowCall) = playerBuilder(rowType, ROW_PARAMETERS)
        val chipType = LineupListChipFingerprint.originalMethod.definingClass
        val (chip, chipCall) = playerBuilder(chipType, CHIP_PARAMETERS)
        if (chip.definingClass != row.definingClass || chip.name != row.name || chipCall >= rowCall) throw PatchException("the line-up row does not build its own chip")

        // A row's goals and cards, and its substitutions, are two of the app's own immutable lists.
        val rowParameters = row.instructions[rowCall].methodReference()!!.parameterTypes.map(CharSequence::toString)
        val icons = rowParameters[4]
        if (rowParameters[5] != icons) throw PatchException("$rowType: the goals and the substitutions are different lists")
        val copy = listCopy(icons)

        // The row first: its call comes after the chip's in the same method.
        val firstOfRow = row.newObject(rowCall)
        row.addInstructionsAtControlFlowLabelChecked(
            rowCall,
            listOf(5, 6).joinToString("\n") {
                val v = "v${firstOfRow + it}"
                "invoke-static/range { $v .. $v }, $SOFASCORE_LINEUPS->icons(Ljava/util/List;)Ljava/util/List;\nmove-result-object $v\n" +
                    "invoke-static/range { $v .. $v }, $copy\nmove-result-object $v"
            },
        )
        row.filterArguments(rowCall, firstOfRow, listOf(rating(4)))
        row.filterArguments(chipCall, row.newObject(chipCall), listOf(rating(1), rating(5, DOUBLE)))

        val cards = pitch.instructions[pitchCall].methodReference()!!.parameterTypes[14].toString()
        pitch.filterArguments(
            pitchCall,
            pitch.newObject(pitchCall),
            listOf(
                rating(5), rating(17), rating(22, DOUBLE),
                event(15, cards), event(16, INTEGER), event(18), event(19), event(20),
            ),
        )

        HIDE_IN_LINEUPS.forEach(sofascoreControls::register)
    }
}
