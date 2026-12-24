package dev.rea.morphe.patches.common

import org.junit.jupiter.api.Assertions.assertArrayEquals
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

internal class PortableDexPatchTest {
    @Test
    fun `four-bit boolean rebases to the end of shifted methods`() {
        for (prefix in listOf("", "000029000200", "1400341278566f0000000000780000000000")) {
            val fixture = buildDex(prefix + "12010f01", registersSize = 2, returnType = "Z")
            assertPatch(fixture, literal("Z"), prefix.length / 2, "1211")
        }
    }

    @Test
    fun `sixteen-bit integer preserves its encoding and register`() {
        val fixture = buildDex("0000131207000f12", registersSize = 19, returnType = "I")
        val site = ReturnLiteralSite("literal", 7, -3, ConstEncoding.SIXTEEN_BIT)
        assertPatch(fixture, portable("I", site), 2, "1312fdff")
    }

    @Test
    fun `string forms keep their original width and select the lowest matching pool index`() {
        val strings = listOf("apple", "zebra", "zebra")
        // Pool order is L, Ljava/lang/String;, Lx/A;, apple, m, zebra, zebra.
        val short = buildDex("1a0203001102", 3, strings, STRING)
        assertPatch(short, stringTarget(), 0, "1a020500")
        val jumbo = buildDex("00001b02030000001102", 3, strings, STRING)
        assertPatch(jumbo, stringTarget(encoding = ConstEncoding.JUMBO), 2, "1b0205000000")
    }

    @Test
    fun `unsupported literal return descriptors reject otherwise matching templates`() {
        for (type in listOf("V", "J", STRING)) {
            val fixture = buildDex("12010f01", 2, returnType = type)
            reject(fixture, literal(type), DiagnosticCode.TEMPLATE_MISMATCH)
        }
    }

    @Test
    fun `literal register mismatch rejects otherwise matching templates`() {
        val fixture = buildDex("12000f01", 2, returnType = "Z")
        reject(fixture, literal("Z"), DiagnosticCode.TEMPLATE_MISMATCH)
    }

    @Test
    fun `literal values must fit both the encoding and descriptor and match the original`() {
        val fixture = buildDex("12010f01", 2, returnType = "Z")
        reject(fixture, literal("Z", replacement = 2), DiagnosticCode.TEMPLATE_MISMATCH)
        reject(fixture, literal("Z", original = 1), DiagnosticCode.TEMPLATE_MISMATCH)
        val integer = buildDex("12010f01", 2, returnType = "I")
        reject(integer, literal("I", replacement = 8), DiagnosticCode.TEMPLATE_MISMATCH)
        reject(fixture, portable("Z", ReturnLiteralSite("literal", 0, 1, ConstEncoding.SHORT)),
            DiagnosticCode.UNSUPPORTED_FORM)
    }

    @Test
    fun `the literal template needs a terminal value return`() {
        reject(buildDex("12011101", 2, returnType = "Z"), literal("Z"), DiagnosticCode.TEMPLATE_NOT_FOUND)
    }

    @Test
    fun `unreachable executable tail is not padding`() {
        reject(buildDex("12010f011200", 2, returnType = "Z"), literal("Z"), DiagnosticCode.TEMPLATE_NOT_FOUND)
    }

    @Test
    fun `trailing nop needs to immediately align a payload`() {
        reject(buildDex("12010f010000", 2, returnType = "Z"), literal("Z"), DiagnosticCode.TEMPLATE_NOT_FOUND)
        reject(buildDex("000012010f010000", 2, returnType = "Z"), literal("Z"), DiagnosticCode.TEMPLATE_NOT_FOUND)
        // The nop at cu 2 is extra; only the nop at cu 3 aligns the payload.
        reject(buildDex("12010f01000000000003010000000000", 2, returnType = "Z"),
            literal("Z"), DiagnosticCode.TEMPLATE_NOT_FOUND)
        // A single nop at even cu 2 leaves the payload misaligned, so decoding fails first.
        reject(buildDex("12010f0100000003010000000000", 2, returnType = "Z"),
            literal("Z"), DiagnosticCode.INVALID_ARTIFACT, ValidationPhase.STRUCTURAL_DECODING)
    }

    @Test
    fun `validated trailing array payloads preserve the terminal pair and payload bytes`() {
        for ((body, offset) in listOf(
            "12010f010003010000000000" to 0, // payload at cu 2
            "000012010f0100000003010000000000" to 2, // alignment nop at cu 3
            "26000600000012010f0100000003010000000000" to 6, // fill-array-data targets payload at cu 6
        )) {
            assertPatch(buildDex(body, 2, returnType = "Z"), literal("Z"), offset, "1211")
        }
    }

    @Test
    fun `portable resolution requires exact method identity headers and no try items`() {
        val fixture = buildDex("12010f01", 2, returnType = "Z")
        val target = literal("Z")
        reject(fixture, target.copy(key = target.key.copy(method = DexMethodKey("Lx/A;", "other"))),
            DiagnosticCode.METHOD_NOT_FOUND)
        reject(fixture, target.copy(key = target.key.copy(prototype = "()I")), DiagnosticCode.METHOD_NOT_FOUND)
        reject(buildDex("12010f01", 2, returnType = "Z", duplicateMethod = true), target,
            DiagnosticCode.METHOD_AMBIGUOUS)
        reject(fixture, target.copy(codeUnits = 3L..4L), DiagnosticCode.TEMPLATE_MISMATCH)
        reject(fixture, target.copy(registers = 3..4), DiagnosticCode.TEMPLATE_MISMATCH)
        reject(buildDex("12010f01", 2, returnType = "Z", triesSize = 1), target, DiagnosticCode.TEMPLATE_MISMATCH)
    }

    @Test
    fun `string resolution requires exact content an eligible replacement and a string result`() {
        val fixture = buildDex("1a0203001102", 3, listOf("apple"), STRING)
        reject(fixture, stringTarget(), DiagnosticCode.TEMPLATE_MISMATCH)
        val withReplacement = buildDex("1a0203001102", 3, listOf("apple", "zebra"), STRING)
        reject(withReplacement, stringTarget(original = "Apple"), DiagnosticCode.TEMPLATE_MISMATCH)
        reject(buildDex("1a0203001102", 3, listOf("apple", "zebra"), "I"),
            stringTarget("I"), DiagnosticCode.TEMPLATE_MISMATCH)
        val invalidIndex = buildDex("1b02ffffffff1102", 3, listOf("apple"), STRING)
        reject(invalidIndex, stringTarget(encoding = ConstEncoding.JUMBO), DiagnosticCode.INVALID_ARTIFACT,
            ValidationPhase.STRUCTURAL_DECODING)
    }

    @Test
    fun `duplicate method claims fail even with disjoint spans or different target modes`() {
        val fixture = buildDex("000012010f01", 2, returnType = "Z")
        val portable = literal("Z")
        val pinned = PinnedDexTarget("pinned", portable.key, 3, 2, listOf(PinnedDexSite(0, "0000", "0000")))
        for (targets in listOf(listOf(portable, portable.copy(id = "other")), listOf(pinned, portable),
            listOf(portable, pinned))) {
            val original = fixture.bytes.copyOf()
            val error = assertThrows(PatchDiagnosticException::class.java) {
                DexPatcher.patch(fixture.bytes, targets)
            }
            assertEquals(ValidationPhase.CONFLICTS, error.diagnostic.phase)
            assertEquals(DiagnosticCode.OVERLAP_CONFLICT, error.diagnostic.code)
            assertArrayEquals(original, fixture.bytes)
        }
    }

    @Test
    fun `valid switch and array payloads preserve the trailing executable template`() {
        for ((prefix, offset) in listOf(
            "2b0004000000280700010100000000000a000000" to 20,
            "2c0004000000280700020100000000000a000000" to 20,
            "260004000000280600030100010000007f00" to 18,
        )) {
            val fixture = buildDex(prefix + "12010f01", 2, returnType = "Z")
            assertPatch(fixture, literal("Z"), offset, "1211")
        }
    }

    @Test
    fun `zero count array payload accepts arbitrary element width alongside another pinned write`() {
        val fixture = buildDex("0e0000000003b60000000000", secondMethod = true)
        val first = PinnedDexTarget("a", DexKey(DexMethodKey("Lx/A;", "m"), "()V"), 6, 1,
            listOf(PinnedDexSite(0, "0e00", "0e00")))
        val second = first.copy(id = "b", key = first.key.copy(method = first.key.method.copy(name = "n")),
            sites = listOf(PinnedDexSite(2, "0000", "0100")))
        val secondStart = fixture.secondInsnsOffset!!
        fixture.bytes.fill(0, secondStart + 4, secondStart + 12)
        val output = DexPatcher.patch(fixture.bytes, listOf(second, first))
        assertArrayEquals(parseHex("0e0000000003b60000000000"),
            output.copyOfRange(fixture.insnsOffset, fixture.insnsOffset + 12))
        assertArrayEquals(parseHex("0e000100"), output.copyOfRange(secondStart, secondStart + 4))
        assertTrue(DexPatcher.isValid(output))
    }

    @Test
    fun `invalid opcodes offsets and payloads reject even with an intact terminal template`() {
        for (prefix in listOf(
            "7300", // unused opcode
            "0004", // invalid nop high byte
            "29000100", // branch into its own operand
            "28ff", // negative branch target
            "2a00ffffff7f", // out-of-range 32-bit target
            "0000000101000000000000000000", // packed payload at an odd unit
            "0001000000000000", // empty packed payload
            "2b00040000002807000101000000000004000000", // case points to a payload
            "2b0004000000280700020100000000000a000000", // wrong payload type
            "2808000000030300010000007f000000", // nonempty array with invalid element width
            "2802000000030100ffffffff", // branch into a payload, whose declared size also overruns
            "2802000000030100010000007f00", // branch into an otherwise bounded payload
            "1800", // truncated five-unit opcode, even after appending the pair
        )) {
            val fixture = buildDex(prefix + "12010f01", 2, returnType = "Z")
            reject(fixture, literal("Z"), DiagnosticCode.INVALID_ARTIFACT, ValidationPhase.STRUCTURAL_DECODING)
        }
    }

    @Test
    fun `portable patch rejects a code item shared with an untargeted method`() {
        val fixture = buildDex("12010f01", 2, returnType = "Z", secondMethod = true, sharedCode = true)
        assertEquals(PatchDiagnostic(ValidationPhase.CONFLICTS, DiagnosticCode.SHARED_CODE_ITEM,
            "classes.dex", "portable", "literal", "code item has multiple method owners"),
            failure(fixture, listOf(literal("Z"))))
    }

    @Test
    fun `portable patches can modify two separate code items`() {
        val fixture = buildDex("12010f01", 2, returnType = "Z", secondMethod = true)
        val first = literal("Z")
        val second = first.copy(id = "other", key = first.key.copy(method = first.key.method.copy(name = "n")))
        val output = DexPatcher.patch(fixture.bytes, listOf(second, first))
        for (offset in listOf(fixture.insnsOffset, fixture.secondInsnsOffset!!)) {
            assertArrayEquals(parseHex("12110f01"), output.copyOfRange(offset, offset + 4))
        }
        assertTrue(DexPatcher.isValid(output))
    }

    @Test
    fun `declaration order does not change structural resolution or conflict diagnostics`() {
        val clean = buildDex("12010f01", 2, returnType = "Z")
        val valid = literal("Z").copy(id = "a")
        val duplicate = valid.copy(id = "b")
        val mismatch = literal("Z", original = 1).copy(id = "b")
        val badHeader = valid.copy(codeUnits = 10L..20L)
        val brokenSecond = valid.copy(id = "b", key = valid.key.copy(method = valid.key.method.copy(name = "n")))
        val malformed = buildDex("000012010f01", 2, returnType = "Z", secondMethod = true)
        malformed.bytes[malformed.secondInsnsOffset!!] = 0x73
        for ((fixture, targets, expected) in listOf(
            Triple(malformed, listOf(badHeader, brokenSecond), PatchDiagnostic(ValidationPhase.STRUCTURAL_DECODING,
                DiagnosticCode.INVALID_ARTIFACT, "classes.dex", "b", "literal", "instructions")),
            Triple(clean, listOf(valid, mismatch), PatchDiagnostic(ValidationPhase.RESOLUTION,
                DiagnosticCode.TEMPLATE_MISMATCH, "classes.dex", "b", "literal")),
            Triple(clean, listOf(duplicate, valid), PatchDiagnostic(ValidationPhase.CONFLICTS,
                DiagnosticCode.OVERLAP_CONFLICT, "classes.dex", "a", "literal")),
        )) {
            assertEquals(expected, failure(fixture, targets))
            assertEquals(expected, failure(fixture, targets.reversed()))
        }
    }

    @Test
    fun `every instruction operand must reference an existing pool item`() {
        for ((prefix, version) in listOf(
            "1a00ffff" to "035", "1b0000000100" to "035", "1c000200" to "035", "52000000" to "035",
            "6e0001000000" to "035", "fa00000000000100" to "038", "fb00010000000000" to "038",
            "ff000100" to "039",
        )) {
            reject(buildDex(prefix + "12010f01", 2, returnType = "Z", version = version), literal("Z"),
                DiagnosticCode.INVALID_ARTIFACT, ValidationPhase.STRUCTURAL_DECODING)
        }
    }

    @Test
    fun `custom invokes and method handles require an index within the mapped pool`() {
        for ((opcode, version, trailingOperand) in listOf(
            Triple("fc00", "038", "0000"), Triple("fd00", "038", "0000"), Triple("fe00", "039", ""),
        )) {
            val zero = opcode + "0000" + trailingOperand
            val one = opcode + "0100" + trailingOperand
            for (prefix in listOf(zero, one)) {
                reject(buildDex(prefix + "12010f01", 2, returnType = "Z", version = version), literal("Z"),
                    DiagnosticCode.INVALID_ARTIFACT, ValidationPhase.STRUCTURAL_DECODING)
            }
            val customInvoke = version == "038"
            assertPatch(buildDex(zero + "12010f01", 2, returnType = "Z", version = version,
                callSite = customInvoke, methodHandle = !customInvoke), literal("Z"), zero.length / 2, "1211")
            reject(buildDex(one + "12010f01", 2, returnType = "Z", version = version,
                callSite = customInvoke, methodHandle = !customInvoke), literal("Z"),
                DiagnosticCode.INVALID_ARTIFACT, ValidationPhase.STRUCTURAL_DECODING)
        }
    }

    @Test
    fun `version gates polymorphic invokes at 038 and method types at 039`() {
        val invoke = "fa00000000000000"
        val methodType = "ff000000"
        for ((prefix, version) in listOf(invoke to "037", methodType to "035", methodType to "038")) {
            reject(buildDex(prefix + "12010f01", 2, returnType = "Z", version = version), literal("Z"),
                DiagnosticCode.INVALID_ARTIFACT, ValidationPhase.STRUCTURAL_DECODING)
        }
        for ((prefix, version) in listOf(invoke to "038", methodType to "039")) {
            assertPatch(buildDex(prefix + "12010f01", 2, returnType = "Z", version = version), literal("Z"),
                prefix.length / 2, "1211")
        }
    }

    @Test
    fun `invalid zero offsets switch keys and reachable payloads reject structurally`() {
        for (prefix in listOf(
            "38000000", // if-eqz zero
            "2800", // goto zero
            "29000000", // goto/16 zero
            "2c0004000000280b0002020002000000010000000e0000000e000000", // sparse keys 2, 1
            "2b0004000000280900010200ffffff7f0c0000000c000000", // packed key overflow
            "00030100010000007f00", // array payload at entry
            "120100000003010000000000", // reachable fallthrough into an aligned array payload
            "2b0004000000000000010100000000000a000000", // switch fallthrough via nop into payload
            "28010a00", // branch to move-result
            "00000d00", // fallthrough to move-exception
        )) {
            reject(buildDex(prefix + "12010f01", 2, returnType = "Z"), literal("Z"),
                DiagnosticCode.INVALID_ARTIFACT, ValidationPhase.STRUCTURAL_DECODING)
        }
        reject(buildDex("0000", 2, returnType = "Z"), literal("Z"),
            DiagnosticCode.INVALID_ARTIFACT, ValidationPhase.STRUCTURAL_DECODING)
    }

    @Test
    fun `only reachable terminal pairs match and unreachable alignment padding is allowed`() {
        reject(buildDex("280212010f01", 2, returnType = "Z"), literal("Z"), DiagnosticCode.TEMPLATE_NOT_FOUND)
        assertPatch(buildDex("280112010f01", 2, returnType = "Z"), literal("Z"), 2, "1211")
        assertPatch(buildDex("2807000000030100010000007f0012010f01", 2, returnType = "Z"),
            literal("Z"), 14, "1211")
        // The if edge reaches the pair; its fallthrough reaches a legal goto/32 self-loop.
        assertPatch(buildDex("380005002a000000000012010f01", 2, returnType = "Z"), literal("Z"), 10, "1211")
        assertPatch(buildDex("6e00000000000a0012010f01", 2, returnType = "Z"), literal("Z"), 8, "1211")
    }

    @Test
    fun `code item is absolutely aligned even when its payload is relatively aligned`() {
        val fixture = buildDex("260004000000280600030100010000007f0012010f01", 2,
            returnType = "Z", codeMisalignment = 2)
        reject(fixture, literal("Z"), DiagnosticCode.INVALID_ARTIFACT, ValidationPhase.STRUCTURAL_DECODING)
    }

    private fun assertPatch(fixture: DexFixture, target: PortableDexTarget, offset: Int, hex: String) {
        val input = fixture.bytes.copyOf()
        assertTrue(DexPatcher.isValid(input))
        val output = DexPatcher.patch(fixture.bytes, listOf(target))
        assertTrue(DexPatcher.isValid(output))
        assertArrayEquals(input, fixture.bytes)
        val expected = input.copyOf()
        parseHex(hex).copyInto(expected, fixture.insnsOffset + offset)
        output.copyInto(expected, 8, 8, 32)
        assertArrayEquals(expected, output)
    }

    private fun reject(
        fixture: DexFixture,
        target: PortableDexTarget,
        code: DiagnosticCode,
        phase: ValidationPhase = ValidationPhase.RESOLUTION,
    ) {
        val original = fixture.bytes.copyOf()
        val error = assertThrows(PatchDiagnosticException::class.java) {
            DexPatcher.patch(fixture.bytes, listOf(target))
        }
        assertEquals(phase, error.diagnostic.phase)
        assertEquals(code, error.diagnostic.code)
        assertArrayEquals(original, fixture.bytes)
    }

    private fun literal(type: String, original: Int = 0, replacement: Int = 1) =
        portable(type, ReturnLiteralSite("literal", original, replacement, ConstEncoding.FOUR_BIT))

    private fun stringTarget(type: String = STRING, original: String = "apple", encoding: ConstEncoding = ConstEncoding.SHORT) =
        portable(type, ReturnStringSite("string", original, "zebra", encoding))

    private fun portable(type: String, site: DexSiteSpec) =
        PortableDexTarget("portable", DexKey(DexMethodKey("Lx/A;", "m"), "()$type"), 1L..100L, 1..32, site)

    private fun failure(fixture: DexFixture, targets: List<DexTargetSpec>): PatchDiagnostic =
        assertThrows(PatchDiagnosticException::class.java) { DexPatcher.patch(fixture.bytes, targets) }.diagnostic

    private companion object {
        const val STRING = "Ljava/lang/String;"
    }
}
