package app.template.patches.sofascore.details

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.shared.Constants.COMPATIBILITY_SOFASCORE
import app.template.patches.shared.addInstructionsChecked
import app.template.patches.shared.hevalcontrols.HevalFeature
import app.template.patches.shared.requireNoBranchTargetAt
import app.template.patches.sofascore.controls.SOFASCORE_COMPETITION_CARDS
import app.template.patches.sofascore.controls.SofascoreControlsCategory
import app.template.patches.sofascore.controls.sofascoreControls
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

internal const val LEAGUE_DETAILS_FRAGMENT = "Lcom/sofascore/results/league/fragment/details/LeagueDetailsFragment;"

/**
 * The "Hide competition cards" switches: a key, the row title and the card enum names it stands for
 * (CompetitionCards.CARDS in the extension lists the same ones). Every switch starts off. The page's
 * promotion banners have no switch: Block marketing notifications already keeps those views hidden.
 */
internal val COMPETITION_CARDS: List<Triple<String, String, List<String>>> = listOf(
    Triple("player_of_the_season", "player of the season", listOf("PLAYER_OF_THE_SEASON", "PLAYER_OF_THE_SEASON_RACE")),
    Triple("team_of_the_week", "team of the week", listOf("TOTW")),
    Triple("top_performances", "top performances", listOf("TOP_PERFORMANCES", "TOP_WEEKLY_PERFORMERS")),
    Triple("player_updates", "player updates", listOf("PLAYER_UPDATES", "LATEST_PLAYER_UPDATES")),
    Triple("popular_players", "popular players", listOf("POPULAR_PLAYERS")),
    Triple("featured_match", "featured match", listOf("FEATURED_EVENT")),
    Triple("previous_winners", "previous winners", listOf("PREVIOUS_WINNERS")),
    Triple("goat_vote", "GOAT vote", listOf("GOAT_VOTE")),
    Triple("contributors", "contributor notes", listOf("CROWDSOURCING_CREATED_BY", "EDITOR_COVERAGE_NEEDED")),
)

internal val COMPETITION_CARD_FEATURES: List<Pair<List<String>, HevalFeature>> = COMPETITION_CARDS.map { (key, title, cards) ->
    cards to HevalFeature(
        id = "sofascore.hide_competition_card_$key",
        name = "Hide $title",
        description = "Hides the $title card on competition pages.",
        checklist = "Hide competition page cards",
        label = title.replaceFirstChar(Char::uppercase),
        category = SofascoreControlsCategory.PAGES,
        default = false,
        icon = "eye_off",
    )
}

// The competition page's card builder (26.12.07: j0(List, state)ArrayList): turns a list of card constants
// into views by ordinal. The page calls it twice, for the cards above and below its season list, after
// choosing the cards per sport; no other code of the page reads the constants.
internal object CompetitionCardsBuilderFingerprint : Fingerprint(
    definingClass = LEAGUE_DETAILS_FRAGMENT,
    returnType = "Ljava/util/ArrayList;",
    parameters = listOf("Ljava/util/List;", "L"),
)

// The cards are dropped by enum constant name before they become views, so a hidden card leaves no gap,
// like a card the app itself leaves out for a sport. With every switch off the stock list goes on.
@Suppress("unused")
val hideCompetitionCardsPatch = bytecodePatch(
    name = "Hide competition cards",
    description = "Adds switches to hide cards on the competition page.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SOFASCORE)

    dependsOn(sofascoreControls.patch)

    execute {
        val cardEnum = enumWith("TOP_WEEKLY_PERFORMERS", listOf("HEADER_VIEW", "FOOTER_VIEW", "TOTW"), "competition card")
        val builder = CompetitionCardsBuilderFingerprint.method
        val casts = builder.implementation!!.instructions.count {
            it.opcode == Opcode.CHECK_CAST && ((it as ReferenceInstruction).reference as TypeReference).type == cardEnum.type
        }
        if (casts != 1) throw PatchException("${builder.definingClass}->${builder.name} casts $casts times to ${cardEnum.type}, expected once")
        val known = cardEnum.constantNames()
        val present = COMPETITION_CARD_FEATURES.filter { (cards, _) -> cards.any { it in known } }
        if (present.isEmpty()) throw PatchException("${cardEnum.type} has none of the competition cards")

        builder.requireNoBranchTargetAt(0, "competition card filter")
        builder.addInstructionsChecked(
            0,
            """
                invoke-static/range { p1 .. p1 }, $SOFASCORE_COMPETITION_CARDS->filter(Ljava/util/List;)Ljava/util/List;
                move-result-object p1
            """,
        )
        present.forEach { (_, feature) -> sofascoreControls.register(feature) }
    }
}
