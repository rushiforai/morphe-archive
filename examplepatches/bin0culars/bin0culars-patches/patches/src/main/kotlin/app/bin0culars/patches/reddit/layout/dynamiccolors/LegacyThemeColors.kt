package app.bin0culars.patches.reddit.layout.dynamiccolors

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourceXml
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction

private const val LEGACY_LIGHT_STYLE = "Bin0WallpaperLegacyLight"
private const val LEGACY_DARK_STYLE = "Bin0WallpaperLegacyDark"

private val LEGACY_THEME_ATTRS = listOf(
    Triple("rdt_ds_color_canvas", "system_surface_container_light", "system_surface_container_lowest_dark"),
    Triple("rdt_ds_color_tone8", "system_surface_container_lowest_light", "system_surface_dark"),
    Triple("rdt_ds_color_tone7", "system_surface_container_low_light", "system_surface_container_low_dark"),
    Triple("rdt_ds_color_tone6", "system_surface_container_high_light", "system_surface_container_dark"),
    Triple("rdt_ds_color_tone5", "system_outline_variant_light", "system_outline_variant_dark"),
    Triple("rdt_ds_color_tone4", "system_surface_container_highest_light", "system_surface_container_highest_dark"),
    Triple("rdt_ds_color_tone3", "system_on_surface_variant_light", "system_on_surface_variant_dark"),
    Triple("rdt_ds_color_tone2", "system_on_surface_variant_light", "system_on_surface_variant_dark"),
    Triple("rdt_ds_color_tone1", "system_on_surface_light", "system_on_surface_dark"),
    Triple("rdt_ds_color_highlight", "system_secondary_container_light", "system_secondary_container_dark"),
    Triple("rdt_ds_color_primary", "system_primary_light", "system_primary_dark"),
    Triple("rdt_ds_color_secondary", "system_primary_light", "system_primary_dark"),
)

internal fun generateLegacyThemes() {
    appendLegacyStyles(
        "res/values/styles.xml",
        listOf(
            LEGACY_LIGHT_STYLE to emptyList(),
            LEGACY_DARK_STYLE to emptyList(),
        ),
    )

    val lightItems = LEGACY_THEME_ATTRS.map { (attr, light, _) -> attr to light }
    val darkItems = LEGACY_THEME_ATTRS.map { (attr, _, dark) -> attr to dark }
    appendLegacyStyles(
        "res/values-v34/styles.xml",
        listOf(
            LEGACY_LIGHT_STYLE to lightItems,
            LEGACY_DARK_STYLE to darkItems,
        ),
    )
}

private fun appendLegacyStyles(
    path: String,
    styles: List<Pair<String, List<Pair<String, String>>>>,
) {
    resourceXml(path, copy = false).use { doc ->
        styles.forEach { (name, items) ->
            doc.root.appendChild("style") {
                setAttribute("name", name)
                items.forEach { (attr, color) ->
                    appendChild("item") {
                        setAttribute("name", attr)
                        text = "@android:color/$color"
                    }
                }
            }
        }
    }
}

internal fun hookLegacyTheme() {
    val method = ThemeDelegateOnCreateFingerprint.method
    val setThemeIndex = ThemeDelegateOnCreateFingerprint.instructionMatches.last().index
    val regs = method.instructions[setThemeIndex] as? FiveRegisterInstruction
        ?: throw PatchException("setTheme at $setThemeIndex in ${method.name} is not FiveRegisterInstruction")
    // Insert after setTheme so branches jumping to the following :cond_0 label skip our call.
    method.addInstructions(
        setThemeIndex + 1,
        "invoke-static {v${regs.registerC}, v${regs.registerD}}, $EXTENSION_CLASS->applyLegacyTheme(Landroid/content/Context;I)V",
    )
}
