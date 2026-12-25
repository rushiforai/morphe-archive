package app.template.patches.ncellapp.integrity

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.string

/*
 * The React Native pinning module parses the JS pin map into an OkHttp
 * CertificatePinner here. Anchoring on the parser's literals keeps the match
 * stable if the obfuscated OkHttp builder type is renamed.
 */
object SslPublicKeyPinningInitFingerprint : Fingerprint(
    definingClass = "Lcom/sslpublickeypinning/SslPublicKeyPinningModule;",
    name = "initializeCertificatePinner",
    returnType = "V",
    parameters = listOf("Lcom/facebook/react/bridge/ReadableMap;"),
    filters = listOf(
        string("expirationDate"),
        string("Ignoring pinning configuration for "),
    ),
)