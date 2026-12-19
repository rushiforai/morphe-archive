/*
 * Adapted from Morphe Patches (GPLv3):
 * https://github.com/MorpheApp/morphe-patches/blob/main/patches/src/main/kotlin/app/morphe/patches/shared/misc/gms/Fingerprints.kt
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to Morphe contributions.
 */

package app.pebblepatches.patches.shared.gms

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.methodCall
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * Play services library check (GoogleApiAvailabilityLight.isGooglePlayServicesAvailable).
 * No parameter list: the order of its (Context, int) parameters differs between app builds.
 */
internal object GooglePlayUtilityFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "I",
    filters = listOf(
        string("MetadataValueReader"),
        string("This should never happen."),
        string("com.google.android.gms"),
    ),
)

/**
 * Firebase Installations request setup (FirebaseInstallationServiceClient.openHttpURLConnection),
 * where the app's own signing certificate fingerprint is sent as the X-Android-Cert header.
 */
internal object FirebaseInstallationsCertHeaderFingerprint : Fingerprint(
    returnType = "Ljava/net/HttpURLConnection;",
    filters = listOf(
        string("X-Android-Cert"),
        methodCall(
            smali = "Ljava/net/URLConnection;->addRequestProperty(Ljava/lang/String;Ljava/lang/String;)V",
            location = MatchAfterImmediately(),
        ),
    ),
)

/**
 * Only present in apps that call the Play services availability dialog helpers.
 */
internal object ServiceCheckFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "V",
    parameters = listOf("L", "I"),
    strings = listOf("Google Play Services not available"),
)
