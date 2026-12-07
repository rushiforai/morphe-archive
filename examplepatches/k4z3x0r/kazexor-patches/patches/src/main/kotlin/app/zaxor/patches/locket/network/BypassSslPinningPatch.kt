// patches/src/main/kotlin/app/zaxor/patches/locket/network/BypassSslPinningPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Opt-in user CA trust & OkHttp pinning bypass

package app.zaxor.patches.locket.network

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.util.returnEarly
import app.zaxor.patches.locket.settings.locketSettingsMenuPatch
import app.zaxor.patches.locket.shared.Constants.CATEGORY_SYSTEM_TOOLS
import app.zaxor.patches.locket.shared.Constants.COMPATIBILITY_LOCKET
import app.zaxor.patches.locket.shared.PatchFeatureId
import app.zaxor.patches.locket.shared.markFeatureAppliedInMainApplication
import com.android.tools.smali.dexlib2.AccessFlags
import org.w3c.dom.Element

private val okHttpCertificatePinnerCheckFingerprint = Fingerprint(
    definingClass = "Lokhttp3/CertificatePinner;",
    name = "b",
    parameters = listOf(
        "Ljava/lang/String;",
        "Lkotlin/jvm/functions/Function0;",
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
)

private val okHttpHostnameVerifierFingerprint = Fingerprint(
    definingClass = "Lokhttp3/internal/tls/OkHostnameVerifier;",
    name = "verify",
    parameters = listOf(
        "Ljava/lang/String;",
        "Ljavax/net/ssl/SSLSession;",
    ),
    returnType = "Z",
    accessFlags = listOf(AccessFlags.PUBLIC),
)

/**
 * Adds a `network_security_config.xml` trusting user-installed CA certificates (with
 * `overridePins="true"`) and disables OkHttp's `CertificatePinner` and `OkHostnameVerifier`
 * so debugging proxies (Burp, Charles, mitmproxy) can inspect HTTPS traffic. Opt-in (`default = false`).
 */
@Suppress("unused")
val bypassSslPinningPatch = patch(
    name = "Bypass SSL pinning",
    description = "Trusts user-installed CA certificates and disables OkHttp certificate pinning and hostname checks for HTTPS proxy inspection. [Patch-time opt-in]",
    default = false,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_SYSTEM_TOOLS)

    dependsOn(spoofFirebaseCertPatch, locketSettingsMenuPatch)

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.BYPASS_SSL_PINNING)

        document("AndroidManifest.xml").use { manifest ->
            val application = manifest.getElementsByTagName("application").item(0) as? Element
                ?: throw PatchException("AndroidManifest.xml has no <application> element.")
            application.setAttribute("android:networkSecurityConfig", "@xml/network_security_config")
        }

        resourceFile("res/xml").mkdirs()
        resourceFile("res/xml/network_security_config.xml").writeText(
            """
            <?xml version="1.0" encoding="utf-8"?>
            <network-security-config>
                <base-config cleartextTrafficPermitted="false">
                    <trust-anchors>
                        <certificates src="system" />
                        <certificates src="user" overridePins="true" />
                    </trust-anchors>
                </base-config>
            </network-security-config>
            """.trimIndent() + "\n",
        )

        okHttpCertificatePinnerCheckFingerprint.method.returnEarly()
        okHttpHostnameVerifierFingerprint.method.returnEarly(true)
    }
}
