package me.toidicakhia.patches.util

import app.morphe.patcher.patch.PatchException
import org.w3c.dom.Document
import org.w3c.dom.Element

private const val ANDROID_MANIFEST = "AndroidManifest.xml"

/** Adds or updates a `<meta-data>` value under the manifest's application element. */
internal fun Document.addMetaData(name: String, value: String) {
    val application = getElementsByTagName("application").item(0) as? Element
        ?: throw PatchException("$ANDROID_MANIFEST has no application element")

    val existing = getElementsByTagName("meta-data")
    for (index in 0 until existing.length) {
        val node = existing.item(index) as? Element ?: continue
        if (node.attributes?.getNamedItem("android:name")?.nodeValue == name) {
            node.setAttribute("android:value", value)
            return
        }
    }

    val metaData = createElement("meta-data")
    metaData.setAttribute("android:name", name)
    metaData.setAttribute("android:value", value)
    application.appendChild(metaData)
}

/** Adds a `uses-permission` entry unless one with [name] already exists. */
internal fun Document.addPermission(name: String) {
    val permissions = getElementsByTagName("uses-permission")
    for (index in 0 until permissions.length) {
        val permission = permissions.item(index)
        if (permission.attributes?.getNamedItem("android:name")?.nodeValue == name) {
            return
        }
    }

    val rooted = documentElement ?: throw PatchException("$ANDROID_MANIFEST has no root element")
    val usesPermission = createElement("uses-permission")
    usesPermission.setAttribute("android:name", name)
    val application = getElementsByTagName("application").item(0)
    if (application != null) {
        rooted.insertBefore(usesPermission, application)
    } else {
        rooted.appendChild(usesPermission)
    }
}

/** Removes the `uses-permission` entries named in [names]. */
internal fun Document.removePermissions(names: Set<String>) {
    val permissions = getElementsByTagName("uses-permission")
    for (index in permissions.length - 1 downTo 0) {
        val permission = permissions.item(index)
        if (permission.attributes?.getNamedItem("android:name")?.nodeValue in names) {
            permission.parentNode.removeChild(permission)
        }
    }
}
