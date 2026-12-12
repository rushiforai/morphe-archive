package patches.universal.manifest

import app.morphe.patcher.patch.intOption
import app.morphe.patcher.patch.resourcePatch
import java.util.logging.Logger
import org.w3c.dom.Element

@Suppress("unused")
val setMinSdkVersionPatch = resourcePatch(
    name = "Set Min SDK Version",
    default = false,
) {
    category("Manifest")
    val sdkValue by intOption(
        key = "manifestminSdkVersion",
        title = "Min SDK",
        default = 21,
    )

    execute {
        val logger = Logger.getLogger(this::class.java.name)
        var applied = false
        document("AndroidManifest.xml").use { manifest ->
            val root = manifest.documentElement ?: return@use
            var usesSdk = root.getElementsByTagName("uses-sdk").item(0) as? Element
            if (usesSdk == null) {
                usesSdk = manifest.createElement("uses-sdk")
                root.insertBefore(usesSdk, root.firstChild)
            }
            usesSdk.setAttributeNS(NS_ANDROID, "android:minSdkVersion", sdkValue.toString())
            applied = true
        }
        if (applied) logger.info("Set Min SDK Version: set to ${sdkValue}")
        else logger.warning("Set Min SDK Version: no manifest element found")
    }
}
