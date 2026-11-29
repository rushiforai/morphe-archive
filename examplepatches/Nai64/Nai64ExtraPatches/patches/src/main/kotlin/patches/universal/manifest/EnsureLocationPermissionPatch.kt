package patches.universal.manifest

import app.morphe.patcher.patch.resourcePatch
import java.util.logging.Logger
import org.w3c.dom.Element

@Suppress("unused")
val ensureLocationPermissionPatch = resourcePatch(
    name = "Ensure Location Permission",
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
                if (el.getAttributeNS(NS_ANDROID, "name") == "android.permission.ACCESS_FINE_LOCATION") return@use
            }
            val el = manifest.createElement("uses-permission")
            el.setAttributeNS(NS_ANDROID, "android:name", "android.permission.ACCESS_FINE_LOCATION")
            root.appendChild(el)
            added = true
        }
        if (added) logger.info("Ensure Location Permission: permission added")
        else logger.info("Ensure Location Permission: already declared. No changes applied.")
    }
}
