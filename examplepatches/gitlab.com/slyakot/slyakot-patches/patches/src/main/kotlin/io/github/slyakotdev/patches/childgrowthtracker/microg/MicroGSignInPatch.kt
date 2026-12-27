package io.github.slyakotdev.patches.childgrowthtracker.microg

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.replaceStrings
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.string
import app.morphe.patcher.util.registersUsed
import io.github.slyakotdev.patches.childgrowthtracker.misc.installValidationBypassPatch
import io.github.slyakotdev.patches.childgrowthtracker.shared.Constants.COMPATIBILITY_CHILD_GROWTH_TRACKER

/** Package prefix of Morphe MicroG 8.0 and later. MicroG RE 7 and older used `app.revanced`. */
private const val MICROG_VENDOR_GROUP_ID = "app.morphe"

private const val ORIGINAL_PACKAGE_NAME = "com.abqappsource.childgrowthtracker"

/**
 * SHA-1 of the original Child Growth Tracker signing certificate
 * (`CN=Tyler Voskuilen, O=ABQ App Source`).
 */
private const val ORIGINAL_SIGNATURE_SHA1 = "6052f40276dbf50187aa2413e01bdabc5cad43a4"

@Suppress("unused")
val microGSignInPatch = patch(
    name = "MicroG sign-in support",
    description = "Routes Google Play services and Credential Manager Google sign-in to Morphe MicroG " +
        "(app.morphe.android.gms). Install MicroG 8.0+ and open it once before signing in. " +
        "MicroG RE 7 and older no longer work with this patch. " +
        "Keep the Clone app patch enabled if you want to keep the original app installed.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CHILD_GROWTH_TRACKER)

    dependsOn(installValidationBypassPatch)

    execute {
        // 1. Let MicroG's user-installed Google ID credential provider answer the app's
        //    Credential Manager request on Android 14+.
        val systemProviderCall = CredentialManagerGoogleIdFingerprint.instructionMatches.last()
        val booleanArgumentRegister = systemProviderCall.instruction.registersUsed.last()
        CredentialManagerGoogleIdFingerprint.method.replaceInstruction(
            systemProviderCall.index - 1,
            "const/4 v$booleanArgumentRegister, 0x0",
        )

        // 2. Redirect Google Play services strings to MicroG. The credential type is also
        //    redirected because MicroG's Google ID provider uses the app.morphe prefix.
        val replacements = linkedMapOf<String, String>()

        fun addReplacement(from: String, to: String) {
            replacements.putIfAbsent(from, to)
        }

        addReplacement("com.google", MICROG_VENDOR_GROUP_ID)
        addReplacement("com.google.android.gms", "$MICROG_VENDOR_GROUP_ID.android.gms")

        (MICROG_GMS_STRINGS + MICROG_CREDENTIAL_STRINGS).forEach { original ->
            addReplacement(original, original.replace("com.google", MICROG_VENDOR_GROUP_ID))
        }

        replaceStrings(replacements.map { (from, to) -> string(from) to to })

        // 3. Manifest support: make MicroG visible to package queries on Android 11+,
        //    redirect C2DM manifest entries, and attach the original package/signature
        //    metadata that MicroG uses to emulate the original app.
        resourceXml("AndroidManifest.xml").use { manifest ->
            manifest.elements().forEach { element ->
                element.attributeNames.forEach attributes@{ name ->
                    val value = element.attribute(name) ?: return@attributes
                    val replaced = value.replace(
                        "com.google.android.c2dm",
                        "$MICROG_VENDOR_GROUP_ID.android.c2dm",
                    )
                    if (replaced != value) element.setAttribute(name, replaced)
                }
            }

            manifest.elements("queries").firstOrNull()?.appendChild("package") {
                setAttribute("android:name", "$MICROG_VENDOR_GROUP_ID.android.gms")
            }

            val application = manifest.elements("application").first()
            application.appendChild("meta-data") {
                setAttribute(
                    "android:name",
                    "$MICROG_VENDOR_GROUP_ID.android.gms.SPOOFED_PACKAGE_NAME",
                )
                setAttribute("android:value", ORIGINAL_PACKAGE_NAME)
            }
            application.appendChild("meta-data") {
                setAttribute(
                    "android:name",
                    "$MICROG_VENDOR_GROUP_ID.android.gms.SPOOFED_PACKAGE_SIGNATURE",
                )
                setAttribute("android:value", ORIGINAL_SIGNATURE_SHA1)
            }
        }
    }
}
