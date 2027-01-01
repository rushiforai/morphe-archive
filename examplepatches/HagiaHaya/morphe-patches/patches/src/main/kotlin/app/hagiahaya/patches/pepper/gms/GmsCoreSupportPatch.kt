/*
 * Based on the GmsCore support patch of Morphe Patches, changed for Pepper.
 * https://github.com/MorpheApp/morphe-patches
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.hagiahaya.patches.pepper.gms

import app.hagiahaya.patches.pepper.gms.Constants.ACTIONS
import app.hagiahaya.patches.pepper.gms.Constants.AUTHORITIES
import app.hagiahaya.patches.pepper.gms.Constants.CREDENTIAL_TYPES
import app.hagiahaya.patches.pepper.gms.Constants.PERMISSIONS
import app.hagiahaya.patches.shared.Constants.COMPATIBILITY_PEPPER_SITES
import app.hagiahaya.patches.shared.requireExtensionMethods
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.anyInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.packageMetadata
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.replaceStrings
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.string
import app.morphe.patcher.util.findInstructionIndicesReversed
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.registersUsed
import app.morphe.patcher.util.returnEarly
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/**
 * SHA-1 of the certificate each original app is signed with, by package name.
 * Google sign-in is set up for it only, so GmsCore presents it to Google in place of the one of the
 * patched app, and Firebase sends it to Google.
 */
private val ORIGINAL_SIGNATURES = mapOf(
    "com.tippingcanoe.pepperpl" to "e72704b9a996f089948d827f1b826d109d7590d6",
    "com.tippingcanoe.peppernl" to "e72704b9a996f089948d827f1b826d109d7590d6",
    "com.dealabs.apps.android" to "2c639ca18abfaf991d978d77ed3756b0c37adb7f",
    "com.tippingcanoe.mydealz" to "cec6e01bc3d03d640852009bb7c1fd016c031055",
    "com.tippingcanoe.hukd" to "95553d7a6618a34690472e2849d1abd3225f0c6e",
    "com.chollometro" to "e72704b9a996f089948d827f1b826d109d7590d6",
    "com.preisjaeger" to "1d027afbe0a56876c77cc318d372f40857a726a6",
    "com.tippingcanoe.promodescuentos" to "e72704b9a996f089948d827f1b826d109d7590d6",
    "com.pepperdeals" to "ebf99808ed715ba8407237bd70efd9bbc9990a85",
    "se.pepperdeals" to "d1407369b1e70df0e73193f253bbacf35483963d",
)

/**
 * Package name of the app being patched, which GmsCore presents to Google.
 */
private val originalPackageName get() = packageMetadata.packageName

/**
 * SHA-1 of the certificate of the app being patched.
 */
private val originalSignature
    get() = ORIGINAL_SIGNATURES[originalPackageName]
        ?: throw PatchException("No certificate known for $originalPackageName")

private const val EXTENSION_CLASS = "Lapp/hagiahaya/extension/pepper/GmsCoreSupportPatch;"

/**
 * Job of the extension that keeps GmsCore connected for the push notifications of the app.
 */
private const val CONNECTION_JOB_CLASS = "app.hagiahaya.extension.pepper.GmsCoreConnectionJob"

/**
 * Vendor group of Morphe MicroG 8.0 and newer, the GmsCore that Morphe patched apps use.
 * MicroG-RE 7 and older is another app, with the vendor group "app.revanced".
 */
private const val GMS_CORE_VENDOR_GROUP_ID = "app.morphe"

private const val GMS_CORE_PACKAGE_NAME = "$GMS_CORE_VENDOR_GROUP_ID.android.gms"

private const val RECEIVE_BOOT_COMPLETED_PERMISSION = "android.permission.RECEIVE_BOOT_COMPLETED"

/**
 * ConnectionResult.SUCCESS of the Google Play services library.
 */
private const val CONNECTION_RESULT_SUCCESS = 0

private const val ANDROID_13_SDK_INT = 33

/**
 * Header in which Firebase sends the SHA-1 of the certificate of the app to Google.
 */
internal const val ANDROID_CERT_HEADER = "X-Android-Cert"

/**
 * Makes GmsCore present the original package name and signature of the app to Google,
 * lets the app see GmsCore and receive push notifications from it, and adds the job that keeps
 * GmsCore connected, so the notifications of the app come without opening it.
 */
private val gmsCoreSupportResourcePatch = patch {
    execute {
        resourceXml("AndroidManifest.xml").use { manifest ->
            val application = manifest.elements("application").first()

            // GmsCore presents the original package name and signature to Google.
            mapOf(
                "$GMS_CORE_PACKAGE_NAME.SPOOFED_PACKAGE_NAME" to originalPackageName,
                "$GMS_CORE_PACKAGE_NAME.SPOOFED_PACKAGE_SIGNATURE" to originalSignature,
            ).forEach { (name, value) ->
                application.appendChild("meta-data") {
                    setAttribute("android:name", name)
                    setAttribute("android:value", value)
                }
            }

            // Unlike Google Play services, GmsCore is not visible to other apps by default.
            val queries = manifest.elements("queries").firstOrNull() ?: manifest.root.appendChild("queries")
            queries.appendChild("package") {
                setAttribute("android:name", GMS_CORE_PACKAGE_NAME)
            }

            application.appendChild("service") {
                setAttribute("android:name", CONNECTION_JOB_CLASS)
                setAttribute("android:permission", "android.permission.BIND_JOB_SERVICE")
                setAttribute("android:exported", "false")
            }

            // The job is kept when the phone restarts, which needs the permission.
            if (manifest.root.children("uses-permission").none {
                    it.attribute("android:name") == RECEIVE_BOOT_COMPLETED_PERMISSION
                }
            ) {
                manifest.root.appendChild("uses-permission") {
                    setAttribute("android:name", RECEIVE_BOOT_COMPLETED_PERMISSION)
                }
            }

            // Receive push notifications from GmsCore.
            manifest.elements().forEach { element ->
                element.attributeNames.forEach { name ->
                    val value = element.attribute(name)
                    if (value != null && value.startsWith("com.google.android.c2dm.")) {
                        element.setAttribute(name, value.toGmsCore())
                    }
                }
            }
        }
    }
}

@Suppress("unused")
val gmsCoreSupportPatch = patch(
    name = "GmsCore support",
    description = "Allows signing in with Google and receiving notifications " +
        "by using Morphe MicroG instead of Google Play services.",
    default = true
) {
    compatibleWith(*COMPATIBILITY_PEPPER_SITES)

    dependsOn(gmsCoreSupportResourcePatch)

    extendWith("extensions/extension.mpe")

    execute {
        requireExtensionMethods(
            EXTENSION_CLASS,
            "checkGmsCore",
            "resetPushRegistration",
            "setRequestProperty",
            "addRequestProperty",
            "getOriginalCertificateHash",
        )

        // GmsCore is not signed by Google, so report it as available. Matched before
        // replacing the package name of Google Play services, which the method uses.
        GooglePlayServicesUtilLightAvailabilityFingerprint.method.returnEarly(CONNECTION_RESULT_SUCCESS)

        useGmsCore()

        spoofFirebaseCertificate()

        // Make the app register for push notifications through GmsCore again, once for each installation of
        // GmsCore, since a push token only works with the one that issued it. A push token the
        // app got from Google Play services, before it used GmsCore, belongs to Google Play services,
        // which then receives the notifications but delivers them with an action the patched app does
        // not receive. Firebase keeps using the cached token for a week, and after that GmsCore cannot
        // register the same Firebase installation again (Google answers INTERNAL_SERVER_ERROR), so
        // notifications never come back on their own.
        // Builds of Pepper patched without GmsCore support got their push token from Google Play services.
        FirebaseInitProviderOnCreateFingerprint.method.addInstruction(
            0,
            "invoke-static/range { p0 .. p0 }, $EXTENSION_CLASS->" +
                    "resetPushRegistration(Landroid/content/ContentProvider;)V"
        )

        // Report the provider of the Android framework as unavailable, so Credential Manager
        // signs in with Google through its Google Play services provider, which GmsCore handles.
        FrameworkCredentialProviderAvailabilityFingerprint.method.returnEarly(false)

        // Read the response of GmsCore in the format of Android 13, which it answers with.
        HandleGetCredentialResponseFingerprint.let {
            val sdkInt = it.instructionMatches.first()
            val register = sdkInt.getInstruction<OneRegisterInstruction>().registerA

            it.method.replaceInstruction(sdkInt.index, "const/16 v$register, $ANDROID_13_SDK_INT")
        }

        // Ask to install GmsCore if it is missing.
        MainActivityOnCreateFingerprint.method.addInstruction(
            0,
            "invoke-static/range { p0 .. p0 }, $EXTENSION_CLASS->checkGmsCore(Landroid/app/Activity;)V"
        )
    }
}

/**
 * Makes the Google Play services library of the app use GmsCore instead of Google Play services.
 */
private fun useGmsCore() {
    val exactStrings = setOf("com.google", "com.google.android.gms") +
            PERMISSIONS + ACTIONS + AUTHORITIES + CREDENTIAL_TYPES

    replaceStrings(
        exactStrings.map { string(it) } + string("content://", StringComparisonType.STARTS_WITH)
    ) { _, _, string ->
        when {
            string in exactStrings -> string.toGmsCore()
            // Content URIs of Google Play services providers.
            AUTHORITIES.any { string.startsWith("content://$it") } -> string.toGmsCore()
            else -> null
        }
    }
}

private fun String.toGmsCore() = replaceFirst("com.google", GMS_CORE_VENDOR_GROUP_ID)

/**
 * setRequestProperty(String, String) and addRequestProperty(String, String) of a URL connection.
 */
private val setRequestPropertyFilter = anyInstruction(
    *arrayOf("setRequestProperty", "addRequestProperty").map { name ->
        methodCall(
            // Also HttpURLConnection and HttpsURLConnection.
            definingClass = "URLConnection;",
            name = name,
            parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;"),
            returnType = "V",
        )
    }.toTypedArray()
)

/**
 * Makes Firebase send the certificate of the original app to Google, instead of the one
 * the patched app is signed with. An app can restrict its API key to its own certificate,
 * and Google then rejects the requests of the patched app, so it gets no Firebase installation
 * and no push token, and no notifications.
 *
 * Every request header the methods that name the header set goes through the extension, which
 * replaces the value of this header only. Firebase also names the header to build an io.grpc
 * Metadata.Key for its gRPC services, such as In-App Messaging, which sets no header of a connection.
 */
private fun spoofFirebaseCertificate() {
    // Firebase sends the hash in uppercase hexadecimal digits.
    GetOriginalCertificateHashFingerprint.method.returnEarly(originalSignature.uppercase())

    var replacedCalls = 0
    AndroidCertHeaderFingerprint.matchAll().forEach { match ->
        match.method.apply {
            findInstructionIndicesReversed(setRequestPropertyFilter).forEach { index ->
                val call = getInstruction(index)
                val name = call.getReference<MethodReference>()!!.name
                // The connection and the arguments, in the same registers.
                val registers = call.registersUsed
                val invoke = if (call is RegisterRangeInstruction) {
                    "invoke-static/range { v${registers.first()} .. v${registers.last()} }"
                } else {
                    "invoke-static { ${registers.joinToString { "v$it" }} }"
                }
                replaceInstruction(
                    index,
                    "$invoke, $EXTENSION_CLASS->$name(Ljava/net/URLConnection;Ljava/lang/String;Ljava/lang/String;)V"
                )
                replacedCalls++
            }
        }
    }

    // If the app names the header but sets it in a way none of the calls above matched, it would keep
    // sending the certificate of the patched app, so fail instead of silently breaking push.
    if (replacedCalls == 0) {
        throw PatchException("Could not find where Firebase sets $ANDROID_CERT_HEADER")
    }
}
