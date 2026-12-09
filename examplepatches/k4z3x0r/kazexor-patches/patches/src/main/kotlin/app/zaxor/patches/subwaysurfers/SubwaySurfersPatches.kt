// patches/src/main/kotlin/app/zaxor/patches/subwaysurfers/SubwaySurfersPatches.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / 10 Clean-Room Non-Root Patches for Subway Surfers X0R
// 100% original KazeXor clean-room implementation (zero cheats, zero NOASSERTION upstream code)

package app.zaxor.patches.subwaysurfers

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.subwaysurfers.shared.SubwaySurfersConstants.CATEGORY_ADS
import app.zaxor.patches.subwaysurfers.shared.SubwaySurfersConstants.CATEGORY_SETTINGS
import app.zaxor.patches.subwaysurfers.shared.SubwaySurfersConstants.CATEGORY_SYSTEM
import app.zaxor.patches.subwaysurfers.shared.SubwaySurfersConstants.CATEGORY_UI
import app.zaxor.patches.subwaysurfers.shared.SubwaySurfersConstants.COMPATIBILITY_SUBWAY_SURFERS
import app.zaxor.patches.subwaysurfers.shared.SubwaySurfersConstants.CORE_CLASS
import app.zaxor.patches.subwaysurfers.shared.SubwaySurfersConstants.EXTENSION_FILE
import app.zaxor.patches.subwaysurfers.shared.SubwaySurfersConstants.SETTINGS_ACTIVITY_CLASS
import app.zaxor.patches.subwaysurfers.shared.SubwaySurfersFeatureId
import app.zaxor.patches.shared.attachVerifiedSettingsHubManifest
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import org.w3c.dom.Attr
import org.w3c.dom.Element

private val SS_PKG_REGEX = Regex("^[a-zA-Z][a-zA-Z0-9_]*(\\.[a-zA-Z][a-zA-Z0-9_]*)+$")
private const val SS_APP_CLASS = "Lcom/sybogames/chili/SubwayApplication;"

private fun ssLocalRegs(m: Method): Int {
    val impl = m.implementation ?: return 0
    val paramRegs = m.parameterTypes.sumOf { if (it == "J" || it == "D") 2 else 1 } +
        if (AccessFlags.STATIC.isSet(m.accessFlags)) 0 else 1
    return (impl.registerCount - paramRegs).coerceAtLeast(0)
}

private fun resolveSubwayAppOnCreate(): MutableMethod {
    if (classDefByOrNull(SS_APP_CLASS) != null) {
        val mut = mutableClassDefBy(SS_APP_CLASS)
        val existing = mut.methods.firstOrNull { it.name == "onCreate" && it.parameterTypes.isEmpty() && it.returnType == "V" }
        if (existing != null) return existing
        val superType = mut.superclass ?: "Landroid/app/Application;"
        val synth = ImmutableMethod(
            mut.type,
            "onCreate",
            emptyList(),
            "V",
            AccessFlags.PUBLIC.value,
            null,
            null,
            MutableMethodImplementation(3),
        ).toMutable().apply {
            addInstructions(
                0,
                """
                    invoke-super { p0 }, $superType->onCreate()V
                    return-void
                """.trimIndent(),
            )
        }
        mut.methods.add(synth)
        return mut.methods.first { it.name == "onCreate" && it.parameterTypes.isEmpty() && it.returnType == "V" }
    }
    var fallback: ClassDef? = null
    classDefForEach { cls ->
        if (fallback == null &&
            cls.type.contains("Application") &&
            cls.methods.any { it.name == "onCreate" && it.parameterTypes.isEmpty() && it.returnType == "V" }
        ) {
            fallback = cls
        }
    }
    val chosen = fallback ?: throw PatchException("Subway Surfers X0R: Could not locate SubwayApplication.onCreate().")
    return mutableClassDefBy(chosen.type).methods.first {
        it.name == "onCreate" && it.parameterTypes.isEmpty() && it.returnType == "V"
    }
}

private fun resolveSubwayBootstrap(): MutableMethod {
    val onCreate = resolveSubwayAppOnCreate()
    val mut = mutableClassDefBy(onCreate.definingClass)
    mut.methods.firstOrNull { it.name == "zaxor_bootstrap" }?.let { return it }
    val boot = ImmutableMethod(
        mut.type,
        "zaxor_bootstrap",
        listOf(ImmutableMethodParameter("Landroid/app/Application;", null, null)),
        "V",
        AccessFlags.PRIVATE.value or AccessFlags.STATIC.value,
        null,
        null,
        MutableMethodImplementation(3),
    ).toMutable().apply {
        addInstructions(
            0,
            """
                invoke-static/range { p0 .. p0 }, $CORE_CLASS->onApplicationCreate(Landroid/app/Application;)V
                return-void
            """.trimIndent(),
        )
    }
    mut.methods.add(boot)
    onCreate.addInstruction(
        0,
        "invoke-static/range { p0 .. p0 }, ${mut.type}->zaxor_bootstrap(Landroid/app/Application;)V",
    )
    return mut.methods.first { it.name == "zaxor_bootstrap" }
}

private fun markSubwayFeatureApplied(featureId: String) {
    val boot = resolveSubwayBootstrap()
    val escaped = featureId.replace("\\", "\\\\").replace("\"", "\\\"")
    boot.addInstructions(
        0,
        """
            const-string v0, "$escaped"
            invoke-static { v0 }, $CORE_CLASS->markApplied(Ljava/lang/String;)V
        """.trimIndent(),
    )
}

// ---------------------------------------------------------------------------
// 1. Subway Surfers X0R Settings Hub
// ---------------------------------------------------------------------------
@Suppress("unused")
val subwaySurfersSettingsMenuPatch = patch(
    name = "Subway Surfers X0R Settings Hub",
    description = "Embeds the Aurora X0R v4.0 Control Hub (96 global languages, 9 RTL, 5-mode Theme Studio, Support Center, live toggles, 120Hz & OLED Dimmer) with floating X0R pill and zaxor-subwaysurfers://settings deep link.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SUBWAY_SURFERS)
    category(CATEGORY_SETTINGS)
    extendWith(EXTENSION_FILE)

    execute {
        resolveSubwayBootstrap()

        document("AndroidManifest.xml").use { doc ->
            attachVerifiedSettingsHubManifest(doc, "zaxor-subwaysurfers", SETTINGS_ACTIVITY_CLASS)
        }
    }
}

// ---------------------------------------------------------------------------
// 2. Remove Non-Rewarded Ads (Clean-Room Multi-SDK Banner & Interstitial Gate)
// ---------------------------------------------------------------------------
@Suppress("unused")
val subwaySurfersRemoveAdsPatch = patch(
    name = "Remove non-rewarded ads",
    description = "Blocks banner and interstitial ad SDK loaders (AppLovin, AdMob, Pangle, Vungle, InMobi, IronSource, BidMachine) cleanly without spoofing rewarded-ad credits. Toggleable live in the X0R Hub.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SUBWAY_SURFERS)
    category(CATEGORY_ADS)
    dependsOn(subwaySurfersSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markSubwayFeatureApplied(SubwaySurfersFeatureId.REMOVE_ADS)

        val adVoidMethods = listOf(
            "Lcom/applovin/mediation/ads/MaxInterstitialAd;" to setOf("loadAd", "showAd"),
            "Lcom/applovin/adview/AppLovinAdView;" to setOf("loadNextAd"),
            "Lcom/google/android/gms/ads/MobileAds;" to setOf("initialize"),
            "Lcom/bytedance/sdk/openadsdk/api/init/PAGSdk;" to setOf("init"),
        )
        for ((clsName, methodNames) in adVoidMethods) {
            if (classDefByOrNull(clsName) == null) continue
            val mutCls = mutableClassDefBy(clsName)
            for (m in mutCls.methods) {
                if (m.name in methodNames && m.returnType == "V" && ssLocalRegs(m) >= 1) {
                    val orig = m.getInstruction(0)
                    m.addInstructionsWithLabels(
                        0,
                        """
                            invoke-static {}, $CORE_CLASS->isRemoveAdsActive()Z
                            move-result v0
                            if-eqz v0, :ss_allow_ad_${m.name}
                            return-void
                        """.trimIndent(),
                        ExternalLabel("ss_allow_ad_${m.name}", orig),
                    )
                }
            }
        }

        val adInitProviders = setOf(
            "com.applovin.sdk.AppLovinInitProvider",
            "com.inmobi.sdk.InMobiInitProvider",
            "com.facebook.ads.AudienceNetworkContentProvider",
            "com.google.android.gms.ads.MobileAdsInitProvider",
            "io.bidmachine.BidMachineInitProvider",
            "com.vungle.ads.VungleProvider",
            "com.ironsource.lifecycle.IronsourceLifecycleProvider",
            "com.ironsource.lifecycle.LevelPlayActivityLifecycleProvider",
        )
        document("AndroidManifest.xml").use { doc ->
            val providers = doc.getElementsByTagName("provider")
            for (i in 0 until providers.length) {
                val el = providers.item(i) as Element
                if (el.getAttribute("android:name") in adInitProviders) {
                    el.setAttribute("android:enabled", "false")
                }
            }
            val metas = doc.getElementsByTagName("meta-data")
            val drop = mutableListOf<Element>()
            for (i in 0 until metas.length) {
                val el = metas.item(i) as Element
                if (el.getAttribute("android:name") == "com.unity3d.services.core.configuration.AdsSdkInitializer") {
                    drop += el
                }
            }
            drop.forEach { it.parentNode?.removeChild(it) }
        }
    }
}

// ---------------------------------------------------------------------------
// 3. Disable Tracking & Telemetry
// ---------------------------------------------------------------------------
@Suppress("unused")
val subwaySurfersDisableTrackingPatch = patch(
    name = "Disable tracking & telemetry",
    description = "Stops Firebase Analytics event logging, disables AppMeasurement services, and removes AD_ID / AdServices permissions.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SUBWAY_SURFERS)
    category(CATEGORY_ADS)
    dependsOn(subwaySurfersSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markSubwayFeatureApplied(SubwaySurfersFeatureId.DISABLE_TRACKING)

        classDefByOrNull("Lcom/google/firebase/analytics/FirebaseAnalytics;")?.let {
            val mutCls = mutableClassDefBy("Lcom/google/firebase/analytics/FirebaseAnalytics;")
            for (m in mutCls.methods) {
                if (m.name in setOf("logEvent", "setUserProperty") && m.returnType == "V" && ssLocalRegs(m) >= 1) {
                    val orig = m.getInstruction(0)
                    m.addInstructionsWithLabels(
                        0,
                        """
                            invoke-static {}, $CORE_CLASS->isDisableTrackingActive()Z
                            move-result v0
                            if-eqz v0, :ss_allow_fa_${m.name}
                            return-void
                        """.trimIndent(),
                        ExternalLabel("ss_allow_fa_${m.name}", orig),
                    )
                }
            }
        }

        val trackingPerms = setOf(
            "com.google.android.gms.permission.AD_ID",
            "com.google.android.finsky.permission.BIND_GET_INSTALL_REFERRER_SERVICE",
            "android.permission.ACCESS_ADSERVICES_AD_ID",
            "android.permission.ACCESS_ADSERVICES_ATTRIBUTION",
            "android.permission.ACCESS_ADSERVICES_CUSTOM_AUDIENCE",
            "android.permission.ACCESS_ADSERVICES_TOPICS",
        )
        val trackingComponents = setOf(
            "com.google.android.gms.measurement.AppMeasurementReceiver",
            "com.google.android.gms.measurement.AppMeasurementService",
            "com.google.android.gms.measurement.AppMeasurementJobService",
        )
        document("AndroidManifest.xml").use { doc ->
            val perms = doc.getElementsByTagName("uses-permission")
            val dropPerms = mutableListOf<Element>()
            for (i in 0 until perms.length) {
                val el = perms.item(i) as Element
                if (el.getAttribute("android:name") in trackingPerms) dropPerms += el
            }
            dropPerms.forEach { it.parentNode?.removeChild(it) }

            for (tag in listOf("receiver", "service")) {
                val nodes = doc.getElementsByTagName(tag)
                for (i in 0 until nodes.length) {
                    val el = nodes.item(i) as Element
                    if (el.getAttribute("android:name") in trackingComponents) {
                        el.setAttribute("android:enabled", "false")
                    }
                }
            }

            val apps = doc.getElementsByTagName("application")
            if (apps.length > 0) {
                val appEl = apps.item(0) as Element
                val overrides = mapOf(
                    "firebase_analytics_collection_enabled" to "false",
                    "firebase_analytics_collection_deactivated" to "true",
                    "google_analytics_adid_collection_enabled" to "false",
                    "google_analytics_ssaid_collection_enabled" to "false",
                    "firebase_crashlytics_collection_enabled" to "false",
                )
                for ((k, v) in overrides) {
                    var found = false
                    val existing = appEl.getElementsByTagName("meta-data")
                    for (j in 0 until existing.length) {
                        val el = existing.item(j) as Element
                        if (el.getAttribute("android:name") == k) {
                            el.setAttribute("android:value", v)
                            found = true
                        }
                    }
                    if (!found) {
                        appEl.appendChild(doc.createElement("meta-data").apply {
                            setAttribute("android:name", k)
                            setAttribute("android:value", v)
                        })
                    }
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// 4. Disable Notifications
// ---------------------------------------------------------------------------
@Suppress("unused")
val subwaySurfersDisableNotificationsPatch = patch(
    name = "Disable notifications",
    description = "Strips the POST_NOTIFICATIONS permission prompt to stop unsolicited game reminder notifications.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SUBWAY_SURFERS)
    category(CATEGORY_UI)
    dependsOn(subwaySurfersSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markSubwayFeatureApplied(SubwaySurfersFeatureId.DISABLE_NOTIFICATIONS)
        document("AndroidManifest.xml").use { doc ->
            val perms = doc.getElementsByTagName("uses-permission")
            val drop = mutableListOf<Element>()
            for (i in 0 until perms.length) {
                val el = perms.item(i) as Element
                if (el.getAttribute("android:name") == "android.permission.POST_NOTIFICATIONS") drop += el
            }
            drop.forEach { it.parentNode?.removeChild(it) }
        }
    }
}

// ---------------------------------------------------------------------------
// 5–7. High Refresh Rate (120Hz), OLED Night Dimmer, Keep Screen Awake
// ---------------------------------------------------------------------------
@Suppress("unused")
val subwaySurfersHighRefreshRatePatch = patch(
    name = "High refresh rate (120Hz)",
    description = "Requests the highest supported display refresh rate mode on capable Android displays. Toggleable live in the X0R Hub.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SUBWAY_SURFERS)
    category(CATEGORY_UI)
    dependsOn(subwaySurfersSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute { markSubwayFeatureApplied(SubwaySurfersFeatureId.HIGH_REFRESH_RATE) }
}

@Suppress("unused")
val subwaySurfersNightDimmerPatch = patch(
    name = "OLED Night Dimmer",
    description = "Adds an adjustable warm amber eye-protection overlay (0–65%) inside the Subway Surfers X0R Hub.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SUBWAY_SURFERS)
    category(CATEGORY_UI)
    dependsOn(subwaySurfersSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute { markSubwayFeatureApplied(SubwaySurfersFeatureId.OLED_NIGHT_DIMMER) }
}

@Suppress("unused")
val subwaySurfersKeepAwakePatch = patch(
    name = "Keep screen awake",
    description = "Opt-in toggle preventing display timeout during paused runs.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_SUBWAY_SURFERS)
    category(CATEGORY_UI)
    dependsOn(subwaySurfersSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute { markSubwayFeatureApplied(SubwaySurfersFeatureId.KEEP_SCREEN_AWAKE) }
}

// ---------------------------------------------------------------------------
// 8. Parked App for Android Auto
// ---------------------------------------------------------------------------
@Suppress("unused")
val subwaySurfersParkedAndroidAutoPatch = patch(
    name = "Parked app for Android Auto",
    description = "Lists Subway Surfers on Android Auto while parked (Android 15+).",
    default = false,
) {
    compatibleWith(COMPATIBILITY_SUBWAY_SURFERS)
    category(CATEGORY_SYSTEM)
    dependsOn(subwaySurfersSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markSubwayFeatureApplied(SubwaySurfersFeatureId.PARKED_ANDROID_AUTO)
        document("AndroidManifest.xml").use { doc ->
            val apps = doc.getElementsByTagName("application")
            if (apps.length > 0) (apps.item(0) as Element).setAttribute("android:appCategory", "game")
            val filters = doc.getElementsByTagName("intent-filter")
            for (i in 0 until filters.length) {
                val flt = filters.item(i) as Element
                var hasMain = false
                var hasLauncher = false
                var hasCar = false
                val actions = flt.getElementsByTagName("action")
                for (a in 0 until actions.length) {
                    if ((actions.item(a) as Element).getAttribute("android:name") == "android.intent.action.MAIN") hasMain = true
                }
                val cats = flt.getElementsByTagName("category")
                for (c in 0 until cats.length) {
                    val cn = (cats.item(c) as Element).getAttribute("android:name")
                    if (cn == "android.intent.category.LAUNCHER") hasLauncher = true
                    if (cn == "android.intent.category.CAR_LAUNCHER") hasCar = true
                }
                if (hasMain && hasLauncher && !hasCar) {
                    flt.appendChild(doc.createElement("category").apply {
                        setAttribute("android:name", "android.intent.category.CAR_LAUNCHER")
                    })
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// 9. Custom App Name
// ---------------------------------------------------------------------------
@Suppress("unused")
val subwaySurfersCustomAppNamePatch = patch(
    name = "Custom app name",
    description = "Changes the launcher display name of Subway Surfers.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_SUBWAY_SURFERS)
    category(CATEGORY_SYSTEM)
    dependsOn(subwaySurfersSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    val customAppName by stringOption(
        key = "customAppName",
        default = "Subway Surfers X0R",
        title = "Custom app name",
        description = "Launcher display name (default: Subway Surfers X0R).",
    )

    execute {
        markSubwayFeatureApplied(SubwaySurfersFeatureId.CUSTOM_APP_NAME)
        val label = customAppName?.trim().takeUnless { it.isNullOrEmpty() } ?: "Subway Surfers X0R"
        document("AndroidManifest.xml").use { doc ->
            val apps = doc.getElementsByTagName("application")
            if (apps.length > 0) (apps.item(0) as Element).setAttribute("android:label", label)
        }
    }
}

// ---------------------------------------------------------------------------
// 10. Change Package Name (Side-by-Side Clone, incl. Non-Prefix Authorities)
// ---------------------------------------------------------------------------
@Suppress("unused")
val subwaySurfersChangePackageNamePatch = patch(
    name = "Change package name (Side-by-side clone)",
    description = "Installs Subway Surfers X0R alongside official Subway Surfers by rewriting package name, all provider authorities (including FacebookContentProvider), and custom permissions.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_SUBWAY_SURFERS)
    category(CATEGORY_SYSTEM)
    dependsOn(subwaySurfersSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    val clonePackageName by stringOption(
        key = "clonePackageName",
        default = "com.kiloo.subwaysurf.x0r",
        title = "Clone package name",
        description = "Unique Android package name for side-by-side install (default: com.kiloo.subwaysurf.x0r).",
    )

    execute {
        markSubwayFeatureApplied(SubwaySurfersFeatureId.CHANGE_PACKAGE_NAME)
        val target = clonePackageName?.trim().takeUnless { it.isNullOrEmpty() } ?: "com.kiloo.subwaysurf.x0r"
        if (!SS_PKG_REGEX.matches(target)) {
            throw PatchException("Invalid clonePackageName: '$target'")
        }
        document("AndroidManifest.xml").use { doc ->
            val manifest = doc.documentElement
            val origPkg = manifest.getAttribute("package")
            if (origPkg.isNullOrEmpty() || origPkg == target) return@use
            manifest.setAttribute("package", target)

            for (tag in listOf("application", "activity", "activity-alias", "service", "receiver", "provider")) {
                val list = doc.getElementsByTagName(tag)
                for (i in 0 until list.length) {
                    val el = list.item(i) as Element
                    val n = el.getAttribute("android:name")
                    if (n.startsWith(".")) el.setAttribute("android:name", origPkg + n)
                    val ta = el.getAttribute("android:targetActivity")
                    if (ta.startsWith(".")) el.setAttribute("android:targetActivity", origPkg + ta)
                }
            }

            val suffix = target.substringAfterLast('.')
            fun rewriteAttrs(el: Element) {
                val attrs = el.attributes
                for (i in 0 until attrs.length) {
                    val attr = attrs.item(i) as Attr
                    val name = attr.name
                    val value = attr.value
                    if (name == "android:authorities") {
                        attr.value = value.split(";").joinToString(";") { part ->
                            when {
                                part.contains(origPkg) -> part.replace(origPkg, target)
                                !part.endsWith(".$suffix") -> "$part.$suffix"
                                else -> part
                            }
                        }
                    } else if ((name == "android:name" || name == "android:permission" || name == "android:readPermission" || name == "android:writePermission") &&
                        (value.startsWith("$origPkg.permission.") || value.startsWith("$origPkg.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION"))
                    ) {
                        attr.value = value.replaceFirst(origPkg, target)
                    }
                }
                val children = el.childNodes
                for (i in 0 until children.length) {
                    val c = children.item(i)
                    if (c is Element) rewriteAttrs(c)
                }
            }
            rewriteAttrs(manifest)
        }
    }
}
