package app.degener.patches.xamarin

import app.degener.patches.layout.registerName
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals

class XamarinTest {
    @Test
    fun lz4RoundTrip() {
        val random = Random(1)
        val inputs = (0..20).map { size -> ByteArray(size) { it.toByte() } } + listOf(
            ByteArray(100_000),
            ByteArray(100_000).also(random::nextBytes),
            "Lorem ipsum dolor sit amet. ".repeat(5_000).toByteArray(),
            ByteArray(300_000) { (it / 7 % 251 + random.nextInt(2)).toByte() },
        )
        inputs.forEach { input ->
            val compressed = Lz4.compress(input)
            assertContentEquals(input, Lz4.decompress(compressed, 0, compressed.size, input.size))
        }
    }

    @Test
    fun assemblyStoreReplacesCompressedAssembly() {
        val first = assembly(5_000)
        val second = assembly(700)
        val config = "<configuration />".toByteArray()
        val compressed = Lz4.compress(first)
        val firstData = ByteBuffer.allocate(12 + compressed.size).order(ByteOrder.LITTLE_ENDIAN)
            .putInt(0x5A4C4158).putInt(3).putInt(first.size).put(compressed).array()

        // Header, two descriptors, two hash tables of two entries, then the data and the config of the first.
        val dataStart = 20 + 2 * 24 + 2 * 2 * 20
        val blob = ByteBuffer.allocate(dataStart + firstData.size + second.size + config.size).order(ByteOrder.LITTLE_ENDIAN)
        blob.putInt(0x41424158).putInt(1).putInt(2).putInt(2).putInt(0)
        blob.putInt(dataStart).putInt(firstData.size).putInt(0).putInt(0)
            .putInt(dataStart + firstData.size + second.size).putInt(config.size)
        blob.putInt(dataStart + firstData.size).putInt(second.size).putInt(0).putInt(0).putInt(0).putInt(0)
        blob.position(dataStart)
        blob.put(firstData).put(second).put(config)

        val changed = first.copyOf().also { it[1234] = 42 }
        val result = AssemblyStore(blob.array()).replace(0, changed)
        val store = AssemblyStore(result)
        assertContentEquals(changed, store.read(0))
        assertContentEquals(second, store.read(1))

        val descriptor = ByteBuffer.wrap(result).order(ByteOrder.LITTLE_ENDIAN)
        assertEquals(3, descriptor.getInt(descriptor.getInt(20) + 4))
        val configOffset = descriptor.getInt(20 + 16)
        assertContentEquals(config, result.copyOfRange(configOffset, configOffset + config.size))
    }

    @Test
    fun registerNameReplacesSetter() {
        val il = bytes(
            0x11, 1, 0x72, 1, 0, 0, 0x70, 0x11, 2, 0x6F, 1, 0, 0, 0x0A, // ldloc.s 1; ldstr "a"; ldloc.s 2; callvirt RegisterName
            0x11, 3, 0x7E, 1, 0, 0, 0x0A, 0x17, 0x8C, 1, 0, 0, 1, 0x6F, 2, 0, 0, 0x0A, // local 3: SetValue(property, (box) 1)
            0x2A, // ret
        )
        val edit = ClrImage(assembly(il, "a", "Name")).method("N.T", "M").registerName(4, 5, 0, "Name")
        assertEquals(0x301 + 14, edit.offset)
        assertContentEquals(il.copyOfRange(14, 32), edit.expected)
        assertContentEquals(bytes(0x11, 1, 0x72, 5, 0, 0, 0x70, 0x11, 3, 0x6F, 1, 0, 0, 0x0A, 0, 0, 0, 0), edit.replacement)
    }

    private fun assembly(size: Int) = ByteArray(size) { (it % 97).toByte() }.also {
        it[0] = 'M'.code.toByte()
        it[1] = 'Z'.code.toByte()
    }

    // One section at RVA 0 holds everything: type N.T with method M (IL at 0x301), and the user strings.
    private fun assembly(il: ByteArray, vararg strings: String): ByteArray {
        val buffer = ByteBuffer.allocate(0x400).order(ByteOrder.LITTLE_ENDIAN)
        buffer.putShort(0, 0x5A4D).putInt(0x3C, 0x40).putInt(0x40, 0x4550).putShort(0x46, 1).putShort(0x54, 0xE0)
        buffer.putShort(0x58, 0x10B).putInt(0x128, 0x160).putInt(0x140, 0x400).putInt(0x148, 0x400) // PE32, section
        buffer.putInt(0x168, 0x180) // CLI header: metadata
        buffer.putInt(0x180, 0x424A5342).putInt(0x18C, 4).putShort(0x196, 3) // "BSJB", three streams
        buffer.putInt(0x198, 0x60).putInt(0x19C, 0x40).position(0x1A0).put("#~".toByteArray())
        buffer.putInt(0x1A4, 0xA0).putInt(0x1A8, 8).position(0x1AC).put("#Strings".toByteArray())
        buffer.putInt(0x1B8, 0xB0).putInt(0x1BC, 0x50).position(0x1C0).put("#US".toByteArray())
        buffer.putLong(0x1E8, 1L shl 2 or (1L shl 6)).putInt(0x1F8, 1).putInt(0x1FC, 1) // TypeDef, MethodDef
        buffer.putShort(0x204, 1).putShort(0x206, 3).putShort(0x20A, 1).putShort(0x20C, 1) // N.T, methods from 1
        buffer.putInt(0x20E, 0x300).putShort(0x216, 5).putShort(0x21A, 1) // M at RVA 0x300
        buffer.position(0x221).put("T\u0000N\u0000M".toByteArray())
        buffer.position(0x231)
        strings.forEach { buffer.put((it.length * 2 + 1).toByte()).put(it.toByteArray(Charsets.UTF_16LE)).put(0) }
        buffer.put(0x300, (il.size shl 2 or 2).toByte()).position(0x301).put(il)
        return buffer.array()
    }

    private fun bytes(vararg values: Int) = ByteArray(values.size) { values[it].toByte() }
}
