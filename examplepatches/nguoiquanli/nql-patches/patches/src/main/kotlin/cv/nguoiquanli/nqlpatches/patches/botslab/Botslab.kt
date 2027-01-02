// SPDX-License-Identifier: GPL-3.0-only
package cv.nguoiquanli.nqlpatches.patches.botslab

import app.morphe.patcher.patch.*
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import org.w3c.dom.Element

private val botslab = Compatibility(
    targets = listOf(AppTarget(version = "3.0.0")),
    name = "Botslab", packageName = "com.visualworld.cloudsmart",
    apkFileType = ApkFileType.XAPK, appIconColor = 0x247AFF,
    signatures = setOf("5b00565aef2c2eda7698488bb8f81db8fc7a8f9e85b604bbe9464f9574a64019"),
)

private const val EXT = "Lcv/nguoiquanli/nqlpatches/extension/botslab/Settings;"
private const val ASSETS = "assets/nql_botslab/"
private val runtime = bytecodePatch { extendWith("extensions/extension.mpe") }

private fun MutableMethod.canGuard(): Boolean {
    val args = parameterTypes.sumOf { if (it.toString() in setOf("J", "D")) 2L else 1L }.toInt()
    return (implementation?.registerCount ?: 0) > args + (if (accessFlags and 8 == 0) 1 else 0)
}

private fun guard(methods: List<MutableMethod>, key: String, stop: String) {
    if (methods.isEmpty()) return
    if (!methods.all { it.canGuard() }) {
        println("Botslab $key skipped: no safe local register")
        return
    }
    methods.forEach { method ->
        method.addInstructionsWithLabels(0, """
            const-string v0, "$key"
            invoke-static {v0}, $EXT->enabled(Ljava/lang/String;)Z
            move-result v0
            if-eqz v0, :original
            $stop
        """, ExternalLabel("original", method.getInstruction(0)))
    }
    resourceFile(ASSETS + key).writeText("gate")
}

val sdkAds = bytecodePatch(
    name = "Hide Botslab inline and interstitial ads",
    description = "Suppress Qihoo feed and interstitial ads while keeping rewarded video.",
    default = true,
) {
    compatibleWith(botslab)
    category("Ads")
    dependsOn(runtime)
    execute {
        val placements = mapOf(
            "Lcom/qihoo/sdk/qhadsdk/feed/QHNativeAd;" to "INLINE",
            "Lcom/qihoo/sdk/qhadsdk/interstitial/QHInterstitialAd;" to "INTERSTITIAL",
        )
        val present = mutableSetOf<String>()
        classDefForEach { if (it.type in placements) present += it.type }
        for (type in present) {
            val gates = mutableClassDefBy(type).methods.filter {
                it.name in setOf("isNeedShow", "decideShowBusiness") && it.returnType == "Z" &&
                    it.parameterTypes.size in 2..3 && (it.implementation?.registerCount ?: 0) > 0
            }
            guard(gates, placements.getValue(type), "const/4 v0, 0x0\nreturn v0")
        }
    }
}

val splash = resourcePatch(
    name = "Disable Botslab splash ads",
    description = "Turn off the Botslab splash ad flag without skipping startup or onboarding.",
    default = true,
) {
    compatibleWith(botslab)
    category("Ads")
    execute {
        val file = get("assets/botslab_support_config.json")
        if (!file.isFile) return@execute
        val source = file.readText()
        val flag = Regex("""("supportSplashAd"\s*:\s*)(true|false)""")
        if (flag.findAll(source).count() != 1) return@execute
        file.writeText(flag.replace(source) { it.groupValues[1] + "false" })
    }
}

val events = bytecodePatch(
    name = "Disable Botslab usage reporting",
    description = "Skip Qihoo page, usage, ad impression and app activity reports.",
    default = true,
) {
    compatibleWith(botslab)
    category("Privacy")
    dependsOn(runtime)
    execute {
        val owners = setOf("Lcom/qihoo/qdas/QDasManager;", "Lcom/qihoo/sdk/report/QHStatAgent;",
            "Lcom/qihoo/adsdk/report/QHStatAgent;")
        val names = setOf("onEvent", "onRealtimeEvent", "onThirdPartyAliveEvent", "onPageStart",
            "onPageEnd", "startAliveEvent", "innerStartAliveEvent", "onAdvertEvent", "onStatusEvent")
        val found = mutableSetOf<String>()
        classDefForEach { if (it.type in owners) found += it.type }
        val targets = found.flatMap { mutableClassDefBy(it).methods }.filter {
            it.name in names && it.returnType == "V" && it.implementation != null
        }
        guard(targets, "REPORTS", "return-void")
    }
}

private fun collection(title: String, details: String, key: String, value: String) = resourcePatch(
    name = title, description = details, default = true,
) {
    compatibleWith(botslab)
    category("Privacy")
    execute {
        document("AndroidManifest.xml").use { doc ->
            val app = doc.getElementsByTagName("application").item(0) as Element
            val items = app.getElementsByTagName("meta-data")
            val existing = (0 until items.length).map { items.item(it) as Element }.firstOrNull {
                it.parentNode == app && it.getAttribute("android:name") == key
            }
            val node = existing ?: doc.createElement("meta-data").also { app.appendChild(it) }
            node.setAttribute("android:name", key)
            node.removeAttribute("android:resource")
            node.setAttribute("android:value", value)
        }
    }
}
val analytics = collection("Disable Botslab Firebase Analytics", "Deactivate Firebase Analytics without disabling push notifications.", "firebase_analytics_collection_deactivated", "true")
val facebookEvents = collection("Disable Botslab Facebook app events", "Disable automatic Facebook SDK event logging.", "com.facebook.sdk.AutoLogAppEventsEnabled", "false")

// These builders live in the Dart AOT snapshot in the ABI split, not in Android views.
// Never fall back to an Android mask, forced accessibility or an older Home layout.
private const val SNAPSHOT = "lib/arm64-v8a/libapp.so"

// Dependencies execute once per patch run. Resolve before changing any shared
// windows. Keep separate APK workspaces independent when patching in parallel.
private val resolutions = java.util.concurrent.ConcurrentHashMap<java.io.File, Map<String, String>>()

private val discoverUi = resourcePatch {
    execute {
        val file = get(SNAPSHOT)
        val plan = BotslabUi.discover(file)
        if (plan.isEmpty()) throw PatchException("Unrecognized Botslab ARM64 Flutter snapshot. No UI builders found.")
        resolutions[file] = plan
    }
    finalize { resolutions.remove(get(SNAPSHOT)) }
}

private fun applyFeature(feature: String) {
    val file = resourceFile(SNAPSHOT)
    val plan = resolutions.getValue(file)
    val recipe = plan[feature]
    if (recipe == null || (feature in setOf("ORDERS", "OFFERS", "TERMS", "ABOUT") && "ROW_LOOP" !in plan)) {
        println("Botslab $feature skipped: no unique compatible builder")
        return
    }
    if (recipe.isEmpty()) return // No such placement in this layout.
    BotslabUi.apply(file, recipe, feature)
    if (feature != "SETTINGS") resourceFile(ASSETS + feature).writeText(recipe)
}

private val singleTab = resourcePatch {
    dependsOn(discoverUi)
    execute { applyFeature("SINGLE_TAB") }
}

private val drawerRows = resourcePatch {
    dependsOn(discoverUi)
    execute { applyFeature("ROW_LOOP") }
}

private val restartComponent = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { doc ->
            val app = doc.getElementsByTagName("application").item(0) as Element
            val activity = doc.createElement("activity")
            activity.setAttribute("android:name", "cv.nguoiquanli.nqlpatches.extension.botslab.RestartActivity")
            activity.setAttribute("android:process", ":nql_restart")
            activity.setAttribute("android:exported", "false")
            activity.setAttribute("android:excludeFromRecents", "true")
            activity.setAttribute("android:taskAffinity", "cv.nguoiquanli.nqlpatches.botslab.restart")
            activity.setAttribute("android:theme", "@android:style/Theme.Translucent.NoTitleBar")
            app.appendChild(activity)
        }
    }
}

val botslabSettings = bytecodePatch(
    name = "Botslab patch settings",
    description = "Open a category to change its options, then save from the main patch settings page.",
    default = true,
) {
    compatibleWith(botslab)
    category("Interface")
    dependsOn(runtime, discoverUi, restartComponent)
    execute {
        if ("SETTINGS" !in resolutions.getValue(resourceFile(SNAPSHOT))) {
            println("Botslab settings skipped: unsupported Flutter settings layout")
            return@execute
        }
        val methods = mutableClassDefBy("Lio/flutter/embedding/engine/FlutterJNI;").methods
        val init = methods.singleOrNull {
            it.name == "init" && it.accessFlags and 8 == 0 && it.implementation != null &&
                it.parameterTypes.take(2).map { type -> type.toString() } == listOf("Landroid/content/Context;", "[Ljava/lang/String;")
        } ?: return@execute
        val message = methods.singleOrNull {
            it.name == "handlePlatformMessage" && it.accessFlags and 8 == 0 && it.implementation != null &&
                it.parameterTypes.take(2).map { type -> type.toString() } == listOf("Ljava/lang/String;", "Ljava/nio/ByteBuffer;")
        } ?: return@execute
        init.addInstructions(0, """
            invoke-static/range {p1 .. p2}, $EXT->prepare(Landroid/content/Context;[Ljava/lang/String;)[Ljava/lang/String;
            move-result-object p2
        """)
        message.addInstructions(0, """
            invoke-static/range {p1 .. p2}, $EXT->route(Ljava/lang/String;Ljava/nio/ByteBuffer;)Ljava/nio/ByteBuffer;
            move-result-object p2
        """)
        applyFeature("SETTINGS")
        resourceFile(ASSETS + "VI").writeText(resolutions.getValue(resourceFile(SNAPSHOT)).getValue("VI"))
    }
}

// Group by user intent in Morphe. Keep the component recipes separate for
// rollback, including the shared drawer predicate and single-page layout.
private fun features(title: String, details: String, group: String, vararg keys: String) =
    resourcePatch(name = title, description = details, default = true) {
        compatibleWith(botslab)
        dependsOn(discoverUi)
        category(group)
        if ("STORE" in keys) dependsOn(singleTab)
        if (group == "Interface") dependsOn(botslabSettings)
        if ("ORDERS" in keys || "OFFERS" in keys) dependsOn(drawerRows)
        execute { keys.forEach { applyFeature(it) } }
    }

val navigation = features("Customize Botslab navigation",
    "Choose which Store, Support, Activity, Secure+, Cloud Intelligence and AI Lab tabs to hide in patch settings.",
    "Interface", "STORE", "SUPPORT", "ACTIVITY", "SECURE_TAB", "INTELLIGENCE", "hasAilab")
val toolbar = features("Customize Botslab Home shortcuts",
    "Manage Message Center, feedback, multi-camera preview, compact view and Add scene individually in patch settings.",
    "Interface", "INBOX", "home_feedback_button", "home_multi_screen_preview", "home_small_view", "home_add_scene")
val sidebar = features("Customize Botslab sidebar",
    "Hide My Orders, Terms & Agreements and About Botslab independently in patch settings.",
    "Interface", "ORDERS", "my_order", "TERMS", "ABOUT")
val offers = features("Hide Botslab subscription offers",
    "Hide Secure+ and cloud offers, upgrade shortcuts and renewal prompts across Home, the drawer and devices. Keep recordings and subscription status.",
    "Promotions", "SHIELD", "BANNERS", "OFFERS", "REMINDERS", "HOMEBASE", "CAMERA", "DOORBELL",
    "LIVE_OFFER", "DEVICE_OFFERS")
val services = features("Hide Botslab AI services",
    "Remove AI store and service promotions from device profiles and the account menu.",
    "Promotions", "AI_STORE", "common_aiskills_service")
val warranty = features("Hide Botslab extended warranty",
    "Remove the extended warranty offer in camera settings.",
    "Promotions", "camera_device_abroad_insurance")
val placements = features("Hide Botslab banners and floating ads",
    "Remove promotional banners and floating ads from Home, profiles, live view, alarm lists, locks and recorders.",
    "Ads", "HOME_ADS", "LIVE_BANNERS", "FLOATING", "RECORDER", "PROFILE_BANNERS", "ad_fold_banner")
val reviews = features("Disable Botslab review prompts",
    "Disable remote rating campaigns for Amazon and the online store.",
    "Ads", "app_amazon_config")
val marketing = features("Disable Botslab marketing notifications",
    "Opt out of promotions and advertising during preference sync and hide both settings rows.",
    "Privacy", "MARKETING")

val cameraTabs = resourcePatch(
    name = "Customize Botslab camera tabs",
    description = "Hide Live, Cloud storage and SD card recording independently in patch settings. Hiding all three collapses the tab bar.",
    default = true,
) {
    compatibleWith(botslab)
    category("Interface")
    dependsOn(botslabSettings)
    execute {
        val plan = resolutions.getValue(get(SNAPSHOT))
        for (mask in 1..7) resourceFile(ASSETS + "TABS_" + mask).writeText(plan.getValue("TABS_$mask"))
    }
}

// Keep the app's clients and callbacks. Only decorate supported document views
// once the main frame has loaded. Account, wallet and ad clients stay untouched.
private val webPages = bytecodePatch {
    dependsOn(runtime)
    execute {
        val clients = mutableSetOf<String>()
        val prefixes = listOf(
            "Lio/flutter/plugins/webviewflutter/",
            "Lcom/pichillilorenzo/flutter_inappwebview_android/webview/in_app_webview/InAppWebViewClient",
            "Lcom/qihoo/main/activity/SHStaticIndexWebViewActivity",
            "Lcom/qihoo/main/activity/SHWebViewActivity",
            "Lcom/q360/fastconnect/ui/fragment/H5InfoFragment",
            "Lcom/q360/fastconnect/ui/fragment/FCSoundGuideFragment",
        )
        classDefForEach { owner ->
            if (prefixes.any { owner.type.startsWith(it) } && owner.methods.any { it.name == "onPageFinished" })
                clients += owner.type
        }
        for (owner in clients) mutableClassDefBy(owner).methods.filter {
            it.name == "onPageFinished" && it.returnType == "V" && it.implementation != null &&
                it.accessFlags and 8 == 0 && it.parameterTypes.map { t -> t.toString() } ==
                    listOf("Landroid/webkit/WebView;", "Ljava/lang/String;")
        }.forEach {
            it.addInstructions(0, "invoke-static/range {p1 .. p1}, $EXT->web(Landroid/webkit/WebView;)V")
        }
    }
}

val themes = resourcePatch(
    name = "Botslab dark theme",
    description = "Choose Pure black or Dark gray for Botslab, feedback and supported web pages, or keep the original theme.",
    default = true,
) {
    compatibleWith(botslab)
    category("Interface")
    dependsOn(botslabSettings, webPages)
    execute {
        resourceFile(ASSETS + "WEB").writeText(webStyle)
        val plan = resolutions.getValue(get(SNAPSHOT))
        for (key in listOf("BLACK", "GRAY")) resourceFile(ASSETS + key).writeText(plan.getValue(key))
    }
}
