package tw.maps

import app.morphe.patcher.patch.resourcePatch
import org.ungoogled.patches.maps.ui.sharedExtensionPatch
import org.w3c.dom.Element

/** Lets Maps see Pamogug's settings provider, which package visibility hides otherwise. */
internal val managerSettingsAccessPatch = resourcePatch(
    description = "Reads the settings kept in Pamogug.",
) {
    dependsOn(sharedExtensionPatch)
    execute {
        document("AndroidManifest.xml").use { doc ->
            val queries = doc.getElementsByTagName("queries").item(0) as Element?
                ?: doc.createElement("queries").also { doc.documentElement.appendChild(it) }
            queries.appendChild(doc.createElement("package").apply {
                setAttributeNS("http://schemas.android.com/apk/res/android", "android:name", "tw.pamogug.manager")
            })
        }
    }
}
