package dev.rea.morphe.patches.common

import java.io.ByteArrayOutputStream
import java.io.File
import java.io.InputStream

/**
 * Morphe patcher host profile for the transactional patch pipeline.
 *
 * Morphe resource writes are not host-atomic; the guarantee is
 * [GuaranteeScope.IN_MEMORY_MATERIALIZATION]. Only capabilities the host actually provides are
 * asserted here; private staging, staged-output validation, single publication, and rollback stay
 * false until implemented and demonstrated end to end.
 */
internal object MorpheHost {
    val capabilities = HostCapabilities(
        exclusiveSnapshot = true,
        privateStaging = false,
        noImplicitRepackaging = false,
        validatesStagedOutputs = false,
        singlePublication = false,
        rollback = false,
    )

    private const val BYTES_PER_MIB = 1024L * 1024L
    private const val READ_BUFFER_BYTES = 8 * 1024

    val admissionBudget = AdmissionBudget(
        maxInputBytes = 64L * BYTES_PER_MIB,
        maxWorkBytes = 256L * BYTES_PER_MIB,
        maxStagedBytes = 64L * BYTES_PER_MIB,
    )

    /**
     * Checks declared transaction input sizes against the full transaction peak reservation.
     */
    fun checkDeclaredSizes(declared: Map<String, Long>, budget: AdmissionBudget = admissionBudget) {
        if (declared.values.any { it < 0L }) {
            failDiagnostic(ValidationPhase.ADMISSION, DiagnosticCode.INVALID_VALUE, detail = "admission budget")
        }
        var total = 0L
        for (size in declared.values) {
            if (total > Long.MAX_VALUE - size) {
                failDiagnostic(ValidationPhase.ADMISSION, DiagnosticCode.ADMISSION_EXCEEDED, detail = "input bytes")
            }
            total += size
        }
        requireAdmissionTotals(total, total, total, budget)
    }

    /**
     * Shell-level pre-read totals check: inputs stay within the input cap, outputs within the staged
     * cap, and their retained sum within the work cap. [PatchTransaction.plan] separately reserves the
     * full transaction peak (snapshot and staged-copy overhead).
     */
    fun checkShellTotals(inputBytes: Long, outputBytes: Long, budget: AdmissionBudget = admissionBudget) {
        requireAdmissionBudget(budget, inputBytes, outputBytes)
        if (inputBytes > budget.maxInputBytes) admissionExceeded("input bytes")
        if (outputBytes > budget.maxStagedBytes) admissionExceeded("staged bytes")
        if (inputBytes > Long.MAX_VALUE - outputBytes || inputBytes + outputBytes > budget.maxWorkBytes) {
            admissionExceeded("work bytes")
        }
    }

    /**
     * Checks the combined worst-case live work bytes for a shell and its transaction.
     *
     * [shellResidentBytes] covers shell-owned arrays still in local scope that are not passed as
     * transaction inputs (for example other inner DEXs, addon DEX, or db.dat/packer buffers). It must
     * exclude the [transactionInputBytes] arrays, which are counted three times here: caller input map,
     * transaction snapshot, and planner snapshot. [transactionOutputBytes] is counted twice:
     * materialized output and staged defensive copy.
     */
    fun checkCombinedWorkBudget(
        shellResidentBytes: Long,
        transactionInputBytes: Long,
        transactionOutputBytes: Long,
        budget: AdmissionBudget = admissionBudget,
    ) {
        requireAdmissionBudget(budget, shellResidentBytes, transactionInputBytes, transactionOutputBytes)
        var reserved = addAdmissionCopies(shellResidentBytes, transactionInputBytes, 3)
        reserved = addAdmissionCopies(reserved, transactionOutputBytes, 2)
        if (reserved > budget.maxWorkBytes) admissionExceeded("work bytes")
    }

    fun readBounded(file: File, maxBytes: Long, label: String): ByteArray {
        if (maxBytes < 0L) failBoundedRead(label)
        return file.inputStream().use { readBounded(it, maxBytes, label) }
    }

    fun readBounded(stream: InputStream, maxBytes: Long, label: String): ByteArray {
        if (maxBytes < 0L) failBoundedRead(label)
        val buffer = ByteArray(READ_BUFFER_BYTES)
        val output = ByteArrayOutputStream()
        var total = 0L
        while (true) {
            val read = stream.read(buffer)
            if (read < 0) break
            if (read == 0) continue
            if (read.toLong() > maxBytes - total) failBoundedRead(label)
            total += read
            output.write(buffer, 0, read)
        }
        return output.toByteArray()
    }

    private fun failBoundedRead(label: String): Nothing =
        failDiagnostic(
            ValidationPhase.ADMISSION,
            DiagnosticCode.ADMISSION_EXCEEDED,
            node = label,
            detail = "bounded read",
        )
}
