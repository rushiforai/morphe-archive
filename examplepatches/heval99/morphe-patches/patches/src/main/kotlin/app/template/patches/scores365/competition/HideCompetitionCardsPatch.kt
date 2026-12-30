package app.template.patches.scores365.competition

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.scores365.controls.SCORES365_EXTENSION
import app.template.patches.scores365.controls.Scores365ControlsCategory
import app.template.patches.scores365.controls.scores365Controls
import app.template.patches.scores365.matchpage.fillStub
import app.template.patches.shared.Constants.COMPATIBILITY_365SCORES
import app.template.patches.shared.addInstructionsAtControlFlowLabelChecked
import app.template.patches.shared.hevalcontrols.HevalFeature
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

internal const val SCORES365_COMPETITION_CARDS = "Lapp/template/extension/scores365/CompetitionCards;"
internal const val CARD_HELPER = "Lcom/scores365/entitys/competitionsDetailsCards/CompetitionDetailsData\$CardHelper;"

/** The switches: key, shown name and card type (CompetitionCards.CARDS lists the same ones). */
internal val COMPETITION_CARDS: List<Triple<String, String, String>> = listOf(
    Triple("featured_match", "featured match", "FeaturedMatch"),
    Triple("top_players", "top players", "TopPlayers"),
    Triple("top_teams", "top teams", "TopTeams"),
    Triple("transfers", "latest transfers", "LatestTransfers"),
    Triple("team_of_the_week", "team of the week", "TeamOfTheWeek"),
    Triple("newcomers", "newcomers", "Newcomers"),
    Triple("videos", "videos", "Videos"),
    Triple("news", "news preview", "NewsPreview"),
    Triple("standings", "standings preview", "StandingsPreview"),
)

internal val COMPETITION_CARD_FEATURES: List<HevalFeature> = COMPETITION_CARDS.map { (key, title, _) ->
    HevalFeature(
        id = "scores365.hide_competition_card_$key",
        name = "Hide $title",
        description = if (key == "videos") "Hides the videos card on competition pages. Special tournament pages keep it."
        else "Hides the $title card on competition pages.",
        checklist = "Hide competition page cards",
        label = if (key == "videos") "Videos, except on special tournaments" else title.replaceFirstChar(Char::uppercase),
        category = Scores365ControlsCategory.COMPETITION_PAGES,
        default = false,
        icon = "eye_off",
    )
}

private fun Instruction.methodRef() = (this as? ReferenceInstruction)?.reference as? MethodReference

/**
 * The competition page's row builder (15.0.4: cu3.r0()): puts every card the server sent into a HashMap by
 * its order, sorts it and adds each card's rows by card type.
 */
internal object CompetitionRowsFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    parameters = listOf(),
    strings = listOf("entityType", "entityId"),
    custom = { method, _ ->
        method.implementation?.instructions?.any { insn ->
            insn.methodRef()?.let { it.definingClass == CARD_HELPER && it.name == "getTeamOfTheWeek" } == true
        } == true
    },
)

// The cards leave the map before it is sorted, so a hidden card looks like one the competition does not have.
@Suppress("unused")
val hideCompetitionCards365Patch = bytecodePatch(
    name = "Hide competition cards",
    description = "Adds switches to hide cards on competition pages.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_365SCORES)

    dependsOn(scores365Controls.patch)

    extendWith(SCORES365_EXTENSION)

    execute {
        val rows = CompetitionRowsFingerprint.method
        val where = "${rows.definingClass}->${rows.name}"
        val code = rows.instructions.toList()
        val lastPut = code.indices.lastOrNull { index ->
            code[index].methodRef()?.let { it.definingClass == "Ljava/util/HashMap;" && it.name == "put" } == true
        } ?: throw PatchException("$where: no card map")
        val cards = (code[lastPut] as FiveRegisterInstruction).registerC
        val sortAt = (lastPut + 1..minOf(lastPut + 3, code.lastIndex)).firstOrNull { index ->
            code[index].opcode == Opcode.INVOKE_STATIC && code[index].methodRef()?.parameterTypes?.map(CharSequence::toString) == listOf("Ljava/util/Map;") &&
                (code[index] as FiveRegisterInstruction).registerC == cards
        } ?: throw PatchException("$where: the card map is not sorted right after its last card")
        val type = code.mapNotNull { it.methodRef()?.takeIf { ref -> ref.name == "getCardType" && ref.parameterTypes.isEmpty() } }
            .distinctBy { "${it.definingClass}${it.returnType}" }.singleOrNull() ?: throw PatchException("$where: no single card type read")
        val names = classDefBy(type.returnType).methods.single { it.name == "<clinit>" }.implementation!!.instructions
            .mapNotNull { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string }.toSet()
        val missing = COMPETITION_CARDS.map { it.third }.filter { it !in names }
        if (missing.isNotEmpty()) throw PatchException("the card type ${type.returnType} has no $missing")
        if (cards > 15) throw PatchException("$where: the card map is in v$cards")

        fillStub(
            SCORES365_COMPETITION_CARDS, "typeOf",
            """
                check-cast p0, ${type.definingClass}
                invoke-interface { p0 }, ${type.definingClass}->getCardType()${type.returnType}
                move-result-object p0
                return-object p0
            """.trimIndent(),
        )
        rows.addInstructionsAtControlFlowLabelChecked(sortAt, "invoke-static { v$cards }, $SCORES365_COMPETITION_CARDS->hide(Ljava/util/Map;)V")

        COMPETITION_CARD_FEATURES.forEach { scores365Controls.register(it) }
    }
}
