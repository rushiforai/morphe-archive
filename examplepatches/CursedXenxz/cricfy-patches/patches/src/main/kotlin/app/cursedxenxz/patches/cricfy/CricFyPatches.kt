package app.cursedxenxz.patches.cricfy

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.bytecodePatch
import app.cursedxenxz.patches.shared.Constants.COMPATIBILITY_CRICFY
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

private const val UNITY_ADS = "Lcom/unity3d/ads/UnityAds;"
private const val BANNER_AD = "Lcom/unity3d/ads/BannerAd;"
private const val INIT_LISTENER = "Lcom/unity3d/ads/IUnityAdsInitializationListener;"
private const val LOAD_LISTENER = "Lcom/unity3d/ads/IUnityAdsLoadListener;"
private const val SHOW_LISTENER = "Lcom/unity3d/ads/IUnityAdsShowListener;"
private const val COMPLETION_STATE =
    "Lcom/unity3d/ads/UnityAds\$UnityAdsShowCompletionState;"

/**
 * Replaces a method body with clean smali.
 *
 * The target app ships with deliberately corrupted dex payloads, so the
 * usual addInstructions() on the original method fails when the patcher
 * tries to convert the original implementation. Swapping in a fresh
 * method with an empty implementation first avoids touching the
 * corrupted instructions entirely.
 */
private fun BytecodePatchContext.replaceMethod(
    classType: String,
    methodName: String,
    parameterTypes: List<String>,
    smali: String
) {
    val cls = mutableClassDefBy(classType)
    val old = cls.methods.first {
        it.name == methodName && it.parameterTypes == parameterTypes
    }
    val params = old.parameters.map {
        ImmutableMethodParameter(it.type, it.annotations, it.name)
    }
    // Wide parameters (long/double) take two registers; none of the
    // patched methods have any, but count correctly anyway.
    val paramRegisters = parameterTypes.sumOf { if (it == "J" || it == "D") 2 else 1 }
    val replacement = MutableMethod(
        ImmutableMethod(
            old.definingClass,
            old.name,
            params,
            old.returnType,
            old.accessFlags,
            old.annotations,
            old.hiddenApiRestrictions,
            ImmutableMethodImplementation(
                paramRegisters,
                emptyList(),
                emptyList(),
                emptyList()
            )
        )
    )
    cls.methods.remove(old)
    cls.methods.add(replacement)
    replacement.addInstructions(0, smali)
}

@Suppress("unused")
val removeAdsPatch = bytecodePatch(
    name = "Remove ads",
    description = "Stops Unity Ads from initializing, loading or showing. " +
        "Ad load requests report success instantly so the app never waits on an ad.",
    default = true
) {
    compatibleWith(COMPATIBILITY_CRICFY)

    execute {
        // initialize(...) overloads: report success without starting the SDK,
        // so no ad network traffic happens at all.
        replaceMethod(
            UNITY_ADS, "initialize",
            listOf("Landroid/content/Context;", "Ljava/lang/String;"),
            "return-void"
        )
        replaceMethod(
            UNITY_ADS, "initialize",
            listOf("Landroid/content/Context;", "Ljava/lang/String;", INIT_LISTENER),
            """
                if-eqz p2, :done
                invoke-interface {p2}, $INIT_LISTENER->onInitializationComplete()V
                :done
                return-void
            """
        )
        replaceMethod(
            UNITY_ADS, "initialize",
            listOf("Landroid/content/Context;", "Ljava/lang/String;", "Z"),
            "return-void"
        )
        replaceMethod(
            UNITY_ADS, "initialize",
            listOf("Landroid/content/Context;", "Ljava/lang/String;", "Z", INIT_LISTENER),
            """
                if-eqz p3, :done
                invoke-interface {p3}, $INIT_LISTENER->onInitializationComplete()V
                :done
                return-void
            """
        )
        replaceMethod(
            UNITY_ADS, "initialize",
            listOf(
                "Lcom/unity3d/ads/InitializationConfiguration;",
                "Lcom/unity3d/ads/InitializationListener;"
            ),
            """
                if-eqz p1, :done
                const/4 v0, 0x0
                invoke-interface {p1, v0}, Lcom/unity3d/ads/InitializationListener;->onInitializationComplete(Lcom/unity3d/ads/UnityAdsError;)V
                :done
                return-void
            """
        )

        // The app may gate ad calls on isInitialized(); keep it happy.
        replaceMethod(
            UNITY_ADS, "isInitialized", emptyList<String>(),
            """
                const/4 v0, 0x1
                return v0
            """
        )

        // load(...) overloads: pretend the ad loaded instantly.
        replaceMethod(
            UNITY_ADS, "load",
            listOf("Ljava/lang/String;"),
            "return-void"
        )
        replaceMethod(
            UNITY_ADS, "load",
            listOf("Ljava/lang/String;", LOAD_LISTENER),
            """
                if-eqz p1, :done
                invoke-interface {p1, p0}, $LOAD_LISTENER->onUnityAdsAdLoaded(Ljava/lang/String;)V
                :done
                return-void
            """
        )
        replaceMethod(
            UNITY_ADS, "load",
            listOf("Ljava/lang/String;", "Lcom/unity3d/ads/UnityAdsLoadOptions;", LOAD_LISTENER),
            """
                if-eqz p2, :done
                invoke-interface {p2, p0}, $LOAD_LISTENER->onUnityAdsAdLoaded(Ljava/lang/String;)V
                :done
                return-void
            """
        )

        // Banner ads: never load, container stays empty.
        replaceMethod(
            BANNER_AD, "load",
            listOf("Lcom/unity3d/ads/BannerConfiguration;", "Lcom/unity3d/ads/LoadListener;"),
            "return-void"
        )

        // show(...) without a listener: nothing to show, nothing waiting.
        replaceMethod(
            UNITY_ADS, "show",
            listOf("Landroid/app/Activity;", "Ljava/lang/String;"),
            "return-void"
        )
        replaceMethod(
            UNITY_ADS, "show",
            listOf(
                "Landroid/app/Activity;",
                "Ljava/lang/String;",
                "Lcom/unity3d/ads/UnityAdsShowOptions;"
            ),
            "return-void"
        )
    }
}

@Suppress("unused")
val unlockPremiumPatch = bytecodePatch(
    name = "Unlock premium",
    description = "Rewarded-ad unlocks complete instantly without watching an ad, " +
        "so locked channels and streams open right away.",
    default = true
) {
    compatibleWith(COMPATIBILITY_CRICFY)

    execute {
        // show(...) with a listener: report start + completed immediately.
        // The app treats COMPLETED as "reward earned" and unlocks the content.
        fun completeNow(listenerReg: String) = """
            if-eqz $listenerReg, :done
            invoke-interface {$listenerReg, p1}, $SHOW_LISTENER->onUnityAdsShowStart(Ljava/lang/String;)V
            sget-object v0, $COMPLETION_STATE->COMPLETED:$COMPLETION_STATE
            invoke-interface {$listenerReg, p1, v0}, $SHOW_LISTENER->onUnityAdsShowComplete(Ljava/lang/String;$COMPLETION_STATE)V
            :done
            return-void
        """

        replaceMethod(
            UNITY_ADS, "show",
            listOf("Landroid/app/Activity;", "Ljava/lang/String;", SHOW_LISTENER),
            completeNow("p2")
        )
        replaceMethod(
            UNITY_ADS, "show",
            listOf(
                "Landroid/app/Activity;",
                "Ljava/lang/String;",
                "Lcom/unity3d/ads/UnityAdsShowOptions;",
                SHOW_LISTENER
            ),
            completeNow("p3")
        )
    }
}
