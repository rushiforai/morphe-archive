package fr.jakubiak.patches.cloud

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.patch.resourceXml
import fr.jakubiak.patches.shared.Constants.COMPATIBILITY_REMARKABLE

@Suppress("unused")
val trustUserCertificatesPatch = patch(
    name = "Trust user certificates",
    description = "Trusts certificate authorities installed on the device, " +
        "for servers with a private or self-signed certificate.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_REMARKABLE)

    execute {
        val config = resourceFile("res/xml/rmcloud_network_security.xml")
        config.parentFile.mkdirs()
        config.writeText(
            """
            <?xml version="1.0" encoding="utf-8"?>
            <network-security-config>
                <base-config>
                    <trust-anchors>
                        <certificates src="system"/>
                        <certificates src="user"/>
                    </trust-anchors>
                </base-config>
            </network-security-config>
            """.trimIndent(),
        )

        // Qt takes its certificate authorities from Android, which applies this configuration.
        resourceXml("AndroidManifest.xml").use { manifest ->
            val application = manifest.elements("application").single()
            if (application.hasAttribute("android:networkSecurityConfig")) {
                throw PatchException("The app already declares a network security configuration")
            }
            application.setAttribute("android:networkSecurityConfig", "@xml/rmcloud_network_security")
        }
    }
}
