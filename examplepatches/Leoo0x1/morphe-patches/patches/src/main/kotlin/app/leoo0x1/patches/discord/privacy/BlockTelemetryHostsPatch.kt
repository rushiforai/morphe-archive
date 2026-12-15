package app.leoo0x1.patches.discord.privacy

import app.leoo0x1.patches.discord.shared.Constants.COMPATIBILITY_DISCORD
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml

/**
 * Discord's JS bundle talks to `discord.com` for everything, including its `/science`
 * analytics endpoint. The endpoint path lives in the Hermes bytecode, so this cannot be
 * patched by removing a class or a string.
 *
 * Instead, every telemetry host the app talks to is added to the network security
 * config with an empty `<trust-anchors/>`, which makes TLS verification fail for these
 * domains only. Discord's own hosts, the CDN and the gateway are untouched.
 */
private val BLOCKED_HOSTS = listOf(
    "ingest.sentry.io",
    "sentry.io",
    "appsflyer.com",
    "appsflyersdk.com",
    "onelink.me",
    "qualtrics.com",
    "google-analytics.com",
    "app-measurement.com",
    "crashlytics.com",
)

/**
 * Telemetry hosts cannot be reached, whatever code path tries to contact them.
 */
@Suppress("unused")
val blockTelemetryHostsPatch = patch(
    name = "Block telemetry hosts",
    description = "Makes every TLS connection to Sentry, AppsFlyer, OneLink, Qualtrics, " +
        "Firebase Analytics and Crashlytics fail, by adding these domains to the network " +
        "security config without a trust anchor. Discord's own traffic is not affected."
) {
    compatibleWith(COMPATIBILITY_DISCORD)

    execute {
        resourceXml("res/xml/network_security_config.xml").use { xml ->
            val root = xml.root

            // The same block may already exist when the APK was patched before.
            val existingDomains = root.children("domain-config")
                .flatMap { it.children("domain") }
                .mapNotNull { it.text }
                .toSet()
            if (existingDomains.containsAll(BLOCKED_HOSTS)) return@use

            val domainConfig = root.appendChild("domain-config") {
                setAttribute("cleartextTrafficPermitted", "false")
            }
            BLOCKED_HOSTS.forEach { host ->
                domainConfig.appendChild("domain") {
                    setAttribute("includeSubdomains", "true")
                    text = host
                }
            }

            // No trust anchors: every certificate, including a user-installed one, fails.
            domainConfig.appendChild("trust-anchors")
        }
    }
}
