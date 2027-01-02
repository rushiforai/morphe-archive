package me.toidicakhia.patches.wifimap

import app.morphe.patcher.patch.PatchException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class WiFiMapNativePatchTest {

    private fun fakeArmv7(): ByteArray {
        val data = ByteArray(0x6320a)
        data[0] = 0x7f
        data[1] = 'E'.code.toByte()
        data[2] = 'L'.code.toByte()
        data[3] = 'F'.code.toByte()
        data[4] = 1
        data[5] = 1
        data.putU16Le(16, 3L)                 // ET_DYN
        data.putU16Le(18, 40L)                // EM_ARM
        data.putU32Le(28, 0x34L)              // e_phoff
        data.putU16Le(42, 32L)                // e_phentsize
        data.putU16Le(44, 9L)                 // e_phnum
        data.putU32Le(0x34, 6L)               // PT_PHDR
        data.putU32Le(0x30a, 0x26002100L)     // movs r1,#0; movs r6,#0
        return data
    }

    private fun fakeArm64(): ByteArray {
        val data = ByteArray(0x72a80)
        data.putU64Le(32, 0x40L)
        data.putU16Le(56, 8L)
        data.putU32Le(0x40, 6L)
        data.putU32Le(0x488, 0xd63f0100L)       // blr x8
        return data
    }

    private fun fakeX64(): ByteArray {
        val data = ByteArray(0x7a3f1)
        data.putU64Le(32, 0x40L)
        data.putU16Le(56, 8L)
        data.putU32Le(0x40, 6L)
        val hook = byteArrayOf(0x48, 0x85.toByte(), 0xc0.toByte(), 0x74, 0x1d)
        System.arraycopy(hook, 0, data, 0x566, hook.size)
        return data
    }

    @Test
    fun `arm64 relocates program headers and appends stub segment`() {
        val stub = ByteArray(32) { (it + 1).toByte() }
        val original = fakeArm64()
        val patched = patchWiFiMapDexProtectorElf(original, stub, ARM64_SPEC)

        assertEquals(0x80000 + 0x200 + stub.size, patched.size)
        assertEquals(0x80000L, patched.getU64Le(32))
        assertEquals(9, patched.getU16Le(56))

        val table = 0x80000
        assertEquals(6L, patched.getU32Le(table))
        assertEquals(0x80000L, patched.getU64Le(table + 8))
        assertEquals(0x80000L, patched.getU64Le(table + 16))
        assertEquals(9L * 56, patched.getU64Le(table + 32))
        assertEquals(9L * 56, patched.getU64Le(table + 40))

        val entry = table + 8 * 56
        assertEquals(1L, patched.getU32Le(entry))
        assertEquals(5L, patched.getU32Le(entry + 4))
        assertEquals(0x80000L, patched.getU64Le(entry + 8))
        assertEquals(0x80000L, patched.getU64Le(entry + 16))
        assertEquals((0x200 + stub.size).toLong(), patched.getU64Le(entry + 32))
        assertEquals(0x4000L, patched.getU64Le(entry + 48))

        assertTrue(stub.contentEquals(patched.copyOfRange(0x80200, 0x80200 + stub.size)))
        assertEquals(0x9401ff5eL, patched.getU32Le(0x488))
    }

    @Test
    fun `x86_64 relocates program headers and patches JNI_OnLoad call`() {
        val stub = ByteArray(64) { 0x42 }
        val original = fakeX64()
        val patched = patchWiFiMapDexProtectorElf(original, stub, X64_SPEC)

        assertEquals(0x84000 + 0x200 + stub.size, patched.size)
        assertEquals(0x84000L, patched.getU64Le(32))
        assertEquals(9, patched.getU16Le(56))

        val table = 0x84000
        assertEquals(6L, patched.getU32Le(table))
        assertEquals(0x84000L, patched.getU64Le(table + 8))
        assertEquals(0x84000L, patched.getU64Le(table + 16))

        val entry = table + 8 * 56
        assertEquals(1L, patched.getU32Le(entry))
        assertEquals(5L, patched.getU32Le(entry + 4))
        assertEquals(0x84000L, patched.getU64Le(entry + 8))
        assertEquals(0x84000L, patched.getU64Le(entry + 16))
        assertEquals(0x4000L, patched.getU64Le(entry + 48))
        assertTrue(stub.contentEquals(patched.copyOfRange(0x84200, 0x84200 + stub.size)))

        // call rel32 from 0x566 to stub at 0x84200
        assertEquals(0xe8L, patched[0x566].toLong() and 0xffL)
        val rel = patched.getU32Le(0x567).toInt()
        assertEquals(0x84200, 0x566 + 5 + rel)
    }


    @Test
    fun `armv7 relocates program headers and patches JNI_OnLoad hook`() {
        val stub = ByteArray(48) { (it + 3).toByte() }
        val original = fakeArmv7()
        val patched = patchWiFiMapDexProtectorElf32(original, stub)

        assertEquals(0x70000 + 0x200 + stub.size, patched.size)
        assertEquals(0x70000L, patched.getU32Le(28))
        assertEquals(10, patched.getU16Le(44))

        val table = 0x70000
        assertEquals(6L, patched.getU32Le(table))
        assertEquals(0x70000L, patched.getU32Le(table + 4))
        assertEquals(0x70000L, patched.getU32Le(table + 8))
        assertEquals(0x70000L, patched.getU32Le(table + 12))
        assertEquals(10L * 32, patched.getU32Le(table + 16))
        assertEquals(10L * 32, patched.getU32Le(table + 20))
        assertEquals(4L, patched.getU32Le(table + 24))

        val entry = table + 9 * 32
        assertEquals(1L, patched.getU32Le(entry))
        assertEquals(0x70000L, patched.getU32Le(entry + 4))
        assertEquals(0x70000L, patched.getU32Le(entry + 8))
        assertEquals(0x70000L, patched.getU32Le(entry + 12))
        assertEquals((0x200 + stub.size).toLong(), patched.getU32Le(entry + 16))
        assertEquals((0x200 + stub.size).toLong(), patched.getU32Le(entry + 20))
        assertEquals(5L, patched.getU32Le(entry + 24))
        assertEquals(0x4000L, patched.getU32Le(entry + 28))

        assertTrue(stub.contentEquals(patched.copyOfRange(0x70200, 0x70200 + stub.size)))
        // Thumb BL 0x30a -> 0x70200
        assertEquals(0xff79f06fL, patched.getU32Le(0x30a))
    }

    @Test
    fun `armv7 rejects unexpected hook bytes or wrong class`() {
        val badHook = fakeArmv7().also { it.putU32Le(0x30a, 0x11223344L) }
        assertFailsWith<PatchException> { patchWiFiMapDexProtectorElf32(badHook, ByteArray(16)) }
        val badClass = fakeArmv7().also { it[4] = 2 }
        assertFailsWith<PatchException> { patchWiFiMapDexProtectorElf32(badClass, ByteArray(16)) }
        val badMachine = fakeArmv7().also { it.putU16Le(18, 183L) }
        assertFailsWith<PatchException> { patchWiFiMapDexProtectorElf32(badMachine, ByteArray(16)) }
    }

    @Test
    fun `rejects unexpected program header count`() {
        val original = fakeArm64().also { it.putU16Le(56, 7L) }
        assertFailsWith<PatchException> {
            patchWiFiMapDexProtectorElf(original, ByteArray(16), ARM64_SPEC)
        }
    }

    @Test
    fun `rejects unexpected JNI_OnLoad bytes`() {
        val originalArm = fakeArm64().also { it.putU32Le(0x488, 0) }
        assertFailsWith<PatchException> {
            patchWiFiMapDexProtectorElf(originalArm, ByteArray(16), ARM64_SPEC)
        }
        val originalX64 = fakeX64().also { it[0x566] = 0 }
        assertFailsWith<PatchException> {
            patchWiFiMapDexProtectorElf(originalX64, ByteArray(16), X64_SPEC)
        }
    }

    @Test
    fun `rejects unknown libdexprotector build`() {
        assertFailsWith<PatchException> {
            patchWiFiMapDexProtector(ByteArray(0x72a80), "arm64-v8a")
        }
        assertFailsWith<PatchException> {
            patchWiFiMapDexProtector(ByteArray(0x7a3f1), "x86_64")
        }
        assertFailsWith<PatchException> {
            patchWiFiMapDexProtector(ByteArray(0x6320a), "armeabi-v7a")
        }
        assertFailsWith<PatchException> {
            patchWiFiMapDexProtector(ByteArray(16), "arm64-v8a")
        }
    }
}
