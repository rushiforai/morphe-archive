package dev.rea.morphe.patches.desktop

import com.android.apksig.ApkVerifier
import com.android.apksig.SigningCertificateLineage
import com.android.apksig.apk.ApkUtils
import com.android.apksig.util.DataSources
import java.nio.ByteBuffer
import java.nio.ByteOrder.LITTLE_ENDIAN
import java.nio.file.Files
import java.nio.file.Path
import org.junit.jupiter.api.Assertions.assertArrayEquals
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir

class DesktopVerifyTest {
    @TempDir
    lateinit var temp: Path

    @Test
    fun `reads literal package and Android version attributes`() {
        assertEquals(ManifestMetadata("dev.rea.fixture", "1.2.3", 42), BinaryManifest.read(fixtureManifest()))
        assertEquals(ManifestMetadata("dev.rea.fixture", "1.2.3", 42),
            BinaryManifest.read(fixtureManifest(emptyStyleSection = true)))
    }

    @Test
    fun `rejects missing or mismapped resource IDs and reference values`() {
        for (bytes in listOf(fixtureManifest(versionNameId = 0), fixtureManifest(versionNameId = 0x0101021b),
            fixtureManifest(versionNameType = 1))) {
            assertThrows(IllegalArgumentException::class.java) { BinaryManifest.read(bytes) }
        }
    }

    @Test
    fun `requires a complete well formed document including nodes after metadata`() {
        val bytes = fixtureManifest().dropLast(24).toByteArray()
        java.nio.ByteBuffer.wrap(bytes).order(java.nio.ByteOrder.LITTLE_ENDIAN).putInt(4, bytes.size)
        assertThrows(IllegalArgumentException::class.java) { BinaryManifest.read(bytes) }
        assertThrows(IllegalArgumentException::class.java) { BinaryManifest.read(fixtureManifest().copyOf(10)) }
    }

    @Test
    fun `empty malformed unsigned and v1-only APKs have one sanitized rejection`() {
        val unsigned = unsignedApk(temp, "unsigned.apk")
        val v1 = signApk(unsigned, temp.resolve("v1.apk"), listOf(fixtureSigner(1)), v2 = false)
        for (apk in listOf(
            Files.createFile(temp.resolve("secret-empty.apk")),
            Files.writeString(temp.resolve("secret-malformed.apk"), "invalid ZIP content"),
            unsigned, v1, temp.resolve("secret-missing.apk"),
        )) {
            assertEquals(CliResult(3, "", "ERROR APK verification failed\n"),
                invokeCli("verify", "--apk", apk.toString()))
        }
    }

    @Test
    fun `rejects unsafe ZIP names even when signed`() {
        val apk = signApk(unsignedApk(temp, "unsafe.apk", "../secret"), temp.resolve("unsafe-signed.apk"),
            listOf(fixtureSigner(1)))
        assertEquals(CliResult(3, "", "ERROR APK verification failed\n"), invokeCli("verify", "--apk", apk.toString()))
    }

    @Test
    fun `reports both verified v2 signers and authorizes only the exact set`() {
        val signers = listOf(fixtureSigner(1), fixtureSigner(2))
        val apk = signApk(unsignedApk(temp, "two-signers.apk"), temp.resolve("two-signers-signed.apk"), signers)
        val hash = sha256(Files.readAllBytes(apk))
        val certs = signers.map { sha256(it.certificates.single().encoded) }.sorted()
        val joined = certs.joinToString(",")
        val args = arrayOf("verify", "--apk", apk.toString())
        val verified = "VERIFIED package=dev.rea.fixture versionName=1.2.3 versionCode=42 snapshotSha256=$hash\n" +
            "SCHEME V2 sha256=$joined\n"
        assertEquals(CliResult(0, verified, ""), invokeCli(*args))
        assertEquals(
            CliResult(0, verified + "AUTHORIZED policy=verified-stock cert=$joined\n", ""),
            invokeCli(*args, "--snapshot-sha256", hash.uppercase(),
                "--expected-cert-sha256", certs[1].uppercase(), "--expected-cert-sha256", certs[0]),
        )
        assertEquals(CliResult(3, verified, "ERROR signer authorization failed\n"),
            invokeCli(*args, "--expected-cert-sha256", certs[0]))
        assertEquals(CliResult(3, verified, "ERROR signer authorization failed\n"),
            invokeCli(*args, "--expected-cert-sha256", certs[0], "--expected-cert-sha256", certs[1],
                "--expected-cert-sha256", "0".repeat(64)))
        assertEquals(CliResult(3, "", "ERROR snapshot SHA-256 mismatch\n"),
            invokeCli(*args, "--snapshot-sha256", "0".repeat(64)))
    }

    @Test
    fun `reports verified v2 and v3 evidence for a single signer`() {
        val signer = fixtureSigner(1)
        val cert = sha256(signer.certificates.single().encoded)
        val apk = signApk(unsignedApk(temp, "multi.apk"), temp.resolve("multi-signed.apk"), listOf(signer), v3 = true)
        assertEquals(mapOf("V2" to setOf(cert), "V3" to setOf(cert)), ApkVerifierHost.verify(apk).evidence.schemes)
        assertEquals(
            CliResult(0, "VERIFIED package=dev.rea.fixture versionName=1.2.3 versionCode=42 " +
                "snapshotSha256=${sha256(Files.readAllBytes(apk))}\nSCHEME V2 sha256=$cert\nSCHEME V3 sha256=$cert\n", ""),
            invokeCli("verify", "--apk", apk.toString()),
        )
    }

    @Test
    fun `rejects a valid signed APK with a rotation lineage`() {
        val signers = listOf(fixtureSigner(1), fixtureSigner(2))
        val (old, new) = signers.map {
            SigningCertificateLineage.SignerConfig.Builder(it.keyConfig, it.certificates.single()).build()
        }
        val lineage = SigningCertificateLineage.Builder(old, new).build()
        val apk = signApk(unsignedApk(temp, "rotation.apk"), temp.resolve("rotation-signed.apk"), signers,
            v3 = true, lineage = lineage)
        val verified = referenceVerify(apk)
        assertTrue(verified.isVerified, verified.allErrors.toString())
        assertTrue(verified.signingCertificateLineage != null)
        assertEquals(CliResult(3, "", "ERROR APK verification failed\n"), invokeCli("verify", "--apk", apk.toString()))
    }

    @Test
    fun `rejects signed manifest whose aliased indices exceed the decoded byte budget`() {
        val signer = fixtureSigner(1)
        for ((aliases, expected) in listOf(500 to 0, 520 to 3)) {
            val manifest = fixtureManifest(longStringAliases = aliases)
            val unsigned = writeApk(temp.resolve("alias-$aliases.apk"), mapOf("AndroidManifest.xml" to manifest))
            val apk = signApk(unsigned, temp.resolve("alias-$aliases-signed.apk"), listOf(signer))
            val verified = referenceVerify(apk)
            assertTrue(verified.isVerified, verified.allErrors.toString())
            val result = invokeCli("verify", "--apk", apk.toString())
            assertEquals(expected, result.status, result.toString())
            if (expected == 3) assertEquals(CliResult(3, "", "ERROR APK verification failed\n"), result)
        }
    }

    @Test
    fun `admits eight signers and rejects nine even when apksig verifies the APK`() {
        val signers = (1L..9L).map(::fixtureSigner)
        val unsigned = unsignedApk(temp, "many.apk")
        for ((count, expected) in listOf(8 to 0, 9 to 3)) {
            val apk = signApk(unsigned, temp.resolve("many-$count-signed.apk"), signers.take(count))
            val verified = referenceVerify(apk)
            assertTrue(verified.isVerified, verified.allErrors.toString())
            val result = invokeCli("verify", "--apk", apk.toString())
            assertEquals(expected, result.status, result.toString())
            if (expected == 3) assertEquals(CliResult(3, "", "ERROR APK verification failed\n"), result)
        }
    }

    @Test
    fun `rejects malformed modern scheme and signer lengths at snapshot admission`() {
        val signed = signApk(unsignedApk(temp, "length.apk"), temp.resolve("length-signed.apk"),
            listOf(fixtureSigner(1)), v3 = true)
        val signedBytes = Files.readAllBytes(signed)
        val blockStart = ApkUtils.findApkSigningBlock(DataSources.asDataSource(ByteBuffer.wrap(signedBytes))).startOffset
        val zip = ByteBuffer.wrap(signedBytes).order(LITTLE_ENDIAN)
        var pair = blockStart.toInt() + 8
        while (zip.getInt(pair + 8) != 0x7109871a) pair += 8 + zip.getLong(pair).toInt()
        for ((field, invalid) in listOf(12 to 0, 12 to Int.MAX_VALUE, 16 to 0, 16 to Int.MAX_VALUE,
            20 to 0, 20 to Int.MAX_VALUE)) {
            val bytes = signedBytes.copyOf()
            ByteBuffer.wrap(bytes).order(LITTLE_ENDIAN).putInt(pair + field, invalid)
            assertThrows(IllegalArgumentException::class.java) {
                SnapshotZip(bytes, DataSources.asDataSource(ByteBuffer.wrap(bytes)))
            }
        }
    }

    @Test
    fun `entry metadata and bounded reads use the owned snapshot after the input changes`() {
        val apk = signApk(unsignedApk(temp, "owned.apk"), temp.resolve("owned-signed.apk"), listOf(fixtureSigner(1)))
        val verified = ApkVerifierHost.verify(apk)
        Files.writeString(apk, "replacement")
        assertEquals(4L, verified.entrySizes["payload.bin"])
        assertThrows(IllegalArgumentException::class.java) { verified.readEntry("payload.bin", 3) }
        assertArrayEquals(byteArrayOf(1, 2, 3, 4), verified.readEntry("payload.bin", 4))
    }

    @Test
    fun `rejects unimplemented commands and malformed options without echoing arguments`() {
        val verifyUsage = CliResult(2, "", "Usage: rea-patch verify --apk <path> [--snapshot-sha256 <hex>] " +
            "[--expected-cert-sha256 <hex>]...\n")
        val stageUsage = CliResult(2, "", "Usage: rea-patch stage --apk <path> --spec-id <portable-id> " +
            "--expected-cert-sha256 <hex>... [--snapshot-sha256 <hex>] [--stage-dir <path>] " +
            "[--allow-unverified-version]\n")
        val patchUsage = CliResult(2, "", "Usage: rea-patch patch --apk <path> --output <path> --snapshot-sha256 " +
            "<hex> --expected-cert-sha256 <hex>... --keystore <path> --key-alias <alias> " +
            "[--store-password-file <path>] [--spec-id <id>] [--allow-unverified-version] " +
            "[--no-bump-version-code] [--dry-run]\n")
        val usage = CliResult(
            2, "",
            "Usage: rea-patch verify --apk <path> [--snapshot-sha256 <hex>] [--expected-cert-sha256 <hex>]...\n" +
                "Usage: rea-patch stage --apk <path> --spec-id <portable-id> --expected-cert-sha256 <hex>... " +
                "[--snapshot-sha256 <hex>] [--stage-dir <path>] [--allow-unverified-version]\n" + patchUsage.err,
        )
        assertEquals(usage, invokeCli())
        assertEquals(patchUsage, invokeCli("patch", "--apk", "secret"))
        assertEquals(stageUsage, invokeCli("stage"))
        assertEquals(stageUsage, invokeCli("stage", "--apk", "secret"))
        assertEquals(stageUsage, invokeCli("stage", "--unknown", "secret"))
        for (args in listOf(
            arrayOf<String>("verify", "--apk"), arrayOf("verify", "--unknown", "secret"),
            arrayOf("verify", "--apk", "secret", "--snapshot-sha256", "bad"),
            arrayOf("verify", "--apk", "secret", "--expected-cert-sha256", "bad"),
        )) {
            assertEquals(verifyUsage, invokeCli(*args))
        }
    }

    private fun unsignedApk(dir: Path, name: String, payloadName: String = "payload.bin"): Path =
        writeApk(dir.resolve(name), mapOf(
            "AndroidManifest.xml" to fixtureManifest(),
            payloadName to byteArrayOf(1, 2, 3, 4),
        ))

    private fun referenceVerify(apk: Path): ApkVerifier.Result =
        ApkVerifier.Builder(apk.toFile()).setMinCheckedPlatformVersion(26).setMaxCheckedPlatformVersion(36)
            .build().verify()
}
