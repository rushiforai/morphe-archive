package app.ckzorigins.patches.mono

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class EmptyTelemetrySdksTest {
    @Test
    fun `each SDK prefix has a locked remove count and no KEEP shells`() {
        assertEquals(
            listOf(
                "Lcom/flurry/" to 940,
                "Lcom/tapjoy/" to 72,
                "Lcom/chartboost/" to 186,
                "Lcom/facebook/" to 17,
                "Lcom/amazon/device/ads/" to 126,
                "Lcom/kontagent/" to 66,
                "Lcom/mobileapptracker/" to 9,
                "Lcom/playhaven/" to 80,
                "Lcom/google/analytics/" to 81,
            ),
            TELEMETRY_SDK_REMOVE_PREFIXES,
        )
        assertEquals(TELEMETRY_SDK_REMOVE_PREFIXES, TELEMETRY_SDK_PREFIXES)
        assertEquals(1577, TELEMETRY_SDK_REMOVE_PREFIXES.sumOf { it.second })
        assertEquals(4, NOTIFICATION_RECEIVER_INNERS.size)
        assertEquals(4, NOTIFICATION_RECEIVER_INNERS.toSet().size)
        assertTrue(NOTIFICATION_RECEIVER_INNERS.all { it.startsWith("Lcom/glu/plugins/NotificationReceiver\$") })
        assertEquals(emptySet(), TELEMETRY_SDK_KEEP)
    }

    @Test
    fun `wrappers stay in glu plugins and Amazon IAP is not a telemetry prefix`() {
        assertEquals(9, TELEMETRY_WRAPPERS.size)
        assertEquals(TELEMETRY_WRAPPERS.toSet(), TELEMETRY_WRAPPER_STUB_COUNTS.keys)
        for (type in TELEMETRY_WRAPPERS) {
            assertTrue(type.startsWith("Lcom/glu/plugins/"), type)
            assertFalse(type.startsWith("Lcom/glu/plugins/amazon/"), type)
        }
        assertTrue("Lcom/glu/plugins/AmazonGlu;" in TELEMETRY_WRAPPERS)
        assertFalse(TELEMETRY_SDK_PREFIXES.any { it.first.startsWith("Lcom/amazon/inapp/") })
        assertFalse(TELEMETRY_SDK_PREFIXES.any { it.first.startsWith("Lcom/amazon/ags/") })
        assertEquals(11, TELEMETRY_WRAPPER_STUB_COUNTS.getValue("Lcom/glu/plugins/FlurryGlu;"))
        assertEquals(38, TELEMETRY_WRAPPER_STUB_COUNTS.getValue("Lcom/glu/plugins/TapjoyGlu;"))
        assertEquals(5, TELEMETRY_WRAPPER_STUB_COUNTS.getValue("Lcom/glu/plugins/ChartBoostGlu;"))
        assertEquals(17, TELEMETRY_WRAPPER_STUB_COUNTS.getValue("Lcom/glu/plugins/AmazonGlu;"))
        assertEquals(TELEMETRY_WRAPPERS.toSet(), TELEMETRY_WRAPPER_REMOVED_COUNTS.keys)
        assertEquals(10, TELEMETRY_WRAPPER_REMOVED_COUNTS.values.sum())
        assertEquals(9, TELEMETRY_WRAPPER_INNER_COUNTS.getValue("Lcom/glu/plugins/TapjoyGlu;"))
        assertEquals(8, TELEMETRY_WRAPPER_INNER_COUNTS.getValue("Lcom/glu/plugins/FacebookGlu;"))
        assertEquals(4, TELEMETRY_WRAPPER_INNER_COUNTS.getValue("Lcom/glu/plugins/PlayHavenGlu;"))
        assertEquals(26, TELEMETRY_WRAPPER_INNER_COUNTS.values.sum())
        assertEquals(12, NOTIFICATION_MANAGER_STUBBED_METHODS)
    }

    @Test
    fun `store prefixes are locked and wrappers are not in the deleted trees`() {
        assertEquals(
            listOf(
                "Lcom/jakewharton/" to 6,
                "Landroid/support/v4/" to 309,
                "Lcom/google/android/vending/licensing/" to 25,
                "Lcom/wildtangent/brandboost/" to 87,
                "Lcom/amazon/ags/" to 195,
                "Lcom/amazon/inapp/" to 85,
                "Lcom/google/gson/" to 148,
            ),
            STORE_SDK_REMOVE_PREFIXES,
        )
        assertEquals(855, STORE_SDK_REMOVE_PREFIXES.sumOf { it.second })
        assertTrue(LICENSE_CHECKER.startsWith("Lcom/google/android/vending/licensing/"))
        assertFalse(STORE_SDK_REMOVE_PREFIXES.any { BRAND_BOOST_GLU.startsWith(it.first) })
        assertFalse(STORE_SDK_REMOVE_PREFIXES.any { AMAZON_GAME_CIRCLE.startsWith(it.first) })
        assertFalse(STORE_SDK_REMOVE_PREFIXES.any { AMAZON_IAP.startsWith(it.first) })
        assertEquals(2, STORE_WRAPPER_INNER_COUNTS.getValue(BRAND_BOOST_GLU))
        assertEquals(16, STORE_WRAPPER_INNER_COUNTS.getValue(AMAZON_GAME_CIRCLE))
        assertEquals(7, BRAND_BOOST_STUBBED_METHODS)
        assertEquals(2, BRAND_BOOST_REMOVED_METHODS)
        assertEquals(19, GAME_CIRCLE_STUBBED_METHODS)
        assertEquals(9, GAME_CIRCLE_REMOVED_METHODS)
        assertEquals(9, AMAZON_IAP_STUBBED_METHODS)
    }
}
