package app.czyeru.patches.loop

import app.czyeru.patches.shared.Constants.COMPATIBILITY_LOOP_HABIT_TRACKER
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.stringOption
import org.w3c.dom.Element

/** Card drawables of Loop 2.3.2: habit list cards in each theme, and the widget background. */
private val CARD_DRAWABLES = listOf(
    "card_light_background",
    "card_dark_background",
    "card_amoled_background",
    "widget_background",
)

/** Drawable written for the Card style, which stock Loop paints with a plain ?attr/cardBgColor. */
private const val ROUNDED_CARD = "morphe_rounded_card"

private val DIMENSION = Regex("\\d{1,2}dp")

private fun Element.childElements(tag: String) = getElementsByTagName(tag).let { nodes ->
    (0 until nodes.length).map { nodes.item(it) as Element }
}

@Suppress("unused")
val roundedCardsPatch = resourcePatch(
    name = "Rounded cards",
    description = "Rounds the corners of habit cards, the cards on a habit's screen and the widgets, " +
        "in the style of Material 3 Expressive.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOOP_HABIT_TRACKER)

    val radius by stringOption(
        key = "cornerRadius",
        default = "16dp",
        values = mapOf("Soft (8dp)" to "8dp", "Rounded (16dp)" to "16dp", "Expressive (24dp)" to "24dp"),
        title = "Corner radius",
        description = "How round the card corners are, from 1dp to 48dp.",
        required = true,
        validator = { it != null && DIMENSION.matches(it) && it.removeSuffix("dp").toInt() in 1..48 },
    )

    execute {
        val corner = radius ?: "16dp"

        // Every copy of each drawable, so a copy another patch put in drawable-v31 is rounded too.
        val files = get("res").listFiles { file -> file.isDirectory && file.name.startsWith("drawable") }.orEmpty()
            .flatMap { dir -> CARD_DRAWABLES.map { dir.resolve("$it.xml") }.filter { it.isFile } }
            .map { "res/${it.parentFile.name}/${it.name}" }
        val found = files.map { it.substringAfterLast('/').removeSuffix(".xml") }.toSet()
        if (found != CARD_DRAWABLES.toSet()) {
            throw PatchException("Card drawables missing: ${CARD_DRAWABLES - found}.")
        }

        files.forEach { path ->
            document(path).use { doc ->
                doc.documentElement.childElements("shape").forEach { shape ->
                    val corners = shape.childElements("corners").firstOrNull()
                        ?: doc.createElement("corners").also { shape.appendChild(it) }
                    corners.setAttribute("android:radius", corner)
                }
                // A bare <shape> root (widget_background) is not listed by getElementsByTagName on itself.
                val root = doc.documentElement
                if (root.tagName == "shape") {
                    val corners = root.childElements("corners").firstOrNull()
                        ?: doc.createElement("corners").also { root.appendChild(it) }
                    corners.setAttribute("android:radius", corner)
                }
            }
        }

        get("res/drawable/$ROUNDED_CARD.xml").writeText(
            """
            <?xml version="1.0" encoding="utf-8"?>
            <shape xmlns:android="http://schemas.android.com/apk/res/android" android:shape="rectangle">
                <solid android:color="?attr/cardBgColor" />
                <corners android:radius="$corner" />
            </shape>
            """.trimIndent() + "\n"
        )

        var cardStyles = 0
        document("res/values/styles.xml").use { doc ->
            doc.documentElement.childElements("style").filter { it.getAttribute("name") == "Card" }.forEach { style ->
                val background = style.childElements("item").firstOrNull { it.getAttribute("name") == "android:background" }
                    ?: throw PatchException("Card style has no android:background.")
                background.textContent = "@drawable/$ROUNDED_CARD"
                cardStyles++
            }
        }
        if (cardStyles != 1) throw PatchException("Expected 1 Card style in res/values/styles.xml, found $cardStyles.")
    }
}
