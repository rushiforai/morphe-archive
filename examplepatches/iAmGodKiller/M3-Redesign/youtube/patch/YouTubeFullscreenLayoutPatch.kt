package app.morphe.patches.youtube.layout.fullscreen

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.patch

private const val FULLSCREEN_LAYOUT_SCREEN_KEY = "morphe_yt_fullscreen_layout_screen"

@Suppress("unused")
val fullscreenPlayerLayoutPatch = patch(
    name = "Fullscreen player layout",
    description = "Interactive 7-zone visual designer allowing every fullscreen control (Title, Channel name, Play/Pause, Prev/Next, Action Bar, More Videos, Timestamp, Chapter, 4K/Top Addons, Cast, Autoplay, Captions, Settings, and Bottom Addons) to be moved, reordered, or hidden.",
    default = false
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_ANY)
    extendWith("extensions/ytfullscreen.mpe")

    execute {
        registerYouTubeAddonScreen(
            targetScreenKey = "morphe_player_screen",
            screenKey = FULLSCREEN_LAYOUT_SCREEN_KEY,
            title = "Fullscreen player layout",
            summary = "Freely move, reorder, and hide fullscreen buttons, title, action bar, and play/pause",
            afterKey = "morphe_overlay_buttons_screen"
        ) {
            appendCategory(
                key = "morphe_yt_fullscreen_layout_main_cat",
                title = "Fullscreen layout designer"
            ) {
                appendSwitch(
                    key = "morphe_yt_fullscreen_layout_enabled",
                    title = "Enable custom fullscreen layout",
                    summary = "Reposition, reorder, and hide native YouTube & Morphe fullscreen controls live across 7 zones"
                )
                appendChild(YOUTUBE_FULLSCREEN_LAYOUT_PREF_TAG) {
                    setAttribute("android:key", "morphe_yt_fullscreen_layout_data")
                    setAttribute("android:title", "Visual fullscreen layout designer")
                    setAttribute(
                        "android:summary",
                        "Tap to arrange fullscreen controls across 7 zones"
                    )
                }
            }
            appendCategory(
                key = "morphe_yt_fullscreen_layout_options_cat",
                title = "Layout behavior"
            ) {
                appendSwitch(
                    key = "morphe_yt_fullscreen_layout_hide_channel",
                    title = "Hide channel name in fullscreen",
                    summary = "Hide the channel subtitle shown below the video title in fullscreen"
                )
                appendSwitch(
                    key = "morphe_yt_fullscreen_layout_compact_bars",
                    title = "Compact moved Play/Prev/Next icons",
                    summary = "Automatically scale center Play/Pause and Prev/Next down cleanly when moved into top or bottom bars"
                )
                appendSwitch(
                    key = "morphe_yt_fullscreen_layout_fullscreen_only",
                    title = "Apply in fullscreen only",
                    summary = "Keep the portrait inline player untouched and rearrange controls only in fullscreen mode"
                )
                appendSeekBar(
                    key = "morphe_yt_fullscreen_layout_gap_dp",
                    title = "Control spacing",
                    summary = "Horizontal spacing between rearranged controls in the same zone (2 to 24 dp)"
                )
            }
            appendCategory(
                key = "morphe_yt_fullscreen_layout_reset_cat",
                title = "Reset"
            ) {
                appendResetPreference(
                    key = "morphe_yt_fullscreen_layout_reset",
                    title = "Reset fullscreen layout settings",
                    summary = "Restore fullscreen player layout and visibility back to YouTube defaults"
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
                    "$FULLSCREEN_LAYOUT_EXTENSION_CLASS->onFullscreenLayoutEnabled(Landroid/app/Activity;)V"
            )
        }
    }
}
