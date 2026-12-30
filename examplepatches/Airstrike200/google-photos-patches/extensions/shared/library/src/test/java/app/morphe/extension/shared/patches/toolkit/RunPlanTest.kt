package app.morphe.extension.shared.patches.toolkit

import app.morphe.extension.shared.patches.toolkit.ExportSessionLedger.Entry
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RunPlanTest {
    private fun saved(copy: PublishedCopy, savedBytes: Long = 1000L): Entry {
        val item =
            StorageScanner.MediaItem(
                "original", "media", "a.jpg", 1000L, 1000L, 1L, "", 0L,
                1, 1, 0L, false, false, false, "image/jpeg", 0.0, 0.0, "",
            )
        return Entry(item, "original").apply {
            start()
            published(copy, savedBytes, File("/p/a.jpg"))
        }
    }

    @Test
    fun aSavedCopyThatWasNeverHandedOverIsUploadedOnTheNextRun() {
        val entry = saved(PublishedCopy.Original("copy"))
        val plan = RunPlan.forEntries(listOf(entry), true)
        assertEquals(listOf(entry), plan.unsent)
        assertTrue(plan.small.isEmpty() && plan.large.isEmpty() && plan.verifying.isEmpty())
    }

    @Test
    fun oneAlreadyHandedOverIsOnlyChecked() {
        val entry = saved(PublishedCopy.Original("copy")).apply { awaitReupload() }
        val plan = RunPlan.forEntries(listOf(entry), true)
        assertEquals(listOf(entry), plan.verifying)
        assertTrue(plan.unsent.isEmpty())
    }

    @Test
    fun copiesThatMustNotStandForTheirOriginalAreLeftAlone() {
        val entries =
            listOf(
                saved(PublishedCopy.Untagged),
                saved(PublishedCopy.Original("original")),
                saved(PublishedCopy.Original("copy"), savedBytes = 100L),
            )
        assertTrue(RunPlan.forEntries(entries, true).unsent.isEmpty())
    }

    @Test
    fun savingCopiesNeverUploadsThem() {
        val entry = saved(PublishedCopy.Original("copy"))
        assertTrue(RunPlan.forEntries(listOf(entry), false).unsent.isEmpty())
    }
}
