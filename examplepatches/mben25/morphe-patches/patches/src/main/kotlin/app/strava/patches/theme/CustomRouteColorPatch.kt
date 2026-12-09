package app.strava.patches.theme

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.stringOption
import app.strava.patches.shared.Constants.COMPATIBILITY_STRAVA

// Ported from severit's Strava bundle. The map screens pass these resources to Mapbox:
// primary = route/activity/segment line, secondary/tertiary = lighter companion lines,
// record = the live line while recording.

@Suppress("unused")
val customRouteColorPatch = resourcePatch(
    name = "Custom map route color",
    description = "Changes the color of route and activity lines drawn on maps, independently " +
        "of the accent color.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_STRAVA)

    val routeColor by stringOption(
        key = "routeColor",
        default = "#E53935",
        values = COLOR_PRESETS,
        title = "Route color",
        description = "Hex color (#RRGGBB) of route and activity lines on maps. Lighter secondary lines are generated from it.",
        required = true,
    ) { AccentPalette.parseRgb(it) != null }

    val recordingColor by stringOption(
        key = "recordingColor",
        default = null,
        values = COLOR_PRESETS,
        title = "Recording line color",
        description = "Hex color (#RRGGBB) of the live line while recording. Leave empty to keep Strava's blue.",
    ) { it.isNullOrBlank() || AccentPalette.parseRgb(it) != null }

    // finalize runs after every execute, so Custom accent color cannot recolor these afterwards.
    finalize {
        val route = parseOptionColor(routeColor, "route color")
        // Same steps as Strava's own: secondary is a 40% tint, tertiary 60%.
        val colors = buildMap {
            put("map_polyline_primary", route)
            put("map_polyline_secondary", tint(route, 0.4))
            put("map_polyline_tertiary", tint(route, 0.6))
            recordingColor?.takeIf { it.isNotBlank() }?.let { put("map_polyline_record", parseOptionColor(it, "recording color")) }
        }

        var count = 0
        resFiles("values") { it == "colors.xml" }.forEach { file ->
            var text = file.readText()
            colors.forEach { (name, rgb) ->
                text = Regex("""(<color\s+name="$name"\s*>)[^<]*(</color>)""").replace(text) {
                    count++
                    "${it.groupValues[1]}#ff${"%06x".format(rgb)}${it.groupValues[2]}"
                }
            }
            file.writeText(text)
        }
        if (count == 0) throw PatchException("No map line colors found; this Strava version may use other names.")
    }
}
