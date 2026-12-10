/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.goodreads

import app.fakh.patches.goodreads.shared.Constants.COMPATIBILITY_GOODREADS
import app.fakh.patches.goodreads.shared.Constants.MATERIAL_YOU
import app.fakh.patches.goodreads.shared.themeSwitchesPatch
import app.fakh.patches.shared.Variants
import app.fakh.patches.shared.featuresPatch
import app.fakh.patches.shared.register
import app.fakhradio.patches.shared.writeColors
import app.fakhradio.patches.shared.writeResourceFile
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourcePatch
import org.w3c.dom.Element

/** A Material 3 color: the role of Android 14+ and the tonal palette step Android 12 and 13 use instead. */
private data class Role(val v34: String, val v31: String)

/** An accent step, which is the same resource on every Android version. */
private fun accent(step: Int) = Role("system_accent1_$step", "system_accent1_$step")

private val surfaceLight = Role("system_surface_light", "system_neutral2_50")
private val canvasLight = Role("system_surface_container_low_light", "system_neutral2_100")
private val highLight = Role("system_surface_container_high_light", "system_neutral2_100")
private val borderLight = Role("system_surface_container_highest_light", "system_neutral2_200")
private val textLight = Role("system_on_surface_light", "system_neutral1_900")
private val subtextLight = Role("system_on_surface_variant_light", "system_neutral2_700")
private val outlineLight = Role("system_outline_light", "system_neutral2_500")

private val surfaceDark = Role("system_surface_dark", "system_neutral1_900")
private val cardDark = Role("system_surface_container_dark", "system_neutral1_900")
private val highDark = Role("system_surface_container_high_dark", "system_neutral2_800")
private val borderDark = Role("system_surface_container_highest_dark", "system_neutral2_700")
private val textDark = Role("system_on_surface_dark", "system_neutral1_100")
private val subtextDark = Role("system_on_surface_variant_dark", "system_neutral2_200")
private val outlineDark = Role("system_outline_dark", "system_neutral2_400")

/** Colors that keep their value: library palettes, other brands, states with a meaning, and book cover art. */
private val kept = Regex(
    "^(abc_|m3_|material_|mtrl_|design_|common_|notification_|call_|androidx|cardview_)" +
        "|(?i)brand|amazon|facebook|apple|alert|success|failure|warning|error|destructive|rating|bookcover|book_cover|rc_party|rc_banner|gca_",
)

/** Names of text and icon colors, which sit on top of a surface or a button. */
private val foreground = Regex("(?i)text|icon_fill|inverse_icon")

/** Names of the filled controls that Goodreads paints near-black (light) or cream (dark). */
private val control = Regex("(?i)button_?primary|primary_?button|primary_base|selected|checked|checkbox|radio|toggle|spoiler_switch|progress|fab_|gca_vote_cta_background")

/** The light-theme role of a brand color, or null to keep it. */
private fun lightRole(name: String, rgb: String): Role? = if (name == "tag_chip_selected_background_color") {
    accent(50)
} else when (rgb) {
    "ffffff", "fefdfc", "fcfbf9" -> surfaceLight.takeUnless { foreground.containsMatchIn(name) }
    "faf8f6", "f4f1ea", "f9f8f4", "fafafa", "f2f2f2", "f5f5f5" -> canvasLight
    "ebebeb", "ebe2d7", "f2eae6", "e9e9e9", "f3f0ea", "ebded1" -> highLight
    "cfccc9", "d6d0c4", "d8d8d8", "e5e5e5", "c2c7cc", "b9ab98" -> borderLight
    "1e1915", "333333", "382110", "604d40", "32362d" ->
        if (!foreground.containsMatchIn(name) && control.containsMatchIn(name)) accent(600) else textLight
    "4f4f4d" -> subtextLight
    "707070", "767676" -> subtextLight
    "8e8e97", "ababb0", "999999" -> outlineLight
    "409970", "3f8363", "377458", "409d69", "00635d", "c69259", "009688", "008577" -> accent(600)
    "2b7548", "825445", "a3743d" -> accent(700)
    "003b39" -> accent(800)
    "7fb1ae", "99c1bf" -> accent(300)
    "c0d9d6", "dfecea", "ebf0e5", "b7d6d6" -> accent(100)
    else -> null
}

/** The dark-theme role of a brand color, or null to keep it. */
private fun darkRole(name: String, rgb: String): Role? = if (name == "tag_chip_selected_background_color") {
    // A tag with books gets a faint tint of the wallpaper, not one more gray surface.
    accent(900)
} else when (rgb) {
    "1e1915" -> if (foreground.containsMatchIn(name)) accent(800) else surfaceDark
    "32362d" -> cardDark
    "4f4f4d", "3b4538" -> highDark.takeUnless { foreground.containsMatchIn(name) } ?: outlineDark
    "707070" -> if (foreground.containsMatchIn(name)) outlineDark else borderDark
    "ebe2d7", "ead0ad" -> if (!foreground.containsMatchIn(name) && control.containsMatchIn(name)) accent(200) else textDark
    "f2f2f2", "ebebeb" -> textDark
    "cfccc9", "c2c7cc" -> subtextDark
    "8e8e97", "ababb0" -> outlineDark
    "409970", "3f8363", "377458", "409d69", "00635d", "7fb1ae", "c69259", "825445", "69c5d2", "c0d9d6", "80cbc4", "99c1bf" -> accent(200)
    "bdebf0" -> accent(100)
    "2b7548", "259949" -> accent(500)
    "382110" -> accent(200).takeIf { control.containsMatchIn(name) }
    // Text on the Want to Read button, whose fill is a pale accent in the dark theme.
    "ffffff" -> accent(800).takeIf { Regex("(?i)text.*wtr").containsMatchIn(name) }
    else -> null
}

/** The page-loaded callback of the client behind every WebView screen. */
private object WebPageFinishedFingerprint : Fingerprint(
    definingClass = "Lcom/goodreads/kindle/ui/fragments/WebViewFragment\$createWebViewClient\$1;",
    name = "onPageFinished",
    parameters = listOf("Landroid/webkit/WebView;", "Ljava/lang/String;"),
    returnType = "V",
)

/** Loads a picture into the circular widget behind every avatar, cover and group image. */
private object CircleImageLoadFingerprint : Fingerprint(
    definingClass = "Lcom/goodreads/kindle/ui/widgets/CircleProgressImageView;",
    name = "loadImage",
    returnType = "V",
)

/** Shows the placeholder of the widget when there is nothing to load. */
private object CircleDefaultImageFingerprint : Fingerprint(
    definingClass = "Lcom/goodreads/kindle/ui/widgets/CircleProgressImageView;",
    name = "loadDefaultImage",
    returnType = "V",
)

/**
 * Goodreads draws almost everything from the color tokens in `colors.xml`, most of them aliases of a small beige,
 * gray and green palette. Each color is resolved to its value in both themes and, when that value is part of the
 * palette, replaced with the Material 3 role of the wallpaper palette. The More menu icons carry the tan accent as a
 * literal, so they are pointed at a themed color.
 *
 * Every resource goes into a folder for the `mcc999` configuration, which the app sets on its own contexts only while
 * the Material You switch is on, so the switch turns all of it on and off.
 */
private val materialYouResourcePatch = resourcePatch {
    execute {
        val variants = Variants({ decode(it) }, "mcc999")
        variants.snapshot("res/layout*/*.xml", "res/drawable*/icn_*.xml")

        fun colors(path: String): Map<String, String> = document(path).use { xml ->
            val nodes = xml.getElementsByTagName("color")
            (0 until nodes.length).map { nodes.item(it) as Element }
                .associate { it.getAttribute("name") to it.textContent.trim() }
        }

        val light = colors("res/values/colors.xml")
        val dark = light + colors("res/values-night/colors.xml")

        /** Follows `@color/` aliases to the literal or framework color behind [value]. */
        fun resolve(value: String, theme: Map<String, String>): String =
            if (value.startsWith("@color/")) theme[value.removePrefix("@color/")]?.let { resolve(it, theme) } ?: value else value

        /** The `rrggbb` of an opaque literal, or null for translucent colors and references. */
        fun opaque(value: String): String? = value.lowercase().removePrefix("#").let {
            when {
                !value.startsWith("#") -> null
                it.length == 3 -> it.map { digit -> "$digit$digit" }.joinToString("")
                it.length == 6 -> it
                it.length == 8 && it.startsWith("ff") -> it.drop(2)
                else -> null
            }
        }

        val v31 = mutableMapOf<String, String>()
        val v34 = mutableMapOf<String, String>()
        val night31 = mutableMapOf<String, String>()
        val night34 = mutableMapOf<String, String>()
        light.keys.filterNot { kept.containsMatchIn(it) }.forEach { name ->
            val day = resolve(light.getValue(name), light)
            val night = resolve(dark.getValue(name), dark)
            val dayRole = opaque(day)?.let { lightRole(name, it) }
            val nightRole = opaque(night)?.let { darkRole(name, it) }
            if (dayRole == null && nightRole == null) return@forEach

            // A night device falls back to values-v31 for colors without a night entry, so both themes are written.
            v31[name] = dayRole?.v31 ?: day.removePrefix("@android:color/")
            v34[name] = dayRole?.v34 ?: day.removePrefix("@android:color/")
            night31[name] = nightRole?.v31 ?: night.removePrefix("@android:color/")
            night34[name] = nightRole?.v34 ?: night.removePrefix("@android:color/")
        }
        if (v31.size < 100) throw PatchException("Goodreads: only ${v31.size} brand colors found in colors.xml.")

        listOf(
            "values-mcc999-v31" to v31,
            "values-mcc999-v34" to v34,
            "values-mcc999-night-v31" to night31,
            "values-mcc999-night-v34" to night34,
        )
            .forEach { (directory, values) -> writeColors(directory, values) }

        // The Want to Read button hardcodes white, which is unreadable on the dark theme's pale accent.
        val wtr = "res/layout/wtr_readstatusview.xml"
        decode(wtr)
        val button = get(wtr)
        val layout = button.readText()
        if ("\"@android:color/white\"" !in layout) throw PatchException("Goodreads: no white Want to Read text in $wtr.")
        button.writeText(layout.replace("\"@android:color/white\"", "\"@color/colorTextButtonWtrBase\""))

        // The action icons (pencil, check, add friend, follow and the like) are teal bitmaps, so each
        // view that shows one tints it, and the dots of the profile's More button follow.
        listOf(
            "profile_info_section", "social_buttons_default", "group_membership_section",
            "friend_request_card_layout", "fragment_topic_posts", "books_on_shelf_header_section",
        ).forEach { name ->
            val path = "res/layout/$name.xml"
            decode(path)
            document(path).use { xml ->
                val all = xml.getElementsByTagName("*")
                var tinted = 0
                (0 until all.length).map { all.item(it) as Element }.forEach { view ->
                    val tint = when {
                        view.getAttribute("android:drawableStart").let {
                            it.startsWith("@drawable/ic_teal_") || it == "@drawable/ic_more_button"
                        } -> "android:drawableTint"
                        view.getAttribute("android:src").startsWith("@drawable/ic_teal_") -> "android:tint"
                        else -> return@forEach
                    }
                    view.setAttribute(tint, "@color/colorTextActionSecondaryBase")
                    tinted++
                }
                if (tinted == 0) throw PatchException("Goodreads: no teal icon in $path.")
            }
        }

        decode("res/drawable*/icn_*.xml")
        val icons = get("res").listFiles().orEmpty().filter { it.name.startsWith("drawable") }
            .flatMap { it.listFiles().orEmpty().toList() }
            .filter { it.name.startsWith("icn_") && it.extension == "xml" }
        val tan = Regex("\"#(?:ff)?c69259\"", RegexOption.IGNORE_CASE)
        val themed = icons.count { file ->
            val text = file.readText()
            tan.containsMatchIn(text).also { if (it) file.writeText(text.replace(tan, "\"@color/more_menu_icon_brown\"")) }
        }
        if (themed == 0) throw PatchException("Goodreads: no More menu icons with the tan accent.")

        // The raster placeholder of a profile picture (a beige reader) is traced into a vector in the accent. It replaces the
        // picture, and the drawable nothing uses that the avatar code points at, while the switch is on.
        decode("res/drawable/whats_new_imprint_placeholder.xml")
        if (!get("res").resolve("drawable/whats_new_imprint_placeholder.xml").exists()) {
            throw PatchException("Goodreads: the unused placeholder drawable is gone.")
        }
        val vector = """<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android" android:width="93dp" android:height="96dp" android:viewportWidth="186" android:viewportHeight="191">
    <path android:fillColor="@color/more_menu_icon_brown" android:fillAlpha="0.2" android:pathData="M0,95.5a93,95.5 0 1,0 186,0a93,95.5 0 1,0 -186,0z" />
    <path android:fillColor="@color/more_menu_icon_brown" android:fillAlpha="0.6" android:pathData="M84.5,179.0C77.7,171.9 65.1,168.1 45.8,167.3L32.2,166.7L31.2,160.1C26.9,131.0 24.7,113.0 25.4,112.3C26.9,110.8 51.1,111.6 58.0,113.4C68.1,116.0 78.4,121.3 83.5,126.5L88.0,131.2L88.0,156.6C88.0,170.6 87.9,182.0 87.7,182.0C87.5,182.0 86.1,180.6 84.5,179.0zM98.0,157.0C98.0,131.7 98.0,131.7 100.5,128.5C106.5,120.6 121.8,113.8 137.7,111.9C146.8,110.8 159.4,111.1 160.7,112.4C161.2,112.9 158.4,135.6 154.9,159.6L153.8,166.7L140.1,167.3C120.9,168.1 110.1,171.3 102.1,178.5L98.0,182.2L98.0,157.0zM87.0,118.2C78.2,109.1 65.2,103.8 46.0,101.3L39.5,100.5L44.1,98.2C48.1,96.2 50.1,96.0 62.8,96.0L77.0,96.0L77.0,90.4C77.0,85.4 76.6,84.4 73.1,80.2C70.9,77.6 68.2,73.6 66.9,71.2C65.7,68.8 63.7,66.4 62.4,66.0C57.5,64.1 55.2,57.1 57.8,52.0C59.5,48.7 59.5,48.7 55.8,44.7C51.1,39.8 51.1,40.0 56.0,37.2C60.3,34.8 61.2,33.0 58.1,33.0C57.1,33.0 55.0,31.8 53.5,30.3C50.8,27.5 50.8,27.5 55.7,26.3C59.4,25.4 61.5,24.0 65.0,20.2C70.2,14.4 72.7,13.4 77.5,15.1C80.6,16.3 81.6,16.1 86.7,13.9C106.8,5.5 119.4,15.4 123.7,43.3C124.0,45.4 125.0,47.6 126.0,48.3C132.2,52.7 131.0,62.6 123.9,65.9C118.7,68.3 117.8,73.5 121.4,79.0L124.1,83.1L120.3,82.4C118.2,82.1 116.0,81.7 115.5,81.6C115.0,81.6 114.6,82.8 114.8,84.4C115.1,87.0 114.9,87.2 112.6,86.8C109.6,86.2 108.5,88.4 109.5,93.0C110.2,96.0 110.2,96.0 124.3,96.0C136.7,96.0 139.1,96.3 143.0,98.2L147.5,100.3L138.0,101.6C119.1,104.3 104.1,111.0 96.8,120.1C93.0,124.9 93.6,125.0 87.0,118.2z" />
</vector>
"""
        listOf("whats_new_imprint_placeholder", "unknown_profile_empty").forEach {
            writeResourceFile("drawable-mcc999/$it.xml", vector)
        }

        if (variants.move() == 0) throw PatchException("Goodreads: no layout or icon changed for Material You.")
    }
}

@Suppress("unused")
val materialYouPatch = patch(
    name = "Material You",
    description = "Uses your wallpaper's colors (Android 12+).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GOODREADS)
    category("Theme")
    dependsOn(materialYouResourcePatch, themeSwitchesPatch, featuresPatch)
    extendWith("extensions/extension.mpe")

    execute {
        register(MATERIAL_YOU)

        WebPageFinishedFingerprint.method.addInstructions(
            0,
            "invoke-static { p1 }, Lapp/fakh/extension/goodreads/WebColors;->apply(Landroid/webkit/WebView;)V",
        )
        listOf(CircleImageLoadFingerprint, CircleDefaultImageFingerprint).forEach {
            it.method.addInstructions(
                0,
                "invoke-static/range { p0 .. p0 }, Lapp/fakh/extension/goodreads/Avatars;->themePlaceholder(Landroid/view/View;)V",
            )
        }
    }
}
