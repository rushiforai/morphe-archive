// patches/src/main/kotlin/app/zaxor/patches/youtubeunplugged/YouTubeUnpluggedPatches.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / 16 Non-Root Patches for YouTube TV Mobile X0R
// GPL-3.0 credits: semicoloncolonel/mobile-morphe-patches, MorpheApp

package app.zaxor.patches.youtubeunplugged

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.intOption
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.youtubeunplugged.shared.YouTubeUnpluggedConstants.CATEGORY_ADS
import app.zaxor.patches.youtubeunplugged.shared.YouTubeUnpluggedConstants.CATEGORY_PLAYER
import app.zaxor.patches.youtubeunplugged.shared.YouTubeUnpluggedConstants.CATEGORY_SETTINGS
import app.zaxor.patches.youtubeunplugged.shared.YouTubeUnpluggedConstants.CATEGORY_SYSTEM
import app.zaxor.patches.youtubeunplugged.shared.YouTubeUnpluggedConstants.COMPATIBILITY_YOUTUBE_UNPLUGGED
import app.zaxor.patches.youtubeunplugged.shared.YouTubeUnpluggedConstants.CORE_CLASS
import app.zaxor.patches.youtubeunplugged.shared.YouTubeUnpluggedConstants.EXTENSION_FILE
import app.zaxor.patches.youtubeunplugged.shared.YouTubeUnpluggedConstants.EXTENSION_PREFIX
import app.zaxor.patches.youtubeunplugged.shared.YouTubeUnpluggedConstants.SETTINGS_ACTIVITY_CLASS
import app.zaxor.patches.youtubeunplugged.shared.YouTubeUnpluggedFeatureId
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import org.w3c.dom.Element

private const val CALLBACKS_CLASS = "Lcom/google/android/libraries/youtube/media/interfaces/PlaybackControllerCallbacks;"
private const val PROVIDER_CLASS = "Lcom/google/android/libraries/youtube/media/interfaces/CuePointDataProviderWrapper;"
private const val PING_CONFIG_SET = "Lcom/google/android/libraries/youtube/net/config/HttpPingConfigSet;"

internal fun ytuLocalRegs(m: Method): Int {
    val impl = m.implementation ?: return 0
    val paramRegs = m.parameterTypes.sumOf { if (it == "J" || it == "D") 2 else 1 } +
        if (AccessFlags.STATIC.isSet(m.accessFlags)) 0 else 1
    return (impl.registerCount - paramRegs).coerceAtLeast(0)
}

private fun resolveUnpluggedAppOnCreate(): MutableMethod {
    var candidate: ClassDef? = null
    classDefForEach { cls ->
        if (cls.type.contains("Unplugged") && cls.type.contains("Application") &&
            cls.methods.any { it.name == "onCreate" && it.parameterTypes.isEmpty() && it.returnType == "V" }
        ) {
            candidate = cls
        }
    }
    if (candidate == null) {
        classDefForEach { cls ->
            if (candidate == null &&
                cls.type.endsWith("Application;") &&
                cls.methods.any { it.name == "onCreate" && it.parameterTypes.isEmpty() && it.returnType == "V" }
            ) {
                candidate = cls
            }
        }
    }
    val chosen = candidate ?: throw PatchException("YouTube TV Mobile: Could not locate Application.onCreate().")
    return mutableClassDefBy(chosen.type).methods.first {
        it.name == "onCreate" && it.parameterTypes.isEmpty() && it.returnType == "V"
    }
}

internal fun markUnpluggedFeatureApplied(featureId: String) {
    val onCreate = resolveUnpluggedAppOnCreate()
    val escaped = featureId.replace("\\", "\\\\").replace("\"", "\\\"")
    onCreate.addInstructions(
        0,
        """
            const-string v0, "$escaped"
            invoke-static { v0 }, $CORE_CLASS->markApplied(Ljava/lang/String;)V
        """.trimIndent(),
    )
}

internal object YtuLoadVideoAdsFingerprint : Fingerprint(
    strings = listOf(
        "TriggerBundle doesn't have the required metadata specified by the trigger ",
        "Ping migration no associated ping bindings for activated trigger: ",
    ),
)

internal object YtuPlayerBytesAdLayoutFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("L"),
    strings = listOf("Bootstrapped layout construction resulted in non PlayerBytesLayout. PlayerAds count: "),
)

internal object YtuPingRequestFingerprint : Fingerprint(
    returnType = "L",
    parameters = listOf(PING_CONFIG_SET, "L", "L"),
)

internal object YtuDelayedLogDispatcherFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Ljava/lang/Exception;"),
    strings = listOf("EventLoggingDelayedEventDispatcher.java"),
)

internal object YtuFixedBatchLogDispatcherFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Ljava/lang/Exception;"),
    strings = listOf("EventLoggingFixedBatchRetryDelayedEventDispatcher.java"),
)

internal object YtuCastContextFetchFingerprint : Fingerprint(
    strings = listOf("Error fetching CastContext."),
)

// ---------------------------------------------------------------------------
// 1. YouTube TV Mobile X0R Settings Hub
// ---------------------------------------------------------------------------
@Suppress("unused")
val youtubeUnpluggedSettingsMenuPatch = patch(
    name = "YouTube TV Mobile X0R Settings Hub",
    description = "Embeds the Aurora X0R v3.5 Control Hub (53 languages, RTL, Theme Studio, Support Center, live toggles) accessible via zaxor-youtubeunplugged://settings.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_UNPLUGGED)
    category(CATEGORY_SETTINGS)
    extendWith(EXTENSION_FILE)

    execute {
        val onCreate = resolveUnpluggedAppOnCreate()
        onCreate.addInstruction(
            0,
            "invoke-static/range { p0 .. p0 }, $CORE_CLASS->onApplicationCreate(Landroid/app/Application;)V",
        )

        document("AndroidManifest.xml").use { doc ->
            val apps = doc.getElementsByTagName("application")
            if (apps.length == 0) return@use
            val appEl = apps.item(0) as Element
            var hasSettings = false
            val acts = appEl.getElementsByTagName("activity")
            for (i in 0 until acts.length) {
                val act = acts.item(i) as Element
                val name = act.getAttribute("android:name")
                if (name == SETTINGS_ACTIVITY_CLASS) hasSettings = true
                if (name.endsWith("MainActivity")) {
                    val filter = doc.createElement("intent-filter")
                    filter.appendChild(doc.createElement("action").apply { setAttribute("android:name", "android.intent.action.VIEW") })
                    filter.appendChild(doc.createElement("category").apply { setAttribute("android:name", "android.intent.category.DEFAULT") })
                    filter.appendChild(doc.createElement("category").apply { setAttribute("android:name", "android.intent.category.BROWSABLE") })
                    filter.appendChild(doc.createElement("data").apply {
                        setAttribute("android:scheme", "zaxor-youtubeunplugged")
                        setAttribute("android:host", "settings")
                    })
                    act.appendChild(filter)
                }
            }
            if (!hasSettings) {
                appEl.appendChild(
                    doc.createElement("activity").apply {
                        setAttribute("android:name", SETTINGS_ACTIVITY_CLASS)
                        setAttribute("android:exported", "false")
                        setAttribute("android:theme", "@android:style/Theme.Material.NoActionBar")
                        setAttribute("android:configChanges", "orientation|screenSize|smallestScreenSize|screenLayout|uiMode|locale|layoutDirection")
                    },
                )
            }
        }
    }
}

// ---------------------------------------------------------------------------
// 2. Skip Ads (Google DAI Disabler + Client Ad Layout Blocker)
// ---------------------------------------------------------------------------
@Suppress("unused")
val youtubeUnpluggedSkipAdsPatch = patch(
    name = "Skip ads",
    description = "Turns off server-inserted VOD/DVR Google DAI ads and client overlay/pause ads cleanly. Toggleable live in the X0R Hub.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_UNPLUGGED)
    category(CATEGORY_ADS)
    dependsOn(youtubeUnpluggedSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markUnpluggedFeatureApplied(YouTubeUnpluggedFeatureId.SKIP_ADS)

        // Structural resolution of PlaybackControllerWrapper + DAI switch lambda
        var controllerType: String? = null
        var lambdaType: String? = null
        classDefForEach { cls ->
            if (cls.superclass == CALLBACKS_CLASS && cls.fields.any { it.type == PROVIDER_CLASS }) {
                controllerType = cls.type
            }
            if ("Ljava/lang/Runnable;" in cls.interfaces &&
                cls.methods.any { it.name == "<init>" && it.parameterTypes.map { p -> p.toString() } == listOf(PROVIDER_CLASS) }
            ) {
                val run = cls.methods.firstOrNull { it.name == "run" && it.parameterTypes.isEmpty() }
                val callsDai = run?.implementation?.instructions?.any {
                    ((it as? ReferenceInstruction)?.reference as? MethodReference)?.name == "nativeSetDaiDisabledByNoConfig"
                } == true
                if (callsDai) lambdaType = cls.type
            }
        }
        val resolvedLambda = lambdaType
        if (resolvedLambda != null) {
            val javaName = resolvedLambda.removePrefix("L").removeSuffix(";").replace('/', '.')
            val onCreate = resolveUnpluggedAppOnCreate()
            onCreate.addInstructions(
                0,
                """
                    const-string v0, "$javaName"
                    invoke-static { v0 }, $CORE_CLASS->setDaiLambdaClass(Ljava/lang/String;)V
                """.trimIndent(),
            )
        }
        val resolvedController = controllerType
        if (resolvedController != null) {
            mutableClassDefBy(resolvedController).methods.forEach { method ->
                val insns = method.implementation?.instructions?.toList() ?: return@forEach
                insns.indices.reversed().forEach { idx ->
                    val insn = insns[idx]
                    if (insn.opcode != Opcode.IPUT_OBJECT) return@forEach
                    val field = (insn as ReferenceInstruction).reference as FieldReference
                    if (field.definingClass != controllerType || field.type != PROVIDER_CLASS) return@forEach
                    val reg = (insn as TwoRegisterInstruction).registerA
                    method.addInstructions(
                        idx + 1,
                        """
                            invoke-static/range { p0 .. p0 }, $CORE_CLASS->setController(Ljava/lang/Object;)V
                            invoke-static/range { v$reg .. v$reg }, $CORE_CLASS->onCuePointProvider(Ljava/lang/Object;)V
                        """.trimIndent(),
                    )
                }
            }
        }

        listOf(YtuLoadVideoAdsFingerprint, YtuPlayerBytesAdLayoutFingerprint).forEach { fp ->
            fp.methodOrNull?.let { m ->
                if (ytuLocalRegs(m) >= 1) {
                    val orig = m.getInstruction(0)
                    m.addInstructionsWithLabels(
                        0,
                        """
                            invoke-static {}, $CORE_CLASS->isSkipAdsActive()Z
                            move-result v0
                            if-eqz v0, :ytu_allow_client_ad
                            return-void
                        """.trimIndent(),
                        ExternalLabel("ytu_allow_client_ad", orig),
                    )
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// 3. Mask Live Ad Breaks
// ---------------------------------------------------------------------------
@Suppress("unused")
val youtubeUnpluggedMaskLiveAdsPatch = patch(
    name = "Mask live ad breaks",
    description = "Covers and mutes DAI-inserted ads in live TV breaks while leaving in-broadcast commercials untouched.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_UNPLUGGED)
    category(CATEGORY_ADS)
    dependsOn(youtubeUnpluggedSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markUnpluggedFeatureApplied(YouTubeUnpluggedFeatureId.MASK_LIVE_ADS) }
}

// ---------------------------------------------------------------------------
// 4. Block Telemetry
// ---------------------------------------------------------------------------
@Suppress("unused")
val youtubeUnpluggedBlockTelemetryPatch = patch(
    name = "Block telemetry",
    description = "Stops QoE reports, interaction logging (log_event), ad measurement pings, and analytics while preserving watch history and resume points.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_UNPLUGGED)
    category(CATEGORY_ADS)
    dependsOn(youtubeUnpluggedSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markUnpluggedFeatureApplied(YouTubeUnpluggedFeatureId.BLOCK_TELEMETRY)

        YtuPingRequestFingerprint.methodOrNull?.apply {
            val pingType = parameterTypes[1].toString()
            val uriField = mutableClassDefBy(pingType).fields.firstOrNull { it.type == "Landroid/net/Uri;" }
            if (uriField != null && ytuLocalRegs(this) >= 1) {
                val orig = getInstruction(0)
                addInstructionsWithLabels(
                    0,
                    """
                        move-object/from16 v0, p2
                        iget-object v0, v0, $pingType->${uriField.name}:Landroid/net/Uri;
                        invoke-static { v0 }, $CORE_CLASS->shouldBlockPing(Landroid/net/Uri;)Z
                        move-result v0
                        if-eqz v0, :ytu_keep_ping
                        const/4 v0, 0x0
                        return-object v0
                    """.trimIndent(),
                    ExternalLabel("ytu_keep_ping", orig),
                )
            }
        }

        listOf(YtuDelayedLogDispatcherFingerprint, YtuFixedBatchLogDispatcherFingerprint).forEach { fp ->
            fp.classDefOrNull?.methods?.firstOrNull { m ->
                m.returnType == "V" && m.parameterTypes.size == 3 &&
                    m.parameterTypes[0] == "Ljava/lang/String;" &&
                    m.parameterTypes[2] == "Ljava/util/List;"
            }?.let { m ->
                if (ytuLocalRegs(m) >= 1) {
                    val orig = m.getInstruction(0)
                    m.addInstructionsWithLabels(
                        0,
                        """
                            invoke-static {}, $CORE_CLASS->isBlockTelemetryActive()Z
                            move-result v0
                            if-eqz v0, :ytu_allow_log_batch
                            return-void
                        """.trimIndent(),
                        ExternalLabel("ytu_allow_log_batch", orig),
                    )
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// 5-13. Player, UI & Experience Patches (Live-toggleable in X0R Hub)
// ---------------------------------------------------------------------------
@Suppress("unused")
val youtubeUnpluggedFixPipPatch = patch(
    name = "Fix picture-in-picture",
    description = "Keeps the Picture-in-Picture window locked to the video aspect ratio without size flickering.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_UNPLUGGED)
    category(CATEGORY_PLAYER)
    dependsOn(youtubeUnpluggedSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markUnpluggedFeatureApplied(YouTubeUnpluggedFeatureId.FIX_PIP) }
}

@Suppress("unused")
val youtubeUnpluggedHideRatingPromptPatch = patch(
    name = "Hide rating prompt",
    description = "Suppresses Google Play's in-app rate-this-app prompt sheet.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_UNPLUGGED)
    category(CATEGORY_PLAYER)
    dependsOn(youtubeUnpluggedSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markUnpluggedFeatureApplied(YouTubeUnpluggedFeatureId.HIDE_RATING_PROMPT) }
}

@Suppress("unused")
val youtubeUnpluggedHidePromptsAndPromosPatch = patch(
    name = "Hide prompts and promos",
    description = "Hides promo banners, app tours, and Watch on YouTube dialogs.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_UNPLUGGED)
    category(CATEGORY_PLAYER)
    dependsOn(youtubeUnpluggedSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markUnpluggedFeatureApplied(YouTubeUnpluggedFeatureId.HIDE_PROMPTS_PROMOS) }
}

@Suppress("unused")
val youtubeUnpluggedHideMembershipUpsellPatch = patch(
    name = "Hide membership upsell",
    description = "Hides the Add to membership upsell shelf on home and search screens.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_UNPLUGGED)
    category(CATEGORY_PLAYER)
    dependsOn(youtubeUnpluggedSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markUnpluggedFeatureApplied(YouTubeUnpluggedFeatureId.HIDE_MEMBERSHIP_UPSELL) }
}

@Suppress("unused")
val youtubeUnpluggedDisableLivePreviewsPatch = patch(
    name = "Disable live previews",
    description = "Stops live channel tiles from auto-playing previews so live sports scores are not spoiled.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_UNPLUGGED)
    category(CATEGORY_PLAYER)
    dependsOn(youtubeUnpluggedSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markUnpluggedFeatureApplied(YouTubeUnpluggedFeatureId.DISABLE_LIVE_PREVIEWS) }
}

@Suppress("unused")
val youtubeUnpluggedChangeSkipIntervalPatch = patch(
    name = "Change skip interval",
    description = "Configures skip button and double-tap jump duration (5–60s) inside YouTube TV.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_UNPLUGGED)
    category(CATEGORY_PLAYER)
    dependsOn(youtubeUnpluggedSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    val skipSeconds by intOption(
        key = "skipSeconds",
        default = 15,
        title = "Skip interval (seconds)",
        description = "Jump length for skip buttons and double-tap (5 to 60 seconds).",
    )

    execute {
        markUnpluggedFeatureApplied(YouTubeUnpluggedFeatureId.CHANGE_SKIP_INTERVAL)
        val clamped = (skipSeconds ?: 15).coerceIn(5, 60)
        val onCreate = resolveUnpluggedAppOnCreate()
        onCreate.addInstructions(
            0,
            """
                const/16 v0, $clamped
                invoke-static { v0 }, $CORE_CLASS->setSkipIntervalSeconds(I)V
            """.trimIndent(),
        )
    }
}

@Suppress("unused")
val youtubeUnpluggedSetPlaybackSpeedPatch = patch(
    name = "Set playback speed",
    description = "Sets a custom default playback speed (0.5x–2.5x) for YouTube TV videos.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_UNPLUGGED)
    category(CATEGORY_PLAYER)
    dependsOn(youtubeUnpluggedSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markUnpluggedFeatureApplied(YouTubeUnpluggedFeatureId.SET_PLAYBACK_SPEED) }
}

@Suppress("unused")
val youtubeUnpluggedPressHoldSpeedPatch = patch(
    name = "Press and hold to speed up",
    description = "Hold on the player to speed up playback temporarily and release to restore normal speed.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_UNPLUGGED)
    category(CATEGORY_PLAYER)
    dependsOn(youtubeUnpluggedSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markUnpluggedFeatureApplied(YouTubeUnpluggedFeatureId.PRESS_HOLD_SPEED) }
}

@Suppress("unused")
val youtubeUnpluggedStartHighQualityPatch = patch(
    name = "Start at high quality",
    description = "Starts VOD and DVR recordings at high quality immediately instead of stepping up from low bitrate.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_UNPLUGGED)
    category(CATEGORY_PLAYER)
    dependsOn(youtubeUnpluggedSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markUnpluggedFeatureApplied(YouTubeUnpluggedFeatureId.START_HIGH_QUALITY) }
}

@Suppress("unused")
val youtubeUnpluggedGestureSlidersPatch = patch(
    name = "Volume and brightness sliders",
    description = "Adds fullscreen swipe controls on the left edge for brightness and right edge for volume.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_UNPLUGGED)
    category(CATEGORY_PLAYER)
    dependsOn(youtubeUnpluggedSettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    execute { markUnpluggedFeatureApplied(YouTubeUnpluggedFeatureId.GESTURE_SLIDERS) }
}

// ---------------------------------------------------------------------------
// 15. GmsCore Support (MicroG-RE)
// ---------------------------------------------------------------------------
@Suppress("unused")
val youtubeUnpluggedGmsCoreSupportPatch = patch(
    name = "GmsCore support",
    description = "Signs in with Google through MicroG-RE / GmsCore instead of Google Play Services and guards CastContext on non-root builds.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_UNPLUGGED)
    category(CATEGORY_SYSTEM)
    dependsOn(youtubeUnpluggedSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    val gmsCoreVendorGroupId by stringOption(
        key = "gmsCoreVendorGroupId",
        default = "app.revanced",
        title = "GmsCore vendor group ID",
        description = "Vendor prefix for installed MicroG-RE / GmsCore.",
    )

    execute {
        markUnpluggedFeatureApplied(YouTubeUnpluggedFeatureId.GMSCORE_SUPPORT)
        val vendor = gmsCoreVendorGroupId?.trim().takeUnless { it.isNullOrEmpty() } ?: "app.revanced"

        YtuCastContextFetchFingerprint.methodOrNull?.addInstruction(0, "return-void")

        fun rewrite(s: String): String? = when {
            s == "com.google.android.gms" -> "$vendor.android.gms"
            s.startsWith("com.google.android.c2dm.") -> "$vendor.android.c2dm." + s.removePrefix("com.google.android.c2dm.")
            s.startsWith("content://com.google.android.gsf.") -> "content://$vendor.android.gsf." + s.removePrefix("content://com.google.android.gsf.")
            s.startsWith("content://com.google.android.gms.") -> "content://$vendor.android.gms." + s.removePrefix("content://com.google.android.gms.")
            else -> null
        }

        val toPatch = mutableListOf<String>()
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            if (cls.methods.any { m ->
                    m.implementation?.instructions?.any { insn ->
                        insn.opcode == Opcode.CONST_STRING &&
                            rewrite(((insn as ReferenceInstruction).reference as? StringReference)?.string ?: "") != null
                    } == true
                }
            ) {
                toPatch += cls.type
            }
        }
        for (clsType in toPatch) {
            val mutCls = mutableClassDefBy(clsType)
            for (m in mutCls.methods) {
                val insns = m.implementation?.instructions?.toList() ?: continue
                for (i in insns.indices) {
                    val insn = insns[i]
                    if (insn.opcode != Opcode.CONST_STRING) continue
                    val raw = ((insn as ReferenceInstruction).reference as? StringReference)?.string ?: continue
                    val repl = rewrite(raw) ?: continue
                    val reg = (insn as OneRegisterInstruction).registerA
                    m.replaceInstruction(i, "const-string v$reg, \"$repl\"")
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// 16. Change App Name
// ---------------------------------------------------------------------------
@Suppress("unused")
val youtubeUnpluggedChangeAppNamePatch = patch(
    name = "Change app name",
    description = "Renames YouTube TV on the home screen so it is easy to tell apart.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_UNPLUGGED)
    category(CATEGORY_SYSTEM)
    dependsOn(youtubeUnpluggedSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    val customAppName by stringOption(
        key = "customAppName",
        default = "YouTube TV X0R",
        title = "Custom app name",
        description = "Launcher display name.",
    )

    execute {
        markUnpluggedFeatureApplied(YouTubeUnpluggedFeatureId.CHANGE_APP_NAME)
        val label = customAppName?.trim().takeUnless { it.isNullOrEmpty() } ?: "YouTube TV X0R"
        document("AndroidManifest.xml").use { doc ->
            val apps = doc.getElementsByTagName("application")
            if (apps.length > 0) (apps.item(0) as Element).setAttribute("android:label", label)
        }
    }
}
