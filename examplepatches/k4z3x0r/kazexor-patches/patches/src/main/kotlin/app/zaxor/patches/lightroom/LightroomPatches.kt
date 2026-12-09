// patches/src/main/kotlin/app/zaxor/patches/lightroom/LightroomPatches.kt
// Kotlin / Morphe Patcher 2.7 / Zero-R8 Strictly Non-Entitlement Non-Root Suite for Lightroom X0R
// Strict Ethics Policy: Creative Cloud Premium/Adobe Login/Cloud Storage bypasses strictly EXCLUDED

package app.zaxor.patches.lightroom

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import org.w3c.dom.Element

private const val PACKAGE_NAME = "com.adobe.lrmobile"
private const val EXTENSION_MPE = "extensions/lightroom.mpe"
private const val SETTINGS_CLASS = "Lapp/zaxor/extension/lightroom/LightroomSettings;"
private const val RUNTIME_CLASS = "Lapp/zaxor/extension/lightroom/LightroomRuntime;"
private const val HOOKS_CLASS = "Lapp/zaxor/extension/lightroom/LightroomHooks;"
private const val SETTINGS_ACTIVITY_NAME = "app.zaxor.extension.lightroom.LightroomSettingsActivity"
private const val SKIP_APP_BOOTSTRAP = false

private val COMPATIBILITY = Compatibility(
    name = "Lightroom Mobile",
    packageName = PACKAGE_NAME,
    targets = listOf(
            AppTarget(version = "12.0.02"),
            AppTarget(version = "11.5.31"),
            AppTarget(version = "6.2.1")
    ),
)

private val VALID_PKG_REGEX = Regex("^[a-zA-Z][a-zA-Z0-9_]*(\\.[a-zA-Z][a-zA-Z0-9_]*)+$")

private val lightroomClonePackageOption = stringOption(
    key = "clonePackageName",
    default = "",
    title = "Clone package name (blank = com.adobe.lrmobile.x0r)",
    description = "Target package ID for side-by-side install alongside stock Lightroom Mobile.",
    required = false,
)

private val lightroomCustomAppNameOption = stringOption(
    key = "customAppName",
    default = "Lightroom X0R",
    title = "Custom app name",
    description = "Launcher display name for the cloned Lightroom X0R installation.",
    required = false,
)

private fun MutableMethod.localRegisterCount(): Int {
    val impl = implementation ?: return 0
    var p = if (AccessFlags.STATIC.isSet(accessFlags)) 0 else 1
    for (t in parameterTypes) p += if (t == "J" || t == "D") 2 else 1
    return (impl.registerCount - p).coerceAtLeast(0)
}

private fun markApplied(featureId: String) {
    val m = mutableClassDefByOrNull(RUNTIME_CLASS)?.methods?.firstOrNull {
        it.name == "onApplicationCreate" && it.implementation != null
    } ?: return
    if (m.localRegisterCount() < 1) return
    m.addInstructions(
        0,
        "const-string v0, \"$featureId\"\ninvoke-static { v0 }, $SETTINGS_CLASS->markApplied(Ljava/lang/String;)V",
    )
}

private fun hookVoidEarlyReturn(method: MutableMethod, guardMethod: String): Boolean {
    if (method.returnType != "V" || method.implementation == null) return false
    if (method.localRegisterCount() < 1) return false
    val orig = method.getInstruction(0)
    method.addInstructionsWithLabels(
        0,
        """
            invoke-static {}, $HOOKS_CLASS->$guardMethod()Z
            move-result v0
            if-eqz v0, :zaxor_lightroom_pass
            return-void
        """.trimIndent(),
        ExternalLabel("zaxor_lightroom_pass", orig),
    )
    return true
}

private fun isProtectedLoaderClass(desc: String): Boolean =
    desc.startsWith("Lcom/pairip/") || desc.startsWith("Lcom/stub/") || desc.startsWith("Lcom/qihoo/")

// 1. Settings menu (Aurora X0R v4.0 Hub)
@Suppress("unused")
val lightroomSettingsMenuPatch = patch(
    name = "Settings menu",
    description = "Integrates the Aurora X0R v4.0 Control Hub (96 global languages + 9 RTL, Theme Studio, Support Center & CrashGuard) into Lightroom Mobile via zaxor-lightroom://settings and floating X0R pill.",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category("Settings")
    extendWith(EXTENSION_MPE)

    execute {
        var appDesc: String? = null
        val launcherActDescs = mutableListOf<String>()
        document("AndroidManifest.xml").use { manifest ->
            val root = manifest.documentElement
            val pkg = root.getAttribute("package").trim().ifEmpty { PACKAGE_NAME }
            val appEl = manifest.getElementsByTagName("application").item(0) as? Element
                ?: throw PatchException("Lightroom Mobile: AndroidManifest.xml missing <application>.")
            val rawApp = appEl.getAttribute("android:name").trim()
            if (rawApp.isNotEmpty()) {
                val fqcn = if (rawApp.startsWith(".")) pkg + rawApp else rawApp
                appDesc = "L${fqcn.replace('.', '/')};"
            }

            val activities = appEl.getElementsByTagName("activity")
            var hasSettingsAct = false
            for (i in 0 until activities.length) {
                val act = activities.item(i) as? Element ?: continue
                val nm = act.getAttribute("android:name").trim()
                if (nm == SETTINGS_ACTIVITY_NAME) hasSettingsAct = true
                val filters = act.getElementsByTagName("intent-filter")
                for (j in 0 until filters.length) {
                    val f = filters.item(j) as? Element ?: continue
                    val actions = f.getElementsByTagName("action")
                    for (k in 0 until actions.length) {
                        val a = actions.item(k) as? Element ?: continue
                        if (a.getAttribute("android:name") == "android.intent.action.MAIN" && nm.isNotEmpty()) {
                            val fq = if (nm.startsWith(".")) pkg + nm else nm
                            launcherActDescs.add("L${fq.replace('.', '/')};")
                        }
                    }
                }
            }

            if (!hasSettingsAct) {
                val settingsAct = manifest.createElement("activity")
                settingsAct.setAttribute("android:name", SETTINGS_ACTIVITY_NAME)
                settingsAct.setAttribute("android:label", "Lightroom X0R")
                settingsAct.setAttribute("android:exported", "true")
                settingsAct.setAttribute("android:theme", "@android:style/Theme.DeviceDefault.NoActionBar")
                settingsAct.setAttribute("android:configChanges", "orientation|screenSize|screenLayout|smallestScreenSize|keyboardHidden|uiMode")
                settingsAct.setAttribute("android:windowSoftInputMode", "adjustResize")
                val filter = manifest.createElement("intent-filter")
                val action = manifest.createElement("action")
                action.setAttribute("android:name", "android.intent.action.VIEW")
                val c1 = manifest.createElement("category")
                c1.setAttribute("android:name", "android.intent.category.DEFAULT")
                val c2 = manifest.createElement("category")
                c2.setAttribute("android:name", "android.intent.category.BROWSABLE")
                val data = manifest.createElement("data")
                data.setAttribute("android:scheme", "zaxor-lightroom")
                data.setAttribute("android:host", "settings")
                filter.appendChild(action); filter.appendChild(c1); filter.appendChild(c2); filter.appendChild(data)
                settingsAct.appendChild(filter)
                appEl.appendChild(settingsAct)
            }
        }

        var hooked = false
        if (!SKIP_APP_BOOTSTRAP) {
            val visited = LinkedHashSet<String>()
            val queue = ArrayDeque<String>()
            (listOfNotNull(appDesc) + listOf("Lcom/adobe/lrmobile/LrMobileApplication;")).distinct().forEach { queue.add(it) }
            while (queue.isNotEmpty() && visited.size < 10) {
                val desc = queue.removeFirst()
                if (!visited.add(desc) || isProtectedLoaderClass(desc)) continue
                if (desc == "Landroid/app/Application;" || desc == "Landroid/content/ContextWrapper;" || desc == "Ljava/lang/Object;") continue
                val cls = mutableClassDefByOrNull(desc) ?: continue
                val onCreate = cls.methods.firstOrNull {
                    it.name == "onCreate" && it.parameterTypes.isEmpty() && it.returnType == "V" && it.implementation != null
                }
                if (onCreate != null) {
                    onCreate.addInstruction(0, "invoke-static/range { p0 .. p0 }, $RUNTIME_CLASS->onApplicationCreate(Landroid/app/Application;)V")
                    hooked = true
                    break
                }
                val sup = cls.superclass
                if (!sup.isNullOrEmpty() && sup !in visited) queue.add(sup)
            }
        }

        if (!hooked) {
            val actCandidates = (listOf("Lcom/adobe/lrmobile/StorageCheckActivity;") + launcherActDescs).distinct()
            for (desc in actCandidates) {
                if (isProtectedLoaderClass(desc)) continue
                val cls = mutableClassDefByOrNull(desc) ?: continue
                val onCreate = cls.methods.firstOrNull {
                    it.name == "onCreate" && it.parameterTypes.size == 1 && it.parameterTypes[0] == "Landroid/os/Bundle;" && it.returnType == "V" && it.implementation != null
                }
                if (onCreate != null) {
                    onCreate.addInstruction(0, "invoke-static/range { p0 .. p0 }, $RUNTIME_CLASS->onActivityCreateBootstrap(Landroid/app/Activity;)V")
                    hooked = true
                    break
                }
            }
        }
        if (!hooked) {
            // Packed builds (e.g. StubApp) still retain standalone zaxor-lightroom://settings Activity entry
            mutableClassDefByOrNull(SETTINGS_CLASS)
                ?: throw PatchException("Lightroom Mobile: Extension classes failed to load.")
        }
    }
}

// 2. Disable Ads & Mediation SDKs
@Suppress("unused")
val lightroomDisableAdsPatch = patch(
    name = "Disable ads & mediation SDKs",
    description = "Strips Advertising ID / Privacy Sandbox permissions and live-toggleably blocks AdMob, AppLovin, and IronSource ad SDK initialization without touching paid entitlements.",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category("Privacy")
    dependsOn(lightroomSettingsMenuPatch)

    execute {
        markApplied("disable_ads_mediation")
        val dropPerms = setOf(
            "com.google.android.gms.permission.AD_ID",
            "android.permission.ACCESS_ADSERVICES_AD_ID",
            "android.permission.ACCESS_ADSERVICES_ATTRIBUTION",
            "android.permission.ACCESS_ADSERVICES_CUSTOM_AUDIENCE",
            "android.permission.ACCESS_ADSERVICES_TOPICS",
            "com.google.android.finsky.permission.BIND_GET_INSTALL_REFERRER_SERVICE",
        )
        document("AndroidManifest.xml").use { doc ->
            val nodes = doc.getElementsByTagName("uses-permission")
            for (i in nodes.length - 1 downTo 0) {
                val el = nodes.item(i) as? Element ?: continue
                if (el.getAttribute("android:name") in dropPerms) el.parentNode?.removeChild(el)
            }
            val app = doc.getElementsByTagName("application").item(0) as? Element ?: return@use
            val providers = app.getElementsByTagName("provider")
            for (i in 0 until providers.length) {
                val prov = providers.item(i) as? Element ?: continue
                if (prov.getAttribute("android:name") == "com.google.android.gms.ads.MobileAdsInitProvider") {
                    prov.setAttribute("android:enabled", "false")
                }
            }
            val props = app.getElementsByTagName("property")
            for (i in props.length - 1 downTo 0) {
                val pr = props.item(i) as? Element ?: continue
                if (pr.getAttribute("android:name") == "android.adservices.AD_SERVICES_CONFIG") pr.parentNode?.removeChild(pr)
            }
        }
        for (clsDesc in listOf(
            "Lcom/google/android/gms/ads/MobileAds;",
            "Lcom/applovin/sdk/AppLovinSdk;",
            "Lcom/ironsource/mediationsdk/IronSource;",
        )) {
            mutableClassDefByOrNull(clsDesc)?.methods?.forEach { m ->
                if (m.returnType == "V" && m.name in setOf("initialize", "initializeSdk", "init", "loadInterstitial", "loadRewardedVideo")) {
                    hookVoidEarlyReturn(m, "isDisableAdsActive")
                }
            }
        }
    }
}

// 3. Disable Analytics & Telemetry
@Suppress("unused")
val lightroomDisableTelemetryPatch = patch(
    name = "Disable analytics & telemetry",
    description = "Disables Firebase Analytics, Crashlytics, Adjust, and AppsFlyer telemetry cleanly via manifest opt-out flags and live-toggleable SDK guards.",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category("Privacy")
    dependsOn(lightroomSettingsMenuPatch)

    execute {
        markApplied("disable_telemetry")
        val metaOverrides = mapOf(
            "firebase_analytics_collection_deactivated" to "true",
            "firebase_analytics_collection_enabled" to "false",
            "google_analytics_adid_collection_enabled" to "false",
            "google_analytics_ssaid_collection_enabled" to "false",
            "firebase_crashlytics_collection_enabled" to "false",
            "firebase_performance_collection_enabled" to "false",
        )
        document("AndroidManifest.xml").use { doc ->
            val app = doc.getElementsByTagName("application").item(0) as? Element ?: return@use
            val metas = app.getElementsByTagName("meta-data")
            val seen = mutableSetOf<String>()
            for (i in 0 until metas.length) {
                val el = metas.item(i) as? Element ?: continue
                val nm = el.getAttribute("android:name")
                val ov = metaOverrides[nm] ?: continue
                el.setAttribute("android:value", ov)
                seen.add(nm)
            }
            for ((k, v) in metaOverrides) {
                if (k !in seen) {
                    val m = doc.createElement("meta-data")
                    m.setAttribute("android:name", k)
                    m.setAttribute("android:value", v)
                    app.appendChild(m)
                }
            }
        }
        for (clsDesc in listOf(
            "Lcom/google/firebase/analytics/FirebaseAnalytics;",
            "Lcom/adjust/sdk/Adjust;",
            "Lcom/appsflyer/AppsFlyerLib;",
        )) {
            mutableClassDefByOrNull(clsDesc)?.methods?.forEach { m ->
                if (m.returnType == "V" && m.name in setOf("logEvent", "setUserProperty", "initSdk", "trackEvent", "start")) {
                    hookVoidEarlyReturn(m, "isDisableTelemetryActive")
                }
            }
        }
    }
}

// Adobe Experience / Marketing Analytics opt-out
@Suppress("unused")
val lightroomDisableAdobeAnalyticsPatch = patch(
    name = "Disable Adobe Experience analytics",
    description = "Live-toggleable guard suppressing Adobe Marketing / Experience analytics dispatches while preserving authentication and photo editing.",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category("Privacy")
    dependsOn(lightroomSettingsMenuPatch)

    execute {
        markApplied("disable_adobe_analytics")
        for (clsDesc in listOf("Lcom/adobe/marketing/mobile/Analytics;", "Lcom/adobe/marketing/mobile/MobileCore;")) {
            mutableClassDefByOrNull(clsDesc)?.methods?.forEach { m ->
                if (m.returnType == "V" && m.name in setOf("sendQueuedHits", "trackAction", "trackState")) {
                    hookVoidEarlyReturn(m, "isDisableAdobeAnalyticsActive")
                }
            }
        }
    }
}

// Clean workspace & promo clutter
@Suppress("unused")
val lightroomCleanPromoClutterPatch = patch(
    name = "Clean workspace & promo clutter",
    description = "Live-toggleable UI filter hiding distracting tutorial and promotional nag cards (Creative Cloud Premium/Adobe Login/Cloud Storage bypasses strictly EXCLUDED).",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category("Interface")
    dependsOn(lightroomSettingsMenuPatch)

    execute { markApplied("clean_promo_clutter") }
}

// Disable Screenshot Detection
@Suppress("unused")
val lightroomDisableScreenshotPatch = patch(
    name = "Disable screenshot detection",
    description = "Removes Android 14/15 DETECT_SCREEN_CAPTURE permissions and live-toggleably guards screen-capture callbacks.",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category("Privacy")
    dependsOn(lightroomSettingsMenuPatch)

    execute {
        markApplied("disable_screenshot_detection")
        val drop = setOf("android.permission.DETECT_SCREEN_CAPTURE", "android.permission.DETECT_SCREEN_RECORDING")
        document("AndroidManifest.xml").use { doc ->
            val nodes = doc.getElementsByTagName("uses-permission")
            for (i in nodes.length - 1 downTo 0) {
                val el = nodes.item(i) as? Element ?: continue
                if (el.getAttribute("android:name") in drop) el.parentNode?.removeChild(el)
            }
        }
        Fingerprint(
            interfaces = listOf("Landroid/app/Activity\$ScreenCaptureCallback;"),
            name = "onScreenCaptured",
            returnType = "V",
            parameters = emptyList(),
        ).matchAllOrNull()?.forEach { match ->
            hookVoidEarlyReturn(match.method, "isDisableScreenshotDetectionActive")
        }
    }
}

// Privacy Recents Shield
@Suppress("unused")
val lightroomPrivacyRecentsPatch = patch(
    name = "Privacy recents shield",
    description = "Adds an opt-in FLAG_SECURE recents shield concealing private media projects in Android Recents.",
    default = false,
) {
    compatibleWith(COMPATIBILITY)
    category("Privacy")
    dependsOn(lightroomSettingsMenuPatch)

    execute { markApplied("privacy_recents_shield") }
}

// Display Comfort & Keep Awake
@Suppress("unused")
val lightroomDisplayComfortPatch = patch(
    name = "OLED dimmer, Keep awake & 120Hz+",
    description = "Adds a warm/neutral OLED dimmer (0–65%), Keep Screen Awake during long exports, and highest display refresh rate selection.",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category("System")
    dependsOn(lightroomSettingsMenuPatch)

    execute { markApplied("display_comfort") }
}

// Floating X0R Pill & CrashGuard
@Suppress("unused")
val lightroomFloatingPillPatch = patch(
    name = "Floating X0R pill & CrashGuard",
    description = "Attaches a draggable non-blocking Aurora X0R control pill and redacted CrashGuard Safe Mode diagnostics.",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category("System")
    dependsOn(lightroomSettingsMenuPatch)

    execute { markApplied("floating_pill_and_diag") }
}

// Clone Package & Custom App Name
@Suppress("unused")
val lightroomClonePackagePatch = patch(
    name = "Clone package & custom app name",
    description = "Rewrites package name, custom permissions, ContentProvider authorities, and launcher label so Lightroom X0R installs side-by-side alongside stock Lightroom Mobile.",
    default = false,
) {
    compatibleWith(COMPATIBILITY)
    category("System")
    dependsOn(lightroomSettingsMenuPatch)
    lightroomClonePackageOption()
    lightroomCustomAppNameOption()

    execute {
        markApplied("clone_package_branding")
        document("AndroidManifest.xml").use { manifest ->
            val root = manifest.documentElement
            val origPkg = root.getAttribute("package").trim()
            if (origPkg.isEmpty()) throw PatchException("Lightroom Mobile: AndroidManifest.xml missing package attribute.")
            val requested = lightroomClonePackageOption.value?.trim().orEmpty()
            val newPkg = if (requested.isNotEmpty()) requested else "$origPkg.x0r"
            if (!VALID_PKG_REGEX.matches(newPkg)) throw PatchException("Lightroom Mobile: Invalid clone package '$newPkg'.")

            if (newPkg != origPkg) {
                root.setAttribute("package", newPkg)
                for (attr in listOf("android:isolatedSplits", "android:requiredSplitTypes", "android:splitTypes", "android:isSplitRequired")) root.removeAttribute(attr)
                for (tag in listOf("permission", "uses-permission", "uses-permission-sdk-23")) {
                    val nodes = manifest.getElementsByTagName(tag)
                    for (i in 0 until nodes.length) {
                        val el = nodes.item(i) as? Element ?: continue
                        val nm = el.getAttribute("android:name")
                        if (nm.startsWith("$origPkg.")) el.setAttribute("android:name", newPkg + nm.removePrefix(origPkg))
                    }
                }
                val providers = manifest.getElementsByTagName("provider")
                for (i in 0 until providers.length) {
                    val prov = providers.item(i) as? Element ?: continue
                    val auth = prov.getAttribute("android:authorities")
                    if (auth.contains(origPkg)) prov.setAttribute("android:authorities", auth.replace(origPkg, newPkg))
                    for (pAttr in listOf("android:permission", "android:readPermission", "android:writePermission")) {
                        val pv = prov.getAttribute(pAttr)
                        if (pv.startsWith("$origPkg.")) prov.setAttribute(pAttr, newPkg + pv.removePrefix(origPkg))
                    }
                }
                for (tag in listOf("activity", "activity-alias", "service", "receiver")) {
                    val nodes = manifest.getElementsByTagName(tag)
                    for (i in 0 until nodes.length) {
                        val el = nodes.item(i) as? Element ?: continue
                        val nm = el.getAttribute("android:name")
                        if (nm.startsWith(".")) el.setAttribute("android:name", origPkg + nm)
                        val ta = el.getAttribute("android:targetActivity")
                        if (ta.startsWith(".")) el.setAttribute("android:targetActivity", origPkg + ta)
                        val perm = el.getAttribute("android:permission")
                        if (perm.startsWith("$origPkg.")) el.setAttribute("android:permission", newPkg + perm.removePrefix(origPkg))
                    }
                }
                for (tag in listOf("category", "action")) {
                    val nodes = manifest.getElementsByTagName(tag)
                    for (i in 0 until nodes.length) {
                        val el = nodes.item(i) as? Element ?: continue
                        val nm = el.getAttribute("android:name")
                        if (nm == origPkg) el.setAttribute("android:name", newPkg)
                        else if (nm.startsWith("$origPkg.")) el.setAttribute("android:name", newPkg + nm.removePrefix(origPkg))
                    }
                }
            }
            val label = lightroomCustomAppNameOption.value?.trim().orEmpty()
            val app = manifest.getElementsByTagName("application").item(0) as? Element
            if (app != null && label.isNotEmpty()) app.setAttribute("android:label", label)
        }
    }
}
