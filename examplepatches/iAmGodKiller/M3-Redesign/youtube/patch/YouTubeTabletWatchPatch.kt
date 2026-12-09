package app.morphe.patches.youtube.layout.fullscreen

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.patch

private const val TABLET_WATCH_PREFERENCE_KEY = "morphe_yt_tablet_watch_entry"

@Suppress("unused")
val tabletLandscapeWatchLayoutPatch = patch(
    name = "Tablet landscape watch layout",
    description = "In tablet landscape mode only, merges the channel row, subscribe/bell button, action buttons, and a new Comment button into one horizontally scrollable row under the video title, keeps comments open by default below it, and scrolls the entire column from title to comments together.",
    default = false
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_ANY)
    extendWith("extensions/ytfullscreen.mpe")

    execute {
        registerYouTubeAddonPreference(
            targetScreenKey = "morphe_player_screen",
            preferenceKey = TABLET_WATCH_PREFERENCE_KEY,
            title = "Tablet landscape watch layout"
        )
    }

    finalize {
        injectYouTubeAddonPreferenceIntoPrefs(
            targetScreenKeys = arrayOf("morphe_player_screen"),
            preferenceKey = TABLET_WATCH_PREFERENCE_KEY,
            title = "Tablet landscape watch layout"
        )

        YtFullscreenMainActivityOnCreateFingerprint.let {
            it.clearMatch()
            it.method.addInstruction(
                0,
                "invoke-static/range { p0 .. p0 }, " +
                    "$TABLET_WATCH_EXTENSION_CLASS->onTabletWatchLayoutEnabled(Landroid/app/Activity;)V"
            )
        }
    }
}
