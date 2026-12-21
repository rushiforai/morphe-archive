package app.morphe.patches.aurora.misc.gmscore

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags

private object PackageUtilFingerprint : Fingerprint(
    name = "<clinit>",
    strings = listOf("com.google.android.play.games"),
    custom = { _, classDef ->
        classDef.fields.find { it.name == "VERSION_CODE_MICRO_G_HUAWEI" } != null
    }
)

internal object HasSupportedMicroGVariantFingerprint : Fingerprint(
    classFingerprint = PackageUtilFingerprint,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    parameters = listOf("Landroid/content/Context;"),
    returnType = "Z",
    strings = listOf("android.permission.FAKE_PACKAGE_SIGNATURE"),
)

internal object SystemGoogleAccountEmailsFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf(),
    returnType = "Ljava/util/List;",
    filters = listOf(
        string(GOOGLE_ACCOUNT_TYPE),
        string("Failed to enumerate system Google accounts")
    )
)

internal object RequestAuthTokenFingerprint : Fingerprint(
    classFingerprint = SystemGoogleAccountEmailsFingerprint,
    returnType = "Ljava/lang/Object;",
    filters = listOf(
        string(GOOGLE_ACCOUNT_TYPE),
        string("overrideCertificate")
    )
)

internal object GmsCoreSupportFingerprint : Fingerprint(
    definingClass = EXTENSION_CLASS,
    name = "getGmsCoreVendorGroupId",
    accessFlags = listOf(AccessFlags.PRIVATE, AccessFlags.STATIC),
    returnType = "Ljava/lang/String;",
    parameters = listOf()
)
