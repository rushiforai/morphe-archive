package app.morphe.patches.shared.gms

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.string
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.shared.gms.Constants.ACTIONS
import app.morphe.patches.shared.gms.Constants.AUTHORITIES
import app.morphe.patches.shared.gms.Constants.PERMISSIONS
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import org.w3c.dom.Element

/** GoogleApiAvailability.isGooglePlayServicesAvailable(Context, int), an instance method. */
internal object GooglePlayServicesAvailableFingerprint : Fingerprint(
    returnType = "I",
    parameters = listOf("Landroid/content/Context;", "I"),
    filters = listOf(string("MetadataValueReader"), string("This should never happen.")),
)

/**
 * GooglePlayServicesUtil.isGooglePlayServicesAvailable(Context, int): the static check that logs
 * "requires Google Play services, but their signature is invalid" for GmsCore, and returns
 * SERVICE_INVALID (9).
 */
internal object GooglePlayServicesSignatureCheckFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "I",
    parameters = listOf("Landroid/content/Context;", "I"),
    filters = listOf(
        string("requires Google Play services, but their signature is invalid.", StringComparisonType.CONTAINS)
    ),
)

/** The vendor of the GmsCore builds Morphe uses. */
const val GMS_CORE_VENDOR_GROUP_ID = "app.revanced"

/**
 * Manifest changes for an app that uses GmsCore (microG) instead of Google Play services.
 * GmsCore presents the app to Google as [spoofedPackageName], signed with the certificate
 * whose SHA-1 is [spoofedSignature], so Google accepts the original app's sign-in.
 */
fun gmsCoreManifestPatch(spoofedPackageName: String, spoofedSignature: String) = resourcePatch {
    execute {
        val manifest = get("AndroidManifest.xml")
        manifest.writeText(
            mapOf(
                "com.google.android.c2dm" to "$GMS_CORE_VENDOR_GROUP_ID.android.c2dm",
                "</queries>" to "<package android:name=\"$GMS_CORE_VENDOR_GROUP_ID.android.gms\"/></queries>",
            ).entries.fold(manifest.readText()) { text, (from, to) -> text.replace(from, to) }
        )

        document("AndroidManifest.xml").use { document ->
            val application = document.getElementsByTagName("application").item(0) as Element
            mapOf(
                "$GMS_CORE_VENDOR_GROUP_ID.android.gms.SPOOFED_PACKAGE_NAME" to spoofedPackageName,
                "$GMS_CORE_VENDOR_GROUP_ID.android.gms.SPOOFED_PACKAGE_SIGNATURE" to spoofedSignature,
                "app.revanced.MICROG_PACKAGE_NAME" to "$GMS_CORE_VENDOR_GROUP_ID.android.gms",
            ).forEach { (name, value) ->
                application.appendChild(document.createElement("meta-data").apply {
                    setAttribute("android:name", name)
                    setAttribute("android:value", value)
                })
            }
        }
    }
}

/**
 * Points Google Play services names (packages, permissions, actions, providers) in the app's
 * code at GmsCore, and reports Google Play services as available.
 */
fun applyGmsCoreSupport() {
    // Google Play services availability checks: report it as available. GmsCore is not signed
    // by Google, which these checks would report as SERVICE_INVALID. This is done before the
    // names are rewritten below, because these checks are found by the "com.google.android.gms" text.
    ServiceCheckFingerprint.methodOrNull?.returnEarly()
    GooglePlayUtilityFingerprint.methodOrNull?.returnEarly(0)
    GooglePlayServicesAvailableFingerprint.methodOrNull?.returnEarly(0)
    GooglePlayServicesSignatureCheckFingerprint.methodOrNull?.returnEarly(0)

    val exact = mutableMapOf(
        "com.google" to GMS_CORE_VENDOR_GROUP_ID,
        "com.google.android.gms" to "$GMS_CORE_VENDOR_GROUP_ID.android.gms",
        "subscribedfeeds" to "$GMS_CORE_VENDOR_GROUP_ID.subscribedfeeds",
    )
    (PERMISSIONS + ACTIONS + AUTHORITIES).forEach {
        exact[it] = it.replace("com.google", GMS_CORE_VENDOR_GROUP_ID)
    }

    fun transform(value: String): String? {
        exact[value]?.let { return it }
        if (!value.startsWith("content://")) return null
        for (authority in AUTHORITIES + "subscribedfeeds") {
            if (value.startsWith("content://$authority")) {
                val to = if (authority == "subscribedfeeds") "$GMS_CORE_VENDOR_GROUP_ID.subscribedfeeds"
                else authority.replace("com.google", GMS_CORE_VENDOR_GROUP_ID)
                return value.replace("content://$authority", "content://$to")
            }
        }
        return null
    }

    fun rewrite(fingerprint: Fingerprint, onlyExact: String? = null) {
        fingerprint.matchAllOrNull()?.forEach { match ->
            match.method.apply {
                instructions.indices.reversed().forEach { index ->
                    val instruction = getInstruction(index)
                    val value = ((instruction as? ReferenceInstruction)?.reference as? StringReference)?.string
                        ?: return@forEach
                    if (onlyExact != null && value != onlyExact) return@forEach
                    val to = transform(value) ?: return@forEach
                    val register = (instruction as OneRegisterInstruction).registerA
                    replaceInstruction(index, "const-string v$register, \"$to\"")
                }
            }
        }
    }

    exact.keys.forEach { from -> rewrite(Fingerprint(filters = listOf(string(from))), onlyExact = from) }
    AUTHORITIES.forEach { authority ->
        rewrite(Fingerprint(filters = listOf(string("content://$authority", comparison = StringComparisonType.STARTS_WITH))))
    }
}
