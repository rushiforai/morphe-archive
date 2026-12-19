package app.trackerneutralizer.patches.all

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.classDefByStrings
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.util.returnEarly
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction31c
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import java.util.logging.Logger

private val logger = Logger.getLogger("TrackerNeutralizer")

/*
 * Apps shrink SDKs with R8: class names of SDK APIs survive, method names usually do not
 * (FirebaseCrashlytics.recordException becomes b(Throwable)). So rules match methods by
 * class, parameter types and return type, never by method name. Every rule was checked
 * against a real app build (see README); a rule that finds nothing is reported and skipped.
 */

/** What a matched method is changed to do. */
private enum class Action {
    /** Return at once: nothing for void, false/0 for primitives, null for objects. */
    RETURN_DEFAULT,

    /** Return true at once (boolean methods). */
    RETURN_TRUE,

    /** Call the callback (last parameter) with null, the SDK's own "request failed" result. */
    FAIL_CALLBACK,

    /** Throw an IOException, which callers of the method already handle. */
    THROW_IO_EXCEPTION,
}

private class StubRule(
    val tracker: String,
    val what: String,
    /**
     * Classes whose methods are matched: exact types, every class implementing [implementing],
     * or every class whose superclass is [extending].
     */
    val classTypes: List<String> = emptyList(),
    val implementing: String? = null,
    val extending: String? = null,
    val method: (Method) -> Boolean,
    val action: Action,
)

private fun Method.params() = parameterTypes.map { it.toString() }
private fun Method.isStaticInit() = name == "<clinit>" || name == "<init>"
private fun Method.isStatic() = AccessFlags.STATIC.isSet(accessFlags)

private const val ADOBE = "Lcom/adobe/marketing/mobile/services/"
private const val SNOWPLOW_EVENT = "Lcom/snowplowanalytics/snowplow/event/"

private const val APPSFLYER_LIB = "Lcom/appsflyer/AppsFlyerLib;"

/**
 * AppsFlyer methods that send data, or hand the SDK personal data to send. The SDK's
 * implementation class is obfuscated (com.appsflyer.internal.AFb1tSDK in one build), but it
 * extends the public AppsFlyerLib and overrides these by name, so the names survive R8.
 * Purchase validation (which answers through a callback the app may wait for), deep links
 * and init are left alone.
 */
private val appsFlyerSendMethods = setOf(
    "start", "logEvent", "logSession", "logLocation", "logAdRevenue", "sendPushNotificationData",
    "setCustomerIdAndLogSession", "updateServerUninstallToken", "performOnAppAttribution",
    "setPhoneNumber", "setUserEmails", "setPartnerData", "setAdditionalData",
)

private val stubRules = listOf(
    // AppsFlyer: no session, launch, in-app or uninstall-token reports, no personal data.
    StubRule(
        tracker = "AppsFlyer",
        what = "attribution and event reports",
        extending = APPSFLYER_LIB,
        method = { m -> m.returnType == "V" && m.name in appsFlyerSendMethods },
        action = Action.RETURN_DEFAULT,
    ),
    // isStopped() is AppsFlyer's own "stopped by the app" state (AppsFlyerLib.stop()).
    StubRule(
        tracker = "AppsFlyer",
        what = "stopped state",
        extending = APPSFLYER_LIB,
        method = { m -> m.name == "isStopped" && m.returnType == "Z" && m.parameterTypes.isEmpty() },
        action = Action.RETURN_TRUE,
    ),
    // Every Adobe Experience Platform request (configuration download, analytics hits, Edge,
    // Campaign) goes through Networking.connectAsync(NetworkRequest, NetworkCallback). Its
    // stock implementation answers a failed request with callback.call(null).
    StubRule(
        tracker = "Adobe Experience Cloud",
        what = "network requests",
        implementing = "${ADOBE}Networking;",
        method = { m ->
            m.returnType == "V" && m.params() == listOf("${ADOBE}NetworkRequest;", "${ADOBE}NetworkCallback;")
        },
        action = Action.FAIL_CALLBACK,
    ),
    // Snowplow: Tracker.track(Event) and the tracker's internal event processing.
    StubRule(
        tracker = "Snowplow",
        what = "event tracking",
        classTypes = listOf(
            "Lcom/snowplowanalytics/snowplow/internal/tracker/Tracker;",
            "Lcom/snowplowanalytics/core/tracker/Tracker;",
        ),
        method = { m ->
            !m.isStaticInit() && (m.returnType == "V" || m.returnType == "Ljava/util/UUID;") &&
                m.params().any {
                    it.startsWith(SNOWPLOW_EVENT) ||
                        it == "Lcom/snowplowanalytics/snowplow/internal/tracker/TrackerEvent;" ||
                        it == "Lcom/snowplowanalytics/core/tracker/TrackerEvent;"
                }
        },
        action = Action.RETURN_DEFAULT,
    ),
    // E-goi Tracker: trackEvent(String) builds the request, sendOrSaveRequest(String) sends
    // or queues it. Both are the tracker's only String-taking void methods besides log().
    StubRule(
        tracker = "E-goi Tracker",
        what = "event tracking",
        classTypes = listOf("Lcom/egoi/egtracker/EGTracker;"),
        method = { m -> !m.isStatic() && m.returnType == "V" && m.params() == listOf("Ljava/lang/String;") },
        action = Action.RETURN_DEFAULT,
    ),
    // comScore audience measurement: Analytics.start/notify* and the streaming measurement
    // calls. comScore keeps these names (its Java API wraps JNI methods); the native core
    // is never started.
    StubRule(
        tracker = "ComScore",
        what = "audience measurement",
        classTypes = listOf("Lcom/comscore/Analytics;"),
        method = { m ->
            m.isStatic() && m.returnType == "V" &&
                (m.name == "start" || m.name.startsWith("notify") || m.name == "flushOfflineCache")
        },
        action = Action.RETURN_DEFAULT,
    ),
    StubRule(
        tracker = "ComScore",
        what = "streaming measurement",
        classTypes = listOf("Lcom/comscore/streaming/StreamingAnalytics;"),
        method = { m ->
            !m.isStatic() && !m.isStaticInit() && m.returnType == "V" &&
                (m.name.startsWith("notify") || m.name.startsWith("startFrom") ||
                    m.name == "createPlaybackSession" || m.name == "loopPlaybackSession")
        },
        action = Action.RETURN_DEFAULT,
    ),
    // Crashlytics public API: setCrashlyticsCollectionEnabled (so the app cannot turn
    // collection back on over the manifest switch), log, recordException, custom keys,
    // user ID, sendUnsentReports. All of its void instance methods, matched by type only
    // because R8 may rename them; DataCollectionArbiter below can be renamed or merged
    // into an unrelated class.
    StubRule(
        tracker = "Google CrashLytics",
        what = "public API (log, recordException, user ID, enabling collection)",
        classTypes = listOf("Lcom/google/firebase/crashlytics/FirebaseCrashlytics;"),
        method = { m -> !m.isStatic() && !m.isStaticInit() && m.returnType == "V" },
        action = Action.RETURN_DEFAULT,
    ),
    // Crashlytics sends reports only while DataCollectionArbiter says collection is enabled.
    StubRule(
        tracker = "Google CrashLytics",
        what = "data collection switch",
        classTypes = listOf("Lcom/google/firebase/crashlytics/internal/common/DataCollectionArbiter;"),
        method = { m -> !m.isStatic() && m.returnType == "Z" && m.params().isEmpty() },
        action = Action.RETURN_DEFAULT,
    ),
    // Facebook app events: AppEventQueue builds one GraphRequest per batch of events; the
    // flush skips a batch whose request is null.
    StubRule(
        tracker = "Facebook Analytics",
        what = "app event uploads",
        classTypes = listOf("Lcom/facebook/appevents/AppEventQueue;"),
        method = { m -> m.isStatic() && m.returnType == "Lcom/facebook/GraphRequest;" },
        action = Action.RETURN_DEFAULT,
    ),
    // The advertising ID that ties tracking across apps. Its callers already handle the
    // IOException that getAdvertisingIdInfo declares.
    StubRule(
        tracker = "Google AdMob",
        what = "advertising ID lookups",
        classTypes = listOf("Lcom/google/android/gms/ads/identifier/AdvertisingIdClient;"),
        method = { m ->
            AccessFlags.PUBLIC.isSet(m.accessFlags) &&
                m.returnType == "Lcom/google/android/gms/ads/identifier/AdvertisingIdClient\$Info;"
        },
        action = Action.THROW_IO_EXCEPTION,
    ),
)

/**
 * Tracker endpoints. Every string constant in the code that is a URL on one of these hosts
 * is pointed at [BLACKHOLE], where connections are refused at once: the SDK sees the same
 * error as when offline. This works even when an SDK is fully renamed by R8 (Branch in
 * Spotify), because URL strings survive. Only full URLs are changed, never bare host names
 * (an app may compare those), and no host an app needs to work (login, push, payments,
 * fraud checks) is listed.
 */
private class Endpoint(val tracker: String, val host: String)

private val trackerEndpoints = listOf(
    Endpoint("Branch", "api2.branch.io"),
    Endpoint("Branch", "api.branch.io"),
    Endpoint("ComScore", "sb.scorecardresearch.com"),
    Endpoint("ComScore", "segment-data-us-east.zqtk.net"),
    Endpoint("Google Firebase Analytics", "app-measurement.com"),
    Endpoint("Google Analytics", "www.google-analytics.com"),
    Endpoint("Google Analytics", "ssl.google-analytics.com"),
    Endpoint("Google CrashLytics", "firebase-settings.crashlytics.com"),
    Endpoint("Google CrashLytics", "crashlyticsreports-pa.googleapis.com"),
    Endpoint("AppsFlyer", "aps-webhandler.appsflyer.com"),
)

private const val BLACKHOLE = "https://127.0.0.1:1"

/** The host of an http(s) URL string, or null. */
private fun urlHost(url: String): String? {
    val rest = when {
        url.startsWith("https://") -> url.substring(8)
        url.startsWith("http://") -> url.substring(7)
        else -> return null
    }
    return rest.substringBefore('/').substringBefore('?').substringBefore(':').lowercase()
}

/** The path, query and fragment of an http(s) URL string ("" when there is none). */
private fun urlPath(url: String): String {
    val rest = url.substringAfter("://")
    val cut = rest.indexOfFirst { it == '/' || it == '?' || it == '#' }
    return if (cut < 0) "" else rest.substring(cut)
}

/**
 * SDK switches read from manifest meta-data. A key is only set when the app's code contains
 * it, i.e. when the SDK that reads it is there.
 */
private class MetaDataSwitch(val tracker: String, val key: String, val value: String)

private val metaDataSwitches = listOf(
    // Turns Firebase/Google Analytics off for good: setAnalyticsCollectionEnabled(true) no
    // longer turns it back on.
    MetaDataSwitch("Google Firebase Analytics", "firebase_analytics_collection_deactivated", "true"),
    MetaDataSwitch("Google Firebase Analytics", "google_analytics_adid_collection_enabled", "false"),
    MetaDataSwitch("Google CrashLytics", "firebase_crashlytics_collection_enabled", "false"),
    MetaDataSwitch("Facebook Analytics", "com.facebook.sdk.AutoLogAppEventsEnabled", "false"),
    MetaDataSwitch("Facebook Analytics", "com.facebook.sdk.AdvertiserIDCollectionEnabled", "false"),
)

/** Trackers this patch acts on, so the component report can point to it. */
internal val trackersHandledBySdkPatch: Set<String> =
    (stubRules.map { it.tracker } + metaDataSwitches.map { it.tracker } + trackerEndpoints.map { it.tracker }).toSet()

@Suppress("unused")
val disableTrackerSdksPatch = patch(
    name = "Disable tracker SDKs",
    description = "Turns off tracker SDKs that run inside the app: blocks AppsFlyer, E-goi and comScore reports, " +
        "redirects known tracker endpoints, blocks Adobe Experience " +
        "Platform network requests, Snowplow event tracking, Crashlytics data collection, " +
        "Facebook app event uploads and advertising ID lookups, and sets the SDKs' own " +
        "off switches for Firebase Analytics, Crashlytics and Facebook.",
    // Morphe requires universal patches (no compatibleWith) to be off by default.
    default = false,
) {
    execute {
        val started = System.currentTimeMillis()
        val lines = mutableListOf("== Disable tracker SDKs ==")

        // 1. Code: find every rule's methods first, then edit.
        val byType = stubRules.flatMap { r -> r.classTypes.map { it to r } }.groupBy({ it.first }, { it.second })
        val byInterface = stubRules.filter { it.implementing != null }.groupBy { it.implementing!! }
        val bySuperclass = stubRules.filter { it.extending != null }.groupBy { it.extending!! }
        val matches = mutableListOf<Triple<StubRule, ClassDef, Method>>()

        classDefForEach { classDef ->
            val rules = byType[classDef.type].orEmpty() +
                classDef.interfaces.flatMap { byInterface[it].orEmpty() } +
                bySuperclass[classDef.superclass].orEmpty()
            for (rule in rules) {
                for (method in classDef.methods) {
                    if (method.implementation == null || AccessFlags.ABSTRACT.isSet(method.accessFlags)) continue
                    if (rule.method(method)) matches += Triple(rule, classDef, method)
                }
            }
        }

        // The callback method of FAIL_CALLBACK rules, found from the callback interface.
        fun callbackMethod(callbackType: String): Method? =
            classDefByOrNull(callbackType)?.methods?.singleOrNull {
                AccessFlags.ABSTRACT.isSet(it.accessFlags) && it.returnType == "V" && it.parameterTypes.size == 1
            }

        val stubbed = mutableMapOf<StubRule, MutableList<String>>()
        for ((rule, classDef, method) in matches) {
            val label = "${classDef.type.dottedClassName()}.${method.name}${method.params().joinToString("", "(", ")")}${method.returnType}"
            try {
                val mutable = mutableClassDefBy(classDef).methods.first {
                    it.name == method.name && it.returnType == method.returnType && it.params() == method.params()
                }
                when (rule.action) {
                    Action.RETURN_DEFAULT -> when (mutable.returnType.first()) {
                        'V' -> mutable.returnEarly()
                        'Z' -> mutable.returnEarly(false)
                        'L', '[' -> mutable.returnEarly(null)
                        else -> error("unsupported return type ${mutable.returnType}")
                    }

                    Action.RETURN_TRUE -> mutable.returnEarly(true)

                    Action.FAIL_CALLBACK -> {
                        val callbackType = mutable.params().last()
                        val callback = callbackMethod(callbackType) ?: error("no callback method in $callbackType")
                        val callbackRegister = if (mutable.isStatic()) "p${mutable.parameterTypes.size - 1}"
                        else "p${mutable.parameterTypes.size}"
                        // v0 may alias p0 in a method without locals; p0 is not used afterwards.
                        mutable.addInstructionsWithLabels(
                            0,
                            """
                                if-eqz $callbackRegister, :tn_done
                                const/4 v0, 0x0
                                invoke-interface { $callbackRegister, v0 }, $callbackType->${callback.name}(${callback.parameterTypes.single()})V
                                :tn_done
                                return-void
                            """,
                        )
                    }

                    Action.THROW_IO_EXCEPTION -> mutable.addInstructionsWithLabels(
                        0,
                        """
                            new-instance v0, Ljava/io/IOException;
                            invoke-direct { v0 }, Ljava/io/IOException;-><init>()V
                            throw v0
                        """,
                    )
                }
                stubbed.getOrPut(rule) { mutableListOf() } += label
            } catch (e: Exception) {
                logger.warning("${rule.tracker} ${rule.what}: could not change $label: ${e.message}")
            }
        }

        for (rule in stubRules) {
            val methods = stubbed[rule]
            if (methods == null) {
                lines += "${rule.tracker}: ${rule.what} - not in this app"
            } else {
                val verb = if (rule.action == Action.RETURN_TRUE) "forced on" else "disabled"
                lines += "${rule.tracker}: ${rule.what} $verb (${methods.size} method(s))"
                methods.forEach { lines += "    $it" }
            }
        }

        // 2. Tracker endpoints: find every method with a tracker URL string first, then edit.
        val endpointByHost = trackerEndpoints.associateBy { it.host }
        fun trackerUrl(insn: com.android.tools.smali.dexlib2.iface.instruction.Instruction): Endpoint? {
            if (insn.opcode != Opcode.CONST_STRING && insn.opcode != Opcode.CONST_STRING_JUMBO) return null
            val value = ((insn as ReferenceInstruction).reference as StringReference).string
            return endpointByHost[urlHost(value) ?: return null]
        }
        val urlSites = mutableListOf<Pair<ClassDef, Method>>()
        classDefForEach { classDef ->
            for (method in classDef.methods) {
                val instructions = method.implementation?.instructions ?: continue
                if (instructions.any { trackerUrl(it) != null }) urlSites += classDef to method
            }
        }
        val redirected = linkedMapOf<String, MutableSet<String>>()
        for ((classDef, method) in urlSites) {
            try {
                val mutable = mutableClassDefBy(classDef).methods.first {
                    it.name == method.name && it.returnType == method.returnType && it.params() == method.params()
                }
                val instructions = mutable.implementation!!.instructions
                for (i in instructions.indices) {
                    val insn = instructions[i]
                    val endpoint = trackerUrl(insn) ?: continue
                    val value = ((insn as ReferenceInstruction).reference as StringReference).string
                    val register = (insn as OneRegisterInstruction).registerA
                    // const-string/jumbo fits any string index in the DEX file the class is written to.
                    mutable.replaceInstruction(
                        i,
                        BuilderInstruction31c(
                            Opcode.CONST_STRING_JUMBO, register, ImmutableStringReference(BLACKHOLE + urlPath(value)),
                        ),
                    )
                    redirected.getOrPut(endpoint.tracker) { linkedSetOf() } += endpoint.host
                }
            } catch (e: Exception) {
                logger.warning("Could not redirect tracker URLs in ${classDef.type}->${method.name}: ${e.message}")
            }
        }
        for ((tracker, hosts) in redirected) {
            lines += "$tracker: endpoints redirected to $BLACKHOLE (${hosts.joinToString()})"
        }
        if (redirected.isEmpty()) lines += "Tracker endpoints: none in the code"

        // 3. Manifest: the SDKs' own off switches.
        val present = metaDataSwitches.filter { classDefByStrings(it.key).isNotEmpty() }
        if (present.isNotEmpty()) {
            resourceXml("AndroidManifest.xml").use { manifest ->
                val application = manifest.root.children("application").first()
                for (switch in present) {
                    val existing = application.children("meta-data").firstOrNull {
                        it.attribute("android:name") == switch.key
                    }
                    val before = existing?.attribute("android:value")
                    if (existing != null) {
                        existing.setAttribute("android:value", switch.value)
                    } else {
                        application.appendChild("meta-data") {
                            setAttribute("android:name", switch.key)
                            setAttribute("android:value", switch.value)
                        }
                    }
                    lines += "${switch.tracker}: ${switch.key} = ${switch.value}" +
                        if (before != null) " (was $before)" else " (added)"
                }
            }
        }
        metaDataSwitches.filter { it !in present }.forEach {
            lines += "${it.tracker}: ${it.key} - SDK not in this app"
        }

        lines += "Changed ${stubbed.values.sumOf { it.size }} method(s), redirected URLs in ${urlSites.size} method(s) " +
            "and set ${present.size} switch(es) " +
            "in ${System.currentTimeMillis() - started} ms."
        lines.forEach(logger::info)
    }
}
