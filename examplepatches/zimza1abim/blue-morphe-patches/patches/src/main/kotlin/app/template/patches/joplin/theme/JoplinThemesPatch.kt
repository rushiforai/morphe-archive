package app.template.patches.joplin.theme

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch
import app.template.patches.joplin.bundle.enableFeature
import app.template.patches.joplin.bundle.joplinBundleCompatibility
import app.template.patches.joplin.bundle.joplinBundlePatch

private const val NS = "http://schemas.android.com/apk/res/android"

/** Tells the font patch's runtime that the saved pink theme ids are available. */
private const val MARKER = "app.fontism.joplin.themes"

@Suppress("unused")
val joplinThemesPatch = resourcePatch(
    name = "Joplin pink themes",
    description = "Adds Blush Pink, Baby Pink, Baby Pink Night and Baby Pink OLED to Settings > Appearance > Theme.",
    default = true,
) {
    compatibleWith(joplinBundleCompatibility)
    dependsOn(joplinBundlePatch)

    execute {
        enableFeature("themes")
        document("AndroidManifest.xml").use { manifest ->
            val application = manifest.getElementsByTagName("application").item(0)
                ?: throw PatchException("Joplin application element not found")
            application.appendChild(manifest.createElement("meta-data").apply {
                setAttributeNS(NS, "android:name", MARKER)
                setAttributeNS(NS, "android:value", "true")
            })
        }
    }
}
