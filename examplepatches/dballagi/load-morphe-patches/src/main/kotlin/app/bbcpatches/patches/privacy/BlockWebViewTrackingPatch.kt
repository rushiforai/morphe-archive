package app.bbcpatches.patches.privacy

import app.bbcpatches.shared.bbcCompatibility
import app.bbcpatches.shared.bbcExtensionPatch
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

private const val TRACKING = "Lapp/bbcpatches/extension/BbcTrackingWebView;"
private const val VIEW = "Landroid/webkit/WebView;"
private const val REQUEST = "Landroid/webkit/WebResourceRequest;"
private const val RESPONSE = "Landroid/webkit/WebResourceResponse;"

@Suppress("unused")
val blockWebViewTrackingPatch = bytecodePatch(
    name = "Block WebView tracking",
    description = "Blocks known analytics endpoints before BBC News/Sport WebView subresource requests are sent. Preserves main-frame navigation and other hosts.",
    default = false,
) {
    category("Privacy")
    compatibleWith(bbcCompatibility)
    dependsOn(bbcExtensionPatch)
    execute {
        val client = mutableClassDefBy("Lcom/reactnativecommunity/webview/RNCWebViewClient;")
        check(client.superclass == "Landroid/webkit/WebViewClient;" &&
            client.methods.none { it.name == "shouldInterceptRequest" }) {
            "BBC WebView request handling changed; refusing to replace an existing interceptor."
        }
        client.methods.single {
            it.name == "onPageStarted" &&
                it.parameterTypes == listOf(VIEW, "Ljava/lang/String;", "Landroid/graphics/Bitmap;") &&
                it.returnType == "V"
        }.addInstructions(0, "invoke-static {p1, p2}, $TRACKING->onPageStarted(${VIEW}Ljava/lang/String;)V")

        val intercept = MutableMethod(ImmutableMethod(
            client.type, "shouldInterceptRequest",
            listOf(VIEW, REQUEST).map { ImmutableMethodParameter(it, emptySet(), null) },
            RESPONSE, AccessFlags.PUBLIC.value, emptySet(), emptySet(), MutableMethodImplementation(4),
        ))
        intercept.addInstructions(0, """
            invoke-static {p1, p2}, $TRACKING->intercept($VIEW$REQUEST)$RESPONSE
            move-result-object v0
            if-nez v0, :blocked
            invoke-super {p0, p1, p2}, Landroid/webkit/WebViewClient;->shouldInterceptRequest($VIEW$REQUEST)$RESPONSE
            move-result-object v0
            :blocked
            return-object v0
        """)
        client.methods.add(intercept)
    }
}
