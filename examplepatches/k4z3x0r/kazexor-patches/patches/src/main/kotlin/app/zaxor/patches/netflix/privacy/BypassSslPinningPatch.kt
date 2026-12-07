// patches/src/main/kotlin/app/zaxor/patches/netflix/privacy/BypassSslPinningPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Opt-in User CA trust & OkHttp SSL pinning bypass

package app.zaxor.patches.netflix.privacy

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.util.returnEarly
import app.zaxor.patches.netflix.settings.netflixSettingsMenuPatch
import app.zaxor.patches.netflix.shared.NetflixConstants.CATEGORY_PRIVACY
import app.zaxor.patches.netflix.shared.NetflixConstants.COMPATIBILITY_NETFLIX
import app.zaxor.patches.netflix.shared.NetflixConstants.EXTENSION_FILE
import app.zaxor.patches.netflix.shared.NetflixFeatureId
import app.zaxor.patches.netflix.shared.markNetflixFeatureApplied
import app.zaxor.patches.netflix.shared.paramTypeStrings
import app.zaxor.patches.netflix.shared.stringConstants
import org.w3c.dom.Element

@Suppress("unused")
val bypassSslPinningPatch = patch(
    name = "Bypass SSL pinning",
    description = "Trusts user-installed CA certificates via network_security_config and neutralizes OkHttp CertificatePinner / HostnameVerifier for HTTPS inspection proxies. [Patch-time opt-in]",
    default = false,
) {
    category(CATEGORY_PRIVACY)
    compatibleWith(COMPATIBILITY_NETFLIX)
    dependsOn(netflixSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markNetflixFeatureApplied(NetflixFeatureId.BYPASS_SSL_PINNING)

        var existingNscRelPath: String? = null
        document("AndroidManifest.xml").use { doc ->
            val application = doc.getElementsByTagName("application").item(0) as? Element
                ?: throw PatchException("Netflix: AndroidManifest.xml missing <application> element.")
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
            // Preserve Netflix's bundled @raw/* root CAs and appboot domain-configs; only add user CA trust.
            document(nscPath).use { nscDoc ->
                val root = nscDoc.documentElement
                val baseConfigs = root.getElementsByTagName("base-config")
                val baseConfig = if (baseConfigs.length > 0) {
                    baseConfigs.item(0) as Element
                } else {
                    nscDoc.createElement("base-config").also { root.appendChild(it) }
                }
                val anchorsList = baseConfig.getElementsByTagName("trust-anchors")
                val trustAnchors = if (anchorsList.length > 0) {
                    anchorsList.item(0) as Element
                } else {
                    nscDoc.createElement("trust-anchors").also { baseConfig.appendChild(it) }
                }
                val certs = trustAnchors.getElementsByTagName("certificates")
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
            resourceFile("res/xml").mkdirs()
            resourceFile("res/xml/zaxor_network_security_config.xml").writeText(
                """
                <?xml version="1.0" encoding="utf-8"?>
                <network-security-config>
                    <base-config cleartextTrafficPermitted="true">
                        <trust-anchors>
                            <certificates src="system" />
                            <certificates src="user" overridePins="true" />
                        </trust-anchors>
                    </base-config>
                </network-security-config>
                """.trimIndent() + "\n",
            )
        }

        val pinnerOwners = mutableListOf<String>()
        val verifierOwners = mutableListOf<String>()
        classDefForEach { def ->
            if (def.methods.any { m ->
                    m.returnType == "V" && "Certificate pinning failure!" in m.stringConstants()
                }
            ) {
                pinnerOwners += def.type
            }
            if ("Ljavax/net/ssl/HostnameVerifier;" in def.interfaces &&
                def.methods.any { m ->
                    m.name == "verify" &&
                        m.paramTypeStrings() == listOf("Ljava/lang/String;", "Ljavax/net/ssl/SSLSession;") &&
                        m.returnType == "Z"
                }
            ) {
                verifierOwners += def.type
            }
        }

        for (owner in pinnerOwners) {
            mutableClassDefBy(owner).methods.filter { m ->
                m.returnType == "V" && "Certificate pinning failure!" in m.stringConstants()
            }.forEach { it.returnEarly() }
        }
        for (owner in verifierOwners) {
            mutableClassDefBy(owner).methods.filter { m ->
                m.name == "verify" &&
                    m.paramTypeStrings() == listOf("Ljava/lang/String;", "Ljavax/net/ssl/SSLSession;") &&
                    m.returnType == "Z"
            }.forEach { it.returnEarly(true) }
        }
    }
}
