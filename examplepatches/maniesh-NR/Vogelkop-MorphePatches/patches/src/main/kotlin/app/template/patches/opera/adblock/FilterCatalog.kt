package app.template.patches.opera.adblock

import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.DataInputStream
import java.io.DataOutputStream

/** Preserve opaque records verbatim. Only the two tested 105.1 catalogs are supported. */
internal fun withoutSiteFixes(bytes: ByteArray): ByteArray {
    val input = DataInputStream(ByteArrayInputStream(bytes))
    val result = ByteArrayOutputStream()
    val out = DataOutputStream(result)
    fun take(n: Int): ByteArray {
        require(n in 0..input.available()) { "Truncated filter catalog" }
        return ByteArray(n).also { input.readFully(it) }
    }
    fun record(start: Int) = bytes.copyOfRange(start, bytes.size - input.available())
    fun pos() = bytes.size - input.available()
    require(input.readInt() == 0 && input.readUTF() == "https://blocklists.operacdn.com/")
    out.write(record(0))
    val expected = listOf(
        "bf14726e1a09695e6f75f3f057b2bd0023b7c7adbf049b6213e69d159c816580",
        null, null,
        "2add4739de65724a59c87b73a9ba5287ff7005db37db74d06b588178db75ba93",
    )
    listOf(44, 1, 1, 42).forEachIndexed { table, count ->
        require(input.readUnsignedShort() == count)
        val seen = mutableSetOf<String>()
        val entries = List(count) {
            val offset = pos()
            val id = input.readUTF()
            val digest = input.readUTF()
            require(seen.add(id) && digest.matches(Regex("[0-9a-f]{64}")))
            if (id == "opera_fixes") {
                require(digest == expected[table])
                null
            } else record(offset)
        }.filterNotNull()
        require(entries.size == count - (if (expected[table] == null) 0 else 1))
        out.writeShort(entries.size)
        entries.forEach { out.write(it) }
    }
    require(input.readUnsignedShort() == 1 && input.readInt() == 44)
    out.writeShort(1)
    out.writeInt(43)
    val metadata = List(44) {
        val offset = pos()
        val body = take(input.readInt())
        val id = DataInputStream(ByteArrayInputStream(body)).readUTF()
        if (id == "opera_fixes") null else record(offset)
    }.filterNotNull()
    require(metadata.size == 43 && input.available() == 0)
    metadata.forEach { out.write(it) }
    return result.toByteArray()
}
