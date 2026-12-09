// patches/src/main/kotlin/app/zaxor/patches/twitch/TwitchPatches.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / 10 Non-Root Policy-Clean Patches for Twitch X0R
// GPL-3.0 credits: jordanwoodson/lurk-morphe-patches (7bbb53f), sabopura/sabopura-morphe-patches (790a720), MorpheApp

package app.zaxor.patches.twitch

import app.morphe.patcher.Fingerprint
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
import app.zaxor.patches.twitch.shared.TwitchConstants.CATEGORY_ADS
import app.zaxor.patches.twitch.shared.TwitchConstants.CATEGORY_PLAYER
import app.zaxor.patches.twitch.shared.TwitchConstants.CATEGORY_SETTINGS
import app.zaxor.patches.twitch.shared.TwitchConstants.CATEGORY_SYSTEM
import app.zaxor.patches.twitch.shared.TwitchConstants.COMPATIBILITY_TWITCH
import app.zaxor.patches.twitch.shared.TwitchConstants.CORE_CLASS
import app.zaxor.patches.twitch.shared.TwitchConstants.EXTENSION_FILE
import app.zaxor.patches.twitch.shared.TwitchConstants.SETTINGS_ACTIVITY_CLASS
import app.zaxor.patches.twitch.shared.TwitchFeatureId
import app.zaxor.patches.shared.attachVerifiedSettingsHubManifest
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import org.w3c.dom.Attr
import org.w3c.dom.Element

private val TWC_PKG_REGEX = Regex("^[a-zA-Z][a-zA-Z0-9_]*(\\.[a-zA-Z][a-zA-Z0-9_]*)+$")

private fun twcLocalRegs(m: Method): Int {
    val impl = m.implementation ?: return 0
    val paramRegs = m.parameterTypes.sumOf { if (it == "J" || it == "D") 2 else 1 } +
        if (AccessFlags.STATIC.isSet(m.accessFlags)) 0 else 1
    return (impl.registerCount - paramRegs).coerceAtLeast(0)
}

private fun resolveTwitchAppOnCreate(): MutableMethod {
    val target = "Ltv/twitch/android/app/consumer/TwitchApplication;"
    if (classDefByOrNull(target) != null) {
        val m = mutableClassDefBy(target).methods.firstOrNull {
            it.name == "onCreate" && it.parameterTypes.isEmpty() && it.returnType == "V"
        }
        if (m != null) return m
    }
    var fallback: ClassDef? = null
    classDefForEach { cls ->
        if (fallback == null && cls.type.contains("TwitchApplication") &&
            cls.methods.any { it.name == "onCreate" && it.parameterTypes.isEmpty() && it.returnType == "V" }
        ) fallback = cls
    }
    val chosen = fallback ?: throw PatchException("Twitch X0R: Could not locate TwitchApplication.onCreate().")
    return mutableClassDefBy(chosen.type).methods.first {
        it.name == "onCreate" && it.parameterTypes.isEmpty() && it.returnType == "V"
    }
}

private fun resolveTwitchBootstrap(): MutableMethod {
    val onCreate = resolveTwitchAppOnCreate()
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

private fun markTwitchFeatureApplied(featureId: String) {
    val boot = resolveTwitchBootstrap()
    val escaped = featureId.replace("\\", "\\\\").replace("\"", "\\\"")
    boot.addInstructions(
        0,
        """
            const-string v0, "$escaped"
            invoke-static { v0 }, $CORE_CLASS->markApplied(Ljava/lang/String;)V
        """.trimIndent(),
    )
}

// Zero-R8 Structural Fingerprints
internal object TwcRnVideoAdParseFingerprint : Fingerprint(
    name = "parseAndBuild",
    returnType = "V",
    custom = { _, cls -> cls.type.endsWith("RNVideoAdPlayer;") },
)

internal object TwcForcedUpdateAllowedFingerprint : Fingerprint(
    name = "isVersionCodeAllowed",
    returnType = "Z",
    parameters = listOf("I"),
    custom = { _, cls -> cls.type.endsWith("ForcedUpdateResponseModel;") },
)

internal object TwcForcedUpdatePromptFingerprint : Fingerprint(
    name = "shouldPromptForUpgrade",
    returnType = "Z",
    parameters = listOf("I"),
    custom = { _, cls -> cls.type.endsWith("ForcedUpdateResponseModel;") },
)

// 1. Settings Hub
@Suppress("unused")
val twitchSettingsMenuPatch = patch(
    name = "Twitch X0R Settings Hub",
    description = "Embeds the Aurora X0R v4.0 Control Hub (96 global languages, 9 RTL, 5-mode Theme Studio, Support Center, live toggles, Sleep Timer & OLED Dimmer) with floating X0R pill and zaxor-twitch://settings deep link.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TWITCH)
    category(CATEGORY_SETTINGS)
    extendWith(EXTENSION_FILE)

    execute {
        resolveTwitchBootstrap()

        classDefByOrNull("Ltv/twitch/android/feature/viewer/landing/ViewerLandingActivity;")?.let {
            mutableClassDefBy("Ltv/twitch/android/feature/viewer/landing/ViewerLandingActivity;").methods.firstOrNull {
                it.name == "onNewIntent" && it.parameterTypes.size == 1 && it.parameterTypes[0] == "Landroid/content/Intent;"
            }?.addInstruction(
                0,
                "invoke-static/range { p0 .. p1 }, $CORE_CLASS->onActivityNewIntent(Landroid/app/Activity;Landroid/content/Intent;)V",
            )
        }

        document("AndroidManifest.xml").use { doc ->
            attachVerifiedSettingsHubManifest(doc, "zaxor-twitch", SETTINGS_ACTIVITY_CLASS)
        }
    }
}

// 2. Block Client & Display Ads
@Suppress("unused")
val twitchBlockAdsPatch = patch(
    name = "Block client & display ads",
    description = "Disables RNVideoAdPlayer pre-roll builders and display ad requests cleanly. Toggleable live in the X0R Hub.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TWITCH)
    category(CATEGORY_ADS)
    dependsOn(twitchSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markTwitchFeatureApplied(TwitchFeatureId.BLOCK_ADS)
        TwcRnVideoAdParseFingerprint.methodOrNull?.let { m ->
            if (twcLocalRegs(m) >= 1) {
                val orig = m.getInstruction(0)
                m.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static {}, $CORE_CLASS->isBlockAdsActive()Z
                        move-result v0
                        if-eqz v0, :twc_allow_ad
                        return-void
                    """.trimIndent(),
                    ExternalLabel("twc_allow_ad", orig),
                )
            }
        }
    }
}

// 3. Disable Analytics & Tracking (Drops-Safe)
@Suppress("unused")
val twitchDisableAnalyticsPatch = patch(
    name = "Disable analytics & tracking",
    description = "Stops Sentry, Nielsen, comScore, and strips AD_ID / Install Referrer permissions while preserving watch-time Drops.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TWITCH)
    category(CATEGORY_ADS)
    dependsOn(twitchSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markTwitchFeatureApplied(TwitchFeatureId.DISABLE_ANALYTICS)
        val targets = listOf(
            "Lio/sentry/android/core/SentryAndroid;" to setOf("init"),
            "Lcom/comscore/Analytics;" to setOf("start"),
        )
        for ((clsName, mNames) in targets) {
            if (classDefByOrNull(clsName) == null) continue
            val mut = mutableClassDefBy(clsName)
            for (m in mut.methods) {
                if (m.name in mNames && m.returnType == "V" && twcLocalRegs(m) >= 1) {
                    val orig = m.getInstruction(0)
                    m.addInstructionsWithLabels(
                        0,
                        """
                            invoke-static {}, $CORE_CLASS->isDisableAnalyticsActive()Z
                            move-result v0
                            if-eqz v0, :twc_allow_trk_${m.name}
                            return-void
                        """.trimIndent(),
                        ExternalLabel("twc_allow_trk_${m.name}", orig),
                    )
                }
            }
        }
        document("AndroidManifest.xml").use { doc ->
            val perms = setOf(
                "com.google.android.gms.permission.AD_ID",
                "com.google.android.finsky.permission.BIND_GET_INSTALL_REFERRER_SERVICE",
                "android.permission.ACCESS_ADSERVICES_AD_ID",
                "android.permission.ACCESS_ADSERVICES_ATTRIBUTION",
                "android.permission.ACCESS_ADSERVICES_TOPICS",
            )
            val nodes = doc.getElementsByTagName("uses-permission")
            val drop = mutableListOf<Element>()
            for (i in 0 until nodes.length) {
                val el = nodes.item(i) as Element
                if (el.getAttribute("android:name") in perms) drop += el
            }
            drop.forEach { it.parentNode?.removeChild(it) }
        }
    }
}

// 4. Block Forced Update Prompts
@Suppress("unused")
val twitchBlockUpdatePromptsPatch = patch(
    name = "Block forced update prompts",
    description = "Suppresses forced in-app upgrade prompts on patched Twitch builds. Toggleable live in the X0R Hub.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TWITCH)
    category(CATEGORY_PLAYER)
    dependsOn(twitchSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markTwitchFeatureApplied(TwitchFeatureId.BLOCK_UPDATE_PROMPTS)
        TwcForcedUpdateAllowedFingerprint.methodOrNull?.let { m ->
            if (twcLocalRegs(m) >= 1) {
                val orig = m.getInstruction(0)
                m.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static {}, $CORE_CLASS->isBlockUpdatePromptsActive()Z
                        move-result v0
                        if-eqz v0, :twc_stock_allowed
                        const/4 v0, 0x1
                        return v0
                    """.trimIndent(),
                    ExternalLabel("twc_stock_allowed", orig),
                )
            }
        }
        TwcForcedUpdatePromptFingerprint.methodOrNull?.let { m ->
            if (twcLocalRegs(m) >= 1) {
                val orig = m.getInstruction(0)
                m.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static {}, $CORE_CLASS->isBlockUpdatePromptsActive()Z
                        move-result v0
                        if-eqz v0, :twc_stock_prompt
                        const/4 v0, 0x0
                        return v0
                    """.trimIndent(),
                    ExternalLabel("twc_stock_prompt", orig),
                )
            }
        }
    }
}

// 5–8. Sleep Timer, AMOLED, 120Hz, Keep Awake
@Suppress("unused")
val twitchSleepTimerPatch = patch(
    name = "Stream Sleep Timer",
    description = "Adds an interactive Sleep Timer (15–90 min) in the Twitch X0R Hub.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TWITCH)
    category(CATEGORY_PLAYER)
    dependsOn(twitchSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markTwitchFeatureApplied(TwitchFeatureId.SLEEP_TIMER) }
}

@Suppress("unused")
val twitchAmoledNightComfortPatch = patch(
    name = "AMOLED Black & OLED Night Dimmer",
    description = "Applies pure black navigation bars and an adjustable warm amber eye-protection overlay (0–65%).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TWITCH)
    category(CATEGORY_PLAYER)
    dependsOn(twitchSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markTwitchFeatureApplied(TwitchFeatureId.AMOLED_NIGHT_COMFORT) }
}

@Suppress("unused")
val twitchHighRefreshRatePatch = patch(
    name = "High refresh rate (120Hz)",
    description = "Requests the highest supported display refresh rate mode for ultra-smooth chat scrolling.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TWITCH)
    category(CATEGORY_PLAYER)
    dependsOn(twitchSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markTwitchFeatureApplied(TwitchFeatureId.HIGH_REFRESH_RATE) }
}

@Suppress("unused")
val twitchKeepAwakePatch = patch(
    name = "Keep screen awake",
    description = "Opt-in toggle keeping the display awake while watching streams or reading chat.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_TWITCH)
    category(CATEGORY_PLAYER)
    dependsOn(twitchSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markTwitchFeatureApplied(TwitchFeatureId.KEEP_SCREEN_AWAKE) }
}

// 17. Custom App Name
@Suppress("unused")
val twitchCustomAppNamePatch = patch(
    name = "Custom app name",
    description = "Changes the launcher display name of Twitch.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_TWITCH)
    category(CATEGORY_SYSTEM)
    dependsOn(twitchSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    val customAppName by stringOption(
        key = "customAppName",
        default = "Twitch X0R",
        title = "Custom app name",
        description = "Launcher display name (default: Twitch X0R).",
    )

    execute {
        markTwitchFeatureApplied(TwitchFeatureId.CUSTOM_APP_NAME)
        val label = customAppName?.trim().takeUnless { it.isNullOrEmpty() } ?: "Twitch X0R"
        document("AndroidManifest.xml").use { doc ->
            val apps = doc.getElementsByTagName("application")
            if (apps.length > 0) (apps.item(0) as Element).setAttribute("android:label", label)
        }
    }
}

// 18. Change Package Name (Side-by-Side Clone)
@Suppress("unused")
val twitchChangePackageNamePatch = patch(
    name = "Change package name (Side-by-side clone)",
    description = "Installs Twitch X0R alongside official Twitch by rewriting package name, provider authorities, and custom permissions.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_TWITCH)
    category(CATEGORY_SYSTEM)
    dependsOn(twitchSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    val clonePackageName by stringOption(
        key = "clonePackageName",
        default = "tv.twitch.android.app.x0r",
        title = "Clone package name",
        description = "Unique Android package name for side-by-side install (default: tv.twitch.android.app.x0r).",
    )

    execute {
        markTwitchFeatureApplied(TwitchFeatureId.CHANGE_PACKAGE_NAME)
        val target = clonePackageName?.trim().takeUnless { it.isNullOrEmpty() } ?: "tv.twitch.android.app.x0r"
        if (!TWC_PKG_REGEX.matches(target)) throw PatchException("Invalid clonePackageName: '$target'")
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
