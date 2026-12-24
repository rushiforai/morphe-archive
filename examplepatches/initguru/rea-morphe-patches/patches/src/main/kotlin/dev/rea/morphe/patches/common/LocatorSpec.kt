package dev.rea.morphe.patches.common

internal enum class SpecMode { PINNED, PORTABLE }
internal data class DexMethodKey(val owner: String, val name: String)
internal data class DexKey(val method: DexMethodKey, val prototype: String)
internal enum class ConstEncoding { FOUR_BIT, SIXTEEN_BIT, SHORT, JUMBO }

internal sealed interface DexSiteSpec { val id: String? }

internal data class PinnedDexSite(
    val relativeOffset: Int,
    val originalHex: String,
    val replacementHex: String,
    val certificateSha1ByteOffset: Int? = null,
    override val id: String? = null,
) : DexSiteSpec {
    val canonicalId: String get() = id ?: "@${relativeOffset.toString(16)}:${originalHex.length / 2}"
}

internal data class ReturnLiteralSite(
    override val id: String,
    val original: Int,
    val replacement: Int,
    val encoding: ConstEncoding,
) : DexSiteSpec

internal data class ReturnStringSite(
    override val id: String,
    val original: String,
    val replacement: String,
    val encoding: ConstEncoding,
) : DexSiteSpec

internal sealed interface DexTargetSpec {
    val id: String
    val key: DexKey
    val sites: List<DexSiteSpec>
}

internal data class PinnedDexTarget(
    override val id: String,
    override val key: DexKey,
    val codeUnits: Int,
    val registers: Int,
    override val sites: List<PinnedDexSite>,
) : DexTargetSpec {
    val classDescriptor: String get() = key.method.owner
    val methodName: String get() = key.method.name
    val prototype: String get() = key.prototype
    val instructionsSize: Int get() = codeUnits
    val registersSize: Int get() = registers
}

internal data class PortableDexTarget(
    override val id: String,
    override val key: DexKey,
    val codeUnits: LongRange,
    val registers: IntRange,
    val site: DexSiteSpec,
) : DexTargetSpec {
    init {
        require(site is ReturnLiteralSite || site is ReturnStringSite) { "Portable target requires an allowlisted form" }
    }

    override val sites: List<DexSiteSpec> get() = listOf(site)
}

internal data class DexSpecEntry(val entry: String, val targets: List<DexTargetSpec>)

internal data class NativePortableSiteSpec(
    val id: String,
    val symbol: String,
    val originalHex: String,
    val replacementHex: String,
    val form: String,
)

internal data class NativeSpecEntry(val entry: String, val sites: List<NativePortableSiteSpec>)

internal data class LocatorSpecV2(
    val schemaVersion: Int,
    val packageName: String,
    val signerPolicyId: String,
    val mode: SpecMode,
    val knownVersions: Set<String>,
    val dex: List<DexSpecEntry>,
    val native: List<NativeSpecEntry> = emptyList(),
)

internal fun LocatorSpecV2.toPatchJobs(): List<PatchJobSpec> =
    dex.map { DexPatchJob(it.entry, it.targets) } +
        native.map { entry ->
            ElfPatchJob(
                entry.entry,
                entry.sites.map { site ->
                    ElfSymbolSiteSpec(
                        id = site.id,
                        symbol = site.symbol,
                        originalHex = site.originalHex,
                        replacementHex = site.replacementHex,
                        form = site.form,
                    )
                },
            )
        }

internal fun decodeLocatorV2(json: JsonObject, specName: String): LocatorSpecV2 =
    LocatorDecoder(specName).v2(json)

internal fun parseLegacyDexTarget(
    json: JsonObject, specName: String, allowCertificateSha1ByteOffset: Boolean,
): PinnedDexTarget = LocatorDecoder(specName).legacyTarget(json, allowCertificateSha1ByteOffset)

internal const val CERTIFICATE_SHA1_SIZE_BYTES = 20
internal const val LOCATOR_SCHEMA_VERSION = 2
private val JSON_INTEGER = Regex("-?(?:0|[1-9][0-9]*)")
private const val MAX_REGISTERS = 0xffff
private const val MAX_CODE_UNITS = 0xffffffffL

internal data class DexPrototype(val parameters: List<String>, val returnType: String)

internal fun isDexTypeDescriptor(value: String, allowVoid: Boolean = false, allowSpaces: Boolean = true): Boolean =
    value == "V" && allowVoid || fieldTypeEnd(value, 0, allowSpaces) == value.length

internal fun parseDexPrototype(value: String): DexPrototype? {
    if (!value.startsWith('(')) return null
    var cursor = 1
    val parameters = ArrayList<String>()
    while (value.getOrNull(cursor) != ')') {
        val end = fieldTypeEnd(value, cursor, allowSpaces = true)
        if (end < 0) return null
        parameters += value.substring(cursor, end)
        cursor = end
    }
    val returnType = value.substring(cursor + 1)
    return if (isDexTypeDescriptor(returnType, allowVoid = true)) DexPrototype(parameters, returnType) else null
}

private fun fieldTypeEnd(value: String, start: Int, allowSpaces: Boolean): Int {
    var cursor = start
    while (value.getOrNull(cursor) == '[') cursor++
    if (cursor - start > 255) return -1
    return when (value.getOrNull(cursor)) {
        'B', 'C', 'D', 'F', 'I', 'J', 'S', 'Z' -> cursor + 1
        'L' -> {
            val end = value.indexOf(';', cursor + 1)
            if (end < 0) return -1
            val valid = value.substring(cursor + 1, end).split('/').all { part ->
                part.isNotEmpty() && part.codePoints().allMatch { cp ->
                    cp in 0x41..0x5a || cp in 0x61..0x7a || cp in 0x30..0x39 ||
                        cp == 0x24 || cp == 0x2d || cp == 0x5f ||
                        cp in 0xa1..0x1fff || cp in 0x2010..0x2027 || cp in 0x2030..0xd7ff ||
                        cp in 0xe000..0xffef || cp in 0x10000..0x10ffff ||
                        allowSpaces && (cp == 0x20 || cp == 0xa0 || cp in 0x2000..0x200a || cp == 0x202f)
                }
            }
            if (valid) end + 1 else -1
        }
        else -> -1
    }
}

private class LocatorDecoder(
    private val node: String,
    private val targetId: String? = null,
    private val siteId: String? = null,
) {
    fun v2(json: JsonObject): LocatorSpecV2 {
        json.allow("schemaVersion", "packageName", "signerPolicyId", "mode", "knownVersions", "dex", "native")
        val version = (json["schemaVersion"] as? JsonPrimitive)?.takeIf { it.isNumber }?.asString
            ?.takeIf(JSON_INTEGER::matches) ?: invalid("schemaVersion")
        if (version != LOCATOR_SCHEMA_VERSION.toString()) fail(DiagnosticCode.UNSUPPORTED_SCHEMA, "schemaVersion")
        val packageName = json.text("packageName")
        val signerPolicyId = json.text("signerPolicyId")
        val modeName = json.text("mode")
        val mode = SpecMode.entries.firstOrNull { it.name == modeName } ?: invalid("mode")
        val versions = linkedSetOf<String>()
        for (value in json.array("knownVersions")) {
            if (!versions.add(value.text("knownVersions"))) invalid("knownVersions")
        }
        val entries = HashSet<String>()
        val ids = HashSet<String>()
        val dexArray = json["dex"] as? JsonArray ?: invalid("dex")
        val nativeValue = json["native"]
        val nativeArray: JsonArray? = when (nativeValue) {
            null -> null
            is JsonArray -> nativeValue
            else -> invalid("native")
        }
        if (dexArray.isEmpty() && (nativeArray == null || nativeArray.isEmpty())) invalid("dex")
        val dex = dexArray.canonical("entry").map { value ->
            val entry = value.obj("dex")
            entry.allow("entry", "targets")
            val name = entry.text("entry")
            if (!entries.add(name)) invalid("entry")
            val targets = entry.array("targets").canonical("id").map { element ->
                val target = element.obj("targets")
                val id = target.text("id")
                val decoder = LocatorDecoder(node, id)
                if (!ids.add(id)) decoder.invalid("id")
                decoder.target(target, id, mode, ids)
            }
            DexSpecEntry(name, targets)
        }
        val native = if (nativeArray == null || nativeArray.isEmpty()) {
            emptyList()
        } else {
            if (mode != SpecMode.PORTABLE) invalid("portable native under pinned mode")
            nativeArray.canonical("entry").map { value ->
                val entry = value.obj("native")
                entry.allow("entry", "sites")
                val name = entry.text("entry")
                if (!entries.add(name)) invalid("entry")
                val sites = entry.array("sites").canonical("id").map { element ->
                    val site = element.obj("sites")
                    val siteId = site.text("id")
                    val siteDecoder = LocatorDecoder(node, null, siteId)
                    if (!ids.add(siteId)) siteDecoder.invalid("id")
                    siteDecoder.nativeSite(site, siteId)
                }
                NativeSpecEntry(name, sites)
            }
        }
        return LocatorSpecV2(LOCATOR_SCHEMA_VERSION, packageName, signerPolicyId, mode, versions, dex, native)
    }

    fun legacyTarget(json: JsonObject, allowCertificateSha1ByteOffset: Boolean): PinnedDexTarget {
        json.allow("id", "classDescriptor", "methodName", "prototype", "instructionsSize", "registersSize", "sites")
        val id = json.text("id")
        return with(LocatorDecoder(node, id)) {
            val key = DexKey(DexMethodKey(json.owner("classDescriptor"), json.text("methodName")), json.prototype())
            pinnedTarget(json, id, key, legacy = true, allowCertificateSha1ByteOffset = allowCertificateSha1ByteOffset)
        }
    }

    private fun target(json: JsonObject, id: String, mode: SpecMode, ids: MutableSet<String>): DexTargetSpec {
        json.allow("id", "key", "prototype", "codeUnits", "registers", "sites", "site")
        val pinned = json.has("sites")
        if (pinned == json.has("site")) invalid("site")
        if (pinned && mode == SpecMode.PORTABLE) invalid("pin-only fields under portable mode")
        if (!pinned && mode == SpecMode.PINNED) invalid("portable site under pinned mode")
        val key = json["key"].obj("key")
        key.allow("owner", "name")
        val dexKey = DexKey(DexMethodKey(key.owner("owner"), key.text("name")), json.prototype())
        return if (pinned) {
            pinnedTarget(json, id, dexKey, legacy = false, allowCertificateSha1ByteOffset = true, ids = ids)
        } else {
            val site = json["site"].obj("site")
            val siteId = site.text("id")
            val siteDecoder = LocatorDecoder(node, id, siteId)
            if (!ids.add(siteId)) siteDecoder.invalid("id")
            PortableDexTarget(
                id = id,
                key = dexKey,
                codeUnits = json.range("codeUnits", MAX_CODE_UNITS),
                registers = json.range("registers", MAX_REGISTERS.toLong()).let { it.first.toInt()..it.last.toInt() },
                site = siteDecoder.portableSite(site, siteId),
            )
        }
    }

    private fun pinnedTarget(
        json: JsonObject,
        id: String,
        key: DexKey,
        legacy: Boolean,
        allowCertificateSha1ByteOffset: Boolean,
        ids: MutableSet<String>? = null,
    ): PinnedDexTarget {
        val codeUnits = json.nonNegative(if (legacy) "instructionsSize" else "codeUnits")
        val registers = json.nonNegative(if (legacy) "registersSize" else "registers", MAX_REGISTERS)
        val siteIds = HashSet<String>()
        val windows = HashSet<Pair<Int, Int>>()
        val sites = json.array("sites").let { if (legacy) it else it.canonical("id") }.map { value ->
            val site = value.obj("sites")
            val siteId = if (legacy) null else site.text("id")
            val decoder = LocatorDecoder(node, id, siteId)
            if (siteId != null && !siteIds.add(siteId)) decoder.invalid("id")
            if (siteId != null && ids != null && !ids.add(siteId)) decoder.invalid("id")
            val pinned = decoder.pinnedSite(site, siteId, allowCertificateSha1ByteOffset)
            val width = pinned.originalHex.length / 2
            if (pinned.relativeOffset.toLong() + width > codeUnits * 2L ||
                !windows.add(pinned.relativeOffset to width)
            ) LocatorDecoder(node, id, pinned.canonicalId).invalid("relativeOffset")
            pinned
        }
        return PinnedDexTarget(id, key, codeUnits, registers, sites)
    }

    private fun nativeSite(json: JsonObject, id: String): NativePortableSiteSpec {
        json.allow("id", "symbol", "originalHex", "replacementHex", "form")
        val symbol = json.text("symbol")
        val original = json.hex("originalHex").also { if (it.isEmpty()) invalid("originalHex") }
        val replacement = json.hex("replacementHex").also { if (it.isEmpty()) invalid("replacementHex") }
        if (original.length != replacement.length) invalid("replacementHex")
        val form = json.text("form", nonBlank = false)
        if (form != "returnImmediate") fail(DiagnosticCode.UNSUPPORTED_FORM, "form")
        return NativePortableSiteSpec(id, symbol, original, replacement, form)
    }

    private fun pinnedSite(json: JsonObject, id: String?, allowCertificateSha1ByteOffset: Boolean): PinnedDexSite {
        val fields = buildList {
            addAll(listOf("relativeOffset", "originalHex", "replacementHex"))
            if (id != null) add("id")
            if (allowCertificateSha1ByteOffset) add("certificateSha1ByteOffset")
        }
        json.allow(*fields.toTypedArray())
        val offset = json.nonNegative("relativeOffset")
        val original = json.hex("originalHex")
        val replacement = json.hex("replacementHex")
        if (original.length != replacement.length) invalid("replacementHex")
        val certificateOffset = if (json.has("certificateSha1ByteOffset")) {
            json.int("certificateSha1ByteOffset").also {
                if (it !in 0..(replacement.length / 2 - CERTIFICATE_SHA1_SIZE_BYTES)) {
                    invalid("certificateSha1ByteOffset")
                }
            }
        } else null
        return PinnedDexSite(offset, original, replacement, certificateOffset, id)
    }

    private fun portableSite(json: JsonObject, id: String): DexSiteSpec {
        json.allow("id", "form", "original", "replacement", "encoding")
        return when (json.text("form", nonBlank = false)) {
            "returnLiteral" -> {
                val (encoding, range) = when (json.text("encoding")) {
                    "FOUR_BIT" -> ConstEncoding.FOUR_BIT to -8..7
                    "SIXTEEN_BIT" -> ConstEncoding.SIXTEEN_BIT to -32768..32767
                    else -> invalid("encoding")
                }
                val original = json.int("original").also { if (it !in range) invalid("original") }
                val replacement = json.int("replacement").also { if (it !in range) invalid("replacement") }
                ReturnLiteralSite(id, original, replacement, encoding)
            }
            "returnString" -> {
                val encoding = when (json.text("encoding")) {
                    "SHORT" -> ConstEncoding.SHORT
                    "JUMBO" -> ConstEncoding.JUMBO
                    else -> invalid("encoding")
                }
                val original = json.text("original", nonBlank = false).also { if (it.isEmpty()) invalid("original") }
                val replacement = json.text("replacement", nonBlank = false).also { if (it.isEmpty()) invalid("replacement") }
                ReturnStringSite(id, original, replacement, encoding)
            }
            else -> fail(DiagnosticCode.UNSUPPORTED_FORM, "form")
        }
    }

    private fun JsonObject.allow(vararg allowed: String) {
        if (keys.any { it !in allowed }) fail(DiagnosticCode.UNKNOWN_FIELD)
    }

    private fun JsonElement?.obj(field: String): JsonObject = this as? JsonObject ?: invalid(field)

    private fun JsonObject.array(field: String): JsonArray =
        (this[field] as? JsonArray)?.takeIf { it.isNotEmpty() } ?: invalid(field)

    private fun JsonElement?.text(field: String, nonBlank: Boolean = true): String =
        (this as? JsonPrimitive)?.takeIf { it.isString }?.asString
            ?.takeIf { !nonBlank || it.isNotBlank() } ?: invalid(field)

    private fun JsonObject.text(field: String, nonBlank: Boolean = true): String =
        this[field].text(field, nonBlank)

    private fun JsonElement?.int(field: String): Int =
        (this as? JsonPrimitive)?.takeIf { it.isNumber }?.asString?.toIntOrNull() ?: invalid(field)

    private fun JsonObject.int(field: String): Int = this[field].int(field)

    private fun JsonObject.nonNegative(field: String, max: Int = Int.MAX_VALUE): Int =
        int(field).also { if (it !in 0..max) invalid(field) }

    private fun JsonObject.range(field: String, limit: Long): LongRange {
        val values = array(field)
        if (values.size != 2) invalid(field)
        fun bound(value: JsonElement): Long =
            (value as? JsonPrimitive)?.takeIf { it.isNumber }?.asString?.toLongOrNull() ?: invalid(field)
        val min = bound(values[0])
        val max = bound(values[1])
        if (min < 0 || min > max || max > limit) invalid(field)
        return min..max
    }

    private fun JsonObject.prototype(): String = text("prototype").also {
        if (parseDexPrototype(it) == null) invalid("prototype")
    }

    private fun JsonObject.owner(field: String): String = text(field).also {
        if (!it.startsWith('L') || !isDexTypeDescriptor(it)) invalid(field)
    }

    private fun JsonArray.canonical(field: String): List<JsonElement> =
        sortedWith(compareBy<JsonElement> {
            ((it as? JsonObject)?.get(field) as? JsonPrimitive)?.takeIf { value -> value.isString }?.asString.orEmpty()
        }.thenBy { it.orderKey() })

    // Structural tie-breaker for equal or missing identifiers; object field order is immaterial.
    private fun JsonElement.orderKey(): String = when (this) {
        is JsonObject -> keys.sorted().joinToString("", "{", "}") { "${it.length}:$it${this[it]!!.orderKey()}" }
        is JsonArray -> joinToString("", "[", "]") { it.orderKey() }
        is JsonPrimitive -> "${if (isString) 's' else if (isNumber) 'n' else 'b'}${asString.length}:$asString"
        JsonNull -> "null"
    }
    private fun JsonObject.hex(field: String): String = text(field).also {
        if (it.length % 2 != 0 || it.any { char -> char !in '0'..'9' && char !in 'a'..'f' && char !in 'A'..'F' }) {
            invalid(field)
        }
    }

    private fun invalid(field: String): Nothing = fail(DiagnosticCode.INVALID_VALUE, field)

    private fun fail(code: DiagnosticCode, detail: String? = null): Nothing =
        failDiagnostic(ValidationPhase.STRUCTURAL_DECODING, code, node, targetId, siteId, detail)
}
