package app.ytvr.extension

import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/**
 * The stream-URL cache's refetch policy, held as a decision table. The model it enforces was
 * measured on the device: googlevideo accepts the FIRST read of a spoofed URL and refuses later
 * range requests on it (2026-11-22: seek -> 403 storm, restart recovered; 2026-12-14: reproduced
 * at will, diagnosed with the `-Diagnostics` media log -- the seek's requests were correctly
 * normalised GETs and were refused anyway). So every playback period must first-read a fresh set:
 * a seek, an ad response, the content period after an ad, a set past the age cap, or no set at
 * all. `SpoofStreams.refetchNeeded` is that demand. There is deliberately no debounce: a demanded
 * refetch is mandatory, and suppressing it would re-assign a possibly-used URL set.
 */
class SpoofStreamsUrlCacheTest {

    private val now = 1_000_000L

    private fun entry(ageMs: Long): SpoofStreams.CacheEntry = SpoofStreams.CacheEntry(Any(), now - ageMs)

    // ---- refetchNeeded: the demand table -------------------------------------

    @Test
    fun `no cached entry demands a refetch`() {
        assertTrue(SpoofStreams.refetchNeeded(false, false, null, now))
    }

    @Test
    fun `an ad response demands a refetch even on a fresh entry`() {
        assertTrue(
            SpoofStreams.refetchNeeded(true, false, entry(0L), now),
        )
    }

    @Test
    fun `the content prepare after an ad period demands a refetch`() {
        // The ad period consumed the previous set's first read; the content period that follows
        // must not reuse it. This is the branch the 9e8bb3d ordering bug silenced.
        assertTrue(
            SpoofStreams.refetchNeeded(false, true, entry(0L), now),
        )
    }

    @Test
    fun `an entry past the age cap demands a refetch`() {
        assertTrue(
            SpoofStreams.refetchNeeded(false, false, entry(SpoofStreams.MAX_URL_AGE_MS + 1L), now),
        )
    }

    @Test
    fun `a fresh entry with no period boundary is kept`() {
        assertFalse(
            SpoofStreams.refetchNeeded(false, false, entry(1_000L), now),
        )
    }

    // ---- the age boundary ------------------------------------------------------

    @Test
    fun `an entry fetched exactly at the threshold is still trusted`() {
        assertFalse(
            SpoofStreams.urlCacheExpired(now, SpoofStreams.CacheEntry(Any(), now - SpoofStreams.MAX_URL_AGE_MS)),
        )
    }

    @Test
    fun `an entry one millisecond past the threshold is expired`() {
        assertTrue(
            SpoofStreams.urlCacheExpired(now, SpoofStreams.CacheEntry(Any(), now - SpoofStreams.MAX_URL_AGE_MS - 1L)),
        )
    }

    // ---- the constants ----------------------------------------------------------

    @Test
    fun `the age cap is minutes not hours - a refetch must stay affordable`() {
        // One unauthenticated /player request per period: keep the backstop small enough to
        // recover quickly, large enough not to hammer the endpoint.
        assertTrue(
            SpoofStreams.MAX_URL_AGE_MS in 60_000L..600_000L,
            "MAX_URL_AGE_MS = ${SpoofStreams.MAX_URL_AGE_MS}: outside the 1-10 minute band",
        )
    }
}
