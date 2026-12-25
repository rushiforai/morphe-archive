package app.aapam.patches.cheq.manifest

import app.aapam.patches.cheq.shared.Constants
import app.morphe.patcher.patch.deleteResource
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.listApkEntries
import app.morphe.patcher.patch.patch
import org.w3c.dom.Element

@Suppress("unused")
val cheqManifestFixPatch = patch {
    compatibleWith(Constants.COMPATIBILITY_CHEQ)

    execute {
        document("AndroidManifest.xml").use { document ->
            val manifest = document.documentElement ?: return@use
            val nodes = manifest.getElementsByTagName("*")
            for (i in nodes.length - 1 downTo 0) {
                val el = nodes.item(i) as? Element ?: continue
                if (el.tagName == "application" &&
                    el.getAttribute("android:name") == "io.google.fontsOptimiser.bindings.FontsOptimiserApplication"
                ) {
                    el.setAttribute("android:name", "com.cheq.retail.application.MainApplication")
                }
                if (el.tagName == "uses-permission" &&
                    el.getAttribute("android:name") == "android.permission.QUERY_ALL_PACKAGES"
                ) {
                    el.parentNode?.removeChild(el)
                }
            }
        }

        listApkEntries("lib/").forEach { entry ->
            if (entry.endsWith("/libcachehandler.so")) {
                deleteResource(entry)
            }
        }
    }
}
