package app.fxaccent.patches.firefox.accent

import java.io.ByteArrayOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder

/**
 * Writes a resource table (the format of `resources.arsc`) that holds only colors of the app, by their ids,
 * as references to system colors. [RuntimeExtension] loads it as a `ResourcesLoader`: a loader overrides the
 * resources of the app that have the same id and an equal configuration, so every configuration of the APK
 * that has a recolored color gets the same configuration here.
 *
 * Format: frameworks/base/libs/androidfw/include/androidfw/ResourceTypes.h.
 */
internal object SystemColorTable {

    /** The configurations used: the night mode and the minimum SDK version qualifiers. */
    data class Config(val night: Boolean, val sdk: Int)

    /**
     * @param entry The entry index of the color: the low 16 bits of its id.
     * @param name The name of the color.
     * @param systemColorId The id of the system color (android.R.color) it refers to.
     */
    data class Entry(val config: Config, val entry: Int, val name: String, val systemColorId: Int)

    private const val RES_STRING_POOL_TYPE = 0x0001
    private const val RES_TABLE_TYPE = 0x0002
    private const val RES_TABLE_PACKAGE_TYPE = 0x0200
    private const val RES_TABLE_TYPE_TYPE = 0x0201
    private const val RES_TABLE_TYPE_SPEC_TYPE = 0x0202

    private const val UTF8_FLAG = 0x100
    private const val NO_ENTRY = -1
    private const val TYPE_REFERENCE = 0x01
    private const val CONFIG_SIZE = 64
    private const val UI_MODE_NIGHT_YES = 0x20

    // ResTable_config change flags, for the type spec.
    private const val CONFIG_VERSION = 0x0400
    private const val CONFIG_UI_MODE = 0x1000

    fun build(packageName: String, packageId: Int, colorTypeId: Int, entries: List<Entry>): ByteArray {
        require(entries.isNotEmpty())
        val keys = entries.map { it.name }.distinct()
        val keyIndex = keys.withIndex().associate { (index, name) -> name to index }
        val entryCount = entries.maxOf { it.entry } + 1
        val byConfig = entries.groupBy { it.config }.toSortedMap(compareBy({ it.night }, { it.sdk }))

        // Only the color type has entries. The names of the other types are never looked up.
        val typeNames = (1..colorTypeId).map { if (it == colorTypeId) "color" else "fxaccent_unused_$it" }

        val typeSpec = chunk(RES_TABLE_TYPE_SPEC_TYPE, 16) {
            put(colorTypeId.toByte())
            put(0) // res0
            putShort(byConfig.size.toShort()) // typesCount
            putInt(entryCount)
        }.let { header ->
            val defined = entries.map { it.entry }.toSet()
            header + ByteBuffer.allocate(4 * entryCount).order(ByteOrder.LITTLE_ENDIAN).apply {
                repeat(entryCount) { putInt(if (it in defined) CONFIG_VERSION or CONFIG_UI_MODE else 0) }
            }.array()
        }.withSize()

        val types = byConfig.map { (config, configEntries) -> type(colorTypeId, entryCount, config, configEntries, keyIndex) }

        val typeStrings = stringPool(typeNames)
        val keyStrings = stringPool(keys)

        val packageHeaderSize = 288
        val packageBody = typeStrings + keyStrings + typeSpec + types.fold(ByteArray(0)) { all, type -> all + type }
        val packageChunk = chunk(RES_TABLE_PACKAGE_TYPE, packageHeaderSize) {
            putInt(packageId)
            val name = packageName.toCharArray()
            repeat(128) { putChar(if (it < name.size) name[it] else '\u0000') }
            putInt(packageHeaderSize) // typeStrings
            putInt(typeNames.size) // lastPublicType
            putInt(packageHeaderSize + typeStrings.size) // keyStrings
            putInt(keys.size) // lastPublicKey
            putInt(0) // typeIdOffset
        }.plus(packageBody).withSize()

        return chunk(RES_TABLE_TYPE, 12) {
            putInt(1) // packageCount
        }.plus(stringPool(listOf(""))).plus(packageChunk).withSize()
    }

    private fun type(
        typeId: Int,
        entryCount: Int,
        config: Config,
        entries: List<Entry>,
        keyIndex: Map<String, Int>,
    ): ByteArray {
        val headerSize = 20 + CONFIG_SIZE
        val byEntry = entries.associateBy { it.entry }
        val values = ByteBuffer.allocate(16 * byEntry.size).order(ByteOrder.LITTLE_ENDIAN)
        val offsets = ByteBuffer.allocate(4 * entryCount).order(ByteOrder.LITTLE_ENDIAN)
        for (index in 0 until entryCount) {
            val entry = byEntry[index]
            if (entry == null) {
                offsets.putInt(NO_ENTRY)
                continue
            }
            offsets.putInt(values.position())
            // ResTable_entry
            values.putShort(8)
            values.putShort(0)
            values.putInt(keyIndex.getValue(entry.name))
            // Res_value
            values.putShort(8)
            values.put(0)
            values.put(TYPE_REFERENCE.toByte())
            values.putInt(entry.systemColorId)
        }

        return chunk(RES_TABLE_TYPE_TYPE, headerSize) {
            put(typeId.toByte())
            put(0) // flags
            putShort(0) // reserved
            putInt(entryCount)
            putInt(headerSize + 4 * entryCount) // entriesStart
            // ResTable_config: only the size, the SDK version and the night mode are set.
            val start = position()
            putInt(CONFIG_SIZE)
            position(start + 24)
            putShort(config.sdk.toShort())
            position(start + 29)
            put((if (config.night) UI_MODE_NIGHT_YES else 0).toByte())
            position(start + CONFIG_SIZE)
        }.plus(offsets.array()).plus(values.array()).withSize()
    }

    /** A string pool of UTF-8 strings. */
    private fun stringPool(strings: List<String>): ByteArray {
        val data = ByteArrayOutputStream()
        val offsets = strings.map { string ->
            val offset = data.size()
            val bytes = string.toByteArray(Charsets.UTF_8)
            writeLength(data, string.length)
            writeLength(data, bytes.size)
            data.write(bytes)
            data.write(0)
            offset
        }
        while (data.size() % 4 != 0) data.write(0)

        val headerSize = 28
        return chunk(RES_STRING_POOL_TYPE, headerSize) {
            putInt(strings.size)
            putInt(0) // styleCount
            putInt(UTF8_FLAG)
            putInt(headerSize + 4 * strings.size) // stringsStart
            putInt(0) // stylesStart
        }.plus(ByteBuffer.allocate(4 * strings.size).order(ByteOrder.LITTLE_ENDIAN).apply {
            offsets.forEach { putInt(it) }
        }.array()).plus(data.toByteArray()).withSize()
    }

    private fun writeLength(out: ByteArrayOutputStream, length: Int) {
        require(length < 0x8000)
        if (length > 0x7F) out.write(((length shr 8) and 0x7F) or 0x80)
        out.write(length and 0xFF)
    }

    /**
     * A chunk header (type, header size, size to fill in later) followed by the rest of the header.
     * Its size is set by [withSize] once the chunk is complete.
     */
    private fun chunk(type: Int, headerSize: Int, header: ByteBuffer.() -> Unit): ByteArray =
        ByteBuffer.allocate(headerSize).order(ByteOrder.LITTLE_ENDIAN).apply {
            putShort(type.toShort())
            putShort(headerSize.toShort())
            putInt(0)
            header()
            check(position() == headerSize) { "Header of chunk 0x%04x is ${position()}, not $headerSize".format(type) }
        }.array()

    /** Sets the size of the chunk that starts the array to the size of the array. */
    private fun ByteArray.withSize(): ByteArray = also {
        ByteBuffer.wrap(this).order(ByteOrder.LITTLE_ENDIAN).putInt(4, size)
    }
}
