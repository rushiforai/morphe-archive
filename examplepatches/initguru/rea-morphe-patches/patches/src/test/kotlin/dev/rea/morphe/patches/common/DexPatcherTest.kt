package dev.rea.morphe.patches.common

import java.io.ByteArrayOutputStream
import java.security.MessageDigest
import java.util.zip.Adler32
import org.junit.jupiter.api.Assertions.assertArrayEquals
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

internal class DexPatcherTest {
    @Test
    fun `isValid accepts fixture and rejects corrupted magic signature and checksum`() {
        val fixture = buildDex()
        assertTrue(DexPatcher.isValid(fixture.bytes))

        val badMagic = fixture.bytes.copyOf()
        badMagic[0] = 'X'.code.toByte()
        assertFalse(DexPatcher.isValid(badMagic))

        val badSignature = fixture.bytes.copyOf()
        badSignature[12] = (badSignature[12].toInt() xor 0x01).toByte()
        assertFalse(DexPatcher.isValid(badSignature))

        val badChecksum = fixture.bytes.copyOf()
        badChecksum[8] = (badChecksum[8].toInt() xor 0x01).toByte()
        assertFalse(DexPatcher.isValid(badChecksum))
    }

    @Test
    fun `patch replaces site and recomputes sha1 signature and adler32 checksum`() {
        val fixture = buildDex()
        val target = target(
            sites = listOf(PinnedDexSite(relativeOffset = 2, originalHex = "0100", replacementHex = "aabb")),
        )

        val output = DexPatcher.patch(fixture.bytes, listOf(target))

        val siteOffset = fixture.insnsOffset + 2
        assertEquals(0xaa.toByte(), output[siteOffset])
        assertEquals(0xbb.toByte(), output[siteOffset + 1])

        val allowed = setOf(siteOffset, siteOffset + 1) + (8 until 32).toSet()
        val changed = fixture.bytes.indices.filter { fixture.bytes[it] != output[it] }
        assertTrue(changed.isNotEmpty(), "patch must change site bytes")
        assertTrue(
            changed.all { it in allowed },
            "unexpected modified offsets: ${changed.filter { it !in allowed }}",
        )

        assertTrue(DexPatcher.isValid(output))
        val expectedSignature = MessageDigest.getInstance("SHA-1")
            .digest(output.copyOfRange(32, output.size))
        assertArrayEquals(expectedSignature, output.copyOfRange(12, 32))
        val expectedChecksum = Adler32()
            .apply { update(output, 12, output.size - 12) }
            .value
        assertEquals(expectedChecksum, readU32(output, 8))
    }

    @Test
    fun `patch rejects original bytes mismatch`() {
        val fixture = buildDex()
        val target = target(
            sites = listOf(PinnedDexSite(relativeOffset = 2, originalHex = "ffff", replacementHex = "aabb")),
        )
        assertThrows(IllegalArgumentException::class.java) {
            DexPatcher.patch(fixture.bytes, listOf(target))
        }
    }

    @Test
    fun `patch rejects wrong instructionsSize and registersSize`() {
        val fixture = buildDex()
        val validSite = PinnedDexSite(relativeOffset = 2, originalHex = "0100", replacementHex = "aabb")

        assertThrows(IllegalArgumentException::class.java) {
            DexPatcher.patch(
                fixture.bytes,
                listOf(target(instructionsSize = 5, sites = listOf(validSite))),
            )
        }
    }

    @Test
    fun `patch rejects wrong registersSize`() {
        val fixture = buildDex()
        val validSite = PinnedDexSite(relativeOffset = 2, originalHex = "0100", replacementHex = "aabb")
        assertThrows(IllegalArgumentException::class.java) {
            DexPatcher.patch(
                fixture.bytes,
                listOf(target(registersSize = 2, sites = listOf(validSite))),
            )
        }
    }

    @Test
    fun `patch rejects overlapping sites`() {
        val fixture = buildDex()
        val target = target(
            sites = listOf(
                PinnedDexSite(relativeOffset = 2, originalHex = "01000200", replacementHex = "11121314"),
                PinnedDexSite(relativeOffset = 4, originalHex = "0200", replacementHex = "2122"),
            ),
        )
        assertThrows(IllegalArgumentException::class.java) {
            DexPatcher.patch(fixture.bytes, listOf(target))
        }
    }

    @Test
    fun `patch accepts adjacent sites without changing the input`() {
        val fixture = buildDex()
        val original = fixture.bytes.copyOf()
        val target = target(
            sites = listOf(
                PinnedDexSite(relativeOffset = 4, originalHex = "0200", replacementHex = "ccdd"),
                PinnedDexSite(relativeOffset = 2, originalHex = "0100", replacementHex = "aabb"),
            ),
        )

        val output = DexPatcher.patch(fixture.bytes, listOf(target))

        assertArrayEquals(
            byteArrayOf(0xaa.toByte(), 0xbb.toByte(), 0xcc.toByte(), 0xdd.toByte()),
            output.copyOfRange(fixture.insnsOffset + 2, fixture.insnsOffset + 6),
        )
        assertArrayEquals(original, fixture.bytes)
    }

    @Test
    fun `patch rejects duplicate target id`() {
        val fixture = buildDex()
        val site = PinnedDexSite(relativeOffset = 2, originalHex = "0100", replacementHex = "aabb")
        val first = target(id = "dup", sites = listOf(site))
        val second = target(id = "dup", sites = listOf(site))
        assertThrows(IllegalArgumentException::class.java) {
            DexPatcher.patch(fixture.bytes, listOf(first, second))
        }
    }

    @Test
    fun `disjoint pinned targets on the same method preserve both writes`() {
        val fixture = buildDex()
        val first = target("first", sites = listOf(PinnedDexSite(0, "0e00", "1100")))
        val second = target("second", sites = listOf(PinnedDexSite(2, "0100", "aabb")))
        val output = DexPatcher.patch(fixture.bytes, listOf(second, first))
        assertArrayEquals(parseHex("1100aabb"), output.copyOfRange(fixture.insnsOffset, fixture.insnsOffset + 4))
        assertTrue(DexPatcher.isValid(output))
    }

    @Test
    fun `pinned diagnostics identify the site without exposing ids or bytes`() {
        val fixture = buildDex()
        val secret = "ab".repeat(20)
        val site = PinnedDexSite(2, "0100", "aabb", id = "window")
        val header = assertThrows(PatchDiagnosticException::class.java) {
            DexPatcher.patch(fixture.bytes, listOf(target("$secret\nforged", 99, sites = listOf(site))))
        }
        assertEquals("RESOLUTION/TEMPLATE_MISMATCH node=classes.dex targetId=[redacted] siteId=window method header mismatch",
            header.message)
        assertEquals("[redacted]", header.diagnostic.targetId)
        val wrong = site.copy(originalHex = "dead")
        val original = assertThrows(PatchDiagnosticException::class.java) {
            DexPatcher.patch(fixture.bytes, listOf(target(sites = listOf(wrong))))
        }
        assertEquals("RESOLUTION/ORIGINAL_MISMATCH node=classes.dex targetId=main siteId=window", original.message)
        val redacted = assertThrows(PatchDiagnosticException::class.java) {
            DexPatcher.patch(fixture.bytes,
                listOf(target(sites = listOf(wrong.copy(id = List(20) { "ab" }.joinToString(":"))))))
        }
        assertEquals("RESOLUTION/ORIGINAL_MISMATCH node=classes.dex targetId=main siteId=[redacted]", redacted.message)
    }

    @Test
    fun `diagnostic rendering redacts digest material and control characters`() {
        val node = "classes\u0000.dex"
        val targetId = "ab".repeat(20) + "\n"
        val siteId = List(20) { "cd" }.joinToString(":")
        val diagnostic = PatchDiagnostic(ValidationPhase.RESOLUTION, DiagnosticCode.ORIGINAL_MISMATCH,
            node, targetId, siteId)
        val expected = "RESOLUTION/ORIGINAL_MISMATCH node=[redacted] targetId=[redacted] siteId=[redacted]"
        assertEquals(expected, diagnostic.render())
        val error = assertThrows(PatchDiagnosticException::class.java) {
            DexPatcher.patch(buildDex().bytes,
                listOf(target(targetId, sites = listOf(PinnedDexSite(2, "dead", "aabb", id = siteId)))),
                dexName = node)
        }
        assertEquals(expected, error.message)
    }

    @Test
    fun `defined code item cannot start inside targeted instructions`() {
        val fixture = buildDex("0e00" + "0000".repeat(11), secondMethod = true)
        val classData = readU32(fixture.bytes, readU32(fixture.bytes, 100).toInt() + 24).toInt()
        // Four counts and two method entries (index, flags, two-byte code offset).
        uleb128(fixture.insnsOffset).copyInto(fixture.bytes, classData + 10)
        writeU32(fixture.bytes, fixture.insnsOffset + 12, 1)
        val error = assertThrows(PatchDiagnosticException::class.java) {
            DexPatcher.patch(fixture.bytes, listOf(target(instructionsSize = 12,
                sites = listOf(PinnedDexSite(2, "0000", "0100")))))
        }
        assertEquals(PatchDiagnostic(ValidationPhase.STRUCTURAL_DECODING, DiagnosticCode.INVALID_ARTIFACT,
            "classes.dex", detail = "code_item"), error.diagnostic)
    }

    @Test
    fun `targeted instructions cannot contain class data`() {
        val fixture = buildDex("0e00" + "0000".repeat(11))
        val classDataField = readU32(fixture.bytes, 100).toInt() + 24
        val classData = readU32(fixture.bytes, classDataField).toInt()
        val embedded = fixture.insnsOffset + 4
        fixture.bytes.copyInto(fixture.bytes, embedded, classData, classData + 8)
        fixture.bytes[embedded + 5] = 0 // access_flags, so these bytes also decode as unreachable instructions
        writeU32(fixture.bytes, classDataField, embedded.toLong())
        val error = assertThrows(PatchDiagnosticException::class.java) {
            DexPatcher.patch(fixture.bytes, listOf(target(instructionsSize = 12,
                sites = listOf(PinnedDexSite(2, "0000", "0100")))))
        }
        assertEquals(PatchDiagnostic(ValidationPhase.STRUCTURAL_DECODING, DiagnosticCode.INVALID_ARTIFACT,
            "classes.dex", "main", "@2:2", "code_item"), error.diagnostic)
    }

    @Test
    fun `metadata cannot overlap a table or a targeted code item`() {
        val fixture = buildDex()
        val map = readU32(fixture.bytes, 52).toInt()
        val count = readU32(fixture.bytes, map).toInt()
        val classDataMap = (0 until count).map { map + 4 + it * 12 }.single {
            fixture.bytes[it] == 0.toByte() && fixture.bytes[it + 1] == 0x20.toByte()
        }
        val target = target(sites = listOf(PinnedDexSite(2, "0100", "aabb")))
        for ((detail, mutate) in listOf<Pair<String, (ByteArray) -> Unit>>(
            "link" to { writeU32(it, 44, 4); writeU32(it, 48, 112) },
            "link" to { writeU32(it, 48, map.toLong()) },
            "data" to { writeU32(it, 108, readU32(it, 100)) },
            "data" to { writeU32(it, 104, 0) },
            "map_list" to { writeU32(it, 52, (fixture.insnsOffset - 16).toLong()) },
            "map_list" to { writeU32(it, 52, 0) },
            "map_list" to { it[map + 6] = 1 },
            "code_item" to { writeU32(it, classDataMap + 8, (fixture.insnsOffset + 2).toLong()) },
        )) {
            val error = assertThrows(PatchDiagnosticException::class.java) {
                DexPatcher.patch(fixture.bytes.copyOf().also(mutate), listOf(target))
            }
            assertEquals(PatchDiagnostic(ValidationPhase.STRUCTURAL_DECODING, DiagnosticCode.INVALID_ARTIFACT,
                "classes.dex", detail = detail), error.diagnostic)
        }
    }

    @Test
    fun `one malformed type descriptor cannot supply two valid parameters`() {
        val fixture = buildDex("12010f01", 2, returnType = "Z", parameter = "II")
        val target = PortableDexTarget("portable", DexKey(DexMethodKey("Lx/A;", "m"), "(II)Z"),
            2L..2L, 2..2, ReturnLiteralSite("literal", 0, 1, ConstEncoding.FOUR_BIT))
        val error = assertThrows(PatchDiagnosticException::class.java) {
            DexPatcher.patch(fixture.bytes, listOf(target))
        }
        assertEquals(DiagnosticCode.INVALID_ARTIFACT, error.diagnostic.code)
        assertEquals("type_id", error.diagnostic.detail)
    }

    @Test
    fun `MUTF-8 decodes NUL multibyte characters and surrogate pairs from literal bytes`() {
        val literal = "\u0000\u00e9\u4e2d\ud83d\ude00"
        val target = PortableDexTarget("portable", DexKey(DexMethodKey("Lx/A;", "m"), "()Ljava/lang/String;"),
            3L..3L, 1..1, ReturnStringSite("text", literal, "z", ConstEncoding.SHORT))
        val encoded = mapOf(literal to "05c080c3a9e4b8adeda0bdedb88000")
        val pool = buildDex("1a0000001100", extraStrings = listOf("z"), returnType = "Ljava/lang/String;",
            encodedStrings = encoded)
        val input = pool.bytes.copyOf().apply {
            writeU16(this, pool.insnsOffset + 2, pool.stringIndices.getValue(literal))
        }
        val output = DexPatcher.patch(input, listOf(target))
        assertArrayEquals(parseHex("1a0005001100"), output.copyOfRange(pool.insnsOffset, pool.insnsOffset + 6))
        for ((bytes, detail) in listOf(
            "808080801000" to "uleb128 overflow",
            "05c041c3a9e4b8adeda0bdedb88000" to "MUTF-8 continuation",
        )) {
            val malformed = buildDex("1a0000001100", returnType = "Ljava/lang/String;",
                encodedStrings = mapOf(literal to bytes))
            val error = assertThrows(PatchDiagnosticException::class.java) {
                DexPatcher.patch(malformed.bytes, listOf(target))
            }
            assertEquals(ValidationPhase.STRUCTURAL_DECODING, error.diagnostic.phase)
            assertEquals(DiagnosticCode.INVALID_ARTIFACT, error.diagnostic.code)
            assertEquals(detail, error.diagnostic.detail)
        }
    }

    @Test
    fun `patch rejects malformed method indices and string encodings independently of checksums`() {
        val fixture = buildDex()
        val target = target(sites = listOf(PinnedDexSite(2, "0100", "aabb")))
        val methodIds = readU32(fixture.bytes, 92).toInt()
        val classDefs = readU32(fixture.bytes, 100).toInt()
        val classData = readU32(fixture.bytes, classDefs + 24).toInt()
        val firstString = readU32(fixture.bytes, 112).toInt()
        val badMethodIndex = fixture.bytes.copyOf().apply { this[classData + 4] = 1 }
        val badOwner = fixture.bytes.copyOf().apply { writeU16(this, methodIds, 1) }
        val badLength = fixture.bytes.copyOf().apply { this[firstString] = 4 }
        val badContinuation = fixture.bytes.copyOf().apply { this[firstString + 1] = 0xc2.toByte() }
        for (bytes in listOf(badMethodIndex, badOwner, badLength, badContinuation)) {
            val error = assertThrows(PatchDiagnosticException::class.java) {
                DexPatcher.patch(bytes, listOf(target))
            }
            assertEquals(ValidationPhase.STRUCTURAL_DECODING, error.diagnostic.phase)
            assertEquals(DiagnosticCode.INVALID_ARTIFACT, error.diagnostic.code)
        }

        val badChecksums = fixture.bytes.copyOf().apply { fill(0, 8, 32) }
        assertFalse(DexPatcher.isValid(badChecksums))
        val output = DexPatcher.patch(badChecksums, listOf(target))
        assertTrue(DexPatcher.isValid(output))
        assertArrayEquals(parseHex("aabb"), output.copyOfRange(fixture.insnsOffset + 2, fixture.insnsOffset + 4))
    }

    @Test
    fun `certificate reference encodes string index and certificateSha1 overrides default`() {
        val defaultCert = "a".repeat(40)
        val overrideCert = "b".repeat(40)
        val certificateSiteLength = 14
        val fixture = buildDex(
            instructionsHex = "00".repeat(certificateSiteLength) + "12340e00",
            extraStrings = listOf(defaultCert, overrideCert),
        )
        val certificateReference = DexCertificateReferenceSpec(
            targetId = "cert",
            relativeOffset = 0,
            originalHex = "00".repeat(certificateSiteLength),
            shortOpcodeHex = "1a01",
            longOpcodeHex = "1b01",
            defaultCertificateSha1 = defaultCert,
        )
        val target = target(
            id = "cert",
            instructionsSize = 9,
            sites = listOf(
                PinnedDexSite(relativeOffset = certificateSiteLength, originalHex = "1234", replacementHex = "5678"),
            ),
        )

        val overridden = DexPatcher.patch(
            fixture.bytes,
            listOf(target),
            certificateReference = certificateReference,
            certificateSha1 = overrideCert,
        )
        val overrideIndex = fixture.stringIndices.getValue(overrideCert)
        val expectedOverrideReplacement = "1a01" +
            littleEndianHex(overrideIndex, 2) +
            "0000".repeat(5)
        assertArrayEquals(
            parseHex(expectedOverrideReplacement),
            overridden.copyOfRange(fixture.insnsOffset, fixture.insnsOffset + certificateSiteLength),
        )
        assertTrue(DexPatcher.isValid(overridden))

        val defaulted = DexPatcher.patch(
            fixture.bytes,
            listOf(target),
            certificateReference = certificateReference,
        )
        val defaultIndex = fixture.stringIndices.getValue(defaultCert)
        val expectedDefaultReplacement = "1a01" +
            littleEndianHex(defaultIndex, 2) +
            "0000".repeat(5)
        assertArrayEquals(
            parseHex(expectedDefaultReplacement),
            defaulted.copyOfRange(fixture.insnsOffset, fixture.insnsOffset + certificateSiteLength),
        )
        assertEquals(0x56.toByte(), defaulted[fixture.insnsOffset + certificateSiteLength])
        assertEquals(0x78.toByte(), defaulted[fixture.insnsOffset + certificateSiteLength + 1])
        assertTrue(DexPatcher.isValid(defaulted))
    }

    @Test
    fun `certificateSha1ByteOffset writes raw digest bytes into the replacement`() {
        val fixture = buildDex(instructionsHex = "00".repeat(32) + "0e00")
        val certificateSha1 = "0123456789abcdef0123456789abcdef01234567"
        val site = PinnedDexSite(
            relativeOffset = 0,
            originalHex = "00".repeat(32),
            replacementHex = "aa".repeat(4) + "00".repeat(20) + "bb".repeat(8),
            certificateSha1ByteOffset = 4,
        )

        val output = DexPatcher.patch(
            fixture.bytes,
            listOf(target(instructionsSize = 17, sites = listOf(site))),
            certificateSha1 = certificateSha1.uppercase(),
        )

        assertArrayEquals(
            parseHex("aa".repeat(4) + certificateSha1 + "bb".repeat(8)),
            output.copyOfRange(fixture.insnsOffset, fixture.insnsOffset + 32),
        )
        assertTrue(DexPatcher.isValid(output))
    }

    @Test
    fun `certificateSha1ByteOffset rejects missing invalid and out-of-range certificate data`() {
        val fixture = buildDex(instructionsHex = "00".repeat(32) + "0e00")
        val site = PinnedDexSite(
            relativeOffset = 0,
            originalHex = "00".repeat(32),
            replacementHex = "00".repeat(32),
            certificateSha1ByteOffset = 4,
        )
        val target = target(instructionsSize = 17, sites = listOf(site))
        val validCert = "a".repeat(40)

        assertThrows(IllegalArgumentException::class.java) {
            DexPatcher.patch(fixture.bytes, listOf(target))
        }
        assertThrows(IllegalArgumentException::class.java) {
            DexPatcher.patch(fixture.bytes, listOf(target), certificateSha1 = "")
        }
        assertThrows(IllegalArgumentException::class.java) {
            DexPatcher.patch(fixture.bytes, listOf(target), certificateSha1 = "a".repeat(39))
        }
        assertThrows(IllegalArgumentException::class.java) {
            DexPatcher.patch(fixture.bytes, listOf(target), certificateSha1 = "g".repeat(40))
        }
        assertThrows(IllegalArgumentException::class.java) {
            DexPatcher.patch(
                fixture.bytes,
                listOf(target(instructionsSize = 17, sites = listOf(site.copy(certificateSha1ByteOffset = -1)))),
                certificateSha1 = validCert,
            )
        }
        assertThrows(IllegalArgumentException::class.java) {
            DexPatcher.patch(
                fixture.bytes,
                listOf(target(instructionsSize = 17, sites = listOf(site.copy(certificateSha1ByteOffset = 13)))),
                certificateSha1 = validCert,
            )
        }

        val boundarySite = site.copy(certificateSha1ByteOffset = 12)
        val boundary = DexPatcher.patch(
            fixture.bytes,
            listOf(target(instructionsSize = 17, sites = listOf(boundarySite))),
            certificateSha1 = "b".repeat(40),
        )
        assertArrayEquals(
            parseHex("00".repeat(12) + "b".repeat(40)),
            boundary.copyOfRange(fixture.insnsOffset, fixture.insnsOffset + 32),
        )
    }

    private fun target(
        id: String = "main",
        instructionsSize: Int = 4,
        registersSize: Int = 1,
        sites: List<PinnedDexSite>,
    ): PinnedDexTarget = PinnedDexTarget(
        id = id,
        key = DexKey(DexMethodKey("Lx/A;", "m"), "()V"),
        codeUnits = instructionsSize,
        registers = registersSize,
        sites = sites,
    )
}

internal data class DexFixture(
    val bytes: ByteArray,
    val insnsOffset: Int,
    val stringIndices: Map<String, Int>,
    val secondInsnsOffset: Int?,
)

internal fun buildDex(
    instructionsHex: String = "0e00010002000300",
    registersSize: Int = 1,
    extraStrings: List<String> = emptyList(),
    returnType: String = "V",
    triesSize: Int = 0,
    duplicateMethod: Boolean = false,
    secondMethod: Boolean = false,
    sharedCode: Boolean = false,
    codeMisalignment: Int = 0,
    parameter: String? = null,
    encodedStrings: Map<String, String> = emptyMap(),
    version: String = "035",
    callSite: Boolean = false,
    methodHandle: Boolean = false,
    owner: String = "Lx/A;",
    methodName: String = "m",
): DexFixture {
    val insnsBytes = parseHex(instructionsHex)
    require(insnsBytes.size % 2 == 0)
    val insnsUnits = insnsBytes.size / 2
    val shorty = if (returnType.startsWith('L') || returnType.startsWith('[')) "L" else returnType
    val strings = ((listOf(owner, returnType, shorty, methodName) + listOfNotNull(parameter) +
        if (secondMethod) listOf("n") else emptyList()).distinct() + extraStrings + encodedStrings.keys).sorted()
    val stringIndices = strings.indices.reversed().associateBy { strings[it] }

    val headerSize = 112
    val stringIdsOffset = headerSize
    val typeIdsOffset = stringIdsOffset + 4 * strings.size
    val typeCount = if (parameter == null) 2 else 3
    val protoIdsOffset = typeIdsOffset + 4 * typeCount
    val methodIdsOffset = protoIdsOffset + 12
    val methodCount = if (duplicateMethod || secondMethod) 2 else 1
    val classDefsOffset = methodIdsOffset + 8 * methodCount
    val callSiteOffset = classDefsOffset + 32
    val methodHandleOffset = callSiteOffset + if (callSite) 4 else 0
    val dataOffset = methodHandleOffset + if (methodHandle) 8 else 0

    var stringDataOffset = dataOffset
    val stringDataOffsets = ArrayList<Int>(strings.size)
    val stringData = ByteArrayOutputStream()
    for (value in strings) {
        stringDataOffsets += stringDataOffset
        val encoded = encodedStrings[value]?.let(::parseHex) ?: (uleb128(value.length) +
            value.toByteArray(Charsets.US_ASCII) +
            byteArrayOf(0))
        stringData.write(encoded)
        stringDataOffset += encoded.size
    }
    val stringDataBytes = stringData.toByteArray()

    fun align4(offset: Int) = (offset + 3) and -4
    val typeListOffset = align4(dataOffset + stringDataBytes.size)
    val codeItemOffset = (if (parameter == null) typeListOffset else typeListOffset + 8) + codeMisalignment
    val codeItemSize = 16 + insnsBytes.size + if (triesSize == 0) 0 else {
        (insnsUnits % 2) * 2 + 8 * triesSize + 3
    }
    val secondCodeOffset = if (secondMethod && !sharedCode) align4(codeItemOffset + codeItemSize) else codeItemOffset
    val classDataOffset = secondCodeOffset + codeItemSize
    val classDataBytes = uleb128(0) +
        uleb128(0) +
        uleb128(methodCount) +
        uleb128(0) +
        uleb128(0) +
        uleb128(1) +
        uleb128(codeItemOffset) +
        if (methodCount == 2) uleb128(1) + uleb128(1) + uleb128(secondCodeOffset) else byteArrayOf()
    val mapOffset = align4(classDataOffset + classDataBytes.size)
    val mapEntries = buildList {
        add(Triple(0x0000, 1, 0))
        add(Triple(0x0001, strings.size, stringIdsOffset))
        add(Triple(0x0002, typeCount, typeIdsOffset))
        add(Triple(0x0003, 1, protoIdsOffset))
        add(Triple(0x0005, methodCount, methodIdsOffset))
        add(Triple(0x0006, 1, classDefsOffset))
        if (callSite) add(Triple(0x0007, 1, callSiteOffset))
        if (methodHandle) add(Triple(0x0008, 1, methodHandleOffset))
        add(Triple(0x2002, strings.size, dataOffset))
        if (parameter != null) add(Triple(0x1001, 1, typeListOffset))
        add(Triple(0x2001, if (secondCodeOffset == codeItemOffset) 1 else 2, codeItemOffset))
        add(Triple(0x2000, 1, classDataOffset))
        add(Triple(0x1000, 1, mapOffset))
    }
    val fileSize = mapOffset + 4 + mapEntries.size * 12
    val bytes = ByteArray(fileSize)

    bytes[0] = 'd'.code.toByte()
    bytes[1] = 'e'.code.toByte()
    bytes[2] = 'x'.code.toByte()
    bytes[3] = '\n'.code.toByte()
    version.toByteArray(Charsets.US_ASCII).copyInto(bytes, 4)
    writeU32(bytes, 32, fileSize.toLong())
    writeU32(bytes, 36, headerSize.toLong())
    writeU32(bytes, 40, 0x12345678L)
    writeU32(bytes, 52, mapOffset.toLong())
    writeU32(bytes, 56, strings.size.toLong())
    writeU32(bytes, 60, stringIdsOffset.toLong())
    writeU32(bytes, 64, typeCount.toLong())
    writeU32(bytes, 68, typeIdsOffset.toLong())
    writeU32(bytes, 72, 1L)
    writeU32(bytes, 76, protoIdsOffset.toLong())
    writeU32(bytes, 88, methodCount.toLong())
    writeU32(bytes, 92, methodIdsOffset.toLong())
    writeU32(bytes, 96, 1L)
    writeU32(bytes, 100, classDefsOffset.toLong())
    writeU32(bytes, 104, (fileSize - dataOffset).toLong())
    writeU32(bytes, 108, dataOffset.toLong())

    for (index in strings.indices) {
        writeU32(bytes, stringIdsOffset + index * 4, stringDataOffsets[index].toLong())
    }
    writeU32(bytes, typeIdsOffset, stringIndices.getValue(owner).toLong())
    writeU32(bytes, typeIdsOffset + 4, stringIndices.getValue(returnType).toLong())

    writeU32(bytes, protoIdsOffset, stringIndices.getValue(shorty).toLong())
    writeU32(bytes, protoIdsOffset + 4, 1L)
    if (parameter != null) {
        writeU32(bytes, typeIdsOffset + 8, stringIndices.getValue(parameter).toLong())
        writeU32(bytes, protoIdsOffset + 8, typeListOffset.toLong())
        writeU32(bytes, typeListOffset, 1)
        writeU16(bytes, typeListOffset + 4, 2)
    }

    writeU16(bytes, methodIdsOffset, 0)
    writeU16(bytes, methodIdsOffset + 2, 0)
    writeU32(bytes, methodIdsOffset + 4, stringIndices.getValue(methodName).toLong())
    if (methodCount == 2) {
        bytes.copyInto(bytes, methodIdsOffset + 8, methodIdsOffset, methodIdsOffset + 8)
        if (secondMethod) writeU32(bytes, methodIdsOffset + 12, stringIndices.getValue("n").toLong())
    }

    writeU32(bytes, classDefsOffset, 0L)
    writeU32(bytes, classDefsOffset + 4, 1L)
    writeU32(bytes, classDefsOffset + 8, 0xffffffffL)
    writeU32(bytes, classDefsOffset + 12, 0L)
    writeU32(bytes, classDefsOffset + 16, 0xffffffffL)
    writeU32(bytes, classDefsOffset + 20, 0L)
    writeU32(bytes, classDefsOffset + 24, classDataOffset.toLong())
    writeU32(bytes, classDefsOffset + 28, 0L)

    System.arraycopy(stringDataBytes, 0, bytes, dataOffset, stringDataBytes.size)

    writeU16(bytes, codeItemOffset, registersSize)
    writeU16(bytes, codeItemOffset + 2, 0)
    writeU16(bytes, codeItemOffset + 4, 0)
    writeU16(bytes, codeItemOffset + 6, triesSize)
    writeU32(bytes, codeItemOffset + 8, 0L)
    writeU32(bytes, codeItemOffset + 12, insnsUnits.toLong())
    System.arraycopy(insnsBytes, 0, bytes, codeItemOffset + 16, insnsBytes.size)
    if (triesSize != 0) {
        val triesOffset = codeItemOffset + 16 + insnsBytes.size + (insnsUnits % 2) * 2
        repeat(triesSize) { index ->
            writeU16(bytes, triesOffset + 8 * index + 4, 1)
            writeU16(bytes, triesOffset + 8 * index + 6, 1)
        }
        bytes[triesOffset + 8 * triesSize] = 1 // one catch-all handler at code unit zero
    }

    if (secondCodeOffset != codeItemOffset) bytes.copyInto(bytes, secondCodeOffset, codeItemOffset,
        codeItemOffset + codeItemSize)
    System.arraycopy(classDataBytes, 0, bytes, classDataOffset, classDataBytes.size)
    writeU32(bytes, mapOffset, mapEntries.size.toLong())
    for ((index, item) in mapEntries.withIndex()) {
        val (type, count, offset) = item
        val cursor = mapOffset + 4 + index * 12
        writeU16(bytes, cursor, type)
        writeU32(bytes, cursor + 4, count.toLong())
        writeU32(bytes, cursor + 8, offset.toLong())
    }

    val signature = MessageDigest.getInstance("SHA-1")
        .digest(bytes.copyOfRange(32, bytes.size))
    System.arraycopy(signature, 0, bytes, 12, signature.size)
    val checksum = Adler32()
        .apply { update(bytes, 12, bytes.size - 12) }
        .value
    writeU32(bytes, 8, checksum)

    return DexFixture(
        bytes = bytes,
        insnsOffset = codeItemOffset + 16,
        stringIndices = stringIndices,
        secondInsnsOffset = if (secondMethod) secondCodeOffset + 16 else null,
    )
}

private fun uleb128(value: Int): ByteArray {
    var current = value
    val result = ByteArrayOutputStream()
    do {
        var byte = current and 0x7f
        current = current ushr 7
        if (current != 0) byte = byte or 0x80
        result.write(byte)
    } while (current != 0)
    return result.toByteArray()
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

internal fun parseHex(value: String): ByteArray {
    require(value.length % 2 == 0)
    return ByteArray(value.length / 2) { index ->
        val high = Character.digit(value[index * 2], 16)
        val low = Character.digit(value[index * 2 + 1], 16)
        require(high >= 0 && low >= 0)
        ((high shl 4) or low).toByte()
    }
}

internal fun readU32(data: ByteArray, offset: Int): Long =
    (data[offset].toLong() and 0xffL) or
        ((data[offset + 1].toLong() and 0xffL) shl 8) or
        ((data[offset + 2].toLong() and 0xffL) shl 16) or
        ((data[offset + 3].toLong() and 0xffL) shl 24)

private fun writeU16(data: ByteArray, offset: Int, value: Int) {
    data[offset] = (value and 0xff).toByte()
    data[offset + 1] = ((value ushr 8) and 0xff).toByte()
}

internal fun writeU32(data: ByteArray, offset: Int, value: Long) {
    data[offset] = (value and 0xffL).toByte()
    data[offset + 1] = ((value ushr 8) and 0xffL).toByte()
    data[offset + 2] = ((value ushr 16) and 0xffL).toByte()
    data[offset + 3] = ((value ushr 24) and 0xffL).toByte()
}
