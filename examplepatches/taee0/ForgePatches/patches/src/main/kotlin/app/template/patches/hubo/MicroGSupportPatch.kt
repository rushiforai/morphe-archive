package app.template.patches.hubo

import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.replaceStrings
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.string
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_HUBO

/**
 * Package name of Morphe MicroG 8.0 and newer.
 */
private const val GMS_CORE_PACKAGE = "app.morphe.android.gms"

/**
 * Vendor group id of Morphe MicroG. Used for the `com.google` prefixed
 * permissions, actions and authorities that MicroG declares under this prefix.
 */
private const val GMS_CORE_VENDOR = "app.morphe"

/**
 * The package name and signing certificate of the unpatched app.
 * MicroG uses these to answer Google sign-in requests on behalf of the app.
 */
private const val ORIGINAL_PACKAGE_NAME = "com.hubolabs.hubo"
private const val ORIGINAL_PACKAGE_SIGNATURE = "9f9a7820a828df6715e86fef18c3bac6f4505bc7"

/**
 * Permissions that MicroG declares under the vendor prefix.
 */
private val PERMISSIONS = setOf(
    "com.google.android.c2dm.permission.RECEIVE",
    "com.google.android.c2dm.permission.SEND",
    "com.google.android.gms.auth.api.phone.permission.SEND",
    "com.google.android.gms.permission.AD_ID",
    "com.google.android.gms.permission.AD_ID_NOTIFICATION",
    "com.google.android.gtalkservice.permission.GTALK_SERVICE",
    "com.google.android.providers.gsf.permission.READ_GSERVICES",
)

/**
 * Broadcast actions that MicroG declares under the vendor prefix.
 */
private val ACTIONS = setOf(
    "com.google.android.c2dm.intent.RECEIVE",
    "com.google.android.c2dm.intent.REGISTER",
    "com.google.android.c2dm.intent.UNREGISTER",
    "com.google.android.gcm.intent.SEND",
    "com.google.iid.TOKEN_REQUEST",
    "com.google.android.gms.ads.service.CACHE",
    "com.google.android.gms.ads.service.HTTP",
    "com.google.android.gms.auth.GOOGLE_SIGN_IN",
    "com.google.android.gms.auth.account.authapi.START",
    "com.google.android.gms.auth.api.credentials.service.START",
    "com.google.android.gms.auth.api.identity.service.authorization.START",
    "com.google.android.gms.auth.api.identity.service.credentialsaving.START",
    "com.google.android.gms.auth.api.identity.service.signin.START",
    "com.google.android.gms.auth.api.signin.service.START",
    "com.google.android.gms.auth.blockstore.service.START",
    "com.google.android.gms.auth.service.START",
    "com.google.android.gms.common.account.CHOOSE_ACCOUNT",
    "com.google.android.gms.common.service.START",
    "com.google.android.gms.common.telemetry.service.START",
    "com.google.android.gms.fido.fido2.privileged.START",
    "com.google.android.gms.fido.fido2.regular.START",
    "com.google.android.gms.fido.u2f.thirdparty.START",
    "com.google.android.gms.fido.u2f.zeroparty.START",
    "com.google.android.gms.gass.START",
    "com.google.android.gms.measurement.START",
    "com.google.android.gms.signin.service.START",
)

/**
 * Content provider authorities that MicroG declares under the vendor prefix.
 */
private val AUTHORITIES = setOf(
    "com.google.android.gms.auth.accounts",
    "com.google.android.gms.chimera",
    "com.google.android.gms.fonts",
    "com.google.android.gms.phenotype",
    "com.google.android.gsf.gservices",
    "com.google.android.gsf.subscribedfeeds",
    "com.google.settings",
)

/**
 * Replaces the Google Play services package references with MicroG,
 * so the app talks to MicroG instead of Google Play services.
 *
 * This is what makes Google sign-in work on a re-signed app: MicroG answers
 * the sign-in request using the original package name and certificate
 * declared in the manifest metadata.
 */
val microGSupportPatch = patch(
    name = "MicroG support",
    description = "Replaces Google Play services with MicroG, allowing Google sign-in without the Play Store version of the app.",
) {
    compatibleWith(COMPATIBILITY_HUBO)

    execute {
        // Manifest: package queries, spoofing metadata and vendor prefixed names.
        resourceXml("AndroidManifest.xml").use { manifest ->
            val queries = manifest.elements("queries").firstOrNull()
            if (queries != null) {
                queries.appendChild("package") {
                    setAttribute("android:name", GMS_CORE_PACKAGE)
                }
            } else {
                manifest.root.appendChild("queries") {
                    appendChild("package") {
                        setAttribute("android:name", GMS_CORE_PACKAGE)
                    }
                }
            }

            val application = manifest.elements("application").first()
            application.appendChild("meta-data") {
                setAttribute("android:name", "$GMS_CORE_PACKAGE.SPOOFED_PACKAGE_NAME")
                setAttribute("android:value", ORIGINAL_PACKAGE_NAME)
            }
            application.appendChild("meta-data") {
                setAttribute("android:name", "$GMS_CORE_PACKAGE.SPOOFED_PACKAGE_SIGNATURE")
                setAttribute("android:value", ORIGINAL_PACKAGE_SIGNATURE)
            }

            // MicroG declares these under the vendor prefix, so the leading
            // "com.google" is replaced with the vendor group id.
            val vendorNames = PERMISSIONS + ACTIONS + AUTHORITIES

            manifest.elements().forEach { element ->
                element.attributeNames.forEach attributeLoop@{ name ->
                    val value = element.attribute(name) ?: return@attributeLoop
                    val replaced = value.split(';').joinToString(";") { part ->
                        if (part in vendorNames) part.replace("com.google", GMS_CORE_VENDOR) else part
                    }
                    if (replaced != value) element.setAttribute(name, replaced)
                }
            }
        }

        // Bytecode: exact package, permission, action and authority strings.
        val exactReplacements = buildList {
            add("com.google" to GMS_CORE_VENDOR)
            add("com.google.android.gms" to GMS_CORE_PACKAGE)
            (PERMISSIONS + ACTIONS + AUTHORITIES).forEach { string ->
                add(string to string.replace("com.google", GMS_CORE_VENDOR))
            }
        }

        replaceStrings(exactReplacements.map { (from, to) -> string(from) to to })

        // Bytecode: content:// URIs of the MicroG content providers.
        val authorityPrefixes = AUTHORITIES.map { authority ->
            "content://$authority" to "content://" + authority.replace("com.google", GMS_CORE_VENDOR)
        }

        replaceStrings(string("content://", StringComparisonType.STARTS_WITH)) { _, _, value ->
            authorityPrefixes.firstOrNull { (prefix, _) -> value.startsWith(prefix) }?.let { (prefix, replacement) ->
                value.replace(prefix, replacement)
            }
        }

        // Bytecode: the app builds the One Tap request with "supported = false",
        // which MicroG treats as "no Google ID token requested" and answers with an
        // internal error. Force the flag to true so MicroG returns the sign-in PendingIntent.
        // The setter is `b(Z)` with `.locals 0` and `iput-boolean p1`, so the parameter
        // itself is overwritten instead of a local register.
        GoogleIdTokenSupportedFingerprint.method.addInstruction(0, "const/4 p1, 0x1")

        // Bytecode: the Play services library bundled in the app verifies that the
        // Play services package is signed by Google. MicroG is not, so every Play
        // services API fails with SERVICE_INVALID (9) and One Tap never starts.
        // Treat every package as Google signed.
        GoogleSignatureVerifierFingerprint.method.returnEarly(true)
        IsUidGoogleSignedFingerprint.method.returnEarly(true)

        // The availability check also compares the Play Store certificate with the
        // Play services certificate, which never matches for MicroG. Report SUCCESS (0)
        // so every Play services API (including One Tap) proceeds to bind to MicroG.
        IsGooglePlayServicesAvailableFingerprint.method.returnEarly(0)
    }
}
