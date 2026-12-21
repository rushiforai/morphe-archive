package me.toidicakhia.patches.wifikey

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.matchSingle
import app.morphe.patcher.util.returnEarly
import me.toidicakhia.patches.shared.Constants.WIFIMASTER_COMPATIBILITY
import me.toidicakhia.patches.util.trustUserCertificatesConfig

private const val NETWORK_SECURITY_CONFIG_NAME = "wifikey_network_security_config"

/**
 * WiFi Master ships no network security config, so user-installed CAs are
 * ignored on modern Android. Create one that trusts them (with pin
 * override) and point the manifest at it. Cleartext stays permitted
 * because the manifest already allows it.
 */
private val trustUserCertificatesPatch = resourcePatch(description = "Trust user-added certificates") {
    execute {
        trustUserCertificatesConfig(NETWORK_SECURITY_CONFIG_NAME, fallbackCleartext = true)
    }
}

@Suppress("unused")
val wifiKeyBypassSslPinningPatch = bytecodePatch(
    name = "Bypass SSL pinning",
    description = "Bypasses OkHttp certificate pinning, trusts user-installed certificates and auto-proceeds on WebView SSL errors for TLS inspection.",
    default = false,
) {
    compatibleWith(WIFIMASTER_COMPATIBILITY)
    dependsOn(wifiKeySignatureCheckPatch)
    dependsOn(trustUserCertificatesPatch)

    execute {
        listOf(WiFiKeyOkHttpCertificatePinnerCheckFingerprint, WiFiKeyOkHttpCertificatePinnerCheckOkHttpFingerprint,
            WiFiKeyApplovinCertificatePinnerCheckFingerprint,
            WiFiKeyApplovinCertificatePinnerCheckOkHttpFingerprint).forEach { fingerprint ->
            fingerprint.matchSingle().method.returnEarly()
        }

        WiFiKeyWebViewSslErrorFingerprint.matchSingle().method.addInstructions(
            0,
            """
            if-eqz p2, :wifikey_proceed
            invoke-virtual {p2}, Landroid/webkit/SslErrorHandler;->proceed()V
            :wifikey_proceed
            return-void
            """.trimIndent(),
        )
    }
}
