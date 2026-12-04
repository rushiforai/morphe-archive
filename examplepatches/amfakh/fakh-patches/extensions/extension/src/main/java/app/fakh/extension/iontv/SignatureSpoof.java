/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.extension.iontv;

/**
 * Ion TV hashes its own signing certificate into the id it sends the server and into the signature of every request,
 * and checks it against two hardcoded digests at startup, so a resigned build gets no channel list.
 */
@SuppressWarnings("unused")
public final class SignatureSpoof {
    /** Ion TV's original signing certificate (DER, Base64). SHA-256 d14d3e59049e1ee4e5665cb54ee7c55a48089955e5c92ccf1e20c3d983e7429a. */
    private static final String ORIGINAL_CERT =
        "MIIDYzCCAkugAwIBAgIIFwZR6N1z3NUwDQYJKoZIhvcNAQELBQAwXzELMAkGA1UEBhMCSUQxDDAKBgNVBAgTA0RLSTEQMA4GA1UEBxMHSmFrYXJ0YTEOMAwGA1UEChMFTmVyYnkxEDAOBgNVBAsTB05lcmJ5VFYxDjAMBgNVBAMTBUlvblRWMCAXDTI2MDYyMzIwMDgwOFoYDzIwNTMxMTA4MjAwODA4WjBfMQswCQYDVQQGEwJJRDEMMAoGA1UECBMDREtJMRAwDgYDVQQHEwdKYWthcnRhMQ4wDAYDVQQKEwVOZXJieTEQMA4GA1UECxMHTmVyYnlUVjEOMAwGA1UEAxMFSW9uVFYwggEiMA0GCSqGSIb3DQEBAQUAA4IBDwAwggEKAoIBAQCfFNsL6th62EkB89lukqIHs2D8TKMq+W0cUk4D0ey1w2qsoF0UfvzI/MEpGtRGpjenoHoMXsVQkxI2O4HH/gi3gYPeOTeFdhtoUwZibxB6OgjOosMiW+WbCaQM97VpXjuk9DOBspKzB2fszBXMNATo/7+U2dtwvH7Xl260bPo3E/ySj+q40coCmxxGAJDkpXTAChiDQpKhIET/EPLuyhB5AtdaRKIIHrmoAebUjbpJCNfxfkjqXruiRexFEG8ZhMXL7PjzMf9SRf+UP0UGruXCxJoev2FgaxMHH0i44TIF59WNspq2qgfnh5KDu4DKVUinR1wtJxp/0yQnx9I40YKLAgMBAAGjITAfMB0GA1UdDgQWBBSfAE+ikdsAkjqxSjHdcZHPp27vgzANBgkqhkiG9w0BAQsFAAOCAQEANd2vxSD5q0i3MM6Jd0tVHPrjZXBTrot1K1K9bqBhgx8WgGDNNs5YCahBpw2M7ZXoB8vX/HG/Y5FSrjtGUnRLOWMarEDZJiqzL2VEgRvego/1gC09hPvzrqXaMKX/H/iwT+0zLRsitHj5Pz4daSTEwcHRkTpCL1dAFEt3afKSg8Hy45RRpZliRGAiMiM35oBAhoSZ5/gtIxPFjNBP2p1n/zidP9e9/+Lkc9MdIWbFhror1kLCmWn+3GmHvlYNfFD44czAptfKdEWpub2rctUyYg91p2MfxDIF4pQV21BtQBQxulXS+BDThTVmRSvXO2zO4IQ7KoWfxD9w5ZJsBl5yWg==";

    private SignatureSpoof() {
    }

    /** Makes the app see its original certificate. */
    public static void install() {
        app.fakh.extension.shared.SignatureSpoof.install("com.ion.tv", ORIGINAL_CERT);
    }
}
