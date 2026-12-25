package app.morphe.extension.shared.patches.toolkit.source

import app.morphe.extension.shared.patches.toolkit.StorageScanner.MediaItem
import java.time.LocalDate
import java.time.ZoneOffset
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

private const val MB = 1024L * 1024L

@Suppress("LongParameterList")
internal fun media(
    name: String,
    bytes: Long = MB,
    taken: Long = day("2026-06-15"),
    mime: String = "image/jpeg",
    duration: Long = 0,
    motion: Boolean = false,
    width: Int = 4000,
    height: Int = 3000,
    latitude: Double = 0.0,
    longitude: Double = 0.0,
    caption: String = "",
) =
    MediaItem(
        "key-$name", "media-$name", name, bytes, bytes, taken, "", 0, width, height, duration,
        false, false, motion, mime, latitude, longitude, caption,
    )

internal fun day(text: String): Long =
    LocalDate.parse(text).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()

class ItemFilterTest {
    private val photo = media("IMG_1.jpg")
    private val video = media("VID_1.mp4", 600 * MB, mime = "video/mp4", duration = 90_000)
    private val motion = media("MVIMG_1.jpg", duration = 2_000, motion = true)

    @Test
    fun anEmptyFilterLetsEverythingBy() {
        assertFalse(ItemFilter.NONE.isSet)
        listOf(photo, video, motion, media("x", 0, 0)).forEach {
            assertTrue(ItemFilter.NONE.allows(it))
        }
    }

    @Test
    fun aMotionPhotoIsAPhotoAndNotAVideo() {
        val names = { kind: ItemKind ->
            listOf(photo, video, motion).filter(ItemFilter(kind = kind)::allows).map { it.filename }
        }
        assertEquals(listOf("IMG_1.jpg", "MVIMG_1.jpg"), names(ItemKind.PHOTO))
        assertEquals(listOf("VID_1.mp4"), names(ItemKind.VIDEO))
        assertEquals(listOf("MVIMG_1.jpg"), names(ItemKind.MOTION_PHOTO))
    }

    @Test
    fun rangesIncludeBothEndsAndNeverAnUnknownValue() {
        val filter = ItemFilter(bytes = Span(10 * MB, 20 * MB))
        assertTrue(filter.allows(media("a", 10 * MB)))
        assertTrue(filter.allows(media("a", 20 * MB)))
        assertFalse(filter.allows(media("a", 20 * MB + 1)))
        assertFalse(ItemFilter(bytes = Span(max = MB)).allows(media("a", 0)))
        assertFalse(ItemFilter(lengthMs = Span(max = 100_000)).allows(photo))
        assertTrue(ItemFilter(lengthMs = Span(max = 100_000)).allows(video))
        assertFalse(ItemFilter(width = Span(min = 4001)).allows(photo))
        assertTrue(ItemFilter(height = Span(max = 3000)).allows(photo))
    }

    @Test
    fun daysAreWholeAndUndatedItemsAreNeverInADateFilter() {
        val june = DateRange(from = LocalDate.parse("2026-06-01"), to = LocalDate.parse("2026-06-30"))
        val inside = ItemFilter(dates = june)
        val outside = ItemFilter(dates = june.copy(outside = true))
        val firstMs = media("a", taken = day("2026-06-01"))
        val lastMs = media("a", taken = day("2026-07-01") - 1)
        val after = media("a", taken = day("2026-07-01"))
        assertTrue(inside.allows(firstMs) && inside.allows(lastMs) && !inside.allows(after))
        assertTrue(!outside.allows(firstMs) && !outside.allows(lastMs) && outside.allows(after))
        val undated = media("a", taken = 0)
        assertFalse(inside.allows(undated) || outside.allows(undated))
    }

    @Test
    fun aRangePickedBackwardsIsTurnedAround() {
        val early = LocalDate.parse("2026-01-01")
        val late = LocalDate.parse("2026-02-01")
        assertEquals(DateRange(from = early, to = late), DateRange(from = late).withTo(early))
        assertEquals(DateRange(from = early, to = late), DateRange(to = early).withFrom(late))
    }

    @Test
    fun anUploadDateIsLeftToTheDatabase() {
        val dates = DateRange(DateKind.UPLOADED, from = LocalDate.parse("2030-01-01"))
        assertTrue(ItemFilter(dates = dates).allows(photo))
    }

    @Test
    fun aTextRuleTakesAnyOfItsWordsInAnyCase() {
        val rule = TextRule("screenshot, img_")
        assertTrue(rule.allows("Screenshot_2026.png"))
        assertTrue(rule.allows("IMG_1.jpg"))
        assertFalse(rule.allows("VID_1.mp4"))
        assertTrue(rule.copy(without = true).allows("VID_1.mp4"))
        assertFalse(rule.copy(without = true).allows("IMG_1.jpg"))
        assertTrue(TextRule(" ", without = true).allows("anything"))
    }

    @Test
    fun wordsAreNotReadAsAnExpressionUnlessAsked() {
        assertTrue(TextRule("(1)").allows("photo(1).jpg"))
        assertFalse(TextRule("i.g").allows("IMG.jpg"))
        assertTrue(TextRule("i.g", regex = true).allows("IMG.jpg"))
    }

    @Test
    fun searchLooksInTheNameAndTheDescription() {
        val filter = ItemFilter(search = " beach ")
        assertTrue(filter.allows(media("Beach.jpg")))
        assertTrue(filter.allows(media("a.jpg", caption = "At the beach")))
        assertFalse(filter.allows(photo))
    }

    @Test
    fun placesNeedALocation() {
        val cairo = media("a", latitude = 30.04, longitude = 31.24)
        assertTrue(ItemFilter(location = Need.WITH).allows(cairo))
        assertFalse(ItemFilter(location = Need.WITH).allows(photo))
        assertTrue(ItemFilter(location = Need.WITHOUT).allows(photo))
        assertFalse(ItemFilter(location = Need.WITHOUT).allows(cairo))
        val egypt = ItemFilter(area = MapArea(22.0, 31.7, 24.7, 36.9))
        assertTrue(egypt.allows(cairo))
        assertFalse(egypt.allows(media("a", latitude = 48.8, longitude = 2.3)))
        assertFalse(ItemFilter(area = MapArea(-1.0, 1.0, -1.0, 1.0)).allows(photo))
        assertTrue(MapArea(-20.0, -10.0, 170.0, -170.0).contains(-15.0, 179.0))
        assertFalse(MapArea(-20.0, -10.0, 170.0, -170.0).contains(-15.0, 0.0))
    }

    @Test
    fun itemsComeInOrderAndWithinTheLimits() {
        val big = media("big", 700 * MB, taken = day("2026-01-02"))
        val old = media("old", 200 * MB, taken = day("2020-01-01"))
        val new = media("new", 300 * MB, taken = day("2026-05-01"))
        val undated = media("undated", 100 * MB, taken = 0)
        val all = listOf(old, undated, new, big)
        val names = { filter: ItemFilter -> filter.arrange(all).map { it.filename } }
        assertEquals(listOf("big", "new", "old", "undated"), names(ItemFilter.NONE))
        assertEquals(
            listOf("new", "big", "old", "undated"),
            names(ItemFilter(order = ItemOrder.NEWEST)),
        )
        assertEquals(
            listOf("old", "big", "new", "undated"),
            names(ItemFilter(order = ItemOrder.OLDEST)),
        )
        assertEquals(listOf("big", "new"), names(ItemFilter(maxItems = 2)))
        // The 700 MB one does not fit in 500 MB, the two after it do.
        assertEquals(listOf("new", "old"), names(ItemFilter(maxTotalBytes = 500 * MB)))
        assertEquals(4, ItemFilter(maxItems = 1, maxTotalBytes = 1).withoutLimits().arrange(all).size)
    }

    @Test
    fun theQuickPicksFindWhatTheySay() {
        assertTrue(ItemFilter.bigVideos().allows(video))
        assertFalse(ItemFilter.bigVideos().allows(media("a.mp4", MB, mime = "video/mp4")))
        val screenshots = ItemFilter.oldScreenshots(LocalDate.parse("2026-12-25"))
        assertTrue(screenshots.allows(media("Screenshot_1.png", taken = day("2026-09-26"))))
        assertFalse(screenshots.allows(media("Screenshot_1.png", taken = day("2026-09-27"))))
        val whatsApp = ItemFilter.whatsApp()
        assertTrue(whatsApp.allows(media("IMG-20261219-WA0000.jpg")))
        assertTrue(whatsApp.allows(media("WhatsApp Image 2026.jpeg")))
        assertFalse(whatsApp.allows(media("sea-water.jpg")))
    }
}
