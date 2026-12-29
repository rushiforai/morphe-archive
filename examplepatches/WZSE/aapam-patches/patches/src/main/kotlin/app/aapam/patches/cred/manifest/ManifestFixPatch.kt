package app.aapam.patches.cred.manifest

import app.aapam.patches.cred.shared.Constants
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import org.w3c.dom.Element

@Suppress("unused")
val manifestFixPatch = patch {
    compatibleWith(Constants.COMPATIBILITY_CRED)

    execute {
        document("AndroidManifest.xml").use { document ->
            val manifest = document.documentElement ?: return@use
            val nodes = manifest.getElementsByTagName("*")
            val toRemove = mutableListOf<Element>()
            for (i in 0 until nodes.length) {
                val el = nodes.item(i) as? Element ?: continue
                if (el.tagName == "uses-permission" &&
                    el.getAttribute("android:name") == "android.permission.QUERY_ALL_PACKAGES"
                ) {
                    toRemove.add(el)
                }
                if (el.hasAttribute("android:isolatedProcess")) {
                    el.setAttribute("android:isolatedProcess", "false")
                }
                if (el.hasAttribute("android:useAppZygote")) {
                    el.setAttribute("android:useAppZygote", "false")
                }
            }
            for (el in toRemove) {
                el.parentNode?.removeChild(el)
            }
        }
    }
}


