package app.gboard.patches.gboard.theme

import app.gboard.patches.shared.Constants.GBOARD
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.listApkEntries
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.patch.stringOption
import org.w3c.dom.Element

/** The shape drawables Gboard draws its keyboard surfaces with. */
private val KEYBOARD_SURFACES = listOf(
    // Keyboard background, a plain white shape.
    "res/Gj5.xml",
    // Padded wrapper around the keyboard background.
    "res/iE1.xml",
)

private const val BORDER_WIDTH = "1dp"

@Suppress("unused")
val liquidGlassPatch = patch(
    name = "Liquid glass keyboard",
    description = "Turns the keyboard surface into frosted glass: a see-through panel with a " +
        "hairline border and rounder corners, so the app behind the keyboard shows through.",
) {
    compatibleWith(GBOARD)

    val glassTint by stringOption(
        key = "glassTint",
        title = "Glass tint",
        description = "Colour and opacity of the glass. The first two digits are the opacity in " +
            "hex, so 59 is about a third see-through and B3 is about 70% opaque.",
        default = "#59FFFFFF",
        required = true,
        validator = { it.isNullOrBlank() || HEX_COLOR.matches(it.trim()) },
    )

    val glassBorder by stringOption(
        key = "glassBorder",
        title = "Border colour",
        description = "Colour of the hairline border around the keyboard surface.",
        default = "#8AFFFFFF",
        required = true,
        validator = { it.isNullOrBlank() || HEX_COLOR.matches(it.trim()) },
    )

    val glassCorner by stringOption(
        key = "glassCorner",
        title = "Corner radius",
        description = "How round the corners of the keyboard surface are.",
        default = "28dp",
        required = true,
        validator = { it.isNullOrBlank() || DIMENSION.matches(it.trim()) },
    )

    execute {
        val tint = glassTint?.trim()?.takeIf { it.isNotEmpty() } ?: "#59FFFFFF"
        val border = glassBorder?.trim()?.takeIf { it.isNotEmpty() } ?: "#8AFFFFFF"
        val radius = glassCorner?.trim()?.takeIf { it.isNotEmpty() } ?: "28dp"

        val entries = listApkEntries("res/").toSet()
        val surfaces = KEYBOARD_SURFACES.filter { it in entries }

        if (surfaces.isEmpty()) {
            throw PatchException(
                "This Gboard version does not keep its keyboard surfaces where expected " +
                    "(${KEYBOARD_SURFACES.joinToString()}), so the glass look cannot be applied. " +
                    "Please report the Gboard version.",
            )
        }

        var changed = 0

        surfaces.forEach { surface ->
            // Leave a surface untouched unless it really holds a shape, so files that only wrap
            // other drawables are not rewritten at all.
            if (!resourceFile(surface).readText().contains("<shape")) return@forEach

            document(surface).use { xml ->
                // Only shapes are safe to change. A layer list or ripple may only contain its own
                // item elements, so a shape is never added to it, only edited where one already is.
                val shapes = buildList {
                    xml.documentElement?.let { root ->
                        if (root.tagName == "shape") add(root)
                    }

                    val nested = xml.getElementsByTagName("shape")
                    for (index in 0 until nested.length) {
                        val shape = nested.item(index) as? Element ?: continue
                        if (shape !in this) add(shape)
                    }
                }

                changed += shapes.size

                shapes.forEach { shape ->
                    shape.setChildColor(xml, "solid", "android:color", tint)
                    shape.setChildColor(xml, "corners", "android:radius", radius)
                    shape.setChildColor(xml, "stroke", "android:color", border)

                    val strokes = shape.getElementsByTagName("stroke")
                    for (index in 0 until strokes.length) {
                        (strokes.item(index) as? Element)
                            ?.setAttribute("android:width", BORDER_WIDTH)
                    }

                    // A gradient hides a solid, so tint its stops instead of adding a solid.
                    val gradients = shape.getElementsByTagName("gradient")
                    for (index in 0 until gradients.length) {
                        val gradient = gradients.item(index) as? Element ?: continue
                        GRADIENT_COLORS.forEach { attribute ->
                            if (gradient.hasAttribute(attribute)) gradient.setAttribute(attribute, tint)
                        }
                    }
                }
            }
        }

        if (changed == 0) {
            throw PatchException(
                "None of the keyboard surfaces of this Gboard version is a shape, so the glass look " +
                    "cannot be applied. Please report the Gboard version.",
            )
        }
    }
}

private val HEX_COLOR = Regex("^#(?:[0-9a-fA-F]{6}|[0-9a-fA-F]{8})$")
private val DIMENSION = Regex("^\\d{1,3}(?:\\.\\d)?(?:dp|dip)$")
private val GRADIENT_COLORS = listOf("android:startColor", "android:centerColor", "android:endColor")

/**
 * Sets [attribute] on the child element called [tag], adding the child when the shape has none.
 * Every child this adds is one a shape accepts, so the drawable stays valid.
 */
private fun Element.setChildColor(
    xml: org.w3c.dom.Document,
    tag: String,
    attribute: String,
    value: String,
) {
    val children = getElementsByTagName(tag)

    if (children.length == 0) {
        appendChild(xml.createElement(tag).apply { setAttribute(attribute, value) })
        return
    }

    for (index in 0 until children.length) {
        (children.item(index) as? Element)?.setAttribute(attribute, value)
    }
}
