package app.template.patches.mydialog

import app.template.patches.mydialog.power.FloatingWidgetKill
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Focused tests for the FloatingWidget body-kill byte edit inside the Hermes
 * bundle (RemoveAiFabPatch). The anchor's real-fixture uniqueness is verified
 * against the 18.7.3 decompile; these tests pin the transform logic itself:
 * fingerprint shape (string-id wildcards), unique-match enforcement, the
 * 4-byte `LoadConstNull r0; Ret r0` overwrite, and non-destructiveness.
 */
class MyDialogFabPatchTest {

    private fun pattern(): List<Int?> = FloatingWidgetKill.PATTERN.toList()

    private fun syntheticBundle(patternAt: Int, idA: Int = 0xFA, idB: Int = 0x7B, idC: Int = 0xF9): ByteArray {
        val body = pattern().map { id ->
            when (id) {
                FloatingWidgetKill.WILDCARD -> null
                else -> id
            }
        }.toMutableList()
        // fill the three string-id wildcard slots
        var filled = 0
        for (i in body.indices) {
            if (body[i] == null && filled == 0) { body[i] = idA; filled++ }
            else if (body[i] == null && filled == 1) { body[i] = idB; filled++ }
            else if (body[i] == null && filled == 2) { body[i] = idC; filled++ }
        }
        val pat = body.map { it!!.toByte() }.toByteArray()
        val pre = ByteArray(patternAt) { (it % 251).toByte() }
        val tail = ByteArray(64) { ((it + 7) % 253).toByte() }
        return pre + pat + tail
    }

    @Test
    fun `pattern has exactly three string-id wildcards and starts with LoadParam`() {
        val p = pattern()
        assertEquals(3, p.count { it == FloatingWidgetKill.WILDCARD })
        // LoadParam r8,1 / CreateEnvironment r12 / StoreToEnvironment r12,0,r8
        assertEquals(listOf(0x6c, 0x08, 0x01, 0x32, 0x0c, 0x2a, 0x0c, 0x00, 0x08), p.take(9))
    }

    @Test
    fun `find locates the unique body occurrence`() {
        val data = syntheticBundle(patternAt = 512)
        val hits = FloatingWidgetKill.find(data)
        assertEquals(listOf(512), hits)
    }

    @Test
    fun `apply overwrites the first four bytes with LoadConstNull r0 - Ret r0`() {
        val data = syntheticBundle(patternAt = 100)
        val before = data.copyOf()
        FloatingWidgetKill.apply(data)
        assertEquals(0x77, data[100].toInt() and 0xFF) // LoadConstNull
        assertEquals(0x00, data[101].toInt() and 0xFF) // r0
        assertEquals(0x5c, data[102].toInt() and 0xFF) // Ret
        assertEquals(0x00, data[103].toInt() and 0xFF) // r0
        // everything after the 4-byte overwrite must be untouched
        assertTrue(before.copyOfRange(104, before.size).contentEquals(data.copyOfRange(104, data.size)))
        assertTrue(before.copyOfRange(0, 100).contentEquals(data.copyOfRange(0, 100)))
    }

    @Test
    fun `apply throws when the anchor is absent`() {
        val data = syntheticBundle(patternAt = 0).also { it[5] = (it[5].toInt() xor 0x40).toByte() }
        assertThrows(IllegalStateException::class.java) { FloatingWidgetKill.apply(data) }
    }

    @Test
    fun `apply throws when the anchor matches more than once`() {
        val one = syntheticBundle(patternAt = 0)
        val two = syntheticBundle(patternAt = one.size + 32)
        val data = one + two
        assertEquals(2, FloatingWidgetKill.find(data).size)
        assertThrows(IllegalStateException::class.java) { FloatingWidgetKill.apply(data) }
    }
}
