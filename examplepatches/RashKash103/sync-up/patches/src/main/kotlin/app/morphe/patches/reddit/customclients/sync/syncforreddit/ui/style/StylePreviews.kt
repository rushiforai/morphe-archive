package app.morphe.patches.reddit.customclients.sync.syncforreddit.ui.style

import app.morphe.patcher.patch.ResourcePatchContext
import java.util.Locale

/**
 * A picture of each style, drawn the way Sync draws the pictures on its own onboarding pages: a
 * phone 66 by 110 in fixed grays, white blocks for what is on the screen, and black dots for the
 * bar's buttons. The frame is Sync's own, copied from its `navigation_bottom` drawable, so the
 * styles sit beside Sync's header and navigation pictures as one set.
 */
internal object StylePreviews {
    const val PREFIX = "sync_up_style_preview_"

    private const val BODY = "M5.201,2.432L61.199,2.432A2.738,2.796 0,0 1,63.937 5.228L63.937," +
        "105.496A2.738,2.796 0,0 1,61.199 108.292L5.201,108.292A2.738,2.796 0,0 1,2.463 " +
        "105.496L2.463,5.228A2.738,2.796 0,0 1,5.201 2.432Z"
    private const val BEZEL = "M6.064,3.429H60.342a2.654,2.749 0,0 1,2.654 2.749v98.598a2.654," +
        "2.749 0,0 1,-2.654 2.749H6.064a2.654,2.749 0,0 1,-2.654 -2.749V6.178A2.654,2.749 0,0 1," +
        "6.064 3.429Z"
    private const val SCREEN = "M8.497,6.492H57.909a2.416,2.587 0,0 1,2.416 2.587v92.778a2.416," +
        "2.587 0,0 1,-2.416 2.587H8.497A2.416,2.587 0,0 1,6.081 101.857V9.079A2.416,2.587 0,0 1," +
        "8.497 6.492Z"

    class Shape(val path: String, val color: String, val alpha: Float = 1f)

    /** A rounded rectangle as path data. */
    fun box(x: Float, y: Float, w: Float, h: Float, r: Float = 0f): String {
        fun f(v: Float) = String.format(Locale.ROOT, "%.3f", v)
        if (r <= 0f) return "M${f(x)},${f(y)}h${f(w)}v${f(h)}h${f(-w)}z"
        return "M${f(x + r)},${f(y)}h${f(w - 2 * r)}a${f(r)},${f(r)} 0,0 1,${f(r)},${f(r)}" +
            "v${f(h - 2 * r)}a${f(r)},${f(r)} 0,0 1,${f(-r)},${f(r)}h${f(-(w - 2 * r))}" +
            "a${f(r)},${f(r)} 0,0 1,${f(-r)},${f(-r)}v${f(-(h - 2 * r))}" +
            "a${f(r)},${f(r)} 0,0 1,${f(r)},${f(-r)}z"
    }

    fun dot(x: Float, y: Float, r: Float = 3.145f) = box(x - r, y - r, 2 * r, 2 * r, r)

    /** The phone itself, and the title written along the top of the screen as Sync's do. */
    fun frame(screen: String = "#ff9ba0a5", screenAlpha: Float = 0.2f) = listOf(
        Shape(BODY, "#ffd8dadd"),
        Shape(BEZEL, "#fff0f2f4"),
        Shape(SCREEN, screen, screenAlpha),
        Shape(box(9.2f, 10.2f, 17f, 2.6f, 1.3f), "#ff000000", 0.45f),
    )

    /** Sync's floating button where it sits by default: above the bar, on the right. */
    private fun button(color: String, alpha: Float, size: Float, round: Float, bottom: Float) =
        listOf(Shape(box(57.6f - size, bottom - size, size, size, round), color, alpha))

    /**
     * Every picture shows the style as it is by default: the floating bar is off in every style,
     * so the bar runs along the bottom, and Sync's floating button sits above it on the right.
     */
    private val styles = mapOf(
        // Sync as it is: square cards, its own bottom bar, and its rounded-square button.
        "stock" to frame("#ff9ba0a5", 0.2f) + listOf(
            Shape(box(8.6f, 17f, 49.2f, 22f), "#ffffffff"),
            Shape(box(8.6f, 42.5f, 49.2f, 22f), "#ffffffff"),
            Shape(box(8.6f, 68f, 49.2f, 22f), "#ffffffff"),
            Shape(box(6.081f, 93.8f, 54.24f, 10.64f), "#ffffffff"),
        ) + button("#ff000000", 0.3f, 10f, 2.6f, 90.8f) +
            listOf(14.205f, 23.73f, 33.255f, 42.78f, 52.305f).map {
                Shape(dot(it, 99.086f), "#ff000000", 0.42f)
            },
        // Panes of glass over a wash, the bar in glass along the bottom, and the button above it.
        "glass" to frame("#ff8f9bd0", 0.42f) + listOf(
            Shape(box(9.8f, 17f, 46.8f, 21f, 3.4f), "#ffffffff", 0.62f),
            Shape(box(9.8f, 41f, 46.8f, 21f, 3.4f), "#ffffffff", 0.62f),
            Shape(box(9.8f, 65f, 46.8f, 21f, 3.4f), "#ffffffff", 0.62f),
            Shape(box(6.081f, 93.8f, 54.24f, 10.64f), "#ffffffff", 0.7f),
        ) + button("#ffffffff", 0.85f, 10f, 2.6f, 90.8f) +
            listOf(14.205f, 23.73f, 33.255f, 42.78f, 52.305f).map {
                Shape(dot(it, 99.086f), "#ff000000", 0.42f)
            },
        // Rounder shapes, pill chips, a bar marking its item with a pill, and a larger button.
        "expressive" to frame("#ff9ba0a5", 0.2f) + listOf(
            Shape(box(9.2f, 15.2f, 15f, 5f, 2.5f), "#ff000000", 0.18f),
            Shape(box(25.4f, 15.2f, 5f, 5f, 2.5f), "#ff000000", 0.18f),
            Shape(box(8.6f, 23.5f, 49.2f, 20f, 4.6f), "#ffffffff"),
            Shape(box(8.6f, 46.5f, 49.2f, 20f, 4.6f), "#ffffffff"),
            Shape(box(6.081f, 89f, 54.24f, 15.44f), "#ffffffff"),
            Shape(box(9.2f, 92.2f, 12f, 6.4f, 3.2f), "#ff000000", 0.16f),
        ) + button("#ff000000", 0.3f, 12f, 3.8f, 86f) +
            listOf(15.2f, 27.6f, 40f, 52.4f).map {
                Shape(dot(it, 95.4f, 2.3f), "#ff000000", 0.42f)
            },
    )

    /** Writes a picture for every style it knows; a style it does not know shows none. */
    fun write(context: ResourcePatchContext) {
        styles.forEach { (style, shapes) -> write(context, PREFIX + style, shapes) }
    }

    /** Writes one picture of a phone, made of these shapes, as a drawable of this name. */
    fun write(context: ResourcePatchContext, name: String, shapes: List<Shape>) {
        val text = StringBuilder()
            .append("<?xml version=\"1.0\" encoding=\"utf-8\"?>\n")
            .append("<vector xmlns:android=\"http://schemas.android.com/apk/res/android\"\n")
            .append("    android:width=\"66dp\" android:height=\"110dp\"\n")
            .append("    android:viewportWidth=\"66\" android:viewportHeight=\"110\">\n")
        shapes.forEach { shape ->
            text.append("    <path android:fillColor=\"${shape.color}\"")
            if (shape.alpha < 1f) {
                text.append(" android:fillAlpha=\"${shape.alpha}\"")
            }
            text.append("\n        android:pathData=\"${shape.path}\" />\n")
        }
        text.append("</vector>\n")
        context.get("res/drawable/$name.xml").writeText(text.toString())
    }
}
