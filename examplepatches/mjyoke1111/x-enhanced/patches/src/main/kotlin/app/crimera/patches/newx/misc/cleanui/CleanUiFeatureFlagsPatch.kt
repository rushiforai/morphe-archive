package app.crimera.patches.newx.misc.cleanui

import app.crimera.patches.newx.misc.featureflags.featureFlagPatch
import app.crimera.patches.newx.misc.featureflags.setNewXFeatureFlagWhenEnabled
import app.crimera.patches.newx.misc.featureflags.setNewXFeatureFlagsWhenEnabled
import app.crimera.patches.newx.settings.Categories
import app.crimera.patches.newx.settings.newXSettings
import app.crimera.patches.newx.utils.Constants.COMPATIBILITY_NEW_X
import app.crimera.patches.newx.utils.unsupportedOnMount
import app.crimera.patches.settings.settingStrings
import app.crimera.patches.settings.toggle
import app.morphe.patcher.patch.patch

private const val HIDE_COMMUNITY_NOTES_SETTING = "newx.content.hide_community_notes"
private const val HIDE_SPORTS_ELECTION_SETTING = "newx.content.hide_sports_election_clutter"
private const val DISABLE_BRANDED_EFFECTS_SETTING = "newx.content.disable_branded_effects"
private const val ENABLE_ARTICLES_AUDIO_SETTING = "newx.content.enable_articles_audio"
private const val NESTED_QUOTE_PREVIEWS_SETTING = "newx.content.nested_quote_previews"

private val COMMUNITY_NOTES_FLAGS =
    listOf(
        "birdwatch_consumption_enabled",
        "birdwatch_contribution_enabled",
    )

private val SPORTS_ELECTION_FLAGS =
    listOf(
        "android_x_lite_nfl_hub_home_tab_enabled",
        "android_x_lite_mlb_hub_home_tab_enabled",
        "x_sports_dash_item_enabled",
        "x_sports_post_context_enabled",
        "x_elections_post_context_enabled",
    )

private val BRANDED_EFFECTS_FLAGS =
    listOf(
        "x_lite_branded_features_hashmoji_enabled",
        "x_lite_branded_features_custom_like_animation_enabled",
    )

@Suppress("unused")
val newXCleanUiFeatureFlagsPatch =
    patch(
        name = "NewX: Clean UI feature flags",
        description = "Adds toggles to hide Community Notes, sports/election clutter, and branded hashmojis/like effects, or enable Articles audio and nested quote previews.",
    ) {
        unsupportedOnMount()
        compatibleWith(COMPATIBILITY_NEW_X)
        category("NewX patches")
        dependsOn(featureFlagPatch)

        newXSettings {
            category(Categories.CONTENT) {
                toggle(
                    id = HIDE_COMMUNITY_NOTES_SETTING,
                    strings = settingStrings("piko_newx_hide_community_notes"),
                    order = 420,
                    defaultValue = false,
                    rebootApp = true,
                )
                toggle(
                    id = HIDE_SPORTS_ELECTION_SETTING,
                    strings = settingStrings("piko_newx_hide_sports_election_clutter"),
                    order = 430,
                    defaultValue = false,
                    rebootApp = true,
                )
                toggle(
                    id = DISABLE_BRANDED_EFFECTS_SETTING,
                    strings = settingStrings("piko_newx_disable_branded_effects"),
                    order = 440,
                    defaultValue = false,
                    rebootApp = true,
                )
                toggle(
                    id = ENABLE_ARTICLES_AUDIO_SETTING,
                    strings = settingStrings("piko_newx_enable_articles_audio"),
                    order = 450,
                    defaultValue = false,
                    rebootApp = true,
                )
                toggle(
                    id = NESTED_QUOTE_PREVIEWS_SETTING,
                    strings = settingStrings("piko_newx_nested_quote_previews"),
                    order = 460,
                    defaultValue = false,
                    rebootApp = true,
                )
            }
        }

        execute {
            setNewXFeatureFlagsWhenEnabled(
                flagNames = COMMUNITY_NOTES_FLAGS,
                settingId = HIDE_COMMUNITY_NOTES_SETTING,
                valueWhenEnabled = false,
            )
            setNewXFeatureFlagsWhenEnabled(
                flagNames = SPORTS_ELECTION_FLAGS,
                settingId = HIDE_SPORTS_ELECTION_SETTING,
                valueWhenEnabled = false,
            )
            setNewXFeatureFlagsWhenEnabled(
                flagNames = BRANDED_EFFECTS_FLAGS,
                settingId = DISABLE_BRANDED_EFFECTS_SETTING,
                valueWhenEnabled = false,
            )
            setNewXFeatureFlagWhenEnabled(
                flagName = "xlite_articles_audio_enabled",
                settingId = ENABLE_ARTICLES_AUDIO_SETTING,
                valueWhenEnabled = true,
            )
            setNewXFeatureFlagWhenEnabled(
                flagName = "android_ui_nested_quote_tweet_preview_enabled",
                settingId = NESTED_QUOTE_PREVIEWS_SETTING,
                valueWhenEnabled = true,
            )
        }
    }
