package app.template.patches.fotmob.matches

import app.morphe.patcher.patch.PatchException
import app.template.patches.fotmob.competitions.COMPETITION_RULES
import app.template.patches.fotmob.controls.FotMobControlsCategory
import app.template.patches.fotmob.controls.fotMobControls
import app.template.patches.fotmob.countries.fotMobListFiltersPatch
import app.template.patches.fotmob.models.T_MATCH_STATUS
import app.template.patches.fotmob.models.matchStatusConstants
import app.template.patches.fotmob.spoiler.FINISHED_STATUSES
import app.template.patches.shared.hevalcontrols.HevalFeature
import app.template.patches.shared.hevalcontrols.featurePatch

internal val HIDE_FINISHED_MATCHES = HevalFeature(
    id = "fotmob.hide_finished",
    name = "Hide finished matches",
    description = "Hides today's finished matches from the match list, except favourites.",
    category = FotMobControlsCategory.LEAGUES,
    default = false,
    restartRequired = true,
)

// The match list hook of the country and competition filters (fotMobListFiltersPatch, 2026-12-24): while the switch
// is on, a match of today that was played to its end goes, and a competition without a match left goes with it.
// Cancelled, aborted and postponed matches stay, and so do favourite leagues and the matches of favourite teams.
// That holder (LiveMatchesAndLeagueRank) is only built and read by the match list's own view model; match pages, the
// widget, the live update worker and notifications read the matches elsewhere.
@Suppress("unused")
val hideFinishedMatchesPatch = fotMobControls.featurePatch(
    HIDE_FINISHED_MATCHES,
    default = true,
    dependencies = setOf(fotMobListFiltersPatch),
) {
    classDefBy(COMPETITION_RULES)
    // CompetitionRules.PLAYED compares the enum's runtime names.
    val missing = FINISHED_STATUSES - matchStatusConstants(classDefBy(T_MATCH_STATUS)).names
    if (missing.isNotEmpty()) throw PatchException("$T_MATCH_STATUS no longer has the constants $missing")
}
