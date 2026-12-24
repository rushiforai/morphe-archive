package fr.josselinonduty.snapchat.ssl

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import fr.josselinonduty.snapchat.META_PREFIX
import fr.josselinonduty.snapchat.SNAPCHAT
import fr.josselinonduty.snapchat.addManifestMeta
import fr.josselinonduty.snapchat.snapTweaksCorePatch

// Snapchat 14.33.1.0 TLS pinning lives in two places (verified in the decompiled sources):
//  * Native Cronet: libclient.so reads the Djinni record fields "mCertPins" and
//    "mDisableSslCertValidationForTesting" through JNI (field-name strings are present in the
//    .so). CronetConfig.<init>(String, CertPins, String, long, boolean, boolean, boolean, Double)
//    stores p2 -> mCertPins and p7 -> mDisableSslCertValidationForTesting. Nulling p2 removes the
//    pins while system-CA validation keeps running. Do NOT force p7=true: on 14.37.0.56 that
//    makes every Spotlight/media upload stall at 0% (posts never finish uploading).
//  * Java OkHttp: Lfub is OkHttp's CertificatePinner; a(String, Function0) checks the peer chain
//    against the pins parsed by Lox11 from the pin map. Making it a no-op disables Java pinning.
//  * Platform TLS: the manifest's network-security-config (resource 0x7f16008e -> res/8GD.xml)
//    only trusts "system" anchors in base-config; adding "user" lets a user-installed mitmproxy /
//    Burp CA be trusted by the platform TrustManager used by OkHttp / HttpsURLConnection.
object CronetConfigCtorFingerprint : Fingerprint(
    name = "<init>",
    returnType = "V",
    parameters = listOf(
        "Ljava/lang/String;",
        "Lcom/snapchat/client/network_types/CertPins;",
        "Ljava/lang/String;",
        "J",
        "Z",
        "Z",
        "Z",
        "Ljava/lang/Double;",
    ),
    custom = { _, classDef -> classDef.type == "Lcom/snapchat/client/network_types/CronetConfig;" },
)

object OkHttpCertPinnerFingerprint : Fingerprint(
    name = "a",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Lkotlin/jvm/functions/Function0;"),
    // 14.33.1.0: Lfub; 14.37.0.56: Lxrc; (OkHttp CertificatePinner.check shape unchanged).
    custom = { _, classDef -> classDef.type == "Lfub;" || classDef.type == "Lxrc;" },
)

// Obfuscated resource file for network_security_config. The patcher's decoded workspace names
// resource files by type + resource id:
//   14.33.1.0: res/xml/xml_0x7f16008e.xml
//   14.37.0.56: res/xml/xml_0x7f16008d.xml
// Resolve from AndroidManifest's android:networkSecurityConfig when possible, with both pinned
// ids as fallbacks.
private val NETWORK_SECURITY_CONFIGS = listOf(
    "res/xml/xml_0x7f16008d.xml",
    "res/xml/xml_0x7f16008e.xml",
)

val disableSslPinningPatch = patch(
    name = "Disable SSL pinning",
    description = "Safe: Disables Snapchat's certificate pinning so a user-installed proxy CA (mitmproxy, " +
        "Burp, HTTP Toolkit) can decrypt traffic: native Cronet gets no CertPins while certificate " +
        "validation stays enabled (forcing Cronet's 'disable SSL cert validation for testing' flag " +
        "stalls Spotlight/media uploads), OkHttp CertificatePinner.check becomes a no-op, and " +
        "network_security_config trusts user certificates in base-config.",
    default = true,
) {
    compatibleWith(SNAPCHAT)
    dependsOn(snapTweaksCorePatch)

    execute {
        // 1. Native Cronet config: mCertPins = null only. Leave p7 (mDisableSslCertValidationForTesting)
        //    as shipped; forcing it true stalls Spotlight/media uploads at 0% on 14.37.0.56.
        //    The constructor has no local registers; p2 is a parameter register.
        CronetConfigCtorFingerprint.method.addInstructions(
            0,
            """
                const/4 p2, 0x0
            """,
        )

        // 2. OkHttp CertificatePinner.check(String, Function0) -> return immediately.
        OkHttpCertPinnerFingerprint.method.addInstructions(0, "return-void")

        // 3. Trust user-installed CA certificates in the base network security config.
        val candidates = LinkedHashSet<String>(NETWORK_SECURITY_CONFIGS)
        try {
            resourceXml("AndroidManifest.xml").use { manifest ->
                val raw = manifest.root.children("application").firstOrNull()
                    ?.attribute("android:networkSecurityConfig") ?: ""
                val id = when {
                    raw.startsWith("@0x") -> raw.substring(1).toLongOrNull(16)
                    raw.startsWith("@") -> raw.substring(1).toLongOrNull()
                    else -> raw.toLongOrNull()
                }
                if (id != null) {
                    candidates.add("res/xml/xml_0x" + java.lang.Long.toHexString(id) + ".xml")
                }
            }
        } catch (t: Throwable) {
            println("ChapChap SSL: manifest networkSecurityConfig lookup skipped: " + t.message)
        }
        var patchedConfig = false
        for (path in candidates) {
            try {
                resourceXml(path).use { xml ->
                    val base = xml.root.children("base-config").firstOrNull() ?: return@use
                    val anchors = base.children("trust-anchors").firstOrNull()
                        ?: base.appendChild("trust-anchors") {}
                    if (anchors.children("certificates").none { it.attribute("src") == "user" }) {
                        anchors.appendChild("certificates") {
                            setAttribute("src", "user")
                        }
                    }
                    patchedConfig = true
                }
                if (patchedConfig) break
            } catch (t: Throwable) {
            }
        }
        if (!patchedConfig) error("network_security_config base-config not found in " + candidates)

        addManifestMeta(META_PREFIX + "ssl")
    }
}
