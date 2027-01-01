package dev.jason.gboardpatches.patches.gboard.features.expressivekeyboard

import dev.jason.gboardpatches.patches.gboard.registry.gboardExpressiveKeyboardPatch
import dev.jason.gboardpatches.patches.gboard.shared.GboardSoftKeyFamilyFeature
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GboardExpressiveKeyboardPatchShapeTest {

    @Test
    fun `public expressive keyboard patch is enabled by default`() {
        assertTrue(gboardExpressiveKeyboardPatch.default)
        assertEquals("Expressive Keyboard (Beta)", gboardExpressiveKeyboardPatch.name)
    }

    @Test
    fun `softkey family feature declares expressive keyboard with expected order and runtime call`() {
        val feature = GboardSoftKeyFamilyFeature.EXPRESSIVE_KEYBOARD
        assertEquals(null, feature.beforeOrder)
        assertEquals(550, feature.afterOrder)
        assertEquals(1, feature.afterRuntimeCalls.size)
        assertTrue(
            feature.afterRuntimeCalls.single().encodedAbi.contains(
                "Ldev/jason/gboardpatches/extension/expressive/ExpressiveKeyboardRuntime;->afterSoftKeyBound"
            )
        )
    }
}
