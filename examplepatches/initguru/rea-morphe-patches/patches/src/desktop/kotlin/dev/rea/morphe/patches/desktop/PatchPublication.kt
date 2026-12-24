package dev.rea.morphe.patches.desktop

import dev.rea.morphe.patches.common.AuthorizedSnapshot
import dev.rea.morphe.patches.common.GuaranteeScope
import dev.rea.morphe.patches.common.HostCapabilities
import dev.rea.morphe.patches.common.PatchDiagnosticException
import dev.rea.morphe.patches.common.PatchJobSpec
import dev.rea.morphe.patches.common.PatchTransaction
import dev.rea.morphe.patches.common.SignerPolicy
import dev.rea.morphe.patches.common.SignerTrust
import dev.rea.morphe.patches.common.requireAdmissionTotals
import java.nio.channels.FileChannel
import java.nio.file.Files
import java.nio.file.Path

internal data class PatchRequest(
    val apk: Path, val output: Path, val snapshot: String, val expectedCerts: Set<String>,
    val keystore: Path, val alias: String, val passwordFile: Path?, val specId: String?,
    val allowUnverifiedVersion: Boolean, val noBumpVersionCode: Boolean, val dryRun: Boolean,
)

internal enum class PatchError(val status: Int, val text: String) {
    DESTINATION(2, "--output must not exist or alias an input"),
    KEY_CONFIGURATION(2, "invalid keystore, key alias or password"),
    SNAPSHOT_MISMATCH(3, "snapshot SHA-256 mismatch"),
    INPUT(3, "APK verification failed"),
    TRUST(3, "signer authorization failed"),
    UNKNOWN_SPEC(4, "unknown --spec-id"),
    PINNED_UNAVAILABLE(4, "pinned patch workflow unavailable"),
    PORTABLE_DISABLED(4, "portable publication disabled"),
    WORKFLOW(4, "patch planning or rewrite failed"),
    SIGNING(5, "APK signing or output force failed"),
    STAGING(6, "trusted publication staging unavailable"),
    METADATA(6, "unsupported APK publication metadata"),
    VALIDATION(6, "signed APK validation failed"),
    PUBLICATION(6, "APK publication unavailable"),
}

internal class PatchFailure(val error: PatchError, cause: Exception? = null) : Exception(null, cause)

internal interface PinnedPatchWorkflow {
    val policyId: String
    val packageName: String
    val versionName: String
    fun prepare(source: AuthorizedSnapshot, outputCertificateSha1: String, bumpVersionCode: Boolean): PinnedWork
}

internal data class PinnedWork(
    val jobs: List<PatchJobSpec>,
    val otherOperations: List<OuterOperation>,
    val manifestEdit: ManifestChange?,
    val transactionInputs: Map<String, ByteArray>? = null,
    val shellResidentBytes: Long = 0L,
    val outerInputDigests: Map<String, String> = emptyMap(),
)

internal data class PublicationChecks(
    val beforeSign: () -> Unit = {},
    val beforeForce: (FileChannel) -> Unit = {},
    val afterForce: (FileChannel) -> Unit = {},
    val beforeValidation: (Path) -> Unit = {},
    val probeSync: () -> Unit = {},
    val beforeLink: () -> Unit = {},
    val afterLink: () -> Unit = {},
)

internal data class PublicationReport(
    val input: ApkVerifierHost,
    val authorized: AuthorizedSnapshot,
    val sha256: String,
    val size: Long,
    val engineScope: GuaranteeScope,
    val capabilities: HostCapabilities,
    val published: Boolean,
    val durabilityWarning: Boolean,
    val cleanupWarning: Boolean,
) {
    val hostScope: GuaranteeScope
        get() = if (published && capabilities.atomicPublicationSupported) GuaranteeScope.HOST_ATOMIC_PUBLICATION
        else GuaranteeScope.IN_MEMORY_MATERIALIZATION
}

internal object PatchPublication {
    private val budget = DesktopHost.admissionBudget

    fun execute(
        request: PatchRequest,
        workflow: PinnedPatchWorkflow? = null,
        checks: PublicationChecks = PublicationChecks(),
    ): PublicationReport {
        val location = try {
            TrustedStagingLocation.prove(request.output, listOfNotNull(request.apk, request.keystore, request.passwordFile))
        } catch (_: InvalidPatchDestination) {
            throw PatchFailure(PatchError.DESTINATION)
        } catch (_: StageDestinationExists) {
            throw PatchFailure(PatchError.DESTINATION)
        } catch (failure: Exception) {
            throw PatchFailure(PatchError.STAGING, failure)
        }
        var result: PublicationReport? = null
        var primary: Throwable? = null
        try {
            val key = try {
                OutputSigningKey.load(request.keystore, request.alias, request.passwordFile)
            } catch (_: InvalidKeyConfiguration) {
                throw PatchFailure(PatchError.KEY_CONFIGURATION)
            } catch (failure: Exception) {
                throw PatchFailure(PatchError.SIGNING, failure)
            }
            val selected = workflow ?: when (val id = request.specId) {
                null -> null
                else -> BundledWorkflows.resolveExplicit(id) ?: throw PatchFailure(unavailableSpec(id))
            }
            val stage = at(PatchError.STAGING, location::stage)
            try {
                result = run(request, selected, key, stage, checks)
            } catch (failure: Throwable) {
                primary = failure
                throw failure
            } finally {
                try {
                    stage.close()
                } catch (failure: Throwable) {
                    val report = result
                    if (report != null && stage.published) result = report.copy(cleanupWarning = true)
                    else if (primary != null) primary.addSuppressed(failure)
                    else throw failure
                }
            }
        } catch (failure: Throwable) {
            primary = failure
            throw failure
        } finally {
            try {
                location.close()
            } catch (failure: Throwable) {
                val report = result
                if (report?.published == true) result = report.copy(cleanupWarning = true)
                else if (primary != null) primary.addSuppressed(failure)
                else throw failure
            }
        }
        return checkNotNull(result)
    }

    private fun unavailableSpec(id: String?): PatchError = when {
        id == null || PortableSpecs.isPinned(id) -> PatchError.PINNED_UNAVAILABLE
        id == PortableSpecs.STORE_NATIVE_V2_ID -> PatchError.PORTABLE_DISABLED
        else -> PatchError.UNKNOWN_SPEC
    }

    private fun run(
        request: PatchRequest, workflow: PinnedPatchWorkflow?, key: OutputSigningKey,
        stage: TrustedStagingLocation.PublicationStage, checks: PublicationChecks,
    ): PublicationReport {
        val snapshot = at(PatchError.INPUT) { stage.capture(request.apk) }
        val verified = try {
            ApkVerifierHost.verify(snapshot, request.snapshot, budget.maxInputBytes.toInt(), forPublication = true)
        } catch (_: UnsupportedPublicationMetadata) {
            throw PatchFailure(PatchError.METADATA)
        } catch (failure: VerificationFailure) {
            throw PatchFailure(if (failure.reason == VerificationFailure.Reason.SNAPSHOT_MISMATCH)
                PatchError.SNAPSHOT_MISMATCH else PatchError.INPUT)
        }
        val selected = workflow ?: BundledWorkflows.defaultFor(verified.evidence.packageName)
            ?: throw PatchFailure(PatchError.PINNED_UNAVAILABLE)
        val authorized = try {
            SignerTrust.authorize(verified, SignerPolicy(selected.policyId, selected.packageName, request.expectedCerts))
        } catch (_: PatchDiagnosticException) {
            throw PatchFailure(PatchError.TRUST)
        }
        val planningCapabilities = HostCapabilities(
            exclusiveSnapshot = verified.evidence.hostVerified, privateStaging = true,
            noImplicitRepackaging = false, validatesStagedOutputs = false, singlePublication = false, rollback = false,
        )
        val (engineScope, writer) = at(PatchError.WORKFLOW) {
            require(authorized.versionName == selected.versionName)
            val work = selected.prepare(authorized, key.sha1, !request.noBumpVersionCode)
            val source = authorized.source
            val outerBytes = work.otherOperations.filterIsInstance<OuterPayload>().sumOf { it.bytes.size.toLong() }
            require(work.shellResidentBytes >= 0L)
            var shellBytes = verified.zip.size.toLong()
            if (work.shellResidentBytes > Long.MAX_VALUE - shellBytes) throw IllegalArgumentException("work bytes")
            shellBytes += work.shellResidentBytes
            if (outerBytes > Long.MAX_VALUE - shellBytes) throw IllegalArgumentException("work bytes")
            shellBytes += outerBytes
            val inputs: Map<String, ByteArray>
            val jobBytes: Long
            if (work.transactionInputs != null) {
                require(work.transactionInputs.keys == work.jobs.map { it.entry }.toSet()) {
                    "workflow transaction inputs mismatch"
                }
                jobBytes = work.transactionInputs.values.sumOf { it.size.toLong() }
                requireAdmissionTotals(jobBytes, jobBytes, jobBytes, budget.copy(maxWorkBytes = budget.maxWorkBytes - shellBytes))
                inputs = work.transactionInputs
            } else {
                val sizes = work.jobs.map { it.entry }.distinct().associateWith(source.entrySizes::getValue)
                jobBytes = sizes.values.sum()
                requireAdmissionTotals(jobBytes, jobBytes, jobBytes, budget.copy(maxWorkBytes = budget.maxWorkBytes - shellBytes))
                inputs = sizes.mapValues { (name, size) -> source.readEntry(name, size) }
            }
            val staged = PatchTransaction.plan(inputs, work.jobs, budget, planningCapabilities)
            val operations = staged.entries.map { name ->
                val artifact = checkNotNull(staged.artifact(name))
                val outerDigest = work.outerInputDigests[name] ?: digestHex("SHA-256", inputs.getValue(name))
                ReplaceOuter(name, outerDigest, artifact.bytes(), artifact.outputDigestSha256)
            }.toMutableList<OuterOperation>()
            operations += work.otherOperations
            val edited = work.manifestEdit?.let {
                try {
                    ManifestEditor.edit(source.readEntry(MANIFEST_ENTRY, BinaryManifest.MAX_BYTES), it)
                } catch (failure: InvalidManifestResourceMapping) {
                    throw PatchFailure(PatchError.VALIDATION, failure)
                }
            }
            if (edited != null) operations += edited.first
            staged.guarantee to ApkRewritePlan(verified.zip, operations, edited?.second).also { it.write(stage.unsigned) }
        }
        at(PatchError.SIGNING) {
            checks.beforeSign()
            key.sign(stage.unsigned, stage.signed, checks.beforeForce, checks.afterForce)
            stage.sealSigned()
        }
        val (hash, size, fileIdentity) = at(PatchError.VALIDATION) {
            checks.beforeValidation(stage.signed)
            val identity = stage.signedIdentity()
            val output = ApkVerifierHost.verifyOutput(stage.signed, key)
            writer.validate(output.zip)
            require(stage.signedIdentity() == identity)
            Triple(output.evidence.snapshotId, output.zip.size.toLong(), identity)
        }
        val probed = try {
            stage.probePublication(checks.probeSync)
            true
        } catch (failure: Exception) {
            if (!request.dryRun) throw PatchFailure(PatchError.PUBLICATION, failure)
            false
        }
        val capabilities = planningCapabilities.copy(
            noImplicitRepackaging = true,
            validatesStagedOutputs = true, singlePublication = probed, rollback = probed,
        )
        val validated = PublicationReport(verified, authorized, hash, size, engineScope,
            capabilities, published = false, durabilityWarning = false, cleanupWarning = false)
        if (request.dryRun) return validated
        at(PatchError.PUBLICATION) { stage.commit(fileIdentity, size, hash, checks.beforeLink) }
        val warning = try {
            checks.afterLink()
            stage.syncPublishedParent()
            false
        } catch (_: Throwable) {
            true
        }
        return validated.copy(published = true, durabilityWarning = warning)
    }

    private inline fun <T> at(error: PatchError, run: () -> T): T = try {
        run()
    } catch (failure: PatchFailure) {
        throw failure
    } catch (failure: Exception) {
        throw PatchFailure(error, failure)
    }
}
