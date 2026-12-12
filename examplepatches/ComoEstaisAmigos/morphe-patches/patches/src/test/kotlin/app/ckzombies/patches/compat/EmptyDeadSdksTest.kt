package app.ckzombies.patches.compat

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class EmptyDeadSdksTest {
    @Test
    fun `remove prefix counts lock the stock SDK split`() {
        assertEquals(
            listOf(
                OPENFEINT_PACKAGE to 319,
                "Lcom/flurry/" to 49,
                "Lcom/playhaven/" to 92,
                "Lcom/urbanairship/" to 95,
                "Lcom/tapjoy/" to 57,
                "Lcom/google/protobuf/" to 17,
                "Lcom/loopj/android/" to 14,
            ),
            DEAD_SDK_REMOVE_PREFIXES,
        )
        assertEquals(emptyList(), DEAD_SDK_EMPTY_PREFIXES)
        assertEquals(DEAD_SDK_REMOVE_PREFIXES, DEAD_SDK_PREFIXES)
        assertEquals(643, DEAD_SDK_REMOVE_PREFIXES.sumOf { it.second })
        assertEquals(319, OPENFEINT_CLASSES)
    }

    @Test
    fun `only TapjoyFeaturedAppObject stays as a KEEP shell`() {
        assertEquals(setOf(TAPJOY_FEATURED_APP), DEAD_SDK_KEEP)
        assertEquals(DEAD_SDK_STUB_SHELLS, DEAD_SDK_KEEP)
        assertTrue(TAPJOY_FEATURED_APP.startsWith("Lcom/tapjoy/"))
        assertFalse(TAPJOY_CONNECT in DEAD_SDK_KEEP)
        assertFalse(FLURRY_AGENT in DEAD_SDK_KEEP)
        assertFalse(OPENFEINT_DELEGATE in DEAD_SDK_KEEP)
        assertFalse(PUSH_MANAGER in DEAD_SDK_KEEP)
        assertFalse(PUSH_PREFS in DEAD_SDK_KEEP)
        assertFalse(UA_PREFS in DEAD_SDK_KEEP)
        assertEquals(57, DEAD_SDK_REMOVE_PREFIXES.single { it.first == "Lcom/tapjoy/" }.second)
        assertEquals(43, TAPJOY_INTERFACE_STUBBED_METHODS)
        assertEquals(0, TAPJOY_INTERFACE_REMOVED_METHODS)
        assertEquals(3, TAPJOY_INTERFACE_INNERS)
    }

    @Test
    fun `OpenFeint inner and PlayHaven delegates are rewritten before delete`() {
        assertEquals(3, PLAYHAVEN_DELEGATES.size)
        assertEquals(3, PLAYHAVEN_DELEGATES.toSet().size)
        assertTrue(PLAYHAVEN_DELEGATES.all { it.startsWith("Lcom/glu/android/GluPlayHaven\$") })
        assertTrue("Lcom/glu/android/GluPlayHaven\$PublisherContentRequest;" in PLAYHAVEN_DELEGATES)
        assertTrue("Lcom/glu/android/GluPlayHaven\$PublisherOpenRequest;" in PLAYHAVEN_DELEGATES)
        assertTrue("Lcom/glu/android/GluPlayHaven\$ContentRequest;" in PLAYHAVEN_DELEGATES)
        assertFalse(GLU_OPENFEINT_INNER.startsWith(OPENFEINT_PACKAGE))
        assertFalse(GLU_OPENFEINT.startsWith(OPENFEINT_PACKAGE))
        assertEquals(13, GLU_OPENFEINT_STUBBED_METHODS)
        assertEquals(35, GLU_PLAYHAVEN_STUBBED_METHODS)
    }
}
