package app.aj.cubes.patches.shared.gms

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

/**
 * static void(Context, int) — throws "Google Play Services not available" when GMS is absent.
 * Bypass so MicroG handles GMS requests instead of crashing the app.
 */
internal val ServiceCheckFingerprint = Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "V",
    parameters = listOf("L", "I"),
    strings = listOf("Google Play Services not available"),
)

/**
 * static int(Context, int) — returns Play Services version code.
 * Callers ignore a 0 return, so returning 0 early is safe and prevents GMS-absent crashes.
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
 * static int(Context, int) — GoogleApiAvailabilityLight.isGooglePlayServicesAvailable equivalent.
 * Returns a ConnectionResult status code (0 == SUCCESS) so features gated on GMS status work.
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

/**
 * Fallback fingerprint when the GMS availability check method was obfuscated by ProGuard.
 */
internal val IsGooglePlayServicesAvailableProguardFingerprint = Fingerprint(
    returnType = "I",
    parameters = listOf("Landroid/content/Context;", "I"),
    strings = listOf(
        " requires Google Play services, but they are missing.",
    ),
)

/**
 * Matches GoogleApiAvailabilityLight.b(int, Context) (R8-obfuscated availability check).
 */
internal val IsGooglePlayServicesAvailableLightFingerprint = Fingerprint(
    definingClass = "Lcom/google/android/gms/common/GoogleApiAvailabilityLight;",
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "I",
    parameters = listOf("I", "Landroid/content/Context;"),
)

/**
 * Matches CredentialOption.Builder.setIsSystemProviderRequired(boolean) so we can force false.
 */
internal val SetIsSystemProviderRequiredFingerprint = Fingerprint(
    filters = listOf(
        methodCall(
            name = "setIsSystemProviderRequired",
            definingClass = $$"Landroid/credentials/CredentialOption$Builder;",
            opcode = Opcode.INVOKE_VIRTUAL,
        ),
    ),
)

/**
 * Matches GoogleApiAvailability.c(Context) (availability overload).
 */
internal val IsGooglePlayServicesAvailableObfuscatedFingerprint = Fingerprint(
    definingClass = "Lcom/google/android/gms/common/GoogleApiAvailability;",
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "I",
    parameters = listOf("Landroid/content/Context;"),
)
