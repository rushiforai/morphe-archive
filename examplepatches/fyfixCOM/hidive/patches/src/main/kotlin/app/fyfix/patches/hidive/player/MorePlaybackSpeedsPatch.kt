package app.fyfix.patches.hidive.player

import app.fyfix.patches.hidive.shared.Constants.COMPATIBILITY_HIDIVE
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml

private const val SETTINGS_LAYOUT = "res/layout/settings_main.xml"

/**
 * The player settings dialog reads the speed from the text of the selected
 * radio button, so every button added to the group becomes a new speed.
 * The group sits on one row next to its label, which is why the spacing is
 * tightened to make room for the extra buttons.
 */
private val ADDED_SPEEDS = listOf("2", "3")

@Suppress("unused")
val morePlaybackSpeedsPatch = patch(
    name = "More playback speeds",
    description = "Adds 2x and 3x to the playback speed selector in the player settings, " +
        "which the app limits to 0.5x, 1x and 1.5x.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_HIDIVE)

    execute {
        resourceXml(SETTINGS_LAYOUT).use { layout ->
            val speedSelector = layout.elementByAttributeOrNull("android:id", "@id/radio_group_playback_speed")
                ?: throw PatchException("The playback speed selector was not found in the player settings.")

            val buttons = speedSelector.children("RadioButton")
            if (buttons.isEmpty()) {
                throw PatchException("The playback speed selector has no speed buttons.")
            }

            buttons.forEach { it.setAttribute("android:layout_marginEnd", "4.0dip") }

            ADDED_SPEEDS.forEach { speed ->
                speedSelector.appendChild("RadioButton") {
                    setAttribute("android:layout_width", "wrap_content")
                    setAttribute("android:layout_height", "fill_parent")
                    setAttribute("android:text", speed)
                    setAttribute("android:layout_marginEnd", "4.0dip")
                    setAttribute("style", "@style/TextAppearance.PlaybackRate")
                }
            }
        }
    }
}
