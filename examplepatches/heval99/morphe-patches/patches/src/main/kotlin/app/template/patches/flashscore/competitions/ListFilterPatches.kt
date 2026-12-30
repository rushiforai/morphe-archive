package app.template.patches.flashscore.competitions

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.flashscore.controls.FlashscoreControlsCategory
import app.template.patches.flashscore.controls.flashscoreControls
import app.template.patches.flashscore.spoiler.STAGE_TYPE_NAMES
import app.template.patches.flashscore.spoiler.flashscoreMatchRowPatch
import app.template.patches.shared.Constants.COMPATIBILITY_FLASHSCORE
import app.template.patches.shared.hevalcontrols.HevalFeature
import app.template.patches.shared.hevalcontrols.HevalFeatureKind
import app.template.patches.shared.hevalcontrols.HevalListFeature
import app.template.patches.shared.hevalcontrols.featurePatch
import com.android.tools.smali.dexlib2.iface.ClassDef

// List filters (2026-12-24, owner request), all off or empty by default. They have no hook of their own: the two in
// EventFilterHooks.kt ask ListRules (extensions/flashscore) for each match. flashscoreMatchRowPatch switches the app to
// its legacy View lists while one of them is on, since the Compose lists pass neither hook. The app keeps the lists it
// built, so a change asks for a restart. Favourites, a competition's own page and team pages stay complete.

/**
 * Finished matches of today. "Finished" is a known result (MatchInfo.isPlayed): the app files postponed, cancelled and
 * abandoned matches under the same type, and those stay. Other days stay complete, and so does a list that would be
 * left empty.
 */
internal val HIDE_FINISHED = HevalFeature(
    id = "flashscore.hide_finished",
    name = "Hide finished matches",
    description = "Hides today's matches that are over; Favourites and other days still show them.",
    category = FlashscoreControlsCategory.LEAGUES,
    default = false,
    restartRequired = true,
    icon = "check",
)

/**
 * Two times of day in the phone's time zone (2026-12-26), for scheduled matches and known results on every day; live,
 * postponed and interrupted matches stay. A list where no match fits stays complete, like one with only finished matches.
 */
internal val START_TIMES = HevalListFeature(
    id = "flashscore.start_times",
    name = "Only show matches between two times",
    description = "Hides every other match until you turn it off, but never live ones or Favourites. A list where nothing fits stays complete.",
    category = FlashscoreControlsCategory.LEAGUES,
    restartRequired = true,
    icon = "clock",
    keywords = "kickoff kick-off start time missing matches empty filter hours",
    kind = HevalFeatureKind.HOURS,
)

/**
 * The app has no field for these types (feed, league and team models checked in 26.12.2), so NameRules reads the
 * competition's name, and for a mixed competition such as friendlies both teams' names.
 */
internal val HIDE_COMPETITION_TYPES: List<HevalFeature> = listOf(
    Triple("women", "Women's", "women's"),
    Triple("youth", "Youth", "youth"),
    Triple("reserves", "Reserves", "reserve team"),
    Triple("friendlies", "Friendlies", "friendly"),
    Triple("lower", "Lower leagues", "lower league"),
).map { (id, label, what) ->
    HevalFeature(
        id = "flashscore.hide_$id",
        name = "Hide $what competitions",
        description = "Hides $what competitions, going by their name.",
        category = FlashscoreControlsCategory.LEAGUES,
        default = false,
        restartRequired = true,
        icon = "eye_off",
        checklist = "Hide competition types",
        label = label,
    )
}

/** The user's own words, matched as whole words against "COUNTRY · Competition" as the app shows it. */
internal val HIDE_COMPETITION_NAMES = HevalListFeature(
    id = "flashscore.hide_names",
    name = "Hide competitions by name",
    description = "Hides competitions with one of your words in the name the app shows.",
    category = FlashscoreControlsCategory.LEAGUES,
    restartRequired = true,
    icon = "eye_off",
    kind = HevalFeatureKind.WORDS,
)

@Suppress("unused")
val hideFinishedMatchesPatch = flashscoreControls.featurePatch(
    HIDE_FINISHED,
    description = "Adds a switch to hide today's finished matches.",
    default = true,
    dependencies = setOf(flashscoreMatchRowPatch, flashscoreEventFilterPatch),
) {}

@Suppress("unused")
val showMatchesByStartTimePatch = flashscoreControls.featurePatch(
    START_TIMES,
    description = "Adds a setting that only shows matches between two times in the match lists.",
    default = true,
    dependencies = setOf(flashscoreMatchRowPatch, flashscoreEventFilterPatch),
) {
    // MatchInfo compares the stage type with these ids.
    val stageTypes = mutableListOf<ClassDef>()
    classDefForEach { if (it.superclass == "Ljava/lang/Enum;" && it.clinitStrings() == STAGE_TYPE_NAMES.toSet()) stageTypes += it }
    val stageType = stageTypes.singleOrNull() ?: throw PatchException("${stageTypes.size} enums name only ${STAGE_TYPE_NAMES.joinToString()}, expected one")
    requireEnumIds(stageType, STAGE_TYPE_NAMES.withIndex().associate { (index, name) -> name to index + 1 })
}

// Five switches in one patch, registered together.
@Suppress("unused")
val hideCompetitionTypesPatch = bytecodePatch(
    name = "Hide competition types",
    description = "Adds switches to hide women's, youth, reserve, friendly and lower league competitions.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FLASHSCORE)

    dependsOn(flashscoreControls.patch, flashscoreMatchRowPatch, flashscoreEventFilterPatch)

    execute {
        HIDE_COMPETITION_TYPES.forEach { flashscoreControls.register(it) }
    }
}

@Suppress("unused")
val hideCompetitionsByNamePatch = flashscoreControls.featurePatch(
    HIDE_COMPETITION_NAMES,
    description = "Hides competitions whose name has one of your words.",
    default = true,
    dependencies = setOf(flashscoreMatchRowPatch, flashscoreEventFilterPatch),
) {}
