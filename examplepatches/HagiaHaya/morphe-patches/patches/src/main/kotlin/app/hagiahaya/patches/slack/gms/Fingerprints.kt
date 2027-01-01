package app.hagiahaya.patches.slack.gms

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.string

/**
 * Reads the credential the Google Play services provider of Credential Manager got,
 * which R8 merged into a result receiver of the provider:
 *
 * ```
 * val response = if (Build.VERSION.SDK_INT >= 34) extractGetCredentialResponse(intent)
 *     else GetCredentialResponse(Credential.createFrom(type, data))
 * ```
 *
 * On Android 14 and newer it expects the response as GetCredentialResponse of the
 * Android framework, but Morphe MicroG always answers with a bundle, the format of Android 13
 * and older, so the credential is dropped as "No provider data returned".
 */
internal object HandleGetCredentialResponseFingerprint : Fingerprint(
    filters = listOf(
        methodCall(
            name = "extractGetCredentialResponse",
            parameters = listOf("Landroid/content/Intent;"),
            returnType = "Landroidx/credentials/GetCredentialResponse;",
        ),
        // The Android version read right before the response is extracted decides the format,
        // and also the format of the errors.
        fieldAccess(
            smali = "Landroid/os/Build\$VERSION;->SDK_INT:I",
            location = InstructionLocation.MatchBeforeAnywhere(),
        ),
    )
)

/**
 * The screen to sign in from, shown while signed out.
 */
internal object AppLandingActivityOnCreateFingerprint : Fingerprint(
    definingClass = "Lslack/features/applanding/AppLandingActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
)

/**
 * The main screen, shown while signed in.
 */
internal object MainActivityOnCreateFingerprint : Fingerprint(
    definingClass = "Lslack/app/ui/MainActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
)

/**
 * isGooglePlayServicesAvailable(Context, int) of the Google Play services library, which also verifies
 * that Google Play services is signed by Google. The app obfuscates the names of the library.
 */
internal object GooglePlayServicesAvailabilityFingerprint : Fingerprint(
    returnType = "I",
    parameters = listOf("Landroid/content/Context;", "I"),
    filters = listOf(
        string("MetadataValueReader"),
        string("This should never happen."),
    ),
)

/**
 * Initializes Firebase when the app starts, before the application is created.
 */
internal object FirebaseInitProviderOnCreateFingerprint : Fingerprint(
    definingClass = "Lcom/google/firebase/provider/FirebaseInitProvider;",
    name = "onCreate",
    returnType = "Z",
    parameters = listOf(),
)

/**
 * The methods of the Firebase libraries that name the header in which Firebase sends the SHA-1 of
 * the certificate of the app to Google. Used with matchAll(), as several libraries send it.
 */
internal object AndroidCertHeaderFingerprint : Fingerprint(
    filters = listOf(
        string(ANDROID_CERT_HEADER),
    ),
)

/**
 * getOriginalCertificateHash() of the extension, which the patch makes return the SHA-1 of the
 * certificate of the original app.
 */
internal object GetOriginalCertificateHashFingerprint : Fingerprint(
    definingClass = "Lapp/hagiahaya/extension/slack/GmsCoreSupportPatch;",
    name = "getOriginalCertificateHash",
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
)

/**
 * isAvailableOnDevice() of the Credential Manager provider of the Android framework.
 *
 * Apps that sign in with Google through Credential Manager use this provider on
 * Android 14 and newer. It hands the request to the credential service of the system,
 * which asks Google Play services directly instead of going through the Google Play services
 * library of the app, so GmsCore never gets the request. The method name is kept, as
 * Credential Manager loads its providers by reflection.
 */
internal object FrameworkCredentialProviderAvailabilityFingerprint : Fingerprint(
    name = "isAvailableOnDevice",
    returnType = "Z",
    parameters = listOf(),
    filters = listOf(
        fieldAccess(definingClass = "this", type = "Landroid/credentials/CredentialManager;"),
    )
)
