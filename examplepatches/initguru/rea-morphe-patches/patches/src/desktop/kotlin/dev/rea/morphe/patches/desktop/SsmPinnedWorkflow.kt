package dev.rea.morphe.patches.desktop

import dev.rea.morphe.patches.common.AuthorizedSnapshot
import dev.rea.morphe.patches.common.HostVerifiedApk
import dev.rea.morphe.patches.common.SSM_PACKAGE_NAME
import dev.rea.morphe.patches.common.SSM_SIGNER_POLICY_ID
import dev.rea.morphe.patches.common.SSM_VERSION_NAME
import dev.rea.morphe.patches.common.SsmSpec
import dev.rea.morphe.patches.common.SsmWorkflow
import dev.rea.morphe.patches.common.loadBundledSsmSpec
import dev.rea.morphe.patches.common.requireAdmissionTotals
import java.io.ByteArrayOutputStream

internal object SsmPinnedWorkflow : PinnedPatchWorkflow {
    override val policyId = SSM_SIGNER_POLICY_ID
    override val packageName = SSM_PACKAGE_NAME
    override val versionName = SSM_VERSION_NAME

    override fun prepare(source: AuthorizedSnapshot, outputCertificateSha1: String, bumpVersionCode: Boolean):
        PinnedWork = prepareSsmPinnedWork(loadBundledSsmSpec(), source, outputCertificateSha1, bumpVersionCode)
}

internal fun prepareSsmPinnedWork(
    spec: SsmSpec,
    source: AuthorizedSnapshot,
    outputCertificateSha1: String,
    bumpVersionCode: Boolean,
): PinnedWork {
    require(spec.packageName == source.packageName && spec.versionName == source.versionName) {
        "bundled SSM spec identity mismatch"
    }
    SsmWorkflow.validateSpec(spec)
    val budget = DesktopHost.admissionBudget
    val verified = source.source

    fun entrySize(verified: HostVerifiedApk, entry: String): Long =
        verified.entrySizes[entry] ?: throw IllegalArgumentException("missing outer entry")

    val dbSize = entrySize(verified, spec.dbDat.entry)
    val packerSize = entrySize(verified, spec.dbDat.packerLibrary)
    val nativeSizes = LinkedHashMap<String, Long>()
    for (library in spec.nativePatches) nativeSizes[library.entry] = entrySize(verified, library.entry)
    var inputBytes = dbSize
    if (packerSize < 0L || inputBytes > Long.MAX_VALUE - packerSize) {
        throw IllegalArgumentException("input bytes")
    }
    inputBytes += packerSize
    for (size in nativeSizes.values) {
        if (size < 0L || inputBytes > Long.MAX_VALUE - size) {
            throw IllegalArgumentException("input bytes")
        }
        inputBytes += size
    }
    require(inputBytes <= budget.maxInputBytes) { "input bytes" }

    val dbDat = verified.readEntry(spec.dbDat.entry, dbSize)
    val packerLibrary = verified.readEntry(spec.dbDat.packerLibrary, packerSize)
    val innerDex = SsmWorkflow.unpackInnerDex(
        dbDat,
        packerLibrary,
        spec.dbDat,
        budget.maxStagedBytes,
    )
    val addonDex = readBundledBytes(spec.addonDex.resource, budget.maxInputBytes)
    SsmWorkflow.validateAddonDex(spec, innerDex, addonDex)

    val targetInnerDex = innerDex.getValue(spec.targetDex)
    var shellResident = dbDat.size.toLong()
    var total = packerLibrary.size.toLong()
    if (total < 0L || shellResident > Long.MAX_VALUE - total) {
        throw IllegalArgumentException("work bytes")
    }
    shellResident += total
    val innerTotal = innerDex.values.sumOf { it.size.toLong() }
    if (innerTotal < 0L || shellResident > Long.MAX_VALUE - innerTotal) {
        throw IllegalArgumentException("work bytes")
    }
    shellResident += innerTotal
    if (shellResident > Long.MAX_VALUE - addonDex.size.toLong()) {
        throw IllegalArgumentException("work bytes")
    }
    shellResident += addonDex.size.toLong()

    val outerInputDigests = HashMap<String, String>()
    val extraOperations = LinkedHashMap<String, OuterOperation>()
    fun outerDigest(entry: String): String? {
        val size = verified.entrySizes[entry] ?: return null
        require(size <= budget.maxInputBytes) { "input bytes" }
        require(size <= budget.maxWorkBytes - shellResident) { "work bytes" }
        val bytes = verified.readEntry(entry, size)
        if (shellResident > Long.MAX_VALUE - bytes.size.toLong()) {
            throw IllegalArgumentException("work bytes")
        }
        shellResident += bytes.size.toLong()
        return digestHex("SHA-256", bytes)
    }
    fun addOrReplace(entry: String, bytes: ByteArray) {
        val digest = digestHex("SHA-256", bytes)
        val existing = outerDigest(entry)
        extraOperations[entry] = if (existing == null) {
            AddOuter(entry, bytes, digest)
        } else {
            ReplaceOuter(entry, existing, bytes, digest)
        }
    }

    val targetOuterDigest = outerDigest(spec.targetDex)
        ?: throw IllegalArgumentException("missing outer target DEX entry")
    outerInputDigests[spec.targetDex] = targetOuterDigest
    for ((name, bytes) in innerDex) {
        if (name != spec.targetDex) addOrReplace(name, bytes)
    }
    addOrReplace(spec.addonDex.outputName, addonDex)
    for (entry in spec.deletedEntries) extraOperations[entry] = DeleteOuter(entry)

    val transactionInputBytes = targetInnerDex.size.toLong() + nativeSizes.values.sum()
    require(transactionInputBytes >= 0L) { "work bytes" }
    require(shellResident <= budget.maxWorkBytes) { "work bytes" }
    requireAdmissionTotals(
        transactionInputBytes,
        transactionInputBytes,
        transactionInputBytes,
        budget.copy(maxWorkBytes = budget.maxWorkBytes - shellResident),
    )

    val transactionInputs = LinkedHashMap<String, ByteArray>()
    transactionInputs[spec.targetDex] = targetInnerDex
    for ((entry, size) in nativeSizes) {
        transactionInputs[entry] = verified.readEntry(entry, size)
    }

    return PinnedWork(
        jobs = SsmWorkflow.jobs(spec, outputCertificateSha1),
        otherOperations = extraOperations.values.toList(),
        manifestEdit = SsmManifestEdit(spec, bumpVersionCode),
        transactionInputs = transactionInputs,
        shellResidentBytes = shellResident,
        outerInputDigests = outerInputDigests,
    )
}

private fun readBundledBytes(path: String, maxBytes: Long): ByteArray {
    val stream = SsmPinnedWorkflow::class.java.classLoader?.getResourceAsStream(path.removePrefix("/"))
        ?: throw IllegalStateException("bundled SSM resource is missing")
    return stream.use { input ->
        val output = ByteArrayOutputStream()
        val buffer = ByteArray(8 * 1024)
        var total = 0L
        while (true) {
            val read = input.read(buffer)
            if (read < 0) break
            if (read == 0) continue
            if (read.toLong() > maxBytes - total) throw IllegalArgumentException("bundled SSM resource exceeds budget")
            total += read
            output.write(buffer, 0, read)
        }
        output.toByteArray()
    }
}
