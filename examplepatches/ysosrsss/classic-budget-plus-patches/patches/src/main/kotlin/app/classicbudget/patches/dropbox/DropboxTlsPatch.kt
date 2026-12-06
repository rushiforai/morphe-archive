package app.classicbudget.patches.dropbox

import app.classicbudget.patches.shared.Constants.COMPATIBILITY_YNAB_CLASSIC
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.string

/** Dropbox SDK SSL config: trust manager built from the bundled, outdated "/trusted-certs.raw". */
internal object BundledTrustManagerFingerprint : Fingerprint(
    returnType = "Ljavax/net/ssl/X509TrustManager;",
    parameters = listOf(),
    filters = listOf(string("/trusted-certs.raw")),
)

/** Dropbox SDK SSL config: per-socket protocol and cipher-suite setup. */
internal object SocketSetupFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Ljavax/net/ssl/SSLSocket;"),
    filters = listOf(
        methodCall(definingClass = "Ljavax/net/ssl/SSLSocket;", name = "setEnabledCipherSuites"),
        string("Socket doesn't support protocols \"TLSv1.2\", \"TLSv1.0\" or \"TLSv1\"."),
    ),
)

@Suppress("unused")
val dropboxTlsPatch = bytecodePatch(
    name = "Dropbox: modern TLS",
    description = "Lets the app connect to Dropbox on current Android: TLS 1.3 or 1.2, the phone's own " +
        "certificate store instead of the outdated bundled one, and the phone's default cipher suites. " +
        "Without it the Dropbox login and sync fail.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_YNAB_CLASSIC)
    extendWith("extensions/extension.mpe")

    execute {
        // 1. System trust store: the SDK's own a(KeyStore) helper with a null KeyStore = Android's default store.
        BundledTrustManagerFingerprint.method.apply {
            val helper = "$definingClass->a(Ljava/security/KeyStore;)Ljavax/net/ssl/X509TrustManager;"
            addInstructions(
                0,
                """
                    const/4 v0, 0x0
                    invoke-static { v0 }, $helper
                    move-result-object v0
                    return-object v0
                """,
            )
        }

        // 2. Protocols and cipher suites. The SDK enables exactly one protocol per socket (the first of
        //    TLSv1.2/TLSv1.0/TLSv1 it finds; current Android lists TLSv1 first, refused by Dropbox) and
        //    forces an outdated cipher list. The extension enables TLSv1.3 and TLSv1.2, each only if the
        //    phone supports it, and leaves cipher suites at the phone's defaults. TLS 1.3 keeps Dropbox
        //    working if it turns TLS 1.2 off; on Android < 10 the socket stays on TLS 1.2.
        //    The original body after return-void is unreachable.
        SocketSetupFingerprint.method.addInstructions(
            0,
            """
                invoke-static { p0 }, Lapp/classicbudget/extension/DropboxTls;->enableProtocols(Ljavax/net/ssl/SSLSocket;)V
                return-void
            """,
        )
    }
}
