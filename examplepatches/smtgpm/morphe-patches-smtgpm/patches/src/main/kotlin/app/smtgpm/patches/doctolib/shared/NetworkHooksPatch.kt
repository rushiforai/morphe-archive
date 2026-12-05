/*
 * Copyright 2026 smtgpm.
 * https://github.com/smtgpm/morphe-patches-smtgpm
 *
 * See the included NOTICE file for GPLv3 Section 7 terms.
 */

package app.smtgpm.patches.doctolib.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

internal const val NETWORK_HOOKS = "Lapp/smtgpm/extension/doctolib/NetworkHooks;"
private const val PROVIDER = "Lcom/facebook/react/modules/network/OkHttpClientProvider;"
private const val BUILDER = "Lokhttp3/OkHttpClient\$Builder;"
private const val WEBVIEW_CLIENT = "Lcom/reactnativecommunity/webview/RNCWebViewClient;"
private const val WEB_REQUEST = "Landroid/webkit/WebResourceRequest;"
private const val WEB_RESPONSE = "Landroid/webkit/WebResourceResponse;"

/**
 * Passes the OkHttp builder of React Native's networking module (every fetch of the JavaScript
 * code, Expo's fetch included) to NetworkHooks.onClientBuilder, which adds an interceptor when a
 * feature asks for it. The app's WebViews (react-native-webview, used for pages of the doctolib.fr
 * site such as the search results) get a shouldInterceptRequest that asks
 * NetworkHooks.interceptWebRequest; RNCWebViewClient does not override it.
 */
internal val networkHooksPatch = bytecodePatch {
    extendWith("extensions/extension.mpe")

    execute {
        val method = mutableClassDefBy(PROVIDER).methods
            .firstOrNull { it.name == "createClientBuilder" && it.parameterTypes.isEmpty() }
            ?: throw PatchException("OkHttpClientProvider.createClientBuilder() not found")

        val returns = method.instructions.withIndex()
            .filter { it.value.opcode == Opcode.RETURN_OBJECT }
            .map { it.index to (it.value as OneRegisterInstruction).registerA }
        if (returns.isEmpty()) throw PatchException("createClientBuilder() has no return")

        returns.reversed().forEach { (index, register) ->
            method.addInstructions(
                index,
                """
                    invoke-static { v$register }, $NETWORK_HOOKS->onClientBuilder($BUILDER)$BUILDER
                    move-result-object v$register
                """,
            )
        }

        val webViewClient = mutableClassDefBy(WEBVIEW_CLIENT)
        if (webViewClient.methods.any { it.name == "shouldInterceptRequest" }) {
            throw PatchException("RNCWebViewClient already overrides shouldInterceptRequest")
        }
        webViewClient.methods.add(
            ImmutableMethod(
                WEBVIEW_CLIENT,
                "shouldInterceptRequest",
                listOf(
                    ImmutableMethodParameter("Landroid/webkit/WebView;", emptySet(), "view"),
                    ImmutableMethodParameter(WEB_REQUEST, emptySet(), "request"),
                ),
                WEB_RESPONSE,
                AccessFlags.PUBLIC.value,
                emptySet(),
                null,
                MutableMethodImplementation(4),
            ).toMutable().apply {
                addInstructions(
                    0,
                    """
                        invoke-static { p2 }, $NETWORK_HOOKS->interceptWebRequest($WEB_REQUEST)$WEB_RESPONSE
                        move-result-object v0
                        return-object v0
                    """,
                )
            },
        )
    }
}

/** Makes the NetworkHooks switch [name] (a static boolean method) return true. */
internal fun BytecodePatchContext.enableNetworkHook(name: String) {
    mutableClassDefBy(NETWORK_HOOKS).methods.firstOrNull { it.name == name }
        ?.addInstructions(
            0,
            """
                const/4 v0, 0x1
                return v0
            """,
        )
        ?: throw PatchException("NetworkHooks.$name not found")
}
