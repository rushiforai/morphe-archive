package app.mapsvoice.patches.files

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.SupportedAbi
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.replaceStrings
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.string
import app.morphe.patcher.util.returnEarly
import com.android.tools.smali.dexlib2.AccessFlags
import java.util.logging.Logger

// Files by Google on a head unit without Google Play services: it stops at start-up because Play services are
// missing. This patch makes it use Morphe MicroG 8.0 or newer (app.morphe.android.gms) instead, like Morphe's "MicroG support" for
// YouTube, but keeps the app's own package name (no second copy; it replaces the installed Files app).
//
// - The "are Play services available?" check always answers "yes", and the "make sure they are" check passes.
// - Every place that names Play services (its package, permissions, intent actions, content authorities) gets
//   Morphe MicroG's names ("app.morphe" in place of "com.google"; MicroG 7 and older had "app.revanced").
// - The manifest tells MicroG-RE the app's original package and signature, so Google sign-in works with the
//   re-signed app.

internal const val FILES_PACKAGE = "com.google.android.apps.nbu.files"

/** SHA-1 of the certificate Google signs Files with, lowercase hex, as MicroG-RE expects it. */
private const val FILES_SIGNATURE_SHA1 = "9f591218c092ce2ae72aeb71c2ea00a7cbf20030"

private const val GMS_PACKAGE = "com.google.android.gms"
private const val MICROG_PACKAGE = "app.morphe.android.gms"
private const val MICROG_PREFIX = "app.morphe"

/** Which MicroG a patched app uses. This name is the same for every MicroG: 8.0 looks here for apps that still need 7. */
private const val MICROG_NAME_METADATA = "app.revanced.MICROG_PACKAGE_NAME"

private val gmsLogger = Logger.getLogger("app.mapsvoice.patches.files.FilesGmsCoreSupportPatch")

/** The one Files by Google release the patches are made for: APKMirror's page for it. */
internal const val FILES_VERSION = "1.13458.1032388827.0-release"
internal const val FILES_DOWNLOAD =
    "https://www.apkmirror.com/apk/google-inc/files-go/files-by-google-1-13458-1032388827-0-release-release/" +
        "files-by-google-1-13458-1032388827-0-release-5-android-apk-download/"

internal val COMPATIBILITY_FILES = Compatibility(
    name = "Files by Google",
    packageName = FILES_PACKAGE,
    description = "Only Files by Google $FILES_VERSION (arm64-v8a, Android 10+) is supported. Download it here: " +
        FILES_DOWNLOAD,
    apkFileType = ApkFileType.APK_REQUIRED,
    appIconColor = 0x1A73E8,
    signatures = setOf(
        "207af9a133a630c4246a06c79c09946a70840f4702ee5baa53f3791b537b0f14",
    ),
    // Locked to this one release (version and build, arm64-v8a): the patches are checked against it only.
    targets = listOf(
        AppTarget(
            version = FILES_VERSION,
            versionCodes = mapOf(SupportedAbi.ARM64_V8A to 2121403),
            minSdk = 29,
            description = "The only supported version. Download: $FILES_DOWNLOAD",
        ),
    ),
)

/** GoogleApiAvailability's "is Play services available" check: (Context, int) -> status code. */
internal object PlayServicesAvailableFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "I",
    parameters = listOf("Landroid/content/Context;", "I"),
    filters = listOf(
        // In this order in the app (Morphe checks the order).
        string("MetadataValueReader"),
        string("This should never happen."),
    ),
)

/** The "make sure Play services are available" check, which throws when they aren't. */
internal object PlayServicesEnsureFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "I"),
    filters = listOf(
        string("Google Play Services not available"),
    ),
)

private fun toMicroG(name: String) = MICROG_PREFIX + name.removePrefix("com.google")

@Suppress("unused")
val filesGmsCoreSupportPatch = patch(
    // Kept: Morphe Manager remembers which patches were chosen by their name.
    name = "MicroG-RE support",
    description = "Lets Files by Google run without Google Play services, using Morphe MicroG 8.0 or newer " +
        "(app.morphe.android.gms) instead. It must be installed; MicroG 7 and older don't work with it.",
) {
    compatibleWith(COMPATIBILITY_FILES)

    execute {
        PlayServicesAvailableFingerprint.method.returnEarly(0)
        PlayServicesEnsureFingerprint.method.returnEarly()

        val (names, links) = useMicroGRe(FILES_PACKAGE, FILES_SIGNATURE_SHA1)
        gmsLogger.info("MicroG-RE support: $names names and $links links now point to $MICROG_PACKAGE")
    }
}

/**
 * Points an app at MicroG-RE instead of Play services: every exact Play services name (package, permissions, actions,
 * authorities) and content:// link in the code, the cloud messaging names in the manifest, MicroG-RE in the manifest's
 * queries, and the app's original package and signature (SHA-1, lowercase hex) for MicroG-RE, so Google sign-in works
 * with the re-signed app. Returns the names and links changed in the code.
 */
internal fun useMicroGRe(originalPackage: String, signatureSha1: String): Pair<Int, Int> {
    // Exact names: Play services' package, permissions, actions and authorities.
    val exact = (GMS_NAMES + GMS_AUTHORITIES + GMS_PACKAGE).toSet()
    val names = replaceStrings(exact.map { string(it) }) { _, _, s -> toMicroG(s) }
    // content://<authority>/... links to Play services' providers.
    val links = replaceStrings(listOf(string("content://com.google", StringComparisonType.STARTS_WITH))) { _, _, s ->
        val authority = GMS_AUTHORITIES.firstOrNull { s == "content://$it" || s.startsWith("content://$it/") }
        if (authority == null) s else "content://" + toMicroG(authority) + s.removePrefix("content://$authority")
    }

    resourceXml("AndroidManifest.xml").use { manifest ->
        val root = manifest.root
        // Cloud messaging permissions and actions in the manifest.
        for (element in manifest.elements()) {
            for (attribute in element.attributeNames.toList()) {
                val value = element.attribute(attribute) ?: continue
                if (value.contains("com.google.android.c2dm")) {
                    element.setAttribute(attribute, value.replace("com.google.android.c2dm", "$MICROG_PREFIX.android.c2dm"))
                }
            }
        }
        // Android 11+ only shows an app the packages it declares.
        val queries = manifest.elements("queries").firstOrNull() ?: root.appendChild("queries")
        if (queries.children("package").none { it.attribute("android:name") == MICROG_PACKAGE }) {
            queries.appendChild("package") { setAttribute("android:name", MICROG_PACKAGE) }
        }
        // Tells MicroG-RE who the app really is, so it signs in as the original app.
        val application = manifest.elements("application").first()
        fun metaData(name: String, value: String) {
            application.appendChild("meta-data") {
                setAttribute("android:name", name)
                setAttribute("android:value", value)
            }
        }
        metaData("$MICROG_PACKAGE.SPOOFED_PACKAGE_NAME", originalPackage)
        metaData("$MICROG_PACKAGE.SPOOFED_PACKAGE_SIGNATURE", signatureSha1)
        metaData(MICROG_NAME_METADATA, MICROG_PACKAGE)
    }

    return names to links
}
