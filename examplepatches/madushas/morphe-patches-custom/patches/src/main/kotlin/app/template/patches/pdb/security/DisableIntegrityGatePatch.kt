package app.template.patches.pdb.security

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.pdb.PdbAnchors
import app.template.patches.shared.Constants.PDB_COMPATIBILITY
import app.template.patches.shared.enablePhaseAiStatus
import app.template.patches.shared.patchLog
import app.template.patches.shared.returnEarly
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

/**
 * Pdb's own `LocalSecurityManager` class (obfuscated in 2.145.0) decides whether
 * the install source is the Play Store and whether the APK signer matches the
 * hard-coded original certificate. On every re-signed Morphe build both fail;
 * the app then sets the local-ban flag and shows "Unauthorized install" /
 * "Invalid Device" alerts (`BannedAlert`).
 *
 * We resolve the security class by its stable log tag literal
 * `LocalSecurityManager` and rewrite only its two `(Context)Z` probes:
 *
 *  - the install-source probe (references `getInstallSourceInfo` /
 *    `getInstallerPackageName`) returns true;
 *  - the signer probe (references `getApkContentsSigners`) returns true.
 *
 * This removes only the client-side false positive. The server's
 * `/api/v2/integrity` endpoint and Play Integrity attestation still run; no
 * server response is spoofed and an actual server ban/restriction still applies.
 */
@Suppress("unused")
val pdbDisableIntegrityGatePatch = bytecodePatch(
    name = "Disable local install & signature gate",
    description = "Neutralises Pdb's client-side install-source/signing-certificate probes " +
        "that flag re-signed builds as tampered (Invalid Device/BannedAlert). The server's " +
        "/api/v2/integrity Play Integrity attestation still runs; no server response is spoofed.",
    default = true,
) {
    category("Security")
    compatibleWith(PDB_COMPATIBILITY)
    extendWith("extensions/extension.mpe")

    execute {
        enablePhaseAiStatus("${PdbAnchors.EXTENSION_PREFIX}PdbSettingsStatus;", "integrityGate")
        var securityType: String? = null
        classDefForEach { def ->
            if (securityType != null) return@classDefForEach
            val hasTag = def.methods.any { method ->
                val impl = method.implementation ?: return@any false
                impl.instructions.any { instruction ->
                    val ref = (instruction as? ReferenceInstruction)?.reference
                    ref is StringReference && ref.string == PdbAnchors.LOCAL_SECURITY_MANAGER
                }
            }
            if (hasTag) securityType = def.type
        }
        val type = securityType
            ?: throw PatchException("Pdb LocalSecurityManager class (log-tag literal) not found — re-audit")
        val mutable = mutableClassDefBy(type)

        fun probe(references: Set<String>): app.morphe.patcher.util.proxy.mutableTypes.MutableMethod? =
            mutable.methods.firstOrNull { method ->
                if (method.returnType != "Z" || method.parameterTypes.size != 1 ||
                    method.parameterTypes[0].toString() != "Landroid/content/Context;"
                ) {
                    return@firstOrNull false
                }
                val impl = method.implementation ?: return@firstOrNull false
                impl.instructions.any { instruction ->
                    val ref = (instruction as? ReferenceInstruction)?.reference as? MethodReference
                    ref != null && ref.name in references
                }
            }

        val installerProbe = probe(setOf("getInstallSourceInfo", "getInstallerPackageName"))
            ?: throw PatchException("Pdb install-source probe not found in $type — re-audit")
        val signerProbe = probe(setOf("getApkContentsSigners"))
            ?: throw PatchException("Pdb signer probe not found in $type — re-audit")

        installerProbe.returnEarly(true)
        signerProbe.returnEarly(true)
        patchLog("Pdb local integrity gate: neutralised 2 probes in $type")
    }
}
