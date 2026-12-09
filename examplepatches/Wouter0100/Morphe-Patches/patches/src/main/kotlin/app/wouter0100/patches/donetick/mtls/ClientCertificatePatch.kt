package app.wouter0100.patches.donetick.mtls

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.util.addMethod
import app.wouter0100.patches.shared.Constants.COMPATIBILITY_DONETICK

private const val EXTENSION_CLASS = "Lapp/wouter0100/extension/mtls/ClientCertificateManager;"
private const val INIT_PROVIDER_CLASS = "app.wouter0100.extension.mtls.ClientCertificateInitProvider"

// Capacitor keeps com.getcapacitor.** in its ProGuard rules, so this name is stable.
private const val BRIDGE_WEB_VIEW_CLIENT_CLASS = "Lcom/getcapacitor/BridgeWebViewClient;"

@Suppress("unused")
val clientCertificatePatch = patch(
    name = "Client certificate (mTLS)",
    description = "Lets the app present a client certificate from the Android credential storage " +
        "when the server requires mutual TLS. Install the certificate as a 'VPN and app user certificate' " +
        "and pick it when the app asks.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DONETICK)

    extendWith("extensions/extension.mpe")

    execute {
        // 1. WebView: the default WebViewClient cancels every client certificate request.
        val bridgeWebViewClient = mutableClassDefBy(BRIDGE_WEB_VIEW_CLIENT_CLASS)
        if (bridgeWebViewClient.methods.any { it.name == "onReceivedClientCertRequest" }) {
            throw PatchException("BridgeWebViewClient already handles client certificate requests")
        }
        bridgeWebViewClient.addMethod(
            name = "onReceivedClientCertRequest",
            parameters = listOf("Landroid/webkit/WebView;", "Landroid/webkit/ClientCertRequest;"),
            smali = """
                invoke-static { p1, p2 }, $EXTENSION_CLASS->onReceivedClientCertRequest(Landroid/webkit/WebView;Landroid/webkit/ClientCertRequest;)V
                return-void
            """,
        )

        // 2. Native HttpsURLConnection (widgets): install the socket factory at process start.
        resourceXml("AndroidManifest.xml").use { manifest ->
            val packageName = manifest.root.attribute("package")
                ?: throw PatchException("Manifest has no package name")
            manifest.elements("application").first().appendChild("provider") {
                setAttribute("android:name", INIT_PROVIDER_CLASS)
                setAttribute("android:authorities", "$packageName.mtls-client-certificate-init")
                setAttribute("android:exported", "false")
                setAttribute("android:initOrder", "1000")
            }
        }
    }
}
