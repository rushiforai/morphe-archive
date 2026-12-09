package app.strava.patches.theme

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch
import app.strava.patches.shared.Constants.COMPATIBILITY_STRAVA

// Dark mode's three warm-gray surface families, defined in values-night only, mapped onto a
// black ladder. Text, accents and borders keep their colors; light mode is untouched.
private val SURFACES = mapOf(
    "141413" to "000000", // base surface
    "21211f" to "0d0d0b", // raised
    "43423f" to "1c1c1a", // pressed / high
)

@Suppress("unused")
val amoledDarkThemePatch = resourcePatch(
    name = "AMOLED Dark Theme",
    description = "Pure-black backgrounds in Strava's dark mode. Light mode is unchanged.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_STRAVA)

    execute {
        var count = 0
        resFiles("values-night") { it == "colors.xml" }.forEach { file ->
            val original = file.readText()
            val patched = Regex(""">#(ff)?(141413|21211f|43423f)<""", RegexOption.IGNORE_CASE).replace(original) {
                count++
                ">#${it.groupValues[1]}${SURFACES.getValue(it.groupValues[2].lowercase())}<"
            }
            if (patched != original) file.writeText(patched)
        }
        if (count == 0) throw PatchException("No dark surface colors found in values-night; re-audit colors.xml.")
    }
}
