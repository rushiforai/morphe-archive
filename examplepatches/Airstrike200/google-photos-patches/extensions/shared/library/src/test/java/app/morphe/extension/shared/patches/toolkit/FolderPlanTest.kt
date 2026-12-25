package app.morphe.extension.shared.patches.toolkit

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FolderPlanTest {
    private fun file(name: String, key: String, before: String? = null) =
        FolderFile(File("/f/$name"), key, before)

    private fun plan(
        vararg files: FolderFile,
        charged: Set<String> = emptySet(),
        free: Set<String> = emptySet(),
    ) = FolderPlan.of(files.toList(), charged, free)

    @Test
    fun anUntouchedFileIsTheSourceOfItsOriginal() {
        val plan = plan(file("a.jpg", "A"), file("b.jpg", "B"), charged = setOf("A"))
        assertEquals(mapOf("A" to File("/f/a.jpg")), plan.sources)
        assertEquals(listOf(File("/f/b.jpg")), plan.unmatched)
        assertTrue(plan.leftoverKeys.isEmpty())
    }

    @Test
    fun aFileStampedInPlaceStillFindsItsOriginalAndGivesUpItsOldRequest() {
        val plan = plan(file("a.jpg", "A2", "A"), charged = setOf("A"))
        assertEquals(mapOf("A" to File("/f/a.jpg")), plan.sources)
        assertEquals(setOf("A2"), plan.leftoverKeys)
        assertTrue(plan.unmatched.isEmpty())
    }

    @Test
    fun theUntouchedFileWinsOverAStampedOne() {
        val plan = plan(file("s.jpg", "A2", "A"), file("a.jpg", "A"), charged = setOf("A"))
        assertEquals(mapOf("A" to File("/f/a.jpg")), plan.sources)
    }

    @Test
    fun aStampedFileThatDidUploadIsNotUploadedTwice() {
        val plan = plan(file("a.jpg", "A2", "A"), charged = setOf("A"), free = setOf("A2"))
        assertTrue(plan.sources.isEmpty())
        assertTrue(plan.leftoverKeys.isEmpty())
        assertEquals(listOf(File("/f/a.jpg")), plan.alreadyFree)
    }

    @Test
    fun twoFilesWithTheSameContentGiveOneCopy() {
        val plan = plan(file("a.jpg", "A"), file("b.jpg", "A"), charged = setOf("A"))
        assertEquals(1, plan.sources.size)
        assertTrue(plan.unmatched.isEmpty())
    }

    @Test
    fun filesInAndroidsTrashAreLeftOut() {
        assertFalse(FolderPlan.isCandidate(".trashed-1800532903-IMG.heic"))
        assertTrue(FolderPlan.isCandidate("IMG.heic"))
    }
}
