/*
 * Based on Morphe's universal Override certificate pinning patch.
 * This patch is intentionally opt-in and is intended for authorized, personal
 * app analysis through a debugging proxy.
 */
package cv.nguoiquanli.nqlpatches.patches.universal.network

import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import org.w3c.dom.Document
import org.w3c.dom.Element

private const val NETWORK_SECURITY_CONFIG = "android:networkSecurityConfig"

private fun Element.children(tag: String): List<Element> {
    val nodes = childNodes
    return (0 until nodes.length).mapNotNull { nodes.item(it) as? Element }.filter { it.tagName == tag }
}

private fun Element.childOrCreate(document: Document, tag: String): Element =
    children(tag).firstOrNull() ?: (document.createElement(tag).also { appendChild(it) })

private fun addUserTrustAnchor(document: Document, parent: Element) {
    val anchors = parent.childOrCreate(document, "trust-anchors")
    val user = anchors.children("certificates").firstOrNull { it.getAttribute("src") == "user" }
        ?: document.createElement("certificates").also {
            it.setAttribute("src", "user")
            anchors.appendChild(it)
        }
    user.setAttribute("overridePins", "true")
}

@Suppress("unused")
val overrideCertificatePinningPatch = patch(
    name = "Override certificate pinning",
    description = "Allows user-installed proxy certificates by overriding Android network security pinning. " +
        "Use only for apps and traffic you are authorized to inspect.",
    default = false,
) {
    category("Universal")

    execute {
        val configName = document("AndroidManifest.xml").use { document ->
            val application = document.getElementsByTagName("application").item(0) as? Element
                ?: return@use "network_security_config.xml"
            val existing = application.getAttribute(NETWORK_SECURITY_CONFIG).takeIf { it.isNotBlank() }
            if (existing == null) {
                application.setAttribute(NETWORK_SECURITY_CONFIG, "@xml/network_security_config")
                "network_security_config.xml"
            } else {
                existing.substringAfterLast('/').removeSuffix(".xml") + ".xml"
            }
        }

        val configFile = resourceFile("res/xml/$configName")
        if (!configFile.exists()) {
            configFile.parentFile.mkdirs()
            configFile.writeText(
                """<?xml version="1.0" encoding="utf-8"?>
<network-security-config>
    <base-config cleartextTrafficPermitted="true">
        <trust-anchors>
            <certificates src="system" />
            <certificates src="user" overridePins="true" />
        </trust-anchors>
    </base-config>
    <debug-overrides>
        <trust-anchors>
            <certificates src="user" overridePins="true" />
        </trust-anchors>
    </debug-overrides>
</network-security-config>
""".trimIndent(),
            )
            return@execute
        }

        document("res/xml/$configName").use { config ->
            val root = config.documentElement
            val base = root.childOrCreate(config, "base-config")
            if (!base.hasAttribute("cleartextTrafficPermitted")) {
                base.setAttribute("cleartextTrafficPermitted", "true")
            }
            addUserTrustAnchor(config, base)
            addUserTrustAnchor(config, root.childOrCreate(config, "debug-overrides"))
        }
    }
}
