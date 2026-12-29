package app.crimera.patches.newx.timeline.postfilter

import app.crimera.patches.newx.settings.Categories
import app.crimera.patches.newx.settings.newXToggle
import app.crimera.patches.newx.timeline.newXTimelineFilterPatch
import app.crimera.patches.newx.utils.Constants.COMPATIBILITY_NEW_X
import app.crimera.patches.newx.utils.unsupportedOnMount
import app.crimera.patches.settings.settingStrings
import app.morphe.patcher.patch.patch

@Suppress("unused")
val hideEngagementBaitPatch =
    patch(
        name = "NewX: Hide engagement bait",
        description = "Hides posts written to farm likes, reposts and replies from NewX timelines.",
    ) {
        unsupportedOnMount()
        compatibleWith(COMPATIBILITY_NEW_X)
        category("NewX patches")
        dependsOn(newXTimelineTextModelAdapterPatch, newXTimelineFilterPatch)

        newXToggle(
            id = "newx.content.hide_engagement_bait",
            category = Categories.CONTENT,
            strings = settingStrings("piko_newx_hide_engagement_bait_title", summary = "piko_newx_hide_engagement_bait_summary"),
            order = 410,
            defaultValue = true,
        )
    }
