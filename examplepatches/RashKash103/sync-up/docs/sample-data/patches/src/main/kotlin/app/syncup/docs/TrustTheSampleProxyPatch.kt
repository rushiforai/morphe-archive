package app.syncup.docs

import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.stringOption
import org.w3c.dom.Element
import java.io.File

/**
 * Lets Sync talk to the documentation's local proxy, which answers as Reddit from sample files.
 *
 * <p>Android does not let an app targeting API 24 or later trust a certificate a user installs,
 * so the proxy's certificate is put inside the app instead: written as a raw resource and named
 * in a network security config, beside the system's own. Sync declares no config of its own and
 * only `usesCleartextTraffic`, which a config replaces, so plain HTTP is allowed in it as before.
 *
 * <p>Never shipped: this bundle is built only to take the documentation's screenshots.
 */
@Suppress("unused")
val trustTheSampleProxyPatch = resourcePatch(
    name = "Trust the sample data proxy",
    description = "Trusts the local proxy that answers as Reddit with sample data. " +
            "For the documentation's screenshots only.",
) {
    compatibleWith(
        Compatibility(
            name = "Sync for Reddit",
            packageName = "com.laurencedawson.reddit_sync",
            targets = listOf(AppTarget(version = "v23.06.30-13:39")),
        ),
    )

    val certificateOption = stringOption(
        "certificate",
        System.getProperty("user.home") + "/.mitmproxy/mitmproxy-ca-cert.pem",
        null,
        "Proxy certificate",
        "The path of the PEM certificate the sample data proxy signs with. mitmproxy writes " +
                "one to ~/.mitmproxy the first time it runs.",
        true,
    )

    execute {
        val certificate = File(certificateOption.value!!)
        if (!certificate.isFile) {
            throw PatchException("No certificate at $certificate: run the sample data proxy once")
        }
        get("res/raw/sync_up_sample_proxy.pem").apply { parentFile.mkdirs() }
            .writeBytes(certificate.readBytes())

        get("res/xml/sync_up_sample_network.xml").apply { parentFile.mkdirs() }.writeText(
            """
            |<?xml version="1.0" encoding="utf-8"?>
            |<network-security-config>
            |    <base-config cleartextTrafficPermitted="true">
            |        <trust-anchors>
            |            <certificates src="system" />
            |            <certificates src="@raw/sync_up_sample_proxy" />
            |        </trust-anchors>
            |    </base-config>
            |</network-security-config>
            |""".trimMargin(),
        )

        document("AndroidManifest.xml").use { document ->
            val application = document.getElementsByTagName("application").item(0) as Element
            application.setAttribute("android:networkSecurityConfig", "@xml/sync_up_sample_network")
        }
    }
}
