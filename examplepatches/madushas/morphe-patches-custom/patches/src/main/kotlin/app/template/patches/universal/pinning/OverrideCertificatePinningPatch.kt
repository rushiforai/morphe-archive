package app.template.patches.universal.pinning


import app.template.patches.shared.patchLog
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.decode
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import org.w3c.dom.Document
import org.w3c.dom.Element



/*
 * Adapted from kveld's universal patch set (morphe community patches, GPLv3) —
 * `universal/UniversalOverrideCertificatePinningPatch.kt`, itself written for the
 * ReVanced/Morphe universal-patch idiom. Re-implemented against this repo's resource
 * helpers; behaviour and intent kept.
 */

private const val MANIFEST = "AndroidManifest.xml"
private const val DEFAULT_NSC_NAME = "network_security_config"
private val XML_REF = Regex("""^@?\+?(?:[a-zA-Z0-9_.]+:)?xml/([a-zA-Z0-9_]+)$""")

private const val DEFAULT_NSC = """<?xml version="1.0" encoding="utf-8"?>
<network-security-config>
    <base-config>
        <trust-anchors>
            <certificates src="system" />
            <certificates src="user" overridePins="true" />
        </trust-anchors>
    </base-config>
    <debug-overrides>
        <trust-anchors>
            <certificates src="system" />
            <certificates src="user" overridePins="true" />
        </trust-anchors>
    </debug-overrides>
</network-security-config>
"""

/**
 * Trusts user-installed certificate authorities and disables declarative pin enforcement.
 *
 * Each `<base-config>`, `<domain-config>`, and `<debug-overrides>` gets system and user trust
 * anchors. Every user certificate carries `overridePins="true"`; the attribute belongs on the
 * certificate, not on `<pin-set>`. Existing anchors are retained and repeated runs add no copies.
 * If the app has no network security config, one is created and linked from the manifest.
 *
 * Scope: this only covers declarative Network Security Config behavior. Pin code that compares
 * certificates itself (OkHttp `CertificatePinner`, `RNSslPinningModule`, …) needs a bytecode patch.
 */
@Suppress("unused")
val universalOverrideCertificatePinningPatch = patch(
    name = "Override certificate pinning",
    description = "Trusts user-installed certificate authorities and disables declarative " +
        "pin-set enforcement, so a debugging proxy can intercept HTTPS traffic. Covers " +
        "network-security-config pinning only; in-code pinning (e.g. OkHttp CertificatePinner) " +
        "needs its own patch. Normal TLS validation is otherwise unchanged.",
    default = false,
) {
    category("Security")

    execute {
        val nscRef = readNetworkSecurityConfigRef()
        val resourceName = if (nscRef == null) {
            DEFAULT_NSC_NAME
        } else {
            XML_REF.matchEntire(nscRef)?.groupValues?.get(1)
                ?: throw PatchException("Override certificate pinning: unrecognised NSC reference '$nscRef'.")
        }

        decode("res/xml*")
        var created = false
        if (nscRef == null) {
            document(MANIFEST).use { doc ->
                val app = doc.getElementsByTagName("application").item(0) as? Element
                    ?: throw PatchException("Override certificate pinning: manifest has no application element.")
                app.setAttribute("android:networkSecurityConfig", "@xml/$DEFAULT_NSC_NAME")
            }
            val target = resourceFile("res/xml/$DEFAULT_NSC_NAME.xml", true)
            target.parentFile.mkdirs()
            target.writeText(DEFAULT_NSC)
            created = true
        }

        val candidates = listOf(
            "res/xml/$resourceName.xml",
            "res/xml-v31/$resourceName.xml",
        ).filter { resourceFile(it, true).exists() }
        if (candidates.isEmpty()) {
            throw PatchException("Override certificate pinning: '@xml/$resourceName' was not found under res/xml*.")
        }

        var sections = 0
        var enabled = 0
        var added = if (created) 1 else 0
        candidates.forEach { path ->
            document(path).use { doc ->
                val result = applyUserCaTrust(doc)
                sections += result.sections
                enabled += result.enabled
            }
        }

        patchLog(
            "Override certificate pinning: '@xml/$resourceName' — " +
                "$sections config section(s) found; trust updated in $enabled, " +
                "already satisfied in ${sections - enabled}; config files created: $added.",
        )
    }
}

private fun readNetworkSecurityConfigRef(): String? {
    var ref: String? = null
    document(MANIFEST).use { doc ->
        val app = doc.getElementsByTagName("application").item(0) as? Element ?: return@use
        val value = app.getAttribute("android:networkSecurityConfig")
        if (value.isNotEmpty() && value != "@null") ref = value
    }
    return ref
}

internal data class TrustResult(val sections: Int, val enabled: Int)

/** Apply user-CA trust and pin overrides to every applicable config section, idempotently. */
internal fun applyUserCaTrust(doc: Document): TrustResult {
    var sections = 0
    var enabled = 0
    for (tag in listOf("base-config", "domain-config", "debug-overrides")) {
        val nodes = doc.getElementsByTagName(tag)
        for (i in 0 until nodes.length) {
            val section = nodes.item(i) as? Element ?: continue
            sections++
            if (section.ensureTrustAnchors(doc)) enabled++
        }
    }

    if (sections == 0) {
        val base = doc.createElement("base-config")
        doc.documentElement.appendChild(base)
        base.ensureTrustAnchors(doc)
        sections = 1
        enabled = 1
    }

    return TrustResult(sections, enabled)
}

/** Keep normal system validation while allowing a user CA to override declarative pins. */
private fun Element.ensureTrustAnchors(doc: Document): Boolean {
    var changed = ensureCertificate(doc, "system")
    changed = ensureCertificate(doc, "user") || changed
    return changed
}

/** Ensure one certificate of [source] exists; all user certificates get the pin override. */
private fun Element.ensureCertificate(doc: Document, source: String): Boolean {
    val anchors = getElementsByTagName("trust-anchors").item(0) as? Element
        ?: doc.createElement("trust-anchors").also { appendChild(it) }
    val certificates = anchors.getElementsByTagName("certificates")
    var found = false
    var changed = false
    for (i in 0 until certificates.length) {
        val certificate = certificates.item(i) as? Element ?: continue
        if (certificate.getAttribute("src") != source) continue
        found = true
        if (source == "user" && certificate.getAttribute("overridePins") != "true") {
            certificate.setAttribute("overridePins", "true")
            changed = true
        }
    }
    if (!found) {
        anchors.appendChild(doc.createElement("certificates").apply {
            setAttribute("src", source)
            if (source == "user") setAttribute("overridePins", "true")
        })
        changed = true
    }
    return changed
}
