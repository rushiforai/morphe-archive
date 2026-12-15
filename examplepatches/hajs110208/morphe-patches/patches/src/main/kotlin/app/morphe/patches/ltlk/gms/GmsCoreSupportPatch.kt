/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches
 *
 * Original hard forked code:
 * https://github.com/ReVanced/revanced-patches/commit/724e6d61b2ecd868c1a9a37d465a688e83a74799
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to Morphe contributions.
 */

package app.morphe.patches.ltlk.gms

import app.morphe.patches.ltlk.originalCertificate
import app.morphe.patches.ltlk.ltlkCompatibility
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import org.w3c.dom.Element
import java.security.MessageDigest
import java.util.logging.Logger

/**
 * Vendor id of MicroG-RE.
 */
private const val VENDOR = "app.revanced"
private const val GMS_CORE_PACKAGE_NAME = "$VENDOR.android.gms"

/**
 * MicroG-RE and the other MicroG variants the app may need to see.
 */
internal val MICROG_PACKAGE_NAMES = listOf(
    GMS_CORE_PACKAGE_NAME,
    "com.mgoogle.android.gms",
    "org.microg.gms",
)

private fun String.toVendor() = replaceFirst("com.google", VENDOR)

/**
 * Credential type of "Sign in with Google" through Credential Manager. MicroG-RE only answers
 * requests of the renamed type. The keys inside the request and response keep their names.
 */
private const val GOOGLE_ID_TOKEN_CREDENTIAL =
    "com.google.android.libraries.identity.googleid.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL"

private val stringReplacements: Map<String, String> = buildMap {
    put("com.google", VENDOR)
    put("com.google.android.gms", GMS_CORE_PACKAGE_NAME)
    put(GOOGLE_ID_TOKEN_CREDENTIAL, GOOGLE_ID_TOKEN_CREDENTIAL.toVendor())

    with(GmsCoreConstants) {
        (PERMISSIONS + ACTIONS + AUTHORITIES).forEach { put(it, it.toVendor()) }
    }
}

private val contentUriReplacements =
    GmsCoreConstants.AUTHORITIES.map { "content://$it" to "content://${it.toVendor()}" }

private fun replacementFor(string: String): String? {
    stringReplacements[string]?.let { return it }

    if (!string.startsWith("content://")) return null

    return contentUriReplacements
        .firstOrNull { (from, _) -> string == from || string.startsWith("$from/") }
        ?.let { (from, to) -> to + string.removePrefix(from) }
}

private fun Method.hasReplaceableString() = implementation?.instructions?.any {
    val string = ((it as? ReferenceInstruction)?.reference as? StringReference)?.string
    string != null && replacementFor(string) != null
} == true

/**
 * Log messages of the Play Services availability check. Unlike the helpers it may or may not have
 * inlined, the check itself always keeps some of these, even when its names are obfuscated.
 */
private val AVAILABILITY_CHECK_MESSAGES = listOf(
    "requires Google Play services",
    "requires the Google Play Store",
    "requires Google Play Store",
    "Google Play services out of date",
    "Google Play services signature invalid",
)

private fun Method.isAvailabilityCheck(): Boolean {
    if (!AccessFlags.STATIC.isSet(accessFlags) || returnType != "I") return false

    val parameters = parameterTypes.map { it.toString() }
    if (parameters != listOf("Landroid/content/Context;") &&
        parameters != listOf("Landroid/content/Context;", "I")
    ) return false

    return implementation?.instructions?.any { instruction ->
        val string = ((instruction as? ReferenceInstruction)?.reference as? StringReference)?.string
        string != null && AVAILABILITY_CHECK_MESSAGES.any { it in string }
    } == true
}

private val gmsCoreManifestPatch = resourcePatch {
    execute {
        val packageName = packageMetadata.packageName
        val signature = MessageDigest.getInstance("SHA-1")
            .digest(originalCertificate())
            .joinToString("") { "%02x".format(it) }

        document("AndroidManifest.xml").use { document ->
            val manifest = document.documentElement
            val application = document.getElementsByTagName("application").item(0) as? Element
                ?: throw PatchException("<application> not found in AndroidManifest.xml")

            // Rename the GMS permissions, actions and authorities that the app declares it uses.
            val elements = document.getElementsByTagName("*")
            for (i in 0 until elements.length) {
                val element = elements.item(i) as Element
                val attributes = element.attributes

                for (j in 0 until attributes.length) {
                    val attribute = attributes.item(j)
                    val value = attribute.nodeValue
                    attribute.nodeValue = if (value.startsWith("com.google.android.c2dm")) {
                        value.toVendor()
                    } else if (attribute.nodeName == "android:authorities" && element.tagName == "provider" &&
                        (element.parentNode as? Element)?.tagName == "queries"
                    ) {
                        // Providers the app looks up, not the ones it declares itself.
                        value.split(";").joinToString(";") {
                            if (it in GmsCoreConstants.AUTHORITIES) it.toVendor() else it
                        }
                    } else if (attribute.nodeName == "android:name") {
                        // Only exact matches, so meta-data such as com.google.android.gms.version is kept.
                        stringReplacements[value].takeIf { element.tagName != "meta-data" } ?: value
                    } else {
                        value
                    }
                }
            }

            // GmsCore reads this to act as if the request came from the original app.
            mapOf(
                "$GMS_CORE_PACKAGE_NAME.SPOOFED_PACKAGE_NAME" to packageName,
                "$GMS_CORE_PACKAGE_NAME.SPOOFED_PACKAGE_SIGNATURE" to signature,
                "$VENDOR.MICROG_PACKAGE_NAME" to GMS_CORE_PACKAGE_NAME,
            ).forEach { (name, value) ->
                application.appendChild(
                    document.createElement("meta-data").apply {
                        setAttribute("android:name", name)
                        setAttribute("android:value", value)
                    }
                )
            }

            // Make GmsCore visible to the app on Android 11 and newer.
            val queries = (0 until manifest.childNodes.length)
                .mapNotNull { manifest.childNodes.item(it) as? Element }
                .firstOrNull { it.tagName == "queries" }
                ?: document.createElement("queries").also { manifest.appendChild(it) }

            val visiblePackages = (0 until queries.childNodes.length)
                .mapNotNull { queries.childNodes.item(it) as? Element }
                .filter { it.tagName == "package" }
                .map { it.getAttribute("android:name") }
                .toSet()

            (MICROG_PACKAGE_NAMES - visiblePackages).forEach { microG ->
                queries.appendChild(
                    document.createElement("package").apply {
                        setAttribute("android:name", microG)
                    }
                )
            }
        }
    }
}

@Suppress("unused")
val gmsCoreSupportPatch = bytecodePatch(
    name = "GmsCore support",
    description = "Allows the app to use MicroG-RE instead of Google Play Services, so Google " +
            "services can keep working with the re-signed app. Requires MicroG-RE to be installed.",
    default = false,
) {
    compatibleWith(ltlkCompatibility)
    dependsOn(gmsCoreManifestPatch)

    execute {
        // Skip the Play Services availability checks, which reject MicroG-RE
        // because it is not signed by Google.
        val checkClassTypes = mutableListOf<String>()
        classDefForEach { classDef ->
            if (classDef.methods.any { it.isAvailabilityCheck() }) checkClassTypes.add(classDef.type)
        }

        val availabilityChecks = checkClassTypes.flatMap { type ->
            mutableClassDefBy(type).methods.filter { it.isAvailabilityCheck() }
        } + listOfNotNull(GooglePlayUtilityFingerprint.methodOrNull)

        availabilityChecks.distinct().forEach {
            it.addInstructions(
                0,
                """
                    const/4 v0, 0x0
                    return v0
                """,
            )
        }

        if (availabilityChecks.isEmpty()) {
            Logger.getLogger("GmsCore support").warning(
                "Could not find the Google Play Services availability check. " +
                        "The app may report that Google Play Services is missing.",
            )
        }

        // Missing from apps that obfuscate or do not include it.
        ServiceCheckFingerprint.methodOrNull?.addInstructions(0, "return-void")

        // Collect first, because classes cannot be made mutable while iterating over them.
        val classTypes = mutableListOf<String>()
        classDefForEach { classDef ->
            if (!classDef.type.startsWith("Lapp/morphe/") && classDef.methods.any { it.hasReplaceableString() }) {
                classTypes.add(classDef.type)
            }
        }

        if (classTypes.isEmpty()) {
            throw PatchException("The app does not appear to use Google Play Services")
        }

        classTypes.forEach { type ->
            mutableClassDefBy(type).methods.forEach { method ->
                val instructions = method.implementation?.instructions?.toList() ?: return@forEach

                instructions.forEachIndexed instruction@{ index, instruction ->
                    val string = ((instruction as? ReferenceInstruction)?.reference as? StringReference)?.string
                        ?: return@instruction
                    val replacement = replacementFor(string) ?: return@instruction
                    val register = (instruction as OneRegisterInstruction).registerA

                    method.replaceInstruction(index, "const-string v$register, \"$replacement\"")
                }
            }
        }
    }
}
