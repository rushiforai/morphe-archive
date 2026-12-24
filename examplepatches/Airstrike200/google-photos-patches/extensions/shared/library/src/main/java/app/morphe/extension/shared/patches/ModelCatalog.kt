package app.morphe.extension.shared.patches

import java.nio.charset.StandardCharsets

internal const val MDD_GROUPS_XML = "gms_icing_mdd_groups.xml"
internal const val MDD_FILES_XML = "gms_icing_mdd_shared_files.xml"
internal const val MDD_MIGRATIONS_XML = "gms_icing_mdd_migrations.xml"
internal const val STOCK_PHOTOS_PACKAGE = "com.google.android.apps.photos"
internal const val MORPHE_PHOTOS_PACKAGE = "app.morphe.android.apps.photos"

private const val UNKNOWN_GROUP = "unknown"
private const val PROTO_STRING_TAG: Byte = 0x0a
private const val BYTE_MASK = 0xff

// MDD stores protobufs in Latin-1 strings so that every byte survives the round trip.
private val LATIN_1 = StandardCharsets.ISO_8859_1

private val SHARED_FILE_ENTRY = Regex("""<string name="([0-9a-f]{40})\|0">([^<]+)</string>""")
private val DOWNLOAD_FILE_NAME = Regex("""datadownloadfile_\d+""")
private val XML_STRING_ENTRY = Regex("""<string name="([^"]+)">([^<]+)</string>""")
private val XML_STRING_ENTRY_LOOSE = Regex("""<string\s+name="([^"]+)">([^<]+)</string>""")
private val GROUP_NAME_FALLBACK = Regex("""^[\u0000-\u001f]*([a-zA-Z0-9_\-]+)""")
private val URL = Regex("""https?://[^\s\u0000-\u001f"<>()]+""")
private val SHA1 = Regex("""[0-9a-f]{40}""")

// Base64 of protobuf key fragments: the package field for each package, and the GPU group names.
private const val STOCK_KEY_PART = "Eh5jb20uZ29vZ2xlLmFuZHJvaWQuYXBwcy5waG90b3M"
private const val MORPHE_KEY_PART = "Eh5hcHAubW9ycGhlLmFuZHJvaWQuYXBwcy5waG90b3M"
private const val UDON_KEY_PREFIX = "CgR1ZG9u"
private const val PSYDUCK_GPU_KEY = "Cgtwc3lkdWNrX2dwdR"
private const val UNBLUR_V2_GPU_KEY = "Cg11bmJsdXJfdjJfZ3B1"

internal enum class Padding {
    PADDED,
    UNPADDED,
}

/** android.util.Base64, passed in so this file stays free of Android. */
internal interface Base64Codec {
    fun decode(text: String): ByteArray

    /** Without line wrapping. */
    fun encode(bytes: ByteArray, padding: Padding): String
}

// MDD writes keys unpadded; values keep the padding they came with.
private enum class EntryPart {
    KEY,
    VALUE,
}

/** One model file of an MDD group. */
internal data class ModelEntry(val url: String, val filename: String, val sha: String)

/** Every model group in the bundled MDD manifests, and lookups derived from them. */
internal class ModelCatalog(val groups: Map<String, List<ModelEntry>>) {
    val fileToSha: Map<String, String> by lazy {
        groups.values.flatten().associate { it.filename to it.sha }
    }

    val urlToFile: Map<String, String> by lazy {
        groups.values.flatten().associate { it.url to it.filename }
    }

    val fileToUrl: Map<String, String> by lazy {
        urlToFile.entries.associate { (url, file) -> file to url }
    }

    val expectedCount: Int
        get() = urlToFile.size

    companion object {
        fun parse(manifests: Map<String, String>, excluded: Set<String>, codec: Base64Codec) =
            ModelCatalog(
                parseGroups(
                    manifests[MDD_GROUPS_XML],
                    parseShaToFile(manifests[MDD_FILES_XML], codec),
                    excluded,
                    codec,
                )
            )
    }
}

/** Why a groups manifest on disk does or does not fit this install. */
internal enum class GroupsManifestCheck {
    CURRENT,
    WRONG_PACKAGE,
    STALE_GPU_GROUPS,
    MISSING_GPU_GROUPS,
}

/** Whether Photos' GPU model pipeline can run on this device. */
internal enum class GpuClass {
    CAPABLE,

    /** Cannot allocate the GPU buffers Photos' GPU models need; the CPU models are used instead. */
    LOW_TIER,
}

/** Groups never seeded: promo assets that are not models, plus GPU groups on weak GPUs. */
internal fun excludedGroups(gpu: GpuClass): Set<String> =
    when (gpu) {
        GpuClass.CAPABLE -> setOf("stamp_ab_on")
        GpuClass.LOW_TIER -> setOf("stamp_ab_on", "psyduck_gpu", "unblur_v2_gpu")
    }

internal fun checkGroupsManifest(
    content: String,
    packageName: String,
    gpu: GpuClass,
): GroupsManifestCheck {
    val stock = packageName == STOCK_PHOTOS_PACKAGE
    val expected = if (stock) STOCK_KEY_PART else MORPHE_KEY_PART
    val unexpected = if (stock) MORPHE_KEY_PART else STOCK_KEY_PART
    val hasGpuGroups = content.contains(PSYDUCK_GPU_KEY) || content.contains(UNBLUR_V2_GPU_KEY)
    return when {
        !content.contains(expected) || content.contains(UDON_KEY_PREFIX + unexpected) ->
            GroupsManifestCheck.WRONG_PACKAGE
        gpu == GpuClass.LOW_TIER && hasGpuGroups -> GroupsManifestCheck.STALE_GPU_GROUPS
        gpu == GpuClass.CAPABLE && !hasGpuGroups -> GroupsManifestCheck.MISSING_GPU_GROUPS
        else -> GroupsManifestCheck.CURRENT
    }
}

/**
 * The bundled manifest [fileName] rewritten for [packageName], without excluded groups and
 * duplicate keys; null when it needs no change.
 */
internal fun rewriteManifest(
    fileName: String,
    content: String,
    packageName: String,
    excluded: Set<String>,
    codec: Base64Codec,
): String? {
    val matches = XML_STRING_ENTRY_LOOSE.findAll(content).toList()
    if (matches.isEmpty()) {
        return null
    }
    val kept =
        matches
            .map { it.groupValues[1] to it.groupValues[2] }
            .filterNot { (key, _) ->
                fileName == MDD_GROUPS_XML && isExcludedKey(key, excluded, codec)
            }
    val retargeted = kept.map { (key, value) ->
        retargetBase64(key, packageName, EntryPart.KEY, codec) to
            retargetBase64(value, packageName, EntryPart.VALUE, codec)
    }
    // Later duplicates win, at the position of the first.
    val entries = retargeted.toMap()
    val changed = kept.size < matches.size || kept != retargeted
    val unchanged = !changed && entries.size >= countStringEntries(content)
    return if (unchanged) {
        null
    } else {
        entries.entries.joinToString(
            separator = "",
            prefix = "<?xml version='1.0' encoding='utf-8'?>\n<map>\n",
            postfix = "</map>\n",
        ) { (key, value) ->
            """    <string name="$key">$value</string>""" + "\n"
        }
    }
}

private fun parseShaToFile(sharedFilesXml: String?, codec: Base64Codec): Map<String, String> =
    SHARED_FILE_ENTRY.findAll(sharedFilesXml.orEmpty())
        .mapNotNull { match ->
            val decoded = decodeLatin1(match.groupValues[2].trim(), codec)
            decoded?.let { DOWNLOAD_FILE_NAME.find(it)?.value }?.let { match.groupValues[1] to it }
        }
        .toMap()

private fun parseGroups(
    groupsXml: String?,
    shaToFile: Map<String, String>,
    excluded: Set<String>,
    codec: Base64Codec,
): Map<String, List<ModelEntry>> {
    if (groupsXml == null || shaToFile.isEmpty()) {
        return emptyMap()
    }
    val groups = LinkedHashMap<String, List<ModelEntry>>()
    for (match in XML_STRING_ENTRY.findAll(groupsXml)) {
        val name = groupName(match.groupValues[1].trim(), codec)
        val entries =
            decodeLatin1(match.groupValues[2].trim(), codec)?.let { groupEntries(it, shaToFile) }
        if (name !in excluded && !entries.isNullOrEmpty()) {
            groups[name] = entries
        }
    }
    return groups
}

private fun groupName(keyBase64: String, codec: Base64Codec): String {
    val raw = runCatching { codec.decode(keyBase64) }.getOrNull() ?: return UNKNOWN_GROUP
    val length = if (raw.size > 2) raw[1].toInt() and BYTE_MASK else 0
    // A key starts with field 1, the group name, as a length-prefixed string.
    val prefixed = raw.size > 2 && raw[0] == PROTO_STRING_TAG && raw.size >= 2 + length
    return if (prefixed) {
        String(raw, 2, length, LATIN_1)
    } else {
        GROUP_NAME_FALLBACK.find(String(raw, LATIN_1))?.groupValues?.get(1) ?: UNKNOWN_GROUP
    }
}

private fun groupEntries(decoded: String, shaToFile: Map<String, String>): List<ModelEntry> {
    val urls = URL.findAll(decoded).toList()
    return urls.mapIndexedNotNull { index, url ->
        val end = urls.getOrNull(index + 1)?.range?.first ?: decoded.length
        val sha = SHA1.find(decoded.substring(url.range.last + 1, end))?.value
        val filename = sha?.let(shaToFile::get)
        if (sha != null && filename != null) ModelEntry(url.value, filename, sha) else null
    }
}

private fun isExcludedKey(keyBase64: String, excluded: Set<String>, codec: Base64Codec): Boolean {
    val decoded = decodeLatin1(keyBase64, codec) ?: return false
    return excluded.any(decoded::contains)
}

private fun retargetBase64(
    base64: String,
    packageName: String,
    part: EntryPart,
    codec: Base64Codec,
): String {
    val decoded = decodeLatin1(base64, codec)?.takeIf { base64.isNotEmpty() } ?: return base64
    val retargeted = retargetPackage(decoded, packageName)
    if (retargeted == decoded) {
        return base64
    }
    val padding =
        if (part == EntryPart.VALUE && base64.endsWith("=")) Padding.PADDED else Padding.UNPADDED
    return runCatching { codec.encode(retargeted.toByteArray(LATIN_1), padding) }
        .getOrDefault(base64)
}

// Only same-length names keep the protobuf length prefixes valid.
private fun retargetPackage(decoded: String, packageName: String): String =
    when {
        packageName == STOCK_PHOTOS_PACKAGE ->
            decoded.replace(MORPHE_PHOTOS_PACKAGE, STOCK_PHOTOS_PACKAGE)
        packageName == MORPHE_PHOTOS_PACKAGE ->
            decoded.replace(STOCK_PHOTOS_PACKAGE, MORPHE_PHOTOS_PACKAGE)
        packageName.length == STOCK_PHOTOS_PACKAGE.length ->
            decoded
                .replace(MORPHE_PHOTOS_PACKAGE, packageName)
                .replace(STOCK_PHOTOS_PACKAGE, packageName)
        else -> decoded
    }

private fun decodeLatin1(base64: String, codec: Base64Codec): String? =
    runCatching { String(codec.decode(base64), LATIN_1) }.getOrNull()

private fun countStringEntries(content: String): Int =
    Regex("<string ", RegexOption.LITERAL).findAll(content).count()
