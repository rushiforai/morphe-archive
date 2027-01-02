/*
 * Ported from semicoloncolonel/mobile-enhancement-patches
 * (https://github.com/semicoloncolonel/mobile-enhancement-patches), GPL-3.0.
 * The Adjust block design comes from ajstrick81's Tubi Android TV patch (GPL-3.0):
 * https://github.com/ajstrick81/morphe-androidtv-patches
 */

package dev.hyzor.patches.yahoofinance.shared

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.mutableClassDefByOrNull
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import dev.hyzor.patches.util.returnEarly
import dev.hyzor.patches.yahoofinance.shared.Constants.TRACKER_BLOCKER
import org.w3c.dom.Element
import java.util.logging.Logger

private const val EXTENSION_PACKAGE = "Ldev/hyzor/extension/"
private val logger = Logger.getLogger("Block Yahoo Finance analytics & tracking")

/**
 * Documented SDK kill switches written into the manifest: Firebase Analytics, Google
 * Analytics and Facebook collection defaults, and Contentsquare autostart. Keys an app does
 * not use are ignored by Android.
 */
private val MANIFEST_KILL_SWITCHES = mapOf(
    "firebase_analytics_collection_deactivated" to "true",
    "google_analytics_ssaid_collection_enabled" to "false",
    "google_analytics_adid_collection_enabled" to "false",
    "google_analytics_default_allow_ad_personalization_signals" to "false",
    "com.facebook.sdk.AutoLogAppEventsEnabled" to "false",
    "com.facebook.sdk.AdvertiserIDCollectionEnabled" to "false",
    "com.contentsquare.android.autostart" to "false",
)

internal fun applyAnalyticsKillSwitches() {
    document("AndroidManifest.xml").use { document ->
        val application = document.getElementsByTagName("application").item(0) as Element
        val existing = mutableMapOf<String, Element>()
        val metaData = application.getElementsByTagName("meta-data")
        for (i in 0 until metaData.length) {
            val element = metaData.item(i) as? Element ?: continue
            existing[element.getAttribute("android:name")] = element
        }
        for ((name, value) in MANIFEST_KILL_SWITCHES) {
            val element = existing[name] ?: document.createElement("meta-data").also {
                it.setAttribute("android:name", name)
                application.appendChild(it)
            }
            element.setAttribute("android:value", value)
        }
    }
}

// AppsFlyer's abstract AppsFlyerLib has an obfuscated concrete singleton subclass; match it
// by superclass so the renamed class name does not matter.
private const val APPSFLYER_LIB = "Lcom/appsflyer/AppsFlyerLib;"
private val KILLED_APPSFLYER_METHODS = setOf("start", "logEvent")

private const val ADJUST = "Lcom/adjust/sdk/Adjust;"
private val ADJUST_METHODS = setOf(
    "onCreate", "initSdk", "onResume", "onPause", "trackEvent", "trackAdRevenue",
    "trackPlayStoreSubscription", "trackThirdPartySharing", "trackMeasurementConsent",
)

private const val KOCHAVA = "Lcom/kochava/tracker/Tracker;"
private const val KOCHAVA_MEASUREMENT = "Lcom/kochava/measurement/base/Measurement;"
private const val KOCHAVA_LEGACY = "Lcom/kochava/base/Tracker;"

/** Returns early from each void method of [type] that [match] picks. The number changed. */
private fun returnEarlyFromVoids(
    type: String,
    match: (name: String, params: List<String>, static: Boolean) -> Boolean,
): Int {
    val classDef = mutableClassDefByOrNull(type) ?: return 0
    var changed = 0
    classDef.methods.forEach { method ->
        if (method.returnType != "V" || method.implementation == null) return@forEach
        val static = AccessFlags.STATIC.isSet(method.accessFlags)
        if (!match(method.name, method.parameterTypes.map { it.toString() }, static)) return@forEach
        method.addInstructions(0, "return-void")
        changed++
    }
    return changed
}

private fun blockAppsFlyer(): Boolean {
    val libPresent = classDefByOrNull(APPSFLYER_LIB) != null
    val subclasses = mutableListOf<String>()
    classDefForEach { classDef ->
        if (classDef.superclass == APPSFLYER_LIB && !classDef.type.startsWith(EXTENSION_PACKAGE)) {
            subclasses += classDef.type
        }
    }
    if (subclasses.isEmpty()) {
        if (libPresent) {
            throw PatchException(
                "AppsFlyer: $APPSFLYER_LIB is present but no concrete subclass extends it; re-resolve the AppsFlyer hook",
            )
        }
        return false
    }
    var changed = 0
    subclasses.forEach { type ->
        mutableClassDefBy(type).methods
            .filter { it.name in KILLED_APPSFLYER_METHODS && it.returnType == "V" && it.implementation != null }
            .forEach {
                it.addInstructions(0, "return-void")
                changed++
            }
    }
    if (changed == 0) {
        throw PatchException(
            "AppsFlyer: ${subclasses.joinToString()} has no start/logEvent methods; re-resolve the AppsFlyer hook",
        )
    }
    return true
}

private fun blockAdjust(): Boolean {
    if (classDefByOrNull(ADJUST) == null) return false
    // Adjust's entry points are public static methods. Deep-link methods (processDeeplink,
    // appWillOpenUrl) are not in the list, so links work.
    val changed = returnEarlyFromVoids(ADJUST) { name, _, static -> static && name in ADJUST_METHODS }
    if (changed == 0) throw PatchException("Adjust's start methods were not found; this Adjust version is not supported.")
    return true
}

private fun blockKochava(): Boolean {
    if (listOf(KOCHAVA, KOCHAVA_MEASUREMENT, KOCHAVA_LEGACY).all { classDefByOrNull(it) == null }) return false
    // Kochava Tracker 4 and later start with Tracker.startWithAppGuid(Context, String), whose
    // name R8 can rename; its signature is the only (Context, String) void instance method on
    // Tracker. Kochava Measurement SDK 7 starts the same way on Measurement. Older SDKs start
    // with the static Tracker.configure.
    val start: (String, List<String>, Boolean) -> Boolean = { _, params, static ->
        !static && params == listOf("Landroid/content/Context;", "Ljava/lang/String;")
    }
    val changed = returnEarlyFromVoids(KOCHAVA, start) + returnEarlyFromVoids(KOCHAVA_MEASUREMENT, start) +
        returnEarlyFromVoids(KOCHAVA_LEGACY) { name, _, static -> static && name == "configure" }
    if (changed == 0) throw PatchException("Kochava's start method was not found; this Kochava version is not supported.")
    return true
}

/**
 * Stops every attribution SDK the app bundles. AppsFlyer is bundled in the supported target, so
 * a missing hook fails the patch; optional Adjust/Kochava misses are logged and left to the
 * host blocklist.
 */
internal fun blockAttributionSdks() {
    if (!blockAppsFlyer()) logger.info("AppsFlyer is not bundled; skipped its hook")
    listOf("Adjust" to ::blockAdjust, "Kochava" to ::blockKochava).forEach { (name, block) ->
        try {
            if (!block()) logger.info("$name is not bundled; skipped its hook")
        } catch (error: PatchException) {
            logger.warning("$name hook failed: ${error.message}")
        }
    }
}

// OkHttpClient(Builder): both Builder.build() and the no-arg OkHttpClient() construct through
// here, so hooking it covers every OkHttp client.
internal object OkHttpClientInitFingerprint : Fingerprint(
    definingClass = "Lokhttp3/OkHttpClient;",
    name = "<init>",
    parameters = listOf("Lokhttp3/OkHttpClient\$Builder;"),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
)

// TrackerBlocker's interceptor is compiled against OkHttp's public API. Only builds that keep
// those names may call install(); renamed builds use the URL.openConnection() and DNS layers.
internal object OkHttpBuilderInterceptorsFingerprint : Fingerprint(
    definingClass = "Lokhttp3/OkHttpClient\$Builder;",
    name = "interceptors",
    parameters = emptyList(),
    returnType = "Ljava/util/List;",
)

internal object OkHttpRequestUrlFingerprint : Fingerprint(
    definingClass = "Lokhttp3/Request;",
    name = "url",
    parameters = emptyList(),
    returnType = "Lokhttp3/HttpUrl;",
)

private const val OKHTTP_INTERCEPTOR_API_BUILDER = "Lokhttp3/OkHttpClient\$Builder;"
private const val OKHTTP_INTERCEPTOR_API_CHAIN = "Lokhttp3/Interceptor\$Chain;"
private const val OKHTTP_INTERCEPTOR_API_REQUEST = "Lokhttp3/Request;"

private fun hasMethod(reference: String): Boolean {
    val type = reference.substringBefore("->")
    val rest = reference.substringAfter("->")
    val name = rest.substringBefore('(')
    val parameters = rest.substringAfter('(').substringBefore(')')
    val returnType = rest.substringAfter(')')
    val seen = mutableSetOf<String>()
    val queue = ArrayDeque(listOf(type))
    while (queue.isNotEmpty()) {
        val current = queue.removeFirst()
        if (!seen.add(current)) continue
        val classDef = classDefByOrNull(current) ?: continue
        if (classDef.methods.any {
                it.name == name &&
                    it.returnType == returnType &&
                    it.parameterTypes.joinToString("") { p -> p.toString() } == parameters
            }
        ) {
            return true
        }
        classDef.superclass?.let(queue::add)
        queue.addAll(classDef.interfaces)
    }
    return false
}

private fun missingMethods(methods: List<String>): List<String> = methods.filterNot(::hasMethod)

private val OKHTTP_INTERCEPTOR_API = listOf(
    "$OKHTTP_INTERCEPTOR_API_BUILDER->interceptors()Ljava/util/List;",
    "$OKHTTP_INTERCEPTOR_API_BUILDER->networkInterceptors()Ljava/util/List;",
    "$OKHTTP_INTERCEPTOR_API_CHAIN->request()$OKHTTP_INTERCEPTOR_API_REQUEST",
    "$OKHTTP_INTERCEPTOR_API_CHAIN->proceed($OKHTTP_INTERCEPTOR_API_REQUEST)Lokhttp3/Response;",
    "$OKHTTP_INTERCEPTOR_API_REQUEST->url()Lokhttp3/HttpUrl;",
    "Lokhttp3/HttpUrl;->host()Ljava/lang/String;",
    "Lokhttp3/HttpUrl;->encodedPath()Ljava/lang/String;",
)

// Statsig asks Cloudflare's DNS-over-HTTPS service for fallback hosts when its event host is
// blocked. The lookup is made to find nothing, so the flags still load.
private const val STATSIG_DNS_TXT_QUERY = "Lcom/statsig/androidsdk/DnsTxtQueryKt;"

private fun disableStatsigFallbackLookup() {
    if (classDefByOrNull(STATSIG_DNS_TXT_QUERY) == null) return
    mutableClassDefBy(STATSIG_DNS_TXT_QUERY).methods
        .filter { it.name == "fetchTxtRecords" && it.implementation != null }
        .forEach {
            it.addInstructions(
                0,
                """
                    invoke-static {}, Ljava/util/Collections;->emptyList()Ljava/util/List;
                    move-result-object v0
                    return-object v0
                """.trimIndent(),
            )
        }
}

private object UrlOpenConnectionFingerprint : Fingerprint(
    filters = listOf(
        methodCall(
            definingClass = "Ljava/net/URL;",
            name = "openConnection",
            parameters = emptyList(),
            returnType = "Ljava/net/URLConnection;",
        ),
    ),
)

private object GetAllByNameFingerprint : Fingerprint(
    filters = listOf(
        methodCall(
            definingClass = "Ljava/net/InetAddress;",
            name = "getAllByName",
            parameters = listOf("Ljava/lang/String;"),
            returnType = "[Ljava/net/InetAddress;",
        ),
    ),
)

private fun matchedTypes(fingerprint: Fingerprint): Set<String> = fingerprint.matchAllOrNull().orEmpty()
    .map { it.originalClassDef.type }
    .filterNot { it.startsWith(EXTENSION_PACKAGE) }
    .toSet()

private fun Instruction.isUrlOpenConnection(): Boolean {
    if (opcode != Opcode.INVOKE_VIRTUAL && opcode != Opcode.INVOKE_VIRTUAL_RANGE) return false
    val reference = (this as? ReferenceInstruction)?.reference as? MethodReference ?: return false
    return reference.definingClass == "Ljava/net/URL;" &&
        reference.name == "openConnection" &&
        reference.parameterTypes.isEmpty()
}

internal fun blockTrackers() {
    blockAttributionSdks()
    disableStatsigFallbackLookup()

    // Every OkHttp client gets the blocking interceptor, where the app keeps OkHttp's public API.
    if (OkHttpBuilderInterceptorsFingerprint.methodOrNull != null &&
        OkHttpRequestUrlFingerprint.methodOrNull != null &&
        missingMethods(OKHTTP_INTERCEPTOR_API).isEmpty()
    ) {
        OkHttpClientInitFingerprint.methodOrNull?.addInstructions(
            0,
            // /range: the patcher silently drops a 4-bit invoke whose register is past v15,
            // and constructor sizes differ between apps.
            "invoke-static/range { p1 .. p1 }, $TRACKER_BLOCKER->install(Lokhttp3/OkHttpClient\$Builder;)V",
        )
    }

    // Route every URL.openConnection() in the app through the blocklist. The fingerprint's
    // methodCall filter uses the patcher's reference index instead of decoding every method.
    val replacement = "$TRACKER_BLOCKER->openConnection(Ljava/net/URL;)Ljava/net/URLConnection;"
    matchedTypes(UrlOpenConnectionFingerprint).forEach { type ->
        mutableClassDefBy(type).methods.forEach { method ->
            // Snapshot: replaceInstruction mutates the live list.
            val instructions = method.implementation?.instructions?.toList() ?: return@forEach
            instructions.forEachIndexed { index, instruction ->
                if (!instruction.isUrlOpenConnection()) return@forEachIndexed
                val smali = when (instruction) {
                    is FiveRegisterInstruction ->
                        "invoke-static { v${instruction.registerC} }, $replacement"
                    is RegisterRangeInstruction ->
                        "invoke-static/range { v${instruction.startRegister} .. v${instruction.startRegister} }, $replacement"
                    else -> return@forEachIndexed
                }
                method.replaceInstruction(index, smali)
            }
        }
    }
}

private object BlocksAtDnsFingerprint : Fingerprint(
    definingClass = TRACKER_BLOCKER,
    name = "blocksAtDns",
    returnType = "Z",
)

private fun Instruction.isGetAllByName(): Boolean = (opcode == Opcode.INVOKE_STATIC || opcode == Opcode.INVOKE_STATIC_RANGE) &&
    ((this as? ReferenceInstruction)?.reference as? MethodReference)?.let {
        it.definingClass == "Ljava/net/InetAddress;" &&
            it.name == "getAllByName" &&
            it.parameterTypes.map { p -> p.toString() } == listOf("Ljava/lang/String;")
    } == true

/**
 * Routes every InetAddress.getAllByName(String) in the app through the blocklist. For apps
 * that rename OkHttp, where the interceptor above cannot attach: OkHttp's default DNS resolves
 * each host this way, so blocked hosts fail before a connection is made.
 */
internal fun blockTrackersAtDns() {
    BlocksAtDnsFingerprint.method.returnEarly(true)

    val targetTypes = matchedTypes(GetAllByNameFingerprint)
    // No calls can be left when another patch source already replaced them, so skip the DNS
    // layer instead of failing.
    if (targetTypes.isEmpty()) return

    val replacement = "$TRACKER_BLOCKER->lookup(Ljava/lang/String;)[Ljava/net/InetAddress;"
    targetTypes.forEach { type ->
        mutableClassDefBy(type).methods.forEach { method ->
            val instructions = method.implementation?.instructions?.toList() ?: return@forEach
            instructions.forEachIndexed { index, instruction ->
                if (!instruction.isGetAllByName()) return@forEachIndexed
                val smali = when (instruction) {
                    is FiveRegisterInstruction -> "invoke-static { v${instruction.registerC} }, $replacement"
                    is RegisterRangeInstruction ->
                        "invoke-static/range { v${instruction.startRegister} .. v${instruction.startRegister} }, $replacement"
                    else -> return@forEachIndexed
                }
                method.replaceInstruction(index, smali)
            }
        }
    }
}
