package dev.rea.morphe.patches.common

import java.util.zip.CRC32
import org.junit.jupiter.api.Assertions.assertArrayEquals
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

internal class ElfPatcherTest {
    @Test
    fun `patch preserves crc32 and only changes site and correction slot in elf64`() {
        assertElfPatch(buildElf(wide = true))
    }

    @Test
    fun `patch preserves crc32 and only changes site and correction slot in elf32`() {
        assertElfPatch(buildElf(wide = false))
    }

    @Test
    fun `patch preserves crc32 and correction slot with a program header in elf64`() {
        assertElfPatch(buildElf(wide = true, withProgramHeader = true))
    }

    @Test
    fun `patch preserves crc32 and correction slot with a program header in elf32`() {
        assertElfPatch(buildElf(wide = false, withProgramHeader = true))
    }

    @Test
    fun `patch rejects original bytes mismatch`() {
        val fixture = buildElf(wide = true)
        assertThrows(IllegalArgumentException::class.java) {
            ElfPatcher.patch(
                fixture.bytes,
                listOf(fixture.site.copy(originalHex = "aabbccde")),
                "libdemo.so",
            )
        }
    }

    @Test
    fun `patch rejects offset out of bounds`() {
        val fixture = buildElf(wide = true)
        assertThrows(IllegalArgumentException::class.java) {
            ElfPatcher.patch(
                fixture.bytes,
                listOf(fixture.site.copy(offset = fixture.bytes.size.toLong() - 2L)),
                "libdemo.so",
            )
        }
    }

    @Test
    fun `patch rejects overlapping and identical sites`() {
        val fixture = buildElf(wide = true)
        val overlaps = listOf(
            ElfSiteSpec("partial", fixture.site.offset + 2, "ccdd", "0506"),
            fixture.site.copy(symbol = "identical"),
        )
        for (overlap in overlaps) {
            assertThrows(IllegalArgumentException::class.java, {
                ElfPatcher.patch(fixture.bytes, listOf(fixture.site, overlap), "libdemo.so")
            }, overlap.symbol)
        }
    }

    @Test
    fun `patch accepts adjacent sites in either order`() {
        val fixture = buildElf(wide = true)
        val adjacent = ElfSiteSpec("adjacent", fixture.site.offset + 4, "1819", "0506")
        val output = ElfPatcher.patch(fixture.bytes, listOf(adjacent, fixture.site), "libdemo.so")
        val start = fixture.site.offset.toInt()
        assertArrayEquals(byteArrayOf(1, 2, 3, 4, 5, 6), output.copyOfRange(start, start + 6))
    }

    @Test
    fun `patch rejects writes to layout metadata`() {
        val fixture = buildElf(wide = true, withProgramHeader = true)
        val sites = listOf(
            ElfSiteSpec("ELF header", 6, "01", "02"),
            ElfSiteSpec("program header table", 68, "00", "01"),
            ElfSiteSpec("section header table", (fixture.bytes.size - 4 * 64).toLong(), "00", "01"),
            ElfSiteSpec("section name table", fixture.namesOffset.toLong(), "00", "01"),
        )
        for (site in sites) {
            assertThrows(IllegalArgumentException::class.java, {
                ElfPatcher.patch(fixture.bytes, listOf(site), "libdemo.so")
            }, site.symbol)
        }
    }

    @Test
    fun `patch rejects malformed ELF tables and out of bounds file ranges`() {
        val fixture = buildElf(wide = true, withProgramHeader = true)
        val sectionTable = fixture.bytes.size - 4 * 64
        val malformed = listOf(
            "section table offset" to fixture.bytes.copyOf().also { writeU64(it, 40, Long.MAX_VALUE) },
            "section entry size" to fixture.bytes.copyOf().also { writeU16(it, 58, 63) },
            "section name index" to fixture.bytes.copyOf().also { writeU16(it, 62, 4) },
            "program table offset" to fixture.bytes.copyOf().also { writeU64(it, 32, it.size.toLong()) },
            "program entry size" to fixture.bytes.copyOf().also { writeU16(it, 54, 55) },
            "section file size" to fixture.bytes.copyOf().also { writeU64(it, sectionTable + 64 + 32, Long.MAX_VALUE) },
            "segment file size" to fixture.bytes.copyOf().also { writeU64(it, 64 + 32, Long.MAX_VALUE) },
        )
        for ((label, bytes) in malformed) {
            assertThrows(IllegalArgumentException::class.java, {
                ElfPatcher.patch(bytes, listOf(fixture.site), "libdemo.so")
            }, label)
        }
    }

    @Test
    fun `patch rejects section name table that is not SHT_STRTAB`() {
        val fixture = buildElf(wide = true)
        writeU32(fixture.bytes, sectionBase(fixture, 3) + 4, 1L)

        assertThrows(IllegalArgumentException::class.java) {
            ElfPatcher.patch(fixture.bytes, listOf(fixture.site), "libdemo.so")
        }
    }

    @Test
    fun `patch preserves SHN_UNDEF with empty section names`() {
        val fixture = buildElf(wide = true)
        val input = fixture.bytes + ByteArray(4)
        writeU16(input, 62, 0)

        assertElfPatch(input, fixture.site, input.size - 4)
    }

    @Test
    fun `patch treats unterminated section name as unnamed`() {
        val fixture = buildElf(wide = true)
        val input = fixture.bytes + ByteArray(4)
        writeU64(input, sectionBase(fixture, 3) + 32, 15L)

        assertElfPatch(input, fixture.site, input.size - 4)
    }

    @Test
    fun `patch ignores inactive PT_NULL program header with bogus range`() {
        val fixture = buildElf(wide = true, withProgramHeader = true)
        val programHeader = fixture.headerSize
        writeU32(fixture.bytes, programHeader, 0L)
        writeU64(fixture.bytes, programHeader + 8, Long.MAX_VALUE)
        writeU64(fixture.bytes, programHeader + 32, Long.MAX_VALUE)

        assertElfPatch(fixture)
    }

    @Test
    fun `patch ignores stale SHT_NULL section as a correction slot`() {
        val fixture = buildElf(wide = true)
        val input = fixture.bytes + ByteArray(16)
        val staleHeader = sectionBase(fixture, 0)
        writeU32(input, staleHeader, 7L)
        writeU32(input, staleHeader + 4, 0L)
        writeU64(input, staleHeader + 8, 2L)
        writeU64(input, staleHeader + 24, fixture.bytes.size.toLong())
        writeU64(input, staleHeader + 32, 16L)

        assertElfPatch(input, fixture.site, fixture.correctionOffset)
    }

    @Test
    fun `patch skips comment CRC slot covered by PT_NOTE`() {
        val fixture = buildElf(wide = true, withProgramHeader = true)
        writeProgramRange(
            fixture.bytes,
            fixture.headerSize,
            type = 4,
            offset = fixture.commentOffset,
            size = 16,
        )
        val error = rejectElf(
            ValidationPhase.CONFLICTS, DiagnosticCode.OVERLAP_CONFLICT,
            fixture.bytes, listOf(fixture.site),
        )
        assertEquals("no eligible CRC slot", error.diagnostic.detail)

        val input = fixture.bytes + ByteArray(4)
        assertElfPatch(input, fixture.site, input.size - 4)
    }

    @Test
    fun `patch skips comment CRC slot covered by PT_LOAD`() {
        val fixture = buildElf(wide = true, withProgramHeader = true)
        writeProgramRange(
            fixture.bytes,
            fixture.headerSize,
            type = 1,
            offset = fixture.commentOffset,
            size = 16,
        )
        val input = fixture.bytes + ByteArray(4)

        assertElfPatch(input, fixture.site, input.size - 4)
    }

    @Test
    fun `patch skips comment CRC slot covered by another section`() {
        val fixture = buildElf(wide = true)
        val input = fixture.bytes + ByteArray(4)
        writeU64(input, sectionBase(fixture, 1) + 24, fixture.commentOffset.toLong())
        writeU64(input, sectionBase(fixture, 1) + 32, 16L)

        assertElfPatch(input, fixture.site, input.size - 4)
    }

    @Test
    fun `patch rejects occupied but unloaded trailing CRC slot`() {
        val fixture = buildElf(wide = true)
        val input = fixture.bytes + ByteArray(20)
        val tail = input.size - 4
        writeU32(input, sectionBase(fixture, 2) + 4, 8L)
        writeU64(input, sectionBase(fixture, 1) + 8, 0L)
        writeU64(input, sectionBase(fixture, 1) + 24, tail.toLong())
        writeU64(input, sectionBase(fixture, 1) + 32, 4L)

        val error = rejectElf(
            ValidationPhase.CONFLICTS, DiagnosticCode.OVERLAP_CONFLICT,
            input, listOf(fixture.site),
        )
        assertEquals("no eligible CRC slot", error.diagnostic.detail)
    }

    @Test
    fun `patch rejects writes into packed relocation sections`() {
        val relocationTypes = listOf(19, 0x60000001, 0x60000002, 0x6fffff00)
        for (type in relocationTypes) {
            val fixture = buildElf(wide = true)
            writeU32(fixture.bytes, sectionBase(fixture, 2) + 4, type.toLong())
            val site = ElfSiteSpec(
                symbol = "packed-relocation-$type",
                offset = fixture.commentOffset.toLong(),
                originalHex = "41424344",
                replacementHex = "01020304",
            )
            assertThrows(IllegalArgumentException::class.java, {
                ElfPatcher.patch(fixture.bytes, listOf(site), "libdemo.so")
            }, site.symbol)
        }

        val allocated = buildElf(wide = true)
        writeU32(allocated.bytes, sectionBase(allocated, 2) + 4, 19L)
        writeU64(allocated.bytes, sectionBase(allocated, 2) + 8, 2L)
        val allocatedSite = ElfSiteSpec(
            symbol = "allocated-relr",
            offset = allocated.commentOffset.toLong(),
            originalHex = "41424344",
            replacementHex = "01020304",
        )
        assertThrows(IllegalArgumentException::class.java) {
            ElfPatcher.patch(allocated.bytes, listOf(allocatedSite), "libdemo.so")
        }
    }

    @Test
    fun `patch uses only a CRC slot disjoint from planned writes`() {
        val fixture = buildElf(wide = true)
        val input = fixture.bytes + ByteArray(4)
        val original = input.copyOf()
        val comment = ElfSiteSpec("comment", fixture.correctionOffset.toLong(), "494a4b4c", "01020304")
        val tail = ElfSiteSpec("tail", input.size.toLong() - 4, "00000000", "05060708")

        val output = ElfPatcher.patch(input, listOf(comment), "libdemo.so")
        assertArrayEquals(
            byteArrayOf(1, 2, 3, 4),
            output.copyOfRange(fixture.correctionOffset, fixture.correctionOffset + 4),
        )
        assertEquals(crc32(original), crc32(output))
        val error = rejectElf(
            ValidationPhase.CONFLICTS, DiagnosticCode.OVERLAP_CONFLICT,
            input, listOf(comment, tail),
        )
        assertEquals("no eligible CRC slot", error.diagnostic.detail)
        assertArrayEquals(original, input)
    }

    @Test
    fun `plan materializes from an owned snapshot`() {
        val fixture = buildElf(wide = true)
        val original = fixture.bytes.copyOf()
        val plan = ElfPatcher.plan(fixture.bytes, listOf(fixture.site), "libdemo.so")
        fixture.bytes.fill(0)

        assertArrayEquals(
            ElfPatcher.patch(original, listOf(fixture.site), "libdemo.so"),
            plan.materialize(),
        )
    }

    @Test
    fun `elf failures carry typed phases codes and fixed details`() {
        val fixture = buildElf(wide = true)

        val corrupted = fixture.bytes.copyOf().also { it[0] = 'M'.code.toByte() }
        assertEquals(
            PatchDiagnostic(ValidationPhase.STRUCTURAL_DECODING, DiagnosticCode.INVALID_ARTIFACT,
                "libdemo.so", detail = "invalid ELF header"),
            rejectElf(ValidationPhase.STRUCTURAL_DECODING, DiagnosticCode.INVALID_ARTIFACT,
                corrupted, listOf(fixture.site)).diagnostic,
        )

        for ((site, detail) in listOf(
            fixture.site.copy(originalHex = "abc") to "originalHex",
            fixture.site.copy(replacementHex = "01") to "replacementHex",
            fixture.site.copy(offset = fixture.bytes.size.toLong() - 2L) to "ELF site offset",
        )) {
            val error = rejectElf(ValidationPhase.RESOLUTION, DiagnosticCode.INVALID_VALUE,
                fixture.bytes, listOf(site))
            assertEquals(detail, error.diagnostic.detail)
        }

        assertEquals(
            PatchDiagnostic(ValidationPhase.RESOLUTION, DiagnosticCode.ORIGINAL_MISMATCH,
                "libdemo.so", detail = "ELF original bytes mismatch"),
            rejectElf(ValidationPhase.RESOLUTION, DiagnosticCode.ORIGINAL_MISMATCH,
                fixture.bytes, listOf(fixture.site.copy(originalHex = "aabbccde"))).diagnostic,
        )

        assertEquals(
            PatchDiagnostic(ValidationPhase.CONFLICTS, DiagnosticCode.OVERLAP_CONFLICT,
                "libdemo.so", detail = "ELF write intersects reserved bytes"),
            rejectElf(ValidationPhase.CONFLICTS, DiagnosticCode.OVERLAP_CONFLICT,
                fixture.bytes, listOf(ElfSiteSpec("hdr", 6, "01", "02"))).diagnostic,
        )
        assertEquals(
            PatchDiagnostic(ValidationPhase.CONFLICTS, DiagnosticCode.OVERLAP_CONFLICT,
                "libdemo.so", detail = "overlapping ELF writes"),
            rejectElf(ValidationPhase.CONFLICTS, DiagnosticCode.OVERLAP_CONFLICT,
                fixture.bytes, listOf(fixture.site,
                    ElfSiteSpec("partial", fixture.site.offset + 2, "ccdd", "0506"))).diagnostic,
        )
    }

    @Test
    fun `patch rejects non-elf header`() {
        val fixture = buildElf(wide = true)
        val corrupted = fixture.bytes.copyOf()
        corrupted[0] = 'M'.code.toByte()
        assertThrows(IllegalArgumentException::class.java) {
            ElfPatcher.patch(corrupted, listOf(fixture.site), "libdemo.so")
        }
    }

    @Test
    fun `patch falls back to trailing slot when section names are out of range`() {
        val fixture = buildElf(wide = true)
        val extended = fixture.bytes + byteArrayOf(0, 0, 0, 0)
        val sectionTableOffset = extended.size - 4 - 64 * 4
        writeU32(extended, sectionTableOffset + 64 * 3 + 32, 1L)

        val output = ElfPatcher.patch(extended, listOf(fixture.site), "libdemo.so")

        assertEquals(crc32(extended), crc32(output), "whole-file CRC32")
        val siteOffset = fixture.site.offset.toInt()
        val allowed = (siteOffset until siteOffset + 4).toSet() +
            (extended.size - 4 until extended.size).toSet()
        val changed = extended.indices.filter { extended[it] != output[it] }
        assertTrue(changed.isNotEmpty(), "patch must change site bytes")
        assertTrue(
            changed.all { it in allowed },
            "unexpected modified offsets: ${changed.filter { it !in allowed }}",
        )
    }

    @Test
    fun `symbol anchored returnImmediate patches all four abis identically to pinned sites`() {
        for (abi in NativeElfAbi.entries) {
            val fixture = nativeElfFixture(abi, functionOffsetInText = 4)
            val pinned = fixture.pinnedSite()
            val symbol = fixture.symbolSite()
            val expected = ElfPatcher.patch(fixture.bytes, listOf(pinned), "libdemo.so")
            val actual = ElfPatcher.plan(fixture.bytes, listOf(symbol), "libdemo.so").materialize()

            assertArrayEquals(expected, actual, abi.name)
            assertEquals(crc32(fixture.bytes), crc32(actual), abi.name)
            val width = abi.replacementHex.length / 2
            assertArrayEquals(
                parseHex(abi.replacementHex),
                actual.copyOfRange(fixture.functionOffset, fixture.functionOffset + width),
                abi.name,
            )
            val changed = fixture.bytes.indices.filter { fixture.bytes[it] != actual[it] }
            val allowed = (fixture.functionOffset until fixture.functionOffset + width).toSet() +
                (fixture.commentOffset + 8 until fixture.commentOffset + 12).toSet()
            assertTrue(changed.isNotEmpty(), abi.name)
            assertTrue(changed.all { it in allowed }, "${abi.name}: ${changed.filter { it !in allowed }}")
        }
    }

    @Test
    fun `arm64 accepts both allowlisted pairs and rejects unaligned function starts`() {
        val secondPair = nativeElfFixture(
            NativeElfAbi.AARCH64,
            functionOffsetInText = 8,
            originalHex = "fd7bbca9",
        )
        val output = ElfPatcher.plan(
            secondPair.bytes,
            listOf(secondPair.symbolSite(originalHex = "fd7bbca9", replacementHex = "c0035fd6")),
            "libdemo.so",
        ).materialize()
        assertArrayEquals(
            parseHex("c0035fd6"),
            output.copyOfRange(secondPair.functionOffset, secondPair.functionOffset + 4),
        )

        val unaligned = nativeElfFixture(NativeElfAbi.AARCH64, functionOffsetInText = 2)
        val error = assertSymbolReject(
            unaligned,
            unaligned.symbolSite(),
            DiagnosticCode.ORIGINAL_MISMATCH,
            detail = "ELF original bytes mismatch",
        )
        assertEquals(ValidationPhase.RESOLUTION, error.diagnostic.phase)
    }

    @Test
    fun `arm32 thumb symbols mask the low bit and non thumb symbols reject`() {
        val thumb = nativeElfFixture(NativeElfAbi.ARM32, functionOffsetInText = 4)
        assertEquals(1L, thumb.functionValue and 1L)
        assertEquals(0, thumb.functionOffset % 2)
        val output = ElfPatcher.plan(thumb.bytes, listOf(thumb.symbolSite()), "libdemo.so").materialize()
        assertArrayEquals(
            parseHex("7047"),
            output.copyOfRange(thumb.functionOffset, thumb.functionOffset + 2),
        )

        val armMode = buildSymbolicElf(
            abi = NativeElfAbi.ARM32,
            symbols = listOf(SymbolicElfSymbol(SYMBOLIC_ELF_TARGET_SYMBOL, ELF_TEXT_VADDR, 16)),
            functionBytes = parseHex("f0b5"),
        )
        assertSymbolReject(armMode, armMode.symbolSite(), DiagnosticCode.SYMBOL_UNSUPPORTED)
    }

    @Test
    fun `symbol lookup rejects missing duplicate local hidden and unsupported kind symbols`() {
        val fixture = nativeElfFixture(NativeElfAbi.X86_64)
        assertSymbolReject(
            fixture,
            fixture.symbolSite(symbol = "missing"),
            DiagnosticCode.SYMBOL_NOT_FOUND,
        )

        val duplicate = buildSymbolicElf(
            abi = NativeElfAbi.X86_64,
            symbols = listOf(
                SymbolicElfSymbol(SYMBOLIC_ELF_TARGET_SYMBOL, ELF_TEXT_VADDR, 16),
                SymbolicElfSymbol(SYMBOLIC_ELF_TARGET_SYMBOL, ELF_TEXT_VADDR + 8, 8),
            ),
            functionBytes = parseHex("55"),
        )
        assertSymbolReject(duplicate, duplicate.symbolSite(), DiagnosticCode.SYMBOL_AMBIGUOUS)

        val undefinedThenDefined = buildSymbolicElf(
            abi = NativeElfAbi.X86_64,
            symbols = listOf(
                SymbolicElfSymbol(SYMBOLIC_ELF_TARGET_SYMBOL, 0, 0, shndx = 0),
                SymbolicElfSymbol(SYMBOLIC_ELF_TARGET_SYMBOL, ELF_TEXT_VADDR, 16),
            ),
            functionBytes = parseHex("55"),
        )
        val output = ElfPatcher.plan(
            undefinedThenDefined.bytes, listOf(undefinedThenDefined.symbolSite()), "libdemo.so",
        ).materialize()
        assertArrayEquals(
            parseHex("c3"),
            output.copyOfRange(undefinedThenDefined.functionOffset, undefinedThenDefined.functionOffset + 1),
        )

        val weakProtected = buildSymbolicElf(
            abi = NativeElfAbi.X86_64,
            symbols = listOf(
                SymbolicElfSymbol(
                    SYMBOLIC_ELF_TARGET_SYMBOL, ELF_TEXT_VADDR, 16, bind = 2, type = 2, visibility = 3,
                ),
            ),
            functionBytes = parseHex("55"),
        )
        ElfPatcher.plan(weakProtected.bytes, listOf(weakProtected.symbolSite()), "libdemo.so").materialize()

        for (invalid in listOf(
            SymbolicElfSymbol(SYMBOLIC_ELF_TARGET_SYMBOL, ELF_TEXT_VADDR, 16, bind = 0),
            SymbolicElfSymbol(SYMBOLIC_ELF_TARGET_SYMBOL, ELF_TEXT_VADDR, 16, visibility = 2),
            SymbolicElfSymbol(SYMBOLIC_ELF_TARGET_SYMBOL, ELF_TEXT_VADDR, 16, type = 1),
        )) {
            val rejected = buildSymbolicElf(
                abi = NativeElfAbi.X86_64,
                symbols = listOf(invalid),
                functionBytes = parseHex("55"),
            )
            assertSymbolReject(rejected, rejected.symbolSite(), DiagnosticCode.SYMBOL_UNSUPPORTED)
        }
    }

    @Test
    fun `alias and overlapping function symbols reject`() {
        val alias = buildSymbolicElf(
            abi = NativeElfAbi.X86_64,
            symbols = listOf(
                SymbolicElfSymbol(SYMBOLIC_ELF_TARGET_SYMBOL, ELF_TEXT_VADDR, 16),
                SymbolicElfSymbol("alias", ELF_TEXT_VADDR, 4),
            ),
            functionBytes = parseHex("55"),
        )
        assertSymbolReject(alias, alias.symbolSite(), DiagnosticCode.SYMBOL_AMBIGUOUS)

        val overlapping = buildSymbolicElf(
            abi = NativeElfAbi.X86_64,
            symbols = listOf(
                SymbolicElfSymbol(SYMBOLIC_ELF_TARGET_SYMBOL, ELF_TEXT_VADDR, 16),
                SymbolicElfSymbol("overlapping", ELF_TEXT_VADDR + 8, 8),
            ),
            functionBytes = parseHex("55"),
        )
        assertSymbolReject(overlapping, overlapping.symbolSite(), DiagnosticCode.SYMBOL_AMBIGUOUS)
    }

    @Test
    fun `symbol must map to an executable file backed section and executable load segment`() {
        val noExecFlag = nativeElfFixture(NativeElfAbi.X86_64)
        noExecFlag.setSection(SYMBOLIC_ELF_TEXT_SECTION, flags = 2)
        assertSymbolReject(noExecFlag, noExecFlag.symbolSite(), DiagnosticCode.SYMBOL_NOT_EXECUTABLE)

        val noAllocFlag = nativeElfFixture(NativeElfAbi.X86_64)
        noAllocFlag.setSection(SYMBOLIC_ELF_TEXT_SECTION, flags = 4)
        assertSymbolReject(noAllocFlag, noAllocFlag.symbolSite(), DiagnosticCode.SYMBOL_NOT_EXECUTABLE)

        val nobitsText = nativeElfFixture(NativeElfAbi.X86_64)
        nobitsText.setSection(SYMBOLIC_ELF_TEXT_SECTION, type = 8)
        assertSymbolReject(nobitsText, nobitsText.symbolSite(), DiagnosticCode.SYMBOL_NOT_EXECUTABLE)

        val nonExecSegment = nativeElfFixture(NativeElfAbi.X86_64)
        nonExecSegment.setProgram(flags = 4)
        assertSymbolReject(nonExecSegment, nonExecSegment.symbolSite(), DiagnosticCode.SYMBOL_NOT_EXECUTABLE)

        val nonLoadSegment = nativeElfFixture(NativeElfAbi.X86_64)
        nonLoadSegment.setProgram(type = 2)
        assertSymbolReject(nonLoadSegment, nonLoadSegment.symbolSite(), DiagnosticCode.SYMBOL_NOT_EXECUTABLE)

        val vaddrMismatch = nativeElfFixture(NativeElfAbi.X86_64)
        vaddrMismatch.setProgram(vaddr = ELF_TEXT_VADDR + 0x1000)
        assertSymbolReject(
            vaddrMismatch,
            vaddrMismatch.symbolSite(),
            DiagnosticCode.SYMBOL_NOT_EXECUTABLE,
            detail = "ELF symbol not executable",
        )

        val multipleExecutableMappings = nativeElfFixture(NativeElfAbi.X86_64, programHeaderCount = 2)
        assertSymbolReject(
            multipleExecutableMappings,
            multipleExecutableMappings.symbolSite(),
            DiagnosticCode.SYMBOL_AMBIGUOUS,
        )
    }

    @Test
    fun `overlapping executable load mapping with inconsistent vaddr rejects`() {
        val mixedMappings = nativeElfFixture(NativeElfAbi.X86_64, programHeaderCount = 2)
        mixedMappings.setProgram(index = 1, vaddr = ELF_TEXT_VADDR + 0x1000)
        assertSymbolReject(
            mixedMappings,
            mixedMappings.symbolSite(),
            DiagnosticCode.SYMBOL_NOT_EXECUTABLE,
            detail = "ELF symbol not executable",
        )
    }

    @Test
    fun `write range crossing executable load segment boundary rejects`() {
        val boundaryCrossing = nativeElfFixture(NativeElfAbi.AARCH64)
        boundaryCrossing.setProgram(filesz = 2)
        assertSymbolReject(
            boundaryCrossing,
            boundaryCrossing.symbolSite(),
            DiagnosticCode.SYMBOL_NOT_EXECUTABLE,
            detail = "ELF symbol not executable",
        )
    }

    @Test
    fun `target virtual address must satisfy rule alignment`() {
        val unaligned = nativeElfFixture(NativeElfAbi.AARCH64, textVaddr = ELF_TEXT_VADDR + 2)
        assertEquals(0, unaligned.functionOffset % 4)
        assertEquals(2L, unaligned.functionValue % 4)
        assertSymbolReject(
            unaligned,
            unaligned.symbolSite(),
            DiagnosticCode.ORIGINAL_MISMATCH,
            detail = "ELF original bytes mismatch",
        )
    }

    @Test
    fun `zero size out of extent and write beyond function extent reject`() {
        val zeroSize = nativeElfFixture(NativeElfAbi.X86_64, functionSize = 0)
        assertSymbolReject(zeroSize, zeroSize.symbolSite(), DiagnosticCode.SYMBOL_NOT_EXECUTABLE)

        val outsideSection = buildSymbolicElf(
            abi = NativeElfAbi.X86_64,
            symbols = listOf(
                SymbolicElfSymbol(SYMBOLIC_ELF_TARGET_SYMBOL, ELF_TEXT_VADDR + 64, 8),
            ),
            functionBytes = parseHex("55"),
        )
        assertSymbolReject(outsideSection, outsideSection.symbolSite(), DiagnosticCode.SYMBOL_NOT_EXECUTABLE)

        val hugeSize = buildSymbolicElf(
            abi = NativeElfAbi.X86_64,
            symbols = listOf(
                SymbolicElfSymbol(SYMBOLIC_ELF_TARGET_SYMBOL, ELF_TEXT_VADDR, Long.MAX_VALUE),
            ),
            functionBytes = parseHex("55"),
        )
        assertSymbolReject(hugeSize, hugeSize.symbolSite(), DiagnosticCode.SYMBOL_NOT_EXECUTABLE)

        val tooSmallFunction = nativeElfFixture(NativeElfAbi.AARCH64, functionSize = 2)
        assertSymbolReject(
            tooSmallFunction,
            tooSmallFunction.symbolSite(),
            DiagnosticCode.ORIGINAL_MISMATCH,
            detail = "ELF original bytes mismatch",
        )

        val originalMismatch = nativeElfFixture(NativeElfAbi.X86_64)
        originalMismatch.bytes[originalMismatch.functionOffset] = 0x90.toByte()
        assertSymbolReject(
            originalMismatch,
            originalMismatch.symbolSite(),
            DiagnosticCode.ORIGINAL_MISMATCH,
            detail = "ELF original bytes mismatch",
        )
    }

    @Test
    fun `unsupported form unknown instruction pair and malformed hex reject`() {
        val fixture = nativeElfFixture(NativeElfAbi.X86_64)
        val wrongForm = assertSymbolReject(
            fixture,
            fixture.symbolSite(form = "returnLiteral"),
            DiagnosticCode.UNSUPPORTED_FORM,
            detail = "return immediate form",
        )
        assertEquals(ValidationPhase.RESOLUTION, wrongForm.diagnostic.phase)

        val unknownPair = nativeElfFixture(NativeElfAbi.X86_64, originalHex = "90")
        assertSymbolReject(
            unknownPair,
            unknownPair.symbolSite(originalHex = "90", replacementHex = "c3"),
            DiagnosticCode.UNSUPPORTED_FORM,
            detail = "return immediate form",
        )

        val wrongClass = nativeElfFixture(NativeElfAbi.X86_64)
        writeElfU16(wrongClass.bytes, 18, 40)
        assertSymbolReject(
            wrongClass,
            wrongClass.symbolSite(),
            DiagnosticCode.UNSUPPORTED_FORM,
            detail = "return immediate form",
        )

        val badHex = nativeElfFixture(NativeElfAbi.X86_64)
        val error = assertSymbolReject(
            badHex,
            badHex.symbolSite(originalHex = "5"),
            DiagnosticCode.INVALID_VALUE,
            detail = "originalHex",
        )
        assertEquals(ValidationPhase.RESOLUTION, error.diagnostic.phase)
    }

    @Test
    fun `malformed dynsym and strtab reject structurally before site resolution`() {
        val missingDynsym = nativeElfFixture(NativeElfAbi.X86_64)
        missingDynsym.setSection(SYMBOLIC_ELF_DYNSYM_SECTION, type = 1)
        assertStructuralSymbolReject(missingDynsym, "dynamic symbol table")

        val duplicateDynsym = nativeElfFixture(NativeElfAbi.X86_64)
        duplicateDynsym.setSection(SYMBOLIC_ELF_DYNSTR_SECTION, type = 11)
        assertStructuralSymbolReject(duplicateDynsym, "dynamic symbol table")

        val wrongEntrySize = nativeElfFixture(NativeElfAbi.X86_64)
        wrongEntrySize.setSection(SYMBOLIC_ELF_DYNSYM_SECTION, entrySize = 23)
        assertStructuralSymbolReject(wrongEntrySize, "dynamic symbol table")

        val truncatedDynsym = nativeElfFixture(NativeElfAbi.X86_64)
        truncatedDynsym.setSection(SYMBOLIC_ELF_DYNSYM_SECTION, size = truncatedDynsym.dynsymSize - 1L)
        assertStructuralSymbolReject(truncatedDynsym, "dynamic symbol table")

        val linkOutOfRange = nativeElfFixture(NativeElfAbi.X86_64)
        linkOutOfRange.setSection(SYMBOLIC_ELF_DYNSYM_SECTION, link = 99)
        assertStructuralSymbolReject(linkOutOfRange, "dynamic string table")

        val linkedNotStrtab = nativeElfFixture(NativeElfAbi.X86_64)
        linkedNotStrtab.setSection(SYMBOLIC_ELF_DYNSTR_SECTION, type = 1)
        assertStructuralSymbolReject(linkedNotStrtab, "dynamic string table")

        val nameOutOfRange = nativeElfFixture(NativeElfAbi.X86_64)
        nameOutOfRange.setSymbol(nameOutOfRange.targetSymbolIndex, nameOffset = nameOutOfRange.dynstrSize.toLong())
        assertStructuralSymbolReject(nameOutOfRange, "dynamic string table")

        val unterminated = nativeElfFixture(NativeElfAbi.X86_64)
        unterminated.bytes[unterminated.dynstrOffset + unterminated.dynstrSize - 1] = 'X'.code.toByte()
        assertStructuralSymbolReject(unterminated, "dynamic string table")

        // Structural dynsym errors precede resolution failures for pinned sites in the same job.
        val error = assertThrows(PatchDiagnosticException::class.java) {
            ElfPatcher.plan(
                missingDynsym.bytes,
                listOf(missingDynsym.pinnedSite(originalHex = "ffff"), missingDynsym.symbolSite()),
                "libdemo.so",
            )
        }
        assertEquals(ValidationPhase.STRUCTURAL_DECODING, error.diagnostic.phase)
        assertEquals(DiagnosticCode.INVALID_ARTIFACT, error.diagnostic.code)
        assertEquals("dynamic symbol table", error.diagnostic.detail)
    }

    @Test
    fun `symbol sites resolve with stub section name tables and trailing crc fallback`() {
        val stub = nativeElfFixture(
            NativeElfAbi.X86_64,
            trailingBytes = 4,
            stubSectionNames = true,
        )
        val output = ElfPatcher.plan(stub.bytes, listOf(stub.symbolSite()), "libdemo.so").materialize()
        assertArrayEquals(parseHex("c3"), output.copyOfRange(stub.functionOffset, stub.functionOffset + 1))
        assertEquals(crc32(stub.bytes), crc32(output))

        val noNames = nativeElfFixture(NativeElfAbi.X86_64, trailingBytes = 4)
        writeElfU16(noNames.bytes, 62, 0)
        val fallback = ElfPatcher.plan(noNames.bytes, listOf(noNames.symbolSite()), "libdemo.so").materialize()
        assertArrayEquals(parseHex("c3"), fallback.copyOfRange(noNames.functionOffset, noNames.functionOffset + 1))
        assertEquals(crc32(noNames.bytes), crc32(fallback))
    }

    @Test
    fun `symbol resolution and conflict failures order deterministically by canonical site id`() {
        val fixture = nativeElfFixture(NativeElfAbi.X86_64)
        val missing = fixture.symbolSite(id = "a", symbol = "missing")
        val wrongForm = fixture.symbolSite(id = "b", form = "returnLiteral")
        for (sites in listOf(listOf(missing, wrongForm), listOf(wrongForm, missing))) {
            val error = assertThrows(PatchDiagnosticException::class.java) {
                ElfPatcher.plan(fixture.bytes, sites, "libdemo.so")
            }
            assertEquals(ValidationPhase.RESOLUTION, error.diagnostic.phase)
            assertEquals(DiagnosticCode.SYMBOL_NOT_FOUND, error.diagnostic.code)
            assertEquals("a", error.diagnostic.siteId)
        }

        val overlapA = fixture.symbolSite(id = "a")
        val overlapB = fixture.symbolSite(id = "b")
        for (sites in listOf(listOf(overlapA, overlapB), listOf(overlapB, overlapA))) {
            val error = assertThrows(PatchDiagnosticException::class.java) {
                ElfPatcher.plan(fixture.bytes, sites, "libdemo.so")
            }
            assertEquals(ValidationPhase.CONFLICTS, error.diagnostic.phase)
            assertEquals(DiagnosticCode.OVERLAP_CONFLICT, error.diagnostic.code)
            assertEquals("a", error.diagnostic.siteId)
            assertEquals("overlapping ELF writes", error.diagnostic.detail)
        }

        val symbol = fixture.symbolSite(id = "symbol-site")
        val pinned = ElfSiteSpec("pinned", fixture.functionOffset.toLong(), "55", "c3")
        val forward = assertThrows(PatchDiagnosticException::class.java) {
            ElfPatcher.plan(fixture.bytes, listOf(symbol, pinned), "libdemo.so")
        }
        val reversed = assertThrows(PatchDiagnosticException::class.java) {
            ElfPatcher.plan(fixture.bytes, listOf(pinned, symbol), "libdemo.so")
        }
        assertEquals(forward.diagnostic, reversed.diagnostic)
        assertEquals(ValidationPhase.CONFLICTS, forward.diagnostic.phase)
        assertEquals(DiagnosticCode.OVERLAP_CONFLICT, forward.diagnostic.code)
        assertEquals("overlapping ELF writes", forward.diagnostic.detail)
    }

    @Test
    fun `reversed failing pinned sites yield identical diagnostics`() {
        val fixture = nativeElfFixture(NativeElfAbi.X86_64)
        val mismatch = ElfSiteSpec("mismatch", fixture.functionOffset + 1L, "aa", "bb")
        val invalidReplacement = ElfSiteSpec("invalid", fixture.functionOffset + 2L, "aabb", "ccddee")
        fun reject(sites: List<ElfSiteSpec>): PatchDiagnosticException =
            assertThrows(PatchDiagnosticException::class.java) {
                ElfPatcher.plan(fixture.bytes, sites, "libdemo.so")
            }

        val forward = reject(listOf(mismatch, invalidReplacement))
        val reversed = reject(listOf(invalidReplacement, mismatch))
        assertEquals(forward.diagnostic, reversed.diagnostic)
        assertEquals(ValidationPhase.RESOLUTION, forward.diagnostic.phase)
        assertEquals(DiagnosticCode.ORIGINAL_MISMATCH, forward.diagnostic.code)
        assertEquals("ELF original bytes mismatch", forward.diagnostic.detail)
        assertEquals(null, forward.diagnostic.siteId)
    }

    private fun assertSymbolReject(
        fixture: SymbolicElfFixture,
        site: ElfSymbolSiteSpec,
        code: DiagnosticCode,
        phase: ValidationPhase = ValidationPhase.RESOLUTION,
        detail: String? = null,
    ): PatchDiagnosticException {
        val error = assertThrows(PatchDiagnosticException::class.java) {
            ElfPatcher.plan(fixture.bytes, listOf(site), "libdemo.so")
        }
        assertEquals(phase, error.diagnostic.phase)
        assertEquals(code, error.diagnostic.code)
        assertEquals(site.id, error.diagnostic.siteId)
        assertEquals(detail, error.diagnostic.detail)
        return error
    }

    private fun assertStructuralSymbolReject(fixture: SymbolicElfFixture, detail: String) {
        val error = assertThrows(PatchDiagnosticException::class.java) {
            ElfPatcher.plan(fixture.bytes, listOf(fixture.symbolSite()), "libdemo.so")
        }
        assertEquals(ValidationPhase.STRUCTURAL_DECODING, error.diagnostic.phase)
        assertEquals(DiagnosticCode.INVALID_ARTIFACT, error.diagnostic.code)
        assertEquals("libdemo.so", error.diagnostic.node)
        assertEquals(null, error.diagnostic.siteId)
        assertEquals(detail, error.diagnostic.detail)
    }

    private fun assertElfPatch(fixture: ElfFixture) {
        assertElfPatch(fixture.bytes, fixture.site, fixture.correctionOffset)
    }

    private fun assertElfPatch(input: ByteArray, site: ElfSiteSpec, correctionOffset: Int): ByteArray {
        val output = ElfPatcher.patch(input, listOf(site), "libdemo.so")
        val siteOffset = site.offset.toInt()
        val replacement = byteArrayOf(0x01, 0x02, 0x03, 0x04)
        for (index in replacement.indices) {
            assertEquals(replacement[index], output[siteOffset + index], "site byte $index")
        }
        assertEquals(crc32(input), crc32(output), "whole-file CRC32")

        val allowed = (siteOffset until siteOffset + 4).toSet() +
            (correctionOffset until correctionOffset + 4).toSet()
        val changed = input.indices.filter { input[it] != output[it] }
        assertTrue(changed.isNotEmpty(), "patch must change site bytes")
        assertTrue(
            changed.all { it in allowed },
            "unexpected modified offsets: ${changed.filter { it !in allowed }}",
        )
        assertTrue(
            changed.any { it in correctionOffset until correctionOffset + 4 },
            "expected CRC correction slot at 0x${correctionOffset.toString(16)} to change",
        )
        return output
    }

    private fun rejectElf(
        phase: ValidationPhase,
        code: DiagnosticCode,
        input: ByteArray,
        sites: List<ElfSiteSpec>,
    ): PatchDiagnosticException {
        val error = assertThrows(PatchDiagnosticException::class.java) {
            ElfPatcher.patch(input, sites, "libdemo.so")
        }
        assertEquals(phase, error.diagnostic.phase)
        assertEquals(code, error.diagnostic.code)
        return error
    }

    private fun crc32(data: ByteArray): Long = CRC32().apply { update(data) }.value

    private fun sectionBase(fixture: ElfFixture, index: Int): Int =
        fixture.sectionTableOffset + index * fixture.sectionHeaderSize

    private fun writeProgramRange(
        data: ByteArray,
        programHeader: Int,
        type: Int,
        offset: Int,
        size: Int,
    ) {
        writeU32(data, programHeader, type.toLong())
        writeU64(data, programHeader + 8, offset.toLong())
        writeU64(data, programHeader + 32, size.toLong())
    }

    private data class ElfFixture(
        val bytes: ByteArray,
        val site: ElfSiteSpec,
        val correctionOffset: Int,
        val commentOffset: Int,
        val namesOffset: Int,
        val sectionTableOffset: Int,
        val headerSize: Int,
        val sectionHeaderSize: Int,
    )

    private fun buildElf(wide: Boolean, withProgramHeader: Boolean = false): ElfFixture {
        val headerSize = if (wide) 64 else 52
        val programHeaderSize = if (wide) 56 else 32
        val sectionHeaderSize = if (wide) 64 else 40
        val sectionHeaderCount = 4
        val textOffset = headerSize + if (withProgramHeader) programHeaderSize else 0
        val textSize = 16
        val commentOffset = textOffset + textSize
        val commentSize = 16
        val names = byteArrayOf(0) +
            ".text".toByteArray(Charsets.US_ASCII) + byteArrayOf(0) +
            ".comment".toByteArray(Charsets.US_ASCII) + byteArrayOf(0) +
            ".shstrtab".toByteArray(Charsets.US_ASCII) + byteArrayOf(0)
        val namesOffset = commentOffset + commentSize
        val sectionTableOffset = namesOffset + names.size
        val bytes = ByteArray(sectionTableOffset + sectionHeaderSize * sectionHeaderCount)

        bytes[0] = 0x7f
        bytes[1] = 'E'.code.toByte()
        bytes[2] = 'L'.code.toByte()
        bytes[3] = 'F'.code.toByte()
        bytes[4] = if (wide) 2 else 1
        bytes[5] = 1
        bytes[6] = 1

        if (wide) {
            writeU32(bytes, 40, sectionTableOffset.toLong())
            writeU16(bytes, 52, 64)
            writeU16(bytes, 54, 0)
            writeU16(bytes, 56, 0)
            writeU16(bytes, 58, 64)
            writeU16(bytes, 60, sectionHeaderCount)
            writeU16(bytes, 62, 3)
        } else {
            writeU32(bytes, 32, sectionTableOffset.toLong())
            writeU16(bytes, 40, 52)
            writeU16(bytes, 42, 0)
            writeU16(bytes, 44, 0)
            writeU16(bytes, 46, 40)
            writeU16(bytes, 48, sectionHeaderCount)
            writeU16(bytes, 50, 3)
        }

        if (withProgramHeader) {
            writeU32(bytes, headerSize, 1)
            if (wide) {
                writeU64(bytes, 32, headerSize.toLong())
                writeU16(bytes, 54, programHeaderSize)
                writeU16(bytes, 56, 1)
                writeU64(bytes, headerSize + 8, textOffset.toLong())
                writeU64(bytes, headerSize + 32, textSize.toLong())
                writeU64(bytes, headerSize + 40, textSize.toLong())
            } else {
                writeU32(bytes, 28, headerSize.toLong())
                writeU16(bytes, 42, programHeaderSize)
                writeU16(bytes, 44, 1)
                writeU32(bytes, headerSize + 4, textOffset.toLong())
                writeU32(bytes, headerSize + 16, textSize.toLong())
                writeU32(bytes, headerSize + 20, textSize.toLong())
            }
        }

        for (index in 0 until textSize) {
            bytes[textOffset + index] = (0x10 + index).toByte()
        }
        bytes[textOffset + 4] = 0xaa.toByte()
        bytes[textOffset + 5] = 0xbb.toByte()
        bytes[textOffset + 6] = 0xcc.toByte()
        bytes[textOffset + 7] = 0xdd.toByte()
        for (index in 0 until commentSize) {
            bytes[commentOffset + index] = ('A'.code + index).toByte()
        }
        System.arraycopy(names, 0, bytes, namesOffset, names.size)

        writeSection(
            bytes = bytes,
            base = sectionTableOffset + sectionHeaderSize,
            wide = wide,
            nameOffset = 1,
            type = 1,
            flags = 2,
            offset = textOffset,
            size = textSize,
        )
        writeSection(
            bytes = bytes,
            base = sectionTableOffset + sectionHeaderSize * 2,
            wide = wide,
            nameOffset = 7,
            type = 1,
            flags = 0,
            offset = commentOffset,
            size = commentSize,
        )
        writeSection(
            bytes = bytes,
            base = sectionTableOffset + sectionHeaderSize * 3,
            wide = wide,
            nameOffset = 16,
            type = 3,
            flags = 0,
            offset = namesOffset,
            size = names.size,
        )

        return ElfFixture(
            bytes = bytes,
            site = ElfSiteSpec(
                symbol = "demo",
                offset = (textOffset + 4).toLong(),
                originalHex = "aabbccdd",
                replacementHex = "01020304",
            ),
            correctionOffset = commentOffset + 8,
            commentOffset = commentOffset,
            namesOffset = namesOffset,
            sectionTableOffset = sectionTableOffset,
            headerSize = headerSize,
            sectionHeaderSize = sectionHeaderSize,
        )
    }

    private fun writeSection(
        bytes: ByteArray,
        base: Int,
        wide: Boolean,
        nameOffset: Int,
        type: Int,
        flags: Long,
        offset: Int,
        size: Int,
    ) {
        writeU32(bytes, base, nameOffset.toLong())
        writeU32(bytes, base + 4, type.toLong())
        if (wide) {
            writeU64(bytes, base + 8, flags)
            writeU64(bytes, base + 24, offset.toLong())
            writeU64(bytes, base + 32, size.toLong())
        } else {
            writeU32(bytes, base + 8, flags)
            writeU32(bytes, base + 16, offset.toLong())
            writeU32(bytes, base + 20, size.toLong())
        }
    }

    private fun writeU16(data: ByteArray, offset: Int, value: Int) {
        data[offset] = (value and 0xff).toByte()
        data[offset + 1] = ((value ushr 8) and 0xff).toByte()
    }

    private fun writeU32(data: ByteArray, offset: Int, value: Long) {
        data[offset] = (value and 0xffL).toByte()
        data[offset + 1] = ((value ushr 8) and 0xffL).toByte()
        data[offset + 2] = ((value ushr 16) and 0xffL).toByte()
        data[offset + 3] = ((value ushr 24) and 0xffL).toByte()
    }

    private fun writeU64(data: ByteArray, offset: Int, value: Long) {
        writeU32(data, offset, value)
        writeU32(data, offset + 4, value ushr 32)
    }
}

internal enum class NativeElfAbi(
    val machine: Int,
    val wide: Boolean,
    val originalHex: String,
    val replacementHex: String,
    val thumb: Boolean,
) {
    AARCH64(183, true, "ff4305d1", "c0035fd6", false),
    ARM32(40, false, "f0b5", "7047", true),
    X86(3, false, "55", "c3", false),
    X86_64(62, true, "55", "c3", false),
}

internal data class SymbolicElfSymbol(
    val name: String,
    val value: Long,
    val size: Long,
    val bind: Int = 1,
    val type: Int = 2,
    val visibility: Int = 0,
    val shndx: Int = 1,
)

internal const val SYMBOLIC_ELF_TARGET_SYMBOL = "Java_com_skhy_common_util_Y_cs"
internal const val SYMBOLIC_ELF_TEXT_SECTION = 1
internal const val SYMBOLIC_ELF_DYNSYM_SECTION = 2
internal const val SYMBOLIC_ELF_DYNSTR_SECTION = 3
internal const val SYMBOLIC_ELF_COMMENT_SECTION = 4
internal const val SYMBOLIC_ELF_SHSTRTAB_SECTION = 5
internal const val ELF_TEXT_VADDR = 0x10000L

internal data class SymbolicElfFixture(
    val bytes: ByteArray,
    val abi: NativeElfAbi,
    val headerSize: Int,
    val programHeaderSize: Int,
    val programHeaderCount: Int,
    val programTableOffset: Int,
    val sectionTableOffset: Int,
    val sectionHeaderSize: Int,
    val textOffset: Int,
    val textSize: Int,
    val textVaddr: Long,
    val functionOffsetInText: Int,
    val functionOffset: Int,
    val functionValue: Long,
    val dynsymOffset: Int,
    val dynsymSize: Int,
    val dynsymEntrySize: Int,
    val dynstrOffset: Int,
    val dynstrSize: Int,
    val commentOffset: Int,
    val namesOffset: Int,
    val namesSize: Int,
    val symbolCount: Int,
    val targetSymbolIndex: Int,
) {
    val wide: Boolean get() = abi.wide

    fun sectionBase(index: Int): Int = sectionTableOffset + index * sectionHeaderSize

    fun programBase(index: Int): Int = programTableOffset + index * programHeaderSize

    fun symbolBase(index: Int): Int = dynsymOffset + index * dynsymEntrySize

    fun setSection(
        index: Int,
        type: Int? = null,
        flags: Long? = null,
        addr: Long? = null,
        offset: Long? = null,
        size: Long? = null,
        link: Int? = null,
        entrySize: Long? = null,
    ) {
        val base = sectionBase(index)
        if (type != null) writeElfU32(bytes, base + 4, type.toLong())
        if (wide) {
            if (flags != null) writeElfU64(bytes, base + 8, flags)
            if (addr != null) writeElfU64(bytes, base + 16, addr)
            if (offset != null) writeElfU64(bytes, base + 24, offset)
            if (size != null) writeElfU64(bytes, base + 32, size)
            if (link != null) writeElfU32(bytes, base + 40, link.toLong())
            if (entrySize != null) writeElfU64(bytes, base + 56, entrySize)
        } else {
            if (flags != null) writeElfU32(bytes, base + 8, flags)
            if (addr != null) writeElfU32(bytes, base + 12, addr)
            if (offset != null) writeElfU32(bytes, base + 16, offset)
            if (size != null) writeElfU32(bytes, base + 20, size)
            if (link != null) writeElfU32(bytes, base + 24, link.toLong())
            if (entrySize != null) writeElfU32(bytes, base + 36, entrySize)
        }
    }

    fun setProgram(
        index: Int = 0,
        type: Int? = null,
        flags: Int? = null,
        offset: Long? = null,
        vaddr: Long? = null,
        filesz: Long? = null,
        memsz: Long? = null,
    ) {
        val base = programBase(index)
        if (type != null) writeElfU32(bytes, base, type.toLong())
        if (wide) {
            if (flags != null) writeElfU32(bytes, base + 4, flags.toLong())
            if (offset != null) writeElfU64(bytes, base + 8, offset)
            if (vaddr != null) writeElfU64(bytes, base + 16, vaddr)
            if (filesz != null) writeElfU64(bytes, base + 32, filesz)
            if (memsz != null) writeElfU64(bytes, base + 40, memsz)
        } else {
            if (offset != null) writeElfU32(bytes, base + 4, offset)
            if (vaddr != null) writeElfU32(bytes, base + 8, vaddr)
            if (filesz != null) writeElfU32(bytes, base + 16, filesz)
            if (memsz != null) writeElfU32(bytes, base + 20, memsz)
            if (flags != null) writeElfU32(bytes, base + 24, flags.toLong())
        }
    }

    fun setSymbol(
        index: Int,
        nameOffset: Long? = null,
        value: Long? = null,
        size: Long? = null,
        bind: Int? = null,
        type: Int? = null,
        visibility: Int? = null,
        shndx: Int? = null,
    ) {
        val base = symbolBase(index)
        if (nameOffset != null) writeElfU32(bytes, base, nameOffset)
        val infoOffset: Int
        val otherOffset: Int
        if (wide) {
            infoOffset = base + 4
            otherOffset = base + 5
            if (shndx != null) writeElfU16(bytes, base + 6, shndx)
            if (value != null) writeElfU64(bytes, base + 8, value)
            if (size != null) writeElfU64(bytes, base + 16, size)
        } else {
            if (value != null) writeElfU32(bytes, base + 4, value)
            if (size != null) writeElfU32(bytes, base + 8, size)
            infoOffset = base + 12
            otherOffset = base + 13
            if (shndx != null) writeElfU16(bytes, base + 14, shndx)
        }
        if (bind != null || type != null) {
            val currentInfo = readElfU8(bytes, infoOffset)
            val currentBind = currentInfo ushr 4
            val currentType = currentInfo and 0xf
            writeElfU8(bytes, infoOffset, ((bind ?: currentBind) shl 4) or (type ?: currentType))
        }
        if (visibility != null) writeElfU8(bytes, otherOffset, visibility)
    }
}

internal fun buildSymbolicElf(
    abi: NativeElfAbi,
    symbols: List<SymbolicElfSymbol>,
    functionOffsetInText: Int = 0,
    textSize: Int = 64,
    textVaddr: Long = ELF_TEXT_VADDR,
    trailingBytes: Int = 0,
    functionBytes: ByteArray = ByteArray(0),
    programHeaderCount: Int = 1,
    stubSectionNames: Boolean = false,
): SymbolicElfFixture {
    require(symbols.isNotEmpty())
    require(functionOffsetInText >= 0 && functionOffsetInText + functionBytes.size <= textSize)
    val wide = abi.wide
    val headerSize = if (wide) 64 else 52
    val programHeaderSize = if (wide) 56 else 32
    val sectionHeaderSize = if (wide) 64 else 40
    val symbolEntrySize = if (wide) 24 else 16
    val sectionCount = 6
    val programTableOffset = headerSize
    val textOffset = headerSize + programHeaderCount * programHeaderSize
    require(textOffset % 4 == 0) { "fixture text offset must be 4-byte aligned" }

    val dynstr = java.io.ByteArrayOutputStream()
    dynstr.write(0)
    val nameOffsets = HashMap<String, Int>()
    fun strOffset(name: String): Int {
        nameOffsets[name]?.let { return it }
        val offset = dynstr.size()
        dynstr.write(name.toByteArray(Charsets.US_ASCII))
        dynstr.write(0)
        nameOffsets[name] = offset
        return offset
    }
    val symbolNameOffsets = symbols.map { strOffset(it.name) }
    val dynstrBytes = dynstr.toByteArray()
    val dynstrOffset = textOffset + textSize
    var dynsymOffset = dynstrOffset + dynstrBytes.size
    if (dynsymOffset % 8 != 0) dynsymOffset += 8 - dynsymOffset % 8
    val dynsymSize = (symbols.size + 1) * symbolEntrySize
    val commentOffset = dynsymOffset + dynsymSize
    val commentSize = 16
    val namesBytes: ByteArray
    val sectionNameOffsets: List<Int>
    if (stubSectionNames) {
        namesBytes = byteArrayOf(0)
        sectionNameOffsets = List(5) { 1 }
    } else {
        val builder = StringBuilder("\u0000")
        sectionNameOffsets = listOf(".text", ".dynsym", ".dynstr", ".comment", ".shstrtab").map { name ->
            val offset = builder.length
            builder.append(name).append('\u0000')
            offset
        }
        namesBytes = builder.toString().toByteArray(Charsets.US_ASCII)
    }
    val namesOffset = commentOffset + commentSize
    val sectionTableOffset = namesOffset + namesBytes.size
    val bytes = ByteArray(sectionTableOffset + sectionCount * sectionHeaderSize + trailingBytes)

    bytes[0] = 0x7f
    bytes[1] = 'E'.code.toByte()
    bytes[2] = 'L'.code.toByte()
    bytes[3] = 'F'.code.toByte()
    bytes[4] = if (wide) 2 else 1
    bytes[5] = 1
    bytes[6] = 1
    writeElfU16(bytes, 16, 3)
    writeElfU16(bytes, 18, abi.machine)
    writeElfU32(bytes, 20, 1)
    if (wide) {
        writeElfU32(bytes, 48, 0)
        writeElfU16(bytes, 52, headerSize)
        writeElfU16(bytes, 54, programHeaderSize)
        writeElfU16(bytes, 56, programHeaderCount)
        writeElfU16(bytes, 58, sectionHeaderSize)
        writeElfU16(bytes, 60, sectionCount)
        writeElfU16(bytes, 62, SYMBOLIC_ELF_SHSTRTAB_SECTION)
        writeElfU64(bytes, 32, programTableOffset.toLong())
        writeElfU64(bytes, 40, sectionTableOffset.toLong())
    } else {
        writeElfU32(bytes, 36, 0)
        writeElfU16(bytes, 40, headerSize)
        writeElfU16(bytes, 42, programHeaderSize)
        writeElfU16(bytes, 44, programHeaderCount)
        writeElfU16(bytes, 46, sectionHeaderSize)
        writeElfU16(bytes, 48, sectionCount)
        writeElfU16(bytes, 50, SYMBOLIC_ELF_SHSTRTAB_SECTION)
        writeElfU32(bytes, 28, programTableOffset.toLong())
        writeElfU32(bytes, 32, sectionTableOffset.toLong())
    }

    for (index in 0 until programHeaderCount) {
        val base = programTableOffset + index * programHeaderSize
        writeElfU32(bytes, base, 1)
        if (wide) {
            writeElfU32(bytes, base + 4, 5)
            writeElfU64(bytes, base + 8, textOffset.toLong())
            writeElfU64(bytes, base + 16, textVaddr)
            writeElfU64(bytes, base + 24, textVaddr)
            writeElfU64(bytes, base + 32, textSize.toLong())
            writeElfU64(bytes, base + 40, textSize.toLong())
            writeElfU64(bytes, base + 48, 0x1000L)
        } else {
            writeElfU32(bytes, base + 4, textOffset.toLong())
            writeElfU32(bytes, base + 8, textVaddr)
            writeElfU32(bytes, base + 12, textVaddr)
            writeElfU32(bytes, base + 16, textSize.toLong())
            writeElfU32(bytes, base + 20, textSize.toLong())
            writeElfU32(bytes, base + 24, 5)
            writeElfU32(bytes, base + 28, 0x1000L)
        }
    }

    fun writeSectionHeader(
        index: Int,
        nameOffset: Int,
        type: Int,
        flags: Long,
        addr: Long,
        offset: Int,
        size: Int,
        link: Int = 0,
        entrySize: Long = 0,
    ) {
        val base = sectionTableOffset + index * sectionHeaderSize
        writeElfU32(bytes, base, nameOffset.toLong())
        writeElfU32(bytes, base + 4, type.toLong())
        if (wide) {
            writeElfU64(bytes, base + 8, flags)
            writeElfU64(bytes, base + 16, addr)
            writeElfU64(bytes, base + 24, offset.toLong())
            writeElfU64(bytes, base + 32, size.toLong())
            writeElfU32(bytes, base + 40, link.toLong())
            writeElfU64(bytes, base + 56, entrySize)
        } else {
            writeElfU32(bytes, base + 8, flags)
            writeElfU32(bytes, base + 12, addr)
            writeElfU32(bytes, base + 16, offset.toLong())
            writeElfU32(bytes, base + 20, size.toLong())
            writeElfU32(bytes, base + 24, link.toLong())
            writeElfU32(bytes, base + 36, entrySize)
        }
    }

    writeSectionHeader(
        index = SYMBOLIC_ELF_TEXT_SECTION, nameOffset = sectionNameOffsets[0], type = 1, flags = 6,
        addr = textVaddr, offset = textOffset, size = textSize,
    )
    writeSectionHeader(
        index = SYMBOLIC_ELF_DYNSYM_SECTION, nameOffset = sectionNameOffsets[1], type = 11, flags = 2,
        addr = 0, offset = dynsymOffset, size = dynsymSize, link = SYMBOLIC_ELF_DYNSTR_SECTION,
        entrySize = symbolEntrySize.toLong(),
    )
    writeSectionHeader(
        index = SYMBOLIC_ELF_DYNSTR_SECTION, nameOffset = sectionNameOffsets[2], type = 3, flags = 2,
        addr = 0, offset = dynstrOffset, size = dynstrBytes.size,
    )
    writeSectionHeader(
        index = SYMBOLIC_ELF_COMMENT_SECTION, nameOffset = sectionNameOffsets[3], type = 1, flags = 0,
        addr = 0, offset = commentOffset, size = commentSize,
    )
    writeSectionHeader(
        index = SYMBOLIC_ELF_SHSTRTAB_SECTION, nameOffset = sectionNameOffsets[4], type = 3, flags = 0,
        addr = 0, offset = namesOffset, size = namesBytes.size,
    )

    functionBytes.copyInto(bytes, textOffset + functionOffsetInText)
    dynstrBytes.copyInto(bytes, dynstrOffset)
    symbols.forEachIndexed { index, symbol ->
        val base = dynsymOffset + (index + 1) * symbolEntrySize
        writeElfU32(bytes, base, symbolNameOffsets[index].toLong())
        val info = ((symbol.bind and 0xf) shl 4) or (symbol.type and 0xf)
        if (wide) {
            writeElfU8(bytes, base + 4, info)
            writeElfU8(bytes, base + 5, symbol.visibility)
            writeElfU16(bytes, base + 6, symbol.shndx)
            writeElfU64(bytes, base + 8, symbol.value)
            writeElfU64(bytes, base + 16, symbol.size)
        } else {
            writeElfU32(bytes, base + 4, symbol.value)
            writeElfU32(bytes, base + 8, symbol.size)
            writeElfU8(bytes, base + 12, info)
            writeElfU8(bytes, base + 13, symbol.visibility)
            writeElfU16(bytes, base + 14, symbol.shndx)
        }
    }
    for (index in 0 until commentSize) {
        bytes[commentOffset + index] = ('A'.code + index).toByte()
    }
    namesBytes.copyInto(bytes, namesOffset)

    return SymbolicElfFixture(
        bytes = bytes,
        abi = abi,
        headerSize = headerSize,
        programHeaderSize = programHeaderSize,
        programHeaderCount = programHeaderCount,
        programTableOffset = programTableOffset,
        sectionTableOffset = sectionTableOffset,
        sectionHeaderSize = sectionHeaderSize,
        textOffset = textOffset,
        textSize = textSize,
        textVaddr = textVaddr,
        functionOffsetInText = functionOffsetInText,
        functionOffset = textOffset + functionOffsetInText,
        functionValue = symbols.first().value,
        dynsymOffset = dynsymOffset,
        dynsymSize = dynsymSize,
        dynsymEntrySize = symbolEntrySize,
        dynstrOffset = dynstrOffset,
        dynstrSize = dynstrBytes.size,
        commentOffset = commentOffset,
        namesOffset = namesOffset,
        namesSize = namesBytes.size,
        symbolCount = symbols.size + 1,
        targetSymbolIndex = 1,
    )
}

internal fun nativeElfFixture(
    abi: NativeElfAbi,
    functionOffsetInText: Int = 0,
    functionSize: Long = 16,
    textSize: Int = 64,
    textVaddr: Long = ELF_TEXT_VADDR,
    trailingBytes: Int = 0,
    stubSectionNames: Boolean = false,
    programHeaderCount: Int = 1,
    symbolName: String = SYMBOLIC_ELF_TARGET_SYMBOL,
    originalHex: String = abi.originalHex,
): SymbolicElfFixture {
    val value = textVaddr + functionOffsetInText + (if (abi.thumb) 1L else 0L)
    val symbol = SymbolicElfSymbol(symbolName, value, functionSize)
    return buildSymbolicElf(
        abi = abi,
        symbols = listOf(symbol),
        functionOffsetInText = functionOffsetInText,
        textSize = textSize,
        textVaddr = textVaddr,
        trailingBytes = trailingBytes,
        functionBytes = parseHex(originalHex),
        programHeaderCount = programHeaderCount,
        stubSectionNames = stubSectionNames,
    )
}

internal fun SymbolicElfFixture.symbolSite(
    id: String = "site",
    symbol: String = SYMBOLIC_ELF_TARGET_SYMBOL,
    originalHex: String = abi.originalHex,
    replacementHex: String = abi.replacementHex,
    form: String = "returnImmediate",
): ElfSymbolSiteSpec = ElfSymbolSiteSpec(id, symbol, originalHex, replacementHex, form)

internal fun SymbolicElfFixture.pinnedSite(
    symbol: String = "pinned",
    originalHex: String = abi.originalHex,
    replacementHex: String = abi.replacementHex,
): ElfSiteSpec = ElfSiteSpec(symbol, functionOffset.toLong(), originalHex, replacementHex)

internal fun writeElfU8(data: ByteArray, offset: Int, value: Int) {
    data[offset] = (value and 0xff).toByte()
}

internal fun readElfU8(data: ByteArray, offset: Int): Int = data[offset].toInt() and 0xff

internal fun writeElfU16(data: ByteArray, offset: Int, value: Int) {
    data[offset] = (value and 0xff).toByte()
    data[offset + 1] = ((value ushr 8) and 0xff).toByte()
}

internal fun writeElfU32(data: ByteArray, offset: Int, value: Long) {
    data[offset] = (value and 0xffL).toByte()
    data[offset + 1] = ((value ushr 8) and 0xffL).toByte()
    data[offset + 2] = ((value ushr 16) and 0xffL).toByte()
    data[offset + 3] = ((value ushr 24) and 0xffL).toByte()
}

internal fun writeElfU64(data: ByteArray, offset: Int, value: Long) {
    writeElfU32(data, offset, value)
    writeElfU32(data, offset + 4, value ushr 32)
}
