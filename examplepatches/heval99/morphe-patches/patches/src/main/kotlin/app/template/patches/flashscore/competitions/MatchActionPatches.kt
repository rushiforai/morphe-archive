package app.template.patches.flashscore.competitions

import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resource.resourceId
import app.template.patches.flashscore.controls.FlashscoreControlsCategory
import app.template.patches.flashscore.controls.flashscoreControls
import app.template.patches.flashscore.spoiler.flashscoreMatchRowPatch
import app.template.patches.shared.hevalcontrols.HevalFeature
import app.template.patches.shared.hevalcontrols.featurePatch

// Two more entries in the long-press dialog of a match row (2026-12-24, owner request), next to spoiler-free mode's and
// "Hide this competition" (MatchActions in extensions/flashscore; the dialog and the long press are
// flashscoreMatchRowPatch's). Both read the row's event through flashscoreMatchDataPatch's accessors and build the match
// link like the app's share button: https://<string/share_domain>/r/?t=1&id=<event id>.

/** string/share_domain ("flashscore.com"), looked up by name at runtime. */
internal const val SHARE_DOMAIN = "share_domain"

internal val COPY_MATCH = HevalFeature(
    id = "flashscore.copy_match",
    name = "Copy match details",
    description = "Adds \"Copy match details\" to the long-press dialog of a match. Uses the app's older match lists.",
    category = FlashscoreControlsCategory.LISTS,
    default = false,
    restartRequired = true,
    icon = "copy",
)

/** Opens the calendar app's own "new event" screen (ACTION_INSERT), so no permission is needed. */
internal val ADD_TO_CALENDAR = HevalFeature(
    id = "flashscore.calendar",
    name = "Add to calendar",
    description = "Adds \"Add to calendar\" to the long-press dialog of a match that has not started. Uses the app's older match lists.",
    category = FlashscoreControlsCategory.LISTS,
    default = false,
    restartRequired = true,
    icon = "clock",
)

@Suppress("unused")
val copyMatchDetailsPatch = flashscoreControls.featurePatch(
    COPY_MATCH,
    description = "Lets you copy a match's teams, score, start and link. Uses the app's older match lists.",
    default = true,
    dependencies = setOf(flashscoreMatchRowPatch, flashscoreMatchDataPatch),
) {
    resourceId(ResourceType.STRING, SHARE_DOMAIN)
}

@Suppress("unused")
val addToCalendarPatch = flashscoreControls.featurePatch(
    ADD_TO_CALENDAR,
    description = "Lets you add an upcoming match to your calendar. Uses the app's older match lists.",
    default = true,
    dependencies = setOf(flashscoreMatchRowPatch, flashscoreMatchDataPatch),
) {
    resourceId(ResourceType.STRING, SHARE_DOMAIN)
}
