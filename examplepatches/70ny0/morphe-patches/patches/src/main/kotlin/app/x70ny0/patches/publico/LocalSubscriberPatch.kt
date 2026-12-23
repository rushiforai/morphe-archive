package app.x70ny0.patches.publico

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.addInstructionsAtControlFlowLabel
import app.morphe.patcher.util.addMethod
import app.x70ny0.patches.shared.accessesField
import app.x70ny0.patches.shared.callsMethod
import app.x70ny0.patches.shared.indexOfOnly
import app.x70ny0.patches.shared.method
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21c
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference

private const val BRIDGE = "Lapp/x70ny0/extension/publico/SubscriberBridge;"
private const val ARTICLE_WEB_VIEW = "Lapp/x70ny0/extension/publico/ArticleWebView;"
private const val RESOURCES = "Lapp/x70ny0/extension/publico/Resources;"

private const val NETWORKING_MODULE = "Lcom/facebook/react/modules/network/NetworkingModule;"
private const val OK_HTTP_CLIENT = "Lokhttp3/OkHttpClient;"
private const val WEB_VIEW_CLIENT = "Lcom/reactnativecommunity/webview/RNCWebViewClient;"
private const val RN_PDF = "Lpt/publico/android/RNPdf;"
private const val MAIN_ACTIVITY = "Lpt/publico/android/MainActivity;"

private const val WEB_VIEW = "Landroid/webkit/WebView;"
private const val WEB_REQUEST = "Landroid/webkit/WebResourceRequest;"
private const val WEB_RESPONSE = "Landroid/webkit/WebResourceResponse;"
private const val CONTEXT = "Landroid/content/Context;"

// Each Resources method the extension reads from is paired with the patch resource that fills it.
private val RESOURCE_METHODS = mapOf(
    "config" to "publico/publico_mod_config.json",
    "modJs" to "publico/publico_mod.js",
    "earlyJs" to "publico/publico_early.js",
)

@Suppress("unused")
val localSubscriberPatch = patch(
    name = "Local subscriber",
    description = "Opens subscriber articles with no account: A local subscriber profile that " +
        "exists only on the device, an anonymous API token the app keeps using, full article " +
        "text in place of the paywall, print-edition covers that open the e-reader, a back button that " +
        "returns to the previous page, and no ad or tracker requests from the app or its WebView.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PUBLICO)

    extendWith(EXTENSION)

    execute {
        // The injected scripts and the local configuration are carried in the extension, so the
        // app needs no added asset files. Built as instructions, so the text needs no escaping.
        RESOURCE_METHODS.forEach { (name, resource) ->
            val text = object {}.javaClass.classLoader.getResourceAsStream(resource)
                ?.use { it.readBytes().toString(Charsets.UTF_8) }
                ?: throw PatchException("Missing patch resource $resource")
            method(RESOURCES, name, "Ljava/lang/String;").apply {
                addInstruction(0, BuilderInstruction21c(Opcode.CONST_STRING, 0, ImmutableStringReference(text)))
                addInstruction(1, "return-object v0")
            }
        }

        // The local subscriber and the anonymous token are set up before the app reads them.
        method("Lpt/publico/android/MainApplication;", "onCreate", "V").apply {
            addInstructionsAtControlFlowLabel(
                indexOfOnly("return") { it.opcode == Opcode.RETURN_VOID },
                "invoke-static { p0 }, $BRIDGE->init($CONTEXT)V",
            )
        }

        // Every request React Native makes goes through the interceptor: The API requests carry
        // the anonymous token, ad and tracker requests get an empty answer.
        method(
            NETWORKING_MODULE,
            "<init>",
            "V",
            "Lcom/facebook/react/bridge/ReactApplicationContext;",
            STRING,
            OK_HTTP_CLIENT,
            "Ljava/util/List;",
        ).apply {
            val store = indexOfOnly("write of mClient") { it.accessesField(NETWORKING_MODULE, "mClient") }
            val client = getInstruction<TwoRegisterInstruction>(store).registerA
            addInstructionsAtControlFlowLabel(
                store,
                """
                    invoke-static { v$client }, $BRIDGE->wrap($OK_HTTP_CLIENT)$OK_HTTP_CLIENT
                    move-result-object v$client
                """.trimIndent(),
            )
        }

        // The article WebView: Early cleanup script on page start, the full article and UI
        // cleanup once the page has loaded.
        val onPageStarted = Fingerprint(
            definingClass = WEB_VIEW_CLIENT,
            name = "onPageStarted",
            returnType = "V",
            parameters = listOf(WEB_VIEW, STRING, "Landroid/graphics/Bitmap;"),
        )
        onPageStarted.method.apply {
            // Right after the super call, so the page has a document to receive the script.
            val superCall = indexOfOnly("onPageStarted super") {
                it.callsMethod("onPageStarted", "Landroid/webkit/WebViewClient;")
            }
            addInstructionsAtControlFlowLabel(
                superCall + 1,
                "invoke-static { p1, p2 }, $ARTICLE_WEB_VIEW->onPageStarted($WEB_VIEW$STRING)V",
            )
        }

        val onPageFinished = Fingerprint(
            definingClass = WEB_VIEW_CLIENT,
            name = "onPageFinished",
            returnType = "V",
            parameters = listOf(WEB_VIEW, STRING),
        )
        onPageFinished.method.apply {
            addInstructionsAtControlFlowLabel(
                indexOfOnly("return") { it.opcode == Opcode.RETURN_VOID },
                "invoke-static { p1, p2 }, $ARTICLE_WEB_VIEW->onPageFinished($WEB_VIEW$STRING)V",
            )
        }

        // The client does not override shouldInterceptRequest, so both forms are added. They
        // answer ad and tracker requests with an empty response.
        val client = onPageFinished.classDef
        client.addMethod(
            "shouldInterceptRequest",
            listOf(AccessFlags.PUBLIC),
            WEB_RESPONSE,
            listOf(WEB_VIEW, WEB_REQUEST),
            """
                if-nez p2, :request
                const/4 v0, 0x0
                return-object v0
                :request
                invoke-interface { p2 }, $WEB_REQUEST->getUrl()Landroid/net/Uri;
                move-result-object v0
                invoke-virtual { v0 }, Landroid/net/Uri;->toString()$STRING
                move-result-object v0
                invoke-static { p1, v0 }, $ARTICLE_WEB_VIEW->shouldInterceptRequest($WEB_VIEW$STRING)$WEB_RESPONSE
                move-result-object v0
                return-object v0
            """.trimIndent(),
        )
        client.addMethod(
            "shouldInterceptRequest",
            listOf(AccessFlags.PUBLIC),
            WEB_RESPONSE,
            listOf(WEB_VIEW, STRING),
            """
                invoke-static { p1, p2 }, $ARTICLE_WEB_VIEW->shouldInterceptRequest($WEB_VIEW$STRING)$WEB_RESPONSE
                move-result-object v0
                return-object v0
            """.trimIndent(),
        )

        // Articles open in the same WebView as the start page, so the back button goes one page
        // back there. The app's own handling runs first, and it closes only from a start page.
        method(MAIN_ACTIVITY, "onCreate", "V", "Landroid/os/Bundle;").apply {
            addInstructionsAtControlFlowLabel(
                indexOfOnly("return") { it.opcode == Opcode.RETURN_VOID },
                "invoke-static { p0 }, $ARTICLE_WEB_VIEW->attach(Landroid/app/Activity;)V",
            )
        }
        Fingerprint(
            definingClass = MAIN_ACTIVITY,
            name = "getMainComponentName",
            returnType = STRING,
            parameters = listOf(),
        ).classDef.addMethod(
            "invokeDefaultOnBackPressed",
            listOf(AccessFlags.PUBLIC),
            "V",
            listOf(),
            """
                invoke-static { }, $ARTICLE_WEB_VIEW->goBack()Z
                move-result v0
                if-nez v0, :stay
                invoke-super { p0 }, Lcom/facebook/react/ReactActivity;->invokeDefaultOnBackPressed()V
                :stay
                return-void
            """.trimIndent(),
        )

        // The print edition: Tapping a cover opens the e-reader, the cover placeholder is served
        // in place of the gated download, and the file name is tracked for the tap.
        method(RN_PDF, "sendPageSinglePressEvent", "V", "I").apply {
            addInstruction(0, "invoke-static { }, $BRIDGE->openCurrentReader()Z")
            addInstructionsAtControlFlowLabel(
                1,
                """
                    move-result v0
                    if-eqz v0, :keep
                    return-void
                    :keep
                    nop
                """.trimIndent(),
            )
        }

        method(
            "Lpt/publico/android/RNPdf_DownloadKt;",
            "loadPdf",
            "V",
            RN_PDF,
            "Lcom/facebook/react/bridge/ReadableMap;",
        ).apply {
            val newFile = indexOfOnly("new File for the PDF path") {
                it.opcode == Opcode.NEW_INSTANCE && (it as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)
                    ?.reference?.toString() == "Ljava/io/File;"
            }
            // After the File is constructed, so p1 still holds the path string.
            addInstructionsAtControlFlowLabel(
                newFile + 2,
                "invoke-static { p1 }, $BRIDGE->registerPdfPath($STRING)V",
            )
        }

        method(
            "Lpt/publico/android/RNPdfModuleKt;",
            "downloadFile",
            "V",
            STRING,
            "Ljava/util/Map;",
            "Ljava/io/File;",
            "Lkotlin/jvm/functions/Function1;",
        ).apply {
            addInstruction(0, "invoke-static { p0, p1, p2 }, $BRIDGE->handleEditionDownload($STRING Ljava/util/Map; Ljava/io/File;)Z")
            addInstructionsAtControlFlowLabel(
                1,
                """
                    move-result v0
                    if-eqz v0, :download
                    return-void
                    :download
                    nop
                """.trimIndent(),
            )
        }
    }
}
