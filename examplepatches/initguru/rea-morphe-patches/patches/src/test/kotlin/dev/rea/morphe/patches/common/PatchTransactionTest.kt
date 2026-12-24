package dev.rea.morphe.patches.common

import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.security.MessageDigest
import java.util.AbstractList
import java.util.HexFormat
import java.util.zip.Adler32
import org.junit.jupiter.api.Assertions.assertArrayEquals
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

internal class PatchTransactionTest {
    private val budget = AdmissionBudget(Long.MAX_VALUE, Long.MAX_VALUE, Long.MAX_VALUE)
    private val host = HostCapabilities(true, true, true, true, true, true)
    private val key = DexKey(DexMethodKey("Lx/A;", "m"), "()Z")
    private val pinned = PinnedDexTarget("pinned", key, 2, 1, listOf(PinnedDexSite(0, "1200", "1210")))
    private val portable = PortableDexTarget(
        "portable", key, 2L..2L, 1..1, ReturnLiteralSite("site", 0, 1, ConstEncoding.FOUR_BIT),
    )
    private val signer = "ab".repeat(32)
    private val policy = SignerPolicy("release", "dev.example.reader", setOf(signer))
    private val evidence = SignerEvidence(
        "dev.example.reader", "2.0", null, "a".repeat(64), mapOf("V2" to setOf(signer)), hostVerified = true,
    )
    private val portableSpec = LocatorSpecV2(
        2, "dev.example.reader", "release", SpecMode.PORTABLE, setOf("2.0"),
        listOf(DexSpecEntry("classes.dex", listOf(portable))),
    )
    private val registration = SpecRegistration(
        "reader", "dev.example.reader", "release", SpecMode.PORTABLE, setOf("2.0"), portableSpec,
    )

    @Test
    fun `mixed pinned jobs stage exact format outputs and digests without sharing mutable bytes`() {
        val pinnedFixture = buildDex("12000f00", returnType = "Z")
        val secondFixture = buildDex("12010f01", registersSize = 2, returnType = "Z")
        val native = elfFixture()
        val sites = listOf(ElfSiteSpec("payload", 92, "0102", "0304"))
        val pinnedTarget = PinnedDexTarget("pinned", key, 2, 1, listOf(PinnedDexSite(0, "1200", "aabb")))
        val secondTarget = PinnedDexTarget("second", key, 2, 2, listOf(PinnedDexSite(0, "1201", "1211")))
        val jobs = listOf(
            ElfPatchJob("native.so", sites), DexPatchJob("pinned.dex", listOf(pinnedTarget)),
            DexPatchJob("second.dex", listOf(secondTarget)),
        )
        val inputs = mapOf(
            "native.so" to native, "pinned.dex" to pinnedFixture.bytes,
            "second.dex" to secondFixture.bytes,
        )
        val originals = inputs.mapValues { it.value.copyOf() }
        val expected = mapOf(
            "native.so" to ElfPatcher.patch(native, sites, "native.so"),
            "pinned.dex" to expectedDexPatch(pinnedFixture.bytes, pinnedFixture.insnsOffset, parseHex("aabb")),
            "second.dex" to expectedDexPatch(secondFixture.bytes, secondFixture.insnsOffset, parseHex("1211")),
        )
        assertFalse(
            expected.getValue("pinned.dex").contentEquals(expected.getValue("second.dex")),
            "DEX outputs must be distinguishable so swapping them fails",
        )
        assertEquals(3, expected.values.map(::sha256).toSet().size)
        for (order in listOf(jobs, jobs.reversed())) {
            val stage = PatchTransaction.plan(inputs, order, budget, host)
            assertEquals(listOf("native.so", "pinned.dex", "second.dex"), stage.entries.toList())
            assertNull(stage.artifact("absent"))
            assertNull(stage.bytes("absent"))
            for ((entry, output) in expected) {
                val artifact = stage.artifact(entry)!!
                assertEquals(entry, artifact.entry)
                assertEquals(sha256(originals.getValue(entry)), artifact.inputDigestSha256)
                assertEquals(sha256(output), artifact.outputDigestSha256)
                assertArrayEquals(output, stage.bytes(entry))
                stage.bytes(entry)!!.fill(0)
                artifact.bytes().fill(0)
                assertArrayEquals(output, artifact.bytes())
                assertArrayEquals(originals.getValue(entry), inputs.getValue(entry))
            }
        }
    }

    @Test
    fun `pinned certificate reference forwards override digest into the staged output`() {
        val defaultCert = "a".repeat(40)
        val overrideCert = "b".repeat(40)
        val referenceLength = 14
        val fixture = buildDex(
            instructionsHex = "00".repeat(referenceLength) + "12340e00",
            extraStrings = listOf(defaultCert, overrideCert),
        )
        val target = PinnedDexTarget(
            "cert", DexKey(DexMethodKey("Lx/A;", "m"), "()V"), 9, 1,
            listOf(PinnedDexSite(referenceLength, "1234", "5678")),
        )
        val reference = DexCertificateReferenceSpec(
            targetId = "cert",
            relativeOffset = 0,
            originalHex = "00".repeat(referenceLength),
            shortOpcodeHex = "1a01",
            longOpcodeHex = "1b01",
            defaultCertificateSha1 = defaultCert,
        )
        val inputs = mapOf("cert.dex" to fixture.bytes.copyOf())
        val original = inputs.getValue("cert.dex").copyOf()
        val overrideIndex = fixture.stringIndices.getValue(overrideCert)
        val defaultIndex = fixture.stringIndices.getValue(defaultCert)
        val expectedOverride = expectedDexPatch(
            expectedDexPatch(original, fixture.insnsOffset + referenceLength, parseHex("5678")),
            fixture.insnsOffset,
            parseHex("1a01" + littleEndianHex(overrideIndex, 2) + "0000".repeat(5)),
        )
        val expectedDefault = expectedDexPatch(
            expectedDexPatch(original, fixture.insnsOffset + referenceLength, parseHex("5678")),
            fixture.insnsOffset,
            parseHex("1a01" + littleEndianHex(defaultIndex, 2) + "0000".repeat(5)),
        )

        val staged = PatchTransaction.plan(
            inputs,
            listOf(DexPatchJob("cert.dex", listOf(target), reference, overrideCert)),
            budget,
            host,
        ).bytes("cert.dex")!!
        val direct = DexPatcher.patch(
            original, listOf(target), reference, overrideCert, "cert.dex",
        )
        val directDefault = DexPatcher.patch(
            original, listOf(target), reference, null, "cert.dex",
        )
        assertArrayEquals(expectedOverride, staged)
        assertArrayEquals(direct, staged)
        assertFalse(staged.contentEquals(expectedDefault))
        assertFalse(direct.contentEquals(directDefault))
        assertArrayEquals(directDefault, expectedDefault)
        assertEquals(sha256(expectedOverride), sha256(staged))
    }

    @Test
    fun `job list mutation after snapshot cannot smuggle an unauthorized portable target`() {
        val fixture = buildDex("12000f00", returnType = "Z")
        val pinnedTarget = PinnedDexTarget("pinned", key, 2, 1, listOf(PinnedDexSite(0, "1200", "aabb")))
        val portableTarget = PortableDexTarget(
            "portable", key, 2L..2L, 1..1, ReturnLiteralSite("site", 0, 1, ConstEncoding.FOUR_BIT),
        )
        val pinnedJob = DexPatchJob("classes.dex", listOf(pinnedTarget))
        val portableJob = DexPatchJob("classes.dex", listOf(portableTarget))
        var calls = 0
        val mutatingJobs = object : AbstractList<PatchJobSpec>() {
            override val size: Int get() = 1
            override fun get(index: Int): PatchJobSpec {
                calls += 1
                return if (calls <= 2) pinnedJob else portableJob
            }
        }

        val stage = PatchTransaction.plan(
            mapOf("classes.dex" to fixture.bytes), mutatingJobs, budget, host,
        )
        val expectedPinned = expectedDexPatch(fixture.bytes, fixture.insnsOffset, parseHex("aabb"))
        val expectedPortable = expectedDexPatch(fixture.bytes, fixture.insnsOffset, parseHex("1210"))
        assertTrue(calls >= 1)
        assertArrayEquals(expectedPinned, stage.bytes("classes.dex"))
        assertFalse(stage.bytes("classes.dex")!!.contentEquals(expectedPortable))
    }

    @Test
    fun `duplicate producers reject before decoding and name the smallest duplicate`() {
        val inputs = mapOf("a.dex" to byteArrayOf(1), "b.dex" to byteArrayOf(2))
        val jobs = listOf(
            DexPatchJob("b.dex", emptyList()), DexPatchJob("b.dex", emptyList()),
            DexPatchJob("a.dex", emptyList()), ElfPatchJob("a.dex", emptyList()),
        )
        for ((duplicates, entry) in listOf(jobs to "a.dex", jobs.take(2) to "b.dex")) {
            for (order in listOf(duplicates, duplicates.reversed())) {
                reject(ValidationPhase.GRAPH_OWNERSHIP, DiagnosticCode.JOB_DUPLICATE, entry) {
                    PatchTransaction.plan(inputs, order, AdmissionBudget(2, 10, 2), host)
                }
            }
        }
    }

    @Test
    fun `absent and blank entries fail graph ownership before planning`() {
        reject(ValidationPhase.GRAPH_OWNERSHIP, DiagnosticCode.ARTIFACT_NOT_FOUND, "missing.dex") {
            PatchTransaction.plan(emptyMap(), listOf(DexPatchJob("missing.dex", emptyList())), AdmissionBudget(0, 0, 0), host)
        }
        reject(ValidationPhase.GRAPH_OWNERSHIP, DiagnosticCode.INVALID_VALUE) {
            PatchTransaction.plan(emptyMap(), listOf(DexPatchJob(" ", emptyList())), budget, host)
        }
    }

    @Test
    fun `admission checks input staged and work budgets before structural decoding`() {
        val inputs = mapOf("bad.dex" to ByteArray(3), "unused" to ByteArray(2))
        val jobs = listOf(DexPatchJob("bad.dex", emptyList()))
        for ((limit, detail) in listOf(
            AdmissionBudget(4, 17, 3) to "input bytes",
            AdmissionBudget(5, 17, 2) to "staged bytes",
            AdmissionBudget(5, 16, 3) to "work bytes",
        )) {
            val error = reject(ValidationPhase.ADMISSION, DiagnosticCode.ADMISSION_EXCEEDED) {
                PatchTransaction.plan(inputs, jobs, limit, host)
            }
            assertEquals(detail, error.diagnostic.detail)
        }
        for (invalid in listOf(AdmissionBudget(-1, 0, 0), AdmissionBudget(0, -1, 0), AdmissionBudget(0, 0, -1))) {
            reject(ValidationPhase.ADMISSION, DiagnosticCode.INVALID_VALUE) {
                PatchTransaction.plan(emptyMap(), emptyList(), invalid, host)
            }
        }
    }

    @Test
    fun `admission charges inputs snapshots and staged copies and accepts equality at 520 work bytes`() {
        val elf = elfFixture()
        val inputs = mapOf("native.so" to elf, "unused" to ByteArray(20))
        val jobs = listOf(ElfPatchJob("native.so", emptyList()))
        val error = reject(ValidationPhase.ADMISSION, DiagnosticCode.ADMISSION_EXCEEDED) {
            PatchTransaction.plan(inputs, jobs, AdmissionBudget(120, 519, 100), host)
        }
        assertEquals("work bytes", error.diagnostic.detail)

        val stage = PatchTransaction.plan(
            inputs,
            jobs,
            AdmissionBudget(120, 520, 100),
            host,
        )
        assertArrayEquals(elf, stage.bytes("native.so"))
    }

    @Test
    fun `admission peak reservation rejects overflow instead of wrapping`() {
        val error = assertThrows(PatchDiagnosticException::class.java) {
            requireAdmissionTotals(
                inputBytes = Long.MAX_VALUE,
                claimedBytes = 1L,
                stagedBytes = 0L,
                budget = AdmissionBudget(Long.MAX_VALUE, Long.MAX_VALUE, Long.MAX_VALUE),
            )
        }
        assertEquals(ValidationPhase.ADMISSION, error.diagnostic.phase)
        assertEquals(DiagnosticCode.ADMISSION_EXCEEDED, error.diagnostic.code)
        assertEquals("work bytes", error.diagnostic.detail)
    }

    @Test
    fun `workspace rejects portable work after admission and before graph ownership`() {
        val inputs = mapOf("classes.dex" to buildDex("12000f00", returnType = "Z").bytes)
        val portableJobs = listOf(DexPatchJob("classes.dex", listOf(portable)))
        reject(ValidationPhase.ADMISSION, DiagnosticCode.ADMISSION_EXCEEDED) {
            PatchTransaction.plan(inputs, portableJobs, AdmissionBudget(0, 0, 0), host)
        }
        for (workspace in listOf(inputs, emptyMap())) {
            val error = reject(ValidationPhase.TRUST, DiagnosticCode.TRUST_REQUIRED) {
                PatchTransaction.plan(workspace, portableJobs, budget, host)
            }
            assertEquals("TRUST/TRUST_REQUIRED verified snapshot required", error.message)
        }
    }

    @Test
    fun `selected workflow rejects incompatible registrations and payloads before extraction`() {
        val verified = FakeHostVerifiedApk(evidence)
        val source = SignerTrust.authorize(verified, policy)
        for (invalid in listOf(
            registration.copy(mode = SpecMode.PINNED),
            registration.copy(payload = portableSpec.copy(mode = SpecMode.PINNED)),
            registration.copy(payload = portableSpec.copy(schemaVersion = 1)),
            registration.copy(payload = portableSpec.copy(packageName = "dev.example.other")),
            registration.copy(payload = portableSpec.copy(signerPolicyId = "other")),
        )) {
            val error = reject(ValidationPhase.SELECTION, DiagnosticCode.INVALID_VALUE) {
                PatchTransaction.planSelected(source, SpecRegistry(listOf(invalid)), budget = budget, host = host)
            }
            assertEquals("SELECTION/INVALID_VALUE selected spec mismatch", error.message)
        }
        for (unmatched in listOf(
            registration.copy(packageName = "dev.example.other"),
            registration.copy(signerPolicyId = "other"),
        )) {
            reject(ValidationPhase.SELECTION, DiagnosticCode.SELECTION_NONE) {
                PatchTransaction.planSelected(source, SpecRegistry(listOf(unmatched)), budget = budget, host = host)
            }
        }
        assertTrue(verified.reads.isEmpty())
    }

    @Test
    fun `selected workflow admits all required entries before reading any and reads them in order`() {
        val classes = buildDex("12000f00", returnType = "Z").bytes
        val second = buildDex("12000f00", registersSize = 2, returnType = "Z").bytes
        val secondTarget = portable.copy(id = "second", registers = 2..2)
        val payload = portableSpec.copy(dex = listOf(DexSpecEntry("classes2.dex", listOf(secondTarget))) + portableSpec.dex)
        val registry = SpecRegistry(listOf(registration.copy(payload = payload)))
        val entries = mapOf("classes2.dex" to second, "classes.dex" to classes, "ignored" to ByteArray(1))
        val sizes = entries.mapValues { it.value.size.toLong() }
        val total = classes.size.toLong() + second.size
        val exact = AdmissionBudget(total, total * 5, total)
        val incomplete = FakeHostVerifiedApk(evidence, entries, sizes - "classes2.dex")
        reject(ValidationPhase.GRAPH_OWNERSHIP, DiagnosticCode.ARTIFACT_NOT_FOUND) {
            PatchTransaction.planSelected(SignerTrust.authorize(incomplete, policy), registry, budget = exact, host = host)
        }
        assertTrue(incomplete.reads.isEmpty())

        val overflow = FakeHostVerifiedApk(evidence, entries, sizes + ("classes.dex" to Long.MAX_VALUE))
        reject(ValidationPhase.ADMISSION, DiagnosticCode.ADMISSION_EXCEEDED) {
            PatchTransaction.planSelected(SignerTrust.authorize(overflow, policy), registry, budget = budget, host = host)
        }
        assertTrue(overflow.reads.isEmpty())

        val verified = FakeHostVerifiedApk(evidence, entries, sizes)
        val source = SignerTrust.authorize(verified, policy)
        val error = reject(ValidationPhase.ADMISSION, DiagnosticCode.ADMISSION_EXCEEDED) {
            PatchTransaction.planSelected(
                source, registry, budget = exact.copy(maxWorkBytes = exact.maxWorkBytes - 1), host = host,
            )
        }
        assertEquals("work bytes", error.diagnostic.detail)
        assertTrue(verified.reads.isEmpty())
        val staged = PatchTransaction.planSelected(source, registry, budget = exact, host = host)
        assertEquals(listOf("classes.dex" to sizes.getValue("classes.dex"),
            "classes2.dex" to sizes.getValue("classes2.dex")), verified.reads)
        assertEquals(setOf("classes.dex", "classes2.dex"), staged.entries)
        assertArrayEquals(DexPatcher.patch(classes, listOf(portable)), staged.bytes("classes.dex"))
        assertArrayEquals(DexPatcher.patch(second, listOf(secondTarget)), staged.bytes("classes2.dex"))
    }

    @Test
    fun `selected workflow rejects a bounded read failure or a returned size mismatch`() {
        val bytes = buildDex("12000f00", returnType = "Z").bytes
        val actualSize = bytes.size.toLong()
        val registry = SpecRegistry(listOf(registration))
        for ((declaredSize, detail) in listOf(
            (actualSize - 1) to "entry read failed",
            (actualSize + 1) to "entry size mismatch",
        )) {
            val verified = FakeHostVerifiedApk(
                evidence, mapOf("classes.dex" to bytes), mapOf("classes.dex" to declaredSize),
            )
            val error = reject(ValidationPhase.ADMISSION, DiagnosticCode.INVALID_ARTIFACT) {
                PatchTransaction.planSelected(
                    SignerTrust.authorize(verified, policy), registry, budget = budget, host = host,
                )
            }
            assertEquals("ADMISSION/INVALID_ARTIFACT $detail", error.message)
            assertEquals(listOf("classes.dex" to declaredSize), verified.reads)
        }
    }

    @Test
    fun `global failure picks phase before entry and never materializes any job`() {
        val valid = buildDex("12000f00", returnType = "Z").bytes
        val originals = mapOf("0.dex" to valid.copyOf(), "a.dex" to valid.copyOf(), "b.dex" to ByteArray(3))
        val inputs = originals.mapValues { it.value.copyOf() }
        val missing = pinned.copy(key = key.copy(method = key.method.copy(name = "absent")))
        val jobs = listOf(
            DexPatchJob("0.dex", listOf(pinned)), DexPatchJob("a.dex", listOf(missing)),
            DexPatchJob("b.dex", listOf(pinned)),
        )
        for (order in listOf(jobs, jobs.reversed())) {
            reject(ValidationPhase.STRUCTURAL_DECODING, DiagnosticCode.INVALID_ARTIFACT, "b.dex") {
                PatchTransaction.plan(inputs, order, budget, host)
            }
            for ((entry, bytes) in inputs) assertArrayEquals(originals.getValue(entry), bytes)
        }
        val resolutionJobs = listOf(DexPatchJob("b.dex", listOf(missing)), DexPatchJob("a.dex", listOf(missing)))
        for (order in listOf(resolutionJobs, resolutionJobs.reversed())) {
            reject(ValidationPhase.RESOLUTION, DiagnosticCode.METHOD_NOT_FOUND, "a.dex") {
                PatchTransaction.plan(inputs + ("b.dex" to valid), order, budget, host)
            }
        }
    }

    @Test
    fun `plan validates without output and materializes from held snapshots`() {
        val fixture = buildDex("12000f00", returnType = "Z")
        val original = fixture.bytes.copyOf()
        val plan = DexPatcher.plan(fixture.bytes, listOf(pinned))
        fixture.bytes.fill(0)

        val output = plan.materialize()
        assertTrue(DexPatcher.isValid(output))
        assertArrayEquals(DexPatcher.patch(original, listOf(pinned)), output)
    }

    @Test
    fun `malformed later DEX outranks ELF conflicts and ELF diagnostics keep their own phases`() {
        val elf = elfFixture()
        val sites = listOf(ElfSiteSpec("payload", 92, "0102", "0304"))
        val overlapping = listOf(
            ElfSiteSpec("first", 92, "0102", "0304"),
            ElfSiteSpec("second", 93, "0200", "0506"),
        )
        val jobs = listOf(ElfPatchJob("a.so", overlapping), DexPatchJob("z.dex", emptyList()))
        val inputs = mapOf("a.so" to elf, "z.dex" to ByteArray(3))
        for (order in listOf(jobs, jobs.reversed())) {
            val error = reject(ValidationPhase.STRUCTURAL_DECODING, DiagnosticCode.INVALID_ARTIFACT, "z.dex") {
                PatchTransaction.plan(inputs, order, budget, host)
            }
            assertEquals("STRUCTURAL_DECODING/INVALID_ARTIFACT node=z.dex", error.message)
        }

        val mismatch = listOf(ElfSiteSpec("mismatch", 92, "ffff", "0304"))
        val mismatchError = reject(ValidationPhase.RESOLUTION, DiagnosticCode.ORIGINAL_MISMATCH, "a.so") {
            PatchTransaction.plan(
                mapOf("a.so" to elf),
                listOf(ElfPatchJob("a.so", mismatch)),
                budget,
                host,
            )
        }
        assertEquals("ELF original bytes mismatch", mismatchError.diagnostic.detail)
        val overlapOnly = reject(ValidationPhase.CONFLICTS, DiagnosticCode.OVERLAP_CONFLICT, "a.so") {
            PatchTransaction.plan(
                mapOf("a.so" to elf),
                listOf(ElfPatchJob("a.so", overlapping)),
                budget,
                host,
            )
        }
        assertEquals("overlapping ELF writes", overlapOnly.diagnostic.detail)

        val validElf = PatchTransaction.plan(
            mapOf("a.so" to elf),
            listOf(ElfPatchJob("a.so", sites)),
            budget,
            host,
        )
        assertArrayEquals(ElfPatcher.patch(elf, sites, "a.so"), validElf.bytes("a.so"))

        val badElf = reject(ValidationPhase.STRUCTURAL_DECODING, DiagnosticCode.INVALID_ARTIFACT, "bad.so") {
            PatchTransaction.plan(
                mapOf("bad.so" to ByteArray(3)),
                listOf(ElfPatchJob("bad.so", emptyList())),
                budget,
                host,
            )
        }
        assertEquals("STRUCTURAL_DECODING/INVALID_ARTIFACT node=bad.so invalid ELF header", badElf.message)
        assertNull(badElf.cause)
    }

    @Test
    fun `mutating inputs or returned bytes after plan does not alter staged artifacts`() {
        val fixture = buildDex("12000f00", returnType = "Z")
        val inputBytes = fixture.bytes.copyOf()
        val inputs = mutableMapOf("classes.dex" to inputBytes)
        val expectedInputDigest = sha256(inputBytes)
        val expectedOutput = expectedDexPatch(inputBytes, fixture.insnsOffset, parseHex("1210"))
        val expectedOutputDigest = sha256(expectedOutput)

        val stage = PatchTransaction.plan(
            inputs,
            listOf(DexPatchJob("classes.dex", listOf(pinned))),
            budget,
            host,
        )
        inputBytes.fill(0)
        inputs.clear()
        val returned = stage.bytes("classes.dex")!!
        returned.fill(0)
        val artifact = stage.artifact("classes.dex")!!
        assertEquals(expectedInputDigest, artifact.inputDigestSha256)
        assertEquals(expectedOutputDigest, artifact.outputDigestSha256)
        assertArrayEquals(expectedOutput, artifact.bytes())
        assertArrayEquals(expectedOutput, stage.bytes("classes.dex"))
    }

    @Test
    fun `atomic publication scope requires every host capability`() {
        val inputs = mapOf("native.so" to elfFixture())
        val jobs = listOf(ElfPatchJob("native.so", emptyList()))
        assertEquals(GuaranteeScope.HOST_ATOMIC_PUBLICATION, PatchTransaction.plan(inputs, jobs, budget, host).guarantee)
        for (limited in listOf(
            host.copy(exclusiveSnapshot = false), host.copy(privateStaging = false),
            host.copy(noImplicitRepackaging = false), host.copy(validatesStagedOutputs = false),
            host.copy(singlePublication = false), host.copy(rollback = false),
        )) {
            assertEquals(GuaranteeScope.IN_MEMORY_MATERIALIZATION,
                PatchTransaction.plan(inputs, jobs, budget, limited).guarantee)
        }
    }

    @Test
    fun `workspace plan rejects native portable work with trust required and still runs pinned jobs`() {
        val fixture = nativeElfFixture(NativeElfAbi.X86_64)
        val nativeJob = ElfPatchJob("native.so", listOf(fixture.symbolSite()))
        val inputs = mapOf("native.so" to fixture.bytes)
        for (workspace in listOf(inputs, emptyMap())) {
            val error = reject(ValidationPhase.TRUST, DiagnosticCode.TRUST_REQUIRED) {
                PatchTransaction.plan(workspace, listOf(nativeJob), budget, host)
            }
            assertEquals("TRUST/TRUST_REQUIRED verified snapshot required", error.message)
        }
        reject(ValidationPhase.ADMISSION, DiagnosticCode.ADMISSION_EXCEEDED) {
            PatchTransaction.plan(inputs, listOf(nativeJob), AdmissionBudget(0, 0, 0), host)
        }

        val pinnedJob = ElfPatchJob("native.so", listOf(fixture.pinnedSite()))
        val pinned = PatchTransaction.plan(inputs, listOf(pinnedJob), budget, host)
        assertArrayEquals(
            ElfPatcher.patch(fixture.bytes, listOf(fixture.pinnedSite()), "native.so"),
            pinned.bytes("native.so"),
        )
    }

    @Test
    fun `workspace snapshot freezes flexible elf site lists before trust classification`() {
        val fixture = nativeElfFixture(NativeElfAbi.X86_64)
        val pinnedSite = fixture.pinnedSite()
        val symbolSite = fixture.symbolSite()
        var reads = 0
        val changingSites = object : AbstractList<ElfSite>() {
            override val size: Int get() = 1
            override fun get(index: Int): ElfSite = if (reads++ == 0) pinnedSite else symbolSite
        }
        val job = ElfPatchJob("native.so", changingSites)
        val staged = PatchTransaction.plan(
            mapOf("native.so" to fixture.bytes), listOf(job), budget, host,
        )
        assertArrayEquals(
            ElfPatcher.patch(fixture.bytes, listOf(pinnedSite), "native.so"),
            staged.bytes("native.so"),
        )
    }

    @Test
    fun `selected workflow plans native-only portable spec through elf symbol sites`() {
        val fixture = nativeElfFixture(NativeElfAbi.AARCH64)
        val site = fixture.symbolSite(id = "arm64-y-cs")
        val nativeSpec = LocatorSpecV2(
            schemaVersion = 2,
            packageName = "com.skhy.store",
            signerPolicyId = "store-stock",
            mode = SpecMode.PORTABLE,
            knownVersions = setOf("1.26.0"),
            dex = emptyList(),
            native = listOf(
                NativeSpecEntry(
                    "lib/arm64-v8a/libdemo.so",
                    listOf(
                        NativePortableSiteSpec(
                            site.id, site.symbol, site.originalHex, site.replacementHex, site.form,
                        ),
                    ),
                ),
            ),
        )
        val registry = SpecRegistry(listOf(
            SpecRegistration(
                "store-native", nativeSpec.packageName, nativeSpec.signerPolicyId, nativeSpec.mode,
                nativeSpec.knownVersions, nativeSpec,
            ),
        ))
        val storeSigner = "cd".repeat(32)
        val entries = mapOf("lib/arm64-v8a/libdemo.so" to fixture.bytes)
        val verified = FakeHostVerifiedApk(
            SignerEvidence(
                "com.skhy.store", "1.26.0", "12600", "b".repeat(64),
                mapOf("V2" to setOf(storeSigner)), hostVerified = true,
            ),
            entries = entries,
        )
        val source = SignerTrust.authorize(verified, SignerPolicy("store-stock", "com.skhy.store", setOf(storeSigner)))
        val size = fixture.bytes.size.toLong()
        val exact = AdmissionBudget(size, size * 5, size)
        val staged = PatchTransaction.planSelected(source, registry, budget = exact, host = host)

        assertEquals(setOf("lib/arm64-v8a/libdemo.so"), staged.entries)
        assertEquals(listOf("lib/arm64-v8a/libdemo.so" to size), verified.reads)
        val expected = ElfPatcher.plan(fixture.bytes, listOf(site), "lib/arm64-v8a/libdemo.so").materialize()
        assertArrayEquals(expected, staged.bytes("lib/arm64-v8a/libdemo.so"))
        assertArrayEquals(
            parseHex("c0035fd6"),
            staged.bytes("lib/arm64-v8a/libdemo.so")!!.copyOfRange(fixture.functionOffset, fixture.functionOffset + 4),
        )
    }

    @Test
    fun `selected workflow combines portable dex and native symbol jobs from one v2 spec`() {
        val dexFixture = buildDex("12000f00", returnType = "Z")
        val nativeFixture = nativeElfFixture(NativeElfAbi.X86_64)
        val site = nativeFixture.symbolSite(id = "x86_64-y-cs")
        val spec = LocatorSpecV2(
            schemaVersion = 2,
            packageName = "com.skhy.store",
            signerPolicyId = "store-stock",
            mode = SpecMode.PORTABLE,
            knownVersions = setOf("1.26.0"),
            dex = listOf(DexSpecEntry("classes.dex", listOf(portable.copy(id = "dex-portable")))),
            native = listOf(
                NativeSpecEntry(
                    "lib/x86_64/libsecurity-checker-lib.so",
                    listOf(
                        NativePortableSiteSpec(
                            site.id, site.symbol, site.originalHex, site.replacementHex, site.form,
                        ),
                    ),
                ),
            ),
        )
        val registry = SpecRegistry(listOf(
            SpecRegistration("store-mixed", spec.packageName, spec.signerPolicyId, spec.mode, spec.knownVersions, spec),
        ))
        val storeSigner = "ef".repeat(32)
        val entries = mapOf(
            "classes.dex" to dexFixture.bytes,
            "lib/x86_64/libsecurity-checker-lib.so" to nativeFixture.bytes,
        )
        val verified = FakeHostVerifiedApk(
            SignerEvidence(
                "com.skhy.store", "1.26.0", null, "c".repeat(64),
                mapOf("V3" to setOf(storeSigner)), hostVerified = true,
            ),
            entries = entries,
        )
        val source = SignerTrust.authorize(verified, SignerPolicy("store-stock", "com.skhy.store", setOf(storeSigner)))
        val staged = PatchTransaction.planSelected(source, registry, budget = budget, host = host)

        assertEquals(setOf("classes.dex", "lib/x86_64/libsecurity-checker-lib.so"), staged.entries)
        assertArrayEquals(
            DexPatcher.patch(dexFixture.bytes, listOf(portable.copy(id = "dex-portable"))),
            staged.bytes("classes.dex"),
        )
        assertArrayEquals(
            ElfPatcher.plan(nativeFixture.bytes, listOf(site), "lib/x86_64/libsecurity-checker-lib.so").materialize(),
            staged.bytes("lib/x86_64/libsecurity-checker-lib.so"),
        )
    }

    private fun reject(
        phase: ValidationPhase,
        code: DiagnosticCode,
        node: String? = null,
        plan: () -> StagedPatch,
    ): PatchDiagnosticException {
        val error = assertThrows(PatchDiagnosticException::class.java) { plan() }
        assertEquals(phase, error.diagnostic.phase)
        assertEquals(code, error.diagnostic.code)
        assertEquals(node, error.diagnostic.node)
        return error
    }

    private fun expectedDexPatch(input: ByteArray, offset: Int, replacement: ByteArray): ByteArray {
        val expected = input.copyOf()
        replacement.copyInto(expected, offset)
        val signature = MessageDigest.getInstance("SHA-1").digest(expected.copyOfRange(32, expected.size))
        signature.copyInto(expected, 12)
        val checksum = Adler32().apply { update(expected, 12, expected.size - 12) }.value
        writeU32(expected, 8, checksum)
        return expected
    }

    private fun littleEndianHex(value: Int, byteCount: Int): String {
        val digits = "0123456789abcdef"
        val result = StringBuilder(byteCount * 2)
        for (index in 0 until byteCount) {
            val byte = (value ushr (index * 8)) and 0xff
            result.append(digits[byte ushr 4])
            result.append(digits[byte and 0x0f])
        }
        return result.toString()
    }

    private fun sha256(bytes: ByteArray): String = HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes))

    // ELF32 header, one null section, four payload bytes and an unoccupied four-byte tail.
    private fun elfFixture(): ByteArray = ByteBuffer.allocate(100).order(ByteOrder.LITTLE_ENDIAN).apply {
        put(byteArrayOf(0x7f, 0x45, 0x4c, 0x46, 1, 1, 1))
        putInt(32, 52)
        putShort(40, 52)
        putShort(46, 40)
        putShort(48, 1)
        put(92, 1)
        put(93, 2)
    }.array()
}
