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
    fun anOpenRequestIsLeftAloneWhileTheWindowHoldsIt() {
        val states = mapOf("a" to REQUESTED, "b" to REQUESTED, "c" to UPLOADED)
        val plan = SafeOffloadPolicy.uploadPlan(states, 5)
        assertEquals(emptyList<String>(), plan.start)
        assertEquals(emptyList<String>(), plan.withdraw)
    }

    @Test
    fun aBackupItemWithNoOpenRequestIsAskedFor() {
        val plan = SafeOffloadPolicy.uploadPlan(mapOf("a" to QUEUED), 5)
        assertEquals(listOf("a"), plan.start)
    }
}
