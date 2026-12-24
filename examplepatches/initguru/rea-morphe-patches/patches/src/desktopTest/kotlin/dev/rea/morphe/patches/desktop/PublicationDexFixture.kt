package dev.rea.morphe.patches.desktop

import java.nio.ByteBuffer
import java.nio.ByteOrder.LITTLE_ENDIAN
import java.security.MessageDigest
import java.util.zip.Adler32

internal const val DEX_OWNER = "Lfixture/Entry;"
internal const val DEX_METHOD = "m"
internal const val DEX_ENTRY = "classes.dex"
internal const val DEX_CODE_UNITS = 9

internal data class PublicationDexFixture(val bytes: ByteArray, val instructions: Int, val certIndex: Int)

internal fun publicationDex(
    certificate: String,
    codeUnits: Int = DEX_CODE_UNITS,
    duplicateCertificate: Boolean = false,
): PublicationDexFixture {
    val strings = (listOf(DEX_OWNER, "Ljava/lang/Object;", "V", DEX_METHOD, certificate) +
        if (duplicateCertificate) listOf(certificate) else emptyList()).sorted()
    val stringIds = 112
    val typeIds = stringIds + 4 * strings.size
    val protoIds = typeIds + 12
    val methodIds = protoIds + 12
    val classDefs = methodIds + 8
    val data = classDefs + 32
    var cursor = data
    val stringOffsets = strings.map { value -> cursor.also { cursor += value.length + 2 } }
    val code = (cursor + 3) and -4
    val instructions = code + 16
    val classData = instructions + codeUnits * 2
    val classDataBytes = byteArrayOf(0, 0, 1, 0, 0, 9, (code or 128).toByte(), (code ushr 7).toByte())
    val map = (classData + classDataBytes.size + 3) and -4
    val sections = listOf(
        Triple(0x0000, 1, 0), Triple(0x0001, strings.size, stringIds), Triple(0x0002, 3, typeIds),
        Triple(0x0003, 1, protoIds), Triple(0x0005, 1, methodIds), Triple(0x0006, 1, classDefs),
        Triple(0x2002, strings.size, data), Triple(0x2001, 1, code), Triple(0x2000, 1, classData),
        Triple(0x1000, 1, map),
    )
    val bytes = ByteArray(map + 4 + 12 * sections.size)
    val dex = ByteBuffer.wrap(bytes).order(LITTLE_ENDIAN)
    dex.put("dex\n035\u0000".encodeToByteArray())
    dex.position(32)
    for (value in listOf(bytes.size, 112, 0x12345678, 0, 0, map, strings.size, stringIds, 3, typeIds, 1,
        protoIds, 0, 0, 1, methodIds, 1, classDefs, bytes.size - data, data)) dex.putInt(value)
    stringOffsets.forEach(dex::putInt)
    for (descriptor in listOf(DEX_OWNER, "Ljava/lang/Object;", "V")) dex.putInt(strings.indexOf(descriptor))
    dex.putInt(strings.indexOf("V")).putInt(2).putInt(0)
    dex.putShort(0).putShort(0).putInt(strings.indexOf(DEX_METHOD))
    for (value in listOf(0, 1, 1, 0, -1, 0, classData, 0)) dex.putInt(value)
    for (value in strings) dex.put(value.length.toByte()).put(value.encodeToByteArray()).put(0)
    dex.putShort(code, 1).putInt(code + 12, codeUnits).putShort(classData - 2, 0x0e)
    dex.position(classData).put(classDataBytes)
    dex.position(map).putInt(sections.size)
    for ((type, count, offset) in sections) dex.putShort(type.toShort()).putShort(0).putInt(count).putInt(offset)
    MessageDigest.getInstance("SHA-1").digest(bytes.copyOfRange(32, bytes.size)).copyInto(bytes, 12)
    dex.putInt(8, Adler32().apply { update(bytes, 12, bytes.size - 12) }.value.toInt())
    return PublicationDexFixture(bytes, instructions, strings.indexOf(certificate))
}
