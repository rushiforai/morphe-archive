package app.template.patches.mydialog.security

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.template.patches.mydialog.isRebuiltNative
import app.template.patches.shared.Constants.MYDIALOG_COMPATIBILITY
import app.template.patches.shared.Constants.MYDIALOG_COMPATIBILITY_PROD
import app.template.patches.shared.returnEarly
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

/**
 * MyDialog pins server certificates in TWO independent layers:
 *
 * 1. **OkHttp layer** — every ajaxCall client. 18.6.5: `CustomCertificatePinner`
 *    runs an `EnhancedTrustManager` with three baked-in sha256 pins. 18.7.0: that
 *    class is gone; the pins live inside `RNSslPinningModule.fetch` — the JS
 *    `sslPinning` option builds a TrustManager from bundled `.cer` assets unless
 *    the request's `disableAllSecurity` flag is set.
 * 2. **Platform layer** — `res/xml/network_security_config.xml` carries a
 *    `<pin-set>` for the dialog.lk domains, enforced by the OS itself, and does
 *    not trust user-installed CAs (targetSdk 30+ default).
 *
 * This patch removes both: the resource half drops every pin-set and trusts
 * user CAs; the bytecode half routes every ajaxCall into the SDK's own
 * `disableAllSecurity` client (18.7.0 — forced by pinning the two branch
 * decisions to true) or skips the OkHttp pin comparison (18.6.5). Normal TLS
 * validation stays intact — only pinning dies, so a MITM proxy with a user CA
 * works and regular browsing is unaffected.
 */
private val securityConfigPatch = resourcePatch {
    execute {
        document("res/xml/network_security_config.xml").use { doc ->
            val root = doc.documentElement

            // Drop every <pin-set> element (platform-enforced pins).
            val pinSets = doc.getElementsByTagName("pin-set")
            while (pinSets.length > 0) {
                val n = pinSets.item(0)
                n.parentNode.removeChild(n)
            }

            // Drop any existing <base-config> (there must be at most one).
            val oldBases = doc.getElementsByTagName("base-config")
            while (oldBases.length > 0) {
                val n = oldBases.item(0)
                n.parentNode.removeChild(n)
            }

            // Base config: trust system + user CAs. The NSC schema requires
            // <base-config> to precede every <domain-config> — appending it
            // made the whole file unparseable (app crashed at instantiation:
            // "Failed to parse XML configuration from network_security_config").
            val base = doc.createElement("base-config")
            val cleartext = doc.createAttribute("cleartextTrafficPermitted")
            cleartext.value = "false"
            base.setAttributeNode(cleartext)
            for (src in listOf("system", "user")) {
                val certs = doc.createElement("certificates")
                val a = doc.createAttribute("src")
                a.value = src
                certs.setAttributeNode(a)
                base.appendChild(certs)
            }
            root.insertBefore(base, root.firstChild)
        }
    }
}

@Suppress("unused")
val myDialogDisableSslPinningPatch = bytecodePatch(
    name = "Disable SSL pinning",
    description = "Removes certificate pinning at both layers (OkHttp pin comparison " +
        "and the platform network-security-config pin-set) and trusts user-installed " +
        "CAs, so HTTPS traffic can be inspected with a MITM proxy. Normal TLS " +
        "validation stays intact.",
    default = true,
) {
    category("Security")
    compatibleWith(MYDIALOG_COMPATIBILITY, MYDIALOG_COMPATIBILITY_PROD)

    dependsOn(securityConfigPatch)

    execute {
        if (isRebuiltNative()) {
            // 18.7.0: force the disableAllSecurity branch in RNSslPinningModule.fetch.
            val cls = mutableClassDefBy(SSL_FETCH_CLASS)
            val fetch = cls.methods.first {
                it.name == SSL_FETCH_METHOD &&
                    it.parameterTypes == listOf(
                        "Ljava/lang/String;",
                        "Lcom/facebook/react/bridge/ReadableMap;",
                        "Lcom/facebook/react/bridge/Callback;",
                    )
            }
            val (hasKey, getBool) = findSslPinningBranch(fetch)

            // Force hasKey("disableAllSecurity") -> true.
            val hk = fetch.implementation!!.instructions.elementAt(hasKey + 1) as OneRegisterInstruction
            fetch.replaceInstruction(hasKey + 1, "const/4 v${hk.registerA}, 0x1")

            // Force getBoolean("disableAllSecurity") -> true.
            val gb = fetch.implementation!!.instructions.elementAt(getBool + 1) as OneRegisterInstruction
            fetch.replaceInstruction(getBool + 1, "const/4 v${gb.registerA}, 0x1")
        } else {
            // 18.6.5: the pin comparison itself.
            CertificatePinCheck.method.returnEarly()
        }
    }
}
