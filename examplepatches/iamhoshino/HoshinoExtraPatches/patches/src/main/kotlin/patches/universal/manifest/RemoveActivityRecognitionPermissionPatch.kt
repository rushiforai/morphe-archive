package patches.universal.manifest

import app.morphe.patcher.patch.resourcePatch
import java.util.logging.Logger
import org.w3c.dom.Element

@Suppress("unused")
val removeActivityRecognitionPermissionPatch = resourcePatch(
    name = "Remove Activity Recognition Permission",
    default = false,
) {
    category("Manifest")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        var removed = 0
        document("AndroidManifest.xml").use { manifest ->
            for (tag in listOf("uses-permission", "uses-permission-sdk-23")) {
                val nodes = manifest.getElementsByTagName(tag)
                for (i in nodes.length - 1 downTo 0) {
                    val el = nodes.item(i) as? Element ?: continue
                    val value = el.getAttributeNS(NS_ANDROID, "name").ifEmpty { el.getAttribute("android:name") }
                    if (value == "com.google.android.gms.permission.ACTIVITY_RECOGNITION") {
                        el.parentNode?.removeChild(el)
                        removed++
                    }
                }
            }
        }
        if (removed > 0) logger.info("Remove Activity Recognition Permission: removed $removed entry(s)")
        else logger.info("Remove Activity Recognition Permission: not declared. No changes applied.")
    }
}
