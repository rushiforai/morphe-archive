package app.polishapps.patches.openfm.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.polishapps.patches.inpost.shared.findClasses
import app.polishapps.patches.inpost.shared.parameterTypeNames
import app.polishapps.patches.inpost.shared.singleClass
import app.polishapps.patches.inpost.shared.singleMethod
import app.polishapps.patches.inpost.shared.strings
import app.polishapps.patches.shared.Constants.COMPATIBILITY_OPEN_FM
import app.polishapps.patches.shared.prependReturn
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

private const val WEB_FILTER = "Lapp/polishapps/extension/openfm/WebFilter;"
private const val WEB_VIEW = "Landroid/webkit/WebView;"
private const val WEB_VIEW_CLIENT = "Landroid/webkit/WebViewClient;"
private const val REQUEST = "Landroid/webkit/WebResourceRequest;"
private const val RESPONSE = "Landroid/webkit/WebResourceResponse;"

/**
 * Hooks the extension's WebFilter into the app's WebViews. It changes nothing on its own: Remove ads,
 * Block telemetry and Remove TV each switch on their part with [enableWebFilter].
 */
internal val webFilterPatch = bytecodePatch {
    compatibleWith(COMPATIBILITY_OPEN_FM)

    extendWith("extensions/extension.mpe")

    execute {
        injectStartScript()
        interceptRequests()
    }
}

/** Makes `WebFilter.<flag>()` return true. */
internal fun BytecodePatchContext.enableWebFilter(flag: String) {
    val method = mutableClassDefBy(WEB_FILTER).methods.singleOrNull { it.name == flag && it.returnType == "Z" }
        ?: throw PatchException("$WEB_FILTER->$flag()Z not found")
    method.prependReturn("const/4 v0, 0x1\nreturn v0")
}

private fun BytecodePatchContext.injectStartScript() {
    // The app's own wrapper around WebViewCompat.addDocumentStartJavaScript.
    val addStartScript = singleMethod("document start script helper") { _, method ->
        method.parameterTypeNames() == listOf(WEB_VIEW, "Ljava/lang/String;") &&
            AccessFlags.STATIC.isSet(method.accessFlags) &&
            "DOCUMENT_START_SCRIPT" in method.strings()
    }

    // Configures every WebView of the app (main page and popups) before it loads anything.
    val setUpWebView = singleMethod("WebView settings method") { _, method ->
        method.returnType == "V" &&
            method.parameterTypeNames() == listOf(WEB_VIEW) &&
            AccessFlags.STATIC.isSet(method.accessFlags) &&
            method.implementation?.instructions?.any {
                ((it as? ReferenceInstruction)?.reference as? MethodReference)?.name ==
                    "setMediaPlaybackRequiresUserGesture"
            } == true
    }

    // p0 must be reachable by a plain invoke, and v0 must be a free local at the start of the method.
    val registers = setUpWebView.implementation!!.registerCount
    if (registers !in 2..16) {
        throw PatchException("${setUpWebView.definingClass}->${setUpWebView.name}: unexpected $registers registers")
    }
    setUpWebView.addInstructions(
        0,
        """
            invoke-static {}, $WEB_FILTER->script()Ljava/lang/String;
            move-result-object v0
            invoke-static {p0, v0}, ${addStartScript.definingClass}->${addStartScript.name}(${WEB_VIEW}Ljava/lang/String;)${addStartScript.returnType}
        """,
    )
}

/** Adds `shouldInterceptRequest` to the web app's WebViewClients, the main page's and the popup's. */
private fun BytecodePatchContext.interceptRequests() {
    val mainClient = singleClass("main WebViewClient") { classDef ->
        classDef.superclass == WEB_VIEW_CLIENT &&
            classDef.methods.any { method -> method.strings().any { "openfm-native-fix" in it } }
    }
    val screen = mainClient.type.substringBefore('$').removeSuffix(";") + "$"
    val clients = findClasses { it.superclass == WEB_VIEW_CLIENT && it.type.startsWith(screen) }

    clients.forEach { classDef ->
        val client = mutableClassDefBy(classDef)
        if (client.methods.any { it.name == "shouldInterceptRequest" }) {
            throw PatchException("${client.type} already has shouldInterceptRequest")
        }
        val method = ImmutableMethod(
            client.type,
            "shouldInterceptRequest",
            listOf(WEB_VIEW, REQUEST).map { ImmutableMethodParameter(it, null, null) },
            RESPONSE,
            AccessFlags.PUBLIC.value,
            null,
            null,
            ImmutableMethodImplementation(4, emptyList(), null, null),
        ).toMutable()
        method.addInstructions(
            0,
            """
                invoke-static {p2}, $WEB_FILTER->intercept($REQUEST)$RESPONSE
                move-result-object v0
                return-object v0
            """,
        )
        client.methods.add(method)
    }
}
