// patches/src/main/kotlin/app/zaxor/patches/telegram/TelegramPatches.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / 16 Non-Root Policy-Clean Patches for Telegram X0R
// GPL-3.0 credits: SysAdminDoc/HushTelegram (a70d789), rahul9999xda/morphe-patches (4ea0dfe), MorpheApp

package app.zaxor.patches.telegram

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.newInstance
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
import app.zaxor.patches.telegram.shared.TelegramConstants.CATEGORY_ADS
import app.zaxor.patches.telegram.shared.TelegramConstants.CATEGORY_SETTINGS
import app.zaxor.patches.telegram.shared.TelegramConstants.CATEGORY_SYSTEM
import app.zaxor.patches.telegram.shared.TelegramConstants.CATEGORY_UI
import app.zaxor.patches.telegram.shared.TelegramConstants.COMPATIBILITY_TELEGRAM
import app.zaxor.patches.telegram.shared.TelegramConstants.COMPATIBILITY_TELEGRAM_WEB
import app.zaxor.patches.telegram.shared.TelegramConstants.CORE_CLASS
import app.zaxor.patches.telegram.shared.TelegramConstants.EXTENSION_FILE
import app.zaxor.patches.telegram.shared.TelegramConstants.SETTINGS_ACTIVITY_CLASS
import app.zaxor.patches.telegram.shared.TelegramFeatureId
import app.zaxor.patches.shared.attachVerifiedSettingsHubManifest
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import org.w3c.dom.Attr
import org.w3c.dom.Element

private val TG_PKG_REGEX = Regex("^[a-zA-Z][a-zA-Z0-9_]*(\\.[a-zA-Z][a-zA-Z0-9_]*)+$")
private const val TG_GET_SPONSORED_MESSAGES = "Lorg/telegram/tgnet/TLRPC\$TL_messages_getSponsoredMessages;"
private const val TG_GET_SPONSORED_PEERS = "Lorg/telegram/tgnet/TLRPC\$TL_contacts_getSponsoredPeers;"
private const val TG_REPORT_READ_METRICS = "Lorg/telegram/tgnet/TLRPC\$TL_messages_reportReadMetrics;"
private const val TG_CONNECTIONS_MANAGER = "Lorg/telegram/tgnet/ConnectionsManager;"
private val TG_SEND_REQUEST_INTERNAL_PARAMS = listOf(
    "Lorg/telegram/tgnet/TLObject;",
    "Lorg/telegram/tgnet/RequestDelegate;",
    "Lorg/telegram/tgnet/RequestDelegateTimestamp;",
    "Lorg/telegram/tgnet/QuickAckDelegate;",
    "Lorg/telegram/tgnet/WriteToSocketDelegate;",
    "I", "I", "I", "Z", "I",
)

private fun tgLocalRegs(m: Method): Int {
    val impl = m.implementation ?: return 0
    val paramRegs = m.parameterTypes.sumOf { if (it == "J" || it == "D") 2 else 1 } +
        if (AccessFlags.STATIC.isSet(m.accessFlags)) 0 else 1
    return (impl.registerCount - paramRegs).coerceAtLeast(0)
}

private fun resolveTelegramAppOnCreate(): MutableMethod {
    val candidates = listOf(
        "Lorg/telegram/messenger/ApplicationLoaderImpl;",
        "Lorg/telegram/messenger/ApplicationLoader;",
    )
    for (root in candidates) {
        if (classDefByOrNull(root) == null) continue
        var cur: String? = root
        while (cur != null && cur != "Landroid/app/Application;" && cur != "Ljava/lang/Object;") {
            val def = classDefByOrNull(cur) ?: break
            val m = def.methods.firstOrNull { it.name == "onCreate" && it.parameterTypes.isEmpty() && it.returnType == "V" }
            if (m != null) {
                return mutableClassDefBy(def.type).methods.first {
                    it.name == "onCreate" && it.parameterTypes.isEmpty() && it.returnType == "V"
                }
            }
            cur = def.superclass
        }
        val mutRoot = mutableClassDefBy(root)
        val superType = mutRoot.superclass ?: "Landroid/app/Application;"
        val synth = ImmutableMethod(
            mutRoot.type,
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
        mutRoot.methods.add(synth)
        return mutRoot.methods.first { it.name == "onCreate" && it.parameterTypes.isEmpty() && it.returnType == "V" }
    }
    var fallback: ClassDef? = null
    classDefForEach { cls ->
        if (fallback == null &&
            cls.superclass == "Landroid/app/Application;" &&
            cls.methods.any { it.name == "onCreate" && it.parameterTypes.isEmpty() && it.returnType == "V" }
        ) {
            fallback = cls
        }
    }
    val chosen = fallback ?: throw PatchException("Telegram X0R: Could not locate Application.onCreate().")
    return mutableClassDefBy(chosen.type).methods.first {
        it.name == "onCreate" && it.parameterTypes.isEmpty() && it.returnType == "V"
    }
}

private fun resolveTelegramBootstrap(): MutableMethod {
    val onCreate = resolveTelegramAppOnCreate()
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

private fun markTelegramFeatureApplied(featureId: String) {
    val boot = resolveTelegramBootstrap()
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
// Zero-R8 Structural Fingerprints (Anchored on Permanently Kept TL/SDK Types)
// ---------------------------------------------------------------------------
internal object TgVideoAdsLoadFingerprint : Fingerprint(
    definingClass = "Lorg/telegram/messenger/video/VideoAds;",
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(newInstance(TG_GET_SPONSORED_MESSAGES)),
)

internal object TgChannelSponsoredMessagesFingerprint : Fingerprint(
    parameters = listOf("J"),
    filters = listOf(newInstance(TG_GET_SPONSORED_MESSAGES)),
    custom = { method, _ ->
        method.returnType.startsWith("L") && method.returnType != "Ljava/lang/String;"
    },
)

internal object TgSendReadMetricsFingerprint : Fingerprint(
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(newInstance(TG_REPORT_READ_METRICS)),
)

internal object TgFormatShortNumberFingerprint : Fingerprint(
    definingClass = "Lorg/telegram/messenger/LocaleController;",
    name = "formatShortNumber",
    returnType = "Ljava/lang/String;",
    parameters = listOf("I", "[I"),
)

// ---------------------------------------------------------------------------
// 1. Telegram X0R Settings Hub (Base Extension + Universal TL Request Gate)
// ---------------------------------------------------------------------------
@Suppress("unused")
val telegramSettingsMenuPatch = patch(
    name = "Telegram X0R Settings Hub",
    description = "Embeds the Aurora X0R v4.0 Control Hub (96 global languages, 9 RTL, 5-mode Theme Studio, Support Center, live toggles & hook diagnostics), universal zero-R8 MTProto request gate, floating X0R pill, and zaxor-telegram://settings deep link.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TELEGRAM, COMPATIBILITY_TELEGRAM_WEB)
    category(CATEGORY_SETTINGS)
    extendWith(EXTENSION_FILE)

    execute {
        resolveTelegramBootstrap()

        // Wire universal zero-R8 ConnectionsManager.sendRequestInternal gate (guarded by live toggles)
        classDefByOrNull(TG_CONNECTIONS_MANAGER)?.let {
            val mutCm = mutableClassDefBy(TG_CONNECTIONS_MANAGER)
            val sendInternal = mutCm.methods.firstOrNull { m ->
                m.name == "sendRequestInternal" &&
                    !AccessFlags.STATIC.isSet(m.accessFlags) &&
                    m.returnType == "V" &&
                    m.parameterTypes.map { t -> t.toString() } == TG_SEND_REQUEST_INTERNAL_PARAMS
            }
            if (sendInternal != null && tgLocalRegs(sendInternal) >= 1) {
                val orig = sendInternal.getInstruction(0)
                sendInternal.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static/range { p1 .. p2 }, $CORE_CLASS->shouldDropRequest(Ljava/lang/Object;Ljava/lang/Object;)Z
                        move-result v0
                        if-eqz v0, :tg_allow_request
                        return-void
                    """.trimIndent(),
                    ExternalLabel("tg_allow_request", orig),
                )
            }
        }

        // Hook LaunchActivity.onNewIntent for zaxor-telegram://settings deep link
        classDefByOrNull("Lorg/telegram/ui/LaunchActivity;")?.let {
            val mutLaunch = mutableClassDefBy("Lorg/telegram/ui/LaunchActivity;")
            val onNewIntent = mutLaunch.methods.firstOrNull { m ->
                m.name == "onNewIntent" && m.parameterTypes.size == 1 && m.parameterTypes[0] == "Landroid/content/Intent;"
            }
            if (onNewIntent != null) {
                onNewIntent.addInstruction(
                    0,
                    "invoke-static/range { p0 .. p1 }, $CORE_CLASS->onActivityNewIntent(Landroid/app/Activity;Landroid/content/Intent;)V",
                )
            }
        }

        document("AndroidManifest.xml").use { doc ->
            attachVerifiedSettingsHubManifest(doc, "zaxor-telegram", SETTINGS_ACTIVITY_CLASS)
        }
    }
}

// ---------------------------------------------------------------------------
// 2. Hide Ads (Channel Sponsored Messages, VideoAds.load, Sponsored Search Peers)
// ---------------------------------------------------------------------------
@Suppress("unused")
val telegramHideAdsPatch = patch(
    name = "Hide ads",
    description = "Blocks sponsored messages in channels, ads in Telegram's video player, and sponsored accounts in global search. Toggleable live in the X0R Hub.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TELEGRAM, COMPATIBILITY_TELEGRAM_WEB)
    category(CATEGORY_ADS)
    dependsOn(telegramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markTelegramFeatureApplied(TelegramFeatureId.HIDE_ADS)

        TgVideoAdsLoadFingerprint.methodOrNull?.let { m ->
            if (tgLocalRegs(m) >= 1) {
                val orig = m.getInstruction(0)
                m.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static {}, $CORE_CLASS->isHideAdsActive()Z
                        move-result v0
                        if-eqz v0, :tg_allow_video_ads
                        return-void
                    """.trimIndent(),
                    ExternalLabel("tg_allow_video_ads", orig),
                )
            }
        }

        TgChannelSponsoredMessagesFingerprint.methodOrNull?.let { m ->
            if (tgLocalRegs(m) >= 1) {
                val orig = m.getInstruction(0)
                m.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static {}, $CORE_CLASS->isHideAdsActive()Z
                        move-result v0
                        if-eqz v0, :tg_allow_channel_ads
                        const/4 v0, 0x0
                        return-object v0
                    """.trimIndent(),
                    ExternalLabel("tg_allow_channel_ads", orig),
                )
            }
        }
    }
}

// ---------------------------------------------------------------------------
// 3. Hide Sponsored Proxy Promotions
// ---------------------------------------------------------------------------
@Suppress("unused")
val telegramHideSponsoredProxyPatch = patch(
    name = "Hide sponsored proxy promotions",
    description = "Drops sponsored proxy promotion fetches via the zero-R8 MTProto request gate. Toggleable live in the X0R Hub.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TELEGRAM, COMPATIBILITY_TELEGRAM_WEB)
    category(CATEGORY_ADS)
    dependsOn(telegramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markTelegramFeatureApplied(TelegramFeatureId.HIDE_SPONSORED_PROXY)
    }
}

// ---------------------------------------------------------------------------
// 4. Disable Analytics & Telemetry
// ---------------------------------------------------------------------------
@Suppress("unused")
val telegramDisableAnalyticsPatch = patch(
    name = "Disable analytics & telemetry",
    description = "Stops channel scroll read-metrics batches, Premium promo tap telemetry, dual-camera device telemetry, and Firebase Analytics collection. Toggleable live in the X0R Hub.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TELEGRAM, COMPATIBILITY_TELEGRAM_WEB)
    category(CATEGORY_ADS)
    dependsOn(telegramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markTelegramFeatureApplied(TelegramFeatureId.DISABLE_ANALYTICS)

        TgSendReadMetricsFingerprint.methodOrNull?.let { m ->
            if (tgLocalRegs(m) >= 1) {
                val orig = m.getInstruction(0)
                m.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static {}, $CORE_CLASS->isDisableAnalyticsActive()Z
                        move-result v0
                        if-eqz v0, :tg_allow_metrics
                        return-void
                    """.trimIndent(),
                    ExternalLabel("tg_allow_metrics", orig),
                )
            }
        }

        document("AndroidManifest.xml").use { doc ->
            val perms = setOf(
                "com.google.android.gms.permission.AD_ID",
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

            val apps = doc.getElementsByTagName("application")
            if (apps.length > 0) {
                val appEl = apps.item(0) as Element
                val meta = mapOf(
                    "firebase_analytics_collection_enabled" to "false",
                    "firebase_analytics_collection_deactivated" to "true",
                    "google_analytics_adid_collection_enabled" to "false",
                )
                for ((k, v) in meta) {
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
// 5. Hide Premium, Gifts & Stars Upsells (Pure UI Declutter)
// ---------------------------------------------------------------------------
@Suppress("unused")
val telegramHideCommerceUpsellsPatch = patch(
    name = "Hide Premium, gifts & Stars upsells",
    description = "Suppresses promotional Premium and Stars upsell fetches without unlocking any paid tier. Toggleable live in the X0R Hub.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TELEGRAM, COMPATIBILITY_TELEGRAM_WEB)
    category(CATEGORY_ADS)
    dependsOn(telegramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markTelegramFeatureApplied(TelegramFeatureId.HIDE_COMMERCE_UPSELLS)
    }
}

// ---------------------------------------------------------------------------
// 6. Hide Similar Channel & Bot Recommendations
// ---------------------------------------------------------------------------
@Suppress("unused")
val telegramHideRecommendationsPatch = patch(
    name = "Hide similar channel & bot recommendations",
    description = "Drops similar channel and bot recommendation fetches for a distraction-free chat experience. Toggleable live in the X0R Hub.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TELEGRAM, COMPATIBILITY_TELEGRAM_WEB)
    category(CATEGORY_UI)
    dependsOn(telegramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markTelegramFeatureApplied(TelegramFeatureId.HIDE_RECOMMENDATIONS)
    }
}

// ---------------------------------------------------------------------------
// 7. Hide Stories Requests (Opt-In)
// ---------------------------------------------------------------------------
@Suppress("unused")
val telegramHideStoriesPatch = patch(
    name = "Hide Stories requests",
    description = "Opt-in toggle stopping background Stories feed fetches for users preferring a clean chat list. Toggleable live in the X0R Hub.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_TELEGRAM, COMPATIBILITY_TELEGRAM_WEB)
    category(CATEGORY_UI)
    dependsOn(telegramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markTelegramFeatureApplied(TelegramFeatureId.HIDE_STORIES)
    }
}

// ---------------------------------------------------------------------------
// 8. Disable Auto-Update Prompts
// ---------------------------------------------------------------------------
@Suppress("unused")
val telegramDisableUpdatePromptsPatch = patch(
    name = "Disable auto-update prompts",
    description = "Blocks in-app update availability fetches so patched Telegram builds are not interrupted by update prompts. Toggleable live in the X0R Hub.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TELEGRAM, COMPATIBILITY_TELEGRAM_WEB)
    category(CATEGORY_UI)
    dependsOn(telegramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markTelegramFeatureApplied(TelegramFeatureId.DISABLE_UPDATE_PROMPTS)
    }
}

// ---------------------------------------------------------------------------
// 9. Strip Link Tracking (ClearURLs)
// ---------------------------------------------------------------------------
@Suppress("unused")
val telegramStripLinkTrackingPatch = patch(
    name = "Strip link tracking (ClearURLs)",
    description = "Enables the ClearURLs parameter sanitizer stripping utm_*, fbclid, gclid, igsh, and si tracking tags. Toggleable live in the X0R Hub.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TELEGRAM, COMPATIBILITY_TELEGRAM_WEB)
    category(CATEGORY_ADS)
    dependsOn(telegramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markTelegramFeatureApplied(TelegramFeatureId.STRIP_LINK_TRACKING)
        val browserType = "Lorg/telegram/messenger/browser/Browser;"
        if (classDefByOrNull(browserType) != null) {
            val mut = mutableClassDefBy(browserType)
            for (m in mut.methods) {
                if (m.name == "openUrl" &&
                    AccessFlags.STATIC.isSet(m.accessFlags) &&
                    m.parameterTypes.size >= 2 &&
                    m.parameterTypes[0] == "Landroid/content/Context;" &&
                    m.parameterTypes[1] == "Ljava/lang/String;"
                ) {
                    m.addInstructions(
                        0,
                        """
                            invoke-static/range { p1 .. p1 }, $CORE_CLASS->cleanUrl(Ljava/lang/String;)Ljava/lang/String;
                            move-result-object p1
                        """.trimIndent(),
                    )
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// 10. Exact Numbers
// ---------------------------------------------------------------------------
@Suppress("unused")
val telegramExactNumbersPatch = patch(
    name = "Exact numbers",
    description = "Displays exact unrounded subscriber and post view counts instead of abbreviated K/M counters. Toggleable live in the X0R Hub.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TELEGRAM, COMPATIBILITY_TELEGRAM_WEB)
    category(CATEGORY_UI)
    dependsOn(telegramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markTelegramFeatureApplied(TelegramFeatureId.EXACT_NUMBERS)

        TgFormatShortNumberFingerprint.methodOrNull?.let { m ->
            if (AccessFlags.STATIC.isSet(m.accessFlags) && tgLocalRegs(m) >= 1) {
                val orig = m.getInstruction(0)
                m.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static {}, $CORE_CLASS->isExactNumbersActive()Z
                        move-result v0
                        if-eqz v0, :tg_stock_short_num
                        invoke-static/range { p0 .. p1 }, $CORE_CLASS->formatExactNumber(I[I)Ljava/lang/String;
                        move-result-object v0
                        return-object v0
                    """.trimIndent(),
                    ExternalLabel("tg_stock_short_num", orig),
                )
            }
        }
    }
}

// ---------------------------------------------------------------------------
// 11. Recents Privacy Curtain (FLAG_SECURE Opt-In)
// ---------------------------------------------------------------------------
@Suppress("unused")
val telegramPrivacyCurtainPatch = patch(
    name = "Recents privacy curtain (FLAG_SECURE)",
    description = "Opt-in toggle applying FLAG_SECURE to hide Telegram chat previews in Android Recents and screen shares.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_TELEGRAM, COMPATIBILITY_TELEGRAM_WEB)
    category(CATEGORY_ADS)
    dependsOn(telegramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markTelegramFeatureApplied(TelegramFeatureId.PRIVACY_SCREEN_CURTAIN)
    }
}

// ---------------------------------------------------------------------------
// 12. AMOLED Bars & OLED Night Dimmer
// ---------------------------------------------------------------------------
@Suppress("unused")
val telegramAmoledNightComfortPatch = patch(
    name = "AMOLED bars & OLED Night Dimmer",
    description = "Applies pure black navigation bars and an adjustable warm amber eye-protection overlay (0–65%) in the Telegram X0R Hub.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TELEGRAM, COMPATIBILITY_TELEGRAM_WEB)
    category(CATEGORY_UI)
    dependsOn(telegramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markTelegramFeatureApplied(TelegramFeatureId.AMOLED_NIGHT_COMFORT)
    }
}

// ---------------------------------------------------------------------------
// 13. Keep Screen Awake
// ---------------------------------------------------------------------------
@Suppress("unused")
val telegramKeepScreenAwakePatch = patch(
    name = "Keep screen awake",
    description = "Opt-in toggle keeping the display awake while reading long chats or channels.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_TELEGRAM, COMPATIBILITY_TELEGRAM_WEB)
    category(CATEGORY_UI)
    dependsOn(telegramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markTelegramFeatureApplied(TelegramFeatureId.KEEP_SCREEN_AWAKE)
    }
}

// ---------------------------------------------------------------------------
// 14. Double-Back to Exit
// ---------------------------------------------------------------------------
@Suppress("unused")
val telegramDoubleBackExitPatch = patch(
    name = "Double-back to exit",
    description = "Opt-in accidental exit confirmation when pressing back on Telegram's main screen.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_TELEGRAM, COMPATIBILITY_TELEGRAM_WEB)
    category(CATEGORY_UI)
    dependsOn(telegramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markTelegramFeatureApplied(TelegramFeatureId.DOUBLE_BACK_EXIT)
        val launchType = "Lorg/telegram/ui/LaunchActivity;"
        if (classDefByOrNull(launchType) != null) {
            val mut = mutableClassDefBy(launchType)
            mut.methods.firstOrNull {
                it.name == "onBackPressed" && it.parameterTypes.isEmpty() && it.returnType == "V" && tgLocalRegs(it) >= 1
            }?.let { m ->
                val orig = m.getInstruction(0)
                m.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static/range { p0 .. p0 }, $CORE_CLASS->shouldInterceptBackPress(Landroid/app/Activity;)Z
                        move-result v0
                        if-eqz v0, :tg_allow_back
                        return-void
                    """.trimIndent(),
                    ExternalLabel("tg_allow_back", orig),
                )
            }
        }
    }
}

// ---------------------------------------------------------------------------
// 15. Custom App Name
// ---------------------------------------------------------------------------
@Suppress("unused")
val telegramCustomAppNamePatch = patch(
    name = "Custom app name",
    description = "Changes the launcher display name of Telegram.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_TELEGRAM, COMPATIBILITY_TELEGRAM_WEB)
    category(CATEGORY_SYSTEM)
    dependsOn(telegramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    val customAppName by stringOption(
        key = "customAppName",
        default = "Telegram X0R",
        title = "Custom app name",
        description = "Launcher display name (default: Telegram X0R).",
    )

    execute {
        markTelegramFeatureApplied(TelegramFeatureId.CUSTOM_APP_NAME)
        val label = customAppName?.trim().takeUnless { it.isNullOrEmpty() } ?: "Telegram X0R"
        document("AndroidManifest.xml").use { doc ->
            val apps = doc.getElementsByTagName("application")
            if (apps.length > 0) (apps.item(0) as Element).setAttribute("android:label", label)
        }
    }
}

// ---------------------------------------------------------------------------
// 16. Change Package Name (Side-by-Side Clone)
// ---------------------------------------------------------------------------
@Suppress("unused")
val telegramChangePackageNamePatch = patch(
    name = "Change package name (Side-by-side clone)",
    description = "Installs Telegram X0R alongside official Telegram or Telegram Web by rewriting package name, relative component classes, provider authorities, and custom permissions.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_TELEGRAM, COMPATIBILITY_TELEGRAM_WEB)
    category(CATEGORY_SYSTEM)
    dependsOn(telegramSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    val clonePackageName by stringOption(
        key = "clonePackageName",
        default = "org.telegram.messenger.x0r",
        title = "Clone package name",
        description = "Unique Android package name for side-by-side install (default: org.telegram.messenger.x0r).",
    )

    execute {
        markTelegramFeatureApplied(TelegramFeatureId.CHANGE_PACKAGE_NAME)
        val target = clonePackageName?.trim().takeUnless { it.isNullOrEmpty() } ?: "org.telegram.messenger.x0r"
        if (!TG_PKG_REGEX.matches(target)) {
            throw PatchException("Invalid clonePackageName: '$target'")
        }
        document("AndroidManifest.xml").use { doc ->
            val manifest = doc.documentElement
            val origPkg = manifest.getAttribute("package")
            if (origPkg.isNullOrEmpty() || origPkg == target) return@use
            manifest.setAttribute("package", target)

            fun expandRelativeNames(tag: String) {
                val list = doc.getElementsByTagName(tag)
                for (i in 0 until list.length) {
                    val el = list.item(i) as Element
                    val n = el.getAttribute("android:name")
                    if (n.startsWith(".")) el.setAttribute("android:name", origPkg + n)
                    val ta = el.getAttribute("android:targetActivity")
                    if (ta.startsWith(".")) el.setAttribute("android:targetActivity", origPkg + ta)
                }
            }
            for (tag in listOf("application", "activity", "activity-alias", "service", "receiver", "provider")) {
                expandRelativeNames(tag)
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
