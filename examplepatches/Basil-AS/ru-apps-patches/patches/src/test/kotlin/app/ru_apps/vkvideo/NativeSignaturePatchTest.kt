package app.ru_apps.vkvideo

import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotSame

class NativeSignaturePatchTest {
    private fun fixture(pattern: ByteArray = vkCoreOriginalPattern) = ByteArray(256).also { bytes ->
        byteArrayOf(0x7f, 0x45, 0x4c, 0x46).copyInto(bytes)
        bytes[4] = 2
        bytes[5] = 1
        bytes[18] = 183.toByte()
        pattern.copyInto(bytes, 64)
    }

    @Test
    fun `patches a single recognized arm64 fingerprint without changing input`() {
        val original = fixture()
        val before = original.copyOf()
        val result = prepareVkCoreLibraries(mapOf("arm64-v8a" to original)).getValue("arm64-v8a")
        assertContentEquals(before, original)
        assertNotSame(original, result)
        assertEquals(original.size, result.size)
        assertContentEquals(vkCorePatchedPattern, result.copyOfRange(64, 64 + vkCorePatchedPattern.size))
    }

    @Test
    fun `one already patched fingerprint is idempotent`() {
        val original = fixture(vkCorePatchedPattern)
        assertContentEquals(original, prepareVkCoreLibraries(mapOf("arm64-v8a" to original)).getValue("arm64-v8a"))
    }

    @Test
    fun `missing unsupported or wrong-architecture library fails`() {
        assertFailsWith<IllegalArgumentException> { prepareVkCoreLibraries(emptyMap()) }
        assertFailsWith<IllegalArgumentException> { prepareVkCoreLibraries(mapOf("x86_64" to fixture())) }
        assertFailsWith<IllegalArgumentException> {
            prepareVkCoreLibraries(mapOf("arm64-v8a" to fixture(), "armeabi-v7a" to fixture()))
        }
        assertFailsWith<IllegalArgumentException> {
            prepareVkCoreLibraries(mapOf("arm64-v8a" to fixture().also { it[4] = 1 }))
        }
    }

    @Test
    fun `changed duplicate or mixed fingerprints fail`() {
        assertFailsWith<IllegalStateException> {
            prepareVkCoreLibraries(mapOf("arm64-v8a" to fixture().also { it[64] = 0 }))
        }
        assertFailsWith<IllegalStateException> {
            prepareVkCoreLibraries(mapOf("arm64-v8a" to fixture().also { vkCoreOriginalPattern.copyInto(it, 128) }))
        }
        assertFailsWith<IllegalStateException> {
            prepareVkCoreLibraries(mapOf("arm64-v8a" to fixture().also { vkCorePatchedPattern.copyInto(it, 128) }))
        }
    }
}
