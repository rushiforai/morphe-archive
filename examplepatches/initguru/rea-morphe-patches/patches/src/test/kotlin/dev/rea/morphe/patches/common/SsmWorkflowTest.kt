package dev.rea.morphe.patches.common

import java.security.MessageDigest
import org.junit.jupiter.api.Assertions.assertArrayEquals
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

internal class SsmWorkflowTest {
    private val cert = "b".repeat(40)
    private val elf = nativeElfFixture(NativeElfAbi.X86_64)
    private val nativeEntry = "lib/x86_64/libfixture.so"

    @Test
    fun `registration exposes the stable pinned SSM identity`() {
        val spec = testSpec()
        val registration = SsmWorkflow.registration(spec)
        assertEquals("ssm-pinned-5.5.14.2648", registration.id)
        assertEquals("com.sktelecom.ssm", registration.packageName)
        assertEquals("ssm-release-signer", registration.signerPolicyId)
        assertEquals(SpecMode.PINNED, registration.mode)
        assertEquals(setOf("5.5.14.2648"), registration.knownVersions)
        assertSame(spec, registration.payload)

        assertThrows(IllegalArgumentException::class.java) {
            SsmWorkflow.registration(spec.copy(packageName = "com.example.other"))
        }
        assertThrows(IllegalArgumentException::class.java) {
            SsmWorkflow.registration(spec.copy(versionName = "1.0.0"))
        }
        assertEquals(SpecMode.PORTABLE, SsmWorkflow.registration(spec, SpecMode.PORTABLE).mode)
    }

    @Test
    fun `spec validation enforces counts identity ownership and protected entries`() {
        val spec = testSpec()
        SsmWorkflow.validateSpec(spec)

        val invalid = listOf(
            spec.copy(expectedDexSites = 1),
            spec.copy(expectedNativeSites = 2),
            spec.copy(targetDex = "classes9.dex"),
            spec.copy(deletedEntries = spec.deletedEntries + "assets/db.dat"),
            spec.copy(deletedEntries = spec.deletedEntries - spec.dbDat.packerLibrary),
            spec.copy(deletedEntries = spec.deletedEntries + "AndroidManifest.xml"),
            spec.copy(deletedEntries = spec.deletedEntries + "resources.arsc"),
            spec.copy(deletedEntries = spec.deletedEntries + "classes.dex"),
            spec.copy(deletedEntries = spec.deletedEntries + "classes3.dex"),
            spec.copy(deletedEntries = spec.deletedEntries + nativeEntry),
            spec.copy(deletedEntries = spec.deletedEntries + spec.deletedEntries.first()),
            spec.copy(deletedEntries = spec.deletedEntries + "../escape"),
            spec.copy(nativePatches = spec.nativePatches + spec.nativePatches.single()),
            spec.copy(nativePatches = listOf(NativeLibrarySpec("classes.dex", spec.nativePatches.single().sites))),
            spec.copy(nativePatches = listOf(NativeLibrarySpec("classes3.dex", spec.nativePatches.single().sites))),
            spec.copy(nativePatches = listOf(NativeLibrarySpec("assets/db.dat", spec.nativePatches.single().sites))),
            spec.copy(addonDex = spec.addonDex.copy(outputName = "classes2.dex")),
            spec.copy(addonDex = spec.addonDex.copy(outputName = "nested/classes3.dex")),
            spec.copy(dbDat = spec.dbDat.copy(innerDexNames = listOf("classes.dex", "classes.dex"))),
            spec.copy(dbDat = spec.dbDat.copy(innerDexNames = emptyList())),
        )
        for (candidate in invalid) {
            assertThrows(IllegalArgumentException::class.java, { SsmWorkflow.validateSpec(candidate) },
                candidate.toString())
        }
    }

    @Test
    fun `addon validation rejects invalid DEX and inner collisions`() {
        val spec = testSpec()
        val inner = mapOf("classes.dex" to buildDex().bytes, "classes2.dex" to buildDex().bytes)
        SsmWorkflow.validateAddonDex(spec, inner, buildDex().bytes)
        assertThrows(IllegalArgumentException::class.java) {
            SsmWorkflow.validateAddonDex(spec, inner, ByteArray(128))
        }
        assertThrows(IllegalArgumentException::class.java) {
            SsmWorkflow.validateAddonDex(spec.copy(addonDex = spec.addonDex.copy(outputName = "classes2.dex")),
                inner, buildDex().bytes)
        }
    }

    @Test
    fun `bundled spec jobs preserve counts certificate reference and binding`() {
        val spec = loadBundledSsmSpec()
        val jobs = SsmWorkflow.jobs(spec, cert)
        assertEquals(13, jobs.size)
        val dex = jobs.first() as DexPatchJob
        assertEquals("classes.dex", dex.entry)
        assertEquals(spec.dexTargets, dex.targets)
        assertEquals(spec.certificateReference, dex.certificateReference)
        assertEquals(cert, dex.certificateSha1)
        assertEquals(91, dex.targets.sumOf { it.sites.size } + 1)
        val native = jobs.drop(1).filterIsInstance<ElfPatchJob>()
        assertEquals(12, native.size)
        assertEquals(32, native.sumOf { it.sites.size })
        assertEquals(spec.nativePatches.map { it.entry }.toSet(), native.map { it.entry }.toSet())

        assertEquals(null, (SsmWorkflow.jobs(spec, null).first() as DexPatchJob).certificateSha1)
        for (bad in listOf("", " ", "A".repeat(40), "b".repeat(39), "g".repeat(40))) {
            assertThrows(IllegalArgumentException::class.java) { SsmWorkflow.jobs(spec, bad) }
        }
    }

    @Test
    fun `plan patches inner DEX and native entries with unique output certificate string`() {
        val spec = testSpec()
        val fixture = dexFixture(listOf(cert))
        val inputs = linkedMapOf(
            spec.targetDex to fixture.bytes,
            nativeEntry to elf.bytes,
        )
        val staged = SsmWorkflow.plan(spec, inputs, cert, unlimitedBudget(), permissiveHost())
        assertEquals(setOf(spec.targetDex, nativeEntry), staged.entries)
        val patchedDex = staged.bytes(spec.targetDex)!!
        assertTrue(DexPatcher.isValid(patchedDex))
        val certIndex = fixture.stringIndices.getValue(cert)
        assertArrayEquals(
            parseHex("1a00" + littleEndianHex(certIndex, 2) + "0000".repeat(5)),
            patchedDex.copyOfRange(fixture.insnsOffset, fixture.insnsOffset + 14),
        )
        assertArrayEquals(parseHex("0700"),
            patchedDex.copyOfRange(fixture.insnsOffset + 14, fixture.insnsOffset + 16))
        val patchedElf = staged.bytes(nativeEntry)!!
        assertArrayEquals(parseHex(elf.abi.replacementHex),
            patchedElf.copyOfRange(elf.functionOffset, elf.functionOffset + elf.abi.replacementHex.length / 2))
        assertEquals(sha256Hex(fixture.bytes),
            staged.artifact(spec.targetDex)!!.inputDigestSha256)
        assertEquals(sha256Hex(patchedDex),
            staged.artifact(spec.targetDex)!!.outputDigestSha256)
    }

    @Test
    fun `plan falls back to the spec default certificate only when no binding is supplied`() {
        val spec = testSpec()
        val defaultCert = spec.certificateReference.defaultCertificateSha1
        val fixture = dexFixture(listOf(defaultCert))
        val inputs = linkedMapOf(spec.targetDex to fixture.bytes, nativeEntry to elf.bytes)
        val staged = SsmWorkflow.plan(spec, inputs, null, unlimitedBudget(), permissiveHost())
        val patched = staged.bytes(spec.targetDex)!!
        val index = fixture.stringIndices.getValue(defaultCert)
        assertArrayEquals(parseHex("1a00" + littleEndianHex(index, 2)),
            patched.copyOfRange(fixture.insnsOffset, fixture.insnsOffset + 4))
    }

    @Test
    fun `plan rejects missing and duplicate certificate reference strings before materialization`() {
        val spec = testSpec()
        val missing = buildDex(
            instructionsHex = "00".repeat(14) + "0000" + "0e00", registersSize = 1,
        )
        val missingError = assertThrows(PatchDiagnosticException::class.java) {
            SsmWorkflow.plan(
                spec,
                linkedMapOf(spec.targetDex to missing.bytes, nativeEntry to elf.bytes),
                cert,
                unlimitedBudget(),
                permissiveHost(),
            )
        }
        assertEquals(DiagnosticCode.TEMPLATE_NOT_FOUND, missingError.diagnostic.code)
        assertEquals("certificate reference", missingError.diagnostic.detail)

        val duplicate = dexFixture(listOf(cert, cert))
        val duplicateError = assertThrows(PatchDiagnosticException::class.java) {
            SsmWorkflow.plan(
                spec,
                linkedMapOf(spec.targetDex to duplicate.bytes, nativeEntry to elf.bytes),
                cert,
                unlimitedBudget(),
                permissiveHost(),
            )
        }
        assertEquals(DiagnosticCode.SITE_AMBIGUOUS, duplicateError.diagnostic.code)
        assertEquals("certificate reference", duplicateError.diagnostic.detail)
    }

    @Test
    fun `plan rejects incomplete transaction inputs`() {
        val spec = testSpec()
        val fixture = dexFixture(listOf(cert))
        assertThrows(IllegalArgumentException::class.java) {
            SsmWorkflow.plan(spec, mapOf(spec.targetDex to fixture.bytes), cert, unlimitedBudget(), permissiveHost())
        }
        assertThrows(IllegalArgumentException::class.java) {
            SsmWorkflow.plan(
                spec,
                mapOf(spec.targetDex to fixture.bytes, nativeEntry to elf.bytes, "extra.dex" to fixture.bytes),
                cert,
                unlimitedBudget(),
                permissiveHost(),
            )
        }
    }

    private fun dexFixture(strings: List<String>): DexFixture = buildDex(
        instructionsHex = "00".repeat(14) + "0000" + "0e00",
        registersSize = 1,
        extraStrings = strings,
    )

    private fun littleEndianHex(value: Int, bytes: Int): String =
        (0 until bytes).joinToString("") { "%02x".format((value ushr (it * 8)) and 0xff) }

    private fun sha256Hex(bytes: ByteArray): String =
        MessageDigest.getInstance("SHA-256").digest(bytes).joinToString("") { "%02x".format(it) }

    private fun unlimitedBudget() = AdmissionBudget(Long.MAX_VALUE, Long.MAX_VALUE, Long.MAX_VALUE)

    private fun permissiveHost() = HostCapabilities(
        exclusiveSnapshot = true,
        privateStaging = true,
        noImplicitRepackaging = false,
        validatesStagedOutputs = false,
        singlePublication = false,
        rollback = false,
    )

    private fun testSpec(): SsmSpec = SsmSpec(
        schemaVersion = 1,
        packageName = "com.sktelecom.ssm",
        versionName = "5.5.14.2648",
        dbDat = DbDatSpec(
            entry = "assets/db.dat",
            packerLibrary = "lib/arm64-v8a/libalib.so",
            blowfishOffset = 4,
            blowfishLength = 4168,
            blockHeaderSize = 40,
            hmacAlgorithm = "HmacSHA1",
            maskHex = "00".repeat(16),
            keySeedHex = "00".repeat(16),
            hmacMessageHex = "00".repeat(16),
            innerDexNames = listOf("classes.dex", "classes2.dex"),
        ),
        targetDex = "classes.dex",
        dexTargets = listOf(PinnedDexTarget(
            id = "cert_signature",
            key = DexKey(DexMethodKey("Lx/A;", "m"), "()V"),
            codeUnits = 9,
            registers = 1,
            sites = listOf(PinnedDexSite(14, "0000", "0700")),
        )),
        certificateReference = DexCertificateReferenceSpec(
            targetId = "cert_signature",
            relativeOffset = 0,
            originalHex = "00".repeat(14),
            shortOpcodeHex = "1a00",
            longOpcodeHex = "1b00",
            defaultCertificateSha1 = "a".repeat(40),
        ),
        addonDex = AddonDexSpec("ssm/addon.dex", "classes3.dex"),
        nativePatches = listOf(NativeLibrarySpec(
            nativeEntry,
            listOf(ElfSiteSpec("pinned", elf.functionOffset.toLong(), elf.abi.originalHex, elf.abi.replacementHex)),
        )),
        manifest = ManifestSpec(
            applicationClassFrom = "com.example.OldApp",
            applicationClassTo = "com.example.NewApp",
            decoyAttributeName = "android:name",
            decoyLookupKey = ":android:name",
            removedPermissions = setOf("android.permission.REMOVE"),
            removedServices = setOf("com.example.RemoveService"),
            scrubStrings = setOf("android.permission.REMOVE", "com.example.RemoveService"),
            compileSdkVersion = 30,
            compileSdkVersionCodename = "R",
            platformBuildVersionCode = 30,
            platformBuildVersionName = 11,
            targetSdkVersion = 30,
            inPlaceVersionCode = 9102648,
        ),
        deletedEntries = listOf("assets/packer.bin", "lib/arm64-v8a/libalib.so"),
        expectedDexSites = 2,
        expectedNativeSites = 1,
    )
}
