package dev.rea.morphe.patches.common

import java.security.MessageDigest
import java.util.Collections

internal data class AdmissionBudget(
    val maxInputBytes: Long,
    val maxWorkBytes: Long,
    val maxStagedBytes: Long,
)

internal data class HostCapabilities(
    val exclusiveSnapshot: Boolean,
    val privateStaging: Boolean,
    val noImplicitRepackaging: Boolean,
    val validatesStagedOutputs: Boolean,
    val singlePublication: Boolean,
    val rollback: Boolean,
) {
    val atomicPublicationSupported: Boolean
        get() = exclusiveSnapshot && privateStaging && noImplicitRepackaging &&
            validatesStagedOutputs && singlePublication && rollback
}

internal enum class GuaranteeScope { IN_MEMORY_MATERIALIZATION, HOST_ATOMIC_PUBLICATION }

internal fun requireAdmissionBudget(budget: AdmissionBudget, vararg sizes: Long) {
    if (budget.maxInputBytes < 0 || budget.maxWorkBytes < 0 || budget.maxStagedBytes < 0 ||
        sizes.any { it < 0L }
    ) {
        failDiagnostic(ValidationPhase.ADMISSION, DiagnosticCode.INVALID_VALUE, detail = "admission budget")
    }
}

internal fun admissionExceeded(detail: String): Nothing =
    failDiagnostic(ValidationPhase.ADMISSION, DiagnosticCode.ADMISSION_EXCEEDED, detail = detail)

internal fun addAdmissionCopies(total: Long, bytes: Long, copies: Int): Long {
    var reserved = total
    repeat(copies) {
        if (reserved > Long.MAX_VALUE - bytes) admissionExceeded("work bytes")
        reserved += bytes
    }
    return reserved
}

/**
 * Validates transaction admission before any snapshot, plan, or output allocation.
 *
 * Work reservation covers the worst-case live sum: [inputBytes] (caller-retained inputs),
 * two copies of [claimedBytes] (transaction and planner snapshots), and two copies of [stagedBytes]
 * (materialized output and staged defensive copy), i.e. `inputBytes + 2*claimedBytes + 2*stagedBytes`.
 * The sum is computed without overflow; exceeding the budget rejects instead of catching OOM.
 */
internal fun requireAdmissionTotals(
    inputBytes: Long,
    claimedBytes: Long,
    stagedBytes: Long,
    budget: AdmissionBudget,
) {
    requireAdmissionBudget(budget, inputBytes, claimedBytes, stagedBytes)
    if (inputBytes > budget.maxInputBytes) admissionExceeded("input bytes")
    if (stagedBytes > budget.maxStagedBytes) admissionExceeded("staged bytes")

    var reserved = addAdmissionCopies(inputBytes, claimedBytes, 2)
    reserved = addAdmissionCopies(reserved, stagedBytes, 2)
    if (reserved > budget.maxWorkBytes) admissionExceeded("work bytes")
}

internal sealed interface PatchJobSpec { val entry: String }

internal data class DexPatchJob(
    override val entry: String,
    val targets: List<DexTargetSpec>,
    val certificateReference: DexCertificateReferenceSpec? = null,
    val certificateSha1: String? = null,
) : PatchJobSpec

internal data class ElfPatchJob(
    override val entry: String,
    val sites: List<ElfSite>,
) : PatchJobSpec

internal class StagedArtifact internal constructor(
    val entry: String,
    bytes: ByteArray,
    val inputDigestSha256: String,
    val outputDigestSha256: String,
) {
    private val stagedBytes = bytes.copyOf()

    fun bytes(): ByteArray = stagedBytes.copyOf()
}

internal class StagedPatch internal constructor(
    val guarantee: GuaranteeScope,
    artifacts: Map<String, StagedArtifact>,
) {
    private val artifacts = Collections.unmodifiableMap(LinkedHashMap(artifacts))
    val entries: Set<String> get() = artifacts.keys

    fun artifact(entry: String): StagedArtifact? = artifacts[entry]
    fun bytes(entry: String): ByteArray? = artifact(entry)?.bytes()
}

internal object PatchTransaction {
    private val failureOrder = compareBy<PatchDiagnosticException> { it.diagnostic.phase.ordinal }
        .thenBy { it.diagnostic.node }
        .thenBy { it.diagnostic.targetId }
        .thenBy { it.diagnostic.siteId }
        .thenBy { it.diagnostic.code.name }
        .thenBy { it.diagnostic.detail }

    // The host keeps the source snapshot immutable and owns validation and publication.
    // Without demonstrated host capabilities, this API only guarantees private in-memory materialization.
    fun plan(
        inputs: Map<String, ByteArray>,
        jobs: List<PatchJobSpec>,
        budget: AdmissionBudget,
        host: HostCapabilities,
    ): StagedPatch = executePlan(inputs, snapshotJobs(jobs), budget, host, authorized = false)

    fun planSelected(
        source: AuthorizedSnapshot,
        registry: SpecRegistry<LocatorSpecV2>,
        allowUnverifiedVersion: Boolean = false,
        budget: AdmissionBudget,
        host: HostCapabilities,
    ): StagedPatch {
        val registration = registry.select(
            source.packageName, source.policyId, source.versionName, allowUnverifiedVersion,
        ).registration
        val payload = registration.payload
        if (registration.mode != SpecMode.PORTABLE || payload.schemaVersion != LOCATOR_SCHEMA_VERSION ||
            payload.mode != SpecMode.PORTABLE || payload.packageName != source.packageName ||
            payload.signerPolicyId != source.policyId || registration.packageName != source.packageName ||
            registration.signerPolicyId != source.policyId
        ) {
            failDiagnostic(ValidationPhase.SELECTION, DiagnosticCode.INVALID_VALUE, detail = "selected spec mismatch")
        }

        val jobs = snapshotJobs(payload.toPatchJobs())
        val verified = source.source
        val entrySizes = verified.entrySizes
        val declaredSizes = jobs.map { it.entry }.toSortedSet().associateWith { entry ->
            entrySizes[entry]
                ?: failDiagnostic(ValidationPhase.GRAPH_OWNERSHIP, DiagnosticCode.ARTIFACT_NOT_FOUND)
        }
        val inputBytes = sumOrExceeded(declaredSizes.values, "input bytes")
        requireAdmissionTotals(inputBytes, inputBytes, inputBytes, budget)

        val inputs = declaredSizes.mapValues { (entry, declaredSize) ->
            val bytes = try {
                verified.readEntry(entry, declaredSize)
            } catch (_: Exception) {
                failDiagnostic(ValidationPhase.ADMISSION, DiagnosticCode.INVALID_ARTIFACT, detail = "entry read failed")
            }
            if (bytes.size.toLong() != declaredSize) {
                failDiagnostic(ValidationPhase.ADMISSION, DiagnosticCode.INVALID_ARTIFACT, detail = "entry size mismatch")
            }
            bytes
        }
        return executePlan(inputs, jobs, budget, host, authorized = true)
    }

    private fun executePlan(
        inputs: Map<String, ByteArray>,
        jobs: List<PatchJobSpec>,
        budget: AdmissionBudget,
        host: HostCapabilities,
        authorized: Boolean,
    ): StagedPatch {
        admit(inputs, jobs, budget)
        if (!authorized && jobs.hasPortableWork()) {
            failDiagnostic(ValidationPhase.TRUST, DiagnosticCode.TRUST_REQUIRED, detail = "verified snapshot required")
        }

        val ordered = jobs.sortedBy { it.entry }
        if (ordered.any { it.entry.isBlank() }) {
            failDiagnostic(ValidationPhase.GRAPH_OWNERSHIP, DiagnosticCode.INVALID_VALUE, detail = "entry")
        }
        for (index in 1 until ordered.size) {
            val entry = ordered[index].entry
            if (entry == ordered[index - 1].entry) {
                failDiagnostic(ValidationPhase.GRAPH_OWNERSHIP, DiagnosticCode.JOB_DUPLICATE, entry)
            }
        }
        ordered.firstOrNull { it.entry !in inputs }?.let {
            failDiagnostic(ValidationPhase.GRAPH_OWNERSHIP, DiagnosticCode.ARTIFACT_NOT_FOUND, it.entry)
        }

        // Each entry has one producer and one owned source snapshot.
        val snapshots = ordered.associate { it.entry to inputs.getValue(it.entry).copyOf() }

        var failure: PatchDiagnosticException? = null
        val planned = ArrayList<Pair<String, PlannedPatch>>(ordered.size)
        for (job in ordered) {
            try {
                val snapshot = snapshots.getValue(job.entry)
                val plan: PlannedPatch = when (job) {
                    is DexPatchJob -> DexPatcher.plan(
                        snapshot, job.targets, job.certificateReference, job.certificateSha1, job.entry,
                    )
                    is ElfPatchJob -> ElfPatcher.plan(snapshot, job.sites, job.entry)
                }
                planned += job.entry to plan
            } catch (error: PatchDiagnosticException) {
                if (failure == null || failureOrder.compare(error, failure) < 0) failure = error
            } catch (_: RuntimeException) {
                val fallback = PatchDiagnosticException(
                    PatchDiagnostic(
                        ValidationPhase.STRUCTURAL_DECODING, DiagnosticCode.INVALID_ARTIFACT, job.entry,
                        detail = if (job is ElfPatchJob) "elf plan failed" else "patch plan failed",
                    ),
                )
                if (failure == null || failureOrder.compare(fallback, failure) < 0) failure = fallback
            }
        }
        failure?.let { throw it }

        val artifacts = LinkedHashMap<String, StagedArtifact>()
        val digest = MessageDigest.getInstance("SHA-256")
        for ((entry, plan) in planned) {
            try {
                val snapshot = snapshots.getValue(entry)
                val output = try {
                    plan.materialize()
                } catch (error: PatchDiagnosticException) {
                    throw error
                } catch (_: RuntimeException) {
                    failDiagnostic(
                        ValidationPhase.OUTPUT_VALIDATION, DiagnosticCode.INVALID_ARTIFACT, entry,
                        detail = "output validation failed",
                    )
                }
                if (output.size != snapshot.size) {
                    failDiagnostic(
                        ValidationPhase.OUTPUT_VALIDATION, DiagnosticCode.INVALID_ARTIFACT, entry,
                        detail = "output length mismatch",
                    )
                }
                artifacts[entry] = StagedArtifact(
                    entry, output, digest.digest(snapshot).toHexString(), digest.digest(output).toHexString(),
                )
            } catch (error: PatchDiagnosticException) {
                if (failure == null || failureOrder.compare(error, failure) < 0) failure = error
            }
        }
        failure?.let { throw it }
        val guarantee = if (host.atomicPublicationSupported) GuaranteeScope.HOST_ATOMIC_PUBLICATION
            else GuaranteeScope.IN_MEMORY_MATERIALIZATION
        return StagedPatch(guarantee, artifacts)
    }

    private fun List<PatchJobSpec>.hasPortableWork(): Boolean = any { job ->
        when (job) {
            is DexPatchJob -> job.targets.any { it is PortableDexTarget }
            is ElfPatchJob -> job.sites.any { it is ElfSymbolSiteSpec }
        }
    }

    // Both entry points freeze the job graph before using it for admission or planning.
    private fun snapshotJobs(jobs: List<PatchJobSpec>): List<PatchJobSpec> =
        Collections.unmodifiableList(
            jobs.map { job ->
                when (job) {
                    is DexPatchJob -> job.copy(
                        targets = Collections.unmodifiableList(job.targets.map { target -> target.snapshot() }),
                        certificateReference = job.certificateReference?.copy(),
                    )
                    is ElfPatchJob -> job.copy(
                        sites = Collections.unmodifiableList(
                            job.sites.map { site ->
                                when (site) {
                                    is ElfSiteSpec -> site.copy()
                                    is ElfSymbolSiteSpec -> site.copy()
                                }
                            },
                        ),
                    )
                }
            },
        )

    private fun DexTargetSpec.snapshot(): DexTargetSpec = when (this) {
        is PinnedDexTarget -> copy(
            key = key.copy(method = key.method.copy()),
            sites = Collections.unmodifiableList(sites.map { it.copy() }),
        )
        is PortableDexTarget -> copy(
            key = key.copy(method = key.method.copy()),
            site = site.snapshot(),
        )
    }

    private fun DexSiteSpec.snapshot(): DexSiteSpec = when (this) {
        is PinnedDexSite -> copy()
        is ReturnLiteralSite -> copy()
        is ReturnStringSite -> copy()
    }

    private fun sumOrExceeded(values: Iterable<Long>, detail: String): Long {
        var total = 0L
        for (value in values) {
            if (value < 0L || total > Long.MAX_VALUE - value) admissionExceeded(detail)
            total += value
        }
        return total
    }

    private fun admit(inputs: Map<String, ByteArray>, jobs: List<PatchJobSpec>, budget: AdmissionBudget) {
        val inputBytes = sumOrExceeded(inputs.values.map { it.size.toLong() }, "input bytes")
        val claimedBytes = sumOrExceeded(
            jobs.mapTo(HashSet()) { it.entry }.map { entry -> inputs[entry]?.size?.toLong() ?: 0L },
            "work bytes",
        )
        val stagedBytes = claimedBytes
        requireAdmissionTotals(inputBytes, claimedBytes, stagedBytes, budget)
    }
}
