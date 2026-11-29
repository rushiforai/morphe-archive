/*
 * Copyright 2026 Nyandex contributors.
 *
 * Nyandex: Yandex patches for Morphe Patcher.
 * Licensed under the GNU General Public License v3.0; see LICENSE and NOTICE.
 */

package app.nyandex.patches.yandexkeyboard.misc.telemetry

import app.nyandex.patches.yandexkeyboard.shared.NetworkCut
import app.nyandex.patches.yandexkeyboard.shared.keyboardOfflineGuardPatch
import app.nyandex.patches.yandexkeyboard.shared.markNetworkCut
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.nyandex.patches.yandexmusic.util.instructionsList
import app.nyandex.patches.yandexmusic.util.methodReference
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.nyandex.patches.yandexkeyboard.shared.Constants.COMPATIBILITY_YANDEX_KEYBOARD
import app.nyandex.patches.yandexkeyboard.shared.DEAD_HOST
import app.nyandex.patches.yandexkeyboard.shared.cutAllUrlsInClasses
import app.nyandex.patches.yandexkeyboard.shared.cutUrlsInCode
import app.nyandex.patches.yandexkeyboard.shared.hasString
import app.nyandex.patches.yandexkeyboard.shared.cutUrlsInFiles
import app.nyandex.patches.yandexkeyboard.shared.disableSettings
import app.nyandex.patches.yandexkeyboard.shared.endpoints
import app.nyandex.patches.yandexkeyboard.shared.forceKeyboardFlags
import app.nyandex.patches.yandexkeyboard.shared.keyboardFlagsPatch
import app.nyandex.patches.yandexkeyboard.shared.keyboardSettingsPatch
import app.nyandex.patches.yandexmusic.util.StringReplacement
import app.nyandex.patches.yandexmusic.util.replaceExactStringConstants
import app.nyandex.patches.yandexmusic.util.replaceStringConstants
import java.util.logging.Logger

private val logger = Logger.getLogger("YandexKeyboardDisableTelemetry")

private const val DISABLED = "app.nyandex.yandexkeyboard.TELEMETRY_DISABLED"

/**
 * The keyboard's own statistics uploader. A JobService (job 101) takes an encrypted blob from the
 * native engine, queues it in `files/S9eState` and uploads it to the "ursa" hosts. Its class is
 * referenced from the manifest, so its name is not obfuscated.
 */
internal const val SEND_SERVICE = "Lru/yandex/androidkeyboard/nativewrapper/tracker/SendScheduler\$SendService;"

internal val TELEMETRY_ENDPOINTS = endpoints(
    // Native statistics upload (public key fetch and upload).
    "ursa-major.keyboard.yandex.net",
    "ursa-minor.keyboard.yandex.net",
    // AppMetrica startup hosts and attribution redirects.
    "startup.mobile.yandex.net",
    "startup-mobile.ap.yandex-net.ru",
    "startup.mobile.webvisor.com",
    "redirect.appmetrica.yandex.com",
    // Suggest click statistics and AppMetrica RTM crash reports.
    "yandex.ru/clck/click",
    "yandex.ru/clck/jclck",
    // Pulse (browser-style UMA metrics).
    "api.browser.yandex.ru",
    // Experiments: sends the AppMetrica uuid and device id. Flags fall back to their defaults.
    "keyboard.yandex.net/experiments",
    // Connectivity ping every few seconds.
    "scbh.yandex.net",
    // Google Mobile Ads ping.
    "pagead2.googlesyndication.com",
)

private val TELEMETRY_STRINGS = listOf(
    "io.appmetrica.analytics.internal.IAppMetricaService",
    "io.appmetrica.analytics.IAppMetricaService",
    "com.google.android.finsky.externalreferrer.IGetInstallReferrerService",
)

/**
 * Identifiers requested from Google Play services over IPC (it has its own network access): the
 * advertising ID and the App Set ID. Matched exactly.
 */
private val GMS_ID_STRINGS = listOf(
    // Client API statistics Google Play services uploads for the app.
    "com.google.android.gms.common.telemetry.service.START",
    "com.google.android.gms.common.telemetry.notification.service.START",
    // Other identifier providers AppMetrica binds to.
    "com.yandex.android.advid.IDENTIFIER_SERVICE",
    "com.uodis.opendevice.OPENIDS_SERVICE",
    "com.google.android.gms.ads.identifier.service.START",
    "com.google.android.gms.ads.identifier.internal.IAdvertisingIdService",
    "com.google.android.gms.appset.service.START",
    "com.google.android.gms.appset.internal.IAppSetService",
)

/**
 * Components that only serve telemetry. Firebase Messaging and AppMetrica Push stay: they deliver
 * notifications.
 */
private val TELEMETRY_COMPONENTS = mapOf(
    "service" to setOf(
        "io.appmetrica.analytics.internal.AppMetricaService",
        "com.google.android.datatransport.runtime.backends.TransportBackendDiscovery",
        "com.google.android.datatransport.runtime.scheduling.jobscheduling.JobInfoSchedulerService",
    ),
    "receiver" to setOf(
        "ru.yandex.androidkeyboard.metrica.push.MetricaSilentPushReceiver",
        "com.google.android.datatransport.runtime.scheduling.jobscheduling." +
            "AlarmManagerSchedulerBroadcastReceiver",
    ),
    "provider" to setOf("io.appmetrica.analytics.internal.PreloadInfoContentProvider"),
)

private val TELEMETRY_PERMISSIONS = setOf(
    "com.google.android.gms.permission.AD_ID",
    "com.google.android.finsky.permission.BIND_GET_INSTALL_REFERRER_SERVICE",
)

private val TELEMETRY_QUERIES = setOf(
    "com.yandex.preinstallsatellite.appmetrica.AppMetricaContentProvider",
)

/**
 * Firebase datatransport (the CCT backend) keeps its log endpoints as two strings merged character
 * by character (`StringMerger.mergeStrings`), so a URL search does not see them. Each pair is
 * replaced by a pair that merges into the same URL on [DEAD_HOST]; the lengths keep the merger's rule
 * (the first part is as long as the second or one longer). Dormant today: the backend service is
 * removed from the manifest.
 */
private val FIREBASE_LOG_URLS = mapOf(
    ("hts/frbslgiggolai.o/0clgbthfra=snpoo" to "tp:/ieaeogn.ogepscmvc/o/ac?omtjo_rt3") to
        "https://$DEAD_HOST/v0cc/log/batch?format=json_proto3",
    ("hts/frbslgigp.ogepscmv/ieo/eaybtho" to "tp:/ieaeogn-agolai.o/1frlglgc/aclg") to
        "https://$DEAD_HOST/v1/firelog/legacy/batchlog",
)

private fun replaceMergedUrls(): Int = FIREBASE_LOG_URLS.entries.sumOf { (parts, url) ->
    val first = url.filterIndexed { index, _ -> index % 2 == 0 }
    val second = url.filterIndexed { index, _ -> index % 2 == 1 }
    replaceExactStringConstants(parts.first, first) + replaceExactStringConstants(parts.second, second)
}

val disableKeyboardTelemetryPatch = patch(
    name = "Отключить телеметрию",
    description = "Отключает сбор и отправку статистики набора, AppMetrica, Pulse, статистику кликов подсказок, " +
        "рекламный идентификатор Google и Firebase datatransport.",
) {
    compatibleWith(COMPATIBILITY_YANDEX_KEYBOARD)
    dependsOn(keyboardOfflineGuardPatch)
    category("Приватность")
    dependsOn(keyboardSettingsPatch, keyboardFlagsPatch)

    execute {
        markNetworkCut(NetworkCut.TELEMETRY)
        disableStatisticsJob()
        answerDeferredDeeplinkRequests()
        // Local typing collection behind the statistics upload: the n-gram tracker (typed and suggested
        // words with context, per app), full input session history and swipe paths. Off at the source,
        // so nothing piles up on the device either, whatever the experiments say.
        forceKeyboardFlags(
            mapOf(
                "n23g" to false,
                "session_history_tracking_enabled" to false,
                "swipe_reporter" to false,
            ),
        )
        // "Help improve the keyboard" (anonymous statistics) and the support chat (it sends device ids).
        disableSettings(titles = setOf("kb_preference_sap_settings_option", "kb_help_screen_support_chat_title"))
        disableTelemetryInManifest()

        val changed = cutUrlsInCode(TELEMETRY_ENDPOINTS) +
            cutUrlsInFiles(TELEMETRY_ENDPOINTS, "assets/**", "res/raw/**", "res/xml/**") +
            replaceStringConstants(*TELEMETRY_STRINGS.map { StringReplacement(it, DISABLED) }.toTypedArray()) +
            GMS_ID_STRINGS.sumOf { replaceExactStringConstants(it, DISABLED) } +
            // The support chat link carries device_id, uuid, test ids and the device model.
            cutAllUrlsInClasses { it.hasString("main_dict_version") && it.hasString("device_manufacturer") } +
            replaceMergedUrls() +
            // Tracking link in the swipe trainer share text.
            cutUrlsInFiles(TELEMETRY_ENDPOINTS, "res/values*/strings.xml")
        if (changed == 0) throw PatchException("No telemetry string constant was found")

        logger.info("Disabled $changed telemetry string constants")
    }
}

private const val DEFERRED_DEEPLINK_LISTENER = "Lio/appmetrica/analytics/DeferredDeeplinkListener;"

/**
 * The launcher activity asks AppMetrica for a deferred deep link and only leaves its splash screen
 * when the answer comes. Without the AppMetrica service the answer never comes and the app hangs on
 * the splash screen. The request is replaced by an immediate `onError(null, null)`, the answer
 * AppMetrica gives when it has no link.
 */
private fun answerDeferredDeeplinkRequests() {
    val callers = mutableListOf<String>()
    classDefForEach { classDef ->
        if (classDef.methods.any { method ->
                method.instructionsList().any { it.methodReference()?.name == "requestDeferredDeeplink" }
            }
        ) {
            callers += classDef.type
        }
    }
    if (callers.isEmpty()) throw PatchException("AppMetrica.requestDeferredDeeplink call was not found")

    callers.forEach { type ->
        val mutableClass = mutableClassDefBy(type)
        val helper = ImmutableMethod(
            type,
            "nyandexNoDeferredDeeplink",
            listOf(ImmutableMethodParameter(DEFERRED_DEEPLINK_LISTENER, null, null)),
            "V",
            AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
            null,
            null,
            MutableMethodImplementation(2),
        ).toMutable()
        // p0 is v1.
        helper.addInstructions(
            0,
            """
                const/4 v0, 0x0
                invoke-interface {p0, v0, v0}, $DEFERRED_DEEPLINK_LISTENER->onError(Lio/appmetrica/analytics/DeferredDeeplinkListener${'$'}Error;Ljava/lang/String;)V
                return-void
            """,
        )

        mutableClass.methods.toList().forEach { method ->
            method.instructionsList().withIndex().filter { (_, instruction) ->
                instruction.methodReference()?.let {
                    it.name == "requestDeferredDeeplink" && it.parameterTypes.map(Any::toString) == listOf(DEFERRED_DEEPLINK_LISTENER)
                } == true
            }.forEach { (index, instruction) ->
                val register = (instruction as FiveRegisterInstruction).registerC
                method.replaceInstruction(index, "invoke-static {v$register}, $type->nyandexNoDeferredDeeplink($DEFERRED_DEEPLINK_LISTENER)V")
            }
        }
        mutableClass.methods.add(helper)
    }
    logger.info("Answered AppMetrica deferred deep link requests in $callers")
}

/** `onStartJob` returns false before it queues or sends anything. */
private fun disableStatisticsJob() {
    val service = mutableClassDefBy(SEND_SERVICE)
    val onStartJob = service.methods.singleOrNull {
        it.name == "onStartJob" && it.parameterTypes.map(Any::toString) == listOf("Landroid/app/job/JobParameters;")
    } ?: throw PatchException("SendService.onStartJob was not found")

    onStartJob.addInstructions(
        0,
        """
            const/4 v0, 0x0
            return v0
        """,
    )
}

private fun disableTelemetryInManifest() {
    resourceXml("AndroidManifest.xml").use { manifest ->
        val application = manifest.elements("application").first()
        var removed = 0

        TELEMETRY_COMPONENTS.forEach { (tag, names) ->
            val found = application.children(tag).filter { it.attribute("android:name") in names }
            found.forEach { it.remove() }
            removed += found.size
        }

        manifest.root.children("uses-permission")
            .filter { it.attribute("android:name") in TELEMETRY_PERMISSIONS }
            .forEach {
                it.remove()
                removed++
            }

        manifest.root.children("queries").forEach { queries ->
            val found = queries.children("provider").filter { it.attribute("android:name") in TELEMETRY_QUERIES }
            found.forEach { it.remove() }
            removed += found.size
        }

        if (removed == 0) throw PatchException("No telemetry manifest entry was found")

        // WebView (login, Alice) would otherwise report metrics and check URLs with Google.
        mapOf(
            "android.webkit.WebView.MetricsOptOut" to "true",
            "android.webkit.WebView.EnableSafeBrowsing" to "false",
        ).forEach { (key, value) ->
            application.children("meta-data").filter { it.attribute("android:name") == key }.forEach { it.remove() }
            application.appendChild("meta-data") {
                setAttribute("android:name", key)
                setAttribute("android:value", value)
            }
        }
        logger.info("Removed $removed telemetry manifest entries")
    }
}
