package app.template.patches.flashscore.competitions

import app.template.patches.flashscore.controls.FlashscoreControlsCategory
import app.template.patches.flashscore.controls.flashscoreControls
import app.template.patches.flashscore.spoiler.flashscoreMatchRowPatch
import app.template.patches.shared.hevalcontrols.HevalFeature
import app.template.patches.shared.hevalcontrols.HevalListFeature
import app.template.patches.shared.hevalcontrols.featurePatch

/**
 * The switch: the long-press entry and the filter. Off by default (owner 2026-11-23, quick-hide
 * actions must be off by default): a long press on a match row stays stock until the user turns it
 * on. The registered default only reaches users with no saved choice.
 */
internal val HIDE_COMPETITIONS = HevalFeature(
    id = "flashscore.hide_competitions",
    name = "Hide competitions",
    description = "Adds \"Hide this competition\" to the long-press dialog of a match.",
    category = FlashscoreControlsCategory.LEAGUES,
    default = false,
    // As for Spoiler-free mode: only the app's older lists have the long press, and it picks a list when it starts.
    restartRequired = true,
    icon = "eye_off",
)

/** The hidden competitions (template ids, labelled by league name), picked here by sport and type or from a match. */
internal val HIDDEN_COMPETITIONS = HevalListFeature(
    id = "flashscore.hidden_competitions",
    name = "Hidden competitions",
    // Inactive until "Hide competitions" is on (it starts off), so the text says so.
    description = "Pick what to hide by sport and type (needs \"Hide competitions\" on).",
    category = FlashscoreControlsCategory.LEAGUES,
    icon = "eye_off",
    dependencies = listOf(HIDE_COMPETITIONS.id),
)

internal val HIDDEN_COUNTRIES = HevalListFeature(
    id = "flashscore.hidden_countries",
    name = "Hide countries",
    description = "Hides the countries you pick from the match lists; Favourites still show them.",
    category = FlashscoreControlsCategory.LEAGUES,
    restartRequired = true,
    icon = "globe",
)

internal val ONLY_SHOW_COUNTRIES = HevalFeature(
    id = "flashscore.hidden_countries_only",
    name = "Only show picked countries",
    description = "Shows only the countries you pick, plus international competitions.",
    category = FlashscoreControlsCategory.LEAGUES,
    default = false,
    restartRequired = true,
    icon = "globe",
)

internal val HIDDEN_COUNTRIES_IN_SPORT = HevalListFeature(
    id = "flashscore.hidden_countries_sport",
    name = "Hide countries in one sport",
    description = "Hides a country in the sport you pick it under, and keeps it in the others.",
    category = FlashscoreControlsCategory.LEAGUES,
    restartRequired = true,
    icon = "globe",
)

internal val COUNTRY_FEATURES = listOf(HIDDEN_COUNTRIES, ONLY_SHOW_COUNTRIES, HIDDEN_COUNTRIES_IN_SPORT)

internal val COMPETITION_FEATURES = listOf(HIDE_COMPETITIONS, HIDDEN_COMPETITIONS)

// Hide competitions (2026-11-14, stage B2, owner request), like Sofascore's and FotMob's: selected in Manager,
// category "Match filters", a switch (flashscore.hide_competitions) and the Patch settings list
// flashscore.hidden_competitions that depends on it (edit or clear it there). The user marks a competition by
// long-pressing a match row ("Hide this competition" / "Show this competition" in the row dialog shared with
// Spoiler-free mode, flashscoreMatchRowPatch). Read on every list rebuild, so no restart.
// 1. The filter: the app's event filter (26.11.6: nz4.s()Ljava/util/ArrayList;, the only method with the string
//    "FILTER_EVENTS: ") builds a fresh ArrayList of event entities (one new-instance, the register every
//    return-object returns), runs the app's own filters, then casts its list filter (26.11.6: gg7) out of a field
//    and sorts. Right after that check-cast it calls CompetitionFilter.filterEvents(filter, list), which drops the
//    events of hidden competitions in place; both returns follow (no branch from before the cast lands after it).
//    Every match list reads its events there (Today/Live, Favourites, sports, custom), and a league's header goes
//    with its events. The insertion is not right before each return because the method overwrites p0 (the filter)
//    on one path before returning; the cast point is the one site where both the list and the filter are live.
// 2. Favourites: a list whose filter type (gg7's only ex8 field) is the enum constant named FILTER_MYFS is never
//    filtered, so starred matches stay in Favourites (FotMob keeps favourites too; Sofascore hides them). Matches
//    of a hidden competition the user starred still leave the other lists.
// 3. The key is the league's template id (LeagueModel field read by its only ()Z method, the "is my league" check
//    that passes it with the sport id to a static (I, String)Z; Flashscore keys pinned leagues by it, e.g.
//    "1_198_dYlOSQOD"), which stays the same across seasons and stages. The league id (LeagueModel.a, read after
//    "', id='" in its toString) is built as "<sportId>;<header>" by the feed parser and its header part can name a
//    stage, so it is only the fallback key when an event has no template id; both forms are checked and both are
//    removed on "Show this competition". The app's own LeagueRowModel (toString "LeagueRowModel(sportId=") gets
//    mhc.f as tournamentTemplateId, next to mhc.l (tournamentId, the season) and mhc.e (tournamentStageId), so the
//    key covers every season and stage; the feed-key enum names it TEMPLATE_ID (key ZH; the emulator stored
//    "1_8bP2bXmH"). Label (fixed after the 2026-11-14 emulator run, which saved the key as the label): the feed's
//    NAME (mhc.b, after "LeagueModel{name='") is not sent for list leagues, so the label is NAME_PART_1 · NAME_PART_2
//    (mhc.h · mhc.j, the header's prefix and league name), resolved through the feed-key enum and the holder's key
//    switch (leagueFeedFields); NAME is the fallback. filterEvents re-reports the label of each hidden league once
//    per process, so a label saved as the key is corrected the next time its matches are filtered.
// 4. The match lists cache their filtered events per list, and no safe refresh trigger was found, so the dialog
//    shows a toast that the change applies when the list reloads.
// The R8 names (event entity -> model -> league holder -> league and its fields, the filter's type field) are
// resolved here and written into CompetitionFilter's stub accessors. Not covered: team and competition pages, the
// Compose lists, search, the widget and notifications.
// 5. Both hooks and the accessors live in EventFilterHooks.kt since 2026-12-24; the second hook also takes a hidden
//    competition off the main screen's competition list, which this patch missed before.
@Suppress("unused")
val hideCompetitionsPatch = flashscoreControls.featurePatch(
    HIDE_COMPETITIONS,
    description = "Hides matches of the competitions you pick.",
    default = true,
    dependencies = setOf(flashscoreMatchRowPatch, flashscoreEventFilterPatch),
) {
    flashscoreControls.register(HIDDEN_COMPETITIONS)
}

// Hide countries (2026-12-24, owner request), on the two list hooks of "Hide competitions" (CountryFilter in
// extensions/flashscore). The feed has no country id: a competition's header names it in the app's language, so the
// key is the ISO code of that name. Favourites, competition pages and team pages stay complete, and the main
// screen's list of competitions never ends up empty.
@Suppress("unused")
val hideCountriesPatch = flashscoreControls.featurePatch(
    HIDDEN_COUNTRIES,
    description = "Hides the countries you pick in Patch settings from the match lists.",
    default = true,
    dependencies = setOf(flashscoreMatchRowPatch, flashscoreEventFilterPatch),
) {
    flashscoreControls.register(ONLY_SHOW_COUNTRIES)
    flashscoreControls.register(HIDDEN_COUNTRIES_IN_SPORT)
}
