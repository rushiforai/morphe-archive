package me.toidicakhia.patches.cloudflare.warp

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.returnEarly
import me.toidicakhia.patches.shared.Constants.WARP_COMPATIBILITY
import me.toidicakhia.patches.util.addUserTrustAnchors
import org.w3c.dom.Element

private const val PATCH = "Disable SSL pinning"
private const val ANDROID_MANIFEST = "AndroidManifest.xml"
private const val NETWORK_SECURITY_CONFIG_NAME = "network_security_config"
private const val NETWORK_SECURITY_CONFIG_PATH = "res/xml/$NETWORK_SECURITY_CONFIG_NAME.xml"

private val warpTrustUserCertificatesPatch = resourcePatch(
    description = "Trust user-added certificates"
) {
    execute {
        var configPath: String? = null
        var cleartextPermitted = false

        document(ANDROID_MANIFEST).use { manifest ->
            val application = manifest.getElementsByTagName("application").item(0) as? Element
                ?: throw PatchException("$PATCH: $ANDROID_MANIFEST has no application element")
            cleartextPermitted = application.getAttribute("android:usesCleartextTraffic") == "true"

            val existingAttr = application.getAttribute("android:networkSecurityConfig").trim()
            if (existingAttr.startsWith("@xml/")) {
                val existingPath = "res/xml/${existingAttr.removePrefix("@xml/")}.xml"
                if (get(existingPath).exists()) {
                    configPath = existingPath
                }
            }
            if (configPath == null) {
                application.setAttribute("android:networkSecurityConfig", "@xml/$NETWORK_SECURITY_CONFIG_NAME")
            }
        }

        val targetPath = configPath ?: NETWORK_SECURITY_CONFIG_PATH
        val targetFile = get(targetPath)
        if (targetFile.exists()) {
            document(targetPath).use { config ->
                config.addUserTrustAnchors(createIfMissing = true)
            }
        } else {
            targetFile.parentFile?.mkdirs()
            targetFile.writeText(
                """
                <?xml version="1.0" encoding="utf-8"?>
                <network-security-config>
                    <base-config cleartextTrafficPermitted="$cleartextPermitted">
                        <trust-anchors>
                            <certificates src="system" />
                            <certificates src="user" overridePins="true" />
                        </trust-anchors>
                    </base-config>
                </network-security-config>
                """.trimIndent() + "\n"
            )
        }
    }
}

@Suppress("unused")
val disableSslPinningPatch = bytecodePatch(
    name = PATCH,
    description = "Bypasses OkHttp certificate pinning for TLS inspection.",
    default = false
) {
    compatibleWith(WARP_COMPATIBILITY)
    dependsOn(warpTrustUserCertificatesPatch)

    execute {
        var patched = false
        for (fingerprint in listOf(
            WarpCertificatePinnerCheckFingerprint,
            WarpCertificatePinnerCheckOkHttpFingerprint,
        )) {
            val method = fingerprint.methodOrNull ?: continue
            method.returnEarly()
            patched = true
        }
        if (!patched) {
            throw PatchException("$PATCH: neither OkHttp CertificatePinner.check nor check\$okhttp matched")
        }
    }
}
