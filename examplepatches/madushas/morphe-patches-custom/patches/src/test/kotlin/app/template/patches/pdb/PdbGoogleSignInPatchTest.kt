package app.template.patches.pdb

import app.template.patches.pdb.login.PDB_GOOGLE_SIGNIN_ANCHOR_STRINGS
import app.template.patches.pdb.login.pdbGooglePlayServicesAvailable
import app.template.patches.pdb.login.pdbGoogleSignInPatch
import app.template.patches.shared.gms.PHASE_AI_ORIGINAL_CERT_SHA1
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PdbGoogleSignInPatchTest {
    @Test
    fun `availability fingerprint pins Pdb GoogleApiAvailabilityLight shape and literals`() {
        val description = pdbGooglePlayServicesAvailable.toString()
        assertTrue(description.contains("returnType=I"))
        assertTrue(description.contains("I"))
        assertTrue(description.contains("Landroid/content/Context;"))
        assertEquals(
            listOf(
                "com.google.app.id",
                "com.google.android.gms.version",
                "MetadataValueReader",
                "This should never happen.",
            ),
            PDB_GOOGLE_SIGNIN_ANCHOR_STRINGS,
        )
    }

    @Test
    fun `explicit certificate covers Pdb 2_145_0 signer`() {
        assertEquals(
            PdbAnchors.SIGNER_SHA256,
            "1343aefb759cd892c9c84523d34544cae6881e6c01d2f7b162837b43c73723df",
        )
        assertEquals(
            "C2E08ED0BC51BAFE0576E317336F2C244335577E",
            PHASE_AI_ORIGINAL_CERT_SHA1["pdb.app"],
        )
    }

    @Test
    fun `patch is named Google Sign-In support and enabled by default`() {
        assertTrue(
            pdbGoogleSignInPatch.toString().contains("Google Sign-In support") ||
                pdbGoogleSignInPatch.name == "Google Sign-In support",
        )
        assertEquals(true, pdbGoogleSignInPatch.default)
    }
}
