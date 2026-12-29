package app.morphe.patches.antigravity

import app.antigravitypatch.isLiteralColor
import app.antigravitypatch.systemColorForSdk
import app.morphe.patcher.patch.ResourcePatchContext
import com.reandroid.arsc.chunk.xml.AndroidManifestBlock
import com.reandroid.arsc.chunk.xml.ResXmlAttribute
import com.reandroid.arsc.chunk.xml.ResXmlElement
import com.reandroid.arsc.value.DataType
import org.w3c.dom.Document
import org.w3c.dom.Element
import java.io.File
import java.io.RandomAccessFile
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.zip.ZipFile

/** デコード済みの文書とバイナリ形式のマニフェストに共通する編集操作。 */
internal interface ManifestElement {
    val tag: String
    /** android 名前空間の属性値を返す。未指定の場合や文字列リテラル以外の場合は空文字列を返す。 */
    fun android(name: String): String
    fun hasAndroid(name: String): Boolean
    fun setAndroid(name: String, value: String)
    fun setAndroidBoolean(name: String, value: Boolean)
    fun setAndroidInt(name: String, value: Int)
    /** splitTypes などの属性を名前空間にかかわらずローカル名で削除する。 */
    fun removeAttribute(localName: String)
    fun attribute(name: String): String
    fun setAttribute(name: String, value: String)
    fun addChild(tag: String): ManifestElement
    fun children(tag: String): List<ManifestElement>
    fun remove()
}

internal interface ManifestDocument {
    val root: ManifestElement
    /** [tag] に一致する要素を文書順に返す。「*」はすべての要素を表す。 */
    fun elements(tag: String): List<ManifestElement>
}

/**
 * パッチ対象の APK の AndroidManifest.xml を編集する。
 *
 * リソースをデコードしない場合はバイナリのまま編集し、APK 直下のマニフェストを差し替える。
 * これにより、端末のメモリを圧迫する resources.arsc 全体の展開を省ける。
 * 他のパッチのためにデコード済みの場合は、その文書を編集する。
 */
@Suppress("DEPRECATION")
internal fun ResourcePatchContext.editManifest(block: (ManifestDocument) -> Unit) {
    if (!usesBinaryManifest()) {
        @Suppress("DEPRECATION")
        document("AndroidManifest.xml").use { block(DomManifest(it)) }
        return
    }
    @Suppress("DEPRECATION")
    val root = get(ROOT_PROBE, false).parentFile
    val edited = root.resolve("AndroidManifest.xml")
    val bytes = if (edited.isFile) edited.readBytes() else ZipFile(inputApk()).use { zip ->
        zip.getInputStream(checkNotNull(zip.getEntry("AndroidManifest.xml")) { "APK has no manifest" }).readBytes()
    }
    val manifest = AndroidManifestBlock.load(bytes.inputStream())
    block(BinaryManifest(manifest))
    manifest.refreshFull()
    edited.writeBytes(manifest.bytes)
}

/** リソースをデコードせずマニフェストをバイナリ形式で編集するかを返す。 */
@Suppress("DEPRECATION")
internal fun ResourcePatchContext.usesBinaryManifest(): Boolean = listDecodableFiles("AndroidManifest.xml").isEmpty()

/**
 * マニフェストの変更に合わせ、リソーステーブルのパッケージ名を直接書き換える。
 * テーブル全体の解析を避け、パッケージヘッダー内の固定長の名前だけを変更する。
 */
@Suppress("DEPRECATION")
internal fun ResourcePatchContext.renameRawTablePackage(from: String, to: String) {
    check(usesBinaryManifest())
    require(to.length < 128)
    @Suppress("DEPRECATION")
    val table = get("resources.arsc")
    var renamed = 0
    RandomAccessFile(table, "rw").use { file ->
        val bytes = ByteArray(256)
        RawTable(file).forEachPackage { position, _, _ ->
            file.seek(position + PACKAGE_NAME_OFFSET)
            file.readFully(bytes)
            if (String(bytes, Charsets.UTF_16LE).substringBefore('\u0000') == from) {
                file.seek(position + PACKAGE_NAME_OFFSET)
                file.write(to.toByteArray(Charsets.UTF_16LE).copyOf(256))
                renamed++
            }
        }
    }
    check(renamed == 1) { "Expected one resource package named $from, renamed $renamed" }
}

/** 元の最小 SDK が 34 のため、既定の構成に組み込まれたシステム色も置換する。 */
@Suppress("DEPRECATION")
internal fun ResourcePatchContext.remapRawTableApi34Colors() {
    check(usesBinaryManifest())
    @Suppress("DEPRECATION")
    val table = get("resources.arsc")
    val replacedCount = RandomAccessFile(table, "rw").use { RawTable(it).remapColors() }
    check(replacedCount > 0) { "Android 14 のシステム色への参照が見つかりません" }
}

/** ResTable_package のチャンクヘッダーとパッケージ ID に続く UTF-16 名の位置。 */
private const val PACKAGE_NAME_OFFSET = 12
private const val RES_TABLE_PACKAGE_TYPE = 0x0200
private const val RES_TABLE_TYPE_TYPE = 0x0201
private const val FLAG_SPARSE = 0x01
private const val FLAG_OFFSET16 = 0x02
private const val FLAG_COMPLEX = 0x0001
private const val FLAG_COMPACT = 0x0008
private const val TYPE_REFERENCE = 0x01
private const val TYPE_INT_COLOR_ARGB8 = 0x1c

/** チャンクの境界はすべてファイル先頭からの位置で管理し、読み取り領域を使い回す。 */
private class RawTable(private val file: RandomAccessFile) {
    private val buffer = ByteBuffer.allocate(20).order(ByteOrder.LITTLE_ENDIAN)
    private val offsets = ByteBuffer.allocate(4096).order(ByteOrder.LITTLE_ENDIAN)

    private fun read(position: Long, length: Int): ByteBuffer {
        file.seek(position)
        file.readFully(buffer.array(), 0, length)
        return buffer
    }

    private fun ByteBuffer.u16(index: Int) = getShort(index).toInt() and 0xffff
    private fun ByteBuffer.u32(index: Int) = getInt(index).toLong() and 0xffffffffL

    private fun forEachChunk(start: Long, end: Long, type: Int, visit: (Long, Int, Long) -> Unit) {
        var position = start
        while (position < end) {
            check(position + 8 <= end) { "チャンクヘッダーが途中で切れています" }
            val chunk = read(position, 8)
            val headerSize = chunk.u16(2)
            val next = position + chunk.u32(4)
            check(headerSize >= 8 && position + headerSize <= next && next <= end) { "チャンクのサイズが不正です" }
            if (chunk.u16(0) == type) visit(position, headerSize, next)
            position = next
        }
    }

    fun forEachPackage(visit: (Long, Int, Long) -> Unit) {
        val header = read(0, 12)
        val start = header.u16(2).toLong()
        val end = header.u32(4)
        check(header.u16(0) == 0x0002 && start in 12L..end && end == file.length()) { "リソーステーブルが不正です" }
        forEachChunk(start, end, RES_TABLE_PACKAGE_TYPE) { position, headerSize, next ->
            check(headerSize >= PACKAGE_NAME_OFFSET + 256) { "パッケージ名の領域が不足しています" }
            visit(position, headerSize, next)
        }
    }

    fun remapColors(): Int {
        var replaced = 0
        forEachPackage { position, headerSize, end ->
            forEachChunk(position + headerSize, end, RES_TABLE_TYPE_TYPE) { start, typeHeaderSize, next ->
                replaced += remapType(start, typeHeaderSize, next)
            }
        }
        return replaced
    }

    private fun remapType(position: Long, headerSize: Int, end: Long): Int {
        check(headerSize >= 20)
        val header = read(position, 20)
        val flags = header.get(9).toInt()
        val sparse = flags and FLAG_SPARSE != 0
        val width = if (!sparse && flags and FLAG_OFFSET16 != 0) 2 else 4
        val count = header.getInt(12)
        val entries = position + header.u32(16)
        var index = position + headerSize
        val indexEnd = index + count.toLong() * width
        check(count >= 0 && indexEnd <= entries && entries <= end) {
            "エントリーのオフセット表が不正です"
        }

        // 大きなオフセット表も固定長のバッファーに分けて読み込む。
        var replaced = 0
        while (index < indexEnd) {
            val length = minOf(offsets.capacity().toLong(), indexEnd - index).toInt()
            file.seek(index)
            file.readFully(offsets.array(), 0, length)
            for (i in 0 until length step width) {
                // 疎な表はエントリー番号と 4 バイト単位のオフセットの組。
                val offset = when {
                    sparse -> offsets.u16(i + 2) * 4L
                    width == 2 -> {
                        val value = offsets.u16(i)
                        if (value == 0xffff) continue
                        value * 4L
                    }
                    else -> {
                        val value = offsets.u32(i)
                        if (value == 0xffffffffL) continue
                        value
                    }
                }
                replaced += remapEntry(entries + offset, end)
            }
            index += length
        }
        return replaced
    }

    private fun remapEntry(position: Long, end: Long): Int {
        check(position + 8 <= end)
        val entry = read(position, 8)
        val flags = entry.u16(2)
        if (flags and FLAG_COMPACT != 0) {
            check(flags and FLAG_COMPLEX == 0)
            // 短縮形式の先頭 3 バイトはキーとフラグ。型とデータの位置は通常の Res_value と同じ。
            return remapReference(position, entry)
        }
        val size = entry.u16(0)
        val values = position + size
        check(size >= 8 && values <= end)
        if (flags and FLAG_COMPLEX == 0) {
            check(values + 8 <= end)
            return remapValue(values)
        }

        // 親 ID と各 ResTable_map の名前はそのまま残し、値だけを調べる。
        check(size >= 16)
        val count = read(position + 12, 4).u32(0)
        check(values + count * 12 <= end)
        var replaced = 0
        for (i in 0L until count) replaced += remapValue(values + i * 12 + 4)
        return replaced
    }

    private fun remapValue(position: Long): Int {
        val value = read(position, 8)
        if (value.u16(0) != 8 || value.get(2).toInt() != 0) return 0
        return remapReference(position, value)
    }

    private fun remapReference(position: Long, value: ByteBuffer): Int {
        if (value.get(3).toInt() != TYPE_REFERENCE) return 0
        val id = value.getInt(4)
        val mapped = systemColorForSdk(id, 33)
        if (mapped == id) return 0
        val literal = isLiteralColor(id, mapped)
        if (literal) value.put(3, TYPE_INT_COLOR_ARGB8.toByte())
        value.putInt(4, mapped)
        val start = if (literal) 3 else 4
        file.seek(position + start)
        file.write(value.array(), start, 8 - start)
        return 1
    }
}

private const val ROOT_PROBE = "geminipatch-manifest.probe"

/** 未デコードのリソースを扱うパッチから直接参照できない入力 APK を探す。 */
@Suppress("DEPRECATION")
internal fun ResourcePatchContext.inputApk(): File {
    fun hasManifest(file: File) = file.isFile && runCatching {
        ZipFile(file).use { it.getEntry("AndroidManifest.xml") != null }
    }.getOrDefault(false)

    fun files(owner: Any): Sequence<Any?> = generateSequence<Class<*>>(owner.javaClass) { it.superclass }
        .flatMap { it.declaredFields.asSequence() }
        .filterNot { java.lang.reflect.Modifier.isStatic(it.modifiers) }
        .map { field -> runCatching { field.isAccessible = true; field.get(owner) }.getOrNull() }

    // コンテキストの設定またはリソース処理クラスから PatcherConfig.apkFile をたどる。
    val candidates = files(this).flatMap { value ->
        when (value) {
            is File -> sequenceOf(value)
            null, is String, is Number, is Boolean -> emptySequence()
            else -> if (value.javaClass.name.startsWith("app.morphe.patcher.")) files(value).filterIsInstance<File>() else emptySequence()
        }
    }.filter(::hasManifest).distinct().toList()
    return candidates.singleOrNull() ?: error("Could not locate the input APK to edit its manifest (${candidates.size} candidates)")
}

private const val ANDROID_NS = "http://schemas.android.com/apk/res/android"

private class DomManifest(private val document: Document) : ManifestDocument {
    override val root: ManifestElement = DomElement(document.documentElement)
    override fun elements(tag: String): List<ManifestElement> = document.getElementsByTagName(tag).let { nodes ->
        (0 until nodes.length).map { DomElement(nodes.item(it) as Element) }
    }
}

private class DomElement(private val element: Element) : ManifestElement {
    override val tag: String get() = element.tagName
    override fun android(name: String) = element.getAttributeNS(ANDROID_NS, name).ifEmpty { element.getAttribute("android:$name") }
    override fun hasAndroid(name: String) = element.hasAttributeNS(ANDROID_NS, name) || element.hasAttribute("android:$name")
    override fun setAndroid(name: String, value: String) = element.setAttribute("android:$name", value)
    override fun setAndroidBoolean(name: String, value: Boolean) = element.setAttribute("android:$name", value.toString())
    override fun setAndroidInt(name: String, value: Int) = setAndroid(name, value.toString())
    override fun removeAttribute(localName: String) {
        element.removeAttributeNS(ANDROID_NS, localName)
        element.removeAttribute("android:$localName")
        element.removeAttribute(localName)
    }
    override fun attribute(name: String): String = element.getAttribute(name)
    override fun setAttribute(name: String, value: String) = element.setAttribute(name, value)
    override fun addChild(tag: String): ManifestElement =
        DomElement(element.ownerDocument.createElement(tag).also { element.appendChild(it) })
    override fun children(tag: String): List<ManifestElement> = (0 until element.childNodes.length)
        .map { element.childNodes.item(it) }.filterIsInstance<Element>().filter { it.tagName == tag }.map(::DomElement)
    override fun remove() { element.parentNode?.removeChild(element) }
}

private class BinaryManifest(private val manifest: AndroidManifestBlock) : ManifestDocument {
    override val root: ManifestElement = BinaryElement(manifest.manifestElement)
    override fun elements(tag: String): List<ManifestElement> {
        val result = mutableListOf<ManifestElement>()
        fun visit(element: ResXmlElement) {
            if (tag == "*" || element.name == tag) result.add(BinaryElement(element))
            element.elements.forEach { visit(it as ResXmlElement) }
        }
        visit(manifest.manifestElement)
        return result
    }
}

/** Android のバージョン間で共通のフレームワーク属性 ID。 */
private val ANDROID_IDS = mapOf(
    "label" to 0x01010001,
    "name" to 0x01010003,
    "permission" to 0x01010006,
    "readPermission" to 0x01010007,
    "writePermission" to 0x01010008,
    "enabled" to 0x0101000e,
    "exported" to 0x01010010,
    "targetActivity" to 0x01010202,
    "minSdkVersion" to 0x0101020c,
    "authorities" to 0x01010018,
    "priority" to 0x0101001c,
    "value" to 0x01010024,
)

private class BinaryElement(private val element: ResXmlElement) : ManifestElement {
    override val tag: String get() = element.name
    private fun id(name: String) = ANDROID_IDS[name] ?: error("Unsupported manifest attribute android:$name")
    private fun find(name: String): ResXmlAttribute? = element.searchAttributeByResourceId(id(name))
    override fun android(name: String): String = find(name)?.takeIf { it.dataType == DataType.STRING }?.dataAsString ?: ""
    override fun hasAndroid(name: String) = find(name) != null
    override fun setAndroid(name: String, value: String) = element.getOrCreateAndroidAttribute(name, id(name)).setDataAsString(value)
    override fun setAndroidBoolean(name: String, value: Boolean) = element.getOrCreateAndroidAttribute(name, id(name)).setValueAsBoolean(value)
    override fun setAndroidInt(name: String, value: Int) {
        element.getOrCreateAndroidAttribute(name, id(name)).apply {
            setDataType(DataType.DEC)
            setData(value)
        }
    }
    override fun removeAttribute(localName: String) { element.removeAttributeIf { it.name == localName } }
    override fun attribute(name: String): String =
        element.searchAttributeByName(name)?.takeIf { it.uri.isNullOrEmpty() && it.dataType == DataType.STRING }?.dataAsString ?: ""
    override fun setAttribute(name: String, value: String) {
        val attribute = element.searchAttributeByName(name)?.takeIf { it.uri.isNullOrEmpty() }
            ?: error("Missing manifest attribute $name")
        attribute.setDataAsString(value)
    }
    override fun addChild(tag: String): ManifestElement = BinaryElement(element.newElement(tag))
    override fun children(tag: String): List<ManifestElement> =
        element.elements.asSequence().map { it as ResXmlElement }.filter { it.name == tag }.map(::BinaryElement).toList()
    override fun remove() { check(element.removeSelf()) { "Could not remove manifest element ${element.name}" } }
}
