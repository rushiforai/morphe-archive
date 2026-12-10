package app.sjshb57.patches.shared.cleanup

import app.morphe.patcher.patch.deleteResource
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.sjshb57.patches.shared.compat.AppCompatibilities

@Suppress("unused")
val removeSplitResourcesPatch = patch(
    name = "Remove Split Resources",
    description = "Removes splits0.xml and split and distribution stamp metadata.",
    default = true
) {
    compatibleWith(AppCompatibilities.NEAT_READER, AppCompatibilities.PIXEL_STUDIO)
    category("Cleanup")

    execute {
        resourceXml("AndroidManifest.xml").use { manifest ->
            val application = manifest.root.children("application").single()
            val metadata = setOf(
                "com.android.stamp.source",
                "com.android.stamp.type",
                "com.android.vending.splits",
                "com.android.vending.derived.apk.id",
                "com.android.dynamic.apk.fused.modules"
            )
            application.children("meta-data").filter {
                it.attribute("android:name") in metadata
            }.forEach { it.remove() }
        }
    }

    finalize {
        deleteResource("res/xml/splits0.xml")
    }
}
