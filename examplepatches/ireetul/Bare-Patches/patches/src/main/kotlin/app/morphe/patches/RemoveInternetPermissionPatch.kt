/* Licensed under the GNU General Public License v3.0.
 */

package app.morphe.patches

import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import org.w3c.dom.Element

private const val ANDROID_NAMESPACE = "http://schemas.android.com/apk/res/android"
private const val INTERNET_PERMISSION = "android.permission.INTERNET"

@Suppress("unused")
val removeInternetPermissionPatch = patch(
    name = "Remove internet permission",
    description = "Removes internet access from apps that can still work offline.",
    default = false,
) {
    execute {
        document("AndroidManifest.xml").use { document ->
            listOf("uses-permission", "uses-permission-sdk-23").forEach { tagName ->
                val nodes = document.getElementsByTagName(tagName)
                for (index in nodes.length - 1 downTo 0) {
                    val element = nodes.item(index) as? Element ?: continue
                    if (element.getAndroidAttribute("name") == INTERNET_PERMISSION) {
                        element.parentNode?.removeChild(element)
                    }
                }
            }
        }
    }
}

private fun Element.getAndroidAttribute(name: String): String =
    getAttribute("android:$name").ifEmpty {
        getAttributeNS(ANDROID_NAMESPACE, name)
    }
