/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package me.toidicakhia.patches.terabox.misc.ssl

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.returnEarly
import me.toidicakhia.patches.shared.Constants.TERABOX_COMPATIBILITY
import me.toidicakhia.patches.util.addUserTrustAnchors

private const val PATCH = "Bypass SSL pinning"
private const val NETWORK_SECURITY_CONFIG = "res/xml/terabox_network_security_config.xml"

/**
 * Opts the manifest's network security config into user-added certificates,
 * which is what lets the platform trust manager (and therefore OkHttp and
 * WebView) accept a debugging proxy. Android ignores those certificates since
 * API 24 unless the config says otherwise.
 */
private val trustUserCertificatesPatch = resourcePatch(description = "Trust user-added certificates") {
    execute {
        document(NETWORK_SECURITY_CONFIG).use { config ->
            config.addUserTrustAnchors(createIfMissing = false)
        }
    }
}

@Suppress("unused")
val teraboxBypassSslPinningPatch = bytecodePatch(
    name = PATCH,
    description = "Bypasses certificate pinning and trusts user certificates for TLS inspection.",
    default = false
) {
    compatibleWith(TERABOX_COMPATIBILITY)
    dependsOn(trustUserCertificatesPatch)

    execute {
        listOf(
            OkHttpCertificatePinnerCheckFingerprint,
            OkHttpCertificatePinnerCheckOkHttpFingerprint,
            ApplovinCertificatePinnerCheckFingerprint,
            ApplovinCertificatePinnerCheckOkHttpFingerprint,
            BaiduCertificatePinnerCheckFingerprint,
            TencentTrustManagerFingerprint,
            TencentPinnedTrustManagerFingerprint,
        ).forEach { fingerprint ->
            fingerprint.match().method.returnEarly()
        }

        listOf(
            OkHttpHostnameVerifierCertificateFingerprint,
            OkHttpHostnameVerifierSessionFingerprint,
            ApplovinHostnameVerifierCertificateFingerprint,
            ApplovinHostnameVerifierSessionFingerprint,
            BaiduHostnameVerifierCertificateFingerprint,
            BaiduHostnameVerifierSessionFingerprint,
            TencentHostnameVerifierFingerprint,
            TencentLoginHostnameVerifierFingerprint,
            TencentDownloadHostnameVerifierFingerprint,
            ObfuscatedHostnameVerifierFingerprint,
            NcHostnameVerifierFingerprint,
            FeHostnameVerifierFingerprint,
            QdHostnameVerifierFingerprint,
            HttpDnsHostnameVerifierFingerprint,
            MintegralHostnameVerifierFingerprint,
            MintegralOkHttpHostnameVerifierFingerprint,
            GrpcHostnameVerifierFingerprint,
        ).forEach { fingerprint ->
            fingerprint.match().method.returnEarly(true)
        }

        // The other WebView clients of the app inherit from this one and call
        // super, so proceeding here covers the login and hybrid pages too.
        WebViewSslErrorFingerprint.match().method.addInstructions(
            0,
            """
                if-eqz p2, :proceed
                invoke-virtual {p2}, Landroid/webkit/SslErrorHandler;->proceed()V
                :proceed
                return-void
            """.trimIndent()
        )
    }
}
