package dev.srwi.gintype.patches.gboard.features.customholdpopups

import app.morphe.patcher.patch.resourcePatch
import dev.srwi.gintype.patches.gboard.shared.applyFeatureMarker
import dev.srwi.gintype.patches.shared.Constants.COMPATIBILITY_GBOARD

internal val gboardCustomHoldPopupsFeatureMarkerPatch = resourcePatch(
    description = "Marks Custom Hold Popups patch availability in AndroidManifest metadata and adds the popup edit and action icons.",
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    execute {
        val drawableFile = get("res/drawable/$CUSTOM_HOLD_POPUPS_EDIT_DRAWABLE_NAME.xml")
        drawableFile.parentFile?.mkdirs()
        drawableFile.writeText(CUSTOM_HOLD_POPUPS_EDIT_DRAWABLE_XML)

        for ((name, pathData) in CUSTOM_HOLD_POPUPS_ACTION_ICONS) {
            val actionIconFile = get("res/drawable/$name.xml")
            actionIconFile.parentFile?.mkdirs()
            actionIconFile.writeText(buildVectorDrawableXml(pathData))
        }
    }

    finalize {
        applyFeatureMarker(CUSTOM_HOLD_POPUPS_FEATURE_MARKER_NAME)
    }
}

internal const val CUSTOM_HOLD_POPUPS_FEATURE_MARKER_NAME =
    "dev.srwi.gintype.feature.custom_hold_popups"

private const val CUSTOM_HOLD_POPUPS_EDIT_DRAWABLE_NAME = "gboard_custom_hold_popups_edit"

private const val CUSTOM_HOLD_POPUPS_EDIT_DRAWABLE_XML = """<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="20dp"
    android:height="20dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#FF757575"
        android:pathData="M3,17.25V21h3.75L17.81,9.94l-3.75,-3.75L3,17.25zM20.71,7.04c0.39,-0.39 0.39,-1.02 0,-1.41l-2.34,-2.34c-0.39,-0.39 -1.02,-0.39 -1.41,0l-1.83,1.83 3.75,3.75 1.83,-1.83z" />
</vector>
"""

private fun buildVectorDrawableXml(pathData: String): String = """<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="20dp"
    android:height="20dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#FF757575"
        android:pathData="$pathData" />
</vector>
"""

private val CUSTOM_HOLD_POPUPS_ACTION_ICONS: Map<String, String> = linkedMapOf(
    "gboard_custom_hold_popups_action_copy" to
        "M16,1H4c-1.1,0 -2,0.9 -2,2v14h2V3h12V1zM19,5H8c-1.1,0 -2,0.9 -2,2v14c0,1.1 0.9,2 2,2h11c1.1,0 2,-0.9 2,-2V7c0,-1.1 -0.9,-2 -2,-2zM19,21H8V7h11v14z",
    "gboard_custom_hold_popups_action_paste" to
        "M19,2h-4.18C14.4,0.84 13.3,0 12,0c-1.3,0 -2.4,0.84 -2.82,2H5c-1.1,0 -2,0.9 -2,2v16c0,1.1 0.9,2 2,2h14c1.1,0 2,-0.9 2,-2V4c0,-1.1 -0.9,-2 -2,-2zM12,2c0.55,0 1,0.45 1,1s-0.45,1 -1,1 -1,-0.45 -1,-1 0.45,-1 1,-1zM19,20H5V4h2v3h10V4h2v16z",
    "gboard_custom_hold_popups_action_paste_plain" to
        "M19,2h-4.18C14.4,0.84 13.3,0 12,0S9.6,0.84 9.18,2H5c-1.1,0 -2,0.9 -2,2v16c0,1.1 0.9,2 2,2h14c1.1,0 2,-0.9 2,-2V4c0,-1.1 -0.9,-2 -2,-2zM12,2c0.55,0 1,0.45 1,1s-0.45,1 -1,1 -1,-0.45 -1,-1 0.45,-1 1,-1zM19,20H5V4h2v3h10V4h2v16zM7,11h10v2H7v-2zM7,15h7v2H7v-2z",
    "gboard_custom_hold_popups_action_cut" to
        "M9.64,7.64c0.23,-0.5 0.36,-1.05 0.36,-1.64 0,-2.21 -1.79,-4 -4,-4S2,3.79 2,6s1.79,4 4,4c0.59,0 1.14,-0.13 1.64,-0.36L10,12l-2.36,2.36C7.14,14.13 6.59,14 6,14c-2.21,0 -4,1.79 -4,4s1.79,4 4,4 4,-1.79 4,-4c0,-0.59 -0.13,-1.14 -0.36,-1.64L12,14l7,7h3v-1L9.64,7.64zM6,8c-1.1,0 -2,-0.89 -2,-2s0.9,-2 2,-2 2,0.89 2,2 -0.9,2 -2,2zM6,20c-1.1,0 -2,-0.89 -2,-2s0.9,-2 2,-2 2,0.89 2,2 -0.9,2 -2,2zM12,12.5c-0.28,0 -0.5,-0.22 -0.5,-0.5s0.22,-0.5 0.5,-0.5 0.5,0.22 0.5,0.5 -0.22,0.5 -0.5,0.5zM19,3l-6,6 2,2 7,-7V3h-3z",
    "gboard_custom_hold_popups_action_select_all" to
        "M3,5h2V3c-1.1,0 -2,0.9 -2,2zM3,13h2v-2H3v2zM7,21h2v-2H7v2zM3,9h2V7H3v2zM13,3h-2v2h2V3zM19,3v2h2c0,-1.1 -0.9,-2 -2,-2zM5,21v-2H3c0,1.1 0.9,2 2,2zM3,17h2v-2H3v2zM9,3H7v2h2V3zM11,21h2v-2h-2v2zM19,13h2v-2h-2v2zM19,21c1.1,0 2,-0.9 2,-2h-2v2zM19,9h2V7h-2v2zM19,17h2v-2h-2v2zM15,21h2v-2h-2v2zM15,5h2V3h-2v2zM7,17h10V7H7v10zM9,9h6v6H9V9z",
    "gboard_custom_hold_popups_action_copy_all" to
        "M18,2H9C7.9,2 7,2.9 7,4v12c0,1.1 0.9,2 2,2h9c1.1,0 2,-0.9 2,-2V4C20,2.9 19.1,2 18,2zM18,16H9V4h9V16zM3,15v-2h2v2H3zM3,9.5h2v2H3V9.5zM10,20h2v2h-2V20zM3,18.5v-2h2v2H3zM5,22c-1.1,0 -2,-0.9 -2,-2h2V22zM8.5,22h-2v-2h2V22zM13.5,22v-2h2C15.5,21.1 14.6,22 13.5,22zM5,6v2H3C3,6.9 3.9,6 5,6z",
    "gboard_custom_hold_popups_action_undo" to
        "M12.5,8c-2.65,0 -5.05,0.99 -6.9,2.6L2,7v9h9l-3.62,-3.62c1.39,-1.16 3.16,-1.88 5.12,-1.88 3.54,0 6.55,2.31 7.6,5.5l2.37,-0.78C21.08,11.03 17.15,8 12.5,8z",
    "gboard_custom_hold_popups_action_redo" to
        "M18.4,10.6C16.55,8.99 14.15,8 11.5,8c-4.65,0 -8.58,3.03 -9.96,7.22L3.9,16c1.05,-3.19 4.05,-5.5 7.6,-5.5 1.95,0 3.73,0.72 5.12,1.88L13,16h9V7l-3.6,3.6z",
    "gboard_custom_hold_popups_action_delete_word" to
        "M22,3H7c-0.69,0 -1.23,0.35 -1.59,0.88L0,12l5.41,8.11c0.36,0.53 0.9,0.89 1.59,0.89h15c1.1,0 2,-0.9 2,-2V5c0,-1.1 -0.9,-2 -2,-2zM19,15.59L17.59,17 14,13.41 10.41,17 9,15.59 12.59,12 9,8.41 10.41,7 14,10.59 17.59,7 19,8.41 15.41,12 19,15.59z",
    "gboard_custom_hold_popups_action_clear_all" to
        "M6,19c0,1.1 0.9,2 2,2h8c1.1,0 2,-0.9 2,-2V7H6v12zM19,4h-3.5l-1,-1h-5l-1,1H5v2h14V4z",
    "gboard_custom_hold_popups_action_cursor_start" to
        "M18.41,16.59L13.82,12l4.59,-4.59L17,6l-6,6 6,6 1.41,-1.41zM6,6h2v12H6V6z",
    "gboard_custom_hold_popups_action_cursor_end" to
        "M5.59,7.41L10.18,12l-4.59,4.59L7,18l6,-6 -6,-6 -1.41,1.41zM16,6h2v12h-2V6z",
    "gboard_custom_hold_popups_action_word_left" to
        "M17.59,18L19,16.59 14.42,12 19,7.41 17.59,6l-6,6zM11,18l1.41,-1.41L7.83,12l4.58,-4.59L11,6l-6,6z",
    "gboard_custom_hold_popups_action_word_right" to
        "M6.41,6L5,7.41 9.58,12 5,16.59 6.41,18l6,-6zM13,6l-1.41,1.41L16.17,12l-4.58,4.59L13,18l6,-6z",
    "gboard_custom_hold_popups_action_newline" to
        "M19,7v4H5.83l3.58,-3.59L8,6l-6,6 6,6 1.41,-1.41L5.83,13H21V7h-2z",
    "gboard_custom_hold_popups_action_tab" to
        "M11.59,7.41L15.17,11H1v2h14.17l-3.59,3.59L13,18l6,-6 -6,-6 -1.41,1.41zM20,6v12h2V6h-2z",
)
