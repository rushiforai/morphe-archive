/*
 * Forked from De-Vanced (https://github.com/RookieEnough/De-Vanced), which forked it from:
 * https://gitlab.com/ReVanced/revanced-patches/-/blob/main/patches/src/main/kotlin/app/revanced/patches/shared/misc/gms/Fingerprints.kt
 * Changed in December 2026 to cover only Google Photos.
 */
package app.agcclean.patches.photos.microg

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

internal object HomeActivityOnCreateFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/apps/photos/home/HomeActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
)

/**
 * Matches GooglePlayServicesUtilLight.isGooglePlayServicesAvailable(Context, int).
 *
 * The bundled check rejects GmsCore's non-Google signature with SERVICE_INVALID even after
 * account authentication succeeds. Match the method using the stable availability-check anchor
 * also used by the upstream ReVanced fix instead of relying on any obfuscated method name.
 */
internal object IsGooglePlayServicesAvailableFingerprint : Fingerprint(
    returnType = "I",
    parameters = listOf("L", "I"),
    strings = listOf(
        "com.google.android.gms.version",
        "com.google.app.id",
    ),
)

internal object IpProtectionManagerImplFingerprint : Fingerprint(
    name = "<clinit>",
    filters = listOf(
        string("IpProtectionManagerImpl")
    )
)

/**
 * Asks GmsCore if the device is compliant (Play Protect certified). If GmsCore answers
 * "not compliant", Photos finishes the current activity and opens UncertifiedDeviceActivity.
 */
internal object IpProtectionCheckFingerprint : Fingerprint(
    classFingerprint = IpProtectionManagerImplFingerprint,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "L",
    parameters = listOf("L"), // Executor.
    filters = listOf(
        // Server flag that turns on the check.
        methodCall(
            parameters = listOf(),
            returnType = "Z",
            opcode = Opcode.INVOKE_INTERFACE
        ),
        // Returns an immediate future of false when the check is turned off.
        fieldAccess(
            definingClass = "Ljava/lang/Boolean;",
            name = "FALSE",
            opcode = Opcode.SGET_OBJECT
        ),
        methodCall(
            parameters = listOf("Ljava/lang/Object;"),
            opcode = Opcode.INVOKE_STATIC,
            location = MatchAfterImmediately()
        )
    )
)

internal object GooglePlayUtilityFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "I",
    parameters = listOf("L", "I"),
    strings = listOf(
        "This should never happen.",
        "MetadataValueReader",
        "com.google.android.gms",
    )
)

internal object ServiceCheckFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "V",
    parameters = listOf("L", "I"),
    strings = listOf("Google Play Services not available")
)

internal object MicroGSupportFingerprint : Fingerprint(
    definingClass = MICROG_EXTENSION,
    name = "getGmsCoreVendorGroupId",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Ljava/lang/String;",
    parameters = listOf()
)

internal object OriginalPackageNameExtensionFingerprint : Fingerprint(
    definingClass = MICROG_EXTENSION,
    name = "getOriginalPackageName",
    accessFlags = listOf(AccessFlags.PRIVATE, AccessFlags.STATIC),
    returnType = "Ljava/lang/String;",
    parameters = listOf()
)
