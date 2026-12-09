// patches/src/main/kotlin/app/zaxor/patches/soundcloud/system/SoundCloudGoPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Local Go+ /configuration flags, upsell/plan-conversion hiding & client ad/placement suppression

package app.zaxor.patches.soundcloud.system

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.patch
import app.zaxor.patches.soundcloud.settings.soundCloudSettingsMenuPatch
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.CATEGORY_SYSTEM
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.COMPATIBILITY_SOUNDCLOUD
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.GO_CLASS
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.SC_ROOT
import app.zaxor.patches.soundcloud.shared.SoundCloudFeatureId
import app.zaxor.patches.soundcloud.shared.ensureSectionsFilterHooked
import app.zaxor.patches.soundcloud.shared.exactMethod
import app.zaxor.patches.soundcloud.shared.exactMethodOrNull
import app.zaxor.patches.soundcloud.shared.indexAfterSuperCall
import app.zaxor.patches.soundcloud.shared.localRegisterCount
import app.zaxor.patches.soundcloud.shared.markSoundCloudFeatureApplied
import app.zaxor.patches.soundcloud.shared.stringConstants
import app.zaxor.patches.soundcloud.shared.wrapEveryReturn
import app.morphe.patcher.patch.mutableClassDefByOrNull
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

@Suppress("unused")
val soundCloudGoPatch = patch(
    name = "SoundCloud Go+ & Ad/Upsell Controls",
    description = "Controls local Go+ plan and /configuration feature flags (offline_sync, no_audio_ads, hq_audio), hides Go upsell and user plan conversion screens, and disables client ad requests and ad display placements. SoundCloud servers still govern stream URLs, downloads, and audio quality.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SOUNDCLOUD)
    category(CATEGORY_SYSTEM)
    dependsOn(soundCloudSettingsMenuPatch)

    execute {
        markSoundCloudFeatureApplied(SoundCloudFeatureId.SOUNDCLOUD_GO)

        val featureOps = "${SC_ROOT}configuration/features/DefaultFeatureOperations;"
        val featureStorage = "${SC_ROOT}configuration/features/FeatureStorage;"
        val consumerPlan = "${SC_ROOT}configuration/plans/ConsumerPlan;"
        val userConsumerPlan = "${SC_ROOT}configuration/plans/UserConsumerPlan;"
        val featurePlanClass = "${SC_ROOT}configuration/plans/Feature;"
        val tier = "${SC_ROOT}configuration/plans/Tier;"

        // 0. Override Feature.<init> and UserConsumerPlan.<init> directly at parse time (V4n1X / 2kshoka / Longthree1 / Kondratjev parity, live-toggleable).
        listOf(
            listOf("Ljava/lang/String;", "Z", "Ljava/util/List;"),
            listOf("Ljava/lang/String;", "Z"),
        ).forEach { params ->
            exactMethodOrNull(
                featurePlanClass,
                name = "<init>",
                returnType = "V",
                parameters = params,
            )?.addInstructions(
                0,
                """
                    invoke-static/range { p1 .. p2 }, $GO_CLASS->filterFeatureEnabled(Ljava/lang/String;Z)Z
                    move-result p2
                """.trimIndent(),
            )
        }

        exactMethodOrNull(
            userConsumerPlan,
            name = "<init>",
            returnType = "V",
            parameters = listOf(
                "Ljava/lang/String;",
                "Z",
                "Ljava/lang/String;",
                "Ljava/util/List;",
                "Ljava/lang/String;",
                "Ljava/lang/String;",
            ),
        )?.addInstructions(
            0,
            """
                invoke-static/range { p1 .. p1 }, $GO_CLASS->resolvePlanTierString(Ljava/lang/String;)Ljava/lang/String;
                move-result-object p1
                invoke-static/range { p5 .. p5 }, $GO_CLASS->resolvePlanCode(Ljava/lang/String;)Ljava/lang/String;
                move-result-object p5
                invoke-static/range { p6 .. p6 }, $GO_CLASS->resolvePlanTitle(Ljava/lang/String;)Ljava/lang/String;
                move-result-object p6
            """.trimIndent(),
        )

        // Override ConfigurationSettingsStorage pending_plan_downgrade -> Tier.HIGH to prevent offboarding/downgrade checks.
        mutableClassDefByOrNull("${SC_ROOT}configuration/data/ConfigurationSettingsStorage;")
            ?.methods
            ?.firstOrNull { m ->
                m.implementation != null &&
                    m.returnType == tier &&
                    m.parameterTypes.isEmpty() &&
                    "pending_plan_downgrade" in m.stringConstants()
            }?.wrapEveryReturn(
                Opcode.RETURN_OBJECT,
                "$GO_CLASS->resolveTier(Ljava/lang/Object;)Ljava/lang/Object;",
                castTo = tier,
            )

        // Suppress DefaultConfigurationUpdatesLifecycleObserver onboarding/offboarding transition triggers across versions.
        mutableClassDefByOrNull("${SC_ROOT}configuration/DefaultConfigurationUpdatesLifecycleObserver;")
            ?.methods
            ?.filter { m ->
                m.implementation != null &&
                    m.returnType == "V" &&
                    m.parameterTypes.any { p ->
                        val s = p.toString()
                        s.contains("TransitionType\$Offboarding") || s.contains("TransitionType\$Onboarding")
                    }
            }?.forEach { method ->
                if (method.localRegisterCount() >= 1) {
                    method.addInstructionsWithLabels(
                        0,
                        """
                            invoke-static {}, $GO_CLASS->shouldHideUpsells()Z
                            move-result v0
                            if-eqz v0, :zaxor_sc_go_keep_cfg_transition
                            return-void
                            :zaxor_sc_go_keep_cfg_transition
                            nop
                        """.trimIndent(),
                    )
                }
            }

        // 1. /configuration persistence & local Go+ plan / feature flags (offline_sync, no_audio_ads, hq_audio)
        exactMethod(
            featureOps,
            name = "updateFeatures",
            returnType = "V",
            parameters = listOf("Ljava/util/List;"),
        ).addInstructions(
            0,
            """
                invoke-static/range { p1 .. p1 }, $GO_CLASS->transformFeatures(Ljava/util/List;)Ljava/util/List;
                move-result-object p1
            """.trimIndent(),
        )

        exactMethod(
            featureOps,
            name = "updateConsumerPlan",
            returnType = "V",
            parameters = listOf(userConsumerPlan),
        ).addInstructions(
            0,
            """
                invoke-static/range { p1 .. p1 }, $GO_CLASS->transformUserConsumerPlan(Ljava/lang/Object;)Ljava/lang/Object;
                move-result-object p1
                check-cast p1, $userConsumerPlan
            """.trimIndent(),
        )

        exactMethod(
            featureOps,
            name = "getCurrentConsumerPlan",
            returnType = consumerPlan,
            parameters = emptyList(),
        ).wrapEveryReturn(
            Opcode.RETURN_OBJECT,
            "$GO_CLASS->resolveConsumerPlan(Ljava/lang/Object;)Ljava/lang/Object;",
            castTo = consumerPlan,
        )

        exactMethod(
            featureOps,
            name = "getCurrentTier",
            returnType = tier,
            parameters = emptyList(),
        ).wrapEveryReturn(
            Opcode.RETURN_OBJECT,
            "$GO_CLASS->resolveTier(Ljava/lang/Object;)Ljava/lang/Object;",
            castTo = tier,
        )

        exactMethod(
            featureOps,
            name = "isHighQualityAudioEnabled",
            returnType = "Z",
            parameters = emptyList(),
        ).wrapEveryReturn(
            Opcode.RETURN,
            "$GO_CLASS->isHqAudioEnabled(Z)Z",
        )

        exactMethod(
            featureOps,
            name = "isOfflineContentEnabled",
            returnType = "Z",
            parameters = emptyList(),
        ).wrapEveryReturn(
            Opcode.RETURN,
            "$GO_CLASS->isOfflineSyncEnabled(Z)Z",
        )

        exactMethodOrNull(
            featureStorage,
            name = "b",
            returnType = "Z",
            parameters = listOf("Ljava/lang/String;"),
        )?.let { method ->
            if (method.localRegisterCount() >= 1) {
                method.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static/range { p1 .. p1 }, $GO_CLASS->filterFeatureOverride(Ljava/lang/String;)I
                        move-result v0
                        if-ltz v0, :zaxor_sc_go_stock_feature
                        return v0
                        :zaxor_sc_go_stock_feature
                        nop
                    """.trimIndent(),
                )
            }
        }

        // 2. Hide Go upsell screens & user plan conversion screens
        val upsellBoolGetters = listOf(
            "getUpsellBothTiers",
            "getUpsellHighQualityAudio",
            "getUpsellHighTier",
            "getUpsellMidTier",
            "getUpsellOfflineContent",
            "getUpsellRemoveAudioAds",
            "isHighTierTrialEligible",
        )
        for (methodName in upsellBoolGetters) {
            exactMethodOrNull(
                featureOps,
                name = methodName,
                returnType = "Z",
                parameters = emptyList(),
            )?.wrapEveryReturn(
                Opcode.RETURN,
                "$GO_CLASS->shouldShowUpsell(Z)Z",
            )
        }

        val simplePaywall = "${SC_ROOT}payments/paywall/SimplePaywallActivity;"
        listOf(
            simplePaywall,
            "${SC_ROOT}payments/plantransitions/ui/consumer/offboarding/FanOffboardingActivity;",
        ).forEach { activityClass ->
            exactMethodOrNull(
                activityClass,
                name = "onCreate",
                returnType = "V",
                parameters = listOf("Landroid/os/Bundle;"),
            )?.let { method ->
                if (method.localRegisterCount() >= 1 && !app.zaxor.patches.shared.isParamRegisterClobbered(method, 0)) {
                    val insertAt = method.indexAfterSuperCall("onCreate")
                    method.addInstructionsWithLabels(
                        insertAt,
                        """
                            invoke-static {}, $GO_CLASS->shouldHideUpsells()Z
                            move-result v0
                            if-eqz v0, :zaxor_sc_go_keep_paywall
                            invoke-virtual/range { p0 .. p0 }, Landroid/app/Activity;->finish()V
                            return-void
                            :zaxor_sc_go_keep_paywall
                            nop
                        """.trimIndent(),
                    )
                }
            }
        }

        // SimplePaywallActivity inherits RootActivity.onCreate() and initializes UI in x() + onNewIntent().
        listOf(
            "x" to emptyList(),
            "onNewIntent" to listOf("Landroid/content/Intent;"),
        ).forEach { (methodName, params) ->
            exactMethodOrNull(
                simplePaywall,
                name = methodName,
                returnType = "V",
                parameters = params,
            )?.let { method ->
                if (method.localRegisterCount() >= 1) {
                    val insertAt = if (methodName == "onNewIntent") {
                        method.indexAfterSuperCall("onNewIntent")
                    } else {
                        0
                    }
                    method.addInstructionsWithLabels(
                        insertAt,
                        """
                            invoke-static {}, $GO_CLASS->shouldHideUpsells()Z
                            move-result v0
                            if-eqz v0, :zaxor_sc_go_keep_paywall_entry
                            invoke-virtual/range { p0 .. p0 }, Landroid/app/Activity;->finish()V
                            return-void
                            :zaxor_sc_go_keep_paywall_entry
                            nop
                        """.trimIndent(),
                    )
                }
            }
        }

        val planTransNav = "${SC_ROOT}listeners/navigation/DefaultPlanTransitionsNavigator;"
        listOf(
            "a" to listOf("${SC_ROOT}foundation/upsell/UpsellContext;"),
            "b" to listOf("${SC_ROOT}foundation/actions/models/PlanPickerParams;"),
        ).forEach { (methodName, params) ->
            exactMethodOrNull(
                planTransNav,
                name = methodName,
                returnType = "V",
                parameters = params,
            )?.let { method ->
                if (method.localRegisterCount() >= 1) {
                    method.addInstructionsWithLabels(
                        0,
                        """
                            invoke-static {}, $GO_CLASS->shouldHideUpsells()Z
                            move-result v0
                            if-eqz v0, :zaxor_sc_go_keep_nav
                            return-void
                            :zaxor_sc_go_keep_nav
                            nop
                        """.trimIndent(),
                    )
                }
            }
        }

        // 3. Disable client ad requests & display ad placements
        listOf(
            "getShouldRequestAds",
            "isForceTestingAdsEnabled",
            "isMonetizableAdGeo",
        ).forEach { methodName ->
            exactMethodOrNull(
                featureOps,
                name = methodName,
                returnType = "Z",
                parameters = emptyList(),
            )?.wrapEveryReturn(
                Opcode.RETURN,
                "$GO_CLASS->shouldRequestAds(Z)Z",
            )
        }

        val adPlacementConfig = "${SC_ROOT}ads/display/data/config/AdPlacementConfiguration;"
        exactMethodOrNull(
            "${SC_ROOT}ads/display/data/config/DisplayAdConfigRepository;",
            name = "d",
            returnType = adPlacementConfig,
            parameters = listOf("${SC_ROOT}foundation/domain/configuration/ApiAdPlacement;"),
        )?.wrapEveryReturn(
            Opcode.RETURN_OBJECT,
            "$GO_CLASS->filterAdPlacementConfig(Ljava/lang/Object;)Ljava/lang/Object;",
            castTo = adPlacementConfig,
        )

        val displayAdVariant = "${SC_ROOT}ads/display/data/config/DisplayAdFeatures\$Variant;"
        exactMethodOrNull(
            "${SC_ROOT}ads/display/data/config/DisplayAdFeatures;",
            name = "b",
            returnType = displayAdVariant,
            parameters = listOf(adPlacementConfig),
        )?.wrapEveryReturn(
            Opcode.RETURN_OBJECT,
            "$GO_CLASS->filterDisplayAdVariant(Ljava/lang/Object;)Ljava/lang/Object;",
            castTo = displayAdVariant,
        )

        val upsellType = "${SC_ROOT}upsell/UpsellType;"
        val mobileProductsGraph = "${SC_ROOT}upsell/ApiMobileProductsGraph;"
        listOf(
            "getNavbarUpsellAndProducts",
            "getToolbarUpsellAndProducts",
        ).forEach { methodName ->
            exactMethodOrNull(
                "${SC_ROOT}upsell/UpsellVisibilityController;",
                name = methodName,
                returnType = upsellType,
                parameters = listOf(mobileProductsGraph),
            )?.wrapEveryReturn(
                Opcode.RETURN_OBJECT,
                "$GO_CLASS->filterUpsellType(Ljava/lang/Object;)Ljava/lang/Object;",
                castTo = upsellType,
            )
        }
        exactMethodOrNull(
            "${SC_ROOT}upsell/UpsellVisibilityController;",
            name = "mapToPlan",
            returnType = upsellType,
        )?.wrapEveryReturn(
            Opcode.RETURN_OBJECT,
            "$GO_CLASS->filterUpsellType(Ljava/lang/Object;)Ljava/lang/Object;",
            castTo = upsellType,
        )

        exactMethodOrNull(
            "${SC_ROOT}ads/timer/AdTimerManagerImpl;",
            name = "isActive",
            returnType = "Z",
            parameters = emptyList(),
        )?.wrapEveryReturn(
            Opcode.RETURN,
            "$GO_CLASS->shouldRequestAds(Z)Z",
        )

        val fanOnboarding = "${SC_ROOT}payments/plantransitions/ui/consumer/onboarding/FanOnboardingBottomSheetFragment;"
        exactMethodOrNull(
            fanOnboarding,
            name = "onAttach",
            returnType = "V",
            parameters = listOf("Landroid/content/Context;"),
        )?.let { method ->
            if (method.localRegisterCount() >= 1 && !app.zaxor.patches.shared.isParamRegisterClobbered(method, 0)) {
                val insertAt = method.indexAfterSuperCall("onAttach")
                method.addInstructionsWithLabels(
                    insertAt,
                    """
                        invoke-static {}, $GO_CLASS->shouldHideUpsells()Z
                        move-result v0
                        if-eqz v0, :zaxor_sc_go_keep_onboarding
                        invoke-virtual/range { p0 .. p0 }, Landroidx/fragment/app/DialogFragment;->dismissAllowingStateLoss()V
                        :zaxor_sc_go_keep_onboarding
                        nop
                    """.trimIndent(),
                )
            }
        }

        // onAttach() has 0 local registers on newer builds; dismiss inside onCreateDialog() and bypass ViewModel in onDismiss().
        exactMethodOrNull(
            fanOnboarding,
            name = "onCreateDialog",
            returnType = "Landroid/app/Dialog;",
            parameters = listOf("Landroid/os/Bundle;"),
        )?.let { method ->
            if (method.localRegisterCount() >= 2) {
                val afterSuper = method.indexAfterSuperCall("onCreateDialog")
                if (afterSuper > 0 && afterSuper < method.instructions.count()) {
                    val moveInsn = method.getInstruction(afterSuper)
                    if (moveInsn.opcode == Opcode.MOVE_RESULT_OBJECT && moveInsn is OneRegisterInstruction) {
                        val dialogReg = moveInsn.registerA
                        val flagReg = if (dialogReg == 0) 1 else 0
                        method.addInstructionsWithLabels(
                            afterSuper + 1,
                            """
                                invoke-static {}, $GO_CLASS->shouldHideUpsells()Z
                                move-result v$flagReg
                                if-eqz v$flagReg, :zaxor_sc_go_keep_onboarding_dialog
                                invoke-virtual/range { p0 .. p0 }, Landroidx/fragment/app/DialogFragment;->dismissAllowingStateLoss()V
                                return-object v$dialogReg
                                :zaxor_sc_go_keep_onboarding_dialog
                                nop
                            """.trimIndent(),
                        )
                    }
                }
            }
        }

        exactMethodOrNull(
            fanOnboarding,
            name = "onDismiss",
            returnType = "V",
            parameters = listOf("Landroid/content/DialogInterface;"),
        )?.let { method ->
            if (method.localRegisterCount() >= 1) {
                method.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static {}, $GO_CLASS->shouldHideUpsells()Z
                        move-result v0
                        if-eqz v0, :zaxor_sc_go_keep_onboarding_dismiss
                        invoke-super/range { p0 .. p1 }, Landroidx/fragment/app/DialogFragment;->onDismiss(Landroid/content/DialogInterface;)V
                        return-void
                        :zaxor_sc_go_keep_onboarding_dismiss
                        nop
                    """.trimIndent(),
                )
            }
        }
        val kotlinUnitField = mutableClassDefByOrNull("Lkotlin/Unit;")?.fields?.firstOrNull {
            com.android.tools.smali.dexlib2.AccessFlags.STATIC.isSet(it.accessFlags) && it.type == "Lkotlin/Unit;"
        }?.name ?: "INSTANCE"

        val planTransitionMgr = "${SC_ROOT}payments/plantransitions/ui/PlanTransitionManager;"
        mutableClassDefByOrNull(planTransitionMgr)?.methods?.filter { m ->
            m.implementation != null &&
                m.returnType == "Ljava/lang/Object;" &&
                m.parameterTypes.lastOrNull()?.toString() == "Lkotlin/coroutines/jvm/internal/ContinuationImpl;" &&
                (m.parameterTypes.size == 2 || (m.parameterTypes.size == 3 && m.parameterTypes[0].toString() == "${SC_ROOT}payments/plantransitions/pub/PlanInTransition\$Fan;"))
        }?.forEach { method ->
            if (method.localRegisterCount() >= 1) {
                method.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static {}, $GO_CLASS->shouldHideUpsells()Z
                        move-result v0
                        if-eqz v0, :zaxor_sc_go_keep_transition
                        sget-object v0, Lkotlin/Unit;->$kotlinUnitField:Lkotlin/Unit;
                        return-object v0
                        :zaxor_sc_go_keep_transition
                        nop
                    """.trimIndent(),
                )
            }
        }

        exactMethodOrNull(
            "${SC_ROOT}restart/app/RestartAppKt;",
            name = "a",
            returnType = "V",
            parameters = listOf("Landroid/content/Context;"),
        )?.let { method ->
            if (method.localRegisterCount() >= 1) {
                method.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static {}, $GO_CLASS->shouldBlockAppRestart()Z
                        move-result v0
                        if-eqz v0, :zaxor_sc_go_allow_restart
                        return-void
                        :zaxor_sc_go_allow_restart
                        nop
                    """.trimIndent(),
                )
            }
        }

        // 4. Deep queue-start, mid-queue, interstitial, banner, serialization-ctor & section ad suppression
        ensureSectionsFilterHooked()

        val gamCfg = "${SC_ROOT}ads/display/data/config/GamConfiguration;"
        val aditudeCfg = "${SC_ROOT}ads/display/data/config/AditudeConfiguration;"
        exactMethodOrNull(
            adPlacementConfig,
            name = "<init>",
            returnType = "V",
            parameters = listOf("Z", gamCfg, aditudeCfg),
        )?.addInstructions(
            0,
            """
                invoke-static/range { p1 .. p1 }, $GO_CLASS->filterDisplayPlacementEnabled(Z)Z
                move-result p1
            """.trimIndent(),
        )
        exactMethodOrNull(
            adPlacementConfig,
            name = "<init>",
            returnType = "V",
            parameters = listOf("I", "Z", gamCfg, aditudeCfg),
        )?.addInstructions(
            0,
            """
                invoke-static/range { p2 .. p2 }, $GO_CLASS->filterDisplayPlacementEnabled(Z)Z
                move-result p2
            """.trimIndent(),
        )

        exactMethodOrNull(
            "${SC_ROOT}ads/promoted/queuestart/ShouldInsertQueueStartAd;",
            name = "a",
            returnType = "Ljava/lang/Object;",
        )?.let { method ->
            if (method.localRegisterCount() >= 1) {
                method.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static {}, $GO_CLASS->isAdsBlocked()Z
                        move-result v0
                        if-eqz v0, :zaxor_sc_go_keep_qstart
                        sget-object v0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;
                        return-object v0
                        :zaxor_sc_go_keep_qstart
                        nop
                    """.trimIndent(),
                )
            }
        }

        exactMethodOrNull(
            "${SC_ROOT}ads/promoted/PromotedPlayerAdsController;",
            returnType = "V",
            parameters = listOf("${SC_ROOT}ads/player/PlayerAdsController\$AdFetchReason;"),
        )?.let { method ->
            if (method.localRegisterCount() >= 1) {
                method.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static {}, $GO_CLASS->isAdsBlocked()Z
                        move-result v0
                        if-eqz v0, :zaxor_sc_go_keep_ad_req
                        return-void
                        :zaxor_sc_go_keep_ad_req
                        nop
                    """.trimIndent(),
                )
            }
        }

        exactMethodOrNull(
            "${SC_ROOT}ads/promoted/PromotedAdsOperations;",
            name = "e",
            returnType = "Ljava/util/List;",
            parameters = listOf(
                "${SC_ROOT}foundation/playqueue/PlayQueueItem\$Playable\$Track;",
                "${SC_ROOT}foundation/ads/AdWithPriority;",
                "${SC_ROOT}foundation/ads/AdPlacement;",
                "${SC_ROOT}foundation/ads/ApiAdsForTrack;",
                "${SC_ROOT}foundation/ads/ProgrammaticTrackers;",
                "Ljava/lang/String;",
                "${SC_ROOT}foundation/ads/TrackType;",
            ),
        )?.let { method ->
            if (method.localRegisterCount() >= 1) {
                method.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static/range { p1 .. p1 }, $GO_CLASS->trackWithoutAds(Ljava/lang/Object;)Ljava/util/List;
                        move-result-object v0
                        if-eqz v0, :zaxor_sc_go_keep_ad_queue
                        return-object v0
                        :zaxor_sc_go_keep_ad_queue
                        nop
                    """.trimIndent(),
                )
            }
        }

        exactMethodOrNull(
            "${SC_ROOT}ads/display/ui/interstitial/DefaultInterstitialAdController;",
            name = "a",
            returnType = "Ljava/lang/Object;",
        )?.let { method ->
            if (method.localRegisterCount() >= 1) {
                method.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static {}, $GO_CLASS->isAdsBlocked()Z
                        move-result v0
                        if-eqz v0, :zaxor_sc_go_keep_interstitial
                        sget-object v0, Lkotlin/Unit;->$kotlinUnitField:Lkotlin/Unit;
                        return-object v0
                        :zaxor_sc_go_keep_interstitial
                        nop
                    """.trimIndent(),
                )
            }
        }

        val bannerConditions = "${SC_ROOT}ads/display/ui/banner/main/BannerAdFetchConditionsImpl;"
        listOf("a", "b", "c", "d", "e").forEach { methodName ->
            exactMethodOrNull(
                bannerConditions,
                name = methodName,
                returnType = "Z",
                parameters = emptyList(),
            )?.wrapEveryReturn(
                Opcode.RETURN,
                "$GO_CLASS->shouldRequestAds(Z)Z",
            )
        }
    }
}
