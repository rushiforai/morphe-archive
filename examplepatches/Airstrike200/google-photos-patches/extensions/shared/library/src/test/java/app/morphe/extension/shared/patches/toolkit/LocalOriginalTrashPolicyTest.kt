package app.morphe.extension.shared.patches.toolkit

import app.morphe.extension.shared.patches.toolkit.LocalOriginalTrashPolicy.Decision
import org.junit.Assert.assertEquals
import org.junit.Test

class LocalOriginalTrashPolicyTest {
    private fun decide(
        enabled: Boolean = true,
        location: String? = "/storage/emulated/0/Pictures/Test 2/IMG1.heic",
        expected: Long = 1_500_000L,
        copyOnDevice: Boolean = true,
        current: Long? = 1_500_000L,
    ) = LocalOriginalTrashPolicy.decide(enabled, location, expected, copyOnDevice, current)

    @Test
    fun trashesAnUnchangedOriginalWhoseCopyIsOnThePhone() {
        assertEquals(Decision.TRASH, decide())
    }

    @Test
    fun doesNothingWhileTheSettingIsOff() {
        assertEquals(Decision.OFF, decide(enabled = false))
    }

    @Test
    fun keepsAFileTheCopyWasNotMadeFrom() {
        assertEquals(Decision.NOT_RECORDED, decide(location = null))
        assertEquals(Decision.NOT_RECORDED, decide(location = "  "))
        assertEquals(Decision.NOT_RECORDED, decide(expected = 0L))
    }

    @Test
    fun keepsTheOriginalWhenNothingOfThePhotoWouldStayOnThePhone() {
        assertEquals(Decision.COPY_MISSING, decide(copyOnDevice = false))
    }

    @Test
    fun keepsAFileThatChangedAfterItWasCopied() {
        assertEquals(Decision.CHANGED, decide(current = 1_500_001L))
        assertEquals(Decision.CHANGED, decide(current = 10L))
    }

    @Test
    fun anUnreadableFileIsLeftToTheTrashStepToReport() {
        assertEquals(Decision.TRASH, decide(current = null))
    }

    @Test
    fun theSettingIsCheckedFirst() {
        assertEquals(Decision.OFF, decide(enabled = false, location = null, copyOnDevice = false))
    }
}
