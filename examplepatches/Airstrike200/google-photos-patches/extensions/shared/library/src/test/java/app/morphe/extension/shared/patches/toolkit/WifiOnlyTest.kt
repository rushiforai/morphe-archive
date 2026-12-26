package app.morphe.extension.shared.patches.toolkit

import app.morphe.extension.shared.patches.toolkit.ExportSessionLedger.SessionState
import app.morphe.extension.shared.patches.toolkit.WifiOnly.Uploads
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class WifiOnlyTest {
    @Test
    fun onlyUnmeteredWifiCountsAsWifi() {
        assertEquals(Link.WIFI, WifiOnly.link(connected = true, mobile = false, metered = false))
        assertEquals(
            Link.LIMITED_WIFI,
            WifiOnly.link(connected = true, mobile = false, metered = true),
        )
        assertEquals(Link.NONE, WifiOnly.link(connected = false, mobile = false, metered = true))
    }

    @Test
    fun mobileDataIsNeverWifiEvenWhenTheCarrierCallsItFree() {
        assertEquals(Link.MOBILE, WifiOnly.link(connected = true, mobile = true, metered = false))
        assertEquals(Link.MOBILE, WifiOnly.link(connected = true, mobile = true, metered = true))
    }

    @Test
    fun downloadsGoOnWifiOnlyWhileTheSwitchIsOn() {
        assertEquals(
            listOf(Link.WIFI),
            Link.entries.filter { WifiOnly.mayDownload(on = true, link = it) },
        )
        assertTrue(Link.entries.all { WifiOnly.mayDownload(on = false, link = it) })
    }

    @Test
    fun openUploadsAreTakenBackOnlyWhereTheyWouldSpendData() {
        assertEquals(Uploads.GO, WifiOnly.uploads(true, Link.WIFI))
        assertEquals(Uploads.WAIT, WifiOnly.uploads(true, Link.NONE))
        assertEquals(Uploads.TAKE_BACK, WifiOnly.uploads(true, Link.MOBILE))
        assertEquals(Uploads.TAKE_BACK, WifiOnly.uploads(true, Link.LIMITED_WIFI))
        assertTrue(Link.entries.all { WifiOnly.uploads(false, it) == Uploads.GO })
    }

    @Test
    fun theQueueSaysWhatItWaitsForAndNothingOtherwise() {
        assertNull(WifiOnly.note(true, Link.WIFI))
        assertTrue(Link.entries.all { WifiOnly.note(false, it) == null })
        assertEquals("Waiting for Wi-Fi", WifiOnly.note(true, Link.MOBILE))
        assertEquals("Waiting for Wi-Fi", WifiOnly.note(true, Link.NONE))
        assertEquals(
            "Waiting for Wi-Fi that is not metered",
            WifiOnly.note(true, Link.LIMITED_WIFI),
        )
    }

    @Test
    fun aStartOffWifiSaysItWillWait() {
        assertNull(ExportPreflight.wifi(true, Link.WIFI))
        assertNull(ExportPreflight.wifi(false, Link.MOBILE))
        val warning = checkNotNull(ExportPreflight.wifi(true, Link.MOBILE))
        assertTrue(warning.message, "the phone is on mobile data" in warning.message)
    }

    @Test
    fun takingEverythingBackStartsNothing() {
        val plan =
            SafeOffloadPolicy.uploadPlan(
                mapOf(
                    "a" to UploadState.REQUESTED,
                    "b" to UploadState.NOT_QUEUED,
                    "c" to UploadState.UPLOADED,
                ),
                0,
            )
        assertEquals(listOf("a"), plan.withdraw)
        assertEquals(emptyList<String>(), plan.start)
    }

    @Test
    fun thePageShowsTheWaitInsteadOfDownloading() {
        val waiting =
            ExportBannerText.lineFor(SessionState.RUNNING, 3, 0L, 0L, "Waiting for Wi-Fi")
        assertTrue(checkNotNull(waiting).text.startsWith("Waiting for Wi-Fi •"))
        val going = ExportBannerText.lineFor(SessionState.RUNNING, 3, 0L, 0L)
        assertTrue(checkNotNull(going).text.startsWith("Downloading •"))
        assertFalse(waiting.canResume)
    }
}
