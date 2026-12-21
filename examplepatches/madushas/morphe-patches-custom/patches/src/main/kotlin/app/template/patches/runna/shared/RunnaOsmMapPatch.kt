package app.template.patches.runna.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.morphe.patcher.patch.patch
import app.template.patches.runna.shared.Constants.COMPATIBILITY_RUNNA
import app.template.patches.shared.patchLog

private const val OSM_MAP_CLASS = "Lcom/rnmaps/maps/c0;"
private const val GOOGLE_MAP_WRAPPER = "Lrd/c;"
private const val OSM_MAP_HOOKS = "Lapp/template/extension/runna/RunnaOsmMap;"

/**
 * Runna's react-native-maps MapView (`com.rnmaps.maps.c0`) is a FrameLayout around the
 * Google Maps view; `c(rd.c)` is its on-map-ready callback. Instead of trying to make
 * the re-signed Google key work (GMS rejects the token out-of-process), the extension
 * adds a non-touchable OpenStreetMap WebView overlay above the Google surface and mirrors
 * the existing GoogleMap wrapper's camera into it. Touches still reach the Google view
 * underneath, so Runna's camera/props/events stay stock while the visible base map is
 * keyless OSM.
 *
 * Verified anchor: Runna 9.1.0 `com.rnmaps.maps.c0.c(Lrd/c;)V` (classes4.dex).
 */
@Suppress("unused")
val runnaOsmMapPatch = patch(
    name = "OpenStreetMap base map (no API key)",
    description = "Replaces Runna's blank Google base map with a keyless OpenStreetMap " +
        "overlay with satellite, terrain and dark map styles, a directional user arrow " +
        "with accuracy ring, route mirroring, pan/pinch/double-tap gestures and map " +
        "style/recenter buttons. Useful after re-signing because Runna's Google Maps key " +
        "is tied to its original certificate. No API key is needed. Off by default; " +
        "requires internet access for map tiles.",
    default = false,
) {
    category("Fixes")
    compatibleWith(COMPATIBILITY_RUNNA)
    extendWith("extensions/extension.mpe")

    execute {
        val mapClass = mutableClassDefByOrNull(OSM_MAP_CLASS)
            ?: throw PatchException(
                "OpenStreetMap base map: $OSM_MAP_CLASS not found — Runna's react-native-maps " +
                    "wrapper changed, re-audit.",
            )
        val onMapReady = mapClass.methods.firstOrNull { method ->
            method.name == "c" &&
                method.parameterTypes.size == 1 &&
                method.parameterTypes[0] == GOOGLE_MAP_WRAPPER &&
                method.returnType == "V"
        } ?: throw PatchException(
            "OpenStreetMap base map: expected c0.c(Lrd/c;)V on-map-ready anchor was not " +
                "found — Runna's map wrapper changed, re-audit.",
        )
        onMapReady.addInstructions(
            0,
            "invoke-static {p0, p1}, $OSM_MAP_HOOKS->onMapReady(Ljava/lang/Object;Ljava/lang/Object;)V",
        )
        patchLog("OpenStreetMap base map: hooked c0.c(rd.c) map-ready callback")
    }
}
