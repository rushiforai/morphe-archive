package dev.rea.morphe.patches.desktop

import com.android.apksig.ApkVerifier
import com.android.apksig.apk.ApkFormatException
import com.android.apksig.util.DataSources
import com.android.apksig.zip.ZipFormatException
import dev.rea.morphe.patches.common.HostVerifiedApk
import dev.rea.morphe.patches.common.SignerEvidence
import java.io.IOException
import java.nio.ByteBuffer
import java.nio.file.Files
import java.nio.file.Path
import java.security.MessageDigest
import java.security.cert.X509Certificate
import java.util.Collections
import java.util.zip.DataFormatException

internal class VerificationFailure(val reason: Reason) : Exception() {
    enum class Reason { SNAPSHOT_MISMATCH, INVALID_APK }
}

internal class ApkVerifierHost private constructor(
    val zip: SnapshotZip,
    override val evidence: SignerEvidence,
) : HostVerifiedApk {
    override val entrySizes: Map<String, Long> get() = zip.entrySizes
    override fun readEntry(entry: String, maxBytes: Long): ByteArray = zip.readEntry(entry, maxBytes)

    companion object {
        private const val MAX_SNAPSHOT_BYTES = 256 * 1024 * 1024
        private const val MIN_SDK = 26
        private const val MAX_SDK = 36

        fun verify(
            path: Path, expectedSnapshot: String? = null, maxBytes: Int = MAX_SNAPSHOT_BYTES,
            forPublication: Boolean = false,
        ): ApkVerifierHost = verifyBytes(path, expectedSnapshot, maxBytes, null, forPublication)

        fun verifyOutput(path: Path, key: OutputSigningKey): ApkVerifierHost =
            verifyBytes(path, null, DesktopHost.admissionBudget.maxStagedBytes.toInt(), key, forPublication = true)

        private fun verifyBytes(
            path: Path, expectedSnapshot: String?, maxBytes: Int, key: OutputSigningKey?, forPublication: Boolean,
        ):
            ApkVerifierHost = try {
            require(Files.isRegularFile(path))
            val owned = Files.newInputStream(path).use { it.readNBytes(maxBytes + 1) }
            require(owned.isNotEmpty() && owned.size <= maxBytes)
            val snapshotId = digestHex("SHA-256", owned)
            if (expectedSnapshot != null && snapshotId != expectedSnapshot) {
                throw VerificationFailure(VerificationFailure.Reason.SNAPSHOT_MISMATCH)
            }

            val source = DataSources.asDataSource(ByteBuffer.wrap(owned).asReadOnlyBuffer())
            val zip = SnapshotZip(owned, source, forPublication)
            val manifest = BinaryManifest.read(zip.readEntry(MANIFEST_ENTRY, BinaryManifest.MAX_BYTES))
            zip.preflightV1()
            val result = ApkVerifier.Builder(source)
                .setMinCheckedPlatformVersion(MIN_SDK)
                .setMaxCheckedPlatformVersion(MAX_SDK)
                .build()
                .verify()
            require(result.isVerified && !result.containsErrors() &&
                (result.isVerifiedUsingV2Scheme || result.isVerifiedUsingV3Scheme || result.isVerifiedUsingV31Scheme))
            require(result.signingCertificateLineage == null &&
                result.v3SchemeSigners.none { it.signingCertificateLineage != null } &&
                result.v31SchemeSigners.none { it.signingCertificateLineage != null })
            val schemes = verifiedSchemes(result)
            require(schemes.values.toSet().size == 1)
            if (key != null) {
                require(schemes.keys == setOf("V2", "V3") && schemes.values.all { it == setOf(key.sha256) } &&
                    result.signerCertificates.size == 1 &&
                    digestHex("SHA-1", result.signerCertificates.single().encoded) == key.sha1)
            }

            ApkVerifierHost(zip, SignerEvidence(
                packageName = manifest.packageName,
                versionName = manifest.versionName,
                versionCode = manifest.versionCode.toString(),
                snapshotId = snapshotId,
                schemes = schemes,
                hostVerified = true,
                conflict = false,
            ))
        } catch (_: IllegalArgumentException) {
            throw VerificationFailure(VerificationFailure.Reason.INVALID_APK)
        } catch (_: IOException) {
            throw VerificationFailure(VerificationFailure.Reason.INVALID_APK)
        } catch (_: ApkFormatException) {
            throw VerificationFailure(VerificationFailure.Reason.INVALID_APK)
        } catch (_: ZipFormatException) {
            throw VerificationFailure(VerificationFailure.Reason.INVALID_APK)
        } catch (_: DataFormatException) {
            throw VerificationFailure(VerificationFailure.Reason.INVALID_APK)
        }

        private fun verifiedSchemes(result: ApkVerifier.Result): Map<String, Set<String>> {
            val schemes = LinkedHashMap<String, Set<String>>()
            if (result.isVerifiedUsingV1Scheme) {
                schemes["V1"] = signerDigests(result.v1SchemeSigners) {
                    if (it.containsErrors() || it.warnings.isNotEmpty()) null else it.certificate
                }
            }
            if (result.isVerifiedUsingV2Scheme) {
                schemes["V2"] = signerDigests(result.v2SchemeSigners) {
                    if (it.containsErrors() || it.warnings.isNotEmpty()) null else it.certificate
                }
            }
            for ((scheme, verified, signers) in listOf(
                Triple("V3", result.isVerifiedUsingV3Scheme, result.v3SchemeSigners),
                Triple("V3.1", result.isVerifiedUsingV31Scheme, result.v31SchemeSigners),
            )) {
                if (verified) {
                    schemes[scheme] = signerDigests(signers) {
                        if (it.containsErrors() || it.warnings.isNotEmpty()) null else it.certificate
                    }
                }
            }
            return Collections.unmodifiableMap(schemes)
        }

        private fun <T> signerDigests(signers: List<T>, cleanCertificate: (T) -> X509Certificate?): Set<String> {
            require(signers.isNotEmpty())
            return Collections.unmodifiableSet(signers.mapTo(LinkedHashSet()) {
                digestHex("SHA-256", requireNotNull(cleanCertificate(it)).encoded)
            }.also { require(it.size == signers.size) })
        }
    }
}

internal fun digestHex(algorithm: String, bytes: ByteArray): String =
    MessageDigest.getInstance(algorithm).digest(bytes).toHexString()
