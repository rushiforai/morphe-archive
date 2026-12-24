package dev.rea.morphe.patches.common

import java.util.Collections

internal data class SignerEvidence(
    val packageName: String,
    val versionName: String,
    val versionCode: String?,
    val snapshotId: String,
    val schemes: Map<String, Set<String>>,
    val hostVerified: Boolean,
    val conflict: Boolean = false,
)

internal data class SignerPolicy(
    val id: String,
    val packageName: String,
    val expectedCertificateSha256: Set<String>,
)

internal sealed interface AuthorizedSnapshot {
    val policyId: String
    val packageName: String
    val versionName: String
    val versionCode: String?
    val snapshotId: String
    val certificateSha256: Set<String>
    val source: HostVerifiedApk
}

private class VerifiedAuthorizedSnapshot(
    override val policyId: String,
    override val packageName: String,
    override val versionName: String,
    override val versionCode: String?,
    override val snapshotId: String,
    certificateSha256: Set<String>,
    override val source: HostVerifiedApk,
) : AuthorizedSnapshot {
    override val certificateSha256: Set<String> =
        Collections.unmodifiableSet(certificateSha256.toSortedSet())
}

internal object SignerTrust {
    private val canonicalSha256Hex = Regex("[0-9a-f]{64}")
    private val sha256Hex = Regex("[0-9a-fA-F]{64}")

    fun authorize(verified: HostVerifiedApk, policy: SignerPolicy): AuthorizedSnapshot {
        fun reject(code: DiagnosticCode, detail: String): Nothing =
            failDiagnostic(ValidationPhase.TRUST, code, detail = detail)

        val expected = normalize(policy.expectedCertificateSha256)
        if (policy.id.isBlank() || policy.packageName.isBlank() || expected == null) {
            reject(DiagnosticCode.INVALID_VALUE, "signer policy")
        }
        val evidence = verified.evidence
        if (!evidence.hostVerified || !canonicalSha256Hex.matches(evidence.snapshotId) || evidence.schemes.isEmpty()
        ) {
            reject(DiagnosticCode.TRUST_REQUIRED, "verified snapshot required")
        }
        if (evidence.conflict || evidence.packageName != policy.packageName || evidence.versionName.isBlank() ||
            evidence.schemes.keys.any { scheme -> scheme.isBlank() || scheme.any { it.isISOControl() } }
        ) {
            reject(DiagnosticCode.TRUST_CONFLICT, "conflicting signer evidence")
        }
        val signers = evidence.schemes.values.map {
            normalize(it) ?: reject(DiagnosticCode.TRUST_CONFLICT, "conflicting signer evidence")
        }.distinct()
        if (signers.size != 1) reject(DiagnosticCode.TRUST_CONFLICT, "conflicting signer evidence")
        if (signers.single() != expected) reject(DiagnosticCode.SIGNER_UNLISTED, "unexpected signer set")
        return VerifiedAuthorizedSnapshot(
            policy.id, evidence.packageName, evidence.versionName, evidence.versionCode,
            evidence.snapshotId, expected, verified,
        )
    }

    private fun normalize(digests: Set<String>): Set<String>? =
        digests.takeIf { it.isNotEmpty() && it.all(sha256Hex::matches) }
            ?.mapTo(HashSet()) { it.lowercase() }
}
