package app.template.patches.shared.gms

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * static void(Context, int) — throws "Google Play Services not available" when GMS is absent.
 */
internal val ServiceCheckFingerprint = Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "V",
    parameters = listOf("L", "I"),
    strings = listOf("Google Play Services not available"),
)

/**
 * static int(Context, int) — legacy GooglePlayServicesUtilLight version check.
 */
internal val GooglePlayUtilityFingerprint = Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "I",
    parameters = listOf("L", "I"),
    strings = listOf(
        "This should never happen.",
        "MetadataValueReader",
        "com.google.android.gms",
    ),
)

/**
 * static int(Context, int) — GoogleApiAvailabilityLight.isGooglePlayServicesAvailable.
 */
internal val IsGooglePlayServicesAvailableFingerprint = Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "I",
    parameters = listOf("L", "I"),
    strings = listOf(
        "com.google.android.gms.version",
        "com.google.app.id",
    ),
)
