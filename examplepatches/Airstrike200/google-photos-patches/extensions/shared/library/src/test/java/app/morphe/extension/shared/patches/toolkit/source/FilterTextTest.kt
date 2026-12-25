package app.morphe.extension.shared.patches.toolkit.source

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FilterTextTest {
    private val mb = FilterInput.MB

    @Test
    fun sizesAreReadInTheirUnit() {
        assertEquals(Typed.Value(500 * mb), FilterInput.size("500", mb))
        assertEquals(Typed.Value(mb * 3 / 2), FilterInput.size(" 1.5 ", mb))
        assertEquals(Typed.Value(500 * mb), FilterInput.size("٥٠٠", mb))
        assertEquals(Typed.Blank, FilterInput.size("  ", mb))
        // "1,500" may mean 1500 or 1.5, so it is asked for again.
        listOf("1,500", "0", "-3", "big", "NaN", "Infinity").forEach {
            assertEquals(it, Typed.Unreadable, FilterInput.size(it, mb))
        }
    }

    @Test
    fun lengthsAreSecondsOrAClock() {
        assertEquals(Typed.Value(90_000L), FilterInput.length("90"))
        assertEquals(Typed.Value(90_000L), FilterInput.length("1:30"))
        assertEquals(Typed.Value(3_723_000L), FilterInput.length("1:02:03"))
        listOf("0", ":", "1:", "1:2:3:4", "-5", "a").forEach {
            assertEquals(it, Typed.Unreadable, FilterInput.length(it))
        }
        assertEquals("1:30", FilterText.length(90_000))
        assertEquals("1:02:03", FilterText.length(3_723_000))
    }

    @Test
    fun wholeNumbersAndDegreesStayInRange() {
        assertEquals(Typed.Value(50L), FilterInput.whole("50"))
        assertEquals(Typed.Unreadable, FilterInput.whole("0"))
        assertEquals(Typed.Unreadable, FilterInput.whole("99999999999"))
        assertEquals(Typed.Value(-31.24), FilterInput.degrees("-31.24", 90.0))
        assertEquals(Typed.Unreadable, FilterInput.degrees("91", 90.0))
        assertTrue(FilterInput.isRegex("a.*b"))
        assertFalse(FilterInput.isRegex("("))
    }

    @Test
    fun aFilterIsNamedByWhatIsSet() {
        assertEquals("", FilterText.describe(ItemFilter.NONE))
        assertEquals("Videos, at least 500 MB", FilterText.describe(ItemFilter.bigVideos()))
        assertEquals(
            "Photos, taken up to 26 Sep 2026, name has “screenshot”",
            FilterText.describe(ItemFilter.oldScreenshots(LocalDate.parse("2026-12-25"))),
        )
        val family = PhotosAlbum("k", "Family", 3)
        assertEquals(
            "No favourites, 0:10 to 1:00 long, not uploaded from 1 Jan 2026, not in Family, " +
                "oldest first, at most 50 items, at most 1.5 GB in total",
            FilterText.describe(
                ItemFilter(
                    favourite = Need.WITHOUT,
                    lengthMs = Span(10_000, 60_000),
                    dates =
                        DateRange(
                            DateKind.UPLOADED,
                            from = LocalDate.parse("2026-01-01"),
                            outside = true,
                        ),
                    albumsLeftOut = listOf(family),
                    order = ItemOrder.OLDEST,
                    maxItems = 50,
                    maxTotalBytes = FilterInput.GB * 3 / 2,
                )
            ),
        )
    }
}
