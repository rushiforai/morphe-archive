package app.zaxor.patches.maps.resources

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.zaxor.patches.maps.shared.Constants.COMPATIBILITY_MAPS
import app.zaxor.patches.maps.ui.markZaxorPatchedUnified
import app.zaxor.patches.maps.ui.sharedExtensionPatch
import org.w3c.dom.Element

/**
 * Raises android:versionCode in AndroidManifest.xml (default 2147483647) to prevent
 * Google Play Store or Aurora Store from auto-updating over a patched Maps installation.
 */
@Suppress("unused")
val changeVersionCodePatch = patch(
    name = "Change version code",
    description = "Raises android:versionCode in AndroidManifest.xml (default 2147483647) to prevent " +
        "Google Play Store or Aurora Store from overwriting your patched Maps build. [Opt-in]",
    default = false,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    dependsOn(sharedExtensionPatch)

    val versionCode by stringOption(
        key = "versionCode",
        default = "2147483647",
        title = "Spoofed versionCode",
        description = "Positive integer versionCode written to AndroidManifest.xml (1..2147483647).",
        required = true,
    ) { it?.trim()?.toIntOrNull()?.let { v -> v > 0 } == true }

    execute {
        val code = versionCode?.trim()?.toIntOrNull()
            ?: throw PatchException("Change version code: invalid versionCode '$versionCode'")
        if (code <= 0) {
            throw PatchException("Change version code: versionCode must be positive (got $code)")
        }
        document("AndroidManifest.xml").use { doc ->
            val manifest = doc.documentElement as? Element
                ?: throw PatchException("Change version code: missing <manifest> root element")
            manifest.setAttribute("android:versionCode", code.toString())
        }
        markZaxorPatchedUnified("versionCodePatched")
    }
}
