package app.hamu86.patches.twitch.gms

import app.hamu86.patches.twitch.shared.Constants.COMPATIBILITY_TWITCH
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.replaceStrings
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.string
import app.morphe.patcher.util.registersUsed
import app.morphe.patcher.util.returnEarly
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val TWITCH_PACKAGE_NAME = "tv.twitch.android.app"

/** SHA-1 of the signing certificate of the original Twitch app. */
private const val TWITCH_SIGNATURE = "8c68c13822723a2b1fa844bed340031beb1f9463"

/** Package name prefix of MicroG-RE, the GmsCore Morphe YouTube uses. */
private const val GMS_CORE_VENDOR_GROUP_ID = "app.revanced"
private const val GMS_CORE_PACKAGE_NAME = "$GMS_CORE_VENDOR_GROUP_ID.android.gms"

/**
 * Push notifications (Firebase Cloud Messaging) only work for the app with the original signature.
 * A patched app has another signature, so Google Play services never gives it a push token.
 *
 * This patch makes the app use GmsCore (MicroG-RE) instead of Google Play services.
 * GmsCore registers for push notifications with the package name and signature of the original app,
 * like it does for Morphe YouTube.
 *
 * The package name of the app is not changed, so the app keeps its data and links.
 *
 * Based on the GmsCore support patch of Morphe patches (GPLv3).
 */
@Suppress("unused")
val gmsCoreSupportPatch = patch(
    name = "GmsCore support",
    description = "Makes push notifications, like stream live notifications, work in the patched app " +
            "by using MicroG-RE instead of Google Play services. MicroG-RE must be installed. " +
            "Chromecast and Google sign in may not work.",
    default = true
) {
    compatibleWith(COMPATIBILITY_TWITCH)

    execute {
        // region Code.

        // Google Play services is available. GmsCore is not signed by Google.
        GooglePlayUtilityFingerprint.method.returnEarly(0)

        // Send every Google Play services call to GmsCore.
        val exactReplacements = listOf(
            "com.google" to GMS_CORE_VENDOR_GROUP_ID,
            "com.google.android.gms" to GMS_CORE_PACKAGE_NAME,
        ) + (GmsConstants.PERMISSIONS + GmsConstants.ACTIONS + GmsConstants.AUTHORITIES).map { fromString ->
            fromString to fromString.replace("com.google", GMS_CORE_VENDOR_GROUP_ID)
        }
        replaceStrings(exactReplacements.map { (fromString, toString) -> string(fromString) to toString })

        val authorityPrefixes = GmsConstants.AUTHORITIES.map { "content://$it" to it }
        replaceStrings(string("content://", StringComparisonType.STARTS_WITH)) { _, _, value ->
            authorityPrefixes.firstOrNull { (prefix, _) -> value.startsWith(prefix) }?.let { (prefix, authority) ->
                value.replace(prefix, "content://" + authority.replace("com.google", GMS_CORE_VENDOR_GROUP_ID))
            }
        }

        // Firebase Installations sends the signature of the app. Send the signature of the original app.
        FirebaseInstallationsRequestFingerprint.let { fingerprint ->
            fingerprint.method.apply {
                val certStringIndex = fingerprint.instructionMatches[1].index
                val instructions = implementation!!.instructions.toList()
                val headerCallIndex = (certStringIndex + 1 until instructions.size).first { index ->
                    val instruction = instructions[index]
                    instruction.opcode == Opcode.INVOKE_VIRTUAL &&
                            ((instruction as ReferenceInstruction).reference as MethodReference).name ==
                            "addRequestProperty"
                }
                // Registers: the connection, the header name, the header value.
                val valueRegister = instructions[headerCallIndex].registersUsed[2]
                addInstruction(
                    headerCallIndex,
                    "const-string v$valueRegister, \"${TWITCH_SIGNATURE.uppercase()}\""
                )
            }
        }

        // endregion

        // region Manifest.

        resourceXml("AndroidManifest.xml").use { manifest ->
            // Push notification permissions and intent actions of GmsCore.
            val transformations = mapOf(
                "com.google.android.c2dm" to "$GMS_CORE_VENDOR_GROUP_ID.android.c2dm",
            )
            manifest.elements().forEach { element ->
                element.attributeNames.forEach attributes@{ name ->
                    val value = element.attribute(name) ?: return@attributes
                    var replaced = value
                    transformations.forEach { (from, to) -> replaced = replaced.replace(from, to) }
                    if (replaced != value) element.setAttribute(name, replaced)
                }
            }

            // Android 11+ hides other apps unless they are declared.
            val queries = manifest.elements("queries").firstOrNull()
                ?: manifest.root.appendChild("queries")
            queries.appendChild("package") {
                setAttribute("android:name", GMS_CORE_PACKAGE_NAME)
            }

            // GmsCore uses the original package name and signature for this app.
            val application = manifest.elements("application").first()
            application.appendChild("meta-data") {
                setAttribute("android:name", "$GMS_CORE_PACKAGE_NAME.SPOOFED_PACKAGE_NAME")
                setAttribute("android:value", TWITCH_PACKAGE_NAME)
            }
            application.appendChild("meta-data") {
                setAttribute("android:name", "$GMS_CORE_PACKAGE_NAME.SPOOFED_PACKAGE_SIGNATURE")
                setAttribute("android:value", TWITCH_SIGNATURE)
            }
            application.appendChild("meta-data") {
                setAttribute("android:name", "app.revanced.MICROG_PACKAGE_NAME")
                setAttribute("android:value", GMS_CORE_PACKAGE_NAME)
            }
        }

        // endregion
    }
}
