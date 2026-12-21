package app.template.patches.hutch.security

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.template.patches.hutch.SslPinningCertificateInitializer
import app.template.patches.hutch.hutchAnchor
import app.template.patches.hutch.resolveHutchMethod
import app.template.patches.shared.Constants.HUTCH_COMPATIBILITY
import app.template.patches.shared.returnEarly
import org.w3c.dom.Element

private const val MANIFEST = "AndroidManifest.xml"
private const val NSC_PATH = "res/xml/network_security_config.xml"

/**
 * A `network-security-config` with **no pin-set** that trusts the system + user
 * stores. Hutch 5.0.0 ships its own config that pins `oneapp.hutch.lk` to three
 * SHA-256 keys, so this file *replaces* the shipped one rather than being added
 * to it. Cleartext stays forbidden everywhere.
 */
internal val HUTCH_NETWORK_SECURITY_CONFIG = """
    <?xml version="1.0" encoding="utf-8"?>
    <network-security-config>
        <base-config cleartextTrafficPermitted="false">
            <trust-anchors>
                <certificates src="system" />
                <certificates src="user" />
            </trust-anchors>
        </base-config>
    </network-security-config>
""".trimIndent()

/**
 * Hutch 5.0.0 ships the **react-native-ssl-public-key-pinning** module
 * (`com.sslpublickeypinning.SslPublicKeyPinningModule`), which replaced the
 * 4.4.1 `react-native-ssl-pinning` module (the obfuscated `LB7/a;->e` builder).
 *
 * Pinning is set up in two steps inside the module:
 *
 *  1. `initializeCertificatePinner(ReadableMap)` builds an OkHttp
 *     `CertificatePinner` (`okhttp3/g`) from the JS `publicKeyHashes` config and
 *     stores it in the module's static `certificatePinner` field.
 *  2. `initializeCustomClientBuilder()` installs a `NetworkingModule`
 *     custom-client-builder wrapper; its lambda applies `certificatePinner`
 *     (`OkHttpClient$Builder.f(...)`) **and** the pinning-failure interceptor
 *     (`OkHttpClient$Builder.a(...)`) — but only `if (certificatePinner != null)`.
 *
 * So a single nulled pinner disables both. This patch no-ops
 * `initializeCertificatePinner`, leaving `certificatePinner` null: the lambda
 * falls straight through to the previous (stock RN) client builder, no
 * `CertificatePinner` is ever installed and the interceptor is never added.
 * The module's own `disable(Promise)` React method sets the same field to null,
 * so this is the library's own supported way to turn pinning off.
 *
 * Separately, the platform-level pins in the app's own `network_security_config`
 * (a `<pin-set>` for `oneapp.hutch.lk`) are removed by the resource patch below,
 * which rewrites that file and points the manifest at it.
 */
private val hutchNetworkSecurityConfigPatch = resourcePatch {
    execute {
        this["res/xml", true].resolve("network_security_config.xml").writeText(HUTCH_NETWORK_SECURITY_CONFIG)

        document(MANIFEST).use { doc ->
            val application = doc.getElementsByTagName("application").item(0) as Element
            application.setAttribute("android:networkSecurityConfig", "@xml/network_security_config")
        }
    }
}

@Suppress("unused")
val hutchDisableSslPinningPatch = bytecodePatch(
    name = "Disable SSL pinning",
    description = "Unpins the react-native-ssl-public-key-pinning OkHttp client so HTTPS " +
        "traffic can be intercepted, drops the app's own certificate pin-set and trusts " +
        "user-installed CAs (targetSdk 36). Normal TLS validation stays intact.",
    default = true,
) {
    compatibleWith(HUTCH_COMPATIBILITY)

    dependsOn(hutchNetworkSecurityConfigPatch)

    execute {
        // InitializeCertificatePinner no-op → certificatePinner stays null → the
        // NetworkingModule builder wrapper applies neither the OkHttp
        // CertificatePinner nor the pinning-failure interceptor.
        SslPinningCertificateInitializer
            .resolveHutchMethod(hutchAnchor("ssl public key pinning initializer"))
            .returnEarly()
    }
}
