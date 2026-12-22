package app.template.patches.bing.ads

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BingAdsTargetsTest {
    @Test
    fun `current and legacy ad card composables have exact anchors`() {
        assertAnchor(
            adsCardContent,
            "Lay;",
            "AdsCardContent (AdsCardView.kt:392)",
            "a",
        )
        assertAnchor(
            legacyAdsCardContent,
            "Lay;",
            "LegacyAdsCardView (AdsCardView.kt:283)",
            "d",
        )
        assertAnchor(
            compactAdsCardContent,
            "Lay;",
            "CompactAdsCardView (AdsCardView.kt:200)",
            "c",
        )
        assertAnchor(
            adsCardViewTop,
            "Lay;",
            "AdsCardView (AdsCardView.kt:88)",
            "b",
        )
        assertEquals(3, extraAdComposables.size)
        assertTrue(extraAdComposables.all { f -> f.toString().contains("returnType=V") })
    }

    private fun assertAnchor(
        target: AdComposableTarget,
        owner: String,
        trace: String,
        methodName: String,
    ) {
        assertEquals(owner, target.owner)
        assertEquals(trace, target.trace)
        val description = target.fingerprint.toString()
        assertTrue(description.contains("definingClass=$owner"))
        assertTrue(description.contains("name=$methodName"))
        assertTrue(description.contains("returnType=V"))
        assertTrue(description.contains("Landroidx/compose/runtime/Composer;"))
        assertEquals(
            listOf("com.microsoft.copilotn.features.answercard.ads.view.$trace"),
            target.fingerprint.filters.orEmpty()
                .filterIsInstance<app.morphe.patcher.StringFilter>()
                .map { it.string() },
        )
    }
}
