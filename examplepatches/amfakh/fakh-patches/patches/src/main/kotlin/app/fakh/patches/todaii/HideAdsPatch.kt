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
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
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

/** The launch callback decides whether to show the automatic Premium sheet. */
private object AutoPremiumCallbackFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    parameters = listOf(),
    strings = listOf("popup_premium_impression_limit"),
    custom = { method, _ ->
        method.implementation?.instructions?.any {
            ((it as? ReferenceInstruction)?.reference as? MethodReference).let { call ->
                call?.definingClass == "Lorg/json/JSONObject;" && call.name == "optInt"
            }
        } == true
    },
)

/** The marketing config reader returns null when no popup is configured. */
private object MarketingConfigFingerprint : Fingerprint(
    returnType = "Lmobi/eup/jpnews/marketing/MktEventPopupConfig;",
    parameters = listOf(),
    strings = listOf("MKT_event_popup"),
)

/** Ad removal that the Premium unlock pulls in: the app has its own ad paths that Premium alone leaves open. */
internal val hideAdsPatch = patch {
    dependsOn(adSdkManifestPatch)

    execute {
        // MobileAdsState now initializes Google Mobile Ads inside a coroutine.
        val mobileAdsInit = classesFrom("MobileAdsState.kt").flatMap { it.methods }.singleOrNull { method ->
            method.calls().any { it.definingClass == "Lcom/google/android/gms/ads/MobileAds;" && it.name == "initialize" }
        } ?: throw PatchException("Todaii: MobileAds initialization not found.")
        val initIndex = mobileAdsInit.instructions.indexOfFirst {
            ((it as? ReferenceInstruction)?.reference as? MethodReference).let { call ->
                call?.definingClass == "Lcom/google/android/gms/ads/MobileAds;" && call.name == "initialize" && call.returnType == "V"
            }
        }
        if (initIndex < 0) throw PatchException("Todaii: MobileAds initialization call not found.")
        mobileAdsInit.replaceInstruction(initIndex, "nop")
        val mutedIndex = mobileAdsInit.instructions.indexOfFirst {
            ((it as? ReferenceInstruction)?.reference as? MethodReference).let { call ->
                call?.definingClass == "Lcom/google/android/gms/ads/MobileAds;" && call.name == "setAppMuted"
            }
        }
        if (mutedIndex < 0) throw PatchException("Todaii: MobileAds mute call not found.")
        mobileAdsInit.replaceInstruction(mutedIndex, "nop")

        val onCreate = AnalyticsAppOnCreateFingerprint.method
        val appLovinGetIndex = onCreate.instructions.indexOfFirst {
            ((it as? ReferenceInstruction)?.reference as? MethodReference)?.let { call ->
                call.definingClass == "Lcom/applovin/sdk/AppLovinSdk;" && call.name == "getInstance"
            } == true
        }
        val appLovinInitIndex = onCreate.instructions.indexOfFirst {
            ((it as? ReferenceInstruction)?.reference as? MethodReference)?.let { call ->
                call.definingClass == "Lcom/applovin/sdk/AppLovinSdk;" && call.name == "initialize"
            } == true
        }
        if (appLovinGetIndex >= 0 || appLovinInitIndex >= 0) {
            if (appLovinGetIndex < 0 || appLovinInitIndex < 0) throw PatchException("Todaii: incomplete AppLovin initialization.")
            onCreate.replaceInstruction(appLovinInitIndex, "nop")
            onCreate.replaceInstruction(appLovinGetIndex + 1, "const/4 v1, 0x0")
            onCreate.replaceInstruction(appLovinGetIndex, "nop")
        }

        // AdsBanner.attachContainer receives the @id/adView LinearLayout on every screen that includes layout_ads_banner,
        // and asks shouldShowAd (a Boolean method of the class without parameters) before it creates an AdView.
        val banner = classesFrom("AdsBanner.kt").single { cls ->
            cls.methods.any { isPublicVoid(it) && it.parameterTypes.map(CharSequence::toString) == listOf("Landroid/widget/LinearLayout;") }
        }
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

        // AdsInterval's public FragmentManager entry points handle full-screen interstitials.
        val intervalMethods = classesFrom("AdsInterval.kt").filter { '$' !in it.type }.flatMap { it.methods }
            .filter { isPublicVoid(it) && it.parameterTypes.size == 1 && it.parameterTypes[0].startsWith("Landroidx/fragment/app/") }
        if (intervalMethods.isEmpty()) {
            throw PatchException("Todaii: no AdsInterval show methods found.")
        }
        intervalMethods.forEach { it.addInstructions(0, "return-void") }

        AutoPremiumCallbackFingerprint.method.addInstructions(
            0,
            """
                sget-object v0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;
                return-object v0
            """,
        )
        MarketingConfigFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return-object v0
            """,
        )

        // AdsReward.preload loads a RewardedAd in the background; show runs the reward callback (p1) or the
        // AfterRewardAction (p2) through the class's own static reward handler.
        val afterReward = classesFrom("AfterRewardAction.kt").single { '$' !in it.type }
        val reward = classesFrom("AdsReward.kt").single { cls ->
            cls.methods.any { method -> method.name == "<init>" && method.parameterTypes.map(CharSequence::toString) == listOf("Landroid/app/Activity;") }
        }
        reward.methods.singleOrNull { isPublicVoid(it) && it.parameterTypes.isEmpty() && it.name != "<init>" }
            ?.addInstructions(0, "return-void") ?: throw PatchException("Todaii: AdsReward.preload not found.")
        val show = reward.methods.singleOrNull {
            !AccessFlags.STATIC.isSet(it.accessFlags) && it.returnType == "V" &&
                it.parameterTypes.size == 2 && it.parameterTypes[1] == afterReward.type
        } ?: throw PatchException("Todaii: AdsReward.show not found.")
        val afterCallback = afterReward.fields.singleOrNull { it.type.startsWith("L") }
            ?: throw PatchException("Todaii: AfterRewardAction callback not found.")
        show.addInstructions(
            0,
            """
                if-eqz p1, :after
                move-object/from16 v0, p1
                check-cast v0, ${afterCallback.type}
                invoke-interface { v0 }, ${afterCallback.type}->invoke()Ljava/lang/Object;
                :after
                if-eqz p2, :done
                iget-object v0, p2, ${afterReward.type}->${afterCallback.name}:${afterCallback.type}
                invoke-interface { v0 }, ${afterCallback.type}->invoke()Ljava/lang/Object;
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
                    plusCall != null && plusCall.returnType in setOf("Ljava/util/List;", "Ljava/util/ArrayList;") &&
                    plusCall.parameterTypes.map(CharSequence::toString) in listOf(
                        listOf("Ljava/util/Collection;", "Ljava/lang/Object;"),
                        listOf("Ljava/lang/Object;", "Ljava/util/Collection;"),
                    )
            } ?: -1
            if (sgetIndex < 0) return@forEach
            val plus = instructions[sgetIndex + 1] as FiveRegisterInstruction
            val collection = if (plus.registerC == (instructions[sgetIndex] as OneRegisterInstruction).registerA) plus.registerD else plus.registerC
            feedMethod.replaceInstruction(
                sgetIndex + 1,
                "invoke-static { v$collection }, Ljava/util/Collections;->unmodifiableList(Ljava/util/List;)Ljava/util/List;",
            )
            feedMethod.addInstructions(sgetIndex + 1, "check-cast v$collection, Ljava/util/List;")
            rows++
        }
        if (rows == 0) throw PatchException("Todaii: NewsHomeViewItem.Ads append not found in MainNewsFragment.")

        // The view model now requests in-house ads without the old hcl_ads argument.
        val inHouseFetch = classesFrom("AdsInHouseViewModel.kt").single { cls ->
            cls.methods.any { it.name == "<init>" && it.parameterTypes.map(CharSequence::toString) == listOf("Landroid/app/Application;") }
        }.methods.singleOrNull {
            it.name != "<init>" && it.parameterTypes.isEmpty() && it.returnType == "V"
        } ?: throw PatchException("Todaii: in-house ads fetch not found.")
        inHouseFetch.addInstructions(0, "return-void")

        // Gone in 5.6.2, where the workers no longer fetch the in-house ads themselves.
        classesFrom("AdsInHouseRefresher.kt").filter { '$' !in it.type }.flatMap { it.methods }.singleOrNull {
            AccessFlags.PUBLIC.isSet(it.accessFlags) && !AccessFlags.SYNTHETIC.isSet(it.accessFlags) &&
                it.name != "<init>" && it.parameterTypes.size == 2
        }?.addInstructions(
            0,
            """
                sget-object v0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;
                return-object v0
            """,
        )
    }
}
