package dev.rea.morphe.patches.common

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test

internal class SignerTrustTest {
    private val a = "ab".repeat(32)
    private val b = "cd".repeat(32)
    private val policy = SignerPolicy("release", "dev.example.reader", setOf(a))
    private val evidence = SignerEvidence(
        "dev.example.reader", "2.0", "20", "a".repeat(64), mapOf("V2" to setOf(a)), hostVerified = true,
    )

    @Test
    fun `single verified scheme authorizes the exact snapshot identity`() {
        val verified = FakeHostVerifiedApk(evidence)
        val authorized = SignerTrust.authorize(verified, policy)
        assertSame(verified, authorized.source)
        assertEquals("release", authorized.policyId)
        assertEquals("dev.example.reader", authorized.packageName)
        assertEquals("2.0", authorized.versionName)
        assertEquals("20", authorized.versionCode)
        assertEquals("a".repeat(64), authorized.snapshotId)
        assertEquals(setOf(a), authorized.certificateSha256)
    }

    @Test
    fun `consistent multi-signer schemes normalize both policy and evidence`() {
        val verified = evidence.copy(versionCode = null, schemes = mapOf(
            "V3" to setOf(b.uppercase(), a), "V2" to setOf(a.uppercase(), b),
        ))
        val authorized = SignerTrust.authorize(
            FakeHostVerifiedApk(verified), policy.copy(expectedCertificateSha256 = setOf(a, b.uppercase())),
        )
        assertEquals(setOf(a, b), authorized.certificateSha256)
        assertNull(authorized.versionCode)
    }

    @Test
    fun `policy requires exactly the listed signer set`() {
        reject(DiagnosticCode.SIGNER_UNLISTED, policy = policy.copy(expectedCertificateSha256 = setOf(a, b)))
        reject(DiagnosticCode.SIGNER_UNLISTED, evidence.copy(schemes = mapOf("V2" to setOf(b))))
        reject(DiagnosticCode.SIGNER_UNLISTED, evidence.copy(schemes = mapOf("V2" to setOf(a, b))))
    }

    @Test
    fun `missing verification or invalid snapshot identity cannot authorize`() {
        reject(DiagnosticCode.TRUST_REQUIRED, evidence.copy(hostVerified = false))
        reject(DiagnosticCode.TRUST_REQUIRED, evidence.copy(schemes = emptyMap()))
        for (id in listOf("", "A".repeat(64), "a".repeat(40), "g".repeat(64), "a".repeat(63) + "\n")) {
            reject(DiagnosticCode.TRUST_REQUIRED, evidence.copy(snapshotId = id))
        }
    }

    @Test
    fun `host conflict wrong package and malformed or inconsistent schemes reject without raw evidence`() {
        reject(DiagnosticCode.TRUST_CONFLICT, evidence.copy(conflict = true))
        reject(DiagnosticCode.TRUST_CONFLICT, evidence.copy(packageName = "dev.example.other"))
        reject(DiagnosticCode.TRUST_CONFLICT, evidence.copy(packageName = " "))
        reject(DiagnosticCode.TRUST_CONFLICT, evidence.copy(versionName = " "))
        reject(DiagnosticCode.TRUST_CONFLICT, evidence.copy(schemes = mapOf("V2" to setOf(a), "V3" to setOf(b))))
        reject(DiagnosticCode.TRUST_CONFLICT, evidence.copy(schemes = mapOf("V2" to emptySet())))
        val error = reject(DiagnosticCode.TRUST_CONFLICT, evidence.copy(
            schemes = mapOf("untrusted-scheme" to setOf("untrusted-digest")),
        ))
        assertEquals("TRUST/TRUST_CONFLICT conflicting signer evidence", error.message)
    }

    @Test
    fun `blank or control scheme identifiers reject without exposing the scheme`() {
        for (scheme in listOf("", " ", "\t", "V2\n", "V\u00002", "\u007f")) {
            val error = reject(DiagnosticCode.TRUST_CONFLICT, evidence.copy(schemes = mapOf(scheme to setOf(a))))
            assertEquals("TRUST/TRUST_CONFLICT conflicting signer evidence", error.message)
        }
    }

    @Test
    fun `malformed policy rejects before evidence`() {
        for (invalid in listOf(
            policy.copy(id = " "), policy.copy(packageName = ""), policy.copy(expectedCertificateSha256 = emptySet()),
            policy.copy(expectedCertificateSha256 = setOf("g".repeat(64))),
            policy.copy(expectedCertificateSha256 = setOf("ab".repeat(31))),
        )) {
            val error = reject(DiagnosticCode.INVALID_VALUE, evidence.copy(hostVerified = false), invalid)
            assertEquals("TRUST/INVALID_VALUE signer policy", error.message)
        }
    }

    private fun reject(
        code: DiagnosticCode,
        evidence: SignerEvidence = this.evidence,
        policy: SignerPolicy = this.policy,
    ): PatchDiagnosticException {
        val error = assertThrows(PatchDiagnosticException::class.java) {
            SignerTrust.authorize(FakeHostVerifiedApk(evidence), policy)
        }
        assertEquals(ValidationPhase.TRUST, error.diagnostic.phase)
        assertEquals(code, error.diagnostic.code)
        return error
    }
}

internal class FakeHostVerifiedApk(
    override val evidence: SignerEvidence,
    private val entries: Map<String, ByteArray> = emptyMap(),
    override val entrySizes: Map<String, Long> = entries.mapValues { it.value.size.toLong() },
) : HostVerifiedApk {
    private val readCalls = mutableListOf<Pair<String, Long>>()
    val reads: List<Pair<String, Long>> get() = readCalls

    override fun readEntry(entry: String, maxBytes: Long): ByteArray {
        readCalls += entry to maxBytes
        val bytes = entries.getValue(entry)
        require(bytes.size.toLong() <= maxBytes) { "Over limit: $entry" }
        return bytes.copyOf()
    }
}
