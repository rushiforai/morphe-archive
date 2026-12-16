// patches/src/main/kotlin/me/toidicakhia/patches/shared/gms/MicroGSupport.kt
package me.toidicakhia.patches.shared.gms

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.findMutableMethodOf
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21c
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction31c
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference
import me.toidicakhia.patches.util.addMetaData
import me.toidicakhia.patches.shared.gms.GmsConstants.QUERIES_PACKAGES
import org.w3c.dom.Document
import org.w3c.dom.Element

private val PACKAGE_PREFIX_REGEX = Regex("""^[a-zA-Z][a-zA-Z0-9_]*(\.[a-zA-Z][a-zA-Z0-9_]*)+$""")
internal val CERT_SHA1_HEX = Regex("^[0-9A-Fa-f]{40}$")

internal fun isValidSha1Hex(value: String?): Boolean =
    CERT_SHA1_HEX.matches(value?.trim().orEmpty())

internal fun isValidVendorGroupId(value: String?): Boolean {
    val trimmed = value?.trim() ?: return false
    if (!PACKAGE_PREFIX_REGEX.matches(trimmed)) return false
    return trimmed != "com.google" && !trimmed.startsWith("com.google.")
}

internal fun rewriteGmsString(
    value: String,
    exactReplacements: Map<String, String>,
    authorityReplacements: Map<String, String>,
): String? = exactReplacements[value] ?: if (value.startsWith("content://")) {
    val authorityEnd = value.indexOfAny(charArrayOf('/', '?', '#'), startIndex = 10)
        .let { if (it == -1) value.length else it }
    val authority = value.substring(10, authorityEnd)
    val replacementAuthority = authorityReplacements[authority]
    if (replacementAuthority != null) {
        "content://$replacementAuthority${value.substring(authorityEnd)}"
    } else {
        null
    }
} else {
    null
}

/**
 * Hands the vendor group ID and permission rewrites from a MicroG bytecode
 * patch to its companion resource patch, plus the package name and signing
 * certificate SHA-1 the installed GmsCore should spoof for this app. Only
 * one app is patched per run, so a single holder serves every app using it.
 */
internal object MicroGResourceSession {
    @Volatile
    var pending: Pair<String, Map<String, String>>? = null

    @Volatile
    var spoofedPackageName: String = ""

    @Volatile
    var spoofedSignatureSha1: String = ""

    fun reset() {
        pending = null
        spoofedPackageName = ""
        spoofedSignatureSha1 = ""
    }
}

internal val microGResourcePatch = resourcePatch {
    execute {
        MicroGResourceSession.reset()
    }

    finalize {
        try {
            val (vendorGroupId, permissionReplacements) = MicroGResourceSession.pending ?: return@finalize
            document("AndroidManifest.xml").use { manifest ->
                applyMicroGManifestEdits(
                    manifest,
                    vendorGroupId,
                    permissionReplacements,
                    MicroGResourceSession.spoofedPackageName,
                    MicroGResourceSession.spoofedSignatureSha1,
                )
            }
        } finally {
            MicroGResourceSession.reset()
        }
    }
}

internal fun applyMicroGManifestEdits(
    doc: Document,
    vendorGroupId: String,
    permissionReplacements: Map<String, String>,
    spoofedPackageName: String,
    spoofedSignatureSha1: String,
) {
    val gmsCorePackageName = "$vendorGroupId.android.gms"

    val allElements = doc.getElementsByTagName("*")
    for (i in 0 until allElements.length) {
        val element = allElements.item(i) as? Element ?: continue
        val attrs = element.attributes ?: continue
        for (j in 0 until attrs.length) {
            val attr = attrs.item(j) ?: continue
            val value = attr.nodeValue ?: continue
            val updated = permissionReplacements[value]
                ?: if (value.contains("com.google.android.c2dm")) {
                    value.replace("com.google.android.c2dm", "$vendorGroupId.android.c2dm")
                } else {
                    null
                }
            if (updated != null && updated != value) {
                attr.nodeValue = updated
            }
        }
    }

    val queries = doc.getElementsByTagName("queries").item(0) as? Element
        ?: doc.createElement("queries").also { doc.documentElement.appendChild(it) }
    val existingQueryPackages = mutableSetOf<String>()
    val queryChildren = queries.childNodes
    for (i in 0 until queryChildren.length) {
        val child = queryChildren.item(i) as? Element ?: continue
        if (child.tagName == "package") {
            child.getAttribute("android:name").takeIf { it.isNotEmpty() }?.let(existingQueryPackages::add)
        }
    }
    (listOf(gmsCorePackageName) + QUERIES_PACKAGES).distinct()
        .filterNot { it in existingQueryPackages }
        .forEach { packageName ->
            val pkgEl = doc.createElement("package")
            pkgEl.setAttribute("android:name", packageName)
            queries.appendChild(pkgEl)
        }

    doc.addMetaData("$gmsCorePackageName.SPOOFED_PACKAGE_NAME", spoofedPackageName)
    doc.addMetaData("$gmsCorePackageName.SPOOFED_PACKAGE_SIGNATURE", spoofedSignatureSha1)
    doc.addMetaData("$vendorGroupId.MICROG_PACKAGE_NAME", gmsCorePackageName)
}

/**
 * Exact string-literal replacements from stock GMS identifiers to the
 * GmsCore vendor group ID: the vendor package itself, permissions,
 * service actions, content authorities, and the AndroidX Credentials
 * Google ID token option type (see [GmsConstants.CREDENTIAL_TYPES]).
 */
internal fun microGExactStringReplacements(
    vendorGroupId: String,
    permissionReplacements: Map<String, String>,
): Map<String, String> = buildMap {
    put("com.google", vendorGroupId)
    put("com.google.android.gms", "$vendorGroupId.android.gms")
    putAll(permissionReplacements)
    (GmsConstants.ACTIONS + GmsConstants.AUTHORITIES + GmsConstants.CREDENTIAL_TYPES).forEach { value ->
        put(value, value.replaceFirst("com.google", vendorGroupId))
    }
}

private const val PRE_U_MIN_GMS_APK_VERSION = 252400000

/**
 * CredentialProviderPlayServicesImpl.onGetCredential routing gate in
 * AndroidX credentials-play-services: after checking
 * isAvailableOnDevice(252400000) the provider picks its flow from the
 * result register. Ported from upstream Morphe's GmsCore credential
 * routing (MorpheApp/morphe-patches, via hxreborn/morphe-patches
 * PlayServicesCredentialProviderPatch.kt): forcing the result to
 * false keeps routing on the Play Services sign-in path that GmsCore
 * implements instead of the gated path that fails without stock GMS.
 * Newer AndroidX credentials versions removed the literal/gate, so
 * this is a no-op there (matchOrNull); callers with pinned
 * fingerprints (Claude) cover those builds separately.
 */
internal object PlayServicesGetCredentialRoutingFingerprint : Fingerprint(
    name = "onGetCredential",
    returnType = "V",
    filters = listOf(
        literal(PRE_U_MIN_GMS_APK_VERSION),
        methodCall(name = "isAvailableOnDevice", parameters = listOf("I"), returnType = "Z"),
        opcode(Opcode.MOVE_RESULT, location = MatchAfterImmediately()),
    ),
)

/**
 * Applies [PlayServicesGetCredentialRoutingFingerprint] when present.
 * Must run before [rewriteMicroGStrings], like the other GMS
 * availability/routing fingerprints that match on stock GMS shapes.
 */
context(patchContext: BytecodePatchContext)
internal fun patchPlayServicesCredentialRouting() {
    PlayServicesGetCredentialRoutingFingerprint.matchOrNull()?.let { match ->
        val (_, _, availabilityResult) = match.instructionMatches
        val register = (availabilityResult.instruction as OneRegisterInstruction).registerA
        match.method.addInstruction(availabilityResult.index + 1, "const/4 v$register, 0x0")
    }
}

/**
 * Rewrites every GMS package, permission, service-action and content
 * authority string literal in the dex from `com.google.*` to the GmsCore
 * vendor group ID. Callers should resolve their GMS-availability
 * fingerprints first: those match on the original package string.
 *
 * Returns the permission replacements for the manifest companion patch.
 */
context(patchContext: BytecodePatchContext)
internal fun rewriteMicroGStrings(vendorGroupId: String): Map<String, String> {
    val permissionReplacements: Map<String, String> = GmsConstants.PERMISSIONS.associateWith { perm ->
        perm.replaceFirst("com.google", vendorGroupId)
    }
    val exactReplacements = microGExactStringReplacements(vendorGroupId, permissionReplacements)
    val authorityReplacements: Map<String, String> = GmsConstants.AUTHORITIES.associateWith { authority ->
        authority.replaceFirst("com.google", vendorGroupId)
    }

    val candidateTypes = LinkedHashSet<String>()
    for (key in exactReplacements.keys) {
        patchContext.classDefByStrings(key, StringComparisonType.EQUALS).forEach { candidateTypes.add(it.type) }
    }
    for (authority in GmsConstants.AUTHORITIES) {
        patchContext.classDefByStrings("content://$authority", StringComparisonType.STARTS_WITH)
            .forEach { candidateTypes.add(it.type) }
    }

    for (type in candidateTypes) {
        val classDef = patchContext.classDefBy(type)
        val hitsByMethod = ArrayList<Pair<Method, List<Pair<Int, String>>>>()
        for (method in classDef.methods) {
            val insns = method.implementation?.instructions ?: continue
            var methodHits: ArrayList<Pair<Int, String>>? = null
            insns.forEachIndexed { index, ins ->
                if (ins.opcode != Opcode.CONST_STRING && ins.opcode != Opcode.CONST_STRING_JUMBO) return@forEachIndexed
                val value = ((ins as ReferenceInstruction).reference as? StringReference)?.string ?: return@forEachIndexed
                val replacement = rewriteGmsString(value, exactReplacements, authorityReplacements)
                if (replacement != null && replacement != value) {
                    val hits = methodHits ?: ArrayList<Pair<Int, String>>().also { methodHits = it }
                    hits.add(index to replacement)
                }
            }
            methodHits?.let { hitsByMethod.add(method to it) }
        }
        if (hitsByMethod.isEmpty()) continue

        val mutCls = patchContext.mutableClassDefBy(type)
        for ((origMethod, replacements) in hitsByMethod) {
            val mutMethod = mutCls.findMutableMethodOf(origMethod)
            val insns = mutMethod.implementation?.instructions ?: continue
            for ((index, replacement) in replacements) {
                val ins = insns[index]
                val reg = (ins as OneRegisterInstruction).registerA
                val replacementIns = if (ins.opcode == Opcode.CONST_STRING_JUMBO) {
                    BuilderInstruction31c(
                        Opcode.CONST_STRING_JUMBO,
                        reg,
                        ImmutableStringReference(replacement),
                    )
                } else {
                    BuilderInstruction21c(
                        Opcode.CONST_STRING,
                        reg,
                        ImmutableStringReference(replacement),
                    )
                }
                mutMethod.replaceInstruction(index, replacementIns)
            }
        }
    }

    return permissionReplacements
}
