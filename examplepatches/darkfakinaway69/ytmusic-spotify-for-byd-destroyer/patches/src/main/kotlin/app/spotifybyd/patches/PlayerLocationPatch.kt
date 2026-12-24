package app.spotifybyd.patches

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.patch.stringOption

// Player location, ported from BYD Multi Patcher's left-hand (LHS) player position. On Spotify's large-screen layout
// (res/layout/large_main.xml) the player and its side panel are on the right. With the "Location" option on Left (the
// default), the FrameLayout display_cutout_placeholder_start (an empty placeholder) becomes the extension's
// PlayerLocation, which mirrors the main layout (see PlayerLocation). On Right, Spotify's own layout is left as it is.

private const val LAYOUT = "res/layout/large_main.xml"
private const val PLACEHOLDER = "@id/display_cutout_placeholder_start"
private const val PLAYER_LOCATION = "app.spotifybyd.extension.layout.PlayerLocation"
private const val LEFT = "left"
private const val RIGHT = "right"

private val locationOption = stringOption(
    key = "location",
    default = LEFT,
    values = mapOf(
        "Left (default, for left-hand-drive cars)" to LEFT,
        "Right (Spotify's own)" to RIGHT,
    ),
    title = "Location",
    description = "Where Spotify's player and its side panel are on the screen.",
    required = true,
) { it == LEFT || it == RIGHT }

@Suppress("unused")
val playerLocationPatch = patch(
    name = "Player location",
    description = "Puts Spotify's player and its side panel on the left of the screen (default, for left-hand-drive " +
        "cars) or the right, chosen in this patch's options.",
) {
    compatibleWith(COMPATIBILITY_SPOTIFY)
    extendWith(EXTENSION)
    locationOption()

    execute {
        if (locationOption.value == RIGHT) return@execute   // Spotify's own layout
        resourceXml(LAYOUT).use { layout ->
            val placeholder = layout.elementByAttributeOrNull("android:id", PLACEHOLDER)
                ?: throw PatchException("Player location: $LAYOUT has no $PLACEHOLDER")
            if (placeholder.tag != "FrameLayout") {
                throw PatchException("Player location: $PLACEHOLDER is a ${placeholder.tag}, not a FrameLayout")
            }
            placeholder.tag = PLAYER_LOCATION
        }
    }
}
