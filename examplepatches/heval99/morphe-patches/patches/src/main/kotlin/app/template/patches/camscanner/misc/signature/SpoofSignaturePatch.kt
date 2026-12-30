package app.template.patches.camscanner.misc.signature

import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.camscanner.misc.installer.spoofInstallSourcePatch
import app.template.patches.shared.Constants.COMPATIBILITY_CAMSCANNER
import app.template.patches.shared.misc.signature.spoofSignaturePatch

// The original signing certificate (CN=IntSig, OU=IntSig Information Co.,Ltd, O=www.intsig.com,
// SHA-256 7fb4c4f7...a23f, SHA-1 3573b53feb45b6bc34f56abcae5584c0071df854, the same certificate
// GmsCore support spoofs), DER as base64, read from META-INF/BNDLTOOL.RSA, the original base
// split's v1 signature that the merged 7.30.5 APK still carries (the merged APK has no valid
// signing block, the certificate is intact).
// Issue #228: in a re-signed build scanning a photo loops and then errors, and cropping fails; a
// user reports another bundle works. That working Doom build applies Spoof app signature and
// Spoof install source. CamScanner hashes its own signature in AppHelper (getPackageInfo ->
// PackageInfo.signatures) and reads the installer in IntentUtil, so both are spoofed here.
// libnative-encrypt.so also reads the signature (Magic Pro request), so CsApplication spoofs
// PackageInfo.CREATOR too; libscannercs.so (edge detection) is untested.
// On by default because it targets core scanning.
internal const val CAMSCANNER_CERTIFICATE =
    "MIICfzCCAeigAwIBAgIES0U8+jANBgkqhkiG9w0BAQUFADCBgjELMAkGA1UEBhMCQ04xETAPBgNVBAgTCFNoYW5naGFpMREwDwYDVQQHEwhTaGFuZ2hhaTEXMBUGA1UEChMOd3d3LmludHNpZy5jb20xIzAhBgNVBAsTGkludFNpZyBJbmZvcm1hdGlvbiBDby4sTHRkMQ8wDQYDVQQDEwZJbnRTaWcwIBcNMTAwMTA3MDE0NjM0WhgPMjA2NDEwMTAwMTQ2MzRaMIGCMQswCQYDVQQGEwJDTjERMA8GA1UECBMIU2hhbmdoYWkxETAPBgNVBAcTCFNoYW5naGFpMRcwFQYDVQQKEw53d3cuaW50c2lnLmNvbTEjMCEGA1UECxMaSW50U2lnIEluZm9ybWF0aW9uIENvLixMdGQxDzANBgNVBAMTBkludFNpZzCBnzANBgkqhkiG9w0BAQEFAAOBjQAwgYkCgYEAvMgvr/2fG+XEeiox6XS+J2SvYGc+PcdSr0IyqbwIh9euwBgDjU6isu3dfFCM3HWGVuByAqwJCH9RdwS8fxRC8iSutzzbw77LTYETQzStcO2iUKXT5z9jicOhGarSceD3kuHZO8dcvZX7eko8tBP6AeDBhRF4KSdnemlH5DlWB7cCAwEAATANBgkqhkiG9w0BAQUFAAOBgQAqSIlyOic1J7DkoF7A/UPDByPA5a+3yawIkLT7TEVpdGJoVwmpa1GgWG2MZ/S14Y0oluE5T6gpdCogO7IuKJocgndaNhHvojPh5TaZSViXsBIz3XJoPRaSsesNkhkwWNp9aPUndtvqDUR8bpHgkXJ8SLeeh9NdBDZXMfS9RchuiQ=="

@Suppress("unused")
val spoofSignaturePatch = spoofSignaturePatch(
    fromPackageName = "com.intsig.camscanner",
    certificateBase64 = CAMSCANNER_CERTIFICATE,
    compatibility = COMPATIBILITY_CAMSCANNER,
    default = true,
    description = "Fixes CamScanner's signature checks and its cloud scanner after re-signing.",
    applicationClass = "Lcom/intsig/camscanner/launch/CsApplication;",
)

/**
 * What every re-signed CamScanner needs, applied with any of its patches (issue #287): the native scan engine checks the
 * signature when it starts (AppUtil -> ScannerEngine.initEngine), and without "Spoof signature" no filter does anything.
 * Being on by default is not enough: a patch selection saved before these two existed leaves them out.
 */
internal val resignedBuildPatch = bytecodePatch {
    dependsOn(spoofSignaturePatch, spoofInstallSourcePatch)
}
