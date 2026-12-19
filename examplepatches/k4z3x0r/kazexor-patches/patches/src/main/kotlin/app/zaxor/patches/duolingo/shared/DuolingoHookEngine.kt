/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// patches/src/main/kotlin/app/zaxor/patches/duolingo/shared/DuolingoHookEngine.kt

package app.zaxor.patches.duolingo.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.zaxor.patches.duolingo.shared.DuolingoConstants.APP_CLASS
import app.zaxor.patches.duolingo.shared.DuolingoConstants.EXTENSION_PREFIX
import app.zaxor.patches.duolingo.shared.DuolingoConstants.HOOKS_CLASS
import app.zaxor.patches.shared.injectSafeBooleanOverrideAtEntry
import app.zaxor.patches.shared.injectSafeFeatureMarker
import app.zaxor.patches.shared.injectSafePostSuperOnCreateInterceptor
import app.zaxor.patches.shared.injectSafeVoidGuardAtEntry
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

internal fun BytecodePatchContext.ensureDuolingoAppCreateHook() {
    val appCls = mutableClassDefByOrNull(APP_CLASS) ?: return
    val onCreate = appCls.methods.firstOrNull {
        it.name == "onCreate" && it.parameterTypes.isEmpty() && it.returnType == "V" && it.implementation != null
    } ?: appCls.methods.firstOrNull {
        it.name == "attachBaseContext" && it.returnType == "V" && it.implementation != null
    } ?: return
    val insns = onCreate.implementation!!.instructions.toList()
    if (insns.any { it.toString().contains("DuolingoHooks;->onApplicationCreate") }) return
    val superIdx = insns.indexOfFirst { insn ->
        (insn.opcode == Opcode.INVOKE_SUPER || insn.opcode == Opcode.INVOKE_SUPER_RANGE) &&
            ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.name == onCreate.name
    }
    val insertAt = if (superIdx >= 0) superIdx + 1 else 0
    onCreate.addInstructions(
        insertAt,
        """
            invoke-static/range {p0 .. p0}, $HOOKS_CLASS->onApplicationCreate(Landroid/app/Application;)V
        """.trimIndent(),
    )
}

internal fun BytecodePatchContext.markDuolingoFeatureApplied(featureId: String) {
    injectSafeFeatureMarker(APP_CLASS, HOOKS_CLASS, "markFeatureApplied", featureId)
}

internal fun BytecodePatchContext.ensureDuolingoAdActivityHook() {
    val commercialAdActivities = listOf(
        "Lcom/bytedance/sdk/openadsdk/activity/single/TTAdActivity;",
        "Lcom/bytedance/sdk/openadsdk/activity/single/TTFullScreenVideoActivity;",
        "Lcom/bytedance/sdk/openadsdk/activity/single/TTFullScreenExpressVideoActivity;",
        "Lcom/bytedance/sdk/openadsdk/activity/single/TTRewardVideoActivity;",
        "Lcom/bytedance/sdk/openadsdk/activity/single/TTAppOpenAdActivity;",
        "Lcom/google/android/gms/ads/AdActivity;",
        "Lcom/ironsource/sdk/controller/ControllerActivity;",
        "Lcom/ironsource/sdk/controller/InterstitialActivity;",
        "Lcom/moloco/sdk/xenoss/sdkdevkit/android/adrenderer/internal/vast/VastActivity;",
        "Lcom/moloco/sdk/xenoss/sdkdevkit/android/adrenderer/internal/mraid/MraidActivity;",
        "Lcom/moloco/sdk/xenoss/sdkdevkit/android/adrenderer/internal/staticrenderer/StaticAdActivity;",
        "Lcom/moloco/sdk/xenoss/sdkdevkit/android/adrenderer/internal/templates/renderer/fullscreen/FullscreenWebviewActivity;",
        "Lcom/facebook/ads/AudienceNetworkActivity;",
        "Lcom/duolingo/feature/ads/CustomNativeAdActivity;",
        "Lcom/duolingo/feature/ads/FullscreenNetworkNativeAdActivity;",
        "Lcom/duolingo/feature/ads/sponsored/SponsoredInStreamAdActivity;",
    )
    for ((idx, clsName) in commercialAdActivities.withIndex()) {
        val cls = mutableClassDefByOrNull(clsName) ?: continue
        val onCreate = cls.methods.firstOrNull {
            it.name == "onCreate" && it.returnType == "V" &&
                it.parameterTypes.size == 1 && it.parameterTypes[0].toString() == "Landroid/os/Bundle;" &&
                it.implementation != null
        } ?: continue
        onCreate.injectSafePostSuperOnCreateInterceptor(
            HOOKS_CLASS,
            "interceptAdActivity",
            "zaxor_dl_allow_ad_$idx",
            "onAdActivityCreated",
        )
    }

    val promoUpsellActivities = listOf(
        "Lcom/duolingo/sessionend/ads/PlusPromoVideoActivity;",
        "Lcom/duolingo/feature/ads/promovideo/PlusPromoVideoComposeActivity;",
        "Lcom/duolingo/sessionend/immersive/ImmersivePlusIntroActivity;",
        "Lcom/duolingo/sessionend/immersive/ImmersiveReassuranceActivity;",
        "Lcom/duolingo/sessionend/immersive/ExtendedImmersiveForTopLearnersActivity;",
    )
    for ((idx, clsName) in promoUpsellActivities.withIndex()) {
        val cls = mutableClassDefByOrNull(clsName) ?: continue
        val onCreate = cls.methods.firstOrNull {
            it.name == "onCreate" && it.returnType == "V" &&
                it.parameterTypes.size == 1 && it.parameterTypes[0].toString() == "Landroid/os/Bundle;" &&
                it.implementation != null
        } ?: continue
        onCreate.injectSafePostSuperOnCreateInterceptor(
            HOOKS_CLASS,
            "interceptPromoUpsellActivity",
            "zaxor_dl_allow_promo_$idx",
            "onPromoUpsellActivityCreated",
        )
    }
}

internal fun BytecodePatchContext.ensureDuolingoSdkTelemetryAndAdShieldHook() {
    // Only suppress pure analytics/ad-event dispatch methods; never short-circuit SDK lifecycle
    // init/start/onCreate calls (SentryAndroid.init, AppsFlyerLib.start, Adjust.onCreate) because
    // Duolingo 6.109.5+ startup DI/coroutines can hang on the loading screen if init never completes (#296).
    val sdkTargets = listOf(
        "Lcom/google/firebase/analytics/FirebaseAnalytics;" to setOf("logEvent", "setCurrentScreen"),
        "Lcom/appsflyer/AppsFlyerLib;" to setOf("logEvent"),
        "Lcom/adjust/sdk/Adjust;" to setOf("trackEvent"),
        "Lcom/google/android/gms/ads/AdLoader;" to setOf("loadAd", "loadAds"),
        "Lcom/facebook/appevents/AppEventsLogger;" to setOf("logEvent"),
    )
    var idx = 0
    for ((clsName, methodNames) in sdkTargets) {
        val cls = mutableClassDefByOrNull(clsName) ?: continue
        for (m in cls.methods) {
            if (m.name !in methodNames || m.returnType != "V" || m.implementation == null) continue
            idx++
            m.injectSafeVoidGuardAtEntry(
                HOOKS_CLASS,
                "shouldSuppressTelemetry",
                "zaxor_dl_allow_sdk_$idx",
            )
        }
    }

    val configCls = mutableClassDefByOrNull("Lcom/duolingo/core/config/Config;")
    configCls?.methods?.forEachIndexed { mIdx, m ->
        if ((m.name == "getAppUpdateWall" || m.name == "isUpdateRequired") &&
            m.parameterTypes.isEmpty() &&
            m.returnType == "Z" &&
            m.implementation != null
        ) {
            m.injectSafeBooleanOverrideAtEntry(
                HOOKS_CLASS,
                "shouldSuppressUpdateWall",
                false,
                "zaxor_dl_allow_uwall_$mIdx",
            )
        }
    }
}

internal fun BytecodePatchContext.ensureDuolingoLearnerErgonomicsHook() {
    val animTargets = listOf(
        "Lapp/rive/runtime/kotlin/RiveAnimationView;" to setOf("play"),
        "Lcom/duolingo/core/animation/view/lottie/LottieAnimationView;" to setOf("playAnimation", "play"),
        "Lcom/duolingo/core/animation/view/rlottie/RLottieAnimationView;" to setOf("playAnimation", "play"),
    )
    var animIdx = 0
    for ((clsName, methodNames) in animTargets) {
        val cls = mutableClassDefByOrNull(clsName) ?: continue
        for (m in cls.methods) {
            if (m.name in methodNames && m.returnType == "V" && m.implementation != null) {
                animIdx++
                m.injectSafeVoidGuardAtEntry(
                    HOOKS_CLASS,
                    "shouldReduceMascotAnimations",
                    "zaxor_dl_allow_anim_$animIdx",
                )
            }
        }
    }

    val cdsCls = mutableClassDefByOrNull("Lcom/duolingo/core/challenges/ChallengeDisplaySettings;")
    val cdsInit = cdsCls?.methods?.firstOrNull {
        it.name == "<init>" &&
            it.returnType == "V" &&
            it.parameterTypes.size == 3 &&
            it.parameterTypes[0].toString() == "I" &&
            it.parameterTypes[1].toString() == "Z" &&
            it.parameterTypes[2].toString() == "Z" &&
            it.implementation != null
    }
    if (cdsInit != null) {
        val impl = cdsInit.implementation!!
        if (impl.registerCount <= 16 &&
            impl.instructions.none { it.toString().contains("DuolingoHooks;->resolveInputModeToggle") }
        ) {
            cdsInit.addInstructions(
                0,
                """
                    invoke-static {p2, p3}, $HOOKS_CLASS->resolveInputModeToggle(ZZ)Z
                    move-result p3
                """.trimIndent(),
            )
        }
    }

    val targetCallerClasses = mutableListOf<String>()
    classDefForEach { cls ->
        if (!cls.type.startsWith("Lcom/duolingo/") || cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
        val hits = cls.methods.any { m ->
            m.implementation?.instructions?.any { insn ->
                (insn.opcode == Opcode.INVOKE_VIRTUAL || insn.opcode == Opcode.INVOKE_VIRTUAL_RANGE) &&
                    ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.let { ref ->
                        ref.definingClass == "Landroid/media/MediaPlayer;" &&
                            ref.name == "start" &&
                            ref.parameterTypes.isEmpty() &&
                            ref.returnType == "V"
                    } == true
            } == true
        }
        if (hits) targetCallerClasses += cls.type
    }

    for (owner in targetCallerClasses) {
        val mutCls = mutableClassDefByOrNull(owner) ?: continue
        for (m in mutCls.methods) {
            val insns = m.implementation?.instructions?.toList() ?: continue
            for (i in insns.indices) {
                val insn = insns[i]
                if (insn.opcode != Opcode.INVOKE_VIRTUAL && insn.opcode != Opcode.INVOKE_VIRTUAL_RANGE) continue
                val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                if (ref.definingClass != "Landroid/media/MediaPlayer;" ||
                    ref.name != "start" ||
                    ref.parameterTypes.isNotEmpty() ||
                    ref.returnType != "V"
                ) {
                    continue
                }
                if (insn.opcode == Opcode.INVOKE_VIRTUAL && insn is FiveRegisterInstruction && insn.registerCount == 1) {
                    val r = insn.registerC
                    if (r in 0..15) {
                        m.replaceInstruction(
                            i,
                            "invoke-static {v$r}, $HOOKS_CLASS->interceptMediaPlayerStart(Landroid/media/MediaPlayer;)V",
                        )
                    }
                    } else if (insn.opcode == Opcode.INVOKE_VIRTUAL_RANGE && insn is RegisterRangeInstruction && insn.registerCount == 1) {
                        val r = insn.startRegister
                        m.replaceInstruction(
                            i,
                            "invoke-static/range {v$r .. v$r}, $HOOKS_CLASS->interceptMediaPlayerStart(Landroid/media/MediaPlayer;)V",
                        )
                    }
                }
            }
        }
    }

internal fun BytecodePatchContext.ensureDuolingoRampUpAndSessionEndHook() {
    val timerStateCls = mutableClassDefByOrNull("Lcom/duolingo/data/session/state/RampupTimerState;")
    val timerInit = timerStateCls?.methods?.firstOrNull {
        it.name == "<init>" &&
            it.returnType == "V" &&
            it.parameterTypes.size == 1 &&
            it.parameterTypes[0].toString() == "I" &&
            it.implementation != null
    }
    if (timerInit != null) {
        val impl = timerInit.implementation!!
        if (impl.registerCount <= 16 &&
            impl.instructions.none { it.toString().contains("DuolingoHooks;->resolveRampUpRemainingSeconds") }
        ) {
            timerInit.addInstructions(
                0,
                """
                    invoke-static {p1}, $HOOKS_CLASS->resolveRampUpRemainingSeconds(I)I
                    move-result p1
                """.trimIndent(),
            )
        }
    }

    // Intercept SessionEndButtons AnimatorSet.setStartDelay(J)V for instant lesson-end buttons
    val delayClasses = mutableListOf<String>()
    classDefForEach { cls ->
        if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
        val hits = cls.methods.any { m ->
            val insns = m.implementation?.instructions ?: return@any false
            var hasSetDelay = false
            var hasPlayTogether = false
            for (insn in insns) {
                val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                if (ref.definingClass == "Landroid/animation/AnimatorSet;" && ref.name == "setStartDelay") hasSetDelay = true
                if (ref.definingClass == "Landroid/animation/AnimatorSet;" && ref.name == "playTogether") hasPlayTogether = true
            }
            hasSetDelay && hasPlayTogether
        }
        if (hits) delayClasses += cls.type
    }

    for (owner in delayClasses) {
        val mutCls = mutableClassDefByOrNull(owner) ?: continue
        for (m in mutCls.methods) {
            val insns = m.implementation?.instructions?.toList() ?: continue
            for (i in insns.indices) {
                val insn = insns[i]
                if (insn.opcode != Opcode.INVOKE_VIRTUAL && insn.opcode != Opcode.INVOKE_VIRTUAL_RANGE) continue
                val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                if (ref.definingClass != "Landroid/animation/AnimatorSet;" ||
                    ref.name != "setStartDelay" ||
                    ref.parameterTypes.size != 1 ||
                    ref.parameterTypes[0].toString() != "J" ||
                    ref.returnType != "V"
                ) continue
                if (insn.opcode == Opcode.INVOKE_VIRTUAL && insn is FiveRegisterInstruction && insn.registerCount == 3) {
                    val rC = insn.registerC
                    val rD = insn.registerD
                    val rE = insn.registerE
                    if (rC in 0..15 && rD in 0..15 && rE in 0..15) {
                        m.replaceInstruction(
                            i,
                            "invoke-static {v$rC, v$rD, v$rE}, $HOOKS_CLASS->interceptSessionEndAnimatorDelay(Landroid/animation/AnimatorSet;J)V",
                        )
                    }
                } else if (insn.opcode == Opcode.INVOKE_VIRTUAL_RANGE && insn is RegisterRangeInstruction && insn.registerCount == 3) {
                    val s = insn.startRegister
                    val e = s + 2
                    m.replaceInstruction(
                        i,
                        "invoke-static/range {v$s .. v$e}, $HOOKS_CLASS->interceptSessionEndAnimatorDelay(Landroid/animation/AnimatorSet;J)V",
                    )
                }
            }
        }
    }
}

internal fun BytecodePatchContext.ensureDuolingoProgressBarHook() {
    val pbCls = mutableClassDefByOrNull("Lcom/duolingo/data/session/progressbar/LessonProgressBarView;")
    val pbUpdate = pbCls?.methods?.firstOrNull { m ->
        m.name == "d" &&
            m.parameterTypes.size == 2 &&
            m.returnType == "V" &&
            m.implementation != null &&
            m.implementation!!.instructions.any { insn ->
                ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.name == "getAndroidProgressBar"
            }
    }
    if (pbUpdate != null) {
        val impl = pbUpdate.implementation!!
        val localRegs = impl.registerCount - pbUpdate.parameters.size
        if (impl.registerCount <= 16 &&
            localRegs >= 1 &&
            impl.instructions.none { it.toString().contains("DuolingoHooks;->shouldDisableRiveProgressBar") }
        ) {
            val stateParamType = pbUpdate.parameterTypes[0].toString()
            val androidUpdateRef = impl.instructions
                .mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
                .firstOrNull {
                    it.definingClass == "Lcom/duolingo/data/session/progressbar/LessonProgressBarAndroidView;" &&
                        it.parameterTypes.size == 1 &&
                        it.parameterTypes[0].toString() == stateParamType &&
                        it.returnType == "V"
                }
            if (androidUpdateRef != null) {
                pbUpdate.addInstructions(
                    0,
                    """
                        invoke-static {}, $HOOKS_CLASS->shouldDisableRiveProgressBar()Z
                        move-result v0
                        if-eqz v0, :zaxor_dl_allow_rive_pb
                        sget-object v0, Lcom/duolingo/data/session/progressbar/model/LessonProgressBarUiState${'$'}RiveMode;->NONE:Lcom/duolingo/data/session/progressbar/model/LessonProgressBarUiState${'$'}RiveMode;
                        iput-object v0, p0, Lcom/duolingo/data/session/progressbar/LessonProgressBarView;->a:Lcom/duolingo/data/session/progressbar/model/LessonProgressBarUiState${'$'}RiveMode;
                        const/4 v0, 0x0
                        iput-boolean v0, p0, Lcom/duolingo/data/session/progressbar/LessonProgressBarView;->b:Z
                        invoke-direct {p0}, Lcom/duolingo/data/session/progressbar/LessonProgressBarView;->getAndroidProgressBar()Lcom/duolingo/data/session/progressbar/LessonProgressBarAndroidView;
                        move-result-object v0
                        invoke-virtual {v0, p1}, Lcom/duolingo/data/session/progressbar/LessonProgressBarAndroidView;->${androidUpdateRef.name}($stateParamType)V
                        return-void
                        :zaxor_dl_allow_rive_pb
                    """.trimIndent(),
                )
            }
        }
    }

    val targetClasses = mutableListOf<String>()
    classDefForEach { cls ->
        if (!cls.type.startsWith("Lcom/duolingo/data/session/progressbar/") &&
            !cls.type.startsWith("Lcom/duolingo/core/design/juicy/ui/")
        ) return@classDefForEach
        val hits = cls.methods.any { m ->
            m.implementation?.instructions?.any { insn ->
                (insn.opcode == Opcode.INVOKE_VIRTUAL || insn.opcode == Opcode.INVOKE_VIRTUAL_RANGE) &&
                    ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.let { ref ->
                        ref.definingClass == "Landroid/animation/ValueAnimator;" &&
                            (ref.name == "setInterpolator" || ref.name == "setDuration")
                    } == true
            } == true
        }
        if (hits) targetClasses += cls.type
    }

    for (owner in targetClasses) {
        val mutCls = mutableClassDefByOrNull(owner) ?: continue
        for (m in mutCls.methods) {
            val insns = m.implementation?.instructions?.toList() ?: continue
            for (i in insns.indices) {
                val insn = insns[i]
                if (insn.opcode != Opcode.INVOKE_VIRTUAL && insn.opcode != Opcode.INVOKE_VIRTUAL_RANGE) continue
                val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                if (ref.definingClass != "Landroid/animation/ValueAnimator;") continue

                if (ref.name == "setInterpolator" &&
                    ref.parameterTypes.size == 1 &&
                    ref.parameterTypes[0].toString() == "Landroid/animation/TimeInterpolator;" &&
                    ref.returnType == "V"
                ) {
                    if (insn.opcode == Opcode.INVOKE_VIRTUAL && insn is FiveRegisterInstruction && insn.registerCount == 2) {
                        val rC = insn.registerC
                        val rD = insn.registerD
                        if (rC in 0..15 && rD in 0..15) {
                            m.replaceInstruction(
                                i,
                                "invoke-static {v$rC, v$rD}, $HOOKS_CLASS->interceptProgressAnimatorInterpolator(Landroid/animation/ValueAnimator;Landroid/animation/TimeInterpolator;)V",
                            )
                        }
                    } else if (insn.opcode == Opcode.INVOKE_VIRTUAL_RANGE && insn is RegisterRangeInstruction && insn.registerCount == 2) {
                        val s = insn.startRegister
                        val e = s + 1
                        m.replaceInstruction(
                            i,
                            "invoke-static/range {v$s .. v$e}, $HOOKS_CLASS->interceptProgressAnimatorInterpolator(Landroid/animation/ValueAnimator;Landroid/animation/TimeInterpolator;)V",
                        )
                    }
                } else if (ref.name == "setDuration" &&
                    ref.parameterTypes.size == 1 &&
                    ref.parameterTypes[0].toString() == "J" &&
                    ref.returnType == "Landroid/animation/ValueAnimator;"
                ) {
                    if (insn.opcode == Opcode.INVOKE_VIRTUAL && insn is FiveRegisterInstruction && insn.registerCount == 3) {
                        val rC = insn.registerC
                        val rD = insn.registerD
                        val rE = insn.registerE
                        if (rC in 0..15 && rD in 0..15 && rE in 0..15) {
                            m.replaceInstruction(
                                i,
                                "invoke-static {v$rC, v$rD, v$rE}, $HOOKS_CLASS->interceptProgressAnimatorDuration(Landroid/animation/ValueAnimator;J)Landroid/animation/ValueAnimator;",
                            )
                        }
                    } else if (insn.opcode == Opcode.INVOKE_VIRTUAL_RANGE && insn is RegisterRangeInstruction && insn.registerCount == 3) {
                        val s = insn.startRegister
                        val e = s + 2
                        m.replaceInstruction(
                            i,
                            "invoke-static/range {v$s .. v$e}, $HOOKS_CLASS->interceptProgressAnimatorDuration(Landroid/animation/ValueAnimator;J)Landroid/animation/ValueAnimator;",
                        )
                    }
                }
            }
        }
    }
}

internal fun BytecodePatchContext.ensureDuolingoLeagueAndVideoCallHook() {
    val leagueActivity = mutableClassDefByOrNull("Lcom/duolingo/leagues/LeagueRepairOfferWrapperActivity;")
    leagueActivity?.methods?.firstOrNull {
        it.name == "onCreate" && it.returnType == "V" &&
            it.parameterTypes.size == 1 && it.parameterTypes[0].toString() == "Landroid/os/Bundle;" &&
            it.implementation != null
    }?.injectSafePostSuperOnCreateInterceptor(
        HOOKS_CLASS,
        "interceptLeagueActivity",
        "zaxor_dl_allow_league_act",
        "onLeagueActivityCreated",
    )

    val videoCallActivities = listOf(
        "Lcom/duolingo/ai/videocall/VideoCallActivity;",
        "Lcom/duolingo/ai/videocall/promo/VideoCallPurchasePromoActivity;",
        "Lcom/duolingo/feature/video/call/tab/ui/history/detail/VideoCallHistorySessionNavActivity;",
        "Lcom/duolingo/feature/video/call/tab/ui/history/videomessage/VideoCallHistoryVideoMessageActivity;",
    )
    for ((idx, clsName) in videoCallActivities.withIndex()) {
        val cls = mutableClassDefByOrNull(clsName) ?: continue
        val onCreate = cls.methods.firstOrNull {
            it.name == "onCreate" && it.returnType == "V" &&
                it.parameterTypes.size == 1 && it.parameterTypes[0].toString() == "Landroid/os/Bundle;" &&
                it.implementation != null
        } ?: continue
        onCreate.injectSafePostSuperOnCreateInterceptor(
            HOOKS_CLASS,
            "interceptVideoCallActivity",
            "zaxor_dl_allow_vc_$idx",
            "onVideoCallActivityCreated",
        )
    }

    val notifCallers = mutableListOf<String>()
    classDefForEach { cls ->
        if (!cls.type.startsWith("Lcom/duolingo/") || cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
        val hits = cls.methods.any { m ->
            m.implementation?.instructions?.any { insn ->
                (insn.opcode == Opcode.INVOKE_VIRTUAL || insn.opcode == Opcode.INVOKE_VIRTUAL_RANGE) &&
                    ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.let { ref ->
                        ref.definingClass == "Landroid/app/NotificationManager;" &&
                            ref.name == "notify" &&
                            ref.returnType == "V"
                    } == true
            } == true
        }
        if (hits) notifCallers += cls.type
    }

    for (owner in notifCallers) {
        val mutCls = mutableClassDefByOrNull(owner) ?: continue
        for (m in mutCls.methods) {
            val insns = m.implementation?.instructions?.toList() ?: continue
            for (i in insns.indices) {
                val insn = insns[i]
                if (insn.opcode != Opcode.INVOKE_VIRTUAL && insn.opcode != Opcode.INVOKE_VIRTUAL_RANGE) continue
                val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                if (ref.definingClass != "Landroid/app/NotificationManager;" || ref.name != "notify" || ref.returnType != "V") continue

                if (ref.parameterTypes.size == 2 &&
                    ref.parameterTypes[0].toString() == "I" &&
                    ref.parameterTypes[1].toString() == "Landroid/app/Notification;"
                ) {
                    if (insn.opcode == Opcode.INVOKE_VIRTUAL && insn is FiveRegisterInstruction && insn.registerCount == 3) {
                        val rC = insn.registerC
                        val rD = insn.registerD
                        val rE = insn.registerE
                        if (rC in 0..15 && rD in 0..15 && rE in 0..15) {
                            m.replaceInstruction(
                                i,
                                "invoke-static {v$rC, v$rD, v$rE}, $HOOKS_CLASS->interceptNotificationNotify(Landroid/app/NotificationManager;ILandroid/app/Notification;)V",
                            )
                        }
                    } else if (insn.opcode == Opcode.INVOKE_VIRTUAL_RANGE && insn is RegisterRangeInstruction && insn.registerCount == 3) {
                        val s = insn.startRegister
                        val e = s + 2
                        m.replaceInstruction(
                            i,
                            "invoke-static/range {v$s .. v$e}, $HOOKS_CLASS->interceptNotificationNotify(Landroid/app/NotificationManager;ILandroid/app/Notification;)V",
                        )
                    }
                } else if (ref.parameterTypes.size == 3 &&
                    ref.parameterTypes[0].toString() == "Ljava/lang/String;" &&
                    ref.parameterTypes[1].toString() == "I" &&
                    ref.parameterTypes[2].toString() == "Landroid/app/Notification;"
                ) {
                    if (insn.opcode == Opcode.INVOKE_VIRTUAL && insn is FiveRegisterInstruction && insn.registerCount == 4) {
                        val rC = insn.registerC
                        val rD = insn.registerD
                        val rE = insn.registerE
                        val rF = insn.registerF
                        if (rC in 0..15 && rD in 0..15 && rE in 0..15 && rF in 0..15) {
                            m.replaceInstruction(
                                i,
                                "invoke-static {v$rC, v$rD, v$rE, v$rF}, $HOOKS_CLASS->interceptNotificationNotify(Landroid/app/NotificationManager;Ljava/lang/String;ILandroid/app/Notification;)V",
                            )
                        }
                    } else if (insn.opcode == Opcode.INVOKE_VIRTUAL_RANGE && insn is RegisterRangeInstruction && insn.registerCount == 4) {
                        val s = insn.startRegister
                        val e = s + 3
                        m.replaceInstruction(
                            i,
                            "invoke-static/range {v$s .. v$e}, $HOOKS_CLASS->interceptNotificationNotify(Landroid/app/NotificationManager;Ljava/lang/String;ILandroid/app/Notification;)V",
                        )
                    }
                }
            }
        }
    }
}

internal fun BytecodePatchContext.ensureDuolingoStaticIconAndScreenshotShieldHook() {
    val debugEntry = mutableClassDefByOrNull("Lcom/duolingo/debug/DebugEntryActivity;")
    val debugOnCreate = debugEntry?.methods?.firstOrNull {
        it.name == "onCreate" &&
            it.returnType == "V" &&
            it.parameterTypes.size == 1 &&
            it.parameterTypes[0].toString() == "Landroid/os/Bundle;" &&
            it.implementation != null
    }
    if (debugOnCreate != null &&
        debugOnCreate.implementation!!.instructions.none { it.toString().contains("DuolingoHooks;->interceptDebugEntryActivity") }
    ) {
        debugOnCreate.addInstructions(
            0,
            """
                invoke-static/range {p0 .. p0}, $HOOKS_CLASS->interceptDebugEntryActivity(Landroid/app/Activity;)V
            """.trimIndent(),
        )
    }

    val iconReceiver = mutableClassDefByOrNull("Lcom/duolingo/feature/appicon/AppIconUpdateBroadcastReceiver;")
    iconReceiver?.methods?.firstOrNull {
        it.name == "onReceive" && it.returnType == "V" && it.implementation != null
    }?.injectSafeVoidGuardAtEntry(
        HOOKS_CLASS,
        "shouldBlockDynamicAppIcon",
        "zaxor_dl_allow_icon_rx",
    )

    val iconCallers = mutableListOf<String>()
    val screenCapCallers = mutableListOf<String>()
    classDefForEach { cls ->
        if (!cls.type.startsWith("Lcom/duolingo/") || cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
        var hasIconCall = false
        var hasScreenCapCall = false
        for (m in cls.methods) {
            val insns = m.implementation?.instructions ?: continue
            for (insn in insns) {
                if (insn.opcode != Opcode.INVOKE_VIRTUAL && insn.opcode != Opcode.INVOKE_VIRTUAL_RANGE) continue
                val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                if (cls.type.startsWith("Lcom/duolingo/feature/appicon/") &&
                    ref.definingClass == "Landroid/content/pm/PackageManager;" &&
                    ref.name == "setComponentEnabledSetting"
                ) {
                    hasIconCall = true
                }
                if (ref.definingClass == "Landroid/app/Activity;" &&
                    ref.name == "registerScreenCaptureCallback"
                ) {
                    hasScreenCapCall = true
                }
            }
        }
        if (hasIconCall) iconCallers += cls.type
        if (hasScreenCapCall) screenCapCallers += cls.type
    }

    for (owner in iconCallers) {
        val mutCls = mutableClassDefByOrNull(owner) ?: continue
        for (m in mutCls.methods) {
            val insns = m.implementation?.instructions?.toList() ?: continue
            for (i in insns.indices) {
                val insn = insns[i]
                if (insn.opcode != Opcode.INVOKE_VIRTUAL && insn.opcode != Opcode.INVOKE_VIRTUAL_RANGE) continue
                val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                if (ref.definingClass != "Landroid/content/pm/PackageManager;" ||
                    ref.name != "setComponentEnabledSetting" ||
                    ref.parameterTypes.size != 3 ||
                    ref.returnType != "V"
                ) continue

                if (insn.opcode == Opcode.INVOKE_VIRTUAL && insn is FiveRegisterInstruction && insn.registerCount == 4) {
                    val rC = insn.registerC
                    val rD = insn.registerD
                    val rE = insn.registerE
                    val rF = insn.registerF
                    if (rC in 0..15 && rD in 0..15 && rE in 0..15 && rF in 0..15) {
                        m.replaceInstruction(
                            i,
                            "invoke-static {v$rC, v$rD, v$rE, v$rF}, $HOOKS_CLASS->interceptSetComponentEnabledSetting(Landroid/content/pm/PackageManager;Landroid/content/ComponentName;II)V",
                        )
                    }
                } else if (insn.opcode == Opcode.INVOKE_VIRTUAL_RANGE && insn is RegisterRangeInstruction && insn.registerCount == 4) {
                    val s = insn.startRegister
                    val e = s + 3
                    m.replaceInstruction(
                        i,
                        "invoke-static/range {v$s .. v$e}, $HOOKS_CLASS->interceptSetComponentEnabledSetting(Landroid/content/pm/PackageManager;Landroid/content/ComponentName;II)V",
                    )
                }
            }
        }
    }

    for (owner in screenCapCallers) {
        val mutCls = mutableClassDefByOrNull(owner) ?: continue
        for (m in mutCls.methods) {
            val insns = m.implementation?.instructions?.toList() ?: continue
            for (i in insns.indices) {
                val insn = insns[i]
                if (insn.opcode != Opcode.INVOKE_VIRTUAL && insn.opcode != Opcode.INVOKE_VIRTUAL_RANGE) continue
                val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                if (ref.definingClass != "Landroid/app/Activity;" ||
                    ref.name != "registerScreenCaptureCallback" ||
                    ref.parameterTypes.size != 2 ||
                    ref.returnType != "V"
                ) continue

                if (insn.opcode == Opcode.INVOKE_VIRTUAL && insn is FiveRegisterInstruction && insn.registerCount == 3) {
                    val rC = insn.registerC
                    val rD = insn.registerD
                    val rE = insn.registerE
                    if (rC in 0..15 && rD in 0..15 && rE in 0..15) {
                        m.replaceInstruction(
                            i,
                            "invoke-static {v$rC, v$rD, v$rE}, $HOOKS_CLASS->interceptRegisterScreenCaptureCallback(Landroid/app/Activity;Ljava/lang/Object;Ljava/lang/Object;)V",
                        )
                    }
                } else if (insn.opcode == Opcode.INVOKE_VIRTUAL_RANGE && insn is RegisterRangeInstruction && insn.registerCount == 3) {
                    val s = insn.startRegister
                    val e = s + 2
                    m.replaceInstruction(
                        i,
                        "invoke-static/range {v$s .. v$e}, $HOOKS_CLASS->interceptRegisterScreenCaptureCallback(Landroid/app/Activity;Ljava/lang/Object;Ljava/lang/Object;)V",
                    )
                }
            }
        }
    }
}

internal fun BytecodePatchContext.ensureDuolingoLoginIntegrityHook() {
    val targetClasses = mutableListOf<String>()
    classDefForEach { cls ->
        if (!cls.type.startsWith("Lcom/duolingo/core/integrity/") || cls.type.startsWith(EXTENSION_PREFIX)) {
            return@classDefForEach
        }
        val hits = cls.methods.any { m ->
            m.returnType == "Ljava/lang/Object;" &&
                m.parameterTypes.isNotEmpty() &&
                m.implementation?.instructions?.any { insn ->
                    ((insn as? ReferenceInstruction)?.reference as? StringReference)?.string == "login:"
                } == true
        }
        if (hits) targetClasses += cls.type
    }

    var idx = 0
    for (owner in targetClasses) {
        val mutCls = mutableClassDefByOrNull(owner) ?: continue
        for (m in mutCls.methods) {
            if (m.returnType != "Ljava/lang/Object;" || m.parameterTypes.isEmpty()) continue
            val impl = m.implementation ?: continue
            val hasLoginMarker = impl.instructions.any { insn ->
                ((insn as? ReferenceInstruction)?.reference as? StringReference)?.string == "login:"
            }
            if (!hasLoginMarker) continue
            if (impl.instructions.any { it.toString().contains("DuolingoHooks;->shouldDisableLoginIntegrity") }) continue
            val isStatic = (m.accessFlags and com.android.tools.smali.dexlib2.AccessFlags.STATIC.value) != 0
            val paramRegs = (if (isStatic) 0 else 1) + m.parameterTypes.sumOf { t ->
                val s = t.toString()
                if (s == "J" || s == "D") 2 else 1
            }
            val localRegs = impl.registerCount - paramRegs
            if (localRegs < 1) continue
            idx++
            m.addInstructions(
                0,
                """
                    invoke-static {}, $HOOKS_CLASS->shouldDisableLoginIntegrity()Z
                    move-result v0
                    if-eqz v0, :zaxor_dl_allow_login_integrity_$idx
                    const/4 v0, 0x0
                    return-object v0
                    :zaxor_dl_allow_login_integrity_$idx
                """.trimIndent(),
            )
        }
    }
}

internal fun BytecodePatchContext.ensureDuolingoSuperMaxUnlockHook() {
    val subLevelCls = mutableClassDefByOrNull("Lcom/duolingo/data/user/SubscriberLevel;")
    val hasSub = subLevelCls?.methods?.firstOrNull {
        it.name == "hasSubscription" && it.parameterTypes.isEmpty() && it.returnType == "Z" && it.implementation != null
    }
    hasSub?.injectSafeBooleanOverrideAtEntry(
        HOOKS_CLASS,
        "shouldUnlockSuperMax",
        true,
        "zaxor_dl_allow_sub_level",
    )

    val userCls = mutableClassDefByOrNull("Lcom/duolingo/data/user/User;")
    val powerUpCheck = userCls?.methods?.firstOrNull {
        it.name == "C" &&
            it.parameterTypes.size == 1 &&
            it.parameterTypes[0].toString() == "Lcom/duolingo/core/shop/Inventory\$PowerUp;" &&
            it.returnType == "Z" &&
            it.implementation != null
    }
    if (powerUpCheck != null) {
        val impl = powerUpCheck.implementation!!
        val isStatic = (powerUpCheck.accessFlags and com.android.tools.smali.dexlib2.AccessFlags.STATIC.value) != 0
        val paramRegs = (if (isStatic) 0 else 1) + powerUpCheck.parameterTypes.sumOf { t ->
            val s = t.toString()
            if (s == "J" || s == "D") 2 else 1
        }
        val localRegs = impl.registerCount - paramRegs
        if (impl.registerCount <= 16 &&
            localRegs >= 1 &&
            impl.instructions.none { it.toString().contains("DuolingoHooks;->resolvePowerUpUnlocked") }
        ) {
            powerUpCheck.addInstructions(
                0,
                """
                    invoke-static {p1}, $HOOKS_CLASS->resolvePowerUpUnlocked(Ljava/lang/Enum;)Z
                    move-result v0
                    if-eqz v0, :zaxor_dl_allow_powerup
                    const/4 v0, 0x1
                    return v0
                    :zaxor_dl_allow_powerup
                """.trimIndent(),
            )
        }
    }
}

internal fun BytecodePatchContext.ensureDuolingoHiddenFeatureSwitchesHook() {
    val debugModelMarkers = listOf(
        "DuoWorldDebugSettings(showHomeFab=" to "resolveDuoWorldShowHomeFab",
        "PathDebugSettings(showLevelDebugNames=" to "resolvePathShowLevelDebugNames",
        "StoriesDebugSettings(keepContinueButtonEnabled=" to "resolveStoriesKeepContinueEnabled",
        "AvatarSuitsDebugSettings(treatPartnerEventSuitsAsEarned=" to "resolveAvatarSuitsTreatPartnerEarned",
    )

    val matchedClasses = mutableMapOf<String, String>()
    classDefForEach { cls ->
        if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
        val toStringMethod = cls.methods.firstOrNull {
            it.name == "toString" && it.parameterTypes.isEmpty() && it.returnType == "Ljava/lang/String;" && it.implementation != null
        } ?: return@classDefForEach
        for (insn in toStringMethod.implementation!!.instructions) {
            val str = ((insn as? ReferenceInstruction)?.reference as? StringReference)?.string ?: continue
            for ((marker, hookName) in debugModelMarkers) {
                if (str.startsWith(marker)) {
                    matchedClasses[cls.type] = hookName
                }
            }
        }
    }

    for ((clsType, hookName) in matchedClasses) {
        val mutCls = mutableClassDefByOrNull(clsType) ?: continue
        for (ctor in mutCls.methods) {
            if (ctor.name != "<init>" || ctor.returnType != "V" || ctor.parameterTypes.isEmpty()) continue
            if (ctor.parameterTypes[0].toString() != "Z") continue
            val impl = ctor.implementation ?: continue
            if (impl.registerCount > 16) continue
            if (impl.instructions.any { it.toString().contains("DuolingoHooks;->$hookName") }) continue
            ctor.addInstructions(
                0,
                """
                    invoke-static {p1}, $HOOKS_CLASS->$hookName(Z)Z
                    move-result p1
                """.trimIndent(),
            )
        }
    }
}
