package app.template.patches.strava.shared

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test

class StravaSettingsStateTest {

    @Test
    fun `reset restores settings defaults after a previous run`() {
        morpheAccentSelection = "Blue"
        morpheUnlockShareOverlays = true
        morpheSuConsole = true

        resetStravaSettingsState()

        assertNull(morpheAccentSelection)
        assertFalse(morpheUnlockShareOverlays)
        assertFalse(morpheSuConsole)
    }
}
