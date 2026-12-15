package app.zdrgon.patches.pikaspot.misc

import app.morphe.patcher.Fingerprint
import app.zdrgon.patches.pikaspot.shared.Strings
import com.android.tools.smali.dexlib2.AccessFlags

object DeviceParamFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    strings = listOf(Strings.ANCHOR_ANDROID_ID, Strings.ANCHOR_TABLET, Strings.ANCHOR_PHONE)
)

object VipTokenIngestFingerprint : Fingerprint(
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    strings = listOf(Strings.ANCHOR_VIP_STATUS)
)

object UserIngestFingerprint : Fingerprint(
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    strings = listOf(Strings.ANCHOR_USER_INGEST)
)

object InitializeLicenseCheckFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf(),
    accessFlags = listOf(AccessFlags.PUBLIC),
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "initializeLicenseCheck"
)

object ProcessResponseFingerprint : Fingerprint(
    returnType = "V",
    accessFlags = listOf(AccessFlags.PRIVATE),
    strings = listOf(Strings.ANCHOR_LICENSE_SUCCEEDED)
)

object StartPaywallActivityFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Landroid/app/PendingIntent;"),
    accessFlags = listOf(AccessFlags.PRIVATE),
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "startPaywallActivity"
)

object StartErrorDialogActivityFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf(),
    accessFlags = listOf(AccessFlags.PRIVATE),
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "startErrorDialogActivity"
)
