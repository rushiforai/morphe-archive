package app.crimera.patches.newx.timeline

import app.crimera.patches.newx.settings.Categories
import app.crimera.patches.newx.settings.newXSettings
import app.crimera.patches.newx.timeline.postfilter.newXTimelineTextModelAdapterPatch
import app.crimera.patches.newx.utils.Constants.COMPATIBILITY_NEW_X
import app.crimera.patches.newx.utils.unsupportedOnMount
import app.crimera.patches.settings.choice
import app.crimera.patches.settings.settingStrings
import app.crimera.patches.settings.singleChoice
import app.crimera.patches.settings.toggle
import app.morphe.patcher.patch.patch

@Suppress("unused")
val newXTimelinePostTypeFiltersPatch =
    patch(
        name = "NewX: Timeline post-type filters",
        description = "Adds toggles to hide reposts, quote posts, and social-proof recommendations in timelines.",
    ) {
        unsupportedOnMount()
        compatibleWith(COMPATIBILITY_NEW_X)
        category("NewX patches")
        dependsOn(newXTimelineTextModelAdapterPatch, newXTimelineFilterPatch)

        newXSettings {
            category(Categories.TIMELINE) {
                singleChoice(
                    id = "newx.timeline.hide_reposts",
                    strings = settingStrings("piko_newx_hide_reposts"),
                    order = 350,
                    defaultValue = "off",
                    options =
                        listOf(
                            choice("off", "piko_newx_hide_reposts_off"),
                            choice("for_you", "piko_newx_hide_reposts_for_you"),
                            choice("all", "piko_newx_hide_reposts_all"),
                        ),
                )
                toggle(
                    id = "newx.timeline.hide_quote_tweets",
                    strings = settingStrings("piko_newx_hide_quote_tweets"),
                    order = 360,
                    defaultValue = false,
                )
                toggle(
                    id = "newx.timeline.hide_social_proof",
                    strings = settingStrings("piko_newx_hide_social_proof"),
                    order = 370,
                    defaultValue = false,
                )
            }
        }
    }
