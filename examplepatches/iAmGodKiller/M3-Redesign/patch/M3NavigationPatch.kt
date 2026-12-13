package app.morphe.patches.music.layout.miniplayer.m3navigation

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patches.music.misc.playservice.is_9_39_or_greater
import app.morphe.patches.music.misc.playservice.versionCheckPatch
import app.morphe.util.insertLiteralOverride
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction

private const val EXTENSION_CLASS =
    "Lapp/morphe/extension/music/patches/miniplayer/M3NavigationFilter;"

private const val AUTO_HIDE_ENTRIES_ARRAY = "morphe_music_m3_auto_hide_mode_entries"
private const val AUTO_HIDE_VALUES_ARRAY = "morphe_music_m3_auto_hide_mode_entry_values"

@Suppress("unused")
val m3NavigationPatch = patch(
    name = "M3 Redesign addon",
    description = "Redesigns the miniplayer, navigation bar, and Now Playing screen into a customizable Material 3 Expressive layout with wave seekbar, rotating wavy search button, ambient glow, and dynamic album palette.",
    default = false
) {
    dependsOn(versionCheckPatch)
    compatibleWith(COMPATIBILITY_YOUTUBE_MUSIC_ANY)
    extendWith("extensions/m3navigation.mpe")

    execute {
        if (is_9_39_or_greater) {
            M3FloatingMiniplayerFeatureFlagFingerprint.matchAll().forEach {
                it.method.insertLiteralOverride(
                    it.instructionMatches.first().index,
                    "$EXTENSION_CLASS->useFloatingMiniplayer(Z)Z"
                )
            }
        }

        registerMusicStringArrays(
            entriesName = AUTO_HIDE_ENTRIES_ARRAY,
            entries = listOf(
                "Both (Navigation bar and Search)",
                "Search button only",
                "Navigation bar only",
                "Off (Do not auto-hide)"
            ),
            valuesName = AUTO_HIDE_VALUES_ARRAY,
            values = listOf("BOTH", "SEARCH_ONLY", "NAV_ONLY", "OFF")
        )

        registerMusicAddonScreen(
            targetScreenKey = "morphe_appearance_screen",
            screenKey = "morphe_music_m3_navigation_screen",
            title = "M3 Redesign addon",
            summary = "Material 3 Expressive miniplayer, navigation bar, search button, and Now Playing glow"
        ) {
            appendMusicCategory("morphe_music_m3_cat_general", "General") {
                appendMusicSwitch(
                    key = "morphe_music_m3_navigation_enabled",
                    title = "Enable M3 Redesign addon",
                    summary = "Enable the Material 3 Expressive floating miniplayer, navigation bar, and Now Playing redesign"
                )
                appendMusicSwitch(
                    key = "morphe_music_m3_navigation_dynamic_color",
                    title = "Dynamic album color",
                    summary = "Tint the miniplayer, navigation bar, and search button from the active track artwork"
                )
                appendMusicSwitch(
                    key = "morphe_music_m3_navigation_wide_split_layout",
                    title = "Wide split layout",
                    summary = "Place the floating navigation bar and miniplayer side by side on wide screens and tablets"
                )
                appendMusicList(
                    key = "morphe_music_m3_navigation_auto_hide_mode",
                    title = "Auto-hide on scroll",
                    entriesArray = AUTO_HIDE_ENTRIES_ARRAY,
                    entryValuesArray = AUTO_HIDE_VALUES_ARRAY
                )
            }

            appendMusicCategory("morphe_music_m3_cat_miniplayer", "Miniplayer & Now Playing") {
                appendMusicSwitch(
                    key = "morphe_music_m3_navigation_show_album_art",
                    title = "Miniplayer album art",
                    summary = "Show rounded track artwork inside the floating miniplayer capsule"
                )
                appendMusicSeekBar(
                    key = "morphe_music_m3_navigation_mini_art_radius_dp",
                    title = "Album art corner radius",
                    summary = "Corner radius of the miniplayer album artwork"
                )
                appendMusicSwitch(
                    key = "morphe_music_m3_navigation_show_wave_seekbar",
                    title = "Wavy miniplayer seekbar",
                    summary = "Show an animated Material 3 wave progress indicator on the miniplayer"
                )
                appendMusicSwitch(
                    key = "morphe_music_m3_navigation_ambient_mode",
                    title = "Now Playing ambient glow",
                    summary = "Render a soft album-art-driven ambient glow behind the expanded Now Playing screen"
                )
                appendMusicSeekBar(
                    key = "morphe_music_m3_navigation_ambient_intensity_pct",
                    title = "Ambient glow intensity",
                    summary = "Strength of the Now Playing ambient color glow"
                )
            }

            appendMusicCategory("morphe_music_m3_cat_navbar", "Navigation bar") {
                appendMusicSwitch(
                    key = "morphe_music_m3_navigation_replace_lib_action",
                    title = "Replace Library tab with playlist action",
                    summary = "Turn the Library tab into a quick New Playlist action while viewing Library"
                )
                appendMusicSwitch(
                    key = "morphe_music_m3_navigation_hide_playlist_fab",
                    title = "Hide floating playlist button",
                    summary = "Hide the default floating New Playlist button on the Library screen"
                )
                appendMusicSeekBar(
                    key = "morphe_music_m3_navigation_bar_height_dp",
                    title = "Navigation bar height",
                    summary = "Height of the floating navigation bar capsule"
                )
                appendMusicSeekBar(
                    key = "morphe_music_m3_navigation_max_wide_width_dp",
                    title = "Max wide navigation bar width",
                    summary = "Maximum width of the navigation bar on landscape and tablet layouts"
                )
                appendMusicDualSlider(
                    key = "morphe_music_m3_navigation_bar_outer_roundness_pct",
                    title = "Navigation bar corner roundness"
                )
                appendMusicDualSlider(
                    key = "morphe_music_m3_navigation_bar_opacity_pct",
                    title = "Navigation bar opacity & blur"
                )
            }

            appendMusicCategory("morphe_music_m3_cat_search", "Search button") {
                appendMusicSwitch(
                    key = "morphe_music_m3_navigation_rotate_search",
                    title = "Rotate wavy search button",
                    summary = "Continuously rotate the wavy scalloped search button"
                )
                appendMusicSwitch(
                    key = "morphe_music_m3_navigation_invert_search",
                    title = "Invert search button colors",
                    summary = "Use high-contrast inverted palette colors for the wavy search button"
                )
                appendMusicDualSlider(
                    key = "morphe_music_m3_navigation_search_opacity_pct",
                    title = "Search button opacity & blur"
                )
                appendMusicSeekBar(
                    key = "morphe_music_m3_navigation_search_scale_pct",
                    title = "Search button scale",
                    summary = "Size multiplier of the floating search button relative to the bar height"
                )
                appendMusicSeekBar(
                    key = "morphe_music_m3_navigation_search_lobe_permille",
                    title = "Search button wave depth",
                    summary = "Depth of the wavy scalloped lobes around the search button"
                )
                appendMusicSeekBar(
                    key = "morphe_music_m3_navigation_search_rotation_sec",
                    title = "Search button rotation period",
                    summary = "Duration of one full rotation of the wavy search button"
                )
            }

            appendMusicCategory("morphe_music_m3_cat_reset", "Reset") {
                appendMusicResetPreference(
                    key = "morphe_music_m3_navigation_reset",
                    title = "Reset M3 Redesign settings",
                    summary = "Restore all M3 Redesign addon options to their default values"
                )
            }
        }
    }

    finalize {
        hookMusicPreferenceFragmentIfNeeded()

        M3WatchWhileLayoutOnMeasureFingerprint.let {
            it.clearMatch()
            it.method.apply {
                val index = it.instructionMatches.last().index
                val call = getInstruction<FiveRegisterInstruction>(index)
                val contentRegister = call.registerC
                val heightRegister = call.registerE

                addInstructions(
                    index,
                    """
                        invoke-static { v$contentRegister, v$heightRegister }, $EXTENSION_CLASS->getContentHeight(Landroid/view/View;I)I
                        move-result v$heightRegister
                    """
                )
            }
        }

        hookMusicPlayerAttach(EXTENSION_CLASS, "onMiniPlayerCreated")
    }
}
