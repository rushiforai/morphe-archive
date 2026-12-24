package dev.rea.morphe.patches.common

/**
 * Implemented only by a trusted host verifier that owns the immutable APK snapshot, verified
 * signatures, package/version metadata, and bounded extraction. Common code trusts this host
 * boundary; Kotlin visibility is not a security boundary against code in the same process.
 */
internal interface HostVerifiedApk {
    val evidence: SignerEvidence

    /** Canonical entry names and sizes from the snapshot, with no duplicate entries. */
    val entrySizes: Map<String, Long>

    /** Reads from the same snapshot; throws if the entry is missing or exceeds [maxBytes]. */
    fun readEntry(entry: String, maxBytes: Long): ByteArray
}
