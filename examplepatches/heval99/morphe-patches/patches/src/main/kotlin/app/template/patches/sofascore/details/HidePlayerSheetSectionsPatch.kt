package app.template.patches.sofascore.details

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.string
import app.template.patches.shared.Constants.COMPATIBILITY_SOFASCORE
import app.template.patches.shared.addInstructionsChecked
import app.template.patches.shared.hevalcontrols.HevalFeature
import app.template.patches.shared.hevalcontrols.returnString
import app.template.patches.sofascore.controls.SOFASCORE_PLAYER_SHEET
import app.template.patches.sofascore.controls.SofascoreControlsCategory
import app.template.patches.sofascore.controls.sofascoreControls
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference

/** A checklist entry and the text its section classes' generated toString starts with. */
internal class SheetSection(val key: String, label: String, description: String, val classes: List<String>) {
    val feature = HevalFeature(
        id = "sofascore.sheet_hide_$key",
        name = "Hide the ${label.lowercase()} on player sheets",
        description = description,
        category = SofascoreControlsCategory.MATCH_PAGE,
        default = false,
        icon = "eye_off",
        checklist = "Hide player sheet sections",
        label = label,
    )
}

internal val SHEET_SECTIONS = listOf(
    SheetSection("heatmap", "Heatmap", "Hides the heatmap when you tap a player on a match page.", listOf("Heatmap(points=")),
    SheetSection("rating", "Rating breakdown", "Hides the rating breakdown when you tap a player.", listOf("RatingBreakdown(data=")),
    SheetSection(
        "shotmap", "Shot map", "Hides the shot map when you tap a player on a match page.",
        listOf("FootballShotmap(playerId=", "BasketballShotmap(shots=", "HockeyShotmap(playerId="),
    ),
    SheetSection("compare", "Compared heatmaps", "Hides the heatmaps when you compare two players.", listOf("CompareHeatmaps(firstPlayerHeatmapPoints=")),
)

// The state of the player sheet (26.12.07: rch), by its generated toString; its one constructor takes the sections.
internal object PlayerSheetStateFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
    filters = listOf(string("PESMState(selectedPlayer=", StringComparisonType.STARTS_WITH)),
)

// The sheet is a lazy list with one item per section of its state and no separator items, so a section that is not in
// the state's list is not drawn and leaves nothing behind. Every state (first load, compare, a chosen category) goes
// through the one constructor. The section classes are renamed, so their names are looked up here and handed over.
@Suppress("unused")
val hidePlayerSheetSectionsPatch = bytecodePatch(
    name = "Hide player sheet sections",
    description = "Adds switches to hide the heatmap, rating breakdown and shot map of a player.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SOFASCORE)

    dependsOn(sofascoreControls.patch)

    execute {
        val prefixes = SHEET_SECTIONS.flatMap { it.classes }
        val found = prefixes.associateWith { mutableListOf<String>() }
        classDefForEach { classDef ->
            classDef.methods.filter { it.name == "toString" && it.parameterTypes.isEmpty() }.forEach { method ->
                method.implementation?.instructions?.forEach { instruction ->
                    val text = ((instruction as? ReferenceInstruction)?.reference as? StringReference)?.string
                    if (text != null) found[text]?.add(classDef.type)
                }
            }
        }
        val state = PlayerSheetStateFingerprint.originalMethod.definingClass
        val constructor = mutableClassDefBy(state).methods.singleOrNull { it.name == "<init>" }
            ?: throw PatchException("$state has several constructors, expected one")
        val sections = constructor.parameterTypes.map(CharSequence::toString)
        if (sections.size != 3 || sections.any { it.length < 2 }) throw PatchException("$state.<init> takes $sections, expected three objects")
        val list = sections[1]
        val copy = listCopy(list)

        val classes = SHEET_SECTIONS.flatMap { section ->
            section.classes.map { prefix ->
                val type = found.getValue(prefix).singleOrNull()
                    ?: throw PatchException("${found.getValue(prefix).size} classes say \"$prefix\", expected one")
                "${section.key}\t${type.removePrefix("L").removeSuffix(";").replace('/', '.')}"
            }
        }
        mutableClassDefBy(SOFASCORE_PLAYER_SHEET).methods
            .single { it.name == "classes" && it.parameterTypes.isEmpty() }
            .returnString(classes.joinToString("\n"))

        // At the start: p2 is replaced before the constructor checks and stores it.
        constructor.addInstructionsChecked(
            0,
            """
                invoke-static/range { p2 .. p2 }, $SOFASCORE_PLAYER_SHEET->keep(Ljava/util/List;)Ljava/util/List;
                move-result-object p2
                invoke-static/range { p2 .. p2 }, $copy
                move-result-object p2
            """.trimIndent(),
        )
        SHEET_SECTIONS.forEach { sofascoreControls.register(it.feature) }
    }
}
