/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.extension.goodreads;

/**
 * The Amazon sign-in SDK refuses its API key (assets/api_key.txt) unless the app's signing certificate matches the
 * fingerprint written in it, and Firebase sends the same certificate's hash with its requests.
 */
@SuppressWarnings("unused")
public final class SignatureSpoof {
    /** Goodreads' original signing certificate (DER, Base64). MD5 02d2c6aff71ddfcea9c6c315dafe7967. */
    private static final String ORIGINAL_CERT =
        "MIICNzCCAaCgAwIBAgIETbhg7TANBgkqhkiG9w0BAQUFADBgMQswCQYDVQQGEwJVUzELMAkGA1UECBMCQ0ExFjAUBgNVBAcTDVNhbiBGcmFuY2lzY28xEjAQBgNVBAoTCUdvb2RyZWFkczEYMBYGA1UEAxMPRXR0b3JlIFBhc3F1aW5pMB4XDTExMDQyNzE4MzEwOVoXDTQxMDQxOTE4MzEwOVowYDELMAkGA1UEBhMCVVMxCzAJBgNVBAgTAkNBMRYwFAYDVQQHEw1TYW4gRnJhbmNpc2NvMRIwEAYDVQQKEwlHb29kcmVhZHMxGDAWBgNVBAMTD0V0dG9yZSBQYXNxdWluaTCBnzANBgkqhkiG9w0BAQEFAAOBjQAwgYkCgYEA1RCI4cdXh3P0H82zOGhziDJlEO1PUJ2ZLlgKbSzTKYxN63yzI1XhRoq5M82hQ4M1VgUq+cL2Im/dNjzTInjIOKwER1op0YnG8+db19pbs4lD6+akIJHKBW5VKfIZLRMgj60I4dzCZADVdPMTX9LsqSeuZsNE8exx567Wme9tiRMCAwEAATANBgkqhkiG9w0BAQUFAAOBgQAZo+cZkwszGO6EPTLZTof1JzmX52jZ2n4sPTNRlpRwLwR3tecw71e5n4uuPbJyc/qNpJDfRevlcFnfvCMlF2VetXmn4Ayv4kNcXZz/7l0dMSyHmUM7qnCirMYZAGNs7A6dwpHVOQQekKcp5SRkCJooC7TyZx/+bNm1YZ+VDnVMlg==";

    private SignatureSpoof() {
    }

    /** Makes the app see its original certificate. */
    public static void install() {
        app.fakh.extension.shared.SignatureSpoof.install("com.goodreads", ORIGINAL_CERT);
    }
}
