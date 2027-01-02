package me.toidicakhia.patches.wifimap

import app.morphe.patcher.Fingerprint

/**
 * The signing-certificate check in the DexProtector-generated application
 * stub. It hashes the package's first signature with SHA-256 and throws
 * "Certificate mismatch" from attachBaseContext() when the hash differs,
 * which is always the case for a repacked APK.
 *
 * The method name is obfuscated and can move between builds, so the
 * fingerprint deliberately matches on the class, the empty signature and the
 * error string instead of on the name.
 */
internal object CertificateCheckFingerprint : Fingerprint(
    definingClass = "Lio/wifimap/wifimap/ProtectedWiFiMapApplication;",
    parameters = emptyList(),
    returnType = "V",
    strings = listOf("Certificate mismatch. Expecting sha256[")
)

/**
 * OkHttp `CertificatePinner` keeps a map of host name to certificate pins.
 * The `List` overload receives the verified chain straight from
 * `RealConnection`, while the `Function0` one lazily builds the chain and
 * receives the same pins; every other overload delegates to one of them.
 */
private fun certificatePinnerCheck(owner: String) = Fingerprint(
    definingClass = "${owner}CertificatePinner;",
    name = "check",
    returnType = "V",
    parameters = listOf(
        "Ljava/lang/String;",
        "Ljava/util/List;",
    ),
)

private fun certificatePinnerCheckOkHttp(owner: String) = Fingerprint(
    definingClass = "${owner}CertificatePinner;",
    name = "check\$okhttp",
    returnType = "V",
    parameters = listOf(
        "Ljava/lang/String;",
        "Lkotlin/jvm/functions/Function0;",
    ),
)

/**
 * Default host name verifier of OkHttp. `RealConnection` calls the
 * `X509Certificate` overload directly with the leaf certificate, the
 * `SSLSession` one is the public `HostnameVerifier` implementation.
 */
private fun hostnameVerifierCertificate(owner: String) = Fingerprint(
    definingClass = "${owner}internal/tls/OkHostnameVerifier;",
    name = "verify",
    returnType = "Z",
    parameters = listOf(
        "Ljava/lang/String;",
        "Ljava/security/cert/X509Certificate;",
    ),
)

private fun hostnameVerifierSession(owner: String) = Fingerprint(
    definingClass = "${owner}internal/tls/OkHostnameVerifier;",
    name = "verify",
    returnType = "Z",
    parameters = listOf(
        "Ljava/lang/String;",
        "Ljavax/net/ssl/SSLSession;",
    ),
)

private const val OKHTTP = "Lokhttp3/"
private const val APPLOVIN_OKHTTP = "Lcom/applovin/shadow/okhttp3/"
private const val SQUAREUP_OKHTTP = "Lcom/squareup/okhttp/"

internal val OkHttpCertificatePinnerCheckFingerprint = certificatePinnerCheck(OKHTTP)

internal val OkHttpCertificatePinnerCheckOkHttpFingerprint = certificatePinnerCheckOkHttp(OKHTTP)

internal val OkHttpHostnameVerifierCertificateFingerprint = hostnameVerifierCertificate(OKHTTP)

internal val OkHttpHostnameVerifierSessionFingerprint = hostnameVerifierSession(OKHTTP)

internal val ApplovinCertificatePinnerCheckFingerprint =
    certificatePinnerCheck(APPLOVIN_OKHTTP)

internal val ApplovinCertificatePinnerCheckOkHttpFingerprint =
    certificatePinnerCheckOkHttp(APPLOVIN_OKHTTP)

internal val ApplovinHostnameVerifierCertificateFingerprint =
    hostnameVerifierCertificate(APPLOVIN_OKHTTP)

internal val ApplovinHostnameVerifierSessionFingerprint =
    hostnameVerifierSession(APPLOVIN_OKHTTP)

internal val SquareupCertificatePinnerCheckFingerprint =
    certificatePinnerCheck(SQUAREUP_OKHTTP)

internal val SquareupHostnameVerifierCertificateFingerprint =
    hostnameVerifierCertificate(SQUAREUP_OKHTTP)

internal val SquareupHostnameVerifierSessionFingerprint =
    hostnameVerifierSession(SQUAREUP_OKHTTP)
