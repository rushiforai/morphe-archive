package app.sledgesune.extension.pixiv

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DoubleTapTest {
    @Test
    fun onlyAQuickSecondTapOnTheSameWorkCounts() {
        assertFalse(DoubleTapBookmarkPatch.Taps.isSecond("a", 1000, 300))
        assertTrue(DoubleTapBookmarkPatch.Taps.isSecond("a", 1200, 300))
        assertFalse("a third tap starts over", DoubleTapBookmarkPatch.Taps.isSecond("a", 1300, 300))
        assertFalse("another work", DoubleTapBookmarkPatch.Taps.isSecond("b", 1400, 300))
        assertFalse("too late", DoubleTapBookmarkPatch.Taps.isSecond("b", 1800, 300))
    }
}
