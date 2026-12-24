package app.morphe.extension.shared.patches.toolkit

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DateStampPolicyTest {
    private val taken = MediaDate.Taken(1_577_836_800_000L)

    @Test
    fun `fallback dates are always embedded`() {
        val modified = MediaDate.FromModified(1_577_836_800_000L)
        val upload = MediaDate.FromUpload(1_577_836_800_000L)
        for (date in listOf(modified, upload)) {
            assertTrue(DateStampPolicy.shouldEmbed(date, StagedCopy.ORIGINAL, 0L, false))
        }
    }

    @Test
    fun `an unknown date is never embedded`() {
        assertFalse(DateStampPolicy.shouldEmbed(MediaDate.Unknown, StagedCopy.ORIGINAL, 5L, true))
        assertFalse(
            DateStampPolicy.shouldEmbed(MediaDate.Taken(0L), StagedCopy.ORIGINAL, 5L, true)
        )
    }

    @Test
    fun `photos capture date is embedded whenever the bytes are rewritten anyway`() {
        // Quota-charged items get a dedup tag, so they are rewritten regardless.
        assertTrue(DateStampPolicy.shouldEmbed(taken, StagedCopy.ORIGINAL, 4_096L, false))
        // Safe Offload stamps every original, quota-free ones included.
        assertTrue(DateStampPolicy.shouldEmbed(taken, StagedCopy.ORIGINAL, 0L, true))
        // A thumbnail has no metadata at all and is never a duplicate of anything.
        assertTrue(DateStampPolicy.shouldEmbed(taken, StagedCopy.THUMBNAIL, 0L, false))
    }

    @Test
    fun `a plain copy of a quota-free original stays byte-identical`() {
        assertFalse(DateStampPolicy.shouldEmbed(taken, StagedCopy.ORIGINAL, 0L, false))
    }

    @Test
    fun `usable exif dates`() {
        assertTrue(DateStampPolicy.isUsableExifDate("2019:07:04 12:30:00"))
        assertTrue(DateStampPolicy.isUsableExifDate("  2019:07:04 12:30:00\u0000"))
        assertTrue(DateStampPolicy.isUsableExifDate("2019:07:04T12:30:00"))
        assertTrue(DateStampPolicy.isUsableExifDate("1990:01:01 00:00:00"))
    }

    @Test
    fun `exif dates editors leave behind are not usable`() {
        assertFalse(DateStampPolicy.isUsableExifDate(null))
        assertFalse(DateStampPolicy.isUsableExifDate(""))
        assertFalse(DateStampPolicy.isUsableExifDate("    :  :     :  :  "))
        assertFalse(DateStampPolicy.isUsableExifDate("0000:00:00 00:00:00"))
        assertFalse(DateStampPolicy.isUsableExifDate("1970:01:01 00:00:00"))
        assertFalse(DateStampPolicy.isUsableExifDate("1989:12:31 23:59:59"))
        assertFalse(DateStampPolicy.isUsableExifDate("2020:13:01 10:00:00"))
        assertFalse(DateStampPolicy.isUsableExifDate("2020:02:10 25:00:00"))
        assertFalse(DateStampPolicy.isUsableExifDate("not a date"))
    }

    @Test
    fun `quicktime creation times`() {
        val epoch = DateStampPolicy.EPOCH_1904_TO_1970_SECONDS
        assertTrue(DateStampPolicy.isUsableQuickTimeSeconds(epoch + 1_577_836_800L))
        assertFalse(DateStampPolicy.isUsableQuickTimeSeconds(0L))
        // The value muxers write for 1970-01-01, which is what an unset Unix time converts to.
        assertFalse(DateStampPolicy.isUsableQuickTimeSeconds(epoch))
        // 1989-12-31 is the last second before the plausible range.
        assertFalse(DateStampPolicy.isUsableQuickTimeSeconds(epoch + 631_151_999L))
        assertTrue(DateStampPolicy.isUsableQuickTimeSeconds(epoch + 631_152_000L))
    }
}
