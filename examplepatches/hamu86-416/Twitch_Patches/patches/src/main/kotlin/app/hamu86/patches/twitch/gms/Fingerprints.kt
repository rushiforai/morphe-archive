package app.hamu86.patches.twitch.gms

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * GooglePlayServicesUtilLight.isGooglePlayServicesAvailable().
 * It checks that Google Play services is installed and signed by Google.
 * GmsCore has another signature, so the check has to pass.
 *
 * Same fingerprint as Morphe patches (GPLv3).
 */
internal object GooglePlayUtilityFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "I",
    parameters = listOf("L", "I"),
    filters = listOf(
        string("MetadataValueReader"),
        string("This should never happen."),
        string("com.google.android.gms")
    )
)

/**
 * Firebase Installations request. The API key of Twitch only accepts requests with the
 * signature of the original app in the X-Android-Cert header.
 * Without a Firebase installation, the app gets no push notification token.
 */
internal object FirebaseInstallationsRequestFingerprint : Fingerprint(
    filters = listOf(
        string("X-Android-Package"),
        string("X-Android-Cert"),
        string("x-goog-api-key"),
    )
)
