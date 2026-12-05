package dev.utaa.linimal.patches.core

import app.morphe.patcher.patch.ApkArchitecture
import app.morphe.patcher.patch.PatchAvailability
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch
import dev.utaa.linimal.patches.shared.Constants
import dev.utaa.linimal.patches.status.PatchId
import dev.utaa.linimal.patches.status.patchStatusCollector
import org.xml.sax.Attributes
import org.xml.sax.helpers.DefaultHandler
import java.io.File
import java.io.InputStream
import javax.xml.XMLConstants
import javax.xml.parsers.SAXParserFactory

private const val PUBLIC_XML_PATH = "res/values/public.xml"

/**
 * 対象 APK の `res/values/public.xml` から読み込んだ `(type, name) -> resourceId` の参照テーブル。
 *
 * <p>各機能パッチは `0x7f......` の数値をソースへ直書きせず、ここから名前で ID を引きます。
 * LINE のバージョン更新で resource ID が振り直されても、名前が残る限り自動的に追従できます。</p>
 */
internal object LinimalResourceIds {
    @Volatile
    private var entries: Map<Pair<String, String>, Int> = emptyMap()

    fun reset() {
        entries = emptyMap()
    }

    fun loadFromPublicXml(file: File): Int {
        require(file.isFile) { "public.xml does not exist: ${file.path}" }
        return file.inputStream().buffered().use(::loadFromStream)
    }

    fun loadFromStream(input: InputStream): Int {
        val parsed = parsePublicXml(input)
        entries = parsed
        return parsed.size
    }

    /** 単体テスト用に任意の `(type, name) -> id` マップを流し込みます。 */
    fun loadFromMap(map: Map<Pair<String, String>, Int>) {
        entries = HashMap(map)
    }

    fun size(): Int = entries.size

    fun idOrNull(type: String, name: String): Int? = entries[type to name]

    fun drawable(name: String): Int? = idOrNull("drawable", name)

    fun id(name: String): Int? = idOrNull("id", name)

    fun layout(name: String): Int? = idOrNull("layout", name)

    fun raw(name: String): Int? = idOrNull("raw", name)

    fun string(name: String): Int? = idOrNull("string", name)
}

internal fun parsePublicXml(input: InputStream): Map<Pair<String, String>, Int> {
    val factory = SAXParserFactory.newInstance().apply {
        isNamespaceAware = false
        isValidating = false
        setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true)
        setFeature("http://apache.org/xml/features/disallow-doctype-decl", true)
        setFeature("http://xml.org/sax/features/external-general-entities", false)
        setFeature("http://xml.org/sax/features/external-parameter-entities", false)
    }
    val parsed = HashMap<Pair<String, String>, Int>(16384)
    val handler = object : DefaultHandler() {
        override fun startElement(uri: String?, localName: String?, qName: String?, attributes: Attributes?) {
            if (qName != "public" || attributes == null) return
            val type = attributes.getValue("type")?.takeIf { it.isNotEmpty() } ?: return
            val name = attributes.getValue("name")?.takeIf { it.isNotEmpty() } ?: return
            val rawId = attributes.getValue("id")?.takeIf { it.isNotEmpty() } ?: return
            val id = parseResourceId(rawId) ?: return
            val key = type to name
            val existing = parsed.putIfAbsent(key, id)
            require(existing == null || existing == id) {
                "Duplicate public.xml entry ($type/$name) with conflicting IDs: $existing vs $id"
            }
        }
    }
    factory.newSAXParser().parse(input, handler)
    return parsed
}

internal fun parseResourceId(raw: String): Int? {
    val trimmed = raw.trim()
    return when {
        trimmed.startsWith("0x", ignoreCase = true) ->
            trimmed.substring(2).toUIntOrNull(16)?.toInt()
        else ->
            trimmed.toIntOrNull()
    }
}

/**
 * 全機能 bytecode パッチの実行前に `res/values/public.xml` を読み取り専用で読み込み、
 * リソース名から ID を引けるようにします。APK の resource は変更しません。
 */
val linimalResourceCatalogPatch = resourcePatch(
    name = "Linimal resource catalog",
    description = "対象 APK の public.xml からリソース名と ID の対応を読み込みます。",
) {
    compatibleWith(Constants.LINE_COMPATIBILITY)
    availability { _, architecture ->
        if (architecture == ApkArchitecture.ARM64_V8A) {
            PatchAvailability.REQUIRED
        } else {
            PatchAvailability.UNAVAILABLE
        }
    }
    dependsOn(linimalManifestComponentRegistrationPatch)

    execute {
        LinimalResourceIds.reset()
        val count = try {
            val publicXml = get(PUBLIC_XML_PATH, copy = false)
            LinimalResourceIds.loadFromPublicXml(publicXml)
        } catch (error: Exception) {
            patchStatusCollector.record(
                patchId = PatchId.RESOURCE_CATALOG,
                expectedTargetCount = 1,
                actualTargetCount = 0,
                reason = "ResourceCatalogReadFailed",
            )
            throw PatchException("Cannot read $PUBLIC_XML_PATH for resource ID resolution.", error)
        }

        if (count == 0) {
            patchStatusCollector.record(
                patchId = PatchId.RESOURCE_CATALOG,
                expectedTargetCount = 1,
                actualTargetCount = 0,
                reason = "ResourceCatalogEmpty",
            )
            throw PatchException("$PUBLIC_XML_PATH contained no <public> resource entries.")
        }

        patchStatusCollector.record(
            patchId = PatchId.RESOURCE_CATALOG,
            expectedTargetCount = 1,
            actualTargetCount = 1,
            reason = "ResourceCatalogLoaded",
        )
    }
}
