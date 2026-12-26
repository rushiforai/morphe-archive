package app.jumpjump.patches.privacy

import app.jumpjump.patches.shared.Constants.COMPATIBILITY_JUMPJUMP
import app.jumpjump.patches.shared.Constants.EXTENSION_PACKAGE
import app.jumpjump.patches.shared.hexToBytes
import app.jumpjump.patches.shared.methodRef
import app.jumpjump.patches.shared.stringRefValue
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.deleteResource
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.listApkEntries
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.removeClasses
import app.morphe.patcher.patch.resourceFile
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import org.w3c.dom.Element

private const val STARTUP_HELPER = "$EXTENSION_PACKAGE/StartupHelper;"
private const val SYNTH_FP = "$EXTENSION_PACKAGE/SyntheticFingerprint;"
private const val MAIN_ACTIVITY = "Lapp/jumpjumpvpn/jumpjumpvpn/MainActivity;"

private val MANIFEST_STRIP_PREFIXES = listOf(
    "com.secmtp", "com.myoffer", "com.yandex.mobile.ads", "com.monetization.ads",
    "com.vungle", "sg.bigo.ads", "com.smartdigimkt", "io.appmetrica.analytics",
    "com.tramini", "com.facebook", "com.google.android.gms.ads", "com.google.android.gms.measurement",
    "com.unity3d.ads", "com.unity3d.services", "com.unity3d.ironsourceads", "com.ironsource",
    "io.bidmachine", "com.inmobi", "com.mbridge", "com.moloco",
    "com.startapp", "com.appnext", "com.fyber", "com.digitalturbine",
    "com.google.android.play.agesignals", "com.android.billingclient.api",
    "com.google.android.play.billingclient",
    "com.google.android.datatransport.runtime.backends.TransportBackendDiscovery",
    "com.google.android.datatransport.runtime.scheduling.jobscheduling.JobInfoSchedulerService",
    "com.google.android.datatransport.runtime.scheduling.jobscheduling.AlarmManagerSchedulerBroadcastReceiver",
    "io.flutter.plugins.firebase.analytics",
    "io.flutter.plugins.firebase.crashlytics",
    "com.google.firebase.crashlytics",
    "com.google.firebase.analytics",
    "com.google.firebase.sessions",
    "com.google.firebase.datatransport",
)

private val STRIP_COMPONENT_TAGS = setOf(
    "activity", "activity-alias", "service", "receiver", "provider", "meta-data",
)

private val STRIP_PERMISSIONS = setOf(
    "android.permission.QUERY_ALL_PACKAGES",
    "android.permission.READ_PHONE_STATE",
    "android.permission.ACCESS_ADSERVICES_AD_ID",
    "android.permission.ACCESS_ADSERVICES_ATTRIBUTION",
    "android.permission.ACCESS_ADSERVICES_CUSTOM_AUDIENCE",
    "android.permission.ACCESS_ADSERVICES_TOPICS",
    "com.google.android.gms.permission.AD_ID",
    "android.gms.permission.ACTIVITY_RECOGNITION",
    "com.google.android.providers.gsf.permission.READ_GSERVICES",
    "com.google.android.finsky.permission.BIND_GET_INSTALL_REFERRER_SERVICE",
    "com.amazon.privacypass.ATTEST",
    "com.android.vending.BILLING",
    "android.permission.WRITE_EXTERNAL_STORAGE",
    "android.permission.READ_EXTERNAL_STORAGE",
)

private val STRIP_PACKAGES = setOf(
    "com.facebook.katana", "com.appnext.core", "com.topjohnwu.magisk",
    "eu.chainfire.supersu", "com.noshufou.android.su",
    "com.koushikdutta.superuser", "com.thirdparty.superuser",
)

private val STRIP_QUERY_ACTIONS = setOf(
    "ru.vk.store.sdk.install.referrer.InstallReferrerProvider",
    "com.attribution.REFERRAL_PROVIDER",
    "com.digitalturbine.ignite.cl.IgniteRemoteService",
    "com.android.vending.billing.InAppBillingService.BIND",
    "com.google.android.apps.play.billingtestcompanion.BillingOverrideService.BIND",
)

private val STRIP_FIREBASE_REGISTRARS = setOf(
    "com.google.firebase.components:com.google.firebase.sessions.FirebaseSessionsRegistrar",
    "com.google.firebase.components:com.google.firebase.datatransport.TransportRegistrar",
)

private val FIREBASE_DEACTIVATE_META = listOf(
    "firebase_analytics_collection_deactivated" to "true",
    "firebase_crashlytics_collection_enabled" to "false",
    "google_analytics_adid_collection_enabled" to "false",
    "google_analytics_default_allow_analytics_personalization_signals" to "false",
    "firebase_analytics_collection_enabled" to "false",
)

private val STUB_PLUGIN_CLASSES = listOf(
    "Ltg/a;",
    "Lsg/i0;",
    "Lz8/c;",
    "Lcom/yandex/mobile/ads/flutter/YandexMobileAdsPlugin;",
    "Lab/d;",
    "Lw0/a;",
    "Ll1/l;", // FlutterPagPlugin (zero .pag assets in APK; removes libpag.so + libffavc.so)
    "Lwg/i0;", // InAppPurchasePlugin
)

private val APPMETRICA_VOID_METHODS = setOf(
    "activate", "activateReporter", "clearAppEnvironment", "clearErrorEnvironment",
    "enableActivityAutoTracking", "initWebViewReporting", "pauseSession",
    "putAppEnvironmentValue", "putErrorEnvironmentValue", "registerAnrListener",
    "reportAdRevenue", "reportAnr", "reportAppOpen", "reportECommerce",
    "reportError", "reportEvent", "reportExternalAdRevenue", "reportExternalAttribution",
    "reportRevenue", "reportUnhandledException", "reportUserProfile",
    "requestDeferredDeeplink", "requestDeferredDeeplinkParameters", "requestStartupParams",
    "resumeSession", "sendEventsBuffer", "setAdvIdentifiersTracking",
    "setDataSendingEnabled", "setLocation", "setLocationTracking", "setUserProfileID",
)

private val DEAD_CLASS_PREFIXES = listOf(
    "Lyads/",
    "Landroidx/recyclerview/widget/AdsDivLinearLayoutManager;",
    "Lcom/secmtp/",
    "Lcom/tramini/",
    "Lcom/mbridge/",
    "Lcom/moloco/",
    "Lcom/monetization/",
    "Lcom/unity3d/",
    "Lcom/vungle/",
    "Lcom/startapp/",
    "Lcom/ironsource/",
    "Lsg/bigo/",
    "Lio/bidmachine/",
    "Lcom/yandex/mobile/ads/",
    "Lcom/yandex/div/",
    "Lcom/yandex/div2/",
    "Lcom/yandex/varioqub/",
    "Lcom/inmobi/",
    "Lcom/facebook/",
    "Lcom/fyber/",
    "Lcom/explorestack/",
    "Lcom/appnext/",
    "Lcom/digitalturbine/",
    "Lcom/smartdigimkt/",
    "Lgatewayprotocol/",
    "Lcom/google/android/gms/ads/",
    "Lcom/google/ads/",
    "Lcom/google/android/ads/",
    "Lcom/google/android/gms/internal/ads/",
    "Lcom/google/android/gms/internal/ads_identifier/",
    "Lcom/google/android/gms/internal/consent_sdk/",
    "Lcom/google/android/gms/internal/play_billing/",
    "Lcom/google/android/ump/",
    "Lcom/android/billingclient/",
    "Lcom/iab/omid/",
    "Landroidx/privacysandbox/ads/",
    "Landroidx/media3/",
    "Landroidx/compose/",
    "Landroidx/activity/compose/",
    "Landroidx/lifecycle/compose/",
    "Landroidx/savedstate/compose/",
    "Lio/appmetrica/analytics/adrevenue/",
    "Lio/appmetrica/analytics/identifiers/",
    "Lio/appmetrica/analytics/location/",
    "Lio/appmetrica/analytics/locationapi/",
    "Lio/appmetrica/analytics/network/",
    "Lio/appmetrica/analytics/networkapi/",
    "Lio/appmetrica/analytics/networkokhttp/",
    "Lio/appmetrica/analytics/networktasks/",
    "Lio/appmetrica/analytics/ndkcrashesapi/",
    "Lio/appmetrica/analytics/remotepermissions/",
    "Lio/appmetrica/analytics/billing/",
    "Lio/appmetrica/analytics/billingv6/",
    "Lio/appmetrica/analytics/billingv8/",
    "Lio/appmetrica/analytics/billinginterface/",
    "Lio/appmetrica/analytics/appsetid/",
    "Lio/appmetrica/analytics/gpllibrary/",
    "Lio/appmetrica/analytics/egress/",
    "Lio/appmetrica/analytics/modulesapi/",
    "Lio/appmetrica/analytics/protobuf/",
    "Lio/appmetrica/analytics/screenshot/",
    "Lio/appmetrica/analytics/idsync/",
    "Lio/appmetrica/analytics/productflow/",
    "Lio/appmetrica/analytics/internal/",
    "Lorg/apache/tika/",
    "Lio/ktor/",
    "Lorg/libpag/",
    "Lok/e;",
    "Lok/e$",
)

// R8-merged synthetic/helper classes residing inside deleted SDK packages that core/VPN/Flutter/OkHttp/Gson/AndroidX code still calls.
private val R8_KEEP_CLASSES = setOf(
    "Lcom/facebook/login/g;",
    "Lcom/appnext/banners/h;",
    "Lcom/moloco/sdk/internal/utils/g;",
    "Lcom/moloco/sdk/internal/utils/h;",
    "Lcom/moloco/sdk/xenoss/sdkdevkit/android/adrenderer/internal/o0;",
    "Lcom/fyber/inneractive/sdk/network/u1;",
    "Landroidx/privacysandbox/ads/adservices/topics/a;",
    "Lcom/google/android/gms/ads/internal/util/e;",
    "Lcom/mbridge/msdk/thrid/okhttp/internal/platform/h;",
    "Lcom/mbridge/msdk/thrid/okhttp/internal/platform/i;",
    "Lcom/mbridge/msdk/thrid/okhttp/internal/platform/j;",
    "Lcom/mbridge/msdk/thrid/okhttp/internal/platform/k;",
    "Landroidx/compose/animation/core/a;",
    "Landroidx/compose/foundation/layout/a;",
    "Landroidx/compose/foundation/layout/b;",
    "Landroidx/compose/foundation/layout/c;",
    "Landroidx/compose/foundation/layout/d;",
    "Landroidx/compose/foundation/layout/f;",
    "Landroidx/compose/foundation/layout/h;",
    "Landroidx/compose/foundation/layout/i;",
    "Landroidx/compose/foundation/layout/j;",
    "Landroidx/compose/ui/graphics/a1;",
    "Landroidx/compose/ui/graphics/e0;",
    "Landroidx/compose/ui/graphics/f0;",
    "Landroidx/compose/ui/graphics/q;",
    "Landroidx/compose/ui/graphics/s0;",
    "Landroidx/compose/ui/graphics/u0;",
    "Landroidx/compose/ui/graphics/y0;",
    "Landroidx/compose/ui/platform/a;",
    "Landroidx/compose/ui/platform/b;",
    "Landroidx/compose/ui/platform/m;",
    "Landroidx/compose/ui/text/font/d;",
    "Landroidx/media3/common/util/n;",
    "Landroidx/media3/common/util/r;",
    "Landroidx/media3/common/util/x;",
    "Landroidx/media3/exoplayer/dash/offline/b;",
    "Landroidx/media3/exoplayer/hls/playlist/d;",
    "Landroidx/media3/exoplayer/scheduler/a;",
    "Lcom/android/billingclient/api/a;",
    "Lcom/google/android/gms/internal/ads/m;",
    "Lcom/google/android/gms/internal/ads/p;",
    "Lcom/google/android/gms/internal/ads/q;",
    "Lcom/google/android/gms/internal/ads/r;",
    "Lcom/google/android/gms/internal/ads/v;",
    "Lcom/google/android/gms/internal/consent_sdk/a;",
)

private val DEAD_ASSET_PREFIXES = listOf(
    "assets/audience_network/",
    "assets/ad-viewer/",
    "assets/iads/",
    "assets/template/",
    "assets/com.moloco",
    "assets/fyb_",
    "assets/ia_",
    "assets/io_start_sdk",
    "assets/mbridge_",
    "assets/mraid",
    "assets/network_debug_",
    "assets/rv_binddatas.xml",
    "explorestack/",
    "org/apache/tika/",
    "lib/arm64-v8a/libunitycoherencenative.so",
    "lib/arm64-v8a/libpag.so",
    "lib/arm64-v8a/libffavc.so",
)

private val DEAD_AD_RES_PREFIXES = listOf(
    "secmtp_", "mbridge_", "bigo_", "com_facebook_", "moloco_",
    "ia_", "fyb_", "inmobi_", "omsdk_", "apnxt_", "monetization_",
    "yandex_", "div_", "vungle_", "unity_", "ironsource_",
    "bidmachine_", "startapp_", "sdm_",
)

// Valid 1x1 transparent RGBA PNG (67 bytes) to stub dead ad drawables while keeping resources.arsc valid.
private val TINY_PNG_BYTES = hexToBytes(
    "89504e470d0a1a0a0000000d49484452000000010000000108060000001f15c489" +
        "0000000d4944415478da6364f8cf500f00038601805a347d6b0000000049454e44ae426082"
)

@Suppress("unused")
val privacyAndDebloatPatch = patch(
    name = "Remove ads & telemetry",
    description = "Strips ad, billing, Age Signals, and analytics components/permissions from the manifest, spoofs device IDs, disables AppMetrica/Play Integrity/DataTransport/Firebase/Tencent Beacon collection, and removes dead ad/media/billing SDK assets, drawables, native libs, and 57.9k+ classes (~32 MB total APK reduction with Iran rules).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_JUMPJUMP)

    extendWith("extensions/extension.mpe")

    execute {
        patchManifest()
        patchMainActivityAndIntegrity()
        patchThirdPartyTelemetry()
        debloatAssetsAndClasses()
    }
}

private fun patchManifest() {
    document("AndroidManifest.xml").use { doc ->
        val root = doc.documentElement

        // Strip matching components, nested meta-data (keeping Firebase registrars), permissions, libraries, queries.
        fun cleanChildren(parent: Element) {
            val children = parent.childNodes
            val toRemove = mutableListOf<Element>()
            for (i in 0 until children.length) {
                val node = children.item(i)
                if (node !is Element) continue
                val tag = node.tagName
                val name = node.getAttribute("android:name")

                val remove = when {
                    tag == "meta-data" && name in STRIP_FIREBASE_REGISTRARS -> true
                    tag == "meta-data" && name.startsWith("com.google.firebase.components:") -> false
                    tag in STRIP_COMPONENT_TAGS && MANIFEST_STRIP_PREFIXES.any { name.contains(it) } -> true
                    tag == "uses-library" && name == "com.amazon.privacypass" -> true
                    tag == "uses-permission" && name in STRIP_PERMISSIONS -> true
                    tag == "package" && name in STRIP_PACKAGES -> true
                    tag == "intent" && hasActionIn(node, STRIP_QUERY_ACTIONS) -> true
                    else -> false
                }

                if (remove) {
                    toRemove.add(node)
                } else {
                    cleanChildren(node)
                }
            }
            for (el in toRemove) {
                parent.removeChild(el)
            }
        }

        cleanChildren(root)

        val appNodes = root.getElementsByTagName("application")
        check(appNodes.length > 0) { "Missing <application> in AndroidManifest.xml" }
        val app = appNodes.item(0) as Element

        // Add Firebase deactivation meta-data if not already present.
        val existingMeta = mutableSetOf<String>()
        val metaList = app.getElementsByTagName("meta-data")
        for (i in 0 until metaList.length) {
            val el = metaList.item(i) as Element
            existingMeta.add(el.getAttribute("android:name"))
        }

        for ((metaName, metaValue) in FIREBASE_DEACTIVATE_META) {
            if (metaName !in existingMeta) {
                val metaEl = doc.createElement("meta-data")
                metaEl.setAttribute("android:name", metaName)
                metaEl.setAttribute("android:value", metaValue)
                app.insertBefore(metaEl, app.firstChild)
            }
        }
    }
}

private fun hasActionIn(intentEl: Element, actions: Set<String>): Boolean {
    val list = intentEl.getElementsByTagName("action")
    for (i in 0 until list.length) {
        val el = list.item(i) as Element
        if (el.getAttribute("android:name") in actions) {
            return true
        }
    }
    return false
}

private fun patchMainActivityAndIntegrity() {
    val maClass = mutableClassDefBy(MAIN_ACTIVITY)

    // 1. Locate handler methods dispatched by method-channel string names.
    val targetHandlers = mapOf(
        "getAndroidGsfID" to "replyGsf",
        "getAndroidID" to "replyAid",
        "getAndroidMediaID" to "replyMid",
        "getGoogleID" to "replyGid",
    )
    val resolvedSynth = mutableMapOf<String, String>()
    var adbMethodName: String? = null
    var integrityClassName: String? = null
    var integrityMethodName: String? = null

    for (method in maClass.methods) {
        val impl = method.implementation ?: continue
        val insns = impl.instructions.toList()
        for (i in insns.indices) {
            val s = insns[i].stringRefValue()
            if (s != null && (s in targetHandlers || s == "getEnableADB")) {
                for (j in i + 1..minOf(i + 8, insns.lastIndex)) {
                    val mr = insns[j].methodRef() ?: continue
                    if (mr.definingClass == MAIN_ACTIVITY &&
                        mr.returnType == "V" &&
                        mr.parameterTypes.size == 2 &&
                        mr.parameterTypes[0] == "Lkg/i;" &&
                        mr.parameterTypes[1] == "Lkg/j\$d;"
                    ) {
                        if (s == "getEnableADB") {
                            adbMethodName = mr.name
                        } else {
                            resolvedSynth[mr.name] = targetHandlers.getValue(s)
                        }
                        break
                    }
                }
            }
            val mr = insns[i].methodRef()
            if (mr != null &&
                mr.definingClass == "Lq/f0;" &&
                mr.returnType == "V" &&
                mr.parameterTypes == listOf("Ljava/lang/String;", "Lji/l;", "Lji/l;")
            ) {
                integrityClassName = mr.definingClass
                integrityMethodName = mr.name
            }
        }
    }

    for (method in maClass.methods) {
        val replyMethod = resolvedSynth[method.name]
        if (replyMethod != null) {
            method.addInstructions(
                0,
                """
                    invoke-static {p0, p2}, $SYNTH_FP->$replyMethod(Landroid/content/Context;Ljava/lang/Object;)V
                    return-void
                """
            )
            continue
        }

        if (adbMethodName != null && method.name == adbMethodName && method.parameterTypes.size == 2) {
            method.addInstructions(
                0,
                """
                    sget-object v0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;
                    invoke-interface {p2, v0}, Lkg/j${'$'}d;->success(Ljava/lang/Object;)V
                    return-void
                """
            )
            continue
        }

        // Stub AdvertisingIdClient call inside MainActivity synthetic helper
        val impl = method.implementation ?: continue
        val insns = impl.instructions.toList()
        if (insns.any {
                val mr = it.methodRef()
                mr?.definingClass?.startsWith("Lcom/google/android/gms/ads/identifier/") == true
            }
        ) {
            val qkNew = insns.firstOrNull {
                val mr = it.methodRef()
                mr?.definingClass == "Lq/k;" && mr.name == "<init>"
            }
            if (qkNew != null) {
                method.addInstructions(
                    0,
                    """
                        const-string v0, ""
                        new-instance v1, Lq/k;
                        invoke-direct {v1, p1, v0}, Lq/k;-><init>(Lkg/j${'$'}d;Ljava/lang/String;)V
                        invoke-virtual {p0, v1}, Landroid/app/Activity;->runOnUiThread(Ljava/lang/Runnable;)V
                        return-void
                    """
                )
            } else {
                method.addInstructions(0, "return-void")
            }
            continue
        }

        // Remove leftover Facebook SDK calls inside MainActivity if present.
        if (insns.any {
                val mr = it.methodRef()
                val fr = (it as? ReferenceInstruction)?.reference as? FieldReference
                mr?.definingClass == "Lcom/facebook/j0;" || fr?.definingClass == "Lcom/facebook/j0;"
            }
        ) {
            for (i in insns.indices.reversed()) {
                val mr = insns[i].methodRef()
                if (mr?.definingClass == "Lcom/facebook/j0;") {
                    if (mr.returnType == "Z" && i + 1 < insns.size && insns[i + 1] is OneRegisterInstruction) {
                        val reg = (insns[i + 1] as OneRegisterInstruction).registerA
                        method.replaceInstruction(i, "nop")
                        method.replaceInstruction(i + 1, "const/4 v$reg, 0x0")
                    } else {
                        method.replaceInstruction(i, "nop")
                    }
                }
            }
        }

        // Scrub residual logs/prefs at MainActivity.onCreate
        if (method.name == "onCreate" && method.parameterTypes == listOf("Landroid/os/Bundle;")) {
            method.addInstructions(
                0,
                "invoke-static {p0}, $STARTUP_HELPER->scrubResiduals(Landroid/content/Context;)V"
            )
        }
    }

    check(resolvedSynth.size == 4) { "Expected 4 synthetic ID handlers in MainActivity, found ${resolvedSynth.size}" }
    check(adbMethodName != null) { "Failed to locate getEnableADB handler in MainActivity" }

    // 2. Stub Play Integrity wrapper (Lq/f0;->g)
    if (integrityClassName != null && integrityMethodName != null) {
        val f0Class = mutableClassDefBy(integrityClassName)
        val gMethod = f0Class.methods.firstOrNull {
            it.name == integrityMethodName &&
                it.parameterTypes == listOf("Ljava/lang/String;", "Lji/l;", "Lji/l;")
        }
        if (gMethod != null) {
            gMethod.addInstructions(
                0,
                """
                    new-instance v0, Ljava/lang/Exception;
                    const-string v1, "integrity disabled"
                    invoke-direct {v0, v1}, Ljava/lang/Exception;-><init>(Ljava/lang/String;)V
                    invoke-interface {p3, v0}, Lji/l;->invoke(Ljava/lang/Object;)Ljava/lang/Object;
                    return-void
                """
            )
        }
    }
}

private fun patchThirdPartyTelemetry() {
    // 1. AgeSignals (Luk/o;)
    runCatching {
        val ukClass = mutableClassDefBy("Luk/o;")
        for (method in ukClass.methods) {
            if (method.name in setOf("G", "P", "w") &&
                method.parameterTypes.firstOrNull() == "Lkg/j\$d;" &&
                method.returnType == "V"
            ) {
                method.addInstructions(
                    0,
                    """
                        invoke-static {p1}, $STARTUP_HELPER->replyAgeSignalsDisabled(Ljava/lang/Object;)V
                        return-void
                    """
                )
            }
        }
    }

    // 2. DataTransport DefaultScheduler (Li3/c;)
    runCatching {
        val i3Class = mutableClassDefBy("Li3/c;")
        val schedMethod = i3Class.methods.firstOrNull {
            it.name == "a" &&
                it.parameterTypes == listOf("Lc3/p;", "Lc3/i;", "Lz2/j;")
        }
        schedMethod?.addInstructions(
            0,
            """
                const/4 v0, 0x0
                invoke-interface {p3, v0}, Lz2/j;->a(Ljava/lang/Exception;)V
                return-void
            """
        )
    }

    // 3. DataTransport CctTransportBackend (La3/d;)
    runCatching {
        val a3Class = mutableClassDefBy("La3/d;")
        val sendMethod = a3Class.methods.firstOrNull {
            it.name == "a" &&
                it.parameterTypes == listOf("Ld3/f;") &&
                it.returnType == "Ld3/g;"
        }
        sendMethod?.addInstructions(
            0,
            """
                const-wide/16 v0, 0x0
                invoke-static {v0, v1}, Ld3/g;->e(J)Ld3/g;
                move-result-object v0
                return-object v0
            """
        )
    }

    // 4. FirebaseSessions (Lcom/google/firebase/sessions/m;)
    runCatching {
        val sessClass = mutableClassDefBy("Lcom/google/firebase/sessions/m;")
        val initMethod = sessClass.methods.firstOrNull { it.name == "<init>" }
        val insns = initMethod?.implementation?.instructions?.toList()
        if (initMethod != null && insns != null) {
            val putIdx = insns.indexOfFirst {
                val fr = (it as? ReferenceInstruction)?.reference as? FieldReference
                fr?.definingClass == "Lcom/google/firebase/sessions/m;" && fr.name == "b"
            }
            if (putIdx >= 0) {
                initMethod.addInstructions(putIdx + 1, "return-void")
            }
        }
    }

    // 5. InstallReferrerClientImpl.isPlayStoreCompatible
    runCatching {
        val irClass = mutableClassDefBy("Lcom/android/installreferrer/api/InstallReferrerClientImpl;")
        val compat = irClass.methods.firstOrNull {
            it.name == "isPlayStoreCompatible" && it.returnType == "Z"
        }
        compat?.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """
        )
    }

    // 6. Remove dead ad/analytics/billing/review/pag plugin registrations from GeneratedPluginRegistrant
    val skipPlugins = STUB_PLUGIN_CLASSES.toSet()
    runCatching {
        val gpr = mutableClassDefBy("Lio/flutter/plugins/GeneratedPluginRegistrant;")
        val reg = gpr.methods.firstOrNull { it.name == "registerWith" }
        val insns = reg?.implementation?.instructions?.toList()
        if (reg != null && insns != null) {
            for (i in insns.indices.reversed()) {
                val tr = (insns[i] as? ReferenceInstruction)?.reference as? com.android.tools.smali.dexlib2.iface.reference.TypeReference
                if (tr != null && tr.type in skipPlugins && i + 2 < insns.size) {
                    reg.replaceInstruction(i + 2, "nop")
                    reg.replaceInstruction(i + 1, "nop")
                    reg.replaceInstruction(i, "nop")
                }
            }
        }
    }

    // 6b. Non-Pigeon ad / review / referrer Flutter plugin bridges -> no-op lifecycle methods
    val pluginMethods = setOf(
        "onAttachedToEngine",
        "onDetachedFromEngine",
        "onAttachedToActivity",
        "onDetachedFromActivity",
        "onDetachedFromActivityForConfigChanges",
        "onReattachedToActivityForConfigChanges",
    )
    for (cls in STUB_PLUGIN_CLASSES) {
        runCatching {
            val mut = mutableClassDefBy(cls)
            for (method in mut.methods) {
                if (method.name in pluginMethods && method.returnType == "V") {
                    method.addInstructions(0, "return-void")
                }
            }
        }
    }

    // 7. AppMetrica SDK (keep Pigeon bridge intact so Dart init doesn't throw channel-error)
    runCatching {
        val amClass = mutableClassDefBy("Lio/appmetrica/analytics/AppMetrica;")
        for (method in amClass.methods) {
            if (method.returnType == "V" && method.name in APPMETRICA_VOID_METHODS) {
                method.addInstructions(0, "return-void")
            } else if (method.returnType == "Ljava/lang/String;" &&
                method.name in setOf("getDeviceId", "getUuid")
            ) {
                method.addInstructions(
                    0,
                    """
                        const-string v0, ""
                        return-object v0
                    """
                )
            }
        }
    }

    runCatching {
        val alaClass = mutableClassDefBy("Lio/appmetrica/analytics/AppMetricaLibraryAdapter;")
        for (method in alaClass.methods) {
            if (method.name == "activate" && method.returnType == "V") {
                method.addInstructions(0, "return-void")
            }
        }
    }
}

private fun debloatAssetsAndClasses() {
    // 1. Delete dead ad SDK assets & unused native libs, and stub dead ad PNG/JS resources
    val allEntries = listApkEntries()
    for (entry in allEntries) {
        if (DEAD_ASSET_PREFIXES.any { entry.startsWith(it) }) {
            deleteResource(entry)
            continue
        }
        if (entry.startsWith("res/drawable") || entry.startsWith("res/raw")) {
            val fileName = entry.substringAfterLast('/')
            if (DEAD_AD_RES_PREFIXES.any { fileName.startsWith(it) }) {
                if (fileName.endsWith(".png") && !fileName.endsWith(".9.png")) {
                    resourceFile(entry, copy = false).writeBytes(TINY_PNG_BYTES)
                } else if (fileName.endsWith(".js")) {
                    resourceFile(entry, copy = false).writeBytes(ByteArray(0))
                }
            }
        }
    }

    // 2. Remove dead ad/analytics/media/billing SDK classes while preserving R8-merged helper classes
    val classesToRemove = mutableListOf<String>()
    classDefForEach { classDef ->
        val t = classDef.type
        if (t in R8_KEEP_CLASSES) return@classDefForEach
        if (t == "Lcom/yandex/mobile/ads/flutter/YandexMobileAdsPlugin;") return@classDefForEach
        if (DEAD_CLASS_PREFIXES.any { t.startsWith(it) }) {
            classesToRemove.add(t)
        }
    }
    if (classesToRemove.isNotEmpty()) {
        removeClasses(classesToRemove)
    }
}
