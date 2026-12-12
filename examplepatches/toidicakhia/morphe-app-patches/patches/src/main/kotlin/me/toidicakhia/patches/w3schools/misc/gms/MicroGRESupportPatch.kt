// patches/src/main/kotlin/me/toidicakhia/patches/w3schools/misc/gms/MicroGRESupportPatch.kt
package me.toidicakhia.patches.w3schools.misc.gms

import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.InstallerType
import app.morphe.patcher.patch.PatchAvailability
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.stringOption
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
import me.toidicakhia.patches.w3schools.misc.gms.GmsConstants.GMS_CORE_VENDOR_GROUP_ID
import me.toidicakhia.patches.w3schools.misc.gms.GmsConstants.QUERIES_PACKAGES
import me.toidicakhia.patches.w3schools.misc.pairip.pairipLicenseBypassPatch
import me.toidicakhia.patches.w3schools.shared.Constants.CATEGORY_INTEGRATIONS
import me.toidicakhia.patches.w3schools.shared.Constants.COMPATIBILITY_W3SCHOOLS
import me.toidicakhia.patches.w3schools.shared.Constants.W3S_PACKAGE_NAME
import me.toidicakhia.patches.w3schools.shared.Constants.W3S_SIGNATURE_SHA1
import me.toidicakhia.patches.w3schools.shared.stubReturnInt
import me.toidicakhia.patches.w3schools.shared.stubReturnNull
import me.toidicakhia.patches.w3schools.shared.stubVoid
import org.w3c.dom.Document
import org.w3c.dom.Element

private val PACKAGE_PREFIX_REGEX = Regex("""^[a-zA-Z][a-zA-Z0-9_]*(\.[a-zA-Z][a-zA-Z0-9_]*)+$""")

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

internal object MicroGREResourceSession {
    @Volatile
    var pending: Pair<String, Map<String, String>>? = null

    fun reset() {
        pending = null
    }
}

internal fun applyMicroGManifestEdits(
    doc: Document,
    vendorGroupId: String,
    permissionReplacements: Map<String, String>,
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

    doc.addMetaData("$gmsCorePackageName.SPOOFED_PACKAGE_NAME", W3S_PACKAGE_NAME)
    doc.addMetaData("$gmsCorePackageName.SPOOFED_PACKAGE_SIGNATURE", W3S_SIGNATURE_SHA1)
    doc.addMetaData("$vendorGroupId.MICROG_PACKAGE_NAME", gmsCorePackageName)
}

private val microGREResourcePatch = resourcePatch {
    execute {
        MicroGREResourceSession.reset()
    }

    finalize {
        try {
            val (vendorGroupId, permissionReplacements) = MicroGREResourceSession.pending ?: return@finalize
            document("AndroidManifest.xml").use { manifest ->
                applyMicroGManifestEdits(manifest, vendorGroupId, permissionReplacements)
            }
        } finally {
            MicroGREResourceSession.reset()
        }
    }
}

@Suppress("unused")
val microGRESupportPatch = bytecodePatch(
    name = "MicroG-RE support",
    description = "Redirects Google Play Services and Credential Manager to MicroG-RE (or a custom GmsCore vendor group ID) " +
        "with package and signature spoofing so Google Sign-In works on re-signed builds. Applied at APK build time (not runtime-toggleable).",
    default = false,
) {
    compatibleWith(COMPATIBILITY_W3SCHOOLS)
    category(CATEGORY_INTEGRATIONS)

    val gmsCoreVendorGroupId by stringOption(
        key = "gmsCoreVendorGroupId",
        default = GMS_CORE_VENDOR_GROUP_ID,
        values = mapOf(
            "MicroG-RE (app.revanced)" to "app.revanced",
            "Vanced microG (com.mgoogle)" to "com.mgoogle",
            "Upstream microG (org.microg)" to "org.microg",
        ),
        title = "GmsCore vendor group ID",
        description = "Package prefix of the installed GmsCore / MicroG provider (e.g. app.revanced -> app.revanced.android.gms).",
        required = true,
        validator = { isValidVendorGroupId(it) },
    )

    availability { installer, _ ->
        when (installer) {
            InstallerType.MOUNT -> PatchAvailability.UNAVAILABLE
            InstallerType.STANDARD, InstallerType.SHIZUKU -> PatchAvailability.DISABLED
        }
    }

    dependsOn(pairipLicenseBypassPatch, microGREResourcePatch)

    execute {
        val vendorGroupId = gmsCoreVendorGroupId?.trim()?.takeIf { it.isNotEmpty() } ?: GMS_CORE_VENDOR_GROUP_ID
        val gmsCorePackageName = "$vendorGroupId.android.gms"

        // Resolve and stub methods before rewriting "com.google.android.gms" strings in bytecode.
        if (!GooglePlayUtilityFingerprint.stubReturnInt(0)) {
            throw PatchException("Could not find GooglePlayUtilityFingerprint.")
        }
        ServiceCheckFingerprint.stubVoid()

        // Force Android 14+ CredentialManager through CredentialProviderPlayServicesImpl -> MicroG.
        TryCreatePostUProviderFingerprint.stubReturnNull()

        val permissionReplacements: Map<String, String> = GmsConstants.PERMISSIONS.associateWith { perm ->
            perm.replaceFirst("com.google", vendorGroupId)
        }
        val exactReplacements: Map<String, String> = buildMap {
            put("com.google", vendorGroupId)
            put("com.google.android.gms", gmsCorePackageName)
            putAll(permissionReplacements)
            (GmsConstants.ACTIONS + GmsConstants.AUTHORITIES).forEach { value ->
                put(value, value.replaceFirst("com.google", vendorGroupId))
            }
        }
        val authorityReplacements: Map<String, String> = GmsConstants.AUTHORITIES.associateWith { authority ->
            authority.replaceFirst("com.google", vendorGroupId)
        }

        val candidateTypes = LinkedHashSet<String>()
        for (key in exactReplacements.keys) {
            classDefByStrings(key, StringComparisonType.EQUALS).forEach { candidateTypes.add(it.type) }
        }
        for (authority in GmsConstants.AUTHORITIES) {
            classDefByStrings("content://$authority", StringComparisonType.STARTS_WITH)
                .forEach { candidateTypes.add(it.type) }
        }

        for (type in candidateTypes) {
            val classDef = classDefBy(type)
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

            val mutCls = mutableClassDefBy(type)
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

        MicroGREResourceSession.pending = vendorGroupId to permissionReplacements
    }
}
