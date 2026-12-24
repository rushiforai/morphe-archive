package dev.rea.morphe.patches.common

import java.security.MessageDigest
import java.util.zip.Adler32

internal data class DexCertificateReferenceSpec(
    val targetId: String,
    val relativeOffset: Int,
    val originalHex: String,
    val shortOpcodeHex: String,
    val longOpcodeHex: String,
    val defaultCertificateSha1: String,
)

internal class DexPlan internal constructor(
    private val snapshot: ByteArray,
    private val dexName: String,
    private val writes: List<PatchWrite>,
) : PlannedPatch {
    override fun materialize(): ByteArray {
        val output = try {
            PatchPlan(snapshot, diagnosticId(dexName), writes.asSequence()).apply()
        } catch (error: PatchDiagnosticException) {
            throw error
        } catch (_: RuntimeException) {
            failDiagnostic(ValidationPhase.OUTPUT_VALIDATION, DiagnosticCode.INVALID_ARTIFACT, dexName)
        }
        DexPatcher.writeChecksums(output)
        if (!DexPatcher.isValid(output)) {
            failDiagnostic(ValidationPhase.OUTPUT_VALIDATION, DiagnosticCode.INVALID_ARTIFACT, dexName)
        }
        return output
    }
}

/**
 * Fail-closed raw DEX byte patcher.
 *
 * It locates methods from the DEX tables without calling any Morphe bytecode APIs, verifies
 * every original byte window, rejects overlaps, and recalculates the DEX SHA-1 signature and
 * Adler32 checksum.
 */
internal object DexPatcher {
    private const val DEX_HEADER_SIZE = 112
    private const val CHECKSUM_OFFSET = 8
    private const val SIGNATURE_OFFSET = 12
    private const val SIGNATURE_END_OFFSET = 32
    private const val CERTIFICATE_SHA1_HEX_LENGTH = CERTIFICATE_SHA1_SIZE_BYTES * 2
    private const val TYPE_CALL_SITE_ID_ITEM = 0x0007
    private const val TYPE_METHOD_HANDLE_ITEM = 0x0008

    private val MAGIC = byteArrayOf('d'.code.toByte(), 'e'.code.toByte(), 'x'.code.toByte(), '\n'.code.toByte())
    private val SUPPORTED_VERSIONS = setOf("035", "037", "038", "039", "040")

    fun isValid(dex: ByteArray): Boolean {
        if (dex.size < DEX_HEADER_SIZE || !startsWithMagic(dex)) return false
        val expectedSignature = sha1(dex, SIGNATURE_END_OFFSET, dex.size)
        for (index in expectedSignature.indices) {
            if (dex[SIGNATURE_OFFSET + index] != expectedSignature[index]) return false
        }
        val expectedChecksum = adler32(dex, SIGNATURE_OFFSET, dex.size)
        return readU32(dex, CHECKSUM_OFFSET) == expectedChecksum
    }

    fun plan(
        dexBytes: ByteArray,
        targets: List<DexTargetSpec>,
        certificateReference: DexCertificateReferenceSpec? = null,
        certificateSha1: String? = null,
        dexName: String = "classes.dex",
    ): DexPlan {
        val snapshot = dexBytes.copyOf()
        if (snapshot.size < DEX_HEADER_SIZE || !startsWithMagic(snapshot)) {
            failDiagnostic(ValidationPhase.STRUCTURAL_DECODING, DiagnosticCode.INVALID_ARTIFACT, dexName)
        }
        val writes = planWrites(snapshot, targets, certificateReference, certificateSha1, dexName)
        return DexPlan(snapshot, dexName, writes.map { it.write() })
    }

    fun patch(
        dexBytes: ByteArray,
        targets: List<DexTargetSpec>,
        certificateReference: DexCertificateReferenceSpec? = null,
        certificateSha1: String? = null,
        dexName: String = "classes.dex",
    ): ByteArray = plan(dexBytes, targets, certificateReference, certificateSha1, dexName).materialize()

    private data class PlannedSite(val offset: Int, val original: ByteArray, val replacement: ByteArray,
        val context: PatchDiagnostic) {
        val end: Int get() = offset + original.size

        fun write(): PatchWrite {
            val mismatch = context.render()
            return PatchWrite(offset, original, replacement, "${context.targetId}:${context.siteId}") { mismatch }
        }
    }

    private fun planWrites(
        dexBytes: ByteArray,
        targets: List<DexTargetSpec>,
        certificateReference: DexCertificateReferenceSpec?,
        certificateSha1: String?,
        dexName: String,
    ): List<PlannedSite> {
        val image = DexImage(dexBytes, dexName)
        val ordered = targets.map { target ->
            if (target is PinnedDexTarget) target.copy(sites = target.sites.sortedWith(
                compareBy<PinnedDexSite> { it.canonicalId }.thenBy { it.toString() })) else target
        }.sortedWith(compareBy<DexTargetSpec> { it.id }
            .thenBy { it.key.method.owner }.thenBy { it.key.method.name }.thenBy { it.key.prototype }
            .thenBy { it.firstSiteId() }
            .thenBy { it.toString() })
        val prototypes = ordered.map { parseDexPrototype(it.key.prototype) }
        val matches = ordered.zip(prototypes) { target, prototype ->
            image.findMethods(target.key.method, prototype)
        }
        val decoded = HashMap<Int, DexInstructions>()
        for ((index, target) in ordered.withIndex()) {
            for (method in matches[index].filterNotNull().sortedBy { it.codeOffset }) {
                decoded.getOrPut(method.codeOffset) {
                    image.decode(method, target.id, target.firstSiteId())
                }
            }
        }
        if (certificateReference != null || ordered.any { it is PortableDexTarget && it.site is ReturnStringSite }) {
            image.validateStringPool()
        }

        val pinnedMethodsById = HashMap<String, MethodLocation>()
        val claims = ArrayList<Pair<DexTargetSpec, MethodLocation>>()
        val writes = ArrayList<PlannedSite>()
        fun add(write: PlannedSite) {
            if (write.original.indices.any { write.original[it] != dexBytes[write.offset + it] }) {
                throw PatchDiagnosticException(write.context)
            }
            writes += write
        }
        for ((index, target) in ordered.withIndex()) {
            fun reject(code: DiagnosticCode, detail: String? = null): Nothing =
                failDiagnostic(ValidationPhase.RESOLUTION, code, dexName, target.id, target.firstSiteId(), detail)
            if (target.id.isBlank() || target.sites.isEmpty() ||
                !target.key.method.owner.startsWith('L') || !isDexTypeDescriptor(target.key.method.owner) ||
                target.key.method.name.isBlank() || prototypes[index] == null
            ) reject(DiagnosticCode.INVALID_VALUE)
            val candidates = matches[index]
            if (candidates.isEmpty()) reject(DiagnosticCode.METHOD_NOT_FOUND)
            if (candidates.size != 1) reject(DiagnosticCode.METHOD_AMBIGUOUS)
            val method = candidates.single() ?: reject(DiagnosticCode.TEMPLATE_NOT_FOUND)
            claims += target to method
            when (target) {
                is PinnedDexTarget -> {
                    if (method.insnsSize != target.codeUnits || method.registersSize != target.registers) {
                        reject(DiagnosticCode.TEMPLATE_MISMATCH, "method header mismatch")
                    }
                    pinnedMethodsById.putIfAbsent(target.id, method)
                    for (site in target.sites) {
                        add(planSite(method, site, target.id, dexName, certificateSha1))
                    }
                }
                is PortableDexTarget -> {
                    if (method.insnsSize.toLong() !in target.codeUnits || method.registersSize !in target.registers) {
                        reject(DiagnosticCode.TEMPLATE_MISMATCH, "method header mismatch")
                    }
                    add(planPortableSite(dexBytes, image, method, decoded.getValue(method.codeOffset), target,
                        prototypes[index]!!.returnType, dexName))
                }
            }
        }

        if (certificateReference != null) {
            val targetId = certificateReference.targetId
            val siteId = "@${certificateReference.relativeOffset.toString(16)}:${certificateReference.originalHex.length / 2}"
            val method = pinnedMethodsById[targetId]
                ?: failDiagnostic(ValidationPhase.RESOLUTION, DiagnosticCode.METHOD_NOT_FOUND, dexName, targetId, siteId,
                    "certificate reference")
            val effectiveCertificate = certificateSha1?.takeIf { it.isNotBlank() }
                ?: certificateReference.defaultCertificateSha1
            val stringIndex = image.findUniqueStringIndex(effectiveCertificate, targetId, siteId)
            val site = PinnedDexSite(
                relativeOffset = certificateReference.relativeOffset,
                originalHex = certificateReference.originalHex,
                replacementHex = certificateReferenceReplacement(
                    stringIndex = stringIndex,
                    certificateReference = certificateReference,
                ),
            )
            add(planSite(method, site, targetId, dexName, null))
        }

        val conflicts = ArrayList<PatchDiagnostic>()
        fun conflict(target: DexTargetSpec, code: DiagnosticCode = DiagnosticCode.OVERLAP_CONFLICT,
            detail: String? = null) {
            conflicts += PatchDiagnostic(ValidationPhase.CONFLICTS, code, dexName, target.id, target.firstSiteId(), detail)
        }
        for (group in ordered.groupBy { it.id }.values) {
            if (group.size > 1) group.forEach { conflict(it) }
        }
        for ((offset, group) in claims.groupBy { it.second.codeOffset }) {
            val portable = group.map { it.first }.filterIsInstance<PortableDexTarget>()
            if (portable.isEmpty()) continue
            if (image.hasSharedOwners(offset)) {
                portable.forEach { conflict(it, DiagnosticCode.SHARED_CODE_ITEM, "code item has multiple method owners") }
            }
            if (group.size > 1) group.forEach { conflict(it.first) }
        }
        val byOffset = writes.sortedBy { it.offset }
        var precedingEnd = 0
        for ((index, write) in byOffset.withIndex()) {
            if (write.offset < precedingEnd || (byOffset.getOrNull(index + 1)?.offset ?: Int.MAX_VALUE) < write.end) {
                conflicts += write.context.copy(phase = ValidationPhase.CONFLICTS, code = DiagnosticCode.OVERLAP_CONFLICT)
            }
            precedingEnd = maxOf(precedingEnd, write.end)
        }
        conflicts.minWithOrNull(compareBy<PatchDiagnostic> { it.targetId?.let(::diagnosticId) }
            .thenBy { it.siteId?.let(::diagnosticId) }
            .thenBy { if (it.code == DiagnosticCode.SHARED_CODE_ITEM) 0 else 1 })?.let {
            throw PatchDiagnosticException(it)
        }
        return writes
    }

    private fun DexSiteSpec.canonicalId(): String =
        if (this is PinnedDexSite) canonicalId else id!!

    private fun DexTargetSpec.firstSiteId(): String? = sites.minOfOrNull { it.canonicalId() }

    private fun planPortableSite(
        data: ByteArray,
        image: DexImage,
        method: MethodLocation,
        decoder: DexInstructions,
        target: PortableDexTarget,
        returnType: String,
        dexName: String,
    ): PlannedSite {
        val site = target.site
        fun reject(code: DiagnosticCode): Nothing =
            failDiagnostic(ValidationPhase.RESOLUTION, code, dexName, target.id, site.id)

        val mismatch = DiagnosticCode.TEMPLATE_MISMATCH
        val notFound = DiagnosticCode.TEMPLATE_NOT_FOUND
        val unsupported = DiagnosticCode.UNSUPPORTED_FORM
        // Portable terminal forms require triesSize == 0; no try items or handlers are decoded.
        if (method.triesSize != 0) reject(mismatch)
        val (constant, terminal) = decoder.terminalPair ?: reject(notFound)
        val register = terminal.highByte
        val replacement = when (site) {
            is ReturnLiteralSite -> {
                val typeRange = when (returnType) {
                    "Z" -> 0..1
                    "B" -> -128..127
                    "S" -> Short.MIN_VALUE.toInt()..Short.MAX_VALUE.toInt()
                    "C" -> 0..Char.MAX_VALUE.code
                    "I" -> Int.MIN_VALUE..Int.MAX_VALUE
                    else -> reject(mismatch)
                }
                val fourBit = when (site.encoding) {
                    ConstEncoding.FOUR_BIT -> true
                    ConstEncoding.SIXTEEN_BIT -> false
                    else -> reject(unsupported)
                }
                if (terminal.opcode != 0x0f || constant.opcode != (if (fourBit) 0x12 else 0x13)) {
                    reject(notFound)
                }
                val sourceRegister = if (fourBit) constant.highByte and 0x0f else constant.highByte
                val literal = if (fourBit) constant.highByte.toByte().toInt() shr 4
                    else decoder.unit(constant.codeUnitOffset + 1).toShort().toInt()
                val encodingRange = if (fourBit) -8..7 else Short.MIN_VALUE.toInt()..Short.MAX_VALUE.toInt()
                if (register != sourceRegister || register >= method.registersSize ||
                    literal != site.original || literal !in typeRange ||
                    site.replacement !in encodingRange || site.replacement !in typeRange
                ) reject(mismatch)
                if (fourBit) {
                    byteArrayOf(0x12, ((site.replacement shl 4) or sourceRegister).toByte())
                } else {
                    byteArrayOf(0x13, sourceRegister.toByte(), site.replacement.toByte(),
                        (site.replacement shr 8).toByte())
                }
            }
            is ReturnStringSite -> {
                if (returnType != "Ljava/lang/String;") reject(mismatch)
                val jumbo = when (site.encoding) {
                    ConstEncoding.SHORT -> false
                    ConstEncoding.JUMBO -> true
                    else -> reject(unsupported)
                }
                if (terminal.opcode != 0x11 || constant.opcode != (if (jumbo) 0x1b else 0x1a)) reject(notFound)
                if (register != constant.highByte || register >= method.registersSize) reject(mismatch)
                val operand = constant.codeUnitOffset + 1
                val index = if (jumbo) decoder.uint(operand) else decoder.unit(operand).toLong()
                if (image.string(index) != site.original) reject(mismatch)
                val newIndex = image.findFirstStringIndex(site.replacement, if (jumbo) 0xffffffffL else 0xffffL)
                    ?: reject(mismatch)
                ByteArray(constant.widthUnits * 2).apply {
                    this[0] = constant.opcode.toByte()
                    this[1] = register.toByte()
                    for (i in 2 until size) this[i] = (newIndex ushr ((i - 2) * 8)).toByte()
                }
            }
            is PinnedDexSite -> reject(unsupported)
        }
        val offset = method.insnsOffset + constant.byteOffset
        val original = data.copyOfRange(offset, offset + constant.widthUnits * 2)
        return PlannedSite(offset, original, replacement,
            PatchDiagnostic(ValidationPhase.RESOLUTION, DiagnosticCode.ORIGINAL_MISMATCH, diagnosticId(dexName),
                diagnosticId(target.id), diagnosticId(site.canonicalId())))
    }

    private fun planSite(
        method: MethodLocation,
        site: PinnedDexSite,
        targetId: String,
        dexName: String,
        certificateSha1: String?,
    ): PlannedSite {
        val context = PatchDiagnostic(ValidationPhase.RESOLUTION, DiagnosticCode.ORIGINAL_MISMATCH, diagnosticId(dexName),
            diagnosticId(targetId), diagnosticId(site.canonicalId))
        fun invalid(detail: String): Nothing =
            throw PatchDiagnosticException(context.copy(code = DiagnosticCode.INVALID_VALUE, detail = detail))
        val original = parseHex(site.originalHex) ?: invalid("originalHex")
        val replacement = parseHex(site.replacementHex) ?: invalid("replacementHex")
        val certificateOffset = site.certificateSha1ByteOffset
        if (certificateOffset != null) {
            if (certificateOffset !in 0..(replacement.size - CERTIFICATE_SHA1_SIZE_BYTES)) {
                invalid("certificateSha1ByteOffset")
            }
            val certificate = certificateSha1?.takeIf { it.length == CERTIFICATE_SHA1_HEX_LENGTH }
                ?.let(::parseHex) ?: invalid("certificateSha1")
            System.arraycopy(certificate, 0, replacement, certificateOffset, certificate.size)
        }
        if (original.isEmpty() || original.size != replacement.size) invalid("replacementHex")
        if (site.relativeOffset < 0 || site.relativeOffset.toLong() + original.size > method.insnsSize * 2L) {
            invalid("relativeOffset")
        }
        return PlannedSite(method.insnsOffset + site.relativeOffset, original, replacement, context)
    }

    private fun certificateReferenceReplacement(
        stringIndex: Int,
        certificateReference: DexCertificateReferenceSpec,
    ): String {
        return if (stringIndex <= 0xffff) {
            certificateReference.shortOpcodeHex +
                littleEndianHex(stringIndex, 2) +
                "0000".repeat(5)
        } else {
            certificateReference.longOpcodeHex +
                littleEndianHex(stringIndex, 4) +
                "0000".repeat(4)
        }
    }

    private fun littleEndianHex(value: Int, byteCount: Int): String {
        val result = StringBuilder(byteCount * 2)
        for (index in 0 until byteCount) {
            val byte = (value ushr (index * 8)) and 0xff
            result.append(HEX_DIGITS[byte ushr 4])
            result.append(HEX_DIGITS[byte and 0x0f])
        }
        return result.toString()
    }

    private fun parseHex(value: String): ByteArray? {
        if (value.length % 2 != 0) return null
        val result = ByteArray(value.length / 2)
        for (index in result.indices) {
            val high = hexDigit(value[index * 2])
            val low = hexDigit(value[index * 2 + 1])
            if (high < 0 || low < 0) return null
            result[index] = ((high shl 4) or low).toByte()
        }
        return result
    }

    private fun hexDigit(char: Char): Int = when (char) {
        in '0'..'9' -> char - '0'
        in 'a'..'f' -> char - 'a' + 10
        in 'A'..'F' -> char - 'A' + 10
        else -> -1
    }

    internal fun writeChecksums(dex: ByteArray) {
        val signature = sha1(dex, SIGNATURE_END_OFFSET, dex.size)
        System.arraycopy(signature, 0, dex, SIGNATURE_OFFSET, signature.size)
        val checksum = adler32(dex, SIGNATURE_OFFSET, dex.size)
        writeU32(dex, CHECKSUM_OFFSET, checksum)
    }

    private fun sha1(data: ByteArray, start: Int, end: Int): ByteArray {
        val digest = MessageDigest.getInstance("SHA-1")
        digest.update(data, start, end - start)
        return digest.digest()
    }

    private fun adler32(data: ByteArray, start: Int, end: Int): Long {
        val adler = Adler32()
        adler.update(data, start, end - start)
        return adler.value
    }

    private fun startsWithMagic(dex: ByteArray): Boolean =
        dex.size >= MAGIC.size && MAGIC.indices.all { dex[it] == MAGIC[it] }

    private fun readU16(data: ByteArray, offset: Int): Int =
        (data[offset].toInt() and 0xff) or ((data[offset + 1].toInt() and 0xff) shl 8)

    private fun readU32(data: ByteArray, offset: Int): Long =
        (data[offset].toLong() and 0xffL) or
            ((data[offset + 1].toLong() and 0xffL) shl 8) or
            ((data[offset + 2].toLong() and 0xffL) shl 16) or
            ((data[offset + 3].toLong() and 0xffL) shl 24)

    private fun writeU32(data: ByteArray, offset: Int, value: Long) {
        data[offset] = (value and 0xffL).toByte()
        data[offset + 1] = ((value ushr 8) and 0xffL).toByte()
        data[offset + 2] = ((value ushr 16) and 0xffL).toByte()
        data[offset + 3] = ((value ushr 24) and 0xffL).toByte()
    }

    private data class MethodLocation(
        val codeOffset: Int,
        val insnsOffset: Int,
        val insnsSize: Int,
        val registersSize: Int,
        val triesSize: Int,
    ) {
        val insnsEnd: Long get() = insnsOffset + insnsSize * 2L
    }

    private class DexImage(private val data: ByteArray, private val dexName: String) {
        private val stringIdsSize = readU32(data, 56)
        private val stringIdsOffset = readU32(data, 60)
        private val typeIdsSize = readU32(data, 64)
        private val typeIdsOffset = readU32(data, 68)
        private val protoIdsSize = readU32(data, 72)
        private val protoIdsOffset = readU32(data, 76)
        private val fieldIdsSize = readU32(data, 80)
        private val fieldIdsOffset = readU32(data, 84)
        private val methodIdsSize = readU32(data, 88)
        private val methodIdsOffset = readU32(data, 92)
        private val classDefsSize = readU32(data, 96)
        private val classDefsOffset = readU32(data, 100)
        private val dataSize = readU32(data, 104)
        private val dataOffset = readU32(data, 108)
        private val dataEnd = dataOffset + dataSize
        private val version: Int
        private val pools: DexInstructionPools

        private val stringCache = HashMap<Int, String>()
        private val typeCache = HashMap<Int, String>()
        private val protoCache = HashMap<Int, DexPrototype>()
        private val methods: Map<MethodSignature, List<MethodLocation?>>
        private val owners = HashMap<Int, MutableSet<Long>>()
        private val classDataRanges = ArrayList<LongRange>()
        private val codeSection: LongRange?
        private val mapRange: LongRange

        init {
            val magicVersion = String(data, 4, 3, Charsets.US_ASCII)
            if (data[7] != 0.toByte() || magicVersion !in SUPPORTED_VERSIONS) {
                failDiagnostic(ValidationPhase.STRUCTURAL_DECODING, DiagnosticCode.UNSUPPORTED_FORMAT, dexName)
            }
            version = magicVersion.toInt()
            structural(
                readU32(data, 32) == data.size.toLong() &&
                    readU32(data, 36) == DEX_HEADER_SIZE.toLong() &&
                    readU32(data, 40) == 0x12345678L,
                "invalid DEX header",
            )
            val tables = listOf(
                Table(stringIdsOffset, stringIdsSize, 4, "string_ids"),
                Table(typeIdsOffset, typeIdsSize, 4, "type_ids"),
                Table(protoIdsOffset, protoIdsSize, 12, "proto_ids"),
                Table(fieldIdsOffset, fieldIdsSize, 8, "field_ids"),
                Table(methodIdsOffset, methodIdsSize, 8, "method_ids"),
                Table(classDefsOffset, classDefsSize, 32, "class_defs"),
            )
            val sections = tables + Table(dataOffset, dataSize, 1, "data") +
                Table(readU32(data, 48), readU32(data, 44), 1, "link")
            var sectionEnd = DEX_HEADER_SIZE.toLong()
            for (section in sections.sortedBy { it.offset }) {
                val (offset, count, width, label) = section
                val size = count * width
                checkSection(offset, size, label)
                if (size == 0L) continue
                structural(offset >= sectionEnd && (label == "link" || offset % 4 == 0L), label)
                sectionEnd = offset + size
            }
            val (range, code, counts) = readMap(readU32(data, 52), tables)
            mapRange = range
            codeSection = code
            pools = DexInstructionPools(stringIdsSize, typeIdsSize, fieldIdsSize, methodIdsSize, protoIdsSize,
                counts[TYPE_CALL_SITE_ID_ITEM] ?: 0L, counts[TYPE_METHOD_HANDLE_ITEM] ?: 0L)
            methods = collectMethods().groupBy({ it.first }, { it.second })
            // An exact shared offset is one physical item; the portable ownership check handles its aliases.
            val codeItems = methods.values.asSequence().flatten().filterNotNull()
                .distinctBy { it.codeOffset }.sortedBy { it.codeOffset }
            var precedingEnd = 0L
            for (item in codeItems) {
                structural(item.codeOffset >= precedingEnd, "code_item")
                precedingEnd = item.insnsEnd
            }
        }

        private data class Table(val offset: Long, val count: Long, val width: Int, val label: String)
        private data class MapEntry(val type: Int, val count: Long, val offset: Long)
        private data class MapLayout(val range: LongRange, val codeSection: LongRange?, val counts: Map<Int, Long>)
        private data class MethodSignature(val key: DexMethodKey, val prototype: DexPrototype)

        private fun readMap(offset: Long, tables: List<Table>): MapLayout {
            structural(offset % 4 == 0L, "map_list")
            checkData(offset, 4, "map_list")
            val count = readU32(data, offset.toInt())
            structural(count in 1..65536, "map_list")
            val mapWidth = 4 + count * 12
            checkData(offset, mapWidth, "map_list")
            val entries = (0 until count.toInt()).map { index ->
                val cursor = (offset + 4 + index * 12).toInt()
                structural(readU16(data, cursor + 2) == 0, "map_list")
                MapEntry(readU16(data, cursor), readU32(data, cursor + 4), readU32(data, cursor + 8))
            }
            val counts = entries.associate { it.type to it.count }
            structural(counts.size == entries.size, "map_list")
            var code: LongRange? = null
            for ((index, entry) in entries.withIndex()) {
                val (type, size, start) = entry
                val next = entries.getOrNull(index + 1)?.offset ?: data.size.toLong()
                structural(size > 0 && start < next && next <= data.size, "map_list")
                val minimumWidth = when (type) {
                    0 -> {
                        structural(size == 1L && start == 0L, "map_list")
                        DEX_HEADER_SIZE.toLong()
                    }
                    in 1..6 -> {
                        val table = tables[type - 1]
                        structural(size == table.count && start == table.offset, "map_list")
                        size * table.width
                    }
                    0x1000 -> {
                        structural(size == 1L && start == offset, "map_list")
                        mapWidth
                    }
                    TYPE_CALL_SITE_ID_ITEM -> size * 4
                    TYPE_METHOD_HANDLE_ITEM -> size * 8
                    0x1001, 0x1002, 0x1003 -> size * 4
                    0x2000 -> size * 4
                    0x2001 -> size * 16
                    0x2002, 0x2003, 0x2004 -> size * 2
                    0x2006 -> size * 16
                    else -> size
                }
                structural(minimumWidth <= next - start, "map_list")
                if (type >= 0x1000) checkData(start, minimumWidth, "map_list")
                if (type == TYPE_CALL_SITE_ID_ITEM || type == TYPE_METHOD_HANDLE_ITEM) {
                    checkSection(start, minimumWidth, "map_list")
                    structural(start % 4 == 0L && tables.none {
                        it.count > 0 && start < it.offset + it.count * it.width && it.offset < start + minimumWidth
                    }, "map_list")
                }
                if (type == 0x2001) code = start until minOf(next, dataEnd)
            }
            structural(0 in counts && 0x1000 in counts &&
                tables.indices.all { (it + 1 in counts) == (tables[it].count != 0L) }, "map_list")
            return MapLayout(offset until offset + mapWidth, code, counts)
        }

        fun findMethods(key: DexMethodKey, prototype: DexPrototype?): List<MethodLocation?> =
            if (prototype == null) emptyList() else methods[MethodSignature(key, prototype)].orEmpty()

        fun hasSharedOwners(codeOffset: Int): Boolean = owners.getValue(codeOffset).size > 1

        fun decode(method: MethodLocation, targetId: String, siteId: String?): DexInstructions {
            if (classDataRanges.any { method.codeOffset <= it.last && it.first < method.insnsEnd }) {
                failDiagnostic(ValidationPhase.STRUCTURAL_DECODING, DiagnosticCode.INVALID_ARTIFACT,
                    dexName, targetId, siteId, "code_item")
            }
            return DexInstructions(data, method.insnsOffset, method.insnsSize, dexName, targetId, siteId, version, pools)
        }

        fun findFirstStringIndex(text: String, maxIndex: Long): Long? =
            (0L..minOf(maxIndex, stringIdsSize - 1)).firstOrNull { index ->
                (stringCache[index.toInt()] ?: readString(index.toInt())) == text
            }

        fun validateStringPool() {
            for (index in 0 until stringIdsSize.toInt()) {
                if (index !in stringCache) readString(index)
            }
        }

        fun findUniqueStringIndex(text: String, targetId: String, siteId: String): Int {
            val target = text.lowercase()
            var found = -1
            for (index in 0 until stringIdsSize.toInt()) {
                if (string(index.toLong()).lowercase() == target) {
                    if (found >= 0) failDiagnostic(ValidationPhase.RESOLUTION, DiagnosticCode.SITE_AMBIGUOUS,
                        dexName, targetId, siteId, "certificate reference")
                    found = index
                }
            }
            if (found < 0) failDiagnostic(ValidationPhase.RESOLUTION, DiagnosticCode.TEMPLATE_NOT_FOUND,
                dexName, targetId, siteId, "certificate reference")
            return found
        }

        private fun collectMethods(): List<Pair<MethodSignature, MethodLocation?>> {
            val result = ArrayList<Pair<MethodSignature, MethodLocation?>>()
            for (index in 0 until classDefsSize.toInt()) {
                val classDefOffset = classDefsOffset + index * 32L
                val classIndex = readU32(data, classDefOffset.toInt())
                val owner = typeDescriptor(classIndex)
                structural(owner.startsWith('L'), "type_id")
                val superclass = readU32(data, (classDefOffset + 8L).toInt())
                if (superclass != 0xffffffffL) checkIndex(superclass, typeIdsSize, "superclass")
                val interfaces = readU32(data, (classDefOffset + 12L).toInt())
                if (interfaces != 0L) readTypeList(interfaces) { }
                val sourceFile = readU32(data, (classDefOffset + 16L).toInt())
                if (sourceFile != 0xffffffffL) checkIndex(sourceFile, stringIdsSize, "source file")
                val classDataOffset = readU32(data, (classDefOffset + 24L).toInt())
                if (classDataOffset == 0L) continue
                classDataRanges += classDataOffset until collectClassMethods(classDataOffset, classIndex, owner, result)
            }
            return result
        }

        private fun collectClassMethods(
            offset: Long, classIndex: Long, owner: String, result: MutableList<Pair<MethodSignature, MethodLocation?>>,
        ): Long {
            var cursor = offset
            fun next(): Long {
                val (value, end) = readUleb128(cursor)
                cursor = end
                return value
            }
            val staticFields = next()
            val instanceFields = next()
            val directMethods = next()
            val virtualMethods = next()
            structural(staticFields + instanceFields <= fieldIdsSize, "class field count")
            structural(directMethods + virtualMethods <= methodIdsSize, "class method count")
            checkData(cursor, (staticFields + instanceFields) * 2 + (directMethods + virtualMethods) * 3, "class_data")

            for (count in listOf(staticFields, instanceFields)) {
                var fieldIndex = 0L
                repeat(count.toInt()) {
                    fieldIndex += next()
                    val field = itemOffset(fieldIdsOffset, fieldIndex, fieldIdsSize, 8, "field_id")
                    structural(readU16(data, field).toLong() == classIndex, "field owner")
                    checkIndex(readU16(data, field + 2).toLong(), typeIdsSize, "field type")
                    checkIndex(readU32(data, field + 4), stringIdsSize, "field name")
                    next() // access_flags
                }
            }
            for (count in listOf(directMethods, virtualMethods)) {
                var methodIndex = 0L
                repeat(count.toInt()) {
                    methodIndex += next()
                    next() // access_flags
                    val codeOffset = next()
                    val method = itemOffset(methodIdsOffset, methodIndex, methodIdsSize, 8, "method_id")
                    structural(readU16(data, method).toLong() == classIndex, "method owner")
                    val location = if (codeOffset == 0L) null else codeLocation(codeOffset)
                    if (location != null) owners.getOrPut(location.codeOffset) { HashSet() }.add(methodIndex)
                    val key = MethodSignature(DexMethodKey(owner, string(readU32(data, method + 4))),
                        protoSignature(readU16(data, method + 2)))
                    result += key to location
                }
            }
            return cursor
        }

        private fun codeLocation(codeOffset: Long): MethodLocation {
            structural(codeOffset % 4 == 0L, "code_item")
            checkData(codeOffset, 16, "code_item")
            val offset = codeOffset.toInt()
            val registersSize = readU16(data, offset)
            val triesSize = readU16(data, offset + 6)
            val insnsSize = readU32(data, offset + 12)
            val insnsOffset = codeOffset + 16
            checkData(insnsOffset, insnsSize * 2, "instructions")
            val location = MethodLocation(offset, insnsOffset.toInt(), insnsSize.toInt(), registersSize, triesSize)
            val end = location.insnsEnd
            val section = codeSection ?: LongRange.EMPTY
            structural(codeOffset in section && end - 1 in section &&
                (end <= mapRange.first || codeOffset > mapRange.last), "code_item")
            return location
        }

        private fun typeDescriptor(typeIndex: Long): String {
            val offset = itemOffset(typeIdsOffset, typeIndex, typeIdsSize, 4, "type_id")
            return typeCache.getOrPut(typeIndex.toInt()) {
                string(readU32(data, offset)).also {
                    structural(isDexTypeDescriptor(it, allowVoid = true, allowSpaces = version >= 40), "type_id")
                }
            }
        }

        private fun protoSignature(protoIndex: Int): DexPrototype = protoCache.getOrPut(protoIndex) {
            val offset = itemOffset(protoIdsOffset, protoIndex.toLong(), protoIdsSize, 12, "proto_id")
            checkIndex(readU32(data, offset), stringIdsSize, "proto shorty")
            val returnTypeIndex = readU32(data, offset + 4)
            val parametersOffset = readU32(data, offset + 8)
            val parameters = buildList {
                if (parametersOffset != 0L) readTypeList(parametersOffset) {
                    val parameter = typeDescriptor(it)
                    structural(parameter != "V", "type_list entry")
                    add(parameter)
                }
            }
            DexPrototype(parameters, typeDescriptor(returnTypeIndex))
        }

        private inline fun readTypeList(offset: Long, consume: (Long) -> Unit) {
            structural(offset % 4 == 0L, "type_list")
            checkData(offset, 4, "type_list")
            val size = readU32(data, offset.toInt())
            checkData(offset + 4, size * 2, "type_list entries")
            for (index in 0 until size) {
                val type = readU16(data, (offset + 4 + index * 2).toInt()).toLong()
                checkIndex(type, typeIdsSize, "type_list entry")
                consume(type)
            }
        }

        fun string(index: Long): String {
            checkIndex(index, stringIdsSize, "string_id")
            return stringCache.getOrPut(index.toInt()) { readString(index.toInt()) }
        }

        private fun readString(index: Int): String {
            val offset = (stringIdsOffset + index * 4L).toInt()
            val (length, start) = readUleb128(readU32(data, offset))
            checkData(start, length + 1, "string_data")
            return decodeMutf8(start, length.toInt())
        }

        private fun decodeMutf8(start: Long, utf16Length: Int): String {
            val builder = StringBuilder()
            var cursor = start
            fun next(): Int {
                checkData(cursor, 1, "MUTF-8")
                return data[(cursor++).toInt()].toInt() and 0xff
            }
            fun continuation(): Int {
                val byte = next()
                structural(byte and 0xc0 == 0x80, "MUTF-8 continuation")
                return byte and 0x3f
            }
            repeat(utf16Length) {
                val first = next()
                val value = when {
                    first in 1..0x7f -> first
                    first and 0xe0 == 0xc0 -> {
                        val value = ((first and 0x1f) shl 6) or continuation()
                        structural(value == 0 || value >= 0x80, "MUTF-8 overlong sequence")
                        value
                    }
                    first and 0xf0 == 0xe0 -> {
                        val value = ((first and 0x0f) shl 12) or (continuation() shl 6) or continuation()
                        structural(value >= 0x800, "MUTF-8 overlong sequence")
                        value
                    }
                    else -> invalidStructure("MUTF-8 lead byte")
                }
                builder.append(value.toChar())
            }
            structural(next() == 0, "MUTF-8 terminator")
            return builder.toString()
        }

        private fun readUleb128(offset: Long): Pair<Long, Long> {
            var cursor = offset
            var value = 0L
            for (index in 0 until 5) {
                checkData(cursor, 1, "uleb128")
                val byte = data[(cursor++).toInt()].toInt() and 0xff
                if (index == 4) structural(byte <= 0x0f, "uleb128 overflow")
                value = value or ((byte and 0x7f).toLong() shl (index * 7))
                if (byte and 0x80 == 0) return value to cursor
            }
            invalidStructure("uleb128 overflow")
        }

        private fun itemOffset(base: Long, index: Long, count: Long, width: Int, label: String): Int {
            checkIndex(index, count, label)
            return (base + index * width).toInt()
        }

        private fun checkIndex(index: Long, count: Long, label: String) {
            structural(index in 0 until count, label)
        }

        private fun checkSection(offset: Long, size: Long, label: String) {
            structural(
                if (size == 0L) offset == 0L
                else offset >= DEX_HEADER_SIZE && offset <= data.size.toLong() - size,
                label,
            )
        }

        private fun checkData(offset: Long, length: Long, label: String) {
            structural(dataSize != 0L && offset >= dataOffset && offset <= dataEnd - length, label)
        }

        private fun structural(condition: Boolean, label: String) {
            if (!condition) invalidStructure(label)
        }

        private fun invalidStructure(label: String): Nothing =
            failDiagnostic(ValidationPhase.STRUCTURAL_DECODING, DiagnosticCode.INVALID_ARTIFACT, dexName, detail = label)

    }

    private const val HEX_DIGITS = "0123456789abcdef"

}
