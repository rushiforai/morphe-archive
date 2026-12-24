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
    fun theFolderWordingNamesTheCloudOriginalAndTheSwitch() {
        val text = SafeOffloadText.folderConfirmation()
        assertTrue("cloud original" in text)
        assertTrue("Trash local originals does not apply" in text)
    }
}
