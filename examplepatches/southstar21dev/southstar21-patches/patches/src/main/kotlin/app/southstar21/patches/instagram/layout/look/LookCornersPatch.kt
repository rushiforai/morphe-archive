package app.southstar21.patches.instagram.layout.look

import app.morphe.patcher.patch.resourcePatch
import app.southstar21.util.reportHook
import java.io.File
import java.math.BigDecimal
import java.util.logging.Logger

/*
 * Instagram's build merges dimens that share a value, so a radius dimen is often also a padding or
 * a size, and many drawables hold the radius as a literal. This patch gives every corner radius a
 * dimen of its own holding the same value: look_radius_<dp>, or look_radius_pill_<dp> for a pill
 * (a radius of at least half the shape's size, 99dp and up, or any radius of a drawable named as a
 * pill). Look changes the first kind at runtime and never the pills. With Look off nothing changes.
 */

private val log = Logger.getLogger("southstar21/Look")

private const val LOOK_PREFIX = "look_radius_"
private const val LOOK_BUTTON_PREFIX = "look_radius_btn_"
private const val PILL_FROM_DP = 99.0

// Drawables whose names say they belong to media, camera or creation tools or are brand assets.
private val EXCLUDED_NAME = Regex(
    "camera|capture|sticker|trim|timeline|filmstrip|effect|creation|creative_tool|playhead|brand|logo",
)

// Drawables named as pills, capsules or ovals (message_multi_react_pill_view_background,
// round_pill_selector, first_draft_button_background_white_oval). Most have no <size>, so their
// radius can't be checked against it.
private val PILL_NAME = Regex("(^|_)(pills?|capsule|oval)(_|$)")

// Drawables of text buttons (Follow, Message, Edit profile, the IGDS buttons): they get radius dimens
// of their own, so Look's Buttons can set them apart from Corners. Round, icon and toggle buttons don't.
private val BUTTON_NAME = Regex("(^|_)(button|btn)(_|$)")
private val NOT_TEXT_BUTTON = Regex(
    "icon|radio|circle|circular|check|toggle|close|play|ring|fab|tab|image|photo|video|selector|textcolor|" +
        "shadow|ripple|arrow|chevron|back|heart|like|save|share_sheet|dialog|scroll_to|exit",
)

private val CORNERS_TAG = Regex("<corners\\b[^>]*>")
private val DRAWABLE_RADIUS_ATTR =
    Regex("(android:(?:radius|topLeftRadius|topRightRadius|bottomLeftRadius|bottomRightRadius)=\")([^\"]*)(\")")
private val LAYOUT_RADIUS_ATTR =
    Regex("(app:(?:cardCornerRadius|cornerRadius|cornerSize\\w*|\\w*CornerRadius)=\")([^\"]*)(\")")
private val STYLE_RADIUS_ITEM =
    Regex("(<item name=\"\\w*[Cc]orner(?:Size|Radius)\\w*\">)([^<]*)(</item>)")
private val DIMEN_DECL = Regex("<dimen name=\"([^\"]+)\"[^>]*>([^<]*)</dimen>")
private val DP_LITERAL = Regex("^(\\d+(?:\\.\\d+)?)dp$")

private class Dimens(text: String, private val variants: Set<String>) {
    private val raw = HashMap<String, String>()

    init {
        for (m in DIMEN_DECL.findAll(text)) raw[m.groupValues[1]] = m.groupValues[2].trim()
    }

    /** The dp value of a literal or an @dimen reference (a few hops), or null. */
    fun dp(value: String): Double? {
        var v = value.trim()
        var hops = 0
        while (v.startsWith("@dimen/") && hops++ < 4) {
            val name = v.removePrefix("@dimen/")
            // A dimen with other values for some screens would be flattened, so it stays.
            if (name in variants) return null
            v = raw[name] ?: return null
        }
        return DP_LITERAL.matchEntire(v)?.groupValues?.get(1)?.toDouble()
    }
}

private fun plain(v: Double): String = BigDecimal.valueOf(v).stripTrailingZeros().toPlainString()

private fun dimenName(v: Double, pill: Boolean, button: Boolean): String {
    val s = plain(v).replace('.', 'p')
    return when {
        pill || v >= PILL_FROM_DP -> "${LOOK_PREFIX}pill_$s"
        button -> "$LOOK_BUTTON_PREFIX$s"
        else -> "$LOOK_PREFIX$s"
    }
}

private val SIZE_TAG = Regex("<size\\b[^>]*>")
private val SIZE_ATTR = Regex("android:(width|height)=\"([^\"]*)\"")

/**
 * Whether every corner of the drawable is one android:radius of the same value (a selector repeats
 * it per state), with no corner of its own.
 */
private fun singleRadius(text: String): Boolean {
    val all = DRAWABLE_RADIUS_ATTR.findAll(text).toList()
    return all.isNotEmpty() && all.all { it.groupValues[1] == "android:radius=\"" } &&
        all.map { it.groupValues[2] }.toSet().size == 1
}

private fun isButtonItem(opening: String) = opening.contains("button", ignoreCase = true)

private class Rewriter(val dimens: Dimens) {
    val created = LinkedHashMap<String, String>()
    var attributes = 0
    var pillsByName = 0

    /** The replacement for [value], or null when it should stay as it is. */
    fun replacement(value: String, half: Double?, pill: Boolean, button: Boolean = false): String? {
        if (value.startsWith("@dimen/$LOOK_PREFIX")) return null
        val dp = dimens.dp(value) ?: return null
        if (dp <= 0.0) return null
        val name = dimenName(dp, pill || (half != null && dp >= half), button)
        created.putIfAbsent(name, "${plain(dp)}dp")
        attributes++
        if (pill) pillsByName++
        return "@dimen/$name"
    }

    fun rewrite(
        text: String,
        attr: Regex,
        half: Double? = null,
        pill: Boolean = false,
        button: Boolean = false,
    ): String = attr.replace(text) { m ->
        val isButton = button || (attr === STYLE_RADIUS_ITEM && isButtonItem(m.groupValues[1]))
        val to = replacement(m.groupValues[2], half, pill, isButton)
        if (to == null) m.value else m.groupValues[1] + to + m.groupValues[3]
    }

    /** Half the smaller side of the <size> in the shape around [at], or null when it has none. */
    fun halfSize(text: String, at: Int): Double? {
        val start = text.lastIndexOf("<shape", at)
        if (start < 0) return null
        val end = text.indexOf("</shape>", at).let { if (it < 0) text.length else it }
        val size = SIZE_TAG.find(text.substring(start, end)) ?: return null
        val sides = SIZE_ATTR.findAll(size.value).mapNotNull { dimens.dp(it.groupValues[2]) }.filter { it > 0 }.toList()
        return sides.minOrNull()?.div(2)
    }
}

internal val lookCornersPatch = resourcePatch {
    execute {
        val started = System.nanoTime()
        try {
            val dimensFile = get("res/values/dimens.xml")
            val variants = HashSet<String>()
            for (path in decode("res/values-*/dimens.xml")) {
                try {
                    for (m in DIMEN_DECL.findAll(get(path).readText())) variants.add(m.groupValues[1])
                } catch (e: Exception) {
                    log.info("Look corners: skipped $path: ${e.message}")
                }
            }
            val rewriter = Rewriter(Dimens(dimensFile.readText(), variants))
            // Rewritten files are kept here and written after the dimens they use.
            val out = LinkedHashMap<File, String>()
            var drawables = 0
            var pillDrawables = 0
            var skippedNames = 0
            var layouts = 0
            var styles = 0

            val t0 = System.nanoTime()
            val files = decode("res/drawable*/*.xml")
            log.info("Look corners: decoded ${files.size} drawables in ${(System.nanoTime() - t0) / 1_000_000} ms")
            for (path in files) {
                try {
                    val name = path.substringAfterLast('/').removeSuffix(".xml")
                    val file = get(path)
                    val text = file.readText()
                    if (!text.contains("<corners")) continue
                    if (EXCLUDED_NAME.containsMatchIn(name)) {
                        skippedNames++
                        continue
                    }
                    val pill = PILL_NAME.containsMatchIn(name)
                    // A text button has one radius for all four corners; one with its own per corner
                    // is part of something else (a dialog's bottom button, say).
                    val button = BUTTON_NAME.containsMatchIn(name) && !NOT_TEXT_BUTTON.containsMatchIn(name) &&
                        singleRadius(text)
                    val new = CORNERS_TAG.replace(text) { m ->
                        val half = rewriter.halfSize(text, m.range.first)
                        rewriter.rewrite(m.value, DRAWABLE_RADIUS_ATTR, half, pill, button)
                    }
                    if (new != text && pill) pillDrawables++
                    if (new != text) {
                        out[file] = new
                        drawables++
                    }
                } catch (e: Exception) {
                    log.info("Look corners: skipped $path: ${e.message}")
                }
            }

            // Few layouts are still XML (80 in 457, three with a corner attribute); decoding them
            // all takes about 25 ms.
            for (path in decode("res/layout*/*.xml")) {
                try {
                    val file = get(path)
                    val text = file.readText()
                    if (!text.contains("Radius=") && !text.contains("cornerSize")) continue
                    val new = rewriter.rewrite(text, LAYOUT_RADIUS_ATTR)
                    if (new != text) {
                        out[file] = new
                        layouts++
                    }
                } catch (e: Exception) {
                    log.info("Look corners: skipped $path: ${e.message}")
                }
            }

            for (path in decode("res/values*/styles.xml")) {
                try {
                    val file = get(path)
                    val text = file.readText()
                    val new = rewriter.rewrite(text, STYLE_RADIUS_ITEM)
                    if (new != text) {
                        out[file] = new
                        styles++
                    }
                } catch (e: Exception) {
                    log.info("Look corners: skipped $path: ${e.message}")
                }
            }

            if (rewriter.created.isEmpty()) {
                reportHook(LOOK_PATCH, "corners", false, "no corner radius found")
                return@execute
            }
            // The dimens go in first: if that fails, no file points at a missing one. They are
            // sorted, as the drawables come in no fixed order, so every build gives them the same ids.
            val text = dimensFile.readText()
            val end = text.lastIndexOf("</resources>")
            if (end < 0) {
                reportHook(LOOK_PATCH, "corners", false, "dimens.xml has no closing tag, nothing changed")
                return@execute
            }
            val items = rewriter.created.entries.sortedBy { it.key }.joinToString("") { (n, v) ->
                "    <dimen name=\"$n\">$v</dimen>\n"
            }
            dimensFile.writeText(text.substring(0, end) + items + text.substring(end))
            for ((file, new) in out) file.writeText(new)

            val pills = rewriter.created.keys.count { it.startsWith("${LOOK_PREFIX}pill_") }
            log.info(
                "Look corners: ${variants.size} qualified dimens seen, $drawables drawables, $layouts layouts, " +
                    "$styles styles, ${rewriter.attributes} attributes, " +
                    "${rewriter.created.size} dimens ($pills pills), " +
                    "$pillDrawables drawables pills by name (${rewriter.pillsByName} attributes), " +
                    "$skippedNames drawables left alone by name, ${(System.nanoTime() - started) / 1_000_000} ms",
            )
            reportHook(LOOK_PATCH, "corners", true)
        } catch (e: Exception) {
            reportHook(LOOK_PATCH, "corners", false, e.toString())
        }
    }
}
