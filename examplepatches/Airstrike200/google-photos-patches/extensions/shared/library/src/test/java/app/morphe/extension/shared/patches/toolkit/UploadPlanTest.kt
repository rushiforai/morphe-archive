package app.morphe.extension.shared.patches.toolkit

import app.morphe.extension.shared.patches.toolkit.UploadState.FAILED
import app.morphe.extension.shared.patches.toolkit.UploadState.NOT_QUEUED
import app.morphe.extension.shared.patches.toolkit.UploadState.QUEUED
import app.morphe.extension.shared.patches.toolkit.UploadState.REQUESTED
import app.morphe.extension.shared.patches.toolkit.UploadState.UPLOADED
import org.junit.Assert.assertEquals
import org.junit.Test

class UploadPlanTest {
    @Test
    fun startsWhatIsNotRequestedUpToTheWindow() {
        val states = mapOf("a" to REQUESTED, "b" to NOT_QUEUED, "c" to FAILED, "d" to NOT_QUEUED)
        val plan = SafeOffloadPolicy.uploadPlan(states, 3)
        assertEquals(listOf("b", "c"), plan.start)
        assertEquals(emptyList<String>(), plan.withdraw)
    }

    @Test
    fun withdrawsRequestsBeyondTheWindow() {
        val states = mapOf("a" to REQUESTED, "b" to REQUESTED, "c" to REQUESTED)
        val plan = SafeOffloadPolicy.uploadPlan(states, 2)
        assertEquals(emptyList<String>(), plan.start)
        assertEquals(listOf("c"), plan.withdraw)
    }

    @Test
    fun aStaleRequestIsWithdrawnAndNoLongerFillsTheWindow() {
        val states = mapOf("a" to REQUESTED, "b" to REQUESTED, "c" to NOT_QUEUED)
        val plan = SafeOffloadPolicy.uploadPlan(states, 2, stale = listOf("a"))
        assertEquals(listOf("a"), plan.withdraw)
        assertEquals(listOf("c"), plan.start)
    }

    @Test
    fun aStaleKeyThatIsNoLongerRequestedIsIgnored() {
        val states = mapOf("a" to QUEUED, "b" to UPLOADED)
        val plan = SafeOffloadPolicy.uploadPlan(states, 5, stale = listOf("a", "b"))
        assertEquals(emptyList<String>(), plan.withdraw)
        assertEquals(listOf("a"), plan.start)
    }

    @Test
    fun staleKeysAreNotWithdrawnTwiceWhenTheWindowOverflows() {
        val states = mapOf("a" to REQUESTED, "b" to REQUESTED, "c" to REQUESTED)
        val plan = SafeOffloadPolicy.uploadPlan(states, 1, stale = listOf("a"))
        assertEquals(listOf("a", "c"), plan.withdraw)
        assertEquals(emptyList<String>(), plan.start)
    }
}
