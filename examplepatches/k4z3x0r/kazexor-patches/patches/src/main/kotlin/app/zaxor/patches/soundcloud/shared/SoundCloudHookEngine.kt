/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/soundcloud/shared/SoundCloudHookEngine.kt
// Kotlin / Morphe Patcher / VerifyError-safe & SuperNotCalledException-safe hooks for SoundCloud 2026.12.04-release

package app.zaxor.patches.soundcloud.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.BytecodePatchContext
import app.zaxor.patches.shared.availableLocalScratchRegisters
import app.zaxor.patches.shared.injectSafeBooleanOverrideAtEntry
import app.zaxor.patches.shared.injectSafeFeatureMarker
import app.zaxor.patches.shared.injectSafePostSuperOnCreateInterceptor
import app.zaxor.patches.shared.injectSafeVoidGuardAtEntry
import app.zaxor.patches.shared.isParamIntactBefore
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.ADVERTISING_ID_HELPER_CLASS
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.APP_CLASS
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.APP_FEATURES_PROVIDER_CLASS
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.BANNER_AD_CONDITIONS_CLASS
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.BOTTOM_TAB_BAR_CLASS
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.BOTTOM_TAB_BAR_RESTYLE_CLASS
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.CAST_BUTTON_INSTALLER_CLASS
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.DEFAULT_APP_FEATURES_CLASS
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.EXOPLAYER_COMPONENT_LISTENER_CLASS
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.EXOPLAYER_IMPL_CLASS
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.HOOKS_CLASS
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.MEDIA_BROWSER_CATALOG_CLASS
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.MEDIA_BROWSER_ROOT_CLASS
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.OT_PUBLISHERS_SDK_CLASS
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.PLAYER_ADS_CTRL_PROXY_CLASS
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.PLAY_AD_FEATURES_CLASS
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.PROMOTED_ADS_CTRL_PROXY_CLASS
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.PROMOTED_PLAYER_ADS_CTRL_CLASS
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.QUEUE_START_AD_REPO_CLASS
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.REMOTE_SIGNIN_WEBVIEW_CLASS
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.SHARE_LINK_CLASS
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.SHOULD_FETCH_QUEUE_AD_CLASS
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.SHOULD_INSERT_QUEUE_AD_CLASS
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.SMALL_UPSELL_BANNER_CLASS
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.STREAM_MAPPER_CLASS
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.TITLE_BAR_INBOX_VIEW_CLASS
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.TITLE_INBOX_ACTION_PROVIDER_CLASS
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.WAVEFORM_CANVAS_CLASS
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.WAVEFORM_COMMENTS_CLASS
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.WEBVIEW_ACTIVITY_CLASS
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

internal fun BytecodePatchContext.ensureSoundCloudAppCreateHook() {
    val appCls = mutableClassDefByOrNull(APP_CLASS) ?: return
    val onCreate = appCls.methods.firstOrNull {
        it.name == "onCreate" && it.parameterTypes.isEmpty() && it.returnType == "V" && it.implementation != null
    } ?: appCls.methods.firstOrNull {
        it.name == "attachBaseContext" && it.returnType == "V" && it.implementation != null
    } ?: return
    if (onCreate.implementation!!.instructions.any { it.toString().contains("SoundCloudHooks;->onApplicationCreate") }) return
    onCreate.addInstructions(
        0,
        """
            invoke-static/range {p0 .. p0}, $HOOKS_CLASS->onApplicationCreate(Landroid/app/Application;)V
        """.trimIndent(),
    )
}

internal fun BytecodePatchContext.markSoundCloudFeatureApplied(featureId: String) {
    injectSafeFeatureMarker(APP_CLASS, HOOKS_CLASS, "markFeatureApplied", featureId)
}

internal fun BytecodePatchContext.ensureSoundCloudAdActivityHook() {
    for (clsName in listOf(
        "Lcom/amazon/aps/ads/activity/ApsInterstitialActivity;",
        "Lcom/amazon/device/ads/DTBInterstitialActivity;",
        "Lcom/facebook/ads/AudienceNetworkActivity;",
        "Lcom/google/android/gms/ads/AdActivity;",
        "Lcom/vungle/ads/internal/ui/VungleActivity;",
        "Lcom/vungle/ads/internal/embeddedbrowser/EmbeddedBrowserActivity;",
    )) {
        val cls = mutableClassDefByOrNull(clsName) ?: continue
        val onCreate = cls.methods.firstOrNull {
            it.name == "onCreate" && it.returnType == "V" &&
                it.parameterTypes.size == 1 && it.parameterTypes[0].toString() == "Landroid/os/Bundle;" &&
                it.implementation != null
        } ?: continue
        val lbl = "zaxor_sc_allow_ad_" + clsName.hashCode().and(0xFFFF)
        onCreate.injectSafePostSuperOnCreateInterceptor(
            HOOKS_CLASS,
            "interceptAdActivity",
            lbl,
            "interceptAdActivityFallback",
        )
    }

    // Browser / Auth WebView post-super onCreate URL sanitizer & phishing guard (never returns before super.onCreate)
    for (browserCls in listOf(WEBVIEW_ACTIVITY_CLASS, REMOTE_SIGNIN_WEBVIEW_CLASS)) {
        val cls = mutableClassDefByOrNull(browserCls) ?: continue
        val onCreate = cls.methods.firstOrNull {
            it.name == "onCreate" && it.returnType == "V" &&
                it.parameterTypes.size == 1 && it.parameterTypes[0].toString() == "Landroid/os/Bundle;" &&
                it.implementation != null
        } ?: continue
        val lbl = "zaxor_sc_web_" + browserCls.hashCode().and(0xFFFF)
        onCreate.injectSafePostSuperOnCreateInterceptor(
            HOOKS_CLASS,
            "interceptBrowserActivityOnCreate",
            lbl,
            "sanitizeBrowserActivityIntent",
        )
    }
}

internal fun BytecodePatchContext.ensureSoundCloudUpsellBannerHook() {
    val cls = mutableClassDefByOrNull(SMALL_UPSELL_BANNER_CLASS) ?: return
    for (m in cls.methods) {
        if (m.name == "setOnUpsellClickListener" && m.returnType == "V" && m.implementation != null) {
            m.injectSafeVoidGuardAtEntry(HOOKS_CLASS, "shouldHideUpsellBanner", "zaxor_sc_allow_upsell")
        } else if (m.name == "<init>" && m.returnType == "V" && m.implementation != null) {
            val insns = m.implementation!!.instructions.toList()
            if (insns.any { it.toString().contains("SoundCloudHooks;->onUpsellBannerCreated") }) continue
            for (idx in insns.indices.reversed()) {
                if (insns[idx].opcode == Opcode.RETURN_VOID && m.isParamIntactBefore(0, idx)) {
                    m.addInstructions(
                        idx,
                        """
                            invoke-static/range {p0 .. p0}, $HOOKS_CLASS->onUpsellBannerCreated(Landroid/view/View;)V
                        """.trimIndent(),
                    )
                }
            }
        }
    }
}

internal fun BytecodePatchContext.ensureSoundCloudSdkTelemetryAndAdShieldHook() {
    val sdkTargets = listOf(
        "Lcom/google/firebase/analytics/FirebaseAnalytics;" to setOf("logEvent", "setCurrentScreen"),
        "Lcom/appsflyer/AppsFlyerLib;" to setOf("logEvent", "start"),
        "Lcom/google/android/gms/ads/AdLoader;" to setOf("loadAd", "loadAds"),
    )
    for ((clsName, methodNames) in sdkTargets) {
        val cls = mutableClassDefByOrNull(clsName) ?: continue
        for (m in cls.methods) {
            if (m.name !in methodNames || m.returnType != "V" || m.implementation == null) continue
            val lbl = "zaxor_sc_allow_" + (clsName.hashCode() xor m.name.hashCode()).and(0xFFFF)
            m.injectSafeVoidGuardAtEntry(HOOKS_CLASS, "shouldSuppressTelemetry", lbl)
        }
    }

    // AdvertisingIdHelper zeroing when telemetry shield is active
    val adIdCls = mutableClassDefByOrNull(ADVERTISING_ID_HELPER_CLASS)
    if (adIdCls != null) {
        for (m in adIdCls.methods) {
            if (m.returnType != "Ljava/lang/String;" || m.implementation == null) continue
            if (m.availableLocalScratchRegisters() < 1) continue
            if (m.implementation!!.instructions.any { it.toString().contains("SoundCloudHooks;->shouldSuppressTelemetry") }) continue
            val lbl = "zaxor_sc_adid_" + m.name.hashCode().and(0xFFFF)
            m.addInstructionsWithLabels(
                0,
                """
                    invoke-static {}, $HOOKS_CLASS->shouldSuppressTelemetry()Z
                    move-result v0
                    if-eqz v0, :$lbl
                    const-string v0, ""
                    return-object v0
                    :$lbl
                    nop
                """.trimIndent(),
            )
        }
    }

    ensureSoundCloudAudioAndQueueAdHooks()
}

/**
 * Hooks verified SoundCloud 2026.12.04-release audio, queue-start, mid-queue & banner ad controllers:
 * - `PlayAdFeatures` (`isQueueStartLongFormEnabled` / `isMidQueueLongFormEnabled` coroutine gates -> `Boolean.FALSE`)
 * - `ShouldInsertQueueStartAd` / `ShouldFetchQueueStartAd` (`Boolean.FALSE`)
 * - `QueueStartAdRepository` (`getAndDelete` -> `null`)
 * - `PromotedPlayerAdsController` / `PlayerAdsControllerProxy` / `PromotedPlayerAdsControllerProxy` (`V` fetch triggers)
 * - `BannerAdFetchConditionsImpl` (`Z` fetch predicates -> `false`)
 */
internal fun BytecodePatchContext.ensureSoundCloudAudioAndQueueAdHooks() {
    for (boolSuspendClsName in listOf(
        PLAY_AD_FEATURES_CLASS,
        SHOULD_INSERT_QUEUE_AD_CLASS,
        SHOULD_FETCH_QUEUE_AD_CLASS,
    )) {
        val cls = mutableClassDefByOrNull(boolSuspendClsName) ?: continue
        for (m in cls.methods) {
            if (m.name == "<init>" || m.name == "<clinit>" || m.implementation == null) continue
            val lbl = "zaxor_sc_playad_" + (boolSuspendClsName.hashCode() xor m.name.hashCode()).and(0xFFFF)
            if (m.returnType == "Z") {
                m.injectSafeBooleanOverrideAtEntry(HOOKS_CLASS, "shouldBlockAudioAndBannerAds", false, lbl)
            } else if (m.returnType == "Ljava/lang/Object;" &&
                m.parameterTypes.any { it.toString().contains("kotlin/coroutines/Continuation") || it.toString().contains("ContinuationImpl;") } &&
                m.availableLocalScratchRegisters() >= 1
            ) {
                if (m.implementation!!.instructions.any { it.toString().contains("SoundCloudHooks;->shouldBlockAudioAndBannerAds") }) continue
                m.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static {}, $HOOKS_CLASS->shouldBlockAudioAndBannerAds()Z
                        move-result v0
                        if-eqz v0, :$lbl
                        sget-object v0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;
                        return-object v0
                        :$lbl
                        nop
                    """.trimIndent(),
                )
            }
        }
    }

    val queueRepoCls = mutableClassDefByOrNull(QUEUE_START_AD_REPO_CLASS)
    if (queueRepoCls != null) {
        for (m in queueRepoCls.methods) {
            if (m.name == "<init>" || m.name == "<clinit>" || m.implementation == null) continue
            if (m.returnType != "Ljava/lang/Object;" || m.availableLocalScratchRegisters() < 1) continue
            // Only return null on getAndDelete (which takes no AdRequestData parameter), never on Unit-returning fetchAndSave.
            if (m.parameterTypes.any { it.toString().contains("AdRequestData") }) continue
            if (m.implementation!!.instructions.any { it.toString().contains("SoundCloudHooks;->shouldBlockAudioAndBannerAds") }) continue
            val lbl = "zaxor_sc_qrepo_" + (m.name.hashCode() xor m.parameterTypes.size).and(0xFFFF)
            m.addInstructionsWithLabels(
                0,
                """
                    invoke-static {}, $HOOKS_CLASS->shouldBlockAudioAndBannerAds()Z
                    move-result v0
                    if-eqz v0, :$lbl
                    const/4 v0, 0x0
                    return-object v0
                    :$lbl
                    nop
                """.trimIndent(),
            )
        }
    }

    for (ctrlClsName in listOf(
        PROMOTED_PLAYER_ADS_CTRL_CLASS,
        PLAYER_ADS_CTRL_PROXY_CLASS,
        PROMOTED_ADS_CTRL_PROXY_CLASS,
    )) {
        val cls = mutableClassDefByOrNull(ctrlClsName) ?: continue
        for (m in cls.methods) {
            if (m.name == "<init>" || m.name == "<clinit>" || m.returnType != "V" || m.implementation == null) continue
            if (AccessFlags.ABSTRACT.isSet(m.accessFlags) || AccessFlags.SYNTHETIC.isSet(m.accessFlags)) continue
            val lbl = "zaxor_sc_pctrl_" + (ctrlClsName.hashCode() xor m.name.hashCode()).and(0xFFFF)
            m.injectSafeVoidGuardAtEntry(HOOKS_CLASS, "shouldBlockAudioAndBannerAds", lbl)
        }
    }

    val bannerCondCls = mutableClassDefByOrNull(BANNER_AD_CONDITIONS_CLASS)
    if (bannerCondCls != null) {
        for (m in bannerCondCls.methods) {
            if (m.name == "<init>" || m.returnType != "Z" || m.implementation == null) continue
            val lbl = "zaxor_sc_bcond_" + m.name.hashCode().and(0xFFFF)
            m.injectSafeBooleanOverrideAtEntry(HOOKS_CLASS, "shouldBlockAudioAndBannerAds", false, lbl)
        }
    }
}

/**
 * Hooks verified SoundCloud 2026.12.04-release ShareLink, WaveformComments, StreamDataSourceMapper & AppFeatures:
 * - `ShareLink->getWebUrl()Ljava/lang/String;` & `getShareText()Ljava/lang/String;`
 * - `ApiCommentsWaveformComments->getComments()Ljava/util/List;`
 * - `StreamDataSourceMapper` (`Ljava/util/List;` stream feed mappers)
 * - `AppFeaturesProvider->d(Feature$FlagFeature)Z` & `DefaultValueAppFeatures->d(Feature$FlagFeature)Z`
 */
internal fun BytecodePatchContext.ensureSoundCloudShareWaveformAndStreamHook() {
    // 1. ShareLink ?si= / utm_* stripper + optional #t=1m23s timestamp
    val shareLinkCls = mutableClassDefByOrNull(SHARE_LINK_CLASS)
    if (shareLinkCls != null) {
        for ((methodName, hookMethod) in listOf(
            "getWebUrl" to "filterShareWebUrl",
            "getShareText" to "filterShareText",
        )) {
            val m = shareLinkCls.methods.firstOrNull {
                it.name == methodName && it.parameterTypes.isEmpty() &&
                    it.returnType == "Ljava/lang/String;" && it.implementation != null
            } ?: continue
            val insns = m.implementation!!.instructions.toList()
            if (insns.any { it.toString().contains("SoundCloudHooks;->$hookMethod") }) continue
            for (idx in insns.indices.reversed()) {
                if (insns[idx].opcode != Opcode.RETURN_OBJECT) continue
                val reg = (insns[idx] as OneRegisterInstruction).registerA
                m.addInstructions(
                    idx,
                    """
                        invoke-static/range {v$reg .. v$reg}, $HOOKS_CLASS->$hookMethod(Ljava/lang/String;)Ljava/lang/String;
                        move-result-object v$reg
                    """.trimIndent(),
                )
            }
        }
    }

    // 2. ApiCommentsWaveformComments->getComments()Ljava/util/List;
    val waveformCls = mutableClassDefByOrNull(WAVEFORM_COMMENTS_CLASS)
    val getComments = waveformCls?.methods?.firstOrNull {
        it.name == "getComments" && it.parameterTypes.isEmpty() &&
            it.returnType == "Ljava/util/List;" && it.implementation != null
    }
    if (getComments != null) {
        val insns = getComments.implementation!!.instructions.toList()
        if (insns.none { it.toString().contains("SoundCloudHooks;->filterWaveformComments") }) {
            for (idx in insns.indices.reversed()) {
                if (insns[idx].opcode != Opcode.RETURN_OBJECT) continue
                val reg = (insns[idx] as OneRegisterInstruction).registerA
                getComments.addInstructions(
                    idx,
                    """
                        invoke-static/range {v$reg .. v$reg}, $HOOKS_CLASS->filterWaveformComments(Ljava/util/List;)Ljava/util/List;
                        move-result-object v$reg
                    """.trimIndent(),
                )
            }
        }
    }

    // 3. StreamDataSourceMapper list-returning feed mappers (repost & consecutive duplicate filter)
    val streamMapperCls = mutableClassDefByOrNull(STREAM_MAPPER_CLASS)
    if (streamMapperCls != null) {
        for (m in streamMapperCls.methods) {
            if (m.returnType != "Ljava/util/List;" || m.implementation == null) continue
            val insns = m.implementation!!.instructions.toList()
            if (insns.any { it.toString().contains("SoundCloudHooks;->filterStreamItems") }) continue
            for (idx in insns.indices.reversed()) {
                if (insns[idx].opcode != Opcode.RETURN_OBJECT) continue
                val reg = (insns[idx] as OneRegisterInstruction).registerA
                m.addInstructions(
                    idx,
                    """
                        invoke-static/range {v$reg .. v$reg}, $HOOKS_CLASS->filterStreamItems(Ljava/util/List;)Ljava/util/List;
                        move-result-object v$reg
                    """.trimIndent(),
                )
            }
        }
    }

    // 4. AppFeaturesProvider & DefaultValueAppFeatures FlagFeature override (PlaybackSpeed + Privacy KillSwitches)
    for (featClsName in listOf(APP_FEATURES_PROVIDER_CLASS, DEFAULT_APP_FEATURES_CLASS)) {
        val cls = mutableClassDefByOrNull(featClsName) ?: continue
        for (m in cls.methods) {
            if (AccessFlags.STATIC.isSet(m.accessFlags) || m.returnType != "Z" || m.implementation == null) continue
            if (m.parameterTypes.size != 1 || !m.parameterTypes[0].toString().endsWith("FlagFeature;")) continue
            if (m.availableLocalScratchRegisters() < 1) continue
            if (m.implementation!!.instructions.any { it.toString().contains("SoundCloudHooks;->shouldOverrideFlagFeature") }) continue
            val lbl = "zaxor_sc_flag_" + featClsName.hashCode().and(0xFFFF)
            m.addInstructionsWithLabels(
                0,
                """
                    invoke-static/range {p1 .. p1}, $HOOKS_CLASS->shouldOverrideFlagFeature(Ljava/lang/Object;)Z
                    move-result v0
                    if-eqz v0, :$lbl
                    invoke-static/range {p1 .. p1}, $HOOKS_CLASS->getOverriddenFlagValue(Ljava/lang/Object;)Z
                    move-result v0
                    return v0
                    :$lbl
                    nop
                """.trimIndent(),
            )
        }
    }
}

/**
 * Hooks Media3 `ExoPlayerImpl` & `ExoPlayerImpl$ComponentListener` to capture the live player instance
 * and active `audioSessionId` for non-root 0.5x–2.5x Speed/Pitch, 5-Band Equalizer, BassBoost,
 * LoudnessEnhancer, and Logarithmic Sleep Fade-Out Timer.
 */
internal fun BytecodePatchContext.ensureSoundCloudExoPlayerAudioStudioHook() {
    val exoCls = mutableClassDefByOrNull(EXOPLAYER_IMPL_CLASS)
    if (exoCls != null) {
        for (m in exoCls.methods) {
            val impl = m.implementation ?: continue
            if (m.name == "<init>" && m.returnType == "V") {
                val insns = impl.instructions.toList()
                if (insns.any { it.toString().contains("SoundCloudHooks;->onExoPlayerCreated") }) continue
                for (idx in insns.indices.reversed()) {
                    if (insns[idx].opcode == Opcode.RETURN_VOID && m.isParamIntactBefore(0, idx)) {
                        m.addInstructions(
                            idx,
                            """
                                invoke-static/range {p0 .. p0}, $HOOKS_CLASS->onExoPlayerCreated(Ljava/lang/Object;)V
                            """.trimIndent(),
                        )
                    }
                }
            }
        }
    }

    val listenerCls = mutableClassDefByOrNull(EXOPLAYER_COMPONENT_LISTENER_CLASS)
    if (listenerCls != null) {
        for (m in listenerCls.methods) {
            val impl = m.implementation ?: continue
            if (m.name == "<init>" && m.returnType == "V" &&
                m.parameterTypes.size == 1 && m.parameterTypes[0].toString() == EXOPLAYER_IMPL_CLASS
            ) {
                val insns = impl.instructions.toList()
                if (insns.any { it.toString().contains("SoundCloudHooks;->onExoPlayerCreated") }) continue
                for (idx in insns.indices.reversed()) {
                    if (insns[idx].opcode == Opcode.RETURN_VOID && m.isParamIntactBefore(1, idx)) {
                        m.addInstructions(
                            idx,
                            """
                                invoke-static/range {p1 .. p1}, $HOOKS_CLASS->onExoPlayerCreated(Ljava/lang/Object;)V
                            """.trimIndent(),
                        )
                    }
                }
            } else if (!AccessFlags.STATIC.isSet(m.accessFlags) &&
                m.name == "onAudioSessionIdChanged" &&
                m.returnType == "V" &&
                m.parameterTypes.size == 1 &&
                m.parameterTypes[0].toString() == "I"
            ) {
                if (impl.instructions.any { it.toString().contains("SoundCloudHooks;->onAudioSessionIdChanged") }) continue
                m.addInstructions(
                    0,
                    """
                        invoke-static/range {p0 .. p1}, $HOOKS_CLASS->onAudioSessionIdChanged(Ljava/lang/Object;I)V
                    """.trimIndent(),
                )
            }
        }
    }
}

internal fun BytecodePatchContext.ensureSoundCloudConsentSuppressorHook() {
    val otCls = mutableClassDefByOrNull(OT_PUBLISHERS_SDK_CLASS) ?: return
    val uiMethods = setOf("showBannerUI", "showConsentUI", "showConsentPurposesUI", "callSetupUI", "setupUI")
    for (m in otCls.methods) {
        if (m.implementation == null) continue
        if (m.name == "shouldShowBanner" && m.returnType == "Z") {
            m.injectSafeBooleanOverrideAtEntry(HOOKS_CLASS, "shouldSuppressConsentPopup", false, "zaxor_sc_ot_should")
        } else if (m.name in uiMethods && m.returnType == "V") {
            val lbl = "zaxor_sc_ot_" + (m.name.hashCode() xor m.parameterTypes.size).and(0xFFFF)
            m.injectSafeVoidGuardAtEntry(HOOKS_CLASS, "shouldSuppressConsentPopup", lbl)
        }
    }
}

internal fun BytecodePatchContext.ensureSoundCloudCastAndInboxDeclutterHook() {
    val castCls = mutableClassDefByOrNull(CAST_BUTTON_INSTALLER_CLASS)
    if (castCls != null) {
        for (m in castCls.methods) {
            if (m.implementation == null) continue
            if (m.name == "c" && m.parameterTypes.isEmpty() && m.returnType == "Z") {
                m.injectSafeBooleanOverrideAtEntry(HOOKS_CLASS, "shouldHideCastIcon", false, "zaxor_sc_cast_c")
            } else if (m.name == "b" && m.returnType == "V" && m.parameterTypes.size == 1) {
                if (m.implementation!!.instructions.none { it.toString().contains("SoundCloudHooks;->onCastButtonBound") }) {
                    m.addInstructions(
                        0,
                        """
                            invoke-static/range {p1 .. p1}, $HOOKS_CLASS->onCastButtonBound(Landroid/view/View;)V
                        """.trimIndent(),
                    )
                }
            }
        }
    }

    val inboxViewCls = mutableClassDefByOrNull(TITLE_BAR_INBOX_VIEW_CLASS)
    if (inboxViewCls != null) {
        for (m in inboxViewCls.methods) {
            val impl = m.implementation ?: continue
            if (m.name == "<init>" && m.returnType == "V") {
                val insns = impl.instructions.toList()
                if (insns.any { it.toString().contains("SoundCloudHooks;->onInboxButtonCreated") }) continue
                for (idx in insns.indices.reversed()) {
                    if (insns[idx].opcode == Opcode.RETURN_VOID && m.isParamIntactBefore(0, idx)) {
                        m.addInstructions(
                            idx,
                            """
                                invoke-static/range {p0 .. p0}, $HOOKS_CLASS->onInboxButtonCreated(Landroid/view/View;)V
                            """.trimIndent(),
                        )
                    }
                }
            }
        }
    }

    val inboxProvCls = mutableClassDefByOrNull(TITLE_INBOX_ACTION_PROVIDER_CLASS)
    val createAction = inboxProvCls?.methods?.firstOrNull {
        it.name == "onCreateActionView" && it.returnType == "Landroid/view/View;" && it.implementation != null
    }
    if (createAction != null) {
        val insns = createAction.implementation!!.instructions.toList()
        if (insns.none { it.toString().contains("SoundCloudHooks;->onInboxButtonCreated") }) {
            for (idx in insns.indices.reversed()) {
                if (insns[idx].opcode != Opcode.RETURN_OBJECT) continue
                val reg = (insns[idx] as OneRegisterInstruction).registerA
                createAction.addInstructions(
                    idx,
                    """
                        invoke-static/range {v$reg .. v$reg}, $HOOKS_CLASS->onInboxButtonCreated(Landroid/view/View;)V
                    """.trimIndent(),
                )
            }
        }
    }
}

internal fun BytecodePatchContext.ensureSoundCloudAndroidAutoHomeHook() {
    val catalogCls = mutableClassDefByOrNull(MEDIA_BROWSER_CATALOG_CLASS) ?: return
    val getRoot = catalogCls.methods.firstOrNull {
        it.name == "b" && it.returnType == MEDIA_BROWSER_ROOT_CLASS &&
            it.parameterTypes.size == 1 && it.parameterTypes[0].toString() == "Landroid/os/Bundle;" &&
            it.implementation != null
    } ?: return
    if (getRoot.availableLocalScratchRegisters() < 1) return
    if (getRoot.implementation!!.instructions.any { it.toString().contains("SoundCloudHooks;->shouldEnableAndroidAutoHome") }) return
    getRoot.addInstructionsWithLabels(
        0,
        """
            invoke-static {}, $HOOKS_CLASS->shouldEnableAndroidAutoHome()Z
            move-result v0
            if-eqz v0, :zaxor_sc_auto_default
            new-instance v0, $MEDIA_BROWSER_ROOT_CLASS
            const-string p1, "my_soundcloud"
            invoke-direct {v0, p1}, $MEDIA_BROWSER_ROOT_CLASS-><init>(Ljava/lang/String;)V
            return-object v0
            :zaxor_sc_auto_default
            nop
        """.trimIndent(),
    )
}

internal fun BytecodePatchContext.ensureSoundCloudWaveformAndTabBarVisualHook() {
    val waveformCls = mutableClassDefByOrNull(WAVEFORM_CANVAS_CLASS)
    val onDraw = waveformCls?.methods?.firstOrNull {
        it.name == "onDraw" && it.returnType == "V" && it.implementation != null
    }
    if (onDraw != null && onDraw.implementation!!.instructions.none { it.toString().contains("SoundCloudHooks;->onWaveformCanvasDraw") }) {
        onDraw.addInstructions(
            0,
            """
                invoke-static/range {p0 .. p0}, $HOOKS_CLASS->onWaveformCanvasDraw(Ljava/lang/Object;)V
            """.trimIndent(),
        )
    }

    for (tabClsName in listOf(BOTTOM_TAB_BAR_CLASS, BOTTOM_TAB_BAR_RESTYLE_CLASS)) {
        val cls = mutableClassDefByOrNull(tabClsName) ?: continue
        for (m in cls.methods) {
            val impl = m.implementation ?: continue
            if (m.name == "<init>" && m.returnType == "V") {
                val insns = impl.instructions.toList()
                if (insns.any { it.toString().contains("SoundCloudHooks;->onBottomTabBarAttached") }) continue
                for (idx in insns.indices.reversed()) {
                    if (insns[idx].opcode == Opcode.RETURN_VOID && m.isParamIntactBefore(0, idx)) {
                        m.addInstructions(
                            idx,
                            """
                                invoke-static/range {p0 .. p0}, $HOOKS_CLASS->onBottomTabBarAttached(Landroid/view/View;)V
                            """.trimIndent(),
                        )
                    }
                }
            }
        }
    }
}
