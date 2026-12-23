package app.jofslash.patches.steamchat.theme

import app.jofslash.patches.steamchat.shared.Constants.COMPATIBILITY_STEAM_CHAT
import app.jofslash.patches.shared.editBundle
import app.morphe.patcher.patch.resourcePatch

@Suppress("unused")
val blackThemePatch = resourcePatch(
    name = "Black theme",
    description = "Makes the dark gray backgrounds of the app black. Bars, fields and borders stay a very dark " +
            "gray, so they can still be told apart.",
    default = true
) {
    category("Look")
    compatibleWith(COMPATIBILITY_STEAM_CHAT)

    execute {
        editBundle {
            replaceStrings(
                // The new colors are ones the app already has; see replaceStrings.
                mapOf(
                    // The app's palette: dark, light, ultradark and ultralight, and the line under a tab bar.
                    "rgb(31, 33, 39)" to "#000000",
                    "rgb(41, 44, 52)" to "#111318",
                    "rgb(25, 27, 33)" to "#000000",
                    "rgb(61, 64, 72)" to "#23252c",
                    "rgb(46, 50, 57)" to "#212530",
                    // The newer screens' palette: primary, secondary and tertiary.
                    "#2A2C34" to "#111318",
                    "#1F2127" to "#000000",
                    "#23252A" to "#0b0d10",
                    // Screens that name their colors themselves.
                    "#1f2127" to "#000000",
                    "#23252c" to "#0b0d10",
                    "#292c34" to "#111318",
                    "#121317" to "#000000",
                )
            )
        }
    }
}
