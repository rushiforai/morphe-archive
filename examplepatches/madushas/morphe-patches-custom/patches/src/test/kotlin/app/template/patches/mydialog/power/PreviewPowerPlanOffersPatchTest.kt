package app.template.patches.mydialog.power

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PreviewPowerPlanOffersPatchTest {
    @Test
    fun `request rewrite changes only the preview flag`() {
        val original = """{"productType":"quick_addon","powerPlanUser":false,"page":1}"""
        val expected = """{"productType":"quick_addon","powerPlanUser":true,"page":1}"""

        assertEquals(
            expected,
            original.replace(POWER_PLAN_REQUEST_FALSE, POWER_PLAN_REQUEST_TRUE),
        )
    }

    @Test
    fun `injection uses the verified body and scratch registers`() {
        val smali = powerPlanPreviewSmali()

        assertTrue(smali.contains("invoke-virtual {v6, v2, v3}"))
        assertTrue(smali.contains("move-result-object v6"))
        assertTrue(smali.contains(POWER_PLAN_REQUEST_FALSE.replace("\"", "\\\"")))
        assertTrue(smali.contains(POWER_PLAN_REQUEST_TRUE.replace("\"", "\\\"")))
    }
}
