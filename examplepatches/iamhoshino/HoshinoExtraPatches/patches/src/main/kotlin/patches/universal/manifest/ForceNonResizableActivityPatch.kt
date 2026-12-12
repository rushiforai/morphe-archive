package patches.universal.manifest

import app.morphe.patcher.patch.resourcePatch
import java.util.logging.Logger
import org.w3c.dom.Element

@Suppress("unused")
val forceNonResizableActivityPatch = resourcePatch(
    name = "Force Non-Resizable Activity",
    default = false,
) {
    category("Manifest")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        var count = 0
        document("AndroidManifest.xml").use { manifest ->
            val app = manifest.documentElement.applicationOrNull() ?: return@use
            for (element in listOf(app) + (0 until manifest.getElementsByTagName("activity").length).mapNotNull {
                manifest.getElementsByTagName("activity").item(it) as? Element
            }) {
                element.setAttributeNS(NS_ANDROID, "android:resizeableActivity", "false")
                count++
            }
        }
        if (count > 0) logger.info("Force Non-Resizable Activity: set on $count element(s)")
        else logger.warning("Force Non-Resizable Activity: no application found")
    }
}
