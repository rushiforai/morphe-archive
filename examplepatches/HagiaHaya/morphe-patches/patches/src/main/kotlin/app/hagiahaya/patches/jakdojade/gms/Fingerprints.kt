package app.hagiahaya.patches.jakdojade.gms

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

/**
 * Reads the credential the Google Play services provider of Credential Manager got:
 *
 * ```
 * val response = if (Build.VERSION.SDK_INT >= 34) extractGetCredentialResponse(intent)
 *     else intent.getBundleExtra("android.service.credentials.extra.GET_CREDENTIAL_RESPONSE")
 * ```
 *
 * On Android 14 and newer it expects the response as GetCredentialResponse of the
 * Android framework, but Morphe MicroG always answers with a bundle, the format of Android 13
 * and older, so the credential is dropped as "No provider data returned".
 */
internal object HandleGetCredentialResponseFingerprint : Fingerprint(
    definingClass = "Landroidx/credentials/playservices/controllers/identitycredentials/getcredential/" +
            "GetCredentialController\$resultReceiver\$1;",
    name = "onReceiveResult",
    returnType = "V",
    parameters = listOf("I", "Landroid/os/Bundle;"),
    filters = listOf(
        // The Android version decides the format of the response, and also the format of the errors.
        fieldAccess(smali = "Landroid/os/Build\$VERSION;->SDK_INT:I"),
        string("android.service.credentials.extra.GET_CREDENTIAL_RESPONSE"),
    )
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

/**
 * onCreate() of the launcher activity, where the check that asks to install GmsCore is injected.
 * The activity is the MAIN/LAUNCHER entry of the app and keeps its name across releases.
 */
internal object SplashScreenActivityOnCreateFingerprint : Fingerprint(
    definingClass = "Lcom/citynav/jakdojade/pl/android/SplashScreenActivity;",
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
        string("GooglePlayServicesUtil"),
        string(" requires Google Play services, but their signature is invalid."),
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
    definingClass = "Lapp/hagiahaya/extension/jakdojade/GmsCoreSupportPatch;",
    name = "getOriginalCertificateHash",
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
)

/**
 * Builds the intent with which the Google Play services library of the app binds a service of
 * Google Play services, from the action of the service: by asking a content provider of Google Play
 * services, or with the action and the package of Google Play services. Every API client of the app,
 * such as the one of the location, binds its service with it. The log tag names the class.
 */
internal object ServiceBindIntentFingerprint : Fingerprint(
    returnType = "Landroid/content/Intent;",
    parameters = listOf("Landroid/content/Context;", "L"),
    filters = listOf(
        string("ServiceBindIntentUtils"),
        // Reads the action of the service.
        fieldAccess(opcode = Opcode.IGET_OBJECT, type = "Ljava/lang/String;", location = MatchAfterImmediately()),
        string("serviceActionBundleKey"),
    ),
)

/**
 * isPatchIncluded() of the extension of the location patch, which the patch makes return true.
 */
internal object GoogleLocationPatchIncludedFingerprint : Fingerprint(
    definingClass = GOOGLE_LOCATION_EXTENSION_CLASS,
    name = "isPatchIncluded",
    returnType = "Z",
    parameters = listOf(),
)
