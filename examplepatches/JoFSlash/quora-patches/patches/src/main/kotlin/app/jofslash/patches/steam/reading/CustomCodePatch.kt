package app.jofslash.patches.steam.reading

import app.jofslash.patches.steam.shared.Constants.COMPATIBILITY_STEAM
import app.jofslash.patches.steam.shared.onPageFinished
import app.jofslash.patches.steam.shared.replaceStrings
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.stringOption

@Suppress("unused")
val customCodePatch = bytecodePatch(
    name = "Custom CSS and JavaScript",
    description = "Runs your own CSS and JavaScript, set in the patch's options, on the store and " +
            "community pages. JavaScript there can act as you on Steam: never paste any you don't " +
            "understand.",
    default = false
) {
    category("Reading")
    compatibleWith(COMPATIBILITY_STEAM)

    extendWith("extensions/steam.mpe")

    val css by stringOption(
        key = "css",
        default = "",
        title = "CSS",
        description = "CSS for the store and community pages.",
        required = false,
    )

    val javaScript by stringOption(
        key = "javaScript",
        default = "",
        title = "JavaScript",
        description = "JavaScript to run once on each store and community page.",
        required = false,
    )

    execute {
        val replaced = replaceStrings(
            mapOf(
                "JOFSLASH_STEAM_CUSTOM_CSS" to (css ?: ""),
                "JOFSLASH_STEAM_CUSTOM_JS" to (javaScript ?: ""),
            )
        )
        if (replaced != 2) throw PatchException("Replaced $replaced option strings instead of 2")

        onPageFinished("customCode")
    }
}
