/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches
 *
 * Original hard forked code:
 * https://github.com/ReVanced/revanced-patches/commit/724e6d61b2ecd868c1a9a37d465a688e83a74799
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to Morphe contributions.
 */

package app.jofslash.patches.shared

import app.jofslash.patches.shared.GmsCoreLists.ACTIONS
import app.jofslash.patches.shared.GmsCoreLists.AUTHORITIES
import app.jofslash.patches.shared.GmsCoreLists.PERMISSIONS
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatch
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import org.w3c.dom.Element
import java.util.logging.Logger

/** Package prefix of MicroG-RE 8.0 and newer. MicroG-RE 7.x and older used "app.revanced". */
private const val VENDOR = "app.morphe"
private const val GMS_CORE_PACKAGE = "$VENDOR.android.gms"

/**
 * Strings only GooglePlayServicesUtilLight.isGooglePlayServicesAvailable(Context, int) has. Some apps
 * strip the first log message, so the second one is a fallback.
 */
private val AVAILABILITY_STRINGS = setOf(
    "The Google Play services resources were not found. " +
            "Check your project configuration to ensure that the resources are included.",
    " requires Google Play services, but they're missing when getting application info.",
)

/** Maps a Google Play services string to its MicroG-RE counterpart, or null to keep it. */
private fun gmsCoreString(value: String): String? {
    if (value == "com.google") return VENDOR
    if (value == "com.google.android.gms") return GMS_CORE_PACKAGE
    if (value in PERMISSIONS || value in ACTIONS || value in AUTHORITIES) {
        return value.replace("com.google", VENDOR)
    }
    if (value.startsWith("content://")) {
        AUTHORITIES.firstOrNull { value.startsWith("content://$it") }?.let {
            return value.replace("content://$it", "content://" + it.replace("com.google", VENDOR))
        }
    }
    return null
}

/**
 * Makes isGooglePlayServicesAvailable say yes (0, SUCCESS). It checks that Play services is signed by Google,
 * and MicroG-RE has its own signature. Some apps strip it; then there is nothing to do.
 */
private fun BytecodePatchContext.allowMicroG(): Int {
    val owners = mutableListOf<ClassDef>()
    classDefForEach { classDef ->
        if (classDef.methods.any(::isAvailabilityCheck)) owners += classDef
    }
    var changed = 0
    owners.forEach { classDef ->
        mutableClassDefBy(classDef).methods.filter(::isAvailabilityCheck).forEach {
            it.returnInt(0)
            changed++
        }
    }
    return changed
}

private fun isAvailabilityCheck(method: com.android.tools.smali.dexlib2.iface.Method): Boolean {
    // R8 may inline the static GooglePlayServicesUtilLight method into
    // GoogleApiAvailabilityLight.isGooglePlayServicesAvailable(Context, int), whose order is (int, Context).
    if (method.returnType != "I") return false
    if (method.parameterTypes.map { it.toString() }.sorted() != listOf("I", "Landroid/content/Context;")) return false
    return method.implementation?.instructions?.any { insn ->
        ((insn as? ReferenceInstruction)?.reference as? StringReference)?.string in AVAILABILITY_STRINGS
    } == true
}

/**
 * Turns off androidx.credentials' Android 14+ provider (CredentialProviderFrameworkImpl), which asks
 * the system, and so Google Play services directly, for "Sign in with Google". androidx then falls
 * back to its Play services provider, which the strings above point at MicroG-RE.
 */
private fun BytecodePatchContext.preferPlayServicesCredentials(): Int {
    val owners = mutableListOf<ClassDef>()
    classDefForEach { classDef ->
        if (classDef.methods.any(::isFrameworkAvailability) && classDef.methods.any { method ->
                method.implementation?.instructions?.any { insn ->
                    ((insn as? ReferenceInstruction)?.reference as? StringReference)?.string == "credential"
                } == true
            }
        ) owners += classDef
    }
    var changed = 0
    owners.forEach { classDef ->
        mutableClassDefBy(classDef).methods.filter(::isFrameworkAvailability).forEach {
            it.returnBoolean(false)
            changed++
        }
    }
    return changed
}

private fun isFrameworkAvailability(method: com.android.tools.smali.dexlib2.iface.Method) =
    method.name == "isAvailableOnDevice" && method.returnType == "Z" && method.parameterTypes.isEmpty()

private const val PLAY_SERVICES_CREDENTIALS = "Landroidx/credentials/playservices/CredentialProviderPlayServicesImpl;"

/**
 * androidx.credentials' Play services provider uses the newer identitycredentials API, which MicroG-RE
 * doesn't serve, when Play services is at least 25.24 (PRE_U_MIN_GMS_APK_VERSION). The availability
 * check above says yes to every version, so make the provider's own check say no from that version on;
 * it then signs in through the older Identity API, which MicroG-RE does serve.
 */
private fun BytecodePatchContext.keepOlderCredentialsApi(): Int {
    val classDef = mutableClassDefByOrNull(PLAY_SERVICES_CREDENTIALS) ?: return 0
    var changed = 0
    classDef.methods.filter { method ->
        method.name == "isAvailableOnDevice" && method.returnType == "Z" &&
                method.parameterTypes.map { it.toString() } == listOf("I")
    }.forEach { method ->
        method.requireLocalRegisters(1)
        method.addInstructions(
            0,
            """
                const v0, $NEWEST_SERVED_VERSION
                if-lt p1, v0, :served
                const/4 v0, 0x0
                return v0
                :served
                nop
            """,
        )
        changed++
    }
    return changed
}

/** PRE_U_MIN_GMS_APK_VERSION of androidx.credentials-play-services-auth. */
private const val NEWEST_SERVED_VERSION = 252400000

/**
 * A "GmsCore support" patch for an app that signs in with Google through Play services.
 * MicroG-RE answers Google with [packageName] and [signature] (SHA-1 of the maker's certificate),
 * which is what the app's Google sign-in client is registered for.
 */
internal fun microGSupportPatch(
    compatibility: Compatibility,
    packageName: String,
    signature: String,
): BytecodePatch {
    val resources = resourcePatch {
        execute {
            editManifest { document ->
                // Push messages and permissions come from MicroG-RE instead of Play services. The
                // advertising ID permission stays, so "Remove unneeded permissions" still finds it.
                val all = document.getElementsByTagName("*")
                for (i in 0 until all.length) {
                    val attributes = (all.item(i) as Element).attributes
                    for (j in 0 until attributes.length) {
                        val attribute = attributes.item(j)
                        val value = attribute.nodeValue
                        when {
                            value in AD_PERMISSIONS -> Unit
                            value.contains("com.google.android.c2dm") ->
                                attribute.nodeValue = value.replace("com.google.android.c2dm", "$VENDOR.android.c2dm")
                            value in PERMISSIONS ->
                                attribute.nodeValue = value.replace("com.google", VENDOR)
                        }
                    }
                }

                document.setMetaData("$GMS_CORE_PACKAGE.SPOOFED_PACKAGE_NAME", packageName)
                document.setMetaData("$GMS_CORE_PACKAGE.SPOOFED_PACKAGE_SIGNATURE", signature)
                // Every MicroG uses this key; MicroG-RE 8.0 reads it to find apps still patched for 7.x.
                document.setMetaData("app.revanced.MICROG_PACKAGE_NAME", GMS_CORE_PACKAGE)

                // Android 11+ only lets the app see MicroG-RE when it is listed in <queries>.
                val manifest = document.documentElement
                val application = document.getElementsByTagName("application").item(0) as Element
                val queries = document.getElementsByTagName("queries").item(0) as Element?
                    ?: document.createElement("queries").also { manifest.insertBefore(it, application) }
                queries.appendChild(
                    document.createElement("package").apply { setAttribute("android:name", GMS_CORE_PACKAGE) }
                )
            }
        }
    }

    return bytecodePatch(
        name = "GmsCore support",
        description = "Makes signing in with Google and push notifications work through MicroG-RE instead of " +
                "Google Play services. A patched app can't sign in with Google through Play services, because " +
                "it is no longer signed by its maker. Needs MicroG-RE installed, with your Google account added " +
                "to it; without it, every other way to sign in still works.",
        default = true,
    ) {
        category("App")
        compatibleWith(compatibility)
        dependsOn(resources)

        execute {
            val log = Logger.getLogger("GmsCoreSupport")
            log.info("Moved ${replaceStrings(::gmsCoreString)} Play services strings to MicroG-RE")
            log.info("Changed ${allowMicroG()} Play services availability checks")
            log.info("Turned off ${preferPlayServicesCredentials()} Android 14+ credential providers")
            log.info("Kept ${keepOlderCredentialsApi()} Play services credential providers on the older API")
        }
    }
}
