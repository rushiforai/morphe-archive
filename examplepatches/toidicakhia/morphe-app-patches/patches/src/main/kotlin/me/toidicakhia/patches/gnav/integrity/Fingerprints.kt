package me.toidicakhia.patches.gnav.integrity

import me.toidicakhia.patches.gnav.*
import me.toidicakhia.patches.shared.Constants.GNAV_COMPATIBILITY
import me.toidicakhia.patches.shared.Constants.GNAV_PACKAGE_NAME
import me.toidicakhia.patches.gnav.referencesDescriptorSubstring
import me.toidicakhia.patches.gnav.referencesString
import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags

internal object SignatureCertCheckFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Z",
    parameters = listOf("Landroid/content/ContextWrapper;"),
    strings = listOf(
        GNAV_SIGNATURE_SHA256,
        GNAV_DEBUG_SIGNATURE_SHA256,
    ),
)

internal object InvalidInstallGateFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Z",
    custom = { method, _ ->
        method.parameterTypes.size == 1 &&
            method.referencesDescriptorSubstring("InvalidInstallActivity;")
    },
)

internal object PairipCheckLicenseFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "checkLicense",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
)

internal object PairipInitializeLicenseCheckFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "initializeLicenseCheck",
    returnType = "V",
    parameters = emptyList(),
)

internal object PairipIsLocalCheckPassedFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "isLocalCheckPassed",
    returnType = "Z",
    parameters = emptyList(),
)

internal object PairipPerformLocalInstallerCheckFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "performLocalInstallerCheck",
    returnType = "Z",
    parameters = emptyList(),
)

internal object PhoneSigningCertDerFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "[B",
    parameters = listOf("Landroid/content/Context;"),
    custom = { method, classDef ->
        method.referencesDescriptorSubstring("Landroid/content/pm/PackageManager;->getPackageInfo(") &&
            classDef.methods.any { it.name == "<clinit>" && it.referencesString("RPK Sig Block 42") }
    },
)

internal object XiaomiOfflinePresenceCertFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    strings = listOf(
        "XIAOMI_PHONE_CERTIFICATE_MISSING_OR_AMBIGUOUS",
        "SHA-1",
        "Phone app offline: ",
    ),
    custom = { method, _ -> method.parameterTypes.size == 1 },
)

internal object XiaomiHandshakeCertFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    strings = listOf(
        "XIAOMI_PHONE_CERTIFICATE_MISSING_OR_AMBIGUOUS",
        "SHA-1",
    ),
    custom = { method, _ ->
        method.parameterTypes.size == 2 &&
            method.parameterTypes[0].toString() == "Z"
    },
)

internal object XiaomiTransportFactoryFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    parameters = listOf("Landroid/content/Context;"),
    strings = listOf("broker:"),
    custom = { method, _ ->
        method.returnType.startsWith("L") && method.returnType.endsWith(";")
    },
)

internal object XiaomiVelaConfigFingerprint : Fingerprint(
    name = "toString",
    parameters = emptyList(),
    returnType = "Ljava/lang/String;",
    strings = listOf("XiaomiVelaConfig(watchPackageName=com.gnavigation.mobile, fallbackDeviceId="),
)

internal object XiaomiDirectBleConfigFingerprint : Fingerprint(
    name = "toString",
    parameters = emptyList(),
    returnType = "Ljava/lang/String;",
    strings = listOf("XiaomiDirectBleConfig(watchPackageName=com.gnavigation.mobile, deviceAddress="),
)

internal object XiaomiDirectTransportFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    strings = listOf("XIAOMI_COMMS_OWNER_REQUIRED"),
    custom = { method, _ -> method.parameterTypes.size == 1 },
)

internal object XiaomiDirectPairingStoreFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
    strings = listOf(
        "xiaomi_direct_pairing",
        "log_only_v3_migration_done",
    ),
)

internal object XiaomiPairingProfileFingerprint : Fingerprint(
    name = "toString",
    parameters = emptyList(),
    returnType = "Ljava/lang/String;",
    strings = listOf("XiaomiPairingProfile(address="),
)

internal object DeviceSettingsStateFingerprint : Fingerprint(
    name = "toString",
    parameters = emptyList(),
    returnType = "Ljava/lang/String;",
    strings = listOf(
        ", nearbyWatchDeviceAddress=",
        ", xiaomiWatchDeviceId=",
    ),
)

internal object XiaomiWatchAppStatusFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "Ljava/lang/String;",
    strings = listOf(
        "HELLO_ACK_RECEIVED",
        "WATCH_APP_INSTALLED",
        "WATCH_APP_MISSING",
        "WATCH_APP_UNVERIFIED",
    ),
    custom = { method, _ ->
        method.parameterTypes.size == 2 &&
            method.parameterTypes[0].toString() == GNAV_MAIN_ACTIVITY_DESCRIPTOR
    },
)

internal object XiaomiTestConnectionFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "Ljava/lang/Object;",
    strings = listOf("PRIVACY_CONSENT_REQUIRED"),
    custom = { method, _ ->
        method.parameterTypes.size >= 4 &&
            method.parameterTypes[0].toString() == GNAV_MAIN_ACTIVITY_DESCRIPTOR &&
            method.parameterTypes.subList(1, method.parameterTypes.size - 1).all { it.toString() == "Z" }
    },
)

internal object HuaweiWearEngineCertFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Ljava/lang/String;",
    parameters = listOf("Landroid/content/Context;", "Ljava/lang/String;"),
    strings = listOf(
        "PackageUtil",
        "SHA-256",
        "getPackageFingerprint CertificateEncodingException",
    ),
)
