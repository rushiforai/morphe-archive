package dev.jason.gboardpatches.patches.gboard.registry

import dev.jason.gboardpatches.patches.gboard.shared.generated.GboardTargetAdmission
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GboardSwipeDismissPatchRegistryTest {
    @Test
    fun swipeDismissIsAnIndependentDefaultEnabledPublicPatch() {
        assertEquals("Swipe Down to Dismiss Keyboard", gboardSwipeDismissPatch.name)
        assertTrue(gboardSwipeDismissPatch.default)
        assertTrue(
            gboardSwipeDismissPatch.description.orEmpty().contains(
                "Vuốt xuống từ thanh gợi ý hoặc thanh công cụ để đóng bàn phím.",
            ),
        )
        assertTrue(
            gboardSwipeDismissPatch.description.orEmpty().contains(
                "Swipe down from the suggestions or toolbar to close the keyboard.",
            ),
        )
        assertEquals(
            setOf("swipe_down_to_dismiss_keyboard.dispatch"),
            GboardTargetAdmission.admittedContributionIdsByFeature["swipe_down_to_dismiss_keyboard"],
        )
    }
}
