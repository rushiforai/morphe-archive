/*
 * Copyright 2026 smtgpm.
 * https://github.com/smtgpm/morphe-patches-smtgpm
 *
 * See the included NOTICE file for GPLv3 Section 7 terms.
 */

package app.smtgpm.patches.belote.misc.gms

import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.string
import app.morphe.patcher.util.matchAllMethodIndicesForEach
import app.morphe.patcher.util.returnEarly
import app.smtgpm.patches.belote.shared.Constants.COMPATIBILITY_BELOTE
import app.smtgpm.patches.belote.shared.Constants.PACKAGE_NAME
import app.smtgpm.patches.belote.shared.Constants.SIGNER_SHA1
import app.smtgpm.patches.belote.shared.resignFixPatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21c
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference
import org.w3c.dom.Element

private const val MORPHE = "app.morphe"
private const val LEGACY = "app.revanced"
private const val GOOGLE_ACCOUNT_TYPE = "com.google"
private const val GMS = "com.google.android.gms"

private val EXTRA_ACTIONS_AND_AUTHORITIES = setOf(
    "$GMS.auth.GOOGLE_SIGN_IN",
    "$GMS.auth.APPAUTH_SIGN_IN",
    "$GMS.auth.START_ACCOUNT_EXPORT",
    "$GMS.chimera",
    "$GMS.phenotype",
)

/**
 * Moves the Google account type, the GMS package, service actions (*.START), sign-in intents and
 * authorities to the selected MicroG installation. Binder interface descriptors, Bundle keys and c2dm/FCM push stay.
 */
private fun transform(string: String, vendor: String): String? = when {
    string == GOOGLE_ACCOUNT_TYPE -> vendor
    string == GMS -> "$vendor.android.gms"
    string.startsWith("$GMS.") && (string.endsWith(".START") || string in EXTRA_ACTIONS_AND_AUTHORITIES) ->
        string.replaceFirst("com.google", vendor)
    else -> null
}

private fun microGManifestPatch(packageName: String, signerSha1: String, selectedVendor: () -> String) = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { document ->
            val manifest = document.documentElement
            if (manifest.getAttribute("package") != packageName) {
                throw PatchException("Unexpected package ${manifest.getAttribute("package")}")
            }

            val vendor = selectedVendor()
            val microG = "$vendor.android.gms"
            val application = document.getElementsByTagName("application").item(0) as Element
            val metadata = mutableMapOf(
                "$microG.SPOOFED_PACKAGE_NAME" to packageName,
                "$microG.SPOOFED_PACKAGE_SIGNATURE" to signerSha1,
            )
            if (vendor == LEGACY) metadata["$vendor.MICROG_PACKAGE_NAME"] = microG
            metadata.forEach { (name, value) ->
                application.appendChild(
                    document.createElement("meta-data").apply {
                        setAttribute("android:name", name)
                        setAttribute("android:value", value)
                    },
                )
            }

            // Android 11+ package visibility.
            val queries = document.getElementsByTagName("queries").item(0) as? Element
                ?: document.createElement("queries").also(manifest::appendChild)
            queries.appendChild(
                document.createElement("package").apply { setAttribute("android:name", microG) },
            )
        }
    }
}

@Suppress("unused")
val microGSupportPatch = microGSupport(COMPATIBILITY_BELOTE, PACKAGE_NAME, SIGNER_SHA1)

internal fun microGSupport(target: Compatibility, packageName: String, signerSha1: String) = bytecodePatch(
    name = "MicroG support",
    description = "Allows Google sign-in through MicroG-Morphe 8+ or MicroG-RE 7.6.",
    default = target == COMPATIBILITY_BELOTE,
) {
    compatibleWith(target)

    val vendor by stringOption(
        key = "microGProvider",
        title = "MicroG provider",
        description = "Choose the version installed on the device. Changing providers requires patching again.",
        default = MORPHE,
        values = mapOf("MicroG-Morphe 8+" to MORPHE, "MicroG-RE 7.6" to LEGACY),
        required = true,
    )
    fun selectedVendor() = vendor?.takeIf { it == MORPHE || it == LEGACY }
        ?: throw PatchException("Unknown MicroG provider: $vendor")

    dependsOn(microGManifestPatch(packageName, signerSha1, ::selectedVendor))
    if (target == COMPATIBILITY_BELOTE) dependsOn(resignFixPatch)

    execute {
        val provider = selectedVendor()
        // MicroG is not signed by Google: report Play Services as available. Patched first,
        // because these fingerprints match strings that the transform below rewrites.
        GooglePlayUtilityFingerprint.method.returnEarly(0)
        ServiceCheckFingerprint.method.returnEarly()

        var transformed = 0
        string(GOOGLE_ACCOUNT_TYPE, StringComparisonType.STARTS_WITH).matchAllMethodIndicesForEach { index ->
            val instruction = getInstruction<ReferenceInstruction>(index)
            val replacement = transform((instruction.reference as StringReference).string, provider)
                ?: return@matchAllMethodIndicesForEach

            replaceInstruction(
                index,
                BuilderInstruction21c(
                    Opcode.CONST_STRING,
                    (instruction as OneRegisterInstruction).registerA,
                    ImmutableStringReference(replacement),
                ),
            )
            transformed++
        }
        if (transformed == 0) throw PatchException("No Google Play services references found")
    }
}
