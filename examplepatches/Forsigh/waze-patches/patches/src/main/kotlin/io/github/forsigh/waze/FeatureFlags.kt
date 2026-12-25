package io.github.forsigh.waze

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch
import io.github.forsigh.waze.WazeConstants.COMPATIBILITY_WAZE
import org.w3c.dom.Element

/**
 * A manifest flag that says "this build really carries feature X".
 *
 * The panel reads it through PackageManager meta-data, which is decided when the APK is built - unlike
 * a preference, it cannot go stale when a new APK with fewer rows is installed over an older one. A
 * gating patch depends on one of these so its switch only appears where it can act.
 */
internal fun featureFlagPatch(feature: String) = resourcePatch(
    name = null,
    default = true,
) {
    compatibleWith(COMPATIBILITY_WAZE)
    execute {
        document("AndroidManifest.xml").use { document ->
            val application = document.getElementsByTagName("application").item(0) as? Element
                ?: throw PatchException("featureFlagPatch($feature): no <application> in the manifest")
            application.appendChild(document.createElement("meta-data").apply {
                setAttribute("android:name", "io.github.forsigh.feature.$feature")
                setAttribute("android:value", "true")
            })
            patchLog("featureFlagPatch: declared io.github.forsigh.feature.$feature")
        }
    }
}
