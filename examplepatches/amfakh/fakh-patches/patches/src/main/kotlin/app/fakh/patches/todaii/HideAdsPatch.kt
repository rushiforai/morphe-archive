/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.todaii

import app.fakh.patches.shared.disableProviders
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

/**
 * The Google Mobile Ads and AppLovin SDKs start from content providers before Application.onCreate.
 */
private val adSdkManifestPatch = patch {
    execute {
        document("AndroidManifest.xml").use { manifest ->
            manifest.disableProviders(
                "com.google.android.gms.ads.MobileAdsInitProvider",
                "com.applovin.sdk.AppLovinInitProvider",
            )
        }
    }
}

/** AnalyticsApp.onCreate initializes AppLovinSdk; replace getInstance+initialize so AppLovin is never instantiated. */
private object AnalyticsAppOnCreateFingerprint : Fingerprint(
    definingClass = "Lmobi/eup/jpnews/google/admob/AnalyticsApp;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf(),
)

/** A public, non-synthetic method without a return value. */
private fun isPublicVoid(method: Method) =
    AccessFlags.PUBLIC.isSet(method.accessFlags) && !AccessFlags.SYNTHETIC.isSet(method.accessFlags) && method.returnType == "V"

/** The methods this method calls, from its own body. */
private fun Method.calls() =
    implementation?.instructions?.mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }.orEmpty()

/**
 * MainActivity's gate for the automatic Premium upsell sheet on launch: no parameters, returns a Boolean, and asks
 * RemoteConfig with the two Premium flags (a static call of two Booleans that returns a Boolean).
 */
private object MainUpsellGateFingerprint : Fingerprint(
    definingClass = "Lmobi/eup/jpnews/activity/MainActivity;",
    returnType = "Z",
    parameters = listOf(),
    custom = { method, _ ->
        method.calls().any {
            it.definingClass == "Lmobi/eup/jpnews/remoteconfig/m;" && it.returnType == "Z" &&
                it.parameterTypes.map(CharSequence::toString) == listOf("Z", "Z")
        }
    },
)

/**
 * MainActivity's method without parameters that builds and opens the Premium bottom sheet by itself: the popup the launch
 * scheduler (sale, new user, open app) runs. The deep link to Premium takes a parameter and stays.
 */
private object MainPremiumSheetFingerprint : Fingerprint(
    definingClass = "Lmobi/eup/jpnews/activity/MainActivity;",
    returnType = "V",
    parameters = listOf(),
    custom = { method, _ ->
        method.calls().any {
            it.definingClass.startsWith("Lmobi/eup/jpnews/premium/presentation/") &&
                it.returnType.startsWith("Lmobi/eup/jpnews/premium/presentation/")
        }
    },
)

/** MainActivity's popup of the remote-config marketing event (MKT_event_popup): the one method that reads its config. */
private object MainMarketingPopupFingerprint : Fingerprint(
    definingClass = "Lmobi/eup/jpnews/activity/MainActivity;",
    returnType = "V",
    parameters = listOf(),
    custom = { method, _ ->
        method.calls().any { it.returnType == "Lmobi/eup/jpnews/marketing/MktEventPopupConfig;" }
    },
)

/** Ad removal that the Premium unlock pulls in: the app has its own ad paths that Premium alone leaves open. */
internal val hideAdsPatch = patch {
    dependsOn(adSdkManifestPatch)

    execute {
        // MobileAdsState.init starts a coroutine on Dispatchers.Default that calls MobileAds.initialize.
        val mobileAdsInit = classesFrom("MobileAdsState.kt").flatMap { it.methods }.singleOrNull {
            isPublicVoid(it) && it.parameterTypes.isEmpty() && it.name != "<init>"
        } ?: throw PatchException("Todaii: MobileAdsState.init not found.")
        mobileAdsInit.addInstructions(0, "return-void")

        val onCreate = AnalyticsAppOnCreateFingerprint.method
        val appLovinGetIndex = onCreate.instructions.indexOfFirst {
            it.opcode == Opcode.INVOKE_STATIC &&
                (it as ReferenceInstruction).reference.let { ref ->
                    ref is MethodReference &&
                        ref.definingClass == "Lcom/applovin/sdk/AppLovinSdk;" &&
                        ref.name == "getInstance"
                }
        }
        val appLovinInitIndex = onCreate.instructions.indexOfFirst {
            it.opcode == Opcode.INVOKE_VIRTUAL &&
                (it as ReferenceInstruction).reference.let { ref ->
                    ref is MethodReference &&
                        ref.definingClass == "Lcom/applovin/sdk/AppLovinSdk;" &&
                        ref.name == "initialize"
                }
        }
        if (appLovinGetIndex < 0 || appLovinInitIndex < 0) {
            throw PatchException("Todaii: AppLovinSdk init not found in AnalyticsApp.onCreate.")
        }
        onCreate.replaceInstruction(appLovinInitIndex, "nop")
        onCreate.replaceInstruction(appLovinGetIndex + 1, "const/4 v1, 0x0")
        onCreate.replaceInstruction(appLovinGetIndex, "nop")

        // AdsBanner.attachContainer receives the @id/adView LinearLayout on every screen that includes layout_ads_banner,
        // and asks shouldShowAd (a Boolean method of the class without parameters) before it creates an AdView.
        val banner = classesFrom("AdsBanner.kt").single { '$' !in it.type }
        val attach = banner.methods.singleOrNull {
            isPublicVoid(it) && it.parameterTypes.map(CharSequence::toString) == listOf("Landroid/widget/LinearLayout;")
        } ?: throw PatchException("Todaii: AdsBanner.attachContainer not found.")
        val shouldShowName = attach.calls().singleOrNull {
            it.definingClass == banner.type && it.returnType == "Z" && it.parameterTypes.isEmpty()
        }?.name ?: throw PatchException("Todaii: AdsBanner.shouldShowAd not found.")
        banner.methods.single { it.name == shouldShowName && it.parameterTypes.isEmpty() }.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """,
        )
        attach.addInstructions(
            0,
            """
                const/16 v0, 0x8
                invoke-virtual { p1, v0 }, Landroid/view/View;->setVisibility(I)V
                return-void
            """,
        )

        // AdsInterval's two public methods that take the FragmentManager (force show and interval check): every
        // full-screen interstitial goes through them.
        val intervalMethods = classesFrom("AdsInterval.kt").filter { '$' !in it.type }.flatMap { it.methods }
            .filter { isPublicVoid(it) && it.parameterTypes.size == 1 && it.parameterTypes[0].startsWith("Landroidx/fragment/app/") }
        if (intervalMethods.size != 2) {
            throw PatchException("Todaii: expected 2 AdsInterval show methods, found ${intervalMethods.size}")
        }
        intervalMethods.forEach { it.addInstructions(0, "return-void") }

        MainUpsellGateFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """,
        )
        MainMarketingPopupFingerprint.method.addInstructions(0, "return-void")
        MainPremiumSheetFingerprint.method.addInstructions(0, "return-void")

        // AdsReward.preload loads a RewardedAd in the background; show runs the reward callback (p1) or the
        // AfterRewardAction (p2) through the class's own static reward handler.
        val reward = classesFrom("AdsReward.kt").single { '$' !in it.type }
        reward.methods.singleOrNull { isPublicVoid(it) && it.parameterTypes.isEmpty() && it.name != "<init>" }
            ?.addInstructions(0, "return-void") ?: throw PatchException("Todaii: AdsReward.preload not found.")
        val afterReward = classesFrom("AfterRewardAction.kt").single { '$' !in it.type }
        val show = reward.methods.singleOrNull {
            AccessFlags.PRIVATE.isSet(it.accessFlags) && !AccessFlags.STATIC.isSet(it.accessFlags) &&
                it.returnType == "V" && it.parameterTypes.size == 2 && it.parameterTypes[1] == afterReward.type
        } ?: throw PatchException("Todaii: AdsReward.show not found.")
        val handler = reward.methods.singleOrNull {
            AccessFlags.STATIC.isSet(it.accessFlags) && !AccessFlags.SYNTHETIC.isSet(it.accessFlags) &&
                it.returnType == "V" && it.parameterTypes.size == 4 &&
                it.parameterTypes[3] == "Lcom/google/android/gms/ads/rewarded/RewardItem;"
        } ?: throw PatchException("Todaii: AdsReward reward handler not found.")
        val callbackSmali = "${handler.parameterTypes[0]}${handler.parameterTypes[1]}${handler.parameterTypes[2]}"
        // The handler marks the reward as earned; the other no-argument method marks the ad as dismissed, which the
        // replaced show then has to call itself.
        val earned = handler.calls().singleOrNull { it.definingClass == afterReward.type }?.name
        val afterRewardRun = afterReward.methods.singleOrNull {
            isPublicVoid(it) && it.parameterTypes.isEmpty() && it.name != "<init>" && it.name != earned
        } ?: throw PatchException("Todaii: AfterRewardAction.run not found.")
        show.addInstructions(
            0,
            """
                const-string v0, ""
                invoke-static { p1, p0, p2, v0 }, ${reward.type}->${handler.name}($callbackSmali${handler.parameterTypes[3]})V
                if-eqz p2, :done
                invoke-virtual { p2 }, ${afterReward.type}->${afterRewardRun.name}()V
                :done
                return-void
            """,
        )

        // FeatureAdUnlockManager.requiresAd: the public Boolean method of the Feature that asks the class's own private
        // helper, which is true when AUDIO_SETTINGS or CAMERA_ANALYSIS needs a rewarded ad.
        val featureManager = classesFrom("FeatureAdUnlockManager.kt").let { classes ->
            // The manager is the class whose methods take the Feature, the other class of the file.
            classes.single { c ->
                c.methods.any { m -> m.parameterTypes.any { p -> p != c.type && classes.any { it.type == p } } }
            }
        }
        featureManager.methods.singleOrNull {
            AccessFlags.PUBLIC.isSet(it.accessFlags) && it.returnType == "Z" && it.parameterTypes.size == 1 &&
                it.calls().any { call -> call.definingClass == featureManager.type }
        }?.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """,
        ) ?: throw PatchException("Todaii: FeatureAdUnlockManager.requiresAd not found.")

        // Replace `CollectionsKt.plus(items, NewsHomeViewItem$Ads.INSTANCE)` so the "Remove ads / Upgrade" row is never
        // appended to the Easy News or Normal News feed: the items go through the one-argument copy of the list instead.
        val itemTypes = classesFrom("NewsHomeViewItem.kt").map { it.type }.toSet()
        var rows = 0
        classesFrom("MainNewsFragment.kt").flatMap { it.methods }.forEach { feedMethod ->
            val instructions = feedMethod.instructions
            val sgetIndex = instructions.indices.firstOrNull { index ->
                val ads = (instructions[index] as? ReferenceInstruction)?.reference as? FieldReference
                val plusCall = (instructions.getOrNull(index + 1) as? ReferenceInstruction)?.reference as? MethodReference
                instructions[index].opcode == Opcode.SGET_OBJECT && ads?.definingClass in itemTypes &&
                    plusCall?.returnType == "Ljava/util/List;" &&
                    plusCall.parameterTypes.map(CharSequence::toString) == listOf("Ljava/util/Collection;", "Ljava/lang/Object;")
            } ?: -1
            if (sgetIndex < 0) return@forEach
            val plus = instructions[sgetIndex + 1] as FiveRegisterInstruction
            feedMethod.replaceInstruction(
                sgetIndex + 1,
                "invoke-static { v${plus.registerC} }, Ljava/util/Collections;->unmodifiableList(Ljava/util/List;)Ljava/util/List;",
            )
            feedMethod.addInstructions(sgetIndex + 1, "check-cast v${plus.registerC}, Ljava/util/List;")
            rows++
        }
        if (rows == 0) throw PatchException("Todaii: NewsHomeViewItem.Ads append not found in MainNewsFragment.")

        // AdsInHouseViewModel.D fetches in-house promo banners and popups from product.eupgroup.net/resapi/ads/;
        // AdsInHouseRefresher.b does the same from background workers.
        val inHouseFetch = classesFrom("AdsInHouseViewModel.kt").flatMap { it.methods }.singleOrNull {
            it.parameterTypes.isEmpty() && it.returnType == "V" &&
                it.implementation?.instructions?.any { i ->
                    ((i as? ReferenceInstruction)?.reference as? StringReference)?.string == "hcl_ads"
                } == true
        } ?: throw PatchException("Todaii: AdsInHouseViewModel.D not found.")
        inHouseFetch.addInstructions(0, "return-void")

        val inHouseRefresh = classesFrom("AdsInHouseRefresher.kt").filter { '$' !in it.type }.flatMap { it.methods }.singleOrNull {
            AccessFlags.PUBLIC.isSet(it.accessFlags) && !AccessFlags.SYNTHETIC.isSet(it.accessFlags) &&
                it.name != "<init>" && it.parameterTypes.size == 2
        } ?: throw PatchException("Todaii: AdsInHouseRefresher.b not found.")
        inHouseRefresh.addInstructions(
            0,
            """
                sget-object v0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;
                return-object v0
            """,
        )
    }
}
