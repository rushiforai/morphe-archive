/*
 * Forked from:
 * https://gitlab.com/ReVanced/revanced-patches/-/blob/main/patches/src/main/kotlin/app/revanced/patches/shared/misc/gms/Fingerprints.kt
 */
package app.morphe.patches.shared.misc.gms

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterAnywhere
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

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

internal object GmsCoreSupportFingerprint : Fingerprint(
    definingClass = EXTENSION_CLASS_DESCRIPTOR,
    name = "getGmsCoreVendorGroupId",
    accessFlags = listOf(AccessFlags.PRIVATE, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "Ljava/lang/String;",
    parameters = listOf()
)

internal object OriginalPackageNameExtensionFingerprint : Fingerprint(
    definingClass = EXTENSION_CLASS_DESCRIPTOR,
    name = "getOriginalPackageName",
    accessFlags = listOf(AccessFlags.PRIVATE, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "Ljava/lang/String;",
    parameters = listOf()
)

/**
 * The GNP request header filters. With an API key, X-Android-Package is set to
 * Context.getPackageName() and X-Android-Cert to the SHA-1 of the app signature.
 */
private fun gnpAndroidHeadersFilters() = listOf(
    methodCall(smali = "Landroid/content/Context;->getPackageName()Ljava/lang/String;"),
    opcode(Opcode.MOVE_RESULT_OBJECT, location = MatchAfterImmediately()),
    // Sets the X-Android-Package header.
    methodCall(
        parameters = listOf("L", "Ljava/lang/String;"),
        returnType = "V",
        location = MatchAfterWithin(3)
    ),
    // Sets the X-Android-Cert header.
    methodCall(
        parameters = listOf("L", "Ljava/lang/String;"),
        returnType = "V",
        location = MatchAfterWithin(5)
    )
)

/**
 * Adds the authentication headers of GNP registration requests (notifications-pa.googleapis.com).
 */
internal object GnpRegistrationHeadersFingerprint : Fingerprint(
    filters = gnpAndroidHeadersFilters(),
    strings = listOf("One of Account Name, Zwieback or API Key must be set.")
)

private object GnpRequestHeadersClassFingerprint : Fingerprint(
    strings = listOf("One of Account representation or API Key must be set.")
)

/**
 * Adds the authentication headers of the other GNP requests.
 */
internal object GnpRequestHeadersFingerprint : Fingerprint(
    classFingerprint = GnpRequestHeadersClassFingerprint,
    filters = gnpAndroidHeadersFilters()
)

/**
 * Builds the GNP AndroidFcmTarget registration payload (package name, Android ID,
 * FCM registration token, and user serial number) sent to notifications-pa.googleapis.com.
 */
internal object GnpRegistrationTargetFingerprint : Fingerprint(
    returnType = "L",
    parameters = listOf("Z", "Z", "Ljava/lang/String;"),
    filters = listOf(
        methodCall(
            opcode = Opcode.INVOKE_VIRTUAL,
            smali = "Landroid/content/Context;->getPackageName()Ljava/lang/String;",
        ),
        opcode(Opcode.MOVE_RESULT_OBJECT, location = MatchAfterImmediately()),
        // Sets the package name field inside AndroidFcmTarget.
        methodCall(
            opcode = Opcode.INVOKE_STATIC,
            parameters = listOf("Ljava/lang/String;", "L"),
            returnType = "V",
            location = MatchAfterWithin(3),
        ),
        // Sets the Android ID, FCM registration token, and user serial number.
        methodCall(
            opcode = Opcode.INVOKE_STATIC,
            parameters = listOf("J", "L"),
            returnType = "V",
            location = MatchAfterWithin(15),
        ),
        methodCall(
            opcode = Opcode.INVOKE_STATIC,
            parameters = listOf("Ljava/lang/String;", "L"),
            returnType = "V",
            location = MatchAfterWithin(10),
        ),
        methodCall(
            opcode = Opcode.INVOKE_STATIC,
            parameters = listOf("J", "L"),
            returnType = "V",
            location = MatchAfterWithin(25),
        ),
    )
)

/**
 * Builds the Chime Target / AndroidFcmTarget payload used by storeTarget, setUserPreference,
 * removeTarget, and thread-fetch RPCs. Its defining class also hosts the TargetMetadata and
 * DeliveryTarget builders whose application_id protobuf setters must be spoofed.
 */
internal object ChimeTargetBuilderFingerprint : Fingerprint(
    returnType = "L",
    parameters = listOf("L", "Z"),
    filters = listOf(
        methodCall(
            opcode = Opcode.INVOKE_VIRTUAL,
            smali = "Landroid/content/Context;->getApplicationContext()Landroid/content/Context;",
        ),
        opcode(Opcode.MOVE_RESULT_OBJECT, location = MatchAfterImmediately()),
        methodCall(
            opcode = Opcode.INVOKE_VIRTUAL,
            smali = "Landroid/content/Context;->getPackageName()Ljava/lang/String;",
            location = MatchAfterImmediately(),
        ),
        opcode(Opcode.MOVE_RESULT_OBJECT, location = MatchAfterImmediately()),
        // Sets AndroidFcmTarget.application_id.
        methodCall(
            opcode = Opcode.INVOKE_STATIC,
            parameters = listOf("Ljava/lang/String;", "L"),
            returnType = "V",
            location = MatchAfterWithin(3),
        ),
        // Fetches FCM token and sets it on AndroidFcmTarget.
        methodCall(
            opcode = Opcode.INVOKE_INTERFACE,
            parameters = listOf(),
            returnType = "Ljava/lang/String;",
            location = MatchAfterWithin(5),
        ),
        methodCall(
            opcode = Opcode.INVOKE_STATIC,
            parameters = listOf("Ljava/lang/String;", "L"),
            returnType = "V",
            location = MatchAfterWithin(3),
        ),
        // Sets user serial number / Android ID.
        methodCall(
            opcode = Opcode.INVOKE_STATIC,
            parameters = listOf("J", "L"),
            returnType = "V",
            location = MatchAfterWithin(10),
        ),
    )
)

/**
 * Adds X-Android-Package and X-Android-Cert headers on Firebase Installations API requests
 * used when obtaining the Firebase installation auth / FCM registration token.
 */
internal object FirebaseInstallationsHeadersFingerprint : Fingerprint(
    returnType = "Ljava/net/HttpURLConnection;",
    parameters = listOf("Ljava/net/URL;", "Ljava/lang/String;"),
    strings = listOf(
        "Firebase Installations Service is unavailable. Please try again later.",
    ),
    filters = listOf(
        string("X-Android-Package"),
        methodCall(
            opcode = Opcode.INVOKE_VIRTUAL,
            smali = "Landroid/content/Context;->getPackageName()Ljava/lang/String;",
            location = MatchAfterImmediately(),
        ),
        opcode(Opcode.MOVE_RESULT_OBJECT, location = MatchAfterImmediately()),
        methodCall(
            opcode = Opcode.INVOKE_VIRTUAL,
            smali = "Ljava/net/HttpURLConnection;->addRequestProperty(Ljava/lang/String;Ljava/lang/String;)V",
            location = MatchAfterImmediately(),
        ),
        string("X-Android-Cert", location = MatchAfterAnywhere()),
        methodCall(
            opcode = Opcode.INVOKE_VIRTUAL,
            smali = "Ljava/net/HttpURLConnection;->addRequestProperty(Ljava/lang/String;Ljava/lang/String;)V",
            location = MatchAfterImmediately(),
        ),
    )
)
