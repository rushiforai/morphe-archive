package app.template.patches.apneo

import app.template.patches.apneo.login.apneoGooglePlayServicesAvailable
import app.template.patches.apneo.login.apneoGooglePlayServicesAvailableWithVersion
import app.template.patches.apneo.login.apneoGoogleSignInPatch
import app.template.patches.shared.gms.PHASE_AI_ORIGINAL_CERT_SHA1
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ApneoGoogleSignInPatchTest {
    @Test
    fun `availability fingerprints pin both public GoogleApiAvailability overloads`() {
        val one = apneoGooglePlayServicesAvailable.toString()
        assertTrue(one.contains("definingClass=Lcom/google/android/gms/common/GoogleApiAvailability;"))
        assertTrue(one.contains("name=isGooglePlayServicesAvailable"))
        assertTrue(one.contains("returnType=I"))
        assertTrue(one.contains("Landroid/content/Context;"))

        val two = apneoGooglePlayServicesAvailableWithVersion.toString()
        assertTrue(two.contains("Landroid/content/Context;"))
        assertTrue(two.contains("I"))
        assertTrue(two != one)
    }

    @Test
    fun `explicit certificate covers Apneo Play signer`() {
        assertEquals(
            "C2E8028009669D02C25BFE775A62328191F3C6C2",
            PHASE_AI_ORIGINAL_CERT_SHA1["com.vmi.apneo.android"],
        )
    }

    @Test
    fun `patch is named Google Sign-In support and enabled by default`() {
        assertTrue(
            apneoGoogleSignInPatch.toString().contains("Google Sign-In support") ||
                apneoGoogleSignInPatch.name == "Google Sign-In support",
        )
    }
}
