package me.toidicakhia.patches.wifimap

import app.morphe.patcher.patch.*
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.returnEarly
import me.toidicakhia.patches.shared.Constants.WIFIMAP_COMPATIBILITY
import me.toidicakhia.patches.util.ensureBlockTrustAnchors
import org.w3c.dom.Element

private const val NETWORK_SECURITY_CONFIG = "res/xml/network_security_config.xml"

/**
 * WiFi Map's stock network security config only contains an ip-api.com
 * domain-config. Add a base-config that trusts both the system CAs and
 * user-added CAs (with overridePins), so the platform trust manager and
 * therefore OkHttp/WebView accept a debugging proxy. The system anchor must
 * stay present: once a trust-anchors element exists Android ignores the
 * default system anchors for that block. Cleartext stays permitted to match
 * the manifest.
 */
private val trustUserCertificatesPatch = resourcePatch(description = "Trust user-added certificates") {
    execute {
        document(NETWORK_SECURITY_CONFIG).use { config ->
            val root = config.documentElement
                ?: throw PatchException("$NETWORK_SECURITY_CONFIG has no root element")

            var existingBase: Element? = null
            val nodes = root.getElementsByTagName("base-config")
            for (index in 0 until nodes.length) {
                val element = nodes.item(index) as? Element ?: continue
                if (element.parentNode === root) {
                    existingBase = element
                    break
                }
            }
            val baseConfig = existingBase ?: config.createElement("base-config").also {
                it.setAttribute("cleartextTrafficPermitted", "true")
                root.insertBefore(it, root.firstChild)
            }
            config.ensureBlockTrustAnchors(baseConfig, createIfMissing = true)
        }
    }
}

@Suppress("unused")
val wiFiMapBypassSslPinningPatch = bytecodePatch(
    name = "Bypass SSL pinning",
    description = "Bypasses certificate pinning and trusts user certificates for TLS inspection.",
    default = false
) {
    compatibleWith(WIFIMAP_COMPATIBILITY)
    dependsOn(trustUserCertificatesPatch)

    execute {
        // Bundled OkHttp copies: the app's own client, AppLovin's shadowed
        // client, and the legacy squareup client used by older SDK code.
        listOf(
            OkHttpCertificatePinnerCheckFingerprint,
            OkHttpCertificatePinnerCheckOkHttpFingerprint,
            ApplovinCertificatePinnerCheckFingerprint,
            ApplovinCertificatePinnerCheckOkHttpFingerprint,
            SquareupCertificatePinnerCheckFingerprint,
        ).forEach { fingerprint ->
            fingerprint.match().method.returnEarly()
        }

        listOf(
            OkHttpHostnameVerifierCertificateFingerprint,
            OkHttpHostnameVerifierSessionFingerprint,
            ApplovinHostnameVerifierCertificateFingerprint,
            ApplovinHostnameVerifierSessionFingerprint,
            SquareupHostnameVerifierCertificateFingerprint,
            SquareupHostnameVerifierSessionFingerprint,
        ).forEach { fingerprint ->
            fingerprint.match().method.returnEarly(true)
        }
    }
}
