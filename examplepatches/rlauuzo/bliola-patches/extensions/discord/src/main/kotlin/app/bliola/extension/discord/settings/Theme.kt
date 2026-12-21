// SPDX-License-Identifier: AGPL-3.0-or-later

package app.bliola.extension.discord.settings

/**
 * The colors of the menu in each of Discord's themes, as ARGB. [muted] is for section titles and icons, and [edge]
 * outlines the search field and a switch that is off. [lightBars] asks for dark system bar icons.
 */
enum class Theme(
    val page: Long,
    val group: Long,
    val text: Long,
    val muted: Long,
    val description: Long,
    val field: Long,
    val edge: Long,
    val divider: Long,
    val press: Long,
    val switchOff: Long,
    val lightBars: Boolean
) {
    DARK(0xFF242429, 0xFF2E2E34, 0xFFFBFBFB, 0xFFABACB2, 0xFF96979E, 0xFF202024, 0x16FFFFFF, 0x0FFFFFFF, 0x14FFFFFF, 0xFF28282D, false),
    ASH(0xFF393A41, 0xFF414247, 0xFFFFFFFF, 0xFFC5C6CA, 0xFFABACB2, 0xFF323339, 0x16FFFFFF, 0x0FFFFFFF, 0x14FFFFFF, 0xFF393A41, false),
    ONYX(0xFF0A0A0C, 0xFF151517, 0xFFDCDCDF, 0xFF999AA1, 0xFF84858D, 0xFF0A0A0C, 0x24FFFFFF, 0x1CFFFFFF, 0x14FFFFFF, 0xFF0A0A0C, false),
    LIGHT(0xFFFFFFFF, 0xFFF7F7F7, 0xFF28282D, 0xFF595A63, 0xFF6C6D76, 0xFFFFFFFF, 0x29060607, 0x1D060607, 0x14060607, 0xFF80848E, true);

    /** The Android theme for a full-screen dialog in these colors. */
    val style get() = if (lightBars) android.R.style.Theme_Material_Light_NoActionBar else android.R.style.Theme_Material_NoActionBar

    companion object {
        /**
         * The theme of the page a pressed view is on, from the [backgrounds] of that view and its ancestors,
         * innermost first. [night] decides when none is opaque.
         */
        fun of(backgrounds: List<Long?>, night: Boolean): Theme {
            // The nearest opaque background can be the profile's banner, in the user's own color.
            val page = backgrounds.lastOrNull { it != null && it ushr 24 and 0xFF == 0xFFL }
                ?: return if (night) DARK else LIGHT
            val red = page ushr 16 and 0xFF
            val green = page ushr 8 and 0xFF
            val blue = page and 0xFF
            val luminance = 0.2126 * red + 0.7152 * green + 0.0722 * blue
            return when {
                luminance < 0x10 -> ONYX
                luminance < 0x2A -> DARK
                luminance < 0x80 -> ASH
                else -> LIGHT
            }
        }
    }
}
