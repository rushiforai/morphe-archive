package app.ru_apps.rustore_jl4ctuk.session

import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotSame

class NativeSignatureLibrariesTest {
    private fun fixture(spec: NativeSignaturePatchSpec): ByteArray =
        ByteArray(maxOf(spec.digestOffset + expectedDigestStorage.size, spec.codeOffset + spec.expectedCode.size) + 32)
            .also { bytes ->
                byteArrayOf(0x7f, 0x45, 0x4c, 0x46).copyInto(bytes)
                bytes[4] = spec.elfClass.toByte()
                bytes[5] = 1
                bytes[18] = spec.elfMachine.toByte()
                expectedDigestStorage.copyInto(bytes, spec.digestOffset)
                spec.expectedCode.copyInto(bytes, spec.codeOffset)
            }

    @Test
    fun `single ABI input is supported without requiring the other three libraries`() {
        nativeSignaturePatchSpecs.forEach { spec ->
            val original = fixture(spec)
            val before = original.copyOf()
            val output = prepareNativeSignatureLibraries(mapOf(spec.abi to original))
            assertEquals(setOf(spec.abi), output.keys)
            assertContentEquals(before, original)
            assertNotSame(original, output.getValue(spec.abi))
            assertContentEquals(
                spec.replacementCode,
                output.getValue(spec.abi).copyOfRange(spec.codeOffset, spec.codeOffset + spec.replacementCode.size),
            )
            assertEquals(original.size, output.getValue(spec.abi).size)
        }
    }

    @Test
    fun `missing libraries and unknown ABI fail explicitly`() {
        assertFailsWith<IllegalArgumentException> { prepareNativeSignatureLibraries(emptyMap()) }
        assertFailsWith<IllegalArgumentException> {
            prepareNativeSignatureLibraries(mapOf("riscv64" to fixture(nativeSignaturePatchSpecs.first())))
        }
    }

    @Test
    fun `corrupt second library leaves every original buffer untouched`() {
        val first = nativeSignaturePatchSpecs[0]
        val second = nativeSignaturePatchSpecs[1]
        val libraries = linkedMapOf(first.abi to fixture(first), second.abi to fixture(second))
        libraries.getValue(second.abi)[second.codeOffset] = 0
        val before = libraries.mapValues { (_, bytes) -> bytes.copyOf() }
        assertFailsWith<IllegalArgumentException> { prepareNativeSignatureLibraries(libraries) }
        libraries.forEach { (abi, bytes) -> assertContentEquals(before.getValue(abi), bytes) }
    }

    @Test
    fun `truncated wrong architecture and changed digest are rejected`() {
        val spec = nativeSignaturePatchSpecs.first()
        assertFailsWith<IllegalArgumentException> {
            prepareNativeSignatureLibraries(mapOf(spec.abi to ByteArray(16)))
        }
        assertFailsWith<IllegalArgumentException> {
            prepareNativeSignatureLibraries(mapOf(spec.abi to fixture(spec).also { it[4] = 1 }))
        }
        assertFailsWith<IllegalArgumentException> {
            prepareNativeSignatureLibraries(mapOf(spec.abi to fixture(spec).also { it[spec.digestOffset] = 0 }))
        }
    }
}
