package app.hagiahaya.patches.aethric

import app.hagiahaya.patches.shared.Constants
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.patch.resourceXml
import java.util.logging.Logger

private const val ORIGINAL_APPLICATION = "com.avalon.rpg.OrnaApplication"
private const val PAIRIP_PREFIX = "com.pairip."

private object PairipBypassResources

/**
 * PairIP wraps the app in its own Application, checks the APK signature and Play license, and
 * keeps the app's strings and extracted methods in 36 field-only classes that its native VM fills
 * at startup. The VM assets are bound to the original Play signature, so on a re-signed APK the VM
 * crashes before it populates those classes.
 *
 * The bundled dex files are the app's dex with PairIP removed, its extracted methods restored from
 * the VM assets, and all 1,528 strings and 7 methods recovered from a run of the original
 * Play-signed build, as produced by RePairip for version 4.0.11. The app's native shell is a thin
 * WebView host that did not change for 4.0.12 (the 4.0.12 dex differs only in PairIP's re-encrypted
 * VM blobs), so this 4.0.11-derived dex is reused unchanged on the 4.0.12 APK. Replacing the dex
 * and restoring the manifest Application lets the app start without PairIP.
 */
@Suppress("unused")
val pairipBypassPatch = patch(
    name = "PairIP bypass",
    description = "Removes the PairIP protection so the modified APK starts without the Play Store.",
    default = true,
) {
    compatibleWith(Constants.COMPATIBILITY_AETHRIC)

    execute {
        val logger = Logger.getLogger("PairIPBypass")

        listOf("classes.dex", "classes2.dex").forEach { name ->
            val resource = PairipBypassResources::class.java
                .getResourceAsStream("/aethric/$name")
                ?: error("Missing bundled $name")
            val target = resourceFile(name, copy = false)
            resource.use { target.writeBytes(it.readBytes()) }
            logger.info("Replaced $name with the restored build")
        }

        resourceXml("AndroidManifest.xml").use { xml ->
            xml.root.children("application").first().let { application ->
                val name = application.attribute("android:name")
                if (name != null && name.startsWith(PAIRIP_PREFIX)) {
                    application.setAttribute("android:name", ORIGINAL_APPLICATION)
                    logger.info("Restored the Application to $ORIGINAL_APPLICATION")
                }
            }
            xml.elements("activity").toList()
                .filter { it.attribute("android:name")?.startsWith(PAIRIP_PREFIX) == true }
                .forEach { activity ->
                    logger.info("Removed activity ${activity.attribute("android:name")}")
                    activity.remove()
                }
        }
    }
}
