package app.dan.patches.chotot.shared

import app.morphe.patcher.patch.ResourcePatchContext
import org.w3c.dom.Element

private const val ANDROID_NS = "http://schemas.android.com/apk/res/android"

/**
 * Sets <meta-data android:name=[name] android:value=[value]/> inside <application>,
 * replacing the value if the entry already exists.
 */
fun ResourcePatchContext.setManifestMetaData(vararg entries: Pair<String, String>) {
    document("AndroidManifest.xml").use { document ->
        val application = document.getElementsByTagName("application").item(0) as Element
        val metaDataNodes = application.getElementsByTagName("meta-data")

        entries.forEach { (name, value) ->
            var found: Element? = null
            for (i in 0 until metaDataNodes.length) {
                val element = metaDataNodes.item(i) as Element
                if (element.getAttribute("android:name") == name) {
                    found = element
                    break
                }
            }
            val element = found ?: document.createElement("meta-data").also {
                it.setAttribute("android:name", name)
                application.appendChild(it)
            }
            element.setAttribute("android:value", value)
        }
    }
}
