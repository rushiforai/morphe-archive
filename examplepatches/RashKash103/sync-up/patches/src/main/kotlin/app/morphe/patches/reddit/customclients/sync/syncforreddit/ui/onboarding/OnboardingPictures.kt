package app.morphe.patches.reddit.customclients.sync.syncforreddit.ui.onboarding

import app.morphe.patcher.patch.ResourcePatchContext
import app.morphe.patches.reddit.customclients.sync.syncforreddit.ui.style.StylePreviews
import app.morphe.patches.reddit.customclients.sync.syncforreddit.ui.style.StylePreviews.Shape

/**
 * Pictures for the onboarding's choices, in the same phone as Sync's own onboarding pictures and
 * the styles': one per value, named for the value.
 */
internal object OnboardingPictures {
    private val box = StylePreviews::box
    private val dot = StylePreviews::dot

    private val white = "#ffffffff"
    private val black = "#ff000000"

    /** Three posts down the screen, as every picture shows a feed. */
    private fun cards() = listOf(
        Shape(box(8.6f, 17f, 49.2f, 22f, 0f), white),
        Shape(box(8.6f, 42.5f, 49.2f, 22f, 0f), white),
        Shape(box(8.6f, 68f, 49.2f, 22f, 0f), white),
    )

    /** Lines standing for a menu's entries. */
    private fun entries(x: Float, y: Float, w: Float, step: Float, count: Int) =
        (0 until count).map { Shape(box(x, y + it * step, w, 1.8f, 0.9f), black, 0.28f) }

    private fun menus(dropdown: Boolean): List<Shape> {
        val shapes = StylePreviews.frame() + cards()
        if (dropdown) {
            // A small card dropped from the button at the top, its shadow just beneath.
            return shapes + listOf(
                Shape(box(33.8f, 12.8f, 23.4f, 29f, 2.6f), black, 0.14f),
                Shape(box(33.2f, 12f, 23.4f, 29f, 2.6f), white),
            ) + entries(36.6f, 16.5f, 16f, 6.2f, 4)
        }
        // The screen dimmed, and a sheet risen from the bottom with its handle.
        return shapes + listOf(
            Shape(box(6.081f, 6.492f, 54.24f, 97.95f, 2.4f), black, 0.3f),
            Shape(box(6.081f, 58f, 54.24f, 46.44f, 4f), white),
            Shape(box(28.2f, 61f, 10f, 1.6f, 0.8f), black, 0.25f),
        ) + entries(11f, 68f, 40f, 8.2f, 4)
    }

    private fun badges(where: String): List<Shape> {
        val shapes = StylePreviews.frame() + listOf(
            Shape(box(8.6f, 17f, 49.2f, 50f, 0f), white),
            Shape(box(10.6f, 19f, 45.2f, 34f, 0f), "#ff9ba0a5", 0.55f),
            Shape(box(10.6f, 56.5f, 30f, 2.2f, 1.1f), black, 0.3f),
            Shape(box(10.6f, 61f, 20f, 2.2f, 1.1f), black, 0.18f),
            Shape(box(8.6f, 70f, 49.2f, 20f, 0f), white),
        )
        val play = { cx: Float, cy: Float, s: Float ->
            "M${cx - s * 0.45f},${cy - s * 0.6f}L${cx + s * 0.65f},${cy}" +
                "L${cx - s * 0.45f},${cy + s * 0.6f}Z"
        }
        return shapes + when (where) {
            // Sync's: a round badge over the middle of the picture.
            "sync" -> listOf(
                Shape(dot(33.2f, 36f, 6.4f), black, 0.5f),
                Shape(play(33.4f, 36f, 4.2f), white),
            )
            // A small badge in the corner saying what it is.
            "words" -> listOf(
                Shape(box(37.8f, 46.2f, 16.4f, 5f, 2.5f), black, 0.6f),
                Shape(box(40f, 48f, 7.6f, 1.4f, 0.7f), white),
                Shape(play(50.6f, 48.7f, 2f), white),
            )
            // A small badge in the corner with the icon alone.
            else -> listOf(
                Shape(box(46.8f, 46.2f, 7.4f, 5f, 2.5f), black, 0.6f),
                Shape(play(50.6f, 48.7f, 2.2f), white),
            )
        }
    }

    /**
     * Sync's own *Navigation type* picture for Bottom, with the bar floating instead: a pill
     * inset from the edges over the screen, and the round button beside it. Drawn on the same
     * full gray screen as Sync's, so the two read as one picture changed.
     */
    private fun floatingBar(): List<Shape> =
        StylePreviews.frame(screenAlpha = 1f).dropLast(1) + listOf(
            Shape(box(9.6f, 92.2f, 36.4f, 9.4f, 4.7f), white),
            Shape(dot(53.4f, 96.9f, 4.7f), white),
        ) + listOf(16.4f, 24.2f, 32f, 39.8f).map {
            Shape(dot(it, 96.9f, 2.4f), black, 0.42f)
        } + listOf(
            // The button's plus.
            Shape(box(51.4f, 96.4f, 4f, 1f, 0.5f), black, 0.42f),
            Shape(box(52.9f, 94.9f, 1f, 4f, 0.5f), black, 0.42f),
        )

    fun write(context: ResourcePatchContext) {
        StylePreviews.write(context, "sync_up_onboarding_navigation_floating", floatingBar())
        StylePreviews.write(context, "sync_up_onboarding_menus_false", menus(false))
        StylePreviews.write(context, "sync_up_onboarding_menus_true", menus(true))
        listOf("sync", "words", "icons").forEach {
            StylePreviews.write(context, "sync_up_onboarding_badges_$it", badges(it))
        }
    }
}
