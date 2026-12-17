/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/tinder/shared/TinderHookEngine.kt

package app.zaxor.patches.tinder.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.zaxor.patches.shared.injectSafeFeatureMarker
import app.zaxor.patches.shared.injectSafePostSuperOnCreateInterceptor
import app.zaxor.patches.shared.injectSafeVoidGuardAtEntry
import app.zaxor.patches.shared.isParamIntactBefore
import app.zaxor.patches.shared.parameterRegisterSlotCount
import app.zaxor.patches.tinder.shared.TinderConstants.APP_CLASS
import app.zaxor.patches.tinder.shared.TinderConstants.HOOKS_CLASS
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private fun MutableMethod.tinderLocalCount(): Int {
    val impl = implementation ?: return 0
    return (impl.registerCount - this.parameterRegisterSlotCount()).coerceAtLeast(0)
}

private fun MutableMethod.tinderSmaliReg(rawReg: Int): String {
    val locals = tinderLocalCount()
    return if (rawReg < locals) "v$rawReg" else "p${rawReg - locals}"
}

private fun MutableMethod.callsTinderHooks(methodName: String): Boolean =
    implementation?.instructions?.any { insn ->
        val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
        ref != null && ref.definingClass == HOOKS_CLASS && ref.name == methodName
    } == true

private fun BytecodePatchContext.hookViewExitWithThis(
    classType: String,
    methodName: String,
    paramTypes: List<String>?,
    hooksCallbackName: String,
) {
    val cls = mutableClassDefByOrNull(classType) ?: return
    for (m in cls.methods) {
        if (m.name != methodName || m.returnType != "V" || m.implementation == null) continue
        if (paramTypes != null && m.parameterTypes.map { it.toString() } != paramTypes) continue
        if (m.callsTinderHooks(hooksCallbackName)) continue
        val thisRawReg = m.tinderLocalCount()
        val retSites = m.instructions.withIndex().filter { (idx, insn) ->
            insn.opcode == Opcode.RETURN_VOID && m.isParamIntactBefore(0, idx)
        }.asReversed()
        val invokeLine = if (thisRawReg <= 15) {
            "invoke-static {p0}, $HOOKS_CLASS->$hooksCallbackName(Landroid/view/View;)V"
        } else {
            "invoke-static/range {p0 .. p0}, $HOOKS_CLASS->$hooksCallbackName(Landroid/view/View;)V"
        }
        for ((idx, _) in retSites) {
            m.addInstructions(idx, invokeLine)
        }
    }
}

private fun BytecodePatchContext.hookPostSuperOnCreateVoidCallback(
    classType: String,
    hooksCallbackName: String,
    paramDescriptor: String,
) {
    val cls = mutableClassDefByOrNull(classType) ?: return
    val onCreate = cls.methods.firstOrNull {
        it.name == "onCreate" &&
            it.returnType == "V" &&
            it.parameterTypes.size == 1 &&
            it.parameterTypes[0].toString() == "Landroid/os/Bundle;" &&
            it.implementation != null
    } ?: return
    if (onCreate.callsTinderHooks(hooksCallbackName)) return
    val superIdx = onCreate.instructions.indexOfFirst { insn ->
        (insn.opcode == Opcode.INVOKE_SUPER || insn.opcode == Opcode.INVOKE_SUPER_RANGE) &&
            ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.name == "onCreate"
    }
    if (superIdx < 0 || !onCreate.isParamIntactBefore(0, superIdx + 1)) return
    val thisRawReg = onCreate.tinderLocalCount()
    val invokeLine = if (thisRawReg <= 15) {
        "invoke-static {p0}, $HOOKS_CLASS->$hooksCallbackName($paramDescriptor)V"
    } else {
        "invoke-static/range {p0 .. p0}, $HOOKS_CLASS->$hooksCallbackName($paramDescriptor)V"
    }
    onCreate.addInstructions(superIdx + 1, invokeLine)
}

internal fun BytecodePatchContext.ensureTinderAppCreateHook() {
    val appCls = mutableClassDefByOrNull(APP_CLASS) ?: return
    val onCreate = appCls.methods.firstOrNull {
        it.name == "onCreate" && it.parameterTypes.isEmpty() && it.returnType == "V" && it.implementation != null
    } ?: appCls.methods.firstOrNull {
        it.name == "attachBaseContext" && it.returnType == "V" && it.implementation != null
    } ?: return
    if (onCreate.callsTinderHooks("onApplicationCreate")) return
    onCreate.addInstructions(
        0,
        "invoke-static/range {p0 .. p0}, $HOOKS_CLASS->onApplicationCreate(Landroid/app/Application;)V",
    )
}

internal fun BytecodePatchContext.markTinderFeatureApplied(featureId: String) {
    injectSafeFeatureMarker(APP_CLASS, HOOKS_CLASS, "markFeatureApplied", featureId)
}

internal fun BytecodePatchContext.ensureTinderAdActivityHook() {
    val modalTargets = listOf(
        Triple("Lcom/facebook/ads/AudienceNetworkActivity;", "interceptAdActivity", "interceptAdActivityVoid"),
        Triple("Lcom/google/android/libraries/ads/mobile/sdk/common/AdActivity;", "interceptAdActivity", "interceptAdActivityVoid"),
        Triple("Lcom/tinder/feature/autotopup/internal/view/AutoTopUpUpsellActivity;", "interceptUpsellActivity", "interceptUpsellActivityVoid"),
        Triple("Lcom/tinder/feature/chat/internal/messageads/activity/AdMessageChatActivity;", "interceptSponsoredMessageActivity", "interceptSponsoredMessageActivityVoid"),
    )
    for ((clsName, boolMethod, voidMethod) in modalTargets) {
        val cls = mutableClassDefByOrNull(clsName) ?: continue
        val onCreate = cls.methods.firstOrNull {
            it.name == "onCreate" && it.returnType == "V" &&
                it.parameterTypes.size == 1 && it.parameterTypes[0].toString() == "Landroid/os/Bundle;" &&
                it.implementation != null
        } ?: continue
        if (onCreate.callsTinderHooks(boolMethod) || onCreate.callsTinderHooks(voidMethod)) continue
        val lbl = "zaxor_td_allow_" + clsName.hashCode().and(0xFFFF)
        onCreate.injectSafePostSuperOnCreateInterceptor(HOOKS_CLASS, boolMethod, lbl, voidMethod)
    }

    hookPostSuperOnCreateVoidCallback(
        classType = "Lcom/tinder/feature/secretadmirer/internal/view/SecretAdmirerUpsellDialogFragment;",
        hooksCallbackName = "onSecretAdmirerUpsellCreated",
        paramDescriptor = "Ljava/lang/Object;",
    )

    hookViewExitWithThis(
        classType = "Lcom/tinder/match/views/PlatinumMatchListUpsellView;",
        methodName = "<init>",
        paramTypes = listOf("Landroid/content/Context;", "Landroid/util/AttributeSet;"),
        hooksCallbackName = "onPlatinumUpsellViewCreated",
    )

    mutableClassDefByOrNull("Lcom/tinder/api/recs/v1/DecoratedRec;")?.methods?.firstOrNull {
        it.name == "is_superlike_upsell" &&
            it.parameterTypes.isEmpty() &&
            it.returnType == "Ljava/lang/Boolean;" &&
            it.implementation != null
    }?.let { upsellGetter ->
        if (!upsellGetter.callsTinderHooks("filterSuperLikeUpsellFlag")) {
            val retSites = upsellGetter.instructions.withIndex().filter { (_, insn) ->
                insn.opcode == Opcode.RETURN_OBJECT && insn is OneRegisterInstruction
            }.asReversed()
            for ((idx, insn) in retSites) {
                val rawReg = (insn as OneRegisterInstruction).registerA
                val regName = upsellGetter.tinderSmaliReg(rawReg)
                val invokeLine = if (rawReg <= 15) {
                    "invoke-static {$regName}, $HOOKS_CLASS->filterSuperLikeUpsellFlag(Ljava/lang/Boolean;)Ljava/lang/Boolean;"
                } else {
                    "invoke-static/range {$regName .. $regName}, $HOOKS_CLASS->filterSuperLikeUpsellFlag(Ljava/lang/Boolean;)Ljava/lang/Boolean;"
                }
                upsellGetter.addInstructions(idx, "$invokeLine\nmove-result-object $regName")
            }
        }
    }
}

internal fun BytecodePatchContext.ensureTinderSdkTelemetryAndAdShieldHook() {
    val sdkTargets = linkedMapOf(
        "Lcom/google/firebase/analytics/FirebaseAnalytics;" to setOf("logEvent", "setCurrentScreen"),
        "Lcom/appsflyer/AppsFlyerLib;" to setOf("logEvent", "start", "logAdRevenue"),
    )
    classDefForEach { cd ->
        if (!AccessFlags.ABSTRACT.isSet(cd.accessFlags) &&
            !AccessFlags.INTERFACE.isSet(cd.accessFlags) &&
            cd.superclass == "Lcom/appsflyer/AppsFlyerLib;"
        ) {
            sdkTargets[cd.type] = setOf("logEvent", "start", "logAdRevenue")
        }
    }
    for ((clsName, methodNames) in sdkTargets) {
        val cls = mutableClassDefByOrNull(clsName) ?: continue
        for (m in cls.methods) {
            if (m.name !in methodNames || m.returnType != "V" || m.implementation == null) continue
            if (m.callsTinderHooks("shouldSuppressTelemetry")) continue
            val lbl = "zaxor_td_allow_" + (clsName.hashCode() xor m.name.hashCode()).and(0xFFFF)
            m.injectSafeVoidGuardAtEntry(HOOKS_CLASS, "shouldSuppressTelemetry", lbl)
        }
    }

    mutableClassDefByOrNull("Lio/sentry/android/core/FeedbackShakeIntegration;")?.methods?.firstOrNull {
        it.name == "onActivityResumed" &&
            it.returnType == "V" &&
            it.parameterTypes.size == 1 &&
            it.parameterTypes[0].toString() == "Landroid/app/Activity;" &&
            it.implementation != null
    }?.let { shakeResume ->
        if (!shakeResume.callsTinderHooks("shouldDisableShakeFeedback")) {
            shakeResume.injectSafeVoidGuardAtEntry(
                HOOKS_CLASS,
                "shouldDisableShakeFeedback",
                "zaxor_td_allow_sentry_shake",
            )
        }
    }
}

internal fun BytecodePatchContext.ensureTinderSwipeAndActionGuardHook() {
    val attrCtorParams = listOf("Landroid/content/Context;", "Landroid/util/AttributeSet;")
    hookViewExitWithThis("Lcom/tinder/recs/view/SuperLikeButton;", "<init>", attrCtorParams, "onSuperLikeButtonCreated")
    hookViewExitWithThis("Lcom/tinder/boost/view/BoostButtonView;", "<init>", attrCtorParams, "onBoostButtonCreated")
    hookViewExitWithThis("Lcom/tinder/gamepad/view/GamepadPassButton;", "<init>", attrCtorParams, "onPassButtonCreated")
    hookViewExitWithThis("Lcom/tinder/gamepad/view/LikeButton;", "<init>", attrCtorParams, "onLikeButtonCreated")

    mutableClassDefByOrNull("Lcom/tinder/boost/view/BoostButtonView;")?.methods?.firstOrNull {
        it.name == "setOnClickListener" &&
            it.returnType == "V" &&
            it.parameterTypes.size == 1 &&
            it.parameterTypes[0].toString() == "Landroid/view/View\$OnClickListener;" &&
            it.implementation != null
    }?.let { setClick ->
        if (!setClick.callsTinderHooks("wrapBoostClickListener")) {
            val locals = setClick.tinderLocalCount()
            if (locals + 1 <= 15) {
                setClick.addInstructions(
                    0,
                    """
                        invoke-static {p0, p1}, $HOOKS_CLASS->wrapBoostClickListener(Landroid/view/View;Landroid/view/View${'$'}OnClickListener;)Landroid/view/View${'$'}OnClickListener;
                        move-result-object p1
                    """.trimIndent(),
                )
            } else {
                setClick.addInstructions(
                    0,
                    """
                        invoke-static/range {p0 .. p1}, $HOOKS_CLASS->wrapBoostClickListener(Landroid/view/View;Landroid/view/View${'$'}OnClickListener;)Landroid/view/View${'$'}OnClickListener;
                        move-result-object p1
                    """.trimIndent(),
                )
            }
        }
    }

    hookPostSuperOnCreateVoidCallback(
        classType = "Lcom/tinder/unmatchmodal/internal/ui/UnmatchModalActivity;",
        hooksCallbackName = "onUnmatchActivityCreated",
        paramDescriptor = "Landroid/app/Activity;",
    )
}

internal fun BytecodePatchContext.ensureTinderShareAndProfileStudioHook() {
    hookPostSuperOnCreateVoidCallback(
        classType = "Lcom/tinder/feature/share/internal/activity/ShareProfileActivity;",
        hooksCallbackName = "onShareProfileActivityCreated",
        paramDescriptor = "Landroid/app/Activity;",
    )

    val shareFeatureTypes = linkedSetOf<String>()
    classDefForEach { cd ->
        if (!cd.type.startsWith("Lcom/tinder/feature/share/")) return@classDefForEach
        val callsShareApis = cd.methods.any { m ->
            m.implementation?.instructions?.any { insn ->
                val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: return@any false
                (ref.definingClass == "Landroid/content/Intent;" && ref.name == "createChooser") ||
                    (ref.definingClass == "Landroid/content/ClipboardManager;" && ref.name == "setPrimaryClip")
            } == true
        }
        if (callsShareApis) {
            shareFeatureTypes.add(cd.type)
        }
    }

    for (type in shareFeatureTypes) {
        val cls = mutableClassDefByOrNull(type) ?: continue
        for (m in cls.methods) {
            if (m.implementation == null) continue
            if (!m.callsTinderHooks("sanitizeOutgoingShareIntent")) {
                val chooserSites = m.instructions.withIndex().mapNotNull { (idx, insn) ->
                    val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: return@mapNotNull null
                    if ((insn.opcode == Opcode.INVOKE_STATIC || insn.opcode == Opcode.INVOKE_STATIC_RANGE) &&
                        ref.definingClass == "Landroid/content/Intent;" &&
                        ref.name == "createChooser" &&
                        ref.parameterTypes.isNotEmpty() &&
                        ref.parameterTypes[0].toString() == "Landroid/content/Intent;"
                    ) {
                        val rawReg = when (insn) {
                            is FiveRegisterInstruction -> insn.registerC
                            is RegisterRangeInstruction -> insn.startRegister
                            else -> return@mapNotNull null
                        }
                        idx to rawReg
                    } else {
                        null
                    }
                }.asReversed()
                for ((idx, rawReg) in chooserSites) {
                    val regName = m.tinderSmaliReg(rawReg)
                    val invokeLine = if (rawReg <= 15) {
                        "invoke-static {$regName}, $HOOKS_CLASS->sanitizeOutgoingShareIntent(Landroid/content/Intent;)V"
                    } else {
                        "invoke-static/range {$regName .. $regName}, $HOOKS_CLASS->sanitizeOutgoingShareIntent(Landroid/content/Intent;)V"
                    }
                    m.addInstructions(idx, invokeLine)
                }
            }

            if (!m.callsTinderHooks("sanitizeOutgoingClipData")) {
                val clipSites = m.instructions.withIndex().mapNotNull { (idx, insn) ->
                    val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: return@mapNotNull null
                    if ((insn.opcode == Opcode.INVOKE_VIRTUAL || insn.opcode == Opcode.INVOKE_VIRTUAL_RANGE) &&
                        ref.definingClass == "Landroid/content/ClipboardManager;" &&
                        ref.name == "setPrimaryClip" &&
                        ref.parameterTypes.size == 1 &&
                        ref.parameterTypes[0].toString() == "Landroid/content/ClipData;"
                    ) {
                        val rawReg = when (insn) {
                            is FiveRegisterInstruction -> insn.registerD
                            is RegisterRangeInstruction -> insn.startRegister + 1
                            else -> return@mapNotNull null
                        }
                        idx to rawReg
                    } else {
                        null
                    }
                }.asReversed()
                for ((idx, rawReg) in clipSites) {
                    val regName = m.tinderSmaliReg(rawReg)
                    val invokeLine = if (rawReg <= 15) {
                        "invoke-static {$regName}, $HOOKS_CLASS->sanitizeOutgoingClipData(Landroid/content/ClipData;)Landroid/content/ClipData;"
                    } else {
                        "invoke-static/range {$regName .. $regName}, $HOOKS_CLASS->sanitizeOutgoingClipData(Landroid/content/ClipData;)Landroid/content/ClipData;"
                    }
                    m.addInstructions(idx, "$invokeLine\nmove-result-object $regName")
                }
            }
        }
    }

    hookViewExitWithThis(
        classType = "Lcom/tinder/profileelements/sparks/SparksProfileDetailView;",
        methodName = "onAttachedToWindow",
        paramTypes = emptyList(),
        hooksCallbackName = "onProfileDetailViewAttached",
    )
}

internal fun BytecodePatchContext.ensureTinderPaywallAndDynamicSheetHook() {
    val paywallActivities = listOf(
        "Lcom/tinder/headlesspurchaseupsell/internal/view/HeadlessPurchaseUpsellActivity;",
        "Lcom/tinder/feature/headlesspurchase/internal/ui/HeadlessPurchaseActivity;",
        "Lcom/tinder/feature/paywalls/crossplatformupgrade/internal/CrossPlatformUpgradeActivity;",
        "Lcom/tinder/feature/paywalls/crossplatformupgrade/internal/CrossPlatformWarningActivity;",
        "Lcom/tinder/purchase/ui/PurchaseActivity;",
    )
    for (clsName in paywallActivities) {
        val cls = mutableClassDefByOrNull(clsName) ?: continue
        val onCreate = cls.methods.firstOrNull {
            it.name == "onCreate" && it.returnType == "V" &&
                it.parameterTypes.size == 1 && it.parameterTypes[0].toString() == "Landroid/os/Bundle;" &&
                it.implementation != null
        } ?: continue
        if (onCreate.callsTinderHooks("interceptPaywallActivity") || onCreate.callsTinderHooks("interceptPaywallActivityVoid")) continue
        val lbl = "zaxor_td_pw_" + clsName.hashCode().and(0xFFFF)
        onCreate.injectSafePostSuperOnCreateInterceptor(HOOKS_CLASS, "interceptPaywallActivity", lbl, "interceptPaywallActivityVoid")
    }

    val attrCtorParams = listOf("Landroid/content/Context;", "Landroid/util/AttributeSet;")
    hookViewExitWithThis(
        classType = "Lcom/tinder/dynamicpaywall/SimpleContinueButtonView;",
        methodName = "<init>",
        paramTypes = attrCtorParams,
        hooksCallbackName = "onDynamicPaywallViewCreated",
    )
}

internal fun BytecodePatchContext.ensureTinderRewardedVideoAndBouncerHook() {
    val rewardActivities = listOf(
        "Lcom/tinder/challenges/internal/ui/reward/RewardActivity;",
        "Lcom/tinder/challenges/internal/ui/expiry/RewardExpiryActivity;",
    )
    for (clsName in rewardActivities) {
        val cls = mutableClassDefByOrNull(clsName) ?: continue
        val onCreate = cls.methods.firstOrNull {
            it.name == "onCreate" && it.returnType == "V" &&
                it.parameterTypes.size == 1 && it.parameterTypes[0].toString() == "Landroid/os/Bundle;" &&
                it.implementation != null
        } ?: continue
        if (onCreate.callsTinderHooks("interceptRewardedVideoActivity") || onCreate.callsTinderHooks("interceptRewardedVideoActivityVoid")) continue
        val lbl = "zaxor_td_rv_" + clsName.hashCode().and(0xFFFF)
        onCreate.injectSafePostSuperOnCreateInterceptor(HOOKS_CLASS, "interceptRewardedVideoActivity", lbl, "interceptRewardedVideoActivityVoid")
    }

    // Structurally locate RewardedVideoBottomSheet launcher (references "RewardedVideoBottomSheet" & FailedToShowRewardedVideoBottomSheetException)
    val modalLauncherTypes = linkedSetOf<String>()
    classDefForEach { cd ->
        if (cd.type.startsWith("Landroidx/") || cd.type.startsWith("Lcom/google/")) return@classDefForEach
        val matches = cd.methods.any { m ->
            m.returnType == "V" && m.implementation?.instructions?.any { insn ->
                val ref = (insn as? ReferenceInstruction)?.reference?.toString() ?: return@any false
                ref.contains("FailedToShowRewardedVideoBottomSheetException")
            } == true
        }
        if (matches) modalLauncherTypes.add(cd.type)
    }
    for (clsType in modalLauncherTypes) {
        val cls = mutableClassDefByOrNull(clsType) ?: continue
        for (m in cls.methods) {
            if (m.returnType != "V" || m.implementation == null) continue
            val refsBottomSheet = m.instructions.any { insn ->
                val ref = (insn as? ReferenceInstruction)?.reference?.toString() ?: return@any false
                ref.contains("FailedToShowRewardedVideoBottomSheetException")
            }
            if (!refsBottomSheet || m.callsTinderHooks("shouldBlockRewardedVideoModal")) continue
            val lbl = "zaxor_td_rvm_" + (clsType.hashCode() xor m.name.hashCode()).and(0xFFFF)
            m.injectSafeVoidGuardAtEntry(HOOKS_CLASS, "shouldBlockRewardedVideoModal", lbl)
        }
    }
}

internal fun BytecodePatchContext.ensureTinderSwipeStackAdsHook() {
    val adActivities = listOf(
        "Lcom/tinder/messageads/activity/MessageAdMatchProfileActivity;",
        "Lcom/tinder/messageads/profile/MessageAdProfileActivity;",
        "Lcom/tinder/feature/chat/internal/messageads/activity/AdMessageChatActivity;",
    )
    for (clsName in adActivities) {
        val cls = mutableClassDefByOrNull(clsName) ?: continue
        val onCreate = cls.methods.firstOrNull {
            it.name == "onCreate" && it.returnType == "V" &&
                it.parameterTypes.size == 1 && it.parameterTypes[0].toString() == "Landroid/os/Bundle;" &&
                it.implementation != null
        } ?: continue
        if (onCreate.callsTinderHooks("interceptAdActivity") || onCreate.callsTinderHooks("interceptAdActivityVoid")) continue
        val lbl = "zaxor_td_mad_" + clsName.hashCode().and(0xFFFF)
        onCreate.injectSafePostSuperOnCreateInterceptor(HOOKS_CLASS, "interceptAdActivity", lbl, "interceptAdActivityVoid")
    }

    val attrCtorParams = listOf("Landroid/content/Context;", "Landroid/util/AttributeSet;")
    val adViews = listOf(
        "Lcom/tinder/recsads/view/AdChoicesView;",
        "Lcom/tinder/recsads/view/BrandedProfileCardPreviewCarouselView;",
        "Lcom/tinder/recsads/view/AdVideoControlView;",
        "Lcom/tinder/recsads/view/UnifiedCtaButtonView;",
    )
    for (viewCls in adViews) {
        hookViewExitWithThis(viewCls, "<init>", attrCtorParams, "onSwipeStackAdViewAttached")
        hookViewExitWithThis(viewCls, "onAttachedToWindow", emptyList(), "onSwipeStackAdViewAttached")
    }
}

internal fun BytecodePatchContext.ensureTinderUpsellsOffersAndBannersHook() {
    val boostActivities = listOf(
        "Lcom/tinder/primetimeboostupsell/internal/view/PrimetimeBoostUpsellActivity;",
        "Lcom/tinder/feature/autotopup/internal/view/AutoTopUpUpsellActivity;",
        "Lcom/tinder/feature/goldhomedrops/internal/activity/GoldHomeDropsActivity;",
    )
    for (clsName in boostActivities) {
        val cls = mutableClassDefByOrNull(clsName) ?: continue
        val onCreate = cls.methods.firstOrNull {
            it.name == "onCreate" && it.returnType == "V" &&
                it.parameterTypes.size == 1 && it.parameterTypes[0].toString() == "Landroid/os/Bundle;" &&
                it.implementation != null
        } ?: continue
        if (onCreate.callsTinderHooks("interceptBoostUpsellActivity") || onCreate.callsTinderHooks("interceptBoostUpsellActivityVoid")) continue
        val lbl = "zaxor_td_up_" + clsName.hashCode().and(0xFFFF)
        onCreate.injectSafePostSuperOnCreateInterceptor(HOOKS_CLASS, "interceptBoostUpsellActivity", lbl, "interceptBoostUpsellActivityVoid")
    }

    val attrCtorParams = listOf("Landroid/content/Context;", "Landroid/util/AttributeSet;")
    hookViewExitWithThis("Lcom/tinder/match/views/MatchListOfferUpsellView;", "<init>", attrCtorParams, "onOfferPillOrBannerViewCreated")
    hookViewExitWithThis("Lcom/tinder/match/views/PlatinumMatchListUpsellView;", "<init>", attrCtorParams, "onOfferPillOrBannerViewCreated")
    hookViewExitWithThis("Lcom/tinder/boost/ui/profile/DisabledButton;", "<init>", attrCtorParams, "onBoostUpsellViewCreated")
}

internal fun BytecodePatchContext.ensureTinderConsentAndPreconnectHook() {
    val consentActivities = listOf(
        "Lcom/tinder/cmp/ConsentActivity;",
        "Lcom/tinder/cmp/tcfupdate/TcfConsentActivity;",
        "Lcom/tinder/feature/consent/internal/activity/ExistingUserConsentActivity;",
        "Lcom/tinder/feature/auth/consent/activity/AuthConsentActivity;",
    )
    for (clsName in consentActivities) {
        val cls = mutableClassDefByOrNull(clsName) ?: continue
        val onCreate = cls.methods.firstOrNull {
            it.name == "onCreate" && it.returnType == "V" &&
                it.parameterTypes.size == 1 && it.parameterTypes[0].toString() == "Landroid/os/Bundle;" &&
                it.implementation != null
        } ?: continue
        if (onCreate.callsTinderHooks("interceptConsentActivity") || onCreate.callsTinderHooks("interceptConsentActivityVoid")) continue
        val lbl = "zaxor_td_cmp_" + clsName.hashCode().and(0xFFFF)
        onCreate.injectSafePostSuperOnCreateInterceptor(HOOKS_CLASS, "interceptConsentActivity", lbl, "interceptConsentActivityVoid")
    }

    // Structurally guard WebView/Ad-SDK preconnect and warmup methods
    val preconnectTypes = linkedSetOf<String>()
    classDefForEach { cd ->
        if (cd.type.startsWith("Lads_mobile_sdk/") || cd.type.startsWith("Landroidx/webkit/") || cd.type.startsWith("Lcom/tinder/")) {
            val hasPreconnect = cd.methods.any { m ->
                m.returnType == "V" && m.implementation != null && (
                    m.name == "preconnect" || m.name == "enqueuePreconnect" ||
                        m.implementation?.instructions?.any { insn ->
                            val ref = (insn as? ReferenceInstruction)?.reference?.toString() ?: return@any false
                            ref.contains("googlemobileads.com/warmup") || ref.contains("ProfileBoundaryInterface;->preconnect")
                        } == true
                    )
            }
            if (hasPreconnect) preconnectTypes.add(cd.type)
        }
    }
    for (clsType in preconnectTypes) {
        val cls = mutableClassDefByOrNull(clsType) ?: continue
        for (m in cls.methods) {
            if (m.returnType != "V" || m.implementation == null) continue
            val isTarget = m.name == "preconnect" || m.name == "enqueuePreconnect" ||
                m.instructions.any { insn ->
                    val ref = (insn as? ReferenceInstruction)?.reference?.toString() ?: return@any false
                    ref.contains("googlemobileads.com/warmup") || ref.contains("ProfileBoundaryInterface;->preconnect")
                }
            if (!isTarget || m.callsTinderHooks("shouldDisableWebViewPreconnect")) continue
            val lbl = "zaxor_td_pre_" + (clsType.hashCode() xor m.name.hashCode()).and(0xFFFF)
            m.injectSafeVoidGuardAtEntry(HOOKS_CLASS, "shouldDisableWebViewPreconnect", lbl)
        }
    }
}

internal fun BytecodePatchContext.ensureTinderDistanceBlockAndRewindHook() {
    val attrCtorParams = listOf("Landroid/content/Context;", "Landroid/util/AttributeSet;")
    hookViewExitWithThis(
        classType = "Lcom/tinder/recs/view/GamepadRewindButton;",
        methodName = "<init>",
        paramTypes = attrCtorParams,
        hooksCallbackName = "onRewindButtonCreated",
    )

    val rewindCls = mutableClassDefByOrNull("Lcom/tinder/recs/view/GamepadRewindButton;")
    rewindCls?.methods?.firstOrNull {
        it.name == "setEnabled" &&
            it.returnType == "V" &&
            it.parameterTypes.size == 1 &&
            it.parameterTypes[0].toString() == "Z" &&
            it.implementation != null
    }?.let { setEnabled ->
        if (!setEnabled.callsTinderHooks("resolveRewindEnabled")) {
            val locals = setEnabled.tinderLocalCount()
            if (locals + 1 <= 15) {
                setEnabled.addInstructions(
                    0,
                    """
                        invoke-static {p1}, $HOOKS_CLASS->resolveRewindEnabled(Z)Z
                        move-result p1
                    """.trimIndent(),
                )
            } else {
                setEnabled.addInstructions(
                    0,
                    """
                        invoke-static/range {p1 .. p1}, $HOOKS_CLASS->resolveRewindEnabled(Z)Z
                        move-result p1
                    """.trimIndent(),
                )
            }
        }
    }

    rewindCls?.methods?.firstOrNull {
        it.name == "setOnClickListener" &&
            it.returnType == "V" &&
            it.parameterTypes.size == 1 &&
            it.parameterTypes[0].toString() == "Landroid/view/View\$OnClickListener;" &&
            it.implementation != null
    }?.let { setClick ->
        if (!setClick.callsTinderHooks("wrapRewindClickListener")) {
            val locals = setClick.tinderLocalCount()
            if (locals + 1 <= 15) {
                setClick.addInstructions(
                    0,
                    """
                        invoke-static {p0, p1}, $HOOKS_CLASS->wrapRewindClickListener(Landroid/view/View;Landroid/view/View${'$'}OnClickListener;)Landroid/view/View${'$'}OnClickListener;
                        move-result-object p1
                    """.trimIndent(),
                )
            } else {
                setClick.addInstructions(
                    0,
                    """
                        invoke-static/range {p0 .. p1}, $HOOKS_CLASS->wrapRewindClickListener(Landroid/view/View;Landroid/view/View${'$'}OnClickListener;)Landroid/view/View${'$'}OnClickListener;
                        move-result-object p1
                    """.trimIndent(),
                )
            }
        }
    }
}
