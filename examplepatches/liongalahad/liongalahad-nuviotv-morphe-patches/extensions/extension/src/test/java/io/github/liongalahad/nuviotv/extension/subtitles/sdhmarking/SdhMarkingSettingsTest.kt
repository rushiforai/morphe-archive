package io.github.liongalahad.nuviotv.extension.subtitles.sdhmarking

import io.github.liongalahad.nuviotv.extension.settings.MorpheSettingsRuntime

import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertFalse
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class SdhMarkingSettingsTest {
    @Test
    fun `sdh marking defaults on and persists independently`() {
        val application = ApplicationProvider.getApplicationContext<android.app.Application>()
        MorpheSettingsRuntime.initialize(application)
        application.getSharedPreferences(MorpheSettingsRuntime.PREFERENCES_NAME, 0)
            .edit().remove(SdhMarkingSettings.SDH_MARKING_KEY).commit()
        assertTrue(SdhMarkingSettings.isSdhMarkingEnabled())

        SdhMarkingSettings.setSdhMarkingEnabled(application, false)
        assertFalse(SdhMarkingSettings.isSdhMarkingEnabled())

        assertTrue(SdhMarkingSettings.toggleSdhMarkingEnabled())
        assertTrue(SdhMarkingSettings.isSdhMarkingEnabled())
        assertEquals("Mark SDH subtitles", SdhMarkingSettings.sdhMarkingTitle())

        SdhMarkingSettings.setSdhMarkingEnabled(application, false)
    }
}
