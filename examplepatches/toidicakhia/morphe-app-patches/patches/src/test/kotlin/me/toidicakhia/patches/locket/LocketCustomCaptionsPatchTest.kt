package me.toidicakhia.patches.locket

import app.morphe.patcher.patch.Option
import me.toidicakhia.patches.locket.captions.locketCustomCaptionsPatch
import me.toidicakhia.patches.locket.extra.locketExtraMenuPatch
import me.toidicakhia.patches.shared.Constants
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class LocketCustomCaptionsPatchTest {

    @Test
    @Suppress("UNCHECKED_CAST")
    fun `patch metadata targets Locket captions category with expected dependencies and option`() {
        assertEquals("Custom captions studio", locketCustomCaptionsPatch.name)
        assertTrue(locketCustomCaptionsPatch.default)
        assertEquals(LocketCategories.CAPTIONS, locketCustomCaptionsPatch.category)
        assertTrue(
            locketCustomCaptionsPatch.compatibility?.contains(Constants.LOCKET_COMPATIBILITY) == true,
            "Patch must be compatible with LOCKET_COMPATIBILITY"
        )
        assertTrue(
            locketCustomCaptionsPatch.dependencies.contains(locketExtraMenuPatch),
            "Patch must depend on locketExtraMenuPatch"
        )
        assertTrue(
            locketCustomCaptionsPatch.dependencies.contains(locketConfigConstantsPatch),
            "Patch must depend on locketConfigConstantsPatch"
        )

        val option = locketCustomCaptionsPatch.options["customCaptions"] as? Option<String>
        assertNotNull(option, "customCaptions stringOption must be registered")
        assertEquals("", option.default)
    }
}
