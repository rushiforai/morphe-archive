package dev.custom.gboardpatches.patches.shared

import app.morphe.patcher.patch.ResourcePatchContext
import app.morphe.patcher.patch.resourcePatch
import org.w3c.dom.Document
import org.w3c.dom.Element
import java.util.Collections
import java.util.EnumSet

private const val SETTINGS_XML = "res/xml/settings.xml"
private const val SETTINGS_LEGACY_XML = "res/xml/settings_legacy.xml"
private const val HUB_SETTINGS_XML = "res/xml/encarnian_patches_settings.xml"
private const val HUB_ICON_XML = "res/drawable/encarnian_patches_icon.xml"
private const val CHEVRON_ICON_XML = "res/drawable/encarnian_chevron_right.xml"
private const val CHEVRON_LAYOUT_XML = "res/layout/encarnian_pref_chevron.xml"
private const val HUB_ENTRY_KEY = "encarnian_patches_entry"
private const val HUB_FRAGMENT_CLASS = "dev.custom.gboardpatches.ui.EncarnianSettingsFragment"
private const val HEADER_PREF_TAG = "com.google.android.libraries.inputmethod.settings.widget.HeaderPreference"

// Shared preference keys used across settings hub and runtime hooks
const val PREF_KEY_MODERN_KEYPRESS_HAPTICS = "pref_key_enc_modern_keypress_haptics"
const val PREF_KEY_ROUNDED_PANEL_ENABLED = "pref_key_enc_rounded_panel_enabled"
const val PREF_KEY_ROUNDED_TOP_DP = "pref_key_enc_rounded_top_dp"
const val PREF_KEY_ROUNDED_BOTTOM_DP = "pref_key_enc_rounded_bottom_dp"
const val PREF_KEY_ROUNDED_AUTO_CLEARANCE = "pref_key_enc_rounded_auto_clearance"
const val PREF_KEY_ROUNDED_EXTRA_TOP_DP = "pref_key_enc_rounded_extra_top_dp"
const val PREF_KEY_DISABLE_ONE_HANDED_ENTER = "pref_key_enc_disable_one_handed_enter"
const val PREF_KEY_TRY_KEYBOARD = "pref_key_enc_try_keyboard"

// Frosted Glass preference keys
const val PREF_KEY_GLASS_ENABLED = "pref_key_enc_glass_enabled"
const val PREF_KEY_GLASS_BLUR_STRENGTH = "pref_key_enc_glass_blur_strength"
const val PREF_KEY_GLASS_CUSTOM_BG_TRANSPARENCY = "pref_key_enc_glass_custom_bg_transparency"
const val PREF_KEY_GLASS_BG_TRANSPARENCY = "pref_key_enc_glass_bg_transparency"
const val PREF_KEY_GLASS_CUSTOM_KEY_TRANSPARENCY = "pref_key_enc_glass_custom_key_transparency"
const val PREF_KEY_GLASS_KEY_TRANSPARENCY = "pref_key_enc_glass_key_transparency"
const val PREF_KEY_GLASS_SEAMLESS_NAV_BAR = "pref_key_enc_glass_seamless_nav_bar"

// Custom Keyboard Colors preference keys
const val PREF_KEY_COLORS_ENABLED = "pref_key_enc_colors_enabled"
const val PREF_KEY_COLOR_BG = "pref_key_enc_color_bg"
const val PREF_KEY_COLOR_HEADER = "pref_key_enc_color_header"
const val PREF_KEY_COLOR_KEY = "pref_key_enc_color_key"
const val PREF_KEY_COLOR_MODIFIER = "pref_key_enc_color_modifier"
const val PREF_KEY_COLOR_SPACEBAR = "pref_key_enc_color_spacebar"
const val PREF_KEY_COLOR_ACTION = "pref_key_enc_color_action"
const val PREF_KEY_COLOR_TEXT = "pref_key_enc_color_text"
const val PREF_KEY_COLOR_ACTION_TEXT = "pref_key_enc_color_action_text"

internal enum class EncarnianSettingsSection {
    MODERN_HAPTICS,
    BACKSPACE_HAPTICS,
    GLIDE_TRAIL,
    ROUNDED_PANEL,
    FROSTED_GLASS,
    CUSTOM_COLORS,
    DISABLE_ONE_HANDED_ENTER,
    ENTER_TASKER_EVENT
}

internal object EncarnianSettingsHubRegistry {
    private val sections: MutableSet<EncarnianSettingsSection> =
        Collections.synchronizedSet(EnumSet.noneOf(EncarnianSettingsSection::class.java))

    fun clear() {
        sections.clear()
    }

    fun register(section: EncarnianSettingsSection) {
        sections.add(section)
    }

    fun snapshot(): Set<EncarnianSettingsSection> {
        synchronized(sections) {
            return EnumSet.copyOf(sections)
        }
    }
}

/**
 * Shared internal resource patch that creates the dedicated "Encarnian Patches" settings hub
 * (`res/xml/encarnian_patches_settings.xml`) with colored circular category cards that open
 * dedicated native Gboard settings sub-pages (`res/xml/encarnian_cat_*.xml`), and injects a
 * single native entry row into Gboard's main settings menu (`settings.xml` / `settings_legacy.xml`).
 *
 * Only categories for patches selected by the user are emitted — keeping Gboard's stock menus
 * clean, coexisting cleanly beside other patch hubs, and 100% immune to Package Rename.
 */
internal val encarnianSettingsHubPatch = resourcePatch(
    description = "Adds the dedicated Encarnian Patches hub and category sub-pages to Gboard's settings."
) {
    compatibleWith(GboardCompatibility.GBOARD)
    dependsOn(gboardSettingsUiBridgePatch)

    execute {
        EncarnianSettingsHubRegistry.clear()
    }

    finalize {
        val enabled = EncarnianSettingsHubRegistry.snapshot()
        if (enabled.isEmpty()) return@finalize

        // 1. Write hub icon, category badge icons, and chevron widget layout
        writeDrawablesAndLayouts()

        // 2. Write main Encarnian Patches hub screen (category cards -> dedicated sub-pages)
        writeHubSettingsXml(enabled)

        // 3. Write dedicated sub-page XMLs for each enabled category
        writeCategorySubPages(enabled)

        // 4. Inject "Encarnian Patches" HeaderPreference into main settings screens
        patchMainSettingsMenu(SETTINGS_XML, required = true)
        patchMainSettingsMenu(SETTINGS_LEGACY_XML, required = false)
    }
}

private fun ResourcePatchContext.writeTextRes(path: String, content: String) {
    val file = get(path, copy = true)
    file.parentFile?.mkdirs()
    file.writeText(content)
}

private fun buildCircleBadgeIcon(bgHex: String, innerPathData: String): String {
    return """
        <?xml version="1.0" encoding="utf-8"?>
        <vector xmlns:android="http://schemas.android.com/apk/res/android"
            android:width="40dp"
            android:height="40dp"
            android:viewportWidth="40"
            android:viewportHeight="40">
            <path
                android:fillColor="$bgHex"
                android:pathData="M20,2 C29.94,2 38,10.06 38,20 C38,29.94 29.94,38 20,38 C10.06,38 2,29.94 2,20 C2,10.06 10.06,2 20,2 Z" />
            <group
                android:translateX="9.8"
                android:translateY="9.8"
                android:scaleX="0.85"
                android:scaleY="0.85">
                <path
                    android:fillColor="#FFFFFFFF"
                    android:pathData="$innerPathData" />
            </group>
        </vector>
    """.trimIndent() + "\n"
}

private fun ResourcePatchContext.writeDrawablesAndLayouts() {
    // Main Gboard Settings row icon (monochrome tinted to match Gboard's stock settings rows)
    writeTextRes(
        HUB_ICON_XML,
        """
        <?xml version="1.0" encoding="utf-8"?>
        <vector xmlns:android="http://schemas.android.com/apk/res/android"
            android:width="24dp"
            android:height="24dp"
            android:viewportWidth="24"
            android:viewportHeight="24"
            android:tint="?android:attr/colorControlNormal">
            <path
                android:fillColor="#FF000000"
                android:pathData="M3,17v2h6v-2L3,17zM3,5v2h10L13,5L3,5zM13,21v-2h8v-2h-8v-2h-2v6h2zM7,9v2L3,11v2h4v2h2L9,9L7,9zM21,13v-2L11,11v2h10zM15,9h2L17,7h4L21,5h-4L17,3h-2v6z" />
        </vector>
        """.trimIndent() + "\n"
    )

    // Right chevron icon + widget layout for category cards
    writeTextRes(
        CHEVRON_ICON_XML,
        """
        <?xml version="1.0" encoding="utf-8"?>
        <vector xmlns:android="http://schemas.android.com/apk/res/android"
            android:width="20dp"
            android:height="20dp"
            android:viewportWidth="24"
            android:viewportHeight="24"
            android:tint="?android:attr/textColorSecondary">
            <path
                android:fillColor="#FF000000"
                android:pathData="M8.59,16.59 L13.17,12 L8.59,7.41 L10,6 L16,12 L10,18 Z" />
        </vector>
        """.trimIndent() + "\n"
    )

    writeTextRes(
        CHEVRON_LAYOUT_XML,
        """
        <?xml version="1.0" encoding="utf-8"?>
        <ImageView xmlns:android="http://schemas.android.com/apk/res/android"
            android:layout_width="20dp"
            android:layout_height="20dp"
            android:layout_gravity="center_vertical"
            android:importantForAccessibility="no"
            android:src="@drawable/encarnian_chevron_right" />
        """.trimIndent() + "\n"
    )

    // Colored circular category badge icons
    // 1. Frosted Glass (Royal Blue + Sparkles)
    writeTextRes(
        "res/drawable/encarnian_cat_icon_glass.xml",
        buildCircleBadgeIcon(
            "#FF1565C0",
            "M19,9 L20.25,6.25 L23,5 L20.25,3.75 L19,1 L17.75,3.75 L15,5 L17.75,6.25 Z M11.5,9.5 L9,4 L6.5,9.5 L1,12 L6.5,14.5 L9,20 L11.5,14.5 L17,12 Z M19,15 L17.75,17.75 L15,19 L17.75,20.25 L19,23 L20.25,20.25 L23,19 L20.25,17.75 Z"
        )
    )

    // 2. Custom Keyboard Colors (Warm Amber + Palette)
    writeTextRes(
        "res/drawable/encarnian_cat_icon_colors.xml",
        buildCircleBadgeIcon(
            "#FFB26A00",
            "M12,3 C7.03,3 3,7.03 3,12 C3,16.97 7.03,21 12,21 C12.83,21 13.5,20.33 13.5,19.5 C13.5,19.11 13.35,18.76 13.11,18.49 C12.88,18.23 12.73,17.88 12.73,17.5 C12.73,16.67 13.4,16 14.23,16 L16,16 C18.76,16 21,13.76 21,11 C21,6.58 16.97,3 12,3 Z M6.5,12 C5.67,12 5,11.33 5,10.5 C5,9.67 5.67,9 6.5,9 C7.33,9 8,9.67 8,10.5 C8,11.33 7.33,12 6.5,12 Z M9.5,8 C8.67,8 8,7.33 8,6.5 C8,5.67 8.67,5 9.5,5 C10.33,5 11,5.67 11,6.5 C11,7.33 10.33,8 9.5,8 Z M14.5,8 C13.67,8 13,7.33 13,6.5 C13,5.67 13.67,5 14.5,5 C15.33,5 16,5.67 16,6.5 C16,7.33 15.33,8 14.5,8 Z M17.5,12 C16.67,12 16,11.33 16,10.5 C16,9.67 16.67,9 17.5,9 C18.33,9 19,9.67 19,10.5 C19,11.33 18.33,12 17.5,12 Z"
        )
    )

    // 3. Rounded Panel & Toolbar (Emerald Green + Rounded Corners)
    writeTextRes(
        "res/drawable/encarnian_cat_icon_rounded.xml",
        buildCircleBadgeIcon(
            "#FF1B7F3A",
            "M19,19 L21,19 L21,21 L19,21 Z M19,17 L21,17 L21,15 L19,15 Z M3,13 L5,13 L5,11 L3,11 Z M3,17 L5,17 L5,15 L3,15 Z M3,9 L5,9 L5,7 L3,7 Z M3,5 L5,5 L5,3 L3,3 Z M7,5 L9,5 L9,3 L7,3 Z M15,21 L17,21 L17,19 L15,19 Z M11,21 L13,21 L13,19 L11,19 Z M15,21 L17,21 L17,19 L15,19 Z M7,21 L9,21 L9,19 L7,19 Z M3,21 L5,21 L5,19 L3,19 Z M21,8 C21,5.24 18.76,3 16,3 L11,3 L11,5 L16,5 C17.66,5 19,6.34 19,8 L19,13 L21,13 Z"
        )
    )

    // 4. Haptics (Deep Purple + Vibration)
    writeTextRes(
        "res/drawable/encarnian_cat_icon_haptics.xml",
        buildCircleBadgeIcon(
            "#FF5E35B1",
            "M0,15 L2,15 L2,9 L0,9 Z M3,17 L5,17 L5,7 L3,7 Z M22,9 L22,15 L24,15 L24,9 Z M19,17 L21,17 L21,7 L19,7 Z M16.5,3 L7.5,3 C6.67,3 6,3.67 6,4.5 L6,19.5 C6,20.33 6.67,21 7.5,21 L16.5,21 C17.33,21 18,20.33 18,19.5 L18,4.5 C18,3.67 17.33,3 16.5,3 Z M16,19 L8,19 L8,5 L16,5 Z"
        )
    )

    // 5. Glide Trail (Teal Cyan + Gesture Ribbon)
    writeTextRes(
        "res/drawable/encarnian_cat_icon_glide.xml",
        buildCircleBadgeIcon(
            "#FF00838F",
            "M4.59,6.89 C5.29,6.19 6.08,5.6 6.49,5.79 C6.98,6.01 6.49,6.85 6.19,7.36 C5.94,7.78 3.33,11.31 3.33,13.73 C3.33,15.02 3.81,16.08 4.68,16.72 C5.43,17.28 6.4,17.44 7.26,17.18 C8.3,16.87 9.13,15.83 10.19,14.5 C11.34,13.06 12.91,11.17 14.13,11.17 C15.72,11.17 15.74,12.12 15.85,12.88 C12.07,13.52 10.47,16.56 10.47,18.28 C10.47,20 11.93,21.43 13.73,21.43 C15.39,21.43 18.14,20.11 18.51,15.32 L21,15.32 L21,12.82 L18.5,12.82 C18.35,11.17 17.41,8.62 14.43,8.62 C12.18,8.62 10.25,10.53 9.52,11.45 C8.94,12.18 7.46,13.94 7.21,14.23 C6.96,14.52 6.53,14.96 6.1,14.96 C5.65,14.96 5.38,14.12 5.74,13.26 C6.1,12.4 7.34,10.32 7.8,9.66 C8.58,8.52 9.1,7.74 9.1,6.39 C9.1,4.22 7.51,3.5 6.42,3.5 C5.1,3.5 3.95,4.5 3.67,4.78 L2.25,6.2 L4.59,6.89 Z M13.75,18.96 C13.44,18.96 13.01,18.7 13.01,18.24 C13.01,17.64 13.74,16.04 15.88,15.49 C15.58,18.19 14.45,18.96 13.75,18.96 Z"
        )
    )

    // 6. Enter Key & Automation (Deep Coral + Keyboard Return)
    writeTextRes(
        "res/drawable/encarnian_cat_icon_enter.xml",
        buildCircleBadgeIcon(
            "#FFC62828",
            "M19,7 L19,11 L5.83,11 L9.41,7.41 L8,6 L2,12 L8,18 L9.41,16.59 L5.83,13 L21,13 L21,7 Z"
        )
    )

    // 7. Tools / Try Keyboard (Slate + Keyboard)
    writeTextRes(
        "res/drawable/encarnian_cat_icon_keyboard.xml",
        buildCircleBadgeIcon(
            "#FF455A64",
            "M20,5 L4,5 C2.9,5 2.01,5.9 2.01,7 L2,17 C2,18.1 2.9,19 4,19 L20,19 C21.1,19 22,18.1 22,17 L22,7 C22,5.9 21.1,5 20,5 Z M11,8 L13,8 L13,10 L11,10 Z M11,11 L13,11 L13,13 L11,13 Z M8,8 L10,8 L10,10 L8,10 Z M8,11 L10,11 L10,13 L8,13 Z M7,13 L5,13 L5,11 L7,11 Z M7,10 L5,10 L5,8 L7,8 Z M16,17 L8,17 L8,15 L16,15 Z M16,13 L14,13 L14,11 L16,11 Z M16,10 L14,10 L14,8 L16,8 Z M19,13 L17,13 L17,11 L19,11 Z M19,10 L17,10 L17,8 L19,8 Z"
        )
    )
}

private fun ResourcePatchContext.writeHubSettingsXml(enabled: Set<EncarnianSettingsSection>) {
    val sb = StringBuilder()
    sb.appendLine("""<?xml version="1.0" encoding="utf-8"?>""")
    sb.appendLine("""<PreferenceScreen xmlns:android="http://schemas.android.com/apk/res/android" android:title="Encarnian Patches" android:key="encarnian_patches_screen">""")
    sb.appendLine("""    <androidx.preference.PreferenceCategory android:title="Features">""")

    if (EncarnianSettingsSection.FROSTED_GLASS in enabled) {
        sb.appendLine(
            """        <Preference android:persistent="false" android:icon="@drawable/encarnian_cat_icon_glass" android:title="Frosted Glass" android:summary="Live behind-keyboard blur, background &amp; keycap transparency, and seamless navigation bar." android:key="encarnian_cat_glass_card" android:fragment="dev.custom.gboardpatches.ui.EncarnianGlassFragment" android:widgetLayout="@layout/encarnian_pref_chevron" />"""
        )
    }

    if (EncarnianSettingsSection.CUSTOM_COLORS in enabled) {
        sb.appendLine(
            """        <Preference android:persistent="false" android:icon="@drawable/encarnian_cat_icon_colors" android:title="Custom Keyboard Colors" android:summary="HSV Color Wheel and Hex overrides for background, toolbar, keys, spacebar, and labels." android:key="encarnian_cat_colors_card" android:fragment="dev.custom.gboardpatches.ui.EncarnianColorsFragment" android:widgetLayout="@layout/encarnian_pref_chevron" />"""
        )
    }

    if (EncarnianSettingsSection.ROUNDED_PANEL in enabled) {
        sb.appendLine(
            """        <Preference android:persistent="false" android:icon="@drawable/encarnian_cat_icon_rounded" android:title="Rounded Panel &amp; Toolbar" android:summary="Top and bottom corner radii (0–80 dp) with seamless top toolbar clearance." android:key="encarnian_cat_rounded_card" android:fragment="dev.custom.gboardpatches.ui.EncarnianRoundedPanelFragment" android:widgetLayout="@layout/encarnian_pref_chevron" />"""
        )
    }

    val hasModernHaptics = EncarnianSettingsSection.MODERN_HAPTICS in enabled
    val hasBackspaceHaptics = EncarnianSettingsSection.BACKSPACE_HAPTICS in enabled
    if (hasModernHaptics || hasBackspaceHaptics) {
        val summary = when {
            hasModernHaptics && hasBackspaceHaptics ->
                "Modern VibrationEffect keypress primitives and continuous backspace repeat haptics."
            hasModernHaptics ->
                "Modern Android VibrationEffect primitives (PRIMITIVE_CLICK) for keypress haptics."
            else ->
                "Continuous backspace repeat haptic feedback, pulse style, strength, and interval."
        }
        sb.appendLine(
            """        <Preference android:persistent="false" android:icon="@drawable/encarnian_cat_icon_haptics" android:title="Haptics" android:summary="$summary" android:key="encarnian_cat_haptics_card" android:fragment="dev.custom.gboardpatches.ui.EncarnianHapticsFragment" android:widgetLayout="@layout/encarnian_pref_chevron" />"""
        )
    }

    if (EncarnianSettingsSection.GLIDE_TRAIL in enabled) {
        sb.appendLine(
            """        <Preference android:persistent="false" android:icon="@drawable/encarnian_cat_icon_glide" android:title="Glide Trail" android:summary="Trail color wheel, rainbow RGB cycle, opacity, fade duration, thickness, and length." android:key="encarnian_cat_glide_card" android:fragment="dev.custom.gboardpatches.ui.EncarnianGlideTrailFragment" android:widgetLayout="@layout/encarnian_pref_chevron" />"""
        )
    }

    val hasOneHanded = EncarnianSettingsSection.DISABLE_ONE_HANDED_ENTER in enabled
    val hasTasker = EncarnianSettingsSection.ENTER_TASKER_EVENT in enabled
    if (hasOneHanded || hasTasker) {
        val summary = when {
            hasOneHanded && hasTasker ->
                "Disable long-press Enter one-handed mode and broadcast Enter key events to Tasker."
            hasOneHanded ->
                "Prevent long-pressing the Enter key from switching into one-handed mode."
            else ->
                "Broadcast Android Intent events to Tasker when Enter or IME action keys are pressed."
        }
        sb.appendLine(
            """        <Preference android:persistent="false" android:icon="@drawable/encarnian_cat_icon_enter" android:title="Enter Key &amp; Automation" android:summary="$summary" android:key="encarnian_cat_enter_card" android:fragment="dev.custom.gboardpatches.ui.EncarnianEnterKeyFragment" android:widgetLayout="@layout/encarnian_pref_chevron" />"""
        )
    }

    sb.appendLine("""    </androidx.preference.PreferenceCategory>""")

    sb.appendLine("""    <androidx.preference.PreferenceCategory android:title="Tools">""")
    sb.appendLine(
        """        <Preference android:persistent="false" android:icon="@drawable/encarnian_cat_icon_keyboard" android:title="Try keyboard" android:summary="Open a quick input box to test glass, colors, rounding, haptics, glide trail, and Enter key." android:key="$PREF_KEY_TRY_KEYBOARD" />"""
    )
    sb.appendLine("""    </androidx.preference.PreferenceCategory>""")
    sb.appendLine("""</PreferenceScreen>""")

    writeTextRes(HUB_SETTINGS_XML, sb.toString())
}

private fun appendTryKeyboardCategory(sb: StringBuilder) {
    sb.appendLine("""    <androidx.preference.PreferenceCategory android:title="Test">""")
    sb.appendLine(
        """        <Preference android:persistent="false" android:title="Try keyboard" android:summary="Open a quick input box right here to preview your changes live" android:key="$PREF_KEY_TRY_KEYBOARD" />"""
    )
    sb.appendLine("""    </androidx.preference.PreferenceCategory>""")
}

private fun ResourcePatchContext.writeCategorySubPages(enabled: Set<EncarnianSettingsSection>) {
    // 1. Frosted Glass sub-page
    if (EncarnianSettingsSection.FROSTED_GLASS in enabled) {
        val sb = StringBuilder()
        sb.appendLine("""<?xml version="1.0" encoding="utf-8"?>""")
        sb.appendLine("""<PreferenceScreen xmlns:android="http://schemas.android.com/apk/res/android" android:title="Frosted Glass" android:key="encarnian_cat_glass_screen">""")
        sb.appendLine("""    <androidx.preference.PreferenceCategory android:title="Blur">""")
        sb.appendLine(
            """        <SwitchPreferenceCompat android:persistent="true" android:title="Enable Frosted Glass" android:summary="Real-time behind-keyboard blur on Android 12+ (ported from jasonwu1994/Gboard-patches with seamless toolbar height &amp; custom color support)" android:key="$PREF_KEY_GLASS_ENABLED" android:defaultValue="true" />"""
        )
        sb.appendLine(
            """        <Preference android:persistent="false" android:title="Blur strength" android:summary="Blur strength: 20 (~32 px radius — Tap to adjust)" android:key="$PREF_KEY_GLASS_BLUR_STRENGTH" android:dependency="$PREF_KEY_GLASS_ENABLED" />"""
        )
        sb.appendLine("""    </androidx.preference.PreferenceCategory>""")
        sb.appendLine("""    <androidx.preference.PreferenceCategory android:title="Transparency">""")
        sb.appendLine(
            """        <SwitchPreferenceCompat android:persistent="true" android:title="Custom background transparency" android:summary="Override keyboard panel &amp; toolbar transparency (turn off to follow a transparent theme ZIP)" android:key="$PREF_KEY_GLASS_CUSTOM_BG_TRANSPARENCY" android:defaultValue="true" android:dependency="$PREF_KEY_GLASS_ENABLED" />"""
        )
        sb.appendLine(
            """        <Preference android:persistent="false" android:title="Background transparency" android:summary="Background transparency: 55% (Tap to adjust)" android:key="$PREF_KEY_GLASS_BG_TRANSPARENCY" android:dependency="$PREF_KEY_GLASS_CUSTOM_BG_TRANSPARENCY" />"""
        )
        sb.appendLine(
            """        <SwitchPreferenceCompat android:persistent="true" android:title="Custom keycap transparency" android:summary="Override individual keycap transparency independently while keeping labels &amp; icons crisp" android:key="$PREF_KEY_GLASS_CUSTOM_KEY_TRANSPARENCY" android:defaultValue="false" android:dependency="$PREF_KEY_GLASS_ENABLED" />"""
        )
        sb.appendLine(
            """        <Preference android:persistent="false" android:title="Keycap transparency" android:summary="Keycap transparency: 40% (Tap to adjust)" android:key="$PREF_KEY_GLASS_KEY_TRANSPARENCY" android:dependency="$PREF_KEY_GLASS_CUSTOM_KEY_TRANSPARENCY" />"""
        )
        sb.appendLine("""    </androidx.preference.PreferenceCategory>""")
        sb.appendLine("""    <androidx.preference.PreferenceCategory android:title="Navigation Bar">""")
        sb.appendLine(
            """        <SwitchPreferenceCompat android:persistent="true" android:title="Seamless navigation bar" android:summary="Extend frosted glass seamlessly behind the bottom navigation bar" android:key="$PREF_KEY_GLASS_SEAMLESS_NAV_BAR" android:defaultValue="true" android:dependency="$PREF_KEY_GLASS_ENABLED" />"""
        )
        sb.appendLine("""    </androidx.preference.PreferenceCategory>""")
        appendTryKeyboardCategory(sb)
        sb.appendLine("""</PreferenceScreen>""")
        writeTextRes("res/xml/encarnian_cat_glass.xml", sb.toString())
    }

    // 2. Custom Keyboard Colors sub-page
    if (EncarnianSettingsSection.CUSTOM_COLORS in enabled) {
        val sb = StringBuilder()
        sb.appendLine("""<?xml version="1.0" encoding="utf-8"?>""")
        sb.appendLine("""<PreferenceScreen xmlns:android="http://schemas.android.com/apk/res/android" android:title="Custom Keyboard Colors" android:key="encarnian_cat_colors_screen">""")
        sb.appendLine("""    <androidx.preference.PreferenceCategory android:title="Master">""")
        sb.appendLine(
            """        <SwitchPreferenceCompat android:persistent="true" android:title="Enable custom keyboard colors" android:summary="Override background, key, and label colors (auto-enables when you pick a color; stacks cleanly with Frosted Glass)" android:key="$PREF_KEY_COLORS_ENABLED" android:defaultValue="false" />"""
        )
        sb.appendLine("""    </androidx.preference.PreferenceCategory>""")
        sb.appendLine("""    <androidx.preference.PreferenceCategory android:title="Surfaces">""")
        sb.appendLine(
            """        <Preference android:persistent="false" android:title="Keyboard background color" android:summary="Using Gboard theme color (Tap to pick)" android:key="$PREF_KEY_COLOR_BG" />"""
        )
        sb.appendLine(
            """        <Preference android:persistent="false" android:title="Toolbar / header color" android:summary="Auto — Matches keyboard background color" android:key="$PREF_KEY_COLOR_HEADER" />"""
        )
        sb.appendLine("""    </androidx.preference.PreferenceCategory>""")
        sb.appendLine("""    <androidx.preference.PreferenceCategory android:title="Keys &amp; Labels">""")
        sb.appendLine(
            """        <Preference android:persistent="false" android:title="Letter key color" android:summary="Using Gboard theme color (Tap to pick)" android:key="$PREF_KEY_COLOR_KEY" />"""
        )
        sb.appendLine(
            """        <Preference android:persistent="false" android:title="Modifier &amp; function key color" android:summary="Theme default (or matches Letter key color)" android:key="$PREF_KEY_COLOR_MODIFIER" />"""
        )
        sb.appendLine(
            """        <Preference android:persistent="false" android:title="Spacebar color" android:summary="Theme default (or matches Letter key color)" android:key="$PREF_KEY_COLOR_SPACEBAR" />"""
        )
        sb.appendLine(
            """        <Preference android:persistent="false" android:title="Enter / action key color" android:summary="Using Gboard theme color (Tap to pick)" android:key="$PREF_KEY_COLOR_ACTION" />"""
        )
        sb.appendLine(
            """        <Preference android:persistent="false" android:title="Key text &amp; icon color" android:summary="Using Gboard theme color (Tap to pick)" android:key="$PREF_KEY_COLOR_TEXT" />"""
        )
        sb.appendLine(
            """        <Preference android:persistent="false" android:title="Enter / action icon color" android:summary="Theme default (or matches Key text color)" android:key="$PREF_KEY_COLOR_ACTION_TEXT" />"""
        )
        sb.appendLine("""    </androidx.preference.PreferenceCategory>""")
        appendTryKeyboardCategory(sb)
        sb.appendLine("""</PreferenceScreen>""")
        writeTextRes("res/xml/encarnian_cat_colors.xml", sb.toString())
    }

    // 3. Rounded Panel & Toolbar sub-page
    if (EncarnianSettingsSection.ROUNDED_PANEL in enabled) {
        val sb = StringBuilder()
        sb.appendLine("""<?xml version="1.0" encoding="utf-8"?>""")
        sb.appendLine("""<PreferenceScreen xmlns:android="http://schemas.android.com/apk/res/android" android:title="Rounded Panel &amp; Toolbar" android:key="encarnian_cat_rounded_screen">""")
        sb.appendLine("""    <androidx.preference.PreferenceCategory android:title="Corner Rounding">""")
        sb.appendLine(
            """        <SwitchPreferenceCompat android:persistent="true" android:title="Enable rounded corners" android:summary="Round the keyboard panel corners with hardware child clipping (applies live on next keyboard open)" android:key="$PREF_KEY_ROUNDED_PANEL_ENABLED" android:defaultValue="true" />"""
        )
        sb.appendLine(
            """        <Preference android:persistent="false" android:title="Top corner radius" android:summary="24 dp (Auto toolbar clearance: +11 dp)" android:key="$PREF_KEY_ROUNDED_TOP_DP" android:dependency="$PREF_KEY_ROUNDED_PANEL_ENABLED" />"""
        )
        sb.appendLine(
            """        <Preference android:persistent="false" android:title="Bottom corner radius" android:summary="0 dp — Sharp bottom corners (Tap to adjust)" android:key="$PREF_KEY_ROUNDED_BOTTOM_DP" android:dependency="$PREF_KEY_ROUNDED_PANEL_ENABLED" />"""
        )
        sb.appendLine("""    </androidx.preference.PreferenceCategory>""")
        sb.appendLine("""    <androidx.preference.PreferenceCategory android:title="Top Toolbar Clearance">""")
        sb.appendLine(
            """        <SwitchPreferenceCompat android:persistent="true" android:title="Auto top toolbar clearance" android:summary="Automatically raises the top toolbar seamlessly inside the header so icons aren&apos;t clipped" android:key="$PREF_KEY_ROUNDED_AUTO_CLEARANCE" android:defaultValue="true" android:dependency="$PREF_KEY_ROUNDED_PANEL_ENABLED" />"""
        )
        sb.appendLine(
            """        <Preference android:persistent="false" android:title="Extra top toolbar height" android:summary="+0 dp extra (Auto clearance only — Tap to adjust)" android:key="$PREF_KEY_ROUNDED_EXTRA_TOP_DP" />"""
        )
        sb.appendLine("""    </androidx.preference.PreferenceCategory>""")
        appendTryKeyboardCategory(sb)
        sb.appendLine("""</PreferenceScreen>""")
        writeTextRes("res/xml/encarnian_cat_rounded.xml", sb.toString())
    }

    // 4. Haptics sub-page
    val hasModernHaptics = EncarnianSettingsSection.MODERN_HAPTICS in enabled
    val hasBackspaceHaptics = EncarnianSettingsSection.BACKSPACE_HAPTICS in enabled
    if (hasModernHaptics || hasBackspaceHaptics) {
        val sb = StringBuilder()
        sb.appendLine("""<?xml version="1.0" encoding="utf-8"?>""")
        sb.appendLine("""<PreferenceScreen xmlns:android="http://schemas.android.com/apk/res/android" android:title="Haptics" android:key="encarnian_cat_haptics_screen">""")
        if (hasModernHaptics) {
            sb.appendLine("""    <androidx.preference.PreferenceCategory android:title="Keypress Engine">""")
            sb.appendLine(
                """        <SwitchPreferenceCompat android:persistent="true" android:title="Modern keypress haptics" android:summary="Use crisp Android VibrationEffect primitives (PRIMITIVE_CLICK) on supported devices" android:key="$PREF_KEY_MODERN_KEYPRESS_HAPTICS" android:defaultValue="true" />"""
            )
            sb.appendLine("""    </androidx.preference.PreferenceCategory>""")
        }
        if (hasBackspaceHaptics) {
            sb.appendLine("""    <androidx.preference.PreferenceCategory android:title="Backspace Repeat Haptics">""")
            sb.appendLine(
                """        <SwitchPreferenceCompat android:persistent="true" android:title="Backspace repeat haptic feedback" android:summary="Vibrate continuously when holding down backspace to delete text" android:key="pref_key_backspace_repeat_haptic" android:defaultValue="true" />"""
            )
            sb.appendLine(
                """        <Preference android:persistent="false" android:title="Backspace repeat haptic style" android:summary="Match Gboard keypress (Default)" android:key="pref_key_backspace_repeat_haptic_style" android:dependency="pref_key_backspace_repeat_haptic" />"""
            )
            sb.appendLine(
                """        <Preference android:persistent="false" android:title="Backspace repeat haptic interval" android:summary="Every delete tick (0 ms throttle)" android:key="pref_key_backspace_repeat_haptic_interval" android:dependency="pref_key_backspace_repeat_haptic" />"""
            )
            sb.appendLine("""    </androidx.preference.PreferenceCategory>""")
        }
        appendTryKeyboardCategory(sb)
        sb.appendLine("""</PreferenceScreen>""")
        writeTextRes("res/xml/encarnian_cat_haptics.xml", sb.toString())
    }

    // 5. Glide Trail sub-page
    if (EncarnianSettingsSection.GLIDE_TRAIL in enabled) {
        val sb = StringBuilder()
        sb.appendLine("""<?xml version="1.0" encoding="utf-8"?>""")
        sb.appendLine("""<PreferenceScreen xmlns:android="http://schemas.android.com/apk/res/android" android:title="Glide Trail" android:key="encarnian_cat_glide_screen">""")
        sb.appendLine("""    <androidx.preference.PreferenceCategory android:title="Color &amp; Effects">""")
        sb.appendLine(
            """        <SwitchPreferenceCompat android:persistent="true" android:title="Customize glide trail" android:summary="Adjust glide typing trail color, opacity, speed, thickness, and length" android:key="pref_key_glide_trail_custom_enabled" android:defaultValue="true" />"""
        )
        sb.appendLine(
            """        <SwitchPreferenceCompat android:persistent="true" android:title="Rainbow RGB effect" android:summary="Continuously cycle vibrant rainbow colors across the spectrum while gliding" android:key="pref_key_glide_trail_rainbow" android:defaultValue="false" android:dependency="pref_key_glide_trail_custom_enabled" />"""
        )
        sb.appendLine(
            """        <Preference android:persistent="false" android:title="Rainbow cycle speed" android:summary="Cycle speed: 2200 ms per loop (Tap to adjust)" android:key="pref_key_glide_trail_rainbow_speed" android:dependency="pref_key_glide_trail_rainbow" />"""
        )
        sb.appendLine(
            """        <Preference android:persistent="false" android:title="Trail color wheel" android:summary="Tap to choose custom color with color wheel or hex code" android:key="pref_key_glide_trail_color_wheel" android:dependency="pref_key_glide_trail_custom_enabled" />"""
        )
        sb.appendLine(
            """        <Preference android:persistent="false" android:title="Trail opacity" android:summary="Opacity: 98% (Tap to adjust)" android:key="pref_key_glide_trail_opacity" android:dependency="pref_key_glide_trail_custom_enabled" />"""
        )
        sb.appendLine("""    </androidx.preference.PreferenceCategory>""")
        sb.appendLine("""    <androidx.preference.PreferenceCategory android:title="Shape &amp; Timing">""")
        sb.appendLine(
            """        <Preference android:persistent="false" android:title="Trail fade duration" android:summary="Current: 1000 ms (Tap to adjust)" android:key="pref_key_glide_trail_speed_ms" android:dependency="pref_key_glide_trail_custom_enabled" />"""
        )
        sb.appendLine(
            """        <Preference android:persistent="false" android:title="Trail width &amp; thickness" android:summary="Current: 13 dp (Tap to adjust)" android:key="pref_key_glide_trail_width_dp" android:dependency="pref_key_glide_trail_custom_enabled" />"""
        )
        sb.appendLine(
            """        <Preference android:persistent="false" android:title="Trail length &amp; tail retention" android:summary="Current: 20 points (Tap to adjust)" android:key="pref_key_glide_trail_length_pts" android:dependency="pref_key_glide_trail_custom_enabled" />"""
        )
        sb.appendLine("""    </androidx.preference.PreferenceCategory>""")
        appendTryKeyboardCategory(sb)
        sb.appendLine("""</PreferenceScreen>""")
        writeTextRes("res/xml/encarnian_cat_glide.xml", sb.toString())
    }

    // 6. Enter Key & Automation sub-page
    val hasOneHanded = EncarnianSettingsSection.DISABLE_ONE_HANDED_ENTER in enabled
    val hasTasker = EncarnianSettingsSection.ENTER_TASKER_EVENT in enabled
    if (hasOneHanded || hasTasker) {
        val sb = StringBuilder()
        sb.appendLine("""<?xml version="1.0" encoding="utf-8"?>""")
        sb.appendLine("""<PreferenceScreen xmlns:android="http://schemas.android.com/apk/res/android" android:title="Enter Key &amp; Automation" android:key="encarnian_cat_enter_screen">""")
        sb.appendLine("""    <androidx.preference.PreferenceCategory android:title="Enter Key">""")
        if (hasOneHanded) {
            sb.appendLine(
                """        <SwitchPreferenceCompat android:persistent="true" android:title="Disable one-handed mode on long-press Enter" android:summary="Prevents holding the Enter key from switching to one-handed mode (toolbar shortcut still works)" android:key="$PREF_KEY_DISABLE_ONE_HANDED_ENTER" android:defaultValue="true" />"""
            )
        }
        if (hasTasker) {
            sb.appendLine(
                """        <SwitchPreferenceCompat android:persistent="true" android:title="Send Enter key to Tasker" android:summary="Broadcasts an Intent event to Tasker when Enter or IME action key is pressed" android:key="pref_key_send_enter_tasker_event" android:defaultValue="true" />"""
            )
        }
        sb.appendLine("""    </androidx.preference.PreferenceCategory>""")
        appendTryKeyboardCategory(sb)
        sb.appendLine("""</PreferenceScreen>""")
        writeTextRes("res/xml/encarnian_cat_enter.xml", sb.toString())
    }
}

private fun ResourcePatchContext.patchMainSettingsMenu(xmlPath: String, required: Boolean) {
    val document = try {
        document(xmlPath)
    } catch (e: Throwable) {
        if (required) throw e
        return
    }
    try {
        insertHubEntry(document)
    } finally {
        document.close()
    }
}

private fun insertHubEntry(document: Document) {
    val root = document.documentElement ?: return
    if (findPreferenceByKey(root, HUB_ENTRY_KEY) != null) return

    val headerPref = document.createElement(HEADER_PREF_TAG).apply {
        setAttributeNS(ANDROID_NS, "android:icon", "@drawable/encarnian_patches_icon")
        setAttributeNS(ANDROID_NS, "android:persistent", "false")
        setAttributeNS(ANDROID_NS, "android:title", "Encarnian Patches")
        setAttributeNS(ANDROID_NS, "android:key", HUB_ENTRY_KEY)
        setAttributeNS(ANDROID_NS, "android:fragment", HUB_FRAGMENT_CLASS)
    }

    val directChildren = mutableListOf<Element>()
    val childNodes = root.childNodes
    for (i in 0 until childNodes.length) {
        val child = childNodes.item(i)
        if (child is Element) {
            directChildren.add(child)
        }
    }

    val footerPref = directChildren.lastOrNull { it.tagName.endsWith("FooterPreference") }
    val usesCategories = directChildren.any { it.tagName.endsWith("PreferenceCategory") }

    val nodeToInsert: Element = if (usesCategories) {
        document.createElement("androidx.preference.PreferenceCategory").apply {
            appendChild(headerPref)
        }
    } else {
        headerPref
    }

    if (footerPref != null) {
        root.insertBefore(nodeToInsert, footerPref)
    } else {
        root.appendChild(nodeToInsert)
    }
}
