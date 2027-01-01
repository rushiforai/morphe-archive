// SPDX-License-Identifier: GPL-3.0-only
package cv.nguoiquanli.nqlpatches.patches.botslab

import app.morphe.patcher.patch.*
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import org.w3c.dom.Element

private fun botslabApp(targets: List<AppTarget>) = Compatibility(
    targets = targets,
    name = "Botslab", packageName = "com.visualworld.cloudsmart",
    apkFileType = ApkFileType.XAPK, appIconColor = 0x247AFF,
    signatures = setOf("5b00565aef2c2eda7698488bb8f81db8fc7a8f9e85b604bbe9464f9574a64019"),
)

private val botslab = botslabApp(listOf(AppTarget(version = null)))

private fun adGate(title: String, details: String, path: String) = bytecodePatch(
    name = title, description = details, default = true,
) {
    compatibleWith(botslab)
    category("Ads")
    execute {
        val type = "Lcom/qihoo/sdk/qhadsdk/$path;"
        val gates = mutableClassDefBy(type).methods.filter {
            it.name in setOf("isNeedShow", "decideShowBusiness") && it.returnType == "Z" &&
                it.parameterTypes.size in 2..3 && (it.implementation?.registerCount ?: 0) > 0
        }
        if (gates.isEmpty()) throw PatchException("No matching display gate in $type")
        gates.forEach { it.addInstructions(0, "const/4 v0, 0x0\nreturn v0") }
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
        val source = file.readText()
        val flag = Regex("""("supportSplashAd"\s*:\s*)(true|false)""")
        if (flag.findAll(source).count() != 1) throw PatchException("Missing or ambiguous splash ad flag")
        file.writeText(flag.replace(source) { it.groupValues[1] + "false" })
    }
}

val inlineAds = adGate("Hide Botslab inline ads", "Suppress Qihoo native ad placements inside content.", "feed/QHNativeAd")
val interstitialAds = adGate("Hide Botslab interstitial ads", "Suppress Qihoo interstitial ads without changing rewarded video.", "interstitial/QHInterstitialAd")

val events = bytecodePatch(
    name = "Disable Botslab usage reporting",
    description = "Skip Qihoo page, usage, ad impression and app activity reports.",
    default = true,
) {
    compatibleWith(botslab)
    category("Privacy")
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
        if (targets.isEmpty()) throw PatchException("No supported Qihoo reporters")
        targets.forEach { it.addInstructions(0, "return-void") }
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

// Only change simple booleans in the Botslab target. Other brands ship in the same APK.
// Resolve every key before writing to avoid half-applied groups on unfamiliar builds.
private fun hide(title: String, details: String, group: String, section: String, vararg keys: String) =
    resourcePatch(name = title, description = details, default = true) {
        compatibleWith(botslab)
        category(group)
        execute {
            val file = get("assets/flutter_assets/packages/service_common/assets/target_config_botslab.yaml")
            val source = file.readText()
            val lines = source.lines().toMutableList()
            val heading = Regex("""^([\w-]+):\s*(?:#.*)?$""")
            val flag = Regex("""^( +)([\w-]+):\s*(true|false)\s*(?:#.*)?$""")
            var active = false
            val seen = mutableSetOf<String>()
            lines.forEachIndexed { index, line ->
                if (line.isBlank() || line.trimStart().startsWith("#")) return@forEachIndexed
                if (!line.first().isWhitespace()) {
                    active = heading.matchEntire(line)?.groupValues?.get(1) == section
                    return@forEachIndexed
                }
                if (!active) return@forEachIndexed
                val match = flag.matchEntire(line) ?: return@forEachIndexed
                val key = match.groupValues[2]
                if (key !in keys) return@forEachIndexed
                if (!seen.add(key)) throw PatchException("Duplicate Botslab flag: $section.$key")
                lines[index] = line.replaceRange(match.groups[3]!!.range, "false")
            }
            if (seen.size != keys.size) throw PatchException("Missing Botslab flags in $section: ${keys.toSet() - seen}")
            file.writeText(lines.joinToString(if ("\r\n" in source) "\r\n" else "\n"))
        }
    }

val profileOrders = hide("Hide Botslab orders", "Remove My Orders from the classic profile.",
    "Sidebar", "user_profile_screen", "my_order")
val profileAds = hide("Hide Botslab profile ads", "Hide the folded banner and advertising link on the profile page.",
    "Ads", "user_profile_screen", "ad_fold_banner", "user_ad_hyper_link")
val reviews = hide("Disable Botslab review prompts", "Disable remote rating campaigns for Amazon and the online store.",
    "Ads", "main_entry_model", "app_amazon_config", "app_oversea_mall_config")
val aiLab = hide("Hide Botslab AI Lab tab", "Disable the AI Lab entry and its default tab in the brand configuration.",
    "Navigation", "ailab_entry_model", "hasAilab", "ailab_tab_default_show")
val feedback = hide("Hide Botslab feedback shortcut", "Hide the feedback shortcut at the top of Home.",
    "Toolbar", "home_screen", "home_feedback_button")
val multi = hide("Hide Botslab multi-view shortcut", "Disable multi-camera preview on Home.",
    "Toolbar", "home_screen", "home_multi_screen_preview")
val compact = hide("Hide Botslab compact view", "Disable the small device view on Home.",
    "Toolbar", "home_screen", "home_small_view")
val scene = hide("Hide Botslab add scene shortcut", "Remove the scene shortcut from the Home add menu.",
    "Toolbar", "home_screen", "home_add_scene")
val warranty = hide("Hide Botslab extended warranty", "Remove the extended warranty offer in camera settings.",
    "Promotions", "feature_camera", "camera_device_abroad_insurance")
val aiServices = hide("Hide Botslab AI services", "Remove the AI skills service entry from the profile page.",
    "Promotions", "user_profile_screen", "common_aiskills_service")

val deviceStore = resourcePatch(
    name = "Hide Botslab device AI store",
    description = "Disable AI shop entries in local device capability profiles.",
    default = true,
) {
    compatibleWith(botslab)
    category("Promotions")
    execute {
        val file = get("assets/flutter_assets/packages/domain_common/assets/jsons/botslabCapability.json")
        val source = file.readText()
        val flag = Regex("""("aiLab"\s*:\s*\{[^{}]*?"supportMall"\s*:\s*)(true|false)""")
        if (!flag.containsMatchIn(source)) throw PatchException("No Botslab AI store flags")
        file.writeText(flag.replace(source) { it.groupValues[1] + "false" })
    }
}

// These builders live in the Dart AOT snapshot in the ABI split, not in Android views.
// Never fall back to an Android mask, forced accessibility or an older Home layout.
private const val SNAPSHOT = "lib/arm64-v8a/libapp.so"

private val flutterBuilds = botslabApp(
    targets = listOf(AppTarget(version = "3.0.0"), AppTarget(version = "2.32.0")),
)

private val singleTab = resourcePatch {
    execute { BotslabUi.apply(get(SNAPSHOT), "SINGLE_TAB") }
}

private val drawerRows = resourcePatch {
    execute { BotslabUi.apply(get(SNAPSHOT), "ROW_LOOP") }
}

private fun nativeUi(title: String, details: String, group: String, feature: String) =
    resourcePatch(name = title, description = details, default = true) {
        compatibleWith(flutterBuilds)
        category(group)
        if (group == "Navigation") dependsOn(singleTab)
        if (feature == "ORDERS" || feature == "OFFERS") dependsOn(drawerRows)
        execute { BotslabUi.apply(get(SNAPSHOT), feature) }
    }

val store = nativeUi("Hide Botslab store tab",
    "Remove the Store tab, including the overseas and web store variants.",
    "Navigation", "STORE")
val support = nativeUi("Hide Botslab Support button",
    "Remove Support from bottom navigation. Keep Help and Feedback in the drawer.",
    "Navigation", "SUPPORT")
val activityTab = nativeUi("Hide Botslab activity tab",
    "Remove the activity tab from bottom navigation. This hides access to the event feed.",
    "Navigation", "ACTIVITY")
val secureTab = nativeUi("Hide Botslab Secure+ tab",
    "Remove the Secure+ tab from bottom navigation.",
    "Navigation", "SECURE_TAB")
val intelligence = nativeUi("Hide Botslab cloud intelligence tab",
    "Remove the alternate Cloud Intelligence tab from bottom navigation.",
    "Navigation", "INTELLIGENCE")
val shield = nativeUi("Hide Botslab Secure+ shortcut",
    "Remove the promotional shield and its spacing from the Home toolbar.",
    "Toolbar", "SHIELD")
val inbox = nativeUi("Hide Botslab Message Center shortcut",
    "Remove the envelope from the Home toolbar without changing push notifications.",
    "Toolbar", "INBOX")
val offers = nativeUi("Hide Botslab drawer offers",
    "Omit Offers before building drawer rows. Collapse cards with no remaining rows.",
    "Sidebar", "OFFERS")
val drawerOrders = nativeUi("Hide Botslab drawer orders",
    "Omit My Orders before building drawer rows. Keep unrelated entries in the same card.",
    "Sidebar", "ORDERS")
val upgrade = nativeUi("Hide Botslab drawer upgrade",
    "Remove the Secure+ upgrade and cloud recording banners and their separators.",
    "Sidebar", "BANNERS")
val membership = nativeUi("Hide Botslab membership reminders",
    "Suppress purchase prompts and 1, 3 and 7 day renewal reminders without changing subscription status.",
    "Promotions", "REMINDERS")
val homeAds = nativeUi("Hide Botslab Home banners",
    "Skip both Home ad carousels and promotional cards under device groups.",
    "Ads", "HOME_ADS")
val homebase = nativeUi("Hide Botslab HomeBase cloud offers",
    "Remove the Secure+ backup promotion from HomeBase storage.",
    "Promotions", "HOMEBASE")
val camera = nativeUi("Hide Botslab camera cloud offers",
    "Hide recording list banners and the Get Secure+ shortcut where available. Keep My Secure+ and recordings.",
    "Promotions", "CAMERA")
val doorbell = nativeUi("Hide Botslab doorbell cloud offers",
    "Remove the advertising header from doorbell recordings while keeping the recording list.",
    "Promotions", "DOORBELL")
val liveAds = nativeUi("Hide Botslab live view banners",
    "Remove native and web advertising banners from camera live view and alarm lists.",
    "Ads", "LIVE_BANNERS")
val floating = nativeUi("Hide Botslab floating ads",
    "Remove floating promotions on camera and door lock screens.",
    "Ads", "FLOATING")
val recorder = nativeUi("Hide Botslab recorder ads",
    "Omit the floating ad layer on recorder screens while keeping playback controls.",
    "Ads", "RECORDER")
val profileBanners = nativeUi("Hide Botslab profile banners",
    "Remove image ads, guide banners and promotional links from the classic profile layout.",
    "Promotions", "PROFILE_BANNERS")
