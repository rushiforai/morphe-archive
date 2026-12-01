/*
 * Fork addition: "Watched / liked marker".
 */

package app.morphe.patches.youtube.layout.feedviews

import app.morphe.patcher.patch.patch
import app.morphe.patches.all.misc.resources.addResourcesPatch
import app.morphe.patches.shared.misc.settings.preference.InputType
import app.morphe.patches.shared.misc.settings.preference.PreferenceCategory
import app.morphe.patches.shared.misc.settings.preference.PreferenceScreenPreference
import app.morphe.patches.shared.misc.settings.preference.PreferenceScreenPreference.Sorting
import app.morphe.patches.shared.misc.settings.preference.SwitchPreference
import app.morphe.patches.shared.misc.settings.preference.TextPreference
import app.morphe.patches.youtube.misc.extension.sharedExtensionPatch
import app.morphe.patches.youtube.misc.feedcards.feedVideoCardsHookPatch
import app.morphe.patches.youtube.misc.navigation.navigationBarHookPatch
import app.morphe.patches.youtube.misc.settings.PreferenceScreen
import app.morphe.patches.youtube.misc.settings.settingsPatch
import app.morphe.patches.youtube.shared.Constants.COMPATIBILITY_YOUTUBE
import app.morphe.util.setExtensionIsPatchIncluded

private const val EXTENSION_CLASS =
    "Lapp/morphe/extension/youtube/patches/WatchedMarkerPatch;"

val watchedMarkerPatch = patch(
    name = "Watched marker",
    description = "Dims the thumbnails of watched and liked videos and labels them Watched or Liked.",
) {
    dependsOn(
        sharedExtensionPatch,
        settingsPatch,
        addResourcesPatch,
        // Finds the video cards and the watch progress of their videos.
        feedVideoCardsHookPatch,
        // Tells in which page (Home, Subscriptions, Search...) a card is.
        navigationBarHookPatch,
    )

    compatibleWith(COMPATIBILITY_YOUTUBE)

    execute {
        PreferenceScreen.FEED.addPreferences(
            PreferenceScreenPreference(
                key = "morphe_watched_marker_screen",
                sorting = Sorting.UNSORTED,
                preferences = setOf(
                    SwitchPreference("morphe_watched_marker", summary = true),
                    SwitchPreference("morphe_watched_marker_watched_enabled"),
                    SwitchPreference("morphe_watched_marker_liked_enabled"),
                    SwitchPreference("morphe_watched_marker_liked_needs_watched", summary = true),
                    TextPreference("morphe_watched_marker_threshold", inputType = InputType.NUMBER),
                    TextPreference("morphe_watched_marker_dim", inputType = InputType.NUMBER),
                    TextPreference("morphe_watched_marker_refresh_minutes", inputType = InputType.NUMBER),
                    PreferenceCategory(
                        key = "morphe_watched_marker_surfaces_category",
                        sorting = Sorting.UNSORTED,
                        preferences = setOf(
                            SwitchPreference("morphe_watched_marker_home"),
                            SwitchPreference("morphe_watched_marker_subscriptions"),
                            SwitchPreference("morphe_watched_marker_search"),
                            SwitchPreference("morphe_watched_marker_related"),
                            SwitchPreference("morphe_watched_marker_other"),
                        )
                    ),
                )
            )
        )

        setExtensionIsPatchIncluded(EXTENSION_CLASS)
    }
}
