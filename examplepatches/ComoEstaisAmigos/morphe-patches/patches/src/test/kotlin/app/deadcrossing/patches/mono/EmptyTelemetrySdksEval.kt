package app.deadcrossing.patches.mono

import app.adebisi.patches.shared.toHex
import app.deadcrossing.patches.compat.YOUMI_PREFIX
import app.deadcrossing.patches.nativelib.NativeEdits
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * What would have caught a patch that stubbed the Feelingtouch wrappers and left
 * the SDK URL constants in classes.dex.
 *
 * After [disableTelemetryPatch] the remaining callers no longer name these
 * packages, and [emptyTelemetrySdks] deletes the classes that held the
 * method/field string constants. Youmi is deleted even when this patch is off.
 * ads.feelingtouch.com lives in AdsTransportConfig (deleted with
 * [FEELINGTOUCH_REMOVE]) and as UTF-16 in Assembly-CSharp-firstpass.dll;
 * FIRSTPASS_URLS is that rewrite.
 */
class EmptyTelemetrySdksEval {
    @Test
    fun `every SDK host sits under a removed prefix`() {
        val byHost = mapOf(
            "www.chartboost.com" to "Lcom/chartboost/",
            "ws.tapjoyads.com" to "Lcom/tapjoy/",
            "s3.amazonaws.com/tapjoy" to "Lcom/tapjoy/",
            "a.applovin.com" to "Lcom/applovin/",
            "api.sponsorpay.com" to "Lcom/sponsorpay/",
            "data.flurry.com" to "Lcom/flurry/",
            "ad.flurry.com" to "Lcom/flurry/",
            "engine.aarki.net" to "Lcom/aarki/",
            "inmobisdk-a.akamaihd.net" to "Lcom/inmobi/",
            "e.apsalar.com" to "Lcom/apsalar/",
            "googleads.g.doubleclick.net" to "Lcom/google/ads/",
        )
        val prefixes = TELEMETRY_SDK_PREFIXES.map { it.first }.toSet()
        for ((host, prefix) in byHost) {
            assertTrue(prefix in prefixes, host)
        }
        assertEquals(11, byHost.size)
    }

    @Test
    fun `feelingtouch ads RPC is deleted not left as a live host`() {
        assertTrue(ADS_TRANSPORT_URLS.any { it.contains("ads.feelingtouch.com") })
        assertTrue(ADS_TRANSPORT in FEELINGTOUCH_REMOVE)
        assertTrue(ADS_TRANSPORT_CONFIG in FEELINGTOUCH_REMOVE)
        assertTrue(TELEMETRY_SDK_PREFIXES.none { it.first.startsWith("Lcom/feelingtouch/rpc/") })
        assertEquals(6, DllEdits.FIRSTPASS_URLS.size)
        assertEquals("2a", DllEdits.NOTIFICATION_PROMPT.single().new.toHex())
        assertTrue(DllEdits.NOTIFICATION_PROMPT.single() in DllEdits.FIRSTPASS)
        assertTrue(
            DllEdits.FIRSTPASS_URLS.count {
                "ads.feelingtouch.com".toByteArray(Charsets.UTF_16LE).toHex() in it.old.toHex()
            } == 4,
        )
    }

    @Test
    fun `unity hardware stats host is a native string not a removed SDK prefix`() {
        assertTrue("stats.unity3d.com".toByteArray().toHex() in NativeEdits.UNITY_HWSTATS[0].old.toHex())
        assertTrue(TELEMETRY_SDK_PREFIXES.none { it.first.startsWith("Lcom/unity3d/") })
    }

    @Test
    fun `Play billing is not removed`() {
        assertTrue(TELEMETRY_SDK_PREFIXES.none { it.first.startsWith("Lcom/android/vending/") })
        assertTrue(TELEMETRY_SDK_PREFIXES.none { it.first.startsWith("Lcom/feelingtouch/unityandroid/pay/") })
        assertTrue(FEELINGTOUCH_REMOVE.none { it.startsWith("Lcom/feelingtouch/unityandroid/pay/") })
        assertTrue(TELEMETRY_SDK_PREFIXES.none { it.first == YOUMI_PREFIX })
    }

    @Test
    fun `hybrid keep empty remove sets lock the class split`() {
        assertEquals(82, FEELINGTOUCH_REMOVE.size)
        assertEquals(3, TELEMETRY_SDK_KEEP.size)
        assertTrue(FLURRY_AGENT in TELEMETRY_SDK_KEEP)
        assertTrue(AARKI_CONTACT in TELEMETRY_SDK_KEEP)
        assertTrue(APSALAR in TELEMETRY_SDK_KEEP)
        assertEquals(49, TELEMETRY_SDK_PREFIXES.single { it.first == "Lcom/flurry/" }.second)
        assertEquals(36, TELEMETRY_SDK_PREFIXES.single { it.first == "Lcom/aarki/" }.second)
        assertEquals(24, TELEMETRY_SDK_PREFIXES.single { it.first == "Lcom/apsalar/" }.second)
        assertEquals(933, TELEMETRY_SDK_PREFIXES.sumOf { it.second })
        assertTrue(NET_UTILS !in FEELINGTOUCH_REMOVE)
        assertTrue("Lcom/feelingtouch/unityandroid/UnityAndroidActivity\$1;" !in FEELINGTOUCH_REMOVE)
        assertTrue("Lcom/feelingtouch/unityandroid/UnityAndroidActivity\$6;" !in FEELINGTOUCH_REMOVE)
        assertTrue("Lcom/feelingtouch/unityandroid/UnityAndroidActivity\$7;" !in FEELINGTOUCH_REMOVE)
        assertTrue("Lcom/feelingtouch/ResourceNotExistException;" !in FEELINGTOUCH_REMOVE)
        assertTrue("Lcom/feelingtouch/SuperException;" !in FEELINGTOUCH_REMOVE)
    }

    /**
     * `returnEarly` plus leftover strip kept old try ranges.
     * [app.adebisi.patches.shared.replaceBodyWithStub] writes a new
     * implementation so those handlers cannot survive into the patched DEX.
     */
    @Test
    fun `stubbed leftover callers cannot keep try ranges`() {
        assertEquals(13, NET_UTILS_STUBBED_METHODS)
        assertTrue(NET_UTILS !in FEELINGTOUCH_REMOVE)
        assertTrue("Lcom/feelingtouch/pay/PayUtil\$3;" !in FEELINGTOUCH_REMOVE)
        assertTrue("Lcom/feelingtouch/pay/PayUtil\$4;" !in FEELINGTOUCH_REMOVE)
        assertTrue("Lcom/feelingtouch/unityandroid/UnityAndroidActivity\$6;" !in FEELINGTOUCH_REMOVE)
        assertTrue("Lcom/feelingtouch/unityandroid/UnityAndroidActivity\$7;" !in FEELINGTOUCH_REMOVE)
        assertEquals(14, TELEMETRY_ACTIVITY_METHODS.size)
    }

    /**
     * Cutting only onCreate/onResume left FelAdManager invokes on the other
     * lifecycle methods. [requireNoRefsTo] refuses leftover invokes.
     */
    @Test
    fun `lifecycle leftover FelAdManager and Tapjoy calls are in the rewrite set`() {
        assertTrue(("Lcom/feelingtouch/felad/FelAdManager;" to "trackStart") in BOOT_SDK_INVOKES)
        assertTrue(("Lcom/feelingtouch/felad/FelAdManager;" to "trackEnd") in BOOT_SDK_INVOKES)
        assertTrue(("Lcom/feelingtouch/felad/FelAdManager;" to "onDestroy") in BOOT_SDK_INVOKES)
        assertTrue("getUpdatePoints" in TELEMETRY_ACTIVITY_METHODS)
        assertTrue("Lcom/feelingtouch/felad/FelAdManager;" in FEELINGTOUCH_REMOVE)
    }

    /**
     * PayUtil.toDownload Uri.parses the Amazon market link and feelingtouch.com/fgames.
     * FailurePrompt.LINK holds the Appstore install URL as a field initial value, and
     * doAction inlines it. Stubbing the two methods and clearing LINK lets the DEX
     * pool drop all three. Checkout methods on PayUtil stay.
     */
    @Test
    fun `store download urls leave with the method stubs not the billing classes`() {
        assertEquals(3, STORE_DOWNLOAD_URLS.size)
        assertTrue("http://www.amazon.com/gp/mas/dl/android?p=" in STORE_DOWNLOAD_URLS)
        assertTrue("http://www.feelingtouch.com/fgames/" in STORE_DOWNLOAD_URLS)
        assertTrue(STORE_DOWNLOAD_URLS.any { "get-appstore" in it })
        assertFalse(PAY_UTIL in FEELINGTOUCH_REMOVE)
        assertTrue(FAILURE_PROMPT.startsWith("Lcom/amazon/inapp/purchasing/"))
        assertFalse(TELEMETRY_SDK_PREFIXES.any { it.first.startsWith("Lcom/android/vending/") })
    }
}
