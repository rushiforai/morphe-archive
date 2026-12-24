package app.morphe.extension.shared.patches.toolkit

import app.morphe.extension.shared.patches.toolkit.UploadState.NOT_QUEUED
import app.morphe.extension.shared.patches.toolkit.UploadState.QUEUED
import app.morphe.extension.shared.patches.toolkit.UploadState.REQUESTED
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class StaleRequestsTest {
    private val minute = 60_000L

    private fun tracker() = StaleRequests(staleAfterMs = 5 * minute, maxRetries = 2)

    @Test
    fun aFreshRequestIsNotStale() {
        val tracker = tracker()
        assertTrue(tracker.due(mapOf("a" to REQUESTED), 0L).isEmpty())
        assertTrue(tracker.due(mapOf("a" to REQUESTED), 4 * minute).isEmpty())
    }

    @Test
    fun aRequestWaitingFiveMinutesIsDue() {
        val tracker = tracker()
        tracker.due(mapOf("a" to REQUESTED, "b" to QUEUED), 0L)
        assertEquals(listOf("a"), tracker.due(mapOf("a" to REQUESTED, "b" to QUEUED), 5 * minute))
    }

    @Test
    fun aRequestThatBecameAnUploadStartsOverIfRequestedAgain() {
        val tracker = tracker()
        tracker.due(mapOf("a" to REQUESTED), 0L)
        tracker.due(mapOf("a" to QUEUED), 3 * minute)
        assertTrue(tracker.due(mapOf("a" to REQUESTED), 6 * minute).isEmpty())
        assertEquals(listOf("a"), tracker.due(mapOf("a" to REQUESTED), 11 * minute))
    }

    @Test
    fun aWithdrawnKeyCountsFromItsNewRequest() {
        val tracker = tracker()
        tracker.due(mapOf("a" to REQUESTED), 0L)
        tracker.withdrawn(listOf("a"))
        assertTrue(tracker.due(mapOf("a" to NOT_QUEUED), 6 * minute).isEmpty())
        assertTrue(tracker.due(mapOf("a" to REQUESTED), 7 * minute).isEmpty())
        assertEquals(listOf("a"), tracker.due(mapOf("a" to REQUESTED), 12 * minute))
    }

    @Test
    fun retriesAreLimitedAndTheKeyThenCountsAsStuck() {
        val tracker = tracker()
        val requested = mapOf("a" to REQUESTED)
        var now = 0L
        repeat(2) {
            tracker.due(requested, now)
            now += 5 * minute
            assertEquals(listOf("a"), tracker.due(requested, now))
            tracker.withdrawn(listOf("a"))
        }
        tracker.due(requested, now)
        now += 5 * minute
        assertTrue(tracker.due(requested, now).isEmpty())
        assertEquals(listOf("a"), tracker.stuck(requested, now))
    }

    @Test
    fun clearForgetsEverything() {
        val tracker = tracker()
        tracker.due(mapOf("a" to REQUESTED), 0L)
        tracker.clear()
        assertTrue(tracker.due(mapOf("a" to REQUESTED), 6 * minute).isEmpty())
    }
}
