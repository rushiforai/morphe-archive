package app.morphe.patches.shared.misc.gms

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags

internal const val GMS_CORE_EXTENSION_CLASS =
    "Lapp/morphe/extension/shared/patches/GmsCoreSupportPatch;"

internal const val LEGACY_GSI_EXTENSION_CLASS =
    "Lapp/morphe/extension/shared/patches/LegacyGoogleSignInActivity;"

internal object LegacyGsiServerClientIdFingerprint : Fingerprint(
    definingClass = LEGACY_GSI_EXTENSION_CLASS,
    name = "getServerClientId",
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
)

internal object GooglePlayUtilityFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "I",
    parameters = listOf("L", "I"),
    strings = listOf(
        "MetadataValueReader",
        "This should never happen.",
        "com.google.android.gms",
    ),
)

internal object GooglePlayServicesUtilLightFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/gms/common/GooglePlayServicesUtilLight;",
    name = "isGooglePlayServicesAvailable",
    returnType = "I",
    parameters = listOf("Landroid/content/Context;", "I"),
)

internal object GoogleApiAvailabilityLightFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/gms/common/GoogleApiAvailabilityLight;",
    name = "isGooglePlayServicesAvailable",
    returnType = "I",
    parameters = listOf("Landroid/content/Context;", "I"),
)

internal object GoogleApiAvailabilityLightDefaultFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/gms/common/GoogleApiAvailabilityLight;",
    name = "isGooglePlayServicesAvailable",
    returnType = "I",
    parameters = listOf("Landroid/content/Context;"),
)

internal object ServiceCheckFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "V",
    parameters = listOf("L", "I"),
    strings = listOf("Google Play Services not available"),
)

internal object CredentialProviderFrameworkImplFingerprint : Fingerprint(
    definingClass = "Landroidx/credentials/CredentialProviderFrameworkImpl;",
    name = "isAvailableOnDevice",
    returnType = "Z",
    parameters = emptyList(),
)

internal object CredentialProviderPlayServicesImplFingerprint : Fingerprint(
    definingClass = "Landroidx/credentials/playservices/CredentialProviderPlayServicesImpl;",
    name = "isAvailableOnDevice",
    returnType = "Z",
    parameters = emptyList(),
)

internal object CredentialProviderPlayServicesImplMinApkFingerprint : Fingerprint(
    definingClass = "Landroidx/credentials/playservices/CredentialProviderPlayServicesImpl;",
    name = "isAvailableOnDevice",
    returnType = "Z",
    parameters = listOf("I"),
)

internal object GmsCoreSupportVendorFingerprint : Fingerprint(
    definingClass = GMS_CORE_EXTENSION_CLASS,
    name = "getGmsCoreVendorGroupId",
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
)
