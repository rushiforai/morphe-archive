package dev.rea.morphe.patches.desktop

import dev.rea.morphe.patches.common.AdmissionBudget
import dev.rea.morphe.patches.common.HostCapabilities

/**
 * Desktop host profile for the M1 verification and staging commands.
 *
 * The snapshot is owned and read-only, and staging uses a private temporary directory when no
 * explicit stage directory is requested. Rewriting, independent staged-output validation, single
 * publication, and publication rollback are not implemented in M1, so the transaction reports
 * in-memory materialization rather than host atomic publication.
 */
internal object DesktopHost {
    private const val BYTES_PER_MIB = 1024L * 1024L
    private const val MAX_INPUT_MIB = 64L
    private const val MAX_WORK_MIB = 256L
    private const val MAX_STAGED_MIB = 64L

    val admissionBudget = AdmissionBudget(
        maxInputBytes = MAX_INPUT_MIB * BYTES_PER_MIB,
        maxWorkBytes = MAX_WORK_MIB * BYTES_PER_MIB,
        maxStagedBytes = MAX_STAGED_MIB * BYTES_PER_MIB,
    )

    val capabilities = HostCapabilities(
        exclusiveSnapshot = true,
        privateStaging = true,
        noImplicitRepackaging = false,
        validatesStagedOutputs = false,
        singlePublication = false,
        rollback = false,
    )
}
