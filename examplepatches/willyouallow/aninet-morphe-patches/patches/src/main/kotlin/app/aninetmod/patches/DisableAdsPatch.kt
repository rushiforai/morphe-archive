package app.aninetmod.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.aninetmod.patches.shared.Constants.COMPATIBILITY_ANINET

/**
 * Disables all AppLovin MAX ads.
 *
 * AniNet ships the standard `applovin_max` Flutter plugin. Every ad request made by the Dart
 * side is dispatched through `AppLovinMAX.onMethodCall(MethodCall, Result)`, so replacing that
 * single dispatcher stops banners, interstitials, rewarded, MRec, app-open and native ads,
 * without touching the encrypted AOT snapshot (`libapp.so`) where the SDK key and ad unit ids live.
 *
 * The stub keeps the plugin "initialized" so the Dart side does not raise errors, but it never
 * starts the SDK and never loads or shows an ad.
 */
@Suppress("unused")
val disableAdsPatch = patch(
    name = "Disable ads",
    description = "Neutralizes the AppLovin MAX bridge so no ads are loaded or shown.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_ANINET)

    execute {
        val mutableClass = mutableClassDefBy("Lcom/applovin/applovin_max/AppLovinMAX;")

        val onMethodCall = mutableClass.methods.firstOrNull {
            it.name == "onMethodCall" && it.parameterTypes.size == 2
        } ?: throw PatchException("AppLovinMAX.onMethodCall(MethodCall, Result) not found")

        val implementation = onMethodCall.implementation
            ?: throw PatchException("AppLovinMAX.onMethodCall has no implementation")

        implementation.removeInstructions(0, implementation.instructions.count())

        onMethodCall.addInstructions(
            0,
            """
                # --- aninet-mod: AppLovin MAX disabled ---
                # p0 = this, p1 = MethodCall, p2 = Result
                iget-object v0, p1, Lio/flutter/plugin/common/MethodCall;->method:Ljava/lang/String;

                # initialize -> success, SDK never started
                const-string v1, "initialize"
                invoke-virtual {v1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
                move-result v1
                if-eqz v1, :not_initialize
                const/4 v1, 0x0
                invoke-interface {p2, v1}, Lio/flutter/plugin/common/MethodChannel${'$'}Result;->success(Ljava/lang/Object;)V
                return-void

                :not_initialize
                # isInitialized -> true, so Dart does not retry initialization
                const-string v1, "isInitialized"
                invoke-virtual {v1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
                move-result v1
                if-eqz v1, :not_initialized
                const/4 v1, 0x1
                invoke-static {v1}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;
                move-result-object v1
                invoke-interface {p2, v1}, Lio/flutter/plugin/common/MethodChannel${'$'}Result;->success(Ljava/lang/Object;)V
                return-void

                :not_initialized
                # isTablet -> false
                const-string v1, "isTablet"
                invoke-virtual {v1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
                move-result v1
                if-eqz v1, :not_tablet
                const/4 v1, 0x0
                invoke-static {v1}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;
                move-result-object v1
                invoke-interface {p2, v1}, Lio/flutter/plugin/common/MethodChannel${'$'}Result;->success(Ljava/lang/Object;)V
                return-void

                :not_tablet
                # getConfiguration -> minimal map, no consent flow
                const-string v1, "getConfiguration"
                invoke-virtual {v1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
                move-result v1
                if-eqz v1, :swallow
                new-instance v1, Ljava/util/HashMap;
                invoke-direct {v1}, Ljava/util/HashMap;-><init>()V
                const-string v2, "consentFlowEnabled"
                const/4 v3, 0x0
                invoke-static {v3}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;
                move-result-object v3
                invoke-virtual {v1, v2, v3}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
                invoke-interface {p2, v1}, Lio/flutter/plugin/common/MethodChannel${'$'}Result;->success(Ljava/lang/Object;)V
                return-void

                :swallow
                # load/show/hide/destroy, banner/MRec/ad-view, rewarded, interstitial,
                # app-open, native, privacy and events: accepted and ignored.
                const/4 v1, 0x0
                invoke-interface {p2, v1}, Lio/flutter/plugin/common/MethodChannel${'$'}Result;->success(Ljava/lang/Object;)V
                return-void
            """
        )
    }
}
