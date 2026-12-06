package app.morphe.patches.nicovideo.theme

import app.morphe.patcher.patch.resourcePatch
import app.morphe.patches.nicovideo.shared.Constants.COMPATIBILITY_NICOVIDEO
import org.w3c.dom.Element

/**
 * Use the Android dynamic color (Material You) accent instead of the
 * app's fixed azure accent.
 *
 * The app's accent is the "azure" family in the color resources:
 * accent_azure is #FF0080FF in values and #FF0066CC in values-night, and
 * the main theme (NicoMaterial.Main) sets colorAccent to it. Most other
 * accent surfaces do NOT alias accent_azure — they repeat the same hex
 * values (or its dark/tint shades #FF0066CC, #FF3399FF, #FF66B2FF), so
 * this patch rewrites every opaque member of that family:
 *
 *   values (21 entries): accent_azure, button_primary_container,
 *   button_primary_highlighted_container,
 *   common_video_resume_bar_foreground,
 *   easy_comment_panel_button_highlighted_icon,
 *   editable_component_editing_container, editable_component_editing_text,
 *   follow_button_on_container, general_top_empty_button_container,
 *   icon_azure, my_page_experience_bar_progress_container,
 *   onboarding_footer_button_primary_container,
 *   onboarding_tag_highlighted_container,
 *   onboarding_topic_button_marking_separator, seekbar_played_container,
 *   series_header_link_text, short_player_seekbar_handle_icon,
 *   short_player_seekbar_played_container,
 *   short_player_watch_original_video_button_separator,
 *   teaching_balloon_container, text_link
 *   (plus 15 more entries that alias @color/accent_azure and follow it)
 *
 *   values-night (12 entries): accent_azure, button_primary_container,
 *   button_primary_highlighted_container,
 *   easy_comment_panel_button_highlighted_icon,
 *   editable_component_editing_container, editable_component_editing_text,
 *   follow_button_on_container, general_top_empty_button_container,
 *   icon_azure, my_page_experience_bar_progress_container,
 *   teaching_balloon_container, text_link
 *
 * The replacements are platform references, not hex values, so the
 * colors follow the wallpaper-based system palette at runtime
 * (the app targets Android 12+, where these always exist):
 *   values       -> @android:color/system_accent1_600
 *                   (the tone Android uses for light-theme accents:
 *                   saturated enough for link text on light surfaces
 *                   and for white text on filled buttons)
 *   values-night -> @android:color/system_accent1_300
 *                   (the light tone Android uses for dark-theme
 *                   accents: readable as text on dark surfaces)
 *
 * Deliberately left unchanged:
 * - Translucent members of the family (azure_trans,
 *   layer_ground_selected, button_primary_disabled_container):
 *   a platform reference cannot reproduce their alpha.
 * - command_blue2 (#FF3399FF): a comment-command palette color that
 *   merely shares the tint hex; it is content, not UI accent.
 * - Compose screens that take colors from the app's hard-coded static
 *   Compose color tokens (not from resources) are unaffected; see the
 *   project notes. This patch covers the resource-driven UI: themes,
 *   XML layouts/styles/drawables and link/button colors defined in
 *   resources.
 */
@Suppress("unused")
val dynamicColorAccentPatch = resourcePatch(
    name = "Use dynamic color accent",
    description = "Replaces the app's accent color with the Android dynamic color (Material You).",
    default = false,
) {
    compatibleWith(COMPATIBILITY_NICOVIDEO)

    execute {
        val lightTargets = setOf(
            "accent_azure",
            "button_primary_container",
            "button_primary_highlighted_container",
            "common_video_resume_bar_foreground",
            "easy_comment_panel_button_highlighted_icon",
            "editable_component_editing_container",
            "editable_component_editing_text",
            "follow_button_on_container",
            "general_top_empty_button_container",
            "icon_azure",
            "my_page_experience_bar_progress_container",
            "onboarding_footer_button_primary_container",
            "onboarding_tag_highlighted_container",
            "onboarding_topic_button_marking_separator",
            "seekbar_played_container",
            "series_header_link_text",
            "short_player_seekbar_handle_icon",
            "short_player_seekbar_played_container",
            "short_player_watch_original_video_button_separator",
            "teaching_balloon_container",
            "text_link",
        )
        document("res/values/colors.xml").use { doc ->
            val nodes = doc.getElementsByTagName("color")
            for (i in 0 until nodes.length) {
                val element = nodes.item(i) as Element
                if (element.getAttribute("name") in lightTargets) {
                    element.textContent = "@android:color/system_accent1_600"
                }
            }
        }

        val nightTargets = setOf(
            "accent_azure",
            "button_primary_container",
            "button_primary_highlighted_container",
            "easy_comment_panel_button_highlighted_icon",
            "editable_component_editing_container",
            "editable_component_editing_text",
            "follow_button_on_container",
            "general_top_empty_button_container",
            "icon_azure",
            "my_page_experience_bar_progress_container",
            "teaching_balloon_container",
            "text_link",
        )
        document("res/values-night/colors.xml").use { doc ->
            val nodes = doc.getElementsByTagName("color")
            for (i in 0 until nodes.length) {
                val element = nodes.item(i) as Element
                if (element.getAttribute("name") in nightTargets) {
                    element.textContent = "@android:color/system_accent1_300"
                }
            }
        }
    }
}
