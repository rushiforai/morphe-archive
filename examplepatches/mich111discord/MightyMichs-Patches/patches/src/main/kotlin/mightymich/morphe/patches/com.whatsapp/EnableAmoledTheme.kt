package mightymich.morphe.patches.com.whatsapp

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import org.w3c.dom.Element

/**
 * Black AMOLED theme for WhatsApp (issue #54).
 *
 * Forces night/dark preference where possible and rewrites common surface /
 * background color resources to pure black (#FF000000) so OLED panels can
 * turn pixels off. Not a full redesign — accent colors and media stay intact.
 *
 * Experimental: resource names drift between builds; soft where possible.
 */
@Suppress("unused")
val enableAmoledThemeResourcePatch = resourcePatch(
    name = "Black AMOLED theme (resources)",
    description = "Sets common background / surface colors to pure black for OLED. " +
        "Pairs with the night-mode gate patch. Experimental.",
    default = false,
) {
    compatibleWith(WhatsAppCompatibility.WHATSAPP)

    execute {
        val pureBlack = "#FF000000"
        // Names commonly used for chat list / conversation chrome across WA builds
        val blackKeys = setOf(
            "primary_surface",
            "primary_surface_elevation",
            "secondary_surface",
            "tertiary_surface",
            "background",
            "background_color",
            "windowBackground",
            "conversation_background",
            "conversation_row_background",
            "panel_background",
            "list_background",
            "gray",
            "gray_light",
            "gray_dark",
            "wds_color_surface",
            "wds_color_background",
            "wds_color_elevated_background",
            "wds_color_chat_background",
            "settings_background",
            "status_bar_color",
            "navigation_bar_color",
            "action_bar_color",
            "toolbar_color",
            "primary_dark",
            "black",
        )

        fun recolor(documentName: String) {
            try {
                document(documentName).use { document ->
                    val colors = document.getElementsByTagName("color")
                    for (i in 0 until colors.length) {
                        val node = colors.item(i) as? Element ?: continue
                        val name = node.getAttribute("name")
                        if (name.isNullOrEmpty()) continue
                        val lower = name.lowercase()
                        if (name in blackKeys ||
                            lower.contains("background") ||
                            lower.contains("surface") ||
                            lower.endsWith("_bg") ||
                            lower.contains("chat_bg") ||
                            lower.contains("panel_bg")
                        ) {
                            // Keep pure red/green status accents alone
                            if (lower.contains("unread") || lower.contains("online") ||
                                lower.contains("accent") || lower.contains("teal") ||
                                lower.contains("green") && !lower.contains("background")
                            ) {
                                continue
                            }
                            node.textContent = pureBlack
                        }
                    }
                }
            } catch (_: Exception) {
            }
        }

        // Default + night / values-night packs when present
        for (path in listOf(
            "res/values/colors.xml",
            "res/values-night/colors.xml",
            "res/values-v31/colors.xml",
            "res/values-night-v31/colors.xml",
        )) {
            recolor(path)
        }
    }
}

@Suppress("unused")
val enableAmoledThemeBytecodePatch = bytecodePatch(
    name = "Black AMOLED theme (Experimental)",
    description = "Forces dark / night mode gates and depends on pure-black color " +
        "resources for OLED. Experimental — may miss some screens.",
    default = false,
) {
    compatibleWith(WhatsAppCompatibility.WHATSAPP)
    dependsOn(enableAmoledThemeResourcePatch)

    execute {
        val returnTrue = """
            const/4 v0, 0x1
            return v0
        """
        val returnFalse = """
            const/4 v0, 0x0
            return v0
        """

        var hits = 0
        val seen = mutableSetOf<String>()
        val markers = listOf(
            "night_mode",
            "nightMode",
            "isNightMode",
            "dark_mode",
            "darkMode",
            "isDarkMode",
            "theme_mode",
            "ThemeMode",
            "force_dark",
            "FORCE_DARK",
            "ui_mode",
            "UI_MODE_NIGHT",
        )

        for (marker in markers) {
            val defs = try {
                classDefByStrings(marker)
            } catch (_: Exception) {
                emptyList()
            }
            for (def in defs) {
                if (!seen.add(def.type)) continue
                val t = def.type
                if (t.startsWith("Landroid") || t.startsWith("Landroidx") ||
                    t.startsWith("Ljava") || t.startsWith("Lkotlin")
                ) {
                    continue
                }
                val clazz = try {
                    mutableClassDefBy(def)
                } catch (_: Exception) {
                    continue
                }
                for (method in clazz.methods) {
                    if (method.parameterTypes.isNotEmpty()) continue
                    if (method.returnType != "Z") continue
                    val n = method.name.lowercase()
                    try {
                        when {
                            n.contains("night") || n.contains("dark") -> {
                                if (n.contains("light") || n.contains("disable")) {
                                    method.addInstructions(0, returnFalse)
                                } else {
                                    method.addInstructions(0, returnTrue)
                                }
                                hits++
                            }
                        }
                    } catch (_: Exception) {
                    }
                }
            }
        }
        // Soft-success
    }
}
