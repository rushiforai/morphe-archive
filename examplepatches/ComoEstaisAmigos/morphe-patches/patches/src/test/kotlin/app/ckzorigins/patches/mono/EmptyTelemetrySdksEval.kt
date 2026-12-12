package app.ckzorigins.patches.mono

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/**
 * What would have caught a patch that stubbed the Glu wrappers and left the SDK
 * URL constants in classes.dex, or that emptied Flurry's 940 classes because
 * class deletion was not wired yet.
 *
 * After [disableTelemetryPatch] the wrappers no longer name the deleted packages,
 * and [emptyTelemetrySdks] deletes those classes including the old KEEP shells.
 * [requireNoRefsTo] refuses the APK if a leftover invoke remains. DiskLruCache.createSharedDiskCache named PlayHaven crash
 * reporting; that method is stubbed so PlayHaven can go, then DiskLruCache itself is
 * deleted with [STORE_SDK_REMOVE_PREFIXES].
 */
class EmptyTelemetrySdksEval {
    @Test
    fun `every SDK host sits under a removed prefix`() {
        val byHost = mapOf(
            "adlog.flurry.com" to "Lcom/flurry/",
            "ads.flurry.com" to "Lcom/flurry/",
            "data.flurry.com" to "Lcom/flurry/",
            "ws.tapjoyads.com" to "Lcom/tapjoy/",
            "s3.amazonaws.com/tapjoy" to "Lcom/tapjoy/",
            "www.chartboost.com" to "Lcom/chartboost/",
            "graph.facebook.com" to "Lcom/facebook/",
            "m.facebook.com" to "Lcom/facebook/",
            "api.facebook.com" to "Lcom/facebook/",
            "amazon-adsystem.amazon.com" to "Lcom/amazon/device/ads/",
            "z-ecx.images-amazon.com" to "Lcom/amazon/device/ads/",
            "www.amazon.com/gp/aw/aap" to "Lcom/amazon/device/ads/",
            "api.geo.kontagent.net" to "Lcom/kontagent/",
            "fb-mobile-api.kontagent.net" to "Lcom/kontagent/",
            "engine.mobileapptracking.com" to "Lcom/mobileapptracker/",
            "play.google.com/store/apps/details" to "Lcom/playhaven/",
            "www.google-analytics.com" to "Lcom/google/analytics/",
            "ssl.google-analytics.com" to "Lcom/google/analytics/",
        )
        val prefixes = TELEMETRY_SDK_REMOVE_PREFIXES.map { it.first }.toSet()
        for ((host, prefix) in byHost) {
            assertTrue(prefix in prefixes, host)
        }
        assertEquals(18, byHost.size)
        assertEquals(4, NOTIFICATION_RECEIVER_INNERS.size)
    }

    @Test
    fun `Amazon ads are a telemetry prefix and Amazon IAP is a store prefix`() {
        assertNotNull(TELEMETRY_SDK_PREFIXES.find { it.first == "Lcom/amazon/device/ads/" })
        assertEquals(126, TELEMETRY_SDK_REMOVE_PREFIXES.single { it.first == "Lcom/amazon/device/ads/" }.second)
        assertTrue(TELEMETRY_SDK_PREFIXES.none { it.first.startsWith("Lcom/amazon/inapp/") })
        assertEquals(85, STORE_SDK_REMOVE_PREFIXES.single { it.first == "Lcom/amazon/inapp/" }.second)
        assertEquals(195, STORE_SDK_REMOVE_PREFIXES.single { it.first == "Lcom/amazon/ags/" }.second)
        assertFalse(STORE_SDK_REMOVE_PREFIXES.any { AMAZON_IAP.startsWith(it.first) })
    }

    @Test
    fun `TapjoyConnect is deleted with the rest of Tapjoy`() {
        assertTrue(TAPJOY_CONNECT.startsWith("Lcom/tapjoy/"))
        assertEquals(72, TELEMETRY_SDK_REMOVE_PREFIXES.single { it.first == "Lcom/tapjoy/" }.second)
    }

    /**
     * Disable telemetry deletes Tune. Modern Android no-ops when MobileAppTracker is gone.
     */
    @Test
    fun `Tune is deleted so Modern Android skips getDeviceId`() {
        assertEquals(9, TELEMETRY_SDK_REMOVE_PREFIXES.single { it.first == "Lcom/mobileapptracker/" }.second)
        assertTrue("Lcom/playhaven/" in TELEMETRY_SDK_REMOVE_PREFIXES.map { it.first })
        assertEquals(80, TELEMETRY_SDK_REMOVE_PREFIXES.single { it.first == "Lcom/playhaven/" }.second)
        assertFalse(DISK_LRU_CACHE.startsWith("Lcom/playhaven/"))
        assertEquals(6, STORE_SDK_REMOVE_PREFIXES.single { it.first == "Lcom/jakewharton/" }.second)
        assertTrue(DISK_LRU_CACHE.startsWith("Lcom/jakewharton/"))
    }

    @Test
    fun `Flurry is deleted entirely and wrapper inners drop SDK interfaces`() {
        assertEquals(940, TELEMETRY_SDK_REMOVE_PREFIXES.single { it.first == "Lcom/flurry/" }.second)
        assertEquals(9, TELEMETRY_WRAPPER_INNER_COUNTS.getValue("Lcom/glu/plugins/TapjoyGlu;"))
        assertEquals(8, TELEMETRY_WRAPPER_INNER_COUNTS.getValue("Lcom/glu/plugins/FacebookGlu;"))
        assertEquals(4, TELEMETRY_WRAPPER_INNER_COUNTS.getValue("Lcom/glu/plugins/PlayHavenGlu;"))
        assertEquals(1, TELEMETRY_WRAPPER_INNER_COUNTS.getValue("Lcom/glu/plugins/ChartBoostGlu;"))
        assertEquals(3, TELEMETRY_WRAPPER_INNER_COUNTS.getValue("Lcom/glu/plugins/AmazonGlu;"))
        assertEquals(1, TELEMETRY_WRAPPER_INNER_COUNTS.getValue("Lcom/glu/plugins/MobileAppTrackerGlu;"))
        assertFalse(TELEMETRY_WRAPPER_INNER_COUNTS.containsKey("Lcom/glu/plugins/FlurryGlu;"))
        assertFalse(TELEMETRY_WRAPPER_INNER_COUNTS.containsKey("Lcom/glu/plugins/KontagentGlu;"))
    }

    @Test
    fun `wrapper fields drop so the whole SDK tree deletes`() {
        assertEquals(186, TELEMETRY_SDK_REMOVE_PREFIXES.single { it.first == "Lcom/chartboost/" }.second)
        assertEquals(17, TELEMETRY_SDK_REMOVE_PREFIXES.single { it.first == "Lcom/facebook/" }.second)
        assertEquals(126, TELEMETRY_SDK_REMOVE_PREFIXES.single { it.first == "Lcom/amazon/device/ads/" }.second)
        assertEquals(66, TELEMETRY_SDK_REMOVE_PREFIXES.single { it.first == "Lcom/kontagent/" }.second)
        assertEquals(81, TELEMETRY_SDK_REMOVE_PREFIXES.single { it.first == "Lcom/google/analytics/" }.second)
        assertEquals(10, TELEMETRY_WRAPPER_REMOVED_COUNTS.values.sum())
    }

    @Test
    fun `support-v4 BrandBoost GameCircle and Gson are store deletes not KEEP shells`() {
        assertEquals(309, STORE_SDK_REMOVE_PREFIXES.single { it.first == "Landroid/support/v4/" }.second)
        assertEquals(87, STORE_SDK_REMOVE_PREFIXES.single { it.first == "Lcom/wildtangent/brandboost/" }.second)
        assertEquals(148, STORE_SDK_REMOVE_PREFIXES.single { it.first == "Lcom/google/gson/" }.second)
        assertEquals(2, STORE_WRAPPER_INNER_COUNTS.getValue(BRAND_BOOST_GLU))
        assertEquals(16, STORE_WRAPPER_INNER_COUNTS.getValue(AMAZON_GAME_CIRCLE))
        assertEquals(BRAND_BOOST_REMOVED_METHODS + GAME_CIRCLE_REMOVED_METHODS, 11)
        assertTrue(AMAZON_IAP.startsWith("Lcom/glu/plugins/amazon/"))
    }
}
