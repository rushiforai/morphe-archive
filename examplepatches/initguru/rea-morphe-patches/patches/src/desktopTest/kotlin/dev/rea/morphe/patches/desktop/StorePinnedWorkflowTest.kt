package dev.rea.morphe.patches.desktop

import dev.rea.morphe.patches.common.DexKey
import dev.rea.morphe.patches.common.DexMethodKey
import dev.rea.morphe.patches.common.DexPatchJob
import dev.rea.morphe.patches.common.ElfSiteSpec
import dev.rea.morphe.patches.common.NativeLibrarySpec
import dev.rea.morphe.patches.common.PinnedDexSite
import dev.rea.morphe.patches.common.PinnedDexTarget
import dev.rea.morphe.patches.common.STORE_PACKAGE_NAME
import dev.rea.morphe.patches.common.STORE_REGISTRATION_ID
import dev.rea.morphe.patches.common.STORE_SIGNER_POLICY_ID
import dev.rea.morphe.patches.common.STORE_SPEC_RESOURCE
import dev.rea.morphe.patches.common.STORE_VERSION_NAME
import dev.rea.morphe.patches.common.StoreSpec
import dev.rea.morphe.patches.common.StoreSpecLoader
import dev.rea.morphe.patches.common.StoreWorkflow
import java.nio.ByteBuffer
import java.nio.ByteOrder.LITTLE_ENDIAN
import java.nio.file.Files
import java.nio.file.Path
import java.security.MessageDigest
import java.util.zip.Adler32
import org.junit.jupiter.api.Assertions.assertArrayEquals
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir

class StorePinnedWorkflowTest {
    @TempDir lateinit var temp: Path

    @Test
    fun `store workflow binds output certificate and rejects malformed or missing binding`() {
        val spec = storeSpec()
        val job = StoreWorkflow.jobs(spec, "b".repeat(40)).first() as DexPatchJob
        assertEquals("b".repeat(40), job.certificateSha1)
        assertNotEquals(spec.defaultCertificateSha1, job.certificateSha1)
        for (bad in listOf("", " ", "B".repeat(40), "b".repeat(39), "g".repeat(40))) {
            assertThrows(IllegalArgumentException::class.java) { StoreWorkflow.jobs(spec, bad) }
        }
        val bundled = checkNotNull(StoreSpecLoader::class.java.classLoader?.getResourceAsStream(STORE_SPEC_RESOURCE))
            .use { StoreSpecLoader.load(it) }
        assertEquals(16, bundled.expectedDexSites)
        assertEquals(24, bundled.expectedNativeSites)
        val bundledJobs = StoreWorkflow.jobs(bundled, "c".repeat(40))
        assertEquals(listOf(DexPatchJob::class.java) + List(bundled.nativePatches.size) { dev.rea.morphe.patches.common.ElfPatchJob::class.java },
            bundledJobs.map { it::class.java })
        assertEquals("c".repeat(40), (bundledJobs.first() as DexPatchJob).certificateSha1)
    }

    @Test
    fun `store catalog exposes pinned Store registration and keeps portable publication disabled`() {
        assertSame(StorePinnedWorkflow, BundledWorkflows.resolveExplicit(STORE_REGISTRATION_ID))
        assertSame(StorePinnedWorkflow, BundledWorkflows.defaultFor(STORE_PACKAGE_NAME))
        assertEquals(STORE_SIGNER_POLICY_ID, StorePinnedWorkflow.policyId)
        assertEquals(STORE_PACKAGE_NAME, StorePinnedWorkflow.packageName)
        assertEquals(STORE_VERSION_NAME, StorePinnedWorkflow.versionName)
        assertEquals(null, BundledWorkflows.defaultFor("com.example.other"))
        assertEquals(null, BundledWorkflows.resolveExplicit("store-portable-native-v2"))
    }

    @Test
    fun `pinned Store publish matches reference plan for matching certificate and updates raw hash otherwise`() {
        StageScratch.create(temp).use { scratch ->
        val matchingInput = fixtureSigner(71)
        val matchingKey = temp.resolve("matching.p12")
        writeKeystore(matchingKey, matchingInput)
        val passwordFile = Files.createFile(temp.resolve("password"), TrustedStagingLocation.ownerFile)
        Files.writeString(passwordFile, "fixture-password\n")
        val spec = storeSpec()

        val (referenceInput, referenceRequest) = buildStoreApk(
            "matching", matchingInput, matchingKey, passwordFile, scratch.path.resolve("matching.apk"),
        )
        val matching = PatchPublication.execute(referenceRequest, workflow(spec))
        assertTrue(matching.published)
        val matchingOutput = ApkVerifierHost.verifyOutput(referenceRequest.output,
            OutputSigningKey.load(matchingKey, "fixture", passwordFile))
        assertEquals(setOf("V2", "V3"), matchingOutput.evidence.schemes.keys)
        val referenceDex = matchingOutput.zip.readEntry(DEX_ENTRY, 4096)
        val expectedReferenceDex = dev.rea.morphe.patches.common.DexPatcher.patch(
            referenceInput.zip.readEntry(DEX_ENTRY, 4096),
            spec.dexTargets,
            certificateSha1 = sha1(matchingInput.certificates.single().encoded),
        )
        assertArrayEquals(expectedReferenceDex, referenceDex)
        assertDexChecksums(referenceDex)
        assertArrayEquals(referenceInput.zip.readEntry("AndroidManifest.xml", 4096),
            matchingOutput.zip.readEntry("AndroidManifest.xml", 4096))
        assertEquals("c0035fd6",
            matchingOutput.zip.readEntry("lib/arm64-v8a/libfixture.so", 4096).copyOfRange(128, 132).toHexString())

        val otherSigner = fixtureSigner(72, ec = true)
        val otherKey = temp.resolve("other.p12")
        writeKeystore(otherKey, otherSigner)
        val (otherInput, otherRequest) = buildStoreApk(
            "other", matchingInput, otherKey, passwordFile, scratch.path.resolve("other.apk"),
        )
        val other = PatchPublication.execute(otherRequest, workflow(spec))
        assertTrue(other.published)
        val otherOutput = ApkVerifierHost.verifyOutput(otherRequest.output,
            OutputSigningKey.load(otherKey, "fixture", passwordFile))
        val otherDex = otherOutput.zip.readEntry(DEX_ENTRY, 4096)
        val fixture = publicationDex("0".repeat(40), codeUnits = STORE_CODE_UNITS)
        val cert = hex(sha1(otherSigner.certificates.single().encoded))
        assertEquals("11".repeat(12) + cert.toHexString(),
            otherDex.copyOfRange(fixture.instructions, fixture.instructions + 32).toHexString())
        assertNotEquals(sha1(matchingInput.certificates.single().encoded), sha1(otherSigner.certificates.single().encoded))
        assertArrayEquals(otherInput.zip.readEntry("AndroidManifest.xml", 4096),
            otherOutput.zip.readEntry("AndroidManifest.xml", 4096))
        assertDexChecksums(otherDex)
        assertEquals("11".repeat(12) + sha1(matchingInput.certificates.single().encoded),
            referenceDex.copyOfRange(fixture.instructions, fixture.instructions + 32).toHexString())
        assertEquals("c0035fd6",
            otherOutput.zip.readEntry("lib/arm64-v8a/libfixture.so", 4096).copyOfRange(128, 132).toHexString())
        assertTrue(Files.size(referenceRequest.output) > 0 && Files.size(otherRequest.output) > 0)
        }
    }

    @Test
    fun `cli exposes pinned Store workflow when given the synthetic fixture workflow`() {
        StageScratch.create(temp).use { scratch ->
        val signer = fixtureSigner(73)
        val key = temp.resolve("cli.p12")
        writeKeystore(key, signer)
        val passwordFile = Files.createFile(temp.resolve("password"), TrustedStagingLocation.ownerFile)
        Files.writeString(passwordFile, "fixture-password\n")
        val spec = storeSpec()
        val (_, request) = buildStoreApk(
            "cli", signer, key, passwordFile, scratch.path.resolve("cli.apk"),
        )
        val result = invokeCli("patch", "--apk", request.apk.toString(), "--output", request.output.toString(),
            "--snapshot-sha256", request.snapshot, "--expected-cert-sha256", request.expectedCerts.single(),
            "--keystore", key.toString(), "--key-alias", "fixture", "--store-password-file", passwordFile.toString(),
            "--spec-id", STORE_REGISTRATION_ID, workflow = workflow(spec))
        assertEquals(0, result.status, result.err)
        assertTrue(result.out.contains("PUBLISHED "), result.out)
        val dryOutput = scratch.path.resolve("dry.apk")
        val dry = invokeCli("patch", "--apk", request.apk.toString(), "--output", dryOutput.toString(),
            "--snapshot-sha256", request.snapshot, "--expected-cert-sha256", request.expectedCerts.single(),
            "--keystore", key.toString(), "--key-alias", "fixture", "--store-password-file", passwordFile.toString(),
            "--dry-run", workflow = workflow(spec))
        assertEquals(0, dry.status, dry.err)
        assertTrue(dry.out.contains("DRY-RUN "), dry.out)
        assertFalse(Files.exists(dryOutput))
        }
    }

    private fun workflow(spec: StoreSpec) = object : PinnedPatchWorkflow {
        override val policyId = STORE_SIGNER_POLICY_ID
        override val packageName = STORE_PACKAGE_NAME
        override val versionName = STORE_VERSION_NAME
        override fun prepare(source: dev.rea.morphe.patches.common.AuthorizedSnapshot,
                             outputCertificateSha1: String, bumpVersionCode: Boolean): PinnedWork =
            PinnedWork(StoreWorkflow.jobs(spec, outputCertificateSha1), emptyList(), null)
    }

    private fun buildStoreApk(
        name: String, inputSigner: com.android.apksig.ApkSigner.SignerConfig, key: Path, password: Path, output: Path,
    ): Pair<ApkVerifierHost, PatchRequest> {
        val dir = Files.createDirectory(temp.resolve("$name-inputs"))
        val dex = publicationDex("0".repeat(40), codeUnits = STORE_CODE_UNITS).bytes
        val lib = syntheticElf(SyntheticElf(183, true, "ff4305d1", false), "fixture_symbol")
        val manifest = fixtureManifest(STORE_PACKAGE_NAME, STORE_VERSION_NAME, 1)
        val unsigned = writeApk(dir.resolve("unsigned.zip"), linkedMapOf(
            "AndroidManifest.xml" to manifest, DEX_ENTRY to dex, "lib/arm64-v8a/libfixture.so" to lib,
        ))
        val apk = dir.resolve("input.apk")
        signApk(unsigned, apk, listOf(inputSigner))
        val snapshot = sha256(Files.readAllBytes(apk))
        val request = PatchRequest(apk, output, snapshot,
            setOf(sha256(inputSigner.certificates.single().encoded)), key, "fixture", password,
            STORE_REGISTRATION_ID, allowUnverifiedVersion = false, noBumpVersionCode = false, dryRun = false)
        return ApkVerifierHost.verify(apk) to request
    }

    private fun storeSpec(): StoreSpec {
        val certPlaceholder = "0".repeat(40)
        val original = "00".repeat(30) + "0e00"
        val replacement = "11".repeat(12) + certPlaceholder
        return StoreSpec(
            schemaVersion = 1,
            packageName = STORE_PACKAGE_NAME,
            versionName = STORE_VERSION_NAME,
            targetDex = DEX_ENTRY,
            defaultCertificateSha1 = "e8404b806937b690b087fecca7845f7dfa34371e",
            dexTargets = listOf(PinnedDexTarget(
                "certificate", DexKey(DexMethodKey(DEX_OWNER, DEX_METHOD), "()V"),
                STORE_CODE_UNITS, 1, listOf(PinnedDexSite(0, original, replacement, certificateSha1ByteOffset = 12)),
            )),
            nativePatches = listOf(NativeLibrarySpec(
                "lib/arm64-v8a/libfixture.so",
                listOf(ElfSiteSpec("fixture_symbol", 128, "ff4305d1", "c0035fd6")),
            )),
            expectedDexSites = 1,
            expectedNativeSites = 1,
        )
    }

    private fun assertDexChecksums(dex: ByteArray) {
        assertEquals(sha1(dex.copyOfRange(32, dex.size)), dex.copyOfRange(12, 32).toHexString())
        assertEquals(Adler32().apply { update(dex, 12, dex.size - 12) }.value.toInt(),
            ByteBuffer.wrap(dex).order(LITTLE_ENDIAN).getInt(8))
    }

    private fun hex(value: String): ByteArray = value.chunked(2).map { it.toInt(16).toByte() }.toByteArray()
    private fun sha1(bytes: ByteArray): String = MessageDigest.getInstance("SHA-1").digest(bytes).toHexString()
    private fun ByteArray.toHexString(): String = joinToString("") { "%02x".format(it) }

    private companion object {
        const val STORE_CODE_UNITS = 16
    }
}
