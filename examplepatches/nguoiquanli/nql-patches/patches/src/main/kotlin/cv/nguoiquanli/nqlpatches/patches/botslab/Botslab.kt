// SPDX-License-Identifier: GPL-3.0-only
package cv.nguoiquanli.nqlpatches.patches.botslab

import app.morphe.patcher.patch.*
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import org.w3c.dom.Element
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private val botslab = Compatibility(
    name = "Botslab", packageName = "com.visualworld.cloudsmart",
    appIconColor = 0x247AFF,
    signatures = setOf("5b00565aef2c2eda7698488bb8f81db8fc7a8f9e85b604bbe9464f9574a64019"),
)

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

val profileAds = hide("Hide Botslab profile ads", "Hide the folded banner and advertising link on the profile page.",
    "Ads", "user_profile_screen", "ad_fold_banner", "user_ad_hyper_link")
val reviews = hide("Disable Botslab review prompts", "Disable remote rating campaigns for Amazon and the online store.",
    "Ads", "main_entry_model", "app_amazon_config", "app_oversea_mall_config")
val store = hide("Hide Botslab store tab", "Remove the store entry from main navigation.",
    "Navigation", "main_entry_model", "hasMall")
val ai = hide("Hide Botslab AI Lab tab", "Hide the AI Lab entry and its default bottom tab.",
    "Navigation", "ailab_entry_model", "hasAilab", "ailab_tab_default_show")
val activityTab = hide("Hide Botslab activity tab", "Remove the activity tab from bottom navigation. This hides access to the event feed.",
    "Navigation", "dynamic_entry_model", "hasDynamic")
val feedback = hide("Hide Botslab support button", "Hide the support shortcut at the top of Home.",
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

private const val PREFS = "Lio/flutter/plugins/sharedpreferences/"
private const val FILTER = "Lcv/nguoiquanli/nqlpatches/extension/botslab/PromoPreferences;"

private val preferenceExtension = bytecodePatch {
    extendWith("extensions/extension.mpe")
}

private fun cachedFlags(title: String, details: String, group: String, handler: String) =
    bytecodePatch(name = title, description = details, default = true) {
    compatibleWith(botslab)
    category(group)
    dependsOn(preferenceExtension)
    execute {
        var hooked = 0
        classDefForEach { cls ->
            if (!cls.type.startsWith(PREFS) || '$' in cls.type) return@classDefForEach
            val async = cls.type == "${PREFS}SharedPreferencesPlugin;"
            mutableClassDefBy(cls).methods.forEach { method ->
                val impl = method.implementation ?: return@forEach
                val params = method.parameterTypes.map { it.toString() }
                if (params.size != 2 || method.accessFlags and 8 != 0) return@forEach
                val legacyMap = params == listOf("Ljava/lang/String;", "Ljava/util/List;")
                val asyncOptions = async && params[1].startsWith(PREFS)
                if (method.returnType == "Ljava/util/Map;" &&
                    (legacyMap || (asyncOptions && params[0] == "Ljava/util/List;"))) {
                    method.instructions.withIndex().filter { it.value.opcode == Opcode.RETURN_OBJECT }
                        .asReversed().forEach { (index, instruction) ->
                            val reg = (instruction as OneRegisterInstruction).registerA
                            method.addInstructions(index, """
                                invoke-static/range {v$reg .. v$reg}, $FILTER->filter$handler(Ljava/util/Map;)Ljava/util/Map;
                                move-result-object v$reg
                            """.trimIndent())
                            hooked++
                        }
                } else if (asyncOptions && params[0] == "Ljava/lang/String;" &&
                    method.returnType == "Ljava/lang/Boolean;" && impl.registerCount > 3) {
                    method.addInstructionsWithLabels(0, """
                        invoke-static/range {p1 .. p1}, $FILTER->suppress$handler(Ljava/lang/String;)Z
                        move-result v0
                        if-eqz v0, :original
                        sget-object v0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;
                        return-object v0
                    """.trimIndent(), ExternalLabel("original", method.getInstruction(0)))
                    hooked++
                }
            }
        }
        if (hooked == 0) throw PatchException("No compatible Flutter preferences reader")
    }
}

val homeBell = hide("Hide Botslab Home notifications", "Disable the Home notification entry. Leave enabled in Botslab if you rely on this shortcut.",
    "Toolbar", "home_screen", "home_notification")

val orders = hide("Hide Botslab orders", "Hide the Orders entry in the user profile without changing order history.",
    "Sidebar", "user_profile_screen", "my_order")

val membership = cachedFlags("Hide Botslab membership reminders", "Filter locally cached purchase and renewal prompt flags. Server-rendered offers may remain.",
    "Promotions", "Membership")
val mallTabs = cachedFlags("Hide Botslab cached store tabs", "Filter store entries in cached Flutter tab lists when present.",
    "Navigation", "Mall")
val supportTab = cachedFlags("Hide Botslab cached support tab", "Filter the consumer tab in cached Flutter tab lists when present.",
    "Navigation", "Support")
val secureTab = cachedFlags("Hide Botslab cached Secure+ entry", "Filter cached Secure+ tabs and the membership badge flag when present.",
    "Navigation", "Secure")

private const val CHROME = "Lcv/nguoiquanli/nqlpatches/extension/botslab/HomeChrome;"

private fun surface(title: String, details: String, group: String, action: String) =
    bytecodePatch(name = title, description = details, default = true) {
        compatibleWith(botslab)
        category(group)
        dependsOn(preferenceExtension)
        execute {
            val host = mutableClassDefBy("Lio/flutter/embedding/android/FlutterView;")
            val attach = host.methods.singleOrNull {
                it.name == "onAttachedToWindow" && it.parameterTypes.isEmpty() &&
                    it.returnType == "V" && it.implementation != null
            } ?: throw PatchException("Flutter host attachment not found")
            attach.addInstructions(0, "invoke-static/range {p0 .. p0}, $CHROME->$action(Landroid/view/View;)V")
        }
    }

val shop = surface("Hide Botslab Store button", "Mask the Store control on recognized Home navigation bars.", "Navigation", "shop")
val support = surface("Hide Botslab Support button", "Mask the Support control on recognized Home navigation bars.", "Navigation", "support")
val shield = surface("Hide Botslab Secure+ shortcut", "Mask the Secure+ shield in the new Home header.", "Toolbar", "shield")
val inbox = surface("Hide Botslab Message Center shortcut", "Mask the Home inbox shortcut without changing push delivery.", "Toolbar", "inbox")
val offers = surface("Hide Botslab drawer offers", "Mask the Offers row in the overseas drawer.", "Sidebar", "offers")
val drawerOrders = surface("Hide Botslab drawer orders", "Mask the My Orders row in the overseas drawer.", "Sidebar", "orders")
val upgrade = surface("Hide Botslab drawer upgrade", "Mask the Secure+ upgrade banner in the overseas drawer.", "Sidebar", "upgrade")
