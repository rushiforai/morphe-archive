package dev.jason.gboardpatches.patches.gboard.registry

import dev.jason.gboardpatches.patches.gboard.shared.generated.GboardTargetAdmission
import dev.jason.gboardpatches.patches.gboard.shared.repoJson
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class GboardContributionWiringTest {
    @Test
    fun `typed wiring covers every multi-contribution catalog feature`() {
        val expected = repoJson("patches/src/main/resources/gboard/gboard-port-product-catalog.json")
            .getAsJsonArray("features").map { it.asJsonObject }
            .filter { it.getAsJsonArray("contributions").size() > 1 }
            .associate { f -> f["feature_id"].asString.let { it to GboardTargetAdmission.admittedContributionIdsByFeature.getValue(it) } }
        assertEquals(expected, GboardContributionWiring.registeredContributionIdsByFeature)
    }

    @Test
    fun `independent execution units can be admitted without sibling mutations`() {
        assertEquals(setOf("zhuyin_slide_input.soft_key"), GboardContributionWiring.activeContributionIds("zhuyin_slide_input", setOf("zhuyin_slide_input.soft_key")))
        assertEquals(setOf("long_press_editing_shortcuts.pointer"), GboardContributionWiring.activeContributionIds("long_press_editing_shortcuts", setOf("long_press_editing_shortcuts.pointer")))
    }

    @Test
    fun `indivisible shared patch stages fail closed when partially admitted`() {
        assertThrows(IllegalStateException::class.java) { GboardContributionWiring.activeContributionIds("g_logo_on_spacebar", setOf("g_logo_on_spacebar.before_bind")) }
    }
}
