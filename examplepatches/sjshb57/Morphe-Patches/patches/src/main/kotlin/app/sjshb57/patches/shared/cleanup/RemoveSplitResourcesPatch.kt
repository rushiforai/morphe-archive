package app.sjshb57.patches.shared.cleanup

import app.morphe.patcher.patch.deleteResource
import app.morphe.patcher.patch.packageMetadata
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.sjshb57.patches.shared.compat.AppCompatibilities

@Suppress("unused")
val removeSplitResourcesPatch = patch(
    name = "Remove Split Resources",
    description = "Removes splits0.xml and selected associated metadata from the merged APK.",
    default = true
) {
    compatibleWith(AppCompatibilities.NEAT_READER, AppCompatibilities.PIXEL_STUDIO, AppCompatibilities.GEOMETRY_DASH_SUBZERO, AppCompatibilities.GEOMETRY_DASH_MELTDOWN, AppCompatibilities.GEOMETRY_DASH_WORLD, AppCompatibilities.GEOMETRY_DASH_LITE)
    category("Cleanup")

    execute {
        resourceXml("AndroidManifest.xml").use { manifest ->
            val application = manifest.root.children("application").single()
            val metadata = if (packageMetadata.packageName in setOf("com.robtopx.geometrydashsubzero", "com.robtopx.geometrydashmeltdown", "com.robtopx.geometrydashworld", "com.robtopx.geometryjumplite")) {
                setOf("com.android.vending.splits")
            } else {
                setOf(
                    "com.android.stamp.source",
                    "com.android.stamp.type",
                    "com.android.vending.splits",
                    "com.android.vending.derived.apk.id",
                    "com.android.dynamic.apk.fused.modules"
                )
            }
            application.children("meta-data").filter {
                it.attribute("android:name") in metadata
            }.forEach { it.remove() }
        }
    }

    finalize {
        deleteResource("res/xml/splits0.xml")
    }
}
