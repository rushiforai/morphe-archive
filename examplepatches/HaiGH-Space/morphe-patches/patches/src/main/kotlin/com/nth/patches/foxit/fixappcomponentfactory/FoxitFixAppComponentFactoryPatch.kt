package com.nth.patches.foxit.fixappcomponentfactory

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import com.nth.patches.foxit.shared.FoxitConstants.COMPATIBILITY_FOXIT
import org.w3c.dom.Element

private const val ANDROID_NS = "http://schemas.android.com/apk/res/android"

@Suppress("unused")
val foxitFixAppComponentFactoryPatch = patch(
    name = "Fix AppComponentFactory",
    description = "Fixes ClassNotFoundException when launching app by replacing invalid appComponentFactory attribute with CoreComponentFactory in AndroidManifest.xml.",
    default = true
) {
    compatibleWith(COMPATIBILITY_FOXIT)

    execute {
        document("AndroidManifest.xml").use { document ->
            val application = document.getElementsByTagName("application").item(0) as? Element
                ?: throw PatchException("AndroidManifest.xml has no <application> element")

            val factoryNs = application.getAttributeNS(ANDROID_NS, "appComponentFactory")
            val factoryAttr = application.getAttribute("android:appComponentFactory")
            val factoryRaw = if (factoryNs.isNotBlank()) factoryNs else factoryAttr

            if (factoryRaw == "any" || factoryRaw == ".any" || factoryRaw.endsWith(".any") || factoryRaw.isBlank()) {
                application.setAttributeNS(
                    ANDROID_NS,
                    "android:appComponentFactory",
                    "androidx.core.app.CoreComponentFactory"
                )
            }
        }
    }
}
