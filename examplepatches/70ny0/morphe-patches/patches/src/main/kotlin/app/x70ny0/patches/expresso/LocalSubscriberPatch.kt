package app.x70ny0.patches.expresso

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.addInstructionsAtControlFlowLabel
import app.morphe.patcher.util.addMethod
import app.x70ny0.patches.shared.accessesField
import app.x70ny0.patches.shared.indexOfOnly
import app.x70ny0.patches.shared.method
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction

private const val SUBSCRIBER_SEED = "Lapp/x70ny0/extension/expresso/SubscriberSeed;"
private const val SESSION_INTERCEPTOR = "Lapp/x70ny0/extension/expresso/SessionInterceptor;"
private const val ARTICLE_WEB_VIEW = "Lapp/x70ny0/extension/expresso/ArticleWebView;"

private const val NETWORKING_MODULE = "Lcom/facebook/react/modules/network/NetworkingModule;"

// Obfuscated, pinned to 7.0.4: as/a0 is OkHttpClient, pn/h the WebViewClient of the article WebView.
private const val OK_HTTP_CLIENT = "Las/a0;"
private const val WEB_VIEW_CLIENT = "Lpn/h;"

private const val WEB_VIEW = "Landroid/webkit/WebView;"
private const val WEB_REQUEST = "Landroid/webkit/WebResourceRequest;"
private const val WEB_RESPONSE = "Landroid/webkit/WebResourceResponse;"

@Suppress("unused")
val localSubscriberPatch = patch(
    name = "Local subscriber",
    description = "Opens subscriber articles with no account: A local subscriber profile that " +
        "exists only on the device, a session the app keeps accepting, full article text in " +
        "place of the paywall, and no ad or tracker requests from the app or its WebView.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_EXPRESSO)

    extendWith(EXTENSION)

    execute {
        // The local subscriber is written to React Native's storage before the app reads it.
        method("Lpt/impresapub/expresso/MainApplication;", "onCreate", "V").apply {
            addInstructionsAtControlFlowLabel(
                indexOfOnly("return") { it.opcode == Opcode.RETURN_VOID },
                "invoke-static { p0 }, $SUBSCRIBER_SEED->seed(Landroid/content/Context;)V",
            )
        }

        // Every request React Native makes goes through the interceptor: The session check gets
        // the local session, ad and tracker requests get an empty answer.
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
                    invoke-static { v$client }, $SESSION_INTERCEPTOR->wrap($OK_HTTP_CLIENT)$OK_HTTP_CLIENT
                    move-result-object v$client
                """.trimIndent(),
            )
        }

        // The article WebView: The full text replaces the paywall once a page has loaded.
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
    }
}
