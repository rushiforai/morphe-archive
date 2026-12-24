package dev.rea.morphe.patches.common

/**
 * Shared pinned workflow planning for native-bearing apps.
 *
 * Spec interpretation, site counts, duplicate-entry validation, certificate binding, and the
 * transaction call live here so every host plans the same jobs.
 */
internal interface PinnedWorkflowSpec {
    val packageName: String
    val versionName: String
    val targetDex: String
    val dexTargets: List<PinnedDexTarget>
    val nativePatches: List<NativeLibrarySpec>
    val expectedDexSites: Int
    val expectedNativeSites: Int
}

internal object PinnedWorkflow {
    private val CERTIFICATE_SHA1 = Regex("[0-9a-f]{40}")

    fun requiredEntries(spec: PinnedWorkflowSpec): List<String> {
        require(spec.targetDex.isSafeEntryName()) { "unsafe target DEX entry name" }
        require(spec.expectedDexSites >= 0 && spec.expectedNativeSites >= 0) { "negative site count" }
        val entries = ArrayList<String>()
        entries += spec.targetDex
        for (library in spec.nativePatches) {
            require(library.entry.isSafeEntryName()) { "unsafe native entry name" }
            require(entries.add(library.entry)) { "duplicate native library entry ${library.entry}" }
        }
        return entries
    }

    fun jobs(spec: PinnedWorkflowSpec, certificateSha1: String): List<PatchJobSpec> {
        requiredEntries(spec)
        require(CERTIFICATE_SHA1.matches(certificateSha1)) { "invalid certificate SHA-1 binding" }
        val dexSites = spec.dexTargets.sumOf { it.sites.size }
        require(dexSites == spec.expectedDexSites) {
            "${spec.packageName} spec expected ${spec.expectedDexSites} DEX sites, found $dexSites"
        }
        val nativeSites = spec.nativePatches.sumOf { it.sites.size }
        require(nativeSites == spec.expectedNativeSites) {
            "${spec.packageName} spec expected ${spec.expectedNativeSites} native sites, found $nativeSites"
        }
        val jobs = ArrayList<PatchJobSpec>()
        jobs += DexPatchJob(
            spec.targetDex,
            spec.dexTargets,
            certificateReference = null,
            certificateSha1 = certificateSha1,
        )
        for (library in spec.nativePatches) jobs += ElfPatchJob(library.entry, library.sites)
        return jobs
    }

    fun plan(
        spec: PinnedWorkflowSpec,
        inputs: Map<String, ByteArray>,
        certificateSha1: String,
        budget: AdmissionBudget,
        host: HostCapabilities,
    ): StagedPatch {
        val jobs = jobs(spec, certificateSha1)
        require(inputs.keys == requiredEntries(spec).toSet()) { "pinned workflow inputs mismatch" }
        return PatchTransaction.plan(inputs = inputs, jobs = jobs, budget = budget, host = host)
    }

    private fun String.isSafeEntryName(): Boolean =
        isNotBlank() && !startsWith("/") && !endsWith("/") && '\\' !in this && ':' !in this &&
            none(Char::isISOControl) && split('/').all { it.isNotEmpty() && it != "." && it != ".." }
}
