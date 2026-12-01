package app.morphe.patches.nicovideo.theme

import app.morphe.patcher.patch.resourcePatch
import app.morphe.patches.nicovideo.shared.Constants.COMPATIBILITY_NICOVIDEO
import org.w3c.dom.Element

/**
 * True black dark mode.
 *
 * The app's dark theme uses dark greys for its background layers
 * (layer_ground is #191919 in the night configuration, panels #252525).
 * This patch rewrites the night values of the background/panel colors
 * to pure black (keeping each color's alpha), for AMOLED displays.
 * Elevated elements (buttons, toasts, tags at #3b3b3b) are intentionally
 * left unchanged so they stay distinguishable from the background.
 */
@Suppress("unused")
val trueBlackDarkModePatch = resourcePatch(
    name = "True black dark theme",
    description = "This feature is also known as \"Pure dark\", \"True dark\", \"AMOLED dark\", or \"真っ黒ダーク\".",
    default = false,
) {
    compatibleWith(COMPATIBILITY_NICOVIDEO)

    execute {
        val replacements = mapOf(
            "layer_ground" to "#ff000000",
            "app_header_container" to "#ff000000",
            "bottom_sheet_container" to "#ff000000",
            "general_top_personal_area_message_container" to "#ff000000",
            "easy_comment_panel_button_container" to "#ff000000",
            "nicoru_face" to "#ff000000",
            "timeline_contents_container" to "#ff000000",
            "comment_submission_form_input_panel_container" to "#ff000000",
            "editable_component_default_container" to "#ff000000",
            "general_top_personal_area_frame_container" to "#ff000000",
            "my_page_experience_bar_whole_container" to "#ff000000",
            "skelton_container" to "#ff000000",
            "layer_texture" to "#ff000000",
            "layer_ground_alpha90" to "#e5000000",
            "active_user_list_action_area_container" to "#e5000000",
            "onboarding_footer_android_container" to "#e5000000",
            "layer_ground_transparent" to "#00000000",
            "onboarding_footer_ios_container" to "#19000000",
        )
        document("res/values-night/colors.xml").use { doc ->
            val nodes = doc.getElementsByTagName("color")
            for (i in 0 until nodes.length) {
                val element = nodes.item(i) as Element
                val newValue = replacements[element.getAttribute("name")] ?: continue
                element.textContent = newValue
            }
        }
    }
}
