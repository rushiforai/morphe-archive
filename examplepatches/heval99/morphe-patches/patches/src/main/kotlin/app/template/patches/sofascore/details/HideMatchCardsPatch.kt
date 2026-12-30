package app.template.patches.sofascore.details

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.shared.Constants.COMPATIBILITY_SOFASCORE
import app.template.patches.shared.hevalcontrols.HevalFeature
import app.template.patches.sofascore.controls.SofascoreControlsCategory
import app.template.patches.sofascore.controls.sofascoreControls

/**
 * The "Hide match cards" switches: a key, the row title and the Details module enum names the card
 * stands for (DetailModules.CARDS in the extension lists the same ones). Every switch starts off.
 */
internal val MATCH_CARDS: List<Triple<String, String, List<String>>> = listOf(
    Triple("compare_teams", "team comparison", listOf("COMPARE_TEAMS", "COMPARE_TROPHIES", "TENNIS_COMPARE", "MMA_COMPARISON_INFO")),
    Triple("team_form", "team form", listOf("TEAM_FORM", "MMA_PREMATCH_FORM")),
    Triple("head_to_head", "head-to-head", listOf("PREMATCH_H2H")),
    Triple("featured_players", "featured players", listOf("FEATURED_PLAYERS")),
    Triple("community_corner", "community corner", listOf("EDITOR_COMMUNITY_CORNER")),
    Triple("tennis_ranking", "tennis ranking", listOf("TENNIS_RANKING")),
    Triple("offer_banners", "offer banners", listOf("NBA_BANNER", "PROMOTION_BANNER", "TORNEO_BANNER", "OFFERS_BANNER")),
)

internal val MATCH_CARD_FEATURES: List<Pair<List<String>, HevalFeature>> = MATCH_CARDS.map { (key, title, modules) ->
    modules to HevalFeature(
        id = "sofascore.hide_card_$key",
        name = "Hide $title",
        description = "Hides the $title card on match pages.",
        checklist = "Hide match page cards",
        label = title.replaceFirstChar(Char::uppercase),
        category = SofascoreControlsCategory.MATCH_PAGE,
        default = false,
        icon = "eye_off",
    )
}

// Several Heval Controls features in one patch (2026-12-18). The cards are Details modules, dropped by
// enum constant name at the shared module list hook (DetailHooks.kt, DetailModules.filterModules); a
// switch is registered only while the app's module enum still has one of its names, so no switch is
// shown that could change nothing. With every switch off the hook answers the stock list.
@Suppress("unused")
val hideMatchCardsPatch = bytecodePatch(
    name = "Hide match cards",
    description = "Adds switches to hide cards on the match page.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SOFASCORE)

    dependsOn(sofascoreControls.patch, detailModulesHookPatch)

    execute {
        val known = detailModuleNames()
        val present = MATCH_CARD_FEATURES.filter { (modules, _) -> modules.any { it in known } }
        if (present.isEmpty()) throw PatchException("The Details module enum has none of the match card modules")
        present.forEach { (_, feature) -> sofascoreControls.register(feature) }
    }
}
