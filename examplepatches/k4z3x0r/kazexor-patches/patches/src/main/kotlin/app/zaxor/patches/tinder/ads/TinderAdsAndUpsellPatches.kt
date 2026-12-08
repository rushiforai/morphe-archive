// patches/src/main/kotlin/app/zaxor/patches/tinder/ads/TinderAdsAndUpsellPatches.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / 10 Ads & Upsell patches (100% WaggBR + Kirby1997 superset, Zero R8 hardcoding)

package app.zaxor.patches.tinder.ads

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.tinder.settings.tinderSettingsMenuPatch
import app.zaxor.patches.tinder.shared.TinderConstants.CATEGORY_ADS
import app.zaxor.patches.tinder.shared.TinderConstants.COMPATIBILITY_TINDER
import app.zaxor.patches.tinder.shared.TinderConstants.EXTENSION_FILE
import app.zaxor.patches.tinder.shared.TinderConstants.HOOKS_CLASS
import app.zaxor.patches.tinder.shared.TinderConstants.PRIVACY_BRIDGE_CLASS
import app.zaxor.patches.tinder.shared.TinderConstants.WINDOW_CONTROLLER_CLASS
import app.zaxor.patches.tinder.shared.TinderFeatureId
import app.zaxor.patches.tinder.shared.containsFieldRef
import app.zaxor.patches.tinder.shared.containsIntLiteral
import app.zaxor.patches.tinder.shared.containsMethodCall
import app.zaxor.patches.tinder.shared.containsString
import app.zaxor.patches.tinder.shared.containsStringPrefix
import app.zaxor.patches.tinder.shared.containsTypeRef
import app.zaxor.patches.tinder.shared.findTinderClasses
import app.zaxor.patches.tinder.shared.hookTinderDismissDialogOnCreateView
import app.zaxor.patches.tinder.shared.hookTinderEarlyReturnBooleanFalse
import app.zaxor.patches.tinder.shared.hookTinderEarlyReturnNull
import app.zaxor.patches.tinder.shared.hookTinderEarlyReturnVoid
import app.zaxor.patches.tinder.shared.markTinderFeatureApplied
import app.zaxor.patches.tinder.shared.resolveTinderPublicResourceId
import app.zaxor.patches.tinder.shared.tinderLocalRegisterCount
import app.zaxor.patches.tinder.shared.tinderMethodRef
import app.zaxor.patches.tinder.shared.tinderStringRef
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction

// ---------------------------------------------------------------------------
// 1. Remove Swipe-Stack Ads (4-Layer Superset: CardStackAdsConfig + Main/Curated AdRec Injectors)
// ---------------------------------------------------------------------------
@Suppress("unused")
val removeSwipeAdsPatch = patch(
    name = "Remove swipe-stack ads",
    description = "Blocks Google Ads and AdRec card injectors on both Main and Curated swipe decks. Toggleable live in Tinder X0R.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TINDER)
    category(CATEGORY_ADS)
    dependsOn(tinderSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markTinderFeatureApplied(TinderFeatureId.REMOVE_SWIPE_ADS)

        // Layer 1: CardStackAdsConfig.<init>(Z...)V (shouldShowAds = p1).
        val adsConfigType = findTinderClasses { cls ->
            cls.methods.any { it.name == "toString" && it.containsStringPrefix("CardStackAdsConfig(shouldShowAds=") }
        }.singleOrNull()
            ?: throw PatchException("Tinder: Could not uniquely locate CardStackAdsConfig class.")

        val adsConfigCls = mutableClassDefBy(adsConfigType)
        val adsConfigCtor = adsConfigCls.methods.firstOrNull {
            it.name == "<init>" &&
                it.parameterTypes.isNotEmpty() &&
                it.parameterTypes[0].toString() == "Z" &&
                it.parameterTypes.none { p -> p.toString() == "Lkotlin/jvm/internal/DefaultConstructorMarker;" }
        } ?: throw PatchException("Tinder: $adsConfigType missing primary <init>(Z...)V.")
        adsConfigCtor.addInstructions(
            0,
            """
                invoke-static/range { p1 .. p1 }, $HOOKS_CLASS->filterShowAdsFlag(Z)Z
                move-result p1
            """.trimIndent(),
        )

        // Layers 2 & 3: Main & Curated AdRec injectors (dynamically located via AdRec model + boxed Boolean return).
        val adRecType = findTinderClasses { cls ->
            cls.methods.any { it.name == "toString" && it.containsStringPrefix("AdRec{id=") }
        }.singleOrNull()
            ?: throw PatchException("Tinder: Could not uniquely locate AdRec model class.")

        fun isBooleanAdRecInjector(m: com.android.tools.smali.dexlib2.iface.Method): Boolean =
            m.returnType == "Ljava/lang/Object;" &&
                m.containsTypeRef(adRecType) &&
                m.parameterTypes.lastOrNull()?.toString() == "Lkotlin/coroutines/jvm/internal/ContinuationImpl;" &&
                (m.containsFieldRef("Ljava/lang/Boolean;", "FALSE") ||
                    m.containsFieldRef("Ljava/lang/Boolean;", "TRUE") ||
                    m.containsMethodCall("Ljava/lang/Boolean;", "valueOf"))

        val injectorClasses = findTinderClasses { cls ->
            cls.type != adRecType && cls.methods.any(::isBooleanAdRecInjector)
        }
        if (injectorClasses.isEmpty()) {
            throw PatchException("Tinder: Could not locate any AdRec card-stack injector classes.")
        }

        var hookedInjectors = 0
        for (injType in injectorClasses) {
            val mutCls = mutableClassDefBy(injType)
            for (m in mutCls.methods) {
                if (isBooleanAdRecInjector(m)) {
                    hookTinderEarlyReturnBooleanFalse(m, "shouldBlockSwipeAds")
                    hookedInjectors++
                }
            }
        }
        if (hookedInjectors == 0) {
            throw PatchException("Tinder: Failed to hook any AdRec injector coroutine.")
        }
    }
}

// ---------------------------------------------------------------------------
// 2. Remove Sponsored Chat Messages (Branch-safe for R8-merged DefaultLifecycleObserver!)
// ---------------------------------------------------------------------------
@Suppress("unused")
val removeSponsoredMessagesPatch = patch(
    name = "Remove sponsored chat messages",
    description = "Suppresses sponsored ad messages (/7214/mat.tinder) in the chat tab without disrupting unrelated merged observers.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TINDER)
    category(CATEGORY_ADS)
    dependsOn(tinderSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markTinderFeatureApplied(TinderFeatureId.REMOVE_SPONSORED_MESSAGES)

        val observerType = findTinderClasses { cls ->
            cls.interfaces.contains("Landroidx/lifecycle/DefaultLifecycleObserver;") &&
                cls.methods.any { m -> m.name == "onCreate" && m.containsString("/7214/mat.tinder") }
        }.singleOrNull()
            ?: throw PatchException("Tinder: Could not uniquely locate SponsoredMessage DefaultLifecycleObserver.")

        val mutCls = mutableClassDefBy(observerType)
        val onCreate = mutCls.methods.single { m ->
            m.name == "onCreate" && m.containsString("/7214/mat.tinder")
        }
        if (onCreate.tinderLocalRegisterCount() < 1) {
            throw PatchException("Tinder: $observerType->onCreate lacks local register.")
        }

        val insns = onCreate.instructions.toList()
        val adUnitIdx = insns.indexOfFirst { it.tinderStringRef() == "/7214/mat.tinder" }
        val adUnitReg = (insns.getOrNull(adUnitIdx) as? OneRegisterInstruction)?.registerA
            ?: throw PatchException("Tinder: Could not resolve const-string register for /7214/mat.tinder.")
        // Insert immediately before `const-string vX, "/7214/mat.tinder"` using dead register `vX`:
        // works across any R8 merged switch/goto/return-void layout and guarantees zero live-register clobbering!
        val targetInsn = onCreate.getInstruction(adUnitIdx)
        onCreate.addInstructionsWithLabels(
            adUnitIdx,
            """
                invoke-static {}, $HOOKS_CLASS->shouldBlockSponsoredMessages()Z
                move-result v$adUnitReg
                if-eqz v$adUnitReg, :tinder_x0r_allow_sponsored
                return-void
            """.trimIndent(),
            ExternalLabel("tinder_x0r_allow_sponsored", targetInsn),
        )
    }
}

// ---------------------------------------------------------------------------
// 3. Remove Offer Notification Pill
// ---------------------------------------------------------------------------
@Suppress("unused")
val removeOfferPillPatch = patch(
    name = "Remove offer notification pill",
    description = "Prevents floating promo discount pills (OfferNotificationPill) from appearing on the swipe deck and match list.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TINDER)
    category(CATEGORY_ADS)
    dependsOn(tinderSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markTinderFeatureApplied(TinderFeatureId.REMOVE_OFFER_PILL)

        val pillParam = "Lcom/tinder/library/offernotificationpill/internal/OfferNotificationPillPhase;"
        val candidates = mutableListOf<Pair<String, String>>()
        for (clsType in findTinderClasses { cls ->
            cls.methods.any { m ->
                m.returnType == "V" &&
                    m.parameterTypes.map(CharSequence::toString) == listOf(pillParam) &&
                    m.implementation != null &&
                    !AccessFlags.ABSTRACT.isSet(m.accessFlags)
            }
        }) {
            val def = classDefByOrNull(clsType) ?: continue
            for (m in def.methods) {
                if (m.returnType == "V" &&
                    m.parameterTypes.map(CharSequence::toString) == listOf(pillParam) &&
                    m.implementation != null
                ) {
                    candidates += clsType to m.name
                }
            }
        }
        if (candidates.isEmpty()) {
            throw PatchException("Tinder: Could not locate OfferNotificationPillPhase display handler.")
        }
        for ((clsType, methodName) in candidates) {
            val m = mutableClassDefBy(clsType).methods.single {
                it.name == methodName && it.parameterTypes.map(CharSequence::toString) == listOf(pillParam)
            }
            hookTinderEarlyReturnVoid(m, "shouldBlockOfferPill")
        }
    }
}

// ---------------------------------------------------------------------------
// 4. Remove Plan Banners & Upgrade Cards (4 Surfaces: Profile, Settings, Discovery Prefs, Likes Tab CTA)
// ---------------------------------------------------------------------------
@Suppress("unused")
val removePlanBannersPatch = patch(
    name = "Remove plan banners & upgrade cards",
    description = "Removes Gold/Platinum/Plus promo banners and cards across Profile, Settings, Discovery Preferences, and the Likes tab CTA.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TINDER)
    category(CATEGORY_ADS)
    dependsOn(tinderSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markTinderFeatureApplied(TinderFeatureId.REMOVE_PLAN_BANNERS)

        // Surface 1: Profile Gold Banner (static Compose method containing "controlla_banner" & "controlla_tier_banner").
        val profileBannerType = findTinderClasses { cls ->
            cls.methods.any { m ->
                AccessFlags.STATIC.isSet(m.accessFlags) &&
                    m.returnType == "V" &&
                    m.containsString("controlla_banner") &&
                    m.containsString("controlla_tier_banner")
            }
        }.singleOrNull()
            ?: throw PatchException("Tinder: Could not uniquely locate Profile Gold Banner composable.")
        val profileBannerMethod = mutableClassDefBy(profileBannerType).methods.single { m ->
            AccessFlags.STATIC.isSet(m.accessFlags) &&
                m.returnType == "V" &&
                m.containsString("controlla_banner") &&
                m.containsString("controlla_tier_banner")
        }
        hookTinderEarlyReturnVoid(profileBannerMethod, "shouldBlockPlanBanners")

        // Surface 2: Settings Tier Cards (RevenueSettingsPurchaseView non-Android single-arg state binder).
        val revViewType = "Lcom/tinder/feature/revenuesettingspurchase/internal/RevenueSettingsPurchaseView;"
        val revViewDef = classDefByOrNull(revViewType)
            ?: throw PatchException("Tinder: RevenueSettingsPurchaseView not found.")
        val mutRev = mutableClassDefBy(revViewDef.type)
        val stateMethod = mutRev.methods.firstOrNull { m ->
            !AccessFlags.STATIC.isSet(m.accessFlags) &&
                m.name != "<init>" &&
                !m.name.startsWith("on") &&
                !m.name.startsWith("dispatch") &&
                m.returnType == "V" &&
                m.parameterTypes.size == 1 &&
                !m.parameterTypes[0].toString().startsWith("Landroid/") &&
                m.implementation != null
        } ?: throw PatchException("Tinder: RevenueSettingsPurchaseView state binder not found.")
        // Insert at index 0 where p0 is guaranteed View (hideSettingsTierCards posts onto view queue after bind).
        stateMethod.addInstruction(
            0,
            "invoke-static/range { p0 .. p0 }, $WINDOW_CONTROLLER_CLASS->hideSettingsTierCards(Landroid/view/View;)V",
        )

        // Surface 3: Discovery Preferences Gold Banner (Fragment inflating fragment_premium_discovery_preferences).
        val discLayoutId = resolveTinderPublicResourceId("layout", "fragment_premium_discovery_preferences")
            ?: throw PatchException("Tinder: Could not resolve R.layout.fragment_premium_discovery_preferences.")
        val discFragType = findTinderClasses { cls ->
            cls.methods.any { m -> m.name == "onCreateView" && m.containsIntLiteral(discLayoutId) }
        }.singleOrNull()
            ?: throw PatchException("Tinder: Could not locate PremiumDiscoveryPreferences fragment.")
        val mutDisc = mutableClassDefBy(discFragType)
        val discOnViewCreated = mutDisc.methods.firstOrNull { m ->
            !AccessFlags.STATIC.isSet(m.accessFlags) &&
                m.name == "onViewCreated" &&
                m.parameterTypes.map(CharSequence::toString) == listOf("Landroid/view/View;", "Landroid/os/Bundle;") &&
                m.returnType == "V" &&
                m.implementation != null
        } ?: throw PatchException("Tinder: Discovery Preferences fragment ($discFragType) missing onViewCreated.")
        discOnViewCreated.addInstruction(
            0,
            "invoke-static/range { p0 .. p0 }, $WINDOW_CONTROLLER_CLASS->hideDiscoveryPrefsBanner(Ljava/lang/Object;)V",
        )

        // Surface 4: Likes Tab Upsell CTA (static Compose method referencing FastMatchTestTags.UPSELL_CTA_BUTTON; excludes enum <clinit>).
        val fastMatchTagsType = "Lcom/tinder/feature/fastmatch/internal/datamodels/FastMatchTestTags;"
        val likesCtaType = findTinderClasses { cls ->
            cls.type != fastMatchTagsType && cls.methods.any { m ->
                AccessFlags.STATIC.isSet(m.accessFlags) &&
                    m.name != "<clinit>" &&
                    m.parameterTypes.isNotEmpty() &&
                    m.returnType == "V" &&
                    m.containsFieldRef(fastMatchTagsType, "UPSELL_CTA_BUTTON")
            }
        }.singleOrNull()
            ?: throw PatchException("Tinder: Could not uniquely locate Likes Tab UPSELL_CTA_BUTTON composable.")
        val likesCtaMethod = mutableClassDefBy(likesCtaType).methods.single { m ->
            AccessFlags.STATIC.isSet(m.accessFlags) &&
                m.name != "<clinit>" &&
                m.parameterTypes.isNotEmpty() &&
                m.returnType == "V" &&
                m.containsFieldRef(fastMatchTagsType, "UPSELL_CTA_BUTTON")
        }
        hookTinderEarlyReturnVoid(likesCtaMethod, "shouldBlockPlanBanners")
    }
}

// ---------------------------------------------------------------------------
// 5. Remove Upsell Dialogs (5 Surfaces: MyLikes, Secret Admirer, HeadlessPurchase, PrimetimeBoost, BoostUpsell)
// ---------------------------------------------------------------------------
@Suppress("unused")
val removeUpsellDialogsPatch = patch(
    name = "Remove upsell dialogs",
    description = "Dismisses Boost, Primetime Boost, Headless Purchase, Secret Admirer, and legacy MyLikes Platinum (17.45.0) upsell popups automatically.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TINDER)
    category(CATEGORY_ADS)
    dependsOn(tinderSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markTinderFeatureApplied(TinderFeatureId.REMOVE_UPSELL_DIALOGS)

        // Surface 1: MyLikes upsell dialog (located via R.layout.my_likes_upsell_dialog).
        // Present in Tinder 17.45.0; Tinder 17.46.1+ removed the legacy XML layout completely.
        // Fail-loud if the layout exists but its DialogFragment cannot be located; skip cleanly when
        // removed in newer builds while keeping Surfaces 2–5 strictly mandatory.
        val myLikesLayoutId = resolveTinderPublicResourceId("layout", "my_likes_upsell_dialog")
        if (myLikesLayoutId != null) {
            val myLikesFrag = findTinderClasses { cls ->
                cls.methods.any { it.name == "onCreateView" && it.containsIntLiteral(myLikesLayoutId) }
            }.singleOrNull()
                ?: throw PatchException("Tinder: Could not locate MyLikes upsell DialogFragment.")
            hookTinderDismissDialogOnCreateView(myLikesFrag, "shouldBlockUpsellDialogs")
        }

        // Surface 2: SecretAdmirerUpsellDialogFragment (unobfuscated).
        hookTinderDismissDialogOnCreateView(
            "Lcom/tinder/feature/secretadmirer/internal/view/SecretAdmirerUpsellDialogFragment;",
            "shouldBlockUpsellDialogs",
        )

        // Surface 3 & 4: HeadlessPurchaseUpsellActivity & PrimetimeBoostUpsellActivity
        // Zero-scratch helper right after super.onCreate(Bundle)V / H0(Bundle)V (zero v0 clobber, zero SuperNotCalledException!).
        for (actType in listOf(
            "Lcom/tinder/headlesspurchaseupsell/internal/view/HeadlessPurchaseUpsellActivity;",
            "Lcom/tinder/primetimeboostupsell/internal/view/PrimetimeBoostUpsellActivity;",
        )) {
            val actCls = mutableClassDefBy(actType)
            val onCreate = actCls.methods.single {
                it.name == "onCreate" &&
                    it.parameterTypes.map(CharSequence::toString) == listOf("Landroid/os/Bundle;") &&
                    it.returnType == "V"
            }
            val bundleSuperCallIdx = onCreate.instructions.indexOfFirst { insn ->
                (insn.opcode == Opcode.INVOKE_SUPER || insn.opcode == Opcode.INVOKE_VIRTUAL || insn.opcode == Opcode.INVOKE_DIRECT) &&
                    insn.tinderMethodRef()?.let { ref ->
                        ref.returnType == "V" && ref.parameterTypes.map(CharSequence::toString) == listOf("Landroid/os/Bundle;")
                    } == true
            }
            if (bundleSuperCallIdx < 0) {
                throw PatchException("Tinder: $actType->onCreate missing Bundle super/init void call.")
            }
            onCreate.addInstruction(
                bundleSuperCallIdx + 1,
                "invoke-static/range { p0 .. p0 }, $PRIVACY_BRIDGE_CLASS->finishUpsellActivityIfBlocked(Landroid/app/Activity;)V",
            )
        }

        // Surface 5: BoostUpsellDialog (located dynamically via R.layout.boost_upsell_dialog).
        val boostLayoutId = resolveTinderPublicResourceId("layout", "boost_upsell_dialog")
            ?: throw PatchException("Tinder: Could not resolve R.layout.boost_upsell_dialog.")
        val boostFrag = findTinderClasses { cls ->
            cls.methods.any { it.name == "onCreateView" && it.containsIntLiteral(boostLayoutId) }
        }.singleOrNull()
            ?: throw PatchException("Tinder: Could not locate BoostUpsellDialog fragment.")
        hookTinderDismissDialogOnCreateView(boostFrag, "shouldBlockUpsellDialogs")
    }
}

// ---------------------------------------------------------------------------
// 6. Disable Likes You Gold Upsell Modal (Zero-scratch call-site wrapper on "likes_you_gold_upsell_bottom_sheet")
// ---------------------------------------------------------------------------
@Suppress("unused")
val disableLikesYouUpsellPatch = patch(
    name = "Disable Likes You Gold upsell modal",
    description = "Suppresses the recurring Likes You Gold upsell bottom sheet while keeping tab navigation crash-free.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TINDER)
    category(CATEGORY_ADS)
    dependsOn(tinderSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markTinderFeatureApplied(TinderFeatureId.DISABLE_LIKES_YOU_UPSELL)

        val tag = "likes_you_gold_upsell_bottom_sheet"
        val hostClasses = findTinderClasses { cls ->
            cls.methods.any { it.containsString(tag) }
        }
        if (hostClasses.isEmpty()) {
            throw PatchException("Tinder: Could not locate '$tag' bottom-sheet launcher.")
        }

        var replaced = 0
        for (clsType in hostClasses) {
            val mutCls = mutableClassDefBy(clsType)
            for (m in mutCls.methods) {
                val insns = m.implementation?.instructions?.toList() ?: continue
                for (i in insns.indices.reversed()) {
                    if (insns[i].tinderStringRef() != tag) continue
                    val strReg = (insns[i] as? OneRegisterInstruction)?.registerA
                    // Look ahead up to 16 instructions because FragmentManager.findFragmentByTag(tag)
                    // often reuses the same const-string register right before new Sheet().show(fm, tag).
                    for (j in (i + 1)..minOf(insns.lastIndex, i + 16)) {
                        val call = insns[j]
                        if (call.opcode != Opcode.INVOKE_VIRTUAL && call.opcode != Opcode.INVOKE_VIRTUAL_RANGE) continue
                        val ref = call.tinderMethodRef()
                        if (ref != null && ref.name == "show" && ref.returnType == "V" && ref.parameterTypes.size == 2 &&
                            ref.parameterTypes[1].toString() == "Ljava/lang/String;"
                        ) {
                            when (call) {
                                is FiveRegisterInstruction -> {
                                    if (call.registerCount != 3 || (strReg != null && call.registerE != strReg)) continue
                                    m.replaceInstruction(
                                        j,
                                        "invoke-static { v${call.registerC}, v${call.registerD}, v${call.registerE} }, $PRIVACY_BRIDGE_CLASS->showLikesYouSheetIfAllowed(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/String;)V",
                                    )
                                    replaced++
                                }
                                is RegisterRangeInstruction -> {
                                    val start = call.startRegister
                                    if (call.registerCount != 3 || (strReg != null && start + 2 != strReg)) continue
                                    val end = start + call.registerCount - 1
                                    m.replaceInstruction(
                                        j,
                                        "invoke-static/range { v$start .. v$end }, $PRIVACY_BRIDGE_CLASS->showLikesYouSheetIfAllowed(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/String;)V",
                                    )
                                    replaced++
                                }
                            }
                            break
                        }
                    }
                }
            }
        }
        if (replaced == 0) {
            throw PatchException("Tinder: Found '$tag' string but zero matching show(FragmentManager, String) call sites.")
        }
    }
}

// ---------------------------------------------------------------------------
// 7. Disable Watch-an-Ad Rewarded Video Sheets (Bouncer + Rewind)
// ---------------------------------------------------------------------------
@Suppress("unused")
val disableRewardedVideoSheetsPatch = patch(
    name = "Disable Watch-an-Ad rewarded video sheets",
    description = "Automatically dismisses Bouncer and Rewind rewarded-video ad bottom sheets.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TINDER)
    category(CATEGORY_ADS)
    dependsOn(tinderSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markTinderFeatureApplied(TinderFeatureId.DISABLE_REWARDED_VIDEO_SHEETS)

        // Surface 1: AdsBouncer rewarded video sheet (clinit has LaunchRewardedVideo$Source KProperty getter).
        val bouncerType = findTinderClasses { cls ->
            cls.methods.any { m ->
                m.name == "<clinit>" &&
                    m.containsString("getSource()Lcom/tinder/adsbouncerpaywall/domain/LaunchRewardedVideo\$Source;")
            }
        }.singleOrNull()
            ?: throw PatchException("Tinder: Could not uniquely locate AdsBouncer rewarded-video DialogFragment.")
        hookTinderDismissDialogOnCreateView(
            bouncerType,
            "shouldBlockRewardedVideo",
            "dismissRewardedVideoIfBlocked",
        )

        // Surface 2: Rewind rewarded video bottom sheet (clinit has RewardedVideoModalType KProperty getter).
        val rewindSheetType = findTinderClasses { cls ->
            cls.methods.any { m ->
                m.name == "<clinit>" &&
                    m.containsString("getModalType()Lcom/tinder/rewardedvideomodal/model/RewardedVideoModalType;")
            }
        }.singleOrNull()
            ?: throw PatchException("Tinder: Could not uniquely locate Rewind rewarded-video DialogFragment.")
        hookTinderDismissDialogOnCreateView(
            rewindSheetType,
            "shouldBlockRewardedVideo",
            "dismissRewardedVideoIfBlocked",
        )
    }
}

// ---------------------------------------------------------------------------
// 8. Disable Paywall Flow (Opt-In OFF — live toggleable)
// ---------------------------------------------------------------------------
@Suppress("unused")
val disablePaywallFlowPatch = patch(
    name = "Disable paywall flow",
    description = "Short-circuits LaunchPaywallFlow screens. Opt-in OFF by default so manual upgrade clicks remain usable; toggleable live in Tinder X0R.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_TINDER)
    category(CATEGORY_ADS)
    dependsOn(tinderSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markTinderFeatureApplied(TinderFeatureId.DISABLE_PAYWALL_FLOW)

        val failureContextType = "Lcom/tinder/purchasemodel/model/FailureContext;"
        val paywallFlowType = findTinderClasses { cls ->
            cls.methods.any { m ->
                m.parameterTypes.size == 2 &&
                    m.parameterTypes[0].toString() == "Landroid/content/Context;" &&
                    m.containsFieldRef(failureContextType, "UNKNOWN") &&
                    m.containsMethodCall(name = "getVALUE_PAYWALL_DETAILS")
            }
        }.singleOrNull()
            ?: throw PatchException("Tinder: Could not uniquely locate LaunchPaywallFlow launcher.")

        val mutCls = mutableClassDefBy(paywallFlowType)
        val launchMethod = mutCls.methods.single { m ->
            m.parameterTypes.size == 2 &&
                m.parameterTypes[0].toString() == "Landroid/content/Context;" &&
                m.containsFieldRef(failureContextType, "UNKNOWN") &&
                m.containsMethodCall(name = "getVALUE_PAYWALL_DETAILS")
        }
        when {
            launchMethod.returnType == "V" -> hookTinderEarlyReturnVoid(launchMethod, "shouldBlockPaywallFlow")
            launchMethod.returnType.startsWith("L") || launchMethod.returnType.startsWith("[") ->
                hookTinderEarlyReturnNull(launchMethod, "shouldBlockPaywallFlow")
            else -> throw PatchException("Tinder: Unexpected paywall flow returnType '${launchMethod.returnType}'.")
        }
    }
}

// ---------------------------------------------------------------------------
// 9. Disable Dynamic Paywall Sheet (Opt-In OFF — live toggleable)
// ---------------------------------------------------------------------------
@Suppress("unused")
val disableDynamicPaywallPatch = patch(
    name = "Disable dynamic paywall sheet",
    description = "Dismisses PaywallDialogFragment popups immediately when triggered. Opt-in OFF by default; toggleable live in Tinder X0R.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_TINDER)
    category(CATEGORY_ADS)
    dependsOn(tinderSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markTinderFeatureApplied(TinderFeatureId.DISABLE_DYNAMIC_PAYWALL)

        val paywallSheetType = findTinderClasses { cls ->
            cls.methods.any { m ->
                m.name == "<clinit>" &&
                    m.containsString("getCurrentPaywallSource()Lcom/tinder/paywall/model/PaywallTypeSource;")
            }
        }.singleOrNull()
            ?: throw PatchException("Tinder: Could not uniquely locate PaywallDialogFragment.")

        hookTinderDismissDialogOnCreateView(
            paywallSheetType,
            "shouldBlockDynamicPaywall",
            "dismissDynamicPaywallIfBlocked",
        )
    }
}

// ---------------------------------------------------------------------------
// 10. Disable Consent (CMP) Prompt (Opt-In OFF — preserves manual Privacy Settings opening!)
// ---------------------------------------------------------------------------
@Suppress("unused")
val disableConsentPromptPatch = patch(
    name = "Disable consent (CMP) prompt",
    description = "Suppresses automatic TCF/CMP ad-consent popups while preserving manual Privacy Preferences access from Settings.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_TINDER)
    category(CATEGORY_ADS)
    dependsOn(tinderSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markTinderFeatureApplied(TinderFeatureId.DISABLE_CONSENT_PROMPT)

        val cmpLauncherType = findTinderClasses { cls ->
            cls.methods.any { m ->
                m.containsTypeRef("Lcom/tinder/cmp/ConsentActivity;") &&
                    m.containsTypeRef("Lcom/tinder/cmp/tcfupdate/TcfConsentActivity;") &&
                    m.containsString("EXTRA_IS_FROM_SETTING")
            }
        }.singleOrNull()
            ?: throw PatchException("Tinder: Could not uniquely locate ConsentActivity/TcfConsentActivity launcher.")

        val mutCls = mutableClassDefBy(cmpLauncherType)
        val launchMethod = mutCls.methods.single { m ->
            m.containsTypeRef("Lcom/tinder/cmp/ConsentActivity;") &&
                m.containsString("EXTRA_IS_FROM_SETTING")
        }
        // Zero-scratch call-site wrapper on context.startActivity(intent): works even when D8 emits 0 local registers
        // AND automatically inspects intent.getBooleanExtra("EXTRA_IS_FROM_SETTING", false) to preserve manual Settings!
        val insns = launchMethod.instructions.toList()
        var replaced = 0
        for (i in insns.indices.reversed()) {
            val insn = insns[i]
            if (insn.opcode != Opcode.INVOKE_VIRTUAL && insn.opcode != Opcode.INVOKE_VIRTUAL_RANGE) continue
            val ref = insn.tinderMethodRef() ?: continue
            if (ref.definingClass == "Landroid/content/Context;" &&
                ref.name == "startActivity" &&
                ref.parameterTypes.map(CharSequence::toString) == listOf("Landroid/content/Intent;") &&
                ref.returnType == "V"
            ) {
                when (insn) {
                    is FiveRegisterInstruction -> {
                        launchMethod.replaceInstruction(
                            i,
                            "invoke-static { v${insn.registerC}, v${insn.registerD} }, $PRIVACY_BRIDGE_CLASS->startConsentActivityIfAllowed(Landroid/content/Context;Landroid/content/Intent;)V",
                        )
                        replaced++
                    }
                    is RegisterRangeInstruction -> {
                        val start = insn.startRegister
                        val end = start + insn.registerCount - 1
                        launchMethod.replaceInstruction(
                            i,
                            "invoke-static/range { v$start .. v$end }, $PRIVACY_BRIDGE_CLASS->startConsentActivityIfAllowed(Landroid/content/Context;Landroid/content/Intent;)V",
                        )
                        replaced++
                    }
                }
            }
        }
        if (replaced == 0) {
            throw PatchException("Tinder: Could not locate Context.startActivity(Intent) in CMP launcher $cmpLauncherType.")
        }
    }
}
