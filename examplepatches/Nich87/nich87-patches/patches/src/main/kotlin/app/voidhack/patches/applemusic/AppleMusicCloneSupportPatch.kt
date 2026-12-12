package app.voidhack.patches.applemusic

import app.morphe.patcher.patch.ResourcePatchContext
import app.morphe.patcher.patch.resourcePatch
import org.w3c.dom.Element
import org.w3c.dom.Node

val appleMusicCloneSupportPatch = resourcePatch(
    name = "Apple Music clone support",
    description = "Use with Morphe's Clone app to install a separately signed copy alongside Apple Music.",
    default = false,
) {
    compatibleWith(appleMusicCompatibility)

    // Patcher finalizes in reverse execution order. This patch sorts before "Clone app",
    // so its finalizer sees the package name written by the cloner.
    finalize {
        val originalPackage = packageMetadata.packageName
        var cloned = false
        document("AndroidManifest.xml").use { manifest ->
            val root = manifest.documentElement
            val packageName = root.getAttribute("package")
            if (packageName.isEmpty() || packageName == originalPackage) return@use
            cloned = true

            if (root.getAttribute("android:sharedUserId") == "com.apple.android") {
                root.removeAttribute("android:sharedUserId")
                root.removeAttribute("android:sharedUserLabel")
                root.removeAttribute("android:sharedUserMaxSdkVersion")
            }
        }
        if (!cloned) return@finalize

        qualifyRelativeLayoutBehaviors(originalPackage)
    }
}

private fun ResourcePatchContext.qualifyRelativeLayoutBehaviors(originalPackage: String) {
    for (path in listDecodableFiles("res/layout*/*.xml")) {
        val file = get(path)
        if (file.isFile) {
            val bytes = file.readBytes()
            val isPlainXml = bytes.firstOrNull()?.toInt()?.toChar() == '<'
            if (isPlainXml && !bytes.decodeToString().contains("layout_behavior=\".")) continue
        }
        document(path).use { doc ->
            qualifyElement(doc.documentElement, originalPackage)
        }
    }
}

private fun qualifyElement(element: Element, originalPackage: String) {
    val attributes = element.attributes
    for (i in 0 until attributes.length) {
        val attr = attributes.item(i)
        val localName = attr.localName ?: attr.nodeName.substringAfter(':')
        if (localName == "layout_behavior") {
            val value = attr.nodeValue
            if (value != null && value.startsWith(".")) {
                attr.nodeValue = originalPackage + value
            }
        }
    }
    var child: Node? = element.firstChild
    while (child != null) {
        if (child is Element) {
            qualifyElement(child, originalPackage)
        }
        child = child.nextSibling
    }
}
