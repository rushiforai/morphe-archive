package app.template.patches.fishingpoints.misc.signature

import app.template.patches.shared.Constants.COMPATIBILITY_FISHINGPOINTS
import app.template.patches.shared.misc.signature.spoofSignaturePatch

// The developer's own signing certificate (CN=Grega Cucnik, ST=Slovenia, C=SL; SHA-256 4e8e4f71...ca15,
// SHA-1 0e6e3acf6b52462299401dd92c76e77043c0fe42), DER as base64, read from the v2 signing block of
// the 4.8.2 base.apk (`apksigner verify --print-certs-pem`). Firebase (Auth, Remote Config,
// Installations) and the Places SDK send this certificate's SHA-1 as X-Android-Cert, computed in the
// app's dex from getPackageInfo(package, GET_SIGNATURES), and the app's keys only accept it, so a
// re-signed build loses them. The map tiles are authorised inside Google Play services, not in the
// app, so this cannot fix those ("GmsCore support" does).
internal const val FISHINGPOINTS_CERTIFICATE =
    "MIIDDzCCAfegAwIBAgIEcDUqyDANBgkqhkiG9w0BAQsFADA3MQswCQYDVQQGEwJTTDERMA8GA1UECBMIU2xvdmVuaWExFTATBgNVBAMTDEdyZWdhIEN1Y25pazAgFw0xMzA2MTgxODQ4NDRaGA8zMDEyMTAxOTE4NDg0NFowNzELMAkGA1UEBhMCU0wxETAPBgNVBAgTCFNsb3ZlbmlhMRUwEwYDVQQDEwxHcmVnYSBDdWNuaWswggEiMA0GCSqGSIb3DQEBAQUAA4IBDwAwggEKAoIBAQCAA+RQE3hcYduEQb6hZb14jH+Ezyx9iCmEcTala6dQ/WT1l2rlaDWZgt18t49H8zCpUTwZiz2DC1lRFAJTrJnpJpSubV7VtzCmS03AhreD9i1vWXpltDNrYfIYVQThtW0OkjMbVsD9VBMm95No3S0mapvfB2Sd7fKPrdF0VfVnttsKS4VkNpT1S++fQvKDMDFrrvgNu3CjmkIHvGmjB0RjNv8PrUuu3+oCLacTD9n343dAAvzGS0IkUYGfvarqjFjTUabfVCCLRmw/wxLptGb6nvT1KXBkBSO3uiFiSON5alaJf+rkPZpTOeOQJvDuYIpqdKV5G2WFT5/HSEotEdDNAgMBAAGjITAfMB0GA1UdDgQWBBSyJJlpE+/nf11mh/dxaG7NY/nSHDANBgkqhkiG9w0BAQsFAAOCAQEASifDdnN7f8KmGfZ+fW7DYOyMOnuAZuOb9i5qWBPX54bniiTbpTATDXt2r+0S+f1OQ/SAYGpi+uKTFFr9uvFu3VGzvgz42bukyUeBKWCrOXEgkMW8XTQlCCK47vLJgfn0aIirBxd0YUOE9237narjZpA9ONwhwjQ0MrvEClKkDOpbCnzKGld9KIqNU/SiVyWkrM8o2F9FjlNrEz6r3ZoEm/WeK42uOrkir845yTET4lTHq5rEk9iVXMmiqoFoArs/gBmtbuDVS9uD0YodmhmaUDmyR3YoISbCf6aa/PuC5I+euRhDGtmQTfo+5wqIybrKnBErc8CXc7Qcf6PjJD+R2Q=="

@Suppress("unused")
val spoofSignaturePatch = spoofSignaturePatch(
    fromPackageName = "com.gregacucnik.fishingpoints",
    certificateBase64 = FISHINGPOINTS_CERTIFICATE,
    compatibility = COMPATIBILITY_FISHINGPOINTS,
    default = true,
    description = "Fixes place search and other Google services in the patched app.",
)
