package app.morphe.extension.shared.patches.toolkit

import org.junit.Assert.assertEquals
import org.junit.Test

class CaptureTimeTest {
    private val cairo = 7_200_000L

    @Test
    fun `WhatsApp image from the device log is two hours earlier than its stored time`() {
        // capture_timestamp, utc_timestamp, timezone_offset of IMG-20261222-WA0004.jpg.
        val r = CaptureTime.resolve(1_797_907_524_000L, 1_797_900_324_000L, cairo)
        assertEquals(1_797_900_324_000L, r.utcMillis)
        assertEquals(7_200_000, r.offsetMillis)
    }

    @Test
    fun `camera video from the device log`() {
        val r = CaptureTime.resolve(1_797_893_202_000L, 1_797_886_002_000L, cairo)
        assertEquals(1_797_886_002_000L, r.utcMillis)
    }

    @Test
    fun `offset column null falls back to the gap to the stored utc time`() {
        val r = CaptureTime.resolve(1_797_907_524_000L, 1_797_900_324_000L, null)
        assertEquals(1_797_900_324_000L, r.utcMillis)
        assertEquals(7_200_000, r.offsetMillis)
    }

    @Test
    fun `an implausible gap is ignored and the stored value is kept`() {
        val r = CaptureTime.resolve(1_797_907_524_000L, 1_000_000_000_000L, null)
        assertEquals(1_797_907_524_000L, r.utcMillis)
        assertEquals(null, r.offsetMillis)
    }

    @Test
    fun `an implausible offset is ignored`() {
        val r = CaptureTime.resolve(1_797_907_524_000L, null, 99L * 3_600_000L)
        assertEquals(1_797_907_524_000L, r.utcMillis)
        assertEquals(null, r.offsetMillis)
    }

    @Test
    fun `nothing stored leaves the old behaviour`() {
        val r = CaptureTime.resolve(1_797_907_524_000L, null, null)
        assertEquals(1_797_907_524_000L, r.utcMillis)
    }

    @Test
    fun `an undated item stays undated`() {
        assertEquals(0L, CaptureTime.resolve(0L, 5L, cairo).utcMillis)
    }

    @Test
    fun `wall clock stays what Photos shows in any zone`() {
        for (offset in listOf(-18_000_000L, 0L, 19_800_000L, 7_200_000L)) {
            val capture = 1_797_907_524_000L
            val r = CaptureTime.resolve(capture, null, offset)
            assertEquals(capture, r.utcMillis + r.offsetMillis!!)
        }
    }
}
