package app.pebblepatches.patches.shared.gms

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import java.util.logging.Logger

private const val MAP_STYLE_OPTIONS = "Lcom/google/android/gms/maps/model/MapStyleOptions;"
private const val MAP_STYLE_CACHE = "Lapp/pebblepatches/extension/shared/MapStyleCache;"

/**
 * Google's Compose Maps library (com.google.maps.android.compose) MapProperties data class. Its class
 * name is obfuscated, but its toString() text is kept.
 */
private object MapPropertiesClassFingerprint : Fingerprint(
    filters = listOf(string("MapProperties(isBuildingEnabled=", StringComparisonType.STARTS_WITH)),
)

/**
 * Stops apps that use Compose Maps from restyling the map with the same style over and over.
 *
 * MicroG-RE's Mapbox renderer reloads the whole style on every setMapStyle, and that reload can crash
 * natively (SIGSEGV in libmapbox-gl.so) on a map that has markers
 * (https://github.com/MorpheApp/MicroG-RE/issues/440). MapStyleOptions has no equals(), and apps often
 * build a new instance on every recomposition, so Compose Maps calls setMapStyle again each time. Every
 * MapProperties constructor passes its style through MapStyleCache, which returns the earlier instance
 * for identical style JSON, so the app keeps its style and setMapStyle only runs on a real change.
 *
 * Morphe MicroG 8.0.0 fixed the crash, but each avoided restyle still saves a full style reload.
 *
 * @param extension The extension that contains the `app.pebblepatches.extension.shared` classes.
 */
internal fun mapsComposeStylePatch(extension: String) = patch {
    extendWith(extension)

    execute {
        val propertiesClass = MapPropertiesClassFingerprint.originalClassDefOrNull?.let { mutableClassDefBy(it) }
        if (propertiesClass == null) {
            Logger.getLogger(this::class.java.name).warning("Compose Maps MapProperties not found; map styles unchanged")
            return@execute
        }

        propertiesClass.methods.filter { it.name == "<init>" }.forEach { constructor ->
            val styleIndex = constructor.parameterTypes.indexOfFirst { it.toString() == MAP_STYLE_OPTIONS }
            if (styleIndex < 0) return@forEach
            // p0 is `this`; wide parameters (J, D) take two registers.
            val register = 1 + constructor.parameterTypes.take(styleIndex).sumOf {
                if (it.toString() == "J" || it.toString() == "D") 2 else 1
            }
            constructor.addInstructions(
                0,
                """
                    invoke-static { p$register }, $MAP_STYLE_CACHE->intern(Ljava/lang/Object;)Ljava/lang/Object;
                    move-result-object p$register
                    check-cast p$register, $MAP_STYLE_OPTIONS
                """,
            )
        }
    }
}
