package app.morphe.patches.brave

import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.zip.GZIPInputStream
import java.util.zip.GZIPOutputStream
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class BraveQuettaVideoPlayerPatchTest {

    private fun buildV5Pak(entries: List<Pair<Int, ByteArray>>): ByteArray {
        val dataStart = 12 + (entries.size + 1) * 6
        val totalData = entries.sumOf { it.second.size }
        val buf = ByteBuffer.allocate(dataStart + totalData).order(ByteOrder.LITTLE_ENDIAN)
        buf.putInt(5)
        buf.put(1) // encoding UTF-8
        buf.put(0)
        buf.put(0)
        buf.put(0)
        buf.putShort(entries.size.toShort())
        buf.putShort(0) // alias count

        var offset = dataStart
        for ((id, bytes) in entries) {
            buf.putShort(id.toShort())
            buf.putInt(offset)
            offset += bytes.size
        }
        buf.putShort(0)
        buf.putInt(offset)
        for ((_, bytes) in entries) {
            buf.put(bytes)
        }
        return buf.array()
    }

    private fun gzip(bytes: ByteArray): ByteArray {
        val out = ByteArrayOutputStream()
        GZIPOutputStream(out).use { it.write(bytes) }
        return out.toByteArray()
    }

    private fun readPakEntry(pak: ByteArray, index: Int): ByteArray {
        val buf = ByteBuffer.wrap(pak).order(ByteOrder.LITTLE_ENDIAN)
        val start = buf.getInt(14 + index * 6)
        val end = buf.getInt(14 + (index + 1) * 6)
        return pak.copyOfRange(start, end)
    }

    @Test
    fun `patch metadata is default on with resource dependency and version-unpinned across all Brave channels`() {
        assertEquals(BRAVE_VIDEO_PLAYER_PATCH_NAME, braveQuettaVideoPlayerPatch.name)
        assertTrue(braveQuettaVideoPlayerPatch.default)
        assertTrue(braveQuettaVideoPlayerPatch.dependencies.isNotEmpty())
        val packages = braveQuettaVideoPlayerPatch.compatibility.orEmpty().mapNotNull { it.packageName }.toSet()
        assertEquals(
            setOf("com.brave.browser", "com.brave.browser_beta", "com.brave.browser_nightly"),
            packages,
        )
    }

    @Test
    fun `bundled video player script omits brightness and volume gestures`() {
        val stream = javaClass.classLoader?.getResourceAsStream(VIDEO_PLAYER_SCRIPT_RESOURCE)
            ?: error("Missing $VIDEO_PLAYER_SCRIPT_RESOURCE")
        val text = stream.bufferedReader(Charsets.UTF_8).use { it.readText() }
        assertTrue(text.contains(VIDEO_PLAYER_MARKER))
        assertFalse(text.contains("Video brightness"))
        assertFalse(text.contains("Video volume"))
        assertFalse(text.contains("STREAM_MUSIC"))
        assertFalse(text.contains("button(bar, 'add'"))
        assertTrue(text.contains("button(row, 'speed', 'Playback speed'"))
        assertTrue(text.contains("__bvp_menu:1"))
        assertTrue(text.contains("__bvp_menu:0"))
        assertTrue(text.contains("style('object-fit', 'contain')"))
    }

    @Test
    fun `installVideoPlayerIntoPak appends payload to gzip content_cosmetic script`() {
        val original = "var content_cosmetic=1;cf_worker.hiddenClassIdSelectors=[];cf_worker.injectStylesheet=function(){};"
        val pak = buildV5Pak(
            listOf(
                100 to "unrelated".toByteArray(),
                200 to gzip(original.toByteArray(Charsets.UTF_8)),
            ),
        )
        val script = "/* $VIDEO_PLAYER_MARKER */ console.log('ok');"
        val updated = installVideoPlayerIntoPak(pak, script)
        val entry = readPakEntry(updated, 1)
        val inflated = GZIPInputStream(ByteArrayInputStream(entry)).use { it.readBytes().toString(Charsets.UTF_8) }
        assertTrue(inflated.contains(original))
        assertTrue(inflated.contains(VIDEO_PLAYER_MARKER))
        assertEquals("unrelated", readPakEntry(updated, 0).toString(Charsets.UTF_8))
    }

    @Test
    fun `installVideoPlayerIntoPak appends payload to plain UTF-8 content_cosmetic script`() {
        val original = "var content_cosmetic=1;cf_worker.hiddenClassIdSelectors=[];cf_worker.injectStylesheet=function(){};"
        val pak = buildV5Pak(listOf(300 to original.toByteArray(Charsets.UTF_8)))
        val script = "/* $VIDEO_PLAYER_MARKER */"
        val updated = installVideoPlayerIntoPak(pak, script)
        val text = readPakEntry(updated, 0).toString(Charsets.UTF_8)
        assertTrue(text.contains(original))
        assertTrue(text.contains(VIDEO_PLAYER_MARKER))
    }

    @Test
    fun `installVideoPlayerIntoPak rejects duplicate installation`() {
        val already = "content_cosmetic cf_worker.hiddenClassIdSelectors cf_worker.injectStylesheet $VIDEO_PLAYER_MARKER"
        val pak = buildV5Pak(listOf(400 to already.toByteArray(Charsets.UTF_8)))
        assertFailsWith<IllegalStateException> {
            installVideoPlayerIntoPak(pak, "/* $VIDEO_PLAYER_MARKER */")
        }
    }

    @Test
    fun `appendZstdRawBlock updates content size and marks appended raw block as final`() {
        val origBody = byteArrayOf(0x01, 0x02, 0x03, 0x04)
        val frame = ByteBuffer.allocate(10 + origBody.size).order(ByteOrder.LITTLE_ENDIAN)
        frame.putInt(0xFD2FB528.toInt())
        frame.put(0x60.toByte())
        frame.putShort(origBody.size.toShort())
        val firstBlockHdr = (origBody.size shl 3) or 5
        frame.put((firstBlockHdr and 0xFF).toByte())
        frame.put(((firstBlockHdr ushr 8) and 0xFF).toByte())
        frame.put(((firstBlockHdr ushr 16) and 0xFF).toByte())
        frame.put(origBody)

        val player = "/* $VIDEO_PLAYER_MARKER */".toByteArray(Charsets.UTF_8)
        val out = appendZstdRawBlock(frame.array(), player)
        val outBuf = ByteBuffer.wrap(out).order(ByteOrder.LITTLE_ENDIAN)
        assertEquals(origBody.size + player.size, outBuf.getShort(5).toInt() and 0xFFFF)
        assertEquals(0, out[7].toInt() and 1)
        val appendedOff = frame.array().size
        val nextHdr = (out[appendedOff].toInt() and 0xFF) or
            ((out[appendedOff + 1].toInt() and 0xFF) shl 8) or
            ((out[appendedOff + 2].toInt() and 0xFF) shl 16)
        assertEquals(1, nextHdr and 0x7)
        assertEquals(player.size, nextHdr ushr 3)
        assertEquals(frame.array().size + 3 + player.size, out.size)
    }
}
