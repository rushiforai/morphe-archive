package patches.universal.manifest

import app.morphe.patcher.patch.resourcePatch
import java.util.logging.Logger
import org.w3c.dom.Element

@Suppress("unused")
val ensurePostNotificationsPermissionPatch = resourcePatch(
    name = "Ensure Post Notifications Permission",
    default = false,
) {
    category("Manifest")
    execute {
        val logger = Logger.getLogger(this::class.java.name)
        var added = false
        document("AndroidManifest.xml").use { manifest ->
            val root = manifest.documentElement ?: return@use
            val nodes = manifest.getElementsByTagName("uses-permission")
            for (i in 0 until nodes.length) {
                if ((nodes.item(i) as? Element)?.getAttributeNS(NS_ANDROID, "name") == "android.permission.POST_NOTIFICATIONS") return@use
            }
            val el = manifest.createElement("uses-permission")
            el.setAttributeNS(NS_ANDROID, "android:name", "android.permission.POST_NOTIFICATIONS")
            root.appendChild(el)
            added = true
        }
        if (added) logger.info("Ensure Post Notifications Permission: permission added")
        else logger.info("Ensure Post Notifications Permission: already declared. No changes applied.")
    }
}
