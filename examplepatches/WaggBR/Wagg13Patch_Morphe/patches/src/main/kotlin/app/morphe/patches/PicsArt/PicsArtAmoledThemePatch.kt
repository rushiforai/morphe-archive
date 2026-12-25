package app.morphe.patches.picsart

import app.morphe.patcher.patch.resourcePatch
import org.w3c.dom.Element

/**
 * Picsart ships its dark palette as plain colors (not Material tokens), so the
 * AMOLED variant forces black surfaces, light foregrounds and targeted layout views.
 */

// AMOLED surfaces and common foreground tokens are forced in every configuration.
// Some launch-order activities discard uiMode, so values-night alone is not enough.
private val AMOLED_DARK_PALETTE = mapOf(
    "darkBackgroundMain" to "#FF000000",
    "darkBackgroundTransparent" to "#CC000000",
    "dark_canvas" to "#FF000000",
    "dark_primary_navigation" to "#FF000000",
    "dark_secondary_navigation" to "#FF000000",
    "background" to "#FF000000",
    "backgroundMain" to "#FF000000",
    "background_material_dark" to "#FF000000",
    "canvas" to "#FF000000",
    "design_dark_default_color_background" to "#FF000000",
    "design_dark_default_color_surface" to "#FF000000",
    "openchat_background" to "#FF000000",
    "primary_navigation" to "#FF000000",
    "secondary_layer_background_color" to "#FF000000",
    "secondary_navigation" to "#FF000000",
    "lightBackgroundMain" to "#FF000000",
    "light_background" to "#FF000000",
    "light_canvas" to "#FF000000",
    "light_gray" to "#FF000000",
    "light_primary_navigation" to "#FF000000",
    "light_secondary_layer_background_color" to "#FF000000",
    "light_secondary_navigation" to "#FF000000",
    "icon_color" to "#FFB3B3B3",
    "iconTypographyPrimary1" to "#FFFFFFFF",
    "light_icon_color" to "#FFB3B3B3",
    "light_subtitle" to "#FFB3B3B3",
    "light_title" to "#FFFFFFFF",
    "light_typography" to "#FFB3B3B3",
    "messageColor" to "#FFB3B3B3",
    "metaColor" to "#FFB3B3B3",
    "target_item_text" to "#FFFFFFFF",
    "titleColor" to "#FFC9C9C9",
    "typography" to "#FFB3B3B3",
)

private const val AMOLED_BLACK = "@color/design_dark_default_color_background"

private val AMOLED_BLACK_LAYOUT_ROOTS = setOf(
    "activity_onboard_iq.xml",
    "feed_content_fragment_layout.xml",
    "fragment_onboarding.xml",
    "fragment_onboarding_cards.xml",
    "home_fragment_layout.xml",
)

private val AMOLED_LIGHT_ICON_IDS = setOf("@id/search_action", "@id/notification_badge")

private val AMOLED_BLACK_STYLES = setOf("ToolbarLight")

private val LIGHT_LAYOUT_BACKGROUNDS = setOf(
    "@color/background",
    "@color/backgroundMain",
    "@color/canvas",
    "@color/primary_navigation",
    "@color/secondary_layer_background_color",
    "@color/secondary_navigation",
    "@color/white",
    "@color/color_white",
    "@color/lightBackgroundMain",
    "@color/light_background",
    "@color/light_canvas",
    "@color/light_gray",
    "@color/light_primary_navigation",
    "#ffffff",
    "#ffffffff",
)

// Sem `name`: dependência interna de "Enable dark mode". As cores AMOLED eram um patch separado
// ("AMOLED dark theme"); agora são parte do pacote de tema escuro e não aparecem na seleção
// (AGENTS.md, "Patch selection").
@Suppress("unused")
val picsartAmoledThemePatch = resourcePatch {
    compatibleWith(COMPATIBILITY_PICSART)

    execute {
        decode("res/**")
        val resDir = get("res")

        resDir.listFiles { file -> file.isDirectory && file.name.startsWith("values") }
            ?.forEach { dir ->
                if (!dir.resolve("colors.xml").isFile) return@forEach
                document("res/${dir.name}/colors.xml").use { doc ->
                    val colors = doc.getElementsByTagName("color")
                    val existing = buildMap {
                        for (i in 0 until colors.length) {
                            val node = colors.item(i) as? Element ?: continue
                            put(node.getAttribute("name"), node)
                        }
                    }

                    AMOLED_DARK_PALETTE.forEach { (name, value) ->
                        val node = existing[name]
                        if (node != null) {
                            node.textContent = value
                        } else {
                            doc.documentElement.appendChild(
                                doc.createElement("color").apply {
                                    setAttribute("name", name)
                                    textContent = value
                                },
                            )
                        }
                    }
                }
            }

        resDir.listFiles { file -> file.isDirectory && file.name.startsWith("layout") }
            ?.forEach { dir ->
                dir.listFiles { file -> file.isFile && file.extension == "xml" }
                    ?.forEach { file ->
                        document("res/${dir.name}/${file.name}").use { doc ->
                            val root = doc.documentElement
                            if (root.tagName == "merge") return@use
                            val background = root.getAttribute("android:background").trim().lowercase()
                            if (file.name in AMOLED_BLACK_LAYOUT_ROOTS || background in LIGHT_LAYOUT_BACKGROUNDS) {
                                root.setAttribute("android:background", AMOLED_BLACK)
                            }

                            // Popular-search cards: CardView fill follows its light default (theme2 A.4.2).
                            if (file.name == "popular_card_item_view.xml") {
                                check(root.tagName == "androidx.cardview.widget.CardView") {
                                    "PicsArt: popular_card_item_view root changed: ${root.tagName}"
                                }
                                if (root.getAttribute("xmlns:app").isEmpty()) {
                                    root.setAttribute("xmlns:app", "http://schemas.android.com/apk/res-auto")
                                }
                                root.setAttribute("app:cardBackgroundColor", AMOLED_BLACK)
                            }

                            if (file.name == "home_toolbar_layout.xml" || file.name == "feed_content_fragment_layout.xml") {
                                val nodes = doc.getElementsByTagName("*")
                                for (j in 0 until nodes.length) {
                                    val node = nodes.item(j) as? Element ?: continue
                                    val id = node.getAttribute("android:id")
                                    if (file.name == "home_toolbar_layout.xml" && id in AMOLED_LIGHT_ICON_IDS) {
                                        node.setAttribute("android:tint", "@color/icon_color")
                                    }
                                    if (file.name == "feed_content_fragment_layout.xml" && id == "@id/social_swipe_refresh") {
                                        node.setAttribute("android:background", AMOLED_BLACK)
                                    }
                                }
                            }
                        }
                    }
            }

        resDir.listFiles { file -> file.isDirectory && file.name.startsWith("values") }
            ?.forEach { dir ->
                if (!dir.resolve("styles.xml").isFile) return@forEach
                document("res/${dir.name}/styles.xml").use { doc ->
                    val styles = doc.getElementsByTagName("style")
                    for (i in 0 until styles.length) {
                        val style = styles.item(i) as? Element ?: continue
                        val styleName = style.getAttribute("name")
                        if (!styleName.startsWith("PicsartAppTheme") && styleName !in AMOLED_BLACK_STYLES) continue
                        val items = style.getElementsByTagName("item")
                        for (j in 0 until items.length) {
                            val item = items.item(j) as? Element ?: continue
                            if (item.getAttribute("name") !in setOf(
                                    "android:background",
                                    "android:windowBackground",
                                    "android:colorBackground",
                                )
                            ) {
                                continue
                            }
                            if (item.textContent.trim().lowercase() in LIGHT_LAYOUT_BACKGROUNDS) {
                                item.textContent = AMOLED_BLACK
                            }
                        }
                    }
                }
            }
    }
}
