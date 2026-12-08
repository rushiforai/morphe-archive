package app.degener.patches.xamarin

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

    private fun assembly(size: Int) = ByteArray(size) { (it % 97).toByte() }.also {
        it[0] = 'M'.code.toByte()
        it[1] = 'Z'.code.toByte()
    }
}
