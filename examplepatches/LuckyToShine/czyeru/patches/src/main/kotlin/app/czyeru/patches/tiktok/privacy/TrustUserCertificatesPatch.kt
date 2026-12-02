/*
 * Copyright 2026 Hushfeed contributors
 * https://github.com/SysAdminDoc/hushfeed
 *
 * Ported from Hushfeed at b05529fe9, the TikTok 48.0.2 build.
 */
package app.czyeru.patches.tiktok.privacy

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch
import app.czyeru.patches.shared.compat.AppCompatibilities
import app.czyeru.patches.tiktok.misc.branding.elements
import org.w3c.dom.Document
import org.w3c.dom.Element

private const val NETWORK_SECURITY_CONFIG = "android:networkSecurityConfig"
private const val TRUST_ANCHORS = "trust-anchors"
private const val CERTIFICATES = "certificates"

/**
 * TikTok's network security config (`@xml/u` on 47.0.3, 47.1.3 and 47.1.4, the same file on all
 * three) trusts the system's certificates with their pins overridden and leaves the user's to
 * debug builds. Its domain configs only turn off cleartext and name no trust anchors of their own,
 * so they take the base config's. TTNet checks a server's chain through Chromium's X509Util
 * (com.ttnet.org.chromium.net.q0), which asks Android's default trust manager, and that one
 * follows this file.
 */
@Suppress("unused")
val trustUserCertificatesPatch = resourcePatch(
    name = "Trust user certificates",
    description = "Lets TikTok trust security certificates you install yourself, so a tool " +
        "like mitmproxy can show what the app sends. The risk: anyone who gets a certificate onto " +
        "your phone can read TikTok's traffic too. Use it only on a test phone.",
    default = false,
) {
    category("Privacy")
    compatibleWith(*AppCompatibilities.tiktok48())

    execute {
        val reference = document("AndroidManifest.xml").use { networkSecurityConfigReference(it) }
        // Patcher 1.13 decodes every resource up front, so the config is res/xml*/<name>.xml.
        val name = reference.removePrefix("@").takeIf { it.startsWith("xml/") }?.removePrefix("xml/")
            ?: throw PatchException("Trust user certificates: $reference is not an XML resource. Nothing was changed.")
        val files = get("res").listFiles { dir -> dir.isDirectory && dir.name.substringBefore('-') == "xml" }.orEmpty()
            .map { it.resolve("$name.xml") }
            .filter { it.isFile }
        if (files.isEmpty()) {
            throw PatchException("Trust user certificates: the network security config $reference isn't in the app. Nothing was changed.")
        }
        // trustUserCertificates refuses before it changes anything, so a refused file is saved as it was.
        files.forEach { file -> document("res/${file.parentFile.name}/${file.name}").use { trustUserCertificates(it) } }
    }
}

/** The config the manifest's application names (`@xml/u`), or a refusal when it names none. */
internal fun networkSecurityConfigReference(manifest: Document): String {
    val application = manifest.getElementsByTagName("application").item(0) as? Element
        ?: throw PatchException("Trust user certificates: TikTok's manifest has no application element.")
    return application.getAttribute(NETWORK_SECURITY_CONFIG).trim().ifEmpty {
        throw PatchException("Trust user certificates: TikTok's manifest names no network security config. Nothing was changed.")
    }
}

/**
 * Adds the user's certificates, with their pins overridden, to the trust anchors of the base
 * config and of every domain config that names its own, so a certificate authority installed in
 * Android's settings is trusted wherever the system's are. A base config without trust anchors
 * gets the system's, the platform's own default, beside the user's. Debug overrides only reach a
 * debuggable build and stay as they are. Returns how many sets of trust anchors take the user's
 * certificates now.
 */
internal fun trustUserCertificates(config: Document): Int {
    val root = config.documentElement
    if (root?.tagName != "network-security-config") {
        throw PatchException("Trust user certificates: TikTok's network security config isn't one. Nothing was changed.")
    }
    val base = root.child("base-config")
        ?: config.createElement("base-config").also { root.insertBefore(it, root.firstChild) }
    if (base.child(TRUST_ANCHORS) == null) {
        base.appendChild(config.createElement(TRUST_ANCHORS).apply { appendChild(config.certificates("system")) })
    }
    val anchorSets = (listOf(base) + root.getElementsByTagName("domain-config").elements())
        .flatMap { scope -> scope.childNodes.elements().filter { it.tagName == TRUST_ANCHORS } }
    for (anchors in anchorSets) {
        val user = anchors.childNodes.elements().firstOrNull { it.tagName == CERTIFICATES && it.getAttribute("src") == "user" }
            ?: config.certificates("user").also { anchors.appendChild(it) }
        user.setAttribute("overridePins", "true")
    }
    return anchorSets.size
}

private fun Document.certificates(source: String): Element = createElement(CERTIFICATES).apply { setAttribute("src", source) }

private fun Element.child(tag: String): Element? = childNodes.elements().firstOrNull { it.tagName == tag }
