/*
 * Copyright 2026 smtgpm.
 * https://github.com/smtgpm/morphe-patches-smtgpm
 *
 * See the included NOTICE file for GPLv3 Section 7 terms.
 */

package app.smtgpm.patches.belote.shared.il2cpp

import java.nio.ByteBuffer
import java.nio.ByteOrder

internal class TargetException(message: String) : Exception(message)

/** IL2CPP global-metadata.dat reader, versions 29, 31 and compact 39. */
internal class Metadata(bytes: ByteArray) {
    private val buf: ByteBuffer = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN)
    val version: Int
    private val compact get() = version == 39
    private fun ushort(offset: Int) = buf.getShort(offset).toInt() and 0xffff

    class Type(
        val index: Int, val name: String, val namespace: String,
        val fieldStart: Int, val methodStart: Int, val nestedStart: Int,
        val methodCount: Int, val fieldCount: Int, val nestedCount: Int,
    ) {
        var fullName: String = if (namespace.isEmpty()) name else "$namespace.$name"
    }

    class Method(val name: String, val token: Int, val argc: Int)

    val types: List<Type>
    private val images: List<Triple<String, Int, Int>>
    private val sections = HashMap<String, Pair<Int, Int>>()

    init {
        if (buf.getInt(0) != 0xFAB11BAF.toInt()) {
            throw TargetException("global-metadata.dat is not plain IL2CPP metadata (encrypted?)")
        }
        version = buf.getInt(4)
        if (version !in listOf(29, 31, 39)) throw TargetException("Unsupported IL2CPP metadata version $version")
        // v39 adds a record count to each section. Larger builds can use wider indices.
        val stride = if (compact) 12 else 8
        SECTIONS.forEachIndexed { i, name ->
            val header = 8 + i * stride
            val size = buf.getInt(header + 4)
            sections[name] = buf.getInt(header) to size
            val width = COMPACT_WIDTHS[name]
            if (compact && width != null && size != width * buf.getInt(header + 8)) {
                throw TargetException("Unsupported v39 record width for $name")
            }
        }

        val (typeOffset, typeSize) = section("typeDefinitions")
        val typeWidth = if (compact) 76 else TYPE_SIZE
        types = List(typeSize / typeWidth) { t ->
            val o = typeOffset + t * typeWidth
            val fields = o + if (compact) 20 else 32
            Type(
                index = t,
                name = string(buf.getInt(o)),
                namespace = string(buf.getInt(o + 4)),
                fieldStart = buf.getInt(fields),
                methodStart = buf.getInt(fields + 4),
                nestedStart = buf.getInt(fields + 16),
                methodCount = ushort(fields + 32),
                fieldCount = ushort(fields + 36),
                nestedCount = ushort(fields + 40),
            )
        }
        // Nested types are named Outer/Inner, assigned from the outermost type inwards.
        val nestedIndices = HashSet<Int>()
        for (t in types) nested(t).forEach { nestedIndices += it.index }
        fun nameNested(outer: Type) {
            for (n in nested(outer)) {
                n.fullName = outer.fullName + "/" + n.name
                nameNested(n)
            }
        }
        for (t in types) if (t.index !in nestedIndices) nameNested(t)

        val (imageOffset, imageSize) = section("images")
        val imageWidth = if (compact) 36 else IMAGE_SIZE
        images = List(imageSize / imageWidth) { i ->
            val o = imageOffset + i * imageWidth
            if (compact) Triple(string(buf.getInt(o)), ushort(o + 8), buf.getInt(o + 10))
            else Triple(string(buf.getInt(o)), buf.getInt(o + 8), buf.getInt(o + 12))
        }
    }

    private fun section(name: String) = sections.getValue(name)

    fun string(index: Int): String {
        val start = section("string").first + index
        var end = start
        while (buf.get(end) != 0.toByte()) end++
        val out = ByteArray(end - start)
        buf.position(start)
        buf.get(out)
        return String(out, Charsets.UTF_8)
    }

    fun nested(t: Type): List<Type> {
        val base = section("nestedTypes").first
        return List(t.nestedCount) {
            val index = t.nestedStart + it
            types[buf.getInt(base + 4 * index)]
        }
    }

    fun methods(t: Type): List<Method> {
        val base = section("methods").first
        return List(t.methodCount) {
            val o = base + (t.methodStart + it) * (if (compact) 30 else METHOD_SIZE)
            if (compact) Method(string(buf.getInt(o)), buf.getInt(o + 18), ushort(o + 28))
            else Method(string(buf.getInt(o)), buf.getInt(o + 24), buf.getShort(o + 34).toInt() and 0xffff)
        }
    }

    fun fields(t: Type): List<String> {
        val base = section("fields").first
        return List(t.fieldCount) { string(buf.getInt(base + (t.fieldStart + it) * (if (compact) 10 else FIELD_SIZE))) }
    }

    fun imageOf(t: Type): String? = images.firstOrNull { t.index >= it.second && t.index < it.second + it.third }?.first

    val imageNames: List<String> get() = images.map { it.first }

    private companion object {
        val SECTIONS = listOf(
            "stringLiteral", "stringLiteralData", "string", "events", "properties", "methods",
            "parameterDefaultValues", "fieldDefaultValues", "fieldAndParameterDefaultValueData",
            "fieldMarshaledSizes", "parameters", "fields", "genericParameters",
            "genericParameterConstraints", "genericContainers", "nestedTypes", "interfaces",
            "vtableMethods", "interfaceOffsets", "typeDefinitions", "images", "assemblies",
        )
        val COMPACT_WIDTHS = mapOf("typeDefinitions" to 76, "images" to 36, "methods" to 30, "fields" to 10, "nestedTypes" to 4)
        const val TYPE_SIZE = 88
        const val METHOD_SIZE = 36
        const val FIELD_SIZE = 12
        const val IMAGE_SIZE = 40
    }
}
