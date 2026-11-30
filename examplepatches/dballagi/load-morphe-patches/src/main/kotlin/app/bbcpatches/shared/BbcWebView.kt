package app.bbcpatches.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchBuilder
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.rawResourcePatch

internal const val LIVE_EXTENSION = "Lapp/bbcpatches/extension/BbcLiveWebView;"

private object LiveResources

private val liveWebViewHooks = bytecodePatch {
    extendWith("bbc-live-extension.dex")
    dependsOn(rawResourcePatch {
        execute {
            val script = LiveResources.javaClass.getResourceAsStream("/bbc-live-webview.js")
                ?.use { it.readBytes() } ?: throw PatchException("BBC live-page script missing from patch bundle.")
            val asset = get("assets/bbc-patches/live-webview.js")
            if (!asset.parentFile.isDirectory && !asset.parentFile.mkdirs()) {
                throw PatchException("Cannot create BBC live-page asset directory.")
            }
            asset.writeBytes(script)
        }
    })
    execute {
        mutableClassDefBy("Lcom/reactnativecommunity/webview/RNCWebViewClient;").methods.single {
            it.name == "onPageFinished" &&
                it.parameterTypes == listOf("Landroid/webkit/WebView;", "Ljava/lang/String;") &&
                it.returnType == "V"
        }.addInstructions(
            0,
            "invoke-static {p1, p2}, $LIVE_EXTENSION->onPageFinished(Landroid/webkit/WebView;Ljava/lang/String;)V",
        )
        // BBC's AppThemeProvider forwards its resolved app theme as darkMode, including
        // explicit light/dark overrides. OS color-scheme alone would ignore those overrides.
        mutableClassDefBy("Lcom/mobile/piano/PianoComposer;").methods.single {
            it.name == "setCustomVariable" &&
                it.parameterTypes == listOf("Ljava/lang/String;", "Ljava/lang/String;") &&
                it.returnType == "V"
        }.addInstructions(
            0,
            "invoke-static {p1, p2}, $LIVE_EXTENSION->onThemeVariable(Ljava/lang/String;Ljava/lang/String;)V",
        )
    }
}

internal fun BytecodePatchBuilder.enableLiveFeature(feature: String) {
    require(feature == "adsEnabled" || feature == "themeEnabled")
    dependsOn(liveWebViewHooks)
    execute {
        mutableClassDefBy(LIVE_EXTENSION).methods.single {
            it.name == feature && it.parameterTypes.isEmpty() && it.returnType == "Z"
        }.replaceInstruction(0, "const/4 v0, 0x1")
    }
}

