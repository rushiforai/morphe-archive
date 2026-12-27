package app.ayufa.patches.simeji.gms

import app.ayufa.patches.simeji.shared.Constants.COMPATIBILITY_SIMEJI
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.replaceStrings
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.string
import app.morphe.patcher.util.returnEarly

/**
 * Package name of Morphe MicroG (8.0 and later). Older builds used "app.revanced".
 */
private const val GMS_PACKAGE = "app.morphe.android.gms"

/**
 * Package name prefix of Morphe MicroG.
 */
private const val GMS_VENDOR = "app.morphe"

/**
 * Simeji's original package name. Kept unchanged so that the IME, its
 * settings and its data are not affected by patching.
 */
private const val SIMEJI_PACKAGE = "com.adamrocker.android.input.simeji"

/**
 * SHA-1 of Baidu Japan's signing certificate of the official Simeji 23.8
 * APK. MicroG RE spoofs this identity for the calling app when the app
 * declares it in its manifest meta-data.
 */
private const val SIMEJI_SIGNATURE_SHA1 = "293cf02ed42c23f6d50e6278ea590f06d9909fee"

/**
 * GooglePlayServicesUtilLight.isGooglePlayServicesAvailable(Context, int)
 * contains the full availability check (installed package, version,
 * signatures, manifest metadata). GoogleSignInClient.zze() only takes the
 * normal sign-in path (SignInHubActivity -> GOOGLE_SIGN_IN) when this
 * returns 0; otherwise it falls back to the NO_IMPL intent, which always
 * fails. GoogleApiAvailability( Light).isGooglePlayServicesAvailable() and
 * GooglePlayServicesUtilLight.ensurePlayServicesAvailable() delegate here.
 *
 * The strings are identical in the compiled GMS SDK 23.8 dex
 * (classes2.dex); they pin the correct overload and are matched before any
 * const-string replacement rewrites the package names inside the method.
 */
internal object GooglePlayServicesUtilLightAvailableFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/gms/common/GooglePlayServicesUtilLight;",
    name = "isGooglePlayServicesAvailable",
    returnType = "I",
    parameters = listOf("Landroid/content/Context;", "I"),
    strings = listOf(
        "The Google Play services resources were not found. Check your project configuration to ensure that the resources are included.",
        "com.android.vending",
        "com.google.android.gms",
        " requires Google Play services, but their signature is invalid.",
    ),
)

/**
 * GMS string constants present in the Simeji 23.8 dex that must point at
 * MicroG RE (app.morphe.android.gms) instead of Google Play services.
 *
 * The list follows Morphe's MicroGSupportPatch (permissions, intent
 * actions, content provider authorities) intersected with what Simeji
 * actually uses, plus the auth entry points of the older bundled GMS SDK
 * (APPAUTH_SIGN_IN, NO_IMPL) and the legacy REGISTRATION action.
 * "com.google" (the account type) and "com.google.android.gms" (the
 * package name) are replaced on their own; only exact const-string matches
 * are rewritten, so unrelated Google packages (Firebase, ML Kit, Play
 * Billing, AppsFlyer) are left untouched.
 *
 * "com.google.android.gms.auth.GetToken" is intentionally not in this list.
 * Simeji's bundled GMS SDK (com.google.android.gms.auth.zzd) binds that
 * service via ComponentName("com.google.android.gms",
 * "com.google.android.gms.auth.GetToken"), and MicroG RE 8.0.0 declares the
 * service with that exact legacy class name inside the
 * app.morphe.android.gms package. Only the package argument must change.
 */
private val SIMEJI_GMS_STRINGS = setOf(
    // Account type and GMS package name.
    "com.google",
    "com.google.android.gms",

    // Permissions.
    "com.google.android.c2dm.permission.SEND",
    "com.google.android.gms.auth.api.phone.permission.SEND",
    "com.google.android.gms.permission.AD_ID",
    "com.google.android.providers.gsf.permission.READ_GSERVICES",

    // Intent actions and bound service actions.
    "com.google.android.c2dm.intent.RECEIVE",
    "com.google.android.c2dm.intent.REGISTER",
    "com.google.android.c2dm.intent.REGISTRATION",
    "com.google.android.gcm.intent.SEND",
    "com.google.android.gms.ads.service.CACHE",
    "com.google.android.gms.ads.service.HTTP",
    "com.google.android.gms.auth.APPAUTH_SIGN_IN",
    "com.google.android.gms.auth.GOOGLE_SIGN_IN",
    "com.google.android.gms.auth.NO_IMPL",
    // Note: "com.google.android.gms.auth.GetToken" is a service class name
    // in a ComponentName and must stay unchanged, see above.
    "com.google.android.gms.auth.api.credentials.PICKER",
    "com.google.android.gms.auth.api.credentials.service.START",
    "com.google.android.gms.auth.api.signin.service.START",
    "com.google.android.gms.auth.service.START",
    "com.google.android.gms.common.account.CHOOSE_ACCOUNT",
    "com.google.android.gms.common.service.START",
    "com.google.android.gms.common.telemetry.service.START",
    "com.google.android.gms.gass.START",
    "com.google.android.gms.identity.service.BIND",
    "com.google.android.gms.measurement.START",
    "com.google.android.gms.signin.service.START",
    "com.google.android.gms.wallet.service.BIND",
    "com.google.iid.TOKEN_REQUEST",

    // Content provider authorities (bare constants).
    "com.google.android.gms.auth.accounts",
    "com.google.android.gms.chimera",
    "com.google.android.gms.fonts",
    "com.google.android.gms.phenotype",
    "com.google.android.gsf.gservices",
    "com.google.android.gsf.subscribedfeeds",
    "com.google.settings",
)

/**
 * Content provider authorities used by GSF/GMS. Simeji references the GSF
 * ones only as content:// URIs (with optional path suffixes), so those are
 * rewritten by prefix below.
 */
private val GMS_AUTHORITIES = listOf(
    "$GMS_VENDOR.android.gms.auth.accounts",
    "$GMS_VENDOR.android.gms.chimera",
    "$GMS_VENDOR.android.gms.fonts",
    "$GMS_VENDOR.android.gms.phenotype",
    "$GMS_VENDOR.android.gsf.gservices",
    "$GMS_VENDOR.android.gsf.subscribedfeeds",
    "$GMS_VENDOR.settings",
)

/**
 * Replaces "com.google" in a GMS identifier with the MicroG vendor prefix.
 */
private fun microGName(googleName: String): String = googleName.replace("com.google", GMS_VENDOR)

@Suppress("unused")
val simejiMicroGSupportPatch = patch(
    name = "MicroG で Google ログイン",
    description = "Google Play サービスの代わりに MicroG RE を使って、Google アカウントで Simeji に" +
        "ログインできるようにします。MicroG RE 8.0 以降がインストールされている必要があります。",
    default = false,
) {
    compatibleWith(COMPATIBILITY_SIMEJI)

    execute {
        // Resolve the fingerprint before replaceStrings rewrites the GMS
        // package names in this method's const-strings.
        GooglePlayServicesUtilLightAvailableFingerprint.method.returnEarly(0)

        // Exact const-string replacements for the account type (`com.google`)
        // and the GMS identifiers Simeji uses.
        replaceStrings(
            SIMEJI_GMS_STRINGS.map { googleName ->
                string(googleName) to microGName(googleName)
            }
        )

        // Content provider URIs (content://<authority>[/path]) are matched by prefix.
        val authorityPrefixes = GMS_AUTHORITIES.map { authority ->
            "content://${authority.replace(GMS_VENDOR, "com.google")}" to "content://$authority"
        }
        replaceStrings(string("content://", StringComparisonType.STARTS_WITH)) { _, _, value ->
            authorityPrefixes.firstOrNull { (prefix, _) -> value.startsWith(prefix) }
                ?.let { (prefix, replacement) -> replacement + value.removePrefix(prefix) }
        }

        // Manifest changes: no package rename (see SIMEJI_PACKAGE), only the
        // metadata MicroG needs, the package visibility query for MicroG's
        // sign-in activity on Android 11+, and references to MicroG components.
        resourceXml("AndroidManifest.xml").use { manifest ->
            val application = manifest.elements("application").first()

            application.appendChild("meta-data") {
                setAttribute("android:name", "$GMS_PACKAGE.SPOOFED_PACKAGE_NAME")
                setAttribute("android:value", SIMEJI_PACKAGE)
            }
            application.appendChild("meta-data") {
                setAttribute("android:name", "$GMS_PACKAGE.SPOOFED_PACKAGE_SIGNATURE")
                setAttribute("android:value", SIMEJI_SIGNATURE_SHA1)
            }

            val transformations = listOf(
                // FirebaseInstanceIdReceiver permission and c2dm broadcast action.
                "com.google.android.c2dm" to "$GMS_VENDOR.android.c2dm",
                // MicroG declares this as a normal permission under its own name.
                "com.google.android.gms.permission.AD_ID" to "$GMS_PACKAGE.permission.AD_ID",
            )
            manifest.elements().forEach { element ->
                element.attributeNames.forEach attributes@{ name ->
                    val value = element.attribute(name) ?: return@attributes
                    val replaced = transformations.fold(value) { acc, (from, to) ->
                        acc.replace(from, to)
                    }
                    if (replaced != value) element.setAttribute(name, replaced)
                }
            }

            // Without this the app cannot see MicroG's components on Android 11+.
            manifest.elements("queries").firstOrNull()?.appendChild("package") {
                setAttribute("android:name", GMS_PACKAGE)
            }
        }
    }
}
