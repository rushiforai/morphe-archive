/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/netflix/privacy/NetworkProxyPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Per-app SOCKS5 / HTTP Proxy router

package app.zaxor.patches.netflix.privacy

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.intOption
import app.morphe.patcher.patch.stringOption
import app.zaxor.patches.netflix.settings.netflixSettingsMenuPatch
import app.zaxor.patches.netflix.shared.NetflixConstants.CATEGORY_PRIVACY
import app.zaxor.patches.netflix.shared.NetflixConstants.COMPATIBILITY_NETFLIX
import app.zaxor.patches.netflix.shared.NetflixConstants.EXTENSION_FILE
import app.zaxor.patches.netflix.shared.NetflixFeatureId
import app.zaxor.patches.netflix.shared.applyNetflixDefault
import app.zaxor.patches.netflix.shared.ensureApplicationOnCreateHooked
import app.zaxor.patches.netflix.shared.markNetflixFeatureApplied

@Suppress("unused")
val networkProxyPatch = bytecodePatch(
    name = "Per-app SOCKS5 / HTTP proxy",
    description = "Routes Netflix's Java/OkHttp & HttpURLConnection traffic through a configurable SOCKS5 or HTTP proxy (with optional auth) live in Settings without system-wide VPN. [Toggle in Settings: Live]",
    default = false,
) {
    category(CATEGORY_PRIVACY)
    compatibleWith(COMPATIBILITY_NETFLIX)
    dependsOn(netflixSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    val proxyType by stringOption(
        key = "defaultProxyType",
        default = "socks",
        values = mapOf("SOCKS5" to "socks", "HTTP" to "http"),
        title = "Proxy protocol",
        description = "Protocol used when Per-app Proxy is enabled.",
        required = true,
    ) { it in setOf("socks", "http") }

    val proxyHost by stringOption(
        key = "defaultProxyHost",
        default = "",
        title = "Proxy host (optional)",
        description = "Initial proxy hostname or IP (e.g. 127.0.0.1 for Orbot/Tor; configurable live in Settings).",
        required = false,
    )

    val proxyPort by intOption(
        key = "defaultProxyPort",
        default = 0,
        title = "Proxy port (optional)",
        description = "Initial proxy port (e.g. 9050 for Tor SOCKS5; 0 = configure in Settings).",
        required = true,
    ) { it in 0..65535 }

    execute {
        markNetflixFeatureApplied(NetflixFeatureId.NETWORK_PROXY)
        applyNetflixDefault("nf_proxy_type", proxyType ?: "socks")
        if (!proxyHost.isNullOrBlank()) {
            applyNetflixDefault("nf_proxy_host", proxyHost!!.trim())
        }
        applyNetflixDefault("nf_proxy_port", (proxyPort ?: 0).toString())
        ensureApplicationOnCreateHooked()
    }
}
