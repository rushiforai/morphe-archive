package io.github.slyakotdev.patches.unolingo.theme

import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import io.github.slyakotdev.patches.unolingo.misc.UI
import io.github.slyakotdev.patches.unolingo.misc.afterLayout
import io.github.slyakotdev.patches.unolingo.misc.runtimePatch
import io.github.slyakotdev.patches.unolingo.shared.Constants.COMPATIBILITY_UNOLINGO

@Suppress("unused")
val darkThemePatch = patch(
    name = "Dark theme",
    description = "Uses dark slate backgrounds, high-contrast puzzle squares and light lettering, with separate alternate hint colors.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_UNOLINGO)
    dependsOn(runtimePatch)
    execute {
        // The black Equazi logo in the home footer is unreadable on the dark gradient.
        mutableClassDefBy("${UI}HomeActivity;").methods.single { it.name == "onCreate" }
            .afterLayout("Theme;->invertFooterLogo")
        for ((suffix, colors) in mapOf(
            "" to listOf("#1b2a40", "#162337", "#101c2c"),
            "_selected" to listOf("#305578", "#284a6d", "#234463"),
            "_pressed" to listOf("#27566a", "#21495d", "#1a4055"),
        )) {
            resourceXml("res/drawable/unolingo_gradient$suffix.xml").use { xml ->
                val gradient = xml.elements("gradient").single()
                listOf("start", "center", "end").forEachIndexed { i, key ->
                    gradient.setAttribute("android:${key}Color", colors[i])
                }
            }
        }
        // Buttons normally use glossy light PNGs. Reuse the dark, stateful selectors.
        resourceXml("res/drawable/button.xml").use { xml ->
            for (item in xml.elements("item")) {
                val suffix = when (item.attribute("android:drawable")) {
                    "@drawable/button_pressed" -> "_selected"
                    "@drawable/button_selected" -> "_selected"
                    else -> "_pressed"
                }
                item.setAttribute("android:drawable", "@drawable/unolingo_gradient$suffix")
            }
        }
        resourceXml("res/drawable/btn_default_bg.xml").use { xml ->
            for (item in xml.elements("item")) {
                val drawable = when (item.attribute("android:drawable")) {
                    "@drawable/btn_keyboard_disabled" -> "@drawable/unolingo_gradient"
                    "@drawable/btn_keyboard_normal" -> "@drawable/unolingo_gradient_pressed"
                    else -> "@drawable/unolingo_gradient_selected"
                }
                item.setAttribute("android:drawable", drawable)
            }
        }
        resourceXml("res/values/styles.xml").use { xml ->
            // Android's state list dims letters that are already on the board.
            xml.elements("style").single { it.attribute("name") == "InputButton" }
                .children("item").single { it.attribute("name") == "android:textColor" }
                .text = "@android:color/primary_text_dark"
            val board = xml.elements("style").single { it.attribute("name") == "Theme.Unolingo.Default" }
            for ((name, color) in mapOf(
                "backgroundColor" to "#344961", "backgroundColorBlock" to "#080e17",
                "backgroundColorClue" to "#24354b", "backgroundColorSelected" to "#38bdf8",
                "lineColor" to "#0b1422", "textColorClue" to "#f1f5f9",
            )) board.children("item").single { it.attribute("name") == name }.text = color
        }
        resourceXml("res/values/colors.xml").use { xml ->
            for ((name, color) in mapOf(
                "text_black" to "#eef6ff", "text_blue" to "#95dcff", "text_light_blue" to "#b6eaff",
                "text_green" to "#7ff3b7", "text_red" to "#ff9c9c", "text_purple" to "#e4bbff",
                "text_yellow" to "#ffe080", "divider_white" to "#32465e", "divider" to "#0b1422",
            )) xml.elements("color").single { it.attribute("name") == name }.text = color
        }
    }
}
