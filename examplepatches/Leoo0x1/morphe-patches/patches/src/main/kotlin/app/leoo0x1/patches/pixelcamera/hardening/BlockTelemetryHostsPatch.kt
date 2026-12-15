package app.leoo0x1.patches.pixelcamera.hardening

import app.leoo0x1.patches.pixelcamera.shared.Constants.COMPATIBILITY_PIXEL_CAMERA
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.patch.resourceXml

/**
 * Hosts Pixel Camera talks to for telemetry, Content Credentials, Camera Coach and
 * legacy Google Analytics. A `<domain-config>` with an empty `<trust-anchors/>` makes
 * certificate validation fail for these domains only, so the app-level HTTPS calls fail
 * before any data leaves the process.
 *
 * GMS Clearcut/Phenotype traffic runs in Google Play services' own process and is not
 * covered by this config; the telemetry smali patch handles the in-process Primes path.
 */
private const val NETWORK_SECURITY_CONFIG = """<?xml version="1.0" encoding="utf-8"?>
<!--
  Pixel Camera hardening profile.

  The empty <trust-anchors/> under domain-config makes certificate validation fail for
  the listed domains, so app-level HTTPS calls to these hosts fail before any data leaves
  the process. Other hosts (Aratea model downloads, gstatic tutorial assets, Play, Photos
  and Settings) are not blocked.
-->
<network-security-config>
    <base-config cleartextTrafficPermitted="false" />
    <domain-config>
        <domain includeSubdomains="true">clienttracing-pa.googleapis.com</domain>
        <domain includeSubdomains="true">c2paregistration.pa.googleapis.com</domain>
        <domain includeSubdomains="true">staging-qual-c2paregistration.sandbox.googleapis.com</domain>
        <domain includeSubdomains="true">coretimestamping.pa.googleapis.com</domain>
        <domain includeSubdomains="true">pixeldaimon.pa.googleapis.com</domain>
        <domain includeSubdomains="true">www.google-analytics.com</domain>
        <domain includeSubdomains="true">ssl.google-analytics.com</domain>
        <trust-anchors />
    </domain-config>
</network-security-config>
"""

/**
 * Adds a network security config that TLS-fails the app's telemetry, C2PA, Coach and
 * Analytics hosts and attaches it to the application.
 */
@Suppress("unused")
val blockTelemetryHostsPatch = patch(
    name = "Block telemetry and AI hosts",
    description = "Adds a network security config with an empty trust anchor for " +
        "ClientTracing, C2PA registration/timestamping, Camera Coach (Pixel Daimon) and " +
        "Google Analytics hosts, so TLS connections to them fail inside the camera app. " +
        "Other destinations, including Aratea model downloads, are not affected."
) {
    compatibleWith(COMPATIBILITY_PIXEL_CAMERA)

    execute {
        // Create the XML resource (it is not present in the stock APK). The patcher's
        // resource-id processor generates an ID for the new res/xml file automatically.
        val configFile = resourceFile("res/xml/network_security_config.xml")
        configFile.parentFile?.mkdirs()
        configFile.writeText(NETWORK_SECURITY_CONFIG)

        resourceXml("AndroidManifest.xml").use { manifest ->
            val application = manifest.elements("application").firstOrNull()
                ?: throw PatchException("The APK has no application element.")

            application.setAttribute(
                "android:networkSecurityConfig",
                "@xml/network_security_config"
            )
        }
    }
}
