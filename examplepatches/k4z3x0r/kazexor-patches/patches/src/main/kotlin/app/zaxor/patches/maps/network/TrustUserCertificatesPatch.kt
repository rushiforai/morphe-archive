package app.zaxor.patches.maps.network

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.zaxor.patches.maps.shared.Constants.COMPATIBILITY_MAPS
import app.zaxor.patches.maps.ui.markZaxorPatchedUnified
import app.zaxor.patches.maps.ui.sharedExtensionPatch
import org.w3c.dom.Element

/**
 * Configures Maps' Android network_security_config to trust user-installed CA certificates
 * (for local HTTPS debugging proxies like mitmproxy/Charles, AdGuard HTTPS filtering, or corporate CAs).
 * Opt-in by default to preserve strict TLS validation for standard users.
 */
@Suppress("unused")
val trustUserCertificatesPatch = patch(
    name = "Trust user certificates",
    description = "Updates network_security_config to trust user-installed CA certificates (with overridePins) " +
        "for HTTPS debugging proxies, AdGuard HTTPS filtering, or enterprise CAs without root. [Opt-in]",
    default = false,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    dependsOn(sharedExtensionPatch)

    execute {
        var existingNscRelPath: String? = null
        document("AndroidManifest.xml").use { doc ->
            val application = doc.getElementsByTagName("application").item(0) as? Element
                ?: throw PatchException("Trust user certificates: missing <application> element")
            val attr = application.getAttribute("android:networkSecurityConfig").trim()
            if (attr.startsWith("@") && attr.contains("/")) {
                val candidate = "res/${attr.removePrefix("@")}.xml"
                if (resourceFile(candidate).isFile) {
                    existingNscRelPath = candidate
                }
            }
            if (existingNscRelPath == null) {
                application.setAttribute("android:networkSecurityConfig", "@xml/zaxor_network_security_config")
            }
        }

        val nscPath = existingNscRelPath
        if (nscPath != null) {
            document(nscPath).use { nscDoc ->
                val root = nscDoc.documentElement
                val baseConfigs = root.getElementsByTagName("base-config")
                val baseConfig = if (baseConfigs.length > 0) {
                    baseConfigs.item(0) as Element
                } else {
                    nscDoc.createElement("base-config").also { root.appendChild(it) }
                }
                if (!baseConfig.hasAttribute("cleartextTrafficPermitted")) {
                    baseConfig.setAttribute("cleartextTrafficPermitted", "false")
                }
                val anchorsList = baseConfig.getElementsByTagName("trust-anchors")
                val trustAnchors = if (anchorsList.length > 0) {
                    anchorsList.item(0) as Element
                } else {
                    nscDoc.createElement("trust-anchors").also { baseConfig.appendChild(it) }
                }
                val certs = trustAnchors.getElementsByTagName("certificates")
                val hasSystem = (0 until certs.length).any { idx ->
                    (certs.item(idx) as? Element)?.getAttribute("src") == "system"
                }
                if (!hasSystem) {
                    trustAnchors.appendChild(
                        nscDoc.createElement("certificates").apply { setAttribute("src", "system") },
                    )
                }
                val hasUser = (0 until certs.length).any { idx ->
                    (certs.item(idx) as? Element)?.getAttribute("src") == "user"
                }
                if (!hasUser) {
                    trustAnchors.appendChild(
                        nscDoc.createElement("certificates").apply {
                            setAttribute("src", "user")
                            setAttribute("overridePins", "true")
                        },
                    )
                }
            }
        } else {
            val nscDir = resourceFile("res/xml")
            nscDir.mkdirs()
            resourceFile("res/xml/zaxor_network_security_config.xml").writeText(
                """
                <?xml version="1.0" encoding="utf-8"?>
                <network-security-config>
                    <base-config cleartextTrafficPermitted="false">
                        <trust-anchors>
                            <certificates src="system" />
                            <certificates src="user" overridePins="true" />
                        </trust-anchors>
                    </base-config>
                </network-security-config>
                """.trimIndent() + "\n",
            )
        }
        markZaxorPatchedUnified("trustUserCertsPatched")
    }
}
