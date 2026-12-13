package app.morphe.patches.youtube.layout.fullscreen

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.patch

private const val TABLET_WATCH_SCREEN_KEY = "morphe_yt_tablet_watch_screen"

@Suppress("unused")
val tabletLandscapeWatchLayoutPatch = patch(
    name = "Tablet landscape watch layout",
    description = "In tablet landscape mode only, merges the channel row, subscribe/bell button, action buttons, and a new Comment button into one horizontally scrollable row under the video title, keeps comments open by default below it, and scrolls the entire column from title to comments together.",
    default = false
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_ANY)
    extendWith("extensions/ytfullscreen.mpe")

    execute {
        registerYouTubeAddonScreen(
            targetScreenKey = "morphe_player_screen",
            screenKey = TABLET_WATCH_SCREEN_KEY,
            title = "Tablet landscape watch layout",
            summary = "Dock Comments seamlessly below video info in tablet landscape watch view"
        ) {
            appendCategory(
                key = "morphe_yt_tablet_watch_main_cat",
                title = "Tablet landscape watch layout"
            ) {
                appendSwitch(
                    key = "morphe_yt_tablet_watch_enabled",
                    title = "Enable tablet watch comments dock",
                    summary = "Show video info and Comments together beneath the player while keeping suggestions on the right"
                )
                appendSwitch(
                    key = "morphe_yt_tablet_watch_auto_open_comments",
                    title = "Auto-open & dock Comments",
                    summary = "Automatically load and dock the Comments thread when a video starts"
                )
                appendSwitch(
                    key = "morphe_yt_tablet_watch_unified_scroll",
                    title = "Unified info + comments scrolling",
                    summary = "Scroll title, channel, action chips, and Comments together as one column"
                )
            }
            appendCategory(
                key = "morphe_yt_tablet_watch_controls_cat",
                title = "Toolbar & panel polish"
            ) {
                appendSwitch(
                    key = "morphe_yt_tablet_watch_show_comment_pill",
                    title = "Show Comment pill button",
                    summary = "Add a Comment pill button to the action row to quickly focus or reopen Comments"
                )
                appendSwitch(
                    key = "morphe_yt_tablet_watch_hide_comments_header",
                    title = "Hide duplicate Comments title bar",
                    summary = "Remove the redundant Comments panel header when docked below the video"
                )
                appendSwitch(
                    key = "morphe_yt_tablet_watch_collapse_composer",
                    title = "Keep inline composer compact",
                    summary = "Collapse the inline add-comment bar until you tap it"
                )
            }
            appendCategory(
                key = "morphe_yt_tablet_watch_reset_cat",
                title = "Reset"
            ) {
                appendResetPreference(
                    key = "morphe_yt_tablet_watch_reset",
                    title = "Reset tablet watch layout settings",
                    summary = "Restore tablet landscape watch layout defaults"
                )
            }
        }
    }

    finalize {
        hookYouTubePreferenceFragmentIfNeeded()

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
