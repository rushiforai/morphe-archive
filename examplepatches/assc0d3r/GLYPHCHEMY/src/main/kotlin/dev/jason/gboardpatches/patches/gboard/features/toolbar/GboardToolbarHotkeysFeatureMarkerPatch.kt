package dev.jason.gboardpatches.patches.gboard.features.toolbar

import app.morphe.patcher.patch.ResourcePatchContext
import app.morphe.patcher.patch.resourcePatch
import dev.jason.gboardpatches.patches.gboard.features.featureflags.applyFeatureMarker
import dev.jason.gboardpatches.patches.shared.Constants.COMPATIBILITY_GBOARD

internal val gboardToolbarHotkeysFeatureMarkerPatch = resourcePatch(
    name = "Toolbar Hotkeys Resources",
    description = "Adds the Flexboard hotkey icon pack and marks the toolbar hotkeys feature as present.",
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    execute { copyHotkeyIcons() }
    finalize { applyFeatureMarker(TOOLBAR_HOTKEYS_FEATURE_MARKER) }
}

internal const val TOOLBAR_HOTKEYS_FEATURE_MARKER =
    "dev.jason.gboardpatches.feature.toolbar_hotkeys"

// Must match Hotkeys.DEFAULT_ICON_NAMES and Hotkeys.EXTRA_ICON_NAMES in the extension.
private val HOTKEY_ICON_NAMES = listOf(
    "flexboard_icon_alternate_email",
    "flexboard_icon_password",
    "flexboard_icon_phone_enabled",
    "flexboard_icon_local_post_office",
    "flexboard_icon_home_pin",
    "flexboard_icon_work",
    "flexboard_icon_favorite",
    "flexboard_icon_kid_star",
    "flexboard_icon_credit_card",
    "flexboard_icon_hexagon",
    "flexboard_icon_hive",
    "flexboard_icon_sports_soccer",
    "flexboard_icon_snowflake",
    "flexboard_icon_token",
    "flexboard_icon_counter_0",
    "flexboard_icon_counter_1",
    "flexboard_icon_counter_2",
    "flexboard_icon_counter_3",
    "flexboard_icon_counter_4",
    "flexboard_icon_counter_5",
    "flexboard_icon_counter_6",
    "flexboard_icon_counter_7",
    "flexboard_icon_counter_8",
    "flexboard_icon_counter_9",
)

context(context: ResourcePatchContext)
private fun copyHotkeyIcons() = with(context) {
    val classLoader = object {}.javaClass.classLoader
    for (name in HOTKEY_ICON_NAMES) {
        val resourcePath = "drawable/$name.xml"
        val bytes = classLoader.getResourceAsStream(resourcePath)?.use { it.readBytes() }
            ?: error("Hotkey icon resource \"$resourcePath\" not found")
        val target = this["res/drawable/$name.xml", false]
        target.parentFile?.mkdirs()
        target.writeBytes(bytes)
    }
}