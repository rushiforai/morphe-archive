/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package me.toidicakhia.patches.claude.network

import app.morphe.patcher.patch.resourcePatch
import me.toidicakhia.patches.shared.Constants.CLAUDE_COMPATIBILITY
import me.toidicakhia.patches.util.addUserTrustAnchors
import me.toidicakhia.patches.util.ensureBlockTrustAnchors
import org.w3c.dom.Document
import org.w3c.dom.Element

private const val PATCH = "Trust user certificates"
private const val NETWORK_SECURITY_CONFIG = "res/xml/network_security_config.xml"

/**
 * Adds user-added CAs to every config block of Claude's network security
 * config, which lets the platform trust manager (and therefore OkHttp and
 * WebView) accept a debugging proxy. Android ignores those certificates
 * since API 24 unless the config says otherwise; this build ships a config
 * without any trust-anchors element. The stock system anchors are listed
 * explicitly alongside the user anchors: once a trust-anchors element
 * exists, Android trusts only the anchors it contains, so adding just the
 * user anchors would make real server certificates stop validating.
 *
 * This build does not pin certificates (no CertificatePinner use outside
 * the OkHttp library itself), so no bytecode change is needed for OkHttp or
 * WebView traffic. The default Cronet engine may or may not honour the
 * config; pair this with "Force OkHttp engine" if proxy traffic is missing.
 */
@Suppress("unused")
val claudeTrustUserCertificatesPatch = resourcePatch(
    name = PATCH,
    description = "Trusts user-added certificates for TLS inspection. If app traffic " +
            "still bypasses the proxy, enable the Force OkHttp engine patch as well.",
    default = false
) {
    compatibleWith(CLAUDE_COMPATIBILITY)

    execute {
        document(NETWORK_SECURITY_CONFIG).use { config ->
            config.addUserTrustAnchors(createIfMissing = true)
        }
    }
}

/**
 * Ensures [block] carries a trust-anchors element trusting user-added CAs
 * (with pin override for TLS inspection) while preserving stock system CAs
 * on newly created or user-only blocks.
 * Idempotent: existing system/user entries are kept, not duplicated.
 */
internal fun addTrustAnchors(config: Document, block: Element) {
    config.ensureBlockTrustAnchors(block, createIfMissing = true)
}
