package io.github.slyakotdev.patches.cbcgem.theme

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import io.github.slyakotdev.patches.cbcgem.shared.Constants.COMPATIBILITY_CBCGEM
import io.github.slyakotdev.patches.cbcgem.shared.Constants.COMPATIBILITY_CBCGEM_TV

/** `grey1`, the page background: `#191919`, also used at several opacities in gradients. */
private const val PAGE_GREY = "191919"
private const val PAGE_GREY_RGB = 0x191919L

/** Bars and panels that alias `grey2` (`#222222`) through their own colour name. */
private val BLACK_COLORS = listOf(
    "bottom_nav_bar_background",
    "default_toolbar_background",
    "edit_mode_toolbar_background",
    "promo_toolbar_background",
    "episode_list_panel_background",
    "season_list_panel_background",
)

/**
 * Layouts whose full-width page area is painted `grey2` directly. Cards, dialogs, text fields
 * and image placeholders also use `grey2` and keep it, so they stay visible on black.
 */
private val GREY2_PAGE_LAYOUTS = listOf(
    "ott_show_contents",
    "ott_show_seasons",
    "ott_show_lineup_item",
    "ott_category_filters",
    "fragment_ott_search",
)

private val GREY2_REFERENCES = setOf("@color/grey2", "@color/gray2")

@Suppress("unused")
val trueBlackOledPatch = patch(
    name = "True black OLED",
    description = "Uses pure black (#000000) for CBC Gem's page backgrounds, top and bottom bars, " +
        "show and episode lists, search, settings and splash screen instead of dark grey. Cards, dialogs " +
        "and text fields stay dark grey so they remain visible.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CBCGEM, COMPATIBILITY_CBCGEM_TV)

    execute {
        // 1. Shared palette. The gray1_* colours are grey1 at partial opacity (scrims and the
        //    fades under artwork), so they move to black with it; otherwise the fades would end
        //    in a visible grey band.
        resourceXml("res/values/colors.xml").use { colors ->
            val elements = colors.elements("color").associateBy { it.attribute("name") }
            val pageGreys = elements.values.filter { it.text.endsWith(PAGE_GREY) }
            check(pageGreys.any { it.attribute("name") == "grey1" }) { "Could not locate grey1 in colors.xml" }
            pageGreys.forEach { it.text = it.text.removeSuffix(PAGE_GREY) + "000000" }

            BLACK_COLORS.forEach { name ->
                val element = elements[name] ?: error("Could not locate color $name in colors.xml")
                element.text = "#ff000000"
            }
        }

        // 2. System navigation bar below the app's own bottom bar, and the window behind
        //    full-screen dialogs such as Settings.
        resourceXml("res/values/styles.xml").use { styles ->
            for ((style, item) in listOf(
                "Base.Theme" to "android:navigationBarColor",
                "Theme.Ott.FullScreenDialog" to "android:windowBackground",
            )) {
                styles.elements("style").single { it.attribute("name") == style }
                    .elements("item").single { it.attribute("name") == item }
                    .text = "@color/black"
            }
        }

        // 3. Show page, episode list, category filters and search.
        GREY2_PAGE_LAYOUTS.forEach { layout ->
            resourceXml("res/layout/$layout.xml").use { document ->
                val painted = (
                    sequenceOf(document.root) + document.elements("View") +
                        document.elements("androidx.recyclerview.widget.RecyclerView")
                    ).filter { it.attribute("android:background") in GREY2_REFERENCES }.toList()
                check(painted.isNotEmpty()) { "Could not locate the grey2 background in $layout.xml" }
                painted.forEach { it.setAttribute("android:background", "@color/black") }
            }
        }

        // 4. The Compose copy of grey1, at every opacity.
        val palette = ComposePaletteFingerprint.matchOrNull()?.method
            ?: error("Could not locate the Compose palette (LOk/j;) in this CBC Gem version")
        palette.implementation!!.instructions.withIndex()
            .filter { (_, instruction) ->
                instruction is WideLiteralInstruction && instruction is OneRegisterInstruction &&
                    instruction.wideLiteral ushr 32 == 0L &&
                    instruction.wideLiteral and 0xffffffL == PAGE_GREY_RGB
            }
            .map { (index, instruction) ->
                val alpha = (instruction as WideLiteralInstruction).wideLiteral and 0xff000000L
                Triple(index, (instruction as OneRegisterInstruction).registerA, alpha)
            }
            .forEach { (index, register, alpha) ->
                palette.replaceInstruction(index, "const-wide v$register, 0x${alpha.toString(16)}L")
            }
    }
}
