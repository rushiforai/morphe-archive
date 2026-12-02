/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.extension.dodo;

/**
 * DoDo signs its API requests (SignInterceptor -> SignManager) with the app's own signing certificate, and the server
 * keys the encrypted song payload to it; a resigned APK sends the wrong certificate, so the downloaded song fails to
 * decrypt (TestJni.o2 returns null) and playback hangs on "loading". This has nothing to do with premium: every song is
 * affected.
 */
@SuppressWarnings("unused")
public final class SignatureSpoof {
    /** DoDo's original Play App Signing certificate (DER, Base64). SHA-1 7dd6724c683c33fbe5cb0d3332d4e5204a938c14. */
    private static final String ORIGINAL_CERT =
        "MIIFiDCCA3CgAwIBAgIUeR97XEfY5LlSFHRQa+DM8ywVtOcwDQYJKoZIhvcNAQELBQAwdDELMAkGA1UEBhMCVVMxEzARBgNVBAgTCkNhbGlmb3JuaWExFjAUBgNVBAcTDU1vdW50YWluIFZpZXcxFDASBgNVBAoTC0dvb2dsZSBJbmMuMRAwDgYDVQQLEwdBbmRyb2lkMRAwDgYDVQQDEwdBbmRyb2lkMCAXDTIzMTEwNDEwMTg1N1oYDzIwNTMxMTA0MTAxODU3WjB0MQswCQYDVQQGEwJVUzETMBEGA1UECBMKQ2FsaWZvcm5pYTEWMBQGA1UEBxMNTW91bnRhaW4gVmlldzEUMBIGA1UEChMLR29vZ2xlIEluYy4xEDAOBgNVBAsTB0FuZHJvaWQxEDAOBgNVBAMTB0FuZHJvaWQwggIiMA0GCSqGSIb3DQEBAQUAA4ICDwAwggIKAoICAQCip9Gxyw6Md8BB3rguThyRk5nCrzXV68teol9gBfm/yVZAmiMC97ThIo7NzaFKlXZptddiKohx7pcIIrkK5hMuOo/8kx8DbUybUvTvWeWyFC4ncB5S9TK8mG3cOWtSLH8gvaFt3WJBZqq4HAQnUG0CRKdmm+1jfLB37qkohsB4V/zgDC8Hn3LEP1FFIB4kpKeuYRMbmmLpzpliPWL+wuCO9EaLe/GPqkHHXzStwVbDzI77R00Ssw1rKtgrpNi1/8LMkVZy1yxXioubpkapp0el5q6hvP9Ig6HfQfB1fgm7Q2rYwbtG990OGYiR5n1BNmbJqy00LUeFVcX1Ub+TE4bfqSDZ01C3JjH+DbFWplfAjh1paAsfBmjA05xC+3YJgEa+mcoUMdz5ZHkyWovcUsB84lFh5FOnYTPWFtIbZ0j78arBt87Ymw1T54y0RLfvlzkNKNarkZldZRYefa5/z4zE4cF+jWIA/OSIgeg6atvpgfqKp/Izt6D32wFjQNmMAPJ7d45Ia3ErP5qrOsVUkr45TdzqAVk0T2PtpGf4uoMPM6SfAi8/BlkrvaeVeTfxj1gdmHgDNz3LXMG4NEyoNQbgUJGTA28IFv6pPoL1oVg/h/S1wLrTgaxZcbKGBj4Z+ohjE1QRKDTf3MqI4EmLkxaDYHSGh6vDDNPYymnJkjZakQIDAQABoxAwDjAMBgNVHRMEBTADAQH/MA0GCSqGSIb3DQEBCwUAA4ICAQAvR5XlK+egKmxYJzK+CMjrS5cFA3gLESibfHv0wlLGfx+MuD0XXVNvDLP1rEuBbyow2Hz5/bR42R9X55qfGn8eREAZyRSzg00w/7UA/7oNxdH5g5L2u78fX2gq+GHe7TfWFunmVwdTfAd0Rf+3uvyCSproTn/h7qFIXC1peHZPX+vruTCRhs46eVLW/eQ37OEJDDx5FHfOekiA7ZeqgQUxCYSIyyNUL69ekGpekSQjkF71+NBILiF5iO/zk1oxiDF+tylPgcCiJPr0gSKb5sKVH3Dgt0WyUVHFOv+MXHNAL/CFkb49Y3QL+NLJbP/7ctL2IeerDJVPeA1RdS61NNSqP9235rCAK6QLOdVC4B3ov4TdJD7zYxJLu32ANA70MBlCm6BFrdx/GKctkMDguzT+NgFEcmXCGtBZRKwlpNfxZRdnAqzZuznCHRASykTZ3QgYAkXcGnya3L5/hTgMDhtiuZgsEXsQS2h0n+X+K5c2iyJDb0uCIQ70kZEgyU+dKGBfMNxaLBk6N42RCpkhM5HQWrpFJJ1/mwj+iLle4Fe3yNQ+PWVAsZrQxOWlgTJbVbZZExZTDQCCbov5BG/067WLeyYVmqrtyJm7ZU/hfTdMLxxatXY1/vHsxYdS1X9GfbKixeB0IUK3OZ9T/zD+CxVNOL1eBsh2AkYPFTgh877ing==";

    private SignatureSpoof() {
    }

    /** Makes the app see its original certificate. */
    public static void install() {
        app.fakh.extension.shared.SignatureSpoof.install("com.dundunstudio.autoplay", ORIGINAL_CERT);
    }
}
