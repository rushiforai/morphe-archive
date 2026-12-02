package io.github.liongalahad.nuviotv.patches.shared.updates

import org.w3c.dom.Document
import org.w3c.dom.Element

internal object PatchedAppUpdateManifest {
    const val INSTALL_PACKAGES_PERMISSION = "android.permission.REQUEST_INSTALL_PACKAGES"

    fun removeInstallPermission(document: Document) {
        removeDeclaration(document, "uses-permission", "android.permission.UPDATE_PACKAGES_WITHOUT_USER_ACTION")
        removeDeclaration(document, "service", "com.nuvio.tv.updater.UpdateJobService")
        removeDeclaration(document, "receiver", "com.nuvio.tv.updater.UpdateInstallResultReceiver")
        removeDeclaration(document, "uses-permission", INSTALL_PACKAGES_PERMISSION)
    }

    private fun removeDeclaration(document: Document, tag: String, name: String) {
        val permissions = document.getElementsByTagName(tag)
        val matches = (0 until permissions.length).mapNotNull { index ->
            (permissions.item(index) as? Element)
                ?.takeIf { it.getAttribute("android:name") == name }
        }
        check(matches.size == 1) {
            "Expected exactly one $name declaration"
        }
        matches.single().parentNode.removeChild(matches.single())
    }
}
