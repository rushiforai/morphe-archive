package app.deadcrossing.patches.compat

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class EmptyYoumiSdksTest {
    @Test
    fun `Youmi class count is locked and the patch is unnamed`() {
        assertEquals(153, YOUMI_CLASSES)
        assertEquals(listOf("YOUMI_APP_ID", "YOUMI_PASSWORD"), YOUMI_META_KEYS)
        assertNull(emptyYoumiSdksPatch.name)
        assertTrue(YOUMI_PREFIX.startsWith("Lnet/youmi"))
        assertTrue(YOUMI_META_KEYS.none { it.contains("IAP", ignoreCase = true) })
    }
}
