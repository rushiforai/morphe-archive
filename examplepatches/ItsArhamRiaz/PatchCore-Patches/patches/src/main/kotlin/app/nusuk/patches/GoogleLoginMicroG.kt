package app.nusuk.patches

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.replaceStrings
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.string
import app.nusuk.patches.shared.Constants.COMPATIBILITY_NUSUK

private const val MICROG_PACKAGE = "app.morphe.android.gms"
private const val MICROG_GOOGLE_ID_TYPE =
    "app.morphe.android.libraries.identity.googleid.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL"

private const val ORIGINAL_PACKAGE = "com.moh.nusukapp"
private const val ORIGINAL_SIGNATURE_SHA1 = "97cc9567c4a9f18039241912123289c9776b0c2c"

private const val RETURN_ZERO = """
    const/4 v0, 0x0
    return v0
"""

// com.google.android.gms.common.a.l(Context, int): central Google Play Services
// availability check. It rejects Morphe MicroG because MicroG is not installed
// from the Play Store and is not signed by Google.
object NusukGooglePlayServicesAvailabilityFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/gms/common/a;",
    name = "l",
    parameters = listOf("Landroid/content/Context;", "I"),
    returnType = "I"
)

// pz6.a(Object, boolean): picks the AndroidX Credentials provider for a request.
// On Android 14+ it normally picks the system provider for Google sign-in, which
// rejects MicroG's GoogleIdService as not being an allowed system provider.
// Let Google sign-in use the in-app Play Services provider instead, which talks
// to MicroG's Identity Credentials service.
object NusukCredentialProviderSelectorFingerprint : Fingerprint(
    definingClass = "Lcom/moh/nusukapp/pz6;",
    name = "a",
    parameters = listOf("Ljava/lang/Object;", "Z"),
    returnType = "Lcom/moh/nusukapp/zy6;"
)

// AndroidX Credentials API 34+ helpers. On Android 14+ these only accept the framework
// android.credentials.GetCredentialResponse / GetCredentialException parcelables in the
// result Intent. MicroG RE 8 returns the pre-34 Bundle format
// (androidx.credentials.provider.extra.EXTRA_CREDENTIAL_TYPE/DATA), so Nusuk otherwise
// sees no response and reports "No provider data returned".
// c8l$b$a.d(Intent): GetCredentialResponse -> z4c (credential wrapper)
// c8l$b$a.c(Intent): GetCredentialException -> t4c (error wrapper)
object NusukCredentialResponseParserFingerprint : Fingerprint(
    definingClass = "Lcom/moh/nusukapp/c8l\$b\$a;",
    name = "d",
    parameters = listOf("Landroid/content/Intent;"),
    returnType = "Lcom/moh/nusukapp/z4c;"
)

object NusukCredentialExceptionParserFingerprint : Fingerprint(
    definingClass = "Lcom/moh/nusukapp/c8l\$b\$a;",
    name = "c",
    parameters = listOf("Landroid/content/Intent;"),
    returnType = "Lcom/moh/nusukapp/t4c;"
)

// Fallbacks to the pre-34 Bundle-format parsers (c8l$a$a.e / c8l$a$a.d) when MicroG
// answered with a Bundle instead of a framework parcelable.
private const val BUNDLE_CREDENTIAL_RESPONSE_FALLBACK = """
    sget-object v0, Lcom/moh/nusukapp/c8l${'$'}a;->Companion:Lcom/moh/nusukapp/c8l${'$'}a${'$'}a;
    invoke-virtual {v0, p1}, Lcom/moh/nusukapp/c8l${'$'}a${'$'}a;->e(Landroid/content/Intent;)Lcom/moh/nusukapp/z4c;
    move-result-object v0
    if-nez v0, :nusuk_bundle_response_fallback_continue
    return-object v0
    :nusuk_bundle_response_fallback_continue
"""

private const val BUNDLE_CREDENTIAL_EXCEPTION_FALLBACK = """
    sget-object v0, Lcom/moh/nusukapp/c8l${'$'}a;->Companion:Lcom/moh/nusukapp/c8l${'$'}a${'$'}a;
    invoke-virtual {v0, p1}, Lcom/moh/nusukapp/c8l${'$'}a${'$'}a;->d(Landroid/content/Intent;)Lcom/moh/nusukapp/t4c;
    move-result-object v0
    if-nez v0, :nusuk_bundle_exception_fallback_continue
    return-object v0
    :nusuk_bundle_exception_fallback_continue
"""

private const val FORCE_IN_APP_PROVIDER_FOR_GOOGLE_SIGN_IN = """
    instance-of v0, p1, Lcom/moh/nusukapp/x4c;
    if-eqz v0, :nusuk_no_google_sign_in_option
    move-object v0, p1
    check-cast v0, Lcom/moh/nusukapp/x4c;
    iget-object v0, v0, Lcom/moh/nusukapp/x4c;->a:Ljava/util/List;
    invoke-interface {v0}, Ljava/util/List;->iterator()Ljava/util/Iterator;
    move-result-object v0
    :nusuk_google_sign_in_loop
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z
    move-result v1
    if-eqz v1, :nusuk_no_google_sign_in_option
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;
    move-result-object v1
    instance-of v1, v1, Lcom/google/android/libraries/identity/googleid/GetSignInWithGoogleOption;
    if-eqz v1, :nusuk_google_sign_in_loop
    invoke-virtual {p0}, Lcom/moh/nusukapp/pz6;->l()Lcom/moh/nusukapp/zy6;
    move-result-object p0
    return-object p0
    :nusuk_no_google_sign_in_option
    nop
"""

@Suppress("unused")
val googleLoginMicroG = patch(
    name = "Google login via MicroG",
    description = "Routes Nusuk's Google sign-in through Morphe MicroG RE 8.0+ (app.morphe.android.gms) instead of Google Play Services.",
    default = true
) {
    compatibleWith(COMPATIBILITY_NUSUK)

    execute {
        // Point Google Play Services and Google Identity Credentials at Morphe MicroG RE 8+.
        // Only exact full strings are changed; Firebase and Google ID bundle keys stay intact.
        replaceStrings(
            listOf(
                string("com.google.android.gms") to MICROG_PACKAGE,
                string("com.google.android.gms.identitycredentials.service.START") to
                    "$MICROG_PACKAGE.identitycredentials.service.START",
                string("com.google.android.libraries.identity.googleid.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL") to
                    MICROG_GOOGLE_ID_TYPE
            )
        )

        // MicroG is not Play Store installed or Google signed, so bypass the GMS availability
        // check for the credential provider and the Identity Credentials GMS client.
        NusukGooglePlayServicesAvailabilityFingerprint.method.addInstructions(0, RETURN_ZERO)

        // Force the in-app Play Services credential provider for Google sign-in, so the request
        // reaches MicroG's Identity Credentials service instead of Android's system provider.
        NusukCredentialProviderSelectorFingerprint.method.addInstructions(
            0,
            FORCE_IN_APP_PROVIDER_FOR_GOOGLE_SIGN_IN
        )

        // On Android 14+, also accept MicroG's Bundle-format credential response/exception
        // instead of only the framework android.credentials parcelables.
        NusukCredentialResponseParserFingerprint.method.addInstructions(
            0,
            BUNDLE_CREDENTIAL_RESPONSE_FALLBACK
        )
        NusukCredentialExceptionParserFingerprint.method.addInstructions(
            0,
            BUNDLE_CREDENTIAL_EXCEPTION_FALLBACK
        )

        resourceXml("AndroidManifest.xml").use { manifest ->
            // Let Android 11+ see the MicroG package.
            manifest.elements("queries").firstOrNull()?.appendChild("package") {
                setAttribute("android:name", MICROG_PACKAGE)
            }

            // Let MicroG verify Nusuk's original package name and signing certificate.
            val application = manifest.elements("application").first()
            application.appendChild("meta-data") {
                setAttribute("android:name", "$MICROG_PACKAGE.SPOOFED_PACKAGE_NAME")
                setAttribute("android:value", ORIGINAL_PACKAGE)
            }
            application.appendChild("meta-data") {
                setAttribute("android:name", "$MICROG_PACKAGE.SPOOFED_PACKAGE_SIGNATURE")
                setAttribute("android:value", ORIGINAL_SIGNATURE_SHA1)
            }
        }
    }
}
