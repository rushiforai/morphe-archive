/*
 * Adapted from Morphe Patches (GPLv3):
 * https://github.com/MorpheApp/morphe-patches/blob/main/patches/src/main/kotlin/app/morphe/patches/shared/misc/gms/GmsCoreSupportPatch.kt
 * https://github.com/MorpheApp/morphe-patches-library/blob/main/patch-library/src/main/kotlin/app/morphe/patches/all/misc/gms/GmsCorePackageQueriesPatch.kt
 *
 * Unlike Morphe's version, which targets Google's own apps, this keeps the original package name:
 * third-party apps don't conflict with a preinstalled copy, and their Firebase projects are
 * registered under the original name.
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to Morphe contributions.
 */

package app.pebblepatches.patches.shared.gms

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.InstallerType
import app.morphe.patcher.patch.PatchAvailability
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.replaceStrings
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.string
import app.morphe.patcher.util.registersUsed
import app.morphe.patcher.util.returnEarly
import app.pebblepatches.patches.shared.gms.GmsCoreConstants.ACTIONS
import app.pebblepatches.patches.shared.gms.GmsCoreConstants.AUTHORITIES
import app.pebblepatches.patches.shared.gms.GmsCoreConstants.PERMISSIONS

private const val GMS_CORE_PACKAGE = "$GMS_CORE_VENDOR_GROUP_ID.android.gms"
private const val GMS_CORE_CONNECTION = "Lapp/pebblepatches/extension/shared/GmsCoreConnection;"
private const val GMS_CORE_PROMPT = "Lapp/pebblepatches/extension/shared/GmsCorePrompt;"
private const val GMS_CORE_MISSING_ACTIVITY = "app.pebblepatches.extension.shared.GmsCoreMissingActivity"

/**
 * Creates a patch that routes an app's Google Play services calls to GmsCore (Morphe MicroG).
 *
 * After re-signing, Google rejects the app's API keys because they are tied to the original
 * signing certificate. GmsCore reports [originalSignatureSha1] instead, and draws Google Maps
 * with its own renderer, which needs no API key.
 *
 * @param packageName The app's package name, which is kept unchanged.
 * @param originalSignatureSha1 SHA-1 of the app's original signing certificate, as lowercase hex.
 * @param compatibility The app this patch applies to.
 * @param extension The extension that contains the `app.pebblepatches.extension.shared` classes.
 * @param applicationOnCreate The app's Application.onCreate.
 * @param usesComposeMaps Whether the app uses Google's Compose Maps library; adds [mapsComposeStylePatch].
 */
fun gmsCoreSupportPatch(
    packageName: String,
    originalSignatureSha1: String,
    compatibility: Compatibility,
    extension: String,
    applicationOnCreate: Fingerprint,
    usesComposeMaps: Boolean = false,
) = patch(
    name = "GmsCore support",
    description = "Uses GmsCore (Morphe MicroG) instead of Google Play services, so maps and Google sign-in " +
            "keep working after patching. Requires Morphe MicroG 8.0.0 or later. Disables Wear OS support.",
    default = true,
) {
    compatibleWith(compatibility)

    extendWith(extension)

    if (usesComposeMaps) dependsOn(mapsComposeStylePatch(extension))

    availability { installer, _ ->
        when (installer) {
            // A mounted install keeps the original signature, so it needs no GmsCore.
            InstallerType.MOUNT -> PatchAvailability.UNAVAILABLE
            InstallerType.STANDARD, InstallerType.SHIZUKU -> PatchAvailability.ENABLED
        }
    }

    execute {
        // Play services checks would otherwise ask the user to install Google Play services.
        GooglePlayUtilityFingerprint.method.let { method ->
            // The method is static and has no wide parameters, so the index is the register number.
            val contextRegister = method.parameterTypes.indexOfFirst { it.toString() == "Landroid/content/Context;" }
            check(contextRegister >= 0) { "No Context parameter in the Play services check" }
            method.addInstructions(
                0,
                """
                    invoke-static { p$contextRegister }, $GMS_CORE_CONNECTION->getAvailability(Landroid/content/Context;)I
                    move-result p$contextRegister
                    return p$contextRegister
                """,
            )
        }
        ServiceCheckFingerprint.methodOrNull?.returnEarly()

        applicationOnCreate.method.addInstructions(
            0,
            """
                invoke-static { p0 }, $GMS_CORE_CONNECTION->clearStaleTarget(Landroid/content/Context;)V
                invoke-static { p0 }, $GMS_CORE_PROMPT->init(Landroid/content/Context;)V
            """,
        )

        // Firebase computes this header itself, so GmsCore can't spoof it. Without the original
        // fingerprint, the API key rejects Firebase Installations and push notifications fail.
        FirebaseInstallationsCertHeaderFingerprint.methodOrNull?.let { method ->
            val headerCall = FirebaseInstallationsCertHeaderFingerprint.instructionMatches[1]
            val valueRegister = headerCall.instruction.registersUsed[2]
            method.addInstruction(
                headerCall.index,
                "const-string v$valueRegister, \"${originalSignatureSha1.uppercase()}\"",
            )
        }

        val exactReplacements = listOf(
            // The Google account type.
            "com.google" to GMS_CORE_VENDOR_GROUP_ID,
            "com.google.android.gms" to GMS_CORE_PACKAGE,
        ) + (PERMISSIONS + ACTIONS + AUTHORITIES).map { fromString ->
            fromString to fromString.replace("com.google", GMS_CORE_VENDOR_GROUP_ID)
        }
        replaceStrings(exactReplacements.map { (fromString, toString) -> string(fromString) to toString })

        replaceStrings(string("content://", StringComparisonType.STARTS_WITH)) { _, _, uri ->
            AUTHORITIES.firstOrNull { uri.startsWith("content://$it") }?.let { authority ->
                uri.replace(
                    "content://$authority",
                    "content://${authority.replace("com.google", GMS_CORE_VENDOR_GROUP_ID)}",
                )
            }
        }

        resourceXml("AndroidManifest.xml").use { manifest ->
            manifest.elements().forEach { element ->
                element.attributeNames.forEach attributes@{ name ->
                    val value = element.attribute(name) ?: return@attributes
                    val replaced = value.replace(
                        "com.google.android.c2dm",
                        "$GMS_CORE_VENDOR_GROUP_ID.android.c2dm",
                    )
                    if (replaced != value) element.setAttribute(name, replaced)
                }
            }

            val application = manifest.elements("application").first()
            application.appendChild("meta-data") {
                setAttribute("android:name", "$GMS_CORE_PACKAGE.SPOOFED_PACKAGE_NAME")
                setAttribute("android:value", packageName)
            }
            application.appendChild("meta-data") {
                setAttribute("android:name", "$GMS_CORE_PACKAGE.SPOOFED_PACKAGE_SIGNATURE")
                setAttribute("android:value", originalSignatureSha1)
            }
            application.appendChild("meta-data") {
                // Every MicroG looks for this name, whatever its own package prefix is.
                setAttribute("android:name", "app.revanced.MICROG_PACKAGE_NAME")
                setAttribute("android:value", GMS_CORE_PACKAGE)
            }

            application.appendChild("activity") {
                setAttribute("android:name", GMS_CORE_MISSING_ACTIVITY)
                setAttribute("android:exported", "false")
                setAttribute("android:theme", "@android:style/Theme.DeviceDefault.NoActionBar")
            }

            // Android 11+ hides other packages unless they are declared.
            val queries = manifest.elements("queries").firstOrNull() ?: manifest.root.appendChild("queries")
            listOf(GMS_CORE_PACKAGE, "com.mgoogle.android.gms", "org.microg.gms").forEach { gmsPackage ->
                queries.appendChild("package") { setAttribute("android:name", gmsPackage) }
            }
        }
    }
}
