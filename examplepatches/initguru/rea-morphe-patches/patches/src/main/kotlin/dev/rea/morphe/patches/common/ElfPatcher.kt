package dev.rea.morphe.patches.common

import java.util.zip.CRC32

private const val CRC_SIZE = 4

internal sealed interface ElfSite

internal data class ElfSiteSpec(
    val symbol: String,
    val offset: Long,
    val originalHex: String,
    val replacementHex: String,
) : ElfSite

internal data class ElfSymbolSiteSpec(
    val id: String,
    val symbol: String,
    val originalHex: String,
    val replacementHex: String,
    val form: String,
) : ElfSite

internal data class NativeLibrarySpec(
    val entry: String,
    val sites: List<ElfSiteSpec>,
)

internal class ElfPlan internal constructor(
    private val snapshot: ByteArray,
    private val entryName: String,
    private val writes: List<PatchWrite>,
    private val reserved: List<PatchRange>,
    private val correctionOffset: Int,
) : PlannedPatch {
    override fun materialize(): ByteArray {
        val originalCrc = crc32(snapshot)
        val output = try {
            PatchPlan(snapshot, diagnosticId(entryName), writes.asSequence(), reserved).apply()
        } catch (error: PatchDiagnosticException) {
            throw error
        } catch (_: RuntimeException) {
            failElf(ValidationPhase.OUTPUT_VALIDATION, DiagnosticCode.INVALID_ARTIFACT, entryName,
                "ELF output validation failed")
        }
        restoreCrc32(output, correctionOffset, originalCrc, entryName)
        if (output.size != snapshot.size || crc32(output) != originalCrc) {
            failElf(ValidationPhase.OUTPUT_VALIDATION, DiagnosticCode.INVALID_ARTIFACT, entryName,
                "ELF output validation failed")
        }
        return output
    }
}

/**
 * Fail-closed native library byte patcher with 4-byte .comment CRC32 preservation.
 */
internal object ElfPatcher {
    private const val ELF_MAGIC_0 = 0x7f
    private const val ELF_CLASS_32 = 1
    private const val ELF_CLASS_64 = 2
    private const val ELF_DATA_LSB = 1
    private const val ELF_MACHINE_OFFSET = 18
    private const val EM_386 = 3
    private const val EM_ARM = 40
    private const val EM_X86_64 = 62
    private const val EM_AARCH64 = 183
    private const val SHN_UNDEF = 0
    private const val SHT_NULL = 0
    private const val SHT_SYMTAB = 2
    private const val SHT_STRTAB = 3
    private const val SHT_RELA = 4
    private const val SHT_DYNAMIC = 6
    private const val SHT_NOBITS = 8
    private const val SHT_REL = 9
    private const val SHT_DYNSYM = 11
    private const val SHT_RELR = 19
    private const val SHT_ANDROID_REL = 0x60000001
    private const val SHT_ANDROID_RELA = 0x60000002
    private const val SHT_ANDROID_RELR = 0x6fffff00
    private const val PT_NULL = 0
    private const val PT_LOAD = 1
    private const val PF_X = 1
    private const val SHF_ALLOC = 0x2L
    private const val SHF_EXECINSTR = 0x4L
    private const val STT_FUNC = 2
    private const val STB_GLOBAL = 1
    private const val STB_WEAK = 2
    private const val STV_DEFAULT = 0
    private const val STV_PROTECTED = 3
    private const val SYMBOL_BIND_SHIFT = 4
    private const val SYMBOL_TYPE_MASK = 0xf
    private const val SYMBOL_VISIBILITY_MASK = 0x3
    private const val RETURN_IMMEDIATE_FORM = "returnImmediate"
    private const val ELF64_SYMBOL_SIZE = 24
    private const val ELF32_SYMBOL_SIZE = 16
    private const val COMMENT_SECTION_NAME = ".comment"
    private const val COMMENT_OFFSET_IN_SECTION = 8
    private const val MIN_COMMENT_SIZE = 16
    private val PROTECTED_SECTION_TYPES = setOf(
        SHT_SYMTAB,
        SHT_STRTAB,
        SHT_RELA,
        SHT_DYNAMIC,
        SHT_REL,
        SHT_DYNSYM,
        SHT_RELR,
        SHT_ANDROID_REL,
        SHT_ANDROID_RELA,
        SHT_ANDROID_RELR,
    )

    private class ReturnImmediateRule(
        val original: ByteArray,
        val replacement: ByteArray,
        val alignment: Int,
        val thumbBit: Boolean,
    )

    private data class DynamicSymbol(
        val name: String,
        val info: Int,
        val other: Int,
        val shndx: Int,
        val value: Long,
        val size: Long,
    )

    private data class PlannedElfWrite(
        val range: PatchRange,
        val write: PatchWrite,
        val siteId: String?,
        val canonicalKey: String,
    )

    private class ResolutionFailure(val sortKey: String, val error: PatchDiagnosticException)

    private val returnImmediateRules: Map<Pair<Int, Boolean>, List<ReturnImmediateRule>> = mapOf(
        (EM_AARCH64 to true) to listOf(
            ReturnImmediateRule(hexBytes("ff4305d1"), hexBytes("c0035fd6"), alignment = 4, thumbBit = false),
            ReturnImmediateRule(hexBytes("fd7bbca9"), hexBytes("c0035fd6"), alignment = 4, thumbBit = false),
        ),
        (EM_ARM to false) to listOf(
            ReturnImmediateRule(hexBytes("f0b5"), hexBytes("7047"), alignment = 2, thumbBit = true),
        ),
        (EM_386 to false) to listOf(
            ReturnImmediateRule(hexBytes("55"), hexBytes("c3"), alignment = 1, thumbBit = false),
        ),
        (EM_X86_64 to true) to listOf(
            ReturnImmediateRule(hexBytes("55"), hexBytes("c3"), alignment = 1, thumbBit = false),
        ),
    )

    fun plan(data: ByteArray, sites: List<ElfSite>, entryName: String): ElfPlan {
        val snapshot = data.copyOf()
        val layout = readLayout(snapshot, entryName)
        val dynamicSymbols = if (sites.any { it is ElfSymbolSiteSpec }) {
            readDynamicSymbols(snapshot, layout, entryName)
        } else null
        val writes = planWrites(snapshot, layout, dynamicSymbols, sites, entryName)
        val correctionOffset = correctionOffset(snapshot, layout, writes, entryName)
        return ElfPlan(snapshot, entryName, writes, layout.metadata, correctionOffset)
    }

    fun patch(data: ByteArray, sites: List<ElfSiteSpec>, entryName: String): ByteArray =
        plan(data, sites, entryName).materialize()

    private fun isElf(data: ByteArray): Boolean =
        data.size >= 4 &&
            data[0].toInt() and 0xff == ELF_MAGIC_0 &&
            data[1] == 'E'.code.toByte() &&
            data[2] == 'L'.code.toByte() &&
            data[3] == 'F'.code.toByte()

    private data class Section(
        val nameOffset: Long,
        val type: Int,
        val flags: Long,
        val addr: Long,
        val offset: Long,
        val size: Long,
        val link: Int,
        val entrySize: Long,
        val fileRange: PatchRange?,
    )

    private data class Segment(
        val type: Int,
        val flags: Int,
        val offset: Long,
        val vaddr: Long,
        val filesz: Long,
        val memsz: Long,
        val fileRange: PatchRange,
    )

    private data class Layout(
        val machine: Int,
        val wide: Boolean,
        val metadata: List<PatchRange>,
        val segments: List<Segment>,
        val sections: List<Section>,
        val names: PatchRange,
    )

    private fun readLayout(data: ByteArray, entryName: String): Layout {
        fun invalidLayout(detail: String = "invalid ELF layout"): Nothing =
            failElf(ValidationPhase.STRUCTURAL_DECODING, DiagnosticCode.INVALID_ARTIFACT, entryName, detail)

        if (data.size < 4 || !isElf(data)) invalidLayout("invalid ELF header")
        if (data.size < 52) invalidLayout("invalid ELF header")
        if (data[5].toInt() and 0xff != ELF_DATA_LSB) invalidLayout()
        val elfClass = data[4].toInt() and 0xff
        if (elfClass != ELF_CLASS_32 && elfClass != ELF_CLASS_64) invalidLayout()
        val wide = elfClass == ELF_CLASS_64
        val headerSize = if (wide) 64 else 52
        if (data.size < headerSize) invalidLayout("invalid ELF header")
        if (readU16(data, if (wide) 52 else 40) != headerSize) invalidLayout()
        val machine = readU16(data, ELF_MACHINE_OFFSET)

        fun fileRange(offset: Long, size: Long): PatchRange {
            if (offset < 0L || size < 0L || offset > data.size.toLong() - size) invalidLayout()
            return PatchRange(offset.toInt(), (offset + size).toInt())
        }

        val programHeaderOffset = readUnsigned(data, if (wide) 32 else 28, wide)
        val sectionHeaderOffset = readUnsigned(data, if (wide) 40 else 32, wide)
        val programEntrySize = readU16(data, if (wide) 54 else 42)
        val programEntryCount = readU16(data, if (wide) 56 else 44)
        val sectionEntrySize = readU16(data, if (wide) 58 else 46)
        val sectionEntryCount = readU16(data, if (wide) 60 else 48)
        val sectionNameIndex = readU16(data, if (wide) 62 else 50)
        if (sectionEntryCount <= 0 || sectionHeaderOffset < headerSize.toLong()) invalidLayout()
        if (sectionEntrySize != (if (wide) 64 else 40)) invalidLayout()
        if (programEntrySize != (if (wide) 56 else 32) &&
            !(programEntryCount == 0 && programEntrySize == 0)
        ) invalidLayout()
        if (programEntryCount != 0 && programHeaderOffset < headerSize.toLong()) invalidLayout()
        if (sectionNameIndex >= sectionEntryCount) invalidLayout()
        val sectionTable = fileRange(
            sectionHeaderOffset, sectionEntryCount.toLong() * sectionEntrySize,
        )
        val programTable = fileRange(
            programHeaderOffset, programEntryCount.toLong() * programEntrySize,
        )

        val metadata = arrayListOf(PatchRange(0, headerSize), programTable, sectionTable)
        val sections = List(sectionEntryCount) { index ->
            val base = sectionTable.start + index * sectionEntrySize
            val rawNameOffset = readU32(data, base)
            val type = readU32(data, base + 4).toInt()
            val flags = readUnsigned(data, base + 8, wide)
            val addr = readUnsigned(data, base + (if (wide) 16 else 12), wide)
            val offset = readUnsigned(data, base + (if (wide) 24 else 16), wide)
            val size = readUnsigned(data, base + (if (wide) 32 else 20), wide)
            val link = readU32(data, base + (if (wide) 40 else 24)).toInt()
            val entrySize = readUnsigned(data, base + (if (wide) 56 else 36), wide)
            when (type) {
                SHT_NULL -> Section(
                    nameOffset = 0L, type = type, flags = flags, addr = addr, offset = offset,
                    size = size, link = link, entrySize = entrySize, fileRange = null,
                )
                SHT_NOBITS -> Section(
                    nameOffset = rawNameOffset, type = type, flags = flags, addr = addr, offset = offset,
                    size = size, link = link, entrySize = entrySize, fileRange = null,
                )
                else -> {
                    val range = fileRange(offset, size)
                    if (type in PROTECTED_SECTION_TYPES) metadata += range
                    Section(
                        nameOffset = rawNameOffset, type = type, flags = flags, addr = addr, offset = offset,
                        size = size, link = link, entrySize = entrySize, fileRange = range,
                    )
                }
            }
        }
        val names = if (sectionNameIndex == SHN_UNDEF) {
            PatchRange(0, 0)
        } else {
            val nameSection = sections[sectionNameIndex]
            val nameRange = nameSection.fileRange
            if (nameSection.type != SHT_STRTAB || nameRange == null) invalidLayout()
            nameRange
        }
        metadata += names

        val segments = ArrayList<Segment>()
        for (index in 0 until programEntryCount) {
            val base = programTable.start + index * programEntrySize
            val type = readU32(data, base).toInt()
            if (type == PT_NULL) continue
            val flags = readU32(data, base + (if (wide) 4 else 24)).toInt()
            val offset = readUnsigned(data, base + (if (wide) 8 else 4), wide)
            val vaddr = readUnsigned(data, base + (if (wide) 16 else 8), wide)
            val filesz = readUnsigned(data, base + (if (wide) 32 else 16), wide)
            val memsz = readUnsigned(data, base + (if (wide) 40 else 20), wide)
            val range = fileRange(offset, filesz)
            segments += Segment(
                type = type, flags = flags, offset = offset, vaddr = vaddr,
                filesz = filesz, memsz = memsz, fileRange = range,
            )
        }
        return Layout(machine, wide, metadata, segments, sections, names)
    }

    private fun readDynamicSymbols(data: ByteArray, layout: Layout, entryName: String): List<DynamicSymbol> {
        fun invalidSymbols(detail: String = "dynamic symbol table"): Nothing =
            failElf(ValidationPhase.STRUCTURAL_DECODING, DiagnosticCode.INVALID_ARTIFACT, entryName, detail)

        val dynsymSections = layout.sections.filter { it.type == SHT_DYNSYM }
        if (dynsymSections.size != 1) invalidSymbols()
        val dynsym = dynsymSections.single()
        val expectedEntrySize = if (layout.wide) ELF64_SYMBOL_SIZE else ELF32_SYMBOL_SIZE
        if (dynsym.entrySize != expectedEntrySize.toLong()) invalidSymbols()
        val dynsymRange = dynsym.fileRange ?: invalidSymbols()
        val dynsymSize = dynsymRange.endExclusive - dynsymRange.start
        if (dynsymSize % expectedEntrySize != 0) invalidSymbols()
        if (dynsym.link !in layout.sections.indices) invalidSymbols("dynamic string table")
        val strtab = layout.sections[dynsym.link]
        if (strtab.type != SHT_STRTAB) invalidSymbols("dynamic string table")
        val strtabRange = strtab.fileRange ?: invalidSymbols("dynamic string table")
        val strtabSize = strtabRange.endExclusive - strtabRange.start

        val count = dynsymSize / expectedEntrySize
        val symbols = ArrayList<DynamicSymbol>(count)
        for (index in 0 until count) {
            val base = dynsymRange.start + index * expectedEntrySize
            val nameOffset: Long
            val info: Int
            val other: Int
            val shndx: Int
            val value: Long
            val size: Long
            if (layout.wide) {
                nameOffset = readU32(data, base)
                info = readU8(data, base + 4)
                other = readU8(data, base + 5)
                shndx = readU16(data, base + 6)
                value = readU64(data, base + 8)
                size = readU64(data, base + 16)
            } else {
                nameOffset = readU32(data, base)
                value = readU32(data, base + 4)
                size = readU32(data, base + 8)
                info = readU8(data, base + 12)
                other = readU8(data, base + 13)
                shndx = readU16(data, base + 14)
            }
            if (nameOffset < 0L || nameOffset >= strtabSize.toLong()) invalidSymbols("dynamic string table")
            val nameStart = strtabRange.start + nameOffset.toInt()
            var nameEnd = nameStart
            while (nameEnd < strtabRange.endExclusive && data[nameEnd] != 0.toByte()) nameEnd++
            if (nameEnd >= strtabRange.endExclusive) invalidSymbols("dynamic string table")
            val name = String(data, nameStart, nameEnd - nameStart, Charsets.US_ASCII)
            symbols += DynamicSymbol(name, info, other, shndx, value, size)
        }
        return symbols
    }

    private fun planWrites(
        data: ByteArray,
        layout: Layout,
        dynamicSymbols: List<DynamicSymbol>?,
        sites: List<ElfSite>,
        entryName: String,
    ): List<PatchWrite> {
        val pinnedSites = sites.filterIsInstance<ElfSiteSpec>()
            .sortedWith(compareBy<ElfSiteSpec> { it.offset }
                .thenBy { it.symbol }.thenBy { it.originalHex }.thenBy { it.replacementHex })
        val symbolSites = sites.filterIsInstance<ElfSymbolSiteSpec>()
            .sortedWith(compareBy<ElfSymbolSiteSpec> { it.id }.thenBy { it.toString() })
        val resolutionFailures = ArrayList<ResolutionFailure>()
        val candidates = ArrayList<PlannedElfWrite>(sites.size)

        for (site in pinnedSites) {
            try {
                candidates += planPinnedSite(data, site, entryName)
            } catch (error: PatchDiagnosticException) {
                if (error.diagnostic.phase != ValidationPhase.RESOLUTION) throw error
                resolutionFailures += ResolutionFailure(canonicalPinnedKey(site), error)
            }
        }
        for (site in symbolSites) {
            try {
                candidates += planSymbolSite(data, layout, dynamicSymbols.orEmpty(), site, entryName)
            } catch (error: PatchDiagnosticException) {
                if (error.diagnostic.phase != ValidationPhase.RESOLUTION) throw error
                resolutionFailures += ResolutionFailure(site.id, error)
            }
        }
        if (resolutionFailures.isNotEmpty()) {
            var selected = resolutionFailures.first()
            for (failure in resolutionFailures.drop(1)) {
                if (failure.sortKey < selected.sortKey) selected = failure
            }
            throw selected.error
        }

        val ordered = candidates.sortedWith(compareBy<PlannedElfWrite> { it.range.start }
            .thenBy { it.range.endExclusive }.thenBy { it.canonicalKey })
        val metadataConflicts = ordered.filter { candidate -> layout.metadata.any(candidate.range::intersects) }
        if (metadataConflicts.isNotEmpty()) {
            val conflict = canonicalConflict(metadataConflicts)
            failElf(ValidationPhase.CONFLICTS, DiagnosticCode.OVERLAP_CONFLICT, entryName,
                "ELF write intersects reserved bytes", siteId = conflict.siteId)
        }
        val overlapConflicts = ArrayList<PlannedElfWrite>()
        for (index in ordered.indices) {
            val current = ordered[index]
            for (next in index + 1 until ordered.size) {
                val other = ordered[next]
                if (other.range.start >= current.range.endExclusive) break
                if (current.range.intersects(other.range)) {
                    overlapConflicts += current
                    overlapConflicts += other
                }
            }
        }
        if (overlapConflicts.isNotEmpty()) {
            val conflict = canonicalConflict(overlapConflicts)
            failElf(ValidationPhase.CONFLICTS, DiagnosticCode.OVERLAP_CONFLICT, entryName,
                "overlapping ELF writes", siteId = conflict.siteId)
        }
        return ordered.map { it.write }
    }

    private fun canonicalConflict(conflicts: List<PlannedElfWrite>): PlannedElfWrite {
        var selected = conflicts.first()
        for (conflict in conflicts.drop(1)) {
            if (compareValuesBy(conflict, selected, { it.canonicalKey }, { it.range.start }) < 0) {
                selected = conflict
            }
        }
        return selected
    }

    private fun planPinnedSite(
        data: ByteArray,
        site: ElfSiteSpec,
        entryName: String,
    ): PlannedElfWrite {
        val original = parseHex(site.originalHex, entryName, "originalHex")
        val replacement = parseHex(site.replacementHex, entryName, "replacementHex")
        if (original.isEmpty() || original.size != replacement.size) {
            failElf(ValidationPhase.RESOLUTION, DiagnosticCode.INVALID_VALUE, entryName, "replacementHex")
        }
        if (site.offset < 0L || site.offset > data.size.toLong() - original.size.toLong()) {
            failElf(ValidationPhase.RESOLUTION, DiagnosticCode.INVALID_VALUE, entryName, "ELF site offset")
        }
        val offset = site.offset.toInt()
        if (original.indices.any { data[offset + it] != original[it] }) {
            failElf(ValidationPhase.RESOLUTION, DiagnosticCode.ORIGINAL_MISMATCH, entryName,
                "ELF original bytes mismatch")
        }
        val range = PatchRange(offset, offset + original.size)
        val write = PatchWrite(offset, original, replacement, site.symbol) {
            "ELF original bytes mismatch"
        }
        return PlannedElfWrite(range, write, siteId = null, canonicalKey = canonicalRangeKey(range))
    }

    private fun planSymbolSite(
        data: ByteArray,
        layout: Layout,
        symbols: List<DynamicSymbol>,
        spec: ElfSymbolSiteSpec,
        entryName: String,
    ): PlannedElfWrite {
        if (spec.form != RETURN_IMMEDIATE_FORM) {
            failElf(ValidationPhase.RESOLUTION, DiagnosticCode.UNSUPPORTED_FORM, entryName,
                "return immediate form", siteId = spec.id)
        }
        val original = parseHex(spec.originalHex, entryName, "originalHex", siteId = spec.id)
        val replacement = parseHex(spec.replacementHex, entryName, "replacementHex", siteId = spec.id)
        if (original.isEmpty() || replacement.isEmpty() || original.size != replacement.size) {
            failElf(ValidationPhase.RESOLUTION, DiagnosticCode.UNSUPPORTED_FORM, entryName,
                "return immediate form", siteId = spec.id)
        }
        val rule = returnImmediateRules[layout.machine to layout.wide]
            ?.firstOrNull { it.original.contentEquals(original) && it.replacement.contentEquals(replacement) }
            ?: failElf(ValidationPhase.RESOLUTION, DiagnosticCode.UNSUPPORTED_FORM, entryName,
                "return immediate form", siteId = spec.id)

        val definedMatches = symbols.withIndex().filter { (_, symbol) ->
            symbol.name == spec.symbol && symbol.shndx in 1..layout.sections.lastIndex
        }
        if (definedMatches.isEmpty()) {
            failElf(ValidationPhase.RESOLUTION, DiagnosticCode.SYMBOL_NOT_FOUND, entryName, siteId = spec.id)
        }
        if (definedMatches.size > 1) {
            failElf(ValidationPhase.RESOLUTION, DiagnosticCode.SYMBOL_AMBIGUOUS, entryName, siteId = spec.id)
        }
        val matched = definedMatches.single()
        val targetIndex = matched.index
        val symbol = matched.value
        val bind = symbol.info ushr SYMBOL_BIND_SHIFT
        val type = symbol.info and SYMBOL_TYPE_MASK
        val visibility = symbol.other and SYMBOL_VISIBILITY_MASK
        if (type != STT_FUNC || (bind != STB_GLOBAL && bind != STB_WEAK) ||
            (visibility != STV_DEFAULT && visibility != STV_PROTECTED)
        ) {
            failElf(ValidationPhase.RESOLUTION, DiagnosticCode.SYMBOL_UNSUPPORTED, entryName, siteId = spec.id)
        }
        if (rule.thumbBit && (symbol.value and 1L) == 0L) {
            failElf(ValidationPhase.RESOLUTION, DiagnosticCode.SYMBOL_UNSUPPORTED, entryName, siteId = spec.id)
        }
        val maskedValue = maskedSymbolValue(symbol.value, rule.thumbBit)

        val section = layout.sections[symbol.shndx]
        val sectionRange = section.fileRange
        if (section.type == SHT_NOBITS || (section.flags and SHF_ALLOC) == 0L ||
            (section.flags and SHF_EXECINSTR) == 0L || sectionRange == null
        ) {
            failElf(ValidationPhase.RESOLUTION, DiagnosticCode.SYMBOL_NOT_EXECUTABLE, entryName, siteId = spec.id)
        }
        if (section.addr < 0L || maskedValue < section.addr) {
            failElf(ValidationPhase.RESOLUTION, DiagnosticCode.SYMBOL_NOT_EXECUTABLE, entryName, siteId = spec.id)
        }
        val delta = maskedValue - section.addr
        if (delta >= section.size || delta >= (sectionRange.endExclusive - sectionRange.start).toLong()) {
            failElf(ValidationPhase.RESOLUTION, DiagnosticCode.SYMBOL_NOT_EXECUTABLE, entryName, siteId = spec.id)
        }
        val fileOffset = sectionRange.start.toLong() + delta
        if (symbol.size <= 0L || symbol.size > data.size.toLong() - fileOffset ||
            symbol.size > sectionRange.endExclusive.toLong() - fileOffset
        ) {
            failElf(ValidationPhase.RESOLUTION, DiagnosticCode.SYMBOL_NOT_EXECUTABLE, entryName, siteId = spec.id)
        }

        val writeEnd = fileOffset + original.size.toLong()
        var executableMappings = 0
        for (segment in layout.segments) {
            if (segment.type != PT_LOAD || (segment.flags and PF_X) == 0 || segment.filesz <= 0L) continue
            val segmentStart = segment.fileRange.start.toLong()
            val segmentEnd = segment.fileRange.endExclusive.toLong()
            if (segmentStart >= writeEnd || fileOffset >= segmentEnd) continue
            val fileDelta = fileOffset - segment.offset
            val containsWrite = segmentStart <= fileOffset && writeEnd <= segmentEnd
            val mapsWriteStart = fileDelta >= 0L && segment.vaddr >= 0L &&
                segment.vaddr <= Long.MAX_VALUE - fileDelta &&
                segment.vaddr + fileDelta == maskedValue
            if (!containsWrite || !mapsWriteStart) {
                failElf(ValidationPhase.RESOLUTION, DiagnosticCode.SYMBOL_NOT_EXECUTABLE, entryName,
                    "ELF symbol not executable", siteId = spec.id)
            }
            executableMappings++
        }
        if (executableMappings == 0) {
            failElf(ValidationPhase.RESOLUTION, DiagnosticCode.SYMBOL_NOT_EXECUTABLE, entryName, siteId = spec.id)
        }
        if (executableMappings > 1) {
            failElf(ValidationPhase.RESOLUTION, DiagnosticCode.SYMBOL_AMBIGUOUS, entryName, siteId = spec.id)
        }

        for ((index, sibling) in symbols.withIndex()) {
            if (index == targetIndex || sibling.shndx !in 1..layout.sections.lastIndex) continue
            val siblingValue = maskedSymbolValue(sibling.value, rule.thumbBit)
            if (siblingValue == maskedValue && sibling.name != spec.symbol) {
                failElf(ValidationPhase.RESOLUTION, DiagnosticCode.SYMBOL_AMBIGUOUS, entryName, siteId = spec.id)
            }
            if ((sibling.info and SYMBOL_TYPE_MASK) != STT_FUNC || sibling.size <= 0L) continue
            if (rangesOverlap(maskedValue, symbol.size, siblingValue, sibling.size)) {
                failElf(ValidationPhase.RESOLUTION, DiagnosticCode.SYMBOL_AMBIGUOUS, entryName, siteId = spec.id)
            }
        }

        if (original.size.toLong() > symbol.size ||
            fileOffset % rule.alignment.toLong() != 0L ||
            maskedValue % rule.alignment.toLong() != 0L
        ) {
            failElf(ValidationPhase.RESOLUTION, DiagnosticCode.ORIGINAL_MISMATCH, entryName,
                "ELF original bytes mismatch", siteId = spec.id)
        }
        val offset = fileOffset.toInt()
        if (original.indices.any { data[offset + it] != original[it] }) {
            failElf(ValidationPhase.RESOLUTION, DiagnosticCode.ORIGINAL_MISMATCH, entryName,
                "ELF original bytes mismatch", siteId = spec.id)
        }
        val range = PatchRange(offset, offset + original.size)
        val write = PatchWrite(offset, original, replacement, spec.id) {
            "ELF original bytes mismatch"
        }
        return PlannedElfWrite(range, write, siteId = spec.id, canonicalKey = spec.id)
    }

    private fun maskedSymbolValue(value: Long, thumb: Boolean): Long =
        if (thumb) value and -2L else value

    private fun rangesOverlap(aStart: Long, aSize: Long, bStart: Long, bSize: Long): Boolean {
        if (aSize <= 0L || bSize <= 0L) return false
        val aEnd = if (aStart > Long.MAX_VALUE - aSize) Long.MAX_VALUE else aStart + aSize
        val bEnd = if (bStart > Long.MAX_VALUE - bSize) Long.MAX_VALUE else bStart + bSize
        return bStart < aEnd && aStart < bEnd
    }

    private fun canonicalRangeKey(range: PatchRange): String =
        "@${range.start.toString(16)}:${range.endExclusive - range.start}"

    private fun canonicalPinnedKey(site: ElfSiteSpec): String =
        "@${site.offset.toString(16)}:${site.originalHex.length / 2}"

    private fun correctionOffset(
        data: ByteArray,
        layout: Layout,
        writes: List<PatchWrite>,
        entryName: String,
    ): Int {
        val writeRanges = writes.map { PatchRange(it.offset, it.offset + it.original.size) }

        fun isOccupied(slot: PatchRange, candidateSectionIndex: Int? = null): Boolean =
            layout.metadata.any(slot::intersects) ||
                layout.segments.any { it.fileRange.intersects(slot) } ||
                layout.sections.withIndex().any { (index, section) ->
                    index != candidateSectionIndex &&
                        section.fileRange?.intersects(slot) == true
                } ||
                writeRanges.any(slot::intersects)

        val names = layout.names
        val namesLength = (names.endExclusive - names.start).toLong()
        for ((index, section) in layout.sections.withIndex()) {
            val range = section.fileRange ?: continue
            if (range.endExclusive - range.start < MIN_COMMENT_SIZE) continue
            // Some shared objects ship a one-byte name table; out-of-range names are unnamed.
            if (section.nameOffset < 0L || section.nameOffset >= namesLength) continue
            val nameStart = names.start + section.nameOffset.toInt()
            var nameEnd = nameStart
            while (nameEnd < names.endExclusive && data[nameEnd] != 0.toByte()) nameEnd++
            if (nameEnd >= names.endExclusive) continue
            val name = String(data, nameStart, nameEnd - nameStart, Charsets.US_ASCII)
            if (name == COMMENT_SECTION_NAME) {
                val offset = range.start + COMMENT_OFFSET_IN_SECTION
                val slot = PatchRange(offset, offset + CRC_SIZE)
                if (!isOccupied(slot, candidateSectionIndex = index)) return offset
            }
        }

        val tail = PatchRange(data.size - CRC_SIZE, data.size)
        if (!isOccupied(tail)) return tail.start
        failElf(ValidationPhase.CONFLICTS, DiagnosticCode.OVERLAP_CONFLICT, entryName, "no eligible CRC slot")
    }

    private fun parseHex(
        value: String,
        entryName: String,
        detail: String,
        siteId: String? = null,
    ): ByteArray {
        if (value.length % 2 != 0) {
            failElf(ValidationPhase.RESOLUTION, DiagnosticCode.INVALID_VALUE, entryName, detail, siteId)
        }
        return ByteArray(value.length / 2) { index ->
            val high = hexDigit(value[index * 2])
            val low = hexDigit(value[index * 2 + 1])
            if (high < 0 || low < 0) {
                failElf(ValidationPhase.RESOLUTION, DiagnosticCode.INVALID_VALUE, entryName, detail, siteId)
            }
            ((high shl 4) or low).toByte()
        }
    }

    private fun readU8(data: ByteArray, offset: Int): Int = data[offset].toInt() and 0xff

    private fun readU16(data: ByteArray, offset: Int): Int =
        (data[offset].toInt() and 0xff) or ((data[offset + 1].toInt() and 0xff) shl 8)

    private fun readU32(data: ByteArray, offset: Int): Long =
        (data[offset].toLong() and 0xffL) or
            ((data[offset + 1].toLong() and 0xffL) shl 8) or
            ((data[offset + 2].toLong() and 0xffL) shl 16) or
            ((data[offset + 3].toLong() and 0xffL) shl 24)

    private fun readU64(data: ByteArray, offset: Int): Long =
        readU32(data, offset) or (readU32(data, offset + 4) shl 32)

    private fun readUnsigned(data: ByteArray, offset: Int, wide: Boolean): Long =
        if (wide) readU64(data, offset) else readU32(data, offset)
}

private data class BasisVector(val value: Long, val mask: Long)

private fun hexDigit(char: Char): Int = when (char) {
    in '0'..'9' -> char - '0'
    in 'a'..'f' -> char - 'a' + 10
    in 'A'..'F' -> char - 'A' + 10
    else -> -1
}

private fun hexBytes(value: String): ByteArray = ByteArray(value.length / 2) { index ->
    val high = hexDigit(value[index * 2])
    val low = hexDigit(value[index * 2 + 1])
    require(high >= 0 && low >= 0 && value.length % 2 == 0) { "invalid hex constant" }
    ((high shl 4) or low).toByte()
}

private fun failElf(
    phase: ValidationPhase,
    code: DiagnosticCode,
    entryName: String,
    detail: String? = null,
    siteId: String? = null,
): Nothing = failDiagnostic(phase, code, node = entryName, siteId = siteId, detail = detail)

private fun crc32(data: ByteArray): Long {
    val crc = CRC32()
    crc.update(data)
    return crc.value
}

/**
 * Changes the correction slot bytes so the entire file has [target] as its CRC32.
 */
private fun restoreCrc32(data: ByteArray, offset: Int, target: Long, entryName: String) {
    if (offset < 0 || offset > data.size - CRC_SIZE) {
        failElf(ValidationPhase.OUTPUT_VALIDATION, DiagnosticCode.INVALID_ARTIFACT, entryName,
            "ELF output validation failed")
    }
    val base = crc32(data)
    val basis = arrayOfNulls<BasisVector>(32)
    for (bit in 0 until 32) {
        val byteIndex = offset + bit / 8
        val maskByte = (1 shl (bit % 8)).toByte()
        data[byteIndex] = (data[byteIndex].toInt() xor maskByte.toInt()).toByte()
        val value = crc32(data) xor base
        data[byteIndex] = (data[byteIndex].toInt() xor maskByte.toInt()).toByte()
        var v = value
        var mask = 1L shl bit
        while (v != 0L) {
            val k = 63 - java.lang.Long.numberOfLeadingZeros(v)
            val existing = basis[k]
            if (existing == null) {
                basis[k] = BasisVector(v, mask)
                break
            }
            v = v xor existing.value
            mask = mask xor existing.mask
        }
    }
    if (basis.any { it == null }) {
        failElf(ValidationPhase.OUTPUT_VALIDATION, DiagnosticCode.INVALID_ARTIFACT, entryName,
            "ELF CRC restoration failed")
    }

    var v = base xor target
    var mask = 0L
    while (v != 0L) {
        val k = 63 - java.lang.Long.numberOfLeadingZeros(v)
        val vector = basis[k] ?: failElf(ValidationPhase.OUTPUT_VALIDATION, DiagnosticCode.INVALID_ARTIFACT,
            entryName, "ELF CRC restoration failed")
        v = v xor vector.value
        mask = mask xor vector.mask
    }
    for (bit in 0 until 32) {
        if ((mask ushr bit) and 1L != 0L) {
            val byteIndex = offset + bit / 8
            data[byteIndex] = (data[byteIndex].toInt() xor (1 shl (bit % 8))).toByte()
        }
    }
    if (crc32(data) != target) {
        failElf(ValidationPhase.OUTPUT_VALIDATION, DiagnosticCode.INVALID_ARTIFACT, entryName,
            "ELF CRC restoration failed")
    }
}
