package me.toidicakhia.patches.wifikey

import app.morphe.patcher.patch.*

import app.morphe.patcher.patch.PatchException
import me.toidicakhia.patches.shared.Constants.WIFIMASTER_COMPATIBILITY
import org.w3c.dom.Element

private const val ANDROID_MANIFEST = "AndroidManifest.xml"

private val KEPT_EXPORTED_COMPONENTS = setOf("com.lantern.launcher.ui.MainActivity")

// Held only by Play Services, which delivers push messages through the receiver it protects.
private const val PUSH_SENDER_PERMISSION = "com.google.android.c2dm.permission.SEND"

@Suppress("unused")
val wifiKeyHardenExportedComponentsPatch = patch(
    name = "Harden exported components",
    description = "Marks exported activities, services, receivers and providers other than the launcher activity as not exported.",
    default = true,
) {
    compatibleWith(WIFIMASTER_COMPATIBILITY)
    dependsOn(wifiKeySignatureCheckPatch)

    execute {
        var updated = 0
        document(ANDROID_MANIFEST).use { document ->
            val application = document.getElementsByTagName("application").item(0) as? Element
                ?: throw PatchException("AndroidManifest.xml has no application element")

            val children = (0 until application.childNodes.length)
                .mapNotNull { application.childNodes.item(it) as? Element }

            for (child in children) {
                if (child.tagName !in setOf("activity", "service", "receiver", "provider")) continue
                if (child.getAttribute("android:exported") != "true") continue
                val name = child.getAttribute("android:name")
                if (name in KEPT_EXPORTED_COMPONENTS) continue
                if (child.getAttribute("android:permission") == PUSH_SENDER_PERMISSION) continue
                child.setAttribute("android:exported", "false")
                updated++
            }
        }
        if (updated == 0) {
            throw PatchException("Could not find exported components to harden in AndroidManifest.xml")
        }
    }
}
