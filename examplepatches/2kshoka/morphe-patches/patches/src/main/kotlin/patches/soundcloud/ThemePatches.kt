package patches.soundcloud

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.Option
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import org.w3c.dom.Document
import org.w3c.dom.Element
import org.w3c.dom.NodeList
import patches.shared.uniqueMatch

// Theme patches ported from V4n1X/morphe-patches (AMOLED derived from Hoo-dles/morphe-patches;
// accent color option inspired by sqzass/ChangeAccentColourPatch; Monet mappings from V4n1X/MonetPatch).

private val HEX_COLOR_REGEX = Regex("^#?(?:[0-9a-fA-F]{6}|[0-9a-fA-F]{8})$")
private var amoledBgColorOption: Option<String>? = null

private fun normalizeHexColor(raw: String?, fallback: String): String {
    val trimmed = raw?.trim().orEmpty()
    if (!HEX_COLOR_REGEX.matches(trimmed)) return fallback
    val hex = if (trimmed.startsWith("#")) trimmed.substring(1) else trimmed
    return if (hex.length == 6) {
        "#FF${hex.uppercase()}"
    } else {
        "#${hex.uppercase()}"
    }
}

private fun withAlphaHex(normalizedArgb: String, alphaByteHex: String): String =
    "#${alphaByteHex.uppercase()}${normalizedArgb.substring(3)}"

private fun parseArgbColor(normalizedHex: String): Int =
    java.lang.Long.parseLong(normalizedHex.substring(1), 16).toInt()

/** Inserts [smali] right before the method's final instruction (its return). */
private fun MutableMethod.addInstructionsToEnd(smali: String) =
    addInstructions(instructions.count() - 1, smali)

/** First element in the list whose [attribute] equals [value], or null. */
private fun NodeList.findElementByAttributeValue(attribute: String, value: String): Element? {
    for (index in 0 until length) {
        val element = item(index) as? Element ?: continue
        if (element.getAttribute(attribute) == value) return element
    }
    return null
}

private fun Document.upsertColor(colors: NodeList, name: String, value: String) {
    val existing = colors.findElementByAttributeValue("name", name)
    if (existing != null) {
        existing.textContent = value
    } else {
        val elem = createElement("color")
        elem.setAttribute("name", name)
        elem.textContent = value
        documentElement.appendChild(elem)
    }
}

private val amoledBottomBarPatch = bytecodePatch {
    dependsOn(originalInput)
    execute {
        val colorInt = parseArgbColor(normalizeHexColor(amoledBgColorOption?.value, "#FF000000"))
        Fingerprint(
            definingClass = "Lcom/soundcloud/android/ui/components/navigations/BottomTabBarRestyle;",
            name = "<init>",
            parameters = listOf("Landroid/content/Context;", "Landroid/util/AttributeSet;", "I"),
        ).uniqueMatch().method.addInstructionsToEnd(
            """
                const p1, $colorInt
                invoke-virtual {p0, p1}, Landroid/view/View;->setBackgroundColor(I)V
            """.trimIndent(),
        )
    }
}

@Suppress("unused")
val amoledPatch = resourcePatch(
    name = "AMOLED theme & colors",
    description = "Customizes dark theme backgrounds (true black AMOLED or any hex color), static accent colors, and optional Android 12+ Material You dynamic wallpaper accents.",
    default = true,
) {
    compatibleWith(soundcloud)
    category(INTERFACE)
    dependsOn(originalInput, amoledBottomBarPatch)

    amoledBgColorOption = stringOption(
        key = "darkBackgroundColor",
        default = "#000000",
        values = mapOf(
            "Pure black (AMOLED)" to "#000000",
            "Charcoal" to "#121212",
            "Midnight blue" to "#0B1020",
            "Deep violet" to "#130D1F",
            "Dark emerald" to "#0A1714",
            "Warm espresso" to "#18110E",
        ),
        title = "Dark theme background color",
        description = "Hex color (#RRGGBB or #AARRGGBB) for dark theme surfaces, dialogs, bottom navigation bar, and mini-player footer.",
        required = true,
    ) { it != null && HEX_COLOR_REGEX.matches(it.trim()) }

    val accentColorOption = stringOption(
        key = "accentColor",
        default = "#FF5500",
        values = mapOf(
            "SoundCloud Orange (default)" to "#FF5500",
            "Crimson" to "#DC143C",
            "Blue" to "#1E90FF",
            "Green" to "#32CD32",
            "Purple" to "#8A2BE2",
            "Pink" to "#FF69B4",
            "Cyan" to "#00BCD4",
            "Gold" to "#FFB300",
        ),
        title = "Accent color",
        description = "Hex color (#RRGGBB or #AARRGGBB) for SoundCloud accent controls and waveform progress. Used as fallback on Android 9-11 when Material You is enabled.",
        required = true,
    ) { it != null && HEX_COLOR_REGEX.matches(it.trim()) }

    val materialYouOption = booleanOption(
        key = "materialYouAccents",
        default = false,
        title = "Material You accents (Android 12+)",
        description = "Applies Android 12+ dynamic wallpaper palette (Monet) to accent controls, links, and waveform progress. Overrides the static accent color on API 31+.",
    )

    execute {
        val trueBlack = "@color/blackOT"
        val normalizedBgHex = normalizeHexColor(amoledBgColorOption?.value, "#FF000000")
        val isDefaultBlack = normalizedBgHex == "#FF000000"
        val surfaceColor = if (isDefaultBlack) trueBlack else normalizedBgHex
        val dialogColor = if (isDefaultBlack) "#000000" else normalizedBgHex

        val normalizedAccentHex = normalizeHexColor(accentColorOption.value, "#FFFF5500")
        val isDefaultAccent = normalizedAccentHex == "#FFFF5500"
        val materialYouEnabled = materialYouOption.value ?: false
        val updateAccents = materialYouEnabled || !isDefaultAccent

        // 1) Base colors: dark theme surfaces + accent fallback colors
        document("res/values/colors.xml").use { document ->
            val colors = document.getElementsByTagName("color")
            listOf(
                "dark_mode_surface",
                "design_dark_default_color_background",
                "design_dark_default_color_surface",
            ).forEach { colors.findElementByAttributeValue("name", it)?.textContent = surfaceColor }

            colors.findElementByAttributeValue("name", "dialog_dark")?.textContent = dialogColor

            // Only override base @color/black when using true black so light-mode black text/icons stay untouched.
            if (isDefaultBlack) {
                colors.findElementByAttributeValue("name", "black")?.textContent = "#000000"
            }

            if (updateAccents) {
                document.upsertColor(colors, "shared_colors_special_action", normalizedAccentHex)
                document.upsertColor(colors, "soundcloud_orange", "@color/shared_colors_special_action")
                // Provide base fallback so @color/progressBelow in styles.xml always links on API < 31.
                document.upsertColor(colors, "progressBelow", withAlphaHex(normalizedAccentHex, "66"))
            }
        }

        // 2) Material You (Android 12+ / API 31+) dynamic wallpaper accent mappings
        if (materialYouEnabled) {
            val v31Path = "res/values-v31/colors.xml"
            val v31File = get(v31Path)
            if (!v31File.isFile) {
                v31File.parentFile?.mkdirs()
                v31File.writeText(
                    """
                        <?xml version="1.0" encoding="utf-8"?>
                        <resources>
                        </resources>
                    """.trimIndent() + "\n",
                )
            }

            val monetColors = mapOf(
                "shared_colors_special_action" to "@android:color/system_accent1_500",
                "progressBelow" to "@android:color/system_accent1_200",
                "dark_mode_link" to "@android:color/system_accent1_400",
                "light_mode_link" to "@android:color/system_accent1_600",
            )

            document(v31Path).use { document ->
                val colors = document.getElementsByTagName("color")
                monetColors.forEach { (name, value) ->
                    document.upsertColor(colors, name, value)
                }
            }
        }

        // 3) Waveform audio scrubber styles when custom accent or Material You is active
        if (updateAccents) {
            document("res/values/styles.xml").use { document ->
                val items = document.getElementsByTagName("item")
                for (index in 0 until items.length) {
                    val item = items.item(index) as? Element ?: continue
                    val current = item.textContent.trim()
                    if (!current.startsWith("@color/") && !current.startsWith("#")) continue
                    when (item.getAttribute("name")) {
                        "progressAbove" -> item.textContent = "@color/shared_colors_special_action"
                        "progressBelow" -> item.textContent = "@color/progressBelow"
                    }
                }
            }
        }

        // 4) Mini-player footer shape (older releases may only include the default variant)
        listOf("bth_footer_shape", "bth_footer_shape_dark_surfaces").forEach { name ->
            val path = "res/drawable/$name.xml"
            if (name.endsWith("dark_surfaces") && !get(path).isFile) return@forEach

            document(path).use { document ->
                val shapes = document.getElementsByTagName("shape")
                for (index in 0 until shapes.length) {
                    val shape = shapes.item(index) as Element
                    val gradients = shape.getElementsByTagName("gradient")
                    while (gradients.length > 0) shape.removeChild(gradients.item(0))
                    val solid = shape.getElementsByTagName("solid").item(0) as? Element
                        ?: document.createElement("solid").also { shape.appendChild(it) }
                    solid.setAttribute("android:color", surfaceColor)
                }
            }
        }
    }
}