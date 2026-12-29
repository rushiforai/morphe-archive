/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.morphe.patches.youtube.layout.hide.channelblacklist

import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.misc.fix.proto.fixProtoLibraryPatch
import app.morphe.patches.shared.misc.litho.filter.addLithoFilter
import app.morphe.patches.shared.misc.settings.preference.InputType
import app.morphe.patches.shared.misc.settings.preference.NonInteractivePreference
import app.morphe.patches.shared.misc.settings.preference.PreferenceCategory
import app.morphe.patches.shared.misc.settings.preference.PreferenceScreenPreference
import app.morphe.patches.shared.misc.settings.preference.PreferenceScreenPreference.Sorting
import app.morphe.patches.shared.misc.settings.preference.SwitchPreference
import app.morphe.patches.shared.misc.settings.preference.TextPreference
import app.morphe.patches.shared.misc.settings.preference.screenInfoPreferenceCategory
import app.morphe.patches.youtube.interaction.feedactions.feedVideoActionsHookPatch
import app.morphe.patches.youtube.layout.flyout.flyoutPatch
import app.morphe.patches.youtube.misc.litho.filter.lithoFilterPatch
import app.morphe.patches.youtube.misc.navigation.navigationBarHookPatch
import app.morphe.patches.youtube.misc.playservice.versionCheckPatch
import app.morphe.patches.youtube.misc.settings.PreferenceScreen
import app.morphe.patches.youtube.misc.settings.settingsPatch
import app.morphe.patches.youtube.misc.toolbar.hookToolBar
import app.morphe.patches.youtube.misc.toolbar.toolBarHookPatch
import app.morphe.patches.youtube.shared.Constants.COMPATIBILITY_YOUTUBE
import app.morphe.util.ResourceGroup
import app.morphe.util.copyResources
import app.morphe.util.setExtensionIsPatchIncluded

private const val CHANNEL_BLACKLIST_FILTER =
    "Lapp/morphe/extension/youtube/patches/components/ChannelBlacklistFilter;"

private const val CHANNEL_BLACKLIST_FLYOUT_BUTTON =
    "Lapp/morphe/extension/youtube/patches/components/ChannelBlacklistFlyoutButton;"

private const val HIDDEN_VIDEO_FILTER =
    "Lapp/morphe/extension/youtube/patches/components/HiddenVideoFilter;"

private const val HIDDEN_CARD_ROWS =
    "Lapp/morphe/extension/youtube/patches/HiddenCardRows;"

private const val DATE_SEARCH_BUTTON =
    "Lapp/morphe/extension/youtube/patches/DateSearchButton;"

val channelBlacklistPatch = patch(
    name = "Channel blacklist",
    description = "Filter and hide videos from blacklisted channels across YouTube feeds, search results, subscriptions, and comments."
) {
    dependsOn(
        lithoFilterPatch,
        settingsPatch,
        navigationBarHookPatch,
        versionCheckPatch,
        fixProtoLibraryPatch,
        flyoutPatch,
        // Finds the video of each card and handles its touches, for the "Hidden" covers.
        feedVideoActionsHookPatch,
        toolBarHookPatch,
        patch {
            execute {
                copyResources(
                    "hiddencontent",
                    ResourceGroup("drawable", "morphe_date_search_button.xml")
                )
            }
        }
    )

    compatibleWith(COMPATIBILITY_YOUTUBE)

    execute {
        PreferenceScreen.FEED.addPreferences(
            PreferenceScreenPreference(
                key = "morphe_hide_channel_blacklist_screen",
                sorting = Sorting.UNSORTED,
                preferences = setOf(
                    SwitchPreference("morphe_hide_channel_blacklist_home"),
                    SwitchPreference("morphe_hide_channel_blacklist_search"),
                    SwitchPreference("morphe_hide_channel_blacklist_subscriptions"),
                    SwitchPreference("morphe_hide_channel_blacklist_comments"),
                    TextPreference("morphe_hide_channel_blacklist_channels", inputType = InputType.TEXT_MULTI_LINE),
                    SwitchPreference("morphe_channel_blacklist_flyout_menu", summary = true),
                    SwitchPreference("morphe_hidden_card_rows_in_search", summary = true),
                    SwitchPreference("morphe_hide_video", summary = true),
                    TextPreference("morphe_hidden_videos", inputType = InputType.TEXT_MULTI_LINE),
                    PreferenceCategory(
                        key = "morphe_hide_channel_blacklist_stats_category",
                        titleKey = "morphe_hide_stats_category_title",
                        sorting = Sorting.UNSORTED,
                        preferences = emptySet(),
                        tag = "app.morphe.extension.youtube.settings.preference.ChannelBlacklistStatsPreferenceCategory"
                    ),
                    screenInfoPreferenceCategory(
                        key = "morphe_hide_channel_blacklist_about_category",
                        preferences = setOf(
                            NonInteractivePreference(
                                key = "morphe_hide_channel_blacklist_about",
                                titleKey = null,
                                tag = "app.morphe.extension.shared.settings.preference.BulletPointPreference"
                            )
                        )
                    )
                )
            )
        )

        PreferenceScreen.FEED.addPreferences(
            SwitchPreference("morphe_feed_long_press_save_playlist", summary = true),
            SwitchPreference("morphe_shorts_channel_badge", summary = true)
        )

        PreferenceScreen.GENERAL.addPreferences(
            SwitchPreference("morphe_date_search", summary = true)
        )

        addLithoFilter(CHANNEL_BLACKLIST_FILTER)
        addLithoFilter(HIDDEN_VIDEO_FILTER)
        setExtensionIsPatchIncluded(HIDDEN_CARD_ROWS)
        hookToolBar("$DATE_SEARCH_BUTTON->setSearchButtonView")

        setExtensionIsPatchIncluded(CHANNEL_BLACKLIST_FLYOUT_BUTTON)
    }
}
