package io.yooseemod.patches.yoosee

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import io.yooseemod.patches.shared.Constants.COMPATIBILITY_YOOSEE
import io.yooseemod.patches.shared.Constants.EXTENSION_CLASS

private val AD_STARTUP_PROVIDERS = setOf(
    "com.applovin.sdk.AppLovinInitProvider",
    "com.vungle.ads.VungleProvider",
    "sg.bigo.ads.controller.provider.BigoAdsProvider",
    "cn.fly.FlyProvider",
)

private val AD_STARTUP_METADATA = setOf(
    "com.unity3d.services.core.configuration.AdsSdkInitializer",
)

@Suppress("unused")
val fastStartPatch = patch(
    name = "Yoosee Fast Start",
    description = "Removes ad/tracking startup providers from AndroidManifest.xml, skips ad SDK & eager WebView pre-initialization on launch, and removes the forced 500ms splash screen delay for faster startup and lower RAM usage.",
    default = true
) {
    compatibleWith(COMPATIBILITY_YOOSEE)

    dependsOn(yooseeModSettingsPatch)

    execute {
        // 1. Skip initializing third-party ad SDKs (AdMob, AppLovin, Pangle, TopOn) on launch.
        GwAdSdkInitFingerprint.method.addInstructions(
            0,
            """
                invoke-static {}, $EXTENSION_CLASS->shouldSkipAdSdkInit()Z
                move-result v0
                if-eqz v0, :skip_morphe_fast_start
                return-void
                :skip_morphe_fast_start
                nop
            """
        )

        // 2. Remove the forced 500ms splash screen hold in LogoActivityVM.
        LogoSplashKeepConditionFingerprint.method.addInstructions(
            0,
            """
                invoke-static {}, $EXTENSION_CLASS->isFastStart()Z
                move-result v0
                if-eqz v0, :skip_morphe_splash_hold
                const/4 v0, 0x0
                return v0
                :skip_morphe_splash_hold
                nop
            """
        )

        // 3. Skip eager WebView pre-initialization during cold start (WebView still loads lazily when needed).
        WebViewInitiatorInitFingerprint.method.addInstructions(
            0,
            """
                invoke-static {}, $EXTENSION_CLASS->isFastStart()Z
                move-result v0
                if-eqz v0, :skip_morphe_webview_preinit
                return-void
                :skip_morphe_webview_preinit
                nop
            """
        )

        // 4. Strip ad & telemetry auto-init ContentProviders and AndroidX Startup initializers
        //    that otherwise run before Application.onCreate().
        resourceXml("AndroidManifest.xml").use { manifest ->
            manifest.elements("provider")
                .filter { it.attribute("android:name") in AD_STARTUP_PROVIDERS }
                .toList()
                .forEach { it.remove() }

            manifest.elements("meta-data")
                .filter { it.attribute("android:name") in AD_STARTUP_METADATA }
                .toList()
                .forEach { it.remove() }
        }
    }
}

