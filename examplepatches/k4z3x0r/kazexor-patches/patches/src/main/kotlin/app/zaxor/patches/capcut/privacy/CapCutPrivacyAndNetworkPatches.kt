// patches/src/main/kotlin/app/zaxor/patches/capcut/privacy/CapCutPrivacyAndNetworkPatches.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / 10 Privacy, Network & Anti-Clutter Patches (6 Eligible Upstream + 4 Original)

package app.zaxor.patches.capcut.privacy

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.capcut.settings.capcutSettingsMenuPatch
import app.zaxor.patches.capcut.shared.CapCutConstants.CATEGORY_PRIVACY
import app.zaxor.patches.capcut.shared.CapCutConstants.COMPATIBILITY_CAPCUT
import app.zaxor.patches.capcut.shared.CapCutConstants.EXTENSION_FILE
import app.zaxor.patches.capcut.shared.CapCutConstants.EXTENSION_PREFIX
import app.zaxor.patches.capcut.shared.CapCutConstants.HOOKS_CLASS
import app.zaxor.patches.capcut.shared.CapCutConstants.PRIVACY_BRIDGE_CLASS
import app.zaxor.patches.capcut.shared.CapCutFeatureId
import app.zaxor.patches.capcut.shared.capcutEl
import app.zaxor.patches.capcut.shared.capcutIntLiteral
import app.zaxor.patches.capcut.shared.capcutInvokeArgs
import app.zaxor.patches.capcut.shared.capcutLocalRegisterCount
import app.zaxor.patches.capcut.shared.capcutMethodRef
import app.zaxor.patches.capcut.shared.capcutStringRef
import app.zaxor.patches.capcut.shared.ensureCapCutClipboardWrapped
import app.zaxor.patches.capcut.shared.hookCapCutEarlyReturnFalse
import app.zaxor.patches.capcut.shared.hookCapCutEarlyReturnVoid
import app.zaxor.patches.capcut.shared.isPatchableBytecode
import app.zaxor.patches.capcut.shared.markCapCutFeatureApplied
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import org.w3c.dom.Element

private fun isSafeTelemetryVoid(m: Method): Boolean {
    if (!m.isPatchableBytecode()) return false
    if (m.name == "<init>" || m.name == "<clinit>" || m.returnType != "V") return false
    val params = m.parameterTypes.map(CharSequence::toString)
    if (params.any { p ->
            p.contains("Callback", true) || p.contains("Listener", true) ||
                p.contains("Continuation", true) || p.contains("Observer", true) || p.contains("Handler", true)
        }
    ) return false
    if (m.name in setOf(
            "onCreate", "onStart", "onResume", "onPause", "onStop", "onDestroy",
            "onReceive", "onBind", "onStartCommand", "attachBaseContext",
        )
    ) return false
    return true
}

// ---------------------------------------------------------------------------
// 1. Block Telemetry & Trackers (Chiggi-refined safe boundaries + runtime-toggleable)
// ---------------------------------------------------------------------------
@Suppress("unused")
val capcutBlockTelemetryTrackersPatch = patch(
    name = "Block telemetry & trackers",
    description = "Strips ad/attribution permissions, disables ad/tracking components (strictly preserving TicketGuardProvider, BDInstallProvider, push & widgets), and runtime-toggleably neutralizes AppMeasurement, AppsFlyer, AppLog, APM/Slardar, Reporter, TempStatics, Gecko, Pitaya (onEvent only), BDTuring, and UserGrowth (GPL-3.0 upstream credit: durgesh0505/chiggi_morphe_patches & kveld9/kveld-extra-morphe-patches).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CAPCUT)
    category(CATEGORY_PRIVACY)
    dependsOn(capcutSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markCapCutFeatureApplied(CapCutFeatureId.BLOCK_TELEMETRY_TRACKERS)

        // Manifest opt-out (preserving TicketGuardProvider, BDInstallProvider, push & widgets per Chiggi stability fix)
        val blockedPerms = setOf(
            "com.google.android.gms.permission.AD_ID",
            "android.permission.ACCESS_ADSERVICES_ATTRIBUTION",
            "android.permission.ACCESS_ADSERVICES_AD_ID",
            "android.permission.ACCESS_ADSERVICES_TOPICS",
            "com.google.android.finsky.permission.BIND_GET_INSTALL_REFERRER_SERVICE",
            "com.applovin.array.apphub.permission.BIND_APPHUB_SERVICE",
        )
        val blockedComps = setOf(
            "com.applovin.sdk.AppLovinInitProvider",
            "com.google.android.gms.ads.MobileAdsInitProvider",
            "com.facebook.internal.FacebookInitProvider",
            "com.vungle.ads.VungleProvider",
            "com.bytedance.apm.battery.dao.MonitorContentProvider",
            "com.facebook.ads.AudienceNetworkContentProvider",
            "com.google.android.gms.measurement.AppMeasurementService",
            "com.google.android.gms.measurement.AppMeasurementJobService",
            "com.google.android.datatransport.runtime.scheduling.jobscheduling.JobInfoSchedulerService",
            "com.applovin.impl.adview.activity.FullscreenAdService",
            "com.ss.android.message.log.LogService",
            "com.bytedance.memory.upload.MemoryUploadService",
            "com.google.android.gms.ads.AdService",
            "com.google.android.gms.measurement.AppMeasurementReceiver",
            "com.appsflyer.SingleInstallBroadcastReceiver",
            "com.bytedance.applog.collector.Collector",
        )
        val optOutMeta = listOf(
            "firebase_analytics_collection_enabled" to "false",
            "firebase_analytics_collection_deactivated" to "true",
            "firebase_crashlytics_collection_enabled" to "false",
            "firebase_performance_collection_enabled" to "false",
            "firebase_sessions_enabled" to "false",
            "google_analytics_adid_collection_enabled" to "false",
            "google_analytics_default_allow_ad_personalization_signals" to "false",
        )

        document("AndroidManifest.xml").use { manifest ->
            val root = manifest.documentElement
            val usesPerms = root.getElementsByTagName("uses-permission")
            for (i in (usesPerms.length - 1) downTo 0) {
                val el = usesPerms.item(i) as? Element ?: continue
                if (el.getAttribute("android:name") in blockedPerms) {
                    el.parentNode?.removeChild(el)
                }
            }
            val app = root.getElementsByTagName("application").item(0) as? Element
            if (app != null) {
                for (tag in listOf("provider", "service", "receiver", "activity")) {
                    val nodes = app.getElementsByTagName(tag)
                    for (i in 0 until nodes.length) {
                        val el = nodes.item(i) as? Element ?: continue
                        val name = el.getAttribute("android:name")
                        if (name in blockedComps ||
                            (tag == "activity" && (name.contains("AppLovinFullscreen", true) || name.contains("VungleActivity", true)))
                        ) {
                            el.setAttribute("android:enabled", "false")
                        }
                    }
                }
                val existingMeta = mutableMapOf<String, Element>()
                val metas = app.getElementsByTagName("meta-data")
                for (i in 0 until metas.length) {
                    val el = metas.item(i) as? Element ?: continue
                    val n = el.getAttribute("android:name")
                    if (n.isNotEmpty()) existingMeta[n] = el
                }
                for ((k, v) in optOutMeta) {
                    val existing = existingMeta[k]
                    if (existing != null) {
                        existing.setAttribute("android:value", v)
                    } else {
                        app.appendChild(manifest.capcutEl("meta-data", "android:name" to k, "android:value" to v))
                    }
                }
            }
        }

        // Bytecode runtime-toggleable neutralization
        var hooked = 0
        val simpleClasses = listOf(
            "Lcom/vega/launcher/report/AppsFlyerAnalytics;",
            "Lcom/bytedance/apm/ApmAgent;",
            "Lcom/bytedance/apm6/commonevent/CommonEventDeliverer;",
            "Lcom/bytedance/apm6/consumer/slardar/LogReporter;",
            "Lcom/vega/report/ReportManagerWrapper;",
            "Lcom/vega/report/Reporter;",
            "Lcom/bytedance/geckox/statistic/UploadStatistic;",
            "Lcom/bytedance/pitaya/api/PitayaApplogProxy;",
            "Lcom/bytedance/bdturing/EventReport;",
            "Lcom/bytedance/bdturing/EventClient;",
            "Lcom/bytedance/ug/cloud/HttpEventUploader;",
        )

        classDefByOrNull("Lcom/google/android/gms/measurement/AppMeasurement;")?.let { def ->
            val mut = mutableClassDefBy(def.type)
            mut.methods.firstOrNull {
                it.name == "logEventInternal" && it.returnType == "V" && it.isPatchableBytecode()
            }?.let { if (hookCapCutEarlyReturnVoid(it, "shouldBlockTelemetry")) hooked++ }
        }

        classDefByOrNull("Lcom/bytedance/applog/AppLogInstance;")?.let { def ->
            val mut = mutableClassDefBy(def.type)
            for (m in mut.methods) {
                if ((m.name.startsWith("onEvent") || m.name.contains("event", true)) && isSafeTelemetryVoid(m)) {
                    if (hookCapCutEarlyReturnVoid(m, "shouldBlockTelemetry")) hooked++
                }
            }
        }

        // Narrow CepEngineManager to onEvent ONLY (Chiggi stability fix — avoids breaking cloud/AI!)
        classDefByOrNull("Lcom/bytedance/pitaya/cep_engine/CepEngineManager;")?.let { def ->
            val mut = mutableClassDefBy(def.type)
            for (m in mut.methods) {
                if (m.name.startsWith("onEvent") && isSafeTelemetryVoid(m)) {
                    if (hookCapCutEarlyReturnVoid(m, "shouldBlockTelemetry")) hooked++
                }
            }
        }

        for (clsType in simpleClasses) {
            val def = classDefByOrNull(clsType) ?: continue
            val mut = mutableClassDefBy(def.type)
            for (m in mut.methods) {
                if (isSafeTelemetryVoid(m)) {
                    if (hookCapCutEarlyReturnVoid(m, "shouldBlockTelemetry")) hooked++
                }
            }
        }

        // TempStaticsNetInterceptor passthrough when telemetry block active
        classDefByOrNull("Lcom/vega/launcher/network/interceptors/TempStaticsNetInterceptor;")?.let { def ->
            val mut = mutableClassDefBy(def.type)
            mut.methods.firstOrNull {
                it.name == "intercept" && it.returnType == "Lcom/bytedance/retrofit2/SsResponse;" &&
                    it.parameterTypes.map(CharSequence::toString) == listOf("Lcom/bytedance/retrofit2/intercept/Interceptor\$Chain;") &&
                    it.isPatchableBytecode() && it.capcutLocalRegisterCount() >= 2
            }?.let { m ->
                val orig = m.getInstruction(0)
                m.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static {}, $HOOKS_CLASS->shouldBlockTelemetry()Z
                        move-result v0
                        if-eqz v0, :capcut_allow_temp_statics
                        move-object/from16 v1, p1
                        invoke-interface { v1 }, Lcom/bytedance/retrofit2/intercept/Interceptor${'$'}Chain;->request()Lcom/bytedance/retrofit2/client/Request;
                        move-result-object v0
                        invoke-interface { v1, v0 }, Lcom/bytedance/retrofit2/intercept/Interceptor${'$'}Chain;->proceed(Lcom/bytedance/retrofit2/client/Request;)Lcom/bytedance/retrofit2/SsResponse;
                        move-result-object v0
                        return-object v0
                    """.trimIndent(),
                    ExternalLabel("capcut_allow_temp_statics", orig),
                )
                hooked++
            }
        }

        if (hooked == 0) {
            throw PatchException("CapCut: Telemetry blocker matched 0 target dispatchers.")
        }
    }
}

// ---------------------------------------------------------------------------
// 2. Allow Functional Network Hosts (Chiggi Helios HTTP 410 fix — dynamic signature!)
// ---------------------------------------------------------------------------
@Suppress("unused")
val capcutAllowFunctionalHostsPatch = patch(
    name = "Allow functional network hosts",
    description = "Allowlists official capcutapi.com, ibyteimg.com, and tiktokcdn-us.com domains inside Helios ValidDomainManager to prevent false HTTP 410 drops (GPL-3.0 upstream credit: durgesh0505/chiggi_morphe_patches).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CAPCUT)
    category(CATEGORY_PRIVACY)
    dependsOn(capcutSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markCapCutFeatureApplied(CapCutFeatureId.ALLOW_FUNCTIONAL_HOSTS)
        val vdm = classDefByOrNull("Lcom/bytedance/helios/network/pipeline/ValidDomainManager;")
            ?: throw PatchException("CapCut: ValidDomainManager not found in DEX.")
        val mut = mutableClassDefBy(vdm.type)
        // Hook ONLY exact ValidDomainManager allowlist-check overloads: a(String, Set)Z and cached d(String, Map, Set)Z
        val checkMethods = mut.methods.filter { m ->
            val params = m.parameterTypes.map(CharSequence::toString)
            m.returnType == "Z" &&
                m.isPatchableBytecode() &&
                m.capcutLocalRegisterCount() >= 1 &&
                (params == listOf("Ljava/lang/String;", "Ljava/util/Set;") ||
                    params == listOf("Ljava/lang/String;", "Ljava/util/Map;", "Ljava/util/Set;"))
        }
        if (checkMethods.isEmpty()) {
            throw PatchException("CapCut: Could not locate ValidDomainManager (String, Set)Z or (String, Map, Set)Z methods.")
        }
        for (checkMethod in checkMethods) {
            val hostReg = if (AccessFlags.STATIC.isSet(checkMethod.accessFlags)) "p0" else "p1"
            val orig = checkMethod.getInstruction(0)
            checkMethod.addInstructionsWithLabels(
                0,
                """
                    invoke-static/range { $hostReg .. $hostReg }, $HOOKS_CLASS->shouldAllowFunctionalHost(Ljava/lang/String;)Z
                    move-result v0
                    if-eqz v0, :capcut_helios_continue
                    const/4 v0, 0x1
                    return v0
                """.trimIndent(),
                ExternalLabel("capcut_helios_continue", orig),
            )
        }
    }
}

// ---------------------------------------------------------------------------
// 3. Use Alternate API Endpoints (v2-boot) — Kveld9 / Chiggi (Opt-In OFF)
// ---------------------------------------------------------------------------
private val FUNCTIONAL_HOST_PAIRS = listOf(
    "editor-api.capcutapi.com" to "editor-api-v2-boot.capcutapi.com",
    "feed-api.capcutapi.com" to "feed-api-v2-boot.capcutapi.com",
    "commerce-api.capcutapi.com" to "commerce-api-v2-boot.capcutapi.com",
    "passport-api.capcutapi.com" to "passport-api-v2-boot.capcutapi.com",
)
private val EXCLUDED_TELEMETRY_SUBSTRS = listOf(
    "mon.capcutapi.com", "tt-gecko-sg.capcutapi.com", "i.isnssdk.com",
    "log.byteoversea.com", "i.byteoversea.com", "pitaya.tiktokv.com",
)

private fun escapeCapCutSmali(s: String): String =
    s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n").replace("\r", "\\r")

@Suppress("unused")
val capcutUseAlternateApiEndpointsPatch = patch(
    name = "Use alternate API endpoints (v2-boot)",
    description = "Routes CapCut's 4 official functional hosts (editor/feed/commerce/passport-api.capcutapi.com) to -v2-boot.capcutapi.com for congested networks while excluding all telemetry hosts (GPL-3.0 upstream credit: kveld9/kveld-extra-morphe-patches & durgesh0505/chiggi_morphe_patches).",
    default = false,
) {
    compatibleWith(COMPATIBILITY_CAPCUT)
    category(CATEGORY_PRIVACY)
    dependsOn(capcutSettingsMenuPatch, capcutAllowFunctionalHostsPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markCapCutFeatureApplied(CapCutFeatureId.USE_ALTERNATE_API_ENDPOINTS)
        val targetClasses = mutableListOf<String>()
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX) || cls.type.startsWith("Lapp/zaxor/aurora/")) return@classDefForEach
            val hit = cls.methods.any { m ->
                m.isPatchableBytecode() && m.implementation?.instructions?.any { insn ->
                    val s = insn.capcutStringRef() ?: return@any false
                    EXCLUDED_TELEMETRY_SUBSTRS.none { s.contains(it) } &&
                        FUNCTIONAL_HOST_PAIRS.any { (oldH, _) -> s.contains(oldH) }
                } == true
            }
            if (hit) targetClasses += cls.type
        }
        var rewritten = 0
        for (clsType in targetClasses) {
            val mut = mutableClassDefBy(clsType)
            for (m in mut.methods) {
                if (!m.isPatchableBytecode()) continue
                val insns = m.implementation?.instructions?.toList() ?: continue
                for (i in insns.indices.reversed()) {
                    val insn = insns[i]
                    val origStr = insn.capcutStringRef() ?: continue
                    if (EXCLUDED_TELEMETRY_SUBSTRS.any { origStr.contains(it) }) continue
                    val match = FUNCTIONAL_HOST_PAIRS.firstOrNull { (oldH, _) -> origStr.contains(oldH) } ?: continue
                    val reg = (insn as? OneRegisterInstruction)?.registerA ?: continue
                    if (reg > 255) continue
                    val updated = origStr.replace(match.first, match.second)
                    m.addInstructions(i + 1, "const-string v$reg, \"${escapeCapCutSmali(updated)}\"")
                    rewritten++
                }
            }
        }
        if (rewritten == 0) {
            throw PatchException("CapCut: Could not locate any functional capcutapi.com const-string hosts.")
        }
    }
}

// ---------------------------------------------------------------------------
// 4. VPN & Proxy Compatibility (Kveld9 / Chiggi — dynamic hasTransport(4), zero hardcoded R8 name!)
// ---------------------------------------------------------------------------
@Suppress("unused")
val capcutVpnProxyCompatibilityPatch = patch(
    name = "VPN & proxy compatibility",
    description = "Suppresses false VPN and HTTP proxy warnings (isWifiProxy, checkIsVpnOn, and NetworkCapabilities VPN probe) while leaving real network routing intact (GPL-3.0 upstream credit: kveld9/kveld-extra-morphe-patches & durgesh0505/chiggi_morphe_patches).",
    default = false,
) {
    compatibleWith(COMPATIBILITY_CAPCUT)
    category(CATEGORY_PRIVACY)
    dependsOn(capcutSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markCapCutFeatureApplied(CapCutFeatureId.VPN_PROXY_COMPATIBILITY)
        var hooked = 0

        classDefByOrNull("Lcom/bytedance/common/utility/DeviceUtils;")?.let { def ->
            val mut = mutableClassDefBy(def.type)
            mut.methods.firstOrNull {
                it.name == "isWifiProxy" && it.returnType == "Z" && it.isPatchableBytecode()
            }?.let { if (hookCapCutEarlyReturnFalse(it, "shouldHideVpnProxy")) hooked++ }
        }

        classDefByOrNull("Lcom/ttnet/org/chromium/net/AndroidNetworkLibrary;")?.let { def ->
            val mut = mutableClassDefBy(def.type)
            mut.methods.firstOrNull {
                it.name == "checkIsVpnOn" && it.returnType == "Z" && it.isPatchableBytecode()
            }?.let { if (hookCapCutEarlyReturnFalse(it, "shouldHideVpnProxy")) hooked++ }
        }

        // Dynamic structural lookup in NetworkUtils for TRANSPORT_VPN (4) probe (no hardcoded "g"!)
        classDefByOrNull("Lcom/vega/infrastructure/util/NetworkUtils;")?.let { def ->
            val mut = mutableClassDefBy(def.type)
            mut.methods.firstOrNull { m ->
                m.returnType == "Z" && m.parameterTypes.isEmpty() && m.isPatchableBytecode() &&
                    m.implementation?.instructions?.any { insn ->
                        insn.capcutMethodRef()?.name == "hasTransport"
                    } == true &&
                    m.implementation?.instructions?.any { insn -> insn.capcutIntLiteral() == 4 } == true
            }?.let { if (hookCapCutEarlyReturnFalse(it, "shouldHideVpnProxy")) hooked++ }
        }

        if (hooked == 0) {
            throw PatchException("CapCut: Could not locate VPN/proxy detection probes.")
        }
    }
}

// ---------------------------------------------------------------------------
// 5. Suppress Cold-Start & Export Login Nags (Chiggi — preserves real sign-in flows!)
// ---------------------------------------------------------------------------
@Suppress("unused")
val capcutSuppressLoginNagsPatch = patch(
    name = "Suppress cold-start & export login nags",
    description = "Suppresses repetitive cold-start and post-export login nag prompts while keeping real account login and authentication 100% functional (GPL-3.0 upstream credit: durgesh0505/chiggi_morphe_patches).",
    default = false,
) {
    compatibleWith(COMPATIBILITY_CAPCUT)
    category(CATEGORY_PRIVACY)
    dependsOn(capcutSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markCapCutFeatureApplied(CapCutFeatureId.SUPPRESS_LOGIN_NAGS)
        var hooked = 0
        classDefForEach { cls ->
            if (cls.type.endsWith("/ExportLoginRewardManager;") || cls.type.endsWith("/ColdStartLoginHelper;")) {
                val mut = mutableClassDefBy(cls.type)
                for (m in mut.methods) {
                    if (m.returnType == "Z" && m.parameterTypes.isEmpty() && m.isPatchableBytecode()) {
                        if (hookCapCutEarlyReturnFalse(m, "shouldSuppressLoginNags")) hooked++
                    }
                }
            }
        }
        if (hooked == 0) {
            throw PatchException("CapCut: Could not locate login prompt gate methods.")
        }
    }
}

// ---------------------------------------------------------------------------
// 6. Hide Startup Splash Ads (Clean-Room Non-Reward Splash Ad Gate ONLY — zero rewarded-ad spoofing!)
// ---------------------------------------------------------------------------
@Suppress("unused")
val capcutHideStartupSplashAdsPatch = patch(
    name = "Hide startup splash ads",
    description = "Skips non-reward hot-start splash ad screen while strictly preserving all rewarded-ad callbacks, paid tiers, and licensing.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_CAPCUT)
    category(CATEGORY_PRIVACY)
    dependsOn(capcutSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markCapCutFeatureApplied(CapCutFeatureId.HIDE_STARTUP_SPLASH_ADS)
        var hooked = 0
        classDefForEach { cls ->
            if (cls.type.endsWith("/HotStartSplashAdActivity;")) {
                val mut = mutableClassDefBy(cls.type)
                val onCreate = mut.methods.firstOrNull {
                    it.name == "onCreate" &&
                        it.parameterTypes.map(CharSequence::toString) == listOf("Landroid/os/Bundle;") &&
                        it.returnType == "V" &&
                        it.isPatchableBytecode() &&
                        it.capcutLocalRegisterCount() >= 1
                }
                if (onCreate != null) {
                    val insns = onCreate.implementation!!.instructions.toList()
                    val superOwner = insns.firstOrNull {
                        it.opcode == Opcode.INVOKE_SUPER && it.capcutMethodRef()?.name == "onCreate"
                    }?.capcutMethodRef()?.definingClass ?: mut.superclass ?: "Landroid/app/Activity;"
                    val targetInsn = onCreate.getInstruction(0)
                    onCreate.addInstructionsWithLabels(
                        0,
                        """
                            invoke-static {}, $HOOKS_CLASS->shouldHideStartupSplashAds()Z
                            move-result v0
                            if-eqz v0, :capcut_show_splash
                            invoke-super/range { p0 .. p1 }, $superOwner->onCreate(Landroid/os/Bundle;)V
                            invoke-virtual/range { p0 .. p0 }, Landroid/app/Activity;->finish()V
                            return-void
                        """.trimIndent(),
                        ExternalLabel("capcut_show_splash", targetInsn),
                    )
                    hooked++
                }
            }
        }
        if (hooked == 0) {
            throw PatchException("CapCut: Could not locate HotStartSplashAdActivity.onCreate(Bundle)V.")
        }
    }
}

// ---------------------------------------------------------------------------
// 7. Sanitize Shared & Copied Links (Original — Zero-scratch Intent & Clipboard call-site wrappers)
// ---------------------------------------------------------------------------
@Suppress("unused")
val capcutSanitizeSharedLinksPatch = patch(
    name = "Sanitize shared & copied links",
    description = "Strips tracking parameters (utm_*, fbclid, tt_from, share_app_id, u_code, sec_uid) from shared intents and clipboard links.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CAPCUT)
    category(CATEGORY_PRIVACY)
    dependsOn(capcutSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markCapCutFeatureApplied(CapCutFeatureId.SANITIZE_SHARED_LINKS)
        val targets = mutableListOf<String>()
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX) || cls.type.startsWith("Lapp/zaxor/aurora/")) return@classDefForEach
            val hit = cls.methods.any { m ->
                m.isPatchableBytecode() && m.implementation?.instructions?.any { insn ->
                    if (insn.opcode != Opcode.INVOKE_VIRTUAL && insn.opcode != Opcode.INVOKE_VIRTUAL_RANGE) return@any false
                    val r = insn.capcutMethodRef() ?: return@any false
                    r.definingClass == "Landroid/content/Intent;" && r.name == "putExtra" &&
                        r.returnType == "Landroid/content/Intent;" &&
                        r.parameterTypes.map(CharSequence::toString).let {
                            it == listOf("Ljava/lang/String;", "Ljava/lang/String;") ||
                                it == listOf("Ljava/lang/String;", "Ljava/lang/CharSequence;")
                        }
                } == true
            }
            if (hit) targets += cls.type
        }
        var replaced = 0
        for (clsType in targets) {
            val mut = mutableClassDefBy(clsType)
            for (m in mut.methods) {
                if (!m.isPatchableBytecode()) continue
                val insns = m.implementation?.instructions?.toList() ?: continue
                for (i in insns.indices.reversed()) {
                    val insn = insns[i]
                    if (insn.opcode != Opcode.INVOKE_VIRTUAL && insn.opcode != Opcode.INVOKE_VIRTUAL_RANGE) continue
                    val r = insn.capcutMethodRef() ?: continue
                    val args = capcutInvokeArgs(insn) ?: continue
                    val inv = if (insn is RegisterRangeInstruction) "invoke-static/range" else "invoke-static"
                    val params = r.parameterTypes.map(CharSequence::toString)
                    val call = when {
                        r.definingClass == "Landroid/content/Intent;" && r.name == "putExtra" &&
                            params == listOf("Ljava/lang/String;", "Ljava/lang/String;") ->
                            "$inv $args, $PRIVACY_BRIDGE_CLASS->putExtraString(Landroid/content/Intent;Ljava/lang/String;Ljava/lang/String;)Landroid/content/Intent;"
                        r.definingClass == "Landroid/content/Intent;" && r.name == "putExtra" &&
                            params == listOf("Ljava/lang/String;", "Ljava/lang/CharSequence;") ->
                            "$inv $args, $PRIVACY_BRIDGE_CLASS->putExtraCharSequence(Landroid/content/Intent;Ljava/lang/String;Ljava/lang/CharSequence;)Landroid/content/Intent;"
                        else -> null
                    }
                    if (call != null) {
                        m.replaceInstruction(i, call)
                        replaced++
                    }
                }
            }
        }
        replaced += ensureCapCutClipboardWrapped()
        if (replaced == 0) {
            throw PatchException("CapCut: Could not locate Intent.putExtra or ClipboardManager.setPrimaryClip call sites.")
        }
    }
}

// ---------------------------------------------------------------------------
// 8 & 9. Biometric App Lock + Privacy Recents Shield
// ---------------------------------------------------------------------------
@Suppress("unused")
val capcutBiometricAppLockPatch = patch(
    name = "Biometric & PBKDF2 PIN App Lock",
    description = "Protects private CapCut drafts with Android BiometricPrompt + salted 100k PBKDF2-HMAC-SHA256 PIN and exponential lockout.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_CAPCUT)
    category(CATEGORY_PRIVACY)
    dependsOn(capcutSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markCapCutFeatureApplied(CapCutFeatureId.BIOMETRIC_APP_LOCK) }
}

@Suppress("unused")
val capcutPrivacyRecentsShieldPatch = patch(
    name = "Privacy Recents shield (FLAG_SECURE)",
    description = "Applies per-window FLAG_SECURE to hide unreleased video edits in Android Recents and prevent unauthorized screenshots.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_CAPCUT)
    category(CATEGORY_PRIVACY)
    dependsOn(capcutSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markCapCutFeatureApplied(CapCutFeatureId.PRIVACY_RECENTS_SHIELD) }
}

@Suppress("unused")
val capcutStrictPrivacyClipboardPatch = patch(
    name = "Sensitive clipboard flag & auto-clear",
    description = "Marks sensitive clipboard exports with Android 13+ EXTRA_IS_SENSITIVE and schedules identity-checked 60-second clipboard auto-clear so system overlays never expose settings backups or private links.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_CAPCUT)
    category(CATEGORY_PRIVACY)
    dependsOn(capcutSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markCapCutFeatureApplied(CapCutFeatureId.STRICT_PRIVACY_CLIPBOARD)
        ensureCapCutClipboardWrapped()
    }
}
