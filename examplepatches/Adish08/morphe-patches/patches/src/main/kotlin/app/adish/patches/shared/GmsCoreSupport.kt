package app.adish.patches.shared

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.replaceStrings
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.string
import app.morphe.patcher.util.returnEarly
import com.android.tools.smali.dexlib2.AccessFlags

private const val GMS_CORE_VENDOR_GROUP_ID = "app.revanced"

private object SharedGooglePlayUtilityFingerprint : Fingerprint(
    returnType = "I",
    parameters = listOf("Landroid/content/Context;", "I"),
    filters = listOf(
        string("MetadataValueReader"),
        string("This should never happen."),
        string("com.google.android.gms"),
    ),
)

private object SharedServiceCheckFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
    strings = listOf("Google Play Services not available"),
)

private object SharedGoogleSignatureVerifierFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf("Landroid/content/pm/PackageInfo;", "Z"),
    strings = listOf("Unable to obtain package certificate history."),
)

private object SharedCredentialProviderFrameworkClassFingerprint : Fingerprint(
    returnType = "V",
    strings = listOf(
        "androidx.credentials.BUNDLE_KEY_PREFER_IDENTITY_DOC_UI",
        "com.google.android.libraries.identity.googleid.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL",
    ),
)

private object SharedCredentialProviderFrameworkIsAvailableFingerprint : Fingerprint(
    classFingerprint = SharedCredentialProviderFrameworkClassFingerprint,
    returnType = "Z",
    parameters = listOf(),
)

private object SharedCredentialProviderFrameworkByTagClassFingerprint : Fingerprint(
    returnType = "V",
    strings = listOf("CredManProvService"),
)

private object SharedCredentialProviderFrameworkByTagIsAvailableFingerprint : Fingerprint(
    classFingerprint = SharedCredentialProviderFrameworkByTagClassFingerprint,
    returnType = "Z",
    parameters = listOf(),
)

private object SharedCredentialProviderPlayServicesIsAvailableFingerprint : Fingerprint(
    definingClass = "Landroidx/credentials/playservices/CredentialProviderPlayServicesImpl;",
    name = "isAvailableOnDevice",
    returnType = "Z",
    parameters = listOf(),
)

private val GMS_PERMISSIONS = setOf(
    "com.google.android.c2dm.permission.RECEIVE",
    "com.google.android.c2dm.permission.SEND",
    "com.google.android.gms.auth.api.phone.permission.SEND",
    "com.google.android.gms.permission.AD_ID",
    "com.google.android.gms.permission.AD_ID_NOTIFICATION",
    "com.google.android.googleapps.permission.GOOGLE_AUTH",
    "com.google.android.googleapps.permission.GOOGLE_AUTH.cp",
    "com.google.android.googleapps.permission.GOOGLE_AUTH.local",
    "com.google.android.googleapps.permission.GOOGLE_AUTH.mail",
    "com.google.android.googleapps.permission.GOOGLE_AUTH.writely",
    "com.google.android.gtalkservice.permission.GTALK_SERVICE",
    "com.google.android.providers.gsf.permission.READ_GSERVICES",
)

private val GMS_ACTIONS = setOf(
    "com.google.android.c2dm.intent.RECEIVE",
    "com.google.android.c2dm.intent.REGISTER",
    "com.google.android.c2dm.intent.UNREGISTER",
    "com.google.android.gcm.intent.SEND",
    "com.google.android.gms.accounts.ACCOUNT_SERVICE",
    "com.google.android.gms.auth.GOOGLE_SIGN_IN",
    "com.google.android.gms.auth.login.LOGIN",
    "com.google.android.gms.auth.service.START",
    "com.google.android.gms.auth.account.authapi.START",
    "com.google.android.gms.auth.account.data.service.START",
    "com.google.android.gms.auth.api.credentials.PICKER",
    "com.google.android.gms.auth.api.credentials.service.START",
    "com.google.android.gms.auth.api.identity.service.authorization.START",
    "com.google.android.gms.auth.api.identity.service.credentialsaving.START",
    "com.google.android.gms.auth.api.identity.service.signin.START",
    "com.google.android.gms.auth.api.signin.service.START",
    "com.google.android.gms.auth.blockstore.service.START",
    "com.google.android.gms.clearcut.service.START",
    "com.google.android.gms.common.account.CHOOSE_ACCOUNT",
    "com.google.android.gms.common.service.START",
    "com.google.android.gms.credential.manager.service.firstparty.START",
    "com.google.android.gms.measurement.START",
    "com.google.android.gms.phenotype.service.START",
    "com.google.android.gms.signin.service.START",
    "com.google.iid.TOKEN_REQUEST",
)

private val GMS_AUTHORITIES = setOf(
    "com.google.android.gms.auth.accounts",
    "com.google.android.gms.chimera",
    "com.google.android.gms.fonts",
    "com.google.android.gms.phenotype",
    "com.google.android.gsf.gservices",
    "com.google.android.gsf.subscribedfeeds",
    "com.google.settings",
)

/**
 * Shared GmsCore/MicroG support patch factory for any app.
 */
internal fun createGmsCoreSupportPatch(
    compatibility: Compatibility,
    spoofedSignatureSha1: String,
    toPackageName: String = "${compatibility.packageName!!}.morphe",
) = patch(
    name = "GmsCore support",
    description = "Allows ${compatibility.name} to use MicroG/GmsCore for Google login without root.",
    default = true,
) {
    compatibleWith(compatibility)

    execute {
        val fromPackageName = compatibility.packageName!!

        runCatching { SharedGooglePlayUtilityFingerprint.method }.getOrNull()?.returnEarly(0)
        runCatching { SharedServiceCheckFingerprint.method }.getOrNull()?.returnEarly()
        runCatching { SharedGoogleSignatureVerifierFingerprint.method }.getOrNull()?.returnEarly(true)
        runCatching { SharedCredentialProviderFrameworkIsAvailableFingerprint.method }.getOrNull()?.returnEarly(false)
        runCatching { SharedCredentialProviderFrameworkByTagIsAvailableFingerprint.method }.getOrNull()?.returnEarly(false)
        runCatching { SharedCredentialProviderPlayServicesIsAvailableFingerprint.method }.getOrNull()?.returnEarly(true)

        val exactReplacements = listOf(
            "com.google" to GMS_CORE_VENDOR_GROUP_ID,
            "com.google.android.gms" to "$GMS_CORE_VENDOR_GROUP_ID.android.gms",
            "$fromPackageName.fileprovider" to "$toPackageName.fileprovider",
        ) + (GMS_PERMISSIONS + GMS_ACTIONS + GMS_AUTHORITIES).map { fromString ->
            fromString to fromString.replace("com.google", GMS_CORE_VENDOR_GROUP_ID)
        }

        replaceStrings(exactReplacements.map { (from, to) -> string(from) to to })

        val authoritiesPrefix = GMS_AUTHORITIES.map { it to "content://$it" }
        replaceStrings(string("content://", StringComparisonType.STARTS_WITH)) { _, _, str ->
            authoritiesPrefix.firstNotNullOfOrNull { (authority, uriPrefix) ->
                if (str.startsWith(uriPrefix)) {
                    str.replace(
                        uriPrefix,
                        "content://${authority.replace("com.google", GMS_CORE_VENDOR_GROUP_ID)}",
                    )
                } else {
                    null
                }
            }
        }

        val manifestTransformations = mapOf(
            "$fromPackageName.permission.C2D_MESSAGE" to "$toPackageName.permission.C2D_MESSAGE",
            "$fromPackageName.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION" to
                "$toPackageName.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION",
            "com.google.android.c2dm" to "$GMS_CORE_VENDOR_GROUP_ID.android.c2dm",
        )

        resourceXml("AndroidManifest.xml").use { manifest ->
            manifest.elements().forEach { element ->
                element.attributeNames.forEach attributes@{ name ->
                    val value = element.attribute(name) ?: return@attributes
                    var replaced = if ((name == "package" || name == "android:authorities") &&
                        value.startsWith(fromPackageName)
                    ) {
                        toPackageName + value.removePrefix(fromPackageName)
                    } else {
                        value
                    }
                    manifestTransformations.forEach { (from, to) -> replaced = replaced.replace(from, to) }
                    if (replaced != value) element.setAttribute(name, replaced)
                }
            }

            manifest.elements("queries").firstOrNull()?.let { queries ->
                queries.appendChild("package") {
                    setAttribute("android:name", "$GMS_CORE_VENDOR_GROUP_ID.android.gms")
                }
            }

            manifest.elements("application").first().let { application ->
                application.appendChild("meta-data") {
                    setAttribute("android:name", "$GMS_CORE_VENDOR_GROUP_ID.android.gms.SPOOFED_PACKAGE_NAME")
                    setAttribute("android:value", fromPackageName)
                }
                application.appendChild("meta-data") {
                    setAttribute("android:name", "$GMS_CORE_VENDOR_GROUP_ID.android.gms.SPOOFED_PACKAGE_SIGNATURE")
                    setAttribute("android:value", spoofedSignatureSha1)
                }
            }
        }
    }
}
