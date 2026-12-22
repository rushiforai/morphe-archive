package app.template.patches.apneo

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.PatchException
import app.template.patches.apneo.premium.APNEO_SUBSCRIPTION_ANCHOR
import app.template.patches.apneo.premium.APNEO_SUBSCRIPTION_REPLACEMENT
import app.template.patches.apneo.premium.applyApneoSubscriptionOverride
import app.template.patches.shared.Constants.APNEO_COMPATIBILITY
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ApneoTargetsTest {

    @Test
    fun `compatibility pins Apneo 1_5_13827 as APKS with Play signer`() {
        assertEquals("com.vmi.apneo.android", APNEO_COMPATIBILITY.packageName)
        assertEquals(ApkFileType.APKS, APNEO_COMPATIBILITY.apkFileType)
        assertTrue(
            APNEO_COMPATIBILITY.signatures.orEmpty().contains(
                "e3b4bada92e058364dff926c71ea4222f9c1ec6b27b5dc4cdb648ad0a1fb25d6",
            ),
        )
        val target = APNEO_COMPATIBILITY.targets.firstOrNull { it.version == "1.5.13827" }
        assertNotNull("1.5.13827 missing from Apneo targets", target)
        assertTrue(
            "13827 missing from Apneo target version codes",
            target!!.versionCodes.orEmpty().values.contains(13827),
        )
        assertEquals(22, target.minSdk)
    }

    @Test
    fun `subscription override replaces the single web-bundle anchor`() {
        val source = "return{version:e.version,${APNEO_SUBSCRIPTION_ANCHOR}reviewVisibility:e.reviewVisibility}"
        val result = applyApneoSubscriptionOverride(source)
        assertTrue(result.contains(APNEO_SUBSCRIPTION_REPLACEMENT))
        assertTrue(!result.contains(APNEO_SUBSCRIPTION_ANCHOR))
        assertEquals(source.length - APNEO_SUBSCRIPTION_ANCHOR.length + APNEO_SUBSCRIPTION_REPLACEMENT.length, result.length)
    }

    @Test(expected = PatchException::class)
    fun `subscription override fails closed when the anchor is missing`() {
        applyApneoSubscriptionOverride("return{version:e.version}")
    }

    @Test(expected = PatchException::class)
    fun `subscription override fails closed when the anchor is duplicated`() {
        applyApneoSubscriptionOverride(
            "x=${APNEO_SUBSCRIPTION_ANCHOR};y=${APNEO_SUBSCRIPTION_ANCHOR}",
        )
    }
}
