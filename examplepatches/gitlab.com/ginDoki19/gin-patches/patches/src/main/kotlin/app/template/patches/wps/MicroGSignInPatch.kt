package app.template.patches.wps

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.template.patches.shared.Constants.COMPATIBILITY_WPS_OFFICE
import app.template.patches.shared.patching.addOptionMarker
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import org.w3c.dom.Element

// ============================================================================
// Google sign-in through MicroG RE
//
// WPS signs in through Google's own play-services-auth client, which it bundles
// in its dex. It asks for an id_token for the server client
//   507860335923-sttjnajpflmnsfs06143ci7eldpqbvur.apps.googleusercontent.com
// and posts that token to Kingsoft's backend.
//
// A re-signed (patched or cloned) WPS cannot use real Play services: Google
// rejects the app because the (package name, signing certificate) pair it
// presents is no longer the registered one. MicroG RE solves this by asking
// Google for the token *as the original app*: it reads the original package name
// and the SHA-1 of the original signing certificate from the calling app's
// manifest meta-data and presents those to Google. Google then sees
// cn.wps.moffice_eng signed by Kingsoft's key, exactly as the OAuth client was
// registered.
//
// So this is the whole trick, and it is why the same patch keeps working when
// the app is cloned to another package name: the identity handed to Google is
// always the ORIGINAL one, hard-coded below, never the package name the app
// currently runs under.
//
// Verified against Morphe MicroG RE 8.0.0 (package app.morphe.android.gms):
//   - package-spoof metadata is read by PackageSpoofUtils and accepts the
//     original package name plus the bare 40-character signer SHA-1;
//   - services, permissions and provider authorities use the `app.morphe.*`
//     namespace;
//   - the legacy-named `app.revanced.MICROG_PACKAGE_NAME` metadata key remains
//     part of MicroG's app-discovery/migration compatibility path, so its key is
//     intentionally retained while its value points at the new package.
// WPS Office 26.12.1 b1661, APK sha256-verified against the audited stock
// bundle; the signing certificate SHA-256 matches WPS_OFFICE_SIGNER_SHA256.
// ============================================================================

/** Package the stock app installs as. Never change: it is the registered identity. */
internal const val WPS_ORIGINAL_PACKAGE = "cn.wps.moffice_eng"

/**
 * SHA-1 of Kingsoft's signing certificate, read out of the stock APK's v2/v3
 * signing block (CN=KSO Agent, valid 2011-04-11..2038-08-27). Its SHA-256 is
 * WPS_OFFICE_SIGNER_SHA256. This is what MicroG RE forwards to Google.
 */
internal const val WPS_ORIGINAL_SIGNER_SHA1 = "7266e5a058b08d4c67214e681a463eabe4034a32"

private const val ANDROID_NS = "http://schemas.android.com/apk/res/android"

/**
 * Package visibility for the sign-in hub. WPS declares neither package in its stock manifest, so on
 * Android 11+ it cannot resolve the Play services process by name. The MicroG entry is pinned to
 * Morphe MicroG 8+; legacy `app.revanced.android.gms` is intentionally not supported.
 */
internal val PLAY_SERVICES_PACKAGES = listOf(
    "com.google.android.gms",
    MICROG_PACKAGE,
)

// ============================================================================
// Options - each step can be turned off on its own.
// ============================================================================

internal val spoofOriginalIdentityOption = booleanOption(
    key = "spoofOriginalIdentity",
    default = true,
    title = "Use WPS identity for sign-in",
    description = "Lets Google recognize WPS during sign-in through Morphe MicroG RE 8+.",
)

internal val routeGoogleServicesOption = booleanOption(
    key = "routeGoogleServices",
    default = true,
    title = "Route Google services through MicroG",
    description = "Routes WPS Google service requests through Morphe MicroG RE 8+.",
)

internal val forceAvailabilityOption = booleanOption(
    key = "forceGmsAvailability",
    default = true,
    title = "Enable Google services availability",
    description = "Lets WPS treat Morphe MicroG RE 8+ as available Google services.",
)

internal val routePushOption = booleanOption(
    key = "routePush",
    default = true,
    title = "Route notifications through MicroG",
    description = "Routes WPS push notifications through Morphe MicroG RE 8+.",
)

internal val addMicrogQueriesOption = booleanOption(
    key = "addMicrogQueries",
    default = true,
    title = "Allow WPS to find MicroG",
    description = "Lets WPS find Morphe MicroG RE 8+ on Android 11 and later.",
)

private const val WPS_MICROG_MARKER = "ginWpsMorpheMicrog8Options1661"
private const val WPS_MICROG_LEGACY_MARKER = "ginWpsMicrog1661Options"
private const val WPS_MICROG_MANIFEST_MARKER = "app.ginarena.wps.MORPHE_MICROG8_OPTIONS"
private const val WPS_MICROG_LEGACY_MANIFEST_MARKER = "app.ginarena.wps.MICROG_OPTIONS"
private const val WPS_MICROG_OWNER = "Lcom/google/android/gms/common/GooglePlayServicesUtilLight;"
private fun wpsMicrogOptionBits() = "v" + listOf(spoofOriginalIdentityOption.value, routeGoogleServicesOption.value,
    forceAvailabilityOption.value, routePushOption.value, addMicrogQueriesOption.value)
    .joinToString("") { if (it == true) "1" else "0" }

// ============================================================================
// Manifest
// ============================================================================

internal val wpsMicroGManifestPatch = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { document ->
            val manifest = document.documentElement ?: throw PatchException(
                "WPS MicroG patch: AndroidManifest.xml has no root element",
            )
            val application = document.getElementsByTagName("application").item(0) as? Element
                ?: throw PatchException("WPS MicroG patch: AndroidManifest.xml has no <application>")

            val legacyMarkerPresent = (0 until application.childNodes.length).any { index ->
                val entry = application.childNodes.item(index) as? Element
                entry?.tagName == "meta-data" &&
                    entry.getAttributeNS(ANDROID_NS, "name") == WPS_MICROG_LEGACY_MANIFEST_MARKER
            }
            if (legacyMarkerPresent) {
                throw PatchException(
                    "WPS MicroG 7.x patch detected; this patch targets Morphe MicroG 8+. " +
                        "Start from the verified stock APK.",
                )
            }

            val markerEntries = (0 until application.childNodes.length).mapNotNull { index ->
                val entry = application.childNodes.item(index) as? Element ?: return@mapNotNull null
                if (entry.tagName == "meta-data" && entry.getAttributeNS(ANDROID_NS, "name") == WPS_MICROG_MANIFEST_MARKER) entry else null
            }
            val bits = wpsMicrogOptionBits()
            if (markerEntries.isNotEmpty()) {
                if (markerEntries.size != 1 || markerEntries.single().getAttributeNS(ANDROID_NS, "value") != bits)
                    throw PatchException("WPS MicroG options changed; patch the verified stock APK instead.")
            } else {
                val elements = document.getElementsByTagName("*")
                for (i in 0 until elements.length) {
                    val attrs = elements.item(i).attributes ?: continue
                    for (j in 0 until attrs.length) {
                        if ((attrs.item(j).nodeValue ?: "").contains(MICROG_VENDOR))
                            throw PatchException("WPS MicroG manifest is already modified or unrecognized; patch the stock APK.")
                    }
                }
                val marker = document.createElement("meta-data")
                marker.setAttributeNS(ANDROID_NS, "android:name", WPS_MICROG_MANIFEST_MARKER)
                marker.setAttributeNS(ANDROID_NS, "android:value", bits)
                application.appendChild(marker)
            }

            if (spoofOriginalIdentityOption.value == true) {
                val existing = application.childNodes
                val present = (0 until existing.length).mapNotNull { index ->
                    val node = existing.item(index)
                    if (node is Element && node.tagName == "meta-data") {
                        node.getAttributeNS(ANDROID_NS, "name")
                    } else {
                        null
                    }
                }.toSet()

                mapOf(
                    "$MICROG_PACKAGE.SPOOFED_PACKAGE_NAME" to WPS_ORIGINAL_PACKAGE,
                    "$MICROG_PACKAGE.SPOOFED_PACKAGE_SIGNATURE" to WPS_ORIGINAL_SIGNER_SHA1,
                    // MicroG 8 still reads this legacy-named key for app discovery/migration.
                    "app.revanced.MICROG_PACKAGE_NAME" to MICROG_PACKAGE,
                ).forEach { (name, value) ->
                    if (name in present) return@forEach
                    val entry = document.createElement("meta-data")
                    entry.setAttributeNS(ANDROID_NS, "android:name", name)
                    entry.setAttributeNS(ANDROID_NS, "android:value", value)
                    application.appendChild(entry)
                }
            }

            if (addMicrogQueriesOption.value == true) {
                val existingQueries = document.getElementsByTagName("queries")
                val queries = if (existingQueries.length > 0) {
                    existingQueries.item(0) as Element
                } else {
                    document.createElement("queries").also { manifest.insertBefore(it, application) }
                }
                PLAY_SERVICES_PACKAGES.forEach { packageName ->
                    val alreadyDeclared = (0 until queries.childNodes.length).any { index ->
                        val node = queries.childNodes.item(index)
                        node is Element && node.tagName == "package" &&
                            node.getAttributeNS(ANDROID_NS, "name") == packageName
                    }
                    if (!alreadyDeclared) {
                        val entry = document.createElement("package")
                        entry.setAttributeNS(ANDROID_NS, "android:name", packageName)
                        queries.appendChild(entry)
                    }
                }
            }

            if (routePushOption.value == true) {
                // c2dm permissions and actions live in attributes; rewrite the whole document.
                val transformations = mapOf(
                    "com.google.android.c2dm" to MICROG_C2DM,
                )
                val elements = document.getElementsByTagName("*")
                for (i in 0 until elements.length) {
                    val attributes = elements.item(i).attributes ?: continue
                    for (j in 0 until attributes.length) {
                        val attribute = attributes.item(j)
                        val original = attribute.nodeValue ?: continue
                        val rewritten = transformations.entries.fold(original) { acc, (from, to) ->
                            acc.replace(from, to)
                        }
                        if (rewritten != original) attribute.nodeValue = rewritten
                    }
                }
            }
        }
    }
}

// ============================================================================
// Dex
// ============================================================================

/** Exact string constants, old to new. Everything else is left alone. */
private fun gmsStringReplacements(): Map<String, String> = buildMap {
    put("com.google", MICROG_VENDOR)
    put("com.google.android.gms", MICROG_PACKAGE)
    (MicroGRoutes.PERMISSIONS + MicroGRoutes.ACTIONS + MicroGRoutes.AUTHORITIES).forEach { name ->
        put(name, name.replace("com.google", MICROG_VENDOR))
    }
}

/** `content://` URIs whose authority is one of MicroG's providers. */
private fun contentUriReplacement(value: String): String? {
    if (!value.startsWith("content://")) return null
    for (authority in MicroGRoutes.AUTHORITIES) {
        val prefix = "content://$authority"
        if (value.startsWith(prefix)) {
            return "content://" + authority.replace("com.google", MICROG_VENDOR) +
                value.substring(prefix.length)
        }
    }
    return null
}

private fun replacementFor(instruction: Instruction, replacements: Map<String, String>): String? {
    if (instruction.opcode != Opcode.CONST_STRING && instruction.opcode != Opcode.CONST_STRING_JUMBO) {
        return null
    }
    val value = ((instruction as? ReferenceInstruction)?.reference as? StringReference)?.string
        ?: return null
    return replacements[value] ?: contentUriReplacement(value)
}

/**
 * Replaces a method body with a fixed one, preserving signature, annotations and
 * hidden-API flags. The register count is kept, so register references stay valid.
 */
private fun MutableClass.forceBody(method: MutableMethod, body: String, label: String) {
    // Reading `implementation` forces dexlib2 to parse the existing code item.
    // That throws on a structurally malformed body (an array payload with an
    // invalid element width), and this APK has such methods. The body is being
    // thrown away anyway, so fall back to a register frame sized from the
    // signature: parameter registers plus a generous local area. The replacement
    // bodies here only ever touch v0, so an oversized frame is harmless.
    val existingRegisters = try {
        method.implementation?.registerCount
    } catch (t: Throwable) {
        null
    }
    val registerCount = existingRegisters ?: run {
        val isStatic = (method.accessFlags and 0x8) != 0
        method.parameterTypes.size + (if (isStatic) 0 else 1) + 8
    }
    val fresh = ImmutableMethod(
        method.definingClass,
        method.name,
        method.parameters,
        method.returnType,
        method.accessFlags,
        method.annotations,
        method.hiddenApiRestrictions,
        MutableMethodImplementation(registerCount),
    ).toMutable()
    fresh.addInstructions(0, body)
    methods.remove(method)
    methods.add(fresh)
}

internal val wpsMicroGSignInPatch = bytecodePatch(
    name = "Google sign-in through MicroG RE",
    description = "Enables Google sign-in in WPS through Morphe MicroG RE 8+. A Google account is required.",
    // Off by default on purpose: on a device with real Google Play Services this
    // routing would break sign-in. This patch targets Morphe MicroG 8+ only; legacy
    // app.revanced MicroG 7.x is deliberately unsupported.
    default = false,
) {
    compatibleWith(COMPATIBILITY_WPS_OFFICE)

    dependsOn(wpsMicroGManifestPatch)

    spoofOriginalIdentityOption()
    routeGoogleServicesOption()
    forceAvailabilityOption()
    routePushOption()
    addMicrogQueriesOption()

    execute {
        val ownerMethods = classDefByOrNull(WPS_MICROG_OWNER)?.methods
            ?: throw PatchException("WPS MicroG option guard anchor missing; patch the stock APK.")
        if (ownerMethods.any { it.name.startsWith(WPS_MICROG_LEGACY_MARKER) }) {
            throw PatchException(
                "WPS MicroG 7.x patch detected; this patch targets Morphe MicroG 8+. " +
                    "Start from the verified stock APK.",
            )
        }
        val existingMarkers = ownerMethods
            .filter { it.name.startsWith(WPS_MICROG_MARKER) }.map { it.name }
        val expectedMarker = WPS_MICROG_MARKER + wpsMicrogOptionBits()
        val optionMarker = if (existingMarkers.isNotEmpty()) {
            if (existingMarkers != listOf(expectedMarker))
                throw PatchException("WPS MicroG options changed; patch the verified stock APK instead.")
            null
        } else {
            if (!wpsMicrogStockShapesMatch())
                throw PatchException("WPS MicroG availability code is already modified or unrecognized; patch the stock APK.")
            var hasMicrogString = false
            classDefForEach { cls ->
                if (!hasMicrogString) hasMicrogString = cls.methods.any { method ->
                    method.safeInstructions().any { insn ->
                        ((insn as? ReferenceInstruction)?.reference as? StringReference)?.string?.contains(MICROG_VENDOR) == true
                    }
                }
            }
            if (hasMicrogString) throw PatchException("WPS MicroG code is already modified or unrecognized; patch the stock APK.")
            expectedMarker
        }
        // Resolve these first: both match on the literal "com.google.android.gms"
        // that the rewrite below removes.
        val availability = if (forceAvailabilityOption.value == true) {
            WpsPlayServicesAvailabilityFingerprint.methodOrNull
                ?: throw PatchException(
                    "WPS MicroG patch: GooglePlayServicesUtilLight.isGooglePlayServicesAvailable " +
                        "not found. Supported build: WPS 26.12.1 (b1661).",
                )
        } else {
            null
        }
        val ensureAvailable = if (forceAvailabilityOption.value == true) {
            WpsPlayServicesEnsureFingerprint.methodOrNull
                ?: throw PatchException(
                    "WPS MicroG patch: ensurePlayServicesAvailable not found. " +
                        "Supported build: WPS 26.12.1 (b1661).",
                )
        } else {
            null
        }

        if (routeGoogleServicesOption.value == true) {
            if (optionMarker == null) {
                // An exact marker means this patch already completed with the same
                // option values. Do not rescan every instruction in every dex on a
                // repatch: besides wasting time, the stock WPS bundle is large enough
                // for repeated full-dex walks to create avoidable memory pressure.
                println(
                    "MicroG: option marker matches this configuration; Google Play services rewrite already applied. Skipping dex scan.",
                )
            } else {
                val replacements = gmsStringReplacements()

                // Collect first: classes must not be mutated while iterating them.
            //
            // Every body read here is guarded. dexlib2 parses a code item lazily,
            // so `implementation.instructions` can throw on a structurally
            // malformed method. This APK is a recompiled third-party build and
            // does contain such methods (array payloads with an invalid element
            // width). An unguarded read aborts the whole run; a guarded one just
            // skips a method that cannot contain a well-formed string reference
            // anyway.
            val targets = mutableListOf<ClassDef>()
            var skippedCorrupt = 0
            classDefForEach { classDef ->
                val hit = classDef.methods.any { method ->
                    method.safeInstructions().any { replacementFor(it, replacements) != null }
                }
                if (hit) targets += classDef
            }

            var edits = 0
            for (classDef in targets) {
                val mutableClass = mutableClassDefBy(classDef)
                for (method in mutableClass.methods) {
                    val instructions = method.safeInstructions()
                    if (instructions.isEmpty()) {
                        skippedCorrupt++
                        continue
                    }
                    instructions.forEachIndexed { index, instruction ->
                        val replacement = replacementFor(instruction, replacements) ?: return@forEachIndexed
                        val register = (instruction as OneRegisterInstruction).registerA
                        method.replaceInstruction(index, "const-string v$register, \"$replacement\"")
                        edits++
                    }
                }
            }

            if (edits == 0) {
                // Distinguish "already applied" from "layout changed". Without this,
                // re-patching an already-patched APK aborts the whole run with a
                // misleading message, and the reader has no way to tell that the
                // cause is simply that this patch had already done its work.
                var alreadyApplied = false
                classDefForEach { classDef ->
                    if (alreadyApplied) return@classDefForEach
                    alreadyApplied = classDef.methods.any { method ->
                        method.safeInstructions().any { instruction ->
                            ((instruction as? ReferenceInstruction)?.reference as? StringReference)
                                ?.string?.contains(MICROG_VENDOR) == true
                        }
                    }
                }
                if (alreadyApplied) {
                    println(
                        "MicroG: Google Play services strings are already rewritten " +
                            "($MICROG_VENDOR present, nothing left to do). Skipping the rewrite.",
                    )
                } else {
                    throw PatchException(
                        "WPS MicroG patch: no Google Play services string was rewritten and none of " +
                            "$MICROG_VENDOR is present either, so the dex layout is genuinely unexpected.",
                    )
                }
            } else {
                println("MicroG: rewrote $edits Google Play services string(s) in ${targets.size} class(es).")
            }
            }
        }

        if (availability != null) {
            val owner = mutableClassDefBy(availability.definingClass)
            owner.forceBody(
                owner.methods.single { it.name == availability.name && it.returnType == "I" && it.parameterTypes == availability.parameterTypes },
                "const/4 v0, 0x0\nreturn v0",
                "isGooglePlayServicesAvailable",
            )
        }
        if (ensureAvailable != null) {
            val owner = mutableClassDefBy(ensureAvailable.definingClass)
            owner.forceBody(
                owner.methods.single { it.name == ensureAvailable.name && it.returnType == "V" && it.parameterTypes == ensureAvailable.parameterTypes },
                "return-void",
                "ensurePlayServicesAvailable",
            )
        }

        addOptionMarker(WPS_MICROG_OWNER, optionMarker)
        println(
            "MicroG: identity is $WPS_ORIGINAL_PACKAGE signed by $WPS_ORIGINAL_SIGNER_SHA1; " +
                "MicroG RE must be installed as $MICROG_PACKAGE.",
        )
    }
}
