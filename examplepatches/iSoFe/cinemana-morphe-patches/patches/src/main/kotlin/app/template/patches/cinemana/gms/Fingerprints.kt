package app.template.patches.cinemana.gms

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.string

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
