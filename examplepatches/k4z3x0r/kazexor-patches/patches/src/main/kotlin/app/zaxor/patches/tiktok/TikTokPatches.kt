// patches/src/main/kotlin/app/zaxor/patches/tiktok/TikTokPatches.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / 20 Non-Root Policy-Clean Patches for TikTok X0R
// GPL-3.0 credits: SysAdminDoc/hushfeed (89a84da), icysymmetra/tiktok-patches-for-morphe (8759b34), MorpheApp

package app.zaxor.patches.tiktok

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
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
import app.zaxor.patches.tiktok.shared.TikTokConstants.CATEGORY_ADS
import app.zaxor.patches.tiktok.shared.TikTokConstants.CATEGORY_FEED
import app.zaxor.patches.tiktok.shared.TikTokConstants.CATEGORY_SETTINGS
import app.zaxor.patches.tiktok.shared.TikTokConstants.CATEGORY_SYSTEM
import app.zaxor.patches.tiktok.shared.TikTokConstants.COMPATIBILITY_TIKTOK
import app.zaxor.patches.tiktok.shared.TikTokConstants.CORE_CLASS
import app.zaxor.patches.tiktok.shared.TikTokConstants.EXTENSION_FILE
import app.zaxor.patches.tiktok.shared.TikTokConstants.SETTINGS_ACTIVITY_CLASS
import app.zaxor.patches.tiktok.shared.TikTokFeatureId
import app.zaxor.patches.shared.attachVerifiedSettingsHubManifest
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import org.w3c.dom.Attr
import org.w3c.dom.Element

private val TT_PKG_REGEX = Regex("^[a-zA-Z][a-zA-Z0-9_]*(\\.[a-zA-Z][a-zA-Z0-9_]*)+$")

private fun ttLocalRegs(m: Method): Int {
    val impl = m.implementation ?: return 0
    val paramRegs = m.parameterTypes.sumOf { if (it == "J" || it == "D") 2 else 1 } +
        if (AccessFlags.STATIC.isSet(m.accessFlags)) 0 else 1
    return (impl.registerCount - paramRegs).coerceAtLeast(0)
}

private fun resolveTikTokAppOnCreate(): MutableMethod {
    val candidates = listOf(
        "Lcom/ss/android/ugc/aweme/app/host/AwemeHostApplication;",
        "Lcom/zhiliaoapp/musically/go/mini/MiniApplication;",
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
            mutRoot.type, "onCreate", emptyList(), "V", AccessFlags.PUBLIC.value,
            null, null, MutableMethodImplementation(3),
        ).toMutable().apply {
            addInstructions(0, "invoke-super { p0 }, $superType->onCreate()V\nreturn-void")
        }
        mutRoot.methods.add(synth)
        return mutRoot.methods.first { it.name == "onCreate" && it.parameterTypes.isEmpty() && it.returnType == "V" }
    }
    var fallback: ClassDef? = null
    classDefForEach { cls ->
        if (fallback == null && cls.superclass == "Landroid/app/Application;" &&
            cls.methods.any { it.name == "onCreate" && it.parameterTypes.isEmpty() && it.returnType == "V" }
        ) fallback = cls
    }
    val chosen = fallback ?: throw PatchException("TikTok X0R: Could not locate Application.onCreate().")
    return mutableClassDefBy(chosen.type).methods.first { it.name == "onCreate" && it.parameterTypes.isEmpty() && it.returnType == "V" }
}

private fun resolveTikTokBootstrap(): MutableMethod {
    val onCreate = resolveTikTokAppOnCreate()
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

private fun markTikTokFeatureApplied(featureId: String) {
    val boot = resolveTikTokBootstrap()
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
internal object TtFeedItemsFingerprint : Fingerprint(
    definingClass = "Lcom/ss/android/ugc/aweme/feed/model/FeedItemList;",
    name = "getItems",
    returnType = "Ljava/util/List;",
    parameters = emptyList(),
)

internal object TtShareUrlSanitizeFingerprint : Fingerprint(
    returnType = "Ljava/lang/String;",
    strings = listOf("utm_campaign", "share_link_id"),
)

internal object TtForceHdrOffFingerprint : Fingerprint(
    definingClass = "Lcom/ss/android/ugc/aweme/video/simplayer/PlayerConfigImpl;",
    name = "isForceHdrOff",
    returnType = "Z",
    parameters = emptyList(),
)

internal object TtVideoLoopingFingerprint : Fingerprint(
    definingClass = "Lcom/ss/ttvideoengine/TTVideoEngine;",
    name = "setLooping",
    returnType = "V",
    parameters = listOf("Z"),
)

internal object TtExactCountsFingerprint : Fingerprint(
    returnType = "Ljava/lang/String;",
    parameters = listOf("J"),
    strings = listOf("1.0M", "1.0B"),
)

internal object TtPitayaInitFingerprint : Fingerprint(
    strings = listOf("com.ss.android.ugc.aweme.pitaya.PitayaPluginImpl"),
)

internal object TtPoiBindFingerprint : Fingerprint(
    strings = listOf("PoiAnchorView2", "bindData"),
    returnType = "V",
)

// 1. Settings Hub
@Suppress("unused")
val tiktokSettingsMenuPatch = patch(
    name = "TikTok X0R Settings Hub",
    description = "Embeds the Aurora X0R v4.0 Control Hub (96 global languages, 9 RTL, 5-mode Theme Studio, Support Center, live toggles, OLED Night Dimmer & hook diagnostics) with floating X0R pill and zaxor-tiktok://settings deep link.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TIKTOK)
    category(CATEGORY_SETTINGS)
    extendWith(EXTENSION_FILE)

    execute {
        resolveTikTokBootstrap()

        classDefByOrNull("Lcom/ss/android/ugc/aweme/main/MainActivity;")?.let {
            val mutMain = mutableClassDefBy("Lcom/ss/android/ugc/aweme/main/MainActivity;")
            mutMain.methods.firstOrNull {
                it.name == "onNewIntent" && it.parameterTypes.size == 1 && it.parameterTypes[0] == "Landroid/content/Intent;"
            }?.addInstruction(
                0,
                "invoke-static/range { p0 .. p1 }, $CORE_CLASS->onActivityNewIntent(Landroid/app/Activity;Landroid/content/Intent;)V",
            )
        }

        document("AndroidManifest.xml").use { doc ->
            attachVerifiedSettingsHubManifest(doc, "zaxor-tiktok", SETTINGS_ACTIVITY_CLASS)
        }
    }
}

// 2. Block Feed Ads
@Suppress("unused")
val tiktokBlockFeedAdsPatch = patch(
    name = "Block feed ads & sponsored cards",
    description = "Filters sponsored Aweme feed items and paid ad cards from FeedItemList.getItems(). Toggleable live in the X0R Hub.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TIKTOK)
    category(CATEGORY_ADS)
    dependsOn(tiktokSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markTikTokFeatureApplied(TikTokFeatureId.BLOCK_FEED_ADS)
        TtFeedItemsFingerprint.methodOrNull?.let { m ->
            val insns = m.instructions.toList()
            for (i in insns.indices.reversed()) {
                if (insns[i].opcode == Opcode.RETURN_OBJECT) {
                    val reg = (insns[i] as OneRegisterInstruction).registerA
                    m.replaceInstruction(
                        i,
                        "invoke-static/range { v$reg .. v$reg }, $CORE_CLASS->filterFeedItems(Ljava/util/List;)Ljava/util/List;",
                    )
                    m.addInstructions(
                        i + 1,
                        """
                            move-result-object v$reg
                            return-object v$reg
                        """.trimIndent(),
                    )
                }
            }
        }
    }
}

// 3. Skip Splash & TopView Ads
@Suppress("unused")
val tiktokSkipSplashAdsPatch = patch(
    name = "Skip splash & TopView ads",
    description = "Stops SplashAdManager, TopView, and RealTimeSplash ad preload tasks cleanly at launch. Toggleable live in the X0R Hub.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TIKTOK)
    category(CATEGORY_ADS)
    dependsOn(tiktokSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markTikTokFeatureApplied(TikTokFeatureId.SKIP_SPLASH_ADS)
        val splashTasks = listOf(
            "SplashAdManagerPreloadTask;",
            "TopViewPreloadTask;",
            "RealTimeSplashTask;",
            "SplashAdManagerPreloadTaskEntry;",
        )
        val matched = mutableListOf<String>()
        classDefForEach { cls ->
            if (splashTasks.any { cls.type.endsWith(it) }) matched += cls.type
        }
        for (clsType in matched) {
            val mutCls = mutableClassDefBy(clsType)
            for (m in mutCls.methods) {
                if (m.name == "run" && m.returnType == "V" && ttLocalRegs(m) >= 1) {
                    val orig = m.getInstruction(0)
                    m.addInstructionsWithLabels(
                        0,
                        """
                            invoke-static {}, $CORE_CLASS->isSkipSplashAdsActive()Z
                            move-result v0
                            if-eqz v0, :tt_allow_splash
                            return-void
                        """.trimIndent(),
                        ExternalLabel("tt_allow_splash", orig),
                    )
                }
            }
        }
    }
}

// 4. Disable Telemetry & AppLog
@Suppress("unused")
val tiktokDisableTelemetryPatch = patch(
    name = "Disable telemetry & AppLog",
    description = "Blocks ByteDance AppLog tracking events, AppsFlyer init, and AD_ID/AdServices permissions. Toggleable live in the X0R Hub.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TIKTOK)
    category(CATEGORY_ADS)
    dependsOn(tiktokSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markTikTokFeatureApplied(TikTokFeatureId.DISABLE_TELEMETRY)
        for (clsName in listOf("Lcom/bytedance/applog/AppLog;", "Lcom/appsflyer/AppsFlyerLib;")) {
            if (classDefByOrNull(clsName) == null) continue
            val mutCls = mutableClassDefBy(clsName)
            for (m in mutCls.methods) {
                if (m.name in setOf("onEvent", "onEventV3", "start") && m.returnType == "V" && ttLocalRegs(m) >= 1) {
                    val orig = m.getInstruction(0)
                    m.addInstructionsWithLabels(
                        0,
                        """
                            invoke-static {}, $CORE_CLASS->isDisableTelemetryActive()Z
                            move-result v0
                            if-eqz v0, :tt_allow_log_${m.name}
                            return-void
                        """.trimIndent(),
                        ExternalLabel("tt_allow_log_${m.name}", orig),
                    )
                }
            }
        }
        document("AndroidManifest.xml").use { doc ->
            val perms = setOf(
                "com.google.android.gms.permission.AD_ID",
                "android.permission.ACCESS_ADSERVICES_AD_ID",
                "android.permission.ACCESS_ADSERVICES_ATTRIBUTION",
                "android.permission.ACCESS_ADSERVICES_TOPICS",
                "android.permission.ACCESS_ADSERVICES_CUSTOM_AUDIENCE",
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

// 5. Sanitize Sharing Links
@Suppress("unused")
val tiktokSanitizeLinksPatch = patch(
    name = "Sanitize sharing links",
    description = "Strips utm_*, _t, _r, checksum, share_link_id, and sec_uid tracking parameters from shared links. Toggleable live in the X0R Hub.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TIKTOK)
    category(CATEGORY_ADS)
    dependsOn(tiktokSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markTikTokFeatureApplied(TikTokFeatureId.SANITIZE_LINKS)
        TtShareUrlSanitizeFingerprint.methodOrNull?.let { m ->
            val insns = m.instructions.toList()
            for (i in insns.indices.reversed()) {
                if (insns[i].opcode == Opcode.RETURN_OBJECT) {
                    val reg = (insns[i] as OneRegisterInstruction).registerA
                    m.replaceInstruction(
                        i,
                        "invoke-static/range { v$reg .. v$reg }, $CORE_CLASS->cleanShareUrl(Ljava/lang/String;)Ljava/lang/String;",
                    )
                    m.addInstructions(
                        i + 1,
                        """
                            move-result-object v$reg
                            return-object v$reg
                        """.trimIndent(),
                    )
                }
            }
        }
    }
}

// 6. Disable On-Device Pitaya AI
@Suppress("unused")
val tiktokDisablePitayaAiPatch = patch(
    name = "Disable on-device Pitaya AI",
    description = "Prevents background Pitaya on-device ML plugin initialization to conserve battery and RAM. Toggleable live in the X0R Hub.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TIKTOK)
    category(CATEGORY_ADS)
    dependsOn(tiktokSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markTikTokFeatureApplied(TikTokFeatureId.DISABLE_PITAYA_AI)
        TtPitayaInitFingerprint.methodOrNull?.let { m ->
            if (m.returnType == "V" && ttLocalRegs(m) >= 1) {
                val orig = m.getInstruction(0)
                m.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static {}, $CORE_CLASS->isDisablePitayaActive()Z
                        move-result v0
                        if-eqz v0, :tt_allow_pitaya
                        return-void
                    """.trimIndent(),
                    ExternalLabel("tt_allow_pitaya", orig),
                )
            }
        }
    }
}

// 7. Play SDR Instead of HDR
@Suppress("unused")
val tiktokForceSdrPatch = patch(
    name = "Play SDR instead of HDR",
    description = "Opt-in toggle preventing automatic HDR screen brightness spikes on OLED devices. Toggleable live in the X0R Hub.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_TIKTOK)
    category(CATEGORY_FEED)
    dependsOn(tiktokSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markTikTokFeatureApplied(TikTokFeatureId.FORCE_SDR)
        TtForceHdrOffFingerprint.methodOrNull?.let { m ->
            if (ttLocalRegs(m) >= 1) {
                val orig = m.getInstruction(0)
                m.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static {}, $CORE_CLASS->isForceSdrActive()Z
                        move-result v0
                        if-eqz v0, :tt_allow_hdr
                        const/4 v0, 0x1
                        return v0
                    """.trimIndent(),
                    ExternalLabel("tt_allow_hdr", orig),
                )
            }
        }
    }
}

// 8. Stop Video Looping
@Suppress("unused")
val tiktokStopLoopingPatch = patch(
    name = "Stop video looping",
    description = "Opt-in toggle disabling infinite auto-looping in TTVideoEngine. Toggleable live in the X0R Hub.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_TIKTOK)
    category(CATEGORY_FEED)
    dependsOn(tiktokSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markTikTokFeatureApplied(TikTokFeatureId.STOP_LOOPING)
        TtVideoLoopingFingerprint.methodOrNull?.let { m ->
            m.addInstructions(
                0,
                """
                    invoke-static/range { p1 .. p1 }, $CORE_CLASS->overrideLooping(Z)Z
                    move-result p1
                """.trimIndent(),
            )
        }
    }
}

// 9. Play Original Audio (No Auto-Dubbing)
@Suppress("unused")
val tiktokOriginalAudioPatch = patch(
    name = "Play original audio (Disable auto-dubbing)",
    description = "Disables automatic AI TTS dubbing tracks so creators stay in their original voice. Toggleable live in the X0R Hub.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TIKTOK)
    category(CATEGORY_FEED)
    dependsOn(tiktokSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markTikTokFeatureApplied(TikTokFeatureId.ORIGINAL_AUDIO)
        val targets = listOf(
            "Lcom/ss/android/ugc/aweme/feed/model/Audio;" to "getTtsInfos",
            "Lcom/ss/android/ugc/aweme/feed/model/Aweme;" to "getTranslatedVideo",
        )
        for ((clsName, mName) in targets) {
            if (classDefByOrNull(clsName) == null) continue
            val mut = mutableClassDefBy(clsName)
            mut.methods.firstOrNull { it.name == mName && it.parameterTypes.isEmpty() && it.returnType.startsWith("L") }?.let { m ->
                if (ttLocalRegs(m) >= 1) {
                    val orig = m.getInstruction(0)
                    m.addInstructionsWithLabels(
                        0,
                        """
                            invoke-static {}, $CORE_CLASS->isOriginalAudioActive()Z
                            move-result v0
                            if-eqz v0, :tt_allow_dub
                            const/4 v0, 0x0
                            return-object v0
                        """.trimIndent(),
                        ExternalLabel("tt_allow_dub", orig),
                    )
                }
            }
        }
    }
}

// 10. Block Popups & Floating Pendants
@Suppress("unused")
val tiktokBlockPopupsPatch = patch(
    name = "Block popups & floating pendants",
    description = "Suppresses PopSuite promo dialogs and floating reward pendants. Toggleable live in the X0R Hub.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TIKTOK)
    category(CATEGORY_ADS)
    dependsOn(tiktokSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markTikTokFeatureApplied(TikTokFeatureId.BLOCK_POPUPS)
        val matched = mutableListOf<String>()
        classDefForEach { cls ->
            if (cls.type.endsWith("PopSuiteManagerService;")) matched += cls.type
        }
        for (clsType in matched) {
            val mut = mutableClassDefBy(clsType)
            for (m in mut.methods) {
                if (m.name == "popSuiteTriggerPopupInternal" && m.returnType == "V" && ttLocalRegs(m) >= 1) {
                    val orig = m.getInstruction(0)
                    m.addInstructionsWithLabels(
                        0,
                        """
                            invoke-static {}, $CORE_CLASS->isBlockPopupsActive()Z
                            move-result v0
                            if-eqz v0, :tt_allow_popup
                            return-void
                        """.trimIndent(),
                        ExternalLabel("tt_allow_popup", orig),
                    )
                }
            }
        }
    }
}

// 11. Hide POI & Promo Overlays
@Suppress("unused")
val tiktokHidePoiOverlaysPatch = patch(
    name = "Hide POI & promo overlays",
    description = "Declutters location POI anchor chips over feed videos. Toggleable live in the X0R Hub.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TIKTOK)
    category(CATEGORY_FEED)
    dependsOn(tiktokSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markTikTokFeatureApplied(TikTokFeatureId.HIDE_POI_OVERLAYS)
        TtPoiBindFingerprint.methodOrNull?.let { m ->
            if (ttLocalRegs(m) >= 1) {
                val orig = m.getInstruction(0)
                m.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static {}, $CORE_CLASS->isHidePoiOverlaysActive()Z
                        move-result v0
                        if-eqz v0, :tt_allow_poi
                        return-void
                    """.trimIndent(),
                    ExternalLabel("tt_allow_poi", orig),
                )
            }
        }
    }
}

// 12–13. Hide Shop/LIVE & Hide AI-Generated Content (Wired via FeedItemList filter)
@Suppress("unused")
val tiktokHideShopLivePatch = patch(
    name = "Hide Shop & LIVE feed cards",
    description = "Filters TikTok Shop product cards and unfollowed LIVE streams out of the feed. Toggleable live in the X0R Hub.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TIKTOK)
    category(CATEGORY_FEED)
    dependsOn(tiktokBlockFeedAdsPatch)
    extendWith(EXTENSION_FILE)
    execute { markTikTokFeatureApplied(TikTokFeatureId.HIDE_SHOP_LIVE) }
}

@Suppress("unused")
val tiktokHideAiContentPatch = patch(
    name = "Hide AI-generated content",
    description = "Opt-in filter hiding feed videos flagged with AIGC / AI-generated disclosure metadata. Toggleable live in the X0R Hub.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_TIKTOK)
    category(CATEGORY_FEED)
    dependsOn(tiktokBlockFeedAdsPatch)
    extendWith(EXTENSION_FILE)
    execute { markTikTokFeatureApplied(TikTokFeatureId.HIDE_AI_CONTENT) }
}

// 14. Show Exact Counts
@Suppress("unused")
val tiktokExactCountsPatch = patch(
    name = "Show exact counts",
    description = "Displays exact unrounded like, comment, and view counts instead of abbreviated K/M counters. Toggleable live in the X0R Hub.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TIKTOK)
    category(CATEGORY_FEED)
    dependsOn(tiktokSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markTikTokFeatureApplied(TikTokFeatureId.EXACT_COUNTS)
        TtExactCountsFingerprint.methodOrNull?.let { m ->
            if (AccessFlags.STATIC.isSet(m.accessFlags) && ttLocalRegs(m) >= 1) {
                val orig = m.getInstruction(0)
                m.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static {}, $CORE_CLASS->isExactCountsActive()Z
                        move-result v0
                        if-eqz v0, :tt_stock_count
                        invoke-static/range { p0 .. p1 }, $CORE_CLASS->formatExactCount(J)Ljava/lang/String;
                        move-result-object v0
                        return-object v0
                    """.trimIndent(),
                    ExternalLabel("tt_stock_count", orig),
                )
            }
        }
    }
}

// 15. Picture-in-Picture Support
@Suppress("unused")
val tiktokPipSupportPatch = patch(
    name = "Picture-in-Picture support",
    description = "Enables Android Picture-in-Picture manifest flags on TikTok's MainActivity.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TIKTOK)
    category(CATEGORY_FEED)
    dependsOn(tiktokSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markTikTokFeatureApplied(TikTokFeatureId.PIP_SUPPORT)
        document("AndroidManifest.xml").use { doc ->
            val acts = doc.getElementsByTagName("activity")
            for (i in 0 until acts.length) {
                val act = acts.item(i) as Element
                if (act.getAttribute("android:name").endsWith("MainActivity")) {
                    act.setAttribute("android:supportsPictureInPicture", "true")
                    act.setAttribute("android:resizeableActivity", "true")
                }
            }
        }
    }
}

// 18–20. High Refresh Rate, AMOLED/Night Dimmer, Keep Awake
@Suppress("unused")
val tiktokHighRefreshRatePatch = patch(
    name = "High refresh rate (120Hz)",
    description = "Requests the highest supported display refresh rate mode for smooth feed scrolling.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TIKTOK)
    category(CATEGORY_FEED)
    dependsOn(tiktokSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markTikTokFeatureApplied(TikTokFeatureId.HIGH_REFRESH_RATE) }
}

@Suppress("unused")
val tiktokAmoledNightComfortPatch = patch(
    name = "AMOLED bars & OLED Night Dimmer",
    description = "Applies pure black navigation bars and an adjustable warm amber eye-protection overlay (0–65%).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TIKTOK)
    category(CATEGORY_FEED)
    dependsOn(tiktokSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markTikTokFeatureApplied(TikTokFeatureId.AMOLED_NIGHT_COMFORT) }
}

@Suppress("unused")
val tiktokKeepScreenAwakePatch = patch(
    name = "Keep screen awake",
    description = "Opt-in toggle preventing display dimming while browsing feeds.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_TIKTOK)
    category(CATEGORY_FEED)
    dependsOn(tiktokSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markTikTokFeatureApplied(TikTokFeatureId.KEEP_SCREEN_AWAKE) }
}

// 21. Custom App Name
@Suppress("unused")
val tiktokCustomAppNamePatch = patch(
    name = "Custom app name",
    description = "Changes the launcher display name of TikTok.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_TIKTOK)
    category(CATEGORY_SYSTEM)
    dependsOn(tiktokSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    val customAppName by stringOption(
        key = "customAppName",
        default = "TikTok X0R",
        title = "Custom app name",
        description = "Launcher display name (default: TikTok X0R).",
    )

    execute {
        markTikTokFeatureApplied(TikTokFeatureId.CUSTOM_APP_NAME)
        val label = customAppName?.trim().takeUnless { it.isNullOrEmpty() } ?: "TikTok X0R"
        document("AndroidManifest.xml").use { doc ->
            val apps = doc.getElementsByTagName("application")
            if (apps.length > 0) (apps.item(0) as Element).setAttribute("android:label", label)
        }
    }
}

// 22. Change Package Name (Side-by-Side Clone)
@Suppress("unused")
val tiktokChangePackageNamePatch = patch(
    name = "Change package name (Side-by-side clone)",
    description = "Installs TikTok X0R alongside official TikTok by rewriting package name, provider authorities, and custom permissions.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_TIKTOK)
    category(CATEGORY_SYSTEM)
    dependsOn(tiktokSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    val clonePackageName by stringOption(
        key = "clonePackageName",
        default = "com.zhiliaoapp.musically.x0r",
        title = "Clone package name",
        description = "Unique Android package name for side-by-side install (default: com.zhiliaoapp.musically.x0r).",
    )

    execute {
        markTikTokFeatureApplied(TikTokFeatureId.CHANGE_PACKAGE_NAME)
        val target = clonePackageName?.trim().takeUnless { it.isNullOrEmpty() } ?: "com.zhiliaoapp.musically.x0r"
        if (!TT_PKG_REGEX.matches(target)) throw PatchException("Invalid clonePackageName: '$target'")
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
