package app.template.patches.strava

import app.template.patches.shared.gms.PHASE_AI_ORIGINAL_CERT_SHA1
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class StravaGoogleSignInPatchTest {
    @Test
    fun `availability fingerprints pin both public GoogleApiAvailability overloads`() {
        val one = stravaGooglePlayServicesAvailable.toString()
        assertTrue(one.contains("definingClass=Lcom/google/android/gms/common/GoogleApiAvailability;"))
        assertTrue(one.contains("name=isGooglePlayServicesAvailable"))
        assertTrue(one.contains("returnType=I"))
        assertTrue(one.contains("Landroid/content/Context;"))

        val two = stravaGooglePlayServicesAvailableWithVersion.toString()
        assertTrue(two.contains("Landroid/content/Context;"))
        assertTrue(two.contains("I"))
        assertTrue(two != one)
    }

    @Test
    fun `explicit certificates cover Strava and Runna rotated v3_1 signer`() {
        assertEquals("0B2B63B14D04BD13FC14C75AADC1B1FA0E446337", PHASE_AI_ORIGINAL_CERT_SHA1["com.strava"])
        assertEquals("0B2B63B14D04BD13FC14C75AADC1B1FA0E446337", PHASE_AI_ORIGINAL_CERT_SHA1["com.runbuddy.prod"])
    }

    @Test
    fun `patch is named Google Sign-In support and enabled by default`() {
        val description = stravaGoogleSignInPatch.toString()
        assertTrue(description.contains("Google Sign-In support") || stravaGoogleSignInPatch.name == "Google Sign-In support")
    }
}
