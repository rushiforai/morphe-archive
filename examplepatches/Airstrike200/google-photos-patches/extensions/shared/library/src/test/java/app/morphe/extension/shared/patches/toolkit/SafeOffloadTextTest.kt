package app.morphe.extension.shared.patches.toolkit

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SafeOffloadTextTest {
    private fun text(plan: LocalOriginalsPlan) = SafeOffloadText.confirmation(8, "25 MB", 8, plan)

    @Test
    fun theSwitchDecidesWhatTheConfirmationSaysAboutLocalFiles() {
        val off = text(LocalOriginalsPlan.LEAVE)
        val on = text(LocalOriginalsPlan.TRASH)
        assertTrue("left alone" in off)
        assertFalse("Android's trash" in off)
        assertTrue("Android's trash" in on)
        assertFalse("left alone" in on)
    }

    @Test
    fun theTwoWordingsDiffer() {
        assertTrue(text(LocalOriginalsPlan.LEAVE) != text(LocalOriginalsPlan.TRASH))
        assertTrue(text(LocalOriginalsPlan.TRASH) != text(LocalOriginalsPlan.TRASH_NEEDS_ACCESS))
    }

    @Test
    fun aSwitchThatCannotActSaysSo() {
        val text = text(LocalOriginalsPlan.TRASH_NEEDS_ACCESS)
        assertTrue("not allowed yet" in text)
        assertTrue("left alone" in text)
    }

    @Test
    fun theDefaultKeepsTheOldBehaviourOfLeavingFilesAlone() {
        assertEquals(text(LocalOriginalsPlan.LEAVE), SafeOffloadText.confirmation(8, "25 MB", 8))
    }

    @Test
    fun theCountsAndTheQuestionAreStillThere() {
        val text = text(LocalOriginalsPlan.LEAVE)
        assertTrue("Items: 8 (25 MB)" in text)
        assertTrue("Quota-consuming items: 8" in text)
        assertTrue(text.endsWith("Would you like to start Safe Offload?"))
    }

    @Test
    fun theSwitchAndAccessPickThePlan() {
        assertEquals(LocalOriginalsPlan.LEAVE, LocalOriginalsPlan.of(false, true))
        assertEquals(LocalOriginalsPlan.LEAVE, LocalOriginalsPlan.of(false, false))
        assertEquals(LocalOriginalsPlan.TRASH, LocalOriginalsPlan.of(true, true))
        assertEquals(LocalOriginalsPlan.TRASH_NEEDS_ACCESS, LocalOriginalsPlan.of(true, false))
    }

    @Test
    fun theFolderWordingFollowsTheSwitchToo() {
        val off = SafeOffloadText.folderConfirmation(13, "9 MB", LocalOriginalsPlan.LEAVE)
        val on = SafeOffloadText.folderConfirmation(13, "9 MB", LocalOriginalsPlan.TRASH)
        assertTrue("is OFF" in off)
        assertTrue("is ON" in on)
        assertTrue("cloud original" in off)
        assertTrue("Files: 13 (9 MB)" in off)
    }

    @Test
    fun theFolderWordingCountsWhatWasLeftOutOnlyWhenThereIsSome() {
        val none = SafeOffloadText.folderConfirmation(13, "9 MB", LocalOriginalsPlan.LEAVE)
        val two = SafeOffloadText.folderConfirmation(13, "9 MB", LocalOriginalsPlan.LEAVE, 2)
        assertFalse("Left out" in none)
        assertTrue("Left out: 2" in two)
    }

    @Test
    fun filtersInUseAreNamed() {
        val filters = "Videos, at least 500 MB"
        val run = SafeOffloadText.confirmation(3, "2 GB", 3, filters = filters)
        val folder =
            SafeOffloadText.folderConfirmation(3, "2 GB", LocalOriginalsPlan.LEAVE, 1, filters)
        assertTrue("Filters: $filters" in run)
        assertTrue("Filters: $filters" in folder)
        assertFalse("Filters" in SafeOffloadText.confirmation(3, "2 GB", 3))
    }
}
