package app.bbcpatches.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchBuilder
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.rawResourcePatch
import com.android.tools.smali.dexlib2.Opcode

internal const val LIVE_EXTENSION = "Lapp/bbcpatches/extension/BbcLiveWebView;"

private object LiveResources

internal val bbcExtensionPatch = bytecodePatch {
    extendWith("bbc-live-extension.dex")
}

private val liveWebViewHooks = bytecodePatch {
    dependsOn(bbcExtensionPatch, rawResourcePatch {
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
        val constructors = mutableClassDefBy("Lcom/reactnativecommunity/webview/RNCWebView;").methods
            .filter { it.name == "<init>" }
        if (constructors.isEmpty()) throw PatchException("BBC React Native WebView constructors missing.")
        for (constructor in constructors) {
            val returns = constructor.implementation?.instructions?.withIndex()
                ?.filter { it.value.opcode == Opcode.RETURN_VOID }
                ?: throw PatchException("BBC React Native WebView constructor has no implementation.")
            if (returns.isEmpty()) throw PatchException("BBC React Native WebView constructor has no return.")
            for (instruction in returns.asReversed()) {
                constructor.addInstructions(
                    instruction.index,
                    "invoke-static {p0}, $LIVE_EXTENSION->onViewCreated(Landroid/webkit/WebView;)V",
                )
            }
        }
        mutableClassDefBy("Lcom/reactnativecommunity/webview/RNCWebViewClient;").methods.single {
            it.name == "onPageStarted" &&
                it.parameterTypes == listOf("Landroid/webkit/WebView;", "Ljava/lang/String;", "Landroid/graphics/Bitmap;") &&
                it.returnType == "V"
        }.addInstructions(
            0,
            "invoke-static {p1, p2}, $LIVE_EXTENSION->onPageStarted(Landroid/webkit/WebView;Ljava/lang/String;)V",
        )
        mutableClassDefBy("Lcom/reactnativecommunity/webview/RNCWebChromeClient;").methods.single {
            it.name == "onProgressChanged" &&
                it.parameterTypes == listOf("Landroid/webkit/WebView;", "I") &&
                it.returnType == "V"
        }.addInstructions(
            0,
            "invoke-static {p1, p2}, $LIVE_EXTENSION->onProgressChanged(Landroid/webkit/WebView;I)V",
        )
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
    require(feature == "adsEnabled" || feature == "themeEnabled" || feature == "promptsEnabled")
    dependsOn(liveWebViewHooks)
    execute {
        mutableClassDefBy(LIVE_EXTENSION).methods.single {
            it.name == feature && it.parameterTypes.isEmpty() && it.returnType == "Z"
        }.replaceInstruction(0, "const/4 v0, 0x1")
    }
}

