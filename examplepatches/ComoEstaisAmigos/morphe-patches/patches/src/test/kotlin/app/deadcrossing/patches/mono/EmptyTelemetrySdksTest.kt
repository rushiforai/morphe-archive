package app.deadcrossing.patches.mono

import app.deadcrossing.patches.compat.YOUMI_PREFIX
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class EmptyTelemetrySdksTest {
    @Test
    fun `each SDK prefix has a locked class count and Youmi is not in the list`() {
        assertEquals(
            listOf(
                "Lcom/chartboost/" to 211,
                "Lcom/tapjoy/" to 166,
                "Lcom/applovin/" to 146,
                "Lcom/sponsorpay/" to 76,
                "Lcom/flurry/" to 49,
                "Lcom/aarki/" to 36,
                "Lcom/inmobi/" to 28,
                "Lcom/apsalar/" to 24,
                "Lcom/google/ads/" to 197,
            ),
            TELEMETRY_SDK_PREFIXES,
        )
        assertEquals(933, TELEMETRY_SDK_PREFIXES.sumOf { it.second })
        assertEquals(setOf(FLURRY_AGENT, AARKI_CONTACT, APSALAR), TELEMETRY_SDK_KEEP)
        assertFalse(TELEMETRY_SDK_PREFIXES.any { it.first == YOUMI_PREFIX })
        assertFalse(TELEMETRY_SDK_PREFIXES.any { it.first.startsWith("Lcom/android/vending/") })
        assertFalse(TELEMETRY_SDK_PREFIXES.any { it.first.startsWith("Lcom/feelingtouch/unityandroid/pay/") })
    }

    @Test
    fun `feelingtouch wrappers are deleted not emptied`() {
        assertEquals(82, FEELINGTOUCH_REMOVE.size)
        assertEquals(82, FEELINGTOUCH_REMOVE.toSet().size)
        assertTrue(FEELINGTOUCH_REMOVE.all { it.startsWith("Lcom/feelingtouch/") })
        for (type in TELEMETRY_WRAPPERS) {
            assertTrue(type in FEELINGTOUCH_REMOVE, type)
        }
        assertTrue("Lcom/feelingtouch/unityandroid/OfferWallUtil;" in FEELINGTOUCH_REMOVE)
        assertTrue("Lcom/feelingtouch/felad/FelAdManager;" in FEELINGTOUCH_REMOVE)
        assertTrue(ADS_TRANSPORT in FEELINGTOUCH_REMOVE)
        assertTrue(ADS_TRANSPORT_CONFIG in FEELINGTOUCH_REMOVE)
        assertTrue("Lcom/feelingtouch/unityandroid/net/NetUtils\$2;" in FEELINGTOUCH_REMOVE)
        assertFalse(NET_UTILS in FEELINGTOUCH_REMOVE)
        assertEquals(13, NET_UTILS_STUBBED_METHODS)
        assertFalse(FLURRY_AGENT in FEELINGTOUCH_REMOVE)
        assertFalse(FEELINGTOUCH_REMOVE.any { it.startsWith("Lcom/feelingtouch/unityandroid/pay/") })
        assertEquals(14, TELEMETRY_ACTIVITY_METHODS.size)
        assertTrue("showTapjoy" in TELEMETRY_ACTIVITY_METHODS)
        assertTrue("getUpdatePoints" in TELEMETRY_ACTIVITY_METHODS)
        assertFalse("pay" in TELEMETRY_ACTIVITY_METHODS)
        assertFalse("onCreate" in TELEMETRY_ACTIVITY_METHODS)
    }

    @Test
    fun `boot SDK invokes match the onCreate and onResume cuts`() {
        assertEquals(9, BOOT_SDK_INVOKES.size)
        assertTrue(("Lcom/feelingtouch/felad/FelAdManager;" to "initFullScreenAds") in BOOT_SDK_INVOKES)
        assertTrue(("Lcom/feelingtouch/felad/FelAdManager;" to "trackStart") in BOOT_SDK_INVOKES)
        assertTrue(("Lcom/feelingtouch/felad/FelAdManager;" to "trackEnd") in BOOT_SDK_INVOKES)
        assertTrue(("Lcom/feelingtouch/felad/FelAdManager;" to "onDestroy") in BOOT_SDK_INVOKES)
        assertTrue(("Lcom/feelingtouch/unityandroid/OfferWallUtil;" to "initTapjoy") in BOOT_SDK_INVOKES)
        assertTrue(("Lcom/feelingtouch/unityandroid/net/NetUtils;" to "SubmitGameStart") in BOOT_SDK_INVOKES)
        assertFalse(BOOT_SDK_INVOKES.any { it.first.startsWith("Lnet/youmi/") })
        assertFalse(BOOT_SDK_INVOKES.any { it.second == "initCheckout" })
        assertFalse(BOOT_SDK_INVOKES.any { it.first.startsWith("Lcom/feelingtouch/unityandroid/pay/") })
    }

    @Test
    fun `SponsorPay callbacks and PushAd methods are dropped from remaining classes`() {
        assertEquals(listOf("onSPCurrencyDeltaReceived", "onSPCurrencyServerError"), SPONSORPAY_CALLBACKS)
        assertEquals(4, PUSH_AD_METHOD_NAMES.size)
        assertTrue("generatePushAd" in PUSH_AD_METHOD_NAMES)
        assertTrue("savePushAd" in PUSH_AD_METHOD_NAMES)
        assertEquals(2, HANDLER_DELETED_REFS.size)
        assertTrue("Lcom/feelingtouch/felad/FelAdManager;" in HANDLER_DELETED_REFS)
        assertTrue("Lcom/aarki/AarkiOfferActivity;" in HANDLER_DELETED_REFS)
    }

    @Test
    fun `AdsTransportConfig URLs are the feelingtouch ads hosts`() {
        assertEquals(2, ADS_TRANSPORT_URLS.size)
        assertTrue(ADS_TRANSPORT_URLS.any { "ads.feelingtouch.com" in it })
        assertTrue(ADS_TRANSPORT_URLS.any { "amazonads.feelingtouch.com" in it })
        assertFalse(ADS_TRANSPORT_URLS.any { "gamebox.feelingtouch.com" in it })
    }

    @Test
    fun `Apsalar and AarkiContact stay so JNI and registerApp still resolve`() {
        assertTrue(TELEMETRY_SDK_PREFIXES.any { it.first == "Lcom/apsalar/" })
        assertTrue(APSALAR in TELEMETRY_SDK_KEEP)
        assertTrue(AARKI_CONTACT in TELEMETRY_SDK_KEEP)
        assertFalse(APSALAR in FEELINGTOUCH_REMOVE)
        assertFalse(AARKI_CONTACT in FEELINGTOUCH_REMOVE)
    }

    @Test
    fun `ad meta-data and activities are dropped without touching IAP`() {
        assertEquals(12, TELEMETRY_META_KEYS.size)
        assertEquals(8, TELEMETRY_CONST_STRING_KEYS.size)
        assertTrue(TELEMETRY_CONST_STRING_KEYS.all { it in TELEMETRY_META_KEYS })
        assertFalse("IAP_KEY" in TELEMETRY_META_KEYS)
        assertFalse("YOUMI_APP_ID" in TELEMETRY_META_KEYS)
        assertEquals(13, TELEMETRY_ACTIVITIES.size)
        assertTrue(TELEMETRY_ACTIVITIES.any { it.startsWith("com.chartboost.") })
        assertTrue(TELEMETRY_ACTIVITIES.any { it.startsWith("com.tapjoy.") })
        assertTrue(TELEMETRY_ACTIVITIES.any { it.startsWith("com.aarki.") })
        assertTrue("com.apsalar.sdk.Activity" in TELEMETRY_ACTIVITIES)
        assertFalse(TELEMETRY_ACTIVITIES.any { it.contains("unityandroid") })
        assertFalse(TELEMETRY_ACTIVITIES.any { it.contains("youmi") })
        assertFalse(TELEMETRY_ACTIVITIES.any { it.contains("DeadCrossing") })
    }

    @Test
    fun `store download urls are stubbed without removing PayUtil or Amazon IAP`() {
        assertEquals(
            listOf(
                "http://www.amazon.com/gp/mas/dl/android?p=",
                "http://www.amazon.com/gp/mas/get-appstore/android/ref=mas_mx_mba_iap_dl",
                "http://www.feelingtouch.com/fgames/",
            ),
            STORE_DOWNLOAD_URLS,
        )
        assertEquals(3, STORE_DOWNLOAD_URLS.toSet().size)
        assertTrue(STORE_DOWNLOAD_URLS.all { it.startsWith("http://") })
        assertFalse(PAY_UTIL in FEELINGTOUCH_REMOVE)
        assertFalse(FAILURE_PROMPT in FEELINGTOUCH_REMOVE)
        assertTrue(TELEMETRY_SDK_PREFIXES.none { FAILURE_PROMPT.startsWith(it.first) })
    }
}
