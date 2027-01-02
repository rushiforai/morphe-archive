package app.template.patches.hubo

import app.morphe.patcher.Fingerprint

/**
 * Finds `BeginSignInRequest.GoogleIdTokenRequestOptions.Builder.setSupported(boolean)`.
 *
 * Obfuscated to `b(Z)` in purp. The app builds the One Tap request with
 * "supported = false", which MicroG treats as "no Google ID token requested".
 */
internal object GoogleIdTokenSupportedFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/gms/auth/api/identity/BeginSignInRequest\$GoogleIdTokenRequestOptions\$Builder;",
    name = "b",
    returnType = "Lcom/google/android/gms/auth/api/identity/BeginSignInRequest\$GoogleIdTokenRequestOptions\$Builder;",
    parameters = listOf("Z")
)

/**
 * Finds `GoogleSignatureVerifier.zza(PackageInfo, boolean)`.
 *
 * Verifies that a package is signed by Google. MicroG is not, so every Play
 * services API fails with SERVICE_INVALID (9).
 */
internal object GoogleSignatureVerifierFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/gms/common/GoogleSignatureVerifier;",
    name = "zza",
    isStatic = true,
    returnType = "Z",
    parameters = listOf("Landroid/content/pm/PackageInfo;", "Z")
)

/**
 * Finds `GoogleSignatureVerifier.isUidGoogleSigned(int)`.
 */
internal object IsUidGoogleSignedFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/gms/common/GoogleSignatureVerifier;",
    name = "isUidGoogleSigned",
    returnType = "Z",
    parameters = listOf("I")
)

/**
 * Finds `GooglePlayServicesUtilLight.isGooglePlayServicesAvailable(Context, int)`.
 *
 * The single entry point every Play services API uses to ask "is Play services
 * usable?". Besides the signature check it also compares the Play Store
 * certificate with the Play services certificate, which never matches for
 * MicroG. Returning 0 (SUCCESS) short-circuits all of it.
 */
internal object IsGooglePlayServicesAvailableFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/gms/common/GooglePlayServicesUtilLight;",
    name = "isGooglePlayServicesAvailable",
    isStatic = true,
    returnType = "I",
    parameters = listOf("Landroid/content/Context;", "I")
)
