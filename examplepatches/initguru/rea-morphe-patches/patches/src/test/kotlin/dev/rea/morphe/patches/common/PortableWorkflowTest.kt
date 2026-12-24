package dev.rea.morphe.patches.common

import java.io.ByteArrayInputStream
import java.io.File
import java.security.MessageDigest
import java.util.zip.Adler32
import org.junit.jupiter.api.Assertions.assertArrayEquals
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

internal class PortableWorkflowTest {
    private val certificate = "ab".repeat(32)

    @Test
    fun `held-out version runs from v2 portable spec through selection trust and staged materialization`() {
        val spec: LocatorSpecV2 = checkNotNull(javaClass.classLoader.getResourceAsStream("portable/demo.v2.json"))
            .use { decodeLocatorV2(parseJsonSpecObject(it, "demo"), "demo") }
        assertEquals(2, spec.schemaVersion)
        assertEquals("dev.example.demo", spec.packageName)
        assertEquals("demo-release", spec.signerPolicyId)
        assertEquals(SpecMode.PORTABLE, spec.mode)
        assertEquals(setOf("1.0"), spec.knownVersions)
        assertEquals("classes.dex", spec.dex.single().entry)
        val target = spec.dex.single().targets.single() as PortableDexTarget
        assertEquals("demo-enable", target.id)
        assertEquals(DexKey(DexMethodKey("Lx/Demo;", "isEnabled"), "()Z"), target.key)
        assertEquals(2L..2L, target.codeUnits)
        assertEquals(1..1, target.registers)
        assertEquals(
            ReturnLiteralSite("allow-literal", 0, 1, ConstEncoding.FOUR_BIT),
            target.site,
        )

        val registry = SpecRegistry(listOf(
            SpecRegistration("demo-1.0", spec.packageName, spec.signerPolicyId, spec.mode, spec.knownVersions, spec),
        ))
        val fixture = buildDex("12000f00", returnType = "Z", owner = "Lx/Demo;", methodName = "isEnabled")
        val original = fixture.bytes.copyOf()
        val policy = SignerPolicy(spec.signerPolicyId, spec.packageName, setOf(certificate))
        val verified = FakeHostVerifiedApk(
            SignerEvidence(
                packageName = spec.packageName,
                versionName = "1.1",
                versionCode = null,
                snapshotId = "a".repeat(64),
                schemes = mapOf("V2" to setOf(certificate)),
                hostVerified = true,
            ),
            entries = mapOf("classes.dex" to fixture.bytes),
        )
        val authorization = SignerTrust.authorize(verified, policy)
        val selectionError = assertThrows(PatchDiagnosticException::class.java) {
            PatchTransaction.planSelected(
                authorization, registry, budget = MorpheHost.admissionBudget, host = MorpheHost.capabilities,
            )
        }
        assertEquals("SELECTION/SELECTION_UNVERIFIED unverified version", selectionError.message)
        assertTrue(verified.reads.isEmpty())

        val staged = PatchTransaction.planSelected(
            source = authorization,
            registry = registry,
            allowUnverifiedVersion = true,
            budget = MorpheHost.admissionBudget,
            host = MorpheHost.capabilities,
        )
        assertEquals(GuaranteeScope.IN_MEMORY_MATERIALIZATION, staged.guarantee)
        val output = staged.bytes("classes.dex")!!
        assertArrayEquals(parseHex("12100f00"), output.copyOfRange(fixture.insnsOffset, fixture.insnsOffset + 4))
        assertArrayEquals(expectedDexPatch(original, fixture.insnsOffset, "12100f00"), output)
        assertArrayEquals(DexPatcher.patch(original, listOf(target)), output)
        assertTrue(DexPatcher.isValid(output))
        assertArrayEquals(original, fixture.bytes)
    }

    @Test
    fun `MorpheHost admission budget checks declared sizes and rejects invalid maps`() {
        assertFalse(MorpheHost.capabilities.atomicPublicationSupported)
        assertFalse(MorpheHost.capabilities.privateStaging)
        assertFalse(MorpheHost.capabilities.singlePublication)
        assertEquals(64L * MIB, MorpheHost.admissionBudget.maxInputBytes)
        assertEquals(256L * MIB, MorpheHost.admissionBudget.maxWorkBytes)
        assertEquals(64L * MIB, MorpheHost.admissionBudget.maxStagedBytes)

        MorpheHost.checkDeclaredSizes(emptyMap())
        MorpheHost.checkDeclaredSizes(mapOf("classes.dex" to 5L * MIB, "libnative.so" to 7L * MIB))
        val peakLimitedTotal = MorpheHost.admissionBudget.maxWorkBytes / 5
        MorpheHost.checkDeclaredSizes(mapOf("classes.dex" to peakLimitedTotal))
        MorpheHost.checkDeclaredSizes(
            mapOf("classes.dex" to 2L, "libnative.so" to 3L),
            AdmissionBudget(5, 25, 5),
        )

        val overInput = assertThrows(PatchDiagnosticException::class.java) {
            MorpheHost.checkDeclaredSizes(mapOf("classes.dex" to 64L * MIB + 1L))
        }
        assertEquals(ValidationPhase.ADMISSION, overInput.diagnostic.phase)
        assertEquals(DiagnosticCode.ADMISSION_EXCEEDED, overInput.diagnostic.code)
        assertEquals("input bytes", overInput.diagnostic.detail)

        val overStaged = assertThrows(PatchDiagnosticException::class.java) {
            MorpheHost.checkDeclaredSizes(mapOf("classes.dex" to 4L), AdmissionBudget(10, 100, 3))
        }
        assertEquals(ValidationPhase.ADMISSION, overStaged.diagnostic.phase)
        assertEquals(DiagnosticCode.ADMISSION_EXCEEDED, overStaged.diagnostic.code)
        assertEquals("staged bytes", overStaged.diagnostic.detail)

        val overWork = assertThrows(PatchDiagnosticException::class.java) {
            MorpheHost.checkDeclaredSizes(mapOf("classes.dex" to 4L), AdmissionBudget(10, 19, 10))
        }
        assertEquals(ValidationPhase.ADMISSION, overWork.diagnostic.phase)
        assertEquals(DiagnosticCode.ADMISSION_EXCEEDED, overWork.diagnostic.code)
        assertEquals("work bytes", overWork.diagnostic.detail)

        val peakWork = assertThrows(PatchDiagnosticException::class.java) {
            MorpheHost.checkDeclaredSizes(mapOf("classes.dex" to peakLimitedTotal + 1L))
        }
        assertEquals(ValidationPhase.ADMISSION, peakWork.diagnostic.phase)
        assertEquals(DiagnosticCode.ADMISSION_EXCEEDED, peakWork.diagnostic.code)
        assertEquals("work bytes", peakWork.diagnostic.detail)

        val overflow = assertThrows(PatchDiagnosticException::class.java) {
            MorpheHost.checkDeclaredSizes(mapOf("a" to Long.MAX_VALUE, "b" to 1L))
        }
        assertEquals(ValidationPhase.ADMISSION, overflow.diagnostic.phase)
        assertEquals(DiagnosticCode.ADMISSION_EXCEEDED, overflow.diagnostic.code)

        for (declared in listOf(
            mapOf("classes.dex" to -1L),
            mapOf("classes.dex" to 1L, "libnative.so" to -2L),
        )) {
            val invalid = assertThrows(PatchDiagnosticException::class.java) {
                MorpheHost.checkDeclaredSizes(declared)
            }
            assertEquals(ValidationPhase.ADMISSION, invalid.diagnostic.phase)
            assertEquals(DiagnosticCode.INVALID_VALUE, invalid.diagnostic.code)
        }
    }

    @Test
    fun `MorpheHost checkShellTotals enforces input output and combined shell limits`() {
        val budget = AdmissionBudget(maxInputBytes = 100, maxWorkBytes = 200, maxStagedBytes = 100)
        MorpheHost.checkShellTotals(0L, 0L, budget)
        MorpheHost.checkShellTotals(100L, 100L, budget)

        val input = assertThrows(PatchDiagnosticException::class.java) {
            MorpheHost.checkShellTotals(101L, 0L, budget)
        }
        assertEquals(ValidationPhase.ADMISSION, input.diagnostic.phase)
        assertEquals(DiagnosticCode.ADMISSION_EXCEEDED, input.diagnostic.code)
        assertEquals("input bytes", input.diagnostic.detail)

        val output = assertThrows(PatchDiagnosticException::class.java) {
            MorpheHost.checkShellTotals(0L, 101L, budget)
        }
        assertEquals(ValidationPhase.ADMISSION, output.diagnostic.phase)
        assertEquals(DiagnosticCode.ADMISSION_EXCEEDED, output.diagnostic.code)
        assertEquals("staged bytes", output.diagnostic.detail)

        val work = assertThrows(PatchDiagnosticException::class.java) {
            MorpheHost.checkShellTotals(100L, 100L, AdmissionBudget(100, 199, 100))
        }
        assertEquals(ValidationPhase.ADMISSION, work.diagnostic.phase)
        assertEquals(DiagnosticCode.ADMISSION_EXCEEDED, work.diagnostic.code)
        assertEquals("work bytes", work.diagnostic.detail)

        val overflow = assertThrows(PatchDiagnosticException::class.java) {
            MorpheHost.checkShellTotals(
                Long.MAX_VALUE,
                1L,
                AdmissionBudget(Long.MAX_VALUE, Long.MAX_VALUE, Long.MAX_VALUE),
            )
        }
        assertEquals(ValidationPhase.ADMISSION, overflow.diagnostic.phase)
        assertEquals(DiagnosticCode.ADMISSION_EXCEEDED, overflow.diagnostic.code)
        assertEquals("work bytes", overflow.diagnostic.detail)

        for ((inputBytes, outputBytes, invalidBudget) in listOf(
            Triple(-1L, 0L, budget),
            Triple(0L, -1L, budget),
            Triple(0L, 0L, AdmissionBudget(-1, 0, 0)),
            Triple(0L, 0L, AdmissionBudget(0, -1, 0)),
            Triple(0L, 0L, AdmissionBudget(0, 0, -1)),
        )) {
            val invalid = assertThrows(PatchDiagnosticException::class.java) {
                MorpheHost.checkShellTotals(inputBytes, outputBytes, invalidBudget)
            }
            assertEquals(ValidationPhase.ADMISSION, invalid.diagnostic.phase)
            assertEquals(DiagnosticCode.INVALID_VALUE, invalid.diagnostic.code)
        }
    }

    @Test
    fun `MorpheHost checkCombinedWorkBudget enforces shell plus transaction peak boundaries`() {
        val exact = AdmissionBudget(maxInputBytes = 100, maxWorkBytes = 130, maxStagedBytes = 100)
        MorpheHost.checkCombinedWorkBudget(
            shellResidentBytes = 10L,
            transactionInputBytes = 20L,
            transactionOutputBytes = 30L,
            budget = exact,
        )
        MorpheHost.checkCombinedWorkBudget(0L, 0L, 0L, AdmissionBudget(0, 0, 0))

        val boundary = assertThrows(PatchDiagnosticException::class.java) {
            MorpheHost.checkCombinedWorkBudget(10L, 20L, 30L, exact.copy(maxWorkBytes = 129))
        }
        assertEquals(ValidationPhase.ADMISSION, boundary.diagnostic.phase)
        assertEquals(DiagnosticCode.ADMISSION_EXCEEDED, boundary.diagnostic.code)
        assertEquals("work bytes", boundary.diagnostic.detail)

        val oneByteOver = assertThrows(PatchDiagnosticException::class.java) {
            MorpheHost.checkCombinedWorkBudget(11L, 20L, 30L, exact)
        }
        assertEquals(ValidationPhase.ADMISSION, oneByteOver.diagnostic.phase)
        assertEquals(DiagnosticCode.ADMISSION_EXCEEDED, oneByteOver.diagnostic.code)
        assertEquals("work bytes", oneByteOver.diagnostic.detail)

        for ((shellResident, transactionInput, transactionOutput) in listOf(
            Triple(-1L, 0L, 0L),
            Triple(0L, -1L, 0L),
            Triple(0L, 0L, -1L),
        )) {
            val invalid = assertThrows(PatchDiagnosticException::class.java) {
                MorpheHost.checkCombinedWorkBudget(shellResident, transactionInput, transactionOutput, exact)
            }
            assertEquals(ValidationPhase.ADMISSION, invalid.diagnostic.phase)
            assertEquals(DiagnosticCode.INVALID_VALUE, invalid.diagnostic.code)
        }
        val invalidBudget = assertThrows(PatchDiagnosticException::class.java) {
            MorpheHost.checkCombinedWorkBudget(0L, 0L, 0L, AdmissionBudget(0, -1, 0))
        }
        assertEquals(ValidationPhase.ADMISSION, invalidBudget.diagnostic.phase)
        assertEquals(DiagnosticCode.INVALID_VALUE, invalidBudget.diagnostic.code)

        val overflowInput = assertThrows(PatchDiagnosticException::class.java) {
            MorpheHost.checkCombinedWorkBudget(
                shellResidentBytes = 0L,
                transactionInputBytes = Long.MAX_VALUE / 3 + 1L,
                transactionOutputBytes = 0L,
                budget = AdmissionBudget(Long.MAX_VALUE, Long.MAX_VALUE, Long.MAX_VALUE),
            )
        }
        assertEquals(ValidationPhase.ADMISSION, overflowInput.diagnostic.phase)
        assertEquals(DiagnosticCode.ADMISSION_EXCEEDED, overflowInput.diagnostic.code)
        assertEquals("work bytes", overflowInput.diagnostic.detail)

        val overflowOutput = assertThrows(PatchDiagnosticException::class.java) {
            MorpheHost.checkCombinedWorkBudget(
                shellResidentBytes = 0L,
                transactionInputBytes = 0L,
                transactionOutputBytes = Long.MAX_VALUE / 2 + 1L,
                budget = AdmissionBudget(Long.MAX_VALUE, Long.MAX_VALUE, Long.MAX_VALUE),
            )
        }
        assertEquals(ValidationPhase.ADMISSION, overflowOutput.diagnostic.phase)
        assertEquals(DiagnosticCode.ADMISSION_EXCEEDED, overflowOutput.diagnostic.code)
        assertEquals("work bytes", overflowOutput.diagnostic.detail)
    }

    @Test
    fun `MorpheHost readBounded enforces file and stream limits`() {
        val exact = ByteArray(8 * 1024 + 7) { index -> index.toByte() }
        assertArrayEquals(exact, MorpheHost.readBounded(ByteArrayInputStream(exact), exact.size.toLong(), "stream"))
        assertBoundedReadRejected {
            MorpheHost.readBounded(ByteArrayInputStream(exact), exact.size.toLong() - 1L, "stream")
        }
        assertBoundedReadRejected {
            MorpheHost.readBounded(ByteArrayInputStream(exact), -1L, "stream")
        }

        val file = File.createTempFile("morphe-read-bounded", ".bin")
        try {
            file.writeBytes(exact)
            assertArrayEquals(exact, MorpheHost.readBounded(file, exact.size.toLong(), "file"))
            assertBoundedReadRejected {
                MorpheHost.readBounded(file, exact.size.toLong() - 1L, "file")
            }
            assertBoundedReadRejected {
                MorpheHost.readBounded(file, -1L, "file")
            }
        } finally {
            file.delete()
        }
    }

    private fun assertBoundedReadRejected(action: () -> ByteArray) {
        val error = assertThrows(PatchDiagnosticException::class.java) { action() }
        assertEquals(ValidationPhase.ADMISSION, error.diagnostic.phase)
        assertEquals(DiagnosticCode.ADMISSION_EXCEEDED, error.diagnostic.code)
        assertEquals("bounded read", error.diagnostic.detail)
        assertTrue(error.message.orEmpty().contains("bounded read"), "rendered message: ${error.message}")
    }

    @Test
    fun `MorpheHost capabilities limit publication guarantee to in-memory materialization`() {
        val fixture = buildDex("12000f00", returnType = "Z")
        val pinned = PinnedDexTarget(
            "enable",
            DexKey(DexMethodKey("Lx/A;", "m"), "()Z"),
            2,
            1,
            listOf(PinnedDexSite(0, "1200", "1210")),
        )
        val staged = PatchTransaction.plan(
            mapOf("classes.dex" to fixture.bytes),
            listOf(DexPatchJob("classes.dex", listOf(pinned))),
            MorpheHost.admissionBudget,
            MorpheHost.capabilities,
        )
        assertFalse(MorpheHost.capabilities.atomicPublicationSupported)
        assertEquals(GuaranteeScope.IN_MEMORY_MATERIALIZATION, staged.guarantee)
    }

    @Test
    fun `bundled Store native portable spec stages all four abi relocations through trust selection`() {
        val spec = checkNotNull(javaClass.classLoader.getResourceAsStream("portable/store_native_v2_1_26_0.json"))
            .use { decodeLocatorV2(parseJsonSpecObject(it, "store-native"), "store-native") }
        assertEquals(SpecMode.PORTABLE, spec.mode)
        assertTrue(spec.dex.isEmpty())
        assertEquals(4, spec.native.size)

        val fixtures = mapOf(
            "lib/arm64-v8a/libsecurity-checker-lib.so" to
                nativeElfFixture(NativeElfAbi.AARCH64, functionOffsetInText = 4),
            "lib/armeabi-v7a/libsecurity-checker-lib.so" to
                nativeElfFixture(NativeElfAbi.ARM32, functionOffsetInText = 4),
            "lib/x86/libsecurity-checker-lib.so" to
                nativeElfFixture(NativeElfAbi.X86, functionOffsetInText = 4),
            "lib/x86_64/libsecurity-checker-lib.so" to
                nativeElfFixture(NativeElfAbi.X86_64, functionOffsetInText = 4),
        )
        val entries = fixtures.mapValues { it.value.bytes }
        val originals = entries.mapValues { it.value.copyOf() }
        val registry = SpecRegistry(listOf(
            SpecRegistration(
                "store-native-${spec.packageName}", spec.packageName, spec.signerPolicyId,
                spec.mode, spec.knownVersions, spec,
            ),
        ))
        val certificate = "cd".repeat(32)
        val verified = FakeHostVerifiedApk(
            SignerEvidence(
                packageName = spec.packageName,
                versionName = "1.26.0",
                versionCode = "12600",
                snapshotId = "e".repeat(64),
                schemes = mapOf("V2" to setOf(certificate)),
                hostVerified = true,
            ),
            entries = entries,
        )
        val source = SignerTrust.authorize(
            verified,
            SignerPolicy(spec.signerPolicyId, spec.packageName, setOf(certificate)),
        )
        val staged = PatchTransaction.planSelected(
            source,
            registry,
            budget = MorpheHost.admissionBudget,
            host = MorpheHost.capabilities,
        )

        assertEquals(entries.keys, staged.entries)
        assertEquals(GuaranteeScope.IN_MEMORY_MATERIALIZATION, staged.guarantee)
        assertEquals(entries.keys.map { it to originals.getValue(it).size.toLong() }, verified.reads)
        for ((entry, fixture) in fixtures) {
            val original = originals.getValue(entry)
            val expected = ElfPatcher.patch(
                original,
                listOf(ElfSiteSpec("pinned", fixture.functionOffset.toLong(), fixture.abi.originalHex,
                    fixture.abi.replacementHex)),
                entry,
            )
            val output = staged.bytes(entry)!!
            assertArrayEquals(expected, output, entry)
            val width = fixture.abi.replacementHex.length / 2
            assertArrayEquals(
                parseHex(fixture.abi.replacementHex),
                output.copyOfRange(fixture.functionOffset, fixture.functionOffset + width),
                entry,
            )
            assertEquals(
                staged.artifact(entry)!!.inputDigestSha256,
                MessageDigest.getInstance("SHA-256").digest(original).toHexString(),
            )
        }
        assertArrayEquals(originals.getValue("lib/arm64-v8a/libsecurity-checker-lib.so"),
            entries.getValue("lib/arm64-v8a/libsecurity-checker-lib.so"))
    }

    private fun expectedDexPatch(input: ByteArray, offset: Int, insnsHex: String): ByteArray {
        val expected = input.copyOf()
        parseHex(insnsHex).copyInto(expected, offset)
        val signature = MessageDigest.getInstance("SHA-1").digest(expected.copyOfRange(32, expected.size))
        signature.copyInto(expected, 12)
        val checksum = Adler32().apply { update(expected, 12, expected.size - 12) }.value
        writeU32(expected, 8, checksum)
        return expected
    }

    private companion object {
        const val MIB = 1024L * 1024L
    }
}
