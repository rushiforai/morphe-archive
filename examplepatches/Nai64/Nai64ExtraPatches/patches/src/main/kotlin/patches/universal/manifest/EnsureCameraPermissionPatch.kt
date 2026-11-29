package patches.universal.manifest

import app.morphe.patcher.patch.resourcePatch
import java.util.logging.Logger
import org.w3c.dom.Element

@Suppress("unused")
val ensureCameraPermissionPatch = resourcePatch(
    name = "Ensure Camera Permission",
    default = false,
) {
    category("Manifest")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        var added = false
        document("AndroidManifest.xml").use { manifest ->
            val root = manifest.documentElement ?: return@use
            val permissions = manifest.getElementsByTagName("uses-permission")
            for (i in 0 until permissions.length) {
                val el = permissions.item(i) as? Element ?: continue
                if (el.getAttributeNS(NS_ANDROID, "name") == "android.permission.CAMERA") return@use
            }
            val el = manifest.createElement("uses-permission")
            el.setAttributeNS(NS_ANDROID, "android:name", "android.permission.CAMERA")
            root.appendChild(el)
            added = true
        }
        if (added) logger.info("Ensure Camera Permission: permission added")
        else logger.info("Ensure Camera Permission: already declared. No changes applied.")
    }
}
