package app.ckzombies.patches.compat

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * What would have caught a patch that stubbed the Glu wrappers and left the SDK
 * URL constants in classes.dex, or that emptied OpenFeint because class deletion
 * was not wired yet.
 *
 * After [deadServersPatch] the wrappers no longer name the deleted packages,
 * and [emptyDeadSdks] deletes those classes. Native still FindClass
 * [TAPJOY_FEATURED_APP], so that one Tapjoy type stays as an empty shell.
 * [requireNoRefsTo] refuses the APK if a leftover invoke remains.
 */
class EmptyDeadSdksEval {
    @Test
    fun `every SDK host sits under a removed prefix`() {
        val byHost = mapOf(
            "75.101.249.15" to "Lcom/urbanairship/",
            "ad.flurry.com" to "Lcom/flurry/",
            "data.flurry.com" to "Lcom/flurry/",
            "api2.playhaven.com" to "Lcom/playhaven/",
            "test.urbanairship.com" to "Lcom/urbanairship/",
            "boxoffice.urbanairship.com" to "Lcom/urbanairship/",
            "combine.urbanairship.com" to "Lcom/urbanairship/",
            "go.urbanairship.com" to "Lcom/urbanairship/",
            "market.android.com" to "Lcom/flurry/",
            "s3.amazonaws.com/tapjoy" to "Lcom/tapjoy/",
            "ws.tapjoyads.com" to "Lcom/tapjoy/",
        )
        val removed = DEAD_SDK_REMOVE_PREFIXES.map { it.first }.toSet()
        val prefixes = DEAD_SDK_PREFIXES.map { it.first }.toSet()
        for ((host, prefix) in byHost) {
            assertTrue(prefix in prefixes, host)
            assertTrue(prefix in removed, host)
        }
        assertEquals(11, byHost.size)
        assertTrue(DEAD_SDK_EMPTY_PREFIXES.isEmpty())
        assertTrue("Lcom/google/protobuf/" in removed)
        assertTrue("Lcom/loopj/android/" in removed)
    }

    @Test
    fun `Urban Airship IP is InternalOptions not a Glu C2 host`() {
        assertEquals(95, DEAD_SDK_REMOVE_PREFIXES.single { it.first == "Lcom/urbanairship/" }.second)
        assertFalse(PUSH_MANAGER in DEAD_SDK_KEEP)
        assertFalse(PUSH_PREFS in DEAD_SDK_KEEP)
        assertFalse(UA_PREFS in DEAD_SDK_KEEP)
    }

    /**
     * Native libandroidplatformjni.so FindClass `TapjoyFeaturedAppObject`.
     * TapjoyInterface drops the notifier ifaces so the other 57 Tapjoy classes delete.
     */
    @Test
    fun `Tapjoy is deleted except the JNI FeaturedAppObject shell`() {
        assertTrue(TAPJOY_FEATURED_APP in DEAD_SDK_KEEP)
        assertFalse(TAPJOY_CONNECT in DEAD_SDK_KEEP)
        assertTrue(TAPJOY_FEATURED_APP.startsWith("Lcom/tapjoy/"))
        assertEquals(57, DEAD_SDK_REMOVE_PREFIXES.single { it.first == "Lcom/tapjoy/" }.second)
        assertEquals(43, TAPJOY_INTERFACE_STUBBED_METHODS)
        assertEquals(0, TAPJOY_INTERFACE_REMOVED_METHODS)
        assertEquals(3, TAPJOY_INTERFACE_INNERS)
    }

    /**
     * OpenFeint was emptied as a 319-class shell because `removeClasses` did not
     * exist yet. After [rewriteDeadSdkCallers] GluOpenFeint's super is Object,
     * so [OPENFEINT_DELEGATE] deletes with the other 318. `$1` extends
     * `Achievement$ListCB` and would keep that type alive if it stayed.
     */
    @Test
    fun `OpenFeint is deleted including the GluOpenFeint superclass`() {
        assertEquals(319, DEAD_SDK_REMOVE_PREFIXES.single { it.first == OPENFEINT_PACKAGE }.second)
        assertEquals(319, OPENFEINT_CLASSES)
        assertFalse(OPENFEINT_DELEGATE in DEAD_SDK_KEEP)
        assertFalse(GLU_OPENFEINT_INNER.startsWith(OPENFEINT_PACKAGE))
    }

    /**
     * PlayHaven inner classes implement `PHPublisherContentRequest` delegates.
     * Stubbing the method bodies would leave those types in the prototypes.
     * The interfaces have to be dropped and the methods removed.
     */
    @Test
    fun `PlayHaven is deleted after the Glu delegate surface is dropped`() {
        assertEquals(92, DEAD_SDK_REMOVE_PREFIXES.single { it.first == "Lcom/playhaven/" }.second)
        assertEquals(3, PLAYHAVEN_DELEGATES.size)
        assertTrue("Lcom/glu/android/GluPlayHaven\$PublisherContentRequest;" in PLAYHAVEN_DELEGATES)
        assertTrue("Lcom/glu/android/GluPlayHaven\$PublisherOpenRequest;" in PLAYHAVEN_DELEGATES)
        assertTrue("Lcom/glu/android/GluPlayHaven\$ContentRequest;" in PLAYHAVEN_DELEGATES)
        assertFalse(PLAYHAVEN_DELEGATES.any { it.startsWith("Lcom/playhaven/") })
    }

    /**
     * `returnEarly` on `GluApplication.onCreate` left `UAirship.takeOff` and
     * `AirshipConfigOptions` in leftover instructions. [replaceBodyWithStub]
     * writes a new implementation so those types can go.
     */
    @Test
    fun `Urban Airship takeOff leftovers cannot keep UAirship alive`() {
        assertEquals(95, DEAD_SDK_REMOVE_PREFIXES.single { it.first == "Lcom/urbanairship/" }.second)
        assertFalse("Lcom/urbanairship/UAirship;" in DEAD_SDK_KEEP)
        assertFalse("Lcom/urbanairship/AirshipConfigOptions;" in DEAD_SDK_KEEP)
    }

    /**
     * `Security.verifyPurchase` called `FlurryAgent.logEvent`. [jniGuardsPatch]
     * keeps `CFlurry::StartSession` from FindClass after the agent is gone.
     */
    @Test
    fun `FlurryAgent is deleted with the rest of Flurry`() {
        assertEquals(49, DEAD_SDK_REMOVE_PREFIXES.single { it.first == "Lcom/flurry/" }.second)
        assertFalse(FLURRY_AGENT in DEAD_SDK_KEEP)
    }

    /**
     * OpenFeint shipped protobuf. After the SDK is gone no remaining class names it.
     * gWallet GetContent named loopj; the method is restubbed to the empty
     * onHandleResponse the native side already waits for.
     */
    @Test
    fun `protobuf and loopj are store leftovers not KEEP shells`() {
        assertEquals(17, DEAD_SDK_REMOVE_PREFIXES.single { it.first == "Lcom/google/protobuf/" }.second)
        assertEquals(14, DEAD_SDK_REMOVE_PREFIXES.single { it.first == "Lcom/loopj/android/" }.second)
        assertFalse("Lcom/google/gson/" in DEAD_SDK_REMOVE_PREFIXES.map { it.first })
    }
}
