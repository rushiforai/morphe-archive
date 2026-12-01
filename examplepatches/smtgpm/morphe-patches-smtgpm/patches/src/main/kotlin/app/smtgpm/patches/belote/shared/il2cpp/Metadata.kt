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

/** IL2CPP global-metadata.dat reader, versions 29 and 31 (same logic as tools/belote_targets.py). */
internal class Metadata(bytes: ByteArray) {
    private val buf: ByteBuffer = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN)
    val version: Int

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
        if (version != 29 && version != 31) throw TargetException("IL2CPP metadata version $version is not supported (29/31 are)")
        SECTIONS.forEachIndexed { i, name -> sections[name] = buf.getInt(8 + i * 8) to buf.getInt(12 + i * 8) }

        val (typeOffset, typeSize) = section("typeDefinitions")
        types = List(typeSize / TYPE_SIZE) { t ->
            val o = typeOffset + t * TYPE_SIZE
            Type(
                index = t,
                name = string(buf.getInt(o)),
                namespace = string(buf.getInt(o + 4)),
                fieldStart = buf.getInt(o + 32),
                methodStart = buf.getInt(o + 36),
                nestedStart = buf.getInt(o + 48),
                methodCount = buf.getShort(o + 64).toInt() and 0xffff,
                fieldCount = buf.getShort(o + 68).toInt() and 0xffff,
                nestedCount = buf.getShort(o + 72).toInt() and 0xffff,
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
        images = List(imageSize / IMAGE_SIZE) { i ->
            val o = imageOffset + i * IMAGE_SIZE
            Triple(string(buf.getInt(o)), buf.getInt(o + 8), buf.getInt(o + 12))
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
        return List(t.nestedCount) { types[buf.getInt(base + 4 * (t.nestedStart + it))] }
    }

    fun methods(t: Type): List<Method> {
        val base = section("methods").first
        return List(t.methodCount) {
            val o = base + (t.methodStart + it) * METHOD_SIZE
            Method(string(buf.getInt(o)), buf.getInt(o + 24), buf.getShort(o + 34).toInt() and 0xffff)
        }
    }

    fun fields(t: Type): List<String> {
        val base = section("fields").first
        return List(t.fieldCount) { string(buf.getInt(base + (t.fieldStart + it) * FIELD_SIZE)) }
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
        const val TYPE_SIZE = 88
        const val METHOD_SIZE = 36
        const val FIELD_SIZE = 12
        const val IMAGE_SIZE = 40
    }
}
