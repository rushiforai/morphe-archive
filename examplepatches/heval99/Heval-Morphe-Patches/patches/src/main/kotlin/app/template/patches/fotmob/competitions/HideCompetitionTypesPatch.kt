package app.template.patches.fotmob.competitions

import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.fotmob.controls.FotMobControlsCategory
import app.template.patches.fotmob.controls.fotMobControls
import app.template.patches.fotmob.countries.fotMobListFiltersPatch
import app.template.patches.shared.Constants.COMPATIBILITY_FOTMOB
import app.template.patches.shared.hevalcontrols.HevalFeature
import app.template.patches.shared.hevalcontrols.HevalFeatureKind
import app.template.patches.shared.hevalcontrols.HevalListFeature
import app.template.patches.shared.hevalcontrols.featurePatch

internal const val COMPETITION_RULES = "Lapp/template/extension/fotmob/CompetitionRules;"

private fun type(key: String, label: String, what: String) = HevalFeature(
    id = "fotmob.hide_$key",
    name = "Hide $what competitions",
    description = "Hides $what competitions from match lists, leagues and search, except favourites.",
    checklist = "Hide competition types",
    label = label,
    category = FotMobControlsCategory.LEAGUES,
    default = false,
    restartRequired = true,
)

internal val COMPETITION_TYPE_FEATURES = listOf(
    type("women", "Women's", "women's"),
    type("youth", "Youth", "youth"),
    type("reserves", "Reserves", "reserve"),
    type("friendlies", "Friendlies", "friendly"),
    type("lower", "Lower leagues", "lower league"),
)

internal val HIDDEN_COMPETITION_NAMES = HevalListFeature(
    id = "fotmob.hide_names",
    name = "Hide competitions by name",
    description = "Hides competitions with one of your words in their name, except favourites.",
    category = FotMobControlsCategory.LEAGUES,
    restartRequired = true,
    keywords = "filter words friendlies women youth",
    kind = HevalFeatureKind.WORDS,
)

// Two filters next to "Hidden countries" and "Hidden competitions" (2026-12-24), on the same hook sites
// (fotMobListFiltersPatch, ListFilterHooks.kt; the rules are CompetitionRules in extensions/fotmob). Women's:
// FotMob's own marks, League's "female" flag in the leagues list and the teams' gender in the match lists (the
// parser puts the league's gender there and leaves the league's flag false), then the name. Youth, reserves and friendlies have
// no mark, so they go by the English name of the competition or its parent (NameRules). Own words also match the
// name on screen. Lower leagues go by country and name too (CompetitionKinds.isLowerLeague): no app has a field for the division.
// Name rules never touch a cup. Favourite leagues and the matches of favourite teams stay; the Leagues tab is never emptied.
@Suppress("unused")
val hideCompetitionTypesPatch = bytecodePatch(
    name = "Hide competition types",
    description = "Adds switches that hide women's, youth, reserve, friendly and lower league competitions.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FOTMOB)

    dependsOn(fotMobControls.patch, fotMobListFiltersPatch)

    execute {
        classDefBy(COMPETITION_RULES)
        COMPETITION_TYPE_FEATURES.forEach { fotMobControls.register(it) }
    }
}

@Suppress("unused")
val hideCompetitionsByNamePatch = fotMobControls.featurePatch(
    HIDDEN_COMPETITION_NAMES,
    description = "Hides competitions whose name has one of the words you type in Patch settings.",
    default = true,
    dependencies = setOf(fotMobListFiltersPatch),
) {
    classDefBy(COMPETITION_RULES)
}
