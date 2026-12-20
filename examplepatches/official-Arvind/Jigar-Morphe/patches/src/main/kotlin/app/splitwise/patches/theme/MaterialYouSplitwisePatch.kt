/*
 * Copyright © 2026 Arvind Ji (Jigar Morphe)
 * https://github.com/official-Arvind/Jigar-Morphe
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.splitwise.patches.theme

import app.splitwise.patches.shared.Constants.COMPATIBILITY_SPLITWISE
import app.jigar.patches.universal.addMenuFlag
import app.jigar.patches.universal.menuPatch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import org.w3c.dom.Element

/** The app's root night theme, the one carrying every dark background. */
private const val ROOT_THEME = "Base.V24.Theme.Splitwise"

/** The style the runtime layers on before a screen is created. */
private const val OVERLAY = "JigarMaterialYou"

/** Splitwise's own greys, which become the system's neutral tones. */
private const val GREY_10 = "@color/palette_gray_10"
private const val GREY_20 = "@color/palette_gray_20"
private const val GREY_30 = "@color/palette_gray_30"

/** The tones read from the wallpaper's palette on Android 12 and newer. */
private const val NEUTRAL_BACKGROUND = "@android:color/system_neutral1_900"
private const val NEUTRAL_CARD = "@android:color/system_neutral1_800"

/**
 * Splitwise: the dark theme takes the colours of the wallpaper instead of its own greys.
 *
 * The night theme paints every background, surface and bottom sheet with palette_gray_10 and keeps cards a shade
 * lighter in gray_20/30. A theme overlay sets those same attributes to the system's neutral tones, which Android
 * derives from the wallpaper, so old and Compose screens both follow. Applied at runtime by the switch, and only
 * on Android 12 and newer, where the system tones exist.
 */
private val materialYouOverlay = resourcePatch {
    execute {
        val directories = get("res").listFiles { file -> file.isDirectory && file.name.startsWith("values-night") }
            ?: emptyArray()
        var nightFile: String? = null
        var backgrounds = linkedSetOf<String>()
        var cards = linkedSetOf<String>()
        for (directory in directories) {
            val path = "res/${directory.name}/styles.xml"
            // Night styles decode on demand, so the file is opened rather than asked whether it exists.
            val parsed = runCatching { document(path) }.getOrNull() ?: continue
            val background = linkedSetOf<String>()
            val card = linkedSetOf<String>()
            parsed.use { document ->
                val styles = document.getElementsByTagName("style")
                for (s in 0 until styles.length) {
                    val style = styles.item(s) as? Element ?: continue
                    if (style.getAttribute("name") != ROOT_THEME) continue
                    val items = style.getElementsByTagName("item")
                    for (index in 0 until items.length) {
                        val item = items.item(index) as? Element ?: continue
                        when (item.textContent.trim()) {
                            GREY_10 -> background += item.getAttribute("name")
                            GREY_20, GREY_30 -> card += item.getAttribute("name")
                        }
                    }
                }
            }
            if (background.size > backgrounds.size) {
                backgrounds = background
                cards = card
                nightFile = path
            }
        }
        val file = nightFile
        if (file == null || backgrounds.isEmpty()) {
            throw PatchException("Splitwise's night theme was not found - unsupported version")
        }

        document(file).use { document ->
            val style = document.createElement("style").apply { setAttribute("name", OVERLAY) }
            for (attribute in backgrounds) {
                style.appendChild(document.createElement("item").apply {
                    setAttribute("name", attribute)
                    textContent = NEUTRAL_BACKGROUND
                })
            }
            for (attribute in cards) {
                style.appendChild(document.createElement("item").apply {
                    setAttribute("name", attribute)
                    textContent = NEUTRAL_CARD
                })
            }
            document.documentElement.appendChild(style)
        }
        // The overlay has to exist in every configuration; the light copy is empty and changes nothing.
        document("res/values/styles.xml").use { document ->
            document.documentElement.appendChild(document.createElement("style").apply { setAttribute("name", OVERLAY) })
        }
        document("AndroidManifest.xml").use { it.addMenuFlag("app.jigar.menu.materialyou") }
    }
}

@Suppress("unused")
val splitwiseMaterialYouPatch = bytecodePatch(
    name = "Material You (Splitwise)",
    description = "The dark theme takes the neutral colours of your wallpaper instead of its own greys. " +
        "Switch in Jigar Morphe > Appearance. Android 12 and newer.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_SPLITWISE)
    dependsOn(menuPatch, materialYouOverlay)
}
