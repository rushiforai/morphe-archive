package app.template.patches.scores365.spoiler

import app.template.patches.scores365.controls.Scores365ControlsCategory
import app.template.patches.shared.hevalcontrols.HevalFeature
import app.template.patches.shared.hevalcontrols.HevalListFeature

/** The master switch: the marking toggles and every surface below depend on it. */
internal val SPOILER_FREE_MODE = HevalFeature(
    id = "scores365.spoiler_free",
    calm = true,
    name = "Spoiler-free mode",
    description = "Hides the scores and alerts of matches and competitions you mark, until full time.",
    category = Scores365ControlsCategory.SPOILER_FREE,
    icon = "eye_off",
)

private fun spoilerSurface(id: String, name: String, description: String) = HevalFeature(
    id = id,
    calm = true,
    name = name,
    description = description,
    category = Scores365ControlsCategory.SPOILER_FREE,
    icon = "eye_off",
    dependencies = listOf(SPOILER_FREE_MODE.id),
)

// One switch per surface, each on by default and each off while the master switch is off, so the
// user chooses what gets hidden. A hook checks its own surface (SpoilerFree.isSurfaceOn): the ids
// and the SURFACE_* order must match SpoilerFree.SURFACE_FEATURES in extensions/scores365.
internal val SPOILER_NOTIFICATIONS = spoilerSurface(
    "scores365.spoiler_notifications", "Hide alerts for marked matches",
    "Blocks every alert about marked matches and competitions, the full-time one too.",
)
internal val SPOILER_LISTS = spoilerSurface(
    "scores365.spoiler_lists", "Hide scores in match lists",
    "Shows the kickoff time instead of the score in match lists for marked matches.",
)
internal val SPOILER_MATCH_HEADER = spoilerSurface(
    "scores365.spoiler_match_header", "Hide scores on match pages",
    "Hides the score, tabs and goals of a marked match's page.",
)
internal val SPOILER_STATUS = spoilerSurface(
    "scores365.spoiler_status", "Hide match status",
    "Hides the minute of marked matches in lists and on the match page.",
)
internal val SPOILER_WINNER = spoilerSurface(
    "scores365.spoiler_winner", "Hide the winner",
    "Hides the result line, winner and qualify marks of marked matches.",
)
internal val SPOILER_OTHER = spoilerSurface(
    "scores365.spoiler_other", "Hide scores on other screens",
    "Hides the scores of marked matches in brackets, tips, team pages and head to head, and their highlight videos.",
)
internal val SPOILER_STANDINGS = spoilerSurface(
    "scores365.spoiler_standings", "Hide standings during marked matches",
    "Hides the standings that would give away a marked match.",
)

/** Read by SpoilerFree only (the shared rule), so it has no hook of its own. */
internal val SPOILER_KEEP_FINAL = HevalFeature(
    id = "scores365.spoiler_keep_final",
    name = "Keep final scores hidden",
    description = "Keeps the scores of marked matches hidden after full time too.",
    category = Scores365ControlsCategory.SPOILER_FREE,
    default = false,
    icon = "eye_off",
    dependencies = listOf(SPOILER_FREE_MODE.id),
)

/** The marks themselves (game and competition ids): SpoilerFree.MATCHES and COMPETITIONS. */
internal val SPOILER_EVENTS = HevalListFeature(
    id = "scores365.spoiler_events",
    name = "Marked matches",
    description = "Remove a match here to show its score again.",
    category = Scores365ControlsCategory.SPOILER_FREE,
    icon = "eye_off",
    dependencies = listOf(SPOILER_FREE_MODE.id),
)
internal val SPOILER_COMPETITIONS = HevalListFeature(
    id = "scores365.spoiler_competitions",
    name = "Marked competitions",
    description = "Remove a competition here to show its scores again.",
    category = Scores365ControlsCategory.SPOILER_FREE,
    icon = "eye_off",
    dependencies = listOf(SPOILER_FREE_MODE.id),
)

/** Every feature this patch registers, in registration order (the master first). */
internal val SPOILER_FEATURES = listOf(
    SPOILER_FREE_MODE, SPOILER_NOTIFICATIONS, SPOILER_LISTS, SPOILER_MATCH_HEADER, SPOILER_STATUS, SPOILER_WINNER,
    SPOILER_OTHER, SPOILER_STANDINGS, SPOILER_KEEP_FINAL, SPOILER_EVENTS, SPOILER_COMPETITIONS,
)
