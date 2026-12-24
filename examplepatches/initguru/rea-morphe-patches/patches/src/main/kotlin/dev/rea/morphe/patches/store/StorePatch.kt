package dev.rea.morphe.patches.store

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.packageMetadata
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import dev.rea.morphe.patches.common.DiagnosticCode
import dev.rea.morphe.patches.common.MorpheHost
import dev.rea.morphe.patches.common.PinnedWorkflow
import dev.rea.morphe.patches.common.STORE_PACKAGE_NAME
import dev.rea.morphe.patches.common.STORE_SPEC_MODE
import dev.rea.morphe.patches.common.STORE_SPEC_RESOURCE
import dev.rea.morphe.patches.common.STORE_VERSION_NAME
import dev.rea.morphe.patches.common.StoreSpec
import dev.rea.morphe.patches.common.StoreSpecLoader
import dev.rea.morphe.patches.common.StoreWorkflow
import dev.rea.morphe.patches.common.ValidationPhase
import dev.rea.morphe.patches.common.compatibilityTargets
import dev.rea.morphe.patches.common.currentSigningCertificateSha1
import dev.rea.morphe.patches.common.failDiagnostic
import dev.rea.morphe.patches.common.selectStoreSpec
import java.io.File
import java.io.InputStream

private val STORE_COMPATIBILITY = Compatibility(
    packageName = STORE_PACKAGE_NAME,
    name = "Store",
    apkFileType = ApkFileType.APK,
    targets = compatibilityTargets(STORE_SPEC_MODE, setOf(STORE_VERSION_NAME)),
)

val storePatch = patch(
    name = "Store Patch",
    description = "Removes Store guard, root, and app-signature checks in DEX and native code.",
    default = true,
) {
    compatibleWith(STORE_COMPATIBILITY)

    val allowUnverifiedVersionOption = booleanOption(
        key = "allowUnverifiedVersion",
        default = false,
        title = "Allow unverified app versions",
        description = "When this patch bundle registers a portable spec for Store, allow applying it to versions not " +
            "listed as tested. Requires a complete preflight and leaves the host publication guarantee unchanged.",
    )

    execute {
        val spec = openBundledResource(STORE_SPEC_RESOURCE).use { StoreSpecLoader.load(it) }
        val selection = selectStoreSpec(
            spec = spec,
            packageName = packageMetadata.packageName,
            versionName = packageMetadata.versionName,
            allowUnverifiedVersion = allowUnverifiedVersionOption.value == true,
        )
        // Current bundles select PINNED. If a portable registration is bundled later, its portable
        // targets reach PatchTransaction.plan without host-verified authorization and fail closed
        // with TRUST_REQUIRED before any resource write.
        applyStoreSpec(selection.registration.payload)
    }
}

private fun applyStoreSpec(spec: StoreSpec) {
    val budget = MorpheHost.admissionBudget
    val effectiveCertificateSha1 = currentSigningCertificateSha1() ?: spec.defaultCertificateSha1
    val requiredEntries = PinnedWorkflow.requiredEntries(spec)
    val resourceFiles = LinkedHashMap<String, File>()
    for (entry in requiredEntries) resourceFiles[entry] = resourceFile(entry)

    val sortedFiles = resourceFiles.entries.sortedBy { it.key }
    var declared = 0L
    for ((_, file) in sortedFiles) {
        val length = file.length()
        if (length < 0L || declared > Long.MAX_VALUE - length) {
            failDiagnostic(ValidationPhase.ADMISSION, DiagnosticCode.ADMISSION_EXCEEDED, detail = "input bytes")
        }
        declared += length
    }
    MorpheHost.checkShellTotals(declared, declared, budget)

    var used = 0L
    val inputs = LinkedHashMap<String, ByteArray>()
    for ((entry, file) in sortedFiles) {
        val bytes = MorpheHost.readBounded(file, budget.maxInputBytes - used, entry)
        used += bytes.size.toLong()
        inputs[entry] = bytes
    }
    // Store has no shell-resident payload arrays; in-place writes preserve every entry's length.
    MorpheHost.checkCombinedWorkBudget(0L, used, used, budget)

    val staged = StoreWorkflow.plan(
        spec = spec,
        inputs = inputs,
        certificateSha1 = effectiveCertificateSha1,
        budget = budget,
        host = MorpheHost.capabilities,
    )
    for ((entry, file) in resourceFiles) {
        file.writeBytes(staged.bytes(entry)!!)
    }
}

private fun openBundledResource(path: String): InputStream {
    val normalized = path.removePrefix("/")
    return StoreSpecLoader::class.java.classLoader?.getResourceAsStream(normalized)
        ?: throw IllegalStateException("Bundled Store resource not found: $normalized")
}
