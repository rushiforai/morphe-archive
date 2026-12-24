package app.morphe.patches.moovit

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.StringComparisonType.STARTS_WITH
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.InstallerType
import app.morphe.patcher.patch.PatchAvailability
import app.morphe.patcher.patch.packageMetadata
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.replaceStrings
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.string
import app.morphe.patches.all.misc.gms.gmsCorePackageQueriesPatch
import app.morphe.util.getEndEntityCertificate
import com.android.tools.smali.dexlib2.Opcode
import app.morphe.patches.shared.Constants.COMPATIBILITY_MOOVIT
import app.morphe.patches.shared.Constants.MOOVIT_PACKAGE_NAME
import app.morphe.patches.shared.sharedExtensionPatch
import java.security.MessageDigest

private const val GMS = "app.revanced.android.gms"
// SHA-1 of the original base.apk signing certificate for the pinned release.
private const val MOOVIT_CERT = "c56abf7c6890113ed6654e381e2a1797da3e7f6a"

private val mapsLoader = Fingerprint(
    definingClass = "Lhju;",
    parameters = listOf("Landroid/content/Context;", "Lbbg;"),
    returnType = "Landroid/content/Context;",
    strings = listOf(string("com.google.android.gms.maps_core_dynamite")),
)

private val servicePackage = Fingerprint(
    definingClass = "Lcom/google/android/gms/common/internal/BaseGmsClient;",
    name = "getStartServicePackage",
    parameters = emptyList(),
    returnType = "Ljava/lang/String;",
)

private val servicesAvailable = Fingerprint(
    definingClass = "Lcom/google/android/gms/common/GooglePlayServicesUtilLight;",
    name = "isGooglePlayServicesAvailable",
    parameters = listOf("Landroid/content/Context;", "I"),
    returnType = "I",
)

private val homeCreated = Fingerprint(
    definingClass = "Lcom/moovit/app/home/HomeActivity;",
    name = "onPostCreate",
    parameters = listOf("Landroid/os/Bundle;"),
    returnType = "V",
)

// Match service endpoints, never Java class names or Moovit's protocol descriptors.
private val redirects = buildMap {
    put("com.google", "app.revanced")
    put("com.google.android.gsf", "app.revanced.android.gsf")
    for (suffix in listOf(
        "appset.service.START", "auth.api.identity.service.signin.START", "auth.service.START",
        "common.service.START", "common.telemetry.throttling.service.START", "gass.START",
        "measurement.START", "signin.service.START", "wallet.service.BIND", "permission.AD_ID",
    )) put("com.google.android.gms.$suffix", "$GMS.$suffix")
}

private val prefixes = mapOf(
    "com.google.android.c2dm." to "app.revanced.android.c2dm.",
    "content://com.google.android.gsf.gservices" to "content://app.revanced.android.gsf.gservices",
)

val moovitGmsCoreSupportPatch = patch(
    name = "GmsCore support",
    description = "Uses MicroG-RE for maps. By default keeps Moovit's original app ID and Google Play services for other features.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MOOVIT)
    dependsOn(gmsCorePackageQueriesPatch, sharedExtensionPatch)
    availability { installer, _ ->
        if (installer == InstallerType.MOUNT) PatchAvailability.UNAVAILABLE else PatchAvailability.ENABLED
    }

    val mapsOnly by booleanOption(
        key = "mapsOnly",
        title = "Use MicroG-RE for maps only",
        description = "Keep system Play services for other features. Turn off for full redirection.",
        default = true,
    )

    val nativeLocation by booleanOption(
        key = "nativeLocation",
        title = "Use Google Play services for location",
        description = "Applies only when maps-only mode is off. Turn off on devices without Google Play services.",
        default = true,
    )

    execute {
        if (mapsOnly == true) {
            // Preserve the loader's cache check and original fallback. On the pinned APK
            // v0 is the cache result and p0 is still the caller's Context at index 2.
            val loader = mapsLoader.method
            val body = loader.implementation!!
            check(body.registerCount == 3 && body.instructions[0].opcode == Opcode.SGET_OBJECT &&
                body.instructions[1].opcode == Opcode.IF_NEZ)
            loader.addInstructions(2, """
                invoke-static {p0}, Lapp/morphe/extension/GmsCore;->mapsContext(Landroid/content/Context;)Landroid/content/Context;
                move-result-object v0
                if-eqz v0, :stock
                sput-object v0, Lhju;->a:Landroid/content/Context;
                return-object v0
                :stock
                nop
            """.trimIndent())
            return@execute
        }

        // Split merging can discard the original signing block. In that case use
        // the known signer of the pinned base APK, as in the original manual patch.
        val certificates = packageMetadata.signingCertificates
        val signature = if (certificates.values.any { it.isNotEmpty() }) {
            val certificate = getEndEntityCertificate(certificates)
            MessageDigest.getInstance("SHA-1").digest(certificate.encoded).joinToString("") { "%02x".format(it) }
        } else MOOVIT_CERT

        resourceXml("AndroidManifest.xml").use { manifest ->
            check(manifest.root.attribute("package") == MOOVIT_PACKAGE_NAME)
            manifest.elements().forEach { element ->
                for (key in element.attributeNames) {
                    val value = element.attribute(key) ?: continue
                    val replacement = when {
                        value == "com.google.android.gms" -> GMS
                        else -> redirects[value] ?: prefixes.entries.firstOrNull { value.startsWith(it.key) }
                            ?.let { value.replaceFirst(it.key, it.value) }
                    }
                    if (replacement != null) element.setAttribute(key, replacement)
                }
            }
            if (nativeLocation == true) {
                manifest.elements("queries").first().appendChild("package") {
                    setAttribute("android:name", "com.google.android.gms")
                }
            }
            val application = manifest.elements("application").single()
            for ((key, value) in mapOf(
                "$GMS.SPOOFED_PACKAGE_NAME" to MOOVIT_PACKAGE_NAME,
                "$GMS.SPOOFED_PACKAGE_SIGNATURE" to signature,
                "app.revanced.MICROG_PACKAGE_NAME" to GMS,
            )) {
                application.appendChild("meta-data") {
                    setAttribute("android:name", key)
                    setAttribute("android:value", value)
                }
            }
        }

        replaceStrings(redirects.map { (from, to) -> string(from) to to })
        // The extension needs the original package name to select the system location service.
        replaceStrings(string("com.google.android.gms")) { method, _, value ->
            if (method.definingClass == "Lapp/morphe/extension/GmsCore;") value else GMS
        }
        for ((from, to) in prefixes) {
            replaceStrings(string(from, STARTS_WITH)) { _, _, value -> value.replaceFirst(from, to) }
        }
        if (nativeLocation == true) {
            // Both location clients inherit this method. The original has only one register.
            servicePackage.method.addInstructions(0, """
                invoke-virtual {p0}, Lcom/google/android/gms/common/internal/BaseGmsClient;->getStartServiceAction()Ljava/lang/String;
                move-result-object p0
                invoke-static {p0}, Lapp/morphe/extension/GmsCore;->servicePackage(Ljava/lang/String;)Ljava/lang/String;
                move-result-object p0
                return-object p0
            """.trimIndent())
        }
        servicesAvailable.method.addInstructions(0, """
            invoke-static/range {p0 .. p1}, Lapp/morphe/extension/GmsCore;->availability(Landroid/content/Context;I)I
            move-result v0
            return v0
        """.trimIndent())
        homeCreated.method.addInstructions(
            0, "invoke-static/range {p0 .. p0}, Lapp/morphe/extension/GmsCore;->check(Landroid/content/Context;)V",
        )
    }
}
