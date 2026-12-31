package app.wouter0100.patches.dawarich.mtls

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.util.addMethod
import app.wouter0100.patches.shared.Constants.COMPATIBILITY_DAWARICH

private const val EXTENSION_CLASS = "Lapp/wouter0100/extension/mtls/ClientCertificateManager;"
private const val INIT_PROVIDER_CLASS = "app.wouter0100.extension.mtls.ClientCertificateInitProvider"

@Suppress("unused")
val clientCertificatePatch = patch(
    name = "Client certificate (mTLS)",
    description = "Lets the app present a client certificate from the Android credential storage " +
        "when the server requires mutual TLS. Install the certificate as a 'VPN and app user certificate' " +
        "and pick it when the app asks.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_DAWARICH)

    // The patched app is signed with another key, so the Play license check would close it.
    dependsOn(disablePlayLicenseCheckPatch)

    extendWith("extensions/extension.mpe")

    execute {
        // 1. OkHttp: all API traffic (React Native fetch, the background UploadWorker, MapLibre, Glide)
        //    uses OkHttp clients that get their socket factory from Platform.newSslSocketFactory.
        //    Replace that method, and any override in a Platform subclass (such as the Conscrypt one).
        val newSslSocketFactory = OkHttpPlatformNewSslSocketFactoryFingerprint.originalMethod
        val parameterTypes = newSslSocketFactory.parameterTypes.map { it.toString() }
        val platformTypes = mutableSetOf(newSslSocketFactory.definingClass)
        do {
            val before = platformTypes.size
            classDefForEach { classDef ->
                val superclass = classDef.superclass
                if (superclass != null && superclass in platformTypes) platformTypes += classDef.type
            }
        } while (platformTypes.size != before)

        platformTypes.forEach { type ->
            mutableClassDefBy(type).methods.filter { method ->
                method.name == newSslSocketFactory.name &&
                    method.returnType == newSslSocketFactory.returnType &&
                    method.parameterTypes.map { it.toString() } == parameterTypes &&
                    method.implementation != null
            }.forEach { method ->
                method.addInstructions(
                    0,
                    """
                        invoke-static { p1 }, $EXTENSION_CLASS->createSslSocketFactory(Ljavax/net/ssl/X509TrustManager;)Ljavax/net/ssl/SSLSocketFactory;
                        move-result-object p1
                        return-object p1
                    """,
                )
            }
        }

        // 2. WebView (react-native-webview): the default WebViewClient cancels every client certificate request.
        val webViewClient = ReactNativeWebViewClientFingerprint.classDef
        if (webViewClient.methods.any { it.name == "onReceivedClientCertRequest" }) {
            throw PatchException("The WebViewClient already handles client certificate requests")
        }
        webViewClient.addMethod(
            name = "onReceivedClientCertRequest",
            parameters = listOf("Landroid/webkit/WebView;", "Landroid/webkit/ClientCertRequest;"),
            smali = """
                invoke-static { p1, p2 }, $EXTENSION_CLASS->onReceivedClientCertRequest(Landroid/webkit/WebView;Landroid/webkit/ClientCertRequest;)V
                return-void
            """,
        )

        // 3. OkHttp never asks for a certificate, so let the user pick one when the app opens.
        MainActivityOnCreateFingerprint.method.addInstructions(
            0,
            "invoke-static { p0 }, $EXTENSION_CLASS->promptIfNeeded(Landroid/app/Activity;)V",
        )

        // 4. Native HttpsURLConnection (Fresco image loading): install the socket factory at process start.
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
