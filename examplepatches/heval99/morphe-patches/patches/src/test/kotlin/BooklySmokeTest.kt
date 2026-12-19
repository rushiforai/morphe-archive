import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File

private const val PKG = "com.twodoor.bookly"
private const val CUSTOMER_INFO = "Lcom/revenuecat/purchases/CustomerInfo;"
private const val PREMIUM_PRODUCT = "chest_of_diamonds_3000"
private const val MANAGER = "Lcom/twodoorgames/bookly/subscription/SubscriptionManager;"
private const val ACTIVE = "Lcom/twodoorgames/bookly/subscription/SubscriptionState\$Active;"
private const val GMA = "Lcom/google/android/gms/ads/"
private const val INTERSTITIAL = "${GMA}interstitial/InterstitialAd;"
private const val REWARDED = "${GMA}rewarded/RewardedAd;"
private const val ARBITER = "Lcom/google/firebase/crashlytics/internal/common/DataCollectionArbiter;"
private const val EVENTS_QUEUE = "Lcom/superwall/sdk/storage/EventsQueue;"
private const val EVENT_DATA = "Lcom/superwall/sdk/models/events/EventData;"
private const val TRACKABLE = "Lcom/superwall/sdk/analytics/internal/trackable/Trackable;"

class BooklySmokeTest {

    @TempDir
    lateinit var workDir: File

    private fun Method.label() = "$definingClass->$name(${parameterTypes.joinToString("")})$returnType"
    private fun Method.strings() = implementation?.instructions?.mapNotNull {
        ((it as? ReferenceInstruction)?.reference as? StringReference)?.string
    }.orEmpty()

    @Test
    fun `Bookly patches force Premium, neuter ad loads and switch off telemetry`() {
        val root = repoRoot()
        val apk = File(root, "apks/bookly/base.apk")

        // The APK lives in the gitignored apks/ directory. Skip rather than fail when it is
        // absent, so CI stays green; locally it is present and the test really runs.
        assumeTrue(apk.exists(), "skipping: base.apk not present at ${apk.path}")

        val classes = applyPatches(
            apk = apk,
            workDir = workDir,
            pkg = PKG,
            version = "2.4.5",
            patchNames = setOf("Enable Premium", "Disable ads", "Disable telemetry"),
            allPatches = loadAllPatches(newestPatchBundle(root)),
        )
        val diagnostics = "emitted classes=${classes.size}"

        // 1. The lifetime entitlement check returns true at once.
        val checks = classes.flatMap { it.methods }.filter {
            it.returnType == "Z" &&
                it.parameterTypes.map(CharSequence::toString) == listOf(CUSTOMER_INFO) &&
                PREMIUM_PRODUCT in it.strings()
        }
        assertEquals(1, checks.size, "lifetime checks: ${checks.map { it.label() }}")
        assertForcedBoolean(checks.single(), expected = true, label = "lifetime check", diagnostics = diagnostics)

        // 2. The subscription manager is seeded with Active instead of Unknown.
        val manager = classes.single { it.type == MANAGER }
        val ctor = manager.methods.single { it.name == "<init>" }
        val insns = ctor.implementation!!.instructions.toList()
        val active = insns.indexOfFirst { instruction ->
            val reference = (instruction as? ReferenceInstruction)?.reference as? FieldReference
            instruction.opcode == Opcode.SGET_OBJECT && reference?.type == ACTIVE
        }
        assertTrue(
            active < 0,
            "the constructor still reads a static Active field",
        )
        assertTrue(
            insns.any {
                it.opcode == Opcode.NEW_INSTANCE &&
                    ((it as? ReferenceInstruction)?.reference as? com.android.tools.smali.dexlib2.iface.reference.TypeReference)
                        ?.type == ACTIVE
            },
            "the constructor does not create $ACTIVE\n$diagnostics",
        )
        // The constructor call on the new Active must target a method that exists: Active declares
        // no <init> in 2.4.5, so it must be Object.<init> (not an undefined Active.<init>).
        val newIndex = insns.indexOfFirst {
            it.opcode == Opcode.NEW_INSTANCE &&
                ((it as? ReferenceInstruction)?.reference as? com.android.tools.smali.dexlib2.iface.reference.TypeReference)
                    ?.type == ACTIVE
        }
        val ctorCall = (insns.getOrNull(newIndex + 1) as? ReferenceInstruction)?.reference
            as? com.android.tools.smali.dexlib2.iface.reference.MethodReference
        assertTrue(
            insns[newIndex + 1].opcode == Opcode.INVOKE_DIRECT && ctorCall?.name == "<init>",
            "no <init> call after new-instance Active",
        )
        val activeClass = classes.single { it.type == ACTIVE }
        val resolves = ctorCall!!.definingClass == "Ljava/lang/Object;" ||
            (ctorCall.definingClass == ACTIVE && activeClass.methods.any { it.name == "<init>" })
        assertTrue(resolves, "Active constructor call targets undefined ${ctorCall.definingClass}-><init>")

        // 3. Disable ads: every GMA load entry point returns at once (every overload).
        assertAllReturnEarly(classes, "${GMA}BaseAdView;", "loadAd")
        assertAllReturnEarly(classes, "${GMA}admanager/AdManagerAdView;", "loadAd")
        assertAllReturnEarly(classes, "${GMA}AdLoader;", "loadAd", "loadAds")
        assertAllReturnEarly(classes, INTERSTITIAL, "load")
        assertAllReturnEarly(classes, "${GMA}admanager/AdManagerInterstitialAd;", "load")
        assertAllReturnEarly(classes, REWARDED, "load")
        assertAllReturnEarly(classes, "${GMA}rewardedinterstitial/RewardedInterstitialAd;", "load")
        assertAllReturnEarly(classes, "${GMA}appopen/AppOpenAd;", "load")

        // 3b. The hooks sit on the app's real ad path: its interstitial and rewarded loaders (the
        // methods holding an AdMob unit id) still call the static load that now returns at once,
        // and are not changed themselves.
        val loaders = classes.flatMap { it.methods }.filter { method ->
            method.strings().any { it.startsWith("ca-app-pub-") }
        }
        for (owner in listOf(INTERSTITIAL, REWARDED)) {
            val callers = loaders.filter { method ->
                method.implementation!!.instructions.any {
                    val call = (it as? ReferenceInstruction)?.reference as? MethodReference
                    it.opcode == Opcode.INVOKE_STATIC && call?.definingClass == owner && call.name == "load"
                }
            }
            assertEquals(1, callers.size, "app loaders calling $owner.load: ${callers.map { it.label() }}")
            assertTrue(
                callers.single().implementation!!.instructions.first().opcode != Opcode.RETURN_VOID,
                "${callers.single().label()} was changed; only the SDK entry point should be",
            )
        }

        // 4. Disable telemetry: Firebase Analytics (deactivated TRUE, ad ID FALSE), the Crashlytics
        // arbiter getter (found like the patch: the arbiter's synchronized no-arg instance boolean)
        // and the Sessions override; Performance is not bundled.
        val arbiter = classes.single { it.type == ARBITER }
        val crashlyticsGetters = arbiter.methods.filter {
            AccessFlags.DECLARED_SYNCHRONIZED.isSet(it.accessFlags) && !AccessFlags.STATIC.isSet(it.accessFlags) &&
                it.returnType == "Z" && it.parameterTypes.isEmpty() && it.implementation != null
        }
        assertEquals(1, crashlyticsGetters.size, "Crashlytics getters: ${crashlyticsGetters.map { it.label() }}")
        assertFirebaseSwitchesForced(
            classes,
            analytics = true,
            crashlytics = true,
            sessions = true,
            performance = false,
            crashlyticsGetter = crashlyticsGetters.single(),
        )
        // The stock body (monitor-enter first) still follows the early return, so nothing else changed.
        assertEquals(
            Opcode.MONITOR_ENTER,
            crashlyticsGetters.single().implementation!!.instructions.toList()[2].opcode,
            "the Crashlytics getter's stock body does not follow the early return",
        )

        // 5. Superwall's event upload buffer answers false (the SDK's own "tracking not allowed"
        // result) before its stock body, which still checks trackingAllowed and adds to the queue.
        val enqueue = classes.single { it.type == EVENTS_QUEUE }.methods.single {
            it.name == "addIfAllowed" && it.returnType == "Z" &&
                it.parameterTypes.map(CharSequence::toString) == listOf(EVENT_DATA, TRACKABLE)
        }
        assertForcedBoolean(enqueue, expected = false, label = "Superwall EventsQueue.addIfAllowed", diagnostics = diagnostics)
        val enqueueBody = enqueue.implementation!!.instructions.toList().drop(2)
        assertTrue(
            enqueueBody.any {
                ((it as? ReferenceInstruction)?.reference as? MethodReference)?.name == "trackingAllowed"
            } && enqueueBody.any {
                val call = (it as? ReferenceInstruction)?.reference as? MethodReference
                call?.definingClass == "Ljava/util/List;" && call.name == "add"
            },
            "Superwall EventsQueue.addIfAllowed lost its stock body after the early return",
        )
    }
}
