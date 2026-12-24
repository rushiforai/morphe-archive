/*
 * From ajstrick81's Tubi Android TV patch (GPL-3.0):
 * https://github.com/ajstrick81/morphe-androidtv-patches/tree/main/patches/src/main/kotlin/ajstrick81/morphe/patches/tubi/privacy
 * ALL CREDIT FOR THE ORIGINAL DESIGN GOES TO ajstrick81. Changes: split out
 * of the Tubi patch so every app's analytics patch can share it.
 */

package semicoloncolonel.mobilestream.patches.shared.privacy

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.ResourcePatchContext
import app.morphe.patcher.patch.resourcePatch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import org.w3c.dom.Element
import semicoloncolonel.mobilestream.patches.shared.misc.OKHTTP_INTERCEPTOR_API
import semicoloncolonel.mobilestream.patches.shared.misc.missingMethods
import semicoloncolonel.mobilestream.patches.shared.misc.returnEarly

// ─────────────────────────────────────────────────────────────────────────────
// Shared layers of every "Block analytics & tracking" patch.
//
//   1. Manifest: the SDKs' own documented kill switches (Firebase Analytics
//      deactivated, no SSAID / ad-ID collection; Meta auto-logged events and
//      ad-ID collection off; Contentsquare auto-start off). Keys an app does
//      not use are ignored by Android.
//   2. One host blocklist (TrackerBlocker) enforced at every
//      URL.openConnection() call site, and at every OkHttp client in apps
//      that keep OkHttp's public API (Tubi). Trackers that send through a
//      renamed OkHttp (Datadog in Disney+ and Pluto) are not covered.
//   3. The attribution SDKs (AppsFlyer, Adjust, and Kochava) never start, so
//      they do not collect on the device either (see AttributionSdks.kt).
//
// App patches add their own layers (for example, Adjust on Tubi) and then
// call blockTrackers(). A blocked request fails like an offline network,
// which these SDKs already tolerate.
// ─────────────────────────────────────────────────────────────────────────────

internal const val TRACKER_BLOCKER = "Lsemicoloncolonel/mobilestream/extension/shared/privacy/TrackerBlocker;"
private const val EXTENSION_PACKAGE = "Lsemicoloncolonel/mobilestream/extension/"

private val manifestKillSwitches = mapOf(
    "firebase_analytics_collection_deactivated" to "true",
    "google_analytics_ssaid_collection_enabled" to "false",
    "google_analytics_adid_collection_enabled" to "false",
    "google_analytics_default_allow_ad_personalization_signals" to "false",
    "com.facebook.sdk.AutoLogAppEventsEnabled" to "false",
    "com.facebook.sdk.AdvertiserIDCollectionEnabled" to "false",
    "com.contentsquare.android.autostart" to "false",
)

internal val analyticsKillSwitchesPatch = resourcePatch {
    execute { applyAnalyticsKillSwitches() }
}

/**
 * [analyticsKillSwitchesPatch], for a Block analytics & tracking that is on by
 * default and blocks the SDKs only when its analytics option is on.
 */
internal fun gatedAnalyticsKillSwitchesPatch(isOn: () -> Boolean) = resourcePatch {
    execute { if (isOn()) applyAnalyticsKillSwitches() }
}

private fun ResourcePatchContext.applyAnalyticsKillSwitches() {
    run {
        document("AndroidManifest.xml").use { document ->
            val application = document.getElementsByTagName("application").item(0) as Element
            val existing = mutableMapOf<String, Element>()
            val metaData = application.getElementsByTagName("meta-data")
            for (i in 0 until metaData.length) {
                val element = metaData.item(i) as? Element ?: continue
                existing[element.getAttribute("android:name")] = element
            }
            for ((name, value) in manifestKillSwitches) {
                val element = existing[name] ?: document.createElement("meta-data").also {
                    it.setAttribute("android:name", name)
                    application.appendChild(it)
                }
                element.setAttribute("android:value", value)
            }
        }
    }
}

// OkHttpClient(Builder): both Builder.build() and the no-arg OkHttpClient()
// construct through here, so hooking it covers every OkHttp client.
internal object OkHttpClientInitFingerprint : Fingerprint(
    definingClass = "Lokhttp3/OkHttpClient;",
    name = "<init>",
    parameters = listOf("Lokhttp3/OkHttpClient\$Builder;"),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR)
)

// TrackerBlocker's interceptor is compiled against OkHttp's public API
// (Builder.interceptors(), Request.url(), Chain.proceed()). Only Tubi keeps
// those names. Disney+ 26.20.0 renames them (proceed -> a, url() and host()
// renamed) and Pluto 17.2.0 renames all of OkHttp, so the interceptor would
// throw NoSuchMethodError on every request there. These two probes gate the
// OkHttp layer on the API actually being present.
internal object OkHttpBuilderInterceptorsFingerprint : Fingerprint(
    definingClass = "Lokhttp3/OkHttpClient\$Builder;",
    name = "interceptors",
    parameters = listOf(),
    returnType = "Ljava/util/List;",
)

internal object OkHttpRequestUrlFingerprint : Fingerprint(
    definingClass = "Lokhttp3/Request;",
    name = "url",
    parameters = listOf(),
    returnType = "Lokhttp3/HttpUrl;",
)

private fun Instruction.isUrlOpenConnection(): Boolean {
    if (opcode != Opcode.INVOKE_VIRTUAL && opcode != Opcode.INVOKE_VIRTUAL_RANGE) return false
    val reference = (this as? ReferenceInstruction)?.reference as? MethodReference ?: return false
    return reference.definingClass == "Ljava/net/URL;" &&
        reference.name == "openConnection" &&
        reference.parameterTypes.isEmpty()
}

private fun Method.callsUrlOpenConnection() =
    implementation?.instructions?.any { it.isUrlOpenConnection() } == true

// Statsig (feature flags with event logging). When its event host is blocked,
// the SDK asks Cloudflare's DNS-over-HTTPS service for a TXT record that lists
// fallback hosts, to route around the block. NYT 12.0.0 did this right after
// prodregistryv2.org was blocked. The lookup is made to find nothing, so
// Statsig keeps using its normal hosts and the flags still load.
private const val STATSIG_DNS_TXT_QUERY = "Lcom/statsig/androidsdk/DnsTxtQueryKt;"

private fun BytecodePatchContext.disableStatsigFallbackLookup() {
    if (classDefByOrNull(STATSIG_DNS_TXT_QUERY) == null) return
    mutableClassDefBy(STATSIG_DNS_TXT_QUERY).methods
        .filter { it.name == "fetchTxtRecords" && it.implementation != null }
        .forEach {
            it.returnEarly(
                """
                    invoke-static {}, Ljava/util/Collections;->emptyList()Ljava/util/List;
                    move-result-object v0
                    return-object v0
                """.trimIndent(),
            )
        }
}

// TrackerBlocker's switch for its Incognito reading lists.
private object IncognitoReadingFingerprint : Fingerprint(
    definingClass = TRACKER_BLOCKER,
    name = "incognitoReading",
    returnType = "Z",
)

/**
 * Turns on TrackerBlocker's Incognito reading lists: the publisher's own
 * services that record which articles are read. Call it from a news app's
 * Incognito reading patch, which also needs blockTrackers() so the blocker is
 * attached to the app's network calls.
 */
internal fun BytecodePatchContext.enableIncognitoReading() {
    IncognitoReadingFingerprint.method.returnEarly("const/4 v0, 0x1\nreturn v0")
}

internal fun BytecodePatchContext.blockTrackers() {
    blockAttributionSdks()
    disableStatsigFallbackLookup()

    // Every OkHttp client gets the blocking interceptor, where the app keeps
    // OkHttp's public API (see the probes above). The call sits before the
    // super() call, which the verifier allows because it doesn't touch `this`.
    if (OkHttpBuilderInterceptorsFingerprint.methodOrNull != null &&
        OkHttpRequestUrlFingerprint.methodOrNull != null &&
        missingMethods(OKHTTP_INTERCEPTOR_API).isEmpty()
    ) {
        OkHttpClientInitFingerprint.methodOrNull?.addInstructions(
            0,
            // /range: the patcher silently drops a 4-bit invoke whose register is
            // past v15, and constructor sizes differ between apps.
            "invoke-static/range { p1 .. p1 }, $TRACKER_BLOCKER->install(Lokhttp3/OkHttpClient\$Builder;)V",
        )
    }

    // Route every URL.openConnection() in the app through the blocklist.
    // Collect first, mutate after: mutableClassDefBy swaps the class map
    // entry, which must not happen mid-iteration. Extension classes are
    // skipped, since TrackerBlocker itself calls openConnection.
    val targets = mutableListOf<String>()
    classDefForEach { classDef ->
        if (!classDef.type.startsWith(EXTENSION_PACKAGE) &&
            classDef.methods.any { it.callsUrlOpenConnection() }
        ) {
            targets += classDef.type
        }
    }

    val replacement = "$TRACKER_BLOCKER->openConnection(Ljava/net/URL;)Ljava/net/URLConnection;"
    targets.forEach { type ->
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


// Tells ProxyRouter that this app relies on the DNS layer.
private object BlocksAtDnsFingerprint : Fingerprint(
    definingClass = TRACKER_BLOCKER,
    name = "blocksAtDns",
    returnType = "Z",
)

private fun Instruction.isGetAllByName(): Boolean =
    opcode == Opcode.INVOKE_STATIC &&
        ((this as? ReferenceInstruction)?.reference as? MethodReference)?.let {
            it.definingClass == "Ljava/net/InetAddress;" && it.name == "getAllByName" &&
                it.parameterTypes.map { p -> p.toString() } == listOf("Ljava/lang/String;")
        } == true

/**
 * Routes every InetAddress.getAllByName(String) in the app through the
 * blocklist. For apps that rename OkHttp, where the interceptor above cannot
 * attach: OkHttp's default DNS resolves each host this way, so blocked hosts
 * fail before a connection is made. A proxied connection resolves no hostname
 * on the phone, so this also makes "Route traffic through a proxy" check the
 * blocklist itself.
 */
internal fun BytecodePatchContext.blockTrackersAtDns() {
    BlocksAtDnsFingerprint.method.returnEarly("const/4 v0, 0x1\nreturn v0")

    val targets = mutableListOf<String>()
    classDefForEach { classDef ->
        if (!classDef.type.startsWith(EXTENSION_PACKAGE) &&
            classDef.methods.any { method -> method.implementation?.instructions?.any { it.isGetAllByName() } == true }
        ) {
            targets += classDef.type
        }
    }
    // No calls can be left when another patch source already replaced them
    // (or the app stops using it), so skip the DNS layer instead of failing.
    if (targets.isEmpty()) return

    val replacement = "$TRACKER_BLOCKER->lookup(Ljava/lang/String;)[Ljava/net/InetAddress;"
    targets.forEach { type ->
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
