package app.hagiahaya.patches.pixelart.gms

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.string

/**
 * onCreate() of the activity that runs the game. The launcher activity before it closes itself.
 */
internal object TemplateActivityOnCreateFingerprint : Fingerprint(
    definingClass = "Lcom/easybrain/template/TemplateActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
)

/**
 * isGooglePlayServicesAvailable(Context, int) of the Google Play services library, which also verifies
 * that Google Play services is signed by Google. The app keeps the names of the classes of the library.
 */
internal object GooglePlayServicesUtilLightAvailabilityFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/gms/common/GooglePlayServicesUtilLight;",
    name = "isGooglePlayServicesAvailable",
    returnType = "I",
    parameters = listOf("Landroid/content/Context;", "I"),
)

/**
 * Initializes Firebase. The manifest of the game does not have FirebaseInitProvider, which does it
 * in most apps. The game calls this itself, before it asks for the push token.
 */
internal object FirebaseAppInitializeFingerprint : Fingerprint(
    definingClass = "Lcom/google/firebase/FirebaseApp;",
    name = "initializeApp",
    returnType = "Lcom/google/firebase/FirebaseApp;",
    parameters = listOf("Landroid/content/Context;"),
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
    definingClass = "Lapp/hagiahaya/extension/pixelart/GmsCoreSupportPatch;",
    name = "getOriginalCertificateHash",
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
)
